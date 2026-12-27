package org.forma.app.sheets

import org.xmlpull.v1.XmlPullParser
import android.util.Xml
import java.io.ByteArrayInputStream
import java.io.IOException

/**
 * Reads and writes the bounded cell-style subset represented by CellStyle.
 * Unsupported style features (conditional formatting, themes, gradient fills,
 * borders and differential styles) are not silently mapped to unrelated styles.
 */
internal object XlsxStyleCodec {
    private data class FontSpec(
        var family: String? = null,
        var size: Int = 11,
        var bold: Boolean = false,
        var italic: Boolean = false,
        var underline: Boolean = false,
        var strike: Boolean = false,
        var color: Long? = null
    )

    private data class FillSpec(var solid: Boolean = false, var color: Long? = null)

    private data class XfSpec(
        var fontId: Int = 0,
        var fillId: Int = 0,
        var numberFormatId: Int = 0,
        var horizontal: HorizontalAlignment = HorizontalAlignment.GENERAL,
        var vertical: VerticalAlignment = VerticalAlignment.BOTTOM,
        var wrap: Boolean = false
    )

    fun toXml(styles: List<CellStyle>): String {
        require(styles.isNotEmpty() && styles.size <= 1_000) { "Workbook has too many unique cell styles." }
        val customFormats = styles.map { it.numberFormat }.filter { it != "General" }.distinct()
        require(customFormats.size <= 500) { "Workbook has too many custom number formats." }
        val formatIds = customFormats.withIndex().associate { it.value to (164 + it.index) }

        val fonts = styles.joinToString("") { style ->
            buildString {
                append("<font>")
                if (style.bold) append("<b/>")
                if (style.italic) append("<i/>")
                if (style.underline) append("<u/>")
                if (style.strikeThrough) append("<strike/>")
                append("<sz val=\"").append(style.fontSizeSp).append("\"/>")
                style.textColorArgb?.let { append("<color rgb=\"").append(argb(it)).append("\"/>") }
                append("<name val=\"").append(escape(style.fontFamily ?: "Aptos")).append("\"/>")
                append("</font>")
            }
        }
        val fills = buildString {
            append("<fill><patternFill patternType=\"none\"/></fill>")
            append("<fill><patternFill patternType=\"gray125\"/></fill>")
            styles.forEach { style ->
                if (style.fillColorArgb == null) append("<fill><patternFill patternType=\"none\"/></fill>")
                else append("<fill><patternFill patternType=\"solid\"><fgColor rgb=\"")
                    .append(argb(style.fillColorArgb)).append("\"/><bgColor indexed=\"64\"/></patternFill></fill>")
            }
        }
        val numFmts = if (customFormats.isEmpty()) "" else
            "<numFmts count=\"${customFormats.size}\">" +
                customFormats.mapIndexed { index, code ->
                    "<numFmt numFmtId=\"${164 + index}\" formatCode=\"${escape(code)}\"/>"
                }.joinToString("") + "</numFmts>"
        val xfs = styles.mapIndexed { index, style ->
            val formatId = formatIds[style.numberFormat] ?: builtInFormatId(style.numberFormat)
            val fillId = if (style.fillColorArgb == null) 0 else index + 2
            val horizontal = when (style.horizontalAlignment) {
                HorizontalAlignment.GENERAL -> "general"
                HorizontalAlignment.LEFT -> "left"
                HorizontalAlignment.CENTER -> "center"
                HorizontalAlignment.RIGHT -> "right"
            }
            val vertical = when (style.verticalAlignment) {
                VerticalAlignment.TOP -> "top"
                VerticalAlignment.CENTER -> "center"
                VerticalAlignment.BOTTOM -> "bottom"
            }
            "<xf numFmtId=\"$formatId\" fontId=\"$index\" fillId=\"$fillId\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyNumberFormat=\"1\">" +
                "<alignment horizontal=\"$horizontal\" vertical=\"$vertical\" wrapText=\"${if (style.wrapText) 1 else 0}\"/>" +
                "</xf>"
        }.joinToString("")
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
$numFmts
<fonts count="${styles.size}">$fonts</fonts>
<fills count="${styles.size + 2}">$fills</fills>
<borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
<cellXfs count="${styles.size}">$xfs</cellXfs>
</styleSheet>"""
    }

    fun fromXml(bytes: ByteArray): List<CellStyle> {
        if (bytes.isEmpty() || bytes.size > 16 * 1024 * 1024) throw IOException("Styles part exceeds the safe size limit.")
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")

        val fonts = ArrayList<FontSpec>()
        val fills = ArrayList<FillSpec>()
        val xfs = ArrayList<XfSpec>()
        val customFormats = HashMap<Int, String>()
        var currentFont: FontSpec? = null
        var currentFill: FillSpec? = null
        var currentXf: XfSpec? = null
        var inCellXfs = false

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "font" -> {
                        if (fonts.size >= 1_000) throw IOException("Workbook style limit exceeded.")
                        currentFont = FontSpec()
                    }
                    "b" -> currentFont?.bold = true
                    "i" -> currentFont?.italic = true
                    "u" -> currentFont?.underline = true
                    "strike" -> currentFont?.strike = true
                    "sz" -> currentFont?.size = parser.getAttributeValue(null, "val")?.toDoubleOrNull()?.toInt()
                        ?: throw IOException("Invalid font size in styles.")
                    "name" -> currentFont?.family = parser.getAttributeValue(null, "val")?.take(64)
                    "color" -> {
                        val rgb = parser.getAttributeValue(null, "rgb")
                        if (rgb == null && (parser.getAttributeValue(null, "theme") != null ||
                                parser.getAttributeValue(null, "indexed") != null)
                        ) throw IOException("Theme and indexed font colors are not supported yet.")
                        currentFont?.color = parseArgb(rgb)
                    }
                    "fill" -> {
                        if (fills.size >= 1_000) throw IOException("Workbook style limit exceeded.")
                        currentFill = FillSpec()
                    }
                    "patternFill" -> {
                        val pattern = parser.getAttributeValue(null, "patternType")
                        if (pattern != null && pattern !in setOf("none", "gray125", "solid")) {
                            throw IOException("Workbook uses an unsupported fill pattern.")
                        }
                        currentFill?.solid = pattern == "solid"
                    }
                    "fgColor" -> {
                        val rgb = parser.getAttributeValue(null, "rgb")
                        if (currentFill?.solid == true && rgb == null) {
                            throw IOException("Theme and indexed fill colors are not supported yet.")
                        }
                        currentFill?.color = parseArgb(rgb)
                    }
                    "numFmt" -> {
                        val id = parser.getAttributeValue(null, "numFmtId")?.toIntOrNull()
                            ?: throw IOException("Invalid custom number format identifier.")
                        val code = parser.getAttributeValue(null, "formatCode")
                            ?: throw IOException("Custom number format is missing.")
                        if (code.length > 128 || customFormats.size >= 500) throw IOException("Custom number format limit exceeded.")
                        customFormats[id] = code
                    }
                    "cellXfs" -> inCellXfs = true
                    "xf" -> if (inCellXfs) {
                        if (xfs.size >= 1_000) throw IOException("Workbook style limit exceeded.")
                        val borderId = parser.getAttributeValue(null, "borderId")?.toIntOrNull() ?: 0
                        if (borderId != 0) throw IOException("Cell borders are not supported yet.")
                        currentXf = XfSpec(
                            fontId = parser.getAttributeValue(null, "fontId")?.toIntOrNull() ?: 0,
                            fillId = parser.getAttributeValue(null, "fillId")?.toIntOrNull() ?: 0,
                            numberFormatId = parser.getAttributeValue(null, "numFmtId")?.toIntOrNull() ?: 0
                        )
                    }
                    "alignment" -> currentXf?.let { xf ->
                        xf.horizontal = when (parser.getAttributeValue(null, "horizontal")) {
                            "left" -> HorizontalAlignment.LEFT
                            "center" -> HorizontalAlignment.CENTER
                            "right" -> HorizontalAlignment.RIGHT
                            else -> HorizontalAlignment.GENERAL
                        }
                        xf.vertical = when (parser.getAttributeValue(null, "vertical")) {
                            "top" -> VerticalAlignment.TOP
                            "center" -> VerticalAlignment.CENTER
                            else -> VerticalAlignment.BOTTOM
                        }
                        val wrapText = parser.getAttributeValue(null, "wrapText")
                        xf.wrap = wrapText == "1" || wrapText == "true"
                    }
                }
            } else if (parser.eventType == XmlPullParser.END_TAG) {
                when (parser.name) {
                    "font" -> currentFont?.let { fonts += it; currentFont = null }
                    "fill" -> currentFill?.let { fills += it; currentFill = null }
                    "xf" -> if (inCellXfs) currentXf?.let { xfs += it; currentXf = null }
                    "cellXfs" -> inCellXfs = false
                }
            }
            parser.next()
        }
        if (xfs.isEmpty()) return listOf(CellStyle())
        if (xfs.size > 1_000 || fonts.size > 1_000 || fills.size > 1_000) throw IOException("Workbook style limit exceeded.")

        return xfs.map { xf ->
            val font = fonts.getOrNull(xf.fontId) ?: throw IOException("Cell style references a missing font.")
            val fill = when (xf.fillId) {
                0, 1 -> null
                else -> {
                    val fillSpec = fills.getOrNull(xf.fillId) ?: throw IOException("Cell style fill index is out of range.")
                    if (!fillSpec.solid) null else fillSpec.color
                        ?: throw IOException("Cell style fill color is invalid.")
                }
            }
            val numberFormat = customFormats[xf.numberFormatId] ?: builtInFormat(xf.numberFormatId)
            try {
                CellStyle(
                    fontFamily = font.family?.takeUnless { it == "Aptos" },
                    fontSizeSp = font.size,
                    bold = font.bold,
                    italic = font.italic,
                    underline = font.underline,
                    strikeThrough = font.strike,
                    textColorArgb = font.color,
                    fillColorArgb = fill,
                    horizontalAlignment = xf.horizontal,
                    verticalAlignment = xf.vertical,
                    wrapText = xf.wrap,
                    numberFormat = numberFormat
                )
            } catch (_: IllegalArgumentException) {
                throw IOException("Workbook contains an unsupported cell style.")
            }
        }
    }

    private fun builtInFormatId(format: String): Int = when (format) {
        "General" -> 0
        "0" -> 1
        "0.00" -> 2
        "#,##0" -> 3
        "#,##0.00" -> 4
        "0%" -> 9
        "0.00%" -> 10
        "mm-dd-yy" -> 14
        else -> 0
    }

    private fun builtInFormat(id: Int): String = when (id) {
        0 -> "General"
        1 -> "0"
        2 -> "0.00"
        3 -> "#,##0"
        4 -> "#,##0.00"
        9 -> "0%"
        10 -> "0.00%"
        14 -> "mm-dd-yy"
        else -> throw IOException("Workbook uses an unsupported built-in number format.")
    }

    private fun parseArgb(value: String?): Long? {
        val raw = value?.uppercase()?.removePrefix("#") ?: return null
        val normalized = when (raw.length) {
            6 -> "FF$raw"
            8 -> raw
            else -> return null
        }
        return normalized.toLongOrNull(16)?.takeIf { it in 0L..0xFFFFFFFFL }
    }

    private fun argb(value: Long): String = value.toString(16).uppercase().padStart(8, '0')

    private fun escape(value: String): String = buildString(value.length) {
        value.forEach { character ->
            when (character) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> if (character == '\t' || character == '\n' || character == '\r' || character.code >= 0x20) append(character)
            }
        }
    }
}
