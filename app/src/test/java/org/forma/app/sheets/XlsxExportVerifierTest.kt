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
    fun rejectsEmptyExpectedPayload() {
        assertThrows(IOException::class.java) {
            XlsxExportVerifier.verify(ByteArray(0), ByteArrayInputStream(ByteArray(0)))
        }
    }
}
