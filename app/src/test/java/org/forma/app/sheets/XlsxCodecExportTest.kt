package org.forma.app.sheets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.ZipInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource
import java.io.StringReader

class XlsxCodecExportTest {
    @Test
    fun exportsWellFormedMultiSheetWorkbookWithTypedCellsAndFormulaSource() {
        var first = Worksheet("s1", "Summary")
        first = first.withCell(
            CellAddress.parse("A1"),
            CellRecord(
                CellValue.Text("Revenue & costs"),
                CellStyle(bold = true, italic = true, fillColorArgb = 0xFFFFE699L, numberFormat = "#,##0.00")
            )
        )
        first = first.withCell(CellAddress.parse("B1"), CellRecord(CellValue.Number(1250.5)))
        first = first.withCell(CellAddress.parse("C1"), CellRecord(CellValue.Formula("=SUM(B1,2)")))
        val second = Worksheet("s2", "Details").withCell(
            CellAddress.parse("A1"),
            CellRecord(CellValue.BooleanValue(true))
        )
        val workbook = Workbook("w1", "Budget", listOf(first, second), "s1")

        val entries = unzip(XlsxCodec.export(workbook))
        assertTrue(entries.containsKey("[Content_Types].xml"))
        assertTrue(entries.containsKey("xl/workbook.xml"))
        assertTrue(entries.containsKey("xl/worksheets/sheet1.xml"))
        assertTrue(entries.containsKey("xl/worksheets/sheet2.xml"))

        entries.filterKeys { it.endsWith(".xml") || it.endsWith(".rels") }.forEach { (_, bytes) ->
            parseXml(bytes.toString(Charsets.UTF_8))
        }

        val workbookXml = entries.getValue("xl/workbook.xml").toString(Charsets.UTF_8)
        assertTrue(workbookXml.contains("name=\"Summary\""))
        assertTrue(workbookXml.contains("name=\"Details\""))
        val sheetXml = entries.getValue("xl/worksheets/sheet1.xml").toString(Charsets.UTF_8)
        assertTrue(sheetXml.contains("Revenue &amp; costs"))
        assertTrue(sheetXml.contains(" s=\"1\""))
        val stylesXml = entries.getValue("xl/styles.xml").toString(Charsets.UTF_8)
        assertTrue(stylesXml.contains("<b/>"))
        assertTrue(stylesXml.contains("<i/>"))
        assertTrue(stylesXml.contains("FFFFE699"))
        assertTrue(stylesXml.contains("#,##0.00"))
        assertTrue(sheetXml.contains("<f>SUM(B1,2)</f>"))
        assertTrue(sheetXml.contains("<v>1250.5</v>"))
        assertEquals(2, entries.keys.count { it.startsWith("xl/worksheets/sheet") && it.endsWith(".xml") })
    }

    @Test
    fun roundTripsCustomColumnWidthsAndRowHeights() {
        val sheet = Worksheet(
            id = "sheet-dimensions",
            name = "Dimensions",
            columnWidths = mapOf(1 to 12.5, 3 to 24.0),
            rowHeights = mapOf(2 to 30.0, 7 to 42.5)
        ).withCell(
            CellAddress.parse("A2"),
            CellRecord(CellValue.Text("Resized"))
        )
        val workbook = Workbook("workbook-dimensions", "Dimensions", listOf(sheet), sheet.id)

        val imported = XlsxCodec.import(XlsxCodec.export(workbook))
        val importedSheet = imported.activeSheet()

        assertEquals(mapOf(1 to 12.5, 3 to 24.0), importedSheet.columnWidths)
        assertEquals(mapOf(2 to 30.0, 7 to 42.5), importedSheet.rowHeights)
        assertEquals(CellValue.Text("Resized"), importedSheet.cell(CellAddress.parse("A2")).value)
    }

    @Test
    fun rejectsHiddenRowsAndColumnsInsteadOfSilentlyChangingTheirVisibility() {
        val original = unzip(XlsxCodec.export(Workbook.blank()))
        val sheetPath = "xl/worksheets/sheet1.xml"

        val hiddenRowEntries = original.toMutableMap()
        val sheetWithHiddenRow = hiddenRowEntries.getValue(sheetPath).toString(Charsets.UTF_8)
            .replace("<sheetData>", "<sheetData><row r=\"1\" hidden=\"1\"></row>")
        hiddenRowEntries[sheetPath] = sheetWithHiddenRow.toByteArray(Charsets.UTF_8)
        assertThrows(IOException::class.java) { XlsxCodec.import(repack(hiddenRowEntries)) }

        val hiddenColumnEntries = original.toMutableMap()
        val sheetWithHiddenColumn = hiddenColumnEntries.getValue(sheetPath).toString(Charsets.UTF_8)
            .replace("</sheetViews>", "</sheetViews><cols><col min=\"1\" max=\"1\" width=\"10\" hidden=\"1\"/></cols>")
        hiddenColumnEntries[sheetPath] = sheetWithHiddenColumn.toByteArray(Charsets.UTF_8)
        assertThrows(IOException::class.java) { XlsxCodec.import(repack(hiddenColumnEntries)) }
    }

    private fun repack(entries: Map<String, ByteArray>): ByteArray {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            entries.forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return output.toByteArray()
    }

    private fun unzip(bytes: ByteArray): Map<String, ByteArray> {
        val entries = LinkedHashMap<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val output = java.io.ByteArrayOutputStream()
                zip.copyTo(output)
                entries[entry.name] = output.toByteArray()
            }
        }
        return entries
    }

    private fun parseXml(xml: String) {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            setAttribute("http://javax.xml.XMLConstants/property/accessExternalDTD", "")
            setAttribute("http://javax.xml.XMLConstants/property/accessExternalSchema", "")
        }
        factory.newDocumentBuilder().parse(InputSource(StringReader(xml)))
    }
}
