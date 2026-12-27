package org.forma.app

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

private data class FormaSlide(val title: String, val body: String)

@Composable
fun PresentationEditorScreen(onClose: () -> Unit, onSave: (String) -> Unit) {
    val context = LocalContext.current
    val recoveredSlides = remember {
        runCatching {
            EditorDraftStore.loadPresentation(context)
                ?.let(PresentationDraftCodec::decode)
                ?.map { FormaSlide(it.first, it.second) }
                ?.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }
    val storedPresentationDraftExists = remember {
        EditorDraftStore.hasPresentationDraft(context)
    }
    var slides by remember {
        mutableStateOf(
            recoveredSlides
                ?: listOf(FormaSlide("Presentation title", "Add your first slide content here."))
        )
    }
    var selectedIndex by remember { mutableStateOf(0) }
    var hasStartedPresentation by remember { mutableStateOf(recoveredSlides != null) }
    var recoveryUnavailable by remember {
        mutableStateOf(storedPresentationDraftExists && recoveredSlides == null)
    }
    var shouldPersistDraft by remember { mutableStateOf(true) }
    var previewTemplate by remember { mutableStateOf<PresentationTemplate?>(null) }
    val current = slides[selectedIndex]

    LaunchedEffect(slides, shouldPersistDraft, hasStartedPresentation) {
        if (shouldPersistDraft && hasStartedPresentation) {
            delay(400)
            EditorDraftStore.savePresentation(
                context,
                PresentationDraftCodec.encode(slides.map { it.title to it.body })
            )
        }
    }

    val lifecycle = (context as? ComponentActivity)?.lifecycle
    val latestSlides by rememberUpdatedState(slides)
    val latestShouldPersist by rememberUpdatedState(shouldPersistDraft)
    val latestHasStartedPresentation by rememberUpdatedState(hasStartedPresentation)
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (
                event == Lifecycle.Event.ON_STOP &&
                latestShouldPersist &&
                latestHasStartedPresentation
            ) {
                EditorDraftStore.savePresentation(
                    context,
                    PresentationDraftCodec.encode(latestSlides.map { it.title to it.body })
                )
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    fun updateSlide(title: String = current.title, body: String = current.body) {
        val safeTitle = title.take(PresentationDraftCodec.MAX_SLIDE_TEXT_CHARS)
        val safeBody = body.take(PresentationDraftCodec.MAX_SLIDE_TEXT_CHARS)
        slides = slides.toMutableList().also {
            it[selectedIndex] = FormaSlide(safeTitle, safeBody)
        }
    }

    if (recoveryUnavailable) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Saved presentation needs recovery", style = MaterialTheme.typography.headlineSmall)
            Text(
                "FORMA found an encrypted presentation draft but could not open it. The saved data has not been replaced. Close and retry after unlocking the device or resolving its secure-storage issue.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = {
                    val retry = runCatching {
                        EditorDraftStore.loadPresentation(context)
                            ?.let(PresentationDraftCodec::decode)
                            ?.map { FormaSlide(it.first, it.second) }
                            ?.takeIf { it.isNotEmpty() }
                    }.getOrNull()
                    if (retry != null) {
                        slides = retry
                        selectedIndex = 0
                        hasStartedPresentation = true
                        recoveryUnavailable = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Retry recovery")
            }
            TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                Text("Close without changing the draft")
            }
        }
    } else if (!hasStartedPresentation) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Start a presentation", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Choose a sample to preview, or start with a blank outline. Samples are examples; using one creates a separate editable draft.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = { hasStartedPresentation = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start blank presentation")
            }
            Text("Sample templates", style = MaterialTheme.typography.titleMedium)
            PresentationTemplates.all.forEach { template ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(template.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            template.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "${template.slides.size} slides · Text outline · Markdown export",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { previewTemplate = template }) {
                                Text("Preview")
                            }
                            Button(onClick = {
                                slides = template.slides.map { FormaSlide(it.title, it.body) }
                                selectedIndex = 0
                                hasStartedPresentation = true
                            }) {
                                Text("Use sample")
                            }
                        }
                    }
                }
            }
            Text(
                "These samples create editable text outlines. FORMA currently exports Markdown, not PowerPoint files.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Slides", style = MaterialTheme.typography.headlineSmall)
                TextButton(onClick = onClose) { Text("Close") }
            }
            if (recoveredSlides != null) {
                Text(
                    "Recovered your unsaved presentation from this device.",
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                "Create a simple local slide outline. Drafts recover on this device; export is Markdown, not PowerPoint.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Slide ${selectedIndex + 1} of ${slides.size}")
            OutlinedTextField(
                value = current.title,
                onValueChange = { updateSlide(title = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Slide title") },
                singleLine = true
            )
            OutlinedTextField(
                value = current.body,
                onValueChange = { updateSlide(body = it) },
                modifier = Modifier.fillMaxWidth().weight(1f),
                label = { Text("Slide content") },
                minLines = 8
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { selectedIndex = (selectedIndex - 1).coerceAtLeast(0) },
                    enabled = selectedIndex > 0
                ) { Text("Previous") }
                Button(
                    onClick = { selectedIndex = (selectedIndex + 1).coerceAtMost(slides.lastIndex) },
                    enabled = selectedIndex < slides.lastIndex
                ) { Text("Next") }
                Button(
                    onClick = {
                        if (slides.size < PresentationDraftCodec.MAX_SLIDES) {
                            slides = slides + FormaSlide("New slide", "")
                            selectedIndex = slides.lastIndex
                        }
                    },
                    enabled = slides.size < PresentationDraftCodec.MAX_SLIDES
                ) { Text("Add slide") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (slides.size > 1) {
                            slides = slides.filterIndexed { index, _ -> index != selectedIndex }
                            selectedIndex = selectedIndex.coerceAtMost(slides.lastIndex)
                        }
                    },
                    enabled = slides.size > 1
                ) { Text("Delete slide") }
                Button(onClick = {
                    val markdown = slides.mapIndexed { index, slide ->
                        "# ${slide.title.ifBlank { "Slide ${index + 1}" }}\n\n${slide.body}"
                    }.joinToString("\n\n---\n\n")
                    onSave("# Presentation\n\n$markdown\n")
                }) { Text("Export Markdown") }
                Button(onClick = {
                    shouldPersistDraft = false
                    EditorDraftStore.clearPresentation(context)
                    onClose()
                }) { Text("Discard draft") }
            }
        }
    }

    previewTemplate?.let { template ->
        AlertDialog(
            onDismissRequest = { previewTemplate = null },
            title = { Text(template.title) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(template.description, style = MaterialTheme.typography.bodyMedium)
                    template.slides.forEachIndexed { index, slide ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Slide ${index + 1}: ${slide.title}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                slide.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        "Using this sample creates a new editable draft. It does not replace an existing presentation.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    slides = template.slides.map { FormaSlide(it.title, it.body) }
                    selectedIndex = 0
                    hasStartedPresentation = true
                    previewTemplate = null
                }) {
                    Text("Use this sample")
                }
            },
            dismissButton = {
                TextButton(onClick = { previewTemplate = null }) {
                    Text("Back")
                }
            }
        )
    }
}
