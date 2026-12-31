package org.forma.app.sheets

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlSerializer
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Bounded OOXML subset codec. It never resolves external relationships, macros,
 * embedded objects, or external data connections. Unsupported workbook parts are
 * rejected rather than silently discarded during an edit/save round trip.
 *
 * Supported interchange: workbook metadata, multiple worksheets, shared/inline
 * strings, numeric, boolean, formula, and cached formula result values.
 * Styles, charts, tables, validations, names, comments, images and advanced
 * workbook extensions are not preserved in this first codec milestone.
 */
internal class XlsxImportBudget(
    maxCells: Int = WorkbookLimits.MAX_STORED_CELLS_PER_WORKBOOK,
    maxDimensions: Int = WorkbookLimits.MAX_STORED_DIMENSIONS_PER_WORKBOOK
) {
    private var remainingCells = maxCells
    private var remainingDimensions = maxDimensions

    init {
        require(maxCells in 1..WorkbookLimits.MAX_STORED_CELLS_PER_WORKBOOK)
        require(maxDimensions in 1..WorkbookLimits.MAX_STORED_DIMENSIONS_PER_WORKBOOK)
    }

    fun consumeCell() {
        if (remainingCells <= 0) throw IOException("Workbook exceeds the total stored-cell limit.")
        remainingCells--
    }

    fun consumeDimension() {
        if (remainingDimensions <= 0) throw IOException("Workbook exceeds the total row and column dimension limit.")
        remainingDimensions--
    }
}

object XlsxCodec {
    private const val MAX_COMPRESSED_BYTES = 25 * 1024 * 1024
    private const val MAX_EXPANDED_BYTES = 80 * 1024 * 1024
    private const val MAX_ENTRIES = 2_000
    private const val MAX_XML_PART_BYTES = 16 * 1024 * 1024
    private const val MAX_SHARED_STRINGS = 200_000
    private const val MAX_RELATIONSHIPS = 300
    private val UNSUPPORTED_WORKBOOK_ELEMENTS = setOf(
        "definedNames", "externalReferences", "pivotCaches", "connections", "extLst"
    )
    private val UNSUPPORTED_WORKSHEET_ELEMENTS = setOf(
        "mergeCells", "conditionalFormatting", "dataValidations", "hyperlinks",
        "autoFilter", "sheetProtection", "drawing", "legacyDrawing", "legacyDrawingHF",
        "tableParts", "extLst", "ignoredErrors", "smartTags", "customSheetViews",
        "oleObjects", "controls", "picture", "webPublishItems", "cellWatches",
        "scenarios", "dataConsolidate", "rowBreaks", "colBreaks", "pageMargins",
        "pageSetup", "printOptions", "headerFooter"
    )
    private val UNSUPPORTED_RICH_TEXT_ELEMENTS = setOf("r", "rPr", "phoneticPr", "phoneticRun")
    private val ALLOWED_PACKAGE_PARTS = setOf(
        "[Content_Types].xml", "_rels/.rels", "docProps/app.xml", "docProps/core.xml",
        "xl/workbook.xml", "xl/_rels/workbook.xml.rels", "xl/styles.xml",
        "xl/sharedStrings.xml", "xl/calcChain.xml"
    )
    private val WORKSHEET_PART_PATTERN = Regex("^xl/worksheets/[A-Za-z0-9_.-]+\\.xml$")
    private val THEME_PART_PATTERN = Regex("^xl/theme/theme[0-9]+\\.xml$")

    fun import(bytes: ByteArray, workbookName: String = "Imported workbook", workbookId: String? = null): Workbook {
        require(bytes.isNotEmpty() && bytes.size <= MAX_COMPRESSED_BYTES) { "Workbook file size is outside the supported limit." }
        val entries = readArchive(bytes)
        validatePackageParts(entries.keys)
        val workbookXml = entries["xl/workbook.xml"] ?: throw IOException("This file is not a supported XLSX workbook.")
        val relationshipsXml = entries["xl/_rels/workbook.xml.rels"] ?: throw IOException("Workbook relationships are missing.")
        val relationships = parseRelationships(relationshipsXml)
        val sharedStrings = entries["xl/sharedStrings.xml"]?.let(::parseSharedStrings).orEmpty()
        val styles = entries["xl/styles.xml"]?.let(XlsxStyleCodec::fromXml) ?: listOf(CellStyle())
        val workbookSheetInfo = parseWorkbookSheets(workbookXml)
        val sheets = workbookSheetInfo.sheets
        require(sheets.isNotEmpty() && sheets.size <= WorkbookLimits.MAX_SHEETS) { "Workbook worksheet count is unsupported." }

        val importBudget = XlsxImportBudget()
        val worksheets = sheets.mapIndexed { index, sheetInfo ->
            val target = relationships[sheetInfo.relationshipId]
                ?: throw IOException("A worksheet relationship is missing.")
            val path = resolveWorksheetPath(target)
            val sheetBytes = entries[path] ?: throw IOException("A worksheet part is missing.")
            parseWorksheet(sheetBytes, "sheet-${index + 1}", sheetInfo.name, sharedStrings, sheetInfo.hidden, styles, importBudget)
        }
        val activeSheet = worksheets.getOrNull(workbookSheetInfo.activeTab)
            ?.takeUnless { it.hidden } ?: throw IOException("The workbook has no visible active worksheet.")
        val resolvedWorkbookId = workbookId ?: "workbook-" + java.util.UUID.randomUUID().toString()
        require(resolvedWorkbookId.isNotBlank() && resolvedWorkbookId.length <= 128 &&
            resolvedWorkbookId.all { it.isLetterOrDigit() || it in "-_" }) { "Workbook identifier is invalid." }
        return Workbook(
            id = resolvedWorkbookId,
            name = workbookName.take(255).ifBlank { "Imported workbook" },
            sheets = worksheets,
            activeSheetId = activeSheet.id
        )
    }

    fun export(workbook: Workbook): ByteArray {
        require(workbook.sheets.sumOf { it.cells.size.toLong() } <= WorkbookLimits.MAX_STORED_CELLS_PER_WORKBOOK.toLong()) {
            "Workbook exceeds the safe XLSX export cell limit."
        }
        require(workbook.sheets.sumOf { (it.columnWidths.size + it.rowHeights.size).toLong() } <=
            WorkbookLimits.MAX_STORED_DIMENSIONS_PER_WORKBOOK.toLong()) {
            "Workbook exceeds the safe XLSX row and column dimension limit."
        }
        var estimatedExpandedBytes = 2L * 1024 * 1024 // package metadata and styles
        workbook.sheets.forEach { sheet ->
            estimatedExpandedBytes += estimateWorksheetXmlBytes(sheet)
            if (estimatedExpandedBytes > MAX_EXPANDED_BYTES) {
                throw IOException("Workbook exceeds the safe expanded XLSX export limit.")
            }
        }

        val styles = collectStyles(workbook)
        val styleIds = styles.withIndex().associate { it.value to it.index }
        val output = BoundedByteArrayOutputStream(MAX_COMPRESSED_BYTES)
        ZipOutputStream(output).use { zip ->
            put(zip, "[Content_Types].xml", contentTypes(workbook.sheets.size))
            put(zip, "_rels/.rels", rootRelationships())
            put(zip, "xl/workbook.xml", workbookXml(workbook))
            put(zip, "xl/_rels/workbook.xml.rels", workbookRelationships(workbook.sheets.size))
            put(zip, "xl/styles.xml", XlsxStyleCodec.toXml(styles))
            workbook.sheets.forEachIndexed { index, sheet ->
                put(zip, "xl/worksheets/sheet${index + 1}.xml", worksheetXml(sheet, styleIds))
            }
        }
        return output.toByteArray()
    }

    /**
     * Conservative preflight performed before worksheet XML strings are built.
     * Escaped XML can expand special characters; six bytes per UTF-16 code unit
     * safely bounds that expansion, with fixed per-cell/row/column overhead.
     */
    private fun estimateWorksheetXmlBytes(sheet: Worksheet): Long {
        val rowNumbers = HashSet<Int>()
        var estimate = 2_048L
        for ((address, record) in sheet.cells) {
            rowNumbers.add(address.row)
            val textLength = when (val value = record.value) {
                is CellValue.Text -> value.value.length
                is CellValue.Formula -> value.expression.length
                else -> 0
            }
            estimate += 128L + textLength.toLong() * 6L
            if (estimate > MAX_XML_PART_BYTES) {
                throw IOException("Worksheet exceeds the safe expanded XLSX export limit.")
            }
        }
        rowNumbers.addAll(sheet.rowHeights.keys)
        estimate += rowNumbers.size.toLong() * 64L
        estimate += sheet.columnWidths.size.toLong() * 128L
        if (estimate > MAX_XML_PART_BYTES) {
            throw IOException("Worksheet dimensions exceed the safe expanded XLSX export limit.")
        }
        return estimate
    }

    private class BoundedByteArrayOutputStream(private val maximumBytes: Int) : OutputStream() {
        private val delegate = ByteArrayOutputStream()
        private var writtenBytes = 0

        override fun write(value: Int) {
            ensureCapacity(1)
            delegate.write(value)
            writtenBytes++
        }

        override fun write(bytes: ByteArray, offset: Int, length: Int) {
            if (offset < 0 || length < 0 || offset > bytes.size - length) {
                throw IndexOutOfBoundsException("Invalid output buffer range.")
            }
            ensureCapacity(length)
            delegate.write(bytes, offset, length)
            writtenBytes += length
        }

        override fun flush() = delegate.flush()

        override fun close() = delegate.close()

        fun toByteArray(): ByteArray = delegate.toByteArray()

        private fun ensureCapacity(increment: Int) {
            if (increment > maximumBytes - writtenBytes) {
                throw IOException("Exported workbook exceeds the supported compressed file size.")
            }
        }
    }

    private fun readArchive(bytes: ByteArray): Map<String, ByteArray> {
        val result = LinkedHashMap<String, ByteArray>()
        var total = 0L
        var entriesSeen = 0
        ZipInputStream(ByteArrayInputStream(bytes)).use { input ->
            while (true) {
                val entry = input.nextEntry ?: break
                entriesSeen++
                if (entriesSeen > MAX_ENTRIES) throw IOException("Workbook contains too many package entries.")
                val name = entry.name
                if (name.isBlank() || name.startsWith("/") || name.contains('\\') ||
                    name.split("/").any { it == ".." || it == "." } ||
                    name.contains(":")
                ) throw IOException("Workbook contains an unsafe package path.")
                if (entry.isDirectory) {
                    if (input.read() != -1) throw IOException("Workbook directory entries must be empty.")
                    continue
                }
                if (name.startsWith("xl/externalLinks/") || name.startsWith("xl/embeddings/") ||
                    name.startsWith("xl/activeX/") || name.endsWith("vbaProject.bin", true) ||
                    name.startsWith("customXml/") || name.startsWith("xl/charts/") ||
                    name.startsWith("xl/drawings/") || name.startsWith("xl/tables/") ||
                    name.startsWith("xl/pivotTables/") || name.startsWith("xl/pivotCache/") ||
                    name.startsWith("xl/slicer") || name.lowercase().contains("comments")
                ) throw IOException("This workbook contains active or unsupported embedded content.")
                val part = ByteArrayOutputStream()
                val buffer = ByteArray(8_192)
                var partBytes = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    partBytes += count
                    total += count
                    if (partBytes > MAX_XML_PART_BYTES || total > MAX_EXPANDED_BYTES) {
                        throw IOException("Workbook expands beyond the safe processing limit.")
                    }
                    part.write(buffer, 0, count)
                }
                if (result.put(name, part.toByteArray()) != null) {
                    throw IOException("Workbook contains duplicate package entries.")
                }
            }
        }
        return result
    }

    private fun validatePackageParts(names: Set<String>) {
        if ("[Content_Types].xml" !in names || "_rels/.rels" !in names) {
            throw IOException("Workbook package metadata is missing.")
        }
        val unsupported = names.any { name ->
            name !in ALLOWED_PACKAGE_PARTS &&
                !WORKSHEET_PART_PATTERN.matches(name) &&
                !THEME_PART_PATTERN.matches(name)
        }
        if (unsupported) {
            throw IOException("Workbook contains package parts that FORMA cannot preserve.")
        }
    }

    private data class SheetInfo(val name: String, val relationshipId: String, val hidden: Boolean)
    private data class WorkbookSheetInfo(val sheets: List<SheetInfo>, val activeTab: Int)

    private fun parseWorkbookSheets(bytes: ByteArray): WorkbookSheetInfo {
        val parser = secureParser(bytes)
        val result = ArrayList<SheetInfo>()
        var activeTab = 0
        var workbookViewSeen = false
        try {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name in UNSUPPORTED_WORKBOOK_ELEMENTS) {
                    throw IOException("Workbook contains an unsupported feature that cannot be preserved.")
                }
                if (event == XmlPullParser.START_TAG && parser.name == "workbookView") {
                    if (workbookViewSeen) throw IOException("Multiple workbook views are not supported.")
                    workbookViewSeen = true
                    val rawActiveTab = parser.getAttributeValue(null, "activeTab")
                    activeTab = if (rawActiveTab == null) 0 else
                        rawActiveTab.toIntOrNull() ?: throw IOException("Workbook active worksheet index is invalid.")
                    if (activeTab !in 0 until WorkbookLimits.MAX_SHEETS) {
                        throw IOException("Workbook active worksheet index is outside the supported range.")
                    }
                }
                if (event == XmlPullParser.START_TAG && parser.name == "sheet") {
                    val name = parser.getAttributeValue(null, "name") ?: throw IOException("Worksheet name is missing.")
                    val relationship = parser.getAttributeValue("http://schemas.openxmlformats.org/officeDocument/2006/relationships", "id")
                        ?: parser.getAttributeValue(null, "r:id")
                        ?: throw IOException("Worksheet relationship is missing.")
                    val state = parser.getAttributeValue(null, "state")
                    Worksheet.validateSheetName(name)
                    if (result.size >= WorkbookLimits.MAX_SHEETS) throw IOException("Workbook contains too many worksheets.")
                    result += SheetInfo(name, relationship, state == "hidden" || state == "veryHidden")
                }
                event = parser.next()
            }
        } finally {
            parser.setInput(ByteArrayInputStream(ByteArray(0)), null)
        }
        if (!workbookViewSeen) {
            activeTab = result.indexOfFirst { !it.hidden }
        }
        if (result.isEmpty() || activeTab !in result.indices) {
            throw IOException("Workbook active worksheet index does not reference a visible worksheet.")
        }
        if (result[activeTab].hidden) throw IOException("Workbook active worksheet is hidden.")
        return WorkbookSheetInfo(result, activeTab)
    }

    private fun parseRelationships(bytes: ByteArray): Map<String, String> {
        val parser = secureParser(bytes)
        val result = LinkedHashMap<String, String>()
        var count = 0
        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Relationship") {
                count++
                if (count > MAX_RELATIONSHIPS) throw IOException("Workbook has too many relationships.")
                val id = parser.getAttributeValue(null, "Id") ?: throw IOException("Invalid relationship.")
                val targetMode = parser.getAttributeValue(null, "TargetMode")
                val target = parser.getAttributeValue(null, "Target") ?: throw IOException("Invalid relationship target.")
                if (targetMode.equals("External", true)) throw IOException("External workbook relationships are not supported.")
                if (id.length > 128 || target.length > 512) throw IOException("Workbook relationship is too long.")
                if (result.put(id, target) != null) throw IOException("Workbook contains duplicate relationship identifiers.")
            }
            parser.next()
        }
        return result
    }

    private fun resolveWorksheetPath(target: String): String {
        if (target.startsWith("/") || target.contains('\\') || target.contains(":")) {
            throw IOException("Unsafe worksheet relationship target.")
        }
        val normalized = if (target.startsWith("xl/")) target else "xl/$target"
        val parts = ArrayList<String>()
        normalized.split("/").forEach {
            when (it) {
                "", "." -> Unit
                ".." -> throw IOException("Unsafe worksheet relationship target.")
                else -> parts += it
            }
        }
        val path = parts.joinToString("/")
        if (!path.startsWith("xl/worksheets/") || !path.endsWith(".xml")) {
            throw IOException("Unsupported worksheet relationship target.")
        }
        return path
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val parser = secureParser(bytes)
        val result = ArrayList<String>()
        var current: StringBuilder? = null
        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG &&
                parser.name in UNSUPPORTED_RICH_TEXT_ELEMENTS
            ) {
                throw IOException("Rich-text shared strings are not supported yet.")
            }
            when {
                parser.eventType == XmlPullParser.START_TAG && parser.name == "si" -> current = StringBuilder()
                parser.eventType == XmlPullParser.START_TAG && parser.name == "t" && current != null -> {
                    current.append(parser.nextText())
                    if (current.length > WorkbookLimits.MAX_CELL_TEXT_LENGTH) throw IOException("A shared string is too long.")
                }
                parser.eventType == XmlPullParser.END_TAG && parser.name == "si" && current != null -> {
                    if (result.size >= MAX_SHARED_STRINGS) throw IOException("Workbook has too many shared strings.")
                    result += current.toString()
                    current = null
                }
            }
            parser.next()
        }
        return result
    }

    private fun parseWorksheet(bytes: ByteArray, id: String, name: String, shared: List<String>, hidden: Boolean, styles: List<CellStyle>, budget: XlsxImportBudget): Worksheet {
        val parser = secureParser(bytes)
        val cells = LinkedHashMap<CellAddress, CellRecord>()
        val seenCellAddresses = HashSet<CellAddress>()
        val columnWidths = LinkedHashMap<Int, Double>()
        val rowHeights = LinkedHashMap<Int, Double>()
        var frozenRows = 0
        var frozenColumns = 0
        var paneSeen = false
        var address: CellAddress? = null
        var type: String? = null
        var style = CellStyle()
        var formula: String? = null
        var value: String? = null
        var inlineText: String? = null
        var cellCount = 0
        var currentRowIndex = 0
        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name in UNSUPPORTED_WORKSHEET_ELEMENTS) {
                throw IOException("Worksheet contains an unsupported feature that cannot be preserved.")
            }
            if (parser.eventType == XmlPullParser.START_TAG &&
                parser.name in setOf("r", "rPr", "phoneticPr", "phoneticRun")
            ) {
                throw IOException("Rich-text cell content is not supported yet.")
            }
            when {
                parser.eventType == XmlPullParser.START_TAG && parser.name == "pane" -> {
                    if (paneSeen) throw IOException("Worksheet contains duplicate freeze-pane definitions.")
                    paneSeen = true
                    val state = parser.getAttributeValue(null, "state")
                    if (state != "frozen") throw IOException("Only frozen worksheet panes are supported.")
                    val rawFrozenColumns = parser.getAttributeValue(null, "xSplit")
                    val rawFrozenRows = parser.getAttributeValue(null, "ySplit")
                    frozenColumns = if (rawFrozenColumns == null) 0 else
                        rawFrozenColumns.toIntOrNull() ?: throw IOException("Invalid frozen-column count.")
                    frozenRows = if (rawFrozenRows == null) 0 else
                        rawFrozenRows.toIntOrNull() ?: throw IOException("Invalid frozen-row count.")
                    if (frozenRows !in 0 until WorkbookLimits.MAX_ROWS ||
                        frozenColumns !in 0 until WorkbookLimits.MAX_COLUMNS ||
                        (frozenRows == 0 && frozenColumns == 0)
                    ) throw IOException("Freeze-pane dimensions are outside the supported range.")
                    val expectedTopLeft = CellAddress(frozenRows + 1, frozenColumns + 1).toString()
                    val topLeft = parser.getAttributeValue(null, "topLeftCell")
                        ?: throw IOException("Freeze-pane origin is missing.")
                    if (!topLeft.equals(expectedTopLeft, ignoreCase = true)) {
                        throw IOException("Freeze-pane origin does not match its frozen dimensions.")
                    }
                    val expectedActivePane = when {
                        frozenRows > 0 && frozenColumns > 0 -> "bottomRight"
                        frozenRows > 0 -> "bottomLeft"
                        else -> "topRight"
                    }
                    val activePane = parser.getAttributeValue(null, "activePane")
                    if (activePane != null && activePane != expectedActivePane) {
                        throw IOException("Freeze-pane active region is inconsistent.")
                    }
                }
                parser.eventType == XmlPullParser.START_TAG && parser.name == "col" -> {
                    if (parser.getAttributeValue(null, "hidden").isTruthyXmlBoolean()) {
                        throw IOException("Hidden columns are not supported yet.")
                    }
                    if (parser.getAttributeValue(null, "style") != null) {
                        throw IOException("Custom column styles are not supported yet.")
                    }
                    val rawWidth = parser.getAttributeValue(null, "width")
                    if (rawWidth != null) {
                        val min = parser.getAttributeValue(null, "min")?.toIntOrNull()
                            ?: throw IOException("Invalid column dimension range.")
                        val max = parser.getAttributeValue(null, "max")?.toIntOrNull()
                            ?: throw IOException("Invalid column dimension range.")
                        val width = rawWidth.toDoubleOrNull()
                        if (min !in 1..WorkbookLimits.MAX_COLUMNS || max !in min..WorkbookLimits.MAX_COLUMNS ||
                            width == null || !width.isFinite() || width !in 2.0..255.0
                        ) throw IOException("Column width is outside the supported range.")
                        for (column in min..max) {
                            val previous = columnWidths.put(column, width)
                            if (previous == null) budget.consumeDimension()
                            if (previous != null && previous != width) {
                                throw IOException("Workbook contains conflicting column widths.")
                            }
                        }
                    }
                }
                parser.eventType == XmlPullParser.START_TAG && parser.name == "row" -> {
                    if (parser.getAttributeValue(null, "hidden").isTruthyXmlBoolean()) {
                        throw IOException("Hidden rows are not supported yet.")
                    }
                    if (parser.getAttributeValue(null, "s") != null ||
                        parser.getAttributeValue(null, "customFormat").isTruthyXmlBoolean()
                    ) {
                        throw IOException("Custom row styles are not supported yet.")
                    }
                    val rawRow = parser.getAttributeValue(null, "r")
                    val row = if (rawRow == null) currentRowIndex + 1 else
                        rawRow.toIntOrNull() ?: throw IOException("Invalid worksheet row reference.")
                    if (row !in 1..WorkbookLimits.MAX_ROWS || row <= currentRowIndex) {
                        throw IOException("Worksheet rows are outside the supported range or out of order.")
                    }
                    currentRowIndex = row
                    val rawHeight = parser.getAttributeValue(null, "ht")
                    if (rawHeight != null) {
                        if (rawRow == null) throw IOException("Custom row height requires an explicit row reference.")
                        val height = rawHeight.toDoubleOrNull()
                        if (height == null || !height.isFinite() || height !in 8.0..409.0) {
                            throw IOException("Row height is outside the supported range.")
                        }
                        if (row !in rowHeights && rowHeights.size >= WorkbookLimits.MAX_STORED_ROW_DIMENSIONS) {
                            throw IOException("Worksheet has too many custom row heights.")
                        }
                        if (rowHeights.put(row, height) != null) {
                            throw IOException("Workbook contains duplicate row dimensions.")
                        }
                        budget.consumeDimension()
                    }
                }
                parser.eventType == XmlPullParser.START_TAG && parser.name == "c" -> {
                    cellCount++
                    if (cellCount > WorkbookLimits.MAX_STORED_CELLS_PER_SHEET) throw IOException("Worksheet has too many stored cells.")
                    budget.consumeCell()
                    val ref = parser.getAttributeValue(null, "r") ?: throw IOException("Cell reference is missing.")
                    address = try { CellAddress.parse(ref) } catch (_: IllegalArgumentException) { throw IOException("Invalid worksheet cell reference.") }
                    type = parser.getAttributeValue(null, "t")
                    if (parser.getAttributeValue(null, "cm") != null ||
                        parser.getAttributeValue(null, "vm") != null ||
                        parser.getAttributeValue(null, "ph") != null
                    ) {
                        throw IOException("Cell metadata extensions are not supported yet.")
                    }
                    val rawStyleIndex = parser.getAttributeValue(null, "s")
                    val styleIndex = rawStyleIndex?.toIntOrNull()
                        ?: if (rawStyleIndex == null) 0 else throw IOException("Invalid cell style index.")
                    style = styles.getOrNull(styleIndex) ?: throw IOException("Cell references a missing style.")
                    formula = null
                    value = null
                    inlineText = null
                }
                parser.eventType == XmlPullParser.START_TAG && parser.name == "f" -> {
                    val formulaType = parser.getAttributeValue(null, "t")
                    if ((formulaType != null && formulaType != "normal") ||
                        parser.getAttributeValue(null, "ref") != null ||
                        parser.getAttributeValue(null, "si") != null ||
                        parser.getAttributeValue(null, "ca") != null ||
                        parser.getAttributeValue(null, "bx") != null
                    ) {
                        throw IOException("Shared, array, and special formulas are not supported yet.")
                    }
                    formula = parser.nextText()
                }
                parser.eventType == XmlPullParser.START_TAG && parser.name == "v" -> value = parser.nextText()
                parser.eventType == XmlPullParser.START_TAG && parser.name == "t" && address != null -> inlineText = (inlineText.orEmpty() + parser.nextText()).take(WorkbookLimits.MAX_CELL_TEXT_LENGTH + 1)
                parser.eventType == XmlPullParser.END_TAG && parser.name == "c" -> {
                    val cellAddress = address ?: throw IOException("Invalid cell record.")
                    if (!seenCellAddresses.add(cellAddress)) throw IOException("Worksheet contains a duplicate cell reference.")
                    val cellValue = if (formula != null) {
                        val expression = "=$formula"
                        try { CellValue.Formula(expression) } catch (_: IllegalArgumentException) {
                            throw IOException("Formula exceeds supported limits.")
                        }
                    } else when (type) {
                        "s" -> {
                            val index = value?.toIntOrNull() ?: throw IOException("Invalid shared string index.")
                            CellValue.Text(shared.getOrNull(index) ?: throw IOException("Shared string index is out of range."))
                        }
                        "inlineStr", "str" -> CellValue.Text(inlineText ?: value.orEmpty())
                        "b" -> CellValue.BooleanValue(value == "1")
                        "e" -> CellValue.Error(ErrorCode.UNSUPPORTED)
                        else -> if (value.isNullOrEmpty()) CellValue.Blank else {
                            val number = value!!.toDoubleOrNull()
                            if (number == null || !number.isFinite()) throw IOException("Invalid numeric cell value.")
                            CellValue.Number(number)
                        }
                    }
                    if (cellValue != CellValue.Blank || style != CellStyle()) {
                        if (cells.size >= WorkbookLimits.MAX_STORED_CELLS_PER_SHEET) throw IOException("Worksheet cell limit exceeded.")
                        cells[cellAddress] = CellRecord(cellValue, style)
                    }
                    address = null
                }
            }
            parser.next()
        }
        return try {
            Worksheet(
                id = id,
                name = name,
                cells = cells.toMap(),
                hidden = hidden,
                columnWidths = columnWidths.toMap(),
                rowHeights = rowHeights.toMap(),
                frozenRows = frozenRows,
                frozenColumns = frozenColumns
            )
        } catch (_: IllegalArgumentException) {
            throw IOException("Worksheet dimensions exceed supported limits.")
        }
    }

    private fun String?.isTruthyXmlBoolean(): Boolean =
        this == "1" || this.equals("true", ignoreCase = true)

    private fun secureParser(bytes: ByteArray): XmlPullParser {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        return parser
    }

    private fun put(zip: ZipOutputStream, name: String, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        require(bytes.size <= MAX_XML_PART_BYTES) { "Generated workbook part is too large." }
        zip.putNextEntry(ZipEntry(name))
        zip.write(bytes)
        zip.closeEntry()
    }

    private fun contentTypes(sheetCount: Int) = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
${(1..sheetCount).joinToString("") { "<Override PartName=\"/xl/worksheets/sheet$it.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>" }}
</Types>"""

    private fun rootRelationships() = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private fun workbookXml(workbook: Workbook) = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<bookViews><workbookView activeTab="${workbook.sheets.indexOfFirst { it.id == workbook.activeSheetId }}"/></bookViews>
<sheets>${workbook.sheets.mapIndexed { index, sheet ->
    val state = if (sheet.hidden) " state=\"hidden\"" else ""
    "<sheet name=\"${escapeXml(sheet.name)}\" sheetId=\"${index + 1}\" r:id=\"rId${index + 1}\"$state/>"
}.joinToString("")}</sheets>
</workbook>"""

    private fun workbookRelationships(count: Int) = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
${(1..count).joinToString("") { "<Relationship Id=\"rId$it\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet$it.xml\"/>" }}
<Relationship Id="rIdStyles" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private fun collectStyles(workbook: Workbook): List<CellStyle> {
        val styles = LinkedHashSet<CellStyle>()
        styles += CellStyle()
        workbook.sheets.forEach { sheet -> sheet.cells.values.forEach { styles += it.style } }
        require(styles.size <= 1_000) { "Workbook has too many unique cell styles." }
        return styles.toList()
    }

    private fun worksheetXml(sheet: Worksheet, styleIds: Map<CellStyle, Int>): String {
        val grouped = sheet.cells.toSortedMap().entries.groupBy { it.key.row }
        val paneXml = if (sheet.frozenRows > 0 || sheet.frozenColumns > 0) {
            val topLeft = CellAddress(sheet.frozenRows + 1, sheet.frozenColumns + 1)
            val activePane = when {
                sheet.frozenRows > 0 && sheet.frozenColumns > 0 -> "bottomRight"
                sheet.frozenRows > 0 -> "bottomLeft"
                else -> "topRight"
            }
            "<pane xSplit=\"${sheet.frozenColumns}\" ySplit=\"${sheet.frozenRows}\" topLeftCell=\"${topLeft}\" activePane=\"${activePane}\" state=\"frozen\"/>"
        } else ""
        val columnsXml = if (sheet.columnWidths.isEmpty()) "" else {
            "<cols>" + sheet.columnWidths.toSortedMap().entries.joinToString("") { (column, width) ->
                "<col min=\"${column}\" max=\"${column}\" width=\"${width}\" customWidth=\"1\"/>"
            } + "</cols>"
        }
        val rowNumbers = (grouped.keys + sheet.rowHeights.keys).toSortedSet()
        val rows = rowNumbers.joinToString("") { row ->
            val rowHeight = sheet.rowHeights[row]
            val rowAttributes = if (rowHeight == null) "r=\"${row}\"" else
                "r=\"${row}\" ht=\"${rowHeight}\" customHeight=\"1\""
            val cells = grouped[row].orEmpty()
            "<row ${rowAttributes}>" + cells.joinToString("") { (address, record) ->
                val ref = address.toString()
                val styleId = styleIds[record.style] ?: 0
                val styleAttribute = if (styleId == 0) "" else " s=\"${styleId}\""
                when (val value = record.value) {
                    CellValue.Blank -> if (styleId == 0) "" else "<c r=\"${ref}\"${styleAttribute}/>"
                    is CellValue.Text -> "<c r=\"${ref}\"${styleAttribute} t=\"inlineStr\"><is><t xml:space=\"preserve\">${escapeXml(value.value)}</t></is></c>"
                    is CellValue.Number -> "<c r=\"${ref}\"${styleAttribute}><v>${value.value}</v></c>"
                    is CellValue.BooleanValue -> "<c r=\"${ref}\"${styleAttribute} t=\"b\"><v>${if (value.value) 1 else 0}</v></c>"
                    is CellValue.Formula -> "<c r=\"${ref}\"${styleAttribute}><f>${escapeXml(value.expression.removePrefix("="))}</f><v></v></c>"
                    is CellValue.Error -> "<c r=\"${ref}\"${styleAttribute} t=\"e\"><v>#VALUE!</v></c>"
                }
            } + "</row>"
        }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
<sheetViews><sheetView workbookViewId="0">${paneXml}</sheetView></sheetViews>
${columnsXml}
<sheetData>${rows}</sheetData>
</worksheet>"""
    }

    private fun escapeXml(value: String): String = buildString(value.length) {
        value.forEach { char ->
            when (char) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> if (char == '\t' || char == '\n' || char == '\r' || char.code >= 0x20) append(char)
            }
        }
    }
}
