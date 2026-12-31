package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormaFiniteCarouselBoundsTest {
    @Test
    fun selectionAdvancesOneItemWithoutWrappingAtLastBoundary() {
        assertEquals(1, moveFormaCarouselSelection(currentIndex = 0, delta = 1, itemCount = 3))
        assertEquals(2, moveFormaCarouselSelection(currentIndex = 2, delta = 1, itemCount = 3))
    }

    @Test
    fun selectionMovesBackOneItemWithoutWrappingAtFirstBoundary() {
        assertEquals(1, moveFormaCarouselSelection(currentIndex = 2, delta = -1, itemCount = 3))
        assertEquals(0, moveFormaCarouselSelection(currentIndex = 0, delta = -1, itemCount = 3))
    }

    @Test
    fun invalidCurrentIndexAndDeltaAreClamped() {
        assertEquals(0, moveFormaCarouselSelection(currentIndex = -10, delta = -1, itemCount = 3))
        assertEquals(2, moveFormaCarouselSelection(currentIndex = 20, delta = 1, itemCount = 3))
        assertEquals(1, moveFormaCarouselSelection(currentIndex = 1, delta = 99, itemCount = 3))
    }

    @Test
    fun emptyItemListReturnsNoSelection() {
        assertNull(moveFormaCarouselSelection(currentIndex = 0, delta = 1, itemCount = 0))
        assertNull(moveFormaCarouselSelection(currentIndex = 0, delta = -1, itemCount = -1))
    }
}
