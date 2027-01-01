package org.forma.app

import android.content.Context
import android.animation.ValueAnimator
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private enum class StudyMode(val title: String, val description: String) {
    REVIEW("Due review", "Strengthen memory with scheduled recall"),
    RECALL("Blank page", "Write what you remember before checking notes"),
    PRACTICE("Practice test", "Work through a mixed, timed question set"),
    FEYNMAN("Feynman", "Explain a concept in plain language"),
    MAP("Concept map", "Make relationships between ideas visible"),
    FOCUS("Focus timer", "Protect time for uninterrupted study")
}

private const val STUDY_SCREEN_TRANSITION_MS = 220
private const val STUDY_REVEAL_TRANSITION_MS = 180

@Composable
internal fun StudyLearningWorkspace(
    selectedSet: StudySet,
    allSets: List<StudySet>,
    isBusy: Boolean,
    onPersist: (List<StudySet>, String, () -> Unit) -> Unit
) {
    var mode by remember(selectedSet.id) { mutableStateOf(StudyMode.REVIEW) }
    var completedPathSteps by remember(selectedSet.id) { mutableStateOf(0) }
    var reviewDraft by remember(selectedSet.id) { mutableStateOf("") }
    var blankRecallDraft by remember(selectedSet.id) { mutableStateOf("") }
    var reviewAnswerVisible by remember(selectedSet.id) { mutableStateOf(false) }
    var notesVisible by remember(selectedSet.id) { mutableStateOf(false) }
    var feynmanReferenceVisible by remember(selectedSet.id) { mutableStateOf(false) }
    var feynman by remember(selectedSet.id) { mutableStateOf(selectedSet.feynmanExplanation) }
    var conceptMap by remember(selectedSet.id) { mutableStateOf(selectedSet.conceptMap) }
    var queue by remember(selectedSet.id) {
        mutableStateOf(StudyLearningEngine.allCardsInterleaved(allSets, System.currentTimeMillis()))
    }
    var questionIndex by remember(selectedSet.id) { mutableStateOf(0) }
    var answer by remember(selectedSet.id) { mutableStateOf("") }
    var answerRevealed by remember(selectedSet.id) { mutableStateOf(false) }
    var correct by remember(selectedSet.id) { mutableStateOf(0) }
    var completed by remember(selectedSet.id) { mutableStateOf(0) }
    var focusLength by remember(selectedSet.id) { mutableStateOf(25 * 60) }
    var secondsLeft by remember(selectedSet.id) { mutableStateOf(25 * 60) }
    var timerRunning by remember(selectedSet.id) { mutableStateOf(false) }
    var timerDeadlineElapsedRealtime by remember(selectedSet.id) { mutableStateOf(0L) }
    var breakMode by remember(selectedSet.id) { mutableStateOf(false) }
    var completedFocusRounds by remember(selectedSet.id) { mutableStateOf(0) }
    var practiceSeconds by remember(selectedSet.id) { mutableStateOf(15 * 60) }
    var practiceTimerRunning by remember(selectedSet.id) { mutableStateOf(false) }
    var practiceTimerDeadlineElapsedRealtime by remember(selectedSet.id) { mutableStateOf(0L) }
    var practiceStarted by remember(selectedSet.id) { mutableStateOf(false) }
    var mapError by remember(selectedSet.id) { mutableStateOf<String?>(null) }
    val motionEnabled = rememberStudyMotionEnabled()

    val today = StudyLearningEngine.todayEpochDay()
    val dueCards = StudyLearningEngine.dueCards(allSets, today)
    val currentDue = dueCards.firstOrNull()
    val boxCounts = StudyLearningEngine.boxCounts(allSets)

    LaunchedEffect(mode) {
        if (mode != StudyMode.PRACTICE && practiceTimerRunning) {
            practiceSeconds = StudyLearningEngine.remainingSeconds(
                practiceTimerDeadlineElapsedRealtime,
                SystemClock.elapsedRealtime()
            )
            practiceTimerRunning = false
            practiceTimerDeadlineElapsedRealtime = 0L
        }
        if (mode != StudyMode.FOCUS && timerRunning) {
            secondsLeft = StudyLearningEngine.remainingSeconds(
                timerDeadlineElapsedRealtime,
                SystemClock.elapsedRealtime()
            )
            timerRunning = false
            timerDeadlineElapsedRealtime = 0L
        }
    }

    LaunchedEffect(practiceTimerRunning, practiceTimerDeadlineElapsedRealtime) {
        if (practiceTimerRunning) {
            while (true) {
                val remaining = StudyLearningEngine.remainingSeconds(
                    practiceTimerDeadlineElapsedRealtime,
                    SystemClock.elapsedRealtime()
                )
                practiceSeconds = remaining
                if (remaining == 0) {
                    practiceTimerRunning = false
                    practiceTimerDeadlineElapsedRealtime = 0L
                    break
                }
                delay(200L)
            }
        }
    }

    LaunchedEffect(timerRunning, timerDeadlineElapsedRealtime, breakMode) {
        if (timerRunning) {
            while (true) {
                val remaining = StudyLearningEngine.remainingSeconds(
                    timerDeadlineElapsedRealtime,
                    SystemClock.elapsedRealtime()
                )
                secondsLeft = remaining
                if (remaining == 0) {
                    timerRunning = false
                    timerDeadlineElapsedRealtime = 0L
                    if (!breakMode && completedFocusRounds < Int.MAX_VALUE) {
                        completedFocusRounds += 1
                    }
                    break
                }
                delay(200L)
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("STUDY WORKSPACE", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
                Text("Choose how to learn", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Use retrieval, spaced review and explanation to build durable understanding.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            GuidedStudyPathCard(
                completedSteps = completedPathSteps,
                isBusy = isBusy,
                onOpenStage = { stage ->
                    selectStudyMode(
                        selected = studyModeFor(stage),
                        onModeSelected = { mode = it },
                        onPracticeReset = {
                            queue = StudyLearningEngine.allCardsInterleaved(allSets, System.currentTimeMillis())
                            questionIndex = 0
                            answer = ""
                            answerRevealed = false
                            correct = 0
                            completed = 0
                            practiceSeconds = 15 * 60
                            practiceTimerRunning = false
                            practiceTimerDeadlineElapsedRealtime = 0L
                            practiceStarted = false
                        }
                    )
                },
                onCompleteStep = { completedPathSteps = StudyPathEngine.completeStep(completedPathSteps) },
                onRestart = { completedPathSteps = 0 }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyMode.values().toList().chunked(2).forEach { rowModes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowModes.forEach { item ->
                            FilterChip(
                                modifier = Modifier.weight(1f),
                                selected = mode == item,
                                onClick = {
                                    selectStudyMode(
                                        selected = item,
                                        onModeSelected = { mode = it },
                                        onPracticeReset = {
                                            queue = StudyLearningEngine.allCardsInterleaved(
                                                allSets,
                                                System.currentTimeMillis()
                                            )
                                            questionIndex = 0
                                            answer = ""
                                            answerRevealed = false
                                            correct = 0
                                            completed = 0
                                            practiceSeconds = 15 * 60
                                            practiceTimerRunning = false
                                            practiceTimerDeadlineElapsedRealtime = 0L
                                            practiceStarted = false
                                        }
                                    )
                                },
                                label = { Text(item.title) },
                                enabled = !isBusy
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    if (motionEnabled) {
                        fadeIn(tween(STUDY_REVEAL_TRANSITION_MS)) togetherWith fadeOut(tween(120))
                    } else {
                        EnterTransition.None togetherWith ExitTransition.None
                    }
                },
                label = "study-method-description"
            ) { selectedMode ->
                Text(
                    selectedMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    if (motionEnabled) {
                        (fadeIn(tween(STUDY_SCREEN_TRANSITION_MS)) +
                            slideInVertically(tween(STUDY_SCREEN_TRANSITION_MS)) { height -> height / 16 }) togetherWith
                            (fadeOut(tween(150)) +
                                slideOutVertically(tween(150)) { height -> -height / 20 })
                    } else {
                        EnterTransition.None togetherWith ExitTransition.None
                    }
                },
                label = "study-method-transition"
            ) { selectedMode ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (selectedMode) {
                        StudyMode.REVIEW -> {
                            StudySectionIntro(
                                title = "Spaced repetition",
                                description = "Recall each answer before revealing it. Your assessment updates its Leitner schedule."
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                boxCounts.chunked(3).forEachIndexed { rowIndex, rowCounts ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowCounts.forEachIndexed { columnIndex, count ->
                                            val boxIndex = rowIndex * 3 + columnIndex
                                            Surface(
                                                modifier = Modifier.weight(1f),
                                                color = if (boxIndex == 0) MaterialTheme.colorScheme.primaryContainer
                                                    else MaterialTheme.colorScheme.surfaceVariant,
                                                shape = MaterialTheme.shapes.small
                                            ) {
                                                Column(
                                                    Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text("BOX ${boxIndex + 1}", style = MaterialTheme.typography.labelSmall)
                                                    Text(count.toString(), style = MaterialTheme.typography.titleMedium)
                                                }
                                            }
                                        }
                                        repeat(3 - rowCounts.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${dueCards.size} cards due",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    "Across ${allSets.size} study sets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (currentDue == null) {
                                StudyEmptyState(
                                    title = "You're up to date",
                                    description = "There are no cards due today. Add cards or return when the next review is scheduled."
                                )
                            } else {
                                Card(colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )) {
                                    Column(
                                        Modifier.fillMaxWidth().padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "DUE REVIEW",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                "BOX ${currentDue.card.leitnerBox}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(currentDue.setTitle, style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(currentDue.card.prompt, style = MaterialTheme.typography.titleLarge)
                                        Text(
                                            "Try to recall the answer before revealing it. You can answer aloud or use the field below.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedTextField(
                                            value = reviewDraft,
                                            onValueChange = { reviewDraft = it.take(StudySetValidator.MAX_ANSWER_CHARS) },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 2,
                                            label = { Text("Try to answer from memory") },
                                            enabled = !isBusy && !reviewAnswerVisible
                                        )
                                        AnimatedVisibility(
                                            visible = reviewAnswerVisible,
                                            enter = fadeIn(tween(if (motionEnabled) STUDY_REVEAL_TRANSITION_MS else 0)),
                                            exit = fadeOut(tween(if (motionEnabled) 120 else 0))
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text("REFERENCE ANSWER", style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary)
                                                Text(currentDue.card.answer, style = MaterialTheme.typography.bodyLarge)
                                            }
                                        }
                                        OutlinedButton(
                                            enabled = !isBusy,
                                            modifier = Modifier.fillMaxWidth(),
                                            onClick = { reviewAnswerVisible = !reviewAnswerVisible }
                                        ) {
                                            Text(if (reviewAnswerVisible) "Hide reference answer" else "Reveal reference answer")
                                        }
                                    }
                                }
                                AnimatedVisibility(
                                    visible = reviewAnswerVisible,
                                    enter = fadeIn(tween(if (motionEnabled) STUDY_REVEAL_TRANSITION_MS else 0)),
                                    exit = fadeOut(tween(if (motionEnabled) 120 else 0))
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("How well did you recall it?", style = MaterialTheme.typography.titleSmall)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    val graded = StudyLearningEngine.grade(currentDue.card, false, today)
                                                    val updated = replaceStudyCard(allSets, currentDue.setId, graded)
                                                    onPersist(updated, "Card returned to Leitner Box 1.") {
                                                        reviewDraft = ""
                                                        reviewAnswerVisible = false
                                                    }
                                                }
                                            ) { Text("Again") }
                                            Button(
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    val graded = StudyLearningEngine.grade(currentDue.card, true, today)
                                                    val updated = replaceStudyCard(allSets, currentDue.setId, graded)
                                                    onPersist(updated, "Review saved. Card advanced to Box ${graded.leitnerBox}.") {
                                                        reviewDraft = ""
                                                        reviewAnswerVisible = false
                                                    }
                                                }
                                            ) { Text("I remembered") }
                                        }
                                    }
                                }
                            }
                            Text(
                                "Review intervals: 1, 2, 4, 9 and 14 days.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        StudyMode.RECALL -> {
                            StudySectionIntro(
                                title = "Blank-page recall",
                                description = "Write what you remember before comparing it with your saved notes."
                            )
                            OutlinedTextField(
                                value = blankRecallDraft,
                                onValueChange = { blankRecallDraft = it.take(StudySetValidator.MAX_NOTES_CHARS) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 5,
                                label = { Text("Recall from memory") },
                                supportingText = { Text("${blankRecallDraft.length}/${StudySetValidator.MAX_NOTES_CHARS} characters") },
                                enabled = !isBusy
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    enabled = !isBusy && blankRecallDraft.isNotEmpty(),
                                    onClick = { blankRecallDraft = "" }
                                ) { Text("Clear response") }
                            }
                            Button(
                                enabled = !isBusy && selectedSet.notes.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { notesVisible = !notesVisible }
                            ) { Text(if (notesVisible) "Hide comparison" else "Compare recall with notes") }
                            AnimatedVisibility(
                                visible = notesVisible,
                                enter = fadeIn(tween(if (motionEnabled) STUDY_REVEAL_TRANSITION_MS else 0)),
                                exit = fadeOut(tween(if (motionEnabled) 120 else 0))
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Card(colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )) {
                                        Column(
                                            Modifier.fillMaxWidth().padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text("YOUR RECALL", style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary)
                                            Text(
                                                blankRecallDraft.ifBlank { "No written response. Compare the notes with what you remembered aloud." },
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                        }
                                    }
                                    Card(colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )) {
                                        Column(
                                            Modifier.fillMaxWidth().padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text("REFERENCE NOTES", style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary)
                                            Text(selectedSet.notes, style = MaterialTheme.typography.bodyLarge)
                                        }
                                    }
                                }
                            }
                        }

                        StudyMode.PRACTICE -> {
                            StudySectionIntro(
                                title = "Mixed practice test",
                                description = "Questions rotate across your study sets. Assess your response before moving on."
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("15-minute session", style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "%02d:%02d".format(practiceSeconds / 60, practiceSeconds % 60),
                                    modifier = Modifier.semantics {
                                        contentDescription = "Time remaining ${practiceSeconds / 60} minutes ${practiceSeconds % 60} seconds"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(
                                progress = { practiceSeconds.toFloat() / (15 * 60).toFloat() },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    enabled = !practiceTimerRunning && practiceSeconds > 0 && !isBusy,
                                    onClick = {
                                        practiceTimerDeadlineElapsedRealtime =
                                            StudyLearningEngine.deadlineAfterSeconds(
                                                SystemClock.elapsedRealtime(), practiceSeconds
                                            )
                                        practiceStarted = true
                                        practiceTimerRunning = true
                                    }
                                ) { Text(if (practiceStarted) "Resume" else "Start test") }
                                OutlinedButton(
                                    enabled = practiceTimerRunning && !isBusy,
                                    onClick = {
                                        practiceSeconds = StudyLearningEngine.remainingSeconds(
                                            practiceTimerDeadlineElapsedRealtime,
                                            SystemClock.elapsedRealtime()
                                        )
                                        practiceTimerRunning = false
                                        practiceTimerDeadlineElapsedRealtime = 0L
                                    }
                                ) { Text("Pause") }
                                TextButton(
                                    enabled = !practiceTimerRunning && !isBusy,
                                    onClick = {
                                        practiceStarted = false
                                        practiceSeconds = 15 * 60
                                        practiceTimerDeadlineElapsedRealtime = 0L
                                        answer = ""
                                        answerRevealed = false
                                    }
                                ) { Text("Reset") }
                            }
                            when {
                                queue.isEmpty() -> StudyEmptyState(
                                    title = "No practice cards yet",
                                    description = "Add flashcards to your study sets to build a mixed practice test."
                                )
                                questionIndex >= queue.size -> {
                                    Card(colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )) {
                                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("Practice complete", style = MaterialTheme.typography.titleLarge)
                                            Text("Completed: $completed · Self-assessed as correct: $correct")
                                            Text("Results are based on your own assessment, not automatic grading.",
                                                style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    OutlinedButton(
                                        enabled = !isBusy,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            queue = StudyLearningEngine.allCardsInterleaved(allSets, System.currentTimeMillis())
                                            questionIndex = 0
                                            answer = ""
                                            answerRevealed = false
                                            correct = 0
                                            completed = 0
                                            practiceSeconds = 15 * 60
                                            practiceTimerRunning = false
                                            practiceTimerDeadlineElapsedRealtime = 0L
                                            practiceStarted = false
                                        }
                                    ) { Text("Start another test") }
                                }
                                practiceSeconds == 0 -> StudyEmptyState(
                                    title = "Time is up",
                                    description = "Your answers are preserved on this screen. Reset the timer to start another session."
                                )
                                else -> {
                                    val item = queue[questionIndex]
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "QUESTION ${questionIndex + 1} OF ${queue.size}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            item.setTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = {
                                            questionIndex.toFloat() / queue.size.toFloat()
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        "$questionIndex of ${queue.size} completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Card(colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )) {
                                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(item.card.prompt, style = MaterialTheme.typography.titleLarge)
                                            OutlinedTextField(
                                                value = answer,
                                                onValueChange = { answer = it.take(StudySetValidator.MAX_ANSWER_CHARS) },
                                                modifier = Modifier.fillMaxWidth(),
                                                minLines = 2,
                                                label = { Text("Your answer") },
                                                enabled = !isBusy && practiceStarted && practiceSeconds > 0 && !answerRevealed
                                            )
                                            AnimatedVisibility(
                                                visible = answerRevealed,
                                                enter = fadeIn(tween(if (motionEnabled) STUDY_REVEAL_TRANSITION_MS else 0)),
                                                exit = fadeOut(tween(if (motionEnabled) 120 else 0))
                                            ) {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(
                                                        "REFERENCE ANSWER",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(item.card.answer, style = MaterialTheme.typography.bodyLarge)
                                                }
                                            }
                                        }
                                    }
                                    if (!answerRevealed) {
                                        Button(
                                            enabled = !isBusy && practiceStarted && answer.isNotBlank(),
                                            modifier = Modifier.fillMaxWidth(),
                                            onClick = { answerRevealed = true }
                                        ) { Text("Reveal answer and self-assess") }
                                    } else {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                enabled = !isBusy && practiceSeconds > 0,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    val graded = StudyLearningEngine.grade(item.card, false, today)
                                                    onPersist(replaceStudyCard(allSets, item.setId, graded), "Practice result saved.") {
                                                        completed++
                                                        questionIndex++
                                                        answer = ""
                                                        answerRevealed = false
                                                    }
                                                }
                                            ) { Text("Missed") }
                                            Button(
                                                enabled = !isBusy && practiceSeconds > 0,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    val graded = StudyLearningEngine.grade(item.card, true, today)
                                                    onPersist(replaceStudyCard(allSets, item.setId, graded), "Practice result saved.") {
                                                        correct++
                                                        completed++
                                                        questionIndex++
                                                        answer = ""
                                                        answerRevealed = false
                                                    }
                                                }
                                            ) { Text("Correct") }
                                        }
                                    }
                                }
                            }
                        }

                        StudyMode.FEYNMAN -> {
                            StudySectionIntro(
                                title = "Explain it simply",
                                description = "Teach the concept to a beginner. Use the explanation to identify gaps in your understanding."
                            )
                            OutlinedTextField(
                                value = feynman,
                                onValueChange = { feynman = it.take(StudySetValidator.MAX_FEYNMAN_CHARS) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 5,
                                label = { Text("Explain it as if teaching a beginner") },
                                supportingText = { Text("${feynman.length}/${StudySetValidator.MAX_FEYNMAN_CHARS} characters") },
                                enabled = !isBusy
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    if (feynman == selectedSet.feynmanExplanation) "Saved explanation"
                                    else "Unsaved changes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (feynman == selectedSet.feynmanExplanation)
                                        MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                                )
                                Button(
                                    enabled = !isBusy && feynman != selectedSet.feynmanExplanation,
                                    onClick = {
                                        onPersist(
                                            allSets.map { if (it.id == selectedSet.id) it.copy(feynmanExplanation = feynman) else it },
                                            "Feynman explanation saved securely."
                                        ) { }
                                    }
                                ) { Text("Save explanation") }
                            }
                            OutlinedButton(
                                enabled = !isBusy && selectedSet.notes.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { feynmanReferenceVisible = !feynmanReferenceVisible }
                            ) {
                                Text(if (feynmanReferenceVisible) "Hide study notes" else "Review study notes")
                            }
                            AnimatedVisibility(
                                visible = feynmanReferenceVisible,
                                enter = fadeIn(tween(if (motionEnabled) STUDY_REVEAL_TRANSITION_MS else 0)),
                                exit = fadeOut(tween(if (motionEnabled) 120 else 0))
                            ) {
                                Card(colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )) {
                                    Column(
                                        Modifier.fillMaxWidth().padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("SOURCE NOTES", style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary)
                                        Text(selectedSet.notes, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }

                        StudyMode.MAP -> {
                            StudySectionIntro(
                                title = "Concept map",
                                description = "Add one directed relationship per line. FORMA previews each valid connection below."
                            )
                            OutlinedTextField(
                                value = conceptMap,
                                onValueChange = { conceptMap = it.take(StudySetValidator.MAX_CONCEPT_MAP_CHARS) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 4,
                                label = { Text("Concept A -> Concept B") },
                                enabled = !isBusy
                            )
                            val edges = try {
                                StudyLearningEngine.conceptMapEdges(conceptMap)
                            } catch (_: IllegalArgumentException) {
                                emptyList()
                            }
                            if (edges.isNotEmpty()) {
                                Text("RELATIONSHIP PREVIEW", style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary)
                                edges.forEach { (from, to) ->
                                    Card(colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )) {
                                        Row(
                                            Modifier.fillMaxWidth().padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(from, modifier = Modifier.weight(1f))
                                            Text("→", color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp))
                                            Text(to, modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                StudyEmptyState(
                                    title = "No relationships yet",
                                    description = "Add a line such as Cell -> Nucleus to preview a connection."
                                )
                            }
                            AnimatedVisibility(
                                visible = mapError != null,
                                enter = fadeIn(tween(if (motionEnabled) STUDY_REVEAL_TRANSITION_MS else 0)),
                                exit = fadeOut(tween(if (motionEnabled) 120 else 0))
                            ) {
                                Text(mapError.orEmpty(), color = MaterialTheme.colorScheme.error)
                            }
                            Button(
                                enabled = !isBusy && conceptMap != selectedSet.conceptMap,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    try {
                                        StudyLearningEngine.validateConceptMap(conceptMap)
                                        mapError = null
                                        onPersist(
                                            allSets.map { if (it.id == selectedSet.id) it.copy(conceptMap = conceptMap) else it },
                                            "Concept map saved securely."
                                        ) { }
                                    } catch (failure: IllegalArgumentException) {
                                        mapError = "Check each relationship. Use Concept A -> Concept B."
                                    }
                                }
                            ) { Text("Save concept map") }
                        }

                        StudyMode.FOCUS -> {
                            StudySectionIntro(
                                title = if (breakMode) "Take a deliberate break" else "Protect your focus",
                                description = "Choose a block, start when ready, and pause whenever you need."
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "FOCUS BLOCK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Triple("25 min", 25 * 60, false),
                                        Triple("45 min", 45 * 60, false)
                                    ).forEach { option ->
                                        FilterChip(
                                            modifier = Modifier.weight(1f),
                                            selected = focusLength == option.second && breakMode == option.third,
                                            onClick = {
                                                timerDeadlineElapsedRealtime = 0L
                                                breakMode = option.third
                                                focusLength = option.second
                                                secondsLeft = option.second
                                            },
                                            enabled = !timerRunning && !isBusy,
                                            label = { Text(option.first, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                                        )
                                    }
                                }
                                Text(
                                    "BREAK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Triple("5 min break", 5 * 60, true),
                                        Triple("15 min break", 15 * 60, true)
                                    ).forEach { option ->
                                        FilterChip(
                                            modifier = Modifier.weight(1f),
                                            selected = focusLength == option.second && breakMode == option.third,
                                            onClick = {
                                                timerDeadlineElapsedRealtime = 0L
                                                breakMode = option.third
                                                focusLength = option.second
                                                secondsLeft = option.second
                                            },
                                            enabled = !timerRunning && !isBusy,
                                            label = { Text(option.first, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                                        )
                                    }
                                }
                            }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 300.dp)
                                        .padding(horizontal = 24.dp, vertical = 28.dp),
                                    verticalArrangement = Arrangement.SpaceEvenly,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "%02d:%02d".format(secondsLeft / 60, secondsLeft % 60),
                                        modifier = Modifier.semantics {
                                            contentDescription = "Time remaining ${secondsLeft / 60} minutes ${secondsLeft % 60} seconds"
                                        },
                                        style = MaterialTheme.typography.displayMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        if (breakMode) "Break session" else "Focus session",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    LinearProgressIndicator(
                                        progress = { if (focusLength == 0) 0f else secondsLeft.toFloat() / focusLength.toFloat() },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            enabled = secondsLeft > 0 && !isBusy,
                                            onClick = {
                                                if (timerRunning) {
                                                    secondsLeft = StudyLearningEngine.remainingSeconds(
                                                        timerDeadlineElapsedRealtime,
                                                        SystemClock.elapsedRealtime()
                                                    )
                                                    timerRunning = false
                                                    timerDeadlineElapsedRealtime = 0L
                                                } else {
                                                    timerDeadlineElapsedRealtime =
                                                        StudyLearningEngine.deadlineAfterSeconds(
                                                            SystemClock.elapsedRealtime(),
                                                            secondsLeft
                                                        )
                                                    timerRunning = true
                                                }
                                            }
                                        ) { Text(if (timerRunning) "Pause" else "Start") }
                                        OutlinedButton(
                                            enabled = !isBusy,
                                            onClick = {
                                                timerRunning = false
                                                timerDeadlineElapsedRealtime = 0L
                                                secondsLeft = focusLength
                                            }
                                        ) { Text("Reset") }
                                    }
                                }
                            }
                            if (secondsLeft == 0) {
                                val longBreakDue = !breakMode && completedFocusRounds > 0 &&
                                    completedFocusRounds % 4 == 0
                                StudyEmptyState(
                                    title = if (breakMode) "Break complete" else "Focus block complete",
                                    description = if (breakMode) "Return to your study when you're ready."
                                    else if (longBreakDue) "Four focus blocks completed. Consider taking a 15-minute long break."
                                    else "Take a 5-minute break before your next focus block."
                                )
                            }
                            Text(
                                "Completed focus blocks in this session: $completedFocusRounds",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberStudyMotionEnabled(): Boolean {
    val context = LocalContext.current
    var motionEnabled by remember(context) {
        mutableStateOf(readStudyMotionEnabled(context))
    }

    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                motionEnabled = readStudyMotionEnabled(context)
            }
        }
        var observerRegistered = false

        try {
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer
            )
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.TRANSITION_ANIMATION_SCALE),
                false,
                observer
            )
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.WINDOW_ANIMATION_SCALE),
                false,
                observer
            )
            observerRegistered = true
            motionEnabled = readStudyMotionEnabled(context)
        } catch (_: RuntimeException) {
            // Motion is optional. If the settings provider is unavailable, render without animation.
            motionEnabled = false
            try {
                resolver.unregisterContentObserver(observer)
            } catch (_: RuntimeException) {
                // Cleanup is best-effort and must not prevent Study Studio from opening.
            }
        }

        onDispose {
            if (observerRegistered) {
                try {
                    resolver.unregisterContentObserver(observer)
                } catch (_: RuntimeException) {
                    // A disappearing settings provider must not crash screen disposal.
                }
            }
        }
    }

    return motionEnabled
}

internal fun isStudyMotionEnabled(
    platformAnimatorsEnabled: Boolean,
    animatorDurationScale: Float,
    transitionAnimationScale: Float,
    windowAnimationScale: Float
): Boolean {
    return platformAnimatorsEnabled &&
        animatorDurationScale.isFinite() && animatorDurationScale > 0f &&
        transitionAnimationScale.isFinite() && transitionAnimationScale > 0f &&
        windowAnimationScale.isFinite() && windowAnimationScale > 0f
}

private fun readStudyMotionEnabled(context: Context): Boolean = try {
    val resolver = context.contentResolver
    val animatorScale = Settings.Global.getFloat(
        resolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
    val transitionScale = Settings.Global.getFloat(
        resolver,
        Settings.Global.TRANSITION_ANIMATION_SCALE,
        1f
    )
    val windowScale = Settings.Global.getFloat(
        resolver,
        Settings.Global.WINDOW_ANIMATION_SCALE,
        1f
    )
    isStudyMotionEnabled(
        platformAnimatorsEnabled = ValueAnimator.areAnimatorsEnabled(),
        animatorDurationScale = animatorScale,
        transitionAnimationScale = transitionScale,
        windowAnimationScale = windowScale
    )
} catch (_: RuntimeException) {
    false
}

private fun selectStudyMode(
    selected: StudyMode,
    onModeSelected: (StudyMode) -> Unit,
    onPracticeReset: () -> Unit
) {
    if (selected == StudyMode.PRACTICE) {
        onPracticeReset()
    }
    onModeSelected(selected)
}

private fun replaceStudyCard(
    sets: List<StudySet>,
    setId: String,
    updatedCard: StudyFlashcard
): List<StudySet> = sets.map { set ->
    if (set.id == setId) {
        set.copy(flashcards = set.flashcards.map { card ->
            if (card.id == updatedCard.id) updatedCard else card
        })
    } else {
        set
    }
}

@Composable
private fun StudySectionIntro(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(description, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StudyEmptyState(title: String, description: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(description, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun GuidedStudyPathCard(
    completedSteps: Int,
    isBusy: Boolean,
    onOpenStage: (StudyPathStage) -> Unit,
    onCompleteStep: () -> Unit,
    onRestart: () -> Unit
) {
    val stages = StudyPathStage.values()
    val pathComplete = completedSteps == StudyPathEngine.totalSteps
    val currentStage = stages.getOrNull(completedSteps)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("GUIDED STUDY PATH", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
                Text("One session. Six steps.", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Move from preparation to retrieval, practice and long-term retention. You control when each step is complete.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    if (pathComplete) "ALL STEPS COMPLETE" else "STEP ${completedSteps + 1} OF ${stages.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("${completedSteps}/${stages.size} completed",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LinearProgressIndicator(
                progress = StudyPathEngine.progressFraction(completedSteps),
                modifier = Modifier.fillMaxWidth()
            )
            stages.forEachIndexed { index, stage ->
                val isDone = index < completedSteps
                val isCurrent = index == completedSteps && !pathComplete
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = when {
                        isCurrent -> MaterialTheme.colorScheme.primaryContainer
                        isDone -> MaterialTheme.colorScheme.surfaceContainerLow
                        else -> MaterialTheme.colorScheme.surface
                    },
                    shape = MaterialTheme.shapes.medium,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            if (isDone) "✓" else "%02d".format(index + 1),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDone || isCurrent) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(stage.title, style = MaterialTheme.typography.labelLarge)
                            Text(stage.summary, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(when {
                            isDone -> "DONE"
                            isCurrent -> "NOW"
                            else -> "NEXT"
                        }, style = MaterialTheme.typography.labelSmall,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (pathComplete) {
                StudyEmptyState(
                    title = "Learning cycle complete",
                    description = "You have worked through every stage. Return to Due Review when your next Leitner cards become due."
                )
                OutlinedButton(onClick = onRestart, enabled = !isBusy, modifier = Modifier.fillMaxWidth()) {
                    Text("Start another study cycle")
                }
            } else if (currentStage != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(currentStage.title, style = MaterialTheme.typography.titleMedium)
                    Text(currentStage.instruction, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = { onOpenStage(currentStage) }, enabled = !isBusy, modifier = Modifier.fillMaxWidth()) {
                        Text(currentStage.actionLabel)
                    }
                    Button(onClick = onCompleteStep, enabled = !isBusy, modifier = Modifier.fillMaxWidth()) {
                        Text("I've completed this step")
                    }
                }
            }
            Text(
                "Progress is kept for this open study session. It resets when you leave this study set.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun studyModeFor(stage: StudyPathStage): StudyMode = when (stage) {
    StudyPathStage.PREPARE -> StudyMode.MAP
    StudyPathStage.LEARN -> StudyMode.FOCUS
    StudyPathStage.RECALL -> StudyMode.RECALL
    StudyPathStage.PRACTICE -> StudyMode.PRACTICE
    StudyPathStage.REFLECT -> StudyMode.FEYNMAN
    StudyPathStage.RETAIN -> StudyMode.REVIEW
}
