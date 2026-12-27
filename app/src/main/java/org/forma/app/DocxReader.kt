package org.forma.app

import android.content.Context
import android.net.Uri
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedInputStream
import java.io.FilterInputStream
import java.io.InputStream
import java.util.zip.ZipInputStream

private const val DOCX_MAX_SOURCE_BYTES = 20L * 1024L * 1024L
private const val DOCX_MAX_ENTRIES = 256
private const val DOCX_MAX_DOCUMENT_XML_BYTES = 12L * 1024L * 1024L
private const val DOCX_MAX_EXTRACTED_CHARS = 2_000_000

internal fun readDocxText(context: Context, uri: Uri): String {
    val input = context.contentResolver.openInputStream(uri)
        ?: throw IllegalStateException("FORMA could not read this Word document.")
    input.use { source ->
        val zip = ZipInputStream(BufferedInputStream(DocxBoundedInputStream(source, DOCX_MAX_SOURCE_BYTES)))
        zip.use { archive ->
            var entryCount = 0
            var documentXml: ByteArray? = null
            var totalExpandedBytes = 0L
            while (true) {
                val entry = archive.nextEntry ?: break
                entryCount = Math.addExact(entryCount, 1)
                require(entryCount <= DOCX_MAX_ENTRIES) {
                    "This Word document contains too many package entries."
                }
                val isDocumentXml = !entry.isDirectory && entry.name == "word/document.xml"
                val output = if (isDocumentXml) java.io.ByteArrayOutputStream() else null
                val buffer = ByteArray(8192)
                var entryBytes = 0L
                while (true) {
                    val count = archive.read(buffer)
                    if (count < 0) break
                    entryBytes = Math.addExact(entryBytes, count.toLong())
                    totalExpandedBytes = Math.addExact(totalExpandedBytes, count.toLong())
                    require(totalExpandedBytes <= DOCX_MAX_SOURCE_BYTES) {
                        "The Word document expands beyond FORMA's safe reading limit."
                    }
                    if (isDocumentXml) {
                        require(entryBytes <= DOCX_MAX_DOCUMENT_XML_BYTES) {
                            "The Word document content exceeds FORMA's safe reading limit."
                        }
                        output?.write(buffer, 0, count)
                    }
                }
                if (isDocumentXml) documentXml = output?.toByteArray()
                archive.closeEntry()
            }
            val xml = documentXml ?: throw IllegalArgumentException(
                "This file is not a valid Word DOCX document."
            )
            return extractWordParagraphs(xml)
        }
    }
}

private fun extractWordParagraphs(xml: ByteArray): String {
    require(xml.size.toLong() <= DOCX_MAX_DOCUMENT_XML_BYTES) {
        "The Word document content exceeds FORMA's safe reading limit."
    }
    val parser = Xml.newPullParser()
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
    runCatching {
        parser.setFeature("http://xml.org/sax/features/external-general-entities", false)
        parser.setFeature("http://xml.org/sax/features/external-parameter-entities", false)
    }
    parser.setInput(xml.inputStream(), "UTF-8")
    val result = StringBuilder()
    var inText = false
    var inParagraph = false
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        when (event) {
            XmlPullParser.START_TAG -> when (parser.name) {
                "p" -> inParagraph = true
                "t" -> inText = true
                "tab" -> appendBounded(result, "\\t")
                "br", "cr" -> appendBounded(result, "\\n")
            }
            XmlPullParser.TEXT -> if (inText) appendBounded(result, parser.text.orEmpty())
            XmlPullParser.END_TAG -> when (parser.name) {
                "t" -> inText = false
                "p" -> {
                    if (inParagraph && (result.isEmpty() || result.last() != '\\n')) {
                        appendBounded(result, "\\n")
                    }
                    inParagraph = false
                }
            }
        }
        event = parser.next()
    }
    val text = result.toString().trim()
    require(text.isNotBlank()) {
        "No readable text was found in this Word document."
    }
    return text
}

private fun appendBounded(target: StringBuilder, value: String) {
    require(value.length <= DOCX_MAX_EXTRACTED_CHARS - target.length) {
        "The Word document contains more text than FORMA can safely display."
    }
    target.append(value)
}

private class DocxBoundedInputStream(
    input: InputStream,
    private val maximumBytes: Long
) : FilterInputStream(input) {
    private var bytesRead = 0L

    override fun read(): Int {
        val value = super.read()
        if (value >= 0) recordBytes(1)
        return value
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        val count = super.read(buffer, offset, length)
        if (count > 0) recordBytes(count)
        return count
    }

    private fun recordBytes(count: Int) {
        bytesRead = Math.addExact(bytesRead, count.toLong())
        require(bytesRead <= maximumBytes) {
            "The Word document exceeds FORMA's 20 MB source-file limit."
        }
    }
}
