package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FormaSafFilesTest {
    @Test
    fun acceptsOrdinaryFileAndFolderNames() {
        assertEquals("Annual Report 2026.pdf", FormaSafFiles.validateName(" Annual Report 2026.pdf "))
        assertEquals("Scans", FormaSafFiles.validateName("Scans"))
    }

    @Test
    fun rejectsBlankNames() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateName("   ")
        }
    }

    @Test
    fun rejectsPathSeparatorsAndControlCharacters() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateName("../private")
        }
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateName("folder\\\\child")
        }
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateName("bad\nname")
        }
    }

    @Test
    fun rejectsDotSegmentsAndOverlongNames() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateName("..")
        }
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateName("a".repeat(129))
        }
    }
}
