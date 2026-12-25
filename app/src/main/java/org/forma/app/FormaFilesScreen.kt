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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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

    val browsingFolders = section in setOf("Folders", "Downloads", "PDFs", "Documents", "Sheets", "Images")
    val currentFolderUri = folderStack.lastOrNull()?.let { Uri.parse(it) } ?: activeTreeUri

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
    }

    LaunchedEffect(currentFolderUri, browsingFolders, section) {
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
                else -> items(
                    entries.filter { entry ->
                        val extension = entry.name.substringAfterLast('.', "").lowercase()
                        val matchesType = when (section) {
                            "Folders" -> entry.isDirectory
                            "PDFs" -> !entry.isDirectory && (extension == "pdf" || entry.mimeType == "application/pdf")
                            "Documents" -> !entry.isDirectory && extension in setOf("txt", "doc", "docx", "odt", "rtf")
                            "Sheets" -> !entry.isDirectory && extension in setOf("csv", "xls", "xlsx", "ods")
                            "Images" -> !entry.isDirectory && (entry.mimeType.startsWith("image/") || extension in setOf("png", "jpg", "jpeg", "webp", "gif", "heic"))
                            else -> true
                        }
                        matchesType && (searchQuery.isBlank() || entry.name.contains(searchQuery.trim(), ignoreCase = true))
                    },
                    key = { it.uri.toString() }
                ) { entry ->
                    FormaSafFileRow(
                        entry = entry,
                        enabled = !busy,
                        onOpen = {
                            if (entry.isDirectory) folderStack = folderStack + entry.uri.toString()
                            else onOpenRecent(RecentDocument(entry.uri.toString(), entry.name))
                        },
                        onDetails = { detailsEntry = entry },
                        onShare = { onShareFile(entry.uri, entry.name) },
                        onRename = { renameEntry = entry; renameValue = entry.name },
                        onDelete = { deleteEntry = entry },
                        onCopy = {
                            val target = currentFolderUri ?: return@FormaSafFileRow
                            runOperation("Copy request completed.") {
                                FormaSafFiles.copyToFolder(context, entry.uri, target)
                            }
                        },
                        onMoveUp = {
                            if (folderStack.size > 1) {
                                val sourceParent = currentFolderUri ?: return@FormaSafFileRow
                                val targetParent = Uri.parse(folderStack[folderStack.lastIndex - 1])
                                runOperation("Move request completed.") {
                                    FormaSafFiles.moveToFolder(context, entry.uri, sourceParent, targetParent)
                                }
                            }
                        },
                        canMove = folderStack.size > 1 && entry.canWrite,
                        canCopy = !entry.isDirectory && entry.canRead && currentFolderUri != null
                    )
                }
            }
        } else {
            item {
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
                items(recentMatches, key = { it.uri }) { document ->
                    RecentFormaFileRow(
                        document = document,
                        starred = document.uri in starredDocuments,
                        onOpen = { onOpenRecent(document) },
                        onToggleStar = { onToggleStar(document) },
                        onRemove = { onRemoveRecent(document) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FormaSafFileRow(
    entry: FormaSafEntry,
    enabled: Boolean,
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
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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

@Composable
private fun RecentFormaFileRow(
    document: RecentDocument,
    starred: Boolean,
    onOpen: () -> Unit,
    onToggleStar: () -> Unit,
    onRemove: () -> Unit
) {
    var expanded by remember(document.uri) { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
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
