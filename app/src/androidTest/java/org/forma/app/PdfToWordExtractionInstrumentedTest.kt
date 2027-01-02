package org.forma.app

import android.content.Context
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ApplicationProvider
import androidx.core.content.FileProvider
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.runBlocking

@RunWith(AndroidJUnit4::class)
class PdfToWordExtractionInstrumentedTest {
    @Test
    fun extractsSelectableTextAndPageBoundaries() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PDFBoxResourceLoader.init(context)
        val fixture = File.createTempFile("forma-pdf-to-word-test-", ".pdf", context.cacheDir)
        try {
            PDDocument().use { document ->
                addTextPage(document, "First page text")
                addTextPage(document, "Second page text")
                document.save(fixture)
            }

            val result = runBlocking { extractPdfTextFromFile(context, fixture, "fixture.pdf") }
            assertEquals(2, result.pageCount)
            assertEquals(2, result.pagesWithText)
            assertEquals("First page text", result.pageText[0])
            assertEquals("Second page text", result.pageText[1])
        } finally {
            fixture.delete()
        }
    }

    @Test
    fun analysesPdfThroughContentResolverInputStream() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fixture = File.createTempFile("forma-pdf-to-word-uri-", ".pdf", context.cacheDir)
        try {
            PDDocument().use { document ->
                addTextPage(document, "Selected through a document URI")
                document.save(fixture)
            }

            val result = runBlocking { analysePdfForWord(context, Uri.fromFile(fixture)) }
            assertEquals(1, result.pageCount)
            assertEquals("Selected through a document URI", result.pageText.single())
        } finally {
            fixture.delete()
        }
    }

    @Test
    fun analysesPdfThroughContentProviderUri() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val externalCache = context.externalCacheDir
            ?: throw AssertionError("External app cache is unavailable for the provider fixture.")
        val fixture = File.createTempFile("forma-pdf-to-word-provider-", ".pdf", externalCache)
        try {
            PDDocument().use { document ->
                addTextPage(document, "Selected through a content provider URI")
                document.save(fixture)
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.files",
                fixture
            )
            assertEquals("content", uri.scheme)
            val result = runBlocking { analysePdfForWord(context, uri) }
            assertEquals(1, result.pageCount)
            assertEquals("Selected through a content provider URI", result.pageText.single())
        } finally {
            fixture.delete()
        }
    }

    @Test
    fun rejectsMalformedPdfBeforeParserInvocation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fixture = File.createTempFile("forma-pdf-to-word-malformed-", ".pdf", context.cacheDir)
        try {
            fixture.writeText("This is not a PDF document.")
            val failure = runCatching {
                runBlocking { analysePdfForWord(context, Uri.fromFile(fixture)) }
            }.exceptionOrNull()
            assertTrue(failure?.message.orEmpty().contains("valid PDF header"))
        } finally {
            fixture.delete()
        }
    }

    @Test
    fun promptsForAndAcceptsPasswordProtectedPdf() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PDFBoxResourceLoader.init(context)
        val fixture = File.createTempFile("forma-pdf-to-word-encrypted-", ".pdf", context.cacheDir)
        try {
            PDDocument().use { document ->
                addTextPage(document, "Protected document text")
                val policy = StandardProtectionPolicy(
                    "forma-test-owner-password",
                    "forma-test-user-password",
                    AccessPermission()
                ).apply {
                    encryptionKeyLength = 40
                }
                document.protect(policy)
                document.save(fixture)
            }

            val lockedFailure = runCatching {
                runBlocking { extractPdfTextFromFile(context, fixture, "protected.pdf") }
            }.exceptionOrNull()
            assertTrue(lockedFailure is InvalidPasswordException)

            val result = runBlocking {
                extractPdfTextFromFile(
                    context,
                    fixture,
                    "protected.pdf",
                    "forma-test-user-password"
                )
            }
            assertEquals("Protected document text", result.pageText.single())
        } finally {
            fixture.delete()
        }
    }

    @Test
    fun reportsImageOnlyOrBlankPdfWithoutClaimingOcr() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PDFBoxResourceLoader.init(context)
        val fixture = File.createTempFile("forma-pdf-to-word-empty-", ".pdf", context.cacheDir)
        try {
            PDDocument().use { document ->
                document.addPage(PDPage())
                document.save(fixture)
            }

            val failure = runCatching {
                runBlocking { extractPdfTextFromFile(context, fixture, "blank.pdf") }
            }.exceptionOrNull()
            assertTrue(failure?.message.orEmpty().contains("No selectable text"))
            assertTrue(failure?.message.orEmpty().contains("OCR is not included"))
        } finally {
            fixture.delete()
        }
    }

    @Test
    fun savesAndReadBackVerifiesGeneratedDocxBytes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val destination = File.createTempFile("forma-pdf-to-word-export-", ".docx", context.cacheDir)
        try {
            val expected = createPdfToWordDocx(
                listOf("DOCX export integrity fixture", "Second page"),
                keepPageBreaks = true
            )
            saveAndVerifyConvertStudioOutput(context, Uri.fromFile(destination), expected)

            val actual = destination.readBytes()
            assertTrue(actual.contentEquals(expected))
            java.util.zip.ZipInputStream(destination.inputStream()).use { zip ->
                val names = mutableSetOf<String>()
                var documentXml = ""
                while (true) {
                    val entry = zip.nextEntry ?: break
                    names += entry.name
                    if (entry.name == "word/document.xml") {
                        documentXml = zip.readBytes().toString(Charsets.UTF_8)
                    }
                    zip.closeEntry()
                }
                assertTrue(names.contains("[Content_Types].xml"))
                assertTrue(names.contains("_rels/.rels"))
                assertTrue(names.contains("word/document.xml"))
                assertTrue(documentXml.contains("DOCX export integrity fixture"))
            }
        } finally {
            destination.delete()
        }
    }

    private fun addTextPage(document: PDDocument, text: String) {
        val page = PDPage()
        document.addPage(page)
        PDPageContentStream(document, page).use { stream ->
            stream.beginText()
            stream.setFont(PDType1Font.HELVETICA, 12f)
            stream.newLineAtOffset(48f, 720f)
            stream.showText(text)
            stream.endText()
        }
    }
}
