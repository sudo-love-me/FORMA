package org.forma.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormaPrimaryDestinationTest {
    @Test
    fun researchOnlineTakesForegroundWhenBothDestinationsAreOpen() {
        assertEquals(
            FormaPrimaryDestination.RESEARCH_ONLINE,
            resolveFormaPrimaryDestination(
                isResearchOnlineOpen = true,
                isFormaAiOpen = true
            )
        )
    }

    @Test
    fun researchOnlineIsSelectedWhenItIsTheOnlyOpenDestination() {
        assertEquals(
            FormaPrimaryDestination.RESEARCH_ONLINE,
            resolveFormaPrimaryDestination(
                isResearchOnlineOpen = true,
                isFormaAiOpen = false
            )
        )
    }

    @Test
    fun aiHomeIsRestoredWhenResearchOnlineCloses() {
        assertEquals(
            FormaPrimaryDestination.AI_HOME,
            resolveFormaPrimaryDestination(
                isResearchOnlineOpen = false,
                isFormaAiOpen = true
            )
        )
    }

    @Test
    fun noPrimaryDestinationIsReturnedWhenBothAreClosed() {
        assertNull(
            resolveFormaPrimaryDestination(
                isResearchOnlineOpen = false,
                isFormaAiOpen = false
            )
        )
    }
}
