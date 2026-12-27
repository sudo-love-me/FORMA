package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CsvDocumentTest {
    @Test fun parsesTabSeparatedClipboardCellsAndQuotedTabs() {
        assertEquals(
            listOf(listOf("Name", "Note"), listOf("Ada", "contains\t a tab"), listOf("Grace", "hello")),
            CsvDocument.parseClipboardTable("Name\tNote\nAda\t\"contains\t a tab\"\nGrace\thello\n")
        )
    }

    @Test fun pastesClipboardBlockAtSelectedCellAndExpandsTable() {
        val original = listOf(listOf("A", "B"), listOf("C", "D"))
        val pasted = listOf(listOf("x", "y"), listOf("z", "w"))
        assertEquals(
            listOf(listOf("A", "B", ""), listOf("C", "x", "y"), listOf("", "z", "w")),
            CsvDocument.paste(original, 1, 1, pasted)
        )
    }

    @Test fun rejectsClipboardPasteOutsideTableLimits() {
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.paste(emptyList(), 4999, 0, listOf(listOf("a"), listOf("b")))
        }
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.paste(emptyList(), 0, 100, listOf(listOf("a")))
        }
    }

    @Test fun parsesCommasAndEscapedQuotes() {
        assertEquals(
            listOf(listOf("name", "note"), listOf("Ada", "said \"hello\"")),
            CsvDocument.parse("name,note\nAda,\"said \"\"hello\"\"\"")
        )
    }

    @Test fun parsesNewlinesInsideQuotedFields() {
        assertEquals(
            listOf(listOf("first", "second"), listOf("line one\nline two", "value")),
            CsvDocument.parse("first,second\n\"line one\nline two\",value")
        )
    }

    @Test fun serializesAndParsesRoundTrip() {
        val rows = listOf(
            listOf("Name", "Description"),
            listOf("Example", "comma, quote \" and newline\ninside")
        )
        assertEquals(rows, CsvDocument.parse(CsvDocument.serialize(rows)))
    }

    @Test fun rejectsUnclosedQuotedField() {
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.parse("name,description\nAda,\"unfinished")
        }
    }

    @Test fun enforcesRowAndColumnLimits() {
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.parse("a\nb", maxRows = 1) }
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.parse("a,b", maxColumns = 1) }
    }

    @Test fun rejectsQuotesInsideUnquotedFields() {
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.parse("na\"me,value")
        }
    }

    @Test fun rejectsTextAfterAClosedQuotedField() {
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.parse("\"name\"suffix,value")
        }
    }


    @Test fun spreadsheetExportNeutralizesFormulaLikeCells() {
        val rows = listOf(
            listOf("=1+1", "+SUM(A1:A2)", "-1+2", "@command", "  =2+2", "ordinary"),
            listOf("-42", "+3.5", "0", "text")
        )
        assertEquals(
            listOf(
                listOf("'=1+1", "'+SUM(A1:A2)", "'-1+2", "'@command", "'  =2+2", "ordinary"),
                listOf("-42", "+3.5", "0", "text")
            ),
            CsvDocument.parse(CsvDocument.serializeForSpreadsheet(rows))
        )
    }

    @Test fun normalCsvSerializationPreservesFormulaTextExactly() {
        val rows = listOf(listOf("=1+1", "-42"))
        assertEquals(rows, CsvDocument.parse(CsvDocument.serialize(rows)))
    }

    @Test fun allowsWhitespaceAfterAClosedQuotedField() {
        assertEquals(
            listOf(listOf("name", "value")),
            CsvDocument.parse("\"name\"  ,value")
        )
    }
    @Test fun removesSelectedRowWithoutChangingOtherRows() {
        val rows = listOf(listOf("a", "b"), listOf("c", "d"), listOf("e", "f"))
        assertEquals(listOf(listOf("a", "b"), listOf("e", "f")), CsvDocument.removeRow(rows, 1))
        assertEquals(3, rows.size)
    }

    @Test fun removesSelectedColumnFromEveryRow() {
        val rows = listOf(listOf("a", "b", "c"), listOf("d", "e", "f"))
        assertEquals(listOf(listOf("a", "c"), listOf("d", "f")), CsvDocument.removeColumn(rows, 1))
    }

    @Test fun removesColumnFromRaggedRows() {
        val rows = listOf(listOf("a", "b"), listOf("c"))
        assertEquals(listOf(listOf("a"), listOf("c")), CsvDocument.removeColumn(rows, 1))
    }

    @Test fun rejectsInvalidRowOrColumnSelection() {
        val rows = listOf(listOf("a", "b"))
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.removeRow(rows, 2) }
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.removeColumn(rows, 3) }
    }

    @Test fun clearsSelectedCellWithoutChangingOriginalTable() {
        val rows = listOf(listOf("a", "b"), listOf("c", "d"))
        assertEquals(
            listOf(listOf("a", ""), listOf("c", "d")),
            CsvDocument.clearCell(rows, 0, 1)
        )
        assertEquals("b", rows[0][1])
    }

    @Test fun rejectsInvalidCellWhenClearing() {
        val rows = listOf(listOf("a", "b"))
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.clearCell(rows, 1, 0) }
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.clearCell(rows, 0, 2) }
    }

    @Test fun insertsBlankRowAboveSelectedRow() {
        val rows = listOf(listOf("a", "b"), listOf("c", "d"))
        assertEquals(
            listOf(listOf("a", "b"), listOf("", ""), listOf("c", "d")),
            CsvDocument.insertRow(rows, 1)
        )
    }

    @Test fun insertsBlankColumnBeforeSelectedColumnAndPadsShortRows() {
        val rows = listOf(listOf("a", "b"), listOf("c"))
        assertEquals(
            listOf(listOf("a", "", "b"), listOf("c", "")),
            CsvDocument.insertColumn(rows, 1)
        )
    }

    @Test fun rejectsInvalidInsertPositionsAndLimits() {
        val rows = listOf(listOf("a", "b"))
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.insertRow(rows, 2) }
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.insertColumn(rows, 3) }
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.insertRow(List(5000) { listOf("x") }, 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.insertColumn(listOf(List(100) { "x" }), 0)
        }
    }

    @Test fun rejectsCsvInputAboveOneMegabyteCharacterLimit() {
        val oversized = "x".repeat(CsvDocument.MAX_CSV_CHARACTERS + 1)
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.parse(oversized) }
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.parseClipboardTable(oversized) }
    }

    @Test fun rejectsCellsAboveExcelCellTextLimitOnParsePasteAndSerialize() {
        val oversizedCell = "x".repeat(CsvDocument.MAX_CELL_CHARACTERS + 1)
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.parse(oversizedCell) }
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.paste(emptyList(), 0, 0, listOf(listOf(oversizedCell)))
        }
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.serialize(listOf(listOf(oversizedCell)))
        }
    }

    @Test fun rejectsSerializedCsvAboveOneMegabyteLimit() {
        val cell = "x".repeat(CsvDocument.MAX_CELL_CHARACTERS)
        val rows = List(33) { listOf(cell) }
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.serialize(rows) }
    }

    @Test fun parseUtf8PreservesUnicodeText() {
        val source = "name,value\\nMiyuki,こんにちは 🌸".toByteArray(Charsets.UTF_8)
        assertEquals(
            listOf(listOf("name", "value"), listOf("Miyuki", "こんにちは 🌸")),
            CsvDocument.parseUtf8(source)
        )
    }

    @Test fun parseUtf8RejectsMalformedSequencesInsteadOfReplacingCharacters() {
        val malformed = byteArrayOf(0xC3.toByte(), 0x28)
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.parseUtf8(malformed)
        }
    }

    @Test fun parseUtf8RejectsPayloadAboveByteLimit() {
        val oversized = ByteArray(CsvDocument.MAX_CSV_CHARACTERS + 1) { 'x'.code.toByte() }
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.parseUtf8(oversized)
        }
    }

}
