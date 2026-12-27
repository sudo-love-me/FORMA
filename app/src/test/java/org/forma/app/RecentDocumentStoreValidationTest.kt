package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentDocumentStoreValidationTest {
    @Test
    fun acceptsSafAndMediaStoreContentUris() {
        assertTrue(RecentDocumentStore.isValidDocumentUri("content://provider/document/1"))
        assertTrue(RecentDocumentStore.isValidDocumentUri("content://media/external/images/media/1"))
    }

    @Test
    fun rejectsBlankOrOversizedUris() {
        assertFalse(RecentDocumentStore.isValidDocumentUri(" "))
        assertFalse(RecentDocumentStore.isValidDocumentUri("x".repeat(8_193)))
    }

    @Test
    fun rejectsNonContentUrisAndMissingAuthorities() {
        assertFalse(RecentDocumentStore.isValidDocumentUri("file:///sdcard/private.txt"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("https://example.com/document/1"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("content:///document/1"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("content://"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("content://provider"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("content://provider/document/%ZZ"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("content://provider/document/with space"))
    }

    @Test
    fun rejectsControlCharactersInUri() {
        assertFalse(RecentDocumentStore.isValidDocumentUri("content://provider/document/1\n"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("content://provider\u0000/document/1"))
    }

    @Test
    fun sanitizesAndBoundsProviderDisplayName() {
        val input = "report\u0000\n" + "x".repeat(300)
        val result = RecentDocumentStore.sanitizeDisplayName(input)
        assertFalse(result.any { Character.isISOControl(it) })
        assertEquals(255, result.length)
    }

    @Test
    fun replacesBlankDisplayNameWithSafeFallback() {
        assertEquals("Untitled file", RecentDocumentStore.sanitizeDisplayName("\u0000\n "))
    }
}
