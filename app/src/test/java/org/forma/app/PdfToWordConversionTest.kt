package org.forma.app

import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfToWordConversionTest {
    @Test
    fun usesSafeFallbackWhenPdfProviderOmitsDisplayName() {
        assertEquals("document.pdf", safePdfDisplayName(null))
        assertEquals("document.pdf", safePdfDisplayName("  "))
        assertEquals("report.pdf", safePdfDisplayName("report.pdf"))
        assertEquals("report.pdf", safePdfDisplayName("report\u0000.pdf"))
    }

    @Test
    fun createsValidDocxPackageWithExtractedTextAndPageBreaks() {
        val bytes = createPdfToWordDocx(
            listOf("First paragraph & <heading>", "Second page text"),
            keepPageBreaks = true
        )
        val entries = unzipTextEntries(bytes)
        assertTrue(entries.containsKey("[Content_Types].xml"))
        assertTrue(entries.containsKey("_rels/.rels"))
        val document = entries["word/document.xml"] ?: error("Missing Word document part")
        assertTrue(document.contains("First paragraph &amp; &lt;heading&gt;"))
        assertTrue(document.contains("Second page text"))
        assertTrue(document.contains("<w:br w:type=\"page\"/>"))
    }

    @Test
    fun canCombinePagesWithoutInsertingPageBreaks() {
        val bytes = createPdfToWordDocx(listOf("Page one", "Page two"), keepPageBreaks = false)
        val document = unzipTextEntries(bytes)["word/document.xml"] ?: error("Missing Word document part")
        assertFalse(document.contains("<w:br w:type=\"page\"/>"))
        assertTrue(document.contains("Page one"))
        assertTrue(document.contains("Page two"))
    }

    @Test
    fun xmlEscapingPreservesUnicodeAndRemovesInvalidXmlCharacters() {
        val input = "A & B < C > D \"quote\" 'apostrophe' \u0001 " +
            String(charArrayOf('x', '\uD800', 'y')) + " 😀"
        val escaped = escapeXml10(input)
        assertTrue(escaped.contains("A &amp; B &lt; C &gt; D &quot;quote&quot; &apos;apostrophe&apos;"))
        assertTrue(escaped.contains("xy"))
        assertTrue(escaped.contains("😀"))
        assertFalse(escaped.contains("\u0001"))
        assertFalse(escaped.contains('\uD800'))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsEmptyTextDocument() {
        createPdfToWordDocx(listOf("", "  "), keepPageBreaks = true)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMoreThanFiveHundredPages() {
        createPdfToWordDocx(List(501) { if (it == 0) "text" else "" }, keepPageBreaks = true)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsTextAboveTheExtractionBudget() {
        createPdfToWordDocx(listOf("x".repeat(2_000_001)), keepPageBreaks = false)
    }


    @Test
    fun estimatesXmlBytesForEveryValidSingleByteAsciiCharacter() {
        val emptyDocument = estimatePdfToWordDocumentXmlBytes(listOf(""), keepPageBreaks = false)
        val delCharacterDocument = estimatePdfToWordDocumentXmlBytes(listOf("\u007f"), keepPageBreaks = false)
        assertEquals(emptyDocument + 1L, delCharacterDocument)
    }

    @Test
    fun rejectsNewlineHeavyTextBeforeDocxParagraphExpansion() {
        val text = "\n".repeat(200_000) + "text"
        val estimatedBytes = estimatePdfToWordDocumentXmlBytes(listOf(text), keepPageBreaks = true)
        assertTrue(estimatedBytes > 10L * 1024L * 1024L)

        val failure = runCatching {
            createPdfToWordDocx(listOf(text), keepPageBreaks = true)
        }.exceptionOrNull()
        assertTrue(failure is IllegalArgumentException)
        assertTrue(failure?.message.orEmpty().contains("10 MB output limit"))
    }

    @Test
    fun boundedWriterAcceptsTheExactCharacterLimit() {
        val writer = PdfToWordBoundedWriter(4)
        writer.write("text", 0, 4)
        assertEquals("text", writer.toString())
    }

    @Test
    fun boundedWriterRejectsTheFirstCharacterBeyondItsLimit() {
        val writer = PdfToWordBoundedWriter(4)
        writer.write("text", 0, 4)
        val failure = runCatching { writer.write("!", 0, 1) }.exceptionOrNull()
        assertTrue(failure is java.io.IOException)
        assertEquals("text", writer.toString())
    }

    private fun unzipTextEntries(bytes: ByteArray): Map<String, String> {
        val result = linkedMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                while (true) {
                    val count = zip.read(buffer)
                    if (count < 0) break
                    output.write(buffer, 0, count)
                }
                result[entry.name] = output.toString(Charsets.UTF_8.name())
                zip.closeEntry()
            }
        }
        return result
    }

    @Test
    fun safePdfErrorsNeverEchoProviderPathsOrUris() {
        val oversized = pdfToWordSafeError(
            java.io.IOException("PDF exceeds the 15 MB analysis limit: content://private.provider/secret")
        )
        assertEquals(
            "This PDF exceeds FORMA's supported analysis limits. Choose a smaller PDF and try again.",
            oversized
        )
        assertFalse(oversized.contains("private.provider"))

        val invalidHeader = pdfToWordSafeError(
            java.io.IOException("Invalid PDF header at /storage/emulated/0/private/report.pdf")
        )
        assertEquals("The selected file does not appear to be a valid PDF.", invalidHeader)
        assertFalse(invalidHeader.contains("/storage/"))
    }
}
