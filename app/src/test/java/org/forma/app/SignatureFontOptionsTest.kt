package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Test

class SignatureFontOptionsTest {
    @Test
    fun acceptsBundledSignatureFontIds() {
        assertEquals("dancing_script", normalizeSignatureFontFamily("dancing_script"))
        assertEquals("homemade_apple", normalizeSignatureFontFamily("homemade_apple"))
        assertEquals("great_vibes", normalizeSignatureFontFamily("great_vibes"))
        assertEquals("alex_brush", normalizeSignatureFontFamily("alex_brush"))
    }

    @Test
    fun preservesExistingFontSelectionsForSavedDraftCompatibility() {
        listOf("cursive", "handwritten", "casual", "serif", "simple", "mono", "classic")
            .forEach { family ->
                assertEquals(family, normalizeSignatureFontFamily(family))
            }
    }

    @Test
    fun cursiveAndDancingScriptAreSeparateBundledFontOptions() {
        assertEquals("cursive", normalizeSignatureFontFamily("cursive"))
        assertEquals("dancing_script", normalizeSignatureFontFamily("dancing_script"))
    }

    @Test
    fun unknownOrUntrustedDraftFontIdsFallBackToCursive() {
        assertEquals("cursive", normalizeSignatureFontFamily(""))
        assertEquals("cursive", normalizeSignatureFontFamily("unknown-font"))
        assertEquals("cursive", normalizeSignatureFontFamily("../dancing_script"))
    }
}
