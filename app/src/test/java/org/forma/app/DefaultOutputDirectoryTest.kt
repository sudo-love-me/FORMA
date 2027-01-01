package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultOutputDirectoryTest {
    @Test
    fun optionalDefaultOutputFolderPromptWaitsForRestorationAndCanBeSkippedOnce() {
        assertEquals(false, shouldPromptForDefaultOutputDirectory(false, false, true, false))
        assertEquals(true, shouldPromptForDefaultOutputDirectory(true, false, true, false))
        assertEquals(false, shouldPromptForDefaultOutputDirectory(true, false, true, true))
        assertEquals(false, shouldPromptForDefaultOutputDirectory(true, true, true, false))
        assertEquals(false, shouldPromptForDefaultOutputDirectory(true, false, false, false))
    }

    @Test
    fun persistedGrantAcquisitionRequestsOnlyMissingFlags() {
        val required = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
            android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        val readOnly = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        val writeOnly = android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION

        assertEquals(writeOnly, missingPersistableGrantFlags(readOnly, required))
        assertEquals(required, missingPersistableGrantFlags(0, required))
        assertEquals(0, missingPersistableGrantFlags(required, required))
    }

    @Test
    fun safTreeReplacementFailsClosedWhenStoredUriCannotBeDecrypted() {
        assertEquals(false, canReplaceStoredSafTreeReference(true, false))
        assertEquals(true, canReplaceStoredSafTreeReference(false, false))
        assertEquals(true, canReplaceStoredSafTreeReference(true, true))
    }

    @Test
    fun unreadableStoredDefaultFolderReferenceCannotBeReplacedOrCleared() {
        assertEquals(false, canModifyStoredDefaultOutputReference(true, false))
        assertEquals(true, canModifyStoredDefaultOutputReference(true, true))
        assertEquals(true, canModifyStoredDefaultOutputReference(false, false))
    }

    @Test
    fun createDocumentTitleRemovesPathSeparatorsAndControlCharacters() {
        assertEquals(
            "Quarterly_Report_final.docx",
            sanitizeCreateDocumentTitle("Quarterly/Report\\final.docx")
        )
        assertEquals("My document.pdf", sanitizeCreateDocumentTitle("My document.pdf"))
    }

    @Test
    fun createDocumentTitleUsesBoundedFallbackForBlankInput() {
        assertEquals("FORMA-document", sanitizeCreateDocumentTitle("  \n  "))
    }

    @Test
    fun createDocumentTitleDoesNotSplitSurrogatePairsAtLimit() {
        val supplementaryCharacter = "\uD83D\uDE00"
        assertEquals(
            "a".repeat(254),
            sanitizeCreateDocumentTitle("a".repeat(254) + supplementaryCharacter)
        )
        assertEquals(
            "a".repeat(253) + supplementaryCharacter,
            sanitizeCreateDocumentTitle("a".repeat(253) + supplementaryCharacter + "z")
        )
    }

    @Test
    fun createDocumentTitleDoesNotReadSurrogatePairBeyondScanLimit() {
        val value = "\uD83D".repeat(1_023) + "\uD83D\uDE00" + "ignored"
        assertEquals("FORMA-document", sanitizeCreateDocumentTitle(value))
    }

    @Test
    fun createDocumentTitleRemovesUnpairedSurrogates() {
        assertEquals(
            "ab",
            sanitizeCreateDocumentTitle("a\uD83Db\uDE00")
        )
    }

    @Test
    fun createDocumentTitleBoundsScanningOfMalformedUnicode() {
        val malformedPrefix = "\uD83D".repeat(5_000)
        assertEquals(
            "FORMA-document",
            sanitizeCreateDocumentTitle(malformedPrefix + "valid")
        )
    }

    @Test
    fun createDocumentTitleIsBounded() {
        assertEquals(255, sanitizeCreateDocumentTitle("a".repeat(300)).length)
    }
}
