package org.forma.app

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class ScanResourceLimitsTest {
    @Test
    fun boundedInputStreamAcceptsExactlyTheConfiguredLimit() {
        val input = BoundedInputStream(ByteArrayInputStream(byteArrayOf(1, 2, 3)), 3L)
        assertArrayEquals(byteArrayOf(1, 2, 3), input.readBytes())
        assertEquals(-1, input.read())
    }

    @Test
    fun boundedInputStreamRejectsAnExtraByte() {
        val input = BoundedInputStream(ByteArrayInputStream(byteArrayOf(1, 2, 3)), 2L)
        assertThrows(IOException::class.java) {
            input.readBytes()
        }
    }

    @Test
    fun boundedInputStreamCountsSkippedBytesAgainstTheLimit() {
        val input = BoundedInputStream(ByteArrayInputStream(byteArrayOf(1, 2, 3)), 2L)
        assertEquals(2L, input.skip(2L))
        assertThrows(IOException::class.java) {
            input.read()
        }
    }

    @Test
    fun boundedInputStreamRejectsNegativeOrZeroLimits() {
        assertThrows(IllegalArgumentException::class.java) {
            BoundedInputStream(ByteArrayInputStream(byteArrayOf(1)), 0L)
        }
    }

    @Test
    fun aggregatePixelBudgetAcceptsExactBoundaryAndRejectsOverflow() {
        assertTrue(isWithinScanPixelBudget(23_999_999L, 1L))
        assertTrue(isWithinScanPixelBudget(0L, 24_000_000L))
        assertFalse(isWithinScanPixelBudget(24_000_000L, 1L))
        assertFalse(isWithinScanPixelBudget(-1L, 1L))
        assertFalse(isWithinScanPixelBudget(0L, 0L))
        assertFalse(isWithinScanPixelBudget(Long.MAX_VALUE, 1L))
    }

    @Test
    fun limitedOutputStreamAllowsExactlyTheConfiguredByteLimit() {
        val destination = ByteArrayOutputStream()
        LimitedOutputStream(destination, 3L).use { output ->
            output.write(byteArrayOf(1, 2), 0, 2)
            output.write(3)
        }
        assertArrayEquals(byteArrayOf(1, 2, 3), destination.toByteArray())
    }

    @Test
    fun limitedOutputStreamRejectsOverflowBeforeWritingRejectedBytes() {
        val destination = ByteArrayOutputStream()
        val output = LimitedOutputStream(destination, 3L)
        output.write(byteArrayOf(1, 2), 0, 2)
        assertThrows(IOException::class.java) {
            output.write(byteArrayOf(3, 4), 0, 2)
        }
        assertArrayEquals(byteArrayOf(1, 2), destination.toByteArray())
        output.close()
    }

    @Test
    fun limitedOutputStreamRejectsInvalidBufferRanges() {
        val destination = ByteArrayOutputStream()
        val output = LimitedOutputStream(destination, 8L)
        assertThrows(IndexOutOfBoundsException::class.java) {
            output.write(byteArrayOf(1, 2), 1, 2)
        }
        assertTrue(destination.size() == 0)
        output.close()
    }

    @Test
    fun limitedOutputStreamRejectsNegativeLimits() {
        assertThrows(IllegalArgumentException::class.java) {
            LimitedOutputStream(ByteArrayOutputStream(), -1L)
        }
    }

    @Test
    fun limitedOutputStreamCannotBeReusedAfterPartialUnderlyingWriteFailure() {
        val destination = PartialFailureOutputStream()
        val output = LimitedOutputStream(destination, 8L)
        assertThrows(IOException::class.java) {
            output.write(byteArrayOf(1, 2), 0, 2)
        }
        assertThrows(IOException::class.java) {
            output.write(3)
        }
        assertEquals(1, destination.bytesWritten)
        output.close()
    }

    private class PartialFailureOutputStream : OutputStream() {
        var bytesWritten = 0
            private set

        override fun write(value: Int) {
            bytesWritten++
            if (bytesWritten == 1) throw IOException("Simulated partial output failure.")
        }
    }
}
