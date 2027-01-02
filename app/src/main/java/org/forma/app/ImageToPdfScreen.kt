package org.forma.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.DocumentsContract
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.min

private const val IMAGE_PDF_MAX_IMAGES = 30
private const val IMAGE_PDF_MAX_SOURCE_BYTES = 30L * 1024L * 1024L
private const val IMAGE_PDF_MAX_SOURCE_PIXELS = 100_000_000L
private const val IMAGE_PDF_MAX_DECODE_PIXELS = 4_000_000L
private const val IMAGE_PDF_MAX_TOTAL_SOURCE_PIXELS = 120_000_000L
internal const val IMAGE_PDF_MAX_OUTPUT_BYTES = 200L * 1024L * 1024L
internal const val IMAGE_PDF_CRYPTO_PURPOSE = "image-pdf-v1"

internal enum class ImagePdfPageSize(val label: String, val width: Int, val height: Int) {
    A4("A4", 595, 842),
    LETTER("Letter", 612, 792),
    LEGAL("Legal", 612, 1008)
}

internal enum class ImagePdfOrientation(val label: String) {
    AUTO("Auto"), PORTRAIT("Portrait"), LANDSCAPE("Landscape")
}

internal enum class ImagePdfMargins(val label: String, val points: Int) {
    NORMAL("Normal", 28), NARROW("Narrow", 14), WIDE("Wide", 48), NONE("None", 0)
}

internal enum class ImagePdfFit(val label: String) {
    FIT("Fit to page"), FILL("Fill page")
}

internal data class ImagePdfItem(
    val uri: Uri,
    val name: String,
    val thumbnail: Bitmap,
    val sourcePixelCount: Long,
    val rotationDegrees: Int = 0,
    val persistedReadPermission: Boolean = false
)

@Composable
internal fun ImageToPdfScreen(
    onClose: () -> Unit,
    onSaved: () -> Unit
) {
    val motionEnabled = rememberFormaMotionEnabled()
    val context = LocalContext.current
    val defaultOutputDirectory = LocalFormaDefaultOutputDirectory.current
    val requestDefaultOutputDirectory = LocalFormaRequestDefaultOutputDirectory.current
    val scope = rememberCoroutineScope()
    val images = remember { mutableStateListOf<ImagePdfItem>() }
    var pendingPdf by remember { mutableStateOf<File?>(null) }
    val latestImages by rememberUpdatedState(images.toList())
    val latestPendingPdf by rememberUpdatedState(pendingPdf)
    var selectedPage by remember { mutableIntStateOf(0) }
    var pageSize by remember { mutableStateOf(ImagePdfPageSize.A4) }
    var orientation by remember { mutableStateOf(ImagePdfOrientation.AUTO) }
    var margins by remember { mutableStateOf(ImagePdfMargins.NORMAL) }
    var fit by remember { mutableStateOf(ImagePdfFit.FIT) }
    var settingsExpanded by remember { mutableStateOf(false) }
    val settingsDialogTransition = remember { MutableTransitionState(false) }
    LaunchedEffect(settingsExpanded) {
        settingsDialogTransition.targetState = settingsExpanded
    }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Add images to create your PDF.") }
    var fileName by remember { mutableStateOf("My document") }
    var saveError by remember { mutableStateOf<String?>(null) }

    val saveDocument = rememberLauncherForActivityResult(
        FormaCreateDocumentContract()
    ) { destination: Uri? ->
        val source = pendingPdf
        if (destination == null || source == null) {
            status = if (source == null) "Create the PDF before saving." else "Save cancelled. Your PDF is ready to save again."
        } else {
            busy = true
            status = "Saving your PDF…"
            scope.launch {
                var outputWritten = false
                try {
                    withContext(Dispatchers.IO) {
                        RecentDocumentCrypto.verifyEncryptedFile(
                            source,
                            IMAGE_PDF_CRYPTO_PURPOSE,
                            IMAGE_PDF_MAX_OUTPUT_BYTES
                        )
                        val output = context.contentResolver.openOutputStream(destination, "wt")
                            ?: error("The selected location could not be opened.")
                        output.use { target ->
                            RecentDocumentCrypto.openDecryptedInputStream(source, IMAGE_PDF_CRYPTO_PURPOSE, IMAGE_PDF_MAX_OUTPUT_BYTES).buffered().use { input ->
                                val buffer = ByteArray(32 * 1024)
                                while (true) {
                                    currentCoroutineContext().ensureActive()
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    if (count == 0) continue
                                    target.write(buffer, 0, count)
                                }
                                target.flush()
                            }
                        }
                    }
                    outputWritten = true
                    val recentUpdate = runCatching { RecentDocumentStore.remember(context, destination) }
                    source.delete()
                    pendingPdf = null
                    saveError = null
                    status = if (recentUpdate.isSuccess) {
                        onSaved()
                        "PDF saved successfully."
                    } else {
                        "PDF saved successfully, but FORMA could not update the recent-documents list."
                    }
                } catch (cancelled: CancellationException) {
                    if (!outputWritten) runCatching { DocumentsContract.deleteDocument(context.contentResolver, destination) }
                    throw cancelled
                } catch (failure: Exception) {
                    if (!outputWritten) runCatching { DocumentsContract.deleteDocument(context.contentResolver, destination) }
                    saveError = safeFormaFileError(failure, "The storage provider could not save the PDF.")
                    status = if (outputWritten) {
                        "PDF was saved, but FORMA could not finish updating its library."
                    } else {
                        "PDF wasn't saved. Your generated copy is still available to retry."
                    }
                } finally {
                    busy = false
                }
            }
        }
    }

    val pickImages = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { selectedUris: List<Uri> ->
        if (selectedUris.isEmpty()) {
            status = "No images selected."
        } else {
            val available = IMAGE_PDF_MAX_IMAGES - images.size
            if (available <= 0) {
                status = "You can add up to $IMAGE_PDF_MAX_IMAGES images to one PDF."
            } else {
                busy = true
                status = "Preparing image previews…"
                scope.launch {
                    var added = 0
                    var rejected = 0
                    val candidates = selectedUris.take(available)
                    candidates.forEach { uri ->
                        try {
                            if (images.any { it.uri == uri }) return@forEach
                            val item = withContext(NonCancellable + Dispatchers.IO) {
                                readImagePdfItem(context, uri)
                            }
                            try {
                                currentCoroutineContext().ensureActive()
                            } catch (cancelled: CancellationException) {
                                if (!item.thumbnail.isRecycled) item.thumbnail.recycle()
                                throw cancelled
                            }
                            val currentPixels = images.sumOf { it.sourcePixelCount }
                            try {
                                require(currentPixels <= IMAGE_PDF_MAX_TOTAL_SOURCE_PIXELS - item.sourcePixelCount) {
                                    "The selected images exceed the combined processing limit. Create a PDF with fewer or smaller images."
                                }
                            } catch (failure: Exception) {
                                if (!item.thumbnail.isRecycled) item.thumbnail.recycle()
                                throw failure
                            }
                            val permissionFlags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                            val alreadyPersisted = context.contentResolver.persistedUriPermissions.any {
                                it.uri == uri && it.isReadPermission
                            }
                            val ownsPersistedPermission = !alreadyPersisted && runCatching {
                                context.contentResolver.takePersistableUriPermission(uri, permissionFlags)
                                true
                            }.getOrDefault(false)
                            images.add(item.copy(persistedReadPermission = ownsPersistedPermission))
                            added++
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            rejected++
                        }
                    }
                    selectedPage = (images.size - 1).coerceAtLeast(0)
                    pendingPdf?.delete()
                    pendingPdf = null
                    status = when {
                        added > 0 && rejected > 0 -> "$added image(s) added. $rejected unsupported, duplicate, or oversized file(s) skipped."
                        added > 0 -> "$added image(s) added. Arrange them in the order you want."
                        else -> "No images could be added. Choose readable image files and try again."
                    }
                    busy = false
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            latestImages.forEach { item ->
                if (!item.thumbnail.isRecycled) item.thumbnail.recycle()
                if (item.persistedReadPermission) {
                    runCatching {
                        context.contentResolver.releasePersistableUriPermission(
                            item.uri,
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                }
            }
            latestPendingPdf?.delete()
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        FormaSvgIcon("picture_as_pdf", "PDF document", Modifier.padding(9.dp).size(24.dp))
                    }
                    Column {
                        Text("Image to PDF", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("PDF Tools", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                TextButton(onClick = onClose, enabled = !busy) { Text("Close") }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Create your PDF", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text("Add photos, arrange the pages, and save.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Images", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${images.size} / $IMAGE_PDF_MAX_IMAGES", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (images.isEmpty()) {
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .padding(vertical = 24.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FormaSvgIcon("add_photo_alternate", "Add photos", Modifier.size(36.dp), MaterialTheme.colorScheme.primary)
                            Text("Add photos or images", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                            Text("Select multiple images from your device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = { pickImages.launch(arrayOf("image/*")) }, enabled = !busy) {
                                FormaSvgIcon("add", null, Modifier.size(18.dp), MaterialTheme.colorScheme.onPrimary)
                                Spacer(Modifier.width(7.dp))
                                Text("Choose images")
                            }
                        }
                    } else {
                        images.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !busy) { selectedPage = index }
                                    .background(if (selectedPage == index) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f) else Color.Transparent)
                                    .padding(7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    bitmap = item.thumbnail.asImageBitmap(),
                                    contentDescription = "Preview of ${item.name}",
                                    modifier = Modifier.size(width = 54.dp, height = 68.dp).clip(RoundedCornerShape(8.dp)).rotate(item.rotationDegrees.toFloat()),
                                    contentScale = ContentScale.Crop
                                )
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(item.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                                    Text("Page ${index + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                        images[index] = item.copy(rotationDegrees = (item.rotationDegrees + 90) % 360)
                                        selectedPage = index
                                        pendingPdf?.delete()
                                        pendingPdf = null
                                    },
                                        enabled = !busy,
                                        modifier = Modifier.size(36.dp)
                                    ) { FormaSvgIcon("rotate_right", "Rotate ${item.name} clockwise", Modifier.size(20.dp)) }
                                    IconButton(
                                        onClick = {
                                            if (index > 0) {
                                                val current = images.removeAt(index)
                                                images.add(index - 1, current)
                                                selectedPage = index - 1
                                                pendingPdf?.delete()
                                                pendingPdf = null
                                            }
                                        },
                                        enabled = !busy && index > 0,
                                        modifier = Modifier.size(32.dp)
                                    ) { FormaSvgIcon("arrow_upward", "Move ${item.name} earlier", Modifier.size(18.dp), if (index > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)) }
                                    IconButton(
                                        onClick = {
                                            if (index < images.lastIndex) {
                                                val current = images.removeAt(index)
                                                images.add(index + 1, current)
                                                selectedPage = index + 1
                                                pendingPdf?.delete()
                                                pendingPdf = null
                                            }
                                        },
                                        enabled = !busy && index < images.lastIndex,
                                        modifier = Modifier.size(32.dp)
                                    ) { FormaSvgIcon("arrow_downward", "Move ${item.name} later", Modifier.size(18.dp), if (index < images.lastIndex) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)) }
                                    IconButton(
                                        onClick = {
                                            val removed = images.removeAt(index)
                                            if (!removed.thumbnail.isRecycled) removed.thumbnail.recycle()
                                            if (removed.persistedReadPermission) {
                                                runCatching {
                                                    context.contentResolver.releasePersistableUriPermission(
                                                        removed.uri,
                                                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                                    )
                                                }
                                            }
                                            selectedPage = selectedPage.coerceAtMost((images.size - 1).coerceAtLeast(0))
                                            pendingPdf?.delete()
                                            pendingPdf = null
                                        },
                                        enabled = !busy,
                                        modifier = Modifier.size(34.dp)
                                    ) { FormaSvgIcon("delete", "Remove ${item.name}", Modifier.size(19.dp), MaterialTheme.colorScheme.error) }
                                }
                            }
                            if (index < images.lastIndex) Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        }
                        OutlinedButton(
                            onClick = { pickImages.launch(arrayOf("image/*")) },
                            enabled = !busy && images.size < IMAGE_PDF_MAX_IMAGES,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FormaSvgIcon("add", null, Modifier.size(18.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("Add more images")
                        }
                        Text("Pages follow this order. Use the arrows to rearrange them.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable(enabled = !busy) { settingsExpanded = true }
                        .semantics { contentDescription = "Open Page Settings" },
                    contentAlignment = Alignment.Center
                ) {
                    FormaSvgIcon(
                        "settings",
                        null,
                        Modifier.align(Alignment.CenterStart).padding(start = 18.dp).size(20.dp),
                        MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        "Page Settings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Text(
                    "${pageSize.label} · ${orientation.label} · ${margins.label} margins · ${fit.label}",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            if (settingsExpanded || settingsDialogTransition.currentState || settingsDialogTransition.targetState) {
                Dialog(onDismissRequest = { settingsExpanded = false }) {
                    AnimatedVisibility(
                        visibleState = settingsDialogTransition,
                        enter = if (motionEnabled) {
                            fadeIn(animationSpec = tween(FormaMotionPolicy.STANDARD_DURATION_MS, easing = FastOutSlowInEasing)) +
                                scaleIn(
                                    initialScale = 0.94f,
                                    animationSpec = tween(FormaMotionPolicy.STANDARD_DURATION_MS, easing = FastOutSlowInEasing)
                                )
                        } else {
                            androidx.compose.animation.EnterTransition.None
                        },
                        exit = if (motionEnabled) {
                            fadeOut(animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS, easing = FastOutSlowInEasing)) +
                                scaleOut(
                                    targetScale = 0.96f,
                                    animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS, easing = FastOutSlowInEasing)
                                )
                        } else {
                            androidx.compose.animation.ExitTransition.None
                        }
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(
                                        "Page Settings",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    TextButton(
                                        onClick = { settingsExpanded = false },
                                        modifier = Modifier.align(Alignment.CenterEnd)
                                    ) { Text("Done") }
                                }
                                Text(
                                    "Choose how your pages will look in the PDF.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Divider()
                                ImagePdfSettingRow("Page size") {
                                    ImagePdfDropdown(pageSize.label, ImagePdfPageSize.values().map { it.label }) { value ->
                                        pageSize = ImagePdfPageSize.values().first { it.label == value }
                                        pendingPdf?.delete(); pendingPdf = null
                                    }
                                }
                                ImagePdfSettingRow("Orientation") {
                                    ImagePdfDropdown(orientation.label, ImagePdfOrientation.values().map { it.label }) { value ->
                                        orientation = ImagePdfOrientation.values().first { it.label == value }
                                        pendingPdf?.delete(); pendingPdf = null
                                    }
                                }
                                ImagePdfSettingRow("Margins") {
                                    ImagePdfDropdown(margins.label, ImagePdfMargins.values().map { it.label }) { value ->
                                        margins = ImagePdfMargins.values().first { it.label == value }
                                        pendingPdf?.delete(); pendingPdf = null
                                    }
                                }
                                ImagePdfSettingRow("Image fitting") {
                                    ImagePdfDropdown(fit.label, ImagePdfFit.values().map { it.label }) { value ->
                                        fit = ImagePdfFit.values().first { it.label == value }
                                        pendingPdf?.delete(); pendingPdf = null
                                    }
                                }
                                Text(
                                    "Fit preserves the full image. Fill crops the edges to cover the page.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { settingsExpanded = false },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) { Text("Done") }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Page layout preview", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(if (images.isEmpty()) "No pages" else "${images.size} page(s)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val pageDimensions = imagePdfPageDimensions(
                        images.getOrNull(selectedPage), pageSize, orientation
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(12.dp)).padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(0.58f).aspectRatio(pageDimensions.first.toFloat() / pageDimensions.second.toFloat())
                                .background(Color.White, RoundedCornerShape(2.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            val item = images.getOrNull(selectedPage)
                            if (item != null) {
                                Image(
                                    bitmap = item.thumbnail.asImageBitmap(),
                                    contentDescription = "Preview of PDF page ${selectedPage + 1}",
                                    modifier = Modifier.fillMaxSize().padding((margins.points / 4).dp).rotate(item.rotationDegrees.toFloat()),
                                    contentScale = if (fit == ImagePdfFit.FILL) ContentScale.Crop else ContentScale.Fit
                                )
                            } else {
                                FormaSvgIcon("image", "Image preview placeholder", Modifier.size(34.dp), Color.LightGray)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { selectedPage = (selectedPage - 1).coerceAtLeast(0) }, enabled = images.isNotEmpty() && selectedPage > 0) {
                            FormaSvgIcon("chevron_left", null, Modifier.size(18.dp))
                            Text("Previous")
                        }
                        Text(if (images.isEmpty()) "Page 0 of 0" else "Page ${selectedPage + 1} of ${images.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { selectedPage = (selectedPage + 1).coerceAtMost(images.lastIndex) }, enabled = images.isNotEmpty() && selectedPage < images.lastIndex) {
                            Text("Next")
                            FormaSvgIcon("chevron_right", null, Modifier.size(18.dp))
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("PDF file name", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { raw -> fileName = raw.filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '_' }.take(80) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("My document") },
                    trailingIcon = { Text(".pdf", modifier = Modifier.padding(end = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                )
            }

            Button(
                onClick = {
                    if (images.isEmpty()) {
                        status = "Add at least one image first."
                    } else if (fileName.isBlank()) {
                        status = "Enter a file name before creating the PDF."
                    } else {
                        busy = true
                        progress = 0
                        status = "Creating your PDF…"
                        pendingPdf?.delete()
                        pendingPdf = null
                        val snapshot = images.toList()
                        scope.launch {
                            try {
                                val generationContext = currentCoroutineContext()
                                val outputFile = withContext(Dispatchers.IO) {
                                    createImagePdfFile(
                                        context = context,
                                        items = snapshot,
                                        pageSize = pageSize,
                                        orientation = orientation,
                                        margins = margins,
                                        fit = fit,
                                        onProgress = { completed ->
                                            generationContext.ensureActive()
                                            scope.launch { progress = completed }
                                        }
                                    )
                                }
                                pendingPdf = outputFile
                                status = "PDF ready. Choose where to save it."
                                launchFormaCreateDocument(saveDocument, FormaCreateDocumentRequest("application/pdf", fileName.trim().removeSuffix(".pdf").ifBlank { "My document" } + ".pdf", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (failure: Exception) {
                                status = safeFormaFileError(failure, "FORMA could not create the PDF.")
                            } finally {
                                busy = false
                            }
                        }
                    }
                },
                enabled = images.isNotEmpty() && !busy && fileName.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (busy) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(9.dp))
                    Text(if (progress > 0) "Creating PDF · $progress / ${images.size}" else "Preparing PDF…")
                } else {
                    FormaSvgIcon("picture_as_pdf", null, Modifier.size(20.dp), MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(9.dp))
                    Text("Create PDF")
                }
            }

            FormaMotionStatusText(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = if (saveError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (pendingPdf != null && !busy) {
                OutlinedButton(onClick = { launchFormaCreateDocument(saveDocument, FormaCreateDocumentRequest("application/pdf", fileName.trim().removeSuffix(".pdf").ifBlank { "My document" } + ".pdf", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory) }, modifier = Modifier.fillMaxWidth()) {
                    FormaSvgIcon("save", null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save PDF again")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ImagePdfSettingRow(label: String, content: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        content()
    }
}

@Composable
private fun ImagePdfDropdown(
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(selected, fontSize = 13.sp)
            FormaSvgIcon("expand_more", null, Modifier.size(18.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { expanded = false; onSelected(option) }
                )
            }
        }
    }
}

private fun readImagePdfItem(context: Context, uri: Uri): ImagePdfItem {
    val resolver = context.contentResolver
    val mimeType = resolver.getType(uri).orEmpty()
    require(mimeType.startsWith("image/")) { "The selected file is not an image." }

    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                val size = cursor.getLong(sizeIndex)
                require(size > 0L && size <= IMAGE_PDF_MAX_SOURCE_BYTES) { "Image files must be 30 MB or smaller." }
            }
        }
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        ?: error("FORMA could not open this image.")
    require(bounds.outWidth > 0 && bounds.outHeight > 0) { "This image is damaged or uses an unsupported format." }
    require(bounds.outWidth.toLong() * bounds.outHeight.toLong() <= IMAGE_PDF_MAX_SOURCE_PIXELS) {
        "This image has too many pixels to process safely."
    }

    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }?.take(120)?.ifBlank { null } ?: "Image"
    val sourcePixelCount = bounds.outWidth.toLong() * bounds.outHeight.toLong()
    val sample = calculateImageSample(bounds.outWidth, bounds.outHeight, 400, 300_000L)
    val decoded = resolver.openInputStream(uri)?.use { input ->
        BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        })
    } ?: error("FORMA could not decode this image.")
    val exifOrientation = runCatching {
        resolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
            ?: ExifInterface.ORIENTATION_NORMAL
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    val transform = imageExifMatrix(exifOrientation)
    val bitmap = if (!transform.isIdentity) {
        Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, transform, true).also {
            if (it !== decoded) decoded.recycle()
        }
    } else decoded
    return ImagePdfItem(uri, name, bitmap, sourcePixelCount)
}

private fun imageExifMatrix(orientation: Int): Matrix = Matrix().apply {
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(-90f); postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(-90f)
    }
}

private fun calculateImageSample(width: Int, height: Int, maxDimension: Int, maxPixels: Long): Int {
    var sample = 1
    while (width / sample > maxDimension || height / sample > maxDimension ||
        (width / sample).toLong() * (height / sample).toLong() > maxPixels
    ) {
        sample = Math.multiplyExact(sample, 2)
    }
    return sample
}

private fun imagePdfPageDimensions(
    item: ImagePdfItem?,
    size: ImagePdfPageSize,
    orientation: ImagePdfOrientation
): Pair<Int, Int> {
    val landscape = when (orientation) {
        ImagePdfOrientation.PORTRAIT -> false
        ImagePdfOrientation.LANDSCAPE -> true
        ImagePdfOrientation.AUTO -> item?.let {
            val rotated = it.rotationDegrees % 180 != 0
            val width = if (rotated) it.thumbnail.height else it.thumbnail.width
            val height = if (rotated) it.thumbnail.width else it.thumbnail.height
            width > height
        } ?: false
    }
    return if (landscape) size.height to size.width else size.width to size.height
}

internal fun createImagePdfFile(
    context: Context,
    items: List<ImagePdfItem>,
    pageSize: ImagePdfPageSize,
    orientation: ImagePdfOrientation,
    margins: ImagePdfMargins,
    fit: ImagePdfFit,
    onProgress: (Int) -> Unit
): File {
    require(items.isNotEmpty()) { "Add at least one image before creating a PDF." }
    require(items.size <= IMAGE_PDF_MAX_IMAGES) { "A PDF can contain up to $IMAGE_PDF_MAX_IMAGES images." }
    val totalSourcePixels = items.fold(0L) { total, item -> Math.addExact(total, item.sourcePixelCount) }
    require(totalSourcePixels <= IMAGE_PDF_MAX_TOTAL_SOURCE_PIXELS) {
        "The selected images exceed the combined processing limit. Remove some images or choose smaller copies."
    }

    val output = File.createTempFile("forma-image-pdf-", ".pdf.enc", context.cacheDir)
    val document = PdfDocument()
    var primaryFailure: Throwable? = null
    try {
        items.forEachIndexed { index, item ->
            onProgress(index)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(item.uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                ?: error("Could not reopen ${item.name}. Re-select the image and try again.")
            require(bounds.outWidth > 0 && bounds.outHeight > 0) { "${item.name} is no longer readable." }
            require(bounds.outWidth.toLong() * bounds.outHeight.toLong() <= IMAGE_PDF_MAX_SOURCE_PIXELS) {
                "${item.name} exceeds the supported image dimensions."
            }

            val sample = calculateImageSample(bounds.outWidth, bounds.outHeight, 3200, IMAGE_PDF_MAX_DECODE_PIXELS)
            val decoded = context.contentResolver.openInputStream(item.uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                })
            } ?: error("Could not decode ${item.name}.")
            var bitmap: Bitmap? = null
            try {
                val exifOrientation = runCatching {
                    context.contentResolver.openInputStream(item.uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
                        ?: ExifInterface.ORIENTATION_NORMAL
                }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
                val transform = imageExifMatrix(exifOrientation)
                if (item.rotationDegrees != 0) transform.postRotate(item.rotationDegrees.toFloat())
                bitmap = if (!transform.isIdentity) {
                    Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, transform, true).also {
                        if (it !== decoded) decoded.recycle()
                    }
                } else decoded

                val autoLandscape = bitmap.width > bitmap.height
                val landscape = when (orientation) {
                    ImagePdfOrientation.AUTO -> autoLandscape
                    ImagePdfOrientation.PORTRAIT -> false
                    ImagePdfOrientation.LANDSCAPE -> true
                }
                val pageWidth = if (landscape) pageSize.height else pageSize.width
                val pageHeight = if (landscape) pageSize.width else pageSize.height
                val margin = margins.points.coerceAtMost(min(pageWidth, pageHeight) / 4)
                val target = Rect(
                    margin,
                    margin,
                    max(margin + 1, pageWidth - margin),
                    max(margin + 1, pageHeight - margin)
                )
                val page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create())
                page.canvas.drawColor(android.graphics.Color.WHITE)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
                if (fit == ImagePdfFit.FILL) {
                    val sourceRatio = bitmap.width.toFloat() / bitmap.height
                    val targetRatio = target.width().toFloat() / target.height()
                    val sourceRect = if (sourceRatio > targetRatio) {
                        val cropWidth = (bitmap.height * targetRatio).toInt().coerceIn(1, bitmap.width)
                        val left = (bitmap.width - cropWidth) / 2
                        Rect(left, 0, left + cropWidth, bitmap.height)
                    } else {
                        val cropHeight = (bitmap.width / targetRatio).toInt().coerceIn(1, bitmap.height)
                        val top = (bitmap.height - cropHeight) / 2
                        Rect(0, top, bitmap.width, top + cropHeight)
                    }
                    page.canvas.drawBitmap(bitmap, sourceRect, target, paint)
                } else {
                    val scale = min(target.width().toFloat() / bitmap.width, target.height().toFloat() / bitmap.height)
                    val drawWidth = (bitmap.width * scale).toInt().coerceAtLeast(1)
                    val drawHeight = (bitmap.height * scale).toInt().coerceAtLeast(1)
                    val left = target.left + (target.width() - drawWidth) / 2
                    val top = target.top + (target.height() - drawHeight) / 2
                    page.canvas.drawBitmap(bitmap, null, Rect(left, top, left + drawWidth, top + drawHeight), paint)
                }
                document.finishPage(page)
            } finally {
                if (bitmap != null && bitmap !== decoded && !bitmap.isRecycled) bitmap.recycle()
                if (!decoded.isRecycled) decoded.recycle()
            }
            onProgress(index + 1)
        }
        val encryptedOutput = RecentDocumentCrypto.createEncryptedOutputStream(
            output,
            IMAGE_PDF_CRYPTO_PURPOSE
        )
        LimitedOutputStream(encryptedOutput, IMAGE_PDF_MAX_OUTPUT_BYTES).use { stream ->
            document.writeTo(stream)
            stream.flush()
        }
        RecentDocumentCrypto.verifyEncryptedFile(
            output,
            IMAGE_PDF_CRYPTO_PURPOSE,
            IMAGE_PDF_MAX_OUTPUT_BYTES
        )
        return output
    } catch (failure: Throwable) {
        primaryFailure = failure
        if (output.exists() && !output.delete()) {
            android.util.Log.w("ImageToPdf", "Failed to remove incomplete encrypted PDF.")
        }
        throw failure
    } finally {
        try {
            document.close()
        } catch (closeFailure: Exception) {
            val originalFailure = primaryFailure
            if (originalFailure != null) {
                originalFailure.addSuppressed(closeFailure)
                android.util.Log.w(
                    "ImageToPdf",
                    "PDF document close failed after generation error: " + closeFailure.javaClass.simpleName
                )
            } else {
                if (output.exists() && !output.delete()) {
                    android.util.Log.w("ImageToPdf", "Failed to remove PDF after document close error.")
                }
                throw closeFailure
            }
        }
    }
}
