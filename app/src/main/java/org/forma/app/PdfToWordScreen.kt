package org.forma.app

import android.content.Context
import android.content.ContextWrapper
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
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
    val motionEnabled = rememberFormaMotionEnabled()
    val context = androidx.compose.ui.platform.LocalContext.current
    val defaultOutputDirectory = LocalFormaDefaultOutputDirectory.current
    val requestDefaultOutputDirectory = LocalFormaRequestDefaultOutputDirectory.current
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

    val lifecycleOwner = remember(context) { findPdfToWordLifecycleOwner(context) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                // A PDF password is temporary input. Hide it and clear it when FORMA leaves foreground.
                passwordVisible = false
                passwordInput = ""
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
        }
    }

    fun analyseSelectedPdf(uri: Uri, password: String = "") {
        busy = true
        status = "Analysing PDF on this device…"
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
                    "Ready to convert. Review the extracted text below."
                } else {
                    "Some pages have no selectable text. Those pages may be blank in Word; OCR is not included."
                }
            } catch (failure: InvalidPasswordException) {
                selectedPdfUri = uri
                passwordInput = ""
                passwordVisible = false
                passwordPromptOpen = true
                status = "This PDF is password-protected. Enter its password to continue."
            } catch (failure: Exception) {
                rethrowIfFormaCancellation(failure)
                passwordInput = ""
                passwordVisible = false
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
        FormaCreateDocumentContract()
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
                    rethrowIfFormaCancellation(failure)
                    Log.w(PDF_TO_WORD_LOG_TAG, "DOCX save verification failed: " + failure.javaClass.simpleName)
                    status = "Save could not be verified. The source PDF is unchanged. Check the destination before retrying."
                } finally {
                    busy = false
                }
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("PDF to Word", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text("Document conversion", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onClose, enabled = !busy) { Text("Close") }
            }

            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Surface(
                            Modifier.size(54.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                FormaSvgIcon("picture_as_pdf", null, Modifier.size(28.dp), MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (sourceName == null) "Bring a PDF into FORMA" else "Source document", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                sourceName ?: "Choose a PDF to extract its selectable text.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = {
                            status = "Choose a PDF. FORMA will validate the file before analysing it."
                            openPdf.launch(arrayOf("application/pdf", "application/octet-stream", "*/*"))
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        FormaSvgIcon("folder_open", null, Modifier.size(18.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(if (analysis == null) "Choose PDF" else "Change PDF")
                    }
                    if (sourceName != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                                Box(Modifier.size(7.dp))
                            }
                            Text("Original file stays unchanged", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (busy || status != null) {
                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (busy) CircularProgressIndicator(Modifier.size(19.dp), strokeWidth = 2.dp)
                        else FormaSvgIcon("description", null, Modifier.size(19.dp), MaterialTheme.colorScheme.onSecondaryContainer)
                        FormaMotionStatusText(
                            text = status ?: "Working…",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            val report = analysis
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Conversion overview", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(if (report == null) "Awaiting PDF" else "Analysed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    PdfToWordMetric("Pages", report?.pageCount?.toString() ?: "—", Modifier.weight(1f))
                    PdfToWordMetric("Text pages", report?.pagesWithText?.toString() ?: "—", Modifier.weight(1f))
                    PdfToWordMetric("Characters", report?.characterCount?.toString() ?: "—", Modifier.weight(1f))
                }
            }

            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Text preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Extracted content", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Text("PREVIEW", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Surface(
                        Modifier.fillMaxWidth().heightIn(min = 132.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    ) {
                        val preview = report?.pageText?.joinToString("\n\n") { it }?.take(PDF_TO_WORD_PREVIEW_CHARS)
                        Text(
                            preview?.ifBlank { "No selectable text was found." } ?: "Your extracted text will appear here after you choose a PDF.",
                            Modifier.padding(15.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (preview.isNullOrBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            maxLines = 8,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if ((report?.characterCount ?: 0) > PDF_TO_WORD_PREVIEW_CHARS) {
                        Text("Preview shortened. The complete extracted text will be included.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable(enabled = !busy) { settingsOpen = true }
                        .semantics { contentDescription = "Open Conversion Settings" },
                    contentAlignment = Alignment.Center
                ) {
                    FormaSvgIcon("settings", null, Modifier.align(Alignment.CenterStart).padding(start = 18.dp).size(20.dp), MaterialTheme.colorScheme.onSecondaryContainer)
                    Text("Conversion Settings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    
                }
                Text(
                    if (keepPageBreaks) "Preserve page boundaries in the Word file" else "Flow extracted text continuously",
                    Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        FormaSvgIcon("description", null, Modifier.size(19.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Conversion details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Text("Preserved", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("Selectable text and its extracted reading order, with optional page breaks.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Divider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Not reconstructed", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("Original layout, columns, tables, fonts, images, charts and exact spacing. Scanned pages need OCR, which is not included.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (pendingDocx != null && !busy) {
                TextButton(onClick = { launchFormaCreateDocument(saveDocx, FormaCreateDocumentRequest(DOCX_MIME, outputName, defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory) }, modifier = Modifier.fillMaxWidth()) {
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
                            launchFormaCreateDocument(saveDocx, FormaCreateDocumentRequest(DOCX_MIME, outputName, defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                        } catch (failure: Exception) {
                            rethrowIfFormaCancellation(failure)
                            Log.w(PDF_TO_WORD_LOG_TAG, "DOCX generation failed: " + failure.javaClass.simpleName)
                            status = pdfToWordSafeError(failure)
                        } finally {
                            busy = false
                        }
                    }
                },
                enabled = !busy && analysis?.characterCount?.let { it > 0 } == true,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(17.dp)
            ) {
                FormaSvgIcon("description", null, Modifier.size(19.dp))
                Spacer(Modifier.width(9.dp))
                Text("Convert to Word", fontWeight = FontWeight.SemiBold)
            }

            Row(
                Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FormaSvgIcon("description", null, Modifier.size(15.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(7.dp))
                Text("Private by design · Processed offline on this device", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        onValueChange = { value -> if (value.length <= 1024) passwordInput = value },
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
                enter = if (motionEnabled) {
                    fadeIn(tween(FormaMotionPolicy.STANDARD_DURATION_MS, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.94f, animationSpec = tween(FormaMotionPolicy.STANDARD_DURATION_MS, easing = FastOutSlowInEasing))
                } else {
                    androidx.compose.animation.EnterTransition.None
                },
                exit = if (motionEnabled) {
                    fadeOut(tween(FormaMotionPolicy.MICRO_DURATION_MS, easing = FastOutSlowInEasing)) +
                        scaleOut(targetScale = 0.96f, animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS, easing = FastOutSlowInEasing))
                } else {
                    androidx.compose.animation.ExitTransition.None
                }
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
                            Text("Conversion Settings", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = { settingsOpen = false }, modifier = Modifier.semantics { contentDescription = "Close Conversion Settings" }) {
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
                        Text("This preserves page boundaries only. It does not recreate the original PDF layout.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfToWordMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}


private fun findPdfToWordLifecycleOwner(context: Context): LifecycleOwner? {
    var current: Context? = context
    while (current is ContextWrapper) {
        if (current is LifecycleOwner) return current
        current = current.baseContext
    }
    return current as? LifecycleOwner
}
