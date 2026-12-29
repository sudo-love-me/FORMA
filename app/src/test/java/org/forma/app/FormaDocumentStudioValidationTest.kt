package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.zip.ZipInputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.MessageDigest

class FormaDocumentStudioValidationTest {

    @Test
    fun scanPixelBudgetAcceptsExactAggregateLimit() {
        assertTrue(isWithinScanPixelBudget(22_000_000L, 2_000_000L))
    }

    @Test
    fun scanPixelBudgetRejectsAggregateLimitOverflow() {
        assertFalse(isWithinScanPixelBudget(22_000_001L, 2_000_000L))
    }

    @Test
    fun scanPixelBudgetRejectsInvalidCountersAndEmptyPages() {
        assertFalse(isWithinScanPixelBudget(-1L, 1L))
        assertFalse(isWithinScanPixelBudget(0L, 0L))
        assertFalse(isWithinScanPixelBudget(24_000_001L, 1L))
    }

    @Test
    fun scanOutputStreamAcceptsWritesUpToExactByteLimit() {
        val destination = ByteArrayOutputStream()
        LimitedOutputStream(destination, 4).use { output ->
            output.write(byteArrayOf(1, 2))
            output.write(3)
            output.write(byteArrayOf(4), 0, 1)
        }

        assertEquals(4, destination.size())
        assertTrue(destination.toByteArray().contentEquals(byteArrayOf(1, 2, 3, 4)))
    }

    @Test(expected = java.io.IOException::class)
    fun scanOutputStreamRejectsSingleByteBeyondLimit() {
        LimitedOutputStream(ByteArrayOutputStream(), 1).use { output ->
            output.write(byteArrayOf(1, 2))
        }
    }

    @Test(expected = java.io.IOException::class)
    fun scanOutputStreamRejectsBulkWriteBeyondLimitWithoutPartialWrite() {
        val destination = ByteArrayOutputStream()
        try {
            LimitedOutputStream(destination, 2).use { output ->
                output.write(byteArrayOf(1, 2))
                output.write(byteArrayOf(3))
            }
        } finally {
            assertTrue(destination.toByteArray().contentEquals(byteArrayOf(1, 2)))
        }
    }

    @Test(expected = IndexOutOfBoundsException::class)
    fun scanOutputStreamRejectsInvalidBufferRange() {
        LimitedOutputStream(ByteArrayOutputStream(), 8).use { output ->
            output.write(byteArrayOf(1, 2), 1, 2)
        }
    }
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
    fun recentDocumentUriValidationAcceptsContentProviderDocuments() {
        assertTrue(RecentDocumentStore.isValidDocumentUri("content://com.example.documents/document/primary%3Areport.pdf"))
    }

    @Test
    fun recentDocumentUriValidationRejectsNonContentAndMalformedUris() {
        assertFalse(RecentDocumentStore.isValidDocumentUri(""))
        assertFalse(RecentDocumentStore.isValidDocumentUri("https://example.com/report.pdf"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("file:///data/local/tmp/report.pdf"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("content:///missing-authority"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("content://provider"))
        assertFalse(RecentDocumentStore.isValidDocumentUri("content://provider/report\u0000.pdf"))
    }

    @Test
    fun recentDocumentUriValidationRejectsOversizedValues() {
        assertFalse(RecentDocumentStore.isValidDocumentUri("content://provider/" + "x".repeat(8200)))
    }

    @Test
    fun recentDocumentDisplayNameRemovesControlsAndBoundsLength() {
        assertEquals("Quarterly report.pdf", RecentDocumentStore.sanitizeDisplayName("  Quarterly\n report.pdf  "))
        assertEquals(255, RecentDocumentStore.sanitizeDisplayName("x".repeat(300)).length)
        assertEquals("Untitled file", RecentDocumentStore.sanitizeDisplayName("\u0000 \n "))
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
    fun pdfToWordWriterAcceptsTextUpToExactLimit() {
        val writer = PdfToWordBoundedWriter(4)
        writer.write("ab", 0, 2)
        writer.write(charArrayOf('c', 'd'), 0, 2)

        assertTrue(writer.toString() == "abcd")
    }

    @Test(expected = IOException::class)
    fun pdfToWordWriterRejectsTextBeyondLimit() {
        val writer = PdfToWordBoundedWriter(3)
        writer.write("abcd", 0, 4)
    }

    @Test(expected = IllegalArgumentException::class)
    fun pdfToWordWriterRejectsInvalidStringBounds() {
        PdfToWordBoundedWriter(8).write("abc", 2, 2)
    }

    @Test(expected = IllegalArgumentException::class)
    fun pdfToWordWriterRejectsNegativeLimit() {
        PdfToWordBoundedWriter(-1)
    }

    @Test
    fun pageEditingOutputStreamAcceptsWritesUpToExactByteLimit() {
        val output = PageEditingBoundedOutputStream(4)
        output.write(byteArrayOf(1, 2), 0, 2)
        output.write(3)
        output.write(byteArrayOf(4), 0, 1)

        assertTrue(output.toByteArray().contentEquals(byteArrayOf(1, 2, 3, 4)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun pageEditingOutputStreamRejectsWriteBeyondLimitWithoutPartialWrite() {
        PageEditingBoundedOutputStream(2).use { output ->
            output.write(byteArrayOf(1, 2))
            output.write(byteArrayOf(3))
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun pageEditingOutputStreamRejectsInvalidBufferRange() {
        PageEditingBoundedOutputStream(8).use { output ->
            output.write(byteArrayOf(1, 2), 1, 2)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun pageEditingOutputStreamRejectsNegativeLimit() {
        PageEditingBoundedOutputStream(-1)
    }

    @Test
    fun pageEditingThumbnailBoundsPortraitPageWithoutUpscaling() {
        assertEquals(PageEditingThumbnailSize(135, 180), calculatePageEditingThumbnailSize(1200, 1600))
    }

    @Test
    fun pageEditingThumbnailBoundsLandscapePageWithoutUpscaling() {
        assertEquals(PageEditingThumbnailSize(180, 101), calculatePageEditingThumbnailSize(1600, 900))
    }

    @Test
    fun pageEditingThumbnailKeepsSmallPageDimensions() {
        assertEquals(PageEditingThumbnailSize(90, 120), calculatePageEditingThumbnailSize(90, 120))
    }

    @Test(expected = IllegalArgumentException::class)
    fun pageEditingThumbnailRejectsNonPositivePageDimensions() {
        calculatePageEditingThumbnailSize(0, 120)
    }

    @Test(expected = IllegalArgumentException::class)
    fun pageEditingThumbnailRejectsExcessiveMaximumDimension() {
        calculatePageEditingThumbnailSize(120, 180, 513)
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
