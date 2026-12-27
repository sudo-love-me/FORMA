package org.forma.app.sheets

import java.util.UUID

/**
 * Bounded, sparse workbook domain model.
 *
 * Coordinates use Excel's 1-based row/column notation at the API boundary.
 * Empty cells are absent from the worksheet map, so large blank areas do not
 * allocate a rectangular matrix.
 */
internal fun isValidXml10Text(value: String): Boolean {
    var index = 0
    while (index < value.length) {
        val current = value[index]
        val codePoint = when {
            Character.isHighSurrogate(current) -> {
                if (index + 1 >= value.length || !Character.isLowSurrogate(value[index + 1])) return false
                index += 2
                Character.toCodePoint(current, value[index - 1])
            }
            Character.isLowSurrogate(current) -> return false
            else -> {
                index++
                current.code
            }
        }
        val valid = codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD ||
            codePoint in 0x20..0xD7FF || codePoint in 0xE000..0xFFFD ||
            codePoint in 0x10000..0x10FFFF
        if (!valid) return false
    }
    return true
}

object WorkbookLimits {
    const val MAX_ROWS = 1_048_576
    const val MAX_COLUMNS = 16_384
    const val MAX_SHEETS = 255
    const val MAX_STORED_CELLS_PER_SHEET = 100_000
    const val MAX_STORED_CELLS_PER_WORKBOOK = 250_000
    const val MAX_STORED_DIMENSIONS_PER_WORKBOOK = 100_000
    const val MAX_STORED_ROW_DIMENSIONS = 100_000
    const val MAX_CELL_TEXT_LENGTH = 32_767
    const val MAX_FORMULA_LENGTH = 8_192
    const val MAX_SHEET_NAME_LENGTH = 31
}

data class CellAddress(val row: Int, val column: Int) : Comparable<CellAddress> {
    init {
        require(row in 1..WorkbookLimits.MAX_ROWS) { "Row is outside the supported worksheet range." }
        require(column in 1..WorkbookLimits.MAX_COLUMNS) { "Column is outside the supported worksheet range." }
    }

    override fun compareTo(other: CellAddress): Int =
        compareValuesBy(this, other, CellAddress::row, CellAddress::column)

    override fun toString(): String {
        var value = column
        val letters = StringBuilder()
        while (value > 0) {
            val remainder = (value - 1) % 26
            letters.append(('A'.code + remainder).toChar())
            value = (value - 1) / 26
        }
        return letters.reverse().append(row).toString()
    }

    companion object {
        private val REFERENCE = Regex("^\\$?([A-Za-z]{1,3})\\$?([1-9][0-9]{0,6})$")

        fun parse(reference: String): CellAddress {
            require(reference.length <= 12) { "Cell reference is too long." }
            val match = REFERENCE.matchEntire(reference.trim())
                ?: throw IllegalArgumentException("Invalid cell reference.")
            val letters = match.groupValues[1].uppercase()
            var column = 0L
            for (character in letters) {
                column = column * 26L + (character.code - 'A'.code + 1)
                require(column <= WorkbookLimits.MAX_COLUMNS) { "Column is outside the supported worksheet range." }
            }
            val row = match.groupValues[2].toIntOrNull()
                ?: throw IllegalArgumentException("Invalid row number.")
            return CellAddress(row, column.toInt())
        }
    }
}

sealed interface CellValue {
    data object Blank : CellValue
    data class Text(val value: String) : CellValue {
        init {
            require(value.length <= WorkbookLimits.MAX_CELL_TEXT_LENGTH) { "Cell text exceeds the supported limit." }
            require(isValidXml10Text(value)) { "Cell text contains characters that cannot be represented in XML." }
        }
    }
    data class Number(val value: Double) : CellValue {
        init { require(value.isFinite()) { "Cell numbers must be finite." } }
    }
    data class BooleanValue(val value: Boolean) : CellValue
    data class Formula(val expression: String) : CellValue {
        init {
            require(expression.startsWith("=")) { "A formula must begin with '='." }
            require(expression.length <= WorkbookLimits.MAX_FORMULA_LENGTH) { "Formula exceeds the supported length." }
            require(isValidXml10Text(expression)) { "Formula contains characters that cannot be represented in XML." }
        }
    }
    data class Error(val code: ErrorCode) : CellValue
}

enum class ErrorCode {
    NULL, DIV_ZERO, VALUE, REF, NAME, NUM, NA, CIRCULAR, UNSUPPORTED
}

enum class HorizontalAlignment { GENERAL, LEFT, CENTER, RIGHT }
enum class VerticalAlignment { TOP, CENTER, BOTTOM }

data class CellStyle(
    val fontFamily: String? = null,
    val fontSizeSp: Int = 11,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikeThrough: Boolean = false,
    val textColorArgb: Long? = null,
    val fillColorArgb: Long? = null,
    val horizontalAlignment: HorizontalAlignment = HorizontalAlignment.GENERAL,
    val verticalAlignment: VerticalAlignment = VerticalAlignment.BOTTOM,
    val wrapText: Boolean = false,
    val numberFormat: String = "General"
) {
    init {
        require(fontSizeSp in 6..72) { "Font size must be between 6 and 72 points." }
        require(fontFamily == null || (fontFamily.length <= 64 && isValidXml10Text(fontFamily))) { "Font family name is invalid or too long." }
        require(numberFormat.length <= 128 && isValidXml10Text(numberFormat)) { "Number format is invalid or too long." }
        require(textColorArgb == null || textColorArgb in 0L..0xFFFFFFFFL)
        require(fillColorArgb == null || fillColorArgb in 0L..0xFFFFFFFFL)
    }
}

data class CellRecord(val value: CellValue, val style: CellStyle = CellStyle())

data class Worksheet(
    val id: String,
    val name: String,
    val cells: Map<CellAddress, CellRecord> = emptyMap(),
    val hidden: Boolean = false,
    val columnWidths: Map<Int, Double> = emptyMap(),
    val rowHeights: Map<Int, Double> = emptyMap(),
    val frozenRows: Int = 0,
    val frozenColumns: Int = 0
) {
    init {
        require(id.isNotBlank() && id.length <= 128) { "Invalid worksheet identifier." }
        validateSheetName(name)
        require(cells.size <= WorkbookLimits.MAX_STORED_CELLS_PER_SHEET) { "Worksheet cell limit exceeded." }
        require(columnWidths.size <= WorkbookLimits.MAX_COLUMNS) { "Worksheet has too many custom column widths." }
        require(columnWidths.keys.all { it in 1..WorkbookLimits.MAX_COLUMNS })
        require(columnWidths.values.all { it.isFinite() && it in 2.0..255.0 })
        require(rowHeights.size <= WorkbookLimits.MAX_STORED_ROW_DIMENSIONS) { "Worksheet has too many custom row heights." }
        require(rowHeights.keys.all { it in 1..WorkbookLimits.MAX_ROWS })
        require(rowHeights.values.all { it.isFinite() && it in 8.0..409.0 })
        require(frozenRows in 0 until WorkbookLimits.MAX_ROWS)
        require(frozenColumns in 0 until WorkbookLimits.MAX_COLUMNS)
    }

    fun cell(address: CellAddress): CellRecord = cells[address] ?: CellRecord(CellValue.Blank)

    fun withCell(address: CellAddress, record: CellRecord): Worksheet {
        val next = cells.toMutableMap()
        if (record.value == CellValue.Blank && record.style == CellStyle()) {
            next.remove(address)
        } else {
            require(address in next || next.size < WorkbookLimits.MAX_STORED_CELLS_PER_SHEET) {
                "Worksheet cell limit exceeded."
            }
            next[address] = record
        }
        return copy(cells = next.toMap())
    }

    companion object {
        fun validateSheetName(name: String) {
            require(name.isNotBlank() && name.length <= WorkbookLimits.MAX_SHEET_NAME_LENGTH) {
                "Worksheet names must contain 1–31 characters."
            }
            require(isValidXml10Text(name)) { "Worksheet names must contain XML-compatible characters." }
            require(name.none { it in "[]:*?/\\\\'".toCharArray() }) {
                "Worksheet name contains a character Excel does not allow."
            }
            require(!name.startsWith("'") && !name.endsWith("'")) {
                "Worksheet names cannot begin or end with an apostrophe."
            }
        }
    }
}

data class Workbook(
    val id: String,
    val name: String,
    val sheets: List<Worksheet>,
    val activeSheetId: String
) {
    init {
        require(id.isNotBlank() && id.length <= 128) { "Invalid workbook identifier." }
        require(name.isNotBlank() && name.length <= 255) { "Invalid workbook name." }
        require(sheets.isNotEmpty() && sheets.size <= WorkbookLimits.MAX_SHEETS) {
            "Workbook must contain between 1 and 255 worksheets."
        }
        require(sheets.map { it.id }.toSet().size == sheets.size) { "Worksheet identifiers must be unique." }
        require(sheets.map { it.name.lowercase() }.toSet().size == sheets.size) { "Worksheet names must be unique." }
        require(sheets.any { it.id == activeSheetId && !it.hidden }) {
            "The active worksheet must exist and be visible."
        }
    }

    fun activeSheet(): Worksheet = sheets.first { it.id == activeSheetId }

    fun withSheet(sheet: Worksheet): Workbook {
        require(sheets.size < WorkbookLimits.MAX_SHEETS) { "Workbook worksheet limit exceeded." }
        require(sheets.none { it.id == sheet.id }) { "Worksheet identifier already exists." }
        require(sheets.none { it.name.equals(sheet.name, ignoreCase = true) }) { "Worksheet name already exists." }
        return copy(sheets = sheets + sheet)
    }

    fun withActiveSheet(sheetId: String): Workbook {
        require(sheets.any { it.id == sheetId && !it.hidden }) { "Worksheet is unavailable." }
        return copy(activeSheetId = sheetId)
    }

    companion object {
        fun blank(name: String = "Book1"): Workbook {
            val first = Worksheet(id = "sheet-1", name = "Sheet1")
            return Workbook(id = "workbook-" + UUID.randomUUID().toString(), name = name, sheets = listOf(first), activeSheetId = first.id)
        }
    }
}
