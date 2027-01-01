package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentDocumentStoreTest {
    @Test fun documentIsUsableOnlyWithPersistedReadPermission() {
        val document = RecentDocument("content://provider/document/42", "Report.pdf")
        assertTrue(document.hasPersistedReadAccess(setOf("content://provider/document/42")))
        assertFalse(document.hasPersistedReadAccess(emptySet()))
    }

    @Test fun blankUriIsNeverUsable() {
        val document = RecentDocument("", "Untitled file")
        assertFalse(document.hasPersistedReadAccess(setOf("")))
    }

    @Test fun permissionForAnotherUriDoesNotKeepEntry() {
        val document = RecentDocument("content://provider/document/42", "Report.pdf")
        assertFalse(document.hasPersistedReadAccess(setOf("content://provider/document/99")))
    }

    @Test fun displayNameRemainsAssociatedWithUri() {
        val document = RecentDocument("content://provider/document/42", "Report.pdf")
        assertEquals("Report.pdf", document.displayName)
    }

    @Test fun documentImportStatusIsVisibleForPartialOrFailedImports() {
        assertEquals(
            "2 file(s) added. 1 could not be added. Check file access and secure storage, then retry.",
            documentImportStatusMessage(importedCount = 2, failedCount = 1)
        )
        assertEquals(
            "No files were added. Check the selected file access and secure storage, then try again.",
            documentImportStatusMessage(importedCount = 0, failedCount = 1)
        )
        assertEquals(null, documentImportStatusMessage(importedCount = 2, failedCount = 0))
        assertEquals(null, documentImportStatusMessage(importedCount = 0, failedCount = 0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun documentImportStatusRejectsNegativeCounts() {
        documentImportStatusMessage(importedCount = -1, failedCount = 0)
    }

    @Test fun newlyAcquiredGrantIsReleasedOnlyWhenNoReferencesRemain() {
        assertTrue(shouldReleaseNewlyAcquiredDocumentGrant(
            newlyAcquired = true,
            recentReference = false,
            collectionReference = false
        ))
        assertFalse(shouldReleaseNewlyAcquiredDocumentGrant(
            newlyAcquired = false,
            recentReference = false,
            collectionReference = false
        ))
        assertFalse(shouldReleaseNewlyAcquiredDocumentGrant(
            newlyAcquired = true,
            recentReference = true,
            collectionReference = false
        ))
        assertFalse(shouldReleaseNewlyAcquiredDocumentGrant(
            newlyAcquired = true,
            recentReference = false,
            collectionReference = true
        ))
    }

    @Test fun unknownEncryptedReferenceStatePreservesNewlyAcquiredGrant() {
        assertFalse(shouldReleaseNewlyAcquiredDocumentGrant(
            newlyAcquired = true,
            recentReference = null,
            collectionReference = false
        ))
        assertFalse(shouldReleaseNewlyAcquiredDocumentGrant(
            newlyAcquired = true,
            recentReference = false,
            collectionReference = null
        ))
    }
}
