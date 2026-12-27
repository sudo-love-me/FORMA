package org.forma.app

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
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
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.Writer
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private const val PDF_TO_WORD_MAX_SOURCE_BYTES = 15L * 1024L * 1024L
private const val PDF_TO_WORD_MAX_PAGES = 500
private const val PDF_TO_WORD_MAX_TEXT_CHARS = 2_000_000
private const val PDF_TO_WORD_MAX_OUTPUT_BYTES = 10 * 1024 * 1024
private const val PDF_TO_WORD_MAX_PARSER_STORAGE_BYTES = 64L * 1024L * 1024L
private const val PDF_TO_WORD_PREVIEW_CHARS = 900
private const val DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

internal data class PdfToWordAnalysis(
    val sourceName: String,
    val pageCount: Int,
    val pagesWithText: Int,
    val characterCount: Int,
    val pageText: List<String>
)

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

    val openPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) {
            status = "No PDF selected. Your files have not been changed."
        } else {
            busy = true
            status = "Reading and analysing the PDF on this device…"
            analysis = null
            sourceName = null
            pendingDocx = null
            scope.launch {
                try {
                    val result = withContext(Dispatchers.IO) {
                        analysePdfForWord(context, uri)
                    }
                    sourceName = result.sourceName
                    analysis = result
                    outputName = pdfToWordOutputName(result.sourceName)
                    status = if (result.pagesWithText == result.pageCount) {
                        "Text extraction is ready. Review the preview before creating the Word file."
                    } else {
                        "Pages without selectable text will be blank in Word. OCR is not included."
                    }
                } catch (failure: Exception) {
                    status = pdfToWordSafeError(failure)
                } finally {
                    busy = false
                }
            }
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
                        onClick = { openPdf.launch(arrayOf("application/pdf", "application/octet-stream")) },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (analysis == null) "Choose PDF" else "Choose a different PDF")
                    }
                }
            }

            if (analysis != null) {
                val report = analysis!!
                Text("Conversion overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PdfToWordMetric("Pages", report.pageCount.toString(), Modifier.weight(1f))
                    PdfToWordMetric("Text pages", "${report.pagesWithText}", Modifier.weight(1f))
                    PdfToWordMetric("Characters", report.characterCount.toString(), Modifier.weight(1f))
                }
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Text preview", style = MaterialTheme.typography.titleMedium)
                        val preview = report.pageText.joinToString("\n\n") { it }.take(PDF_TO_WORD_PREVIEW_CHARS)
                        Text(
                            preview.ifBlank { "No selectable text was found." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 8,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (report.characterCount > PDF_TO_WORD_PREVIEW_CHARS) {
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

            if (busy) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text("Working…", Modifier.padding(start = 10.dp), color = MaterialTheme.colorScheme.primary)
                }
            }
            status?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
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
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Conversion Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = { settingsOpen = false }, Modifier.align(Alignment.CenterEnd)) { Text("Done") }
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
                        Button(onClick = { settingsOpen = false }, Modifier.fillMaxWidth().height(48.dp)) { Text("Done") }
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

private fun analysePdfForWord(context: Context, uri: Uri): PdfToWordAnalysis {
    val temporaryPdf = File.createTempFile("forma-pdf-to-word-", ".pdf", context.cacheDir)
    try {
        val sourceName = queryPdfDisplayName(context, uri)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(temporaryPdf).use { output ->
                val buffer = ByteArray(8192)
                var total = 0L
                val headerBytes = ByteArray(1024)
                var headerCount = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (headerCount < headerBytes.size) {
                        val copied = minOf(count, headerBytes.size - headerCount)
                        System.arraycopy(buffer, 0, headerBytes, headerCount, copied)
                        headerCount += copied
                    }
                    total += count
                    require(total <= PDF_TO_WORD_MAX_SOURCE_BYTES) { "PDFs larger than 15 MB are not supported yet." }
                    output.write(buffer, 0, count)
                }
                val header = String(headerBytes, 0, headerCount, Charsets.US_ASCII)
                require(total >= 5L && header.contains("%PDF-")) {
                    "The selected file does not have a valid PDF header."
                }
                output.fd.sync()
            }
        } ?: error("FORMA could not read the selected PDF.")
        return extractPdfTextFromFile(context, temporaryPdf, sourceName)
    } finally {
        temporaryPdf.delete()
    }
}

internal fun extractPdfTextFromFile(
    context: Context,
    pdfFile: File,
    sourceName: String
): PdfToWordAnalysis {
    PDFBoxResourceLoader.init(context.applicationContext)
    PDDocument.load(
        pdfFile,
        MemoryUsageSetting.setupTempFileOnly(PDF_TO_WORD_MAX_PARSER_STORAGE_BYTES).setTempDir(context.cacheDir)
    ).use { document ->
        require(!document.isEncrypted) {
            "This PDF is password-protected. Unlocking is not available in this conversion workflow yet."
        }
        val pageCount = document.numberOfPages
        require(pageCount in 1..PDF_TO_WORD_MAX_PAGES) {
            "This PDF must contain between 1 and 500 pages."
        }
        val pageText = ArrayList<String>(pageCount)
        var totalRawCharacters = 0
        var totalCharacters = 0
        var pagesWithText = 0
        for (pageIndex in 1..pageCount) {
            val stripper = PDFTextStripper().apply {
                sortByPosition = true
                startPage = pageIndex
                endPage = pageIndex
            }
            val boundedWriter = PdfToWordBoundedWriter(PDF_TO_WORD_MAX_TEXT_CHARS - totalRawCharacters)
            stripper.writeText(document, boundedWriter)
            val rawText = boundedWriter.toString()
            totalRawCharacters = Math.addExact(totalRawCharacters, rawText.length)
            val text = rawText.replace("\u0000", "").trim()
            totalCharacters = Math.addExact(totalCharacters, text.length)
            if (text.isNotBlank()) pagesWithText += 1
            pageText += text
        }
        require(pagesWithText > 0) {
            "No selectable text was found. This PDF may contain scanned pages; OCR is not included."
        }
        return PdfToWordAnalysis(sourceName, pageCount, pagesWithText, totalCharacters, pageText)
    }
}

private fun queryPdfDisplayName(context: Context, uri: Uri): String {
    var result = "document.pdf"
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) result = cursor.getString(index) ?: result
        }
    }
    return result.take(255)
}

private fun pdfToWordOutputName(sourceName: String): String {
    val base = sourceName.substringBeforeLast('.', sourceName)
        .replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_")
        .trim().take(100).ifBlank { "FORMA-document" }
    return "$base.docx"
}

internal fun createPdfToWordDocx(pageText: List<String>, keepPageBreaks: Boolean): ByteArray {
    require(pageText.isNotEmpty() && pageText.size <= PDF_TO_WORD_MAX_PAGES) { "The PDF page count is outside the supported range." }
    var totalChars = 0L
    pageText.forEach { page ->
        totalChars += page.length
        require(totalChars <= PDF_TO_WORD_MAX_TEXT_CHARS) { "Extracted text exceeds the supported limit." }
    }
    require(pageText.any { it.isNotBlank() }) { "There is no selectable text to convert." }

    val documentXml = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>""")
        pageText.forEachIndexed { pageIndex, page ->
            if (pageIndex > 0 && keepPageBreaks) {
                append("""<w:p><w:r><w:br w:type="page"/></w:r></w:p>""")
            }
            page.replace("\r\n", "\n").replace('\r', '\n').split('\n').forEach { line ->
                append("""<w:p><w:r><w:t xml:space="preserve">""")
                append(escapeXml10(line))
                append("</w:t></w:r></w:p>")
            }
        }
        append("""<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/></w:sectPr></w:body></w:document>""")
    }
    val output = ByteArrayOutputStream()
    ZipOutputStream(output).use { zip ->
        fun addEntry(name: String, value: String) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(value.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        addEntry(
            "[Content_Types].xml",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>"""
        )
        addEntry(
            "_rels/.rels",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>"""
        )
        addEntry("word/document.xml", documentXml)
    }
    val bytes = output.toByteArray()
    require(bytes.isNotEmpty() && bytes.size <= PDF_TO_WORD_MAX_OUTPUT_BYTES) {
        "The Word document exceeds the 10 MB output limit."
    }
    return bytes
}

internal fun escapeXml10(value: String): String {
    val result = StringBuilder(value.length)
    var index = 0
    while (index < value.length) {
        val codePoint = Character.codePointAt(value, index)
        index += Character.charCount(codePoint)
        val valid = codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD ||
            codePoint in 0x20..0xD7FF || codePoint in 0xE000..0xFFFD ||
            codePoint in 0x10000..0x10FFFF
        if (!valid) continue
        when (codePoint) {
            0x26 -> result.append("&amp;")
            0x3C -> result.append("&lt;")
            0x3E -> result.append("&gt;")
            0x22 -> result.append("&quot;")
            0x27 -> result.append("&apos;")
            else -> result.appendCodePoint(codePoint)
        }
    }
    return result.toString()
}

private fun saveAndVerifyDocx(context: Context, destination: Uri, bytes: ByteArray) {
    val expectedDigest = MessageDigest.getInstance("SHA-256").digest(bytes)
    context.contentResolver.openOutputStream(destination, "wt")?.use { output ->
        output.write(bytes)
        output.flush()
    } ?: error("The selected save location could not be opened.")
        val actualDigest = context.contentResolver.openInputStream(destination)?.use { input ->
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total = Math.addExact(total, count)
                require(total <= PDF_TO_WORD_MAX_OUTPUT_BYTES) { "The saved document exceeds the supported size." }
                digest.update(buffer, 0, count)
            }
            digest.digest()
        } ?: error("The saved document could not be reopened for verification.")
        require(MessageDigest.isEqual(expectedDigest, actualDigest)) {
            "The saved document did not match the generated Word file."
        }
    runCatching { RecentDocumentStore.remember(context, destination) }
}

private class PdfToWordBoundedWriter(private val maximumCharacters: Int) : Writer() {
    private val content = StringBuilder(minOf(maximumCharacters.coerceAtLeast(0), 16_384))

    override fun write(buffer: CharArray, offset: Int, length: Int) {
        require(offset >= 0 && length >= 0 && offset <= buffer.size - length) {
            "Invalid text extraction buffer bounds."
        }
        ensureCapacity(length)
        content.append(buffer, offset, length)
    }

    override fun write(value: String, offset: Int, length: Int) {
        require(offset >= 0 && length >= 0 && offset <= value.length - length) {
            "Invalid text extraction string bounds."
        }
        ensureCapacity(length)
        content.append(value, offset, offset + length)
    }

    override fun write(value: Int) {
        ensureCapacity(1)
        content.append(value.toChar())
    }

    private fun ensureCapacity(length: Int) {
        if (length > maximumCharacters - content.length) {
            throw IOException("Extracted text exceeds the 2-million-character safety limit.")
        }
    }

    override fun flush() = Unit
    override fun close() = Unit
    override fun toString(): String = content.toString()
}

private fun pdfToWordSafeError(failure: Exception): String {
    val message = failure.message.orEmpty()
    return when {
        failure is SecurityException -> "FORMA cannot access this PDF. Choose it again and grant access."
        message.contains("password", ignoreCase = true) || message.contains("encrypted", ignoreCase = true) ->
            "This PDF is password-protected. Unlocking is not available in this conversion workflow yet."
        message.contains("No selectable text", ignoreCase = true) || message.contains("OCR", ignoreCase = true) ->
            "No selectable text was found. This may be a scanned PDF; OCR is not included."
        message.contains("15 MB", ignoreCase = true) ||
            message.contains("500 pages", ignoreCase = true) ||
            message.contains("2-million-character", ignoreCase = true) ||
            message.contains("10 MB", ignoreCase = true) ||
            message.contains("PDF header", ignoreCase = true) ->
            message
        else -> "FORMA could not safely convert this PDF. Check that it is a valid, readable PDF and try again."
    }
}
