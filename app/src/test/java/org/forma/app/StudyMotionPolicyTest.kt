package org.forma.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyMotionPolicyTest {
    @Test
    fun motionRequiresPlatformAnimatorAndEveryPositiveFiniteScale() {
        assertTrue(isStudyMotionEnabled(true, 1f, 1f, 1f))
        assertFalse(isStudyMotionEnabled(false, 1f, 1f, 1f))
        assertFalse(isStudyMotionEnabled(true, 0f, 1f, 1f))
        assertFalse(isStudyMotionEnabled(true, 1f, 0f, 1f))
        assertFalse(isStudyMotionEnabled(true, 1f, 1f, 0f))
    }

    @Test
    fun allScalesRejectNegativeAndNonFiniteValues() {
        val invalidScales = listOf(
            -1f,
            Float.NaN,
            Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY
        )
        invalidScales.forEach { scale ->
            assertFalse(isStudyMotionEnabled(true, scale, 1f, 1f))
            assertFalse(isStudyMotionEnabled(true, 1f, scale, 1f))
            assertFalse(isStudyMotionEnabled(true, 1f, 1f, scale))
        }
    }

    @Test
    fun positiveFiniteScalesRemainEnabled() {
        val validScales = listOf(0.01f, 0.5f, 1f, 2f)
        validScales.forEach { scale ->
            assertTrue(isStudyMotionEnabled(true, scale, 1f, 1f))
            assertTrue(isStudyMotionEnabled(true, 1f, scale, 1f))
            assertTrue(isStudyMotionEnabled(true, 1f, 1f, scale))
        }
    }
}
