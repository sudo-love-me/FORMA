package org.forma.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import android.os.ParcelFileDescriptor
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
    onReselect: () -> Unit
) {
    val context = LocalContext.current
    var documentName by remember(uri) { mutableStateOf("PDF document") }
    var pageIndex by rememberSaveable(uri.toString()) { mutableStateOf(0) }
    var pageCount by remember(uri) { mutableStateOf(0) }
    var pageInput by rememberSaveable(uri.toString()) { mutableStateOf("1") }
    var pageInputError by rememberSaveable(uri.toString()) { mutableStateOf<String?>(null) }
    var pageBitmap by remember(uri, pageIndex) { mutableStateOf<Bitmap?>(null) }
    var errorMessage by remember(uri, pageIndex) { mutableStateOf<String?>(null) }
    var isLoading by remember(uri, pageIndex) { mutableStateOf(true) }
    var canReselect by remember(uri, pageIndex) { mutableStateOf(false) }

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
            errorMessage = failure.message ?: "FORMA could not render this PDF page."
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
                    pageBitmap != null -> Image(
                        bitmap = pageBitmap!!.asImageBitmap(),
                        contentDescription = "PDF page ${pageIndex + 1}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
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
    onClick: () -> Unit
) {
    val context = LocalContext.current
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
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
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
