package org.forma.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.LaunchedEffect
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


internal data class PageEditingThumbnailSize(val width: Int, val height: Int)

internal fun calculatePageEditingThumbnailSize(
    pageWidth: Int,
    pageHeight: Int,
    maximumDimension: Int = 180
): PageEditingThumbnailSize {
    require(pageWidth > 0 && pageHeight > 0) { "PDF page dimensions must be positive." }
    require(maximumDimension in 1..512) { "Thumbnail dimensions must be between 1 and 512 pixels." }
    val scale = minOf(
        maximumDimension.toFloat() / pageWidth.toFloat(),
        maximumDimension.toFloat() / pageHeight.toFloat(),
        1f
    )
    return PageEditingThumbnailSize(
        width = (pageWidth * scale).toInt().coerceAtLeast(1),
        height = (pageHeight * scale).toInt().coerceAtLeast(1)
    )
}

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
    val motionEnabled = rememberFormaMotionEnabled()
    val scope = rememberCoroutineScope()
    var sourceBytes by remember { mutableStateOf<ByteArray?>(null) }
    var sourceName by remember { mutableStateOf("FORMA-edited.pdf") }
    var pageCount by remember { mutableStateOf(0) }
    var selectedPage by remember { mutableStateOf(0) }
    var pageInput by remember { mutableStateOf("1") }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var annotation by remember { mutableStateOf("") }
    var showNotePreview by remember { mutableStateOf(false) }
    var appliedAnnotation by remember { mutableStateOf("") }
    var appliedPage by remember { mutableStateOf(-1) }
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
                    showNotePreview = false
                    appliedAnnotation = ""
                    appliedPage = -1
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

    fun selectPage(targetPage: Int, bytes: ByteArray) {
        if (targetPage !in 0 until pageCount || busy) return
        selectedPage = targetPage
        pageInput = (targetPage + 1).toString()
        annotation = ""
        showNotePreview = false
        appliedAnnotation = ""
        appliedPage = -1
        renderSelectedPage(bytes, targetPage)
    }

    val noteAppliedForCurrentPage = appliedPage == selectedPage && appliedAnnotation.isNotBlank()
    val workingBytes = pendingOutput ?: sourceBytes

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("FORMA", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("DOCUMENT STUDIO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onClose, enabled = !busy) { Text("Close") }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Page Editing", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text("Add a text note to a selected PDF page.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Text("PDF", modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            if (sourceBytes == null) "No document selected" else sourceName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2
                        )
                        Text(
                            if (sourceBytes == null) "Choose a local PDF to begin" else "$pageCount pages · Original document",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = { openPdf.launch(arrayOf("application/pdf")) }, enabled = !busy) {
                        Text(if (sourceBytes == null) "Choose" else "Change")
                    }
                }
            }

            if (sourceBytes == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Your document workspace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Select a PDF stored on your device. FORMA works on a local copy and keeps the original unchanged.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { openPdf.launch(arrayOf("application/pdf")) }, enabled = !busy) { Text("Choose PDF") }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("01  /  DOCUMENT PREVIEW", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Page " + (selectedPage + 1) + " of " + pageCount, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                val currentPreview = preview
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (currentPreview != null) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = true,
                                enter = if (motionEnabled) {
                                    androidx.compose.animation.fadeIn(
                                        androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                                    ) + androidx.compose.animation.scaleIn(
                                        initialScale = 0.99f,
                                        animationSpec = androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                                    )
                                } else {
                                    androidx.compose.animation.EnterTransition.None
                                }
                            ) {
                                BoxWithConstraints(
                                    Modifier.fillMaxWidth()
                                        .heightIn(max = 560.dp)
                                        .aspectRatio(currentPreview.width.toFloat() / currentPreview.height.toFloat())
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                ) {
                                    Image(
                                        bitmap = currentPreview.asImageBitmap(),
                                        contentDescription = "Preview of PDF page " + (selectedPage + 1),
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    PageEditingNotePreviewOverlay(
                                        visible = showNotePreview && annotation.isNotBlank() && !noteAppliedForCurrentPage,
                                        text = annotation,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                            .padding(start = maxWidth * 0.06f, bottom = maxHeight * 0.03f)
                                    )
                                }
                            }
                        } else {
                            Box(Modifier.fillMaxWidth().heightIn(min = 220.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }

                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(
                                onClick = { val bytes = workingBytes; if (bytes != null && selectedPage > 0) selectPage(selectedPage - 1, bytes) },
                                enabled = !busy && selectedPage > 0
                            ) { Text("Previous") }
                            Text("Page " + (selectedPage + 1) + " / " + pageCount, style = MaterialTheme.typography.labelLarge)
                            OutlinedButton(
                                onClick = { val bytes = workingBytes; if (bytes != null && selectedPage < pageCount - 1) selectPage(selectedPage + 1, bytes) },
                                enabled = !busy && selectedPage < pageCount - 1
                            ) { Text("Next") }
                        }

                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pageInput,
                                onValueChange = { pageInput = it.filter { character -> character in '0'..'9' }.take(10) },
                                modifier = Modifier.weight(1f),
                                label = { Text("Go to page") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            Button(
                                onClick = {
                                    val target = parsePdfPageNumber(pageInput, pageCount)
                                    val bytes = workingBytes
                                    if (target == null) status = "Enter a page number from 1 to " + pageCount + "."
                                    else if (bytes != null) selectPage(target, bytes)
                                },
                                enabled = !busy
                            ) { Text("Go") }
                        }
                    }
                }

                Text("02  /  PAGE NAVIGATOR", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Select a page to edit.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val thumbnailSource = workingBytes
                if (thumbnailSource != null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(pageCount, key = { it }) { pageIndex ->
                            PageEditingThumbnail(
                                bytes = thumbnailSource,
                                pageIndex = pageIndex,
                                selected = pageIndex == selectedPage,
                                motionEnabled = motionEnabled,
                                enabled = !busy,
                                onClick = { selectPage(pageIndex, thumbnailSource) }
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("03  /  ANNOTATION", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Page " + (selectedPage + 1), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            "This note will be placed near the lower-left of the selected page in your exported copy.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = annotation,
                            onValueChange = { annotation = it.take(120); showNotePreview = false },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Note text") },
                            supportingText = { Text(annotation.length.toString() + "/120 characters · Basic English letters, numbers and punctuation") },
                            enabled = !busy && !noteAppliedForCurrentPage,
                            singleLine = true
                        )
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                when {
                                    noteAppliedForCurrentPage -> "Added to working copy"
                                    annotation.isNotBlank() -> "Unsaved draft"
                                    else -> "No note entered"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (noteAppliedForCurrentPage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (noteAppliedForCurrentPage) {
                                Text("Page " + (appliedPage + 1), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        OutlinedButton(
                            onClick = { showNotePreview = !showNotePreview },
                            enabled = !busy && !noteAppliedForCurrentPage && annotation.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (showNotePreview) "Hide note preview" else "Preview note on page") }
                        Button(
                            onClick = {
                                val bytes = workingBytes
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
                                        status = "Adding the note to page " + (selectedPage + 1) + "…"
                                        scope.launch {
                                            try {
                                                val generated = withContext(Dispatchers.IO) {
                                                    addPageEditingAnnotation(context, bytes, selectedPage, validatedText)
                                                }
                                                pendingOutput = generated
                                                appliedAnnotation = validatedText
                                                appliedPage = selectedPage
                                                showNotePreview = false
                                                try {
                                                    val updatedPreview = withContext(Dispatchers.IO) {
                                                        renderPageEditingPreview(context, generated, selectedPage)
                                                    }
                                                    preview = updatedPreview
                                                    status = "Note added to the working copy. Review it before exporting."
                                                } catch (cancelled: CancellationException) {
                                                    throw cancelled
                                                } catch (previewFailure: Exception) {
                                                    Log.w(PAGE_EDITING_LOG_TAG, "Edited PDF preview refresh failed: " + previewFailure.javaClass.simpleName)
                                                    status = "The note was added to the working copy, but preview refresh failed. You can still export the separate copy."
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
                            enabled = !busy && annotation.isNotBlank() && !noteAppliedForCurrentPage,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (noteAppliedForCurrentPage) "Note added to working copy" else "Add note to page") }
                    }
                }

                val readyOutput = pendingOutput
                if (readyOutput != null && !busy) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("04  /  EXPORT", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(
                                "Your original PDF stays unchanged. Export creates a separate PDF copy.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = { savePdf.launch(pageEditingOutputName(sourceName)) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Export edited PDF")
                            }
                        }
                    }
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
                    CircularProgressIndicator()
                    Text("Working locally…", color = MaterialTheme.colorScheme.primary)
                }
            }
            FormaMotionStatusText(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Original document protected · Local-first workflow", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}




@Composable
private fun PageEditingNotePreviewOverlay(
    visible: Boolean,
    text: String,
    modifier: Modifier = Modifier
) {
    val motionEnabled = rememberFormaMotionEnabled()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (motionEnabled) {
            fadeIn(androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)) +
                slideInVertically(androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)) { it / 3 }
        } else {
            androidx.compose.animation.EnterTransition.None
        },
        exit = if (motionEnabled) {
            fadeOut(androidx.compose.animation.core.tween(FormaMotionPolicy.MICRO_DURATION_MS)) +
                slideOutVertically(androidx.compose.animation.core.tween(FormaMotionPolicy.MICRO_DURATION_MS)) { it / 3 }
        } else {
            androidx.compose.animation.ExitTransition.None
        }
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shape = RoundedCornerShape(6.dp),
            shadowElevation = 3.dp
        ) {
            Column(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("NOTE PREVIEW", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(text, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun PageEditingThumbnail(
    bytes: ByteArray,
    pageIndex: Int,
    selected: Boolean,
    motionEnabled: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.dp else 1.dp,
        animationSpec = tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0),
        label = "page-editing-selection-border-width"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0),
        label = "page-editing-selection-border-color"
    )
    val selectionBackground by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface,
        animationSpec = tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0),
        label = "page-editing-selection-background"
    )
    var thumbnail by remember(bytes, pageIndex) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(bytes, pageIndex) {
        try {
            thumbnail = withContext(Dispatchers.IO) {
                renderPageEditingThumbnail(context, bytes, pageIndex)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Log.w(PAGE_EDITING_LOG_TAG, "Page thumbnail failed: " + failure.javaClass.simpleName)
        }
    }
    DisposableEffect(thumbnail) {
        val bitmapToDispose = thumbnail
        onDispose { bitmapToDispose?.recycle() }
    }
    Column(
        modifier = Modifier.width(72.dp)
            .clip(RoundedCornerShape(11.dp))
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(11.dp)
            )
            .semantics { this.selected = selected }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .background(selectionBackground, RoundedCornerShape(11.dp))
            .padding(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val image = thumbnail
        if (image != null) {
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = "Select page " + (pageIndex + 1),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().aspectRatio(image.width.toFloat() / image.height.toFloat())
            )
        } else {
            Box(
                Modifier.fillMaxWidth().aspectRatio(0.72f).background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            }
        }
        Text(
            (pageIndex + 1).toString(),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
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


private suspend fun renderPageEditingThumbnail(context: Context, bytes: ByteArray, pageIndex: Int): Bitmap {
    val coroutineContext = currentCoroutineContext()
    coroutineContext.ensureActive()
    val file = File.createTempFile("forma-page-thumb-", ".pdf", context.cacheDir)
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
                    val size = calculatePageEditingThumbnailSize(page.width, page.height)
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
            Log.w(PAGE_EDITING_LOG_TAG, "Temporary PDF thumbnail could not be deleted.")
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
