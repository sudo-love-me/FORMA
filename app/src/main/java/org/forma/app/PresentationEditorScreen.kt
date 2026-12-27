package org.forma.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class FormaSlide(val title: String, val body: String)

@Composable
fun PresentationEditorScreen(onClose: () -> Unit, onSave: (String) -> Unit) {
    val context = LocalContext.current
    val draftScope = rememberCoroutineScope()
    var recoveredSlides by remember { mutableStateOf<List<FormaSlide>?>(null) }
    var recoveryLoaded by remember { mutableStateOf(false) }
    var slides by remember {
        mutableStateOf(listOf(FormaSlide("Presentation title", "Add your first slide content here.")))
    }
    var selectedIndex by remember { mutableStateOf(0) }
    var shouldPersistDraft by remember { mutableStateOf(true) }
    var draftActionError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(context) {
        val recovered = runCatching {
            EditorDraftStore.loadPresentationAsync(context)?.let(PresentationDraftCodec::decode)
                ?.map { FormaSlide(it.first, it.second) }
                ?.takeIf { it.isNotEmpty() }
        }.getOrNull()
        recoveredSlides = recovered
        if (recovered != null) slides = recovered
        recoveryLoaded = true
    }

    val current = slides[selectedIndex]

    LaunchedEffect(slides, shouldPersistDraft, recoveryLoaded) {
        if (shouldPersistDraft && recoveryLoaded) {
            delay(400)
            EditorDraftStore.savePresentationAsync(
                context,
                PresentationDraftCodec.encode(slides.map { it.title to it.body })
            )
        }
    }

    val lifecycle = (context as? ComponentActivity)?.lifecycle
    val latestSlides by rememberUpdatedState(slides)
    val latestShouldPersist by rememberUpdatedState(shouldPersistDraft)
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && latestShouldPersist) {
                draftScope.launch {
                    EditorDraftStore.savePresentationAsync(
                        context,
                        PresentationDraftCodec.encode(latestSlides.map { it.title to it.body })
                    )
                }
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    fun updateSlide(title: String = current.title, body: String = current.body) {
        slides = slides.toMutableList().also { it[selectedIndex] = FormaSlide(title, body) }
    }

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
        draftActionError?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }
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
                draftActionError = null
                draftScope.launch {
                    val cleared = EditorDraftStore.clearPresentationAsync(context)
                    if (cleared) {
                        onClose()
                    } else {
                        // Keep the editor open and resume autosave when secure deletion fails.
                        shouldPersistDraft = true
                        draftActionError = "FORMA could not securely clear this draft. Your content has been retained; try again."
                    }
                }
            }) { Text("Discard draft") }
        }
    }
}
