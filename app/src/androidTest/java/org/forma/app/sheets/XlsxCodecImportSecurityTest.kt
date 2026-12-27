package org.forma.app.sheets

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

@RunWith(AndroidJUnit4::class)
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

        assertImportRejected(bytes, "unsupported feature")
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

        assertImportRejected(bytes, "unsupported feature")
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

        assertImportRejected(bytes, "unsupported feature")
    }

    @Test
    fun rejectsUnknownPackagePartsInsteadOfSilentlyDroppingThem() {
        val bytes = mutatePackage { entries ->
            entries["xl/customExtension.xml"] = "<customExtension/>".toByteArray(Charsets.UTF_8)
        }

        assertImportRejected(bytes, "cannot preserve")
    }

    private fun assertImportRejected(bytes: ByteArray, expectedMessage: String) {
        val failure = runCatching { XlsxCodec.import(bytes) }.exceptionOrNull()
        assertNotNull("Expected unsupported workbook content to be rejected.", failure)
        val chain = generateSequence(failure) { it.cause }.toList()
        val diagnostic = chain.joinToString(" -> ") { "${it::class.java.simpleName}: ${it.message}" }
        assertTrue("Expected IOException in the rejection chain; got $diagnostic", chain.any { it is IOException })
        assertTrue("Expected '$expectedMessage' in the rejection chain; got $diagnostic", chain.any {
            it.message?.contains(expectedMessage, ignoreCase = true) == true
        })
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
