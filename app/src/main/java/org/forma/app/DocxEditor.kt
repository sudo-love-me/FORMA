package org.forma.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@Composable
internal fun DocxEditorScreen(
    title: String,
    modifier: Modifier = Modifier,
    text: String,
    saveStatus: String?,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit
) {
    val originalText = remember(title) { text }
    var showDiscardConfirmation by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Word document", style = MaterialTheme.typography.titleLarge)
                Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = {
                if (text == originalText) onClose() else showDiscardConfirmation = true
            }) { Text("Close") }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                "Text editing only. Saving creates a new DOCX copy. Original page layout, tables, images, charts and advanced formatting are not retained by this editor.",
                modifier = Modifier.padding(14.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = { Text("Document text") },
            placeholder = { Text("Start editing your document") },
            shape = RoundedCornerShape(16.dp)
        )
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text("Save as Word document")
        }
        FormaMotionStatusText(
            text = saveStatus,
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    if (showDiscardConfirmation) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirmation = false },
            title = { Text("Discard your edits?") },
            text = { Text("Your changes have not been saved. Close without exporting a Word copy?") },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardConfirmation = false
                    onClose()
                }) { Text("Discard edits") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirmation = false }) { Text("Keep editing") }
            }
        )
    }
}

/**
 * Builds a minimal, standards-based DOCX package from plain text.
 * It deliberately creates a new copy and does not mutate the source package.
 */
internal fun createDocxFromPlainText(text: String): ByteArray {
    require(text.length <= MAX_DOCX_EDIT_CHARS) {
        "The edited document exceeds FORMA's 250,000-character limit."
    }
    require(text.isNotBlank()) { "A Word document cannot be saved without any text." }

    val documentXml = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>""")
        val normalized = text.replace("\r\n", "\n").replace('\r', '\n')
        normalized.split('\n').forEach { paragraph ->
            append("<w:p>")
            if (paragraph.isNotEmpty()) {
                append("<w:r><w:t xml:space=\"preserve\">")
                append(escapeXmlText(paragraph))
                append("</w:t></w:r>")
            }
            append("</w:p>")
        }
        append("""<w:sectPr><w:pgSz w:w="12240" w:h="15840"/><w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/></w:sectPr>""")
        append("</w:body></w:document>")
    }

    val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>"""
    val rootRelationships = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>"""
    val output = ByteArrayOutputStream()
    ZipOutputStream(output).use { zip ->
        writeDocxEntry(zip, "[Content_Types].xml", contentTypes)
        writeDocxEntry(zip, "_rels/.rels", rootRelationships)
        writeDocxEntry(zip, "word/document.xml", documentXml)
    }
    return output.toByteArray()
}

private const val MAX_DOCX_EDIT_CHARS = 250_000

private fun writeDocxEntry(zip: ZipOutputStream, name: String, value: String) {
    zip.putNextEntry(ZipEntry(name))
    zip.write(value.toByteArray(Charsets.UTF_8))
    zip.closeEntry()
}

private fun escapeXmlText(value: String): String = buildString(value.length) {
    var index = 0
    while (index < value.length) {
        val codePoint = Character.codePointAt(value, index)
        when (codePoint) {
            '&'.code -> append("&amp;")
            '<'.code -> append("&lt;")
            '>'.code -> append("&gt;")
            '"'.code -> append("&quot;")
            '\''.code -> append("&apos;")
            else -> {
                val validXmlCharacter = codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD ||
                    codePoint in 0x20..0xD7FF || codePoint in 0xE000..0xFFFD ||
                    codePoint in 0x10000..0x10FFFF
                require(validXmlCharacter) {
                    "The document contains a character that cannot be stored in a Word file."
                }
                appendCodePoint(codePoint)
            }
        }
        index += Character.charCount(codePoint)
    }
}


@Composable
internal fun PremiumExternalFileDialog(
    fileName: String,
    fileType: String,
    detail: String,
    actions: List<Pair<String, String>>,
    onAction: (String) -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("OPEN WITH FORMA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("What would you like to do?", style = MaterialTheme.typography.titleLarge)
                        Text(fileName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(fileType.uppercase(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(detail, modifier = Modifier.padding(13.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                actions.forEachIndexed { index, action ->
                    androidx.compose.material3.Card(
                        onClick = { onAction(action.second) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = if (index == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(action.first, style = MaterialTheme.typography.titleSmall, color = if (index == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                                Text(
                                    when (action.second) {
                                        "edit_docx" -> "Make changes and save a new Word copy"
                                        "read_docx" -> "Open a read-only text preview"
                                        "file_toolkit" -> "Open PDF export and utility tools"
                                        else -> detail
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (index == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text("›", style = MaterialTheme.typography.headlineSmall, color = if (index == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
            }
        }
    }
}
