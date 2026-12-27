package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test
    fun acceptsBoundedProviderMetadata() {
        assertTrue(
            FormaSafFiles.isSafeProviderMetadata(
                "document-id",
                "Annual Report.pdf",
                "application/pdf"
            )
        )
    }

    @Test
    fun rejectsOversizedOrControlCharacterProviderMetadata() {
        assertFalse(FormaSafFiles.isSafeProviderMetadata("x".repeat(4_097), "file.pdf", "application/pdf"))
        assertFalse(FormaSafFiles.isSafeProviderMetadata("id", "x".repeat(256), "application/pdf"))
        assertFalse(FormaSafFiles.isSafeProviderMetadata("id", "bad\nname", "application/pdf"))
        assertFalse(FormaSafFiles.isSafeProviderMetadata("id", "file.pdf", "x".repeat(256)))
    }

    @Test
    fun rejectsMovingFolderIntoItself() {
        val source = "content://provider/tree/root/document/root"
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateMoveTarget(source, source, true, false)
        }
    }

    @Test
    fun rejectsMovingFolderIntoDescendant() {
        val source = Uri.parse("content://provider/tree/root/document/root")
        val descendant = "content://provider/tree/root/document/root%2Fchild"
        assertThrows(IllegalArgumentException::class.java) {
            FormaSafFiles.validateMoveTarget(source, descendant, true, true)
        }
    }

    @Test
    fun allowsMovingFolderToUnrelatedDirectory() {
        val source = "content://provider/tree/root/document/source"
        val target = "content://provider/tree/root/document/target"
        FormaSafFiles.validateMoveTarget(source, target, true, false)
    }
}
