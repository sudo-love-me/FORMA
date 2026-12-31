package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfRenderSizingTest {
    @Test
    fun standardPageUsesReadableTargetWidthAndPreservesAspectRatio() {
        val size = calculatePdfRenderSize(pageWidth = 612, pageHeight = 792)

        assertEquals(1400, size.width)
        assertTrue(size.height > size.width)
        assertTrue(size.width.toDouble() / size.height.toDouble() < 1.0)
        assertWithinLimits(size)
    }

    @Test
    fun veryTallPageIsBoundedByMaximumDimension() {
        val size = calculatePdfRenderSize(pageWidth = 1000, pageHeight = 100_000)

        assertEquals(4096, size.height)
        assertWithinLimits(size)
    }

    @Test
    fun unusuallyLargeSquarePageIsBoundedByPixelCount() {
        val size = calculatePdfRenderSize(pageWidth = 100_000, pageHeight = 100_000)

        assertTrue(size.width.toLong() * size.height.toLong() <= 6_000_000L)
        assertWithinLimits(size)
    }

    @Test
    fun extremeAspectRatioStillProducesPositiveDimensions() {
        val size = calculatePdfRenderSize(pageWidth = 1, pageHeight = 1_000_000)

        assertTrue(size.width >= 1)
        assertTrue(size.height >= 1)
        assertWithinLimits(size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroWidth() {
        calculatePdfRenderSize(pageWidth = 0, pageHeight = 792)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeHeight() {
        calculatePdfRenderSize(pageWidth = 612, pageHeight = -1)
    }

    @Test
    fun acceptsPdfInputAtConfiguredSizeLimit() {
        validatePdfInputSize(MAX_PDF_INPUT_BYTES)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownPdfInputSize() {
        validatePdfInputSize(null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPdfInputAboveConfiguredSizeLimit() {
        validatePdfInputSize(MAX_PDF_INPUT_BYTES + 1L)
    }

    @Test
    fun acceptsPdfPageCountAtConfiguredLimit() {
        validatePdfPageCount(MAX_PDF_PAGE_COUNT)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPdfWithNoPages() {
        validatePdfPageCount(0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPdfAboveConfiguredPageLimit() {
        validatePdfPageCount(MAX_PDF_PAGE_COUNT + 1)
    }

    private fun assertWithinLimits(size: PdfRenderSize) {
        assertTrue(size.width <= 4096)
        assertTrue(size.height <= 4096)
        assertTrue(size.width.toLong() * size.height.toLong() <= 6_000_000L)
    }
}
