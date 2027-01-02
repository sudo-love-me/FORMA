package org.forma.app

import androidx.activity.ComponentActivity
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

private data class FormaSlide(val title: String, val body: String)

@Composable
fun PresentationEditorScreen(onClose: () -> Unit, onSave: (String) -> Unit) {
    val motionEnabled = rememberFormaMotionEnabled()
    val context = LocalContext.current
    val draftScope = rememberCoroutineScope()
    var recoveredSlides by remember { mutableStateOf<List<FormaSlide>?>(null) }
    var recoveryLoaded by remember { mutableStateOf(false) }
    var slides by remember {
        mutableStateOf(listOf(FormaSlide("Presentation title", "Add your first slide content here.")))
    }
    var selectedIndex by remember { mutableStateOf(0) }
    var hasStartedPresentation by remember { mutableStateOf(false) }
    var recoveryUnavailable by remember { mutableStateOf(false) }
    var shouldPersistDraft by remember { mutableStateOf(true) }
    var draftActionError by remember { mutableStateOf<String?>(null) }
    var previewTemplate by remember { mutableStateOf<PresentationTemplate?>(null) }

    LaunchedEffect(context) {
        val storedDraftExists = try {
            EditorDraftStore.hasPresentationDraftAsync(context)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            recoveryUnavailable = true
            recoveryLoaded = true
            draftActionError = "FORMA could not verify the saved presentation. No new draft will be created."
            return@LaunchedEffect
        }
        try {
            val recovered = EditorDraftStore.loadPresentationAsync(context)
                ?.let(PresentationDraftCodec::decode)
                ?.map { FormaSlide(it.first, it.second) }
                ?.takeIf { it.isNotEmpty() }
            recoveredSlides = recovered
            if (recovered != null) {
                slides = recovered
                hasStartedPresentation = true
            } else if (storedDraftExists) {
                recoveryUnavailable = true
                draftActionError = "FORMA found a saved presentation but could not safely recover it. The saved data has not been replaced."
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            recoveryUnavailable = storedDraftExists
            draftActionError = if (storedDraftExists) {
                "FORMA could not decrypt or validate the saved presentation. The saved data has not been replaced."
            } else {
                "FORMA could not load presentation recovery state."
            }
        } finally {
            recoveryLoaded = true
        }
    }

    val current = slides[selectedIndex]

    LaunchedEffect(slides, shouldPersistDraft, hasStartedPresentation, recoveryLoaded, recoveryUnavailable) {
        if (shouldPersistDraft && hasStartedPresentation && recoveryLoaded && !recoveryUnavailable) {
            delay(400)
            val saved = EditorDraftStore.savePresentationAsync(
                context,
                PresentationDraftCodec.encode(slides.map { it.title to it.body })
            )
            draftActionError = if (saved) null else {
                "FORMA could not securely save the recovery draft. Your previous saved draft was retained."
            }
        }
    }

    val lifecycle = (context as? ComponentActivity)?.lifecycle
    val latestSlides by rememberUpdatedState(slides)
    val latestShouldPersist by rememberUpdatedState(shouldPersistDraft)
    val latestHasStartedPresentation by rememberUpdatedState(hasStartedPresentation)
    val latestRecoveryUnavailable by rememberUpdatedState(recoveryUnavailable)
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (
                event == Lifecycle.Event.ON_STOP &&
                latestShouldPersist &&
                latestHasStartedPresentation &&
                !latestRecoveryUnavailable
            ) {
                draftScope.launch {
                    if (latestShouldPersist && latestHasStartedPresentation && !latestRecoveryUnavailable) {
                        val saved = EditorDraftStore.savePresentationAsync(
                            context,
                            PresentationDraftCodec.encode(latestSlides.map { it.title to it.body })
                        )
                        if (!saved) {
                            draftActionError = "FORMA could not securely save the recovery draft. Your previous saved draft was retained."
                        }
                    }
                }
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
                    draftScope.launch {
                        try {
                            val retry = EditorDraftStore.loadPresentationAsync(context)
                                ?.let(PresentationDraftCodec::decode)
                                ?.map { FormaSlide(it.first, it.second) }
                                ?.takeIf { it.isNotEmpty() }
                            if (retry != null) {
                                slides = retry
                                recoveredSlides = retry
                                selectedIndex = 0
                                hasStartedPresentation = true
                                recoveryUnavailable = false
                                draftActionError = null
                            } else {
                                draftActionError = "The saved presentation is still unavailable. No data was changed."
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            draftActionError = "FORMA still cannot recover the saved presentation. No data was changed."
                        }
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
        androidx.compose.animation.AnimatedVisibility(
            visible = true,
            enter = if (motionEnabled) {
                androidx.compose.animation.fadeIn(
                    animationSpec = androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                ) + androidx.compose.animation.scaleIn(
                    initialScale = 0.98f,
                    animationSpec = androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                )
            } else {
                androidx.compose.animation.EnterTransition.None
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Slides studio", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Plan, shape and refine your ideas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onClose
                ) {
                    Text("Close")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormaSvgIcon(
                            "edit_document",
                            "Create presentation",
                            Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Start with your own story",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        "Build a presentation one slide at a time. Add titles, organise your key points and preview the structure as you work.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { hasStartedPresentation = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FormaSvgIcon(
                            "add",
                            null,
                            Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Text("  Start blank presentation")
                    }
                }
            }

            val featuredTemplate = PresentationTemplates.all.first()
            FormaSlidePreview(
                title = featuredTemplate.slides.first().title,
                body = featuredTemplate.slides.first().body,
                index = 0,
                count = featuredTemplate.slides.size
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Start with a template", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Choose a structure, preview it, then make it your own.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PresentationTemplates.all.forEach { template ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FormaSvgIcon(
                                    "description",
                                    "Presentation template",
                                    Modifier.size(22.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    template.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                "${template.slides.size} slides",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            template.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { previewTemplate = template }) {
                                Text("Preview")
                            }
                            Button(onClick = {
                                slides = template.slides.map { FormaSlide(it.title, it.body) }
                                selectedIndex = 0
                                hasStartedPresentation = true
                            }) {
                                Text("Use template")
                            }
                        }
                    }
                }
            }

                Text(
                    "Slides are editable text outlines. Export currently creates Markdown files, not PowerPoint (.pptx) files.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
                TextButton(onClick = {
                    if (!hasStartedPresentation) {
                        onClose()
                    } else {
                        draftScope.launch {
                            val saved = EditorDraftStore.savePresentationAsync(
                                context,
                                PresentationDraftCodec.encode(slides.map { it.title to it.body })
                            )
                            if (saved) {
                                onClose()
                            } else {
                                draftActionError = "FORMA could not securely save the recovery draft. Your presentation remains open."
                            }
                        }
                    }
                }) { Text("Close") }
            }
            if (recoveredSlides != null) {
                Text(
                    "Recovered your unsaved presentation from this device.",
                    color = MaterialTheme.colorScheme.primary
                )
            }
            androidx.compose.animation.AnimatedContent(
                targetState = selectedIndex,
                transitionSpec = {
                    if (motionEnabled) {
                        val movingForward = targetState > initialState
                        val enter = androidx.compose.animation.fadeIn(
                            animationSpec = androidx.compose.animation.core.tween(
                                FormaMotionPolicy.SHORT_DURATION_MS
                            )
                        ) + androidx.compose.animation.slideInHorizontally(
                            animationSpec = androidx.compose.animation.core.tween(
                                FormaMotionPolicy.SHORT_DURATION_MS
                            )
                        ) { width -> if (movingForward) width / 8 else -width / 8 }
                        val exit = androidx.compose.animation.fadeOut(
                            animationSpec = androidx.compose.animation.core.tween(
                                FormaMotionPolicy.MICRO_DURATION_MS
                            )
                        ) + androidx.compose.animation.slideOutHorizontally(
                            animationSpec = androidx.compose.animation.core.tween(
                                FormaMotionPolicy.MICRO_DURATION_MS
                            )
                        ) { width -> if (movingForward) -width / 8 else width / 8 }
                        enter togetherWith exit
                    } else {
                        androidx.compose.animation.EnterTransition.None togetherWith
                            androidx.compose.animation.ExitTransition.None
                    }
                },
                label = "slides-selected-preview"
            ) { previewIndex ->
                val previewSlide = slides.getOrNull(previewIndex) ?: current
                FormaSlidePreview(
                    title = previewSlide.title,
                    body = previewSlide.body,
                    index = previewIndex.coerceIn(0, slides.lastIndex),
                    count = slides.size
                )
            }
            draftActionError?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
            }
            Text(
                "Create a simple local slide outline. Drafts recover on this device; export is Markdown, not PowerPoint.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text("Edit slide", style = MaterialTheme.typography.titleMedium)
                androidx.compose.animation.AnimatedContent(
                    targetState = selectedIndex to slides.size,
                    transitionSpec = {
                        if (motionEnabled) {
                            androidx.compose.animation.fadeIn(
                                animationSpec = androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                            ) + androidx.compose.animation.slideInVertically(
                                animationSpec = androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                            ) { it / 6 } togetherWith
                                androidx.compose.animation.fadeOut(
                                    animationSpec = androidx.compose.animation.core.tween(FormaMotionPolicy.MICRO_DURATION_MS)
                                )
                        } else {
                            androidx.compose.animation.EnterTransition.None togetherWith
                                androidx.compose.animation.ExitTransition.None
                        }
                    },
                    label = "slides-selection-counter"
                ) { (index, count) ->
                    Text(
                        "${index + 1} / $count",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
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
                    draftActionError = null
                    draftScope.launch {
                        val cleared = EditorDraftStore.clearPresentationAsync(context)
                        if (cleared) {
                            onClose()
                        } else {
                            shouldPersistDraft = true
                            draftActionError = "FORMA could not securely clear this draft. Your content has been retained; try again."
                        }
                    }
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
