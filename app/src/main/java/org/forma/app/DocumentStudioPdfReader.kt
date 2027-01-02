package org.forma.app

import android.content.Context
import android.graphics.Rect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.DocumentsContract
import android.os.ParcelFileDescriptor
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import kotlin.math.min

private const val PDF_READER_MAX_RENDER_PIXELS = 6_000_000L
private const val PDF_READER_MAX_PAGE_DIMENSION = 20_000
private const val PDF_READER_MAX_PAGES = 20_000

private data class DocumentStudioPage(
    val bitmap: Bitmap,
    val pageCount: Int
)

@Composable
internal fun DocumentStudioPdfReader(
    uri: Uri,
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    onReselect: () -> Unit,
    openToolkitOnLaunch: Boolean = false
) {
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()
    val defaultOutputDirectory = LocalFormaDefaultOutputDirectory.current
    val requestDefaultOutputDirectory = LocalFormaRequestDefaultOutputDirectory.current
    var documentName by remember(uri) { mutableStateOf("PDF document") }
    var pageIndex by rememberSaveable(uri.toString()) { mutableStateOf(0) }
    var pageCount by remember(uri) { mutableStateOf(0) }
    var pageInput by rememberSaveable(uri.toString()) { mutableStateOf("1") }
    var pageInputError by rememberSaveable(uri.toString()) { mutableStateOf<String?>(null) }
    var pageBitmap by remember(uri, pageIndex) { mutableStateOf<Bitmap?>(null) }
    var errorMessage by remember(uri, pageIndex) { mutableStateOf<String?>(null) }
    var isLoading by remember(uri, pageIndex) { mutableStateOf(true) }
    var canReselect by remember(uri, pageIndex) { mutableStateOf(false) }

    var fileToolkitOpen by rememberSaveable(uri.toString()) { mutableStateOf(openToolkitOnLaunch) }
    var exportStatus by remember(uri) { mutableStateOf<String?>(null) }
    val exportScope = rememberCoroutineScope()

    val saveLongImage = rememberLauncherForActivityResult(
        FormaCreateDocumentContract()
    ) { destination ->
        if (destination != null) {
            exportScope.launch {
                exportStatus = try {
                    withContext(Dispatchers.IO) {
                        exportPdfAsLongImage(context, uri, destination)
                    }
                    "Long image exported successfully."
                } catch (failure: Exception) {
                    "Long image export failed. ${safeFormaFileError(failure, "Try a smaller PDF.")}"
                }
            }
        } else {
            exportStatus = "Export cancelled."
        }
    }

    val savePageImages = rememberLauncherForActivityResult(
        FormaCreateDocumentContract()
    ) { destination ->
        if (destination != null) {
            exportScope.launch {
                exportStatus = try {
                    withContext(Dispatchers.IO) {
                        exportPdfPagesAsZip(context, uri, destination)
                    }
                    "Page images exported successfully."
                } catch (failure: Exception) {
                    "Page image export failed. ${safeFormaFileError(failure, "Try a smaller PDF.")}"
                }
            }
        } else {
            exportStatus = "Export cancelled."
        }
    }

    val savePdfCopy = rememberLauncherForActivityResult(
        FormaCreateDocumentContract()
    ) { destination ->
        if (destination != null) {
            exportScope.launch {
                exportStatus = try {
                    withContext(Dispatchers.IO) {
                        copyPdfToDestination(context, uri, destination)
                    }
                    "PDF copy exported successfully."
                } catch (failure: Exception) {
                    "PDF export failed. ${safeFormaFileError(failure, "Choose another destination.")}"
                }
            }
        } else {
            exportStatus = "Export cancelled."
        }
    }

    DisposableEffect(pageBitmap) {
        val bitmap = pageBitmap
        onDispose {
            if (bitmap != null && !bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }

    LaunchedEffect(uri) {
        documentName = loadDocumentDisplayName(context, uri)
    }

    LaunchedEffect(uri, pageIndex) {
        isLoading = true
        errorMessage = null
        canReselect = false
        try {
            val result = renderDocumentStudioPage(
                context = context,
                uri = uri,
                pageIndex = pageIndex,
                maxWidth = 1400,
                maxHeight = 5000
            )
            pageBitmap = result.bitmap
            pageCount = result.pageCount
            pageInput = (pageIndex + 1).toString()
        } catch (failure: Exception) {
            pageBitmap = null
            errorMessage = safeFormaFileError(failure, "FORMA could not render this PDF page.")
            canReselect = isRecoverableDocumentAccessFailure(failure)
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onClose) { Text("Back to Files") }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = documentName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                if (pageCount > 0) {
                    Text(
                        text = "$pageCount pages",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TextButton(onClick = { fileToolkitOpen = true }) { Text("File Toolkit") }
        }

        FormaMotionStatusText(
            text = exportStatus,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )

        if (fileToolkitOpen) {
            AlertDialog(
                onDismissRequest = { fileToolkitOpen = false },
                title = { Text("File Toolkit") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = {
                                fileToolkitOpen = false
                                launchFormaCreateDocument(saveLongImage, FormaCreateDocumentRequest("image/jpeg", "${documentName.substringBeforeLast('.', documentName)}-long.jpg", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Export Long Image") }
                        TextButton(
                            onClick = {
                                fileToolkitOpen = false
                                launchFormaCreateDocument(savePageImages, FormaCreateDocumentRequest("application/zip", "${documentName.substringBeforeLast('.', documentName)}-pages.zip", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Export Images by Page") }
                        TextButton(
                            onClick = {
                                fileToolkitOpen = false
                                launchFormaCreateDocument(savePdfCopy, FormaCreateDocumentRequest("application/pdf", "${documentName.substringBeforeLast('.', documentName)}-copy.pdf", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Export as PDF") }
                        TextButton(
                            onClick = { fileToolkitOpen = false },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = false
                        ) { Text("AI Spell Check — on-device model required") }
                        Text(
                            "AI Spell Check will stay unavailable until FORMA includes a verified, bundled on-device language model. No document text is sent to a server.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { fileToolkitOpen = false }) { Text("Close") }
                }
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> Text("Rendering page…")
                    errorMessage != null -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                        if (canReselect) {
                            Button(onClick = onReselect) { Text("Choose this file again") }
                        }
                    }
                    pageBitmap != null -> androidx.compose.animation.AnimatedVisibility(
                        visible = pageBitmap != null,
                        enter = if (motionEnabled) {
                            androidx.compose.animation.fadeIn(
                                androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                            ) + androidx.compose.animation.scaleIn(
                                initialScale = 0.99f,
                                animationSpec = androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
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
                        Image(
                            bitmap = pageBitmap!!.asImageBitmap(),
                            contentDescription = "PDF page ${pageIndex + 1}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                onClick = { pageIndex = (pageIndex - 1).coerceAtLeast(0) },
                enabled = pageCount > 0 && pageIndex > 0
            ) { Text("Previous") }

            OutlinedTextField(
                value = pageInput,
                onValueChange = { input ->
                    if (input.length <= 6 && input.all(Char::isDigit)) {
                        pageInput = input
                        pageInputError = null
                    }
                },
                modifier = Modifier.width(88.dp),
                label = { Text("Page") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Button(
                onClick = {
                    val requestedPage = parseDocumentStudioPageNumber(pageInput, pageCount)
                    if (requestedPage != null) {
                        pageInputError = null
                        pageIndex = requestedPage - 1
                    } else {
                        pageInputError = "Enter a page from 1 to $pageCount."
                    }
                },
                enabled = pageCount > 0 && pageInput.isNotBlank()
            ) { Text("Jump") }

            Spacer(Modifier.weight(1f))

            TextButton(
                onClick = { pageIndex = (pageIndex + 1).coerceAtMost(pageCount - 1) },
                enabled = pageCount > 0 && pageIndex < pageCount - 1
            ) { Text("Next") }
        }

        pageInputError?.let { validationMessage ->
            Text(
                text = validationMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (pageCount > 0) {
            Text(
                text = "Pages",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(count = pageCount, key = { index -> "pdf-page-$index" }) { index ->
                    DocumentStudioPageThumbnail(
                        uri = uri,
                        pageIndex = index,
                        selected = index == pageIndex,
                        motionEnabled = motionEnabled,
                        onClick = { pageIndex = index }
                    )
                }
            }
        }
    }
}

@Composable
private fun DocumentStudioPageThumbnail(
    uri: Uri,
    pageIndex: Int,
    selected: Boolean,
    motionEnabled: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.dp else 1.dp,
        animationSpec = tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0),
        label = "pdf-page-selection-border-width"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0),
        label = "pdf-page-selection-border-color"
    )
    var thumbnail by remember(uri, pageIndex) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(uri, pageIndex) { mutableStateOf(false) }

    DisposableEffect(thumbnail) {
        val bitmap = thumbnail
        onDispose {
            if (bitmap != null && !bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }

    LaunchedEffect(uri, pageIndex) {
        try {
            thumbnail = renderDocumentStudioPage(
                context = context,
                uri = uri,
                pageIndex = pageIndex,
                maxWidth = 88,
                maxHeight = 124
            ).bitmap
        } catch (_: Exception) {
            failed = true
        }
    }

    Column(
        modifier = Modifier
            .width(76.dp)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
            .semantics { contentDescription = "Open page ${pageIndex + 1}" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(92.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                thumbnail != null -> Image(
                    bitmap = thumbnail!!.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                failed -> Text("—", color = MaterialTheme.colorScheme.error)
                else -> Text("…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(
            text = (pageIndex + 1).toString(),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

private suspend fun renderDocumentStudioPage(
    context: Context,
    uri: Uri,
    pageIndex: Int,
    maxWidth: Int,
    maxHeight: Int
): DocumentStudioPage = withContext(Dispatchers.IO) {
    require(maxWidth > 0 && maxHeight > 0) { "Invalid PDF render dimensions." }
    val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
        ?: throw FileNotFoundException("FORMA could not find this PDF.")

    descriptor.use { fileDescriptor ->
        PdfRenderer(fileDescriptor).use { renderer ->
            require(renderer.pageCount in 1..PDF_READER_MAX_PAGES) {
                "This PDF has an unsupported page count."
            }
            require(pageIndex in 0 until renderer.pageCount) {
                "That PDF page does not exist."
            }

            renderer.openPage(pageIndex).use { page ->
                val sourceWidth = page.width
                val sourceHeight = page.height
                require(
                    sourceWidth in 1..PDF_READER_MAX_PAGE_DIMENSION &&
                        sourceHeight in 1..PDF_READER_MAX_PAGE_DIMENSION
                ) { "This PDF page has dimensions FORMA cannot safely render." }

                val scaleForWidth = maxWidth.toDouble() / sourceWidth.toDouble()
                val scaleForHeight = maxHeight.toDouble() / sourceHeight.toDouble()
                val scaleForPixels = kotlin.math.sqrt(
                    PDF_READER_MAX_RENDER_PIXELS.toDouble() /
                        (sourceWidth.toDouble() * sourceHeight.toDouble())
                )
                val scale = min(scaleForWidth, min(scaleForHeight, scaleForPixels))
                val targetWidth = (sourceWidth * scale).toInt().coerceAtLeast(1)
                val targetHeight = (sourceHeight * scale).toInt().coerceAtLeast(1)
                val pixelCount = targetWidth.toLong() * targetHeight.toLong()
                require(pixelCount in 1..PDF_READER_MAX_RENDER_PIXELS) {
                    "This PDF page exceeds FORMA's rendering limit."
                }

                val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                try {
                    bitmap.eraseColor(AndroidColor.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    DocumentStudioPage(bitmap, renderer.pageCount)
                } catch (failure: Exception) {
                    bitmap.recycle()
                    throw failure
                } catch (failure: OutOfMemoryError) {
                    bitmap.recycle()
                    throw IllegalStateException("There is not enough memory to render this PDF page.", failure)
                }
            }
        }
    }
}

private suspend fun loadDocumentDisplayName(context: Context, uri: Uri): String =
    withContext(Dispatchers.IO) {
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) cursor.getString(nameIndex)?.take(160) else null
                } else null
            } ?: "PDF document"
        } catch (_: Exception) {
            "PDF document"
        }
    }

internal fun parseDocumentStudioPageNumber(input: String, pageCount: Int): Int? {
    if (pageCount !in 1..PDF_READER_MAX_PAGES) return null
    val requestedPage = input.trim().toIntOrNull() ?: return null
    return requestedPage.takeIf { it in 1..pageCount }
}


private const val PDF_TOOLKIT_MAX_SOURCE_BYTES = 100L * 1024L * 1024L
private const val PDF_TOOLKIT_MAX_LONG_IMAGE_PIXELS = 8_000_000L
private const val PDF_TOOLKIT_MAX_LONG_IMAGE_HEIGHT = 30_000
private const val PDF_TOOLKIT_MAX_PAGE_EXPORTS = 200
private const val PDF_TOOLKIT_MAX_PAGE_IMAGE_PIXELS = 2_000_000L
private const val PDF_TOOLKIT_MAX_ZIP_BYTES = 80L * 1024L * 1024L

internal fun copyPdfToDestination(context: Context, source: Uri, destination: Uri) {
    var outputOpened = false
    try {
        val input = context.contentResolver.openInputStream(source)
            ?: throw FileNotFoundException("FORMA could not read this PDF.")
        input.use { sourceStream ->
            val header = ByteArray(5)
            var headerBytes = 0
            while (headerBytes < header.size) {
                val count = sourceStream.read(header, headerBytes, header.size - headerBytes)
                if (count < 0) break
                if (count == 0) continue
                headerBytes += count
            }
            require(headerBytes == 5 && String(header, Charsets.US_ASCII) == "%PDF-") {
                "The selected file is not a valid PDF."
            }

            val output = context.contentResolver.openOutputStream(destination, "wt")
                ?: throw FileNotFoundException("The selected export location could not be opened.")
            outputOpened = true
            LimitedOutputStream(output, PDF_TOOLKIT_MAX_SOURCE_BYTES).use { target ->
                target.write(header)
                var totalBytes = headerBytes.toLong()
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val count = sourceStream.read(buffer)
                    if (count < 0) break
                    if (count == 0) continue
                    totalBytes = Math.addExact(totalBytes, count.toLong())
                    require(totalBytes <= PDF_TOOLKIT_MAX_SOURCE_BYTES) {
                        "This PDF exceeds FORMA's 100 MB export limit."
                    }
                    target.write(buffer, 0, count)
                }
                target.flush()
            }
        }
    } catch (failure: Exception) {
        if (outputOpened) deleteCreatedPdfOutput(context, destination)
        throw failure
    }
}

private fun exportPdfAsLongImage(context: Context, source: Uri, destination: Uri) {
    val descriptor = context.contentResolver.openFileDescriptor(source, "r")
        ?: throw FileNotFoundException("FORMA could not read this PDF.")
    descriptor.use { fileDescriptor ->
        validatePdfToolkitSourceSize(fileDescriptor.statSize)
        PdfRenderer(fileDescriptor).use { renderer ->
            require(renderer.pageCount in 1..PDF_TOOLKIT_MAX_PAGE_EXPORTS) {
                "Long Image export supports PDFs with 1 to 200 pages."
            }
            val pageSizes = ArrayList<Pair<Int, Int>>(renderer.pageCount)
            var canvasWidth = 0
            var canvasHeight = 0
            var totalPixels = 0L
            for (index in 0 until renderer.pageCount) {
                renderer.openPage(index).use { page ->
                    require(page.width > 0 && page.height > 0 && page.width <= 20_000 && page.height <= 20_000) {
                        "A PDF page has dimensions that cannot be exported safely."
                    }
                    val scale = min(1000.0 / page.width.toDouble(), 1.0)
                    val width = (page.width * scale).toInt().coerceAtLeast(1)
                    val height = (page.height * scale).toInt().coerceAtLeast(1)
                    canvasWidth = maxOf(canvasWidth, width)
                    canvasHeight = Math.addExact(canvasHeight, height)
                    totalPixels = Math.addExact(totalPixels, width.toLong() * height.toLong())
                    require(totalPixels <= PDF_TOOLKIT_MAX_LONG_IMAGE_PIXELS &&
                        canvasHeight <= PDF_TOOLKIT_MAX_LONG_IMAGE_HEIGHT) {
                        "This PDF is too long for a single image. Use Export Images by Page instead."
                    }
                    pageSizes.add(width to height)
                }
            }
            require(canvasWidth.toLong() * canvasHeight.toLong() <= PDF_TOOLKIT_MAX_LONG_IMAGE_PIXELS) {
                "This PDF is too long for a single image. Use Export Images by Page instead."
            }
            var bitmap: Bitmap? = null
            try {
                val outputBitmap = Bitmap.createBitmap(canvasWidth, canvasHeight, Bitmap.Config.ARGB_8888)
                bitmap = outputBitmap
                outputBitmap.eraseColor(AndroidColor.WHITE)
                var top = 0
                pageSizes.forEachIndexed { index, size ->
                    renderer.openPage(index).use { page ->
                        val left = (canvasWidth - size.first) / 2
                        val target = Rect(left, top, left + size.first, top + size.second)
                        page.render(outputBitmap, target, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        top = Math.addExact(top, size.second)
                    }
                }
                val output = context.contentResolver.openOutputStream(destination, "wt")
                    ?: throw FileNotFoundException("The selected export location could not be opened.")
                output.use { stream ->
                    require(bitmap?.compress(Bitmap.CompressFormat.JPEG, 90, stream) == true) {
                        "FORMA could not encode the long image."
                    }
                    stream.flush()
                }
            } catch (failure: OutOfMemoryError) {
                throw IllegalStateException("There is not enough memory for this long image. Use Export Images by Page.", failure)
            } finally {
                bitmap?.let { if (!it.isRecycled) it.recycle() }
            }
        }
    }
}

internal fun exportPdfPagesAsZip(context: Context, source: Uri, destination: Uri) {
    var outputOpened = false
    try {
        val descriptor = context.contentResolver.openFileDescriptor(source, "r")
            ?: throw FileNotFoundException("FORMA could not read this PDF.")
        descriptor.use { fileDescriptor ->
            validatePdfToolkitSourceSize(fileDescriptor.statSize)
            PdfRenderer(fileDescriptor).use { renderer ->
                require(renderer.pageCount in 1..PDF_TOOLKIT_MAX_PAGE_EXPORTS) {
                    "Page image export supports PDFs with 1 to 200 pages."
                }
                val output = context.contentResolver.openOutputStream(destination, "wt")
                    ?: throw FileNotFoundException("The selected export location could not be opened.")
                outputOpened = true
                LimitedOutputStream(output, PDF_TOOLKIT_MAX_ZIP_BYTES).use { boundedOutput ->
                    ZipOutputStream(boundedOutput).use { zip ->
                        for (index in 0 until renderer.pageCount) {
                            renderer.openPage(index).use { page ->
                                require(page.width in 1..20_000 && page.height in 1..20_000) {
                                    "A PDF page has dimensions that cannot be exported safely."
                                }
                                val scale = min(
                                    1000.0 / page.width.toDouble(),
                                    min(
                                        1600.0 / page.height.toDouble(),
                                        kotlin.math.sqrt(
                                            PDF_TOOLKIT_MAX_PAGE_IMAGE_PIXELS.toDouble() /
                                                (page.width.toDouble() * page.height.toDouble())
                                        )
                                    )
                                )
                                val width = (page.width * scale).toInt().coerceAtLeast(1)
                                val height = (page.height * scale).toInt().coerceAtLeast(1)
                                require(width.toLong() * height.toLong() <= PDF_TOOLKIT_MAX_PAGE_IMAGE_PIXELS) {
                                    "Page ${index + 1} exceeds the safe image size limit."
                                }
                                var bitmap: Bitmap? = null
                                try {
                                    val pageBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                                    bitmap = pageBitmap
                                    pageBitmap.eraseColor(AndroidColor.WHITE)
                                    page.render(pageBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    val entryName = "page-${String.format(Locale.ROOT, "%03d", index + 1)}.png"
                                    zip.putNextEntry(ZipEntry(entryName))
                                    require(pageBitmap.compress(Bitmap.CompressFormat.PNG, 100, zip)) {
                                        "FORMA could not encode page ${index + 1}."
                                    }
                                    zip.closeEntry()
                                } catch (failure: OutOfMemoryError) {
                                    throw IllegalStateException(
                                        "There is not enough memory to export page ${index + 1}. Try a smaller PDF.",
                                        failure
                                    )
                                } finally {
                                    bitmap?.let { if (!it.isRecycled) it.recycle() }
                                }
                            }
                        }
                    }
                }
            }
        }
    } catch (failure: Exception) {
        if (outputOpened) deleteCreatedPdfOutput(context, destination)
        throw failure
    }
}

private fun deleteCreatedPdfOutput(context: Context, destination: Uri) {
    try {
        val deleted = if (destination.scheme == "file") {
            destination.path?.let { File(it).delete() } ?: false
        } else {
            DocumentsContract.deleteDocument(context.contentResolver, destination)
        }
        if (!deleted) {
            android.util.Log.w("FormaPdfReader", "Incomplete PDF export could not be removed.")
        }
    } catch (failure: Exception) {
        android.util.Log.w(
            "FormaPdfReader",
            "Incomplete PDF export cleanup failed: " + failure.javaClass.simpleName
        )
    }
}

private fun validatePdfToolkitSourceSize(sizeBytes: Long) {
    require(sizeBytes in 1L..PDF_TOOLKIT_MAX_SOURCE_BYTES) {
        "FORMA can export PDFs only when their size is known and does not exceed 100 MB."
    }
}
