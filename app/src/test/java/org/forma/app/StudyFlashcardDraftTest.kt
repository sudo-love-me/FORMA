package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Test

class StudyFlashcardDraftTest {
    @Test
    fun draftIsPreservedWhileTheOwningStudySetRemainsSelected() {
        val draft = StudyFlashcardDraft(
            ownerStudySetId = "set-a",
            question = "Question A",
            answer = "Answer A"
        )

        assertEquals(draft, draft.forStudySet("set-a"))
    }

    @Test
    fun switchingStudySetsClearsBothDraftFieldsAndChangesOwnership() {
        val draft = StudyFlashcardDraft(
            ownerStudySetId = "set-a",
            question = "Question A",
            answer = "Answer A"
        )

        assertEquals(
            StudyFlashcardDraft(ownerStudySetId = "set-b"),
            draft.forStudySet("set-b")
        )
    }

    @Test
    fun leavingStudySetClearsDraftAndRemovesOwnership() {
        val draft = StudyFlashcardDraft(
            ownerStudySetId = "set-a",
            question = "Question A",
            answer = "Answer A"
        )

        assertEquals(StudyFlashcardDraft(), draft.forStudySet(null))
    }
}
