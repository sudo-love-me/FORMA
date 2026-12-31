# Isolated llama.cpp Android prototype — upstream integration audit

**Status:** Prototype implementation authorised by the existing ADR; production integration is not approved.  
**Audit date:** 2026-12-29  
**FORMA baseline:** `9961cf91cc9985afbb8c887c367714696ccc7340`  
**Upstream llama.cpp revision inspected:** `3234c400b5191de9bab75da54f77ef7c700f6f34` (master at audit time)

## 1. Decision boundary

ADR-001 in `docs/19-adr-local-ai-runtime-prototype.md` selects llama.cpp for the first isolated LLM prototype and keeps LiteRT-LM as a challenger. This document does not change that decision and does not approve a production dependency, model, model distribution method, or user-facing AI feature.

The prototype must remain isolated from the production FORMA application. It must not add a model to the app bundle, request network access, download a model, or alter existing document workflows. Model input is user-selected from local storage and copied into app-private storage only after bounded validation.

## 2. Upstream Android integration reviewed

The current upstream Android guide describes the following Kotlin-facing integration:

1. Parse GGUF metadata with `GgufMetadataReader`.
2. Obtain an `InferenceEngine` through the `AiChat` facade.
3. Load the selected model from an app-private filesystem path.
4. Submit a prompt and collect generated tokens through Kotlin `Flow`.

The example library provides `StateFlow` engine states, model load/unload operations, prompt generation, and cleanup methods. Its Android library build currently specifies compile SDK 36, NDK 29.0.13113456, CMake 3.31.6, and minimum SDK 33. It builds `arm64-v8a` and `x86_64`.

FORMA's current app baseline is minSdk 26, compileSdk 36, AGP 9.5.3, Kotlin 2.5.0, and Gradle 9.6.0. The upstream library's minSdk 33 therefore cannot be added to the existing app without raising the app's minimum Android version. The prototype must be a separate application/module boundary until device compatibility and API requirements are resolved.

## 3. Upstream sample code-review findings

The sample is a useful integration reference, not a production-ready FORMA adapter. The following issues must be addressed before it is used as the prototype implementation:

- The native sample uses process-global model, context, batch, chat-template, and sampler pointers. Operations must remain serial and ownership/cleanup must be made explicit.
- The native sample configures an 8,192-token context and 512-token batch. These defaults are not an acceptable memory budget for the target-device evaluation without controlled reduction and measurement.
- The Kotlin wrapper exposes a token `Flow`, but the prototype must bound prompt bytes and generated-token count before calling native code. Flow cancellation must stop generation at a documented safe boundary and restore a valid engine state.
- In the inspected wrapper, a non-zero native user-prompt processing result returns from the flow while the state is still `ProcessingUserPrompt`. This leaves subsequent calls in a stuck state.
- The error cleanup path resets the Kotlin state but does not establish that partially allocated native model/context resources were released. Failure during load or prepare must have explicit native rollback.
- The wrapper's `cleanUp()` uses `runBlocking` on the inference dispatcher. Callers must not invoke blocking cleanup from the Android main thread or while a generation job still owns the engine.
- Upstream Kotlin and native logging includes model paths and prompt/system-prompt content. FORMA must remove content/path logging and retain only structured, non-PII diagnostic events.
- JNI calls and native allocation failures must be translated into bounded, safe errors; native pointers must be nulled after release and never freed twice.

These are prototype hardening requirements, not claims that upstream has accepted or fixed them.

## 4. Memory and execution budget

The prototype will use conservative, explicit limits rather than the upstream defaults. Exact values are implementation parameters and must be reported with benchmark results:

- A small, documented maximum GGUF file size for import.
- Bounded streaming copy into an app-private temporary file; reject early when the byte limit is exceeded.
- Verify GGUF magic/metadata before model load; do not trust filename, MIME type, or metadata strings as proof of model safety.
- CPU-only baseline first; no GPU/NPU acceleration assumption.
- A small context and batch configuration, with a strict prompt-byte and output-token cap.
- One loaded model and one active inference operation at a time.
- No model load on application startup.
- Explicit unload and temporary-file cleanup on cancellation, lifecycle exit, and every failure path.
- Measure process PSS/RSS and native heap where available. A configured context/file cap is a resource budget, not a guarantee against OS-level OOM; report observed peaks and failures honestly.

The initial prototype will not claim a hard process-memory ceiling unless the selected runtime exposes and enforces one.

## 5. Offline and privacy boundary

- No `INTERNET` permission, HTTP client, remote model catalogue, telemetry, or cloud fallback.
- Model selection uses Android's Storage Access Framework.
- Any imported model is staged only in app-private storage, with a bounded copy, integrity check, atomic finalization, and cleanup of incomplete files.
- Prompts and generated text stay in memory and are not persisted or logged.
- Treat GGUF metadata, model names, prompt content, and model output as untrusted.
- The prototype cannot execute tools, invoke application actions, access arbitrary paths, or modify user documents.

## 6. Prototype acceptance gates

The isolated prototype is not considered demonstrated until all applicable gates have evidence:

1. Reproducible native build pinned to an exact upstream llama.cpp commit and preserving the MIT licence notice.
2. Successful local model import and metadata validation without network access.
3. Successful prompt inference and token streaming with network disabled.
4. Explicit context, batch, prompt, output-token, model-file, and concurrency bounds.
5. Cancellation test proving generation stops promptly, engine state remains usable or safely unloads, and no native resource is freed while in use.
6. Invalid/truncated/unsupported GGUF, unreadable source, insufficient storage, model-load failure, native decode failure, cancellation, and lifecycle interruption all fail safely.
7. No prompt, output, model path, or document content in logs.
8. Automated tests for validation, state transitions, cancellation orchestration, resource cleanup, and failure recovery.
9. CI build/test evidence on the exact latest commit SHA.
10. Physical-device measurements on the exact Galaxy A33 and A07 variants: SoC, RAM, ABI, Android/API level, free storage, cold load, time-to-first-token, tokens/second, peak memory, thermal/battery behaviour, cancellation latency, and repeated-run stability.

CI compilation and emulator tests do not prove actual model inference or target-device performance. Physical-device inference evidence is mandatory before runtime selection or production integration.

## 7. Model and device approvals still open

- No exact GGUF artifact is approved. A candidate model name or upstream model-card licence does not automatically clear the quantised GGUF file for redistribution. The prototype must not bundle or download model weights.
- Exact A33/A07 model numbers, SoCs, RAM, ABI, Android versions, and available storage must be recorded before interpreting performance or compatibility results.
- The separate prototype minimum SDK must be reconciled with those device OS versions. Do not raise FORMA's production minSdk as a side effect of this experiment.
- LiteRT-LM remains a challenger. Its current Kotlin API has a separate `.litertlm` model format and its own model/runtime/toolchain requirements; it is not a drop-in replacement for GGUF or the llama.cpp adapter.

## 8. Implemented prototype core — first implementation batch

An isolated JVM-only `:prototype-core` module is now included in the repository build. It is not a production app dependency and contains no native code or model weights.

- `BoundedModelStager` streams input to a same-directory temporary file, enforces a configurable maximum capped at 1.5 GB, validates GGUF magic and version (1–3), computes SHA-256 while copying, and publishes to a content-addressed filename using a same-directory NIO move without `REPLACE_EXISTING`.
- Android's Unix NIO provider implements same-filesystem moves with rename; the staging operation serializes publishers with a process-wide lock because the destination is app-private and the prototype runs in the default single application process. Existing destinations are revalidated before reuse. The move is not requested with `ATOMIC_MOVE`, whose Android implementation uses rename semantics that can replace an existing destination.
- It rejects invalid destination roots, checks size limits before writing excess bytes, verifies an existing artifact before reuse, and removes incomplete temporary files on failure while preserving the primary exception and attaching cleanup failures as suppressed exceptions.
- The caller owns the source stream. No model path, prompt, model metadata, or document content is logged.
- Dependency-free regression checks cover successful staging, exact digest/size, oversize input, malformed/truncated headers, source I/O failure, partial-file cleanup, content-addressed reuse, and invalid size limits.

## 9. Isolated Android import application and metadata inspection

The standalone `:prototype-android` application is a separate installable Android app with minSdk 33. The production `:app` remains minSdk 26 and has no dependency on this prototype. The prototype uses Android's Storage Access Framework picker; it does not request broad storage permission or retain a provider URI grant. It streams the selected document into app-private storage through `BoundedModelStager`, then inspects the GGUF header and metadata.

The dependency-free `:prototype-core` parser validates the GGUF magic/version, bounded tensor and metadata counts, unique keys, strict UTF-8, supported scalar types, bounded arrays/strings and an 8 MiB metadata inspection budget. It reports architecture, optional model name, tensor count, metadata count and optional context length. It does not parse tensor descriptors or prove that tensor payloads are valid or safe for native execution. This prototype accepts single-file GGUF only: the presence of `split.count` or `split.no` metadata is rejected before native loading, and the staged artifact is deleted on rejection. Valid imports remain app-private; this prototype has no in-app model-removal UI yet.

Android CI builds the standalone app, runs lint and synthetic metadata tests, verifies emulator installation/launch and JNI initialization, and runs a real offline llama.cpp inference smoke using a separately pinned CI-only GGUF fixture. Physical-device SAF-provider and target-device inference/performance testing remain separate.

## 10. Native CPU inference implementation

The standalone app builds a FORMA-owned JNI adapter against llama.cpp revision `3234c400b5191de9bab75da54f77ef7c700f6f34` using CMake FetchContent with the full immutable commit SHA. The GGML sources are part of the pinned repository tree; the upstream commit does not declare a GGML git submodule. The Android build pins NDK 29.0.13113456 and CMake 3.31.6, and builds arm64-v8a and x86_64. CPU is the only enabled backend; GPU, Vulkan, CUDA, OpenMP, dynamic backend loading, examples, server and upstream common wrapper are disabled. The upstream MIT notice is included in the prototype APK assets.

The native layer owns one opaque session handle per engine. Model, context, batch and sampler pointers are instance-owned, not process-global. Operations are serialized by a native mutex and a single Kotlin worker executor. Cancellation uses an atomic flag read by the llama.cpp CPU abort callback during decode and the model-load progress callback. Destroy is queued after the native worker and the engine signals cancellation before executor shutdown.

Initial resource parameters are deliberately conservative and are prototype parameters, not device memory guarantees: context up to 384 tokens (capped to the model's declared training context); batch and ubatch 16; two CPU threads; prompt cap 8 KiB and 256 tokens; output cap 128 tokens and 16 KiB; model file cap 1.5 GB. Model loading is explicit and does not happen at app startup. The UI performs an available-memory preflight requiring the model file size plus 768 MiB headroom. This is a conservative heuristic, not a hard process-memory ceiling or an OOM guarantee. Model files remain app-private and are not bundled or downloaded.

The Kotlin adapter exposes StateFlow engine state and a cancellable generation Flow. Model paths are restricted to canonical regular files directly under the app-private prototype model directory. Native token bytes are buffered until complete UTF-8 code points are available. The Kotlin adapter buffers the bounded complete response (maximum 16 KiB) and only then removes internal reasoning and delivers user-facing text, so reasoning is never streamed to the UI. Cancellation remains available during native generation. A decode failure, output-budget exhaustion, malformed reasoning marker or explicit cancellation unloads native resources rather than reusing a context whose state may be uncertain. Native handle shutdown is serialized with cancellation through a short-lived lifecycle lock: cancellation is signalled directly to the atomic native flag, while destruction is queued behind the single native executor. New queued work checks the closed state before entering JNI, and failure cleanup skips native calls after destruction has been scheduled. The native callback emits UTF-8 byte arrays, avoiding JNI modified-UTF-8 conversion for generated content. Upstream llama.cpp logs are suppressed because the audited sample logs prompt content and model paths. The prototype itself does not log prompts, output, or model paths.

The JNI boundary validates model path file type and size, prompt byte length and UTF-8, prompt token count, generation count, and output byte count. UTF-8 token bytes are buffered until complete code points are available before delivery to Kotlin. Decode errors and cancellation are returned as explicit status codes. Native resource teardown is idempotent and releases sampler, extended batch, context, and model in ownership order. The adapter now uses the pinned revision's non-deprecated `llama_batch_ext_*` and `llama_process(LLAMA_PROCESS_TYPE_DECODE, ...)` APIs instead of deprecated `llama_batch_init`, `llama_batch_free`, and `llama_decode`.

Before tokenization, generation obtains the model's default chat template with `llama_model_chat_template` and formats one user message plus the assistant-generation prefix using `llama_chat_apply_template`. For GGUFs whose parsed architecture is `qwen3`, the adapter appends Qwen3's `/no_think` control suffix to the user message before applying the template. The Kotlin adapter buffers the bounded native output (maximum 16 KiB) and strips complete `<think>...</think>` blocks before exposing any text to the UI; malformed or reasoning-only output is rejected. Token-budget exhaustion is no longer treated as successful completion. Formatting is bounded to 16 KiB and then token-count checked against the 256-token prompt and context/output budgets. If a model declares no template, the prototype retains the raw-prompt fallback; if it declares a template that this pinned llama.cpp revision cannot apply, generation fails safely rather than silently using a mismatched template. When a template is applied, its control-token spellings are parsed as special tokens and tokenizer-added BOS/EOS insertion is disabled to avoid duplicate framing; raw-prompt fallback uses the vocabulary's configured special-token insertion.

The metadata parser rejects `split.count` and `split.no`; regression fixtures cover both markers. This intentionally limits the prototype to a single physical GGUF file. Split-model support would require an explicit multi-file import and ordering design and must not be inferred from one selected shard.

This implementation compiles and packages the native runtime but does not include a model artifact. The prototype UI supports explicit model loading, prompt submission, bounded output and cancellation. Output is buffered in memory up to 16 KiB and internal Qwen3 reasoning blocks are removed before the UI receives any generated text. Model file paths are checked against the canonical app-private prototype directory. A native cancellation or decode failure unloads the context rather than reusing a potentially uncertain inference state. CI verifies actual model loading, Qwen3 non-thinking prompt formatting, tokenization, CPU decode, output filtering, cancellation and recovery on an x86_64 emulator using the separately pinned CI-only fixture described in Section 11. This establishes an end-to-end emulator inference path only. Actual inference, cancellation latency, memory use, thermal/battery behaviour and repeated load/unload stability must still be measured on the exact physical A33/A07 variants before claiming target-device success or choosing a production model.

## 11. CI-only real-inference fixture

To exercise the full native load/template/tokenize/decode path without putting weights in the repository or APK, the Android CI job downloads one pinned, independently licensed test artifact on the runner and streams it into the emulator app's private model directory. The Android application itself remains offline and has no network permission.

- Test-only artifact: `Qwen/Qwen3-0.6B-GGUF`, file `Qwen3-0.6B-Q4_K_M.gguf`.
- Repository revision: `8e42d41f70cb6c571f58c3f31bd9287b372d97cc`.
- Expected SHA-256: `b0638f08417a2d3c8652760462eb5407c6e30173cf9608ad0820757a281eea0e`.
- Model repository declares Apache-2.0; the source `Qwen/Qwen3-0.6B` model also declares Apache-2.0. The GGUF is used only as a CI test fixture and is not bundled, redistributed by FORMA, or selected for production.
- A debug-build-only intent hook accepts only the fixed test filename, validates it is a regular file directly inside app-private storage, checks the bounded GGUF metadata/architecture and memory headroom, then loads and generates a short response. The success log contains only a pass marker and output-chunk count; no prompt or generated text is logged.
- The CI host verifies the downloaded artifact SHA-256 before streaming it to the emulator. The Android process performs inference without network permission.

This emulator inference test validates a real model load and generation path but is not a substitute for target-device performance, thermal, memory, cancellation, or repeated load/unload testing.

## 12. Upstream references

- llama.cpp Android guide: https://github.com/ggml-org/llama.cpp/blob/3234c400b5191de9bab75da54f77ef7c700f6f34/docs/android.md
- Android sample library build: https://github.com/ggml-org/llama.cpp/blob/3234c400b5191de9bab75da54f77ef7c700f6f34/examples/llama.android/lib/build.gradle.kts
- Android sample Kotlin engine: https://github.com/ggml-org/llama.cpp/blob/3234c400b5191de9bab75da54f77ef7c700f6f34/examples/llama.android/lib/src/main/java/com/arm/aichat/internal/InferenceEngineImpl.kt
- Android sample JNI implementation: https://github.com/ggml-org/llama.cpp/blob/3234c400b5191de9bab75da54f77ef7c700f6f34/examples/llama.android/lib/src/main/cpp/ai_chat.cpp
- llama.cpp licence at the inspected revision: MIT; preserve the full notice in any copied or distributed source/binary package.
- LiteRT-LM Kotlin API: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md

## 13. Exact-head CI verification — run #1470

**Workflow:** Android CI, run [#1470](https://github.com/sudo-love-me/FORMA/actions/runs/52540675362)  
**Run ID:** `52540675362`  
**Verified head:** `89a893650d4a2dd6ea35cc4f03829a7d31433f0f`  
**Branch:** `ai/llama-android-prototype`  
**Conclusion:** `success` (2026-12-29)

All applicable jobs completed successfully:

- Dependency vulnerability review.
- Locked dependency verification, Android build, unit tests and Android lint.
- Emulator instrumentation tests.
- FORMA installation and launch on the emulator.
- Real offline llama.cpp inference using the CI-only Qwen3 fixture, including model load and generated-token streaming.
- OSV dependency vulnerability scan.

The dependency-review prerequisite job was skipped by the workflow's configured event conditions; it is not represented as a passed review. The separate dependency vulnerability review and OSV scan both passed.

The run verifies only the exact commit above. It does not establish physical-device compatibility or performance, validate SAF behaviour across device-specific document providers, approve a model for production, or authorize integration into the production app.

## 14. Exact-head CI verification — run #1471

**Workflow:** Android CI, run [#1471](https://github.com/sudo-love-me/FORMA/actions/runs/52543157100)  
**Run ID:** `52543157100`  
**Verified head:** `43907edb26b74b9dd7308d9865fb843bb71f5c7a`  
**Branch:** `ai/llama-android-prototype`  
**Conclusion:** `success` (2026-12-29)

The workflow run's artifact metadata identifies the same exact head SHA. The following jobs passed:

- Build, unit tests, Android lint, instrumentation tests, emulator installation/launch and real offline llama.cpp inference.
- Dependency vulnerability review.
- OSV dependency vulnerability scan.

The dependency-review prerequisite job was skipped by configured event conditions; it is not represented as a passed review. The successful dependency vulnerability review and OSV scan are separate jobs.

Run #1471 supersedes #1470 for the current documentation head. It remains emulator-only evidence and does not establish physical-device compatibility/performance or production approval.

## 15. Physical-device inventory — partial

### Samsung Galaxy A07

| Field | Recorded value | Evidence status |
|---|---|---|
| Model identifier | `SM-A075F/DS` | Supplied by device owner |
| Android version | 17 | Supplied by device owner |
| One UI version | 9.0 | Supplied by device owner |
| Installed RAM | 4 GB | Supplied by device owner |
| Reported RAM usage | 60% at time of report | Snapshot only; not a free-memory measurement |
| Android API level | Not yet independently recorded | Pending |
| SoC / CPU | Not yet recorded | Pending |
| ABI | Not yet recorded | Pending |
| Free internal storage | Not yet recorded | Pending |
| Battery / thermal starting state | Not yet recorded | Pending |
| Physical inference test | Not run | Pending |

No serial number or other device-unique identifier is retained in this project record.

Android 17 is above the prototype's minSdk 33 requirement. Exact API level and ABI must still be recorded before interpreting compatibility results. The 4 GB RAM configuration makes this an entry-tier memory-pressure test. A 60% RAM-usage snapshot must not be converted into a guaranteed inference memory budget: Android's available-memory estimate, process PSS, native allocations and system reclaim behaviour must be measured at test time.

### Samsung Galaxy A33

Exact model, SoC, RAM, Android/API version, ABI and free storage remain unrecorded. Physical inference test not run.

## 16. Model shortlist and evaluation policy

The current Qwen3 0.6B Q4_K_M artifact remains the **baseline test fixture**, not a selected production model. Candidate comparisons are documented in [the model shortlist and device evaluation plan](24-local-ai-model-shortlist-and-device-evaluation.md).

The shortlist is research-only. No candidate may be bundled, automatically downloaded, redistributed, or used in production until exact artifact provenance, immutable revision, checksum, licence and redistribution terms have been reviewed. Model quality and memory suitability must be measured with the same FORMA benchmark fixtures and on the same physical devices.

**Next gate:** physical-device evaluation on the exact Galaxy A33 and A07 variants. For the A07, retain the current conservative preflight and record live available memory rather than assuming the reported 60% usage leaves sufficient headroom. Measure cold load, time-to-first-token, generation throughput, peak memory, cancellation latency, repeated load/unload, thermal/battery behaviour and low-storage/error recovery. Preserve the production minSdk 26 boundary; the prototype remains a separate API 33+ application.


## 12. Model-load progress and elapsed-time feedback

The prototype UI now displays an indeterminate horizontal progress indicator while llama.cpp loads a model and a monotonic elapsed-time counter updated every 250 ms. The counter is finalized with the measured duration on success, failure, or cancellation. It uses Android's elapsed-realtime clock rather than wall-clock time, so user clock changes do not distort the measurement. The progress indicator is hidden after the operation terminates.

The bar intentionally does not display a percentage. The pinned native load callback currently exposes a progress fraction only to its cancellation predicate; it is not bridged into the Kotlin/UI layer. Until that bridge is implemented and verified, an indeterminate indicator is more accurate than a fabricated percentage. Timer updates are owned by the Activity coroutine scope and are cancelled in the load operation's `finally` block; Activity destruction cancels the scope.


## 11. Follow-up cancellation and publication hardening — 30 December 2026

A focused review of the prototype's load/cancel path identified a recoverability defect: cancelling a model load could leave the Kotlin state in `ERROR`, even though the native loader had released its partial resources. The UI also reset the native cancellation flag inside the queued worker, allowing a very early user cancellation to be cleared before JNI began. A final cancellation window existed after native resources were allocated but before the native load returned.

The prototype branch now addresses these cases:

- Reset the native cancellation flag before dispatching the load task, so a user cancellation after the UI enters `LOADING` is not overwritten by the worker.
- Return a distinct `ModelLoadCancelledException` and restore `INITIALIZED` when native loading reports cancellation; the UI reports cancellation and allows a retry rather than trapping the session in `ERROR`.
- Queue native unload on the same serialized executor when the coroutine is cancelled after a successful native load, preventing a successfully loaded session from being stranded after the caller observes cancellation.
- Check the cancellation flag after sampler allocation and release all native resources before returning a cancelled result.
- Require `StandardCopyOption.ATOMIC_MOVE` for staged GGUF publication. If the private filesystem does not support atomic same-directory publication, staging fails closed and removes the partial file rather than silently falling back to a non-atomic move.
- Extend the emulator inference smoke flow to cancel during model loading, verify the runtime returns to a reloadable state, and then continue through actual inference, invalid-model recovery, generation cancellation, reload and unload.
- Extend ATP-024 to include physical-device model-load cancellation and retry.

These are prototype reliability controls only. They do not approve production runtime integration, model distribution, or a user-facing AI feature. Exact-head CI for the follow-up commit and physical-device validation remain required.


## Native lifecycle review correction — 1 January 2027

The final code review identified a close/load submission race in which a worker could pass the closed-state check, then enqueue its JNI operation after `close()` had already queued native destruction. The operation is now submitted while holding the same lifecycle lock used by `close()`, with cancellation reset performed under that lock. The executor queue therefore has only two safe outcomes: the native operation is queued before destruction, or a later submission is rejected after the closed flag is set.

A dependency-free `EngineOperationQueue` helper and self-test verify operation-before-destroy ordering and rejection after close. Model-load admission also rejects attempts from READY/GENERATING states while retaining the existing INITIALIZED/ERROR recovery path. The helper and native lifecycle changes passed Android CI #1836 on exact head `621af5ab28f96ba8d99d4df86bc6e05463e1514a`.

This remains an isolated evaluation prototype. It does not change FORMA's production architecture, enable network access, or approve production inference. Physical Galaxy A07/A33 acceptance remains outstanding.
