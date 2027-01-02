package org.forma.app

import android.content.Context
import androidx.compose.animation.togetherWith
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.nio.charset.CodingErrorAction
import java.util.Base64
import java.util.UUID

internal data class StudyFlashcard(
    val id: String,
    val prompt: String,
    val answer: String,
    val leitnerBox: Int = 1,
    val dueEpochDay: Long = 0L,
    val lastReviewedEpochDay: Long? = null,
    val reviewCount: Int = 0,
    val correctCount: Int = 0
)
internal data class StudySet(
    val id: String,
    val title: String,
    val notes: String,
    val flashcards: List<StudyFlashcard>,
    val feynmanExplanation: String = "",
    val conceptMap: String = ""
)

internal data class StudyFlashcardDraft(
    val ownerStudySetId: String? = null,
    val question: String = "",
    val answer: String = ""
) {
    fun forStudySet(studySetId: String?): StudyFlashcardDraft =
        if (ownerStudySetId == studySetId) this else StudyFlashcardDraft(ownerStudySetId = studySetId)
}

internal object StudySetValidator {
    const val MAX_SETS = 50
    const val MAX_CARDS_PER_SET = 100
    const val MAX_TOTAL_CARDS = 1000
    const val MAX_TITLE_CHARS = 80
    const val MAX_NOTES_CHARS = 10_000
    const val MAX_PROMPT_CHARS = 1_000
    const val MAX_ANSWER_CHARS = 2_000
    const val MAX_FEYNMAN_CHARS = 5_000
    const val MAX_CONCEPT_MAP_CHARS = 10_000
    const val MAX_SERIALIZED_BYTES = 1_500_000

    fun validate(sets: List<StudySet>): List<StudySet> {
        require(sets.size <= MAX_SETS) { "Too many study sets." }
        require(sets.map { it.id }.toSet().size == sets.size) { "Study set identifiers must be unique." }
        var totalCards = 0
        sets.forEach { set ->
            require(isCanonicalId(set.id)) { "Invalid study set identifier." }
            require(set.title == set.title.trim() && set.title.isNotBlank() &&
                set.title.length <= MAX_TITLE_CHARS && set.title.none { it.isISOControl() }
            ) { "Study set title is invalid." }
            require(set.notes.length <= MAX_NOTES_CHARS && !containsUnsupportedControls(set.notes)) {
                "Study notes exceed the supported limit or contain unsupported characters."
            }
            require(set.feynmanExplanation.length <= MAX_FEYNMAN_CHARS && !containsUnsupportedControls(set.feynmanExplanation)) {
                "Feynman explanation is invalid."
            }
            require(set.conceptMap.length <= MAX_CONCEPT_MAP_CHARS && !containsUnsupportedControls(set.conceptMap)) {
                "Concept map is invalid."
            }
            StudyLearningEngine.validateConceptMap(set.conceptMap)
            require(set.flashcards.size <= MAX_CARDS_PER_SET) { "Too many flashcards in one study set." }
            require(set.flashcards.map { it.id }.toSet().size == set.flashcards.size) {
                "Flashcard identifiers must be unique within a study set."
            }
            totalCards = Math.addExact(totalCards, set.flashcards.size)
            set.flashcards.forEach { card ->
                require(isCanonicalId(card.id)) { "Invalid flashcard identifier." }
                require(card.leitnerBox in 1..5) { "Flashcard review box is invalid." }
                require(card.dueEpochDay >= 0L) { "Flashcard due date is invalid." }
                require(card.lastReviewedEpochDay == null || card.lastReviewedEpochDay >= 0L) { "Flashcard review date is invalid." }
                require(card.reviewCount >= 0 && card.correctCount in 0..card.reviewCount) { "Flashcard review counters are invalid." }
                require(
                    if (card.lastReviewedEpochDay == null) card.reviewCount == 0 && card.correctCount == 0
                    else card.reviewCount > 0 && card.dueEpochDay > card.lastReviewedEpochDay
                ) { "Flashcard review history is inconsistent." }
                require(card.prompt == card.prompt.trim() && card.prompt.isNotBlank() &&
                    card.prompt.length <= MAX_PROMPT_CHARS && !containsUnsupportedControls(card.prompt)
                ) { "Flashcard question is invalid." }
                require(card.answer == card.answer.trim() && card.answer.isNotBlank() &&
                    card.answer.length <= MAX_ANSWER_CHARS && !containsUnsupportedControls(card.answer)
                ) { "Flashcard answer is invalid." }
            }
        }
        require(totalCards <= MAX_TOTAL_CARDS) { "Too many flashcards." }
        return sets
    }

    internal fun isCanonicalId(value: String): Boolean =
        try { UUID.fromString(value).toString() == value } catch (_: IllegalArgumentException) { false }

    private fun containsUnsupportedControls(value: String): Boolean =
        value.any { it.isISOControl() && it != '\n' && it != '\r' && it != '\t' }
}

internal object StudySetCodec {
    private const val VERSION = 2
    private const val MAX_ENCODED_CHARS = StudySetValidator.MAX_SERIALIZED_BYTES * 2

    fun encode(sets: List<StudySet>): String {
        StudySetValidator.validate(sets)
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { output ->
            output.writeInt(VERSION)
            output.writeInt(sets.size)
            sets.forEach { set ->
                writeString(output, set.id)
                writeString(output, set.title)
                writeString(output, set.notes)
                writeString(output, set.feynmanExplanation)
                writeString(output, set.conceptMap)
                output.writeInt(set.flashcards.size)
                set.flashcards.forEach { card ->
                    writeString(output, card.id)
                    writeString(output, card.prompt)
                    writeString(output, card.answer)
                    output.writeInt(card.leitnerBox)
                    output.writeLong(card.dueEpochDay)
                    output.writeBoolean(card.lastReviewedEpochDay != null)
                    card.lastReviewedEpochDay?.let(output::writeLong)
                    output.writeInt(card.reviewCount)
                    output.writeInt(card.correctCount)
                }
            }
        }
        val raw = buffer.toByteArray()
        require(raw.size <= StudySetValidator.MAX_SERIALIZED_BYTES) { "Study data exceeds the storage limit." }
        return Base64.getEncoder().encodeToString(raw).also {
            require(it.length <= MAX_ENCODED_CHARS) { "Study data exceeds the encoded storage limit." }
        }
    }

    fun decode(encoded: String): List<StudySet> {
        require(encoded.isNotBlank() && encoded.length <= MAX_ENCODED_CHARS) {
            "Stored study data is empty or oversized."
        }
        val raw = try { Base64.getDecoder().decode(encoded) }
        catch (failure: IllegalArgumentException) {
            throw IllegalArgumentException("Stored study data is malformed.", failure)
        }
        require(raw.isNotEmpty() && raw.size <= StudySetValidator.MAX_SERIALIZED_BYTES) {
            "Stored study data exceeds the supported size."
        }
        try {
            DataInputStream(ByteArrayInputStream(raw)).use { input ->
                val version = input.readInt()
                require(version in 1..VERSION) { "Stored study data version is unsupported." }
                val setCount = input.readInt()
                require(setCount in 0..StudySetValidator.MAX_SETS) { "Stored study set count is invalid." }
                val sets = ArrayList<StudySet>(setCount)
                repeat(setCount) {
                    val id = readString(input, 64)
                    val title = readString(input, StudySetValidator.MAX_TITLE_CHARS * 4)
                    val notes = readString(input, StudySetValidator.MAX_NOTES_CHARS * 4)
                    val feynman = if (version >= 2) readString(input, StudySetValidator.MAX_FEYNMAN_CHARS * 4) else ""
                    val conceptMap = if (version >= 2) readString(input, StudySetValidator.MAX_CONCEPT_MAP_CHARS * 4) else ""
                    val cardCount = input.readInt()
                    require(cardCount in 0..StudySetValidator.MAX_CARDS_PER_SET) {
                        "Stored flashcard count is invalid."
                    }
                    val cards = ArrayList<StudyFlashcard>(cardCount)
                    repeat(cardCount) {
                        val cardId = readString(input, 64)
                        val prompt = readString(input, StudySetValidator.MAX_PROMPT_CHARS * 4)
                        val answer = readString(input, StudySetValidator.MAX_ANSWER_CHARS * 4)
                        cards += if (version >= 2) {
                            val box = input.readInt()
                            val due = input.readLong()
                            val reviewed = if (input.readBoolean()) input.readLong() else null
                            val reviews = input.readInt()
                            val correct = input.readInt()
                            StudyFlashcard(cardId, prompt, answer, box, due, reviewed, reviews, correct)
                        } else StudyFlashcard(cardId, prompt, answer)
                    }
                    sets += StudySet(id, title, notes, cards, feynman, conceptMap)
                }
                require(input.available() == 0) { "Stored study data contains trailing content." }
                return StudySetValidator.validate(sets)
            }
        } catch (failure: IOException) {
            throw IllegalArgumentException("Stored study data is truncated or malformed.", failure)
        }
    }

    private fun writeString(output: DataOutputStream, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        output.writeInt(bytes.size)
        output.write(bytes)
    }

    private fun readString(input: DataInputStream, maximumBytes: Int): String {
        val length = input.readInt()
        require(length in 0..maximumBytes && length <= input.available()) { "Stored study text length is invalid." }
        val bytes = ByteArray(length)
        input.readFully(bytes)
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        return try { decoder.decode(java.nio.ByteBuffer.wrap(bytes)).toString() }
        catch (failure: java.nio.charset.CharacterCodingException) {
            throw IllegalArgumentException("Stored study text is not valid UTF-8.", failure)
        }
    }
}

internal object StudySetStore {
    private const val PREFERENCES = "forma_study_sets"
    private const val STORAGE_KEY = "study_sets_encrypted_v1"

    fun load(context: Context): List<StudySet> {
        val encrypted = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString(STORAGE_KEY, null) ?: return emptyList()
        return StudySetCodec.decode(RecentDocumentCrypto.decrypt(encrypted, STORAGE_KEY))
    }

    fun save(context: Context, sets: List<StudySet>) {
        val encoded = StudySetCodec.encode(sets)
        val encrypted = RecentDocumentCrypto.encrypt(encoded, STORAGE_KEY)
        check(context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
            .putString(STORAGE_KEY, encrypted).commit()) { "Encrypted study data could not be committed." }
    }
}

@Composable
internal fun StudyStudioScreen(onClose: () -> Unit) {
    val motionEnabled = rememberFormaMotionEnabled()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sets by remember { mutableStateOf(emptyList<StudySet>()) }
    var selectedSetId by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isBusy by remember { mutableStateOf(false) }
    var storageAvailable by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var newSetTitle by remember { mutableStateOf("") }
    var notesDraft by remember { mutableStateOf("") }
    var flashcardDraft by remember { mutableStateOf(StudyFlashcardDraft()) }
    var reviewIndex by remember { mutableStateOf(0) }
    var answerVisible by remember { mutableStateOf(false) }
    var showDeleteSetConfirmation by remember { mutableStateOf(false) }
    val selectedSet = sets.firstOrNull { it.id == selectedSetId }

    fun loadStudyLibrary(force: Boolean = false) {
        if (isLoading && !force) return
        isLoading = true
        errorMessage = null
        scope.launch {
            try {
                sets = withContext(Dispatchers.IO) { StudySetStore.load(context) }
                storageAvailable = true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.w("FormaStudyStudio", "Encrypted study storage unavailable: " + failure.javaClass.simpleName)
                storageAvailable = false
                errorMessage = "Secure study storage is unavailable on this device. Your study content was not loaded."
            } finally {
                isLoading = false
            }
        }
    }

    BackHandler(enabled = !isBusy, onBack = onClose)
    LaunchedEffect(Unit) { loadStudyLibrary(force = true) }

    fun persist(updated: List<StudySet>, successMessage: String, afterSave: () -> Unit = {}) {
        if (isBusy) return
        isBusy = true
        status = null
        scope.launch {
            try {
                withContext(Dispatchers.IO) { StudySetStore.save(context, updated) }
                sets = updated
                storageAvailable = true
                errorMessage = null
                status = successMessage
                afterSave()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.w("FormaStudyStudio", "Encrypted study save failed: " + failure.javaClass.simpleName)
                errorMessage = "FORMA could not confirm these changes were saved securely. Check the study library before closing."
            } finally {
                isBusy = false
            }
        }
    }

    if (showDeleteSetConfirmation && selectedSet != null) {
        AlertDialog(
            onDismissRequest = { if (!isBusy) showDeleteSetConfirmation = false },
            title = { Text("Remove study set?") },
            text = {
                Text(
                    "Remove this set, its notes and flashcards from your Study Studio library? " +
                        "FORMA cannot guarantee erasure of older encrypted storage remnants or device backups."
                )
            },
            confirmButton = {
                TextButton(enabled = !isBusy, onClick = {
                    showDeleteSetConfirmation = false
                    persist(sets.filterNot { it.id == selectedSet.id }, "Study set removed from the library.") {
                        selectedSetId = null
                        flashcardDraft = flashcardDraft.forStudySet(null)
                        notesDraft = ""
                    }
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(enabled = !isBusy, onClick = { showDeleteSetConfirmation = false }) { Text("Cancel") }
            }
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        "Study Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Create and review your own study material offline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onClose,
                    enabled = !isBusy,
                    modifier = Modifier.semantics { contentDescription = "Back from Study Studio" }
                ) { Text("← Back") }
            }
            Text(
                "Manual study sets and flashcards only. No AI generation, account, upload or network processing.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isLoading) {
                Text("Opening encrypted study library…")
            } else if (!storageAvailable && errorMessage != null) {
                Text(
                    errorMessage.orEmpty(),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                    color = MaterialTheme.colorScheme.error
                )
                OutlinedButton(onClick = { loadStudyLibrary() }, enabled = !isLoading) {
                    Text("Try secure storage again")
                }
            } else {
                androidx.compose.animation.AnimatedContent(
                    targetState = selectedSet?.id,
                    // Study-set library and detail content can have very different heights.
                    // Keep this switch atomic: overlapping outgoing/incoming content caused
                    // visible text and input-field collisions on compact devices.
                    transitionSpec = {
                        androidx.compose.animation.EnterTransition.None togetherWith
                            androidx.compose.animation.ExitTransition.None
                    },
                    label = "study-set-library-detail",
                    contentAlignment = Alignment.TopStart
                ) { targetSetId ->
                    val displayedSet = sets.firstOrNull { it.id == targetSetId }
                    if (displayedSet == null) {
                        GuidedStudyPathOverview(hasStudySets = sets.isNotEmpty())
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "LEARNING WORKSPACE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("Six ways to study", style = MaterialTheme.typography.titleLarge)
                        Text("Build a study set, then use evidence-based practice methods to strengthen recall and understanding.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val learningMethods = listOf(
                            "01  DUE REVIEW" to "Spaced repetition with scheduled recall.",
                            "02  BLANK PAGE" to "Retrieve what you remember before checking notes.",
                            "03  PRACTICE TEST" to "Mixed questions in a timed self-assessment.",
                            "04  FEYNMAN" to "Explain a concept in plain language.",
                            "05  CONCEPT MAP" to "Make relationships between ideas visible.",
                            "06  FOCUS TIMER" to "Structure focused work and restorative breaks."
                        )
                        learningMethods.forEach { (title, description) ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text("Create or open a study set to activate these methods. Your study library stays encrypted on this device.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text("Your study sets", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = newSetTitle,
                    onValueChange = { newSetTitle = it.take(StudySetValidator.MAX_TITLE_CHARS) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("New study set name") },
                    supportingText = { Text("Up to ${StudySetValidator.MAX_TITLE_CHARS} characters") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Button(
                    enabled = !isBusy && newSetTitle.trim().isNotEmpty() && sets.size < StudySetValidator.MAX_SETS,
                    onClick = {
                        val set = StudySet(UUID.randomUUID().toString(), newSetTitle.trim(), "", emptyList())
                        persist(sets + set, "Study set created and encrypted.") {
                            newSetTitle = ""
                            selectedSetId = set.id
                            flashcardDraft = flashcardDraft.forStudySet(set.id)
                            notesDraft = ""
                            reviewIndex = 0
                        }
                    }
                ) { Text("Create study set") }
                if (sets.isEmpty()) {
                    Text("No study sets yet. Create one to add notes and flashcards.")
                } else {
                    sets.forEach { set ->
                        Card(Modifier.fillMaxWidth().clickable(enabled = !isBusy, role = Role.Button) {
                            selectedSetId = set.id
                            flashcardDraft = flashcardDraft.forStudySet(set.id)
                            notesDraft = set.notes
                            reviewIndex = 0
                            answerVisible = false
                            status = null
                        }) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(set.title, style = MaterialTheme.typography.titleMedium)
                                Text("${set.flashcards.size} flashcards", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                    } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(enabled = !isBusy, onClick = {
                        selectedSetId = null
                        flashcardDraft = flashcardDraft.forStudySet(null)
                        status = null
                    }) { Text("All study sets") }
                    TextButton(enabled = !isBusy, onClick = { showDeleteSetConfirmation = true }) { Text("Delete set") }
                }
                androidx.compose.animation.AnimatedContent(
                    targetState = displayedSet.title,
                    transitionSpec = {
                        if (motionEnabled) {
                            androidx.compose.animation.fadeIn(
                                androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                            ) togetherWith androidx.compose.animation.fadeOut(
                                androidx.compose.animation.core.tween(FormaMotionPolicy.MICRO_DURATION_MS)
                            )
                        } else {
                            androidx.compose.animation.EnterTransition.None togetherWith
                                androidx.compose.animation.ExitTransition.None
                        }
                    },
                    label = "study-set-detail-title"
                ) { title ->
                    Text(title, style = MaterialTheme.typography.titleLarge)
                }
                if (storageAvailable) {
                    StudyLearningWorkspace(
                        selectedSet = displayedSet,
                        allSets = sets,
                        isBusy = isBusy,
                        onPersist = { updated, message, afterSave -> persist(updated, message, afterSave) }
                    )
                }
                Text("Study notes", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = notesDraft,
                    onValueChange = { notesDraft = it.take(StudySetValidator.MAX_NOTES_CHARS) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 8,
                    label = { Text("Write your own notes") },
                    supportingText = { Text("${notesDraft.length}/${StudySetValidator.MAX_NOTES_CHARS}") }
                )
                Button(
                    enabled = !isBusy && notesDraft != displayedSet.notes,
                    onClick = {
                        persist(sets.map { if (it.id == displayedSet.id) it.copy(notes = notesDraft) else it }, "Study notes saved.")
                    }
                ) { Text("Save notes") }
                Spacer(Modifier.height(4.dp))
                Text("Add a flashcard", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = flashcardDraft.question,
                    onValueChange = {
                        flashcardDraft = flashcardDraft.copy(
                            question = it.take(StudySetValidator.MAX_PROMPT_CHARS)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Question or prompt") }
                )
                OutlinedTextField(
                    value = flashcardDraft.answer,
                    onValueChange = {
                        flashcardDraft = flashcardDraft.copy(
                            answer = it.take(StudySetValidator.MAX_ANSWER_CHARS)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 5,
                    label = { Text("Answer") }
                )
                Button(
                    enabled = !isBusy && flashcardDraft.question.trim().isNotEmpty() &&
                        flashcardDraft.answer.trim().isNotEmpty() &&
                        displayedSet.flashcards.size < StudySetValidator.MAX_CARDS_PER_SET,
                    onClick = {
                        val card = StudyFlashcard(
                            UUID.randomUUID().toString(),
                            flashcardDraft.question.trim(),
                            flashcardDraft.answer.trim()
                        )
                        val updated = sets.map { if (it.id == displayedSet.id) it.copy(flashcards = it.flashcards + card) else it }
                        persist(updated, "Flashcard saved and encrypted.") {
                            flashcardDraft = StudyFlashcardDraft(displayedSet.id)
                            reviewIndex = displayedSet.flashcards.size
                            answerVisible = false
                        }
                    }
                ) { Text("Add flashcard") }
                if (displayedSet.flashcards.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Flashcard review", style = MaterialTheme.typography.titleMedium)
                    val safeIndex = reviewIndex.coerceIn(0, displayedSet.flashcards.lastIndex)
                    val card = displayedSet.flashcards[safeIndex]
                    Card(Modifier.fillMaxWidth().clickable(enabled = !isBusy, role = Role.Button) { answerVisible = !answerVisible }) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("CARD ${safeIndex + 1} OF ${displayedSet.flashcards.size}", style = MaterialTheme.typography.labelMedium)
                            androidx.compose.animation.AnimatedContent(
                                targetState = answerVisible,
                                transitionSpec = {
                                    if (motionEnabled) {
                                        androidx.compose.animation.fadeIn(
                                            androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                                        ) togetherWith androidx.compose.animation.fadeOut(
                                            androidx.compose.animation.core.tween(FormaMotionPolicy.MICRO_DURATION_MS)
                                        )
                                    } else {
                                        androidx.compose.animation.EnterTransition.None togetherWith
                                            androidx.compose.animation.ExitTransition.None
                                    }
                                },
                                label = "flashcard-answer-reveal"
                            ) { revealed ->
                                Text(
                                    if (revealed) card.answer else card.prompt,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Text(
                                if (answerVisible) "Answer — tap to show the question" else "Question — tap to reveal the answer",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(enabled = safeIndex > 0, onClick = {
                            reviewIndex = safeIndex - 1
                            answerVisible = false
                        }) { Text("Previous") }
                        Button(onClick = { answerVisible = !answerVisible }) {
                            Text(if (answerVisible) "Show question" else "Reveal answer")
                        }
                        OutlinedButton(enabled = safeIndex < displayedSet.flashcards.lastIndex, onClick = {
                            reviewIndex = safeIndex + 1
                            answerVisible = false
                        }) { Text("Next") }
                    }
                    displayedSet.flashcards.forEachIndexed { index, item ->
                        Row(
                            Modifier.fillMaxWidth().clickable(enabled = !isBusy, role = Role.Button) {
                                reviewIndex = index
                                answerVisible = false
                            }.padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${index + 1}. ${item.prompt}", modifier = Modifier.weight(1f), maxLines = 2)
                            TextButton(enabled = !isBusy, onClick = {
                                val updated = sets.map { set ->
                                    if (set.id == displayedSet.id) set.copy(flashcards = set.flashcards.filterNot { it.id == item.id })
                                    else set
                                }
                                persist(updated, "Flashcard removed.") {
                                    reviewIndex = (index - 1).coerceAtLeast(0)
                                    answerVisible = false
                                }
                            }) { Text("Delete") }
                        }
                    }
                } else {
                    Text("Add your first question and answer to begin reviewing flashcards.")
                }
                    }
                }
            }
            if (storageAvailable) {
                errorMessage?.let {
                    Text(
                        it,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            status?.let {
                Text(
                    it,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (isBusy) {
                Text(
                    "Saving encrypted study data…",
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GuidedStudyPathOverview(hasStudySets: Boolean) {
    val stages = StudyPathStage.values()

    Card(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription =
                "Guided study path. Six stages: prepare, learn, recall, practise, reflect and retain. " +
                    if (hasStudySets) "Choose a study set below to begin." else "Create a study set below to begin."
        },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "GUIDED STUDY PATH",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "A clear route to lasting recall",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    "Follow six connected stages built around active recall, deliberate practice and spaced repetition.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            stages.forEach { stage ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            stage.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            stage.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                if (hasStudySets) {
                    "Choose a study set below to open its interactive path and track this session."
                } else {
                    "Create your first study set below to begin. Your study material stays encrypted on this device."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

