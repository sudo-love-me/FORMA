package org.forma.app.sheets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class WorkbookBinaryCodecTest {
    @Test
    fun roundTripsMultipleSheetsTypedCellsAndFormatting() {
        val first = Worksheet("sheet-1", "Summary")
            .withCell(
                CellAddress.parse("A1"),
                CellRecord(
                    CellValue.Text("FORMA spreadsheet 📊"),
                    CellStyle(bold = true, italic = true, numberFormat = "General")
                )
            )
            .withCell(CellAddress.parse("B2"), CellRecord(CellValue.Formula("=SUM(1,2,3)")))
            .copy(frozenRows = 1, frozenColumns = 1, columnWidths = mapOf(1 to 18.0))
        val second = Worksheet("sheet-2", "Details")
            .withCell(CellAddress.parse("C4"), CellRecord(CellValue.Number(42.5)))
        val workbook = Workbook("book-1", "Quarterly report", listOf(first, second), "sheet-2")

        assertEquals(workbook, WorkbookBinaryCodec.decode(WorkbookBinaryCodec.encode(workbook)))
    }

    @Test
    fun rejectsMalformedAndUnsupportedRecoveryPayloads() {
        assertThrows(IllegalArgumentException::class.java) {
            WorkbookBinaryCodec.decode("not-base64!")
        }
        val encoded = WorkbookBinaryCodec.encode(Workbook.blank())
        assertThrows(IllegalArgumentException::class.java) {
            WorkbookBinaryCodec.decode(encoded + "AAAA")
        }
    }

    @Test
    fun rejectsOversizedEncodedPayloadBeforeParsing() {
        assertThrows(IllegalArgumentException::class.java) {
            WorkbookBinaryCodec.decode("A".repeat(WorkbookBinaryCodecTestLimit.encodedChars))
        }
    }
}

private object WorkbookBinaryCodecTestLimit {
    const val encodedChars = 17 * 1024 * 1024
}
