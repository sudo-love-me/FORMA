package org.forma.app

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipFile
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PdfTemporaryStorageSecurityInstrumentedTest {
    @Test
    fun imageToPdfIntermediateIsEncryptedAndCanBeOpenedAfterExplicitDecryption() {
        assumeTrue("This test requires hardware-backed Android Keystore support.", RecentDocumentCrypto.isHardwareBackedKeyAvailable())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val updateCache = File(context.cacheDir, "updates")
        if (!updateCache.exists()) assertTrue("Could not create scoped test cache.", updateCache.mkdirs())
        assertTrue("Scoped test cache is not a directory.", updateCache.isDirectory)
        val source = File.createTempFile("forma-test-image-", ".jpg", updateCache)
        val sourceBitmap = Bitmap.createBitmap(160, 200, Bitmap.Config.ARGB_8888)
        val thumbnail = Bitmap.createBitmap(24, 32, Bitmap.Config.ARGB_8888)
        var encryptedPdf: File? = null
        var verificationPdf: File? = null
        try {
            sourceBitmap.eraseColor(Color.CYAN)
            source.outputStream().use { output ->
                assertTrue(sourceBitmap.compress(Bitmap.CompressFormat.JPEG, 85, output))
            }
            val item = ImagePdfItem(
                uri = Uri.fromFile(source),
                name = "synthetic.jpg",
                thumbnail = thumbnail,
                sourcePixelCount = 160L * 200L
            )
            val generatedPdf = createImagePdfFile(
                context = context,
                items = listOf(item),
                pageSize = ImagePdfPageSize.A4,
                orientation = ImagePdfOrientation.AUTO,
                margins = ImagePdfMargins.NORMAL,
                fit = ImagePdfFit.FIT,
                onProgress = {}
            )
            encryptedPdf = generatedPdf
            val encryptedContent = String(generatedPdf.readBytes(), StandardCharsets.ISO_8859_1)
            assertFalse(encryptedContent.contains("%PDF-"))

            val decryptedPdf = File.createTempFile("forma-image-pdf-verification-", ".pdf", context.cacheDir)
            verificationPdf = decryptedPdf
            decryptedPdf.outputStream().use { output ->
                RecentDocumentCrypto.openDecryptedInputStream(
                    generatedPdf,
                    IMAGE_PDF_CRYPTO_PURPOSE,
                    IMAGE_PDF_MAX_OUTPUT_BYTES
                ).use { input -> input.copyTo(output) }
            }
            ParcelFileDescriptor.open(
                decryptedPdf,
                ParcelFileDescriptor.MODE_READ_ONLY
            ).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    assertEquals(1, renderer.pageCount)
                }
            }
        } finally {
            encryptedPdf?.delete()
            verificationPdf?.delete()
            source.delete()
            if (!sourceBitmap.isRecycled) sourceBitmap.recycle()
            if (!thumbnail.isRecycled) thumbnail.recycle()
        }
    }

    @Test
    fun pdfToolkitCopyAndPageZipWriteDirectlyToSelectedDestinations() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val source = createSyntheticPdf(context.cacheDir, pageCount = 2)
        val copy = File.createTempFile("forma-pdf-copy-test-", ".pdf", context.cacheDir)
        val zip = File.createTempFile("forma-pdf-pages-test-", ".zip", context.cacheDir)
        try {
            copyPdfToDestination(context, Uri.fromFile(source), Uri.fromFile(copy))
            assertArrayEquals(source.readBytes(), copy.readBytes())

            exportPdfPagesAsZip(context, Uri.fromFile(source), Uri.fromFile(zip))
            ZipFile(zip).use { archive ->
                assertTrue(archive.getEntry("page-001.png") != null)
                assertTrue(archive.getEntry("page-002.png") != null)
            }
        } finally {
            source.delete()
            copy.delete()
            zip.delete()
        }
    }

    private fun createSyntheticPdf(directory: File, pageCount: Int): File {
        val outputFile = File.createTempFile("forma-pdf-toolkit-test-", ".pdf", directory)
        val document = PdfDocument()
        try {
            repeat(pageCount) { index ->
                val page = document.startPage(
                    PdfDocument.PageInfo.Builder(200, 300, index + 1).create()
                )
                page.canvas.drawColor(Color.WHITE)
                page.canvas.drawText("Synthetic page ${index + 1}", 12f, 28f, Paint(Paint.ANTI_ALIAS_FLAG))
                document.finishPage(page)
            }
            FileOutputStream(outputFile).use { document.writeTo(it) }
        } finally {
            document.close()
        }
        return outputFile
    }
}
