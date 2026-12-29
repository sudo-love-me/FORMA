package org.forma.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private enum class StudyMode(val title: String) {
    REVIEW("Due review"), RECALL("Blank page"), PRACTICE("Practice test"),
    FEYNMAN("Feynman"), MAP("Concept map"), FOCUS("Focus timer")
}

@Composable
internal fun StudyLearningWorkspace(
    selectedSet: StudySet,
    allSets: List<StudySet>,
    isBusy: Boolean,
    onPersist: (List<StudySet>, String, () -> Unit) -> Unit
) {
    var mode by remember { mutableStateOf(StudyMode.REVIEW) }
    var recallDraft by remember(selectedSet.id) { mutableStateOf("") }
    var referenceVisible by remember(selectedSet.id) { mutableStateOf(false) }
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
    var focusLength by remember { mutableStateOf(25 * 60) }
    var secondsLeft by remember { mutableStateOf(25 * 60) }
    var timerRunning by remember { mutableStateOf(false) }
    var breakMode by remember { mutableStateOf(false) }
    var completedFocusRounds by remember { mutableStateOf(0) }
    var practiceSeconds by remember(selectedSet.id) { mutableStateOf(15 * 60) }
    var practiceTimerRunning by remember(selectedSet.id) { mutableStateOf(false) }
    var practiceStarted by remember(selectedSet.id) { mutableStateOf(false) }
    var mapError by remember(selectedSet.id) { mutableStateOf<String?>(null) }
    val today = StudyLearningEngine.todayEpochDay()
    val dueCards = StudyLearningEngine.dueCards(allSets, today)
    val currentDue = dueCards.firstOrNull()
    val boxCounts = StudyLearningEngine.boxCounts(allSets)

    LaunchedEffect(practiceTimerRunning, practiceSeconds) {
        if (practiceTimerRunning && practiceSeconds > 0) {
            delay(1_000L)
            practiceSeconds = (practiceSeconds - 1).coerceAtLeast(0)
        } else if (practiceTimerRunning && practiceSeconds == 0) {
            practiceTimerRunning = false
        }
    }

    LaunchedEffect(timerRunning, secondsLeft) {
        if (timerRunning && secondsLeft > 0) {
            delay(1_000L)
            secondsLeft = (secondsLeft - 1).coerceAtLeast(0)
        } else if (timerRunning && secondsLeft == 0) {
            timerRunning = false
            if (!breakMode) completedFocusRounds = Math.addExact(completedFocusRounds, 1)
        }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Study methods", style = MaterialTheme.typography.titleLarge)
            Text("Use retrieval, spaced review and concept-building—not passive rereading.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StudyMode.values().take(3).forEach { item ->
                    FilterChip(mode == item, {
                if (item == StudyMode.PRACTICE) {
                    queue = StudyLearningEngine.allCardsInterleaved(allSets, System.currentTimeMillis())
                    questionIndex = 0; answer = ""; answerRevealed = false; correct = 0; completed = 0
                    practiceSeconds = 15 * 60; practiceTimerRunning = false; practiceStarted = false
                }
                mode = item
            }, label = { Text(item.title) }, enabled = !isBusy)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StudyMode.values().drop(3).forEach { item ->
                    FilterChip(mode == item, { mode = item }, label = { Text(item.title) }, enabled = !isBusy)
                }
            }
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 12 }) togetherWith
                        (fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 12 })
                },
                label = "study-method-transition"
            ) { selectedMode ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (selectedMode) {
                        StudyMode.REVIEW -> {
                            Text("Spaced repetition · Leitner system", style = MaterialTheme.typography.titleMedium)
                            Text("Correct recall advances a card; a missed answer returns it to Box 1.")
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                boxCounts.forEachIndexed { index, count ->
                                    Surface(
                                        color = if (index == 0) MaterialTheme.colorScheme.secondaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Column(Modifier.padding(8.dp)) {
                                            Text("B" + (index + 1), style = MaterialTheme.typography.labelSmall)
                                            Text(count.toString(), style = MaterialTheme.typography.titleMedium)
                                        }
                                    }
                                }
                            }
                            Text(dueCards.size.toString() + " due cards across " + allSets.size + " sets")
                            if (currentDue == null) Text("You are up to date. Add cards or return when a review is due.")
                            else {
                                Text(currentDue.setTitle, style = MaterialTheme.typography.labelMedium)
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("BOX " + currentDue.card.leitnerBox + " · " + (dueCards.indexOf(currentDue) + 1) + "/" + dueCards.size)
                                        Text(currentDue.card.prompt, style = MaterialTheme.typography.titleLarge)
                                        OutlinedTextField(
                                            recallDraft, { recallDraft = it.take(StudySetValidator.MAX_ANSWER_CHARS) },
                                            modifier = Modifier.fillMaxWidth(), minLines = 2,
                                            label = { Text("Try to answer from memory") }, enabled = !isBusy
                                        )
                                        AnimatedContent(targetState = referenceVisible, label = "study-answer-reveal") { reveal ->
                                            if (reveal) Text(currentDue.card.answer, style = MaterialTheme.typography.bodyLarge)
                                        }
                                        OutlinedButton(enabled = !isBusy, onClick = { referenceVisible = !referenceVisible }) {
                                            Text(if (referenceVisible) "Hide answer" else "Reveal answer")
                                        }
                                    }
                                }
                                if (referenceVisible) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(enabled = !isBusy, onClick = {
                                        val graded = StudyLearningEngine.grade(currentDue.card, false, today)
                                        val updated = allSets.map { set ->
                                            if (set.id == currentDue.setId) set.copy(flashcards = set.flashcards.map {
                                                if (it.id == currentDue.card.id) graded else it
                                            }) else set
                                        }
                                        onPersist(updated, "Card returned to Leitner Box 1.") {
                                            recallDraft = ""; referenceVisible = false
                                        }
                                    }) { Text("Again") }
                                    Button(enabled = !isBusy, onClick = {
                                        val graded = StudyLearningEngine.grade(currentDue.card, true, today)
                                        val updated = allSets.map { set ->
                                            if (set.id == currentDue.setId) set.copy(flashcards = set.flashcards.map {
                                                if (it.id == currentDue.card.id) graded else it
                                            }) else set
                                        }
                                        onPersist(updated, "Review saved. Card advanced to Box " + graded.leitnerBox + ".") {
                                            recallDraft = ""; referenceVisible = false
                                        }
                                    }) { Text("I remembered") }
                                }
                            }
                            Text("Intervals: 1, 2, 4, 9 and 14 days.", style = MaterialTheme.typography.bodySmall)
                        }
                        StudyMode.RECALL -> {
                            Text("Blank-page testing", style = MaterialTheme.typography.titleMedium)
                            Text("Write what you remember before looking at the saved notes.")
                            OutlinedTextField(
                                recallDraft, { recallDraft = it.take(StudySetValidator.MAX_NOTES_CHARS) },
                                modifier = Modifier.fillMaxWidth(), minLines = 5,
                                label = { Text("Recall from memory") }, enabled = !isBusy
                            )
                            Button(enabled = selectedSet.notes.isNotBlank(), onClick = { referenceVisible = !referenceVisible }) {
                                Text(if (referenceVisible) "Hide reference" else "Compare with notes")
                            }
                            if (referenceVisible) Card(Modifier.fillMaxWidth()) {
                                Text(selectedSet.notes, Modifier.padding(14.dp))
                            }
                        }
                        StudyMode.PRACTICE -> {
                            Text("Mixed practice test", style = MaterialTheme.typography.titleMedium)
                            Text("Questions are interleaved across your study sets.")
                            Text("Time: %02d:%02d".format(practiceSeconds / 60, practiceSeconds % 60),
                                style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(enabled = !practiceTimerRunning && practiceSeconds > 0, onClick = {
                                    practiceStarted = true
                                    practiceTimerRunning = true
                                }) { Text(if (practiceStarted) "Resume timer" else "Start 15-minute timer") }
                                OutlinedButton(enabled = practiceTimerRunning, onClick = {
                                    practiceTimerRunning = false
                                }) { Text("Pause") }
                                OutlinedButton(enabled = !practiceTimerRunning, onClick = {
                                    practiceStarted = false
                                    practiceSeconds = 15 * 60
                                }) { Text("Reset timer") }
                            }
                            if (practiceSeconds == 0) Text("Time is up. Review the questions you completed.")
                            if (queue.isEmpty()) Text("Add flashcards to create a practice test.")
                            else if (questionIndex >= queue.size) {
                                Text("Completed: " + completed + " · Correct: " + correct)
                                TextButton(onClick = {
                                    queue = StudyLearningEngine.allCardsInterleaved(allSets, System.currentTimeMillis())
                                    questionIndex = 0; answer = ""; answerRevealed = false; correct = 0; completed = 0
                                    practiceSeconds = 15 * 60; practiceTimerRunning = false; practiceStarted = false
                                }) { Text("Start another test") }
                            } else {
                                val item = queue[questionIndex]
                                Text((questionIndex + 1).toString() + "/" + queue.size + " · " + item.setTitle)
                                Text(item.card.prompt, style = MaterialTheme.typography.titleLarge)
                                OutlinedTextField(answer, { answer = it.take(StudySetValidator.MAX_ANSWER_CHARS) },
                                    modifier = Modifier.fillMaxWidth(), minLines = 2,
                                    label = { Text("Your answer") }, enabled = !isBusy && practiceStarted && practiceSeconds > 0 && !answerRevealed)
                                if (answerRevealed) {
                                    Text("Expected answer: " + item.card.answer)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(enabled = !isBusy && practiceStarted && practiceSeconds > 0, onClick = {
                                            val graded = StudyLearningEngine.grade(item.card, false, today)
                                            onPersist(allSets.map { set ->
                                                if (set.id == item.setId) set.copy(flashcards = set.flashcards.map {
                                                    if (it.id == item.card.id) graded else it
                                                }) else set
                                            }, "Practice result saved.") {
                                                completed++; questionIndex++; answer = ""; answerRevealed = false
                                            }
                                        }) { Text("Missed") }
                                        Button(enabled = !isBusy && practiceStarted && practiceSeconds > 0, onClick = {
                                            val graded = StudyLearningEngine.grade(item.card, true, today)
                                            onPersist(allSets.map { set ->
                                                if (set.id == item.setId) set.copy(flashcards = set.flashcards.map {
                                                    if (it.id == item.card.id) graded else it
                                                }) else set
                                            }, "Practice result saved.") {
                                                correct++; completed++; questionIndex++; answer = ""; answerRevealed = false
                                            }
                                        }) { Text("Correct") }
                                    }
                                } else Button(enabled = answer.isNotBlank() && practiceStarted && practiceSeconds > 0, onClick = { answerRevealed = true }) {
                                    Text("Check answer")
                                }
                            }
                        }
                        StudyMode.FEYNMAN -> {
                            Text("Explain it simply", style = MaterialTheme.typography.titleMedium)
                            Text("Teach the concept to a beginner, find gaps, then revise.")
                            OutlinedTextField(feynman, { feynman = it.take(StudySetValidator.MAX_FEYNMAN_CHARS) },
                                modifier = Modifier.fillMaxWidth(), minLines = 5,
                                label = { Text("Your plain-language explanation") }, enabled = !isBusy)
                            Button(enabled = !isBusy && feynman != selectedSet.feynmanExplanation, onClick = {
                                onPersist(allSets.map { if (it.id == selectedSet.id) it.copy(feynmanExplanation = feynman) else it },
                                    "Feynman explanation saved securely.") { }
                            }) { Text("Save explanation") }
                        }
                        StudyMode.MAP -> {
                            Text("Concept map and flowchart", style = MaterialTheme.typography.titleMedium)
                            Text("Enter one relationship per line: Concept A -> Concept B.")
                            OutlinedTextField(conceptMap, { conceptMap = it.take(StudySetValidator.MAX_CONCEPT_MAP_CHARS) },
                                modifier = Modifier.fillMaxWidth(), minLines = 5,
                                label = { Text("Concept relationships") }, enabled = !isBusy)
                            val edges = conceptMap.lineSequence().filter { "->" in it }
                                .map { it.split("->", limit = 2).map(String::trim) }
                                .filter { it.size == 2 && it.all(String::isNotBlank) }.take(100).toList()
                            edges.forEach { (from, to) ->
                                Card(Modifier.fillMaxWidth()) {
                                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(from); Text("→", color = MaterialTheme.colorScheme.primary); Text(to)
                                    }
                                }
                            }
                            mapError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            Button(enabled = !isBusy && conceptMap != selectedSet.conceptMap, onClick = {
                                try {
                                    StudyLearningEngine.validateConceptMap(conceptMap)
                                    mapError = null
                                    onPersist(allSets.map { if (it.id == selectedSet.id) it.copy(conceptMap = conceptMap) else it },
                                        "Concept map saved securely.") { }
                                } catch (failure: IllegalArgumentException) {
                                    mapError = "Check each relationship. Use Concept A -> Concept B."
                                }
                            }) { Text("Save concept map") }
                        }
                        StudyMode.FOCUS -> {
                            Text("Pomodoro focus timer", style = MaterialTheme.typography.titleMedium)
                            Text("Work in a focused block, then take a short break.")
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(enabled = !timerRunning, onClick = {
                                    breakMode = false; focusLength = 25 * 60; secondsLeft = focusLength
                                }) { Text("25 min") }
                                OutlinedButton(enabled = !timerRunning, onClick = {
                                    breakMode = false; focusLength = 45 * 60; secondsLeft = focusLength
                                }) { Text("45 min") }
                                OutlinedButton(enabled = !timerRunning, onClick = {
                                    breakMode = true; focusLength = 5 * 60; secondsLeft = focusLength
                                }) { Text("5 min break") }
                                OutlinedButton(enabled = !timerRunning, onClick = {
                                    breakMode = true; focusLength = 15 * 60; secondsLeft = focusLength
                                }) { Text("15 min break") }
                            }
                            Text("%02d:%02d".format(secondsLeft / 60, secondsLeft % 60),
                                style = MaterialTheme.typography.displaySmall)
                            Text(if (breakMode) "Break session" else "Focus session")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { timerRunning = !timerRunning }) {
                                    Text(if (timerRunning) "Pause" else "Start")
                                }
                                OutlinedButton(onClick = { timerRunning = false; secondsLeft = focusLength }) {
                                    Text("Reset")
                                }
                            }
                            if (secondsLeft == 0) {
                                val longBreakDue = !breakMode && completedFocusRounds > 0 && completedFocusRounds % 4 == 0
                                Text(if (breakMode) "Break complete. Return when ready."
                                    else if (longBreakDue) "Four focus blocks complete. Take a 15-minute long break."
                                    else "Focus block complete. Take a 5-minute break.")
                            }
                        }
                    }
                }
            }
        }
    }
}
