package org.forma.app

import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationDraftCodecTest {
    @Test
    fun roundTripsMultipleSlides() {
        val slides = listOf(
            "Opening" to "First slide",
            "Budget / plan" to "Line one\nLine two",
            "" to "Symbols: . | / and emoji 🎨"
        )
        assertEquals(slides, PresentationDraftCodec.decode(PresentationDraftCodec.encode(slides)))
    }

    @Test
    fun emptyDraftDecodesToNoSlides() {
        assertTrue(PresentationDraftCodec.decode("").isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun malformedDraftIsRejected() {
        PresentationDraftCodec.decode("not-a-valid-slide")
    }

    @Test
    fun rejectsMoreThanMaximumSlidesDuringEncoding() {
        val slides = List(PresentationDraftCodec.MAX_SLIDES + 1) { "Slide" to "Body" }
        assertTrue(runCatching { PresentationDraftCodec.encode(slides) }.isFailure)
    }

    @Test
    fun rejectsMoreThanMaximumSlidesDuringDecoding() {
        val payload = List(PresentationDraftCodec.MAX_SLIDES + 1) { "." }.joinToString("\n")
        assertTrue(runCatching { PresentationDraftCodec.decode(payload) }.isFailure)
    }

    @Test
    fun rejectsOversizedSlideFields() {
        val oversized = "x".repeat(PresentationDraftCodec.MAX_SLIDE_TEXT_CHARS + 1)
        assertTrue(runCatching {
            PresentationDraftCodec.encode(listOf(oversized to "body"))
        }.isFailure)
    }

    @Test
    fun rejectsTotalEncodedDraftAboveStorageLimit() {
        // Supplementary-plane characters use two UTF-16 code units and four UTF-8 bytes.
        // This reaches the total encoded-size limit without violating the per-field character cap.
        val largestUtf8Text = "😀".repeat(PresentationDraftCodec.MAX_SLIDE_TEXT_CHARS / 2)
        val slides = List(PresentationDraftCodec.MAX_SLIDES) {
            largestUtf8Text to largestUtf8Text
        }
        assertTrue(runCatching { PresentationDraftCodec.encode(slides) }.isFailure)
    }

    @Test
    fun rejectsMalformedBase64AndInvalidUtf8RecoveryFields() {
        assertTrue(runCatching { PresentationDraftCodec.decode("%%%." ) }.isFailure)
        val invalidUtf8 = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(byteArrayOf(0xC3.toByte(), 0x28))
        assertTrue(runCatching { PresentationDraftCodec.decode(".$invalidUtf8") }.isFailure)
    }
}
