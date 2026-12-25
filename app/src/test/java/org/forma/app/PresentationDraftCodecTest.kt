package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationDraftCodecTest {
    @Test fun roundTripsMultipleSlides() {
        val slides = listOf(
            "Opening" to "First slide",
            "Budget / plan" to "Line one\nLine two",
            "" to "Symbols: . | / and emoji 🎨"
        )
        assertEquals(slides, PresentationDraftCodec.decode(PresentationDraftCodec.encode(slides)))
    }

    @Test fun emptyDraftDecodesToNoSlides() {
        assertTrue(PresentationDraftCodec.decode("").isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun malformedDraftIsRejected() {
        PresentationDraftCodec.decode("not-a-valid-slide")
    }
}
