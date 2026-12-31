package org.forma.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextDraftTest {
    @Test fun emptyDefaultDraftIsNotRecoverable() {
        assertFalse(TextDraft("Untitled note", "", "New text note", "Save note").hasUserContent())
    }

    @Test fun bodyTextMakesDraftRecoverable() {
        assertTrue(TextDraft("Untitled note", "Unsaved work", "New text note", "Save note").hasUserContent())
    }

    @Test fun renamedEmptyDraftIsRecoverable() {
        assertTrue(TextDraft("Meeting notes", "", "New text note", "Save note").hasUserContent())
    }

    @Test fun existingTextFileDraftRetainsItsSaveAsLabel() {
        val draft = TextDraft("Report", "Content", "Edit text file", "Save as new file")
        assertTrue(draft.hasUserContent())
        assertTrue(draft.saveLabel == "Save as new file")
    }
}
