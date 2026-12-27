package org.forma.app.sheets

import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class XlsxImportBudgetTest {
    @Test
    fun acceptsCellsWithinWorkbookBudget() {
        val budget = XlsxImportBudget(maxCells = 2, maxDimensions = 2)
        budget.consumeCell()
        budget.consumeCell()
    }

    @Test
    fun rejectsCellBeyondWorkbookBudget() {
        val budget = XlsxImportBudget(maxCells = 2, maxDimensions = 2)
        budget.consumeCell()
        budget.consumeCell()
        assertThrows(IOException::class.java) { budget.consumeCell() }
    }

    @Test
    fun acceptsDimensionsWithinWorkbookBudget() {
        val budget = XlsxImportBudget(maxCells = 2, maxDimensions = 2)
        budget.consumeDimension()
        budget.consumeDimension()
    }

    @Test
    fun rejectsDimensionBeyondWorkbookBudget() {
        val budget = XlsxImportBudget(maxCells = 2, maxDimensions = 2)
        budget.consumeDimension()
        budget.consumeDimension()
        assertThrows(IOException::class.java) { budget.consumeDimension() }
    }

    @Test
    fun rejectsInvalidConfiguredBudget() {
        assertThrows(IllegalArgumentException::class.java) {
            XlsxImportBudget(maxCells = 0, maxDimensions = 1)
        }
    }
}
