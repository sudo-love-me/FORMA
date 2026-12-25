package org.forma.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FormaWorkspace()
                }
            }
        }
    }
}

private enum class WorkspaceTab(val label: String) {
    HOME("Home"),
    FILES("Files"),
    SETTINGS("Settings")
}

private data class FormaModule(
    val name: String,
    val description: String,
    val status: String
)

private val plannedModules = listOf(
    FormaModule("Docs", "Write and edit documents", "Planned"),
    FormaModule("Sheets", "Work with tables and data", "Planned"),
    FormaModule("Slides", "Create presentations", "Planned"),
    FormaModule("PDF", "Read and work with PDF files", "Reader in development"),
    FormaModule("Image Studio", "Edit raster images", "Planned"),
    FormaModule("Vector Studio", "Create and edit vector artwork", "Planned")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormaWorkspace() {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(WorkspaceTab.HOME) }
    var recentDocuments by remember { mutableStateOf(RecentDocumentStore.load(context)) }
    val selectedDocument = recentDocuments.firstOrNull()?.displayName

    val openDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            recentDocuments = RecentDocumentStore.remember(context, uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("FORMA")
                        Text(
                            "One workspace. Every format.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                WorkspaceTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {},
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            WorkspaceTab.HOME -> HomeContent(
                modifier = Modifier.padding(padding),
                selectedDocument = selectedDocument,
                onOpenDocument = { openDocument.launch(arrayOf("*/*")) }
            )
            WorkspaceTab.FILES -> FilesContent(
                modifier = Modifier.padding(padding),
                recentDocuments = recentDocuments,
                onOpenDocument = { openDocument.launch(arrayOf("*/*")) }
            )
            WorkspaceTab.SETTINGS -> SettingsContent(
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun HomeContent(
    modifier: Modifier = Modifier,
    selectedDocument: String?,
    onOpenDocument: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Your creative workspace", style = MaterialTheme.typography.headlineMedium)
            Text(
                "A local-first home for documents, PDFs, and creative work.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Button(onClick = onOpenDocument, modifier = Modifier.fillMaxWidth()) {
                Text("Open a file")
            }
        }
        if (selectedDocument != null) {
            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Recently opened", style = MaterialTheme.typography.titleMedium)
                        Text(selectedDocument, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            Text("Your tools", style = MaterialTheme.typography.titleLarge)
        }
        items(plannedModules) { module ->
            ModuleCard(module)
        }
    }
}

@Composable
private fun FilesContent(
    modifier: Modifier = Modifier,
    recentDocuments: List<RecentDocument>,
    onOpenDocument: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Files", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Choose a document from your device or a connected document provider.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onOpenDocument) {
            Text("Browse files")
        }
        Text("Recent files", style = MaterialTheme.typography.titleLarge)
        if (recentDocuments.isEmpty()) {
            Text("Files you open will appear here.")
        } else {
            recentDocuments.forEach { document ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(document.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Access granted by your file provider",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Text("FORMA is being built as an offline-first, user-controlled workspace.")
        Text("Privacy and local file control are core project principles.")
        Text("More settings will be added as the application foundation develops.")
    }
}

@Composable
private fun ModuleCard(module: FormaModule) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(module.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    module.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                module.status,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
