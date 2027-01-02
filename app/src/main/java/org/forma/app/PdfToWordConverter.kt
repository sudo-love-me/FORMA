package org.forma.app

import android.content.Context
import android.net.Uri
import android.util.Log
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.Writer
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

private const val PDF_TO_WORD_MAX_SOURCE_BYTES = 15L * 1024L * 1024L
private const val PDF_TO_WORD_MAX_PAGES = 500
private const val PDF_TO_WORD_MAX_TEXT_CHARS = 2_000_000
private const val PDF_TO_WORD_MAX_OUTPUT_BYTES = 10 * 1024 * 1024
private const val PDF_TO_WORD_LOG_TAG = "FormaPdfToWord"
private const val PDF_TO_WORD_MAX_PARSER_STORAGE_BYTES = 64L * 1024L * 1024L
private const val DOCX_DOCUMENT_PREFIX =
    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>"""
private const val DOCX_DOCUMENT_SUFFIX =
    """<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/></w:sectPr></w:body></w:document>"""
private const val DOCX_PARAGRAPH_PREFIX = """<w:p><w:r><w:t xml:space="preserve">"""
private const val DOCX_PARAGRAPH_SUFFIX = "</w:t></w:r></w:p>"
private const val DOCX_PAGE_BREAK_PARAGRAPH = """<w:p><w:r><w:br w:type="page"/></w:r></w:p>"""
internal const val PDF_TO_WORD_PREVIEW_CHARS = 900
internal const val DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

internal data class PdfToWordAnalysis(
    val sourceName: String,
    val pageCount: Int,
    val pagesWithText: Int,
    val characterCount: Int,
    val pageText: List<String>
)

internal suspend fun analysePdfForWord(context: Context, uri: Uri, password: String = ""): PdfToWordAnalysis {
    val coroutineContext = currentCoroutineContext()
    coroutineContext.ensureActive()
    val temporaryPdf = File.createTempFile("forma-pdf-to-word-", ".pdf", context.cacheDir)
    var stage = "metadata"
    try {
        val sourceName = queryPdfDisplayName(context, uri)
        stage = "source_read"
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(temporaryPdf).use { output ->
                val buffer = ByteArray(8192)
                var total = 0L
                val headerBytes = ByteArray(1024)
                var headerCount = 0
                while (true) {
                    coroutineContext.ensureActive()
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (headerCount < headerBytes.size) {
                        val copied = minOf(count, headerBytes.size - headerCount)
                        System.arraycopy(buffer, 0, headerBytes, headerCount, copied)
                        headerCount += copied
                    }
                    total += count
                    require(total <= PDF_TO_WORD_MAX_SOURCE_BYTES) { "PDFs larger than 15 MB are not supported yet." }
                    output.write(buffer, 0, count)
                }
                val header = String(headerBytes, 0, headerCount, Charsets.US_ASCII)
                require(total >= 5L && header.contains("%PDF-")) {
                    "The selected file does not have a valid PDF header."
                }
                output.fd.sync()
            }
        } ?: error("FORMA could not read the selected PDF.")
        coroutineContext.ensureActive()
        stage = "pdf_parse_and_text_extract"
        return extractPdfTextFromFile(context, temporaryPdf, sourceName, password)
    } catch (cancelled: kotlinx.coroutines.CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        // Diagnostic contains only a fixed processing stage and exception class; never log URI,
        // display name, document content, or password.
        Log.w(PDF_TO_WORD_LOG_TAG, "PDF analysis failed at stage=$stage exception=${failure.javaClass.simpleName}")
        throw failure
    } finally {
        if (temporaryPdf.exists() && !temporaryPdf.delete()) {
            Log.w(PDF_TO_WORD_LOG_TAG, "Temporary source PDF could not be deleted from the app cache.")
        }
    }
}

internal suspend fun extractPdfTextFromFile(
    context: Context,
    pdfFile: File,
    sourceName: String,
    password: String = ""
): PdfToWordAnalysis {
    val coroutineContext = currentCoroutineContext()
    coroutineContext.ensureActive()
    PDFBoxResourceLoader.init(context.applicationContext)
    PDDocument.load(
        pdfFile,
        password,
        MemoryUsageSetting.setupTempFileOnly(PDF_TO_WORD_MAX_PARSER_STORAGE_BYTES).setTempDir(context.cacheDir)
    ).use { document ->
        coroutineContext.ensureActive()
        val pageCount = document.numberOfPages
        require(pageCount in 1..PDF_TO_WORD_MAX_PAGES) {
            "This PDF must contain between 1 and 500 pages."
        }
        val pageText = ArrayList<String>(pageCount)
        var totalRawCharacters = 0
        var totalCharacters = 0
        var pagesWithText = 0
        for (pageIndex in 1..pageCount) {
            coroutineContext.ensureActive()
            val stripper = PDFTextStripper().apply {
                sortByPosition = true
                startPage = pageIndex
                endPage = pageIndex
            }
            val boundedWriter = PdfToWordBoundedWriter(PDF_TO_WORD_MAX_TEXT_CHARS - totalRawCharacters)
            stripper.writeText(document, boundedWriter)
            coroutineContext.ensureActive()
            val rawText = boundedWriter.toString()
            totalRawCharacters = Math.addExact(totalRawCharacters, rawText.length)
            val text = rawText.replace("\u0000", "").trim()
            totalCharacters = Math.addExact(totalCharacters, text.length)
            if (text.isNotBlank()) pagesWithText += 1
            pageText += text
        }
        require(pagesWithText > 0) {
            "No selectable text was found. This PDF may contain scanned pages; OCR is not included."
        }
        return PdfToWordAnalysis(sourceName, pageCount, pagesWithText, totalCharacters, pageText)
    }
}

internal fun safePdfDisplayName(value: String?): String {
    val normalized = value
        ?.filterNot { Character.isISOControl(it) }
        ?.trim()
        ?.take(255)
        ?.takeIf { it.isNotBlank() }
    return normalized ?: "document.pdf"
}

private fun queryPdfDisplayName(context: Context, uri: Uri): String {
    val result = try {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index) else null
            } else {
                null
            }
        }
    } catch (_: Exception) {
        // Some SAF providers do not expose metadata reliably. File reading can still proceed.
        null
    }
    return safePdfDisplayName(result)
}

internal fun pdfToWordOutputName(sourceName: String): String {
    val base = sourceName.substringBeforeLast('.', sourceName)
        .replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_")
        .trim().take(100).ifBlank { "FORMA-document" }
    return "$base.docx"
}

internal fun createPdfToWordDocx(pageText: List<String>, keepPageBreaks: Boolean): ByteArray {
    require(pageText.isNotEmpty() && pageText.size <= PDF_TO_WORD_MAX_PAGES) { "The PDF page count is outside the supported range." }
    var totalChars = 0L
    pageText.forEach { page ->
        totalChars += page.length
        require(totalChars <= PDF_TO_WORD_MAX_TEXT_CHARS) { "Extracted text exceeds the supported limit." }
    }
    require(pageText.any { it.isNotBlank() }) { "There is no selectable text to convert." }
    require(estimatePdfToWordDocumentXmlBytes(pageText, keepPageBreaks) <= PDF_TO_WORD_MAX_OUTPUT_BYTES.toLong()) {
        "The Word document exceeds the 10 MB output limit."
    }

    val documentXml = buildString {
        append(DOCX_DOCUMENT_PREFIX)
        pageText.forEachIndexed { pageIndex, page ->
            if (pageIndex > 0 && keepPageBreaks) {
                append(DOCX_PAGE_BREAK_PARAGRAPH)
            }
            page.replace("\r\n", "\n").replace('\r', '\n').split('\n').forEach { line ->
                append(DOCX_PARAGRAPH_PREFIX)
                append(escapeXml10(line))
                append(DOCX_PARAGRAPH_SUFFIX)
            }
        }
        append(DOCX_DOCUMENT_SUFFIX)
    }
    val output = ByteArrayOutputStream()
    ZipOutputStream(output).use { zip ->
        fun addEntry(name: String, value: String) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(value.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        addEntry(
            "[Content_Types].xml",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>"""
        )
        addEntry(
            "_rels/.rels",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>"""
        )
        addEntry("word/document.xml", documentXml)
    }
    val bytes = output.toByteArray()
    require(bytes.isNotEmpty() && bytes.size <= PDF_TO_WORD_MAX_OUTPUT_BYTES) {
        "The Word document exceeds the 10 MB output limit."
    }
    return bytes
}


/**
 * Estimates the UTF-8 size of the uncompressed Word document XML before splitting
 * pages into lines or allocating the XML StringBuilder. Paragraph markup can amplify
 * newline-heavy extracted text far beyond its source character count.
 */
internal fun estimatePdfToWordDocumentXmlBytes(pageText: List<String>, keepPageBreaks: Boolean): Long {
    val paragraphBytes = (
        DOCX_PARAGRAPH_PREFIX.toByteArray(Charsets.UTF_8).size +
            DOCX_PARAGRAPH_SUFFIX.toByteArray(Charsets.UTF_8).size
        ).toLong()
    var totalBytes = (
        DOCX_DOCUMENT_PREFIX.toByteArray(Charsets.UTF_8).size +
            DOCX_DOCUMENT_SUFFIX.toByteArray(Charsets.UTF_8).size
        ).toLong()

    fun addBytes(amount: Long) {
        totalBytes = try {
            Math.addExact(totalBytes, amount)
        } catch (overflow: ArithmeticException) {
            throw IllegalArgumentException("The Word document exceeds the supported output size.", overflow)
        }
        require(totalBytes <= PDF_TO_WORD_MAX_OUTPUT_BYTES.toLong()) {
            "The Word document exceeds the 10 MB output limit."
        }
    }

    pageText.forEachIndexed { pageIndex, page ->
        if (pageIndex > 0 && keepPageBreaks) {
            addBytes(DOCX_PAGE_BREAK_PARAGRAPH.toByteArray(Charsets.UTF_8).size.toLong())
        }
        addBytes(paragraphBytes)
        var index = 0
        while (index < page.length) {
            when (page[index]) {
                '\\r' -> {
                    addBytes(paragraphBytes)
                    index += if (index + 1 < page.length && page[index + 1] == '\\n') 2 else 1
                }
                '\\n' -> {
                    addBytes(paragraphBytes)
                    index += 1
                }
                else -> {
                    val codePoint = Character.codePointAt(page, index)
                    val escapedBytes = when (codePoint) {
                        0x26 -> 5L // &amp;
                        0x3C, 0x3E -> 4L // &lt; and &gt;
                        0x22, 0x27 -> 6L // &quot; and &apos;
                        0x9 -> 1L
                        0xA, 0xD -> 1L
                        in 0x20..0x7E -> 1L
                        in 0x80..0x7FF -> 2L
                        in 0x800..0xD7FF, in 0xE000..0xFFFD -> 3L
                        in 0x10000..0x10FFFF -> 4L
                        else -> 0L // Invalid XML code points are removed by escapeXml10.
                    }
                    addBytes(escapedBytes)
                    index += Character.charCount(codePoint)
                }
            }
        }
    }
    return totalBytes
}

internal fun escapeXml10(value: String): String {
    val result = StringBuilder(value.length)
    var index = 0
    while (index < value.length) {
        val codePoint = Character.codePointAt(value, index)
        index += Character.charCount(codePoint)
        val valid = codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD ||
            codePoint in 0x20..0xD7FF || codePoint in 0xE000..0xFFFD ||
            codePoint in 0x10000..0x10FFFF
        if (!valid) continue
        when (codePoint) {
            0x26 -> result.append("&amp;")
            0x3C -> result.append("&lt;")
            0x3E -> result.append("&gt;")
            0x22 -> result.append("&quot;")
            0x27 -> result.append("&apos;")
            else -> result.appendCodePoint(codePoint)
        }
    }
    return result.toString()
}

internal fun saveAndVerifyDocx(context: Context, destination: Uri, bytes: ByteArray) {
    val expectedDigest = MessageDigest.getInstance("SHA-256").digest(bytes)
    context.contentResolver.openOutputStream(destination, "wt")?.use { output ->
        output.write(bytes)
        output.flush()
    } ?: error("The selected save location could not be opened.")
        val actualDigest = context.contentResolver.openInputStream(destination)?.use { input ->
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total = Math.addExact(total, count)
                require(total <= PDF_TO_WORD_MAX_OUTPUT_BYTES) { "The saved document exceeds the supported size." }
                digest.update(buffer, 0, count)
            }
            digest.digest()
        } ?: error("The saved document could not be reopened for verification.")
        require(MessageDigest.isEqual(expectedDigest, actualDigest)) {
            "The saved document did not match the generated Word file."
        }
    runCatching { RecentDocumentStore.remember(context, destination) }
}

internal class PdfToWordBoundedWriter(private val maximumCharacters: Int) : Writer() {
    init {
        require(maximumCharacters >= 0) { "The text output limit cannot be negative." }
    }

    private val content = StringBuilder(minOf(maximumCharacters, 16_384))

    override fun write(buffer: CharArray, offset: Int, length: Int) {
        require(offset >= 0 && length >= 0 && offset <= buffer.size - length) {
            "Invalid text extraction buffer bounds."
        }
        ensureCapacity(length)
        content.append(buffer, offset, length)
    }

    override fun write(value: String, offset: Int, length: Int) {
        require(offset >= 0 && length >= 0 && offset <= value.length - length) {
            "Invalid text extraction string bounds."
        }
        ensureCapacity(length)
        content.append(value, offset, offset + length)
    }

    override fun write(value: Int) {
        ensureCapacity(1)
        content.append(value.toChar())
    }

    private fun ensureCapacity(length: Int) {
        if (length > maximumCharacters - content.length) {
            throw IOException("Extracted text exceeds the 2-million-character safety limit.")
        }
    }

    override fun flush() = Unit
    override fun close() = Unit
    override fun toString(): String = content.toString()
}

internal fun pdfToWordSafeError(failure: Exception): String {
    val message = failure.message.orEmpty()
    return when {
        failure is SecurityException ->
            "FORMA cannot access this PDF. Choose it again and grant access."
        message.contains("password", ignoreCase = true) || message.contains("encrypted", ignoreCase = true) ->
            "The PDF could not be unlocked. Check the password and try again."
        message.contains("No selectable text", ignoreCase = true) || message.contains("OCR", ignoreCase = true) ->
            "No selectable text was found. This may be a scanned PDF; OCR is not included."
        message.contains("15 MB", ignoreCase = true) ||
            message.contains("500 pages", ignoreCase = true) ||
            message.contains("2-million-character", ignoreCase = true) ||
            message.contains("10 MB", ignoreCase = true) ->
            "This PDF exceeds FORMA's supported analysis limits. Choose a smaller PDF and try again."
        message.contains("PDF header", ignoreCase = true) ->
            "The selected file does not appear to be a valid PDF."
        else ->
            "FORMA could not safely convert this PDF. Check that it is a valid, readable PDF and try again."
    }
}
