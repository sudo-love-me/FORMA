package org.forma.prototype.android

import org.forma.prototype.NativeCancellationGate

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.RejectedExecutionException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Single-session, CPU-only prototype adapter. All blocking native work is serialized on one
 * executor. Cancellation is signalled through an atomic native flag, including while JNI is busy.
 */
class LocalInferenceEngine(private val privateModelDirectory: File) : Closeable {
    enum class State { INITIALIZED, LOADING, READY, GENERATING, CANCELLING, ERROR, CLOSED }

    private val executor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "forma-local-inference").apply { isDaemon = true }
    }
    private val dispatcher: CoroutineDispatcher = executor.asCoroutineDispatcher()
    private val operationMutex = Mutex()
    private val nativeHandleLock = Any()
    private val mutableState = MutableStateFlow(State.INITIALIZED)
    private var activeNativeOperationCancellation: NativeCancellationGate? = null
    val state: StateFlow<State> = mutableState.asStateFlow()

    @Volatile private var closed = false
    @Volatile private var qwen3NoThinking = false
    private val handle: Long

    init {
        System.loadLibrary("forma_llama")
        handle = nativeCreate()
        check(handle != 0L) { "Native inference runtime could not be initialized." }
    }

    suspend fun loadModel(modelFile: File, architecture: String) = operationMutex.withLock {
        checkOpen()
        require(modelFile.isFile && modelFile.canRead()) { "The staged model file is unavailable." }
        require(!java.nio.file.Files.isSymbolicLink(modelFile.toPath())) { "Symbolic-link model paths are not accepted." }
        require(modelFile.length() in 24L..MAX_MODEL_BYTES) { "The model file is outside the supported size range." }
        val canonicalRoot = privateModelDirectory.canonicalFile
        val canonicalFile = modelFile.canonicalFile
        require(canonicalFile.parentFile == canonicalRoot) { "Model files must be staged directly in the app-private prototype directory." }
        require(architecture.isNotBlank() && architecture.length <= MAX_ARCHITECTURE_LENGTH) {
            "Model architecture metadata is outside supported bounds."
        }
        val canonicalPath = canonicalFile.path
        val currentState = mutableState.value
        check(currentState == State.INITIALIZED || currentState == State.ERROR) {
            "Unload the current model before loading another."
        }
        val cancellationGate = NativeCancellationGate()
        check(transitionState(currentState, State.LOADING) {
            qwen3NoThinking = false
            activeNativeOperationCancellation = cancellationGate
        }) { "Inference engine is closed or its state changed." }
        try {
            val result = runCancellableNative(cancellationGate) { nativeLoad(handle, canonicalPath) }
            if (result == RESULT_CANCELLED || cancellationGate.isCancellationRequested()) {
                throw ModelLoadCancelledException()
            }
            if (result != RESULT_OK) throw NativeInferenceException(result)
            val transitionedToReady = transitionState(State.LOADING, State.READY) {
                if (cancellationGate.isCancellationRequested()) throw ModelLoadCancelledException()
                qwen3NoThinking = architecture.equals("qwen3", ignoreCase = true)
            }
            if (!transitionedToReady) {
                if (cancellationGate.isCancellationRequested()) throw ModelLoadCancelledException()
                throw IllegalStateException("Inference engine closed or changed state while the model was loading.")
            }
        } catch (failure: Throwable) {
            val safelyCancelled = failure is CancellationException ||
                failure is ModelLoadCancelledException
            val cleanupSucceeded = if (failure is ModelLoadCancelledException) {
                unloadNativeSafely()
            } else {
                true
            }
            transitionState(null, if (safelyCancelled && cleanupSucceeded) State.INITIALIZED else State.ERROR)
            if (!cleanupSucceeded) throw NativeInferenceException(RESULT_CLEANUP_FAILED)
            throw failure
        } finally {
            synchronized(nativeHandleLock) {
                if (activeNativeOperationCancellation === cancellationGate) {
                    activeNativeOperationCancellation = null
                }
            }
        }
    }

    fun generate(prompt: String, maximumTokens: Int = MAX_OUTPUT_TOKENS): Flow<String> {
        require(prompt.isNotBlank()) { "Enter a non-empty prompt." }
        require(maximumTokens in 1..MAX_OUTPUT_TOKENS) { "Output token limit is outside the supported range." }
        require(prompt.length <= MAX_PROMPT_BYTES) { "Prompt exceeds the supported character limit." }
        val promptBytes = prompt.toByteArray(StandardCharsets.UTF_8)
        require(promptBytes.isNotEmpty() && promptBytes.size <= MAX_PROMPT_BYTES) {
            "Prompt exceeds the supported byte limit."
        }

        return callbackFlow {
            operationMutex.withLock {
                checkOpen()
                val cancellationGate = NativeCancellationGate()
                check(transitionState(State.READY, State.GENERATING) {
                    activeNativeOperationCancellation = cancellationGate
                }) {
                    "Load a model before generating a response."
                }

                var terminalState = State.READY
                val worker = launch(dispatcher) {
                    try {
                        val mayStart = synchronized(nativeHandleLock) {
                            !closed && cancellationGate.resetBeforeStart(
                                { nativeResetCancellation(handle) },
                                { nativeCancel(handle) }
                            )
                        }
                        if (!mayStart) {
                            terminalState = State.READY
                            this@callbackFlow.close(GenerationCancelledException())
                            return@launch
                        }
                        val generatedBytes = ByteArrayOutputStream()
                        var generatedByteCount = 0
                        val result = nativeGenerate(
                            handle,
                            promptBytes,
                            maximumTokens,
                            qwen3NoThinking,
                            TokenCallback { bytes ->
                                if (bytes.isNotEmpty()) {
                                    check(bytes.size <= MAX_OUTPUT_BYTES - generatedByteCount) {
                                        "Native output exceeded the Kotlin safety limit."
                                    }
                                    generatedBytes.write(bytes)
                                    generatedByteCount += bytes.size
                                }
                            }
                        )
                        if (result == RESULT_OK || result == RESULT_OUTPUT_LIMIT) {
                            val rawOutput = String(generatedBytes.toByteArray(), StandardCharsets.UTF_8)
                            val userFacingOutput = if (qwen3NoThinking) {
                                org.forma.prototype.Qwen3OutputFilter.filter(rawOutput)
                            } else {
                                rawOutput.trim()
                            }
                            if (userFacingOutput.isBlank()) {
                                unloadNativeSafely()
                                terminalState = State.ERROR
                                this@callbackFlow.close(NativeInferenceException(RESULT_NO_USER_FACING_OUTPUT))
                                return@launch
                            }
                            val sent = trySend(userFacingOutput)
                            if (sent.isFailure) requestNativeCancellation()
                        }
                        when (result) {
                            RESULT_OK -> this@callbackFlow.close()
                            RESULT_CANCELLED -> {
                                val unloaded = unloadNativeSafely()
                                terminalState = if (unloaded) State.INITIALIZED else State.ERROR
                                if (unloaded) this@callbackFlow.close(GenerationCancelledException()) else this@callbackFlow.close(NativeInferenceException(RESULT_CLEANUP_FAILED))
                            }
                            else -> {
                                unloadNativeSafely()
                                terminalState = State.ERROR
                                this@callbackFlow.close(NativeInferenceException(result))
                            }
                        }
                    } catch (failure: Throwable) {
                        unloadNativeSafely()
                        terminalState = State.ERROR
                        this@callbackFlow.close(failure)
                    }
                }

                try {
                    awaitClose {
                        cancellationGate.requestCancellation()
                        requestNativeCancellation()
                    }
                } finally {
                    withContext(NonCancellable) {
                        cancellationGate.requestCancellation()
                        requestNativeCancellation()
                        worker.join()
                        synchronized(nativeHandleLock) {
                            if (activeNativeOperationCancellation === cancellationGate) {
                                activeNativeOperationCancellation = null
                            }
                        }
                        transitionState(null, terminalState)
                    }
                }
            }
        }.buffer(MAX_OUTPUT_TOKENS)
    }

    fun cancelGeneration() {
        synchronized(nativeHandleLock) {
            if (closed) return
            val current = mutableState.value
            if (current == State.LOADING || current == State.GENERATING) {
                activeNativeOperationCancellation?.requestCancellation()
                mutableState.value = State.CANCELLING
                nativeCancel(handle)
            }
        }
    }

    suspend fun unloadModel() = operationMutex.withLock {
        if (closed) return@withLock
        requestNativeCancellation()
        val result = withContext(dispatcher) {
            synchronized(nativeHandleLock) {
                check(!closed) { "Inference engine is closed." }
                nativeUnload(handle)
            }
        }
        if (result != RESULT_OK) {
            transitionState(null, State.ERROR)
            throw NativeInferenceException(result)
        }
        transitionState(null, State.INITIALIZED)
    }

    private suspend fun runCancellableNative(
        cancellationGate: NativeCancellationGate,
        operation: () -> Int
    ): Int = suspendCancellableCoroutine { continuation ->
        val operationSucceeded = java.util.concurrent.atomic.AtomicBoolean(false)
        try {
            // The gate prevents a cancellation requested while LOADING is queued from
            // being erased by the native reset immediately before JNI starts.
            val future: Future<*> = org.forma.prototype.EngineOperationQueue.submitBeforeClose(
                nativeHandleLock,
                { closed },
                executor,
                { }
            ) {
                try {
                    // Reset only on the single native worker, immediately before the load.
                    // Resetting from the submitting thread could clear cancellation while a
                    // previously cancelled native call is still unwinding on this executor.
                    val mayStart = synchronized(nativeHandleLock) {
                        !closed && cancellationGate.resetBeforeStart(
                            { nativeResetCancellation(handle) },
                            { nativeCancel(handle) }
                        )
                    }
                    val result = if (mayStart) operation() else RESULT_CANCELLED
                    if (result == RESULT_OK) {
                        operationSucceeded.set(true)
                    }
                    if (continuation.isActive) continuation.resume(result)
                } catch (failure: Throwable) {
                    if (continuation.isActive) continuation.resumeWithException(failure)
                }
            }
            continuation.invokeOnCancellation {
                cancellationGate.requestCancellation()
                requestNativeCancellation()

                    // A native load can finish successfully just as its caller is cancelled.
                    // Queue cleanup on the same single-thread executor so it runs only after
                    // the in-flight JNI operation has returned and released its native mutex.
                    // This closes the narrow race where Kotlin observes cancellation while
                    // llama.cpp has already published a loaded model.
                    try {
                        executor.execute {
                            if (operationSucceeded.get()) {
                                synchronized(nativeHandleLock) {
                                    if (!closed && nativeUnload(handle) != RESULT_OK) {
                                        mutableState.value = State.ERROR
                                    }
                                }
                            }
                        }
                    } catch (_: RejectedExecutionException) {
                        // close() queues nativeDestroy on this executor; destruction owns
                        // final resource cleanup if the executor is already shutting down.
                    }
                    future.cancel(true)
                }
            } catch (closedFailure: IllegalStateException) {
                continuation.resumeWithException(closedFailure)
            } catch (rejected: RejectedExecutionException) {
                continuation.resumeWithException(IllegalStateException("Native worker is unavailable.", rejected))
            }
        }

    private fun requestNativeCancellation() {
        synchronized(nativeHandleLock) {
            if (!closed) nativeCancel(handle)
        }
    }

    private fun unloadNativeSafely(): Boolean = try {
        synchronized(nativeHandleLock) {
            if (closed) false else nativeUnload(handle) == RESULT_OK
        }
    } catch (_: Throwable) {
        false
    }

    private fun transitionState(
        expected: State?,
        next: State,
        beforePublish: (() -> Unit)? = null
    ): Boolean = synchronized(nativeHandleLock) {
        val expectedMatches = expected == null || mutableState.value == expected
        if (!org.forma.prototype.EngineStateTransitionPolicy.canPublish(closed, expectedMatches)) {
            false
        } else {
            beforePublish?.invoke()
            mutableState.value = next
            true
        }
    }

    private fun checkOpen() {
        check(!closed && handle != 0L) { "Inference engine is closed." }
    }

    override fun close() {
        synchronized(nativeHandleLock) {
            if (closed) return
            closed = true
            mutableState.value = State.CLOSED
            // Cancellation is direct so an active JNI call can observe it.
            nativeCancel(handle)
            try {
                // The single-thread executor queues destruction after any active native call.
                // New native operations check closed before entering JNI.
                executor.execute { nativeDestroy(handle) }
            } catch (_: RejectedExecutionException) {
                // The executor is shut down only by this close path; retain a safe failure guard.
            }
        }
        dispatcher.let { (it as? java.io.Closeable)?.close() }
    }

    private fun interface TokenCallback {
        fun onToken(bytes: ByteArray)
    }

    private external fun nativeCreate(): Long
    private external fun nativeResetCancellation(handle: Long)
    private external fun nativeLoad(handle: Long, modelPath: String): Int
    private external fun nativeGenerate(
        handle: Long,
        promptBytes: ByteArray,
        maximumTokens: Int,
        qwen3NoThinking: Boolean,
        callback: TokenCallback
    ): Int
    private external fun nativeCancel(handle: Long)
    private external fun nativeUnload(handle: Long): Int
    private external fun nativeDestroy(handle: Long)

    class GenerationCancelledException : IllegalStateException("Generation was cancelled.")

    class ModelLoadCancelledException : IllegalStateException("Model loading was cancelled.")

    class NativeInferenceException(val resultCode: Int) :
        IllegalStateException("Local inference failed safely (code $resultCode).")

    companion object {
        const val MAX_MODEL_BYTES = 1_500_000_000L
        const val MAX_PROMPT_BYTES = 8 * 1024
        const val MAX_OUTPUT_TOKENS = 128
        private const val MAX_OUTPUT_BYTES = 16 * 1024
        private const val MAX_ARCHITECTURE_LENGTH = 128
        private const val RESULT_OK = 0
        private const val RESULT_CANCELLED = 4
        private const val RESULT_CLEANUP_FAILED = 10
        private const val RESULT_NO_USER_FACING_OUTPUT = 9
        private const val RESULT_OUTPUT_LIMIT = 6
    }
}
