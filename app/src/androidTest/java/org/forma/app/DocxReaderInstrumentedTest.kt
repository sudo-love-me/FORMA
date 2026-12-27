package org.forma.app

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DocxReaderInstrumentedTest {
    @Test
    fun extractsParagraphsAndTabsFromDocx() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fixture = File.createTempFile("forma-docx-reader-", ".docx", context.cacheDir)
        try {
            ZipOutputStream(fixture.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("word/document.xml"))
                zip.write(
                    """<?xml version="1.0" encoding="UTF-8"?>
                    <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
                      <w:body>
                        <w:p><w:r><w:t>First paragraph</w:t></w:r></w:p>
                        <w:p><w:r><w:t>Second</w:t><w:tab/><w:t>paragraph</w:t></w:r></w:p>
                      </w:body>
                    </w:document>""".trimIndent().toByteArray(Charsets.UTF_8)
                )
                zip.closeEntry()
            }
            val text = readDocxText(context, Uri.fromFile(fixture))
            assertEquals("First paragraph\nSecond\tparagraph", text)
        } finally {
            fixture.delete()
        }
    }

    @Test
    fun rejectsNonDocxZipWithoutDocumentXml() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fixture = File.createTempFile("forma-docx-invalid-", ".docx", context.cacheDir)
        try {
            ZipOutputStream(fixture.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("not-a-word-document.txt"))
                zip.write("not a docx".toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            val failure = runCatching {
                readDocxText(context, Uri.fromFile(fixture))
            }.exceptionOrNull()
            assertTrue(failure?.message.orEmpty().contains("not a valid Word DOCX"))
        } finally {
            fixture.delete()
        }
    }

    @Test
    fun generatedDocxRoundTripsTextAndUnicodeSafely() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val expected = "Title & notes\nLess than < greater than > and quotes \"ok\"\nEmoji: 😀"
        val fixture = File.createTempFile("forma-docx-export-", ".docx", context.cacheDir)
        try {
            fixture.writeBytes(createDocxFromPlainText(expected))
            assertEquals(expected, readDocxText(context, Uri.fromFile(fixture)))
        } finally {
            fixture.delete()
        }
    }

    @Test
    fun generatedDocxRejectsOversizedText() {
        val oversized = "x".repeat(250_001)
        val failure = runCatching { createDocxFromPlainText(oversized) }.exceptionOrNull()
        assertTrue(failure?.message.orEmpty().contains("250,000-character limit"))
    }
}
