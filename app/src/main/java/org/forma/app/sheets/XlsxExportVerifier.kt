package org.forma.app.sheets

import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest

/**
 * Verifies that a Storage Access Framework destination contains the exact XLSX
 * bytes written by FORMA before its encrypted recovery draft is discarded.
 */
internal object XlsxExportVerifier {
    private const val BUFFER_SIZE = 8 * 1024
    private const val MAX_EXPORT_BYTES = 25 * 1024 * 1024

    @Throws(IOException::class)
    fun verify(expected: ByteArray, actual: InputStream) {
        if (expected.isEmpty() || expected.size > MAX_EXPORT_BYTES) {
            throw IOException("Expected workbook size is outside the supported limit.")
        }

        val expectedDigest = MessageDigest.getInstance("SHA-256").digest(expected)
        val actualDigest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(BUFFER_SIZE)
        var totalBytes = 0

        while (true) {
            val count = actual.read(buffer)
            if (count < 0) break
            if (count == 0) continue

            totalBytes = try {
                Math.addExact(totalBytes, count)
            } catch (_: ArithmeticException) {
                throw IOException("Exported workbook size overflowed the supported limit.")
            }

            if (totalBytes > expected.size || totalBytes > MAX_EXPORT_BYTES) {
                throw IOException("Exported workbook is larger than the expected file.")
            }
            actualDigest.update(buffer, 0, count)
        }

        if (totalBytes != expected.size ||
            !MessageDigest.isEqual(expectedDigest, actualDigest.digest())
        ) {
            throw IOException("Exported workbook does not match the complete workbook data.")
        }
    }
}
