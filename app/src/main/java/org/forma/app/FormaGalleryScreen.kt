package org.forma.app

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.CancellationSignal
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext

internal data class FormaMediaItem(
    val uri: Uri,
    val displayName: String,
    val mimeType: String,
    val dateAddedSeconds: Long
)

internal enum class FormaMediaAccess { FULL, LIMITED, NONE }

internal fun formaMediaAccess(context: Context): FormaMediaAccess {
    val images = if (Build.VERSION.SDK_INT >= 33) {
        androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_MEDIA_IMAGES) == android.content.pm.PackageManager.PERMISSION_GRANTED
    } else {
        androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }
    val videos = if (Build.VERSION.SDK_INT >= 33) {
        androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_MEDIA_VIDEO) == android.content.pm.PackageManager.PERMISSION_GRANTED
    } else images
    if (images && videos) return FormaMediaAccess.FULL
    if (Build.VERSION.SDK_INT >= 33 && (images || videos)) return FormaMediaAccess.LIMITED
    if (Build.VERSION.SDK_INT >= 34 &&
        androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == android.content.pm.PackageManager.PERMISSION_GRANTED
    ) return FormaMediaAccess.LIMITED
    return FormaMediaAccess.NONE
}

internal fun formaCanReadMediaUri(context: Context, uri: Uri): Boolean {
    if (uri.authority != "media") return false
    if (Build.VERSION.SDK_INT < 33) {
        return androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }
    val permission = when {
        uri.path?.contains("/images/media/") == true ->
            android.Manifest.permission.READ_MEDIA_IMAGES
        uri.path?.contains("/video/media/") == true ->
            android.Manifest.permission.READ_MEDIA_VIDEO
        else -> return false
    }
    if (androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            permission
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    ) return true
    return Build.VERSION.SDK_INT >= 34 &&
        androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
}

internal fun formaHasVideoAccess(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < 33) {
        return androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }
    val videoGranted = androidx.core.content.ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.READ_MEDIA_VIDEO
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    return videoGranted
}

internal fun formaVideoPermissionNames(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        android.Manifest.permission.READ_MEDIA_VIDEO,
        android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
    )
    Build.VERSION.SDK_INT >= 33 -> arrayOf(android.Manifest.permission.READ_MEDIA_VIDEO)
    else -> arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)
}

internal fun formaMediaPermissionNames(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        android.Manifest.permission.READ_MEDIA_IMAGES,
        android.Manifest.permission.READ_MEDIA_VIDEO,
        android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
    )
    Build.VERSION.SDK_INT >= 33 -> arrayOf(
        android.Manifest.permission.READ_MEDIA_IMAGES,
        android.Manifest.permission.READ_MEDIA_VIDEO
    )
    else -> arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)
}

private suspend fun queryFormaMedia(context: Context): List<FormaMediaItem> = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val results = ArrayList<FormaMediaItem>()
    val collections = listOf(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI to MediaStore.Images.Media._ID,
        MediaStore.Video.Media.EXTERNAL_CONTENT_URI to MediaStore.Video.Media._ID
    )
    for ((collection, idColumn) in collections) {
        val cancellationSignal = CancellationSignal()
        val cancellationHandle = registerFormaProviderCancellation(
            currentCoroutineContext().job
        ) {
            cancellationSignal.cancel()
        }
        try {
            runInterruptible {
                resolver.query(
                    collection,
                    arrayOf(
                        idColumn,
                        MediaStore.MediaColumns.DISPLAY_NAME,
                        MediaStore.MediaColumns.MIME_TYPE,
                        MediaStore.MediaColumns.DATE_ADDED
                    ),
                    null,
                    null,
                    MediaStore.MediaColumns.DATE_ADDED + " DESC",
                    cancellationSignal
                )?.use { cursor ->
                    val idIndex = cursor.getColumnIndexOrThrow(idColumn)
                    val nameIndex = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                    val mimeIndex = cursor.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
                    val dateIndex = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED)
                    while (cursor.moveToNext() && results.size < 2000) {
                        cancellationSignal.throwIfCanceled()
                        val id = cursor.getLong(idIndex)
                        val name = if (nameIndex >= 0) cursor.getString(nameIndex)?.take(255) else null
                        val mime = if (mimeIndex >= 0) cursor.getString(mimeIndex).orEmpty() else ""
                        val date = if (dateIndex >= 0) cursor.getLong(dateIndex) else 0L
                        if (
                            id > 0L &&
                            mime.startsWith(
                                if (collection == MediaStore.Images.Media.EXTERNAL_CONTENT_URI) "image/" else "video/"
                            )
                        ) {
                            results.add(
                                FormaMediaItem(
                                    ContentUris.withAppendedId(collection, id),
                                    name ?: "Media file",
                                    mime,
                                    date
                                )
                            )
                        }
                    }
                }
            }
        } catch (failure: SecurityException) {
            currentCoroutineContext().ensureActive()
            // The user may grant access to images but not videos, or vice versa.
            // Keep the collection that remains authorized and let the UI show an empty result if needed.
        } finally {
            cancellationHandle.dispose()
        }
    }
    results.sortedByDescending { it.dateAddedSeconds }
}

@Composable
private fun FormaMediaThumbnail(item: FormaMediaItem, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val thumbnail by produceState<Bitmap?>(initialValue = null, item.uri) {
        val cancellationSignal = CancellationSignal()
        val cancellationHandle = registerFormaProviderCancellation(currentCoroutineContext().job) {
            cancellationSignal.cancel()
        }
        try {
            value = runInterruptible(Dispatchers.IO) {
                if (Build.VERSION.SDK_INT >= 29) {
                    context.contentResolver.loadThumbnail(
                        item.uri,
                        Size(240, 240),
                        cancellationSignal
                    )
                } else if (item.mimeType.startsWith("image/")) {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver
                        .openAssetFileDescriptor(item.uri, "r", cancellationSignal)
                        ?.createInputStream()
                        ?.use { input ->
                            BitmapFactory.decodeStream(input, null, bounds)
                        }
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                        null
                    } else {
                        var sample = 1
                        while (bounds.outWidth / sample > 240 || bounds.outHeight / sample > 240) sample *= 2
                        cancellationSignal.throwIfCanceled()
                        context.contentResolver
                            .openAssetFileDescriptor(item.uri, "r", cancellationSignal)
                            ?.createInputStream()
                            ?.use { input ->
                                BitmapFactory.decodeStream(
                                    input,
                                    null,
                                    BitmapFactory.Options().apply { inSampleSize = sample }
                                )
                            }
                    }
                } else {
                    null
                }
            }
        } catch (failure: Exception) {
            currentCoroutineContext().ensureActive()
            rethrowIfFormaCancellation(failure)
            value = null
        } finally {
            cancellationHandle.dispose()
        }
    }
    if (thumbnail != null) {
        Image(
            bitmap = thumbnail!!.asImageBitmap(),
            contentDescription = if (item.mimeType.startsWith("video/")) "Video thumbnail" else "Photo thumbnail",
            modifier = modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text(if (item.mimeType.startsWith("video/")) "VIDEO" else "PHOTO", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
internal fun FormaGalleryScreen(
    access: FormaMediaAccess,
    hasVideoAccess: Boolean,
    permissionRefresh: Int,
    onRequestAccess: () -> Unit,
    onRequestVideoAccess: () -> Unit,
    onOpen: (FormaMediaItem) -> Unit,
    onImport: (List<FormaMediaItem>) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()
    var media by remember { mutableStateOf<List<FormaMediaItem>>(emptyList()) }
    var selectedUris by remember { mutableStateOf<Set<String>>(emptySet()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var mediaFilter by rememberSaveable { mutableStateOf("All") }
    val visibleMedia = when (mediaFilter) {
        "Photos" -> media.filter { it.mimeType.startsWith("image/") }
        "Videos" -> media.filter { it.mimeType.startsWith("video/") }
        else -> media
    }

    // Opening Gallery is an explicit user action, so request media access at this point.
    LaunchedEffect(Unit) {
        if (access == FormaMediaAccess.NONE) onRequestAccess()
    }

    LaunchedEffect(access, hasVideoAccess, permissionRefresh) {
        media = emptyList()
        selectedUris = emptySet()
        error = null
        if (access != FormaMediaAccess.NONE) {
            loading = true
            try {
                media = queryFormaMedia(context)
            } catch (_: SecurityException) {
                error = "Gallery access changed. Grant access again to continue."
            } catch (failure: Exception) {
                currentCoroutineContext().ensureActive()
                rethrowIfFormaCancellation(failure)
                error = "FORMA could not read your gallery. Check permission and try again."
            } finally {
                loading = false
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .padding(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Gallery", style = MaterialTheme.typography.headlineLarge)
                Text("${visibleMedia.size} items", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onClose) { Text("Close") }
        }
        when (access) {
            FormaMediaAccess.NONE -> {
                Text("Allow FORMA to view photos and videos on this device. Android may offer full or selected-media access.")
                Button(onClick = onRequestAccess) { Text("Allow gallery access") }
            }
            FormaMediaAccess.LIMITED -> {
                Text("Selected photos and videos are available. You can change access in Android app settings.")
                TextButton(onClick = onRequestAccess) { Text("Review access") }
            }
            FormaMediaAccess.FULL -> Text("Photos and videos on this device", style = MaterialTheme.typography.bodySmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Photos", "Videos").forEach { filter ->
                FilterChip(
                    selected = mediaFilter == filter,
                    onClick = { mediaFilter = filter },
                    label = { Text(filter) }
                )
            }
        }
        if (loading) Text("Loading gallery…", style = MaterialTheme.typography.bodySmall)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (mediaFilter == "Videos" && !hasVideoAccess && visibleMedia.isEmpty()) {
            Text(
                "Video access has not been granted. Photo access alone does not always include videos.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onRequestVideoAccess, enabled = !loading) {
                Text("Allow video access")
            }
        } else if (!loading && error == null && visibleMedia.isEmpty()) {
            Text(
                if (mediaFilter == "Videos") "No videos are available in the video access scope you granted."
                else "No ${mediaFilter.lowercase()} are available in the current permission scope.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 112.dp),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibleMedia, key = { it.uri.toString() }) { item ->
                val selected = item.uri.toString() in selectedUris
                val selectionColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                    animationSpec = tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0),
                    label = "gallery-selection-feedback"
                )
                Card(
                    modifier = Modifier.fillMaxWidth()
                        .semantics { this.selected = selected }
                        .clickable {
                            selectedUris = if (selected) selectedUris - item.uri.toString() else selectedUris + item.uri.toString()
                        },
                    colors = CardDefaults.cardColors(containerColor = selectionColor)
                ) {
                    Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FormaMediaThumbnail(item)
                        Text(item.displayName, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Text(
                                if (selected) "Selected" else if (item.mimeType.startsWith("video/")) "Video" else "Photo",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(onClick = { onOpen(item) }) { Text("Open") }
                        }
                    }
                }
            }
        }
        }
        Button(
            onClick = { onImport(media.filter { it.uri.toString() in selectedUris }) },
            enabled = selectedUris.isNotEmpty(),
            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .height(64.dp),
            shape = RoundedCornerShape(28.dp)
        ) { Text("Add selected (${selectedUris.size}) to Files") }
    }
}
