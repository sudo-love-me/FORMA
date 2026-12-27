package org.forma.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SignatureFontOptionsInstrumentedTest {
    @Test
    fun cursiveAndDancingScriptResolveToDifferentBundledTypefaces() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        val cursive = signatureTypeface("cursive", context)
        val dancingScript = signatureTypeface("dancing_script", context)

        assertNotEquals(cursive, dancingScript)
        assertEquals(context.resources.getFont(R.font.satisfy), cursive)
        assertEquals(context.resources.getFont(R.font.dancing_script), dancingScript)
    }
}
