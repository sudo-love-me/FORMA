package org.forma.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

@RunWith(AndroidJUnit4::class)
class PdfSignaturePasswordInstrumentedTest {
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun protectedPdfRejectsWrongPasswordAndRendersWithCorrectPassword() {
        PDFBoxResourceLoader.init(context)
        val source = createProtectedPdf(userCanModify = true)
        try {
            assertThrows(InvalidPasswordException::class.java) {
                inspectPdfForSigning(context, source, "incorrect-password")
            }

            val inspection = inspectPdfForSigning(context, source, USER_PASSWORD)
            assertEquals(1, inspection.pageCount)
            assertTrue(inspection.encrypted)
            assertTrue(inspection.canModify)

            val preview = renderSignaturePage(context, null, source, USER_PASSWORD, 0)
            try {
                assertTrue(preview.bitmap.width > 0)
                assertTrue(preview.bitmap.height > 0)
                assertEquals(1, preview.pageCount)
            } finally {
                preview.bitmap.recycle()
            }
        } finally {
            source.fill(0)
        }
    }

    @Test
    fun signedOutputRetainsOriginalPdfPasswordProtection() {
        PDFBoxResourceLoader.init(context)
        val source = createProtectedPdf(userCanModify = true)
        val signature = createSignaturePng()
        var signed: ByteArray? = null
        try {
            signed = applyVisibleSignature(
                context = context,
                pdfBytes = source,
                signaturePng = signature,
                password = USER_PASSWORD,
                pageIndex = 0,
                xFraction = 0.10f,
                yFraction = 0.10f,
                widthFraction = 0.25f
            )

            val verified = inspectPdfForSigning(context, signed, USER_PASSWORD)
            assertEquals(1, verified.pageCount)
            assertTrue(verified.encrypted)
            assertTrue(verified.canModify)
            assertThrows(InvalidPasswordException::class.java) {
                inspectPdfForSigning(context, signed, "incorrect-password")
            }
        } finally {
            source.fill(0)
            signature.fill(0)
            signed?.fill(0)
        }
    }

    @Test
    fun ownerPasswordIsRequiredWhenUserPasswordDisallowsModification() {
        PDFBoxResourceLoader.init(context)
        val source = createProtectedPdf(userCanModify = false)
        try {
            val userInspection = inspectPdfForSigning(context, source, USER_PASSWORD)
            assertTrue(userInspection.encrypted)
            assertFalse(userInspection.canModify)

            val ownerInspection = inspectPdfForSigning(context, source, OWNER_PASSWORD)
            assertTrue(ownerInspection.encrypted)
            assertTrue(ownerInspection.canModify)
        } finally {
            source.fill(0)
        }
    }

    private fun createProtectedPdf(userCanModify: Boolean): ByteArray {
        val document = PDDocument()
        try {
            document.addPage(PDPage())
            val permissions = AccessPermission().apply {
                setCanModify(userCanModify)
            }
            val policy = StandardProtectionPolicy(OWNER_PASSWORD, USER_PASSWORD, permissions).apply {
                setEncryptionKeyLength(128)
                setPreferAES(true)
            }
            document.protect(policy)
            return ByteArrayOutputStream().use { output ->
                document.save(output)
                output.toByteArray()
            }
        } finally {
            document.close()
        }
    }

    private fun createSignaturePng(): ByteArray {
        val bitmap = Bitmap.createBitmap(240, 80, Bitmap.Config.ARGB_8888)
        try {
            bitmap.eraseColor(Color.TRANSPARENT)
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                strokeWidth = 5f
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            canvas.drawLine(12f, 58f, 62f, 24f, paint)
            canvas.drawLine(62f, 24f, 105f, 55f, paint)
            canvas.drawLine(105f, 55f, 170f, 18f, paint)
            canvas.drawLine(170f, 18f, 226f, 42f, paint)
            return ByteArrayOutputStream().use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    "Could not encode test signature image."
                }
                output.toByteArray()
            }
        } finally {
            bitmap.recycle()
        }
    }

    private companion object {
        const val OWNER_PASSWORD = "forma-test-owner-password"
        const val USER_PASSWORD = "forma-test-user-password"
    }
}
