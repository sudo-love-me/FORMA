package org.forma.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable

/**
 * A compact creation hub for workflows that FORMA currently supports.
 * Labels intentionally describe the actual prototype output formats.
 */
@Composable
internal fun CreateCentreScreen(
    modifier: Modifier = Modifier,
    onCreateNote: () -> Unit,
    onCreatePresentation: () -> Unit,
    onOpenFile: () -> Unit,
    onBrowseRecent: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("Create", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Start something new or continue with a file you already have.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Text("Start from scratch", style = MaterialTheme.typography.titleLarge)
        }
        item {
            CreationActionCard(
                title = "Text note",
                description = "Write and save a plain-text document.",
                detail = "Available now · .txt",
                onClick = onCreateNote
            )
        }
        item {
            CreationActionCard(
                title = "Presentation outline",
                description = "Build a slide-by-slide outline and export it as Markdown.",
                detail = "Starter workflow · .md",
                onClick = onCreatePresentation
            )
        }
        item {
            Text("Open and continue", style = MaterialTheme.typography.titleLarge)
        }
        item {
            CreationActionCard(
                title = "Open a file",
                description = "Choose a document using Android's file picker.",
                detail = "You choose the file and its location.",
                onClick = onOpenFile
            )
        }
        item {
            CreationActionCard(
                title = "Recent files",
                description = "Return to a document you've opened before.",
                detail = "Browse your FORMA recent list.",
                onClick = onBrowseRecent
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("More formats are in development", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Full DOCX, XLSX and PPTX creation and editing are not available yet. FORMA will only label a format as supported when its workflow is implemented and tested.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CreationActionCard(
    title: String,
    description: String,
    detail: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium)
            Text(
                detail,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
