package org.forma.app


import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.material3.Slider
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.FilterOutputStream
import java.io.InputStream
import java.io.IOException
import java.io.OutputStream
import java.security.MessageDigest
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private data class FormaScanPage(val file: File)

private const val MAX_SCAN_PAGES = 500
private const val MAX_SCAN_PDF_BYTES = 50L * 1024L * 1024L
private const val MAX_SCAN_PAGE_PIXELS = 2_000_000L
private const val MAX_SCAN_TOTAL_PIXELS = 24_000_000L
private const val MAX_SCAN_SOURCE_IMAGE_BYTES = 50L * 1024L * 1024L
private const val SCAN_PAGE_CRYPTO_PURPOSE = "scan-page-v1"
private const val SCAN_PDF_CRYPTO_PURPOSE = "scan-pdf-v1"

private class ScanLimitException(message: String) : IOException(message)

internal class LimitedOutputStream(
    output: OutputStream,
    private val maximumBytes: Long
) : FilterOutputStream(output) {
    private var bytesWritten = 0L
    private var failed = false
    private var closed = false

    init {
        require(maximumBytes >= 0L) { "Output size limit cannot be negative." }
    }

    override fun write(value: Int) {
        ensureWritable(1L)
        try {
            out.write(value)
            bytesWritten++
        } catch (failure: Exception) {
            failed = true
            throw failure
        }
    }

    override fun write(buffer: ByteArray, offset: Int, length: Int) {
        if (offset < 0 || length < 0 || offset > buffer.size || length > buffer.size - offset) {
            throw IndexOutOfBoundsException("Invalid output buffer range.")
        }
        ensureWritable(length.toLong())
        try {
            out.write(buffer, offset, length)
            bytesWritten += length
        } catch (failure: Exception) {
            failed = true
            throw failure
        }
    }

    override fun flush() {
        ensureOpen()
        try {
            out.flush()
        } catch (failure: Exception) {
            failed = true
            throw failure
        }
    }

    override fun close() {
        if (closed) return
        closed = true
        try {
            out.close()
        } catch (failure: Exception) {
            failed = true
            throw failure
        }
    }

    private fun ensureWritable(additionalBytes: Long) {
        ensureOpen()
        if (additionalBytes > maximumBytes - bytesWritten) {
            throw IOException("The generated document exceeds the configured output limit.")
        }
    }

    private fun ensureOpen() {
        if (closed) throw IOException("The output stream is closed.")
        if (failed) throw IOException("The output stream cannot be reused after a write failure.")
    }
}

private suspend fun sha256File(file: File): ByteArray {
    require(file.isFile) { "The generated PDF is missing." }
    val digest = MessageDigest.getInstance("SHA-256")
    var total = 0L
    RecentDocumentCrypto.openDecryptedInputStream(
        file,
        SCAN_PDF_CRYPTO_PURPOSE,
        MAX_SCAN_PDF_BYTES
    ).use { input ->
        val buffer = ByteArray(16 * 1024)
        while (true) {
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            val count = input.read(buffer)
            if (count < 0) break
            if (count == 0) continue
            total += count
            require(total <= MAX_SCAN_PDF_BYTES) { "The generated PDF exceeds the 50 MiB limit." }
            digest.update(buffer, 0, count)
        }
    }
    require(total > 0L) { "The generated PDF is empty." }
    return digest.digest()
}

private suspend fun sha256Uri(context: Context, uri: Uri): ByteArray {
    val digest = MessageDigest.getInstance("SHA-256")
    val input = context.contentResolver.openInputStream(uri)
        ?: error("The saved document could not be reopened for verification.")
    input.buffered().use { stream ->
        val buffer = ByteArray(16 * 1024)
        var total = 0L
        while (true) {
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            val count = stream.read(buffer)
            if (count < 0) break
            total += count
            require(total <= MAX_SCAN_PDF_BYTES) { "The saved document exceeds the 50 MiB limit." }
            digest.update(buffer, 0, count)
        }
    }
    return digest.digest()
}

@Composable
internal fun FormaCameraCaptureScreen(
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()
    val defaultOutputDirectory = LocalFormaDefaultOutputDirectory.current
    val requestDefaultOutputDirectory = LocalFormaRequestDefaultOutputDirectory.current
    val activity = context.findActivity()
    val scope = rememberCoroutineScope()
    val pages = remember { mutableStateListOf<FormaScanPage>() }
    var cameraGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var permissionDenied by remember { mutableStateOf(false) }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var boundProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    val latestProvider by rememberUpdatedState(boundProvider)
    var busy by remember { mutableStateOf(false) }
    var showDiscardConfirmation by remember { mutableStateOf(false) }
    var previewPageIndex by remember { mutableStateOf<Int?>(null) }
    var status by remember { mutableStateOf("Scan one or more paper pages, then save them as a PDF.") }
    var pendingPdf by remember { mutableStateOf<File?>(null) }
    val latestPendingPdf by rememberUpdatedState(pendingPdf)
    var inFlightCapture by remember { mutableStateOf<File?>(null) }
    val latestInFlightCapture by rememberUpdatedState(inFlightCapture)

    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        cameraGranted = granted
        permissionDenied = !granted
        status = if (granted) "Camera ready. Position the page and capture it." else "Camera permission was not granted. Allow camera access to scan paper documents."
    }

    // Entering Scan is the user's explicit request to use the camera.
    LaunchedEffect(Unit) {
        if (!cameraGranted) cameraPermission.launch(Manifest.permission.CAMERA)
    }

    val savePdf = rememberLauncherForActivityResult(FormaCreateDocumentContract()) { destination: Uri? ->
        val source = pendingPdf
        if (destination == null || source == null) {
            status = "Save cancelled. Your captured pages remain available in this scan."
        } else {
            scope.launch {
                busy = true
                try {
                    withContext(kotlinx.coroutines.Dispatchers.IO) {
                        val sourceDigest = sha256File(source)
                        val output = context.contentResolver.openOutputStream(destination, "wt")
                            ?: error("The selected save location could not be opened.")
                        output.use { destinationStream ->
                            RecentDocumentCrypto.openDecryptedInputStream(source, SCAN_PDF_CRYPTO_PURPOSE, MAX_SCAN_PDF_BYTES).buffered().use { input ->
                                val buffer = ByteArray(16 * 1024)
                                var total = 0L
                                while (true) {
                                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    total += count
                                    require(total <= MAX_SCAN_PDF_BYTES) {
                                        "The PDF exceeds the 50 MiB save limit."
                                    }
                                    destinationStream.write(buffer, 0, count)
                                }
                            }
                            destinationStream.flush()
                        }
                        val savedDigest = sha256Uri(context, destination)
                        check(sourceDigest.contentEquals(savedDigest)) {
                            "The saved document did not match the generated PDF."
                        }
                    }

                    try {
                        RecentDocumentStore.remember(context, destination)
                    } catch (indexFailure: Exception) {
                        android.util.Log.w(
                            "FormaScan",
                            "Recent-document indexing failed: " + indexFailure.javaClass.simpleName
                        )
                    }

                    pages.forEach { page ->
                        if (page.file.exists() && !page.file.delete()) {
                            android.util.Log.w("FormaScan", "Temporary page cleanup failed.")
                        }
                    }
                    pages.clear()
                    if (source.exists() && !source.delete()) {
                        android.util.Log.w("FormaScan", "Temporary PDF cleanup failed.")
                    }
                    pendingPdf = null
                    status = "Scanned document saved and verified."
                    try {
                        onSaved()
                    } catch (callbackFailure: Exception) {
                        android.util.Log.w(
                            "FormaScan",
                            "Post-save callback failed: " + callbackFailure.javaClass.simpleName
                        )
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    android.util.Log.w(
                        "FormaScan",
                        "PDF save or verification failed: " + failure.javaClass.simpleName
                    )
                    status = "Could not verify the saved PDF. Your scan remains available. Check the selected location before retrying."
                } finally {
                    busy = false
                }
            }
        }
    }
    BackHandler(enabled = !busy) {
        if (pages.isNotEmpty() || pendingPdf != null) showDiscardConfirmation = true else onClose()
    }

    LaunchedEffect(cameraGranted, previewView) {
        val view = previewView
        if (cameraGranted && view != null) {
            try {
                val provider = context.awaitCameraProvider()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                val capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
                provider.unbindAll()
                val lifecycleOwner = context.findLifecycleOwner()
                    ?: error("FORMA could not connect the camera to the current screen lifecycle.")
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
                imageCapture = capture
                boundProvider = provider
                status = "Camera ready. Keep the page inside the frame and capture it."
            } catch (failure: Exception) {
                android.util.Log.w(
                    "FormaScan",
                    "Camera startup failed: " + failure.javaClass.simpleName
                )
                status = "Camera could not start. Check camera permission and availability."
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pages.forEach { it.file.delete() }
            latestPendingPdf?.delete()
            latestInFlightCapture?.delete()
            latestProvider?.unbindAll()
        }
    }

    if (previewPageIndex != null && previewPageIndex!! in pages.indices) {
        val pageIndex = previewPageIndex!!
        val previewBitmapState by produceState<Bitmap?>(
            initialValue = null,
            key1 = pages[pageIndex].file
        ) {
            val decodedBitmap = withContext(kotlinx.coroutines.Dispatchers.IO) {
                decodeScanPreview(pages[pageIndex].file, 1800)
            }
            value = decodedBitmap
            awaitDispose {
                decodedBitmap?.recycle()
            }
        }
        val previewBitmap = previewBitmapState
        AlertDialog(
            onDismissRequest = { previewPageIndex = null },
            title = { Text("Captured page ${pageIndex + 1} of ${pages.size}") },
            text = {
                if (previewBitmap != null) Image(
                    bitmap = previewBitmap.asImageBitmap(),
                    contentDescription = "Captured scan page ${pageIndex + 1}",
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth().height(420.dp),
                    contentScale = ContentScale.Fit
                ) else Text("This captured image could not be previewed.")
            },
            confirmButton = {
                TextButton(onClick = {
                    pages[pageIndex].file.delete()
                    pages.removeAt(pageIndex)
                    previewPageIndex = null
                    status = "Captured page removed."
                }) { Text("Delete page") }
            },
            dismissButton = { TextButton(onClick = { previewPageIndex = null }) { Text("Close") } }
        )
    }

    if (showDiscardConfirmation) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirmation = false },
            title = { Text("Discard this scan?") },
            text = { Text("Captured pages that have not been saved will be deleted from this temporary scan.") },
            confirmButton = {
                Button(onClick = { showDiscardConfirmation = false; onClose() }) { Text("Discard scan") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDiscardConfirmation = false }) { Text("Keep scanning") }
            }
        )
    }

    Surface(modifier = modifier.fillMaxSize(), color = Color(0xFF090909)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("FORMA CAMERA", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    Text("Document scanner", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                }
                OutlinedButton(
                    onClick = { if (pages.isNotEmpty() || pendingPdf != null) showDiscardConfirmation = true else onClose() },
                    enabled = !busy
                ) { Text("Close", color = Color.White) }
            }
            if (!cameraGranted) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Camera access", style = MaterialTheme.typography.titleMedium)
                        Text("FORMA needs camera permission to photograph your paper pages. It will not start the camera until you grant permission.")
                        if (permissionDenied && activity?.let { !ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA) } == true) {
                            Text("If Android no longer shows the permission prompt, enable Camera in Android Settings for FORMA.")
                        }
                        Button(onClick = { cameraPermission.launch(Manifest.permission.CAMERA) }) {
                            Text(if (permissionDenied) "Request camera permission again" else "Allow camera")
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(18.dp)).background(Color.Black)) {
                    AndroidView(
                        factory = { viewContext ->
                            PreviewView(viewContext).also {
                                it.scaleType = PreviewView.ScaleType.FILL_CENTER
                                it.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                previewView = it
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(Modifier.fillMaxSize().padding(24.dp).border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(12.dp)))
                    Text(
                        "Align the page inside the frame",
                        modifier = Modifier.align(Alignment.TopCenter).padding(12.dp)
                            .background(Color.Black.copy(alpha = 0.52f), RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        "${pages.size} page(s)",
                        modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(14.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                if (pages.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        itemsIndexed(
                            items = pages,
                            key = { _, page -> page.file.absolutePath }
                        ) { index, page ->
                            val thumbnailState by produceState<Bitmap?>(
                                initialValue = null,
                                key1 = page.file
                            ) {
                                val decodedBitmap = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    decodeScanPreview(page.file, 240)
                                }
                                value = decodedBitmap
                                awaitDispose {
                                    decodedBitmap?.recycle()
                                }
                            }
                            val thumbnail = thumbnailState
                            Box(
                                Modifier.size(width = 54.dp, height = 66.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF303030))
                                    .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                    .clickable { previewPageIndex = index },
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (thumbnail != null) {
                                    Image(
                                        bitmap = thumbnail.asImageBitmap(),
                                        contentDescription = "Preview captured page ${index + 1}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Text(
                                    "${index + 1}",
                                    modifier = Modifier.fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.65f))
                                        .padding(vertical = 2.dp),
                                    color = Color.White,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                        item(key = "remove-last-page") {
                            TextButton(
                                onClick = {
                                    pages.lastOrNull()?.file?.delete()
                                    if (pages.isNotEmpty()) pages.removeAt(pages.lastIndex)
                                    status = "Last captured page removed."
                                },
                                enabled = pages.isNotEmpty() && !busy
                            ) {
                                Text("Remove last", color = Color.White)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Box(
                        Modifier.size(76.dp).clip(CircleShape).background(Color.White).border(5.dp, Color(0xFFB8B8B8), CircleShape)
                            .clickable(enabled = !busy && imageCapture != null) {
                                val capture = imageCapture
                                if (capture == null || busy) return@clickable
                                if (pages.size >= MAX_SCAN_PAGES) {
                                    status = "A scan can contain no more than 500 pages."
                                    return@clickable
                                }
                                busy = true
                                var target: File? = null
                                var targetStream: LimitedOutputStream? = null
                                try {
                                    val captureTarget = File.createTempFile(
                                        "forma-scan-",
                                        ".jpg.enc",
                                        context.cacheDir
                                    )
                                    target = captureTarget
                                    inFlightCapture = captureTarget
                                    val limitedOutput = LimitedOutputStream(
                                        RecentDocumentCrypto.createEncryptedOutputStream(
                                            captureTarget,
                                            SCAN_PAGE_CRYPTO_PURPOSE
                                        ),
                                        MAX_SCAN_SOURCE_IMAGE_BYTES
                                    )
                                    targetStream = limitedOutput
                                    val options = ImageCapture.OutputFileOptions.Builder(limitedOutput).build()
                                    capture.takePicture(
                                        options,
                                        ContextCompat.getMainExecutor(context),
                                        object : ImageCapture.OnImageSavedCallback {
                                            override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                                                try {
                                                    // CameraX may already have closed the output stream; close is idempotent.
                                                    limitedOutput.close()
                                                } catch (failure: Exception) {
                                                    if (captureTarget.exists() && !captureTarget.delete()) {
                                                        android.util.Log.w("FormaScan", "Failed encrypted capture cleanup.")
                                                    }
                                                    inFlightCapture = null
                                                    android.util.Log.w(
                                                        "FormaScan",
                                                        "Encrypted capture finalization failed: " + failure.javaClass.simpleName
                                                    )
                                                    status = "The captured page could not be securely stored. Try again."
                                                    busy = false
                                                    return
                                                }
                                                scope.launch {
                                                    try {
                                                        withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                            RecentDocumentCrypto.verifyEncryptedFile(
                                                                captureTarget,
                                                                SCAN_PAGE_CRYPTO_PURPOSE,
                                                                MAX_SCAN_SOURCE_IMAGE_BYTES
                                                            )
                                                        }
                                                        pages.add(FormaScanPage(captureTarget))
                                                        inFlightCapture = null
                                                        status = "Page " + pages.size + " captured. Continue or save as PDF."
                                                    } catch (cancelled: CancellationException) {
                                                        throw cancelled
                                                    } catch (failure: Exception) {
                                                        if (captureTarget.exists() && !captureTarget.delete()) {
                                                            android.util.Log.w("FormaScan", "Invalid encrypted capture cleanup failed.")
                                                        }
                                                        inFlightCapture = null
                                                        android.util.Log.w(
                                                            "FormaScan",
                                                            "Encrypted capture verification failed: " + failure.javaClass.simpleName
                                                        )
                                                        status = "The captured page could not be verified securely. Try again."
                                                    } finally {
                                                        busy = false
                                                    }
                                                }
                                            }

                                            override fun onError(exception: ImageCaptureException) {
                                                try {
                                                    limitedOutput.close()
                                                } catch (closeFailure: Exception) {
                                                    android.util.Log.w(
                                                        "FormaScan",
                                                        "Failed capture stream close: " + closeFailure.javaClass.simpleName
                                                    )
                                                }
                                                if (captureTarget.exists() && !captureTarget.delete()) {
                                                    android.util.Log.w("FormaScan", "Failed capture cleanup failed.")
                                                }
                                                inFlightCapture = null
                                                android.util.Log.w(
                                                    "FormaScan",
                                                    "Image capture failed: " + exception.javaClass.simpleName
                                                )
                                                status = "Capture failed. Check available storage and try again."
                                                busy = false
                                            }
                                        }
                                    )
                                } catch (failure: Exception) {
                                    try {
                                        targetStream?.close()
                                    } catch (closeFailure: Exception) {
                                        android.util.Log.w(
                                            "FormaScan",
                                            "Capture stream cleanup failed: " + closeFailure.javaClass.simpleName
                                        )
                                    }
                                    target?.let { temporaryFile ->
                                        if (temporaryFile.exists() && !temporaryFile.delete()) {
                                            android.util.Log.w("FormaScan", "Capture setup cleanup failed.")
                                        }
                                    }
                                    inFlightCapture = null
                                    android.util.Log.w(
                                        "FormaScan",
                                        "Capture setup failed: " + failure.javaClass.simpleName
                                    )
                                    status = "Camera could not securely capture this page. Check storage and secure hardware support."
                                    busy = false
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) { Box(Modifier.size(58.dp).clip(CircleShape).background(Color.White)) }
                }
                Text("Tap to capture · Keep the page inside the frame", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                if (pages.isNotEmpty()) {
                    Button(
                        onClick = {
                            busy = true
                            status = "Preparing your PDF locally…"
                            scope.launch {
                                try {
                                    val file = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        createScanPdf(context, pages.map { it.file })
                                    }
                                    pendingPdf = file
                                    status = "PDF ready. Choose where to save it."
                                    launchFormaCreateDocument(savePdf, FormaCreateDocumentRequest("application/pdf", "FORMA-scan.pdf", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (failure: Exception) {
                                    android.util.Log.w(
                                        "FormaScan",
                                        "PDF generation failed: " + failure.javaClass.simpleName
                                    )
                                    status = "Could not create PDF. Check the captured pages and available storage."
                                } finally { busy = false }
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Create PDF · ${pages.size} pages") }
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
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Text(
                        "Capture or save operation in progress…",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            FormaMotionStatusText(status, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private tailrec fun Context.findLifecycleOwner(): LifecycleOwner? = when (this) {
    is LifecycleOwner -> this
    is ContextWrapper -> baseContext.findLifecycleOwner()
    else -> null
}

private suspend fun Context.awaitCameraProvider(): ProcessCameraProvider =
    suspendCancellableCoroutine { continuation ->
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try { continuation.resume(future.get()) }
            catch (failure: Exception) { continuation.resumeWithException(failure) }
        }, ContextCompat.getMainExecutor(this))
    }

/**
 * Enforces the bounded cumulative decode-work budget for a multi-page scan.
 * Each page bitmap is recycled before the next page is decoded, so this is a
 * processing-work limit, not a claim about simultaneously resident bitmap memory.
 */
internal fun isWithinScanPixelBudget(processedPixels: Long, nextPagePixels: Long): Boolean =
    processedPixels >= 0L &&
        nextPagePixels > 0L &&
        processedPixels <= MAX_SCAN_TOTAL_PIXELS &&
        nextPagePixels <= MAX_SCAN_TOTAL_PIXELS - processedPixels

internal suspend fun createScanPdf(context: Context, pages: List<File>): File {
    require(pages.isNotEmpty()) {
        "Capture at least one page before creating a PDF."
    }
    require(pages.size <= MAX_SCAN_PAGES) {
        "A scan can contain no more than 500 pages."
    }
    require(pages.all { it.isFile && it.length() > 0L }) {
        "A captured page is missing or empty. Remove it and capture the page again."
    }

    val document = PdfDocument()
    var output: File? = null
    var primaryFailure: Throwable? = null
    var totalProcessedPixels = 0L

    try {
        for ((index, file) in pages.withIndex()) {
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            val bounds = readEncryptedScanImageBounds(file)
            var sample = 1
            while (
                (bounds.outWidth.toLong() / sample) *
                (bounds.outHeight.toLong() / sample) > MAX_SCAN_PAGE_PIXELS
            ) {
                if (sample > (1 shl 29)) {
                    throw ScanLimitException("A captured image is too large to decode safely.")
                }
                sample *= 2
            }

            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            val bitmap = decodeEncryptedScanBitmap(file, sample)
            try {
                val decodedPixels = bitmap.width.toLong() * bitmap.height.toLong()
                if (decodedPixels > MAX_SCAN_PAGE_PIXELS ||
                    !isWithinScanPixelBudget(totalProcessedPixels, decodedPixels)
                ) {
                    throw ScanLimitException("The scan exceeds the safe aggregate image-processing pixel limit.")
                }
                totalProcessedPixels += decodedPixels

                val pageWidth = 595
                val pageHeight = 842
                val margin = 24
                val fitScale = minOf(
                    (pageWidth - margin * 2).toFloat() / bitmap.width,
                    (pageHeight - margin * 2).toFloat() / bitmap.height
                )
                val width = (bitmap.width * fitScale).toInt().coerceAtLeast(1)
                val height = (bitmap.height * fitScale).toInt().coerceAtLeast(1)
                val left = (pageWidth - width) / 2
                val top = (pageHeight - height) / 2
                val page = document.startPage(
                    PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                )
                try {
                    page.canvas.drawBitmap(
                        bitmap,
                        null,
                        Rect(left, top, left + width, top + height),
                        null
                    )
                } finally {
                    document.finishPage(page)
                }
            } finally {
                bitmap.recycle()
            }
        }

        kotlinx.coroutines.currentCoroutineContext().ensureActive()
        val generatedFile = File.createTempFile("forma-scan-", ".pdf.enc", context.cacheDir)
        output = generatedFile
        val encryptedOutput = RecentDocumentCrypto.createEncryptedOutputStream(
            generatedFile,
            SCAN_PDF_CRYPTO_PURPOSE
        )
        LimitedOutputStream(encryptedOutput, MAX_SCAN_PDF_BYTES).use { stream ->
            document.writeTo(stream)
            stream.flush()
        }
        RecentDocumentCrypto.verifyEncryptedFile(
            generatedFile,
            SCAN_PDF_CRYPTO_PURPOSE,
            MAX_SCAN_PDF_BYTES
        )
        return generatedFile
    } catch (failure: Throwable) {
        primaryFailure = failure
        output?.let {
            if (it.exists() && !it.delete()) {
                android.util.Log.w("FormaScan", "Failed encrypted PDF cleanup after generation error.")
            }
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
                    "FormaScan",
                    "PDF document close failed after generation error: " + closeFailure.javaClass.simpleName
                )
            } else {
                output?.let { generated ->
                    if (generated.exists() && !generated.delete()) {
                        android.util.Log.w("FormaScan", "Failed encrypted PDF cleanup after document close error.")
                    }
                }
                throw closeFailure
            }
        }
    }
}

private suspend fun readEncryptedScanImageBounds(file: File): BitmapFactory.Options {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    RecentDocumentCrypto.openDecryptedInputStream(
        file,
        SCAN_PAGE_CRYPTO_PURPOSE,
        MAX_SCAN_SOURCE_IMAGE_BYTES
    ).use { input ->
        BitmapFactory.decodeStream(input, null, bounds)
        drainScanInputCancellable(input)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        throw IOException("A captured page could not be decoded.")
    }
    return bounds
}

private suspend fun decodeEncryptedScanBitmap(file: File, sample: Int): Bitmap {
    var bitmap: Bitmap? = null
    RecentDocumentCrypto.openDecryptedInputStream(
        file,
        SCAN_PAGE_CRYPTO_PURPOSE,
        MAX_SCAN_SOURCE_IMAGE_BYTES
    ).use { input ->
        bitmap = BitmapFactory.decodeStream(
            input,
            null,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
        )
        try {
            drainScanInputCancellable(input)
        } catch (failure: Exception) {
            bitmap?.recycle()
            throw failure
        }
    }
    return bitmap ?: throw IOException("A captured page could not be decoded.")
}

private suspend fun drainScanInputCancellable(input: InputStream) {
    val buffer = ByteArray(16 * 1024)
    while (true) {
        kotlinx.coroutines.currentCoroutineContext().ensureActive()
        val count = input.read(buffer)
        if (count < 0) break
    }
}

private fun drainScanInput(input: InputStream) {
    val buffer = ByteArray(16 * 1024)
    while (input.read(buffer) >= 0) {
        // Read to EOF so CipherInputStream verifies the AES-GCM authentication tag.
    }
}

private fun decodeScanPreview(file: File, maximumDimension: Int): Bitmap? {
    if (maximumDimension <= 0) return null
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        RecentDocumentCrypto.openDecryptedInputStream(
            file,
            SCAN_PAGE_CRYPTO_PURPOSE,
            MAX_SCAN_SOURCE_IMAGE_BYTES
        ).use { input ->
            BitmapFactory.decodeStream(input, null, bounds)
            drainScanInput(input)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / sample > maximumDimension || bounds.outHeight / sample > maximumDimension) {
            if (sample >= (1 shl 30)) return null
            sample *= 2
        }

        var bitmap: Bitmap? = null
        RecentDocumentCrypto.openDecryptedInputStream(
            file,
            SCAN_PAGE_CRYPTO_PURPOSE,
            MAX_SCAN_SOURCE_IMAGE_BYTES
        ).use { input ->
            bitmap = BitmapFactory.decodeStream(
                input,
                null,
                BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
            )
            try {
                drainScanInput(input)
            } catch (failure: Exception) {
                bitmap?.recycle()
                throw failure
            }
        }
        bitmap
    } catch (_: Exception) {
        null
    }
}
