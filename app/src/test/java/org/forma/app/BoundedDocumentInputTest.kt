package org.forma.app

import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import java.io.InterruptedIOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoundedDocumentInputTest {
    @Test
    fun readsExactlyTheConfiguredLimit() {
        val source = ByteArray(16_384) { index -> (index % 251).toByte() }

        val result = readBoundedDocumentBytes(ByteArrayInputStream(source), source.size.toLong())

        assertEquals(source.toList(), result.toList())
    }

    @Test
    fun rejectsTheFirstByteBeyondTheConfiguredLimit() {
        val source = ByteArrayInputStream(ByteArray(17) { it.toByte() })

        val failure = runCatching {
            readBoundedDocumentBytes(source, 16L)
        }.exceptionOrNull()

        assertTrue(failure is IOException)
    }

    @Test
    fun acceptsEmptyInput() {
        val result = readBoundedDocumentBytes(ByteArrayInputStream(byteArrayOf()), 1L)

        assertTrue(result.isEmpty())
    }

    @Test
    fun handlesProviderStreamsThatReturnZeroLengthReads() {
        val source = byteArrayOf(4, 8, 15, 16, 23, 42)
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

        val result = readBoundedDocumentBytes(input, source.size.toLong())

        assertEquals(source.toList(), result.toList())
    }

    @Test
    fun rejectsNonPositiveAndUnrepresentableLimits() {
        assertTrue(runCatching {
            readBoundedDocumentBytes(ByteArrayInputStream(byteArrayOf()), 0L)
        }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(runCatching {
            readBoundedDocumentBytes(ByteArrayInputStream(byteArrayOf()), Int.MAX_VALUE.toLong() + 1L)
        }.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun interruptionFailsWithoutReturningPartialBytes() {
        val wasInterrupted = Thread.currentThread().isInterrupted
        try {
            Thread.currentThread().interrupt()
            val failure = runCatching {
                readBoundedDocumentBytes(ByteArrayInputStream(byteArrayOf(1)), 8L)
            }.exceptionOrNull()
            assertTrue(failure is InterruptedIOException)
        } finally {
            if (!wasInterrupted) Thread.interrupted()
        }
    }
}
