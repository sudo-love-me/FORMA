package org.forma.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException

internal enum class FormaDocumentTool(val title: String, val description: String) {
    EDIT_PDF("Edit PDF", "Review PDF pages and add a text note to a selected page."),
    PDF_SIGNATURE("PDF Signature", "Create a signature, position it on a PDF page, and save a separate copy."),
    CONVERT("Convert", "Extract selectable PDF text into Word or plain text."),
    IMAGE_TO_PDF("Image to PDF", "Create a PDF from multiple images."),
    PDF_TO_WORD("PDF to Word", "Extract selectable PDF text into a simple Word document."),
    EXPORT_AS_PDF("Export as PDF", "Create a paginated PDF from a text, Markdown or CSV document.")
}

private enum class ConversionTarget { WORD, TEXT }
private data class ToolOutput(val bytes: ByteArray, val mimeType: String, val fileName: String)

@Composable
internal fun FormaDocumentToolScreen(tool: FormaDocumentTool, onClose: () -> Unit, onSaved: () -> Unit) {
    if (tool == FormaDocumentTool.CONVERT) {
        ConvertStudioScreen(onClose = onClose, onSaved = onSaved)
        return
    }

    if (tool == FormaDocumentTool.EDIT_PDF) {
        PageEditingStudioScreen(onClose = onClose, onSaved = onSaved)
        return
    }

    if (tool == FormaDocumentTool.IMAGE_TO_PDF) {
        ImageToPdfScreen(onClose = onClose, onSaved = onSaved)
        return
    }

    if (tool == FormaDocumentTool.PDF_SIGNATURE) {
        PdfSignatureStudio(onClose = onClose, onSaved = onSaved)
        return
    }

    if (tool == FormaDocumentTool.PDF_TO_WORD) {
        // Keep the dedicated Discover entry point while using the maintained conversion workflow.
        ConvertStudioScreen(onClose = onClose, onSaved = onSaved, initialFormat = ConvertStudioFormat.WORD)
        return
    }

    val context = LocalContext.current
    val defaultOutputDirectory = LocalFormaDefaultOutputDirectory.current
    val requestDefaultOutputDirectory = LocalFormaRequestDefaultOutputDirectory.current
    val scope = rememberCoroutineScope()
    var annotation by rememberSaveable(tool) { mutableStateOf("") }
    var conversionTarget by rememberSaveable(tool) { mutableStateOf(ConversionTarget.WORD) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var pendingOutput by remember { mutableStateOf<ToolOutput?>(null) }
    var signatureStrokes by remember { mutableStateOf<List<List<Offset>>>(emptyList()) }
    var signaturePng by remember { mutableStateOf<ByteArray?>(null) }
    var selectedPdfBytes by remember { mutableStateOf<ByteArray?>(null) }
    var pdfPreview by remember { mutableStateOf<Bitmap?>(null) }
    var signaturePosition by remember { mutableStateOf(Offset(0.30f, 0.72f)) }
    var signatureWidth by remember { mutableStateOf(0.36f) }
    val loadSignature = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val bytes = withContext(Dispatchers.IO) { readDocumentBytes(context, uri) }
                    val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        ?: error("This image could not be read as a signature.")
                    require(decoded.hasAlpha()) { "Choose a PNG signature with a transparent background." }
                    signaturePng = bytes
                    signatureStrokes = emptyList()
                    status = "Saved signature loaded. Choose a PDF to place it."
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    android.util.Log.w("FormaDocumentTools", "Signature load failed: " + failure.javaClass.simpleName)
                    status = "Could not load this signature. Check that it is a valid transparent PNG."
                }
            }
        }
    }
    val saveSignature = rememberLauncherForActivityResult(FormaCreateDocumentContract()) { uri ->
        val png = signaturePng
        if (uri != null && png != null) {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        saveAndVerifyToolOutput(context, uri, png)
                    }
                    status = "Signature saved and verified for future use."
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    android.util.Log.w("FormaDocumentTools", "Signature save failed: " + failure.javaClass.simpleName)
                    status = "Could not verify the saved signature. Check the destination before retrying."
                }
            }
        }
    }

    val savePdf = rememberLauncherForActivityResult(FormaCreateDocumentContract()) { uri ->
        saveToolOutput(context, scope, uri, pendingOutput, { busy = it }, { status = it }, onSaved) { pendingOutput = null }
    }
    val saveWord = rememberLauncherForActivityResult(FormaCreateDocumentContract()) { uri ->
        saveToolOutput(context, scope, uri, pendingOutput, { busy = it }, { status = it }, onSaved) { pendingOutput = null }
    }
    val saveText = rememberLauncherForActivityResult(FormaCreateDocumentContract()) { uri ->
        saveToolOutput(context, scope, uri, pendingOutput, { busy = it }, { status = it }, onSaved) { pendingOutput = null }
    }
    val openInput = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            busy = true
            status = "Processing locally on this device…"
            scope.launch {
                try {
                    if (tool == FormaDocumentTool.PDF_SIGNATURE) {
                        val bytes = withContext(Dispatchers.IO) { readDocumentBytes(context, uri) }
                        val preview = withContext(Dispatchers.IO) { renderPdfPreview(context, bytes) }
                        selectedPdfBytes = bytes
                        pdfPreview = preview
                        status = "Drag the transparent signature to position it on the page."
                    } else {
                        val result = withContext(Dispatchers.IO) { createToolOutput(context, uri, tool, annotation, conversionTarget) }
                        pendingOutput = result
                        status = "Ready to save. Choose a destination."
                        when (result.mimeType) {
                            "application/pdf" -> launchFormaCreateDocument(savePdf, FormaCreateDocumentRequest("application/pdf", result.fileName, defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                            "text/plain" -> launchFormaCreateDocument(saveText, FormaCreateDocumentRequest("text/plain", result.fileName, defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                            else -> launchFormaCreateDocument(saveWord, FormaCreateDocumentRequest("application/vnd.openxmlformats-officedocument.wordprocessingml.document", result.fileName, defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    android.util.Log.w("FormaDocumentTools", "Document processing failed: " + failure.javaClass.simpleName)
                    status = "FORMA could not process this file. Check the file type and size, then try again."
                } finally {
                    busy = false
                }
            }
        } else status = "No file selected."
    }

    val needsText = tool == FormaDocumentTool.EDIT_PDF
    val isImageInput = tool == FormaDocumentTool.IMAGE_TO_PDF
    val isTextInput = tool == FormaDocumentTool.EXPORT_AS_PDF
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(tool.title, style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = onClose, enabled = !busy) { Text("Close") }
            }
            Text(tool.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (isTextInput) {
                FormaExportPdfPreview()
                Text(
                    "Choose a source document to create a separate PDF copy.",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            if (tool == FormaDocumentTool.PDF_SIGNATURE) {
                Text("1. Draw your signature", style = MaterialTheme.typography.titleMedium)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Canvas(
                            Modifier.fillMaxWidth().height(150.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { point ->
                                            signatureStrokes = signatureStrokes + listOf(listOf(Offset(point.x / size.width, point.y / size.height)))
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            if (signatureStrokes.isNotEmpty()) {
                                                val updated = signatureStrokes.toMutableList()
                                                updated[updated.lastIndex] = updated.last() + Offset(change.position.x / size.width, change.position.y / size.height)
                                                signatureStrokes = updated
                                            }
                                        }
                                    )
                                }
                        ) {
                            signatureStrokes.forEach { stroke ->
                                if (stroke.size > 1) {
                                    val path = Path().apply {
                                        moveTo(stroke.first().x * size.width, stroke.first().y * size.height)
                                        stroke.drop(1).forEach { lineTo(it.x * size.width, it.y * size.height) }
                                    }
                                    drawPath(path, Color.Black, style = Stroke(width = 3.2.dp.toPx()))
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { signatureStrokes = emptyList(); signaturePng = null }) { Text("Clear") }
                            Button(
                                enabled = signatureStrokes.any { it.size > 1 },
                                onClick = {
                                    signaturePng = createSignaturePng(signatureStrokes)
                                    status = "Signature ready. You can save it for reuse or place it on a PDF."
                                }
                            ) { Text("Use signature") }
                            OutlinedButton(
                                enabled = signaturePng != null,
                                onClick = { launchFormaCreateDocument(saveSignature, FormaCreateDocumentRequest("image/png", "FORMA-signature.png", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory) }
                            ) { Text("Save signature") }
                            TextButton(onClick = { loadSignature.launch(arrayOf("image/png")) }) {
                                Text("Load saved")
                            }
                        }
                        Text("Your signature is drawn locally and exported as a transparent PNG.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (signaturePng != null) {
                    Text("2. Choose a PDF and position your signature", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = { status = null; openInput.launch(arrayOf("application/pdf")) },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (pdfPreview == null) "Choose PDF" else "Choose a different PDF") }
                    val preview = pdfPreview
                    val png = signaturePng
                    if (preview != null && png != null) {
                        val signatureBitmap = remember(png) { BitmapFactory.decodeByteArray(png, 0, png.size) }
                        BoxWithConstraints(
                            Modifier.fillMaxWidth().aspectRatio(preview.width.toFloat() / preview.height.toFloat()),
                            contentAlignment = Alignment.TopStart
                        ) {
                            androidx.compose.foundation.Image(
                                preview.asImageBitmap(),
                                contentDescription = "PDF first page preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                            if (signatureBitmap != null) {
                                val imageWidth = maxWidth * signatureWidth
                                val imageHeight = imageWidth * (signatureBitmap.height.toFloat() / signatureBitmap.width)
                                androidx.compose.foundation.Image(
                                    signatureBitmap.asImageBitmap(),
                                    contentDescription = "Transparent signature. Drag to reposition.",
                                    modifier = Modifier
                                        .offset(x = maxWidth * signaturePosition.x, y = maxHeight * signaturePosition.y)
                                        .width(imageWidth)
                                        .height(imageHeight)
                                        .pointerInput(maxWidth, maxHeight) {
                                            detectDragGestures { change, drag ->
                                                change.consume()
                                                val dx = drag.x / size.width * signatureWidth
                                                val dy = drag.y / size.height * (signatureWidth * signatureBitmap.height / signatureBitmap.width)
                                                signaturePosition = Offset(
                                                    (signaturePosition.x + dx).coerceIn(0f, 1f - signatureWidth),
                                                    (signaturePosition.y + dy).coerceIn(0f, (1f - (signatureWidth * signatureBitmap.height.toFloat() / signatureBitmap.width)).coerceAtLeast(0f))
                                                )
                                            }
                                        },
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                        Text("Drag the signature on the page to place it. The output is a separate PDF copy.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Signature size", style = MaterialTheme.typography.labelLarge)
                        Slider(value = signatureWidth, onValueChange = { signatureWidth = it; signaturePosition = Offset(signaturePosition.x.coerceAtMost(1f - it), signaturePosition.y) }, valueRange = 0.18f..0.62f)
                        Button(
                            enabled = !busy && selectedPdfBytes != null && png != null,
                            onClick = {
                                busy = true
                                status = "Applying signature…"
                                scope.launch {
                                    try {
                                        val output = withContext(Dispatchers.IO) {
                                            applySignatureToPdf(context, selectedPdfBytes!!, png, signaturePosition, signatureWidth)
                                        }
                                        pendingOutput = ToolOutput(output, "application/pdf", "FORMA-signed-copy.pdf")
                                        status = "Signature placed. Choose where to save the signed PDF."
                                        launchFormaCreateDocument(savePdf, FormaCreateDocumentRequest("application/pdf", "FORMA-signed-copy.pdf", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (failure: Exception) {
                                        android.util.Log.w("FormaDocumentTools", "PDF signature application failed: " + failure.javaClass.simpleName)
                                        status = "Could not apply the signature. Check the PDF and signature image, then try again."
                                    } finally { busy = false }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Apply signature and save PDF") }
                    }
                }
            } else {
                if (needsText) {
                    OutlinedTextField(
                        value = annotation,
                        onValueChange = { annotation = it.take(120) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Annotation text") },
                        supportingText = { Text("Placed near the bottom of page one.") },
                        singleLine = true
                    )
                }
                if (tool == FormaDocumentTool.CONVERT) {
                    Text("Output format", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected = conversionTarget == ConversionTarget.WORD, onClick = { conversionTarget = ConversionTarget.WORD })
                        Text("Word document (.docx)")
                    }
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected = conversionTarget == ConversionTarget.TEXT, onClick = { conversionTarget = ConversionTarget.TEXT })
                        Text("Plain text (.txt)")
                    }
                }
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FormaSvgIcon("lock", "On-device processing", Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Your files stay on this device", style = MaterialTheme.typography.titleSmall)
                            Text("FORMA creates a separate output file. It does not upload your document or overwrite the original.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Button(
                    onClick = {
                        status = null
                        openInput.launch(
                            when {
                                isImageInput -> arrayOf("image/*")
                                isTextInput -> arrayOf("text/plain", "text/markdown", "text/csv")
                                else -> arrayOf("application/pdf")
                            }
                        )
                    },
                    enabled = !busy && (!needsText || annotation.isNotBlank()),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        when {
                            isImageInput -> "Choose image"
                            isTextInput -> "Choose document"
                            else -> "Choose PDF"
                        }
                    )
                }
            }
            FormaMotionStatusText(
                text = if (busy) "Working…" else null,
                color = MaterialTheme.colorScheme.primary
            )
            FormaMotionStatusText(status)
        }
    }
}

private fun readDocumentBytes(context: Context, uri: Uri): ByteArray {
    return context.contentResolver.openInputStream(uri)?.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            require(total <= 25 * 1024 * 1024) { "This prototype accepts PDFs up to 25 MB." }
            output.write(buffer, 0, count)
        }
        output.toByteArray()
    } ?: error("FORMA could not read the selected PDF.")
}

private fun renderPdfPreview(context: Context, bytes: ByteArray): Bitmap {
    val file = File.createTempFile("forma-signature-preview-", ".pdf", context.cacheDir)
    try {
        file.writeBytes(bytes)
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                require(renderer.pageCount > 0) { "This PDF has no pages." }
                renderer.openPage(0).use { page ->
                    val width = 1200
                    val height = (width.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bitmap ->
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                }
            }
        }
    } finally { file.delete() }
}

private fun createSignaturePng(strokes: List<List<Offset>>): ByteArray {
    require(strokes.isNotEmpty()) { "Draw a signature before exporting it." }
    require(strokes.flatten().all { it.x.isFinite() && it.y.isFinite() && it.x in 0f..1f && it.y in 0f..1f }) {
        "Signature drawing contains invalid coordinates."
    }
    val bitmap = Bitmap.createBitmap(1200, 360, Bitmap.Config.ARGB_8888)
    try {
        val canvas = AndroidCanvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 9f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        strokes.forEach { stroke ->
            if (stroke.isNotEmpty()) {
                val path = AndroidPath()
                path.moveTo(stroke.first().x * bitmap.width, stroke.first().y * bitmap.height)
                stroke.drop(1).forEach { path.lineTo(it.x * bitmap.width, it.y * bitmap.height) }
                canvas.drawPath(path, paint)
            }
        }
        return ByteArrayOutputStream().use { output ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                "FORMA could not encode the signature image."
            }
            output.toByteArray().also { encoded ->
                check(encoded.isNotEmpty()) { "FORMA generated an empty signature image." }
            }
        }
    } finally {
        bitmap.recycle()
    }
}

private fun applySignatureToPdf(
    context: Context,
    pdfBytes: ByteArray,
    signaturePng: ByteArray,
    position: Offset,
    widthFraction: Float
): ByteArray {
    require(pdfBytes.isNotEmpty()) { "Choose a valid PDF before placing the signature." }
    require(signaturePng.isNotEmpty()) { "Choose or create a valid signature image." }
    require(widthFraction.isFinite() && widthFraction in 0.01f..1f) { "Signature size is outside the supported range." }
    require(position.x.isFinite() && position.y.isFinite()) { "Signature position is invalid." }
    PDFBoxResourceLoader.init(context)
    PDDocument.load(ByteArrayInputStream(pdfBytes)).use { document ->
        require(document.numberOfPages > 0) { "This PDF has no pages." }
        val page = document.getPage(0)
        val box = page.cropBox
        require(box.width > 0f && box.height > 0f) { "The selected PDF page has invalid dimensions." }
        val image = PDImageXObject.createFromByteArray(document, signaturePng, "FORMA signature")
        require(image.width > 0 && image.height > 0) { "The signature image has invalid dimensions." }
        val requestedWidth = box.width * widthFraction
        val widthAllowedByHeight = box.height * image.width.toFloat() / image.height.toFloat()
        val drawWidth = minOf(requestedWidth, box.width, widthAllowedByHeight)
        val drawHeight = drawWidth * image.height.toFloat() / image.width.toFloat()
        require(drawWidth.isFinite() && drawHeight.isFinite() && drawWidth > 0f && drawHeight > 0f) {
            "The signature cannot fit on the selected PDF page."
        }
        val normalizedX = position.x.coerceIn(0f, 1f)
        val normalizedY = position.y.coerceIn(0f, 1f)
        val x = (box.lowerLeftX + box.width * normalizedX).coerceIn(box.lowerLeftX, box.upperRightX - drawWidth)
        val topY = box.upperRightY - box.height * normalizedY
        val y = (topY - drawHeight).coerceIn(box.lowerLeftY, box.upperRightY - drawHeight)
        PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true).use { stream ->
            stream.drawImage(image, x, y, drawWidth, drawHeight)
        }
        return ByteArrayOutputStream().use { output -> document.save(output); output.toByteArray() }
    }
}

private const val MAX_TOOL_OUTPUT_BYTES = 25 * 1024 * 1024

internal fun toolOutputDigestsMatch(expectedDigest: ByteArray, actualDigest: ByteArray): Boolean =
    MessageDigest.isEqual(expectedDigest, actualDigest)

private fun saveAndVerifyToolOutput(context: Context, uri: Uri, bytes: ByteArray) {
    require(bytes.isNotEmpty() && bytes.size <= MAX_TOOL_OUTPUT_BYTES) {
        "The generated file is empty or exceeds the 25 MB save limit."
    }
    val expectedDigest = MessageDigest.getInstance("SHA-256").digest(bytes)
    context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
        output.write(bytes)
        output.flush()
    } ?: error("The selected save location could not be opened.")

    val actualDigest = context.contentResolver.openInputStream(uri)?.use { input ->
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8192)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            require(count.toLong() <= MAX_TOOL_OUTPUT_BYTES.toLong() - total) {
                "The saved file exceeds the 25 MB verification limit."
            }
            total += count
            digest.update(buffer, 0, count)
        }
        digest.digest()
    } ?: error("The saved file could not be reopened for verification.")

    check(toolOutputDigestsMatch(expectedDigest, actualDigest)) {
        "The saved file does not match the generated output."
    }
}

private fun saveToolOutput(
    context: Context, scope: kotlinx.coroutines.CoroutineScope, uri: Uri?, output: ToolOutput?,
    setBusy: (Boolean) -> Unit, setStatus: (String) -> Unit, onSaved: () -> Unit, clearOutput: () -> Unit
) {
    if (uri == null || output == null) {
        if (uri == null) setStatus("Save cancelled. Your source file was not changed.")
        return
    }
    scope.launch {
        setBusy(true)
        try {
            withContext(Dispatchers.IO) {
                saveAndVerifyToolOutput(context, uri, output.bytes)
            }
            try {
                RecentDocumentStore.remember(context, uri)
            } catch (indexFailure: Exception) {
                android.util.Log.w(
                    "FormaDocumentTools",
                    "Recent-document indexing failed: " + indexFailure.javaClass.simpleName
                )
            }
            setStatus("Saved and verified " + output.fileName + ".")
            clearOutput()
            onSaved()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            android.util.Log.w(
                "FormaDocumentTools",
                "Output save or verification failed: " + failure.javaClass.simpleName
            )
            setStatus("Save could not be verified. Your original file is unchanged. Check the destination before retrying.")
        } finally { setBusy(false) }
    }
}

private fun createToolOutput(context: Context, uri: Uri, tool: FormaDocumentTool, annotation: String, target: ConversionTarget): ToolOutput {
    val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            require(total <= 15 * 1024 * 1024) { "This prototype accepts source files up to 15 MB to protect device memory." }
            output.write(buffer, 0, count)
        }
        output.toByteArray()
    } ?: error("FORMA could not read the selected file.")

    return when (tool) {
        FormaDocumentTool.IMAGE_TO_PDF -> ToolOutput(imageToPdf(bytes), "application/pdf", "FORMA-image.pdf")
        FormaDocumentTool.EXPORT_AS_PDF -> ToolOutput(textDocumentToPdf(bytes), "application/pdf", "FORMA-export.pdf")
        FormaDocumentTool.EDIT_PDF -> ToolOutput(addPdfText(context, bytes, annotation, false), "application/pdf", "FORMA-edited.pdf")
        FormaDocumentTool.PDF_SIGNATURE -> error("Draw and position your signature in the signature workspace.")
        FormaDocumentTool.PDF_TO_WORD -> ToolOutput(createDocx(extractPdfText(context, bytes)), "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "FORMA-converted.docx")
        FormaDocumentTool.CONVERT -> {
            val extracted = extractPdfText(context, bytes)
            if (target == ConversionTarget.TEXT) ToolOutput(extracted.toByteArray(Charsets.UTF_8), "text/plain", "FORMA-extracted.txt")
            else ToolOutput(createDocx(extracted), "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "FORMA-converted.docx")
        }
    }
}

private fun addPdfText(context: Context, bytes: ByteArray, text: String, signature: Boolean): ByteArray {
    require(text.isNotBlank()) { "Enter the text to add before choosing a PDF." }
    require(text.all { it.code in 32..126 }) {
        "For now, PDF annotations and typed signatures support basic English letters, numbers and punctuation only."
    }
    PDFBoxResourceLoader.init(context)
    PDDocument.load(ByteArrayInputStream(bytes)).use { document ->
        require(document.numberOfPages > 0) { "This PDF has no pages." }
        PDPageContentStream(document, document.getPage(0), PDPageContentStream.AppendMode.APPEND, true, true).use { stream ->
            stream.beginText()
            stream.setFont(if (signature) PDType1Font.HELVETICA_OBLIQUE else PDType1Font.HELVETICA, if (signature) 18f else 12f)
            stream.setNonStrokingColor(181, 83, 12)
            stream.newLineAtOffset(54f, 54f)
            stream.showText(text.take(120))
            stream.endText()
        }
        return ByteArrayOutputStream().use { output -> document.save(output); output.toByteArray() }
    }
}

private fun extractPdfText(context: Context, bytes: ByteArray): String {
    PDFBoxResourceLoader.init(context)
    PDDocument.load(ByteArrayInputStream(bytes)).use { document ->
        require(document.numberOfPages > 0) { "This PDF has no pages." }
        return PDFTextStripper().getText(document).trim().also {
            require(it.isNotBlank()) { "This PDF has no extractable text. Scanned PDFs need OCR, which is not included yet." }
        }
    }
}

private fun imageToPdf(bytes: ByteArray): ByteArray {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    require(bounds.outWidth > 0 && bounds.outHeight > 0) { "FORMA could not read this image's dimensions." }
    var sampleSize = 1
    while ((bounds.outWidth / sampleSize).toLong() * (bounds.outHeight / sampleSize).toLong() > 12_000_000L) {
        sampleSize *= 2
    }
    val bitmap = BitmapFactory.decodeByteArray(
        bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sampleSize }
    ) ?: error("FORMA could not decode this image format.")
    try {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 28
        val scale = minOf((pageWidth - margin * 2).toFloat() / bitmap.width, (pageHeight - margin * 2).toFloat() / bitmap.height)
        val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val left = (pageWidth - width) / 2
        val top = (pageHeight - height) / 2
        val document = PdfDocument()
        try {
            val page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
            page.canvas.drawBitmap(bitmap, null, Rect(left, top, left + width, top + height), null)
            document.finishPage(page)
            return ByteArrayOutputStream().use { output -> document.writeTo(output); output.toByteArray() }
        } finally { document.close() }
    } finally { bitmap.recycle() }
}


/**
 * Converts a bounded UTF-8 text document into a locally generated, paginated PDF.
 * Input is treated as untrusted data; malformed UTF-8 and oversized documents fail closed.
 */
private fun textDocumentToPdf(bytes: ByteArray): ByteArray {
    require(bytes.isNotEmpty()) { "The selected document is empty." }
    require(bytes.size <= 2 * 1024 * 1024) { "Text export is limited to 2 MB to protect device memory." }

    val decoder = Charsets.UTF_8.newDecoder()
        .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
        .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
    val content = try {
        decoder.decode(java.nio.ByteBuffer.wrap(bytes)).toString()
    } catch (_: java.nio.charset.CharacterCodingException) {
        error("This file is not valid UTF-8 text and cannot be exported.")
    }
    require(content.isNotBlank()) { "The selected document contains no text." }
    require(content.length <= 100_000) { "Text export is limited to 100,000 characters." }

    val pageWidth = 595
    val pageHeight = 842
    val margin = 42f
    val lineHeight = 16f
    val bottom = pageHeight - margin
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.BLACK
        textSize = 11f
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL)
    }
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.BLACK
        textSize = 15f
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
    }
    val document = PdfDocument()
    var pageNumber = 0
    var page: PdfDocument.Page? = null
    var y = 0f

    fun startPage() {
        require(pageNumber < 100) { "This document would exceed the 100-page export limit." }
        pageNumber += 1
        page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        y = margin
        if (pageNumber == 1) {
            page!!.canvas.drawText("FORMA document export", margin, y + titlePaint.textSize, titlePaint)
            y += 34f
        }
    }

    fun finishPage() {
        page?.let { document.finishPage(it) }
        page = null
    }

    try {
        startPage()
        val normalized = content.replace("\r\n", "\n").replace('\r', '\n')
        normalized.split('\n').forEach { originalLine ->
            var remaining = originalLine
            if (remaining.isEmpty()) {
                y += lineHeight
                if (y + lineHeight > bottom) {
                    finishPage()
                    startPage()
                }
            } else {
                while (remaining.isNotEmpty()) {
                    if (y + lineHeight > bottom) {
                        finishPage()
                        startPage()
                    }
                    val count = bodyPaint.breakText(remaining, true, pageWidth - margin * 2, null)
                        .coerceAtLeast(1)
                    val line = remaining.substring(0, count)
                    page!!.canvas.drawText(line, margin, y + bodyPaint.textSize, bodyPaint)
                    remaining = remaining.substring(count)
                    y += lineHeight
                }
            }
        }
        finishPage()
        return ByteArrayOutputStream().use { output ->
            document.writeTo(output)
            output.toByteArray()
        }
    } finally {
        page?.let { runCatching { document.finishPage(it) } }
        document.close()
    }
}
private fun createDocx(text: String): ByteArray {
    val body = buildString {
        text.split(Regex("\\r?\\n")).forEach { line ->
            append("""<w:p><w:r><w:t xml:space="preserve">""")
            append(xmlEscape(line))
            append("</w:t></w:r></w:p>")
        }
        append("""<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/></w:sectPr>""")
    }
    return ByteArrayOutputStream().use { output ->
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>""".toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>""".toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("word/document.xml"))
            zip.write("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>$body</w:body></w:document>""".toByteArray())
            zip.closeEntry()
        }
        output.toByteArray()
    }
}

private fun xmlEscape(value: String): String = value
    .filter { it == '\t' || it == '\n' || it == '\r' || it >= ' ' }
    .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    .replace("\"", "&quot;").replace("'", "&apos;")

@Composable
internal fun FormaToolActionCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(modifier = modifier.clickable(onClick = onClick)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
