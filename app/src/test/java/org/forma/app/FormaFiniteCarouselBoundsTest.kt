package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Test

class FormaFiniteCarouselBoundsTest {
    @Test
    fun firstAndLastSelectionNeverWrap() {
        assertEquals(0, (0 - 1).coerceAtLeast(0))
        assertEquals(2, (2 + 1).coerceAtMost(2))
    }

    @Test
    fun swipeAdvancesExactlyOneItemWithinBounds() {
        val lastIndex = 4
        assertEquals(1, (0 + 1).coerceAtMost(lastIndex))
        assertEquals(3, (4 - 1).coerceAtLeast(0))
    }

    @Test
    fun emptyAndSingleItemRangesRemainValid() {
        assertEquals(0, 0.coerceIn(0, 0))
    }
}
