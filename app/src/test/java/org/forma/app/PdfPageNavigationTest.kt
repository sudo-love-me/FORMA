package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PdfPageNavigationTest {
    @Test
    fun convertsFirstAndLastValidPagesToZeroBasedIndexes() {
        assertEquals(0, parsePdfPageNumber("1", 12))
        assertEquals(11, parsePdfPageNumber("12", 12))
    }

    @Test
    fun acceptsLeadingZeroesWhenValueIsInRange() {
        assertEquals(2, parsePdfPageNumber("003", 12))
    }

    @Test
    fun rejectsZeroAndPagesBeyondDocument() {
        assertNull(parsePdfPageNumber("0", 12))
        assertNull(parsePdfPageNumber("13", 12))
    }

    @Test
    fun rejectsEmptyNonAsciiAndNonNumericInput() {
        assertNull(parsePdfPageNumber("", 12))
        assertNull(parsePdfPageNumber("١", 12))
        assertNull(parsePdfPageNumber("1.5", 12))
        assertNull(parsePdfPageNumber("-1", 12))
    }

    @Test
    fun rejectsOverflowAndExcessiveInputLength() {
        assertNull(parsePdfPageNumber("99999999999", Int.MAX_VALUE))
        assertNull(parsePdfPageNumber("2147483648", Int.MAX_VALUE))
    }

    @Test
    fun rejectsInvalidDocumentPageCount() {
        assertNull(parsePdfPageNumber("1", 0))
        assertNull(parsePdfPageNumber("1", -1))
    }
}
