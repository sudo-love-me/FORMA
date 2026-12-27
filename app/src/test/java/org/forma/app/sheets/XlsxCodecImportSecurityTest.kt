package org.forma.app.sheets

import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class XlsxCodecImportSecurityTest {
    @Test
    fun rejectsDefinedNamesInsteadOfSilentlyDroppingThem() {
        val bytes = mutatePackage { entries ->
            val workbook = entries.getValue("xl/workbook.xml").toString(Charsets.UTF_8)
            entries["xl/workbook.xml"] = workbook.replace(
                "</workbook>",
                "<definedNames><definedName name=\"BudgetRange\">Sheet1!\$A\$1</definedName></definedNames></workbook>"
            ).toByteArray(Charsets.UTF_8)
        }

        assertThrows(IOException::class.java) { XlsxCodec.import(bytes) }
    }

    @Test
    fun rejectsMergedCellsInsteadOfSilentlyDroppingThem() {
        val bytes = mutatePackage { entries ->
            val worksheet = entries.getValue("xl/worksheets/sheet1.xml").toString(Charsets.UTF_8)
            entries["xl/worksheets/sheet1.xml"] = worksheet.replace(
                "</worksheet>",
                "<mergeCells count=\"1\"><mergeCell ref=\"A1:B1\"/></mergeCells></worksheet>"
            ).toByteArray(Charsets.UTF_8)
        }

        assertThrows(IOException::class.java) { XlsxCodec.import(bytes) }
    }

    @Test
    fun rejectsWorksheetDataValidationInsteadOfSilentlyDroppingIt() {
        val bytes = mutatePackage { entries ->
            val worksheet = entries.getValue("xl/worksheets/sheet1.xml").toString(Charsets.UTF_8)
            entries["xl/worksheets/sheet1.xml"] = worksheet.replace(
                "</worksheet>",
                "<dataValidations count=\"1\"><dataValidation type=\"whole\" operator=\"greaterThan\" formula1=\"0\"/></dataValidations></worksheet>"
            ).toByteArray(Charsets.UTF_8)
        }

        assertThrows(IOException::class.java) { XlsxCodec.import(bytes) }
    }

    @Test
    fun rejectsUnknownPackagePartsInsteadOfSilentlyDroppingThem() {
        val bytes = mutatePackage { entries ->
            entries["xl/customExtension.xml"] = "<customExtension/>".toByteArray(Charsets.UTF_8)
        }

        assertThrows(IOException::class.java) { XlsxCodec.import(bytes) }
    }

    private fun mutatePackage(mutate: (MutableMap<String, ByteArray>) -> Unit): ByteArray {
        val entries = unzip(XlsxCodec.export(Workbook.blank()))
        mutate(entries)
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

    private fun unzip(bytes: ByteArray): MutableMap<String, ByteArray> {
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
