package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.zip.ZipInputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.MessageDigest

class FormaDocumentStudioValidationTest {
    @Test
    fun outputVerificationAcceptsMatchingSha256Digests() {
        val bytes = "FORMA verified export".toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)

        assertTrue(toolOutputDigestsMatch(digest, digest.copyOf()))
    }

    @Test
    fun outputVerificationRejectsDifferentSha256Digests() {
        val expected = MessageDigest.getInstance("SHA-256").digest("expected".toByteArray())
        val actual = MessageDigest.getInstance("SHA-256").digest("different".toByteArray())

        assertFalse(toolOutputDigestsMatch(expected, actual))
    }

    @Test
    fun outputVerificationRejectsDifferentDigestLengths() {
        assertFalse(toolOutputDigestsMatch(ByteArray(32), ByteArray(31)))
    }

    @Test
    fun convertStudioCreatesUtf8TextWithOptionalPageSeparators() {
        val analysis = PdfToWordAnalysis(
            sourceName = "Quarterly Report.pdf",
            pageCount = 2,
            pagesWithText = 2,
            characterCount = 16,
            pageText = listOf("First page", "Second page")
        )

        val separated = createConvertStudioOutput(analysis, ConvertStudioFormat.TEXT, keepPageBreaks = true)
        assertEquals("Quarterly Report.txt", separated.fileName)
        assertEquals("text/plain", separated.mimeType)
        assertEquals("First page\n\nSecond page", String(separated.bytes, Charsets.UTF_8))

        val continuous = createConvertStudioOutput(analysis, ConvertStudioFormat.TEXT, keepPageBreaks = false)
        assertEquals("First page\nSecond page", String(continuous.bytes, Charsets.UTF_8))
    }

    @Test(expected = IllegalArgumentException::class)
    fun convertStudioRejectsPageCountAboveLimitForEveryOutputFormat() {
        val analysis = PdfToWordAnalysis(
            sourceName = "Oversized.pdf",
            pageCount = 501,
            pagesWithText = 501,
            characterCount = 501,
            pageText = List(501) { "x" }
        )
        createConvertStudioOutput(analysis, ConvertStudioFormat.TEXT, keepPageBreaks = true)
    }

    @Test
    fun convertStudioCreatesWordPackageUsingExistingConverter() {
        val analysis = PdfToWordAnalysis(
            sourceName = "Annual.pdf",
            pageCount = 1,
            pagesWithText = 1,
            characterCount = 11,
            pageText = listOf("Hello FORMA")
        )

        val output = createConvertStudioOutput(analysis, ConvertStudioFormat.WORD, keepPageBreaks = true)
        assertEquals("Annual.docx", output.fileName)
        assertEquals(DOCX_MIME, output.mimeType)

        val entries = linkedMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(output.bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val bytes = ByteArrayOutputStream()
                val buffer = ByteArray(1024)
                while (true) {
                    val count = zip.read(buffer)
                    if (count < 0) break
                    bytes.write(buffer, 0, count)
                }
                entries[entry.name] = bytes.toString(Charsets.UTF_8.name())
                zip.closeEntry()
            }
        }
        assertTrue(entries.containsKey("[Content_Types].xml"))
        assertTrue(entries["word/document.xml"].orEmpty().contains("Hello FORMA"))
    }

    @Test
    fun pageEditingAnnotationTrimsAndAcceptsBasicAsciiText() {
        assertEquals("Meeting notes 2026", validatePageEditingAnnotation("  Meeting notes 2026  "))
    }

    @Test(expected = IllegalArgumentException::class)
    fun pageEditingRejectsBlankAnnotation() {
        validatePageEditingAnnotation("   ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun pageEditingRejectsAnnotationLongerThanLimit() {
        validatePageEditingAnnotation("x".repeat(121))
    }

    @Test(expected = IllegalArgumentException::class)
    fun pageEditingRejectsNonAsciiAnnotation() {
        validatePageEditingAnnotation("Résumé")
    }

    @Test
    fun pageEditingOutputNameRemovesUnsafeFilenameCharacters() {
        val outputName = pageEditingOutputName("my:report?.pdf")
        assertEquals("my_report_-edited.pdf", outputName)
        assertFalse(outputName.contains(":"))
        assertFalse(outputName.contains("?"))
    }
}
