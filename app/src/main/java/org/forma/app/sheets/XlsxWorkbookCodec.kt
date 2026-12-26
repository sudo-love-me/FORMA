package org.forma.app.sheets

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader

/**
 * Bounded OOXML subset codec. It imports and exports ordinary cell data, formulas,
 * multiple worksheets, row/column dimensions and frozen panes. Unsupported workbook
 * features are rejected rather than silently discarded.
 */
internal object XlsxWorkbookCodec {
    private const val MAX_ARCHIVE_BYTES = 20 * 1024 * 1024
    private const val MAX_EXPANDED_BYTES = 32 * 1024 * 1024
    private const val MAX_ENTRY_BYTES = 8 * 1024 * 1024
    private const val MAX_ENTRIES = 512
    private const val MAX_TOTAL_CELLS = 250_000
    private const val MAX_SHARED_STRINGS = 100_000
    private const val MAX_SHARED_TEXT_BYTES = 8 * 1024 * 1024
    private const val REL_NS = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
    private const val MAIN_NS = "http://schemas.openxmlformats.org/spreadsheetml/2006/main"
    private const val PKG_REL_NS = "http://schemas.openxmlformats.org/package/2006/relationships"

    private data class Relationship(val id: String, val type: String, val target: String, val external: Boolean)
    private data class SheetInfo(val name: String, val id: String, val relationshipId: String, val hidden: Boolean)

    fun read(input: InputStream): Workbook {
        val archiveBytes = readBounded(input, MAX_ARCHIVE_BYTES)
        val parts = readZipParts(archiveBytes)
        require(parts.containsKey("[Content_Types].xml")) { "This file is not a valid XLSX package." }
        val contentTypes = parts.getValue("[Content_Types].xml").toString(Charsets.UTF_8)
        rejectDangerousContentTypes(contentTypes)

        val rootRelationships = parseRelationships(requiredPart(parts, "_rels/.rels"))
        val workbookRelationship = rootRelationships.singleOrNull {
            it.type.endsWith("/officeDocument")
        } ?: throw IllegalArgumentException("The XLSX workbook relationship is missing.")
        require(!workbookRelationship.external) { "External workbook relationships are not supported." }
        val workbookPath = normalizeTarget("", workbookRelationship.target)
        require(workbookPath == "xl/workbook.xml") { "The XLSX workbook is stored at an unsupported location." }

        val workbookDocument = parseXml(requiredPart(parts, workbookPath))
        rejectElements(workbookDocument, setOf("definedNames", "externalReferences", "extLst"))
        val workbookRelationships = parseRelationships(requiredPart(parts, "xl/_rels/workbook.xml.rels"))
        require(workbookRelationships.none { it.external }) { "External workbook links are not supported." }

        val relationshipById = workbookRelationships.associateBy { it.id }
        val sharedStringsPath = workbookRelationships.firstOrNull { it.type.endsWith("/sharedStrings") }
            ?.let { normalizeTarget("xl/workbook.xml", it.target) }
        val sharedStrings = sharedStringsPath?.let { parseSharedStrings(requiredPart(parts, it)) } ?: emptyList()
        val stylesPath = workbookRelationships.firstOrNull { it.type.endsWith("/styles") }
            ?.let { normalizeTarget("xl/workbook.xml", it.target) }
        stylesPath?.let { validateDefaultStyles(requiredPart(parts, it)) }
        require(!parts.containsKey("xl/styles.xml") || stylesPath == "xl/styles.xml") {
            "The workbook styles relationship is invalid."
        }
        val sheetInfos = parseSheetInfos(workbookDocument)
        require(sheetInfos.isNotEmpty() && sheetInfos.size <= WorkbookLimits.MAX_SHEETS) {
            "The workbook has an unsupported worksheet count."
        }

        val worksheetParts = mutableSetOf<String>()
        var totalCells = 0
        val worksheets = sheetInfos.map { info ->
            val relationship = relationshipById[info.relationshipId]
                ?: throw IllegalArgumentException("A worksheet relationship is missing.")
            require(relationship.type.endsWith("/worksheet")) { "A worksheet relationship has an unsupported type." }
            val path = normalizeTarget("xl/workbook.xml", relationship.target)
            require(path.matches(Regex("xl/worksheets/sheet[0-9]+\\.xml"))) {
                "The workbook references a worksheet at an unsupported path."
            }
            require(worksheetParts.add(path)) { "The workbook references the same worksheet more than once." }
            val parsed = parseWorksheet(requiredPart(parts, path), info, sharedStrings)
            totalCells += parsed.cells.size
            require(totalCells <= MAX_TOTAL_CELLS) { "The workbook contains too many stored cells." }
            parsed
        }

        // Only the deliberately supported package parts may be ignored. Reject unknown
        // extensions, charts, drawings, tables, macros, external links and embedded objects.
        validatePackageParts(parts.keys, worksheetParts, sharedStringsPath)
        val activeIndex = workbookDocument.getElementsByTagNameNS(MAIN_NS, "workbookView")
            .let { nodes ->
                if (nodes.length == 0) 0 else (nodes.item(0) as Element).getAttribute("activeTab").toIntOrNull() ?: 0
            }
        val activeSheet = worksheets.getOrNull(activeIndex)?.takeUnless { it.hidden }
            ?: worksheets.firstOrNull { !it.hidden }
            ?: throw IllegalArgumentException("The workbook does not contain a visible worksheet.")

        return Workbook(
            id = "xlsx-import",
            name = "Imported workbook",
            sheets = worksheets,
            activeSheetId = activeSheet.id
        )
    }

    fun write(workbook: Workbook): ByteArray {
        require(workbook.sheets.size <= WorkbookLimits.MAX_SHEETS)
        val totalCells = workbook.sheets.sumOf { it.cells.size }
        require(totalCells <= MAX_TOTAL_CELLS) { "Workbook contains too many stored cells for XLSX export." }
        var textBytes = 0L
        workbook.sheets.forEach { sheet ->
            sheet.cells.values.forEach { cell ->
                val text = when (val value = cell.value) {
                    is CellValue.Text -> value.value
                    is CellValue.Formula -> value.expression
                    else -> ""
                }
                textBytes += text.toByteArray(Charsets.UTF_8).size
            }
        }
        require(textBytes <= 8L * 1024 * 1024) { "Workbook text content exceeds the XLSX export limit." }
        workbook.sheets.forEach { sheet ->
            require(sheet.cells.values.all { it.style == CellStyle() }) {
                "XLSX export of formatted cells is not enabled yet. No file was written."
            }
        }

        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            putPart(zip, "[Content_Types].xml", contentTypesXml(workbook.sheets.size))
            putPart(zip, "_rels/.rels", rootRelationshipsXml())
            putPart(zip, "xl/workbook.xml", workbookXml(workbook))
            putPart(zip, "xl/_rels/workbook.xml.rels", workbookRelationshipsXml(workbook.sheets.size))
            putPart(zip, "xl/styles.xml", stylesXml())
            workbook.sheets.forEachIndexed { index, sheet ->
                putPart(zip, "xl/worksheets/sheet${index + 1}.xml", worksheetXml(sheet))
            }
        }
        require(output.size() <= MAX_ARCHIVE_BYTES) { "The exported XLSX file exceeds the supported size." }
        return output.toByteArray()
    }

    private fun readBounded(input: InputStream, maximum: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        input.use { stream ->
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                total += count
                require(total <= maximum) { "The XLSX file exceeds FORMA's import size limit." }
                output.write(buffer, 0, count)
            }
        }
        return output.toByteArray()
    }

    private fun readZipParts(bytes: ByteArray): Map<String, ByteArray> {
        val parts = LinkedHashMap<String, ByteArray>()
        var expanded = 0
        var entries = 0
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries++
                require(entries <= MAX_ENTRIES) { "The XLSX package contains too many entries." }
                val name = entry.name
                validateZipPath(name)
                if (!entry.isDirectory) {
                    val data = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var entryBytes = 0
                    while (true) {
                        val count = zip.read(buffer)
                        if (count < 0) break
                        entryBytes += count
                        expanded += count
                        require(entryBytes <= MAX_ENTRY_BYTES) { "An XLSX package entry is too large." }
                        require(expanded <= MAX_EXPANDED_BYTES) { "The expanded XLSX package is too large." }
                        data.write(buffer, 0, count)
                    }
                    require(parts.put(name, data.toByteArray()) == null) { "The XLSX package contains duplicate entries." }
                }
                zip.closeEntry()
            }
        }
        return parts
    }

    private fun validateZipPath(name: String) {
        require(name.isNotBlank() && name.length <= 240) { "The XLSX package contains an invalid entry name." }
        require(!name.startsWith("/") && !name.contains('\\') && !name.contains(':')) {
            "The XLSX package contains an unsafe entry path."
        }
        require(name.split('/').none { it == ".." || it == "." }) {
            "The XLSX package contains a path traversal entry."
        }
        require(name.none { it.isISOControl() }) { "The XLSX package contains an invalid entry name." }
    }

    private fun parseXml(bytes: ByteArray): Document {
        require(bytes.size <= MAX_ENTRY_BYTES) { "An XLSX XML part is too large." }
        val factory = DocumentBuilderFactory.newInstance()
        factory.isNamespaceAware = true
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false)
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
        factory.setXIncludeAware(false)
        factory.isExpandEntityReferences = false
        try {
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "")
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "")
        } catch (failure: IllegalArgumentException) {
            throw IllegalArgumentException("Secure XML parsing is unavailable on this device.", failure)
        }
        val builder = factory.newDocumentBuilder()
        builder.setEntityResolver { _, _ -> InputSource(StringReader("")) }
        return builder.parse(ByteArrayInputStream(bytes))
    }

    private fun parseRelationships(bytes: ByteArray): List<Relationship> {
        val document = parseXml(bytes)
        val nodes = document.getElementsByTagNameNS(PKG_REL_NS, "Relationship")
        return buildList {
            for (index in 0 until nodes.length) {
                val element = nodes.item(index) as Element
                val id = element.getAttribute("Id")
                val type = element.getAttribute("Type")
                val target = element.getAttribute("Target")
                require(id.isNotBlank() && type.isNotBlank() && target.isNotBlank()) {
                    "The XLSX package contains an invalid relationship."
                }
                add(Relationship(id, type, target, element.getAttribute("TargetMode").equals("External", true)))
            }
        }
    }

    private fun normalizeTarget(sourcePart: String, target: String): String {
        require(target.isNotBlank() && !target.contains('\\') && !target.contains(':')) {
            "The XLSX package contains an unsafe relationship target."
        }
        val combined = if (target.startsWith("/")) target.drop(1)
        else {
            val parent = sourcePart.substringBeforeLast('/', "")
            if (parent.isBlank()) target else "$parent/$target"
        }
        val segments = ArrayList<String>()
        combined.split('/').forEach { segment ->
            when (segment) {
                "", "." -> Unit
                ".." -> throw IllegalArgumentException("The XLSX package contains a path traversal relationship.")
                else -> segments += segment
            }
        }
        return segments.joinToString("/")
    }

    private fun parseSheetInfos(document: Document): List<SheetInfo> {
        val nodes = document.getElementsByTagNameNS(MAIN_NS, "sheet")
        return buildList {
            for (index in 0 until nodes.length) {
                val element = nodes.item(index) as Element
                val name = element.getAttribute("name")
                val id = element.getAttribute("sheetId")
                val relationshipId = element.getAttributeNS(REL_NS, "id")
                    .ifBlank { element.getAttribute("r:id") }
                val state = element.getAttribute("state")
                require(state.isBlank() || state == "visible" || state == "hidden") {
                    "Very hidden worksheets are not supported."
                }
                add(SheetInfo(name, id, relationshipId, state == "hidden"))
            }
        }
    }

    private fun validateDefaultStyles(bytes: ByteArray) {
        val document = parseXml(bytes)
        val fonts = document.getElementsByTagNameNS(MAIN_NS, "font")
        val fills = document.getElementsByTagNameNS(MAIN_NS, "fill")
        val borders = document.getElementsByTagNameNS(MAIN_NS, "border")
        val formats = document.getElementsByTagNameNS(MAIN_NS, "xf")
        require(fonts.length > 0 && fills.length > 0 && borders.length > 0 && formats.length > 0) {
            "The workbook style table is incomplete."
        }
        val font = fonts.item(0) as Element
        val fontName = font.getElementsByTagNameNS(MAIN_NS, "name")
        val fontSize = font.getElementsByTagNameNS(MAIN_NS, "sz")
        require(fontName.length > 0 && (fontName.item(0) as Element).getAttribute("val") == "Calibri" &&
            fontSize.length > 0 && (fontSize.item(0) as Element).getAttribute("val") == "11" &&
            listOf("b", "i", "u", "strike", "color").all { font.getElementsByTagNameNS(MAIN_NS, it).length == 0 }) {
            "The workbook's default font formatting cannot be preserved."
        }
        val fill = fills.item(0) as Element
        val pattern = fill.getElementsByTagNameNS(MAIN_NS, "patternFill")
        require(pattern.length > 0 && (pattern.item(0) as Element).getAttribute("patternType") == "none") {
            "The workbook's default cell fill cannot be preserved."
        }
        val border = borders.item(0) as Element
        require(listOf("left", "right", "top", "bottom", "diagonal").all {
            border.getElementsByTagNameNS(MAIN_NS, it).length == 0 ||
                (border.getElementsByTagNameNS(MAIN_NS, it).item(0) as Element).getAttribute("style").isBlank()
        }) { "The workbook's default cell borders cannot be preserved." }
        val firstFormat = formats.item(0) as Element
        require(firstFormat.getAttribute("fontId").ifBlank { "0" } == "0" &&
            firstFormat.getAttribute("fillId").ifBlank { "0" } == "0" &&
            firstFormat.getAttribute("borderId").ifBlank { "0" } == "0" &&
            firstFormat.getAttribute("numFmtId").ifBlank { "0" } == "0" &&
            firstFormat.getElementsByTagNameNS(MAIN_NS, "alignment").length == 0) {
            "The workbook's default cell style cannot be preserved."
        }
    }
    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val document = parseXml(bytes)
        rejectElements(document, setOf("rPh", "phoneticPr", "extLst"))
        val nodes = document.getElementsByTagNameNS(MAIN_NS, "si")
        require(nodes.length <= MAX_SHARED_STRINGS) { "The workbook has too many shared strings." }
        var totalBytes = 0
        return buildList {
            for (index in 0 until nodes.length) {
                val item = nodes.item(index) as Element
                val textNodes = item.getElementsByTagNameNS(MAIN_NS, "t")
                val value = buildString {
                    for (textIndex in 0 until textNodes.length) append(textNodes.item(textIndex).textContent)
                }
                totalBytes += value.toByteArray(Charsets.UTF_8).size
                require(totalBytes <= MAX_SHARED_TEXT_BYTES) { "The workbook shared strings are too large." }
                require(value.length <= WorkbookLimits.MAX_CELL_TEXT_LENGTH) { "A shared string is too long." }
                add(value)
            }
        }
    }

    private fun parseWorksheet(bytes: ByteArray, info: SheetInfo, sharedStrings: List<String>): Worksheet {
        val document = parseXml(bytes)
        rejectElements(document, setOf(
            "mergeCells", "dataValidations", "conditionalFormatting", "drawing", "legacyDrawing",
            "tableParts", "autoFilter", "hyperlinks", "sheetProtection", "protectedRanges",
            "extLst", "oleObjects", "controls", "customSheetViews", "ignoredErrors", "smartTags"
        ))
        val cells = LinkedHashMap<CellAddress, CellRecord>()
        val columnWidths = LinkedHashMap<Int, Double>()
        val rowHeights = LinkedHashMap<Int, Double>()
        var frozenRows = 0
        var frozenColumns = 0

        val panes = document.getElementsByTagNameNS(MAIN_NS, "pane")
        if (panes.length > 0) {
            val pane = panes.item(0) as Element
            require(pane.getAttribute("state") == "frozen") { "Split panes are not supported." }
            frozenColumns = pane.getAttribute("xSplit").toDoubleOrNull()?.toInt() ?: 0
            frozenRows = pane.getAttribute("ySplit").toDoubleOrNull()?.toInt() ?: 0
        }

        val columns = document.getElementsByTagNameNS(MAIN_NS, "col")
        for (index in 0 until columns.length) {
            val column = columns.item(index) as Element
            val minimum = column.getAttribute("min").toIntOrNull() ?: 0
            val maximum = column.getAttribute("max").toIntOrNull() ?: 0
            val width = column.getAttribute("width").toDoubleOrNull()
            require(minimum in 1..WorkbookLimits.MAX_COLUMNS && maximum in minimum..WorkbookLimits.MAX_COLUMNS &&
                width != null && width.isFinite() && width in 2.0..255.0) {
                "The workbook contains unsupported column dimensions."
            }
            for (columnIndex in minimum..maximum) columnWidths[columnIndex] = width
            require(columnWidths.size <= 20_000) { "The workbook has too many column dimension records." }
        }

        val rows = document.getElementsByTagNameNS(MAIN_NS, "row")
        for (rowIndex in 0 until rows.length) {
            val row = rows.item(rowIndex) as Element
            val number = row.getAttribute("r").toIntOrNull() ?: continue
            val height = row.getAttribute("ht").toDoubleOrNull()
            if (height != null && row.getAttribute("customHeight") == "1") {
                require(number in 1..WorkbookLimits.MAX_ROWS && height.isFinite() && height in 8.0..409.0) {
                    "The workbook contains unsupported row dimensions."
                }
                rowHeights[number] = height
            }
            require(rowHeights.size <= 20_000) { "The workbook has too many row dimension records." }
        }

        val cellNodes = document.getElementsByTagNameNS(MAIN_NS, "c")
        require(cellNodes.length <= WorkbookLimits.MAX_STORED_CELLS_PER_SHEET) {
            "The worksheet contains too many cells."
        }
        for (index in 0 until cellNodes.length) {
            val cell = cellNodes.item(index) as Element
            val address = CellAddress.parse(cell.getAttribute("r"))
            val styleIndex = cell.getAttribute("s").toIntOrNull() ?: 0
            require(styleIndex == 0) { "This workbook uses cell formatting that FORMA cannot safely preserve yet." }
            val type = cell.getAttribute("t")
            val formulaElement = firstChild(cell, "f")
            val valueElement = firstChild(cell, "v")
            val inlineElement = firstChild(cell, "is")
            val value = when {
                formulaElement != null -> {
                    require(formulaElement.getAttribute("t").isBlank() || formulaElement.getAttribute("t") == "normal") {
                        "Shared and array formulas are not supported yet."
                    }
                    val formula = formulaElement.textContent
                    require(formula.isNotBlank() && formula.length < WorkbookLimits.MAX_FORMULA_LENGTH &&
                        !formula.contains('[')) { "The workbook contains an unsupported formula." }
                    CellValue.Formula("=$formula")
                }
                type == "s" -> {
                    val stringIndex = valueElement?.textContent?.toIntOrNull()
                        ?: throw IllegalArgumentException("A shared string reference is invalid.")
                    CellValue.Text(sharedStrings.getOrNull(stringIndex)
                        ?: throw IllegalArgumentException("A shared string reference is outside the workbook table."))
                }
                type == "inlineStr" -> {
                    val textNodes = inlineElement?.getElementsByTagNameNS(MAIN_NS, "t")
                        ?: throw IllegalArgumentException("An inline string is malformed.")
                    buildString {
                        for (textIndex in 0 until textNodes.length) append(textNodes.item(textIndex).textContent)
                    }.let(::CellValue.Text)
                }
                type == "b" -> {
                    val booleanValue = valueElement?.textContent
                    require(booleanValue == "0" || booleanValue == "1") { "A Boolean cell contains an invalid value." }
                    CellValue.BooleanValue(booleanValue == "1")
                }
                type == "e" -> CellValue.Error(errorCode(valueElement?.textContent.orEmpty()))
                type == "str" -> CellValue.Text(valueElement?.textContent.orEmpty())
                valueElement == null || valueElement.textContent.isBlank() -> CellValue.Blank
                else -> {
                    val number = valueElement.textContent.toDoubleOrNull()
                        ?: throw IllegalArgumentException("A numeric cell contains an invalid value.")
                    CellValue.Number(number)
                }
            }
            if (value != CellValue.Blank) cells[address] = CellRecord(value)
        }

        return Worksheet(
            id = info.id.take(128).ifBlank { "sheet" },
            name = info.name,
            cells = cells,
            hidden = info.hidden,
            columnWidths = columnWidths,
            rowHeights = rowHeights,
            frozenRows = frozenRows,
            frozenColumns = frozenColumns
        )
    }

    private fun errorCode(value: String): ErrorCode = when (value) {
        "#DIV/0!" -> ErrorCode.DIV_ZERO
        "#REF!" -> ErrorCode.REF
        "#NAME?" -> ErrorCode.NAME
        "#NUM!" -> ErrorCode.NUM
        "#N/A" -> ErrorCode.NA
        else -> ErrorCode.VALUE
    }

    private fun firstChild(parent: Element, localName: String): Element? {
        val children = parent.childNodes
        for (index in 0 until children.length) {
            val child = children.item(index)
            if (child.nodeType == Node.ELEMENT_NODE && child.localName == localName) return child as Element
        }
        return null
    }

    private fun rejectElements(document: Document, names: Set<String>) {
        names.forEach { name ->
            require(document.getElementsByTagNameNS(MAIN_NS, name).length == 0) {
                "This workbook contains unsupported feature: $name."
            }
        }
    }

    private fun rejectDangerousContentTypes(contentTypes: String) {
        val lower = contentTypes.lowercase()
        require(!listOf("macroenabled", "vbaproject", "activex", "oleobject", "externallink").any(lower::contains)) {
            "Macro-enabled workbooks and external workbook content are not supported."
        }
    }

    private fun validatePackageParts(parts: Set<String>, worksheets: Set<String>, sharedStringsPath: String?) {
        val allowed = setOf(
            "[Content_Types].xml", "_rels/.rels", "xl/workbook.xml", "xl/_rels/workbook.xml.rels",
            "xl/styles.xml", "xl/theme/theme1.xml", "xl/calcChain.xml", "docProps/core.xml", "docProps/app.xml"
        ) + worksheets + listOfNotNull(sharedStringsPath)
        parts.forEach { part ->
            require(part in allowed) { "This workbook contains an unsupported package component: $part." }
        }
    }

    private fun requiredPart(parts: Map<String, ByteArray>, name: String): ByteArray =
        parts[name] ?: throw IllegalArgumentException("The XLSX package is missing $name.")

    private fun putPart(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun xml(value: String): String = buildString {
        value.forEach { character ->
            when (character) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> {
                    require(!character.isISOControl() || character == '\t' || character == '\n' || character == '\r') {
                        "Workbook text contains an unsupported control character."
                    }
                    append(character)
                }
            }
        }
    }

    private fun contentTypesXml(sheetCount: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""")
        append("""<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""")
        append("""<Default Extension="xml" ContentType="application/xml"/>""")
        append("""<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>""")
        append("""<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>""")
        repeat(sheetCount) { index ->
            append("""<Override PartName="/xl/worksheets/sheet${index + 1}.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""")
        }
        append("</Types>")
    }

    private fun rootRelationshipsXml(): String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="$PKG_REL_NS"><Relationship Id="rId1" Type="$REL_NS/officeDocument" Target="xl/workbook.xml"/></Relationships>"""

    private fun workbookRelationshipsXml(sheetCount: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="$PKG_REL_NS">""")
        repeat(sheetCount) { index ->
            append("""<Relationship Id="rId${index + 1}" Type="$REL_NS/worksheet" Target="worksheets/sheet${index + 1}.xml"/>""")
        }
        append("""<Relationship Id="rId${sheetCount + 1}" Type="$REL_NS/styles" Target="styles.xml"/>""")
        append("</Relationships>")
    }

    private fun workbookXml(workbook: Workbook): String = buildString {
        val activeIndex = workbook.sheets.indexOfFirst { it.id == workbook.activeSheetId }.coerceAtLeast(0)
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?><workbook xmlns="$MAIN_NS" xmlns:r="$REL_NS">""")
        append("""<bookViews><workbookView activeTab="$activeIndex"/></bookViews><sheets>""")
        workbook.sheets.forEachIndexed { index, sheet ->
            val state = if (sheet.hidden) " state=\\"hidden\\"" else ""
            append("<sheet name=\\"${xml(sheet.name)}\\" sheetId=\\"${index + 1}\\" r:id=\\"rId${index + 1}\\"$state/>")
        }
        append("</sheets><calcPr calcMode=\\"auto\\" fullCalcOnLoad=\\"1\\" forceFullCalc=\\"1\\"/></workbook>")
    }

    private fun worksheetXml(sheet: Worksheet): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?><worksheet xmlns="$MAIN_NS">""")
        if (sheet.frozenRows > 0 || sheet.frozenColumns > 0) {
            val topLeft = CellAddress(sheet.frozenRows + 1, sheet.frozenColumns + 1)
            append("""<sheetViews><sheetView workbookViewId="0"><pane xSplit="${sheet.frozenColumns}" ySplit="${sheet.frozenRows}" topLeftCell="$topLeft" activePane="bottomRight" state="frozen"/></sheetView></sheetViews>""")
        }
        if (sheet.columnWidths.isNotEmpty()) {
            append("<cols>")
            sheet.columnWidths.toSortedMap().forEach { (column, width) ->
                append("""<col min="$column" max="$column" width="$width" customWidth="1"/>""")
            }
            append("</cols>")
        }
        val cellsByRow = sheet.cells.toSortedMap().entries.groupBy { it.key.row }
        val rowNumbers = (cellsByRow.keys + sheet.rowHeights.keys).toSortedSet()
        append("<sheetData>")
        rowNumbers.forEach { rowNumber ->
            val height = sheet.rowHeights[rowNumber]
            append("""<row r="$rowNumber"""")
            if (height != null) append(""" ht="$height" customHeight="1"""")
            append(">")
            cellsByRow[rowNumber].orEmpty().forEach { entry ->
                val address = entry.key
                when (val value = entry.value.value) {
                    CellValue.Blank -> Unit
                    is CellValue.Text -> append("""<c r="$address" t="inlineStr"><is><t xml:space="preserve">${xml(value.value)}</t></is></c>""")
                    is CellValue.Number -> append("""<c r="$address"><v>${value.value}</v></c>""")
                    is CellValue.BooleanValue -> append("""<c r="$address" t="b"><v>${if (value.value) 1 else 0}</v></c>""")
                    is CellValue.Formula -> append("""<c r="$address"><f>${xml(value.expression.removePrefix("="))}</f></c>""")
                    is CellValue.Error -> append("""<c r="$address" t="e"><v>${xml(errorText(value.code))}</v></c>""")
                }
            }
            append("</row>")
        }
        append("</sheetData></worksheet>")
    }

    private fun errorText(code: ErrorCode): String = when (code) {
        ErrorCode.DIV_ZERO -> "#DIV/0!"
        ErrorCode.REF -> "#REF!"
        ErrorCode.NAME -> "#NAME?"
        ErrorCode.NUM -> "#NUM!"
        ErrorCode.NA -> "#N/A"
        else -> "#VALUE!"
    }

    private fun stylesXml(): String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><styleSheet xmlns="$MAIN_NS"><fonts count="1"><font><sz val="11"/><name val="Calibri"/></font></fonts><fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills><borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders><cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs><cellXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/></cellXfs><cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles></styleSheet>"""
}
