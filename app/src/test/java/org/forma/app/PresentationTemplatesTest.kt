package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationTemplatesTest {
    @Test
    fun templatesHaveUniqueIdsAndNonBlankTitles() {
        val templates = PresentationTemplates.all

        assertTrue(templates.isNotEmpty())
        assertEquals(templates.size, templates.map { it.id }.toSet().size)
        assertTrue(templates.all { it.id.isNotBlank() && it.title.isNotBlank() })
    }

    @Test
    fun templatesContainUsableSlideOutlines() {
        PresentationTemplates.all.forEach { template ->
            assertTrue(template.slides.size in 2..10)
            assertTrue(template.slides.all { slide ->
                slide.title.isNotBlank() && slide.body.isNotBlank()
            })
        }
    }

    @Test
    fun examplesAreTextOnlyAndDoNotClaimPowerPointOutput() {
        val allText = PresentationTemplates.all.joinToString(" ") { template ->
            template.title + " " + template.description + " " +
                template.slides.joinToString(" ") { it.title + " " + it.body }
        }

        assertFalse(allText.contains(".pptx", ignoreCase = true))
        assertFalse(allText.contains("download", ignoreCase = true))
    }
}
