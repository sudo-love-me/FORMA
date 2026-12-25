package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FormaBackupRestoreTest {
    @Test
    fun acceptsMinimumBackupPasswordLength() {
        FormaBackupRestore.validatePassword("123456789012".toCharArray())
    }

    @Test
    fun rejectsShortBackupPassword() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaBackupRestore.validatePassword("short".toCharArray())
        }
    }

    @Test
    fun rejectsBackupPasswordLongerThanMaximum() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaBackupRestore.validatePassword("x".repeat(129).toCharArray())
        }
    }

    @Test
    fun acceptsMaximumBackupPasswordLength() {
        FormaBackupRestore.validatePassword("x".repeat(128).toCharArray())
    }

    @Test
    fun sanitizesPathSeparatorsFromRestoredFileNames() {
        assertEquals("report.pdf", FormaBackupRestore.safeName("../report.pdf"))
        assertEquals("myreport.pdf", FormaBackupRestore.safeName("my\\report.pdf"))
    }

    @Test
    fun rejectsBlankRestoredFileNames() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaBackupRestore.safeName("   ")
        }
    }
}
