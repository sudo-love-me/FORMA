package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormaDocumentTemplatesTest {
    @Test
    fun everyDiscoverTemplateHasAnActionableDestination() {
        val expectedTitles = listOf(
            "Resume",
            "Business Proposal",
            "Meeting Notes",
            "Invoice",
            "Project Plan",
            "Presentation"
        )

        expectedTitles.forEach { title ->
            val template = FormaDocumentTemplates.find(title)
            assertNotNull("Missing template: $title", template)
            if (title == "Presentation") {
                assertTrue(template!!.opensPresentation)
            } else {
                assertFalse(template!!.opensPresentation)
                assertTrue("$title should contain starter content", template.body.isNotBlank())
                assertEquals(title, template.title)
                assertTrue(template.heading.isNotBlank())
            }
        }
    }

    @Test
    fun unknownTemplateIsRejected() {
        assertNull(FormaDocumentTemplates.find("Unknown"))
    }

    @Test
    fun templatesContainPlaceholdersInsteadOfPersonalData() {
        listOf("Resume", "Business Proposal", "Meeting Notes", "Invoice", "Project Plan")
            .forEach { title ->
                val body = FormaDocumentTemplates.find(title)!!.body
                assertTrue("$title should use editable placeholders", body.contains("["))
            }
    }
}
