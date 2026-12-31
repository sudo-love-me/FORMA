package org.forma.app

import java.io.FileNotFoundException
import java.io.IOException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentRecoveryTest {
    @Test fun revokedPermissionRequiresReselection() {
        assertTrue(isRecoverableDocumentAccessFailure(SecurityException("revoked")))
    }

    @Test fun missingProviderDocumentRequiresReselection() {
        assertTrue(isRecoverableDocumentAccessFailure(FileNotFoundException("missing")))
    }

    @Test fun nestedAccessFailureRequiresReselection() {
        assertTrue(isRecoverableDocumentAccessFailure(IllegalStateException("provider", SecurityException())))
    }

    @Test fun sizeAndFormatErrorsDoNotRemoveRecentFile() {
        assertFalse(isRecoverableDocumentAccessFailure(IllegalArgumentException("too large")))
        assertFalse(isRecoverableDocumentAccessFailure(IOException("read failed")))
    }
}
