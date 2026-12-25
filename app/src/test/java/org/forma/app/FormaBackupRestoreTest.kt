package org.forma.app

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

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
        assertEquals("report.pdf", FormaBackupRestore.safeName("my\\report.pdf"))
    }

    @Test
    fun rejectsBlankRestoredFileNames() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaBackupRestore.safeName("   ")
        }
    }
    @Test
    fun encryptedArchiveRoundTripsWithoutExposingPlaintext() {
        val original = "Sensitive FORMA document payload".toByteArray(Charsets.UTF_8)
        val password = "correct horse battery staple".toCharArray()
        val encrypted = ByteArrayOutputStream()

        FormaBackupRestore.encryptArchiveStreams(
            ByteArrayInputStream(original),
            encrypted,
            password.copyOf()
        )

        val encryptedBytes = encrypted.toByteArray()
        assertFalse(encryptedBytes.toString(Charsets.ISO_8859_1).contains("Sensitive FORMA"))
        val restored = ByteArrayOutputStream()
        FormaBackupRestore.decryptArchiveStreams(
            ByteArrayInputStream(encryptedBytes),
            restored,
            password.copyOf()
        )
        assertArrayEquals(original, restored.toByteArray())
    }

    @Test
    fun rejectsBackupEncryptedWithDifferentPassword() {
        val encrypted = ByteArrayOutputStream()
        FormaBackupRestore.encryptArchiveStreams(
            ByteArrayInputStream("document".toByteArray()),
            encrypted,
            "correct horse battery staple".toCharArray()
        )

        assertThrows(Exception::class.java) {
            FormaBackupRestore.decryptArchiveStreams(
                ByteArrayInputStream(encrypted.toByteArray()),
                ByteArrayOutputStream(),
                "incorrect horse battery staple".toCharArray()
            )
        }
    }

    @Test
    fun rejectsTamperedBackupCiphertext() {
        val encrypted = ByteArrayOutputStream()
        FormaBackupRestore.encryptArchiveStreams(
            ByteArrayInputStream("document".toByteArray()),
            encrypted,
            "correct horse battery staple".toCharArray()
        )
        val tampered = encrypted.toByteArray().also { bytes ->
            val last = bytes.lastIndex
            bytes[last] = (bytes[last].toInt() xor 0x01).toByte()
        }

        assertThrows(Exception::class.java) {
            FormaBackupRestore.decryptArchiveStreams(
                ByteArrayInputStream(tampered),
                ByteArrayOutputStream(),
                "correct horse battery staple".toCharArray()
            )
        }
    }

}
