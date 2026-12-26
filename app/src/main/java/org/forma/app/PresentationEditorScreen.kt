package org.forma.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class FormaSlide(val title: String, val body: String)

@Composable
fun PresentationEditorScreen(onClose: () -> Unit, onSave: (String) -> Unit) {
    val context = LocalContext.current
    val recoveredSlides = remember {
        runCatching {
            EditorDraftStore.loadPresentation(context)?.let(PresentationDraftCodec::decode)
                ?.map { FormaSlide(it.first, it.second) }
                ?.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }
    var slides by remember {
        mutableStateOf(recoveredSlides ?: listOf(FormaSlide("Presentation title", "Add your first slide content here.")))
    }
    var selectedIndex by remember { mutableStateOf(0) }
    var hasStartedPresentation by remember { mutableStateOf(recoveredSlides != null) }
    var shouldPersistDraft by remember { mutableStateOf(true) }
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
            if (event == Lifecycle.Event.ON_STOP && latestShouldPersist && latestHasStartedPresentation) {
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
        slides = slides.toMutableList().also { it[selectedIndex] = FormaSlide(title, body) }
    }

    if (!hasStartedPresentation) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Start a presentation", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Choose a sample to explore, or start with a blank outline. Samples are examples; selecting one creates a separate editable draft.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = { hasStartedPresentation = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Start blank presentation") }
            Text("Sample templates", style = MaterialTheme.typography.titleMedium)
            PresentationTemplates.all.forEach { template ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(template.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        template.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            slides = template.slides.map { FormaSlide(it.title, it.body) }
                            selectedIndex = 0
                            hasStartedPresentation = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Use sample") }
                }
            }
        }
    } else {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Slides", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onClose) { Text("Close") }
        }
        if (recoveredSlides != null) {
            Text("Recovered your unsaved presentation from this device.", color = MaterialTheme.colorScheme.primary)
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
            Button(onClick = { selectedIndex = (selectedIndex - 1).coerceAtLeast(0) }, enabled = selectedIndex > 0) {
                Text("Previous")
            }
            Button(onClick = { selectedIndex = (selectedIndex + 1).coerceAtMost(slides.lastIndex) }, enabled = selectedIndex < slides.lastIndex) {
                Text("Next")
            }
            Button(onClick = {
                if (slides.size < 100) {
                    slides = slides + FormaSlide("New slide", "")
                    selectedIndex = slides.lastIndex
                }
            }, enabled = slides.size < 100) { Text("Add slide") }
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
}
