package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormaMotionSpecTest {
    @Test
    fun animationPolicyFollowsPlatformAnimatorAvailability() {
        assertTrue(FormaMotion.isAnimationEnabled(platformAnimatorsEnabled = true))
        assertFalse(FormaMotion.isAnimationEnabled(platformAnimatorsEnabled = false))
    }

    @Test
    fun motionDurationsStayWithinDocumentedRanges() {
        assertEquals(120, FormaMotion.MICRO_DURATION_MS)
        assertEquals(180, FormaMotion.SHORT_DURATION_MS)
        assertEquals(240, FormaMotion.STANDARD_DURATION_MS)
        assertEquals(320, FormaMotion.EMPHASIS_DURATION_MS)

        assertTrue(FormaMotion.MICRO_DURATION_MS in 100..140)
        assertTrue(FormaMotion.SHORT_DURATION_MS in 160..200)
        assertTrue(FormaMotion.STANDARD_DURATION_MS in 220..280)
        assertTrue(FormaMotion.EMPHASIS_DURATION_MS in 300..380)
    }
}
