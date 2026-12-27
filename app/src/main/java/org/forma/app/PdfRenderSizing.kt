package org.forma.app

import kotlin.math.sqrt

/**
 * Calculates a PDF page preview size without allocating an unbounded bitmap.
 *
 * The returned dimensions preserve the page aspect ratio while limiting the
 * longest edge and total pixel count. ARGB_8888 uses approximately four bytes
 * per pixel, so the default limit caps the bitmap near 24 MiB.
 */
internal const val MAX_PDF_INPUT_BYTES = 100L * 1024L * 1024L
internal const val MAX_PDF_PAGE_COUNT = 10_000

internal fun validatePdfInputSize(sizeBytes: Long?) {
    require(sizeBytes != null && sizeBytes > 0L) {
        "FORMA cannot verify this PDF's file size. Choose a local copy or a document provider that reports its size."
    }
    require(sizeBytes <= MAX_PDF_INPUT_BYTES) {
        "This PDF exceeds FORMA's 100 MB preview limit."
    }
}

internal fun validatePdfPageCount(pageCount: Int) {
    require(pageCount in 1..MAX_PDF_PAGE_COUNT) {
        "This PDF exceeds FORMA's 10,000-page preview limit."
    }
}

internal data class PdfRenderSize(
    val width: Int,
    val height: Int
)

internal fun calculatePdfRenderSize(
    pageWidth: Int,
    pageHeight: Int,
    targetWidth: Int = 1400,
    maxDimension: Int = 4096,
    maxPixels: Long = 6_000_000L
): PdfRenderSize {
    require(pageWidth > 0) { "PDF page width must be positive." }
    require(pageHeight > 0) { "PDF page height must be positive." }
    require(targetWidth > 0) { "Target width must be positive." }
    require(maxDimension > 0) { "Maximum dimension must be positive." }
    require(maxPixels > 0L) { "Maximum pixel count must be positive." }

    val pageArea = pageWidth.toDouble() * pageHeight.toDouble()
    val scale = minOf(
        targetWidth.toDouble() / pageWidth.toDouble(),
        maxDimension.toDouble() / pageWidth.toDouble(),
        maxDimension.toDouble() / pageHeight.toDouble(),
        sqrt(maxPixels.toDouble() / pageArea)
    )

    val width = (pageWidth.toDouble() * scale)
        .toInt()
        .coerceIn(1, maxDimension)
    val height = (pageHeight.toDouble() * scale)
        .toInt()
        .coerceIn(1, maxDimension)

    check(width.toLong() * height.toLong() <= maxPixels) {
        "Calculated PDF preview exceeds the configured pixel limit."
    }

    return PdfRenderSize(width, height)
}
