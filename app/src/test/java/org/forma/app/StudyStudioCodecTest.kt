package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class StudyStudioCodecTest {
    private fun sampleSet(): StudySet = StudySet(
        UUID.randomUUID().toString(),
        "Biology",
        "Cell structure\nReview the diagrams.",
        listOf(StudyFlashcard(UUID.randomUUID().toString(), "What is a cell?", "The basic unit of life."))
    )

    @Test
    fun codecRoundTripsStudySetsAndFlashcards() {
        val original = listOf(sampleSet(), sampleSet().copy(title = "Chemistry"))
        assertEquals(original, StudySetCodec.decode(StudySetCodec.encode(original)))
    }

    @Test
    fun codecAcceptsAnEmptyLibrary() {
        assertTrue(StudySetCodec.decode(StudySetCodec.encode(emptyList())).isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsBlankStudySetTitle() {
        StudySetValidator.validate(listOf(sampleSet().copy(title = "  ")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsDuplicateStudySetIds() {
        val first = sampleSet()
        StudySetValidator.validate(listOf(first, first.copy(title = "Duplicate")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsInvalidFlashcardId() {
        val set = sampleSet()
        StudySetValidator.validate(listOf(set.copy(flashcards = listOf(set.flashcards.single().copy(id = "not-a-uuid")))))
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsOversizedFlashcardAnswer() {
        val set = sampleSet()
        val card = set.flashcards.single().copy(answer = "x".repeat(StudySetValidator.MAX_ANSWER_CHARS + 1))
        StudySetValidator.validate(listOf(set.copy(flashcards = listOf(card))))
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsControlCharactersInQuestion() {
        val set = sampleSet()
        val card = set.flashcards.single().copy(prompt = "Question\u0000")
        StudySetValidator.validate(listOf(set.copy(flashcards = listOf(card))))
    }

    @Test(expected = IllegalArgumentException::class)
    fun codecRejectsMalformedBase64() {
        StudySetCodec.decode("%%%not-base64%%%")
    }

    @Test(expected = IllegalArgumentException::class)
    fun codecRejectsTruncatedPayload() {
        val encoded = StudySetCodec.encode(listOf(sampleSet()))
        StudySetCodec.decode(encoded.dropLast(8))
    }

    @Test(expected = IllegalArgumentException::class)
    fun codecRejectsTrailingPayloadBytes() {
        val encoded = StudySetCodec.encode(emptyList())
        val raw = java.util.Base64.getDecoder().decode(encoded) + byteArrayOf(1)
        StudySetCodec.decode(java.util.Base64.getEncoder().encodeToString(raw))
    }

    @Test
    fun validatorAcceptsExactFieldBoundaries() {
        val card = StudyFlashcard(
            UUID.randomUUID().toString(),
            "q".repeat(StudySetValidator.MAX_PROMPT_CHARS),
            "a".repeat(StudySetValidator.MAX_ANSWER_CHARS)
        )
        val set = StudySet(
            UUID.randomUUID().toString(),
            "t".repeat(StudySetValidator.MAX_TITLE_CHARS),
            "n".repeat(StudySetValidator.MAX_NOTES_CHARS),
            listOf(card)
        )
        assertEquals(listOf(set), StudySetCodec.decode(StudySetCodec.encode(listOf(set))))
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsMoreThanMaximumStudySets() {
        StudySetValidator.validate(List(StudySetValidator.MAX_SETS + 1) { sampleSet().copy(title = "Set $it") })
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsMoreThanMaximumCardsPerSet() {
        val set = sampleSet()
        val cards = List(StudySetValidator.MAX_CARDS_PER_SET + 1) { index ->
            StudyFlashcard(UUID.randomUUID().toString(), "Question $index", "Answer $index")
        }
        StudySetValidator.validate(listOf(set.copy(flashcards = cards)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsTotalCardCountAboveLimit() {
        val sets = List(11) { setIndex ->
            val count = if (setIndex == 10) 1 else 100
            val cards = List(count) { index ->
                StudyFlashcard(UUID.randomUUID().toString(), "Question $setIndex-$index", "Answer $setIndex-$index")
            }
            StudySet(UUID.randomUUID().toString(), "Set $setIndex", "", cards)
        }
        StudySetValidator.validate(sets)
    }

    @Test
    fun canonicalIdValidationAcceptsUuidAndRejectsMalformedValues() {
        assertTrue(StudySetValidator.isCanonicalId(UUID.randomUUID().toString()))
        assertFalse(StudySetValidator.isCanonicalId("123"))
    }

    @Test
    fun codecMigratesVersionOneStudySetsWithDefaultLearningProgress() {
        val set = sampleSet()
        val bytes = java.io.ByteArrayOutputStream()
        java.io.DataOutputStream(bytes).use { output ->
            fun write(value: String) {
                val encoded = value.toByteArray(Charsets.UTF_8)
                output.writeInt(encoded.size); output.write(encoded)
            }
            output.writeInt(1); output.writeInt(1)
            write(set.id); write(set.title); write(set.notes)
            output.writeInt(1)
            write(set.flashcards.single().id); write(set.flashcards.single().prompt); write(set.flashcards.single().answer)
        }
        val migrated = StudySetCodec.decode(java.util.Base64.getEncoder().encodeToString(bytes.toByteArray())).single()
        assertEquals(1, migrated.flashcards.single().leitnerBox)
        assertEquals(0, migrated.flashcards.single().reviewCount)
        assertEquals("", migrated.feynmanExplanation)
    }

    @Test
    fun reviewSchedulerAdvancesLeitnerBoxesWithIncreasingIntervals() {
        var card = sampleSet().flashcards.single()
        var day = 20L
        listOf(2 to 22L, 3 to 26L, 4 to 35L, 5 to 49L).forEach { (box, due) ->
            card = StudyLearningEngine.grade(card, true, day)
            assertEquals(box, card.leitnerBox)
            assertEquals(due, card.dueEpochDay)
            day = due
        }
    }

    @Test
    fun missedReviewReturnsCardToBoxOneAndSchedulesOneDayLater() {
        val card = sampleSet().flashcards.single().copy(leitnerBox = 5, dueEpochDay = 100L)
        val updated = StudyLearningEngine.grade(card, false, 100L)
        assertEquals(1, updated.leitnerBox)
        assertEquals(101L, updated.dueEpochDay)
        assertEquals(1, updated.reviewCount)
        assertEquals(0, updated.correctCount)
    }

    @Test
    fun dueCardsInterleaveStudySetsAndExcludeFutureReviews() {
        val first = sampleSet()
        val second = sampleSet().copy(title = "Chemistry")
        val future = first.flashcards.single().copy(dueEpochDay = 500L)
        val due = StudyLearningEngine.dueCards(listOf(first.copy(flashcards = first.flashcards + future), second), 10L)
        assertEquals(listOf("Biology", "Chemistry"), due.map { it.setTitle })
    }

    @Test(expected = IllegalArgumentException::class)
    fun schedulerRejectsNegativeReviewDay() {
        StudyLearningEngine.grade(sampleSet().flashcards.single(), true, -1L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsInvalidLeitnerBox() {
        val set = sampleSet()
        StudySetValidator.validate(listOf(set.copy(flashcards = listOf(set.flashcards.single().copy(leitnerBox = 6)))))
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsInvalidReviewCounters() {
        val set = sampleSet()
        StudySetValidator.validate(listOf(set.copy(flashcards = listOf(set.flashcards.single().copy(
            reviewCount = 1, correctCount = 2
        )))))
    }

    @Test
    fun focusTimerDeadlineUsesMonotonicMilliseconds() {
        assertEquals(91_000L, StudyLearningEngine.deadlineAfterSeconds(1_000L, 90))
    }

    @Test
    fun focusTimerRemainingSecondsRoundsUpWithoutLosingPartialSecond() {
        assertEquals(2, StudyLearningEngine.remainingSeconds(2_001L, 500L))
        assertEquals(1, StudyLearningEngine.remainingSeconds(1_001L, 1_000L))
        assertEquals(0, StudyLearningEngine.remainingSeconds(1_000L, 1_000L))
        assertEquals(0, StudyLearningEngine.remainingSeconds(900L, 1_000L))
    }

    @Test(expected = IllegalArgumentException::class)
    fun focusTimerRejectsNegativeMonotonicClock() {
        StudyLearningEngine.remainingSeconds(1_000L, -1L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun focusTimerRejectsUnsupportedDuration() {
        StudyLearningEngine.deadlineAfterSeconds(0L, 46 * 60)
    }

    @Test(expected = ArithmeticException::class)
    fun focusTimerRejectsDeadlineOverflow() {
        StudyLearningEngine.deadlineAfterSeconds(Long.MAX_VALUE - 500L, 1)
    }

    @Test
    fun practiceTimerDeadlineUsesMonotonicMilliseconds() {
        assertEquals(901_000L, StudyLearningEngine.deadlineAfterSeconds(1_000L, 15 * 60))
    }

    @Test
    fun practiceTimerPauseAndResumePreserveRoundedRemainingTime() {
        val deadline = StudyLearningEngine.deadlineAfterSeconds(5_000L, 900)
        val pausedSeconds = StudyLearningEngine.remainingSeconds(deadline, 125_500L)
        assertEquals(780, pausedSeconds)
        assertEquals(905_500L, StudyLearningEngine.deadlineAfterSeconds(125_500L, pausedSeconds))
    }

    @Test
    fun practiceTimerExpiresAtDeadline() {
        val deadline = StudyLearningEngine.deadlineAfterSeconds(10_000L, 900)
        assertEquals(0, StudyLearningEngine.remainingSeconds(deadline, 910_000L))
        assertEquals(0, StudyLearningEngine.remainingSeconds(deadline, 910_500L))
    }

    @Test(expected = IllegalArgumentException::class)
    fun practiceTimerRejectsNegativeClockValues() {
        StudyLearningEngine.deadlineAfterSeconds(-1L, 900)
    }

    @Test(expected = ArithmeticException::class)
    fun practiceTimerRejectsDeadlineOverflow() {
        StudyLearningEngine.deadlineAfterSeconds(Long.MAX_VALUE - 500L, 1)
    }

    @Test
    fun conceptMapParserReturnsTrimmedDirectedRelationships() {
        assertEquals(
            listOf("Cell" to "Nucleus", "Nucleus" to "DNA"),
            StudyLearningEngine.conceptMapEdges(" Cell -> Nucleus \nNucleus -> DNA ")
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun conceptMapParserRejectsMultipleArrowsInOneRelationship() {
        StudyLearningEngine.conceptMapEdges("Cell -> Nucleus -> DNA")
    }

    @Test(expected = IllegalArgumentException::class)
    fun conceptMapParserRejectsMoreThanOneHundredRelationships() {
        StudyLearningEngine.conceptMapEdges(
            (1..101).joinToString("\n") { "Concept $it -> Detail $it" }
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun conceptMapRejectsMalformedRelationship() {
        StudyLearningEngine.validateConceptMap("Cell -> ")
    }


    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsOversizedFeynmanExplanation() {
        val set = sampleSet().copy(feynmanExplanation = "x".repeat(StudySetValidator.MAX_FEYNMAN_CHARS + 1))
        StudySetValidator.validate(listOf(set))
    }

    @Test
    fun codecRoundTripsLearningProgressAndPersonalStudyFields() {
        val set = sampleSet().copy(
            feynmanExplanation = "A cell is the smallest unit of life.",
            conceptMap = "Cell -> Nucleus",
            flashcards = sampleSet().flashcards.map {
                it.copy(leitnerBox = 4, dueEpochDay = 200L, lastReviewedEpochDay = 191L,
                    reviewCount = 8, correctCount = 6)
            }
        )
        assertEquals(listOf(set), StudySetCodec.decode(StudySetCodec.encode(listOf(set))))
    }


    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsReviewCountWithoutReviewDate() {
        val set = sampleSet()
        StudySetValidator.validate(listOf(set.copy(flashcards = listOf(
            set.flashcards.single().copy(reviewCount = 1)
        ))))
    }

    @Test(expected = IllegalArgumentException::class)
    fun validatorRejectsDueDateBeforeLastReviewDate() {
        val set = sampleSet()
        StudySetValidator.validate(listOf(set.copy(flashcards = listOf(
            set.flashcards.single().copy(reviewCount = 1, correctCount = 1,
                lastReviewedEpochDay = 100L, dueEpochDay = 100L)
        ))))
    }

    @Test(expected = ArithmeticException::class)
    fun schedulerRejectsEpochDayOverflow() {
        StudyLearningEngine.grade(sampleSet().flashcards.single(), true, Long.MAX_VALUE)
    }


    @Test
    fun guidedStudyPathContainsSixOrderedStages() {
        assertEquals(6, StudyPathEngine.totalSteps)
        assertEquals("01 · Prepare", StudyPathStage.values().first().title)
        assertEquals("06 · Retain", StudyPathStage.values().last().title)
    }

    @Test
    fun guidedStudyPathStagesProvideActionableInstructions() {
        val stages = StudyPathStage.values()
        assertEquals(6, stages.size)
        assertTrue(stages.all { stage ->
            stage.title.isNotBlank() &&
                stage.summary.isNotBlank() &&
                stage.instruction.isNotBlank() &&
                stage.actionLabel.isNotBlank()
        })
    }

    @Test
    fun guidedStudyPathProgressAdvancesOneStepAtATime() {
        var completed = 0
        repeat(StudyPathEngine.totalSteps) {
            completed = StudyPathEngine.completeStep(completed)
        }
        assertEquals(StudyPathEngine.totalSteps, completed)
        assertEquals(1.0f, StudyPathEngine.progressFraction(completed), 0.0001f)
    }

    @Test
    fun guidedStudyPathCompletionIsIdempotent() {
        assertEquals(StudyPathEngine.totalSteps,
            StudyPathEngine.completeStep(StudyPathEngine.totalSteps))
        assertEquals(0.0f, StudyPathEngine.progressFraction(0), 0.0001f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun guidedStudyPathRejectsNegativeProgress() {
        StudyPathEngine.completeStep(-1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun guidedStudyPathRejectsProgressBeyondFinalStage() {
        StudyPathEngine.progressFraction(StudyPathEngine.totalSteps + 1)
    }
}
