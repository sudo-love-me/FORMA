package org.forma.app

import android.net.Uri
import android.os.Environment
import android.os.StatFs
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private enum class FormaFileFilter(val label: String) {
    ALL("All"), DOCUMENTS("Documents"), IMAGES("Images"), VIDEOS("Videos"),
    AUDIO("Audio"), ARCHIVES("Archives"), OTHER("Other")
}

@Composable
internal fun FormaFilesScreen(
    modifier: Modifier = Modifier,
    recentDocuments: List<RecentDocument>,
    starredDocuments: Set<String>,
    collections: List<FormaCollection>,
    onToggleStar: (RecentDocument) -> Unit,
    onCreateCollection: (String) -> Unit,
    onRenameCollection: (String, String) -> Unit,
    onDeleteCollection: (String) -> Unit,
    onAddDocumentToCollection: (String, String, String) -> Unit,
    onRemoveDocumentFromCollection: (String, String) -> Unit,
    onSetCollectionDocuments: (String, Map<String, String>) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    recentFilesGrid: Boolean,
    recentFilesExpanded: Boolean,
    onRecentFilesGridChange: (Boolean) -> Unit,
    onRecentFilesExpandedChange: (Boolean) -> Unit,
    onImportDocuments: () -> Unit,
    importStatus: String?,
    hasAllFilesAccess: Boolean,
    onOpenStorageFile: (File) -> Unit,
    onOpenGallery: () -> Unit,
    onCreateNote: () -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onShareDocument: (RecentDocument) -> Unit,
    onRemoveRecent: (RecentDocument) -> Unit,
    isSafTreeLoaded: Boolean,
    selectedSafTreeUri: Uri?,
    onChooseSafFolder: () -> Unit,
    onRemoveSafFolder: () -> Unit,
    onOpenSafFile: (Uri, String, String) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf(FormaFileFilter.ALL.name) }
    var sortByName by rememberSaveable { mutableStateOf(false) }
    var quickView by rememberSaveable { mutableStateOf("ALL") }
    var selectedCollectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCreateCollection by rememberSaveable { mutableStateOf(false) }
    var newCollectionName by rememberSaveable { mutableStateOf("") }
    var renameCollectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var renameCollectionName by rememberSaveable { mutableStateOf("") }
    var deleteCollectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var addToCollectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCollectionDocuments by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()

    val storageRoot = remember { Environment.getExternalStorageDirectory().canonicalFile }
    var currentStorageDirectory by remember(hasAllFilesAccess) { mutableStateOf(storageRoot) }
    var storageEntries by remember { mutableStateOf<List<File>>(emptyList()) }
    var storageError by remember { mutableStateOf<String?>(null) }
    var storageLoading by remember { mutableStateOf(false) }
    var storageTruncated by remember { mutableStateOf(false) }
    var showScanConfirmation by rememberSaveable { mutableStateOf(false) }
    var scanGeneration by remember { mutableStateOf(0) }
    var scanTargetDirectory by remember { mutableStateOf<File?>(null) }
    var scanLoading by remember { mutableStateOf(false) }
    var scanResults by remember { mutableStateOf<List<File>>(emptyList()) }
    var scanSummary by remember { mutableStateOf<ScopedFolderScanResult?>(null) }
    var storageExpanded by rememberSaveable { mutableStateOf(false) }
    var storageCategory by rememberSaveable { mutableStateOf("All") }
    var storageSort by rememberSaveable { mutableStateOf("Name") }
    val storageStats = remember(hasAllFilesAccess) {
        if (hasAllFilesAccess) runCatching {
            val stats = StatFs(storageRoot.path)
            stats.totalBytes to stats.availableBytes
        }.getOrNull() else null
    }

    LaunchedEffect(hasAllFilesAccess, currentStorageDirectory) {
        if (scanTargetDirectory != currentStorageDirectory) scanTargetDirectory = null
        scanResults = emptyList()
        scanSummary = null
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
                safeChildren.take(250) to (safeChildren.size > 250)
            }
            storageEntries = result.first
            storageTruncated = result.second
        } catch (failure: Exception) {
            storageEntries = emptyList()
            storageError = safeFormaFileError(failure, "FORMA could not read this folder.")
        } finally {
            storageLoading = false
        }
    }

    LaunchedEffect(scanGeneration, scanTargetDirectory) {
        val targetDirectory = scanTargetDirectory ?: return@LaunchedEffect
        if (scanGeneration <= 0 || !hasAllFilesAccess) return@LaunchedEffect
        scanLoading = true
        scanResults = emptyList()
        scanSummary = null
        try {
            val result = ScopedFolderScanner.scan(
                storageRoot = storageRoot,
                selectedDirectory = targetDirectory
            )
            scanResults = result.files
            scanSummary = result
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            scanSummary = ScopedFolderScanResult(emptyList(), 0, 0, true, "The selected folder could not be scanned.")
        } finally {
            scanLoading = false
        }
    }

    val filter = FormaFileFilter.entries.firstOrNull { it.name == selectedFilter } ?: FormaFileFilter.ALL
    val filteredDocuments = recentDocuments.asSequence()
        .filter { it.displayName.contains(searchQuery.trim(), ignoreCase = true) }
        .filter { matchesFormaFileFilter(it, filter) }
        .filter { document ->
            when (quickView) {
                "STARRED" -> document.uri in starredDocuments
                "RECENT" -> true
                "COLLECTIONS", "ALL", "LIBRARY" -> true
                else -> true
            }
        }
        .let { sequence ->
            val viewItems = sequence.toList()
            when {
                quickView == "RECENT" -> viewItems.take(12)
                sortByName -> viewItems.sortedBy { it.displayName.lowercase() }
                else -> viewItems
            }
        }

    LaunchedEffect(collections, selectedCollectionId) {
        if (selectedCollectionId != null && collections.none { it.id == selectedCollectionId }) {
            selectedCollectionId = null
        }
    }

    val activeCollection = collections.firstOrNull { it.id == selectedCollectionId }
    val collectionDocuments = activeCollection?.let { collection ->
        collection.documentUris.mapNotNull { uri ->
            val displayName = collection.documentNames[uri]
                ?: recentDocuments.firstOrNull { it.uri == uri }?.displayName
                ?: return@mapNotNull null
            RecentDocument(uri, displayName)
        }.filter { it.displayName.contains(searchQuery.trim(), ignoreCase = true) }
    }.orEmpty()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 136.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("YOUR WORKSPACE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Text("FORMA Files", style = MaterialTheme.typography.headlineLarge)
                Text("Your files, documents and collections in one place.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (!importStatus.isNullOrBlank()) {
            item {
                Text(
                    importStatus,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search files, folders and documents") },
                leadingIcon = { FormaSvgIcon("search", null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )
        }

        item {
            Text("Quick access", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAccessCard("Recent", "history", quickView == "RECENT", Modifier.weight(1f)) { quickView = "RECENT"; selectedCollectionId = null }
                QuickAccessCard("Starred", "star", quickView == "STARRED", Modifier.weight(1f)) { quickView = "STARRED"; selectedCollectionId = null }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAccessCard("Collections", "folder_open", quickView == "COLLECTIONS", Modifier.weight(1f)) { quickView = "COLLECTIONS"; selectedCollectionId = null }
                QuickAccessCard("Your Library", "folder", quickView == "LIBRARY", Modifier.weight(1f)) { quickView = "LIBRARY"; selectedCollectionId = null }
            }
        }

        if (selectedCollectionId == null && quickView != "LIBRARY") {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Collections", style = MaterialTheme.typography.titleLarge)
                            Text("Group files without moving or duplicating them.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { newCollectionName = ""; showCreateCollection = true }) {
                            FormaSvgIcon("add", null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Text("New")
                        }
                    }
                    if (collections.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormaSvgIcon("folder_open", null, Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("No collections yet", style = MaterialTheme.typography.titleSmall)
                                    Text("Create collections such as Work, School or Receipts.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    } else {
                        collections.chunked(2).forEach { rowCollections ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowCollections.forEach { collection ->
                                    Card(
                                        modifier = Modifier.weight(1f).clickable {
                                            selectedCollectionId = collection.id
                                            quickView = "COLLECTIONS"
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                                    ) {
                                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FormaSvgIcon("folder_open", null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                                            Text(collection.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${collection.documentUris.size} items", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                if (rowCollections.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        } else if (activeCollection != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { selectedCollectionId = null }) {
                            FormaSvgIcon("arrow_upward", "Back to collections", Modifier.size(18.dp).rotate(270f), tint = MaterialTheme.colorScheme.primary)
                            Text("Collections")
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = {
                            renameCollectionId = activeCollection.id
                            renameCollectionName = activeCollection.name
                        }) { Text("Rename") }
                        TextButton(onClick = { deleteCollectionId = activeCollection.id }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                    }
                    AnimatedContent(
                        targetState = activeCollection.id,
                        transitionSpec = {
                            if (motionEnabled) {
                                (fadeIn(tween(FormaMotionPolicy.SHORT_DURATION_MS)) +
                                    androidx.compose.animation.slideInVertically(
                                        tween(FormaMotionPolicy.SHORT_DURATION_MS)
                                    ) { height -> height / 10 }) togetherWith
                                    fadeOut(tween(FormaMotionPolicy.MICRO_DURATION_MS))
                            } else {
                                androidx.compose.animation.EnterTransition.None togetherWith
                                    androidx.compose.animation.ExitTransition.None
                            }
                        },
                        label = "files-collection-detail"
                    ) { collectionId ->
                        val displayedCollection = collections.firstOrNull { it.id == collectionId }
                        if (displayedCollection != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(displayedCollection.name, style = MaterialTheme.typography.headlineSmall)
                                AnimatedContent(
                                    targetState = displayedCollection.documentUris.size,
                                    transitionSpec = {
                                        if (motionEnabled) {
                                            fadeIn(tween(FormaMotionPolicy.MICRO_DURATION_MS)) togetherWith
                                                fadeOut(tween(FormaMotionPolicy.MICRO_DURATION_MS))
                                        } else {
                                            androidx.compose.animation.EnterTransition.None togetherWith
                                                androidx.compose.animation.ExitTransition.None
                                        }
                                    },
                                    label = "files-collection-item-count"
                                ) { itemCount ->
                                    Text(
                                        itemCount.toString() + (if (itemCount == 1) " item" else " items"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    Text("Files in this collection are references. Removing them here never deletes the original file.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = {
                        pendingCollectionDocuments = activeCollection.documentNames
                        addToCollectionId = activeCollection.id
                    }, modifier = Modifier.fillMaxWidth()) {
                        FormaSvgIcon("add", null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Add files to collection")
                    }
                    if (collectionDocuments.isEmpty()) {
                        Text("This collection is empty. Add documents from Your Document Library.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(collectionDocuments, key = { it.uri }) { document ->
                Box(
                    modifier = Modifier.animateItem(
                        fadeInSpec = if (motionEnabled) {
                            tween(durationMillis = FormaMotionPolicy.SHORT_DURATION_MS)
                        } else {
                            null
                        },
                        placementSpec = if (motionEnabled) {
                            tween(durationMillis = FormaMotionPolicy.SHORT_DURATION_MS)
                        } else {
                            null
                        },
                        fadeOutSpec = if (motionEnabled) {
                            tween(durationMillis = FormaMotionPolicy.MICRO_DURATION_MS)
                        } else {
                            null
                        }
                    )
                ) {
                    FormaFilesDocumentCard(
                        document = document,
                        isStarred = document.uri in starredDocuments,
                        onOpen = { onOpenRecent(document) },
                        onShare = { onShareDocument(document) },
                        onToggleStar = { onToggleStar(document) },
                        onRemove = { onRemoveDocumentFromCollection(activeCollection.id, document.uri) },
                        removeLabel = "Remove from collection"
                    )
                }
            }
        }

        if (selectedCollectionId == null && quickView != "COLLECTIONS") {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("FORMA Library", style = MaterialTheme.typography.titleLarge)
                    Text("Browse your accessible files by type.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        FormaFileFilter.entries.forEach { option ->
                            FilterChip(
                                selected = option == filter,
                                onClick = { selectedFilter = option.name; quickView = "ALL" },
                                label = { Text(option.label) }
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(Modifier.size(42.dp), shape = RoundedCornerShape(13.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                Box(contentAlignment = Alignment.Center) {
                                    FormaSvgIcon("folder", null, Modifier.size(23.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Your Document Library", style = MaterialTheme.typography.titleMedium)
                                Text("${recentDocuments.size} saved file entries", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Button(onClick = onImportDocuments, modifier = Modifier.weight(1f)) {
                                FormaSvgIcon("upload_file", null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onPrimary)
                                Spacer(Modifier.width(6.dp))
                                Text("Import files")
                            }
                            TextButton(onClick = onCreateNote, modifier = Modifier.weight(1f)) {
                                FormaSvgIcon("add", null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(5.dp))
                                Text("New document")
                            }
                        }
                        TextButton(onClick = onOpenGallery, modifier = Modifier.fillMaxWidth()) {
                            FormaSvgIcon("image", null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(7.dp))
                            Text("Browse Gallery · Photos & videos")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isSafTreeLoaded) {
                            Text("Restoring selected folder…", style = MaterialTheme.typography.bodyMedium)
                        } else if (selectedSafTreeUri == null) {
                            Text("Browse a selected folder", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Choose one folder with Android's folder picker. FORMA can browse it without requesting broad storage access.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onChooseSafFolder) { Text("Choose folder") }
                        } else {
                            SafFolderBrowser(
                                context = context,
                                treeUri = selectedSafTreeUri,
                                onChooseAnotherFolder = onChooseSafFolder,
                                onRemoveFolder = onRemoveSafFolder,
                                onOpenFile = onOpenSafFile
                            )
                        }
                    }
                }
            }

            item {
                val storageCornerRadius by animateDpAsState(
                    targetValue = if (storageExpanded) 22.dp else 28.dp,
                    animationSpec = tween(durationMillis = if (motionEnabled) FormaMotionPolicy.STANDARD_DURATION_MS else 0, easing = FastOutSlowInEasing),
                    label = "device-storage-corner-radius"
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = tween(durationMillis = if (motionEnabled) FormaMotionPolicy.STANDARD_DURATION_MS else 0, easing = FastOutSlowInEasing),
                            alignment = Alignment.TopCenter
                        ),
                    shape = RoundedCornerShape(storageCornerRadius),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = storageCornerRadius, topEnd = storageCornerRadius))
                                .clickable { storageExpanded = !storageExpanded }
                                .padding(horizontal = 18.dp, vertical = if (storageExpanded) 17.dp else 15.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "Device Storage",
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            if (storageExpanded && hasAllFilesAccess) {
                                Text(
                                    currentStorageDirectory.relativeToOrSelf(storageRoot).path.takeIf { it != "." } ?: "Shared storage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        if (storageExpanded) {
                            Column(
                                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                if (!hasAllFilesAccess) {
                                    Text("Storage access is not enabled", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Grant All files access in Android settings to browse shared storage here. You can still import selected files without it.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    storageStats?.let { (totalBytes, availableBytes) ->
                                        val usedBytes = (totalBytes - availableBytes).coerceAtLeast(0L)
                                        val usedFraction = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("Internal storage", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("${formatStorageFileSize(usedBytes)} used of ${formatStorageFileSize(totalBytes)}", style = MaterialTheme.typography.titleMedium)
                                            Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                                                Box(Modifier.fillMaxWidth(usedFraction).height(8.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)))
                                            }
                                            Text("${formatStorageFileSize(availableBytes)} available", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (currentStorageDirectory != storageRoot) {
                                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Surface(
                                                modifier = Modifier.size(44.dp).clickable {
                                                    val parent = currentStorageDirectory.parentFile?.canonicalFile
                                                    if (parent != null && (parent == storageRoot || parent.toPath().startsWith(storageRoot.toPath()))) currentStorageDirectory = parent
                                                },
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    FormaSvgIcon("arrow_upward", "Go back to parent folder", Modifier.size(22.dp).rotate(270f), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                                }
                                            }
                                        }
                                    }
                                    if (currentStorageDirectory.canonicalFile != storageRoot.canonicalFile) {
                                        Button(
                                            onClick = { showScanConfirmation = true },
                                            enabled = !scanLoading && !storageLoading,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(if (scanLoading) "Scanning selected folder…" else "Scan this folder and subfolders")
                                        }
                                        if (scanLoading) {
                                            TextButton(onClick = {
                                                scanTargetDirectory = null
                                                scanLoading = false
                                            }) { Text("Cancel scan") }
                                        }
                                    } else {
                                        Text(
                                            "To scan, open a specific folder first. FORMA will only scan that folder and its subfolders.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text("Browse by type", style = MaterialTheme.typography.titleSmall)
                                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("All", "Images", "Videos", "Audio", "Documents", "Archives", "Other").forEach { category ->
                                            FilterChip(selected = storageCategory == category, onClick = { storageCategory = category }, label = { Text(category) })
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("Name", "Size", "Modified").forEach { sort ->
                                            FilterChip(selected = storageSort == sort, onClick = { storageSort = sort }, label = { Text(sort) })
                                        }
                                    }
                                    when {
                                        storageLoading -> Text("Reading this folder…", style = MaterialTheme.typography.bodySmall)
                                        storageError != null -> Text(storageError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                        storageEntries.isEmpty() -> Text("This folder is empty or contains no accessible items.", style = MaterialTheme.typography.bodySmall)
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
                                    AnimatedContent(
                                        targetState = visibleStorageEntries,
                                        transitionSpec = {
                                            (fadeIn(animationSpec = tween(if (motionEnabled) FormaMotionPolicy.SHORT_DURATION_MS else 0)) +
                                                slideInHorizontally(
                                                    animationSpec = tween(if (motionEnabled) FormaMotionPolicy.STANDARD_DURATION_MS else 0),
                                                    initialOffsetX = { fullWidth -> fullWidth / 8 }
                                                )) togetherWith
                                                (fadeOut(animationSpec = tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0)) +
                                                    slideOutHorizontally(
                                                        animationSpec = tween(if (motionEnabled) FormaMotionPolicy.SHORT_DURATION_MS else 0),
                                                        targetOffsetX = { fullWidth -> -fullWidth / 8 }
                                                    ))
                                        },
                                        label = "device-storage-content-transition"
                                    ) { animatedEntries ->
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            if (animatedEntries.isEmpty() && storageEntries.isNotEmpty()) {
                                                Text(
                                                    "No items match this category or search.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            animatedEntries.forEach { entry ->
                                                Row(
                                                    Modifier.fillMaxWidth().clickable {
                                                        if (entry.isDirectory) {
                                                            if (entry.canonicalFile != currentStorageDirectory.canonicalFile) {
                                                                currentStorageDirectory = entry
                                                            }
                                                        } else {
                                                            onOpenStorageFile(entry)
                                                        }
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
                                                        Text(
                                                            entry.name,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            if (entry.isDirectory) "Folder" else formatStorageFileSize(entry.length()),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    if (entry.isDirectory) Text("›", style = MaterialTheme.typography.titleLarge)
                                                }
                                            }
                                        }
                                    }
                                    if (scanLoading) {
                                        Text("Scanning only the selected folder and its subfolders…", style = MaterialTheme.typography.bodySmall)
                                    }
                                    scanSummary?.let { summary ->
                                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                            Text("Scan results · ${summary.files.size} files", style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                summary.message ?: "Visited ${summary.directoriesVisited} folders. File contents were not opened.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            val matchingScanFiles = scanResults.filter { searchQuery.isBlank() || it.name.contains(searchQuery.trim(), ignoreCase = true) }
                                            matchingScanFiles.take(100).forEach { file ->
                                                Row(
                                                    Modifier.fillMaxWidth().clickable { onOpenStorageFile(file) }.padding(vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    FormaSvgIcon("description", null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                                                    Spacer(Modifier.width(9.dp))
                                                    Column(Modifier.weight(1f)) {
                                                        Text(file.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(
                                                            file.relativeToOrSelf(currentStorageDirectory).path,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Text(formatStorageFileSize(file.length()), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            if (matchingScanFiles.size > 100) {
                                                Text("Showing the first 100 of ${matchingScanFiles.size} matching results.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                    if (storageTruncated) Text("Showing the first 250 items. Open a subfolder to narrow the list.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("FORMA lists the current folder without scanning its descendants. Recursive scanning happens only after you explicitly select and confirm a specific folder. Android-protected app folders are excluded.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(if (quickView == "STARRED") "Starred files" else if (quickView == "RECENT") "Recent files" else "Library files", style = MaterialTheme.typography.titleLarge)
                        Text("${filteredDocuments.size} matching files", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { sortByName = !sortByName }) { Text(if (sortByName) "Name ↑" else "Recent ↓") }
                    TextButton(onClick = { onRecentFilesGridChange(!recentFilesGrid) }) {
                        AnimatedContent(
                            targetState = recentFilesGrid,
                            transitionSpec = {
                                if (motionEnabled) {
                                    fadeIn(tween(FormaMotionPolicy.MICRO_DURATION_MS)) togetherWith
                                        fadeOut(tween(FormaMotionPolicy.MICRO_DURATION_MS))
                                } else {
                                    androidx.compose.animation.EnterTransition.None togetherWith
                                        androidx.compose.animation.ExitTransition.None
                                }
                            },
                            label = "files-view-toggle-label"
                        ) { gridView ->
                            Text(if (gridView) "List" else "Grid")
                        }
                    }
                    if (recentFilesExpanded) {
                        TextButton(onClick = { onRecentFilesExpandedChange(false) }) { Text("Hide") }
                    }
                }
            }

            if (filteredDocuments.isEmpty()) {
                item {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            FormaSvgIcon("folder_open", null, Modifier.size(34.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(if (quickView == "STARRED") "No starred files yet" else if (recentDocuments.isEmpty()) "Your Document Library is empty" else "No matching files", style = MaterialTheme.typography.titleMedium)
                            Text(if (recentDocuments.isEmpty()) "Choose a document, then choose where to save a copy. The original file is left unchanged." else "Try another category or search term.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (recentDocuments.isEmpty()) Button(onClick = onImportDocuments) { Text("Import your first file") }
                        }
                    }
                }
            } else if (recentFilesExpanded) {
                if (recentFilesGrid) {
                    items(filteredDocuments.chunked(2), key = { row -> "grid-" + row.first().uri }) { row ->
                        androidx.compose.animation.AnimatedVisibility(
                            visible = recentFilesGrid,
                            enter = if (motionEnabled) {
                                androidx.compose.animation.fadeIn(
                                    animationSpec = tween(FormaMotionPolicy.SHORT_DURATION_MS)
                                ) + androidx.compose.animation.expandVertically(
                                    animationSpec = tween(FormaMotionPolicy.STANDARD_DURATION_MS)
                                )
                            } else {
                                androidx.compose.animation.EnterTransition.None
                            },
                            exit = if (motionEnabled) {
                                androidx.compose.animation.fadeOut(
                                    animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS)
                                ) + androidx.compose.animation.shrinkVertically(
                                    animationSpec = tween(FormaMotionPolicy.SHORT_DURATION_MS)
                                )
                            } else {
                                androidx.compose.animation.ExitTransition.None
                            }
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { document ->
                                    FormaFilesDocumentCard(
                                        document = document,
                                        modifier = Modifier.weight(1f),
                                        isGrid = true,
                                        isStarred = document.uri in starredDocuments,
                                        onOpen = { onOpenRecent(document) },
                                        onShare = { onShareDocument(document) },
                                        onToggleStar = { onToggleStar(document) },
                                        onRemove = { onRemoveRecent(document) },
                                        onAddToCollection = { id ->
                                            onAddDocumentToCollection(id, document.uri, document.displayName)
                                        },
                                        collections = collections
                                    )
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(filteredDocuments, key = { "list-" + it.uri }) { document ->
                        androidx.compose.animation.AnimatedVisibility(
                            visible = !recentFilesGrid,
                            enter = if (motionEnabled) {
                                androidx.compose.animation.fadeIn(
                                    animationSpec = tween(FormaMotionPolicy.SHORT_DURATION_MS)
                                ) + androidx.compose.animation.expandVertically(
                                    animationSpec = tween(FormaMotionPolicy.STANDARD_DURATION_MS)
                                )
                            } else {
                                androidx.compose.animation.EnterTransition.None
                            },
                            exit = if (motionEnabled) {
                                androidx.compose.animation.fadeOut(
                                    animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS)
                                ) + androidx.compose.animation.shrinkVertically(
                                    animationSpec = tween(FormaMotionPolicy.SHORT_DURATION_MS)
                                )
                            } else {
                                androidx.compose.animation.ExitTransition.None
                            }
                        ) {
                            FormaFilesDocumentCard(
                                document = document,
                                isStarred = document.uri in starredDocuments,
                                onOpen = { onOpenRecent(document) },
                                onShare = { onShareDocument(document) },
                                onToggleStar = { onToggleStar(document) },
                                onRemove = { onRemoveRecent(document) },
                                onAddToCollection = { id -> onAddDocumentToCollection(id, document.uri, document.displayName) },
                                collections = collections
                            )
                        }
                    }
                }
            } else {
                item { TextButton(onClick = { onRecentFilesExpandedChange(true) }) { Text("Show ${filteredDocuments.size} files") } }
            }
        }
    }

    if (showScanConfirmation) {
        val selectedPath = runCatching { currentStorageDirectory.canonicalFile.relativeTo(storageRoot.canonicalFile).path }.getOrDefault("Selected folder")
        AlertDialog(
            onDismissRequest = { showScanConfirmation = false },
            title = { Text("Scan this folder?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("FORMA will scan only this folder and its permitted subfolders:")
                    Text(selectedPath, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("Limits: 6 folder levels, 300 directories, 3,000 files and 8 seconds. Hidden and Android-protected folders are skipped. File contents are not opened, and nothing is uploaded or changed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showScanConfirmation = false
                    scanTargetDirectory = currentStorageDirectory
                    scanGeneration += 1
                }) { Text("Start scan") }
            },
            dismissButton = { TextButton(onClick = { showScanConfirmation = false }) { Text("Cancel") } }
        )
    }

    if (showCreateCollection) {
        AlertDialog(
            onDismissRequest = { showCreateCollection = false },
            title = { Text("Create collection") },
            text = {
                OutlinedTextField(
                    value = newCollectionName,
                    onValueChange = { newCollectionName = it.take(48) },
                    label = { Text("Collection name") },
                    singleLine = true,
                    supportingText = { Text("Up to 48 characters. Collection names must be unique.") }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newCollectionName.trim().isNotEmpty() &&
                        collections.none { it.name.equals(newCollectionName.trim(), true) },
                    onClick = {
                        onCreateCollection(newCollectionName)
                        showCreateCollection = false
                    }
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateCollection = false }) { Text("Cancel") } }
        )
    }

    renameCollectionId?.let { id ->
        AlertDialog(
            onDismissRequest = { renameCollectionId = null },
            title = { Text("Rename collection") },
            text = {
                OutlinedTextField(
                    value = renameCollectionName,
                    onValueChange = { renameCollectionName = it.take(48) },
                    label = { Text("Collection name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = renameCollectionName.trim().isNotEmpty() &&
                        collections.none { it.id != id && it.name.equals(renameCollectionName.trim(), true) },
                    onClick = {
                        onRenameCollection(id, renameCollectionName)
                        renameCollectionId = null
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { renameCollectionId = null }) { Text("Cancel") } }
        )
    }

    deleteCollectionId?.let { id ->
        val target = collections.firstOrNull { it.id == id }
        AlertDialog(
            onDismissRequest = { deleteCollectionId = null },
            title = { Text("Delete collection?") },
            text = { Text("This removes the collection and its organization only. The original documents will not be deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (target != null) onDeleteCollection(id)
                        selectedCollectionId = null
                        deleteCollectionId = null
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteCollectionId = null }) { Text("Cancel") } }
        )
    }

    addToCollectionId?.let { id ->
        val targetCollection = collections.firstOrNull { it.id == id }
        val targetCollectionDocuments = targetCollection?.documentUris?.mapNotNull { uri ->
            targetCollection.documentNames[uri]?.let { RecentDocument(uri, it) }
        }.orEmpty()
        val selectableDocuments = (recentDocuments + targetCollectionDocuments).distinctBy { it.uri }
        AlertDialog(
            onDismissRequest = { addToCollectionId = null },
            title = { Text("Add files to collection") },
            text = {
                if (targetCollection == null) {
                    Text("This collection is no longer available.")
                } else if (selectableDocuments.isEmpty()) {
                    Text("Your Document Library is empty. Import or open files first.")
                } else {
                    LazyColumn(Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(selectableDocuments, key = { it.uri }) { document ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = document.uri in pendingCollectionDocuments,
                                    onCheckedChange = { checked ->
                                        pendingCollectionDocuments = if (checked) pendingCollectionDocuments + (document.uri to document.displayName) else pendingCollectionDocuments - document.uri
                                    }
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(document.displayName, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = targetCollection != null,
                    onClick = {
                        if (targetCollection != null && pendingCollectionDocuments != targetCollection.documentNames) {
                            onSetCollectionDocuments(id, pendingCollectionDocuments)
                        }
                        addToCollectionId = null
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { addToCollectionId = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun QuickAccessCard(
    title: String,
    icon: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(76.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FormaSvgIcon(icon, null, Modifier.size(23.dp), tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun FormaFilesDocumentCard(
    document: RecentDocument,
    modifier: Modifier = Modifier,
    isGrid: Boolean = false,
    isStarred: Boolean,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onToggleStar: () -> Unit,
    onRemove: () -> Unit,
    onAddToCollection: ((String) -> Unit)? = null,
    collections: List<FormaCollection> = emptyList(),
    removeLabel: String = "Remove from library"
) {
    val extension = document.displayName.substringAfterLast('.', "").uppercase().take(8)
    val typeLabel = when (extension) {
        "PDF" -> "PDF DOCUMENT"
        "PNG", "JPG", "JPEG", "WEBP", "HEIC", "GIF", "BMP" -> "IMAGE"
        "MP4", "MKV", "MOV", "3GP", "WEBM", "AVI", "M4V" -> "VIDEO"
        "MP3", "M4A", "AAC", "WAV", "OGG", "FLAC", "OPUS" -> "AUDIO"
        "ZIP", "RAR", "7Z", "TAR", "GZ", "BZ2" -> "ARCHIVE"
        "TXT", "MD", "RTF" -> "TEXT DOCUMENT"
        "CSV", "XLS", "XLSX" -> "SPREADSHEET"
        else -> if (extension.isBlank()) "FILE" else "$extension FILE"
    }
    var gridActionsExpanded by remember(document.uri) { mutableStateOf(false) }
    var gridCollectionChoicesExpanded by remember(document.uri) { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        if (isGrid) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        Modifier.size(38.dp),
                        shape = RoundedCornerShape(11.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            FormaSvgIcon("description", typeLabel, Modifier.size(21.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Box {
                        IconButton(onClick = { gridActionsExpanded = true }) {
                            FormaSvgIcon("more_vert", "File actions", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        DropdownMenu(
                            expanded = gridActionsExpanded,
                            onDismissRequest = { gridActionsExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Open") },
                                onClick = { gridActionsExpanded = false; onOpen() }
                            )
                            DropdownMenuItem(
                                text = { Text("Share") },
                                onClick = { gridActionsExpanded = false; onShare() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isStarred) "Remove star" else "Star file") },
                                onClick = { gridActionsExpanded = false; onToggleStar() }
                            )
                            if (onAddToCollection != null && collections.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Organize") },
                                    onClick = {
                                        gridActionsExpanded = false
                                        gridCollectionChoicesExpanded = true
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(removeLabel) },
                                onClick = { gridActionsExpanded = false; onRemove() }
                            )
                        }
                    }
                }
                Text(
                    document.displayName,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    typeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(42.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(contentAlignment = Alignment.Center) {
                        FormaSvgIcon("description", typeLabel, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(document.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(typeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onShare) {
                    FormaSvgIcon("share", "Share file", Modifier.size(19.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onToggleStar) {
                    FormaSvgIcon(if (isStarred) "star" else "star_outline", if (isStarred) "Remove star" else "Star file", Modifier.size(19.dp), tint = if (isStarred) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onOpen) { Text("Open") }
                if (onAddToCollection != null && collections.isNotEmpty()) {
                    var showCollectionChoices by remember(document.uri) { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { showCollectionChoices = true }) { Text("Organize") }
                        if (showCollectionChoices) {
                            AlertDialog(
                                onDismissRequest = { showCollectionChoices = false },
                                title = { Text("Add to collection") },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        collections.forEach { collection ->
                                            TextButton(
                                                onClick = {
                                                    onAddToCollection(collection.id)
                                                    showCollectionChoices = false
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) { Text(collection.name) }
                                        }
                                    }
                                },
                                confirmButton = { TextButton(onClick = { showCollectionChoices = false }) { Text("Close") } }
                            )
                        }
                    }
                }
                TextButton(onClick = onRemove) { Text(removeLabel, color = MaterialTheme.colorScheme.error) }
            }
            }
        }
    }
    if (isGrid && gridCollectionChoicesExpanded && onAddToCollection != null) {
        AlertDialog(
            onDismissRequest = { gridCollectionChoicesExpanded = false },
            title = { Text("Add to collection") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    collections.forEach { collection ->
                        TextButton(
                            onClick = {
                                onAddToCollection(collection.id)
                                gridCollectionChoicesExpanded = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(collection.name) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { gridCollectionChoicesExpanded = false }) { Text("Close") }
            }
        )
    }
}

private fun matchesStorageCategory(file: File, category: String): Boolean {
    if (file.isDirectory) return true
    return matchesExtension(file.extension, category)
}

private fun matchesExtension(extensionValue: String, category: String): Boolean {
    val extension = extensionValue.lowercase()
    val images = setOf("jpg", "jpeg", "png", "gif", "webp", "heic", "heif", "bmp")
    val videos = setOf("mp4", "mkv", "mov", "3gp", "webm", "avi", "m4v")
    val audio = setOf("mp3", "m4a", "aac", "wav", "ogg", "flac", "opus")
    val documents = setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "csv", "md", "odt", "ods")
    val archives = setOf("zip", "rar", "7z", "tar", "gz", "bz2")
    return when (category) {
        "Images" -> extension in images
        "Videos" -> extension in videos
        "Audio" -> extension in audio
        "Documents" -> extension in documents
        "Archives" -> extension in archives
        "Other" -> extension !in images && extension !in videos && extension !in audio && extension !in documents && extension !in archives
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
    return if (unitIndex == 0) "$bytes B" else String.format(java.util.Locale.ROOT, "%.1f %s", size, units[unitIndex])
}

private fun matchesFormaFileFilter(document: RecentDocument, filter: FormaFileFilter): Boolean =
    when (filter) {
        FormaFileFilter.ALL -> true
        else -> matchesExtension(document.displayName.substringAfterLast('.', ""), filter.label)
    }
