package org.forma.app

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

@Composable
internal fun FormaFilesScreen(
    modifier: Modifier = Modifier,
    recentDocuments: List<RecentDocument>,
    starredDocuments: Set<String>,
    onToggleStar: (RecentDocument) -> Unit,
    searchQuery: String,
    treeUri: Uri?,
    downloadsTreeUri: Uri?,
    onChooseFolder: () -> Unit,
    onChooseDownloadsFolder: () -> Unit,
    onOpenDocument: () -> Unit,
    onCreateNote: () -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onRemoveRecent: (RecentDocument) -> Unit,
    onShareFile: (Uri, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var section by rememberSaveable { mutableStateOf("Recent") }
    val activeTreeUri = if (section == "Downloads") downloadsTreeUri else treeUri
    var folderStack by remember(treeUri, downloadsTreeUri, section) {
        mutableStateOf(listOfNotNull(activeTreeUri?.toString()))
    }
    var entries by remember { mutableStateOf<List<FormaSafEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var folderError by remember { mutableStateOf<String?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var createFolderOpen by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var renameEntry by remember { mutableStateOf<FormaSafEntry?>(null) }
    var renameValue by remember { mutableStateOf("") }
    var deleteEntry by remember { mutableStateOf<FormaSafEntry?>(null) }
    var detailsEntry by remember { mutableStateOf<FormaSafEntry?>(null) }
    var gridMode by rememberSaveable { mutableStateOf(false) }
    var sortMode by rememberSaveable { mutableStateOf("Name") }
    var selectionMode by rememberSaveable { mutableStateOf(false) }
    var selectedUris by remember { mutableStateOf<Set<String>>(emptySet()) }
    var confirmBulkDelete by remember { mutableStateOf(false) }
    var destinationEntry by remember { mutableStateOf<FormaSafEntry?>(null) }
    var destinationMode by remember { mutableStateOf<String?>(null) }
    var destinationStack by remember { mutableStateOf<List<String>>(emptyList()) }
    var destinationFolders by remember { mutableStateOf<List<FormaSafEntry>>(emptyList()) }
    var destinationLoading by remember { mutableStateOf(false) }
    var destinationError by remember { mutableStateOf<String?>(null) }

    val browsingFolders = section in setOf("Folders", "Downloads", "PDFs", "Documents", "Sheets", "Images")
    val currentFolderUri = folderStack.lastOrNull()?.let { Uri.parse(it) } ?: activeTreeUri
    val visibleEntries = entries.filter { entry ->
        val extension = entry.name.substringAfterLast('.', "").lowercase()
        val matchesType = when (section) {
            "Folders" -> true
            "PDFs" -> !entry.isDirectory && (extension == "pdf" || entry.mimeType == "application/pdf")
            "Documents" -> !entry.isDirectory && extension in setOf("txt", "doc", "docx", "odt", "rtf")
            "Sheets" -> !entry.isDirectory && extension in setOf("csv", "xls", "xlsx", "ods")
            "Images" -> !entry.isDirectory && (entry.mimeType.startsWith("image/") || extension in setOf("png", "jpg", "jpeg", "webp", "gif", "heic"))
            else -> true
        }
        matchesType && (searchQuery.isBlank() || entry.name.contains(searchQuery.trim(), ignoreCase = true))
    }.let { filtered ->
        when (sortMode) {
            "Modified" -> filtered.sortedByDescending { it.modifiedAt }
            "Size" -> filtered.sortedByDescending { it.sizeBytes }
            else -> filtered.sortedWith(compareByDescending<FormaSafEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
        }
    }

    var recentSortByName by rememberSaveable { mutableStateOf(false) }
    val recentMatches = recentDocuments.filter { document ->
        val name = document.displayName
        val extension = name.substringAfterLast('.', "").lowercase()
        val matchesSearch = searchQuery.isBlank() || name.contains(searchQuery.trim(), ignoreCase = true)
        val matchesSection = when (section) {
            "Starred" -> document.uri in starredDocuments
            "PDFs" -> extension == "pdf"
            "Documents" -> extension in setOf("txt", "doc", "docx", "odt", "rtf")
            "Sheets" -> extension in setOf("csv", "xls", "xlsx", "ods")
            "Images" -> extension in setOf("png", "jpg", "jpeg", "webp", "gif", "heic")
            else -> true
        }
        matchesSearch && matchesSection
    }.let { filtered ->
        if (recentSortByName) filtered.sortedBy { it.displayName.lowercase() } else filtered
    }

    LaunchedEffect(currentFolderUri, browsingFolders, section, searchQuery) {
        selectedUris = emptySet()
        if (!browsingFolders) selectionMode = false
        if (browsingFolders && currentFolderUri != null) {
            loading = true
            folderError = null
            try {
                entries = withContext(Dispatchers.IO) {
                    FormaSafFiles.listChildren(context, currentFolderUri)
                }
            } catch (failure: Exception) {
                entries = emptyList()
                folderError = failure.message ?: "FORMA could not read this folder."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(destinationMode, destinationStack) {
        if (destinationMode != null) {
            val folderUri = destinationStack.lastOrNull()?.let { Uri.parse(it) }
            if (folderUri != null) {
                destinationLoading = true
                destinationError = null
                try {
                    destinationFolders = withContext(Dispatchers.IO) {
                        FormaSafFiles.listChildren(context, folderUri).filter { it.isDirectory }
                    }
                } catch (failure: Exception) {
                    destinationFolders = emptyList()
                    destinationError = failure.message ?: "Could not list destination folders."
                } finally {
                    destinationLoading = false
                }
            }
        }
    }

    BackHandler(enabled = browsingFolders && folderStack.size > 1) {
        folderStack = folderStack.dropLast(1)
    }

    fun runOperation(successMessage: String, operation: () -> Unit) {
        if (busy) return
        busy = true
        operationError = null
        scope.launch {
            try {
                withContext(Dispatchers.IO) { operation() }
                val folder = currentFolderUri
                if (folder != null) {
                    entries = withContext(Dispatchers.IO) { FormaSafFiles.listChildren(context, folder) }
                }
                android.widget.Toast.makeText(context, successMessage, android.widget.Toast.LENGTH_SHORT).show()
            } catch (failure: Exception) {
                operationError = failure.message ?: "The document provider could not complete this operation."
                val folder = currentFolderUri
                if (folder != null) {
                    try {
                        entries = withContext(Dispatchers.IO) {
                            FormaSafFiles.listChildren(context, folder)
                        }
                    } catch (_: Exception) {
                        // Preserve the original operation error; the next folder refresh can recover.
                    }
                }
            } finally {
                busy = false
            }
        }
    }

    if (createFolderOpen) {
        AlertDialog(
            onDismissRequest = { createFolderOpen = false },
            title = { Text("Create folder") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it.take(128) },
                    label = { Text("Folder name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newFolderName.isNotBlank() && !busy && currentFolderUri != null,
                    onClick = {
                        val parent = currentFolderUri ?: return@TextButton
                        val name = newFolderName
                        runOperation("Folder created.") { FormaSafFiles.createFolder(context, parent, name) }
                        createFolderOpen = false
                        newFolderName = ""
                    }
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { createFolderOpen = false }) { Text("Cancel") } }
        )
    }

    renameEntry?.let { target ->
        AlertDialog(
            onDismissRequest = { renameEntry = null },
            title = { Text("Rename") },
            text = {
                OutlinedTextField(
                    value = renameValue,
                    onValueChange = { renameValue = it.take(128) },
                    label = { Text("New name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = renameValue.isNotBlank() && !busy,
                    onClick = {
                        val newName = renameValue
                        runOperation("Item renamed.") { FormaSafFiles.rename(context, target.uri, newName) }
                        renameEntry = null
                    }
                ) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { renameEntry = null }) { Text("Cancel") } }
        )
    }

    deleteEntry?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteEntry = null },
            title = { Text("Delete " + target.name + "?") },
            text = { Text("FORMA will ask the selected document provider to delete this item. This may not be reversible.") },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    onClick = {
                        runOperation("Delete request completed.") { FormaSafFiles.delete(context, target.uri) }
                        deleteEntry = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteEntry = null }) { Text("Cancel") } }
        )
    }

    detailsEntry?.let { target ->
        AlertDialog(
            onDismissRequest = { detailsEntry = null },
            title = { Text(target.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (target.isDirectory) "Folder" else target.mimeType.ifBlank { "Unknown file type" })
                    if (!target.isDirectory) Text("Size: " + formatFormaFileSize(target.sizeBytes))
                    Text(
                        "Modified: " + if (target.modifiedAt > 0L) {
                            DateFormat.getDateTimeInstance().format(Date(target.modifiedAt))
                        } else "Not provided by provider"
                    )
                    Text(if (target.canWrite) "Provider reports write access" else "Read-only or restricted by provider")
                }
            },
            confirmButton = { TextButton(onClick = { detailsEntry = null }) { Text("Close") } }
        )
    }

    if (confirmBulkDelete) {
        val selectedEntries = entries.filter { it.uri.toString() in selectedUris && it.canWrite }
        AlertDialog(
            onDismissRequest = { confirmBulkDelete = false },
            title = { Text("Delete " + selectedEntries.size + " selected items?") },
            text = { Text("FORMA will request deletion from the selected document provider for each item. Some providers may reject individual operations.") },
            confirmButton = {
                TextButton(
                    enabled = selectedEntries.isNotEmpty() && !busy,
                    onClick = {
                        val targets = selectedEntries.toList()
                        runOperation("Bulk delete finished.") {
                            val failures = mutableListOf<String>()
                            targets.forEach { item ->
                                try {
                                    FormaSafFiles.delete(context, item.uri)
                                } catch (failure: Exception) {
                                    failures.add(item.name)
                                }
                            }
                            if (failures.isNotEmpty()) {
                                throw IllegalStateException(
                                    "Deleted " + (targets.size - failures.size) + " of " + targets.size +
                                        " items. The provider rejected: " + failures.joinToString(", ")
                                )
                            }
                        }
                        selectedUris = emptySet()
                        selectionMode = false
                        confirmBulkDelete = false
                    }
                ) { Text("Delete selected") }
            },
            dismissButton = { TextButton(onClick = { confirmBulkDelete = false }) { Text("Cancel") } }
        )
    }

    val destinationUri = destinationStack.lastOrNull()?.let { Uri.parse(it) }
    destinationEntry?.let { source ->
        if (destinationMode != null) {
            AlertDialog(
                onDismissRequest = {
                    destinationEntry = null
                    destinationMode = null
                },
                title = { Text("Choose destination folder") },
                text = {
                    Column(
                        modifier = Modifier.heightIn(max = 340.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (destinationStack.size <= 1) "Selected location" else (destinationStack.size - 1).toString() + " folders deep",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                enabled = destinationStack.size > 1,
                                onClick = { destinationStack = destinationStack.dropLast(1) }
                            ) { Text("Up") }
                        }
                        when {
                            destinationLoading -> Text("Loading folders…")
                            destinationError != null -> Text(destinationError ?: "Folder unavailable", color = MaterialTheme.colorScheme.error)
                            destinationFolders.isEmpty() -> Text("No subfolders in this location.")
                            else -> destinationFolders.forEach { folder ->
                                val isInsideSource = destinationMode == "Move" &&
                                    (folder.uri.toString() == source.uri.toString() ||
                                        destinationStack.any { it == source.uri.toString() })
                                TextButton(
                                    enabled = !isInsideSource,
                                    onClick = { destinationStack = destinationStack + folder.uri.toString() }
                                ) {
                                    FormaSvgIcon("folder_open", null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(folder.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    val sameFolder = destinationMode == "Move" &&
                        destinationUri?.toString() == currentFolderUri?.toString()
                    val insideSource = destinationMode == "Move" &&
                        (destinationStack.any { it == source.uri.toString() } ||
                            destinationUri?.toString() == source.uri.toString())
                    TextButton(
                        enabled = destinationUri != null && !destinationLoading &&
                            destinationError == null && !busy && !sameFolder && !insideSource,
                        onClick = {
                            val targetFolder = destinationUri ?: return@TextButton
                            val sourceParent = currentFolderUri
                            if (destinationMode == "Copy") {
                                runOperation("Copy request completed.") {
                                    FormaSafFiles.copyToFolder(context, source.uri, targetFolder)
                                }
                            } else if (sourceParent != null) {
                                runOperation("Move request completed.") {
                                    FormaSafFiles.moveToFolder(context, source.uri, sourceParent, targetFolder)
                                }
                            }
                            destinationEntry = null
                            destinationMode = null
                        }
                    ) { Text(if (destinationMode == "Copy") "Copy here" else "Move here") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        destinationEntry = null
                        destinationMode = null
                    }) { Text("Cancel") }
                }
            )
        }
    }

    operationError?.let { message ->
        AlertDialog(
            onDismissRequest = { operationError = null },
            title = { Text("File operation failed") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { operationError = null }) { Text("OK") } }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("YOUR LIBRARY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("Files", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Browse documents, manage folders and keep important work close.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = if (section == "Downloads") onChooseDownloadsFolder else onChooseFolder,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (section == "Downloads") {
                        if (downloadsTreeUri == null) "Choose Downloads" else "Change Downloads"
                    } else if (treeUri == null) "Choose folder" else "Change folder")
                }
                TextButton(onClick = onOpenDocument, modifier = Modifier.weight(1f)) { Text("Open file") }
                TextButton(onClick = onCreateNote) { Text("New") }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Recent", "Starred", "Folders", "Downloads", "PDFs", "Documents", "Sheets", "Images").forEach { item ->
                    FilterChip(
                        selected = section == item,
                        onClick = { section = item },
                        label = { Text(item) }
                    )
                }
            }
        }

        if (browsingFolders) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Folder browser", style = MaterialTheme.typography.titleLarge)
                        Text(
                            if (folderStack.size <= 1) "Selected location" else (folderStack.size - 1).toString() + " folder levels deep",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        enabled = folderStack.size > 1,
                        onClick = { folderStack = folderStack.dropLast(1) }
                    ) { Text("Up") }
                    TextButton(
                        enabled = currentFolderUri != null && !busy,
                        onClick = { createFolderOpen = true }
                    ) { Text("New folder") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { gridMode = false }) { Text(if (gridMode) "List" else "✓ List") }
                        TextButton(onClick = { gridMode = true }) { Text(if (gridMode) "✓ Grid" else "Grid") }
                    }
                    TextButton(onClick = {
                        sortMode = when (sortMode) {
                            "Name" -> "Modified"
                            "Modified" -> "Size"
                            else -> "Name"
                        }
                    }) { Text("Sort: " + sortMode) }
                    TextButton(onClick = {
                        selectionMode = !selectionMode
                        selectedUris = emptySet()
                    }) { Text(if (selectionMode) "Cancel selection" else "Select") }
                }
                if (selectionMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {
                            selectedUris = if (selectedUris.size == visibleEntries.size) emptySet()
                            else visibleEntries.filter { it.canWrite }.map { it.uri.toString() }.toSet()
                        }) { Text(if (selectedUris.size == visibleEntries.count { it.canWrite }) "Clear" else "Select all") }
                        TextButton(
                            enabled = selectedUris.isNotEmpty() && !busy,
                            onClick = { confirmBulkDelete = true }
                        ) { Text("Delete (" + selectedUris.size + ")") }
                    }
                }
            }
            when {
                activeTreeUri == null -> item {
                    val chooseAction = if (section == "Downloads") onChooseDownloadsFolder else onChooseFolder
                    EmptyFormaFilesState(
                        if (section == "Downloads") "Choose your Downloads folder" else "Choose a folder to browse",
                        "FORMA uses Android's folder picker. You decide which location it can access.",
                        if (section == "Downloads") "Choose Downloads folder" else "Choose folder",
                        chooseAction
                    )
                }
                loading -> item { Text("Loading folder…", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                folderError != null -> item {
                    EmptyFormaFilesState(
                        "Folder unavailable",
                        folderError ?: "Choose the folder again.",
                        "Choose another folder",
                        if (section == "Downloads") onChooseDownloadsFolder else onChooseFolder
                    )
                }
                entries.isEmpty() -> item {
                    EmptyFormaFilesState("This folder is empty", "Create a folder or choose another location.", "New folder") {
                        createFolderOpen = true
                    }
                }
                visibleEntries.isEmpty() -> item {
                    EmptyFormaFilesState("No matching files", "No items in this folder match the selected category or search.", "Browse folders") {
                        section = "Folders"
                    }
                }
                else -> items(
                    visibleEntries.chunked(if (gridMode) 2 else 1),
                    key = { row -> row.first().uri.toString() }
                ) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        row.forEach { entry ->
                            FormaSafFileRow(
                                modifier = Modifier.weight(1f),
                                entry = entry,
                                enabled = !busy,
                                gridMode = gridMode,
                                selectionMode = selectionMode,
                                selected = entry.uri.toString() in selectedUris,
                                onSelect = {
                                    val key = entry.uri.toString()
                                    selectedUris = if (key in selectedUris) selectedUris - key else selectedUris + key
                                },
                                onOpen = {
                                    if (entry.isDirectory) folderStack = folderStack + entry.uri.toString()
                                    else onOpenRecent(RecentDocument(entry.uri.toString(), entry.name))
                                },
                                onDetails = { detailsEntry = entry },
                                onShare = { onShareFile(entry.uri, entry.name) },
                                onRename = { renameEntry = entry; renameValue = entry.name },
                                onDelete = { deleteEntry = entry },
                                onCopy = {
                                    destinationEntry = entry
                                    destinationMode = "Copy"
                                    destinationStack = listOfNotNull(activeTreeUri?.toString())
                                },
                                onMoveUp = {
                                    destinationEntry = entry
                                    destinationMode = "Move"
                                    destinationStack = listOfNotNull(activeTreeUri?.toString())
                                },
                                canMove = entry.canWrite && activeTreeUri != null,
                                canCopy = !entry.isDirectory && entry.canRead && currentFolderUri != null
                            )
                        }
                        if (gridMode && row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        when (section) {
                            "Recent" -> "Recent files"
                            "Starred" -> "Starred files"
                            else -> section
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        recentMatches.size.toString() + " files in FORMA's recent library",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { gridMode = false }) { Text(if (gridMode) "List" else "✓ List") }
                        TextButton(onClick = { gridMode = true }) { Text(if (gridMode) "✓ Grid" else "Grid") }
                    }
                    TextButton(onClick = { recentSortByName = !recentSortByName }) {
                        Text(if (recentSortByName) "Sort: Name" else "Sort: Recent")
                    }
                }
            }
            if (recentMatches.isEmpty()) {
                item {
                    EmptyFormaFilesState(
                        if (section == "Starred") "No starred files yet" else "No files here yet",
                        "Open a document to add it to your recent library, or browse a folder.",
                        "Open a file",
                        onOpenDocument
                    )
                }
            } else {
                items(
                    recentMatches.chunked(if (gridMode) 2 else 1),
                    key = { row -> row.first().uri }
                ) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        row.forEach { document ->
                            RecentFormaFileRow(
                                modifier = Modifier.weight(1f),
                                gridMode = gridMode,
                                document = document,
                                starred = document.uri in starredDocuments,
                                onOpen = { onOpenRecent(document) },
                                onToggleStar = { onToggleStar(document) },
                                onRemove = { onRemoveRecent(document) }
                            )
                        }
                        if (gridMode && row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FormaSafFileRow(
    modifier: Modifier = Modifier,
    entry: FormaSafEntry,
    enabled: Boolean,
    gridMode: Boolean,
    selectionMode: Boolean,
    selected: Boolean,
    onSelect: () -> Unit,
    onOpen: () -> Unit,
    onDetails: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onMoveUp: () -> Unit,
    canMove: Boolean,
    canCopy: Boolean
) {
    var expanded by remember(entry.uri) { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        if (gridMode) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FormaSvgIcon(
                        if (entry.isDirectory) "folder_open" else formaSafIcon(entry.name, entry.mimeType),
                        null,
                        Modifier.size(27.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.weight(1f))
                    if (selectionMode && entry.canWrite) {
                        androidx.compose.material3.Checkbox(checked = selected, onCheckedChange = { onSelect() })
                    }
                    Box {
                        TextButton(onClick = { expanded = true }, enabled = enabled) { Text("⋮") }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(text = { Text("Open") }, onClick = { expanded = false; onOpen() })
                            DropdownMenuItem(text = { Text("Details") }, onClick = { expanded = false; onDetails() })
                            if (!entry.isDirectory) DropdownMenuItem(text = { Text("Share") }, onClick = { expanded = false; onShare() })
                            if (entry.canWrite) {
                                DropdownMenuItem(text = { Text("Rename") }, onClick = { expanded = false; onRename() })
                                if (canCopy) DropdownMenuItem(text = { Text("Copy to folder…") }, onClick = { expanded = false; onCopy() })
                                if (canMove) DropdownMenuItem(text = { Text("Move to folder…") }, onClick = { expanded = false; onMoveUp() })
                                DropdownMenuItem(text = { Text("Delete") }, onClick = { expanded = false; onDelete() })
                            }
                        }
                    }
                }
                Text(entry.name, modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen), style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    if (entry.isDirectory) "Folder" else formatFormaFileSize(entry.sizeBytes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectionMode && entry.canWrite) {
                    androidx.compose.material3.Checkbox(checked = selected, onCheckedChange = { onSelect() })
                }
                FormaSvgIcon(
                    if (entry.isDirectory) "folder_open" else formaSafIcon(entry.name, entry.mimeType),
                    null,
                    Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(Modifier.weight(1f).clickable(onClick = onOpen)) {
                    Text(entry.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (entry.isDirectory) "Folder" else entry.mimeType.ifBlank { "File" } + " · " + formatFormaFileSize(entry.sizeBytes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box {
                    TextButton(onClick = { expanded = true }, enabled = enabled) { Text("⋮") }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("Open") }, onClick = { expanded = false; onOpen() })
                        DropdownMenuItem(text = { Text("Details") }, onClick = { expanded = false; onDetails() })
                        if (!entry.isDirectory) DropdownMenuItem(text = { Text("Share") }, onClick = { expanded = false; onShare() })
                        if (entry.canWrite) {
                            DropdownMenuItem(text = { Text("Rename") }, onClick = { expanded = false; onRename() })
                            if (canCopy) DropdownMenuItem(text = { Text("Make a copy here") }, onClick = { expanded = false; onCopy() })
                            if (canMove) DropdownMenuItem(text = { Text("Move to parent folder") }, onClick = { expanded = false; onMoveUp() })
                            DropdownMenuItem(text = { Text("Delete") }, onClick = { expanded = false; onDelete() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentFormaFileRow(
    modifier: Modifier = Modifier,
    gridMode: Boolean,
    document: RecentDocument,
    starred: Boolean,
    onOpen: () -> Unit,
    onToggleStar: () -> Unit,
    onRemove: () -> Unit
) {
    var expanded by remember(document.uri) { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        if (gridMode) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FormaSvgIcon(
                        formaSafIcon(document.displayName, ""),
                        null,
                        Modifier.size(27.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onToggleStar) { Text(if (starred) "★" else "☆") }
                    Box {
                        TextButton(onClick = { expanded = true }) { Text("⋮") }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(text = { Text("Open") }, onClick = { expanded = false; onOpen() })
                            DropdownMenuItem(text = { Text("Remove from recent") }, onClick = { expanded = false; onRemove() })
                        }
                    }
                }
                Text(
                    document.displayName,
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text("Recent document", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormaSvgIcon(formaSafIcon(document.displayName, ""), null, Modifier.size(27.dp), tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f).clickable(onClick = onOpen)) {
                    Text(document.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("Recent document", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onToggleStar) { Text(if (starred) "★" else "☆") }
                Box {
                    TextButton(onClick = { expanded = true }) { Text("⋮") }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("Open") }, onClick = { expanded = false; onOpen() })
                        DropdownMenuItem(text = { Text("Remove from recent") }, onClick = { expanded = false; onRemove() })
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFormaFilesState(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FormaSvgIcon("folder_open", null, Modifier.size(34.dp), tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

private fun formaSafIcon(name: String, mimeType: String): String {
    val extension = name.substringAfterLast('.', "").lowercase()
    return when {
        mimeType == "application/pdf" || extension == "pdf" -> "picture_as_pdf"
        mimeType.startsWith("image/") || extension in setOf("png", "jpg", "jpeg", "webp", "gif", "heic") -> "description"
        else -> "description"
    }
}

private fun formatFormaFileSize(bytes: Long): String {
    if (bytes < 1024L) return bytes.toString() + " B"
    val units = listOf("KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var index = -1
    while (value >= 1024.0 && index < units.lastIndex) {
        value /= 1024.0
        index++
    }
    return String.format(java.util.Locale.ROOT, "%.1f %s", value, units[index])
}
