package org.forma.app

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.security.MessageDigest
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DraftStoreFailureInstrumentedTest {
    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun textDraftSaveRetainsUnreadableCiphertextAndLegacyRecoverySource() {
        val prefs = testPreferences("text-unreadable")
        try {
            assertTrue(
                prefs.edit()
                    .putString("draft_encrypted_v1", "original-unreadable-ciphertext")
                    .putString("body", "legacy recovery text")
                    .commit()
            )
            var encryptionAttempted = false

            val saved = TextDraftStore.save(
                prefs,
                TextDraft("New title", "new body", "Heading", "Save"),
                encrypt = { _, _ ->
                    encryptionAttempted = true
                    "new-ciphertext"
                },
                decrypt = { _, _ -> throw IllegalStateException("Injected Keystore read failure.") }
            )

            assertFalse(saved)
            assertFalse(encryptionAttempted)
            assertEquals("original-unreadable-ciphertext", prefs.getString("draft_encrypted_v1", null))
            assertEquals("legacy recovery text", prefs.getString("body", null))
        } finally {
            prefs.edit().clear().commit()
        }
    }

    @Test
    fun emptyTextAutosaveDoesNotClearUnreadableEncryptedDraft() {
        val prefs = testPreferences("text-empty-unreadable")
        try {
            assertTrue(
                prefs.edit()
                    .putString("draft_encrypted_v1", "original-unreadable-ciphertext")
                    .commit()
            )

            val saved = TextDraftStore.save(
                prefs,
                TextDraft("Untitled note", "", "New text note", "Save note"),
                encrypt = { _, _ -> error("Encryption must not run for an unsafe clear.") },
                decrypt = { _, _ -> throw IllegalStateException("Injected Keystore read failure.") }
            )

            assertFalse(saved)
            assertEquals(
                "original-unreadable-ciphertext",
                prefs.getString("draft_encrypted_v1", null)
            )
        } finally {
            prefs.edit().clear().commit()
        }
    }

    @Test
    fun csvDraftSaveRetainsUnreadableCiphertext() {
        val prefs = testPreferences("csv-unreadable")
        val uri = "content://forma.test/document/test-id"
        val encryptedKey = "csv_encrypted_" + sha256(uri)
        try {
            assertTrue(prefs.edit().putString(encryptedKey, "original-unreadable-ciphertext").commit())
            var encryptionAttempted = false

            val saved = EditorDraftStore.saveCsv(
                prefs,
                uri,
                "new,csv",
                encrypt = { _, _ ->
                    encryptionAttempted = true
                    "new-ciphertext"
                },
                decrypt = { _, _ -> throw IllegalStateException("Injected Keystore read failure.") }
            )

            assertFalse(saved)
            assertFalse(encryptionAttempted)
            assertEquals("original-unreadable-ciphertext", prefs.getString(encryptedKey, null))
        } finally {
            prefs.edit().clear().commit()
        }
    }

    @Test
    fun presentationDraftSaveRetainsUnreadableCiphertext() {
        val prefs = testPreferences("presentation-unreadable")
        try {
            assertTrue(
                prefs.edit()
                    .putString("presentation_encrypted_v1", "original-unreadable-ciphertext")
                    .commit()
            )
            var encryptionAttempted = false

            val saved = EditorDraftStore.savePresentation(
                prefs,
                "new presentation",
                encrypt = { _, _ ->
                    encryptionAttempted = true
                    "new-ciphertext"
                },
                decrypt = { _, _ -> throw IllegalStateException("Injected Keystore read failure.") }
            )

            assertFalse(saved)
            assertFalse(encryptionAttempted)
            assertEquals(
                "original-unreadable-ciphertext",
                prefs.getString("presentation_encrypted_v1", null)
            )
        } finally {
            prefs.edit().clear().commit()
        }
    }

    @Test
    fun failedTextDraftEncryptionRetainsLegacyRecoverySource() {
        val prefs = testPreferences("text-encryption-failure")
        try {
            assertTrue(prefs.edit().putString("body", "legacy recovery text").commit())

            val saved = TextDraftStore.save(
                prefs,
                TextDraft("Recovered title", "new body", "Heading", "Save"),
                encrypt = { _, _ -> throw IllegalStateException("Injected Keystore encrypt failure.") },
                decrypt = { _, _ -> error("Decrypt must not run when no encrypted value exists.") }
            )

            assertFalse(saved)
            assertEquals("legacy recovery text", prefs.getString("body", null))
            assertFalse(prefs.contains("draft_encrypted_v1"))
        } finally {
            prefs.edit().clear().commit()
        }
    }

    @Test
    fun failedCsvDraftEncryptionRetainsLegacyRecoverySource() {
        val prefs = testPreferences("csv-encryption-failure")
        val uri = "content://forma.test/document/legacy-csv"
        val legacyKey = "csv_" + Base64.getUrlEncoder().withoutPadding()
            .encodeToString(uri.toByteArray(Charsets.UTF_8))
        try {
            assertTrue(prefs.edit().putString(legacyKey, "legacy,csv").commit())

            val saved = EditorDraftStore.saveCsv(
                prefs,
                uri,
                "new,csv",
                encrypt = { _, _ -> throw IllegalStateException("Injected Keystore encrypt failure.") },
                decrypt = { _, _ -> error("Decrypt must not run when no encrypted value exists.") }
            )

            assertFalse(saved)
            assertEquals("legacy,csv", prefs.getString(legacyKey, null))
            assertFalse(prefs.contains("csv_encrypted_" + sha256(uri)))
        } finally {
            prefs.edit().clear().commit()
        }
    }

    @Test
    fun failedPresentationDraftEncryptionRetainsLegacyRecoverySource() {
        val prefs = testPreferences("presentation-encryption-failure")
        try {
            assertTrue(prefs.edit().putString("presentation", "legacy presentation").commit())

            val saved = EditorDraftStore.savePresentation(
                prefs,
                "new presentation",
                encrypt = { _, _ -> throw IllegalStateException("Injected Keystore encrypt failure.") },
                decrypt = { _, _ -> error("Decrypt must not run when no encrypted value exists.") }
            )

            assertFalse(saved)
            assertEquals("legacy presentation", prefs.getString("presentation", null))
            assertFalse(prefs.contains("presentation_encrypted_v1"))
        } finally {
            prefs.edit().clear().commit()
        }
    }

    @Test
    fun failedPreferenceCommitRetainsLegacyTextRecoverySource() {
        val backing = testPreferences("text-commit-failure")
        try {
            assertTrue(backing.edit().putString("body", "legacy recovery text").commit())
            val failing = CommitFailingPreferences(backing)

            val saved = TextDraftStore.save(
                failing,
                TextDraft("Recovered title", "recovered body", "Heading", "Save"),
                encrypt = { _, _ -> "new-ciphertext" },
                decrypt = { _, _ -> "recovered body" }
            )

            assertFalse(saved)
            assertEquals("legacy recovery text", backing.getString("body", null))
            assertFalse(backing.contains("draft_encrypted_v1"))
        } finally {
            backing.edit().clear().commit()
        }
    }

    @Test
    fun failedPreferenceCommitRetainsLegacyPresentationRecoverySource() {
        val backing = testPreferences("presentation-commit-failure")
        try {
            assertTrue(
                backing.edit().putString("presentation", "legacy presentation").commit()
            )
            val failing = CommitFailingPreferences(backing)

            val saved = EditorDraftStore.savePresentation(
                failing,
                "new presentation",
                encrypt = { _, _ -> "new-ciphertext" },
                decrypt = { _, _ -> "new presentation" }
            )

            assertFalse(saved)
            assertEquals("legacy presentation", backing.getString("presentation", null))
            assertFalse(backing.contains("presentation_encrypted_v1"))
        } finally {
            backing.edit().clear().commit()
        }
    }

    @Test
    fun legacyTextCsvAndPresentationDraftsMigrateDirectlyToCurrentEncryptedFormat() {
        val textPrefs = testPreferences("legacy-text-migration")
        val csvPrefs = testPreferences("legacy-csv-migration")
        val presentationPrefs = testPreferences("legacy-presentation-migration")
        val csvUri = "content://forma.test/document/skipped-version-csv"
        val csvLegacyKey = legacyCsvKey(csvUri)
        try {
            assertTrue(
                textPrefs.edit()
                    .putString("title", "Legacy note")
                    .putString("body", "Legacy text body")
                    .putString("heading", "Legacy heading")
                    .putString("save_label", "Save note")
                    .commit()
            )
            assertTrue(csvPrefs.edit().putString(csvLegacyKey, "legacy,csv\n1,2").commit())
            assertTrue(
                presentationPrefs.edit()
                    .putString("presentation", "Legacy slide outline")
                    .commit()
            )

            val textDraft = TextDraftStore.load(
                textPrefs,
                encrypt = { plain, _ -> "cipher:$plain" },
                decrypt = { encrypted, _ -> encrypted.removePrefix("cipher:") }
            )
            val csvDraft = EditorDraftStore.loadCsv(
                csvPrefs,
                csvUri,
                encrypt = { plain, _ -> "cipher:$plain" },
                decrypt = { encrypted, _ -> encrypted.removePrefix("cipher:") }
            )
            val presentationDraft = EditorDraftStore.loadPresentation(
                presentationPrefs,
                encrypt = { plain, _ -> "cipher:$plain" },
                decrypt = { encrypted, _ -> encrypted.removePrefix("cipher:") }
            )

            assertEquals("Legacy text body", textDraft?.body)
            assertEquals("legacy,csv\n1,2", csvDraft)
            assertEquals("Legacy slide outline", presentationDraft)
            assertTrue(textPrefs.contains("draft_encrypted_v1"))
            assertTrue(csvPrefs.contains("csv_encrypted_" + sha256(csvUri)))
            assertTrue(presentationPrefs.contains("presentation_encrypted_v1"))
            assertFalse(textPrefs.contains("body"))
            assertFalse(csvPrefs.contains(csvLegacyKey))
            assertFalse(presentationPrefs.contains("presentation"))
        } finally {
            textPrefs.edit().clear().commit()
            csvPrefs.edit().clear().commit()
            presentationPrefs.edit().clear().commit()
        }
    }

    @Test
    fun legacyDraftSourcesRemainWhenMigrationReadBackVerificationFails() {
        val textPrefs = testPreferences("legacy-text-readback-failure")
        val csvPrefs = testPreferences("legacy-csv-readback-failure")
        val presentationPrefs = testPreferences("legacy-presentation-readback-failure")
        val csvUri = "content://forma.test/document/readback-failure"
        val csvLegacyKey = legacyCsvKey(csvUri)
        try {
            assertTrue(textPrefs.edit().putString("body", "legacy text").commit())
            assertTrue(csvPrefs.edit().putString(csvLegacyKey, "legacy,csv").commit())
            assertTrue(
                presentationPrefs.edit().putString("presentation", "legacy presentation").commit()
            )

            val text = TextDraftStore.load(
                textPrefs,
                encrypt = { _, _ -> "ciphertext" },
                decrypt = { _, _ -> "not-the-original-value" }
            )
            val csv = EditorDraftStore.loadCsv(
                csvPrefs,
                csvUri,
                encrypt = { _, _ -> "ciphertext" },
                decrypt = { _, _ -> "not-the-original-value" }
            )
            val presentation = EditorDraftStore.loadPresentation(
                presentationPrefs,
                encrypt = { _, _ -> "ciphertext" },
                decrypt = { _, _ -> "not-the-original-value" }
            )

            assertEquals("legacy text", text?.body)
            assertEquals("legacy,csv", csv)
            assertEquals("legacy presentation", presentation)
            assertTrue(textPrefs.contains("body"))
            assertTrue(csvPrefs.contains(csvLegacyKey))
            assertTrue(presentationPrefs.contains("presentation"))
        } finally {
            textPrefs.edit().clear().commit()
            csvPrefs.edit().clear().commit()
            presentationPrefs.edit().clear().commit()
        }
    }

    @Test
    fun unreadableEncryptedTextDraftDoesNotFallBackToLegacyPlaintext() {
        val prefs = testPreferences("encrypted-text-no-fallback")
        try {
            assertTrue(
                prefs.edit()
                    .putString("draft_encrypted_v1", "unreadable-ciphertext")
                    .putString("body", "legacy fallback must not be used")
                    .commit()
            )

            val loaded = TextDraftStore.load(
                prefs,
                encrypt = { _, _ -> error("Encryption must not run.") },
                decrypt = { _, _ -> throw IllegalStateException("Injected Keystore read failure.") }
            )

            assertEquals(null, loaded)
            assertEquals("unreadable-ciphertext", prefs.getString("draft_encrypted_v1", null))
            assertEquals("legacy fallback must not be used", prefs.getString("body", null))
        } finally {
            prefs.edit().clear().commit()
        }
    }

    private fun testPreferences(suffix: String): SharedPreferences {
        val prefs = context.getSharedPreferences(
            "forma_draft_failure_test_$suffix",
            Context.MODE_PRIVATE
        )
        check(prefs.edit().clear().commit()) {
            "Could not reset isolated draft-test preferences."
        }
        return prefs
    }

    private fun legacyCsvKey(uri: String): String =
        "csv_" + Base64.getUrlEncoder().withoutPadding()
            .encodeToString(uri.toByteArray(Charsets.UTF_8))

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private class CommitFailingPreferences(
        private val delegate: SharedPreferences
    ) : SharedPreferences by delegate {
        override fun edit(): SharedPreferences.Editor =
            CommitFailingEditor(delegate.edit())

        private class CommitFailingEditor(
            private val delegate: SharedPreferences.Editor
        ) : SharedPreferences.Editor {
            override fun putString(
                key: String,
                value: String?
            ): SharedPreferences.Editor {
                delegate.putString(key, value)
                return this
            }

            override fun putStringSet(
                key: String,
                values: MutableSet<String>?
            ): SharedPreferences.Editor {
                delegate.putStringSet(key, values)
                return this
            }

            override fun putInt(
                key: String,
                value: Int
            ): SharedPreferences.Editor {
                delegate.putInt(key, value)
                return this
            }

            override fun putLong(
                key: String,
                value: Long
            ): SharedPreferences.Editor {
                delegate.putLong(key, value)
                return this
            }

            override fun putFloat(
                key: String,
                value: Float
            ): SharedPreferences.Editor {
                delegate.putFloat(key, value)
                return this
            }

            override fun putBoolean(
                key: String,
                value: Boolean
            ): SharedPreferences.Editor {
                delegate.putBoolean(key, value)
                return this
            }

            override fun remove(key: String): SharedPreferences.Editor {
                delegate.remove(key)
                return this
            }

            override fun clear(): SharedPreferences.Editor {
                delegate.clear()
                return this
            }

            override fun commit(): Boolean = false

            override fun apply() = Unit
        }
    }
}
