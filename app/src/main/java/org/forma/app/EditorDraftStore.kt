package org.forma.app

import android.content.Context
import java.security.MessageDigest
import java.util.Base64

/**
 * Crash recovery for CSV and slide editors.
 * All persisted document content and document URIs are authenticated-encrypted with the
 * hardware-backed Android Keystore key. Legacy plaintext drafts are migrated or discarded.
 */
object EditorDraftStore {
    data class WorkbookDraft(val workbookId: String, val bytes: ByteArray)
    enum class WorkbookDraftSaveResult { SAVED, EXISTING_RECOVERY, FAILED }

    private const val PREFERENCES = "forma_editor_drafts"
    private const val PRESENTATION_KEY = "presentation_encrypted_v1"
    private const val LEGACY_PRESENTATION_KEY = "presentation"
    private const val LAST_CSV_URI_KEY = "last_csv_uri_encrypted_v1"
    private const val LEGACY_LAST_CSV_URI_KEY = "last_csv_uri"
    private const val MAX_DRAFT_BYTES = 10 * 1024 * 1024
    private const val MAX_WORKBOOK_DRAFT_BYTES = 5 * 1024 * 1024
    private const val MAX_URI_LENGTH = 8192

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun loadCsv(context: Context, documentUri: String): String? {
        if (!isValidUri(documentUri)) return null
        val prefs = preferences(context)
        val encryptedKey = csvEncryptedKey(documentUri)
        val encrypted = prefs.getString(encryptedKey, null)
        if (encrypted != null) {
            return try {
                val content = RecentDocumentCrypto.decrypt(encrypted, csvPurpose(documentUri))
                validateContent(content)
                prefs.edit().remove(legacyCsvKey(documentUri)).commit()
                content
            } catch (_: Exception) {
                // Keep authenticated ciphertext for recovery if the Keystore is temporarily
                // unavailable. Never fall back to a legacy plaintext draft.
                prefs.edit().remove(legacyCsvKey(documentUri)).commit()
                null
            }
        }

        val legacyKey = legacyCsvKey(documentUri)
        val legacyContent = prefs.getString(legacyKey, null) ?: return null
        return try {
            validateContent(legacyContent)
            val ciphertext = RecentDocumentCrypto.encrypt(legacyContent, csvPurpose(documentUri))
            val committed = prefs.edit()
                .putString(encryptedKey, ciphertext)
                .remove(legacyKey)
                .commit()
            if (committed) legacyContent else {
                prefs.edit().remove(legacyKey).commit()
                null
            }
        } catch (_: Exception) {
            prefs.edit().remove(legacyKey).commit()
            null
        }
    }

    fun saveCsv(context: Context, documentUri: String, content: String) {
        val prefs = preferences(context)
        val legacyKey = if (isValidUri(documentUri)) legacyCsvKey(documentUri) else null
        try {
            require(isValidUri(documentUri)) { "CSV recovery reference is invalid." }
            validateContent(content)
            val ciphertext = RecentDocumentCrypto.encrypt(content, csvPurpose(documentUri))
            val encryptedUri = RecentDocumentCrypto.encrypt(documentUri, LAST_CSV_URI_PURPOSE)
            val committed = prefs.edit()
                .putString(csvEncryptedKey(documentUri), ciphertext)
                .putString(LAST_CSV_URI_KEY, encryptedUri)
                .remove(LEGACY_LAST_CSV_URI_KEY)
                .remove(legacyKey!!)
                .commit()
            if (!committed) {
                // Preserve any previous encrypted CSV draft and last-document reference.
                // Remove only legacy plaintext remnants after a failed secure write.
                prefs.edit()
                    .remove(legacyKey)
                    .remove(LEGACY_LAST_CSV_URI_KEY)
                    .commit()
            }
        } catch (_: Exception) {
            prefs.edit().remove(LEGACY_LAST_CSV_URI_KEY).commit()
            legacyKey?.let { prefs.edit().remove(it).commit() }
        }
    }

    fun loadLatestCsvUri(context: Context): String? {
        val prefs = preferences(context)
        val encrypted = prefs.getString(LAST_CSV_URI_KEY, null)
        if (encrypted != null) {
            migrateLegacyCsvEntries(prefs)
            return try {
                prefs.edit().remove(LEGACY_LAST_CSV_URI_KEY).commit()
                RecentDocumentCrypto.decrypt(encrypted, LAST_CSV_URI_PURPOSE)
                    .takeIf(::isValidUri)
            } catch (_: Exception) {
                // A transient Keystore failure must not erase the encrypted recovery pointer.
                prefs.edit().remove(LEGACY_LAST_CSV_URI_KEY).commit()
                null
            }
        }

        val legacy = prefs.getString(LEGACY_LAST_CSV_URI_KEY, null) ?: return null
        return try {
            require(isValidUri(legacy))
            migrateLegacyCsvEntries(prefs)
            val ciphertext = RecentDocumentCrypto.encrypt(legacy, LAST_CSV_URI_PURPOSE)
            if (prefs.edit()
                    .putString(LAST_CSV_URI_KEY, ciphertext)
                    .remove(LEGACY_LAST_CSV_URI_KEY)
                    .commit()
            ) legacy else {
                prefs.edit().remove(LEGACY_LAST_CSV_URI_KEY).commit()
                null
            }
        } catch (_: Exception) {
            prefs.edit().remove(LEGACY_LAST_CSV_URI_KEY).commit()
            null
        }
    }

    fun clearCsv(context: Context, documentUri: String) {
        if (!isValidUri(documentUri)) return
        val prefs = preferences(context)
        val editor = prefs.edit()
            .remove(csvEncryptedKey(documentUri))
            .remove(legacyCsvKey(documentUri))
            .remove(LEGACY_LAST_CSV_URI_KEY)
        val lastUri = prefs.getString(LAST_CSV_URI_KEY, null)
        if (lastUri != null) {
            val shouldClear = try {
                RecentDocumentCrypto.decrypt(lastUri, LAST_CSV_URI_PURPOSE) == documentUri
            } catch (_: Exception) {
                // Do not discard the encrypted recovery pointer when the Keystore is
                // temporarily unavailable; the URI may still be recoverable on retry.
                false
            }
            if (shouldClear) editor.remove(LAST_CSV_URI_KEY)
        }
        editor.commit()
    }

    fun loadPresentation(context: Context): String? {
        val prefs = preferences(context)
        val encrypted = prefs.getString(PRESENTATION_KEY, null)
        if (encrypted != null) {
            return try {
                val content = RecentDocumentCrypto.decrypt(encrypted, PRESENTATION_PURPOSE)
                validateContent(content)
                prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
                content
            } catch (_: Exception) {
                // Preserve encrypted presentation data if decryption temporarily fails.
                prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
                null
            }
        }

        val legacy = prefs.getString(LEGACY_PRESENTATION_KEY, null) ?: return null
        return try {
            validateContent(legacy)
            val ciphertext = RecentDocumentCrypto.encrypt(legacy, PRESENTATION_PURPOSE)
            if (prefs.edit()
                    .putString(PRESENTATION_KEY, ciphertext)
                    .remove(LEGACY_PRESENTATION_KEY)
                    .commit()
            ) legacy else {
                prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
                null
            }
        } catch (_: Exception) {
            prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
            null
        }
    }

    fun savePresentation(context: Context, content: String) {
        val prefs = preferences(context)
        try {
            validateContent(content)
            val ciphertext = RecentDocumentCrypto.encrypt(content, PRESENTATION_PURPOSE)
            if (!prefs.edit()
                    .putString(PRESENTATION_KEY, ciphertext)
                    .remove(LEGACY_PRESENTATION_KEY)
                    .commit()
            ) {
                prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
            }
        } catch (_: Exception) {
            prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
        }
    }

    fun clearPresentation(context: Context) {
        preferences(context).edit()
            .remove(PRESENTATION_KEY)
            .remove(LEGACY_PRESENTATION_KEY)
            .commit()
    }

    fun saveWorkbookDraft(context: Context, workbookId: String, bytes: ByteArray): WorkbookDraftSaveResult {
        if (!isValidWorkbookId(workbookId) || bytes.isEmpty() || bytes.size > MAX_WORKBOOK_DRAFT_BYTES) {
            return WorkbookDraftSaveResult.FAILED
        }
        return try {
            val prefs = preferences(context)
            val existingEncryptedId = prefs.getString(LAST_WORKBOOK_KEY, null)
            if (existingEncryptedId != null) {
                val existingId = RecentDocumentCrypto.decrypt(existingEncryptedId, LAST_WORKBOOK_PURPOSE)
                if (!isValidWorkbookId(existingId)) return WorkbookDraftSaveResult.FAILED
                if (existingId != workbookId) return WorkbookDraftSaveResult.EXISTING_RECOVERY
            }

            val encoded = Base64.getEncoder().encodeToString(bytes)
            val encryptedDraft = RecentDocumentCrypto.encrypt(encoded, workbookPurpose(workbookId))
            val encryptedId = RecentDocumentCrypto.encrypt(workbookId, LAST_WORKBOOK_PURPOSE)
            if (prefs.edit()
                    .putString(workbookEncryptedKey(workbookId), encryptedDraft)
                    .putString(LAST_WORKBOOK_KEY, encryptedId)
                    .commit()
            ) WorkbookDraftSaveResult.SAVED else WorkbookDraftSaveResult.FAILED
        } catch (_: Exception) {
            WorkbookDraftSaveResult.FAILED
        }
    }

    fun loadLatestWorkbookDraft(context: Context): WorkbookDraft? {
        val prefs = preferences(context)
        val encryptedId = prefs.getString(LAST_WORKBOOK_KEY, null) ?: return null
        return try {
            val workbookId = RecentDocumentCrypto.decrypt(encryptedId, LAST_WORKBOOK_PURPOSE)
            if (!isValidWorkbookId(workbookId)) return null
            val encryptedDraft = prefs.getString(workbookEncryptedKey(workbookId), null) ?: return null
            val maxEncodedLength = ((MAX_WORKBOOK_DRAFT_BYTES + 2) / 3) * 4
            val maxCiphertextLength = ((maxEncodedLength + 29 + 2) / 3) * 4
            if (encryptedDraft.length > maxCiphertextLength) return null
            val encoded = RecentDocumentCrypto.decrypt(encryptedDraft, workbookPurpose(workbookId))
            if (encoded.isEmpty() || encoded.length > maxEncodedLength) return null
            val bytes = Base64.getDecoder().decode(encoded)
            bytes.takeIf { it.isNotEmpty() && it.size <= MAX_WORKBOOK_DRAFT_BYTES }
                ?.let { WorkbookDraft(workbookId, it) }
        } catch (_: Exception) {
            // Preserve encrypted data when the Keystore is temporarily unavailable.
            null
        }
    }

    fun clearWorkbookDraft(context: Context, workbookId: String): Boolean {
        if (!isValidWorkbookId(workbookId)) return false
        val prefs = preferences(context)
        val editor = prefs.edit().remove(workbookEncryptedKey(workbookId))
        val encryptedId = prefs.getString(LAST_WORKBOOK_KEY, null)
        if (encryptedId != null) {
            val isLatest = try {
                RecentDocumentCrypto.decrypt(encryptedId, LAST_WORKBOOK_PURPOSE) == workbookId
            } catch (_: Exception) {
                false
            }
            if (isLatest) editor.remove(LAST_WORKBOOK_KEY)
        }
        return editor.commit()
    }

    private fun migrateLegacyCsvEntries(prefs: android.content.SharedPreferences) {
        val legacyKeys = prefs.all.keys.filter {
            it.startsWith("csv_") && !it.startsWith("csv_encrypted_")
        }
        legacyKeys.forEach { legacyKey ->
            val encodedUri = legacyKey.removePrefix("csv_")
            try {
                val uri = String(Base64.getUrlDecoder().decode(encodedUri), Charsets.UTF_8)
                require(isValidUri(uri))
                val content = prefs.getString(legacyKey, null) ?: throw IllegalStateException()
                validateContent(content)
                val encrypted = RecentDocumentCrypto.encrypt(content, csvPurpose(uri))
                if (!prefs.edit().putString(csvEncryptedKey(uri), encrypted).remove(legacyKey).commit()) {
                    prefs.edit().remove(legacyKey).commit()
                }
            } catch (_: Exception) {
                prefs.edit().remove(legacyKey).commit()
            }
        }
    }

    private fun legacyCsvKey(uri: String): String =
        "csv_" + Base64.getUrlEncoder().withoutPadding()
            .encodeToString(uri.toByteArray(Charsets.UTF_8))

    private fun csvEncryptedKey(uri: String): String = "csv_encrypted_" + uriHash(uri)
    private fun csvPurpose(uri: String): String = "csv_draft_${uriHash(uri)}"
    private fun workbookEncryptedKey(id: String): String = "workbook_encrypted_" + uriHash(id)
    private fun workbookPurpose(id: String): String = "workbook_draft_${uriHash(id)}"
    private fun isValidWorkbookId(id: String): Boolean =
        id.isNotBlank() && id.length <= 128 && id.all { it.isLetterOrDigit() || it in "-_" }

    private fun uriHash(uri: String): String =
        MessageDigest.getInstance("SHA-256").digest(uri.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun isValidUri(uri: String): Boolean =
        uri.isNotBlank() && uri.length <= MAX_URI_LENGTH &&
            uri.startsWith("content://", ignoreCase = true)

    private fun validateContent(content: String) {
        require(content.toByteArray(Charsets.UTF_8).size <= MAX_DRAFT_BYTES) {
            "Editor recovery data exceeds the 10 MB limit."
        }
    }

    private const val LAST_CSV_URI_PURPOSE = "last_csv_document_uri"
    private const val LAST_WORKBOOK_KEY = "last_workbook_draft_encrypted_v1"
    private const val LAST_WORKBOOK_PURPOSE = "last_workbook_draft_id"
    private const val PRESENTATION_PURPOSE = "presentation_draft"
}

/** Stable, delimiter-safe representation for recovering slide titles and bodies. */
internal object PresentationDraftCodec {
    fun encode(slides: List<Pair<String, String>>): String =
        slides.joinToString("\n") { (title, body) ->
            encodePart(title) + "." + encodePart(body)
        }

    fun decode(value: String): List<Pair<String, String>> {
        if (value.isBlank()) return emptyList()
        return value.lineSequence().map { line ->
            val separator = line.indexOf('.')
            require(separator >= 0) { "Invalid presentation recovery data." }
            decodePart(line.substring(0, separator)) to decodePart(line.substring(separator + 1))
        }.toList().takeIf { it.isNotEmpty() }
            ?: emptyList()
    }

    private fun encodePart(value: String): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray(Charsets.UTF_8))

    private fun decodePart(value: String): String =
        String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)
}
