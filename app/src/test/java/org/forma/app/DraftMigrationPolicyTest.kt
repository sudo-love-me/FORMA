package org.forma.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DraftMigrationPolicyTest {
    @Test fun retainsLegacySourceWhenEncryptedWriteFails() {
        assertFalse(DraftMigrationPolicy.shouldRemoveLegacySource(false, false))
    }
    @Test fun retainsLegacySourceWhenReadBackVerificationFails() {
        assertFalse(DraftMigrationPolicy.shouldRemoveLegacySource(true, false))
    }
    @Test fun removesLegacySourceOnlyAfterCommittedAndVerifiedReplacement() {
        assertTrue(DraftMigrationPolicy.shouldRemoveLegacySource(true, true))
    }

    @Test fun allowsReplacementWhenNoEncryptedValueExists() {
        assertTrue(
            DraftMigrationPolicy.canReplaceEncryptedValue(false, null) {
                error("Validator must not run when no value exists.")
            }
        )
    }

    @Test fun allowsReplacementOnlyAfterExistingCiphertextValidates() {
        assertTrue(
            DraftMigrationPolicy.canReplaceEncryptedValue(true, "valid") { it == "valid" }
        )
    }

    @Test fun refusesReplacementWhenExistingCiphertextIsInvalid() {
        assertFalse(
            DraftMigrationPolicy.canReplaceEncryptedValue(true, "corrupt") { false }
        )
    }

    @Test fun refusesReplacementWhenExistingCiphertextCannotBeRead() {
        assertFalse(
            DraftMigrationPolicy.canReplaceEncryptedValue(true, "unreadable") {
                throw IllegalStateException("Injected secure-storage failure.")
            }
        )
    }

    @Test fun refusesReplacementWhenPresentValueIsMissingOrBlank() {
        assertFalse(
            DraftMigrationPolicy.canReplaceEncryptedValue(true, null) { true }
        )
        assertFalse(
            DraftMigrationPolicy.canReplaceEncryptedValue(true, "  ") { true }
        )
    }
}
