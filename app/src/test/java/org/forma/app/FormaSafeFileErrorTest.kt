package org.forma.app

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FormaSafeFileErrorTest {
    @Test
    fun securityFailureUsesGenericPermissionMessage() {
        val message = safeFormaFileError(SecurityException("content://private.provider/document/secret"), "Fallback")
        assertEquals("FORMA cannot access this item. Select it again or check the folder permission.", message)
        assertFalse(message.contains("private.provider"))
    }

    @Test
    fun ioFailureDoesNotExposeProviderExceptionDetails() {
        val message = safeFormaFileError(IOException("failed at /storage/emulated/0/private/report.pdf"), "Fallback")
        assertEquals("FORMA could not read or write this item. Check the file or destination and try again.", message)
        assertFalse(message.contains("/storage/"))
    }

    @Test
    fun otherFailuresUseOnlyTheAuthoredFallback() {
        assertEquals(
            "The workbook could not be opened. Check its format and size.",
            safeFormaFileError(IllegalArgumentException("secret parser detail"), "The workbook could not be opened. Check its format and size.")
        )
    }
}
