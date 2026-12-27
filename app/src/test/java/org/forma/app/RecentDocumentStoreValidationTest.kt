package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentDocumentStoreValidationTest {
    @Test
    fun acceptsBoundedContentUri() {
        assertTrue(RecentDocumentStore.isValidDocumentUri("content://provider/document/1"))
    }

    @Test
    fun rejectsBlankOrOversizedUri() {
        assertFalse(RecentDocumentStore.isValidDocumentUri(" "))
        assertFalse(RecentDocumentStore.isValidDocumentUri("x".repeat(8_193)))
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
