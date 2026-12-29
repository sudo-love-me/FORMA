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
}
