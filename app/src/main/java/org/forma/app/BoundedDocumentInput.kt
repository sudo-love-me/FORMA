package org.forma.app

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.InterruptedIOException

/**
 * Reads a provider stream into a bounded byte array.
 *
 * The caller owns and closes [input]. Partial data is never returned after the limit is
 * exceeded, and thread interruption is checked between blocking reads.
 */
internal fun readBoundedDocumentBytes(
    input: InputStream,
    maximumBytes: Long
): ByteArray {
    require(maximumBytes in 1L..Int.MAX_VALUE.toLong()) {
        "The document read limit is outside the supported byte-array range."
    }

    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    var totalBytes = 0L

    while (true) {
        if (Thread.currentThread().isInterrupted) {
            throw InterruptedIOException("The document read was interrupted.")
        }

        val readCount = input.read(buffer)
        if (readCount < 0) break

        val count = if (readCount == 0) {
            val singleByte = input.read()
            if (singleByte < 0) break
            buffer[0] = singleByte.toByte()
            1
        } else {
            readCount
        }

        totalBytes = try {
            Math.addExact(totalBytes, count.toLong())
        } catch (overflow: ArithmeticException) {
            throw IOException("The selected document exceeds the supported size.", overflow)
        }
        if (totalBytes > maximumBytes) {
            throw IOException("The selected document exceeds the supported size.")
        }

        output.write(buffer, 0, count)
    }

    return output.toByteArray()
}
