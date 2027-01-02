package org.forma.app

import android.content.Context
import org.json.JSONObject

data class TextDraft(
    val title: String,
    val body: String,
    val heading: String,
    val saveLabel: String,
    val uri: String? = null
) {
    fun hasUserContent(): Boolean =
        body.isNotEmpty() || (title.isNotBlank() && title != "Untitled note")
}

/**
 * Crash recovery for text drafts. Draft content and document URI are authenticated-encrypted
 * with Android Keystore-protected AES-GCM. Legacy plaintext preferences are removed only
 * after a replacement ciphertext is committed, read back, decrypted and validated.
 */
object TextDraftStore {
    private const val PREFERENCES = "forma_text_draft"
    private const val ENCRYPTED_DRAFT = "draft_encrypted_v1"
    private const val LEGACY_TITLE = "title"
    private const val LEGACY_BODY = "body"
    private const val LEGACY_HEADING = "heading"
    private const val LEGACY_SAVE_LABEL = "save_label"
    private const val LEGACY_URI = "document_uri"
    private const val PURPOSE = "text_draft"
    private const val MAX_BODY_BYTES = 10 * 1024 * 1024
    private const val MAX_URI_LENGTH = 8192

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun load(context: Context): TextDraft? =
        load(
            preferences(context),
            { plainText, purpose -> RecentDocumentCrypto.encrypt(plainText, purpose) },
            { encrypted, purpose -> RecentDocumentCrypto.decrypt(encrypted, purpose) }
        )

    /** Injectable storage/crypto boundary for deterministic migration-failure verification. */
    internal fun load(
        prefs: android.content.SharedPreferences,
        encrypt: (String, String) -> String,
        decrypt: (String, String) -> String
    ): TextDraft? {
        val encrypted = prefs.getString(ENCRYPTED_DRAFT, null)
        if (encrypted != null) {
            return try {
                val draft = decode(decrypt(encrypted, PURPOSE))
                prefs.edit()
                    .remove(LEGACY_TITLE)
                    .remove(LEGACY_BODY)
                    .remove(LEGACY_HEADING)
                    .remove(LEGACY_SAVE_LABEL)
                    .remove(LEGACY_URI)
                    .commit()
                draft.takeIf { it.hasUserContent() }
            } catch (_: Exception) {
                // Never fall back to plaintext after an authentication or key failure.
                // Keep legacy recovery data untouched until encrypted data is readable.
                null
            }
        }

        if (!prefs.contains(LEGACY_BODY)) return null
        val legacyDraft = TextDraft(
            title = prefs.getString(LEGACY_TITLE, "Untitled note") ?: "Untitled note",
            body = prefs.getString(LEGACY_BODY, "") ?: "",
            heading = prefs.getString(LEGACY_HEADING, "New text note") ?: "New text note",
            saveLabel = prefs.getString(LEGACY_SAVE_LABEL, "Save note") ?: "Save note",
            uri = prefs.getString(LEGACY_URI, null)
        )
        try {
            validate(legacyDraft)
        } catch (_: Exception) {
            // Preserve malformed legacy data for explicit recovery/diagnosis; do not expose it.
            return null
        }
        if (!legacyDraft.hasUserContent()) {
            removeLegacyPlaintext(prefs)
            return null
        }
        val ciphertext = try {
            encrypt(encode(legacyDraft), PURPOSE)
        } catch (_: Exception) {
            // Keep the only recoverable source if secure encryption is temporarily unavailable.
            return legacyDraft
        }
        val committed = prefs.edit().putString(ENCRYPTED_DRAFT, ciphertext).commit()
        val readBackVerified = committed && runCatching {
            val stored = prefs.getString(ENCRYPTED_DRAFT, null)
                ?: throw IllegalStateException("Encrypted draft was not committed.")
            decode(decrypt(stored, PURPOSE)) == legacyDraft
        }.getOrDefault(false)
        if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
            removeLegacyPlaintext(prefs)
        }
        return legacyDraft
    }

    fun save(context: Context, draft: TextDraft) {
        save(
            preferences(context),
            draft,
            { plainText, purpose -> RecentDocumentCrypto.encrypt(plainText, purpose) },
            { encrypted, purpose -> RecentDocumentCrypto.decrypt(encrypted, purpose) }
        )
    }

    /** Injectable storage/crypto boundary for deterministic failure-path verification. */
    internal fun save(
        prefs: android.content.SharedPreferences,
        draft: TextDraft,
        encrypt: (String, String) -> String,
        decrypt: (String, String) -> String
    ): Boolean {
        return try {
            val encryptedPresent = prefs.contains(ENCRYPTED_DRAFT)
            val existingEncrypted = prefs.getString(ENCRYPTED_DRAFT, null)
            val canReplace = DraftMigrationPolicy.canReplaceEncryptedValue(
                encryptedPresent,
                existingEncrypted
            ) { value ->
                decode(decrypt(value, PURPOSE))
                true
            }
            if (!canReplace) return false

            if (!draft.hasUserContent()) {
                return prefs.edit().clear().commit()
            }

            validate(draft)
            val ciphertext = encrypt(encode(draft), PURPOSE)
            val committed = prefs.edit().putString(ENCRYPTED_DRAFT, ciphertext).commit()
            val readBackVerified = committed && runCatching {
                val stored = prefs.getString(ENCRYPTED_DRAFT, null)
                    ?: throw IllegalStateException("Encrypted draft was not committed.")
                decode(decrypt(stored, PURPOSE)) == draft
            }.getOrDefault(false)
            if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
                removeLegacyPlaintext(prefs)
            }
            committed && readBackVerified
        } catch (_: Exception) {
            // Do not retire legacy recovery keys unless the replacement is committed and verified.
            false
        }
    }

    fun clear(context: Context) {
        preferences(context).edit().clear().commit()
    }

    private fun removeLegacyPlaintext(prefs: android.content.SharedPreferences) {
        prefs.edit()
            .remove(LEGACY_TITLE)
            .remove(LEGACY_BODY)
            .remove(LEGACY_HEADING)
            .remove(LEGACY_SAVE_LABEL)
            .remove(LEGACY_URI)
            .commit()
    }

    private fun encode(draft: TextDraft): String =
        JSONObject()
            .put("title", draft.title)
            .put("body", draft.body)
            .put("heading", draft.heading)
            .put("saveLabel", draft.saveLabel)
            .put("uri", draft.uri)
            .toString()

    private fun decode(value: String): TextDraft {
        val json = JSONObject(value)
        return TextDraft(
            title = json.optString("title", "Untitled note"),
            body = json.optString("body", ""),
            heading = json.optString("heading", "New text note"),
            saveLabel = json.optString("saveLabel", "Save note"),
            uri = json.optString("uri").takeIf(String::isNotBlank)
        ).also(::validate)
    }

    private fun validate(draft: TextDraft) {
        require(draft.title.length <= 255)
        require(draft.heading.length <= 80)
        require(draft.saveLabel.length <= 80)
        require(draft.body.toByteArray(Charsets.UTF_8).size <= MAX_BODY_BYTES) {
            "Text draft exceeds the 10 MB recovery limit."
        }
        require(draft.uri == null || (
            draft.uri.length <= MAX_URI_LENGTH &&
                draft.uri.startsWith("content://", ignoreCase = true)
        )) { "Text draft contains an invalid document reference." }
    }
}
