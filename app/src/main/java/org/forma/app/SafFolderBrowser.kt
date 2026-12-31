package org.forma.app

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun SafFolderBrowser(
    context: Context,
    treeUri: Uri,
    onChooseAnotherFolder: () -> Unit,
    onRemoveFolder: () -> Unit,
    onOpenFile: (Uri, String, String) -> Unit
) {
    val motionEnabled = rememberFormaMotionEnabled()
    val pathStack = remember(treeUri.toString()) {
        mutableStateListOf(FormaSafFiles.rootDocumentUri(treeUri).toString())
    }
    val pathLabels = remember(treeUri.toString()) {
        mutableStateListOf("Selected folder")
    }
    val currentDocumentUri = Uri.parse(pathStack.last())
    var entries by remember(treeUri.toString(), currentDocumentUri.toString()) {
        mutableStateOf<List<FormaSafEntry>>(emptyList())
    }
    var loading by remember(treeUri.toString(), currentDocumentUri.toString()) {
        mutableStateOf(true)
    }
    var errorMessage by remember(treeUri.toString(), currentDocumentUri.toString()) {
        mutableStateOf<String?>(null)
    }

    BackHandler(enabled = pathStack.size > 1) {
        if (pathStack.size > 1) {
            pathStack.removeAt(pathStack.lastIndex)
            pathLabels.removeAt(pathLabels.lastIndex)
        }
    }

    LaunchedEffect(treeUri, currentDocumentUri) {
        loading = true
        errorMessage = null
        try {
            entries = withContext(Dispatchers.IO) {
                FormaSafFiles.listChildren(context, treeUri, currentDocumentUri)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            entries = emptyList()
            errorMessage = failure.message ?: "FORMA could not read this folder."
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = pathLabels.last(),
                    transitionSpec = {
                        if (motionEnabled) {
                            fadeIn(tween(FormaMotionPolicy.SHORT_DURATION_MS)) togetherWith
                                fadeOut(tween(FormaMotionPolicy.MICRO_DURATION_MS))
                        } else {
                            EnterTransition.None togetherWith ExitTransition.None
                        }
                    },
                    label = "saf-folder-path-title"
                ) { folderName ->
                    Text(folderName, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    "${pathStack.size - 1} folder levels deep",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (pathStack.size > 1) {
                Button(onClick = {
                    pathStack.removeAt(pathStack.lastIndex)
                    pathLabels.removeAt(pathLabels.lastIndex)
                }) {
                    Text("Up")
                }
            }
            Button(onClick = onChooseAnotherFolder) { Text("Change") }
            Button(onClick = onRemoveFolder) { Text("Remove") }
        }

        when {
            loading -> CircularProgressIndicator()
            errorMessage != null -> Text(
                errorMessage.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
            entries.isEmpty() -> Text(
                "This folder is empty.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(entries, key = { it.uri.toString() }) { entry ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (entry.isDirectory) {
                                    if (pathStack.size < 64) {
                                        pathStack.add(entry.uri.toString())
                                        pathLabels.add(entry.name)
                                    }
                                } else {
                                    onOpenFile(entry.uri, entry.name, entry.mimeType)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(entry.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (entry.isDirectory) "Folder" else entry.mimeType.ifBlank { "File" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
