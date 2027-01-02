package org.forma.app

import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.InterruptedIOException

class LibraryDocumentImporterTest {
    @Test
    fun boundedCopyPreservesBytesAndReturnsSha256() {
        val source = ByteArray(24_576) { index -> (index % 251).toByte() }
        val output = ByteArrayOutputStream()

        val result = LibraryDocumentImporter.copyBoundedStream(
            ByteArrayInputStream(source),
            output,
            source.size.toLong()
        )

        assertEquals(source.size.toLong(), result.bytesCopied)
        assertEquals(source.toList(), output.toByteArray().toList())
        assertEquals(
            "0b0dc76edcab4939c5e942e63d0eeeb2ac0a874561bfa945ed054cc4eb14b146",
            result.sha256
        )
    }

    @Test
    fun boundedCopyAcceptsEmptyDocument() {
        val output = ByteArrayOutputStream()
        val result = LibraryDocumentImporter.copyBoundedStream(
            ByteArrayInputStream(byteArrayOf()),
            output,
            1L
        )

        assertEquals(0L, result.bytesCopied)
        assertTrue(result.sha256.matches(Regex("[0-9a-f]{64}")))
        assertTrue(output.toByteArray().isEmpty())
    }

    @Test
    fun boundedCopyRejectsDataAboveLimit() {
        val output = ByteArrayOutputStream()
        val failure = runCatching {
            LibraryDocumentImporter.copyBoundedStream(
                ByteArrayInputStream(ByteArray(17) { 1 }),
                output,
                16L
            )
        }.exceptionOrNull()

        assertTrue(failure is IOException)
        assertTrue(output.size() <= 16)
    }

    @Test
    fun boundedCopyHandlesStreamsThatReturnZeroLengthReads() {
        val source = byteArrayOf(1, 2, 3)
        val input = object : InputStream() {
            private var index = 0
            private var returnZero = true

            override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                if (returnZero) {
                    returnZero = false
                    return 0
                }
                if (index >= source.size) return -1
                val count = minOf(length, source.size - index)
                System.arraycopy(source, index, buffer, offset, count)
                index += count
                return count
            }

            override fun read(): Int =
                if (index >= source.size) -1 else source[index++].toInt() and 0xff
        }
        val output = ByteArrayOutputStream()

        val result = LibraryDocumentImporter.copyBoundedStream(input, output, 3L)

        assertEquals(3L, result.bytesCopied)
        assertEquals(source.toList(), output.toByteArray().toList())
    }

    @Test
    fun importBatchAndSizeLimitsAreExplicitlyBounded() {
        assertEquals(10, LibraryDocumentImporter.MAX_SELECTED_DOCUMENTS)
        assertEquals(250L * 1024L * 1024L, LibraryDocumentImporter.MAX_DOCUMENT_BYTES)
        assertEquals(500L * 1024L * 1024L, LibraryDocumentImporter.MAX_BATCH_BYTES)
        assertEquals(30L * 1_000L, LibraryDocumentImporter.METADATA_QUERY_TIMEOUT_MILLIS)
    }

    @Test
    fun providerQueryCancellationIsRethrownUnchanged() {
        val cancellation = CancellationException("Provider query cancelled")

        val failure = runCatching {
            LibraryDocumentImporter.rethrowIfProviderQueryInterrupted(cancellation)
        }.exceptionOrNull()

        assertSame(cancellation, failure)
    }

    @Test
    fun providerQueryInterruptionIsNotConvertedToMetadataFallback() {
        val thread = Thread.currentThread()
        val wasInterrupted = thread.isInterrupted

        try {
            thread.interrupt()
            val failure = runCatching {
                LibraryDocumentImporter.rethrowIfProviderQueryInterrupted(
                    IOException("Provider query interrupted")
                )
            }.exceptionOrNull()

            assertTrue(failure is InterruptedIOException)
            assertTrue(thread.isInterrupted)
        } finally {
            if (!wasInterrupted) {
                Thread.interrupted()
            }
        }
    }

    @Test
    fun ordinaryProviderQueryFailureCanUseMetadataFallback() {
        val failure = runCatching {
            LibraryDocumentImporter.rethrowIfProviderQueryInterrupted(
                IOException("Provider metadata unavailable")
            )
        }.exceptionOrNull()

        assertNull(failure)
    }

    @Test
    fun interruptedImportStatusIsRecoveredWithoutOverwritingCompletedStatus() {
        assertEquals(
            LibraryImportStatus.INTERRUPTED,
            LibraryImportStatus.recoveryMessage(
                importActive = false,
                currentStatus = LibraryImportStatus.CHOOSING_BATCH_DESTINATIONS
            )
        )
        assertEquals(
            LibraryImportStatus.INTERRUPTED,
            LibraryImportStatus.recoveryMessage(
                importActive = false,
                currentStatus = LibraryImportStatus.COPYING_DOCUMENT
            )
        )
        assertNull(
            LibraryImportStatus.recoveryMessage(
                importActive = true,
                currentStatus = LibraryImportStatus.COPYING_DOCUMENT
            )
        )
        assertNull(
            LibraryImportStatus.recoveryMessage(
                importActive = false,
                currentStatus = "2 files copied to your FORMA library."
            )
        )
    }
}
