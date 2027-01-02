package org.forma.app

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import com.tom_roush.pdfbox.rendering.ImageType
import com.tom_roush.pdfbox.rendering.PDFRenderer
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.MessageDigest

private const val SIGNATURE_MAX_PDF_BYTES = 25 * 1024 * 1024
private const val SIGNATURE_MAX_IMAGE_BYTES = 8 * 1024 * 1024
private const val SIGNATURE_MAX_EXPORTED_PNG_BYTES = SIGNATURE_MAX_IMAGE_BYTES
private const val SIGNATURE_MAX_PAGE_COUNT = 2_000
private const val SIGNATURE_MAX_PAGE_DIMENSION = 20_000
private const val SIGNATURE_MAX_CANVAS_STROKES = 100
private const val SIGNATURE_MAX_POINTS_PER_STROKE = 5_000
private const val SIGNATURE_MAX_TOTAL_POINTS = 25_000

private enum class SignatureStage { DOCUMENT, CREATE, PLACE }
private enum class SignatureMode { DRAW, TYPE, IMPORT }

internal data class SignatureStroke(
    val points: List<Offset>,
    val color: Int,
    val width: Float
)

internal data class SignaturePagePreview(
    val bitmap: Bitmap,
    val pageCount: Int,
    val rotation: Int
)

internal data class PdfSigningInspection(
    val pageCount: Int,
    val encrypted: Boolean,
    val canModify: Boolean
)

@Composable
internal fun PdfSignatureStudio(
    onClose: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()
    val defaultOutputDirectory = LocalFormaDefaultOutputDirectory.current
    val requestDefaultOutputDirectory = LocalFormaRequestDefaultOutputDirectory.current
    val scope = rememberCoroutineScope()

    var stage by rememberSaveable { mutableStateOf(SignatureStage.DOCUMENT.name) }
    var mode by rememberSaveable { mutableStateOf(SignatureMode.DRAW.name) }
    var pdfBytes by remember { mutableStateOf<ByteArray?>(null) }
    // PDF passwords are held only in Compose memory; they are never saved in drafts or preferences.
    var documentPassword by remember { mutableStateOf<String?>(null) }
    var documentIsEncrypted by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var passwordPromptForDraft by remember { mutableStateOf(false) }
    var documentUri by remember { mutableStateOf<String?>(null) }
    var previousDraftUri by remember { mutableStateOf<String?>(null) }
    var restoringDraft by remember { mutableStateOf(true) }
    var pdfName by remember { mutableStateOf("PDF document") }
    var pageCount by remember { mutableStateOf(0) }
    var pageIndex by rememberSaveable { mutableStateOf(0) }
    var pageRotation by remember { mutableStateOf(0) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var previewLoading by remember { mutableStateOf(false) }
    var strokes by remember { mutableStateOf<List<SignatureStroke>>(emptyList()) }
    var undoHistory by remember { mutableStateOf<List<List<SignatureStroke>>>(emptyList()) }
    var redoHistory by remember { mutableStateOf<List<List<SignatureStroke>>>(emptyList()) }
    var isErasing by rememberSaveable { mutableStateOf(false) }
    var activeColor by rememberSaveable { mutableStateOf(AndroidColor.BLACK) }
    var strokeWidth by rememberSaveable { mutableStateOf(3.2f) }
    var typedSignature by remember { mutableStateOf("") }
    var selectedFontFamily by rememberSaveable { mutableStateOf("cursive") }
    var importedSignature by remember { mutableStateOf<ByteArray?>(null) }
    var signaturePng by remember { mutableStateOf<ByteArray?>(null) }
    var signatureWidth by rememberSaveable { mutableStateOf(0.34f) }
    var signatureX by rememberSaveable { mutableStateOf(0.33f) }
    var signatureY by rememberSaveable { mutableStateOf(0.70f) }
    var expandedCanvas by rememberSaveable { mutableStateOf(false) }
    var landscapeMode by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var showApplyConfirmation by remember { mutableStateOf(false) }
    var outputBytes by remember { mutableStateOf<ByteArray?>(null) }

    val hostActivity = remember(context) { findHostActivity(context) }
    val originalOrientation = remember(hostActivity) { hostActivity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }

    val latestDraftFactory = rememberUpdatedState(newValue = {
        documentUri?.let { uri ->
            SignatureDraft(
                documentUri = uri,
                documentName = pdfName,
                stage = stage,
                mode = mode,
                activeColor = activeColor,
                strokeWidth = strokeWidth,
                typedText = typedSignature,
                fontFamily = selectedFontFamily,
                pageIndex = pageIndex,
                signatureX = signatureX,
                signatureY = signatureY,
                signatureWidth = signatureWidth,
                strokes = strokes,
                importedPng = importedSignature?.copyOf()
            )
        }
    })

    fun closeStudio() {
        // Never replace a valid recovery draft with a newly selected, still-locked PDF.
        // A restored locked draft is already safely persisted and needs no password-bearing save.
        if (documentPassword == null) {
            passwordInput = ""
            hostActivity?.requestedOrientation = originalOrientation
            onClose()
            return
        }
        val draft = latestDraftFactory.value()
        if (draft == null) {
            hostActivity?.requestedOrientation = originalOrientation
            onClose()
            return
        }
        busy = true
        scope.launch {
            val saved = withContext(Dispatchers.IO) { SignatureDraftStore.save(context, draft) }
            draft.importedPng?.fill(0)
            if (saved) {
                documentPassword = null
                passwordInput = ""
                hostActivity?.requestedOrientation = originalOrientation
                onClose()
            } else {
                status = "FORMA could not securely save the latest signing progress. Keep this screen open and try again."
                busy = false
            }
        }
    }

    BackHandler(enabled = !busy) { closeStudio() }

    fun recordStrokeChange(next: List<SignatureStroke>) {
        if (next == strokes) return
        undoHistory = (undoHistory + listOf(strokes)).takeLast(50)
        strokes = next
        redoHistory = emptyList()
    }

    fun undoStrokeChange() {
        if (undoHistory.isNotEmpty()) {
            redoHistory = (redoHistory + listOf(strokes)).takeLast(50)
            strokes = undoHistory.last()
            undoHistory = undoHistory.dropLast(1)
        }
    }

    fun redoStrokeChange() {
        if (redoHistory.isNotEmpty()) {
            undoHistory = (undoHistory + listOf(strokes)).takeLast(50)
            strokes = redoHistory.last()
            redoHistory = redoHistory.dropLast(1)
        }
    }

    fun eraseAt(point: Offset) {
        val remaining = strokes.filterNot { stroke -> strokeIsNearPoint(stroke, point, 0.035f) }
        if (remaining.size != strokes.size) recordStrokeChange(remaining)
    }

    fun resetSignature() {
        strokes = emptyList()
        undoHistory = emptyList()
        redoHistory = emptyList()
        isErasing = false
        typedSignature = ""
        selectedFontFamily = "cursive"
        importedSignature?.fill(0)
        signaturePng?.fill(0)
        importedSignature = null
        signaturePng = null
        mode = SignatureMode.DRAW.name
        signatureX = 0.33f
        signatureY = 0.70f
        signatureWidth = 0.34f
        expandedCanvas = false
        landscapeMode = false
        hostActivity?.requestedOrientation = originalOrientation
    }

    fun discardCurrentDocument() {
        SignatureDraftStore.clear(context)
        documentUri?.let { savedUri ->
            runCatching {
                context.contentResolver.releasePersistableUriPermission(
                    Uri.parse(savedUri),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
        documentUri = null
        pdfBytes?.fill(0)
        pdfBytes = null
        documentPassword = null
        passwordInput = ""
        passwordVisible = false
        passwordError = null
        showPasswordDialog = false
        passwordPromptForDraft = false
        documentIsEncrypted = false
        pageCount = 0
        pageIndex = 0
        stage = SignatureStage.DOCUMENT.name
        resetSignature()
    }
    DisposableEffect(hostActivity) {
        val lifecycleOwner = hostActivity as? LifecycleOwner
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                // Hide a revealed PDF password whenever FORMA leaves the foreground.
                passwordVisible = false
                if (documentPassword != null) {
                    val snapshot = latestDraftFactory.value()
                    if (snapshot != null) {
                        CoroutineScope(Dispatchers.IO).launch {
                            SignatureDraftStore.save(context, snapshot)
                            snapshot.importedPng?.fill(0)
                        }
                    }
                }
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
            strokes = emptyList()
            undoHistory = emptyList()
            redoHistory = emptyList()
            signaturePng?.fill(0)
            importedSignature?.fill(0)
            pdfBytes?.fill(0)
            outputBytes?.fill(0)
            documentPassword = null
            passwordInput = ""
            signaturePng = null
            importedSignature = null
            pdfBytes = null
            outputBytes = null
        }
    }

    val openPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            busy = true
            status = "Checking the selected PDF locally…"
            scope.launch {
                var loaded: ByteArray? = null
                try {
                    loaded = withContext(Dispatchers.IO) {
                        readSignatureInput(context, uri, SIGNATURE_MAX_PDF_BYTES).also(::validatePdf)
                    }
                    val displayName = withContext(Dispatchers.IO) { signatureDisplayName(context, uri) }
                    val inspection = try {
                        withContext(Dispatchers.IO) { inspectPdfForSigning(context, loaded!!, "") }
                    } catch (_: InvalidPasswordException) {
                        null
                    }

                    // Keep the selected bytes in memory while the user enters a password.
                    // The original signing draft is not discarded until the new PDF is unlocked.
                    previousDraftUri = documentUri?.takeIf { it != uri.toString() }
                    documentUri = uri.toString()
                    pdfBytes?.fill(0)
                    pdfBytes = loaded
                    loaded = null
                    pdfName = displayName
                    passwordInput = ""
                    passwordVisible = false
                    passwordError = null
                    passwordPromptForDraft = false

                    if (inspection == null || (inspection.encrypted && !inspection.canModify)) {
                        documentPassword = null
                        documentIsEncrypted = true
                        pageCount = 0
                        pageIndex = 0
                        stage = SignatureStage.DOCUMENT.name
                        showPasswordDialog = true
                        passwordError = if (inspection != null) {
                            "This password permits viewing only. Enter the PDF owner password to sign this document."
                        } else null
                        status = "This PDF is password-protected. Enter its password to continue."
                    } else {
                        runCatching {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                        previousDraftUri?.let { oldUri ->
                            runCatching {
                                context.contentResolver.releasePersistableUriPermission(
                                    Uri.parse(oldUri),
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )
                            }
                        }
                        previousDraftUri = null
                        SignatureDraftStore.clear(context)
                        resetSignature()
                        documentPassword = ""
                        documentIsEncrypted = inspection.encrypted
                        pageCount = inspection.pageCount
                        pageIndex = 0
                        stage = SignatureStage.CREATE.name
                        showPasswordDialog = false
                        val canRecoverAfterExit = context.contentResolver.persistedUriPermissions.any {
                            it.uri == uri && it.isReadPermission
                        }
                        status = if (canRecoverAfterExit) {
                            "PDF ready. Create a signature to continue."
                        } else {
                            "PDF ready, but this storage provider did not grant persistent access. Keep FORMA open or select a PDF from a provider that supports recovery."
                        }
                    }
                } catch (failure: Exception) {
                    loaded?.fill(0)
                    status = "FORMA could not open this PDF. Check that it is a valid, accessible PDF and try again."
                } finally {
                    busy = false
                }
            }
        }
    }

    fun cancelPdfPasswordPrompt() {
        passwordInput = ""
        passwordVisible = false
        passwordError = null
        showPasswordDialog = false
        documentPassword = null
        if (!passwordPromptForDraft) {
            documentUri?.let { selectedUri ->
                runCatching {
                    context.contentResolver.releasePersistableUriPermission(
                        Uri.parse(selectedUri),
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
        }
        previousDraftUri = null
        // For a restored draft, retain the encrypted recovery record and its URI grant.
        // For a newly selected PDF, leave any earlier draft untouched until unlock succeeds.
        pdfBytes?.fill(0)
        pdfBytes = null
        documentUri = null
        documentIsEncrypted = false
        pageCount = 0
        pageIndex = 0
        signaturePng?.fill(0)
        signaturePng = null
        stage = SignatureStage.DOCUMENT.name
        val wasDraft = passwordPromptForDraft
        status = if (wasDraft) {
            "The saved signing draft was retained. Unlock its PDF when you are ready to continue."
        } else {
            "PDF selection cancelled. Any previous signing draft was retained."
        }
        passwordPromptForDraft = false
    }

    fun submitPdfPassword() {
        val source = pdfBytes
        val candidate = passwordInput
        if (source == null) {
            passwordError = "Select the PDF again before entering its password."
            return
        }
        if (candidate.isEmpty()) {
            passwordError = "Enter the PDF password."
            return
        }
        if (candidate.length > 256 || candidate.any { it == '\u0000' }) {
            passwordError = "The password is too long or contains an unsupported character."
            return
        }

        busy = true
        passwordError = null
        scope.launch {
            try {
                val inspection = withContext(Dispatchers.IO) {
                    inspectPdfForSigning(context, source, candidate)
                }
                if (inspection.encrypted && !inspection.canModify) {
                    passwordError = "That password only permits viewing. Enter the PDF owner password to sign."
                    return@launch
                }

                documentPassword = candidate
                documentIsEncrypted = inspection.encrypted
                pageCount = inspection.pageCount
                pageIndex = pageIndex.coerceIn(0, (inspection.pageCount - 1).coerceAtLeast(0))
                if (passwordPromptForDraft && stage == SignatureStage.PLACE.name) {
                    signaturePng = withContext(Dispatchers.IO) {
                        when (SignatureMode.valueOf(mode)) {
                            SignatureMode.DRAW -> if (strokes.isEmpty()) null else renderSignatureStrokes(strokes)
                            SignatureMode.TYPE -> typedSignature.takeIf { it.isNotBlank() }?.let {
                                renderTypedSignature(it, selectedFontFamily, context)
                            }
                            SignatureMode.IMPORT -> importedSignature?.copyOf()
                        }
                    }
                }
                if (!passwordPromptForDraft) {
                    documentUri?.let { selectedUri ->
                        runCatching {
                            context.contentResolver.takePersistableUriPermission(
                                Uri.parse(selectedUri),
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                    }
                    previousDraftUri?.let { oldUri ->
                        runCatching {
                            context.contentResolver.releasePersistableUriPermission(
                                Uri.parse(oldUri),
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                    }
                    previousDraftUri = null
                    SignatureDraftStore.clear(context)
                    resetSignature()
                    stage = SignatureStage.CREATE.name
                }
                passwordInput = ""
                passwordVisible = false
                passwordError = null
                showPasswordDialog = false
                passwordPromptForDraft = false
                status = "PDF unlocked locally. Your original password protection will be retained in the signed copy."
            } catch (_: InvalidPasswordException) {
                passwordError = "Incorrect password. Check it and try again."
            } catch (_: Exception) {
                passwordError = "FORMA could not unlock this PDF with that password. Check the password and document format."
            } finally {
                busy = false
            }
        }
    }

    val importSignature = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            busy = true
            scope.launch {
                try {
                    val bytes = withContext(Dispatchers.IO) {
                        val imageBytes = readSignatureInput(context, uri, SIGNATURE_MAX_IMAGE_BYTES)
                        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, options)
                        require(options.outWidth in 1..4_096 && options.outHeight in 1..4_096) {
                            "The signature image dimensions must not exceed 4096 × 4096 pixels."
                        }
                        val aspectRatio = options.outWidth.toFloat() / options.outHeight.toFloat()
                        require(aspectRatio in 1.2f..8f) {
                            "Use a horizontal signature image with an aspect ratio between 1.2:1 and 8:1."
                        }
                        val pixelCount = options.outWidth.toLong() * options.outHeight.toLong()
                        var sampleSize = 1
                        while (pixelCount / (sampleSize.toLong() * sampleSize.toLong()) > 1_000_000L) {
                            sampleSize *= 2
                        }
                        val decoded = BitmapFactory.decodeByteArray(
                            imageBytes,
                            0,
                            imageBytes.size,
                            BitmapFactory.Options().apply { inSampleSize = sampleSize }
                        ) ?: error("FORMA could not decode this signature image.")
                        try {
                            require(decoded.hasAlpha()) {
                                "Choose a PNG image with transparency so the document remains visible behind the signature."
                            }
                            val pixels = IntArray(Math.multiplyExact(decoded.width, decoded.height))
                            decoded.getPixels(pixels, 0, decoded.width, 0, 0, decoded.width, decoded.height)
                            require(pixels.any { (it ushr 24) == 0 }) {
                                "The imported PNG has no transparent area. Use a signature image with a transparent background."
                            }
                            // Preserve the original PNG bytes and full source resolution.
                            imageBytes.copyOf()
                        } finally {
                            decoded.recycle()
                        }
                    }
                    importedSignature?.fill(0)
                    signaturePng?.fill(0)
                    importedSignature = bytes
                    signaturePng = null
                    status = "Signature image imported. Preview it before placing it."
                } catch (failure: Exception) {
                    status = safeFormaFileError(failure, "FORMA could not import this image.")
                } finally {
                    busy = false
                }
            }
        }
    }

    val exportSignaturePng = rememberLauncherForActivityResult(FormaCreateDocumentContract()) { uri: Uri? ->
        val exportStrokes = strokes.map { stroke -> stroke.copy(points = stroke.points.toList()) }
        if (uri == null) {
            status = "PNG export cancelled. Your signature remains on the canvas."
        } else if (exportStrokes.isEmpty()) {
            status = "Draw a signature before exporting it."
        } else {
            busy = true
            scope.launch {
                var pngBytes: ByteArray? = null
                try {
                    pngBytes = withContext(Dispatchers.IO) {
                        renderSignatureStrokes(exportStrokes, width = 4_096, height = 1_434)
                    }
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
                            stream.write(pngBytes!!)
                            stream.flush()
                        } ?: error("The selected save location could not be opened.")
                        val written = readSignatureInput(context, uri, SIGNATURE_MAX_EXPORTED_PNG_BYTES)
                        try {
                            require(MessageDigest.isEqual(sha256(pngBytes!!), sha256(written))) {
                                "FORMA could not verify the exported PNG. Choose another destination and try again."
                            }
                            require(written.size >= 8 &&
                                written.copyOfRange(0, 8).contentEquals(byteArrayOf(
                                    0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
                                ))) {
                                "The saved file did not pass PNG format verification."
                            }
                        } finally {
                            written.fill(0)
                        }
                    }
                    status = "Transparent signature PNG saved and verified. You can reuse it from Import."
                } catch (failure: Exception) {
                    status = safeFormaFileError(failure, "FORMA could not export the signature PNG.")
                } finally {
                    pngBytes?.fill(0)
                    busy = false
                }
            }
        }
    }

    val savePdf = rememberLauncherForActivityResult(FormaCreateDocumentContract()) { uri: Uri? ->
        val bytes = outputBytes
        val password = documentPassword ?: ""
        val expectedEncryption = documentIsEncrypted
        val expectedPageCount = pageCount
        if (uri == null || bytes == null) {
            status = "Save cancelled. The original PDF remains unchanged."
        } else {
            busy = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
                            stream.write(bytes)
                            stream.flush()
                        } ?: error("The selected save location could not be opened.")
                        val written = readSignatureInput(context, uri, SIGNATURE_MAX_PDF_BYTES * 2)
                        try {
                            require(MessageDigest.isEqual(sha256(bytes), sha256(written))) {
                                "FORMA could not verify the saved PDF. Choose another destination and try again."
                            }
                            val verification = inspectPdfForSigning(context, written, password)
                            require(verification.encrypted == expectedEncryption) {
                                "The saved copy did not retain the source PDF's password protection. The file was not accepted."
                            }
                            require(verification.pageCount == expectedPageCount) {
                                "The saved PDF page count changed unexpectedly. The file was not accepted."
                            }
                        } finally {
                            written.fill(0)
                        }
                    }
                    RecentDocumentStore.remember(context, uri)
                    status = "Signed PDF saved and verified. Your original document was not changed."
                    SignatureDraftStore.clear(context)
                    documentUri?.let { savedUri ->
                        runCatching {
                            context.contentResolver.releasePersistableUriPermission(
                                Uri.parse(savedUri),
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                    }
                    documentUri = null
                    documentPassword = null
                    passwordInput = ""
                    documentIsEncrypted = false
                    bytes.fill(0)
                    outputBytes = null
                    pdfBytes?.fill(0)
                    pdfBytes = null
                    // Compose may still be drawing this bitmap; release it through GC.
                    previewBitmap = null
                    pageCount = 0
                    pageIndex = 0
                    resetSignature()
                    stage = SignatureStage.DOCUMENT.name
                    hostActivity?.requestedOrientation = originalOrientation
                    onSaved()
                } catch (failure: Exception) {
                    status = safeFormaFileError(failure, "FORMA could not verify the saved PDF.")
                } finally {
                    busy = false
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            val recovered = withContext(Dispatchers.IO) { SignatureDraftStore.load(context) }
            if (recovered != null) {
                val recoveredUri = Uri.parse(recovered.documentUri)
                val hasGrant = context.contentResolver.persistedUriPermissions.any {
                    it.uri == recoveredUri && it.isReadPermission
                }
                if (!hasGrant) {
                    status = "A signing draft was found, but Android no longer grants access to its PDF. Select the original PDF again to continue."
                } else {
                    val recoveredPdf = withContext(Dispatchers.IO) {
                        readSignatureInput(context, recoveredUri, SIGNATURE_MAX_PDF_BYTES).also(::validatePdf)
                    }
                    val inspection = try {
                        withContext(Dispatchers.IO) { inspectPdfForSigning(context, recoveredPdf, "") }
                    } catch (_: InvalidPasswordException) {
                        null
                    }
                    documentUri = recovered.documentUri
                    pdfBytes?.fill(0)
                    pdfBytes = recoveredPdf
                    pdfName = recovered.documentName
                    documentIsEncrypted = inspection?.encrypted ?: true
                    documentPassword = if (inspection == null || (inspection.encrypted && !inspection.canModify)) null else ""
                    pageCount = inspection?.pageCount ?: 0
                    stage = runCatching { SignatureStage.valueOf(recovered.stage).name }.getOrDefault(SignatureStage.CREATE.name)
                    mode = runCatching { SignatureMode.valueOf(recovered.mode).name }.getOrDefault(SignatureMode.DRAW.name)
                    activeColor = recovered.activeColor
                    strokeWidth = recovered.strokeWidth
                    typedSignature = recovered.typedText
                    selectedFontFamily = normalizeSignatureFontFamily(recovered.fontFamily)
                    pageIndex = recovered.pageIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                    signatureX = recovered.signatureX
                    signatureY = recovered.signatureY
                    signatureWidth = recovered.signatureWidth
                    strokes = recovered.strokes
                    importedSignature = recovered.importedPng
                    if (documentPassword == null) {
                        showPasswordDialog = true
                        passwordPromptForDraft = true
                        passwordInput = ""
                        passwordVisible = false
                        passwordError = if (inspection != null) {
                            "This password permits viewing only. Enter the PDF owner password to sign this document."
                        } else null
                        status = "Your signing draft is restored, but the PDF must be unlocked before you can continue."
                    } else {
                        if (stage == SignatureStage.PLACE.name) {
                            signaturePng = withContext(Dispatchers.IO) {
                                when (SignatureMode.valueOf(mode)) {
                                    SignatureMode.DRAW -> if (strokes.isEmpty()) null else renderSignatureStrokes(strokes)
                                    SignatureMode.TYPE -> typedSignature.takeIf { it.isNotBlank() }?.let {
                                        renderTypedSignature(it, selectedFontFamily, context)
                                    }
                                    SignatureMode.IMPORT -> importedSignature?.copyOf()
                                }
                            }
                        }
                        status = "Your encrypted signing draft has been restored."
                    }
                    landscapeMode = false
                    hostActivity?.requestedOrientation = originalOrientation
                }
            }
        } catch (failure: Exception) {
            status = "FORMA could not restore the signing draft. Your encrypted recovery data has been retained."
        } finally {
            restoringDraft = false
        }
    }

    LaunchedEffect(
        documentUri, documentPassword, stage, mode, activeColor, strokeWidth, typedSignature,
        selectedFontFamily, pageIndex, signatureX, signatureY, signatureWidth,
        strokes, importedSignature
    ) {
        val uri = documentUri ?: return@LaunchedEffect
        if (documentPassword == null || restoringDraft) return@LaunchedEffect
        delay(350)
        val draft = SignatureDraft(
            documentUri = uri,
            documentName = pdfName,
            stage = stage,
            mode = mode,
            activeColor = activeColor,
            strokeWidth = strokeWidth,
            typedText = typedSignature,
            fontFamily = selectedFontFamily,
            pageIndex = pageIndex,
            signatureX = signatureX,
            signatureY = signatureY,
            signatureWidth = signatureWidth,
            strokes = strokes,
            importedPng = importedSignature?.copyOf()
        )
        val saved = withContext(Dispatchers.IO) { SignatureDraftStore.save(context, draft) }
        draft.importedPng?.fill(0)
        if (!saved) {
            status = "Encrypted recovery could not be updated. Keep FORMA open until the draft is saved."
        }
    }

    LaunchedEffect(pdfBytes, pageIndex, documentUri, documentPassword) {
        val source = pdfBytes ?: return@LaunchedEffect
        val password = documentPassword ?: return@LaunchedEffect
        val sourceUri = documentUri?.let(Uri::parse) ?: return@LaunchedEffect
        previewLoading = true
        try {
            val rendered = withContext(Dispatchers.IO) {
                renderSignaturePage(context, sourceUri, source, password, pageIndex)
            }
            // Do not recycle a bitmap while a Compose Image may still reference it.
            previewBitmap = rendered.bitmap
            pageRotation = rendered.rotation
            if (rendered.rotation != 0) {
                status = "This page is rotated. FORMA currently supports signature placement on pages with 0° rotation."
            }
        } catch (failure: Exception) {
            status = safeFormaFileError(failure, "FORMA could not preview this PDF page.")
            previewBitmap = null
        } finally {
            previewLoading = false
        }
    }

    fun createCurrentSignature(): ByteArray? {
        return when (SignatureMode.valueOf(mode)) {
            SignatureMode.DRAW -> if (strokes.isEmpty()) null else renderSignatureStrokes(strokes)
            SignatureMode.TYPE -> typedSignature.trim().takeIf { it.isNotEmpty() }?.let { renderTypedSignature(it, selectedFontFamily, context) }
            SignatureMode.IMPORT -> importedSignature?.copyOf()
        }
    }

    val darkTheme = isSystemInDarkTheme()
    val premiumNavy = if (darkTheme) Color(0xFFD6C29E) else Color(0xFF172B43)
    val premiumHeader = Color(0xFF172B43)
    val premiumGold = Color(0xFFB99A68)
    val premiumSurface = if (darkTheme) Color(0xFF20252D) else Color(0xFFFFFEFC)
    val premiumMuted = if (darkTheme) Color(0xFFB4BAC4) else Color(0xFF747C87)
    val premiumBorder = if (darkTheme) Color(0xFF3A424D) else Color(0xFFE7E1D8)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(Modifier.fillMaxWidth(), color = premiumHeader, shape = RoundedCornerShape(22.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(13.dp), color = Color(0xFF2B4058), modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) { Text("✎", color = Color(0xFFE1C99F), fontSize = 25.sp) }
                    }
                    Text(
                        "Signature Studio",
                        modifier = Modifier.weight(1f).padding(start = 12.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    TextButton(onClick = { closeStudio() }, enabled = !busy, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) {
                        Text("Close")
                    }
                }
            }

            SignatureProgress(
                stage = SignatureStage.valueOf(stage),
                accent = premiumNavy,
                gold = premiumGold,
                muted = premiumMuted,
                border = premiumBorder
            )

            when (SignatureStage.valueOf(stage)) {
                SignatureStage.DOCUMENT -> {
                    Card(colors = CardDefaults.cardColors(containerColor = premiumSurface), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("BEGIN WITH YOUR DOCUMENT", color = premiumGold, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.1.sp)
                            Text("A better way to sign.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Choose a PDF and create a separate signed copy. Your original document remains unchanged.",
                                color = premiumMuted, style = MaterialTheme.typography.bodyMedium
                            )
                            Surface(color = if (darkTheme) Color(0xFF29313B) else Color(0xFFF4F1EB), shape = RoundedCornerShape(14.dp)) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("▤", color = premiumNavy, fontSize = 25.sp)
                                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                        Text("Local document processing", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                        Text("No automatic upload", color = premiumMuted, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("✓", color = premiumGold, fontSize = 18.sp)
                                }
                            }
                            Button(
                                onClick = { openPdf.launch(arrayOf("application/pdf")) },
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(13.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = premiumHeader, contentColor = Color.White)
                            ) { Text("Choose PDF  →", fontWeight = FontWeight.SemiBold) }
                        }
                    }
                    PrivacyNote("Your PDF stays on this device. It is not uploaded by this workflow.")
                }

                SignatureStage.CREATE -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = premiumSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, premiumBorder)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("▤", color = premiumNavy, fontSize = 22.sp)
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text(pdfName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(pageCount.toString() + " pages · PDF document", style = MaterialTheme.typography.bodySmall, color = premiumMuted)
                            }
                            TextButton(onClick = { discardCurrentDocument() }, enabled = !busy) { Text("Change") }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("CREATE YOUR SIGNATURE", color = premiumGold, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.1.sp)
                        Text("Make it yours.", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("Draw, type, or import a signature.", color = premiumMuted, style = MaterialTheme.typography.bodySmall)
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        SignatureMode.values().forEach { option ->
                            FilterChip(
                                selected = mode == option.name,
                                onClick = { mode = option.name; status = null },
                                label = { Text(option.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                enabled = !busy,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    if (SignatureMode.valueOf(mode) == SignatureMode.DRAW) {
                        SignatureCanvas(
                            strokes = strokes,
                            activeColor = activeColor,
                            strokeWidth = strokeWidth,
                            expanded = expandedCanvas,
                            landscapeMode = landscapeMode,
                            onExpandedChange = { expandedCanvas = it },
                            isErasing = isErasing,
                            undoEnabled = undoHistory.isNotEmpty(),
                            redoEnabled = redoHistory.isNotEmpty(),
                            onUndo = { undoStrokeChange() },
                            onRedo = { redoStrokeChange() },
                            onClear = { recordStrokeChange(emptyList()) },
                            onEraseModeChange = { isErasing = it },
                            onEraseAt = { point -> eraseAt(point) },
                            onStrokeAdded = { stroke ->
                                if (strokes.size < SIGNATURE_MAX_CANVAS_STROKES && strokes.sumOf { it.points.size } < SIGNATURE_MAX_TOTAL_POINTS) {
                                    recordStrokeChange(strokes + stroke)
                                } else {
                                    status = "The signature has reached the stroke limit. Clear or undo strokes to continue."
                                }
                            },
                            onStrokeUpdated = { updated ->
                                if (strokes.isNotEmpty()) {
                                    val currentPointCount = strokes.sumOf { it.points.size }
                                    if (currentPointCount < SIGNATURE_MAX_TOTAL_POINTS) {
                                        val next = strokes.toMutableList()
                                        next[next.lastIndex] = updated
                                        strokes = next
                                    } else {
                                        status = "The signature has reached the drawing limit. Undo or clear strokes to continue."
                                    }
                                }
                            },
                            onLandscapeToggle = {
                                landscapeMode = !landscapeMode
                                hostActivity?.requestedOrientation = if (landscapeMode) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE else originalOrientation
                            }
                        )
                        Surface(
                            color = premiumSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, premiumBorder)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Ink color", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                                        Text("Choose your preferred tone", color = premiumMuted, style = MaterialTheme.typography.bodySmall)
                                    }
                                    listOf(
                                        AndroidColor.rgb(23, 43, 67),
                                        AndroidColor.BLACK,
                                        AndroidColor.rgb(49, 92, 141),
                                        AndroidColor.rgb(82, 108, 96)
                                    ).forEach { color ->
                                        val selected = activeColor == color
                                        Surface(
                                            modifier = Modifier.padding(start = 9.dp).size(29.dp).clip(CircleShape).border(
                                                if (selected) 2.dp else 1.dp,
                                                if (selected) premiumGold else premiumBorder,
                                                CircleShape
                                            ).semantics { contentDescription = if (selected) "Selected ink color" else "Select ink color" },
                                            shape = CircleShape,
                                            color = Color(color),
                                            onClick = { activeColor = color }
                                        ) {}
                                    }
                                }
                                Text("Stroke weight", style = MaterialTheme.typography.labelLarge)
                                Slider(value = strokeWidth, onValueChange = { strokeWidth = it }, valueRange = 1.5f..6.5f)
                            }
                        }
                    } else if (SignatureMode.valueOf(mode) == SignatureMode.TYPE) {
                        Surface(color = premiumSurface, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, premiumBorder)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = typedSignature,
                                    onValueChange = { typedSignature = it.take(80) },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Type your signature") },
                                    supportingText = { Text("Use the name or text you normally sign with.") },
                                    singleLine = true
                                )
                                Text(
                                    typedSignature.ifBlank { "Signature preview" },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                                    color = premiumNavy,
                                    fontSize = 32.sp,
                                    fontFamily = FontFamily(signatureTypeface(selectedFontFamily, context)),
                                    fontStyle = FontStyle.Normal
                                )
                                Text("FONT STYLE", color = premiumGold, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                                Row(
                                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "cursive" to "Cursive",
                                        "dancing_script" to "Dancing Script",
                                        "homemade_apple" to "Homemade Apple",
                                        "great_vibes" to "Great Vibes",
                                        "alex_brush" to "Alex Brush",
                                        "handwritten" to "Handwritten",
                                        "serif" to "Serif",
                                        "simple" to "Simple",
                                        "mono" to "Mono",
                                        "classic" to "Classic"
                                    ).forEach { (family, label) ->
                                        FilterChip(
                                            selected = selectedFontFamily == family,
                                            onClick = { selectedFontFamily = family },
                                            label = { Text(label, maxLines = 1, softWrap = false) },
                                            enabled = !busy
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Card(colors = CardDefaults.cardColors(containerColor = premiumSurface), shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Import a transparent PNG", style = MaterialTheme.typography.titleMedium)
                                Text("Use a horizontal image with a transparent background, up to 4096 × 4096 pixels.", color = premiumMuted)
                                OutlinedButton(onClick = { importSignature.launch(arrayOf("image/png")) }, enabled = !busy) {
                                    Text(if (importedSignature == null) "Choose image" else "Change image")
                                }
                                if (importedSignature != null) Text("Signature image ready.", color = premiumNavy)
                            }
                        }
                    }

                    if (SignatureMode.valueOf(mode) == SignatureMode.DRAW) {
                        Surface(
                            color = premiumSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, premiumBorder)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Reuse your signature", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Export your drawing as a transparent PNG, up to 4096 × 1434 pixels. You can import it again whenever you need it.",
                                    color = premiumMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                OutlinedButton(
                                    onClick = { launchFormaCreateDocument(exportSignaturePng, FormaCreateDocumentRequest("image/png", "FORMA-signature.png", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory) },
                                    enabled = !busy && strokes.isNotEmpty(),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Export transparent PNG", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                    PrivacyNote("Your signature stays on this device. FORMA exports it only when you choose Export transparent PNG.")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { discardCurrentDocument() }, enabled = !busy,
                            modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(13.dp)
                        ) { Text("Cancel") }
                        Button(
                            onClick = {
                                try {
                                    val image = createCurrentSignature()
                                    if (image == null) status = "Create or import a signature before continuing."
                                    else {
                                        signaturePng?.fill(0)
                                        signaturePng = image
                                        stage = SignatureStage.PLACE.name
                                        status = "Review the signature placement before applying it."
                                    }
                                } catch (failure: Exception) {
                                    status = safeFormaFileError(failure, "FORMA could not prepare the signature preview. Review the drawing and try again.")
                                }
                            },
                            enabled = !busy && when (SignatureMode.valueOf(mode)) {
                                SignatureMode.DRAW -> strokes.isNotEmpty()
                                SignatureMode.TYPE -> typedSignature.isNotBlank()
                                SignatureMode.IMPORT -> importedSignature != null
                            },
                            modifier = Modifier.weight(1.4f).height(50.dp),
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = premiumHeader, contentColor = Color.White)
                        ) { Text("Preview  →", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, softWrap = false) }
                    }
                }

                SignatureStage.PLACE -> {
                    Surface(color = premiumSurface, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, premiumBorder)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("DOCUMENT", color = premiumGold, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.1.sp)
                            Text(pdfName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = { pageIndex = (pageIndex - 1).coerceAtLeast(0) }, enabled = pageIndex > 0 && !busy) { Text("‹ Prev") }
                                Text("Page " + (pageIndex + 1) + " of " + pageCount, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                OutlinedButton(onClick = { pageIndex = (pageIndex + 1).coerceAtMost(pageCount - 1) }, enabled = pageIndex < pageCount - 1 && !busy) { Text("Next ›") }
                            }
                        }
                    }
                    if (previewLoading) {
                        Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    } else {
                        val pagePreview = previewBitmap
                        val signature = signaturePng
                        val overlay = remember(signature) { signature?.let(::decodeSignatureOverlay) }
                        val latestSignatureX by androidx.compose.runtime.rememberUpdatedState(signatureX)
                        val latestSignatureY by androidx.compose.runtime.rememberUpdatedState(signatureY)
                        if (pagePreview != null && overlay != null) {
                            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = premiumSurface), shape = RoundedCornerShape(18.dp)) {
                                BoxWithConstraints(
                                    Modifier.fillMaxWidth().padding(10.dp).aspectRatio(pagePreview.width.toFloat() / pagePreview.height.toFloat())
                                        .clip(RoundedCornerShape(8.dp)).background(Color.White)
                                ) {
                                    androidx.compose.foundation.Image(pagePreview.asImageBitmap(), contentDescription = "PDF page " + (pageIndex + 1) + " preview", modifier = Modifier.fillMaxSize())
                                    val overlayWidth = maxWidth * signatureWidth
                                    val overlayHeight = overlayWidth * overlay.height.toFloat() / overlay.width.toFloat()
                                    androidx.compose.foundation.Image(
                                        overlay.asImageBitmap(),
                                        contentDescription = "Signature preview. Drag to reposition.",
                                        modifier = Modifier.absoluteOffset(x = maxWidth * signatureX, y = maxHeight * signatureY)
                                            .width(overlayWidth).height(overlayHeight)
                                            .pointerInput(pagePreview, overlay, signatureWidth) {
                                                detectDragGestures { change, drag ->
                                                    change.consume()
                                                    val widthFraction = drag.x / size.width * signatureWidth
                                                    val heightFraction = drag.y / size.height * (signatureWidth * overlay.height.toFloat() / overlay.width.toFloat())
                                                    signatureX = (latestSignatureX + widthFraction).coerceIn(0f, 1f - signatureWidth)
                                                    signatureY = (latestSignatureY + heightFraction).coerceIn(0f, 1f - (signatureWidth * overlay.height.toFloat() / overlay.width.toFloat()))
                                                }
                                            }
                                    )
                                }
                            }
                            Text("Drag the signature on the page to position it.", color = premiumMuted, style = MaterialTheme.typography.bodySmall)
                            Surface(color = premiumSurface, shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, premiumBorder)) {
                                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Signature size", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = signatureWidth,
                                        onValueChange = {
                                            signatureWidth = it
                                            val image = overlay
                                            val heightFraction = it * image.height.toFloat() / image.width.toFloat()
                                            signatureX = signatureX.coerceIn(0f, 1f - it)
                                            signatureY = signatureY.coerceIn(0f, 1f - heightFraction)
                                        },
                                        valueRange = 0.12f..0.62f
                                    )
                                }
                            }
                        } else if (!previewLoading) {
                            Text("The selected page could not be previewed. Choose another page or document.", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    PrivacyNote("This adds a visible signature image. It does not create a certificate-backed cryptographic digital signature.")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { stage = SignatureStage.CREATE.name }, enabled = !busy,
                            modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(13.dp)
                        ) { Text("Edit") }
                        Button(
                            onClick = { showApplyConfirmation = true },
                            enabled = !busy && !previewLoading && previewBitmap != null && signaturePng != null && pageRotation == 0,
                            modifier = Modifier.weight(1.2f).height(50.dp),
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = premiumHeader, contentColor = Color.White)
                        ) { Text("Place  →", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false) }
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = premiumNavy)
                    Text("Working locally…", color = premiumMuted)
                }
            }
            FormaMotionStatusText(
                text = status,
                color = if (status?.contains("could not", true) == true || status?.contains("failed", true) == true) {
                    MaterialTheme.colorScheme.error
                } else {
                    premiumMuted
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { if (!busy) cancelPdfPasswordPrompt() },
            title = { Text("Unlock protected PDF") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Enter the password for \"$pdfName\" to continue signing.")
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { value ->
                            if (value.length <= 256) {
                                passwordInput = value
                                passwordError = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("PDF password") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                enabled = !busy,
                                modifier = Modifier.semantics {
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                }
                            ) {
                                val iconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                Canvas(modifier = Modifier.size(24.dp)) {
                                    val scale = size.width / 24f
                                    val eye = Path().apply {
                                        moveTo(2f * scale, 12f * scale)
                                        cubicTo(5.2f * scale, 6.7f * scale, 9f * scale, 4f * scale, 12f * scale, 4f * scale)
                                        cubicTo(15f * scale, 4f * scale, 18.8f * scale, 6.7f * scale, 22f * scale, 12f * scale)
                                        cubicTo(18.8f * scale, 17.3f * scale, 15f * scale, 20f * scale, 12f * scale, 20f * scale)
                                        cubicTo(9f * scale, 20f * scale, 5.2f * scale, 17.3f * scale, 2f * scale, 12f * scale)
                                        close()
                                    }
                                    drawPath(eye, iconColor, style = Stroke(width = 1.8f * scale))
                                    drawCircle(iconColor, radius = 3f * scale, center = Offset(12f * scale, 12f * scale))
                                    if (!passwordVisible) {
                                        drawLine(
                                            color = iconColor,
                                            start = Offset(4f * scale, 20f * scale),
                                            end = Offset(20f * scale, 4f * scale),
                                            strokeWidth = 1.8f * scale
                                        )
                                    }
                                }
                            }
                        },
                        isError = passwordError != null,
                        supportingText = {
                            Text(passwordError ?: "The password stays in memory only and is not saved in your signing draft.")
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { submitPdfPassword() },
                    enabled = !busy && passwordInput.isNotEmpty()
                ) {
                    Text(if (busy) "Unlocking…" else "Unlock PDF")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { cancelPdfPasswordPrompt() },
                    enabled = !busy
                ) { Text("Cancel") }
            }
        )
    }

    if (showApplyConfirmation) {
        AlertDialog(
            onDismissRequest = { showApplyConfirmation = false },
            title = { Text("Apply signature to this page?") },
            text = { Text("FORMA will add the visible signature image to page ${pageIndex + 1} and create a separate PDF copy. The original document will remain unchanged.") },
            confirmButton = {
                Button(
                    onClick = {
                        showApplyConfirmation = false
                        val source = pdfBytes
                        val image = signaturePng
                        val password = documentPassword
                        if (source == null || image == null || password == null) {
                            status = "Unlock the PDF and create a signature before applying it."
                        } else {
                            busy = true
                            scope.launch {
                                try {
                                    val result = withContext(Dispatchers.IO) {
                                        applyVisibleSignature(context, source, image, password, pageIndex, signatureX, signatureY, signatureWidth)
                                    }
                                    outputBytes = result
                                    launchFormaCreateDocument(savePdf, FormaCreateDocumentRequest("application/pdf", "FORMA-signed-copy.pdf", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                                } catch (failure: Exception) {
                                    status = safeFormaFileError(failure, "FORMA could not apply the signature.")
                                } finally {
                                    busy = false
                                }
                            }
                        }
                    },
                    enabled = !busy
                ) { Text("Apply and save") }
            },
            dismissButton = { TextButton(onClick = { showApplyConfirmation = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SignatureProgress(
    stage: SignatureStage,
    accent: Color,
    gold: Color,
    muted: Color,
    border: Color
) {
    val labels = listOf("Document", "Create", "Position")
    val current = when (stage) {
        SignatureStage.DOCUMENT -> 0
        SignatureStage.CREATE -> 1
        SignatureStage.PLACE -> 2
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        labels.forEachIndexed { index, label ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Surface(
                    Modifier.fillMaxWidth().height(4.dp),
                    color = when {
                        index < current -> gold
                        index == current -> accent
                        else -> border
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {}
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index == current) accent else muted,
                    fontWeight = if (index == current) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun PrivacyNote(message: String) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceContainerLow).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("●", color = MaterialTheme.colorScheme.primary)
        Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SignatureCanvas(
    strokes: List<SignatureStroke>,
    activeColor: Int,
    strokeWidth: Float,
    expanded: Boolean,
    landscapeMode: Boolean,
    isErasing: Boolean,
    undoEnabled: Boolean,
    redoEnabled: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClear: () -> Unit,
    onEraseModeChange: (Boolean) -> Unit,
    onEraseAt: (Offset) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    onStrokeAdded: (SignatureStroke) -> Unit,
    onStrokeUpdated: (SignatureStroke) -> Unit,
    onLandscapeToggle: () -> Unit
) {
    val darkTheme = isSystemInDarkTheme()
    val surfaceColor = if (darkTheme) Color(0xFF20252D) else Color(0xFFFFFEFC)
    val mutedColor = if (darkTheme) Color(0xFFB4BAC4) else Color(0xFF747C87)
    val borderColor = if (darkTheme) Color(0xFF3A424D) else Color(0xFFE7E1D8)
    val gold = Color(0xFFB99A68)
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = surfaceColor), shape = RoundedCornerShape(19.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("SIGNATURE CANVAS", color = gold, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.1.sp)
                    Text("Write naturally", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Use your finger or stylus.", style = MaterialTheme.typography.bodySmall, color = mutedColor)
                }
                TextButton(onClick = { onExpandedChange(!expanded) }) { Text(if (expanded) "↙ Collapse" else "↗ Expand") }
            }
            Surface(
                Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(13.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE7E1D8))
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("SIGN HERE", color = Color(0xFF89909A), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                        Spacer(Modifier.weight(1f))
                        Text(if (isErasing) "ERASER ACTIVE" else "DRAW MODE", color = if (isErasing) Color(0xFF9B7040) else Color(0xFF89909A), style = MaterialTheme.typography.labelSmall)
                    }
                    SignatureDrawingSurface(
                        strokes = strokes,
                        activeColor = activeColor,
                        strokeWidth = strokeWidth,
                        isErasing = isErasing,
                        onEraseAt = onEraseAt,
                        modifier = Modifier.fillMaxWidth().height(when {
                            landscapeMode -> if (expanded) 220.dp else 170.dp
                            expanded -> 520.dp
                            else -> 360.dp
                        }),
                        onStrokeAdded = onStrokeAdded,
                        onStrokeUpdated = onStrokeUpdated
                    )
                    Surface(Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(1.dp), color = Color(0xFFE7E1D8)) {}
                    Text(
                        "Your signature",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        color = Color(0xFF96918A),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onUndo,
                    enabled = undoEnabled,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(11.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text("↶  Undo", maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = onRedo,
                    enabled = redoEnabled,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(11.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text("↷  Redo", maxLines = 1, softWrap = false)
                }
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                FilterChip(
                    selected = isErasing,
                    onClick = { onEraseModeChange(!isErasing) },
                    label = { Text(if (isErasing) "Erasing" else "Erase", maxLines = 1, softWrap = false) },
                    shape = RoundedCornerShape(11.dp)
                )
            }
            OutlinedButton(
                onClick = onClear,
                enabled = strokes.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(40.dp),
                shape = RoundedCornerShape(11.dp)
            ) {
                Text("Clear", maxLines = 1, softWrap = false)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (isErasing) "Drag across a stroke to remove it." else "Your draft is encrypted while you work.",
                    style = MaterialTheme.typography.bodySmall,
                    color = mutedColor,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onLandscapeToggle) { Text(if (landscapeMode) "Portrait" else "Landscape") }
            }
        }
    }
}

@Composable
private fun SignatureDrawingSurface(
    strokes: List<SignatureStroke>,
    activeColor: Int,
    strokeWidth: Float,
    isErasing: Boolean,
    onEraseAt: (Offset) -> Unit,
    modifier: Modifier,
    onStrokeAdded: (SignatureStroke) -> Unit,
    onStrokeUpdated: (SignatureStroke) -> Unit
) {
    val latestStroke by androidx.compose.runtime.rememberUpdatedState(strokes.lastOrNull())
    val latestOnStrokeAdded by androidx.compose.runtime.rememberUpdatedState(onStrokeAdded)
    val latestOnStrokeUpdated by androidx.compose.runtime.rememberUpdatedState(onStrokeUpdated)
    val latestOnEraseAt by androidx.compose.runtime.rememberUpdatedState(onEraseAt)
    Canvas(
        modifier.clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFEFEFF))
            .border(1.dp, Color(0xFFD8DEE8), RoundedCornerShape(14.dp))
            .semantics { contentDescription = "Signature drawing area. Draw with your finger or stylus. Eraser mode removes strokes you touch." }
            .pointerInput(activeColor, strokeWidth, isErasing) {
                if (isErasing) {
                    detectDragGestures(
                        onDragStart = { point ->
                            latestOnEraseAt(Offset(
                                (point.x / size.width).coerceIn(0f, 1f),
                                (point.y / size.height).coerceIn(0f, 1f)
                            ))
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            latestOnEraseAt(Offset(
                                (change.position.x / size.width).coerceIn(0f, 1f),
                                (change.position.y / size.height).coerceIn(0f, 1f)
                            ))
                        }
                    )
                } else {
                    detectDragGestures(
                        onDragStart = { point ->
                            latestOnStrokeAdded(
                                SignatureStroke(
                                    points = listOf(Offset((point.x / size.width).coerceIn(0f, 1f), (point.y / size.height).coerceIn(0f, 1f))),
                                    color = activeColor,
                                    width = strokeWidth
                                )
                            )
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val current = latestStroke ?: return@detectDragGestures
                            if (current.points.size < SIGNATURE_MAX_POINTS_PER_STROKE) {
                                val point = Offset(
                                    (change.position.x / size.width).coerceIn(0f, 1f),
                                    (change.position.y / size.height).coerceIn(0f, 1f)
                                )
                                latestOnStrokeUpdated(current.copy(points = current.points + point))
                            }
                        }
                    )
                }
            }
    ) {
        val guideY = size.height * 0.76f
        drawLine(
            color = Color(0xFFE5DED2),
            start = Offset(24.dp.toPx(), guideY),
            end = Offset(size.width - 24.dp.toPx(), guideY),
            strokeWidth = 1.dp.toPx()
        )
        strokes.forEach { stroke ->
            if (stroke.points.isNotEmpty()) {
                val path = Path().apply {
                    moveTo(stroke.points.first().x * size.width, stroke.points.first().y * size.height)
                    if (stroke.points.size == 1) {
                        lineTo(stroke.points.first().x * size.width + 0.1f, stroke.points.first().y * size.height + 0.1f)
                    } else {
                        for (index in 1 until stroke.points.size) {
                            val previous = stroke.points[index - 1]
                            val current = stroke.points[index]
                            val midX = (previous.x + current.x) * size.width / 2f
                            val midY = (previous.y + current.y) * size.height / 2f
                            quadraticTo(previous.x * size.width, previous.y * size.height, midX, midY)
                        }
                        val last = stroke.points.last()
                        lineTo(last.x * size.width, last.y * size.height)
                    }
                }
                drawPath(
                    path,
                    Color(stroke.color),
                    style = Stroke(width = stroke.width.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
                )
            }
        }
    }
}

private fun strokeIsNearPoint(stroke: SignatureStroke, point: Offset, radius: Float): Boolean {
    if (stroke.points.isEmpty()) return false
    if (stroke.points.size == 1) {
        val only = stroke.points.first()
        return kotlin.math.hypot((only.x - point.x).toDouble(), (only.y - point.y).toDouble()) <= radius
    }
    for (index in 1 until stroke.points.size) {
        val start = stroke.points[index - 1]
        val end = stroke.points[index]
        val dx = end.x - start.x
        val dy = end.y - start.y
        val lengthSquared = dx * dx + dy * dy
        val projection = if (lengthSquared <= 0f) 0f else (
            ((point.x - start.x) * dx + (point.y - start.y) * dy) / lengthSquared
        ).coerceIn(0f, 1f)
        val nearestX = start.x + projection * dx
        val nearestY = start.y + projection * dy
        val distance = kotlin.math.hypot(
            (point.x - nearestX).toDouble(),
            (point.y - nearestY).toDouble()
        )
        if (distance <= radius) return true
    }
    return false
}

private fun decodeSignatureOverlay(bytes: ByteArray): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        require(bounds.outWidth in 1..4_096 && bounds.outHeight in 1..4_096)
        var sampleSize = 1
        while (
            (bounds.outWidth / sampleSize).toLong() *
                (bounds.outHeight / sampleSize).toLong() > 1_200_000L
        ) {
            sampleSize *= 2
        }
        BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        )
    } catch (_: Exception) {
        null
    }
}

private fun findHostActivity(context: Context): Activity? {
    var current: Context? = context
    while (current is android.content.ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

private fun readSignatureInput(context: Context, uri: Uri, maximumBytes: Int): ByteArray {
    val output = ByteArrayOutputStream()
    context.contentResolver.openInputStream(uri)?.use { input ->
        val buffer = ByteArray(8_192)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total = Math.addExact(total, count)
            require(total <= maximumBytes) { "The selected file exceeds FORMA's supported size limit." }
            output.write(buffer, 0, count)
        }
    } ?: error("FORMA could not read the selected file.")
    return output.toByteArray()
}

private fun signatureDisplayName(context: Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index)?.map { if (it.isISOControl()) ' ' else it }?.joinToString("")?.trim()?.take(160) else null
            } else null
        } ?: "PDF document"
    } catch (_: Exception) {
        "PDF document"
    }
}

private fun validatePdf(bytes: ByteArray) {
    require(bytes.size in 8..SIGNATURE_MAX_PDF_BYTES) { "Choose a non-empty PDF no larger than 25 MB." }
    require(bytes.copyOfRange(0, minOf(bytes.size, 5)).toString(Charsets.US_ASCII) == "%PDF-") {
        "The selected file does not appear to be a valid PDF."
    }
}

internal fun inspectPdfForSigning(context: Context, bytes: ByteArray, password: String): PdfSigningInspection {
    require(bytes.size in 8..(SIGNATURE_MAX_PDF_BYTES * 2)) { "The PDF exceeds FORMA's supported size limit." }
    PDFBoxResourceLoader.init(context)
    PDDocument.load(ByteArrayInputStream(bytes), password).use { document ->
        require(document.numberOfPages in 1..SIGNATURE_MAX_PAGE_COUNT) { "This PDF has an unsupported page count." }
        return PdfSigningInspection(
            pageCount = document.numberOfPages,
            encrypted = document.isEncrypted,
            canModify = document.currentAccessPermission.canModify()
        )
    }
}

internal fun renderSignaturePage(
    context: Context,
    sourceUri: Uri?,
    bytes: ByteArray,
    password: String,
    pageIndex: Int
): SignaturePagePreview {
    PDFBoxResourceLoader.init(context)
    return PDDocument.load(ByteArrayInputStream(bytes), password).use { document ->
        require(pageIndex in 0 until document.numberOfPages) { "The selected PDF page is unavailable." }
        val page = document.getPage(pageIndex)
        val rotation = page.rotation

        if (!document.isEncrypted) {
            // Retain Android's native renderer for ordinary PDFs to avoid changing
            // existing image/font rendering behaviour for unprotected documents.
            val unencryptedUri = sourceUri
                ?: error("The selected PDF location is unavailable for native preview.")
            val descriptor = context.contentResolver.openFileDescriptor(unencryptedUri, "r")
                ?: error("The selected PDF provider cannot open this document for preview.")
            descriptor.use { fileDescriptor ->
                PdfRenderer(fileDescriptor).use { renderer ->
                    require(pageIndex in 0 until renderer.pageCount) {
                        "The selected PDF page is unavailable."
                    }
                    renderer.openPage(pageIndex).use { nativePage ->
                        require(
                            nativePage.width in 1..SIGNATURE_MAX_PAGE_DIMENSION &&
                                nativePage.height in 1..SIGNATURE_MAX_PAGE_DIMENSION
                        ) { "This page has dimensions FORMA cannot safely preview." }
                        val targetWidth = minOf(900, nativePage.width)
                        val targetHeight = (
                            targetWidth.toDouble() * nativePage.height.toDouble() /
                                nativePage.width.toDouble()
                            ).toInt().coerceAtLeast(1)
                        require(targetWidth.toLong() * targetHeight.toLong() <= 1_500_000L) {
                            "This page exceeds FORMA's preview memory limit."
                        }
                        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                        try {
                            bitmap.eraseColor(AndroidColor.WHITE)
                            nativePage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            SignaturePagePreview(bitmap, renderer.pageCount, rotation)
                        } catch (failure: Exception) {
                            bitmap.recycle()
                            throw failure
                        } catch (failure: OutOfMemoryError) {
                            bitmap.recycle()
                            throw IllegalStateException("There is not enough memory to preview this PDF page.", failure)
                        }
                    }
                }
            }
        } else {
            // Android PdfRenderer cannot unlock encrypted PDFs. Render the already
            // decrypted in-memory document with PDFBox instead.
            val box = page.cropBox
            require(
                box.width > 0f && box.height > 0f &&
                    box.width <= SIGNATURE_MAX_PAGE_DIMENSION &&
                    box.height <= SIGNATURE_MAX_PAGE_DIMENSION
            ) { "This page has dimensions FORMA cannot safely preview." }

            val rotated = rotation % 180 != 0
            val renderWidth = if (rotated) box.height else box.width
            val renderHeight = if (rotated) box.width else box.height
            val scaleForWidth = 900.0 / renderWidth.toDouble()
            val scaleForPixels = kotlin.math.sqrt(
                1_500_000.0 / (renderWidth.toDouble() * renderHeight.toDouble())
            )
            val scale = minOf(scaleForWidth, scaleForPixels).coerceAtMost(4.0)
            require(scale.isFinite() && scale > 0.0) { "This PDF page cannot be safely previewed." }

            val bitmap = try {
                PDFRenderer(document).renderImage(pageIndex, scale.toFloat(), ImageType.RGB)
            } catch (failure: OutOfMemoryError) {
                throw IllegalStateException("There is not enough memory to preview this PDF page.", failure)
            }
            try {
                val pixelCount = bitmap.width.toLong() * bitmap.height.toLong()
                require(
                    bitmap.width in 1..SIGNATURE_MAX_PAGE_DIMENSION &&
                        bitmap.height in 1..SIGNATURE_MAX_PAGE_DIMENSION &&
                        pixelCount in 1..1_500_000L
                ) { "This page exceeds FORMA's preview memory limit." }
                SignaturePagePreview(bitmap, document.numberOfPages, rotation)
            } catch (failure: Exception) {
                bitmap.recycle()
                throw failure
            }
        }
    }
}

private fun renderSignatureStrokes(
    strokes: List<SignatureStroke>,
    width: Int = 1_600,
    height: Int = 560
): ByteArray {
    require(width in 1..4_096 && height in 1..4_096 && width.toLong() * height.toLong() <= 8_000_000L) {
        "The signature image dimensions exceed FORMA's safe rendering limit."
    }
    val scale = width / 1_600f
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    try {
        val canvas = AndroidCanvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        strokes.forEach { stroke ->
            require(stroke.points.size <= SIGNATURE_MAX_POINTS_PER_STROKE) { "The signature contains too many drawing points." }
            paint.color = stroke.color
            paint.strokeWidth = (stroke.width * 2.2f * scale).coerceIn(3f * scale, 18f * scale)
            val path = AndroidPath()
            val first = stroke.points.firstOrNull() ?: return@forEach
            path.moveTo(first.x * width, first.y * height)
            if (stroke.points.size == 1) {
                path.lineTo(first.x * width + 0.2f, first.y * height + 0.2f)
            } else {
                for (index in 1 until stroke.points.size) {
                    val previous = stroke.points[index - 1]
                    val current = stroke.points[index]
                    val midpointX = (previous.x + current.x) * width / 2f
                    val midpointY = (previous.y + current.y) * height / 2f
                    path.quadTo(previous.x * width, previous.y * height, midpointX, midpointY)
                }
                val last = stroke.points.last()
                path.lineTo(last.x * width, last.y * height)
            }
            canvas.drawPath(path, paint)
        }
        val cropped = cropTransparentBitmap(bitmap)
        return try {
            ByteArrayOutputStream().use { output ->
                check(cropped.compress(Bitmap.CompressFormat.PNG, 100, output)) { "FORMA could not prepare the signature image." }
                output.toByteArray()
            }
        } finally {
            if (cropped !== bitmap && !cropped.isRecycled) cropped.recycle()
        }
    } finally {
        bitmap.recycle()
    }
}

internal fun normalizeSignatureFontFamily(value: String): String = when (value) {
    "cursive", "handwritten", "casual", "serif", "simple", "mono", "classic",
    "dancing_script", "homemade_apple", "great_vibes", "alex_brush" -> value
    else -> "cursive"
}

internal fun signatureTypeface(fontFamily: String, context: Context): android.graphics.Typeface {
    return when (normalizeSignatureFontFamily(fontFamily)) {
        "dancing_script" -> context.resources.getFont(R.font.dancing_script)
        "homemade_apple" -> context.resources.getFont(R.font.homemade_apple)
        "great_vibes" -> context.resources.getFont(R.font.great_vibes)
        "alex_brush" -> context.resources.getFont(R.font.alex_brush)
        // Use a bundled face: Android OEMs may alias generic "cursive" to Dancing Script.
        "cursive" -> context.resources.getFont(R.font.satisfy)
        "handwritten", "casual" -> android.graphics.Typeface.create("casual", android.graphics.Typeface.NORMAL)
        "serif" -> android.graphics.Typeface.SERIF
        "simple" -> android.graphics.Typeface.SANS_SERIF
        "mono" -> android.graphics.Typeface.MONOSPACE
        "classic" -> android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD_ITALIC)
        else -> android.graphics.Typeface.create("cursive", android.graphics.Typeface.NORMAL)
    }
}

private fun renderTypedSignature(value: String, fontFamily: String, context: Context): ByteArray {
    require(value.length <= 80 && value.isNotBlank()) { "Enter a valid signature." }
    val bitmap = Bitmap.createBitmap(1_600, 560, Bitmap.Config.ARGB_8888)
    try {
        val canvas = AndroidCanvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = 118f
            typeface = signatureTypeface(fontFamily, context)
        }
        val measured = paint.measureText(value)
        require(measured <= bitmap.width - 100) { "This signature is too long. Use fewer characters." }
        canvas.drawText(value, 50f, 340f, paint)
        val cropped = cropTransparentBitmap(bitmap)
        return try {
            ByteArrayOutputStream().use { output ->
                check(cropped.compress(Bitmap.CompressFormat.PNG, 100, output)) { "FORMA could not prepare the typed signature." }
                output.toByteArray()
            }
        } finally {
            if (cropped !== bitmap && !cropped.isRecycled) cropped.recycle()
        }
    } finally {
        bitmap.recycle()
    }
}

private fun cropTransparentBitmap(source: Bitmap): Bitmap {
    val width = source.width
    val height = source.height
    // Scan one row at a time to avoid allocating a second full-size pixel buffer.
    val rowPixels = IntArray(width)
    var minX = width
    var minY = height
    var maxX = -1
    var maxY = -1
    for (y in 0 until height) {
        source.getPixels(rowPixels, 0, width, 0, y, width, 1)
        for (x in 0 until width) {
            if (rowPixels[x] ushr 24 != 0) {
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y
            }
        }
    }
    require(maxX >= minX && maxY >= minY) { "The signature canvas is empty." }

    val contentWidth = maxX - minX + 1
    val contentHeight = maxY - minY + 1
    val horizontalPadding = maxOf(18, (contentWidth * 0.06f).toInt())
    val verticalPadding = maxOf(18, (contentHeight * 0.12f).toInt())
    var left = (minX - horizontalPadding).coerceAtLeast(0)
    var top = (minY - verticalPadding).coerceAtLeast(0)
    var right = (maxX + horizontalPadding + 1).coerceAtMost(width)
    var bottom = (maxY + verticalPadding + 1).coerceAtMost(height)

    val cropWidth = right - left
    val cropHeight = bottom - top
    val minimumWidth = (cropHeight * 1.2f).toInt()
    if (cropWidth < minimumWidth) {
        val extra = minimumWidth - cropWidth
        left = (left - extra / 2).coerceAtLeast(0)
        right = (left + minimumWidth).coerceAtMost(width)
        if (right - left < minimumWidth) left = (right - minimumWidth).coerceAtLeast(0)
    }
    return Bitmap.createBitmap(source, left, top, right - left, bottom - top)
}

internal fun applyVisibleSignature(
    context: Context,
    pdfBytes: ByteArray,
    signaturePng: ByteArray,
    password: String,
    pageIndex: Int,
    xFraction: Float,
    yFraction: Float,
    widthFraction: Float
): ByteArray {
    require(xFraction.isFinite() && yFraction.isFinite() && widthFraction.isFinite()) { "Invalid signature placement." }
    require(xFraction in 0f..1f && yFraction in 0f..1f && widthFraction in 0.12f..0.62f) {
        "The signature placement is outside the supported range."
    }
    require(pdfBytes.size in 8..SIGNATURE_MAX_PDF_BYTES) { "The source PDF exceeds FORMA's supported size limit." }
    require(signaturePng.size in 8..SIGNATURE_MAX_IMAGE_BYTES) { "The signature image exceeds FORMA's supported size limit." }

    PDFBoxResourceLoader.init(context)
    PDDocument.load(ByteArrayInputStream(pdfBytes), password).use { document ->
        require(document.currentAccessPermission.canModify()) {
            "This PDF's security settings do not permit modifications. Enter the PDF owner password to sign it."
        }
        require(document.numberOfPages in 1..SIGNATURE_MAX_PAGE_COUNT && pageIndex in 0 until document.numberOfPages) {
            "The selected PDF page is unavailable."
        }
        val page = document.getPage(pageIndex)
        require(page.rotation == 0) {
            "This page is rotated. Signature placement on rotated PDF pages is not supported yet."
        }
        val box = page.cropBox
        require(box.width > 0f && box.height > 0f && box.width <= SIGNATURE_MAX_PAGE_DIMENSION && box.height <= SIGNATURE_MAX_PAGE_DIMENSION) {
            "This PDF page has unsupported dimensions."
        }
        val image = PDImageXObject.createFromByteArray(document, signaturePng, "FORMA visible signature")
        val drawWidth = box.width * widthFraction
        val drawHeight = drawWidth * image.height.toFloat() / image.width.toFloat()
        require(drawHeight <= box.height) { "The signature is too tall for this page. Reduce its size." }
        val x = box.lowerLeftX + box.width * xFraction
        val top = box.upperRightY - box.height * yFraction
        val y = top - drawHeight
        require(x >= box.lowerLeftX && y >= box.lowerLeftY && x + drawWidth <= box.upperRightX && y + drawHeight <= box.upperRightY) {
            "The signature must fit completely inside the visible page."
        }
        PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true).use { stream ->
            stream.drawImage(image, x, y, drawWidth, drawHeight)
        }
        return ByteArrayOutputStream().use { output ->
            // Incremental save retains the source PDF's encryption dictionary and existing revisions.
            // A normal save here would silently remove the original password protection.
            document.saveIncremental(output)
            require(output.size() <= SIGNATURE_MAX_PDF_BYTES * 2) { "The signed PDF exceeds FORMA's output size limit." }
            output.toByteArray()
        }
    }
}

private fun sha256(bytes: ByteArray): ByteArray =
    MessageDigest.getInstance("SHA-256").digest(bytes)