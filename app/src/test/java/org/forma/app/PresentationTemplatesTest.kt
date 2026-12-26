package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationTemplatesTest {
    @Test
    fun templatesHaveUniqueIdsAndNonBlankDescriptions() {
        val templates = PresentationTemplates.all

        assertEquals(3, templates.size)
        assertEquals(templates.size, templates.map { it.id }.toSet().size)
        assertTrue(templates.all {
            it.id.isNotBlank() && it.title.isNotBlank() && it.description.isNotBlank()
        })
    }

    @Test
    fun everyTemplateContainsACompleteBoundedOutline() {
        PresentationTemplates.all.forEach { template ->
            assertTrue("${template.id} must have 2-10 slides", template.slides.size in 2..10)
            assertTrue("${template.id} must have titled, non-empty slides", template.slides.all {
                it.title.isNotBlank() && it.body.isNotBlank()
            })
        }
    }

    @Test
    fun templateIdsAreStableAndDistinct() {
        assertEquals(
            setOf("project-proposal", "business-update", "lesson-outline"),
            PresentationTemplates.all.map { it.id }.toSet()
        )
    }

    @Test
    fun examplesDoNotClaimPowerPointOrContainPersonalRecords() {
        val allText = PresentationTemplates.all.joinToString(" ") { template ->
            template.title + " " + template.description + " " +
                template.slides.joinToString(" ") { it.title + " " + it.body }
        }

        assertFalse(allText.contains(".pptx", ignoreCase = true))
        assertFalse(allText.contains("account number", ignoreCase = true))
        assertFalse(allText.contains("password", ignoreCase = true))
    }
}
