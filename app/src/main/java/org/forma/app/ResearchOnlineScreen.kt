package org.forma.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
internal fun ResearchOnlineScreen(
    pendingShare: ResearchShareDraft?,
    onShareHandled: () -> Unit,
    onOpenSearchApp: (String) -> Boolean,
    onClose: () -> Unit
) {
    var queryText by remember { mutableStateOf("") }
    var pastedText by remember { mutableStateOf("") }
    var pendingPreview by remember { mutableStateOf<ResearchShareDraft?>(null) }
    var sources by remember { mutableStateOf<List<ResearchSource>>(emptyList()) }
    var showQueryConfirmation by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pendingShare) {
        if (pendingShare != null) {
            pendingPreview = pendingShare
            onShareHandled()
        }
    }

    fun prepareQueryConfirmation() {
        val normalized = queryText.trim()
        try {
            ResearchQuery(normalized)
            showQueryConfirmation = true
            statusMessage = null
        } catch (failure: IllegalArgumentException) {
            statusMessage = failure.message ?: "Enter a valid research query."
        }
    }

    fun addPreviewToInbox(draft: ResearchShareDraft) {
        try {
            val source = ResearchSourceFactory.fromExplicitShare(
                draft = draft,
                receivedAtEpochMillis = System.currentTimeMillis()
            )
            if (sources.size >= MAX_VISIBLE_RESEARCH_SOURCES) {
                statusMessage = "The session inbox is full. Remove a source before adding another."
                return
            }
            sources = sources + source
            pendingPreview = null
            pastedText = ""
            statusMessage = "Source added to this session's inbox."
        } catch (failure: IllegalArgumentException) {
            statusMessage = failure.message ?: "The shared source could not be accepted."
        }
    }

    if (showQueryConfirmation) {
        AlertDialog(
            onDismissRequest = { showQueryConfirmation = false },
            title = { Text("Review online search") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This exact query will be handed to an app you choose. FORMA will not fetch pages or send documents.")
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            queryText.trim(),
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showQueryConfirmation = false
                    val opened = onOpenSearchApp(queryText.trim())
                    statusMessage = if (opened) {
                        "Search handed off. Review results in the app you selected."
                    } else {
                        "No compatible search app is available on this device."
                    }
                }) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showQueryConfirmation = false }) { Text("Cancel") }
            }
        )
    }

    pendingPreview?.let { draft ->
        AlertDialog(
            onDismissRequest = { pendingPreview = null },
            title = { Text(if (draft.title.isBlank()) "Review shared source" else draft.title) },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Review this user-shared text before adding it. FORMA will not open or fetch the URL.")
                    Text(draft.text, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { addPreviewToInbox(draft) }) { Text("Add to inbox") }
            },
            dismissButton = {
                TextButton(onClick = { pendingPreview = null }) { Text("Discard") }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Research Online", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Use an external search app, then share selected sources back to FORMA.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onClose) { Text("Close") }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Search the web", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = queryText,
                    onValueChange = {
                        queryText = it.take(ResearchQuery.MAX_QUERY_CHARS + 1)
                        statusMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Research question") },
                    placeholder = { Text("What would you like to find out?") },
                    minLines = 2,
                    maxLines = 4,
                    supportingText = {
                        Text("${queryText.length}/${ResearchQuery.MAX_QUERY_CHARS} characters")
                    }
                )
                Button(
                    onClick = { prepareQueryConfirmation() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = queryText.isNotBlank()
                ) { Text("Review search query") }
                Text(
                    "Your query is sent only after you confirm and choose an installed search app. Do not include private document text or personal information.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Add a source", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Use Android's Share action in your browser and select FORMA, or paste selected text below. Shared content is untrusted and must be reviewed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pastedText,
                    onValueChange = {
                        pastedText = it.take(ResearchSourceValidator.MAX_EXCERPT_CHARS + 1)
                        statusMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Paste selected text or an HTTPS link") },
                    minLines = 3,
                    maxLines = 6,
                    supportingText = {
                        Text("${pastedText.length}/${ResearchSourceValidator.MAX_EXCERPT_CHARS} characters")
                    }
                )
                OutlinedButton(
                    onClick = {
                        try {
                            val draft = ResearchShareDraft(pastedText, origin = ResearchSourceOrigin.USER_PASTE)
                            pendingPreview = draft
                            statusMessage = null
                        } catch (failure: IllegalArgumentException) {
                            statusMessage = failure.message ?: "Enter valid source text."
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = pastedText.isNotBlank()
                ) { Text("Preview pasted source") }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Source inbox", style = MaterialTheme.typography.titleLarge)
                Text("${sources.size}/$MAX_VISIBLE_RESEARCH_SOURCES", style = MaterialTheme.typography.labelMedium)
            }
            if (sources.isEmpty()) {
                Text(
                    "No sources added yet. Shared or pasted sources appear here after you review and confirm them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                sources.forEach { source ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                source.title.ifBlank { source.url ?: "Shared text source" },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (source.url != null) source.url else source.excerpt,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Untrusted source • Session only",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = {
                                sources = sources.filterNot { it.id == source.id }
                                statusMessage = "Source removed from this session's inbox."
                            }) { Text("Remove source") }
                        }
                    }
                }
            }
        }

        statusMessage?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
    }
}

private const val MAX_VISIBLE_RESEARCH_SOURCES = 20
