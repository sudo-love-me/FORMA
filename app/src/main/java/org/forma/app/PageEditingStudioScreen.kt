package org.forma.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

private const val PAGE_EDITING_MAX_INPUT_BYTES = 25L * 1024L * 1024L
private const val PAGE_EDITING_MAX_OUTPUT_BYTES = 50L * 1024L * 1024L
private const val PAGE_EDITING_MAX_PARSER_STORAGE_BYTES = 64L * 1024L * 1024L
private const val PAGE_EDITING_LOG_TAG = "FormaPageEditing"

internal class PageEditingBoundedOutputStream(
    private val maximumBytes: Int
) : ByteArrayOutputStream() {
    init {
        require(maximumBytes >= 0) { "The output byte limit cannot be negative." }
    }

    override fun write(value: Int) {
        require(count < maximumBytes) { "The edited PDF exceeds the 50 MB output limit." }
        super.write(value)
    }

    override fun write(buffer: ByteArray, offset: Int, length: Int) {
        require(offset >= 0 && length >= 0 && offset <= buffer.size - length) {
            "Invalid PDF output buffer range."
        }
        require(length <= maximumBytes - count) {
            "The edited PDF exceeds the 50 MB output limit."
        }
        super.write(buffer, offset, length)
    }
}

@Composable
internal fun PageEditingStudioScreen(
    onClose: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sourceBytes by remember { mutableStateOf<ByteArray?>(null) }
    var sourceName by remember { mutableStateOf("FORMA-edited.pdf") }
    var pageCount by remember { mutableStateOf(0) }
    var selectedPage by remember { mutableStateOf(0) }
    var pageInput by remember { mutableStateOf("1") }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var annotation by remember { mutableStateOf("") }
    var pendingOutput by remember { mutableStateOf<ByteArray?>(null) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    fun renderSelectedPage(bytes: ByteArray, pageIndex: Int) {
        // Do not leave the previous page visible if the requested page fails to render.
        preview = null
        busy = true
        status = "Rendering page preview…"
        scope.launch {
            try {
                val rendered = withContext(Dispatchers.IO) {
                    renderPageEditingPreview(context, bytes, pageIndex)
                }
                preview = rendered
                status = "Page ${pageIndex + 1} of ${pageCount}."
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.w(PAGE_EDITING_LOG_TAG, "Page preview failed: " + failure.javaClass.simpleName)
                status = "FORMA could not render this page. The source PDF has not been changed."
            } finally {
                busy = false
            }
        }
    }

    val openPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) {
            status = "No PDF selected. Your files have not been changed."
        } else {
            busy = true
            status = "Opening the PDF locally…"
            scope.launch {
                try {
                    val loaded = withContext(Dispatchers.IO) {
                        val bytes = readPageEditingPdf(context, uri)
                        val count = countPageEditingPdfPages(context, bytes)
                        val name = queryPageEditingDisplayName(context, uri)
                        Triple(bytes, count, name)
                    }
                    val firstPagePreview = withContext(Dispatchers.IO) {
                        renderPageEditingPreview(context, loaded.first, 0)
                    }
                    sourceBytes = loaded.first
                    pendingOutput = null
                    pageCount = loaded.second
                    sourceName = loaded.third
                    selectedPage = 0
                    pageInput = "1"
                    annotation = ""
                    preview = firstPagePreview
                    status = "Page 1 of " + loaded.second + "."
                } catch (failure: InvalidPasswordException) {
                    status = "This PDF is encrypted. Password-protected PDF editing is not currently verified on this device."
                    Log.i(PAGE_EDITING_LOG_TAG, "Encrypted PDF editing is unsupported by the current runtime.")
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    Log.w(PAGE_EDITING_LOG_TAG, "PDF open failed: " + failure.javaClass.simpleName)
                    status = pageEditingSafeError(failure)
                } finally {
                    busy = false
                }
            }
        }
    }

    val savePdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { destination ->
        val bytes = pendingOutput
        if (destination == null || bytes == null) {
            if (destination == null) status = "Save cancelled. The source PDF remains unchanged."
        } else {
            busy = true
            status = "Saving and verifying the edited copy…"
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { saveAndVerifyPageEditingPdf(context, destination, bytes) }
                    sourceBytes = bytes
                    pendingOutput = null
                    status = "Edited PDF saved and verified. The original remains unchanged."
                    onSaved()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    Log.w(PAGE_EDITING_LOG_TAG, "PDF save failed: " + failure.javaClass.simpleName)
                    status = "Save could not be verified. The original PDF is unchanged. Check the destination before retrying."
                } finally {
                    busy = false
                }
            }
        }
    }

    DisposableEffect(preview) {
        val bitmapToDispose = preview
        onDispose { bitmapToDispose?.recycle() }
    }
    DisposableEffect(Unit) {
        onDispose {
            sourceBytes = null
            pendingOutput = null
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Page Editing Studio", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                    Text("PDF page notes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onClose, enabled = !busy) { Text("Close") }
            }
            Text(
                "Review pages and add a short text note to a selected page. FORMA creates a separate PDF copy; it never overwrites the source.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { openPdf.launch(arrayOf("application/pdf")) },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (sourceBytes == null) "Choose PDF" else "Choose a different PDF") }

            val currentPreview = preview
            if (currentPreview != null) {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(sourceName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Image(
                            bitmap = currentPreview.asImageBitmap(),
                            contentDescription = "Preview of PDF page ${selectedPage + 1}",
                            modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp)
                                .aspectRatio(currentPreview.width.toFloat() / currentPreview.height.toFloat())
                        )
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(
                                onClick = {
                                    val bytes = pendingOutput ?: sourceBytes
                                    if (bytes != null && selectedPage > 0) {
                                        selectedPage -= 1
                                        pageInput = (selectedPage + 1).toString()
                                        renderSelectedPage(bytes, selectedPage)
                                    }
                                },
                                enabled = !busy && selectedPage > 0
                            ) { Text("Previous") }
                            Text("Page ${selectedPage + 1} / ${pageCount}", style = MaterialTheme.typography.labelLarge)
                            OutlinedButton(
                                onClick = {
                                    val bytes = pendingOutput ?: sourceBytes
                                    if (bytes != null && selectedPage < pageCount - 1) {
                                        selectedPage += 1
                                        pageInput = (selectedPage + 1).toString()
                                        renderSelectedPage(bytes, selectedPage)
                                    }
                                },
                                enabled = !busy && selectedPage < pageCount - 1
                            ) { Text("Next") }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = pageInput,
                                onValueChange = { pageInput = it.take(10) },
                                modifier = Modifier.weight(1f),
                                label = { Text("Go to page") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            Button(
                                onClick = {
                                    val target = parsePdfPageNumber(pageInput, pageCount)
                                    val bytes = pendingOutput ?: sourceBytes
                                    if (target == null) {
                                        status = "Enter a page number from 1 to ${pageCount}."
                                    } else if (bytes != null) {
                                        selectedPage = target
                                        renderSelectedPage(bytes, target)
                                    }
                                },
                                enabled = !busy
                            ) { Text("Go") }
                        }
                    }
                }

                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("Add a text note", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = annotation,
                            onValueChange = { annotation = it.take(120) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Note text") },
                            supportingText = { Text("Up to 120 basic English characters. Added near the lower-left of the selected page.") },
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                val bytes = pendingOutput ?: sourceBytes
                                if (bytes == null) {
                                    status = "Choose a PDF first."
                                } else {
                                    val validatedText = try {
                                        validatePageEditingAnnotation(annotation)
                                    } catch (failure: IllegalArgumentException) {
                                        status = failure.message ?: "Enter valid note text."
                                        null
                                    }
                                    if (validatedText != null) {
                                        busy = true
                                        status = "Adding the note to page ${selectedPage + 1}…"
                                        scope.launch {
                                            try {
                                                val generated = withContext(Dispatchers.IO) {
                                                    addPageEditingAnnotation(context, bytes, selectedPage, validatedText)
                                                }
                                                pendingOutput = generated
                                                try {
                                                    val updatedPreview = withContext(Dispatchers.IO) {
                                                        renderPageEditingPreview(context, generated, selectedPage)
                                                    }
                                                    preview = updatedPreview
                                                    status = "Note added to the selected page. Review the updated preview and save a separate copy."
                                                } catch (cancelled: CancellationException) {
                                                    throw cancelled
                                                } catch (previewFailure: Exception) {
                                                    Log.w(PAGE_EDITING_LOG_TAG, "Edited PDF preview refresh failed: " + previewFailure.javaClass.simpleName)
                                                    status = "The note was added. Preview refresh failed, but the separate PDF copy is ready to save."
                                                }
                                            } catch (failure: InvalidPasswordException) {
                                                status = "This PDF is encrypted. Password-protected PDF editing is not currently verified on this device."
                                            } catch (cancelled: CancellationException) {
                                                throw cancelled
                                            } catch (failure: Exception) {
                                                Log.w(PAGE_EDITING_LOG_TAG, "PDF edit failed: " + failure.javaClass.simpleName)
                                                status = pageEditingSafeError(failure)
                                            } finally {
                                                busy = false
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !busy && annotation.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Add note to page") }
                    }
                }
            }

            val readyOutput = pendingOutput
            if (readyOutput != null && !busy) {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Review edited copy", style = MaterialTheme.typography.titleMedium)
                        Text("${readyOutput.size} bytes generated. Save it as a new PDF file.", style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { savePdf.launch(pageEditingOutputName(sourceName)) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Save separate PDF copy")
                        }
                    }
                }
            }

            if (busy) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator()
                    Text("Working locally…", color = MaterialTheme.colorScheme.primary)
                }
            }
            status?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

internal fun validatePageEditingAnnotation(value: String): String {
    val text = value.trim()
    require(text.isNotEmpty()) { "Enter the note text before continuing." }
    require(text.length <= 120) { "Notes are limited to 120 characters." }
    require(text.all { it.code in 32..126 }) {
        "Notes currently support basic English letters, numbers and punctuation only."
    }
    return text
}

internal fun pageEditingOutputName(sourceName: String): String {
    val base = sourceName.substringBeforeLast('.', sourceName)
        .replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_")
        .trim()
        .take(100)
        .ifBlank { "FORMA-edited" }
    return "${base}-edited.pdf"
}

private suspend fun readPageEditingPdf(context: Context, uri: Uri): ByteArray {
    val coroutineContext = currentCoroutineContext()
    coroutineContext.ensureActive()
    val output = ByteArrayOutputStream()
    context.contentResolver.openInputStream(uri)?.use { input ->
        val buffer = ByteArray(8192)
        var total = 0L
        val header = ByteArray(1024)
        var headerCount = 0
        while (true) {
            coroutineContext.ensureActive()
            val count = input.read(buffer)
            if (count < 0) break
            require(count.toLong() <= PAGE_EDITING_MAX_INPUT_BYTES - total) {
                "This PDF exceeds the 25 MB Page Editing Studio input limit."
            }
            if (headerCount < header.size) {
                val copied = minOf(count, header.size - headerCount)
                System.arraycopy(buffer, 0, header, headerCount, copied)
                headerCount += copied
            }
            total += count
            output.write(buffer, 0, count)
        }
        require(total >= 5L && String(header, 0, headerCount, Charsets.US_ASCII).contains("%PDF-")) {
            "The selected file does not have a valid PDF header."
        }
    } ?: error("FORMA could not read the selected PDF.")
    return output.toByteArray()
}

private suspend fun countPageEditingPdfPages(context: Context, bytes: ByteArray): Int {
    currentCoroutineContext().ensureActive()
    PDFBoxResourceLoader.init(context.applicationContext)
    return withPageEditingPdfDocument(context, bytes) { document ->
        validatePdfPageCount(document.numberOfPages)
        document.numberOfPages
    }
}

private suspend inline fun <T> withPageEditingPdfDocument(
    context: Context,
    bytes: ByteArray,
    action: (PDDocument) -> T
): T {
    val coroutineContext = currentCoroutineContext()
    coroutineContext.ensureActive()
    val temporaryPdf = File.createTempFile("forma-page-edit-", ".pdf", context.cacheDir)
    try {
        FileOutputStream(temporaryPdf).use { output ->
            output.write(bytes)
            output.fd.sync()
        }
        coroutineContext.ensureActive()
        val memoryUsage = MemoryUsageSetting
            .setupTempFileOnly(PAGE_EDITING_MAX_PARSER_STORAGE_BYTES)
            .setTempDir(context.cacheDir)
        val result = PDDocument.load(temporaryPdf, "", memoryUsage).use { document ->
            coroutineContext.ensureActive()
            action(document)
        }
        coroutineContext.ensureActive()
        return result
    } finally {
        if (temporaryPdf.exists() && !temporaryPdf.delete()) {
            Log.w(PAGE_EDITING_LOG_TAG, "Temporary PDF processing file could not be deleted.")
        }
    }
}

private suspend fun renderPageEditingPreview(context: Context, bytes: ByteArray, pageIndex: Int): Bitmap {
    val coroutineContext = currentCoroutineContext()
    coroutineContext.ensureActive()
    val file = File.createTempFile("forma-page-preview-", ".pdf", context.cacheDir)
    try {
        FileOutputStream(file).use { output ->
            output.write(bytes)
            output.fd.sync()
        }
        coroutineContext.ensureActive()
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                require(pageIndex in 0 until renderer.pageCount) { "The selected PDF page is outside the document." }
                renderer.openPage(pageIndex).use { page ->
                    val size = calculatePdfRenderSize(page.width, page.height)
                    val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
                    try {
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        coroutineContext.ensureActive()
                        return bitmap
                    } catch (failure: Throwable) {
                        bitmap.recycle()
                        throw failure
                    }
                }
            }
        }
    } finally {
        if (file.exists() && !file.delete()) {
            Log.w(PAGE_EDITING_LOG_TAG, "Temporary PDF preview could not be deleted.")
        }
    }
}

private suspend fun addPageEditingAnnotation(context: Context, bytes: ByteArray, pageIndex: Int, text: String): ByteArray {
    currentCoroutineContext().ensureActive()
    val validatedText = validatePageEditingAnnotation(text)
    PDFBoxResourceLoader.init(context.applicationContext)
    return withPageEditingPdfDocument(context, bytes) { document ->
        validatePdfPageCount(document.numberOfPages)
        require(pageIndex in 0 until document.numberOfPages) { "The selected PDF page is outside the document." }
        val page = document.getPage(pageIndex)
        val box = page.cropBox
        val font = PDType1Font.HELVETICA
        val availableWidth = (box.width - 72f).coerceAtLeast(1f)
        val measuredAtTwelve = font.getStringWidth(validatedText) / 1000f * 12f
        val fontSize = if (measuredAtTwelve <= availableWidth) 12f else 12f * availableWidth / measuredAtTwelve
        require(fontSize >= 7f && box.height >= 48f) {
            "This page is too small to place the note safely."
        }
        val x = box.lowerLeftX + 36f
        val y = box.lowerLeftY + 24f
        PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true).use { stream ->
            stream.beginText()
            stream.setFont(font, fontSize)
            stream.setNonStrokingColor(0.71f, 0.33f, 0.05f)
            stream.newLineAtOffset(x, y)
            stream.showText(validatedText)
            stream.endText()
        }
        val output = PageEditingBoundedOutputStream(PAGE_EDITING_MAX_OUTPUT_BYTES.toInt())
        document.save(output)
        output.toByteArray().also { result ->
            require(result.isNotEmpty()) { "The edited PDF is empty." }
        }
    }
}

private fun saveAndVerifyPageEditingPdf(context: Context, destination: Uri, bytes: ByteArray) {
    require(bytes.isNotEmpty() && bytes.size.toLong() <= PAGE_EDITING_MAX_OUTPUT_BYTES) {
        "The generated PDF is outside the supported size limit."
    }
    val expected = MessageDigest.getInstance("SHA-256").digest(bytes)
    context.contentResolver.openOutputStream(destination, "wt")?.use { output ->
        output.write(bytes)
        output.flush()
    } ?: error("The selected save location could not be opened.")

    val actual = context.contentResolver.openInputStream(destination)?.use { input ->
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8192)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            require(count.toLong() <= PAGE_EDITING_MAX_OUTPUT_BYTES - total) {
                "The saved PDF exceeds the supported size limit."
            }
            total += count
            digest.update(buffer, 0, count)
        }
        digest.digest()
    } ?: error("The saved PDF could not be reopened for verification.")
    require(MessageDigest.isEqual(expected, actual)) { "The saved PDF does not match the generated file." }

    try {
        RecentDocumentStore.remember(context, destination)
    } catch (failure: Exception) {
        Log.w(PAGE_EDITING_LOG_TAG, "PDF saved; recent-document indexing failed: " + failure.javaClass.simpleName)
    }
}

private fun queryPageEditingDisplayName(context: Context, uri: Uri): String {
    var name = "document.pdf"
    context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (index >= 0) name = cursor.getString(index) ?: name
        }
    }
    return name.take(255)
}

private fun pageEditingSafeError(failure: Exception): String {
    val message = failure.message.orEmpty()
    return when {
        failure is SecurityException ->
            "FORMA could not access this PDF. Choose it again and grant access."
        message.contains("25 MB", ignoreCase = true) ||
            message.contains("50 MB", ignoreCase = true) ||
            message.contains("10,000-page", ignoreCase = true) ||
            message.contains("valid PDF header", ignoreCase = true) ||
            message.contains("too small", ignoreCase = true) ->
            message
        else ->
            "FORMA could not safely edit this PDF. Check that it is a valid, readable PDF and try again."
    }
}
