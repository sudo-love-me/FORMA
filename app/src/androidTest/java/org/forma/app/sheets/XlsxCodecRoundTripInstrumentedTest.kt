package org.forma.app.sheets

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

@RunWith(AndroidJUnit4::class)
class XlsxCodecRoundTripInstrumentedTest {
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

        val bytes = XlsxCodec.export(workbook)
        val imported = XlsxCodec.import(bytes)
        val recovered = XlsxCodec.import(bytes, "Recovered workbook", workbook.id)
        val importedSheet = imported.activeSheet()

        assertEquals("workbook-dimensions", recovered.id)
        assertEquals(mapOf(1 to 12.5, 3 to 24.0), importedSheet.columnWidths)
        assertEquals(mapOf(2 to 30.0, 7 to 42.5), importedSheet.rowHeights)
        assertEquals(CellValue.Text("Resized"), importedSheet.cell(CellAddress.parse("A2")).value)
    }

    @Test
    fun roundTripsTheActiveWorksheetSelection() {
        val first = Worksheet("sheet-first", "First")
        val second = Worksheet("sheet-second", "Second")
        val workbook = Workbook("workbook-active", "Active", listOf(first, second), second.id)

        val imported = XlsxCodec.import(XlsxCodec.export(workbook))

        assertEquals("Second", imported.activeSheet().name)
    }

    @Test
    fun roundTripsFrozenRowsAndColumnsForEachPaneOrientation() {
        val cases = listOf(
            Triple(2, 0, "bottomLeft"),
            Triple(0, 3, "topRight"),
            Triple(2, 3, "bottomRight")
        )
        cases.forEachIndexed { index, (rows, columns, expectedPane) ->
            val sheet = Worksheet(
                id = "sheet-frozen-$index",
                name = "Frozen$index",
                frozenRows = rows,
                frozenColumns = columns
            )
            val workbook = Workbook("workbook-frozen-$index", "Frozen", listOf(sheet), sheet.id)
            val bytes = XlsxCodec.export(workbook)
            val imported = XlsxCodec.import(bytes).activeSheet()

            assertEquals(rows, imported.frozenRows)
            assertEquals(columns, imported.frozenColumns)
            val worksheetXml = unzip(bytes).getValue("xl/worksheets/sheet1.xml").toString(Charsets.UTF_8)
            assertTrue(worksheetXml.contains("activePane=\"$expectedPane\""))
        }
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


    @Test
    fun rejectsDirectoryEntriesThatContainPayload() {
        val entries = unzip(XlsxCodec.export(Workbook.blank()))
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            entries.forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
            zip.putNextEntry(ZipEntry("unexpected/"))
            zip.write("payload".toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }

        assertThrows(IOException::class.java) { XlsxCodec.import(output.toByteArray()) }
    }

    @Test
    fun rejectsDuplicateRelationshipIdentifiers() {
        val entries = unzip(XlsxCodec.export(Workbook.blank())).toMutableMap()
        val relationshipsPath = "xl/_rels/workbook.xml.rels"
        val relationships = entries.getValue(relationshipsPath).toString(Charsets.UTF_8)
        val duplicate = """<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>"""
        entries[relationshipsPath] = relationships.replace(
            "</Relationships>",
            "$duplicate</Relationships>"
        ).toByteArray(Charsets.UTF_8)

        assertThrows(IOException::class.java) { XlsxCodec.import(repack(entries)) }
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
                val output = ByteArrayOutputStream()
                zip.copyTo(output)
                entries[entry.name] = output.toByteArray()
            }
        }
        return entries
    }
}
