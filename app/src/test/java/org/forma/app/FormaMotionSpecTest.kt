package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormaMotionSpecTest {
    @Test
    fun animationPolicyFollowsPlatformAnimatorAvailability() {
        assertTrue(FormaMotionPolicy.isAnimationEnabled(platformAnimatorsEnabled = true))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(platformAnimatorsEnabled = false))
    }

    @Test
    fun motionDurationsStayWithinDocumentedRanges() {
        assertEquals(120, FormaMotionPolicy.MICRO_DURATION_MS)
        assertEquals(180, FormaMotionPolicy.SHORT_DURATION_MS)
        assertEquals(240, FormaMotionPolicy.STANDARD_DURATION_MS)
        assertEquals(320, FormaMotionPolicy.EMPHASIS_DURATION_MS)

        assertTrue(FormaMotionPolicy.MICRO_DURATION_MS in 100..140)
        assertTrue(FormaMotionPolicy.SHORT_DURATION_MS in 160..200)
        assertTrue(FormaMotionPolicy.STANDARD_DURATION_MS in 220..280)
        assertTrue(FormaMotionPolicy.EMPHASIS_DURATION_MS in 300..380)
    }
}
