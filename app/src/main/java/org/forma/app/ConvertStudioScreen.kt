package org.forma.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest

private const val CONVERT_STUDIO_MAX_PAGES = 500
private const val CONVERT_STUDIO_MAX_TEXT_CHARS = 2_000_000
private const val CONVERT_STUDIO_MAX_OUTPUT_BYTES = 10 * 1024 * 1024
private const val CONVERT_STUDIO_LOG_TAG = "FormaConvertStudio"

internal enum class ConvertStudioFormat {
    WORD,
    TEXT
}

internal data class ConvertStudioOutput(
    val bytes: ByteArray,
    val fileName: String,
    val mimeType: String
)

@Composable
internal fun ConvertStudioScreen(
    onClose: () -> Unit,
    onSaved: () -> Unit,
    initialFormat: ConvertStudioFormat = ConvertStudioFormat.WORD
) {
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()
    val defaultOutputDirectory = LocalFormaDefaultOutputDirectory.current
    val requestDefaultOutputDirectory = LocalFormaRequestDefaultOutputDirectory.current
    val scope = rememberCoroutineScope()
    var analysis by remember { mutableStateOf<PdfToWordAnalysis?>(null) }
    var output by remember { mutableStateOf<ConvertStudioOutput?>(null) }
    var format by remember(initialFormat) { mutableStateOf(initialFormat) }
    var keepPageBreaks by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    // Keep the selected document URI across activity recreation. If Android recreates
    // the activity while the picker is open or analysis is running, LaunchedEffect
    // resumes analysis from the still-valid SAF grant instead of dropping the flow.
    var selectedPdfUri by rememberSaveable { mutableStateOf<String?>(null) }
    var analysisRequestId by rememberSaveable { mutableStateOf(0) }
    var passwordPromptOpen by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    fun analyseSelectedPdf(uri: Uri, password: String = "") {
        busy = true
        status = "Analysing the PDF locally…"
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    analysePdfForWord(context, uri, password)
                }
                analysis = result
                output = null
                passwordPromptOpen = false
                passwordInput = ""
                passwordVisible = false
                status = if (result.pagesWithText == result.pageCount) {
                    "Analysis complete. Review the extracted text before creating an output."
                } else {
                    "Some pages contain no selectable text. OCR is not included."
                }
            } catch (failure: InvalidPasswordException) {
                selectedPdfUri = uri.toString()
                passwordInput = ""
                passwordVisible = false
                passwordPromptOpen = true
                status = "This PDF is password-protected. Enter its password to continue."
                Log.i(CONVERT_STUDIO_LOG_TAG, "Password-protected PDF requires user input.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.w(CONVERT_STUDIO_LOG_TAG, "PDF analysis failed: " + failure.javaClass.simpleName)
                status = convertStudioSafeError(failure)
            } finally {
                // Clear the Compose-held password input after every attempt, including
                // provider/parser failures. The immutable String passed to PDFBox cannot
                // be reliably zeroized on the JVM; do not retain it in UI state.
                passwordInput = ""
                passwordVisible = false
                busy = false
            }
        }
    }

    // The picker callback only records the result. Analysis is driven from saveable
    // state so it can restart safely after activity/process recreation.
    LaunchedEffect(selectedPdfUri, analysis == null, analysisRequestId) {
        val uriString = selectedPdfUri
        if (uriString != null && analysis == null && !passwordPromptOpen) {
            val uri = runCatching { Uri.parse(uriString) }.getOrNull()
            if (uri == null) {
                status = "The selected PDF reference is invalid. Choose the file again."
                selectedPdfUri = null
            } else {
                analyseSelectedPdf(uri)
            }
        }
    }

    val openPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) {
            status = "No PDF selected. Your files have not been changed."
        } else {
            // ACTION_OPEN_DOCUMENT grants a persistable, document-scoped read permission.
            // Retain only read access so analysis can resume after activity/process recreation.
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (failure: SecurityException) {
                Log.w(CONVERT_STUDIO_LOG_TAG, "Selected PDF provider did not allow a persistent read grant.")
            } catch (failure: IllegalArgumentException) {
                Log.w(CONVERT_STUDIO_LOG_TAG, "Selected PDF provider returned an invalid permission grant.")
            } catch (failure: RuntimeException) {
                logFormaFileFailure("FormaConvert", "Persist selected PDF grant", failure)
                // Continue with the temporary picker grant for this analysis session.
            }
            analysis = null
            output = null
            selectedPdfUri = uri.toString()
            analysisRequestId++
            passwordInput = ""
            passwordVisible = false
        }
    }

    val saveWord = rememberLauncherForActivityResult(FormaCreateDocumentContract()) { destination ->
        saveConvertStudioOutput(context, scope, destination, output, { busy = it }, { status = it }, onSaved) { output = null }
    }
    val saveText = rememberLauncherForActivityResult(FormaCreateDocumentContract()) { destination ->
        saveConvertStudioOutput(context, scope, destination, output, { busy = it }, { status = it }, onSaved) { output = null }
    }

    DisposableEffect(Unit) {
        onDispose {
            output = null
            analysis = null
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Convert Studio", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                    Text("PDF text extraction", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onClose, enabled = !busy) { Text("Close") }
            }
            Text(
                "Extract selectable text from a PDF and create a separate Word or plain-text file. Processing stays on this device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ConvertStudioSectionCard(
                section = "01",
                title = "CHOOSE A SOURCE PDF",
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                    Text(
                        "Text-based PDF · Up to 15 MB · Up to 500 pages",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Supported input: text-based PDF up to 15 MB and 500 pages. Scanned pages require OCR, which is not included.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            status = "Choose a PDF. FORMA will validate and analyse it locally."
                            openPdf.launch(arrayOf("application/pdf", "application/octet-stream", "*/*"))
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (analysis == null) "Choose PDF" else "Choose a different PDF")
                    }
            }

            val report = analysis
            ConvertStudioSectionCard(section = "02", title = "SOURCE ANALYSIS", containerColor = MaterialTheme.colorScheme.surface) {
                if (report == null) {
                    Text(
                        if (selectedPdfUri == null) {
                            "PENDING · Choose a source PDF to analyse its selectable text."
                        } else {
                            "ANALYSIS NOT COMPLETE · Check the status message or retry analysis."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (selectedPdfUri != null && !busy && !passwordPromptOpen) {
                        OutlinedButton(
                            onClick = {
                                val uri = runCatching { Uri.parse(selectedPdfUri.orEmpty()) }.getOrNull()
                                if (uri != null) {
                                    analysisRequestId++
                                } else status = "The selected PDF reference is invalid. Choose the file again."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Retry PDF analysis") }
                    }
                } else {
                    Text(report.sourceName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        ConvertMetric("Pages", report.pageCount.toString())
                        ConvertMetric("Text pages", report.pagesWithText.toString())
                        ConvertMetric("Characters", report.characterCount.toString())
                    }
                    HorizontalDivider()
                    Text("Extracted text preview", style = MaterialTheme.typography.titleSmall)
                    Surface(Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 240.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), shape = MaterialTheme.shapes.medium) {
                        Text(report.pageText.joinToString("\n\n").take(PDF_TO_WORD_PREVIEW_CHARS).ifBlank { "No selectable text was found." }, Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, maxLines = 12, overflow = TextOverflow.Ellipsis)
                    }
                    if (report.characterCount > PDF_TO_WORD_PREVIEW_CHARS) {
                        Text("Preview shortened. The full extracted text is used for the output.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            ConvertStudioSectionCard(section = "03", title = "OUTPUT FORMAT", containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = format == ConvertStudioFormat.WORD, onClick = { format = ConvertStudioFormat.WORD; output = null }, enabled = report != null && !busy)
                    Text("Word document (.docx)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = format == ConvertStudioFormat.TEXT, onClick = { format = ConvertStudioFormat.TEXT; output = null }, enabled = report != null && !busy)
                    Text("Plain text (.txt)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Checkbox(checked = keepPageBreaks, onCheckedChange = { keepPageBreaks = it; output = null }, enabled = report != null && !busy)
                    Text("Keep page separators")
                }
                Text("Conversion preserves extracted text and optional page boundaries. It does not reconstruct original layout, images, tables, fonts or charts.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick = {
                        val source = report ?: return@Button
                        busy = true
                        output = null
                        status = "Generating the output locally…"
                        scope.launch {
                            try {
                                val generated = withContext(Dispatchers.Default) { createConvertStudioOutput(source, format, keepPageBreaks) }
                                output = generated
                                status = "Output generated. Review the details, then save a separate copy."
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (failure: Exception) {
                                Log.w(CONVERT_STUDIO_LOG_TAG, "Output generation failed: " + failure.javaClass.simpleName)
                                status = convertStudioSafeError(failure)
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy && report != null && report.pageText.any { it.isNotBlank() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Generate output") }
                if (report == null) Text("This step becomes available after source analysis.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val readyOutput = output
            ConvertStudioSectionCard(section = "04", title = "REVIEW AND SAVE", containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                if (readyOutput == null || busy) {
                    Text("PENDING · Generate an output to review its filename, size and save destination.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(readyOutput.fileName, style = MaterialTheme.typography.titleSmall)
                    Text("${readyOutput.bytes.size} bytes generated. The original PDF has not been modified.", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = {
                        if (readyOutput.mimeType == DOCX_MIME) {
                            launchFormaCreateDocument(
                                saveWord,
                                FormaCreateDocumentRequest(DOCX_MIME, readyOutput.fileName, defaultOutputDirectory),
                                defaultOutputDirectory,
                                requestDefaultOutputDirectory
                            )
                        } else {
                            launchFormaCreateDocument(
                                saveText,
                                FormaCreateDocumentRequest("text/plain", readyOutput.fileName, defaultOutputDirectory),
                                defaultOutputDirectory,
                                requestDefaultOutputDirectory
                            )
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("Save separate copy") }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = busy,
                enter = if (motionEnabled) {
                    androidx.compose.animation.fadeIn(
                        androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                    )
                } else {
                    androidx.compose.animation.EnterTransition.None
                },
                exit = if (motionEnabled) {
                    androidx.compose.animation.fadeOut(
                        androidx.compose.animation.core.tween(FormaMotionPolicy.MICRO_DURATION_MS)
                    )
                } else {
                    androidx.compose.animation.ExitTransition.None
                }
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                    Text("Working locally…", color = MaterialTheme.colorScheme.primary)
                }
            }
            FormaMotionStatusText(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    if (passwordPromptOpen) {
        AlertDialog(
            onDismissRequest = {
                passwordPromptOpen = false
                selectedPdfUri = null
                passwordInput = ""
                passwordVisible = false
                status = "Password entry cancelled. The original PDF remains unchanged."
            },
            title = { Text("Password-protected PDF") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter the PDF password to unlock it for local text extraction. The password is used only for this conversion attempt.")
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { value ->
                            if (value.length <= 1024) passwordInput = value
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("PDF password") },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                Text(if (passwordVisible) "Hide" else "Show")
                            }
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = passwordInput.isNotEmpty() && !busy,
                    onClick = {
                        val uri = selectedPdfUri?.let { value ->
                            runCatching { Uri.parse(value) }.getOrNull()
                        }
                        val enteredPassword = passwordInput
                        passwordVisible = false
                        if (uri != null) analyseSelectedPdf(uri, enteredPassword)
                        else {
                            passwordPromptOpen = false
                            status = "The selected PDF reference is invalid. Choose the file again."
                        }
                    }
                ) { Text("Unlock PDF") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        passwordPromptOpen = false
                        selectedPdfUri = null
                        passwordInput = ""
                        passwordVisible = false
                        status = "Password entry cancelled. The original PDF remains unchanged."
                    }
                ) { Text("Cancel") }
            }
        )
    }

}

@Composable
private fun ConvertStudioSectionCard(
    section: String,
    title: String,
    containerColor: androidx.compose.ui.graphics.Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    section,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
            content()
        }
    }
}

@Composable
private fun ConvertMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

internal fun createConvertStudioOutput(
    analysis: PdfToWordAnalysis,
    format: ConvertStudioFormat,
    keepPageBreaks: Boolean
): ConvertStudioOutput {
    require(
        analysis.pageCount in 1..CONVERT_STUDIO_MAX_PAGES &&
            analysis.pageText.size == analysis.pageCount
    ) { "The PDF page count is outside the supported range." }
    val totalCharacters = analysis.pageText.fold(0L) { total, page -> Math.addExact(total, page.length.toLong()) }
    require(totalCharacters in 1..CONVERT_STUDIO_MAX_TEXT_CHARS.toLong()) {
        "Extracted text exceeds the 2-million-character conversion limit."
    }
    val baseName = pdfToWordOutputName(analysis.sourceName).removeSuffix(".docx")
    return when (format) {
        ConvertStudioFormat.WORD -> {
            val bytes = createPdfToWordDocx(analysis.pageText, keepPageBreaks)
            require(bytes.isNotEmpty() && bytes.size <= CONVERT_STUDIO_MAX_OUTPUT_BYTES) {
                "The Word output exceeds the 10 MB limit."
            }
            ConvertStudioOutput(bytes, "${baseName}.docx", DOCX_MIME)
        }
        ConvertStudioFormat.TEXT -> {
            val separator = if (keepPageBreaks) "\n\n" else "\n"
            val bytes = analysis.pageText.joinToString(separator).toByteArray(Charsets.UTF_8)
            require(bytes.isNotEmpty() && bytes.size <= CONVERT_STUDIO_MAX_OUTPUT_BYTES) {
                "The plain-text output exceeds the 10 MB limit."
            }
            ConvertStudioOutput(bytes, "${baseName}.txt", "text/plain")
        }
    }
}

private fun saveConvertStudioOutput(
    context: Context,
    scope: kotlinx.coroutines.CoroutineScope,
    destination: Uri?,
    output: ConvertStudioOutput?,
    setBusy: (Boolean) -> Unit,
    setStatus: (String) -> Unit,
    onSaved: () -> Unit,
    clearOutput: () -> Unit
) {
    if (destination == null || output == null) {
        if (destination == null) setStatus("Save cancelled. The source PDF remains unchanged.")
        return
    }
    scope.launch {
        setBusy(true)
        setStatus("Saving and verifying the output…")
        try {
            withContext(Dispatchers.IO) { saveAndVerifyConvertStudioOutput(context, destination, output.bytes) }
            setStatus("Output saved and verified.")
            clearOutput()
            onSaved()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Log.w(CONVERT_STUDIO_LOG_TAG, "Output save failed: " + failure.javaClass.simpleName)
            setStatus("Save could not be verified. The source PDF is unchanged. Check the destination before retrying.")
        } finally {
            setBusy(false)
        }
    }
}

internal fun saveAndVerifyConvertStudioOutput(context: Context, destination: Uri, bytes: ByteArray) {
    require(bytes.isNotEmpty() && bytes.size <= CONVERT_STUDIO_MAX_OUTPUT_BYTES) {
        "The generated output is outside the supported size limit."
    }
    val expectedDigest = MessageDigest.getInstance("SHA-256").digest(bytes)
    context.contentResolver.openOutputStream(destination, "wt")?.use { output ->
        output.write(bytes)
        output.flush()
    } ?: error("The selected save location could not be opened.")

    val actualDigest = context.contentResolver.openInputStream(destination)?.use { input ->
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8192)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            require(count.toLong() <= CONVERT_STUDIO_MAX_OUTPUT_BYTES.toLong() - total) {
                "The saved output exceeds the supported size limit."
            }
            total += count
            digest.update(buffer, 0, count)
        }
        digest.digest()
    } ?: error("The saved output could not be reopened for verification.")
    require(MessageDigest.isEqual(expectedDigest, actualDigest)) {
        "The saved output does not match the generated file."
    }
    try {
        RecentDocumentStore.remember(context, destination)
    } catch (failure: Exception) {
        Log.w(CONVERT_STUDIO_LOG_TAG, "Output saved; recent-document indexing failed: " + failure.javaClass.simpleName)
    }
}

private fun convertStudioSafeError(failure: Exception): String =
    pdfToWordSafeError(failure)
