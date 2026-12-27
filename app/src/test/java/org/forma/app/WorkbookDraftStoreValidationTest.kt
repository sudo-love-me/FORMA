package org.forma.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkbookDraftStoreValidationTest {
    @Test
    fun acceptsOnlyBoundedAsciiWorkbookIdentifiers() {
        assertTrue(WorkbookDraftStore.isValidWorkbookId("workbook-1234-abcd"))
        assertTrue(WorkbookDraftStore.isValidWorkbookId("A_1"))
        assertTrue(WorkbookDraftStore.isValidWorkbookId("x".repeat(128)))
    }

    @Test
    fun rejectsPathLikeUnicodeAndOversizedWorkbookIdentifiers() {
        listOf(
            "",
            " ",
            "../workbook",
            "workbook/name",
            "workbook\\name",
            "workbook name",
            "workbook-😀",
            "x".repeat(129)
        ).forEach { assertFalse(WorkbookDraftStore.isValidWorkbookId(it)) }
    }
}
