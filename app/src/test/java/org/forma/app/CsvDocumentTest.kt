package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CsvDocumentTest {
    @Test fun parsesCommasAndEscapedQuotes() {
        assertEquals(
            listOf(listOf("name", "note"), listOf("Ada", "said \"hello\"")),
            CsvDocument.parse("name,note\\nAda,\"said \"\"hello\"\"\"")
        )
    }

    @Test fun parsesNewlinesInsideQuotedFields() {
        assertEquals(
            listOf(listOf("first", "second"), listOf("line one\\nline two", "value")),
            CsvDocument.parse("first,second\\n\"line one\\nline two\",value")
        )
    }

    @Test fun serializesAndParsesRoundTrip() {
        val rows = listOf(
            listOf("Name", "Description"),
            listOf("Example", "comma, quote \" and newline\\ninside")
        )
        assertEquals(rows, CsvDocument.parse(CsvDocument.serialize(rows)))
    }

    @Test fun rejectsUnclosedQuotedField() {
        assertThrows(IllegalArgumentException::class.java) {
            CsvDocument.parse("name,description\\nAda,\"unfinished")
        }
    }

    @Test fun enforcesRowAndColumnLimits() {
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.parse("a\\nb", maxRows = 1) }
        assertThrows(IllegalArgumentException::class.java) { CsvDocument.parse("a,b", maxColumns = 1) }
    }
}
