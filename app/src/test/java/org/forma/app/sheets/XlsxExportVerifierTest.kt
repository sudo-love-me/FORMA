package org.forma.app.sheets

import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.IOException

class XlsxExportVerifierTest {
    private val expected = "FORMA workbook payload".toByteArray(Charsets.UTF_8)

    @Test
    fun acceptsExactExportedBytes() {
        XlsxExportVerifier.verify(expected, ByteArrayInputStream(expected))
    }

    @Test
    fun rejectsTruncatedExport() {
        assertThrows(IOException::class.java) {
            XlsxExportVerifier.verify(expected, ByteArrayInputStream(expected.copyOf(expected.size - 1)))
        }
    }

    @Test
    fun rejectsModifiedExport() {
        val modified = expected.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        assertThrows(IOException::class.java) {
            XlsxExportVerifier.verify(expected, ByteArrayInputStream(modified))
        }
    }

    @Test
    fun rejectsOversizedExport() {
        val oversized = expected + byteArrayOf(0x01)
        assertThrows(IOException::class.java) {
            XlsxExportVerifier.verify(expected, ByteArrayInputStream(oversized))
        }
    }

    @Test
    fun verifiesStreamsThatTemporarilyReturnZeroFromBulkRead() {
        val source = object : java.io.InputStream() {
            private var returnZero = true
            private var offset = 0

            override fun read(buffer: ByteArray, off: Int, len: Int): Int {
                if (returnZero) {
                    returnZero = false
                    return 0
                }
                if (offset >= expected.size) return -1
                val count = minOf(len, expected.size - offset)
                System.arraycopy(expected, offset, buffer, off, count)
                offset += count
                return count
            }

            override fun read(): Int {
                if (offset >= expected.size) return -1
                return expected[offset++].toInt() and 0xFF
            }
        }

        XlsxExportVerifier.verify(expected, source)
    }

    @Test
    fun rejectsEmptyExpectedPayload() {
        assertThrows(IOException::class.java) {
            XlsxExportVerifier.verify(ByteArray(0), ByteArrayInputStream(ByteArray(0)))
        }
    }
}
