package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DocumentStudioPdfReaderTest {
    @Test
    fun acceptsFirstAndLastPages() {
        assertEquals(1, parseDocumentStudioPageNumber("1", 12))
        assertEquals(12, parseDocumentStudioPageNumber("12", 12))
    }

    @Test
    fun rejectsZeroAndOutOfRangePages() {
        assertNull(parseDocumentStudioPageNumber("0", 12))
        assertNull(parseDocumentStudioPageNumber("13", 12))
        assertNull(parseDocumentStudioPageNumber("-1", 12))
    }

    @Test
    fun rejectsMalformedAndOverflowingInput() {
        assertNull(parseDocumentStudioPageNumber("", 12))
        assertNull(parseDocumentStudioPageNumber("1.5", 12))
        assertNull(parseDocumentStudioPageNumber("abc", 12))
        assertNull(parseDocumentStudioPageNumber("999999999999999999999", 12))
    }

    @Test
    fun rejectsInvalidPageCounts() {
        assertNull(parseDocumentStudioPageNumber("1", 0))
        assertNull(parseDocumentStudioPageNumber("1", -1))
        assertNull(parseDocumentStudioPageNumber("1", 20_001))
    }

    @Test
    fun acceptsSurroundingWhitespace() {
        assertEquals(3, parseDocumentStudioPageNumber(" 3 ", 12))
    }
}
