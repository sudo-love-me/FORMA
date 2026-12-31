package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormaMotionSpecTest {
    @Test
    fun animationPolicyRequiresAllPlatformScalesToBeEnabled() {
        assertTrue(FormaMotionPolicy.isAnimationEnabled(true, 1f, 1f, 1f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(false, 1f, 1f, 1f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(true, 0f, 1f, 1f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(true, 1f, 0f, 1f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(true, 1f, 1f, 0f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(true, -1f, 1f, 1f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(true, 1f, -1f, 1f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(true, 1f, 1f, -1f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(true, Float.NaN, 1f, 1f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(true, 1f, Float.POSITIVE_INFINITY, 1f))
        assertFalse(FormaMotionPolicy.isAnimationEnabled(true, 1f, 1f, Float.NEGATIVE_INFINITY))
    }

    @Test
    fun everyPlatformScaleRejectsZeroNegativeAndNonFiniteValues() {
        val invalidScales = listOf(
            0f,
            -0.1f,
            -1f,
            Float.NaN,
            Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY
        )

        invalidScales.forEach { invalidScale ->
            assertFalse(
                "Animator duration scale must reject $invalidScale",
                FormaMotionPolicy.isAnimationEnabled(true, invalidScale, 1f, 1f)
            )
            assertFalse(
                "Transition animation scale must reject $invalidScale",
                FormaMotionPolicy.isAnimationEnabled(true, 1f, invalidScale, 1f)
            )
            assertFalse(
                "Window animation scale must reject $invalidScale",
                FormaMotionPolicy.isAnimationEnabled(true, 1f, 1f, invalidScale)
            )
        }
    }

    @Test
    fun everyPlatformScaleAcceptsPositiveFiniteValues() {
        val validScales = listOf(0.01f, 0.5f, 1f, 2f)

        validScales.forEach { scale ->
            assertTrue(
                "Animator duration scale should accept $scale",
                FormaMotionPolicy.isAnimationEnabled(true, scale, 1f, 1f)
            )
            assertTrue(
                "Transition animation scale should accept $scale",
                FormaMotionPolicy.isAnimationEnabled(true, 1f, scale, 1f)
            )
            assertTrue(
                "Window animation scale should accept $scale",
                FormaMotionPolicy.isAnimationEnabled(true, 1f, 1f, scale)
            )
        }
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
