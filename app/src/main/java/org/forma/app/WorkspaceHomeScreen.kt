package org.forma.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * WPS-inspired workspace landing screen.
 *
 * This is an original FORMA implementation: it borrows common productivity
 * patterns (search, quick actions, recent files and tool shortcuts) without
 * copying WPS branding, assets or proprietary layouts.
 */
@Composable
internal fun WorkspaceHomeScreen(
    modifier: Modifier = Modifier,
    recentDocuments: List<RecentDocument>,
    onOpenDocument: () -> Unit,
    onOpenCreateCentre: () -> Unit,
    onCreateNote: () -> Unit,
    onCreatePresentation: () -> Unit,
    onOpenDocsTutorial: () -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onRemoveRecent: (RecentDocument) -> Unit,
    onOpenFiles: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredDocuments = remember(recentDocuments, searchQuery) {
        if (searchQuery.isBlank()) recentDocuments.take(5)
        else recentDocuments.filter {
            it.displayName.contains(searchQuery.trim(), ignoreCase = true)
        }.take(10)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("Your workspace", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Your files, ideas and creative work — together.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                label = { Text("Search recent files") },
                placeholder = { Text("Search by file name") }
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Make room for ideas",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "Open something you're working on, or start with a blank page.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Button(onClick = onOpenDocument) { Text("Open a file") }
                }
            }
        }
        item {
            Button(
                onClick = onOpenCreateCentre,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Open creation centre") }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Quick actions", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionCard(
                        title = "New note",
                        detail = "Plain text",
                        modifier = Modifier.weight(1f),
                        onClick = onCreateNote
                    )
                    QuickActionCard(
                        title = "Presentation",
                        detail = "Slide outline",
                        modifier = Modifier.weight(1f),
                        onClick = onCreatePresentation
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionCard(
                        title = "Browse files",
                        detail = "Device storage",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenFiles
                    )
                    QuickActionCard(
                        title = "Docs guide",
                        detail = "Learn the basics",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenDocsTutorial
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Recent files", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onOpenFiles) { Text("See all") }
            }
        }
        if (filteredDocuments.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            if (searchQuery.isBlank()) "Your workspace is ready" else "No matching files",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            if (searchQuery.isBlank()) {
                                "Files you open or save will appear here. Your documents stay in the locations you choose."
                            } else {
                                "Try another file name, or browse your device for a document."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredDocuments, key = { it.uri }) { document ->
                RecentWorkspaceFile(
                    document = document,
                    onOpen = { onOpenRecent(document) },
                    onRemove = { onRemoveRecent(document) }
                )
            }
        }
        item {
            Text("Explore FORMA", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                ModuleShortcut("Docs", "Create and edit text documents", "Plain-text prototype") {
                    onCreateNote()
                }
                ModuleShortcut("Sheets", "Work with tabular data", "CSV editor prototype") {
                    onOpenDocument()
                }
                ModuleShortcut("Slides", "Build a presentation outline", "Starter prototype") {
                    onCreatePresentation()
                }
                ModuleShortcut("PDF", "Read PDF documents", "Read-only prototype") {
                    onOpenDocument()
                }
            }
        }
        item {
            Text(
                "FORMA is local-first. You choose where your files are stored; this workspace does not upload your documents.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 20.dp)
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(104.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecentWorkspaceFile(
    document: RecentDocument,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(document.displayName, style = MaterialTheme.typography.titleSmall)
                Text(
                    "Stored in your selected location",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onRemove) { Text("Remove") }
        }
    }
}

@Composable
private fun ModuleShortcut(
    name: String,
    description: String,
    status: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall)
            Text(
                status,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
