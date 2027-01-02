package org.forma.app

import java.io.FilterInputStream
import java.io.FilterOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/** Bounded input stream that fails closed when a source exceeds its declared maximum. */
internal class BoundedInputStream(
    input: InputStream,
    private val maximumBytes: Long
) : FilterInputStream(input) {
    private var bytesRead = 0L

    init {
        require(maximumBytes > 0L) { "Input size limit must be positive." }
    }

    override fun read(): Int {
        if (bytesRead >= maximumBytes) {
            val extra = super.read()
            if (extra < 0) return -1
            throw IOException("The selected document exceeds the supported size.")
        }
        val value = super.read()
        if (value >= 0) bytesRead++
        return value
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (offset < 0 || length < 0 || offset > buffer.size || length > buffer.size - offset) {
            throw IndexOutOfBoundsException("Invalid input buffer range.")
        }
        if (length == 0) return 0
        val remaining = maximumBytes - bytesRead
        if (remaining <= 0L) {
            val extra = super.read()
            if (extra < 0) return -1
            throw IOException("The selected document exceeds the supported size.")
        }
        val boundedLength = minOf(length.toLong(), remaining).toInt()
        val count = super.read(buffer, offset, boundedLength)
        if (count > 0) bytesRead += count.toLong()
        return count
    }

    override fun skip(byteCount: Long): Long {
        if (byteCount <= 0L) return 0L
        val buffer = ByteArray(8 * 1024)
        var skipped = 0L
        while (skipped < byteCount) {
            val requested = minOf(buffer.size.toLong(), byteCount - skipped).toInt()
            val count = read(buffer, 0, requested)
            if (count < 0) break
            if (count == 0) continue
            skipped += count.toLong()
        }
        return skipped
    }
}

/** A fail-closed output wrapper that counts bytes before delegating writes. */
internal class LimitedOutputStream(
    output: OutputStream,
    private val maximumBytes: Long
) : FilterOutputStream(output) {
    private var bytesWritten = 0L
    private var failed = false
    private var closed = false

    init {
        require(maximumBytes >= 0L) { "Output size limit cannot be negative." }
    }

    override fun write(value: Int) {
        ensureWritable(1L)
        try {
            out.write(value)
            bytesWritten++
        } catch (failure: Exception) {
            failed = true
            throw failure
        }
    }

    override fun write(buffer: ByteArray, offset: Int, length: Int) {
        if (offset < 0 || length < 0 || offset > buffer.size || length > buffer.size - offset) {
            throw IndexOutOfBoundsException("Invalid output buffer range.")
        }
        ensureWritable(length.toLong())
        try {
            out.write(buffer, offset, length)
            bytesWritten += length
        } catch (failure: Exception) {
            failed = true
            throw failure
        }
    }

    override fun flush() {
        ensureOpen()
        try {
            out.flush()
        } catch (failure: Exception) {
            failed = true
            throw failure
        }
    }

    override fun close() {
        if (closed) return
        closed = true
        try {
            out.close()
        } catch (failure: Exception) {
            failed = true
            throw failure
        }
    }

    private fun ensureWritable(additionalBytes: Long) {
        ensureOpen()
        if (additionalBytes > maximumBytes - bytesWritten) {
            throw IOException("The generated document exceeds the configured output limit.")
        }
    }

    private fun ensureOpen() {
        if (closed) throw IOException("The output stream is closed.")
        if (failed) throw IOException("The output stream cannot be reused after a write failure.")
    }
}
