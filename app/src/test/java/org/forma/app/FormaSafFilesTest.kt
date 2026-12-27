package org.forma.app

import org.junit.Assert.assertEquals
import android.net.Uri
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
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

    @Test
    fun rejectsMovingFolderIntoItself() {
        val source = Uri.parse("content://provider/tree/root/document/root")
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateMoveTarget(source, source, true, false)
        }
    }

    @Test
    fun rejectsMovingFolderIntoDescendant() {
        val source = Uri.parse("content://provider/tree/root/document/root")
        val descendant = Uri.parse("content://provider/tree/root/document/root%2Fchild")
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateMoveTarget(source, descendant, true, true)
        }
    }

    @Test
    fun allowsMovingFolderToUnrelatedDirectory() {
        val source = Uri.parse("content://provider/tree/root/document/source")
        val target = Uri.parse("content://provider/tree/root/document/target")
        FormaSafFiles.validateMoveTarget(source, target, true, false)
        assertTrue(true)
    }
}
