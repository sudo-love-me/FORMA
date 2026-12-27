package org.forma.app

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PDF_TO_WORD_LOG_TAG = "FormaPdfToWord"

@Composable
internal fun PdfToWordScreen(
    onClose: () -> Unit,
    onSaved: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var sourceName by remember { mutableStateOf<String?>(null) }
    var analysis by remember { mutableStateOf<PdfToWordAnalysis?>(null) }
    var keepPageBreaks by remember { mutableStateOf(true) }
    var settingsOpen by remember { mutableStateOf(false) }
    val settingsTransition = remember { MutableTransitionState(false) }
    LaunchedEffect(settingsOpen) { settingsTransition.targetState = settingsOpen }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var pendingDocx by remember { mutableStateOf<ByteArray?>(null) }
    var outputName by remember { mutableStateOf("FORMA-converted.docx") }
    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var passwordPromptOpen by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    fun analyseSelectedPdf(uri: Uri, password: String = "") {
        busy = true
        status = "Reading and analysing the PDF on this device…"
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    analysePdfForWord(context, uri, password)
                }
                sourceName = result.sourceName
                analysis = result
                outputName = pdfToWordOutputName(result.sourceName)
                selectedPdfUri = null
                passwordPromptOpen = false
                passwordInput = ""
                status = if (result.pagesWithText == result.pageCount) {
                    "Text extraction is ready. Review the preview before creating the Word file."
                } else {
                    "Pages without selectable text will be blank in Word. OCR is not included."
                }
            } catch (failure: InvalidPasswordException) {
                selectedPdfUri = uri
                passwordInput = ""
                passwordPromptOpen = true
                status = "This PDF is password-protected. Enter its password to continue."
            } catch (failure: Exception) {
                Log.w(PDF_TO_WORD_LOG_TAG, "PDF analysis failed: " + failure.javaClass.simpleName)
                status = pdfToWordSafeError(failure)
            } finally {
                busy = false
                Log.i(PDF_TO_WORD_LOG_TAG, "PDF analysis finished")
            }
        }
    }

    val openPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) {
            Log.i(PDF_TO_WORD_LOG_TAG, "PDF selection cancelled")
            status = "No PDF selected. Your files have not been changed."
        } else {
            Log.i(PDF_TO_WORD_LOG_TAG, "PDF selected; starting local analysis")
            analysis = null
            sourceName = null
            pendingDocx = null
            selectedPdfUri = uri
            passwordInput = ""
            analyseSelectedPdf(uri)
        }
    }

    val saveDocx = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(DOCX_MIME)
    ) { destination ->
        val bytes = pendingDocx
        if (destination == null || bytes == null) {
            if (destination == null) status = "Save cancelled. The source PDF remains unchanged."
            pendingDocx = null
        } else {
            busy = true
            status = "Saving and verifying the Word document…"
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        saveAndVerifyDocx(context, destination, bytes)
                    }
                    pendingDocx = null
                    status = "Word document saved and verified."
                    onSaved()
                } catch (failure: Exception) {
                    status = "Save could not be verified. The source PDF is unchanged. Check the destination before retrying."
                } finally {
                    busy = false
                }
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("PDF to Word", style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = onClose, enabled = !busy) { Text("Close") }
            }
            Text(
                "Turn selectable PDF text into an editable Word document. Conversion runs locally on this device.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormaSvgIcon("picture_as_pdf", null, Modifier.size(28.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Source PDF", style = MaterialTheme.typography.titleMedium)
                            Text(
                                sourceName ?: "No document selected",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Button(
                        onClick = {
                            status = "Choose a PDF. FORMA will validate the file before analysing it."
                            openPdf.launch(arrayOf("application/pdf", "application/octet-stream", "*/*"))
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (analysis == null) "Choose PDF" else "Choose a different PDF")
                    }
                }
            }

            if (busy || status != null) {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(status ?: "Working…", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            val report = analysis
            Text("Conversion overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PdfToWordMetric("Pages", report?.pageCount?.toString() ?: "—", Modifier.weight(1f))
                PdfToWordMetric("Text pages", report?.pagesWithText?.toString() ?: "—", Modifier.weight(1f))
                PdfToWordMetric("Characters", report?.characterCount?.toString() ?: "—", Modifier.weight(1f))
            }
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Text preview", style = MaterialTheme.typography.titleMedium)
                        val preview = report?.pageText?.joinToString("\n\n") { it }?.take(PDF_TO_WORD_PREVIEW_CHARS)
                        Text(
                            preview?.ifBlank { "No selectable text was found." } ?: "Choose a PDF to preview its extracted text.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 8,
                            overflow = TextOverflow.Ellipsis
                        )
                        if ((report?.characterCount ?: 0) > PDF_TO_WORD_PREVIEW_CHARS) {
                            Text("Preview shortened. The complete extracted text will be included.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Box(
                        Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .clickable(enabled = !busy) { settingsOpen = true }
                            .semantics { contentDescription = "Open Conversion Settings" },
                        contentAlignment = Alignment.Center
                    ) {
                        FormaSvgIcon(
                            "settings",
                            null,
                            Modifier.align(Alignment.CenterStart).padding(start = 18.dp).size(20.dp),
                            MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            "Conversion Settings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Text(
                        if (keepPageBreaks) "Keep original page breaks" else "Combine extracted text continuously",
                        Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("What will be preserved", style = MaterialTheme.typography.titleMedium)
                        Text("Selectable text and its reading order, with optional page breaks.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Divider()
                        Text("What may change", style = MaterialTheme.typography.titleMedium)
                        Text("Original page layout, columns, tables, fonts, images, charts and exact spacing are not reconstructed. Pages without selectable text will be blank; OCR is not included.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                if (pendingDocx != null && !busy) {
                    TextButton(
                        onClick = { saveDocx.launch(outputName) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Word document again")
                    }
                }

                Button(
                    onClick = {
                        val current = analysis ?: return@Button
                        busy = true
                        status = "Creating the editable Word document…"
                        scope.launch {
                            try {
                                val output = withContext(Dispatchers.IO) {
                                    createPdfToWordDocx(current.pageText, keepPageBreaks)
                                }
                                pendingDocx = output
                                status = "Word document created. Choose where to save it."
                                saveDocx.launch(outputName)
                            } catch (failure: Exception) {
                                status = pdfToWordSafeError(failure)
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy && analysis?.characterCount?.let { it > 0 } == true,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Convert to Word")
                }

            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    FormaSvgIcon("description", null, Modifier.size(22.dp))
                    Text(
                        "Private by design: the PDF is processed offline. FORMA does not upload your file or modify the original.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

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
                        visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None
                            else androidx.compose.ui.text.input.PasswordVisualTransformation(),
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
                        val uri = selectedPdfUri
                        val enteredPassword = passwordInput
                        passwordVisible = false
                        if (uri != null) analyseSelectedPdf(uri, enteredPassword)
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

    if (settingsOpen || settingsTransition.currentState || settingsTransition.targetState) {
        Dialog(onDismissRequest = { settingsOpen = false }) {
            AnimatedVisibility(
                visibleState = settingsTransition,
                enter = fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.94f, animationSpec = tween(220, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                    scaleOut(targetScale = 0.96f, animationSpec = tween(160, easing = FastOutSlowInEasing))
            ) {
                Card(
                    Modifier.fillMaxWidth().heightIn(max = 500.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Conversion Settings",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            TextButton(
                                onClick = { settingsOpen = false },
                                modifier = Modifier.semantics { contentDescription = "Close Conversion Settings" }
                            ) {
                                Text("Done", maxLines = 1)
                            }
                        }
                        Divider()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Keep page breaks", style = MaterialTheme.typography.titleSmall)
                                Text("Start each extracted PDF page on a new Word page.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = keepPageBreaks, onCheckedChange = { keepPageBreaks = it })
                        }
                        Text(
                            "This setting preserves page boundaries only. It does not recreate the original PDF layout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfToWordMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

