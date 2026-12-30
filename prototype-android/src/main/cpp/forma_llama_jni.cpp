#include <jni.h>
#include <android/log.h>
#include <llama.h>

#include <algorithm>
#include <array>
#include <atomic>
#include <cstdint>
#include <climits>
#include <cstring>
#include <mutex>
#include <new>
#include <string>
#include <sys/stat.h>
#include <thread>
#include <vector>

namespace {

constexpr jlong kMaximumModelBytes = 1'500'000'000LL;
constexpr jint kContextTokens = 384;
constexpr jint kPromptTokenLimit = 256;
constexpr jint kOutputTokenLimit = 128;
constexpr jint kBatchTokens = 16;
constexpr jint kPromptByteLimit = 8 * 1024;
constexpr jint kFormattedPromptByteLimit = 16 * 1024;
constexpr jint kOutputByteLimit = 16 * 1024;
constexpr jint kTokenPieceByteLimit = 1024;

enum ResultCode : jint {
    kSuccess = 0,
    kNotReady = 1,
    kInvalidInput = 2,
    kPromptTooLong = 3,
    kCancelled = 4,
    kDecodeFailed = 5,
    kOutputLimit = 6,
    kCallbackFailed = 7,
    kNativeAllocationFailed = 8
};

struct Session {
    std::mutex operationMutex;
    std::atomic<bool> cancelRequested{false};
    llama_model * model = nullptr;
    llama_context * context = nullptr;
    llama_sampler * sampler = nullptr;
    llama_batch_ext * batch = nullptr;
    uint32_t contextTokenLimit = kContextTokens;
};

std::once_flag backendInitFlag;

void suppressUpstreamLog(enum ggml_log_level, const char *, void *) {
    // Upstream sample logs model paths and prompt text. Suppress it entirely.
}

bool abortInference(void * userData) {
    const auto * session = static_cast<const Session *>(userData);
    return session == nullptr || session->cancelRequested.load(std::memory_order_relaxed);
}

bool continueModelLoad(float, void * userData) {
    const auto * session = static_cast<const Session *>(userData);
    return session != nullptr && !session->cancelRequested.load(std::memory_order_relaxed);
}

void releaseResources(Session & session) {
    if (session.sampler != nullptr) {
        llama_sampler_free(session.sampler);
        session.sampler = nullptr;
    }
    if (session.batch != nullptr) {
        llama_batch_ext_free(session.batch);
        session.batch = nullptr;
    }
    if (session.context != nullptr) {
        llama_free(session.context);
        session.context = nullptr;
    }
    if (session.model != nullptr) {
        llama_model_free(session.model);
        session.model = nullptr;
    }
}

size_t completeUtf8Prefix(const std::string & value) {
    size_t i = 0;
    while (i < value.size()) {
        const uint8_t first = static_cast<uint8_t>(value[i]);
        if (first <= 0x7f) { ++i; continue; }
        uint32_t codePoint = 0;
        size_t count = 0;
        if ((first & 0xe0) == 0xc0) { codePoint = first & 0x1f; count = 1; if (codePoint < 2) return std::string::npos; }
        else if ((first & 0xf0) == 0xe0) { codePoint = first & 0x0f; count = 2; }
        else if ((first & 0xf8) == 0xf0) { codePoint = first & 0x07; count = 3; }
        else return std::string::npos;
        if (i + count >= value.size()) return i;
        for (size_t j = 1; j <= count; ++j) {
            const uint8_t next = static_cast<uint8_t>(value[i + j]);
            if ((next & 0xc0) != 0x80) return std::string::npos;
            codePoint = (codePoint << 6) | (next & 0x3f);
        }
        if ((count == 2 && codePoint < 0x800) || (count == 3 && codePoint < 0x10000)
                || codePoint > 0x10ffff || (codePoint >= 0xd800 && codePoint <= 0xdfff)) {
            return std::string::npos;
        }
        i += count + 1;
    }
    return i;
}

bool validUtf8WithoutNul(const std::vector<uint8_t> & bytes) {
    size_t i = 0;
    while (i < bytes.size()) {
        const uint8_t c = bytes[i];
        if (c == 0) return false;
        if (c <= 0x7f) { ++i; continue; }

        uint32_t codePoint = 0;
        size_t continuationCount = 0;
        if ((c & 0xe0) == 0xc0) { codePoint = c & 0x1f; continuationCount = 1; if (codePoint < 2) return false; }
        else if ((c & 0xf0) == 0xe0) { codePoint = c & 0x0f; continuationCount = 2; }
        else if ((c & 0xf8) == 0xf0) { codePoint = c & 0x07; continuationCount = 3; }
        else return false;

        if (i + continuationCount >= bytes.size()) return false;
        for (size_t j = 1; j <= continuationCount; ++j) {
            const uint8_t next = bytes[i + j];
            if ((next & 0xc0) != 0x80) return false;
            codePoint = (codePoint << 6) | (next & 0x3f);
        }
        if ((continuationCount == 2 && codePoint < 0x800)
                || (continuationCount == 3 && codePoint < 0x10000)
                || codePoint > 0x10ffff
                || (codePoint >= 0xd800 && codePoint <= 0xdfff)) return false;
        i += continuationCount + 1;
    }
    return true;
}

jlong toHandle(Session * session) {
    return static_cast<jlong>(reinterpret_cast<intptr_t>(session));
}

Session * fromHandle(jlong handle) {
    if (handle == 0) return nullptr;
    return reinterpret_cast<Session *>(static_cast<intptr_t>(handle));
}

bool appendBatchToken(llama_batch_ext * batch, llama_token token,
                       llama_pos position, bool wantLogits) {
    if (batch == nullptr) return false;
    const int32_t index = llama_batch_ext_add_token(batch, 0, token);
    if (index < 0) return false;
    return llama_batch_ext_set_pos(batch, index, &position)
            && llama_batch_ext_set_output_logits(batch, index, wantLogits);
}

jint decodePrompt(Session & session, const std::vector<llama_token> & tokens) {
    for (size_t offset = 0; offset < tokens.size(); offset += kBatchTokens) {
        if (session.cancelRequested.load(std::memory_order_relaxed)) return kCancelled;
        llama_batch_ext_clear(session.batch);
        const size_t count = std::min(static_cast<size_t>(kBatchTokens), tokens.size() - offset);
        for (size_t i = 0; i < count; ++i) {
            const size_t tokenIndex = offset + i;
            if (!appendBatchToken(session.batch, tokens[tokenIndex],
                                  static_cast<llama_pos>(tokenIndex),
                                  tokenIndex + 1 == tokens.size())) {
                return kDecodeFailed;
            }
        }
        const int32_t result = llama_process(
                session.context, LLAMA_PROCESS_TYPE_DECODE, session.batch);
        if (result != 0) {
            return session.cancelRequested.load(std::memory_order_relaxed)
                    ? kCancelled : kDecodeFailed;
        }
    }
    return kSuccess;
}

} // namespace

extern "C" JNIEXPORT jlong JNICALL
Java_org_forma_prototype_android_LocalInferenceEngine_nativeCreate(JNIEnv *, jobject) {
    try {
        std::call_once(backendInitFlag, [] {
            llama_log_set(suppressUpstreamLog, nullptr);
            llama_backend_init();
        });
        auto * session = new (std::nothrow) Session();
        if (session == nullptr) return 0;
        return toHandle(session);
    } catch (...) {
        return 0;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_org_forma_prototype_android_LocalInferenceEngine_nativeResetCancellation(
        JNIEnv *, jobject, jlong handle) {
    Session * session = fromHandle(handle);
    if (session != nullptr) {
        session->cancelRequested.store(false, std::memory_order_relaxed);
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_org_forma_prototype_android_LocalInferenceEngine_nativeLoad(
        JNIEnv * env, jobject, jlong handle, jstring modelPath) {
    Session * session = fromHandle(handle);
    if (session == nullptr || modelPath == nullptr) return kInvalidInput;
    std::lock_guard<std::mutex> guard(session->operationMutex);
    if (session->model != nullptr || session->context != nullptr) return kNotReady;

    const char * pathChars = env->GetStringUTFChars(modelPath, nullptr);
    if (pathChars == nullptr) return kInvalidInput;
    std::string path;
    try {
        path.assign(pathChars);
    } catch (...) {
        env->ReleaseStringUTFChars(modelPath, pathChars);
        return kNativeAllocationFailed;
    }
    env->ReleaseStringUTFChars(modelPath, pathChars);

    struct stat fileInfo {};
    if (stat(path.c_str(), &fileInfo) != 0 || !S_ISREG(fileInfo.st_mode)
            || fileInfo.st_size < 24 || fileInfo.st_size > kMaximumModelBytes) {
        return kInvalidInput;
    }

    try {
        llama_model_params modelParams = llama_model_default_params();
        modelParams.n_gpu_layers = 0;
        modelParams.load_mode = LLAMA_LOAD_MODE_MMAP;
        modelParams.check_tensors = true;
        modelParams.progress_callback = continueModelLoad;
        modelParams.progress_callback_user_data = session;

        session->model = llama_model_load_from_file(path.c_str(), modelParams);
        if (session->model == nullptr) {
            releaseResources(*session);
            return session->cancelRequested.load(std::memory_order_relaxed)
                    ? kCancelled : kNotReady;
        }
        if (session->cancelRequested.load(std::memory_order_relaxed)) {
            releaseResources(*session);
            return kCancelled;
        }

        const int32_t trainedContext = llama_model_n_ctx_train(session->model);
        if (trainedContext <= 0) {
            releaseResources(*session);
            return kNotReady;
        }
        session->contextTokenLimit = std::min(
                static_cast<uint32_t>(kContextTokens), static_cast<uint32_t>(trainedContext));
        if (session->contextTokenLimit <= static_cast<uint32_t>(kOutputTokenLimit)) {
            releaseResources(*session);
            return kNotReady;
        }

        llama_context_params contextParams = llama_context_default_params();
        contextParams.n_ctx = session->contextTokenLimit;
        contextParams.n_batch = kBatchTokens;
        contextParams.n_ubatch = kBatchTokens;
        contextParams.n_seq_max = 1;
        contextParams.n_threads = 2;
        contextParams.n_threads_batch = 2;
        contextParams.abort_callback = abortInference;
        contextParams.abort_callback_data = session;

        session->context = llama_init_from_model(session->model, contextParams);
        if (session->context == nullptr
                || session->cancelRequested.load(std::memory_order_relaxed)) {
            releaseResources(*session);
            return session->cancelRequested.load(std::memory_order_relaxed)
                    ? kCancelled : kNotReady;
        }

        session->batch = llama_batch_ext_init(session->context);
        if (session->batch == nullptr) {
            releaseResources(*session);
            return kNativeAllocationFailed;
        }
        session->sampler = llama_sampler_init_greedy();
        if (session->sampler == nullptr) {
            releaseResources(*session);
            return kNativeAllocationFailed;
        }
        // Cancellation may arrive during sampler allocation, after context creation.
        // Do not publish a loaded session when the caller has already cancelled.
        if (session->cancelRequested.load(std::memory_order_relaxed)) {
            releaseResources(*session);
            return kCancelled;
        }
        return kSuccess;
    } catch (...) {
        releaseResources(*session);
        return kNativeAllocationFailed;
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_org_forma_prototype_android_LocalInferenceEngine_nativeGenerate(
        JNIEnv * env, jobject, jlong handle, jbyteArray promptBytes,
        jint maximumTokens, jboolean qwen3NoThinking, jobject callback) {
    Session * session = fromHandle(handle);
    if (session == nullptr || promptBytes == nullptr || callback == nullptr
            || maximumTokens < 1 || maximumTokens > kOutputTokenLimit) return kInvalidInput;

    const jsize promptLength = env->GetArrayLength(promptBytes);
    if (promptLength < 1 || promptLength > kPromptByteLimit) return kInvalidInput;

    std::lock_guard<std::mutex> guard(session->operationMutex);
    if (session->model == nullptr || session->context == nullptr
            || session->sampler == nullptr || session->batch == nullptr) return kNotReady;

    try {
        std::vector<uint8_t> prompt(static_cast<size_t>(promptLength));
        env->GetByteArrayRegion(promptBytes, 0, promptLength,
                                reinterpret_cast<jbyte *>(prompt.data()));
        if (env->ExceptionCheck()) return kInvalidInput;
        if (!validUtf8WithoutNul(prompt)) return kInvalidInput;

        llama_memory_clear(llama_get_memory(session->context), false);
        llama_sampler_reset(session->sampler);

        const auto * vocab = llama_model_get_vocab(session->model);
        if (vocab == nullptr) return kNotReady;

        std::string formattedPrompt(
                reinterpret_cast<const char *>(prompt.data()), prompt.size());
        const char * chatTemplate = llama_model_chat_template(session->model, nullptr);
        const bool usesChatTemplate = chatTemplate != nullptr && chatTemplate[0] != '\0';
        if (usesChatTemplate) {
            std::string messageContent = formattedPrompt;
            if (qwen3NoThinking == JNI_TRUE) messageContent.append("\n/no_think");
            const llama_chat_message message = {"user", messageContent.c_str()};
            const int32_t formattedLength = llama_chat_apply_template(
                    chatTemplate, &message, 1, true, nullptr, 0);
            if (formattedLength <= 0 || formattedLength > kFormattedPromptByteLimit) {
                return kPromptTooLong;
            }
            std::string formatted(static_cast<size_t>(formattedLength) + 1, '\0');
            const int32_t written = llama_chat_apply_template(
                    chatTemplate, &message, 1, true, formatted.data(),
                    static_cast<int32_t>(formatted.size()));
            if (written != formattedLength || formatted[static_cast<size_t>(formattedLength)] != '\0') {
                return kInvalidInput;
            }
            formatted.resize(static_cast<size_t>(formattedLength));
            formattedPrompt.swap(formatted);
        } else if (qwen3NoThinking == JNI_TRUE) {
            formattedPrompt.append("\n/no_think");
        }
        if (formattedPrompt.empty()
                || formattedPrompt.size() > static_cast<size_t>(kFormattedPromptByteLimit)) {
            return kPromptTooLong;
        }

        // The chat template already contains model-specific BOS/control tokens. Parse
        // those spellings as special tokens without adding another BOS/EOS. Raw prompts
        // have no template, so let the vocabulary add its configured special tokens.
        const bool addSpecialTokens = !usesChatTemplate;
        const bool parseSpecialTokens = usesChatTemplate;
        const int32_t required = llama_tokenize(
                vocab, formattedPrompt.data(),
                static_cast<int32_t>(formattedPrompt.size()), nullptr, 0,
                addSpecialTokens, parseSpecialTokens);
        if (required >= 0 || required == INT32_MIN) return kPromptTooLong;
        const size_t tokenCount = static_cast<size_t>(-required);
        if (tokenCount == 0 || tokenCount > kPromptTokenLimit
                || tokenCount + static_cast<size_t>(maximumTokens) > session->contextTokenLimit) {
            return kPromptTooLong;
        }

        std::vector<llama_token> tokens(tokenCount);
        const int32_t tokenized = llama_tokenize(
                vocab, formattedPrompt.data(),
                static_cast<int32_t>(formattedPrompt.size()), tokens.data(),
                static_cast<int32_t>(tokens.size()), addSpecialTokens, parseSpecialTokens);
        if (tokenized < 0 || static_cast<size_t>(tokenized) != tokenCount) {
            return kPromptTooLong;
        }

        const jint promptResult = decodePrompt(*session, tokens);
        if (promptResult != kSuccess) return promptResult;

        jclass callbackClass = env->GetObjectClass(callback);
        if (callbackClass == nullptr) return kCallbackFailed;
        jmethodID onToken = env->GetMethodID(callbackClass, "onToken", "([B)V");
        env->DeleteLocalRef(callbackClass);
        if (onToken == nullptr) return kCallbackFailed;

        std::array<char, kTokenPieceByteLimit> piece{};
        jint totalOutputBytes = 0;
        std::string pendingUtf8;
        for (jint generated = 0; generated < maximumTokens; ++generated) {
            if (session->cancelRequested.load(std::memory_order_relaxed)) return kCancelled;
            const llama_token token = llama_sampler_sample(session->sampler, session->context, -1);
            if (token < 0) return kDecodeFailed;
            if (llama_vocab_is_eog(vocab, token)) {
                return pendingUtf8.empty() ? kSuccess : kOutputLimit;
            }

            llama_sampler_accept(session->sampler, token);
            const int32_t pieceLength = llama_token_to_piece(
                    vocab, token, piece.data(), static_cast<int32_t>(piece.size()), 0, true);
            if (pieceLength < 0 || pieceLength > static_cast<int32_t>(piece.size())) {
                return kOutputLimit;
            }
            if (pieceLength > 0) {
                if (pieceLength > kOutputByteLimit - totalOutputBytes) return kOutputLimit;
                pendingUtf8.append(piece.data(), static_cast<size_t>(pieceLength));
                const size_t completeBytes = completeUtf8Prefix(pendingUtf8);
                if (completeBytes == std::string::npos) return kOutputLimit;
                if (completeBytes > 0) {
                    const jsize outputLength = static_cast<jsize>(completeBytes);
                    jbyteArray tokenArray = env->NewByteArray(outputLength);
                    if (tokenArray == nullptr) return kNativeAllocationFailed;
                    env->SetByteArrayRegion(tokenArray, 0, outputLength,
                            reinterpret_cast<const jbyte *>(pendingUtf8.data()));
                    if (!env->ExceptionCheck()) env->CallVoidMethod(callback, onToken, tokenArray);
                    env->DeleteLocalRef(tokenArray);
                    if (env->ExceptionCheck()) return kCallbackFailed;
                    pendingUtf8.erase(0, completeBytes);
                }
                totalOutputBytes += pieceLength;
            }

            if (generated + 1 < maximumTokens) {
                llama_batch_ext_clear(session->batch);
                const llama_pos position = static_cast<llama_pos>(tokenCount + generated);
                if (!appendBatchToken(session->batch, token, position, true)) {
                    return kDecodeFailed;
                }
                const int32_t decodeResult = llama_process(
                        session->context, LLAMA_PROCESS_TYPE_DECODE, session->batch);
                if (decodeResult != 0) {
                    return session->cancelRequested.load(std::memory_order_relaxed)
                            ? kCancelled : kDecodeFailed;
                }
            }
        }
        return kOutputLimit;
    } catch (...) {
        return kNativeAllocationFailed;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_org_forma_prototype_android_LocalInferenceEngine_nativeCancel(
        JNIEnv *, jobject, jlong handle) {
    Session * session = fromHandle(handle);
    if (session != nullptr) {
        session->cancelRequested.store(true, std::memory_order_relaxed);
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_org_forma_prototype_android_LocalInferenceEngine_nativeUnload(
        JNIEnv *, jobject, jlong handle) {
    Session * session = fromHandle(handle);
    if (session == nullptr) return kInvalidInput;
    std::lock_guard<std::mutex> guard(session->operationMutex);
    session->cancelRequested.store(true, std::memory_order_relaxed);
    releaseResources(*session);
    session->cancelRequested.store(false, std::memory_order_relaxed);
    return kSuccess;
}

extern "C" JNIEXPORT void JNICALL
Java_org_forma_prototype_android_LocalInferenceEngine_nativeDestroy(
        JNIEnv *, jobject, jlong handle) {
    Session * session = fromHandle(handle);
    if (session == nullptr) return;
    session->cancelRequested.store(true, std::memory_order_relaxed);
    {
        std::lock_guard<std::mutex> guard(session->operationMutex);
        releaseResources(*session);
    }
    delete session;
}
