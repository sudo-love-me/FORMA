package org.forma.app.sheets

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream

/**
 * Versioned, bounded binary representation used only for encrypted local recovery.
 * It is not an XLSX interchange format.
 */
internal object WorkbookBinaryCodec {
    private const val MAGIC = 0x464F524D // FORM
    private const val VERSION = 1
    private const val MAX_ENCODED_BYTES = 8 * 1024 * 1024
    private const val MAX_WORKBOOK_CELLS = 250_000
    private const val MAX_DIMENSIONS = 20_000

    fun encode(workbook: Workbook): String {
        val output = ByteArrayOutputStream()
        DataOutputStream(output).use { data ->
            data.writeInt(MAGIC)
            data.writeInt(VERSION)
            data.writeUTF(workbook.id)
            data.writeUTF(workbook.name)
            data.writeUTF(workbook.activeSheetId)
            data.writeInt(workbook.sheets.size)
            var totalCells = 0
            workbook.sheets.forEach { sheet ->
                totalCells += sheet.cells.size
                require(totalCells <= MAX_WORKBOOK_CELLS) { "Workbook recovery cell limit exceeded." }
                data.writeUTF(sheet.id)
                data.writeUTF(sheet.name)
                data.writeBoolean(sheet.hidden)
                require(sheet.columnWidths.size <= MAX_DIMENSIONS && sheet.rowHeights.size <= MAX_DIMENSIONS) {
                    "Workbook dimension metadata limit exceeded."
                }
                data.writeInt(sheet.frozenRows)
                data.writeInt(sheet.frozenColumns)
                data.writeInt(sheet.columnWidths.size)
                sheet.columnWidths.toSortedMap().forEach { (column, width) ->
                    data.writeInt(column)
                    data.writeDouble(width)
                }
                data.writeInt(sheet.rowHeights.size)
                sheet.rowHeights.toSortedMap().forEach { (row, height) ->
                    data.writeInt(row)
                    data.writeDouble(height)
                }
                data.writeInt(sheet.cells.size)
                sheet.cells.toSortedMap().forEach { (address, cell) ->
                    data.writeInt(address.row)
                    data.writeInt(address.column)
                    writeValue(data, cell.value)
                    writeStyle(data, cell.style)
                    require(output.size() <= MAX_ENCODED_BYTES) { "Workbook recovery data exceeds the supported size." }
                }
            }
        }
        val bytes = output.toByteArray()
        require(bytes.size <= MAX_ENCODED_BYTES) { "Workbook recovery data exceeds the supported size." }
        return java.util.Base64.getEncoder().encodeToString(bytes)
    }

    fun decode(encoded: String): Workbook {
        require(encoded.length <= MAX_ENCODED_BYTES * 2) { "Workbook recovery data is too large." }
        val bytes = try {
            java.util.Base64.getDecoder().decode(encoded)
        } catch (failure: IllegalArgumentException) {
            throw IllegalArgumentException("Workbook recovery data is malformed.", failure)
        }
        require(bytes.size <= MAX_ENCODED_BYTES) { "Workbook recovery data is too large." }
        DataInputStream(ByteArrayInputStream(bytes)).use { data ->
            require(data.readInt() == MAGIC) { "Workbook recovery signature is invalid." }
            require(data.readInt() == VERSION) { "Workbook recovery version is unsupported." }
            val id = data.readUTF()
            val name = data.readUTF()
            val activeSheetId = data.readUTF()
            val sheetCount = data.readInt()
            require(sheetCount in 1..WorkbookLimits.MAX_SHEETS) { "Workbook worksheet count is invalid." }
            var totalCells = 0
            val sheets = ArrayList<Worksheet>(sheetCount)
            repeat(sheetCount) {
                val sheetId = data.readUTF()
                val sheetName = data.readUTF()
                val hidden = data.readBoolean()
                val frozenRows = data.readInt()
                val frozenColumns = data.readInt()
                val columnCount = data.readInt()
                require(columnCount in 0..MAX_DIMENSIONS) { "Workbook column metadata is invalid." }
                val widths = LinkedHashMap<Int, Double>(columnCount)
                repeat(columnCount) {
                    val key = data.readInt()
                    val value = data.readDouble()
                    require(widths.put(key, value) == null) { "Duplicate workbook column metadata." }
                }
                val rowCount = data.readInt()
                require(rowCount in 0..MAX_DIMENSIONS) { "Workbook row metadata is invalid." }
                val heights = LinkedHashMap<Int, Double>(rowCount)
                repeat(rowCount) {
                    val key = data.readInt()
                    val value = data.readDouble()
                    require(heights.put(key, value) == null) { "Duplicate workbook row metadata." }
                }
                val cellCount = data.readInt()
                require(cellCount in 0..WorkbookLimits.MAX_STORED_CELLS_PER_SHEET) {
                    "Workbook cell count is invalid."
                }
                totalCells += cellCount
                require(totalCells <= MAX_WORKBOOK_CELLS) { "Workbook recovery cell limit exceeded." }
                val cells = LinkedHashMap<CellAddress, CellRecord>(cellCount)
                repeat(cellCount) {
                    val address = CellAddress(data.readInt(), data.readInt())
                    val record = CellRecord(readValue(data), readStyle(data))
                    require(cells.put(address, record) == null) { "Duplicate workbook cell address." }
                }
                sheets += Worksheet(
                    id = sheetId,
                    name = sheetName,
                    cells = cells,
                    hidden = hidden,
                    columnWidths = widths,
                    rowHeights = heights,
                    frozenRows = frozenRows,
                    frozenColumns = frozenColumns
                )
            }
            require(data.read() == -1) { "Workbook recovery data contains trailing content." }
            return Workbook(id, name, sheets, activeSheetId)
        }
    }

    private fun writeBoundedString(data: DataOutputStream, value: String, maximumBytes: Int) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        require(bytes.size <= maximumBytes) { "Workbook text field exceeds its byte limit." }
        data.writeInt(bytes.size)
        data.write(bytes)
    }

    private fun readBoundedString(data: DataInputStream, maximumBytes: Int): String {
        val length = data.readInt()
        require(length in 0..maximumBytes) { "Workbook text field length is invalid." }
        val bytes = ByteArray(length)
        data.readFully(bytes)
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
            .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
        return try {
            decoder.decode(java.nio.ByteBuffer.wrap(bytes)).toString()
        } catch (failure: java.nio.charset.CharacterCodingException) {
            throw IllegalArgumentException("Workbook text field is not valid UTF-8.", failure)
        }
    }
    private fun writeValue(data: DataOutputStream, value: CellValue) {
        when (value) {
            CellValue.Blank -> data.writeByte(0)
            is CellValue.Text -> { data.writeByte(1); writeBoundedString(data, value.value, WorkbookLimits.MAX_CELL_TEXT_LENGTH * 4) }
            is CellValue.Number -> { data.writeByte(2); data.writeDouble(value.value) }
            is CellValue.BooleanValue -> { data.writeByte(3); data.writeBoolean(value.value) }
            is CellValue.Formula -> { data.writeByte(4); writeBoundedString(data, value.expression, WorkbookLimits.MAX_FORMULA_LENGTH * 4) }
            is CellValue.Error -> { data.writeByte(5); data.writeUTF(value.code.name) }
        }
    }

    private fun readValue(data: DataInputStream): CellValue = when (data.readUnsignedByte()) {
        0 -> CellValue.Blank
        1 -> CellValue.Text(readBoundedString(data, WorkbookLimits.MAX_CELL_TEXT_LENGTH * 4))
        2 -> CellValue.Number(data.readDouble())
        3 -> CellValue.BooleanValue(data.readBoolean())
        4 -> CellValue.Formula(readBoundedString(data, WorkbookLimits.MAX_FORMULA_LENGTH * 4))
        5 -> CellValue.Error(ErrorCode.valueOf(data.readUTF()))
        else -> throw IllegalArgumentException("Workbook cell value type is invalid.")
    }

    private fun writeStyle(data: DataOutputStream, style: CellStyle) {
        data.writeBoolean(style.fontFamily != null)
        style.fontFamily?.let(data::writeUTF)
        data.writeInt(style.fontSizeSp)
        data.writeBoolean(style.bold)
        data.writeBoolean(style.italic)
        data.writeBoolean(style.underline)
        data.writeBoolean(style.strikeThrough)
        data.writeBoolean(style.textColorArgb != null)
        style.textColorArgb?.let(data::writeLong)
        data.writeBoolean(style.fillColorArgb != null)
        style.fillColorArgb?.let(data::writeLong)
        data.writeUTF(style.horizontalAlignment.name)
        data.writeUTF(style.verticalAlignment.name)
        data.writeBoolean(style.wrapText)
        data.writeUTF(style.numberFormat)
    }

    private fun readStyle(data: DataInputStream): CellStyle {
        val fontFamily = if (data.readBoolean()) data.readUTF() else null
        val fontSize = data.readInt()
        val bold = data.readBoolean()
        val italic = data.readBoolean()
        val underline = data.readBoolean()
        val strike = data.readBoolean()
        val textColor = if (data.readBoolean()) data.readLong() else null
        val fillColor = if (data.readBoolean()) data.readLong() else null
        val horizontal = HorizontalAlignment.valueOf(data.readUTF())
        val vertical = VerticalAlignment.valueOf(data.readUTF())
        val wrap = data.readBoolean()
        val numberFormat = data.readUTF()
        return CellStyle(fontFamily, fontSize, bold, italic, underline, strike, textColor,
            fillColor, horizontal, vertical, wrap, numberFormat)
    }
}
