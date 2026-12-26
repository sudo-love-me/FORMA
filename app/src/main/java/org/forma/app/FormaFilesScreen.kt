package org.forma.app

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
    onOpenGallery: () -> Unit,
    onCreateNote: () -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onRemoveRecent: (RecentDocument) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf(FormaFileFilter.ALL.name) }
    var sortByName by rememberSaveable { mutableStateOf(false) }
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
                "Documents are added through Android's document picker. Gallery separately displays photos and videos only after you grant media access. FORMA does not request unrestricted all-files access.",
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
