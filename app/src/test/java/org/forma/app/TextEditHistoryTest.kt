package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TextEditHistoryTest {
    @Test
    fun undoAndRedoRestorePreviousText() {
        val history = TextEditHistory()
        history.record("first")
        history.record("second")

        assertEquals("second", history.undo("third"))
        assertEquals("third", history.redo("second"))
    }

    @Test
    fun recordingNewEditClearsRedoHistory() {
        val history = TextEditHistory()
        history.record("before edit")
        assertEquals("before edit", history.undo("after edit"))

        history.record("before new edit")
        assertFalse(history.canRedo)
        assertNull(history.redo("latest"))
    }

    @Test
    fun historyIsBoundedToConfiguredLimit() {
        val history = TextEditHistory(limit = 2)
        history.record("one")
        history.record("two")
        history.record("three")

        assertTrue(history.canUndo)
        assertEquals("three", history.undo("four"))
        assertEquals("two", history.undo("three"))
        assertNull(history.undo("two"))
    }

    @Test
    fun emptyHistoryDoesNotChangeState() {
        val history = TextEditHistory()
        assertFalse(history.canUndo)
        assertFalse(history.canRedo)
        assertNull(history.undo("unchanged"))
        assertNull(history.redo("unchanged"))
    }
}
