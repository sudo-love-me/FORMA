package org.forma.app


import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private data class FormaScanPage(val file: File)

@Composable
internal fun FormaScanScreen(
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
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
    var status by remember { mutableStateOf("Scan one or more paper pages, then save them as a PDF.") }
    var pendingPdf by remember { mutableStateOf<File?>(null) }
    val latestPendingPdf by rememberUpdatedState(pendingPdf)

    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        cameraGranted = granted
        permissionDenied = !granted
        status = if (granted) "Camera ready. Position the page and capture it." else "Camera permission was not granted. Allow camera access to scan paper documents."
    }

    // Entering Scan is the user's explicit request to use the camera.
    LaunchedEffect(Unit) {
        if (!cameraGranted) cameraPermission.launch(Manifest.permission.CAMERA)
    }

    val savePdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { destination: Uri? ->
        val source = pendingPdf
        if (destination == null || source == null) {
            status = "Save cancelled. Your captured pages remain available in this scan."
        } else {
            scope.launch {
                busy = true
                try {
                    withContext(kotlinx.coroutines.Dispatchers.IO) {
                        context.contentResolver.openOutputStream(destination, "wt")?.use { output ->
                            source.inputStream().use { input -> input.copyTo(output) }
                        } ?: error("The selected save location could not be opened.")
                    }
                    RecentDocumentStore.remember(context, destination)
                    status = "Scanned document saved."
                    onSaved()
                    pages.forEach { it.file.delete() }
                    pages.clear()
                    source.delete()
                    pendingPdf = null
                } catch (failure: Exception) {
                    status = "Could not save the scanned PDF: " + (failure.message ?: "Choose another location.")
                } finally { busy = false }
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
                status = "Camera could not start: " + (failure.message ?: "Check camera availability.")
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pages.forEach { it.file.delete() }
            latestPendingPdf?.delete()
            latestProvider?.unbindAll()
        }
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
        var imageScale by remember { mutableStateOf(1f) }
        Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp)).background(Color.Black)) {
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
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        pages.takeLast(5).forEachIndexed { index, _ ->
                            Box(
                                Modifier.size(38.dp).clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF303030)).border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) { Text((pages.size - minOf(pages.size, 5) + index + 1).toString(), color = Color.White) }
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = {
                            pages.lastOrNull()?.file?.delete()
                            if (pages.isNotEmpty()) pages.removeAt(pages.lastIndex)
                            status = "Last captured page removed."
                        }, enabled = pages.isNotEmpty() && !busy) { Text("Remove last", color = Color.White) }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Box(
                        Modifier.size(76.dp).clip(CircleShape).background(Color.White).border(5.dp, Color(0xFFB8B8B8), CircleShape)
                            .clickable(enabled = !busy && imageCapture != null) {
                                val capture = imageCapture
                                if (capture == null || busy) return@clickable
                                busy = true
                                val target = File(context.cacheDir, "forma-scan-" + System.nanoTime() + ".jpg")
                                val options = ImageCapture.OutputFileOptions.Builder(target).build()
                                capture.takePicture(options, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                                        pages.add(FormaScanPage(target))
                                        status = "Page " + pages.size + " captured. Continue or save as PDF."
                                        busy = false
                                    }
                                    override fun onError(exception: ImageCaptureException) {
                                        target.delete()
                                        status = "Capture failed: " + (exception.message ?: "Try again.")
                                        busy = false
                                    }
                                })
                            },
                        contentAlignment = Alignment.Center
                    ) { Box(Modifier.size(58.dp).clip(CircleShape).background(Color.White)) }
                }
                Text("Tap the shutter to capture each page.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Output size", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.weight(1f))
                    Text("${(imageScale * 100).toInt()}%", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
                Slider(value = imageScale, onValueChange = { imageScale = it }, valueRange = 0.35f..1f)
                if (pages.isNotEmpty()) {
                    Button(
                        onClick = {
                            busy = true
                            status = "Preparing your PDF locally…"
                            scope.launch {
                                try {
                                    val file = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        createScanPdf(context, pages.map { it.file }, imageScale)
                                    }
                                    pendingPdf = file
                                    status = "PDF ready. Choose where to save it."
                                    savePdf.launch("FORMA-scan.pdf")
                                } catch (failure: Exception) {
                                    status = "Could not create PDF: " + (failure.message ?: "Try capturing the pages again.")
                                } finally { busy = false }
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Create PDF · ${pages.size} pages") }
                }
            }
            Text(status, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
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

private fun createScanPdf(context: Context, pages: List<File>, imageScale: Float): File {
    require(pages.isNotEmpty()) { "Capture at least one page before creating a PDF." }
    val document = PdfDocument()
    try {
        pages.forEachIndexed { index, file ->
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            require(bounds.outWidth > 0 && bounds.outHeight > 0) { "A captured page could not be read." }
            var sample = 1
            while ((bounds.outWidth / sample).toLong() * (bounds.outHeight / sample).toLong() > 8_000_000L) sample *= 2
            val bitmap = BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
                ?: error("A captured page could not be decoded.")
            try {
                val pageWidth = 595
                val pageHeight = 842
                val margin = 24
                val fitScale = minOf((pageWidth - margin * 2).toFloat() / bitmap.width, (pageHeight - margin * 2).toFloat() / bitmap.height)
                val scale = fitScale * imageScale.coerceIn(0.35f, 1f)
                val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
                val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
                val left = (pageWidth - width) / 2
                val top = (pageHeight - height) / 2
                val page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create())
                page.canvas.drawBitmap(bitmap, null, Rect(left, top, left + width, top + height), null)
                document.finishPage(page)
            } finally { bitmap.recycle() }
        }
        val output = File(context.cacheDir, "forma-scan-" + System.nanoTime() + ".pdf")
        output.outputStream().use { document.writeTo(it) }
        return output
    } finally { document.close() }
}
