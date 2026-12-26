package org.forma.app

import android.os.Environment
import android.os.StatFs
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private enum class FormaFileFilter(val label: String) {
    ALL("All"), PDF("PDF"), IMAGES("Images"), TEXT("Text"), CSV("CSV"), OTHER("Other")
}

@Composable
internal fun FormaFilesScreen(
    modifier: Modifier = Modifier,
    recentDocuments: List<RecentDocument>,
    starredDocuments: Set<String>,
    onToggleStar: (RecentDocument) -> Unit,
    searchQuery: String,
    recentFilesGrid: Boolean,
    recentFilesExpanded: Boolean,
    onRecentFilesGridChange: (Boolean) -> Unit,
    onRecentFilesExpandedChange: (Boolean) -> Unit,
    onImportDocuments: () -> Unit,
    hasAllFilesAccess: Boolean,
    onOpenStorageFile: (File) -> Unit,
    onOpenGallery: () -> Unit,
    onCreateNote: () -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onRemoveRecent: (RecentDocument) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf(FormaFileFilter.ALL.name) }
    var sortByName by rememberSaveable { mutableStateOf(false) }
    val storageRoot = remember { Environment.getExternalStorageDirectory().canonicalFile }
    var currentStorageDirectory by remember(hasAllFilesAccess) { mutableStateOf(storageRoot) }
    var storageEntries by remember { mutableStateOf<List<File>>(emptyList()) }
    var storageError by remember { mutableStateOf<String?>(null) }
    var storageLoading by remember { mutableStateOf(false) }
    var storageTruncated by remember { mutableStateOf(false) }
    var storageExpanded by rememberSaveable { mutableStateOf(true) }
    var storageCategory by rememberSaveable { mutableStateOf("All") }
    var storageSort by rememberSaveable { mutableStateOf("Name") }
    val storageStats = remember(hasAllFilesAccess) {
        if (hasAllFilesAccess) runCatching {
            val stats = StatFs(storageRoot.path)
            stats.totalBytes to stats.availableBytes
        }.getOrNull() else null
    }
    val visibleStorageEntries = storageEntries
        .filter { entry -> entry.isDirectory || matchesStorageCategory(entry, storageCategory) }
        .filter { entry -> searchQuery.isBlank() || entry.name.contains(searchQuery.trim(), ignoreCase = true) }
        .let { entries ->
            when (storageSort) {
                "Size" -> entries.sortedWith(compareBy<File>({ !it.isDirectory }, { it.length() }))
                "Modified" -> entries.sortedWith(compareBy<File>({ !it.isDirectory }, { -it.lastModified() }))
                else -> entries.sortedWith(compareBy<File>({ !it.isDirectory }, { it.name.lowercase() }))
            }
        }

    LaunchedEffect(hasAllFilesAccess, currentStorageDirectory) {
        if (!hasAllFilesAccess) {
            storageEntries = emptyList()
            storageError = null
            return@LaunchedEffect
        }
        storageLoading = true
        storageError = null
        try {
            val result = withContext(Dispatchers.IO) {
                val root = storageRoot.canonicalFile
                val directory = currentStorageDirectory.canonicalFile
                val rootPrefix = root.path.trimEnd(File.separatorChar) + File.separator
                require(directory.path == root.path || directory.path.startsWith(rootPrefix)) {
                    "This folder is outside shared storage."
                }
                require(directory.isDirectory && directory.canRead()) {
                    "This folder cannot be read. Choose another folder."
                }
                val safeChildren = ArrayList<File>(251)
                val androidDirectory = root.resolve("Android").canonicalFile
                java.nio.file.Files.newDirectoryStream(directory.toPath()).use { stream ->
                    for (childPath in stream) {
                        if (safeChildren.size >= 251) break
                        val child = childPath.toFile()
                        try {
                            val canonical = child.canonicalFile
                            val contained = canonical.path == root.path || canonical.path.startsWith(rootPrefix)
                            val directChild = canonical.parentFile == directory
                            val protectedAndroidFolder = directory == androidDirectory &&
                                child.name.lowercase() in setOf("data", "obb")
                            if (contained && directChild && !protectedAndroidFolder && !child.name.startsWith(".")) {
                                safeChildren.add(canonical)
                            }
                        } catch (_: java.io.IOException) {
                            // Skip entries whose canonical path cannot be verified.
                        } catch (_: SecurityException) {
                            // Skip entries Android does not allow FORMA to inspect.
                        }
                    }
                }
                safeChildren.sortWith(compareBy<File>({ !it.isDirectory }, { it.name.lowercase() }))
                safeChildren.take(250) to (safeChildren.size > 250)
            }
            storageEntries = result.first
            storageTruncated = result.second
        } catch (failure: Exception) {
            storageEntries = emptyList()
            storageError = failure.message ?: "FORMA could not read this folder."
        } finally {
            storageLoading = false
        }
    }

    val filter = FormaFileFilter.entries.firstOrNull { it.name == selectedFilter } ?: FormaFileFilter.ALL
    val filteredDocuments = recentDocuments
        .asSequence()
        .filter { it.displayName.contains(searchQuery.trim(), ignoreCase = true) }
        .filter { matchesFormaFileFilter(it, filter) }
        .let { if (sortByName) it.sortedBy { document -> document.displayName.lowercase() } else it }
        .toList()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 136.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("YOUR WORKSPACE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Text("Files", style = MaterialTheme.typography.headlineLarge)
                Text("A focused library for documents you choose to open in FORMA.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(Modifier.size(46.dp), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Box(contentAlignment = Alignment.Center) {
                                FormaSvgIcon("folder_open", null, Modifier.size(25.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Your document library", style = MaterialTheme.typography.titleMedium)
                            Text("${recentDocuments.size} saved file entries", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onImportDocuments, modifier = Modifier.weight(1f)) {
                            FormaSvgIcon("upload_file", null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(7.dp))
                            Text("Import files")
                        }
                        TextButton(onClick = onCreateNote, modifier = Modifier.weight(1f)) {
                            FormaSvgIcon("add", null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(5.dp))
                            Text("New document")
                        }
                    }
                    TextButton(onClick = onOpenGallery, modifier = Modifier.fillMaxWidth()) {
                        FormaSvgIcon("description", null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(7.dp))
                        Text("Browse Gallery · Photos & videos")
                    }
                }
            }
        }
        if (hasAllFilesAccess) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { storageExpanded = !storageExpanded }
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text("Device Storage", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    currentStorageDirectory.relativeToOrSelf(storageRoot).path
                                        .takeIf { it != "." } ?: "Shared storage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                        if (storageExpanded) {
                            storageStats?.let { (totalBytes, availableBytes) ->
                                val usedBytes = (totalBytes - availableBytes).coerceAtLeast(0L)
                                val usedFraction = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Internal storage", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${formatStorageFileSize(usedBytes)} used of ${formatStorageFileSize(totalBytes)}", style = MaterialTheme.typography.titleMedium)
                                    Box(
                                        Modifier.fillMaxWidth().height(8.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    ) {
                                        Box(
                                            Modifier.fillMaxWidth(usedFraction).height(8.dp)
                                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                        )
                                    }
                                    Text("${formatStorageFileSize(availableBytes)} available", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text("Browse by type", style = MaterialTheme.typography.titleSmall)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("All", "Images", "Videos", "Audio", "Documents", "Archives", "Other").forEach { category ->
                                    FilterChip(
                                        selected = storageCategory == category,
                                        onClick = { storageCategory = category },
                                        label = { Text(category) }
                                    )
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Name", "Size", "Modified").forEach { sort ->
                                    TextButton(onClick = { storageSort = sort }) {
                                        Text(if (storageSort == sort) "$sort ✓" else sort)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        val parent = currentStorageDirectory.parentFile?.canonicalFile
                                        if (parent != null && (parent == storageRoot || parent.toPath().startsWith(storageRoot.toPath()))) {
                                            currentStorageDirectory = parent
                                        }
                                    },
                                    enabled = currentStorageDirectory != storageRoot
                                ) {
                                    FormaSvgIcon("arrow_upward", "Go back to parent folder", Modifier.size(22.dp).rotate(270f), tint = if (currentStorageDirectory == storageRoot) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary)
                                }
                            }
                            when {
                                storageLoading -> Text("Reading this folder…", style = MaterialTheme.typography.bodySmall)
                                storageError != null -> Text(storageError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                visibleStorageEntries.isEmpty() -> Text(if (storageEntries.isEmpty()) "This folder is empty or contains no accessible items." else "No items match this category or search.", style = MaterialTheme.typography.bodySmall)
                            }
                            visibleStorageEntries.forEach { entry ->
                                Row(
                                    Modifier.fillMaxWidth().clickable {
                                        if (entry.isDirectory) currentStorageDirectory = entry
                                        else onOpenStorageFile(entry)
                                    }.padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FormaSvgIcon(
                                        if (entry.isDirectory) "folder_open" else "description",
                                        null,
                                        Modifier.size(22.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(entry.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            if (entry.isDirectory) "Folder" else formatStorageFileSize(entry.length()),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (entry.isDirectory) Text("›", style = MaterialTheme.typography.titleLarge)
                                }
                            }
                            if (storageTruncated) {
                                Text("Showing the first 250 items. Open a subfolder to narrow the list.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                "FORMA lists one folder at a time. It does not recursively scan or index your device. Android-protected app folders are not shown.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Browse by type", style = MaterialTheme.typography.titleMedium)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormaFileFilter.entries.forEach { option ->
                        val selected = option == filter
                        Surface(
                            modifier = Modifier.clickable { selectedFilter = option.name },
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Text(
                                option.label,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Library", style = MaterialTheme.typography.titleLarge)
                    Text("${filteredDocuments.size} matching files", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = { sortByName = !sortByName }) {
                    Text(if (sortByName) "Name ↑" else "Recent ↓")
                }
                TextButton(onClick = { onRecentFilesGridChange(!recentFilesGrid) }) {
                    Text(if (recentFilesGrid) "List" else "Grid")
                }
                if (recentFilesExpanded) {
                    TextButton(onClick = { onRecentFilesExpandedChange(false) }) {
                        Text("Hide")
                    }
                }
            }
        }
        if (filteredDocuments.isEmpty()) {
            item {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        FormaSvgIcon("folder_open", null, Modifier.size(34.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(if (recentDocuments.isEmpty()) "Your library is empty" else "No matching files", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (recentDocuments.isEmpty()) "Import a document from your device or create a new text document. FORMA only sees files you select." else "Try another file type or search term.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (recentDocuments.isEmpty()) Button(onClick = onImportDocuments) { Text("Import your first file") }
                    }
                }
            }
        } else if (recentFilesExpanded) {
            if (recentFilesGrid) {
                items(filteredDocuments.chunked(2), key = { row -> row.first().uri }) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { document ->
                            FormaFilesDocumentCard(
                                document, Modifier.weight(1f), document.uri in starredDocuments,
                                { onOpenRecent(document) }, { onToggleStar(document) }, { onRemoveRecent(document) }
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                items(filteredDocuments, key = { it.uri }) { document ->
                    FormaFilesDocumentCard(
                        document, isStarred = document.uri in starredDocuments,
                        onOpen = { onOpenRecent(document) },
                        onToggleStar = { onToggleStar(document) },
                        onRemove = { onRemoveRecent(document) }
                    )
                }
            }
        } else {
            item { TextButton(onClick = { onRecentFilesExpandedChange(true) }) { Text("Show ${filteredDocuments.size} files") } }
        }
        item {
            Text(
                "Use the document picker for selected-file access, or browse shared storage above when All files access is enabled. Gallery separately displays photos and videos after you grant media access.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FormaFilesDocumentCard(
    document: RecentDocument,
    modifier: Modifier = Modifier,
    isStarred: Boolean,
    onOpen: () -> Unit,
    onToggleStar: () -> Unit,
    onRemove: () -> Unit
) {
    val extension = document.displayName.substringAfterLast('.', "").uppercase().take(8)
    val typeLabel = when (extension) {
        "PDF" -> "PDF DOCUMENT"
        "PNG", "JPG", "JPEG", "WEBP", "HEIC", "GIF", "BMP" -> "IMAGE"
        "TXT", "MD", "RTF" -> "TEXT DOCUMENT"
        "CSV", "XLS", "XLSX" -> "SPREADSHEET"
        else -> if (extension.isBlank()) "FILE" else "$extension FILE"
    }
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(42.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(contentAlignment = Alignment.Center) {
                        FormaSvgIcon(
                            when (extension) {
                                "PDF" -> "picture_as_pdf"
                                "PNG", "JPG", "JPEG", "WEBP", "HEIC", "GIF", "BMP" -> "description"
                                "CSV", "XLS", "XLSX" -> "description"
                                else -> "description"
                            },
                            typeLabel,
                            Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(document.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(typeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onToggleStar) {
                    FormaSvgIcon(if (isStarred) "star" else "star_outline", if (isStarred) "Remove star" else "Star file", Modifier.size(19.dp), tint = if (isStarred) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onOpen) { Text("Open") }
                TextButton(onClick = onRemove) { Text("Remove", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

private fun matchesStorageCategory(file: File, category: String): Boolean {
    if (file.isDirectory) return true
    val extension = file.extension.lowercase()
    return when (category) {
        "Images" -> extension in setOf("jpg", "jpeg", "png", "gif", "webp", "heic", "heif", "bmp")
        "Videos" -> extension in setOf("mp4", "mkv", "mov", "3gp", "webm", "avi", "m4v")
        "Audio" -> extension in setOf("mp3", "m4a", "aac", "wav", "ogg", "flac", "opus")
        "Documents" -> extension in setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "csv", "md")
        "Archives" -> extension in setOf("zip", "rar", "7z", "tar", "gz", "bz2")
        "Other" -> extension !in setOf(
            "jpg", "jpeg", "png", "gif", "webp", "heic", "heif", "bmp",
            "mp4", "mkv", "mov", "3gp", "webm", "avi", "m4v",
            "mp3", "m4a", "aac", "wav", "ogg", "flac", "opus",
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "csv", "md",
            "zip", "rar", "7z", "tar", "gz", "bz2"
        )
        else -> true
    }
}

private fun formatStorageFileSize(bytes: Long): String {
    if (bytes < 0L) return "File"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var size = bytes.toDouble()
    var unitIndex = 0
    while (size >= 1024.0 && unitIndex < units.lastIndex) {
        size /= 1024.0
        unitIndex++
    }
    return if (unitIndex == 0) "${bytes} B" else String.format(java.util.Locale.ROOT, "%.1f %s", size, units[unitIndex])
}

private fun matchesFormaFileFilter(document: RecentDocument, filter: FormaFileFilter): Boolean {
    if (filter == FormaFileFilter.ALL) return true
    val extension = document.displayName.substringAfterLast('.', "").lowercase()
    return when (filter) {
        FormaFileFilter.ALL -> true
        FormaFileFilter.PDF -> extension == "pdf"
        FormaFileFilter.IMAGES -> extension in setOf("png", "jpg", "jpeg", "webp", "heic", "gif", "bmp")
        FormaFileFilter.TEXT -> extension in setOf("txt", "md", "rtf")
        FormaFileFilter.CSV -> extension == "csv"
        FormaFileFilter.OTHER -> extension !in setOf("pdf", "png", "jpg", "jpeg", "webp", "heic", "gif", "bmp", "txt", "md", "rtf", "csv")
    }
}
