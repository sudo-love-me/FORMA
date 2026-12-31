package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultOutputDirectoryTest {
    @Test
    fun createDocumentTitleRemovesPathSeparatorsAndControlCharacters() {
        assertEquals(
            "Quarterly_Report_final.docx",
            sanitizeCreateDocumentTitle("Quarterly/Report\\\\final.docx")
        )
        assertEquals("My document.pdf", sanitizeCreateDocumentTitle("My document.pdf"))
    }

    @Test
    fun createDocumentTitleUsesBoundedFallbackForBlankInput() {
        assertEquals("FORMA-document", sanitizeCreateDocumentTitle("  \\n  "))
    }

    @Test
    fun createDocumentTitleIsBounded() {
        assertEquals(255, sanitizeCreateDocumentTitle("a".repeat(300)).length)
    }
}
