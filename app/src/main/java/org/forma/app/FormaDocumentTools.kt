package org.forma.app

import android.content.Context
import android.graphics.BitmapFactory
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
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

internal enum class FormaDocumentTool(val title: String, val description: String) {
    EDIT_PDF("Edit PDF", "Add a text annotation to the first page of a PDF."),
    PDF_SIGNATURE("PDF Signature", "Add a typed name to the first page. This is not a certificate-backed digital signature."),
    CONVERT("Convert", "Convert a text-based PDF into an editable Word document or plain text."),
    IMAGE_TO_PDF("Image to PDF", "Create a PDF from one image."),
    PDF_TO_WORD("PDF to Word", "Extract selectable PDF text into a simple Word document.")
}

private enum class ConversionTarget { WORD, TEXT }
private data class ToolOutput(val bytes: ByteArray, val mimeType: String, val fileName: String)

@Composable
internal fun FormaDocumentToolScreen(tool: FormaDocumentTool, onClose: () -> Unit, onSaved: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var annotation by rememberSaveable(tool) { mutableStateOf("") }
    var conversionTarget by rememberSaveable(tool) { mutableStateOf(ConversionTarget.WORD) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var pendingOutput by remember { mutableStateOf<ToolOutput?>(null) }

    val savePdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        saveToolOutput(context, scope, uri, pendingOutput, { busy = it }, { status = it }, onSaved) { pendingOutput = null }
    }
    val saveWord = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.wordprocessingml.document")) { uri ->
        saveToolOutput(context, scope, uri, pendingOutput, { busy = it }, { status = it }, onSaved) { pendingOutput = null }
    }
    val saveText = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        saveToolOutput(context, scope, uri, pendingOutput, { busy = it }, { status = it }, onSaved) { pendingOutput = null }
    }
    val openInput = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            busy = true
            status = "Processing locally on this device…"
            scope.launch {
                try {
                    val result = withContext(Dispatchers.IO) { createToolOutput(context, uri, tool, annotation, conversionTarget) }
                    pendingOutput = result
                    status = "Ready to save. Choose a destination."
                    when (result.mimeType) {
                        "application/pdf" -> savePdf.launch(result.fileName)
                        "text/plain" -> saveText.launch(result.fileName)
                        else -> saveWord.launch(result.fileName)
                    }
                } catch (failure: Exception) {
                    status = failure.message ?: "FORMA could not process this file."
                } finally {
                    busy = false
                }
            }
        } else status = "No file selected."
    }

    val needsText = tool == FormaDocumentTool.EDIT_PDF || tool == FormaDocumentTool.PDF_SIGNATURE
    val isImageInput = tool == FormaDocumentTool.IMAGE_TO_PDF
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(tool.title, style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = onClose, enabled = !busy) { Text("Close") }
            }
            Text(tool.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (needsText) {
                OutlinedTextField(
                    value = annotation,
                    onValueChange = { annotation = it.take(120) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (tool == FormaDocumentTool.PDF_SIGNATURE) "Name to place on PDF" else "Annotation text") },
                    supportingText = { Text(if (tool == FormaDocumentTool.PDF_SIGNATURE) "Typed signature only; not a verified digital signature." else "Placed near the bottom of page one.") },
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
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your files stay on this device", style = MaterialTheme.typography.titleMedium)
                    Text("FORMA creates a separate output file. It does not upload your document or overwrite the original.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Button(
                onClick = { status = null; openInput.launch(if (isImageInput) arrayOf("image/*") else arrayOf("application/pdf")) },
                enabled = !busy && (!needsText || annotation.isNotBlank()),
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isImageInput) "Choose image" else "Choose PDF") }
            if (busy) Text("Working…", color = MaterialTheme.colorScheme.primary)
            status?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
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
                context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(output.bytes) }
                    ?: error("The selected save location could not be opened.")
            }
            RecentDocumentStore.remember(context, uri)
            setStatus("Saved " + output.fileName + ".")
            clearOutput()
            onSaved()
        } catch (failure: Exception) {
            setStatus("Save failed. Your original file is unchanged. " + (failure.message ?: "Try another location."))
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
        FormaDocumentTool.EDIT_PDF -> ToolOutput(addPdfText(context, bytes, annotation, false), "application/pdf", "FORMA-edited.pdf")
        FormaDocumentTool.PDF_SIGNATURE -> ToolOutput(addPdfText(context, bytes, annotation, true), "application/pdf", "FORMA-signed-copy.pdf")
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

private fun createDocx(text: String): ByteArray {
    val body = buildString {
        text.split(Regex("\\r?\\n")).forEach { line ->
            append("<w:p><w:r><w:t xml:space=\\"preserve\\">")
            append(xmlEscape(line))
            append("</w:t></w:r></w:p>")
        }
        append("<w:sectPr><w:pgSz w:w=\\"11906\\" w:h=\\"16838\\"/><w:pgMar w:top=\\"1440\\" w:right=\\"1440\\" w:bottom=\\"1440\\" w:left=\\"1440\\"/></w:sectPr>")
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
