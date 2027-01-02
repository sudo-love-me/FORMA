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
    @Test
    fun incomingResearchShareWhileAiHomeIsOpenShowsResearchThenBackRestoresAiHome() {
        var isResearchOnlineOpen = false
        val isFormaAiOpen = true

        // Accepted ACTION_SEND share brings Research Online to the foreground.
        isResearchOnlineOpen = true
        assertEquals(
            FormaPrimaryDestination.RESEARCH_ONLINE,
            resolveFormaPrimaryDestination(isResearchOnlineOpen, isFormaAiOpen)
        )

        // Back closes Research Online and restores the previously open AI Home.
        isResearchOnlineOpen = false
        assertEquals(
            FormaPrimaryDestination.AI_HOME,
            resolveFormaPrimaryDestination(isResearchOnlineOpen, isFormaAiOpen)
        )
    }
}
