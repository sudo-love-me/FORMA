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
}
