package org.forma.app

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScanTempFileCryptoInstrumentedTest {
    @Test
    fun hardwareCapabilityProbeDoesNotLeaveKeystoreAliasBehind() {
        val keyStore = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        assertFalse(
            "Capability probe alias must not exist before the probe.",
            keyStore.containsAlias(RecentDocumentCrypto.HARDWARE_BACKED_PROBE_KEY_ALIAS)
        )

        RecentDocumentCrypto.isHardwareBackedKeyAvailable()

        assertFalse(
            "Capability probe must remove its temporary Keystore alias.",
            keyStore.containsAlias(RecentDocumentCrypto.HARDWARE_BACKED_PROBE_KEY_ALIAS)
        )
    }

    @Test
    fun encryptedTemporaryFileRoundTripsAndAuthenticatesPurposeAndContent() {
        assumeTrue("This test requires hardware-backed Android Keystore support.", RecentDocumentCrypto.isHardwareBackedKeyAvailable())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("forma-scan-crypto-test-", ".enc", context.cacheDir)
        val purpose = "scan-crypto-test-v1"
        val plaintext = "synthetic scan content that must not appear in cache".repeat(64)
            .toByteArray(StandardCharsets.UTF_8)

        try {
            RecentDocumentCrypto.createEncryptedOutputStream(file, purpose).use { output ->
                output.write(plaintext)
            }
            assertTrue(file.length() > plaintext.size)
            val encryptedText = String(file.readBytes(), StandardCharsets.ISO_8859_1)
            assertFalse(encryptedText.contains("synthetic scan content"))

            val recovered = RecentDocumentCrypto.openDecryptedInputStream(
                file,
                purpose,
                plaintext.size.toLong()
            ).use { it.readBytes() }
            assertArrayEquals(plaintext, recovered)

            assertThrows(IOException::class.java) {
                RecentDocumentCrypto.openDecryptedInputStream(
                    file,
                    "different-purpose",
                    plaintext.size.toLong()
                ).use { it.readBytes() }
            }

            val tampered = file.readBytes()
            tampered[tampered.lastIndex] = (tampered[tampered.lastIndex].toInt() xor 0x01).toByte()
            file.writeBytes(tampered)
            assertThrows(IOException::class.java) {
                RecentDocumentCrypto.openDecryptedInputStream(
                    file,
                    purpose,
                    plaintext.size.toLong()
                ).use { it.readBytes() }
            }
        } finally {
            file.delete()
        }
    }

    @Test
    fun scanPdfIsEncryptedAtRestAndContainsEveryCapturedPage() = runBlocking {
        assumeTrue("This test requires hardware-backed Android Keystore support.", RecentDocumentCrypto.isHardwareBackedKeyAvailable())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val firstPage = createEncryptedJpeg(context.cacheDir, Color.RED)
        val secondPage = createEncryptedJpeg(context.cacheDir, Color.BLUE)
        var encryptedPdf: File? = null
        var verificationPdf: File? = null
        try {
            val generatedPdf = createScanPdf(context, listOf(firstPage, secondPage))
            encryptedPdf = generatedPdf
            assertTrue(generatedPdf.isFile)
            val encryptedBytes = generatedPdf.readBytes()
            assertFalse(String(encryptedBytes, StandardCharsets.ISO_8859_1).contains("%PDF-"))

            val decryptedPdf = File.createTempFile("forma-scan-verification-", ".pdf", context.cacheDir)
            verificationPdf = decryptedPdf
            decryptedPdf.outputStream().use { output ->
                RecentDocumentCrypto.openDecryptedInputStream(
                    generatedPdf,
                    "scan-pdf-v1",
                    50L * 1024L * 1024L
                ).use { input -> input.copyTo(output) }
            }
            ParcelFileDescriptor.open(decryptedPdf, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    assertEquals(2, renderer.pageCount)
                    assertEquals(595, renderer.openPage(0).use { it.width })
                    assertEquals(595, renderer.openPage(1).use { it.width })
                }
            }
            assertTrue(firstPage.isFile)
            assertTrue(secondPage.isFile)
        } finally {
            encryptedPdf?.delete()
            verificationPdf?.delete()
            firstPage.delete()
            secondPage.delete()
        }
    }

    @Test
    fun malformedEncryptedPageIsRejectedWithoutCreatingPdf(): Unit {
        assumeTrue("This test requires hardware-backed Android Keystore support.", RecentDocumentCrypto.isHardwareBackedKeyAvailable())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val malformed = File.createTempFile("forma-scan-malformed-", ".jpg.enc", context.cacheDir)
        try {
            RecentDocumentCrypto.createEncryptedOutputStream(malformed, "scan-page-v1").use {
                it.write("not a JPEG image".toByteArray(StandardCharsets.UTF_8))
            }
            assertThrows(IOException::class.java) {
                runBlocking { createScanPdf(context, listOf(malformed)) }
            }
        } finally {
            malformed.delete()
        }
    }

    @Test
    fun refusesEncryptionWhenHardwareBackedKeystoreIsUnavailable() {
        assumeFalse(
            "This negative-path test is only applicable when hardware-backed Keystore is unavailable.",
            RecentDocumentCrypto.isHardwareBackedKeyAvailable()
        )
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("forma-scan-no-hardware-", ".enc", context.cacheDir)
        try {
            val failure = assertThrows(java.security.GeneralSecurityException::class.java) {
                RecentDocumentCrypto.createEncryptedOutputStream(file, "scan-no-hardware-test-v1")
            }
            assertEquals("Hardware-backed secure storage is unavailable.", failure.message)
            assertFalse("Incomplete encrypted output must be removed.", file.exists())
        } finally {
            file.delete()
        }
    }

    private fun createEncryptedJpeg(directory: File, color: Int): File {
        val bitmap = Bitmap.createBitmap(120, 160, Bitmap.Config.ARGB_8888)
        val jpeg = ByteArrayOutputStream()
        try {
            bitmap.eraseColor(color)
            assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, jpeg))
            val file = File.createTempFile("forma-scan-test-page-", ".jpg.enc", directory)
            RecentDocumentCrypto.createEncryptedOutputStream(file, "scan-page-v1").use { output ->
                output.write(jpeg.toByteArray())
            }
            return file
        } finally {
            bitmap.recycle()
            jpeg.toByteArray().fill(0)
        }
    }
}
