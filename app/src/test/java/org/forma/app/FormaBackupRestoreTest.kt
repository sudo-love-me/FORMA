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
    fun restoresExistingVersionOnePasswordProtectedArchives() {
        val original = "Legacy FORMA backup payload".toByteArray(Charsets.UTF_8)
        val password = "correct horse battery staple".toCharArray()
        val salt = ByteArray(16) { (it + 1).toByte() }
        val iv = ByteArray(12) { (it + 11).toByte() }
        val spec = javax.crypto.spec.PBEKeySpec(password, salt, 310_000, 256)
        val keyBytes = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec).encoded
        spec.clearPassword()
        val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            javax.crypto.Cipher.ENCRYPT_MODE,
            javax.crypto.spec.SecretKeySpec(keyBytes, "AES"),
            javax.crypto.spec.GCMParameterSpec(128, iv)
        )
        cipher.updateAAD(
            byteArrayOf(0x46, 0x4f, 0x52, 0x4d, 0x41, 0x42, 0x4b, 0x31, 1)
        )
        keyBytes.fill(0)
        val legacyArchive = ByteArrayOutputStream()
        val header = java.io.DataOutputStream(legacyArchive)
        header.write(byteArrayOf(0x46, 0x4f, 0x52, 0x4d, 0x41, 0x42, 0x4b, 0x31))
        header.writeByte(1)
        header.writeInt(310_000)
        header.write(salt)
        header.write(iv)
        header.write(cipher.doFinal(original))
        header.flush()

        val restored = ByteArrayOutputStream()
        FormaBackupRestore.decryptArchiveStreams(
            ByteArrayInputStream(legacyArchive.toByteArray()),
            restored,
            password.copyOf()
        )
        assertArrayEquals(original, restored.toByteArray())
    }

    @Test
    fun unencryptedArchiveRoundTripsAndCarriesExplicitModeHeader() {
        val original = "Unencrypted FORMA document payload".toByteArray(Charsets.UTF_8)
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(original)
        val archive = ByteArrayOutputStream()

        FormaBackupRestore.writeUnencryptedArchiveStreams(
            ByteArrayInputStream(original),
            archive,
            original.size.toLong(),
            digest
        )

        val encoded = archive.toByteArray()
        assertEquals(2, encoded[8].toInt())
        assertEquals(0, encoded[9].toInt())

        val restored = ByteArrayOutputStream()
        FormaBackupRestore.decryptArchiveStreams(
            ByteArrayInputStream(encoded),
            restored,
            null
        )
        assertArrayEquals(original, restored.toByteArray())
    }

    @Test
    fun rejectsTamperedUnencryptedArchivePayload() {
        val original = "Unencrypted document".toByteArray(Charsets.UTF_8)
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(original)
        val archive = ByteArrayOutputStream()
        FormaBackupRestore.writeUnencryptedArchiveStreams(
            ByteArrayInputStream(original),
            archive,
            original.size.toLong(),
            digest
        )
        val tampered = archive.toByteArray().also { bytes ->
            bytes[bytes.lastIndex] = (bytes.last().toInt() xor 0x01).toByte()
        }

        assertThrows(Exception::class.java) {
            FormaBackupRestore.decryptArchiveStreams(
                ByteArrayInputStream(tampered),
                ByteArrayOutputStream(),
                null
            )
        }
    }

    @Test
    fun refusesToRestoreEncryptedArchiveWithoutPassword() {
        val archive = ByteArrayOutputStream()
        FormaBackupRestore.encryptArchiveStreams(
            ByteArrayInputStream("document".toByteArray()),
            archive,
            "correct horse battery staple".toCharArray()
        )

        assertThrows(IllegalArgumentException::class.java) {
            FormaBackupRestore.decryptArchiveStreams(
                ByteArrayInputStream(archive.toByteArray()),
                ByteArrayOutputStream(),
                null
            )
        }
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
