package org.forma.app

import android.content.Context
import java.security.MessageDigest
import java.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Crash recovery for CSV and slide editors.
 * All persisted document content and document URIs are authenticated-encrypted with the
 * hardware-backed Android Keystore key. Legacy plaintext drafts are migrated or discarded.
 */
object EditorDraftStore {
    private const val PREFERENCES = "forma_editor_drafts"
    private const val PRESENTATION_KEY = "presentation_encrypted_v1"
    private const val LEGACY_PRESENTATION_KEY = "presentation"
    private const val LAST_CSV_URI_KEY = "last_csv_uri_encrypted_v1"
    private const val LEGACY_LAST_CSV_URI_KEY = "last_csv_uri"
    private const val MAX_DRAFT_BYTES = 10 * 1024 * 1024
    private const val MAX_URI_LENGTH = 8192

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    /** Blocking storage operation. UI code should use [loadCsvAsync]. */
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

    /** Blocking storage operation. UI code should use [saveCsvAsync]. */
    /** Blocking storage operation. UI code should use [saveCsvAsync]. */
    fun saveCsv(context: Context, documentUri: String, content: String): Boolean {
        val legacyKey = if (isValidUri(documentUri)) legacyCsvKey(documentUri) else null
        return try {
            val prefs = preferences(context)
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
            committed
        } catch (_: Exception) {
            try {
                preferences(context).edit().remove(LEGACY_LAST_CSV_URI_KEY).commit()
                legacyKey?.let { preferences(context).edit().remove(it).commit() }
            } catch (_: Exception) {
                // Keep the failure result; never replace the original error with cleanup failure.
            }
            false
        }
    }
    /** Blocking storage operation. UI code should use [loadLatestCsvUriAsync]. */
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

    /** Blocking storage operation. UI code should use [clearCsvAsync]. */
    /** Blocking storage operation. UI code should use [clearCsvAsync]. */
    fun clearCsv(context: Context, documentUri: String): Boolean {
        if (!isValidUri(documentUri)) return false
        return try {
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
        } catch (_: Exception) {
            false
        }
    }
    /** Blocking storage operation. UI code should use [loadPresentationAsync]. */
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

    /** Blocking storage operation. UI code should use [savePresentationAsync]. */
    /** Blocking storage operation. UI code should use [savePresentationAsync]. */
    fun savePresentation(context: Context, content: String): Boolean {
        return try {
            val prefs = preferences(context)
            validateContent(content)
            val ciphertext = RecentDocumentCrypto.encrypt(content, PRESENTATION_PURPOSE)
            val committed = prefs.edit()
                .putString(PRESENTATION_KEY, ciphertext)
                .remove(LEGACY_PRESENTATION_KEY)
                .commit()
            if (!committed) prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
            committed
        } catch (_: Exception) {
            try {
                preferences(context).edit().remove(LEGACY_PRESENTATION_KEY).commit()
            } catch (_: Exception) {
                // Keep the failure result; never replace the original error with cleanup failure.
            }
            false
        }
    }
    /** Blocking storage operation. UI code should use [clearPresentationAsync]. */
    fun clearPresentation(context: Context): Boolean {
        return try {
            preferences(context).edit()
                .remove(PRESENTATION_KEY)
                .remove(LEGACY_PRESENTATION_KEY)
                .commit()
        } catch (_: Exception) {
            false
        }
    }

    fun hasCsvDraft(context: Context, documentUri: String): Boolean {
        if (!isValidUri(documentUri)) return false
        val prefs = preferences(context)
        return prefs.contains(csvEncryptedKey(documentUri)) || prefs.contains(legacyCsvKey(documentUri))
    }

    suspend fun loadCsvAsync(context: Context, documentUri: String): String? =
        withContext(Dispatchers.IO) { loadCsv(context, documentUri) }

    suspend fun saveCsvAsync(context: Context, documentUri: String, content: String): Boolean =
        withContext(Dispatchers.IO) { saveCsv(context, documentUri, content) }

    suspend fun loadLatestCsvUriAsync(context: Context): String? =
        withContext(Dispatchers.IO) { loadLatestCsvUri(context) }

    suspend fun clearCsvAsync(context: Context, documentUri: String): Boolean =
        withContext(Dispatchers.IO) { clearCsv(context, documentUri) }

    suspend fun loadPresentationAsync(context: Context): String? =
        withContext(Dispatchers.IO) { loadPresentation(context) }

    suspend fun savePresentationAsync(context: Context, content: String): Boolean =
        withContext(Dispatchers.IO) { savePresentation(context, content) }

    suspend fun clearPresentationAsync(context: Context): Boolean =
        withContext(Dispatchers.IO) { clearPresentation(context) }

    suspend fun hasCsvDraftAsync(context: Context, documentUri: String): Boolean =
        withContext(Dispatchers.IO) { hasCsvDraft(context, documentUri) }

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
