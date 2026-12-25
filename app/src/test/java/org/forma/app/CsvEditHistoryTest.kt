package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvEditHistoryTest {
    @Test fun undoAndRedoRestoreCellEdits() {
        val original = listOf(listOf("Name", "Age"), listOf("Ada", "30"))
        val history = CsvEditHistory(original)
        history.record(listOf(listOf("Name", "Age"), listOf("Ada", "31")))

        assertTrue(history.canUndo)
        assertEquals(listOf(listOf("Name", "Age"), listOf("Ada", "30")), history.undo())
        assertTrue(history.canRedo)
        assertEquals(listOf(listOf("Name", "Age"), listOf("Ada", "31")), history.redo())
    }

    @Test fun undoAndRedoRestoreStructuralChanges() {
        val original = listOf(listOf("a", "b"), listOf("c", "d"))
        val history = CsvEditHistory(original)
        history.record(CsvDocument.insertRow(original, 1))
        val withRow = history.current
        history.record(CsvDocument.removeColumn(withRow, 0))

        assertEquals(withRow, history.undo())
        assertEquals(original, history.undo())
        assertEquals(withRow, history.redo())
    }

    @Test fun consecutiveTypingInOneCellIsOneUndoStep() {
        val original = listOf(listOf("Name"), listOf(""))
        val history = CsvEditHistory(original)
        history.recordCellEdit(listOf(listOf("Name"), listOf("A")), 1, 0)
        history.recordCellEdit(listOf(listOf("Name"), listOf("Ad")), 1, 0)
        history.recordCellEdit(listOf(listOf("Name"), listOf("Ada")), 1, 0)

        assertEquals(original, history.undo())
        assertEquals(listOf(listOf("Name"), listOf("Ada")), history.redo())
    }

    @Test fun typingInDifferentCellsCreatesSeparateUndoSteps() {
        val original = listOf(listOf("", ""))
        val history = CsvEditHistory(original)
        history.recordCellEdit(listOf(listOf("A", "")), 0, 0)
        history.endEditGroup()
        history.recordCellEdit(listOf(listOf("A", "B")), 0, 1)

        assertEquals(listOf(listOf("A", "")), history.undo())
        assertEquals(original, history.undo())
    }

    @Test fun noOpAtStartOfCellGroupDoesNotMergeWithEarlierHistory() {
        val original = listOf(listOf("A"))
        val history = CsvEditHistory(original)
        history.record(listOf(listOf("B")))
        history.recordCellEdit(listOf(listOf("B")), 0, 0)
        history.recordCellEdit(listOf(listOf("C")), 0, 0)

        assertEquals(listOf(listOf("B")), history.undo())
        assertEquals(original, history.undo())
    }

    @Test fun newEditAfterUndoClearsRedoHistory() {
        val history = CsvEditHistory(listOf(listOf("a")))
        history.record(listOf(listOf("b")))
        history.undo()
        history.record(listOf(listOf("c")))

        assertFalse(history.canRedo)
        assertEquals(listOf(listOf("c")), history.current)
    }

    @Test fun ignoresNoOpEditsAndHandlesEmptyHistory() {
        val original = listOf(listOf("a"))
        val history = CsvEditHistory(original)

        assertEquals(original, history.record(original))
        assertNull(history.undo())
        assertNull(history.redo())
        assertFalse(history.canUndo)
        assertFalse(history.canRedo)
    }

    @Test fun historyIsBounded() {
        val history = CsvEditHistory(listOf(listOf("0")), maxHistory = 2)
        history.record(listOf(listOf("1")))
        history.record(listOf(listOf("2")))
        history.record(listOf(listOf("3")))

        assertEquals(listOf(listOf("2")), history.undo())
        assertEquals(listOf(listOf("1")), history.undo())
        assertNull(history.undo())
    }
}
