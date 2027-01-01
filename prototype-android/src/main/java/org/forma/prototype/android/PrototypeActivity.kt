package org.forma.prototype.android

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.forma.prototype.BoundedModelStager
import org.forma.prototype.GgufMetadataReader
import java.io.IOException
import java.io.File
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Path
import java.time.ZonedDateTime
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** Standalone, explicit-import CPU inference demonstrator. No network permission is required. */
class PrototypeActivity : Activity() {
    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val destroyed = AtomicBoolean(false)
    private val activeInput = AtomicReference<InputStream?>(null)
    private var engine: LocalInferenceEngine? = null
    private var selectedModel: Path? = null
    private var importingModel = false
    private var manualBusy = false

    private lateinit var status: TextView
    private lateinit var modelButton: Button
    private lateinit var loadButton: Button
    private lateinit var unloadButton: Button
    private lateinit var switchModelButton: Button
    private lateinit var loadProgress: android.widget.ProgressBar
    private lateinit var loadTimer: TextView
    private lateinit var generateButton: Button
    private lateinit var cancelButton: Button
    private lateinit var promptInput: EditText
    private lateinit var output: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        engine = try {
            LocalInferenceEngine(File(filesDir, "prototype-models"))
        } catch (_: Exception) {
            null
        } catch (_: UnsatisfiedLinkError) {
            null
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(TextView(this).apply {
            text = "FORMA Local AI Prototype"
            textSize = 24f
        })
        content.addView(TextView(this).apply {
            text = "Offline CPU inference experiment. Select a local GGUF model, load it explicitly, then submit a short prompt. Model loading can consume substantial RAM and may fail on lower-memory devices."
            textSize = 15f
        })

        modelButton = Button(this).apply {
            text = "Choose local GGUF model"
            setOnClickListener { openModelPicker() }
        }
        content.addView(modelButton)

        loadButton = Button(this).apply {
            text = "Load model into memory"
            isEnabled = false
            setOnClickListener { loadSelectedModel() }
        }
        content.addView(loadButton)

        unloadButton = Button(this).apply {
            text = "Unload model from memory"
            isEnabled = false
            setOnClickListener { unloadSelectedModel() }
        }
        content.addView(unloadButton)

        switchModelButton = Button(this).apply {
            text = "Switch model"
            isEnabled = false
            setOnClickListener { openModelPicker() }
        }
        content.addView(switchModelButton)

        loadProgress = android.widget.ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            isIndeterminate = true
            visibility = android.view.View.GONE
            contentDescription = "Model loading progress"
        }
        content.addView(loadProgress)

        loadTimer = TextView(this).apply {
            text = "Load time: 00:00"
            visibility = android.view.View.GONE
            textSize = 14f
        }
        content.addView(loadTimer)

        promptInput = EditText(this).apply {
            hint = "Enter a short prompt (maximum 7 KiB plus device clock context)"
            minLines = 2
            maxLines = 5
            isEnabled = false
        }
        content.addView(promptInput)

        generateButton = Button(this).apply {
            text = "Generate offline response"
            isEnabled = false
            setOnClickListener { generateResponse() }
        }
        content.addView(generateButton)

        cancelButton = Button(this).apply {
            text = "Cancel native operation"
            isEnabled = false
            setOnClickListener { engine?.cancelGeneration(); status.text = "Cancellation requested." }
        }
        content.addView(cancelButton)

        status = TextView(this).apply {
            text = if (engine == null) "Native runtime could not initialize. Reinstall the prototype after checking device ABI support.\nDiagnostic build: $DIAGNOSTIC_BUILD_ID" else "No model selected. Diagnostic build: $DIAGNOSTIC_BUILD_ID"
            textSize = 14f
        }
        content.addView(status)
        if (engine != null) Log.i("FORMA_AI_PROTOTYPE", "Native runtime initialized")

        output = TextView(this).apply {
            text = "Generated output appears here. Prompts and responses are not saved or logged."
            textSize = 16f
            setTextIsSelectable(true)
        }
        content.addView(output)

        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        setContentView(root)

        // The runtime state is updated from the native-operation coroutine. Observe it
        // on the main thread so controls reflect LOADING/GENERATING immediately.
        engine?.state?.let { runtimeState ->
            activityScope.launch {
                runtimeState.collect {
                    refreshControls()
                }
            }
        }

        refreshControls()
        runCiInferenceSmokeIfRequested()
    }

    /** Debug-build-only CI hook. It accepts one fixed filename inside app-private storage. */
    private fun runCiInferenceSmokeIfRequested() {
        if ((applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) == 0) return
        val requestedName = intent.getStringExtra(EXTRA_SMOKE_MODEL_NAME) ?: return
        if (requestedName != SMOKE_MODEL_FILENAME) return
        val prompt = intent.getStringExtra(EXTRA_SMOKE_PROMPT) ?: return
        val inference = engine ?: return
        val modelDirectory = File(filesDir, "prototype-models")
        val modelFile = File(modelDirectory, requestedName)

        setBusy(true)
        status.text = "Running an isolated offline inference smoke test…"
        output.text = ""
        activityScope.launch {
            var smokeStage = "preflight"
            try {
                smokeStage = "metadata"
                val canonicalRoot = modelDirectory.canonicalFile
                val canonicalModel = modelFile.canonicalFile
                require(canonicalModel.parentFile == canonicalRoot) {
                    "Smoke model must be a direct child of the private model directory."
                }
                require(!Files.isSymbolicLink(modelFile.toPath()) && Files.isRegularFile(canonicalModel.toPath())) {
                    "Smoke model must be a regular, non-symbolic-link file."
                }
                val modelSize = Files.size(canonicalModel.toPath())
                require(modelSize in 24L..MAX_MODEL_BYTES) { "Smoke model size is outside supported bounds." }
                val metadata = withContext(Dispatchers.IO) { GgufMetadataReader().read(canonicalModel.toPath()) }
                require(metadata.architecture() == "qwen3") { "Smoke model architecture is not the pinned Qwen3 test architecture." }

                val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
                val memory = ActivityManager.MemoryInfo()
                manager.getMemoryInfo(memory)
                require(memory.availMem >= modelSize + MIN_LOAD_HEADROOM_BYTES) {
                    "Insufficient memory headroom for the smoke model."
                }

                // Exercise cancellation during native model loading, not only during
                // token generation. The runtime must return to INITIALIZED and remain reloadable.
                smokeStage = "cancel-load"
                var loadCancellationRequested = false
                var loadCancellationObserved = false
                val loadCancellationWatcher = launch {
                    while (isActive && inference.state.value != LocalInferenceEngine.State.LOADING) {
                        delay(1L)
                    }
                    if (inference.state.value == LocalInferenceEngine.State.LOADING) {
                        delay(25L)
                        if (inference.state.value == LocalInferenceEngine.State.LOADING) {
                            loadCancellationRequested = true
                            inference.cancelGeneration()
                        }
                    }
                }
                try {
                    inference.loadModel(canonicalModel, metadata.architecture())
                } catch (_: LocalInferenceEngine.ModelLoadCancelledException) {
                    loadCancellationObserved = true
                } finally {
                    loadCancellationWatcher.cancel()
                    loadCancellationWatcher.join()
                }
                check(loadCancellationRequested && loadCancellationObserved &&
                        inference.state.value == LocalInferenceEngine.State.INITIALIZED) {
                    "Native model-load cancellation did not return the runtime to a reloadable state."
                }

                smokeStage = "load-model"
                inference.loadModel(canonicalModel, metadata.architecture())
                promptInput.setText(prompt)
                smokeStage = "generate"
                var outputChunks = 0
                inference.generate(prompt, maximumTokens = SMOKE_OUTPUT_TOKENS).collect { piece ->
                    if (piece.isNotEmpty()) {
                        outputChunks++
                        output.append(piece)
                    }
                }
                check(outputChunks > 0 && output.text.isNotBlank()) {
                    "The native runtime returned no generated text."
                }

                // Verify that a rejected native model load releases partial resources and
                // does not poison the session for a subsequent valid load.
                smokeStage = "unload-model"
                inference.unloadModel()
                val invalidModel = modelDirectory.toPath().resolve("invalid-recovery-test.gguf")
                try {
                    Files.write(invalidModel, byteArrayOf(
                        0x47, 0x47, 0x55, 0x46, 0x03, 0x00, 0x00, 0x00,
                        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
                        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00
                    ))
                    var invalidLoadRejected = false
                    try {
                        smokeStage = "invalid-load-recovery"
                        inference.loadModel(invalidModel.toFile(), metadata.architecture())
                    } catch (expected: LocalInferenceEngine.NativeInferenceException) {
                        invalidLoadRejected = true
                    }
                    check(invalidLoadRejected) { "The native runtime accepted a deliberately invalid GGUF fixture." }
                } finally {
                    Files.deleteIfExists(invalidModel)
                }

                // Reload the valid model after the failed load and prove the session recovers.
                smokeStage = "reload-model"
                inference.loadModel(canonicalModel, metadata.architecture())
                smokeStage = "cancellation"
                var cancellationRequested = false
                var cancellationObserved = false
                val cancellationJob = launch {
                    delay(50L)
                    if (inference.state.value == LocalInferenceEngine.State.GENERATING) {
                        cancellationRequested = true
                        inference.cancelGeneration()
                    }
                }
                try {
                    inference.generate(
                        "Write a detailed explanation of why automated tests are important.",
                        maximumTokens = LocalInferenceEngine.MAX_OUTPUT_TOKENS
                    ).collect { }
                } catch (_: LocalInferenceEngine.GenerationCancelledException) {
                    cancellationObserved = true
                } finally {
                    cancellationJob.cancel()
                }
                check(cancellationRequested && cancellationObserved
                        && inference.state.value == LocalInferenceEngine.State.INITIALIZED) {
                    "Native generation cancellation did not unload the interrupted session safely."
                }

                // A second valid load and completed generation proves recovery after cancellation.
                inference.loadModel(canonicalModel, metadata.architecture())
                output.text = ""
                var recoveryChunks = 0
                inference.generate(prompt, maximumTokens = SMOKE_OUTPUT_TOKENS).collect { piece ->
                    if (piece.isNotEmpty()) {
                        recoveryChunks++
                        output.append(piece)
                    }
                }
                check(recoveryChunks > 0 && output.text.isNotBlank()) {
                    "The runtime did not recover after cancellation."
                }
                inference.unloadModel()
                check(inference.state.value == LocalInferenceEngine.State.INITIALIZED) {
                    "Explicit unload did not return the runtime to its initialized state."
                }

                status.text = "Offline inference, cancellation, reload and failure-recovery smoke passed."
                Log.i(TAG, "Offline inference and lifecycle smoke passed; initial_chunks=$outputChunks recovery_chunks=$recoveryChunks")
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                status.text = "Offline inference smoke failed. Check the CI diagnostic log."
                val nativeResultCode = (failure as? LocalInferenceEngine.NativeInferenceException)
                    ?.resultCode?.toString() ?: "not_applicable"
                Log.e(
                    TAG,
                    "Offline inference smoke failed; stage=$smokeStage; " +
                        "failure_type=${failure.javaClass.simpleName}; " +
                        "native_result_code=$nativeResultCode; engine_state=${inference.state.value}"
                )
            } finally {
                setBusy(false)
                if (!destroyed.get()) refreshControls()
            }
        }
    }

    private fun openModelPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_LOCAL_ONLY, true)
        }
        try {
            startActivityForResult(intent, REQUEST_MODEL)
        } catch (_: RuntimeException) {
            status.text = "The system document picker is unavailable."
        }
    }

    @Deprecated("Uses the platform document picker result for this isolated prototype.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_MODEL || resultCode != RESULT_OK || data?.data == null) return
        val uri = data.data ?: return
        importingModel = true
        refreshControls()
        status.text = "Importing and validating the selected file…"
        activityScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { importModel(uri) }
                val inference = engine ?: throw IllegalStateException("Native runtime is unavailable.")
                if (inference.state.value == LocalInferenceEngine.State.READY) {
                    inference.unloadModel()
                }
                selectedModel = result.first
                promptInput.setText("")
                output.text = "Generated output appears here. Prompts and responses are not saved or logged."
                status.text = result.second
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                val metadataFailure = findMetadataImportException(failure)
                if (metadataFailure != null) {
                    Log.w(TAG, "GGUF metadata validation failed; size_bytes=${metadataFailure.sizeBytes}; sha256_match=${metadataFailure.matchesPinnedArtifact}")
                    status.text = metadataFailure.safeDiagnostic
                } else {
                    val category = classifyImportFailure(failure)
                    val reason = safeImportFailureReason(failure)
                    Log.w(TAG, "Model import failed; category=$category; exception_type=${failure.javaClass.simpleName}")
                    status.text = importFailureMessage(category) +
                        "\nDiagnostic build: $DIAGNOSTIC_BUILD_ID" +
                        "\nFailure type: ${failure.javaClass.simpleName}" +
                        "\nSafe diagnostic: $reason"
                }
            } finally {
                importingModel = false
                if (!destroyed.get()) refreshControls()
            }
        }
    }

    private class MetadataImportException(
        val sizeBytes: Long,
        val sha256: String,
        val matchesPinnedArtifact: Boolean,
        val safeDiagnostic: String,
        cause: Throwable
    ) : IOException("GGUF metadata validation failed.", cause)

    /** Parser messages are fixed internal diagnostics; never include file/provider data. */
    private fun safeParserReason(failure: IOException): String {
        val allowed = setOf(
            "GGUF metadata is truncated.",
            "GGUF metadata exceeds the inspection or file bounds.",
            "GGUF metadata contains an empty or duplicate key.",
            "GGUF metadata contains invalid UTF-8.",
            "GGUF metadata array exceeds supported bounds.",
            "GGUF string exceeds supported bounds.",
            "GGUF metadata value type is unsupported.",
            "GGUF architecture metadata is missing.",
            "GGUF context length is invalid.",
            "GGUF context length has an invalid type.",
            "GGUF boolean value is invalid.",
            "GGUF unsigned integer exceeds supported range."
        )
        var current: Throwable? = failure
        while (current != null) {
            val message = current.message
            if (message != null && allowed.contains(message)) return message
            current = current.cause
        }
        return "The parser rejected a metadata field or value (specific reason unavailable)."
    }

    private enum class ImportFailureCategory {
        FILE_ACCESS, STORAGE_FULL, SIZE_LIMIT, INVALID_HEADER, UNSUPPORTED_VERSION,
        SPLIT_MODEL, TRUNCATED_METADATA, INVALID_METADATA, IO_FAILURE
    }

    /** Finds wrapped metadata failures without relying on coroutine exception-wrapper behaviour. */
    private fun findMetadataImportException(failure: Throwable): MetadataImportException? {
        var current: Throwable? = failure
        var depth = 0
        while (current != null && depth++ < MAX_CAUSE_DEPTH) {
            if (current is MetadataImportException) return current
            current = current.cause
        }
        return null
    }

    /** Only fixed, reviewed messages are eligible for display; provider messages remain private. */
    private fun safeImportFailureReason(failure: Throwable): String {
        val allowed = setOf(
            "Selected document cannot be opened.",
            "Access to the selected document was denied.",
            "Access to private model storage was denied.",
            "Private model storage denied: directory creation.",
            "Private model storage denied: temporary file creation.",
            "Private model storage denied: temporary file opening.",
            "Private model storage denied: model write.",
            "Private model storage denied: atomic publication.",
            "Private model storage denied: temporary cleanup after publication.",
            "Private model storage denied: temporary cleanup.",
            "Import cancelled.",
            "Model file exceeds the configured size limit.",
            "Selected file is not a valid GGUF header.",
            "GGUF version is not supported by this prototype.",
            "Existing model artifact failed integrity verification.",
            "Model file is unavailable.",
            "Model file size is outside supported bounds.",
            "GGUF magic is invalid.",
            "GGUF version is unsupported.",
            "GGUF header counts exceed supported bounds.",
            "GGUF metadata is truncated.",
            "GGUF metadata exceeds the inspection or file bounds.",
            "GGUF metadata contains an empty or duplicate key.",
            "GGUF metadata contains invalid UTF-8.",
            "GGUF metadata array exceeds supported bounds.",
            "GGUF string exceeds supported bounds.",
            "GGUF metadata value type is unsupported.",
            "GGUF architecture metadata is missing.",
            "GGUF context length is invalid.",
            "GGUF context length has an invalid type.",
            "GGUF boolean value is invalid.",
            "GGUF unsigned integer exceeds supported range.",
            "Split GGUF models are not supported by this prototype."
        )
        var current: Throwable? = failure
        var depth = 0
        while (current != null && depth++ < MAX_CAUSE_DEPTH) {
            val message = current.message
            if (message != null && allowed.contains(message)) return message
            current = current.cause
        }
        return "No whitelisted local failure reason was available."
    }

    /** Maps the entire cause chain; wrappers must not collapse a parser error into a generic one. */
    private fun classifyImportFailure(failure: Throwable): ImportFailureCategory {
        var current: Throwable? = failure
        var depth = 0
        while (current != null && depth++ < MAX_CAUSE_DEPTH) {
            if (current is SecurityException || current is java.io.FileNotFoundException) {
                return ImportFailureCategory.FILE_ACCESS
            }
            if (current is java.nio.file.FileSystemException) {
                val reason = current.reason.orEmpty().lowercase()
                if (reason.contains("no space") || reason.contains("enospc") || reason.contains("quota")) {
                    return ImportFailureCategory.STORAGE_FULL
                }
            }
            if (current is java.nio.file.AccessDeniedException) {
                return ImportFailureCategory.FILE_ACCESS
            }
            val message = current.message.orEmpty().lowercase()
            when {
                message.contains("exceeds the configured size limit") -> return ImportFailureCategory.SIZE_LIMIT
                message.contains("not a valid gguf header") || message.contains("gguf magic is invalid") ->
                    return ImportFailureCategory.INVALID_HEADER
                message.contains("version is not supported") || message.contains("version is unsupported") ->
                    return ImportFailureCategory.UNSUPPORTED_VERSION
                message.contains("split gguf") -> return ImportFailureCategory.SPLIT_MODEL
                message.contains("truncated") || current is java.io.EOFException ->
                    return ImportFailureCategory.TRUNCATED_METADATA
                message.contains("metadata") || message.contains("gguf") ||
                    message.contains("array") || message.contains("string") ->
                    return ImportFailureCategory.INVALID_METADATA
            }
            current = current.cause
        }
        return if (failure is IOException) ImportFailureCategory.IO_FAILURE
            else ImportFailureCategory.FILE_ACCESS
    }

    private fun importFailureMessage(category: ImportFailureCategory): String = when (category) {
        ImportFailureCategory.FILE_ACCESS ->
            "The selected file could not be read. Reopen it from My Files and try again."
        ImportFailureCategory.STORAGE_FULL ->
            "There is not enough free internal storage to import this model. Free space and retry."
        ImportFailureCategory.SIZE_LIMIT ->
            "This model exceeds the prototype's 1.5 GB import limit. Choose a smaller single-file GGUF."
        ImportFailureCategory.INVALID_HEADER ->
            "The selected file does not contain a valid GGUF header. It may be an incomplete download or a different file type."
        ImportFailureCategory.UNSUPPORTED_VERSION ->
            "This GGUF version is not supported by the prototype."
        ImportFailureCategory.SPLIT_MODEL ->
            "This is a split GGUF model. The prototype currently accepts single-file GGUF models only."
        ImportFailureCategory.TRUNCATED_METADATA ->
            "The GGUF metadata ended unexpectedly. The file may be incomplete or damaged; verify its size and SHA-256."
        ImportFailureCategory.INVALID_METADATA ->
            "The GGUF metadata is malformed or exceeds the prototype's safety limits. This model cannot be imported."
        ImportFailureCategory.IO_FAILURE ->
            "The file could not be copied into private app storage. Check storage availability and the document provider, then retry."
    }

    private fun importModel(uri: Uri): Pair<Path, String> {
        val input: InputStream = try {
            contentResolver.openInputStream(uri)
                ?: throw IOException("Selected document cannot be opened.")
        } catch (denied: java.nio.file.AccessDeniedException) {
            throw IOException("Access to the selected document was denied.", denied)
        } catch (denied: SecurityException) {
            throw IOException("Access to the selected document was denied.", denied)
        }
        activeInput.set(input)
        try {
            if (destroyed.get()) throw IOException("Import cancelled.")
            input.use { source ->
            val modelDirectory = filesDir.toPath().resolve("prototype-models")
            val artifact = try {
                BoundedModelStager(MAX_MODEL_BYTES).stage(source, modelDirectory)
            } catch (denied: java.nio.file.AccessDeniedException) {
                throw IOException("Access to private model storage was denied.", denied)
            } catch (denied: SecurityException) {
                throw IOException("Access to private model storage was denied.", denied)
            }
            try {
                val metadata = try {
                    GgufMetadataReader().read(artifact.path())
                } catch (failure: IOException) {
                    val matchesPinned = artifact.sha256().equals(PINNED_QWEN_SHA256, ignoreCase = true)
                    val reason = safeParserReason(failure)
                    throw MetadataImportException(
                        artifact.sizeBytes(),
                        artifact.sha256(),
                        matchesPinned,
                        "GGUF metadata validation failed: $reason\n" +
                            "Staged file size: ${artifact.sizeBytes()} bytes\n" +
                            "Staged SHA-256: ${artifact.sha256()}\n" +
                            "Pinned Qwen3 checksum: ${if (matchesPinned) "MATCH" else "NO MATCH"}\n" +
                            "The staged file was rejected and will not be loaded.",
                        failure
                    )
                }
                val info = "Imported model metadata\nArchitecture: ${safeDisplay(metadata.architecture())}\nName: ${safeDisplay(metadata.name())}\nGGUF: ${metadata.version()}\nTensors: ${metadata.tensorCount()}\nFile size: ${artifact.sizeBytes()} bytes\nSHA-256: ${artifact.sha256()}\n\nMetadata inspection is not full tensor validation."
                return artifact.path() to info
            } catch (failure: Exception) {
                try { Files.deleteIfExists(artifact.path()) } catch (_: IOException) { }
                throw failure
            }
            }
        } finally {
            activeInput.compareAndSet(input, null)
        }
    }

    private fun loadSelectedModel() {
        val path = selectedModel ?: return
        val inference = engine ?: return
        if (inference.state.value != LocalInferenceEngine.State.INITIALIZED) {
            status.text = "The runtime is not in a safe state for loading. Close and reopen the prototype."
            refreshControls()
            return
        }
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)
        val requiredHeadroom = try {
            Files.size(path) + MIN_LOAD_HEADROOM_BYTES
        } catch (_: IOException) {
            status.text = "The staged model file is no longer available. Import it again."
            return
        }
        if (memory.availMem < requiredHeadroom) {
            val availableMiB = memory.availMem / (1024L * 1024L)
            val requiredMiB = (requiredHeadroom + 1024L * 1024L - 1L) / (1024L * 1024L)
            status.text = "Insufficient currently available memory for this model and the prototype's minimum headroom.\nAvailable now: ${availableMiB} MiB; preflight requirement: ${requiredMiB} MiB.\nThe model is not loaded. Close other apps or wait for Android to reclaim memory, then retry."
            return
        }

        setBusy(true)
        val loadStartedAt = android.os.SystemClock.elapsedRealtime()
        loadProgress.visibility = android.view.View.VISIBLE
        loadTimer.visibility = android.view.View.VISIBLE
        loadTimer.text = "Load time: 00:00"
        status.text = "Loading model. Progress is indeterminate while the native runtime loads tensors."
        activityScope.launch {
            val timerJob = launch {
                while (isActive) {
                    val elapsed = android.os.SystemClock.elapsedRealtime() - loadStartedAt
                    loadTimer.text = "Load time: ${formatElapsedTime(elapsed)}"
                    delay(250L)
                }
            }
            try {
                val metadata = withContext(Dispatchers.IO) { GgufMetadataReader().read(path) }
                inference.loadModel(path.toFile(), metadata.architecture())
                val elapsed = android.os.SystemClock.elapsedRealtime() - loadStartedAt
                loadTimer.text = "Loaded in ${formatElapsedTime(elapsed)}"
                status.text = "Model loaded. CPU-only inference is ready."
                promptInput.isEnabled = true
                generateButton.isEnabled = true
            } catch (failure: LocalInferenceEngine.ModelLoadCancelledException) {
                val elapsed = android.os.SystemClock.elapsedRealtime() - loadStartedAt
                loadTimer.text = "Load cancelled after ${formatElapsedTime(elapsed)}"
                status.text = "Model loading was cancelled safely. The runtime is ready to retry."
            } catch (failure: CancellationException) {
                val elapsed = android.os.SystemClock.elapsedRealtime() - loadStartedAt
                loadTimer.text = "Load cancelled after ${formatElapsedTime(elapsed)}"
                throw failure
            } catch (_: Exception) {
                val elapsed = android.os.SystemClock.elapsedRealtime() - loadStartedAt
                loadTimer.text = "Load failed after ${formatElapsedTime(elapsed)}"
                status.text = "Model load failed safely. The model may be unsupported or the device may not have enough memory."
            } finally {
                timerJob.cancel()
                loadProgress.visibility = android.view.View.GONE
                setBusy(false)
                refreshControls()
            }
        }
    }

    private fun formatElapsedTime(elapsedMillis: Long): String {
        val safeElapsedMillis = elapsedMillis.coerceAtLeast(0L)
        val totalSeconds = safeElapsedMillis / 1_000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return "%02d:%02d".format(java.util.Locale.ROOT, minutes, seconds)
    }

    private fun generateResponse() {
        val inference = engine ?: return
        val prompt = promptInput.text?.toString().orEmpty()
        if (prompt.isBlank()) {
            status.text = "Enter a prompt before generating."
            return
        }
        val clockAnswer = org.forma.prototype.DeviceClockContext.answerCurrentDateTimeIfRequested(
            prompt, ZonedDateTime.now(), Locale.getDefault()
        )
        if (clockAnswer != null) {
            output.text = clockAnswer
            status.text = "Answered using the Android device clock. No model inference was needed."
            return
        }
        output.text = ""
        setBusy(true)
        status.text = "Generating locally on the CPU…"
        activityScope.launch {
            try {
                inference.generate(prompt).collect { token ->
                    output.append(token)
                }
                status.text = "Generation finished."
            } catch (failure: LocalInferenceEngine.GenerationCancelledException) {
                status.text = "Generation cancelled. Reload the model before generating again."
            } catch (failure: LocalInferenceEngine.NativeInferenceException) {
                status.text = when (failure.resultCode) {
                    6 -> "The response reached the 128-token limit and may be incomplete. Shorten the request and reload the model."
                    9 -> "The model produced no user-facing answer. Internal reasoning is suppressed. Try a shorter prompt."
                    else -> "Generation failed safely (diagnostic code ${failure.resultCode}). Reload the model before trying again."
                }
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: Exception) {
                status.text = "Generation failed safely. The model remains loaded only if the runtime recovered."
            } finally {
                setBusy(false)
                refreshControls()
            }
        }
    }

    private fun setBusy(busy: Boolean) {
        manualBusy = busy
        refreshControls()
    }

    private fun refreshControls() {
        if (destroyed.get()) return
        val currentState = engine?.state?.value ?: LocalInferenceEngine.State.CLOSED
        val ready = currentState == LocalInferenceEngine.State.READY
        val nativeBusy = currentState == LocalInferenceEngine.State.LOADING ||
            currentState == LocalInferenceEngine.State.GENERATING ||
            currentState == LocalInferenceEngine.State.CANCELLING
        val busy = manualBusy || importingModel || nativeBusy
        val canManageModel = currentState == LocalInferenceEngine.State.INITIALIZED || ready
        modelButton.isEnabled = !busy && canManageModel
        switchModelButton.isEnabled = !busy && selectedModel != null && canManageModel
        unloadButton.isEnabled = !busy && ready
        loadButton.isEnabled = !busy && selectedModel != null && engine != null && currentState == LocalInferenceEngine.State.INITIALIZED
        promptInput.isEnabled = !busy && ready
        generateButton.isEnabled = !busy && ready
        cancelButton.text = when (currentState) {
            LocalInferenceEngine.State.LOADING -> "Cancel model loading"
            LocalInferenceEngine.State.GENERATING -> "Cancel generation"
            LocalInferenceEngine.State.CANCELLING -> "Cancellation in progress"
            else -> "Cancel current operation"
        }
        cancelButton.isEnabled = !importingModel &&
            (currentState == LocalInferenceEngine.State.LOADING ||
                currentState == LocalInferenceEngine.State.GENERATING)
    }

    private fun unloadSelectedModel() {
        val inference = engine ?: return
        if (inference.state.value != LocalInferenceEngine.State.READY) return
        setBusy(true)
        status.text = "Unloading model and releasing native resources…"
        activityScope.launch {
            try {
                inference.unloadModel()
                promptInput.setText("")
                output.text = "Generated output appears here. Prompts and responses are not saved or logged."
                status.text = "Model unloaded. The selected model remains available to load again."
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: Exception) {
                status.text = "Model unload failed. Do not load another model; close and reopen the prototype before retrying."
            } finally {
                setBusy(false)
                refreshControls()
            }
        }
    }

    private fun safeDisplay(value: String?): String {
        if (value.isNullOrBlank()) return "Not declared"
        return value.filterNot { it.isISOControl() }.take(120).ifBlank { "Not declared" }
    }

    override fun onDestroy() {
        destroyed.set(true)
        activityScope.cancel()
        val input = activeInput.getAndSet(null)
        try { input?.close() } catch (_: IOException) { }
        engine?.close()
        engine = null
        super.onDestroy()
    }

    companion object {
        private const val REQUEST_MODEL = 4107
        private const val EXTRA_SMOKE_MODEL_NAME = "forma.prototype.smoke_model_name"
        private const val EXTRA_SMOKE_PROMPT = "forma.prototype.smoke_prompt"
        private const val SMOKE_MODEL_FILENAME = "qwen3-0.6b-q4_k_m.gguf"
        private const val SMOKE_OUTPUT_TOKENS = 64
        private const val TAG = "FORMA_AI_PROTOTYPE"
        private const val DIAGNOSTIC_BUILD_ID = "GGUF-IMPORT-DIAG-6"
        private const val MAX_CAUSE_DEPTH = 16
        private const val MAX_MODEL_BYTES = 1_500_000_000L
        private const val PINNED_QWEN_SHA256 = "b0638f08417a2d3c8652760462eb5407c6e30173cf9608ad0820757a281eea0e"
        private const val MIN_LOAD_HEADROOM_BYTES = 768L * 1024L * 1024L
    }
}
