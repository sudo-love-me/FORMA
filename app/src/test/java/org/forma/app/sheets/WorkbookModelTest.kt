package org.forma.app.sheets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkbookModelTest {
    @Test fun convertsColumnReferencesAtExcelBoundaries() {
        assertEquals(CellAddress(1, 1), CellAddress.parse("A1"))
        assertEquals("Z99", CellAddress(99, 26).toString())
        assertEquals("AA1", CellAddress(1, 27).toString())
        assertEquals("XFD1048576", CellAddress(WorkbookLimits.MAX_ROWS, WorkbookLimits.MAX_COLUMNS).toString())
    }

    @Test fun rejectsInvalidAndOutOfRangeReferences() {
        listOf("", "A0", "XFE1", "A1048577", "A-1", "A1:B2", "123").forEach { value ->
            assertThrows(IllegalArgumentException::class.java) { CellAddress.parse(value) }
        }
    }

    @Test fun worksheetStoresOnlyNonBlankCells() {
        val sheet = Worksheet("s1", "Sheet1")
        val populated = sheet.withCell(CellAddress.parse("B2"), CellRecord(CellValue.Text("value")))
        assertEquals(1, populated.cells.size)
        assertEquals(CellValue.Text("value"), populated.cell(CellAddress.parse("B2")).value)
        val cleared = populated.withCell(CellAddress.parse("B2"), CellRecord(CellValue.Blank))
        assertTrue(cleared.cells.isEmpty())
        assertEquals(CellValue.Blank, cleared.cell(CellAddress.parse("B2")).value)
    }

    @Test fun workbookSupportsMultipleSheetsAndActiveSelection() {
        val workbook = Workbook.blank()
        val second = Worksheet("s2", "Budget")
        val updated = workbook.withSheet(second).withActiveSheet("s2")
        assertEquals(2, updated.sheets.size)
        assertEquals("Budget", updated.activeSheet().name)
    }

    @Test fun rejectsDuplicateSheetNamesAndHiddenActiveSheet() {
        val workbook = Workbook.blank()
        assertThrows(IllegalArgumentException::class.java) {
            workbook.withSheet(Worksheet("s2", "sheet1"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            Workbook("w", "Book", listOf(Worksheet("s1", "Sheet1", hidden = true)), "s1")
        }
    }

    @Test fun rejectsInvalidSheetNamesAndNonFiniteNumbers() {
        assertThrows(IllegalArgumentException::class.java) { Worksheet("s1", "Bad/Name") }
        assertThrows(IllegalArgumentException::class.java) { CellValue.Number(Double.NaN) }
        assertThrows(IllegalArgumentException::class.java) { CellValue.Number(Double.POSITIVE_INFINITY) }
    }

    @Test fun validatesCustomWorksheetDimensionBounds() {
        assertThrows(IllegalArgumentException::class.java) {
            Worksheet("s1", "Sheet1", columnWidths = mapOf(1 to Double.NaN))
        }
        assertThrows(IllegalArgumentException::class.java) {
            Worksheet("s1", "Sheet1", rowHeights = mapOf(1 to Double.POSITIVE_INFINITY))
        }
        assertThrows(IllegalArgumentException::class.java) {
            Worksheet(
                "s1",
                "Sheet1",
                rowHeights = (1..(WorkbookLimits.MAX_STORED_ROW_DIMENSIONS + 1)).associateWith { 15.0 }
            )
        }
    }

    @Test
    fun rejectsXmlInvalidCharactersAndUnpairedSurrogates() {
        assertThrows(IllegalArgumentException::class.java) { CellValue.Text("bad\\u0000text") }
        assertThrows(IllegalArgumentException::class.java) { CellValue.Text("bad\\u0001text") }
        assertThrows(IllegalArgumentException::class.java) { CellValue.Text("\\uD800") }
        assertThrows(IllegalArgumentException::class.java) { CellValue.Formula("=1+\\u0000") }
        assertThrows(IllegalArgumentException::class.java) { CellStyle(fontFamily = "\\uDFFF") }
        assertThrows(IllegalArgumentException::class.java) { CellStyle(numberFormat = "0\\u0001") }
        assertThrows(IllegalArgumentException::class.java) { Worksheet.validateSheetName("Bad\\u0000Name") }
    }

    @Test
    fun acceptsXmlWhitespaceAndValidSupplementaryCharacters() {
        val validText = "tab\\tline\\nreturn\\r emoji 😀"
        assertTrue(isValidXml10Text(validText))
        assertEquals(validText, CellValue.Text(validText).value)
        val formula = CellValue.Formula("=A1+1")
        assertTrue(isValidXml10Text(formula.expression))
    }

    @Test fun validatesCellTextFormulaAndStyleBounds() {
        assertThrows(IllegalArgumentException::class.java) {
            CellValue.Text("x".repeat(WorkbookLimits.MAX_CELL_TEXT_LENGTH + 1))
        }
        assertThrows(IllegalArgumentException::class.java) { CellValue.Formula("1+1") }
        assertThrows(IllegalArgumentException::class.java) { CellStyle(fontSizeSp = 100) }
    }
}
