package org.forma.app

import android.content.Context
import java.security.MessageDigest
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Crash recovery for CSV and slide editors.
 * All persisted document content and document URIs use authenticated encryption with an
 * Android Keystore-protected key. Legacy sources are removed only after verified migration.
 */
object EditorDraftStore {
    // Serialize recovery operations so a delayed autosave cannot race a discard or newer save.
    private val ioMutex = Mutex()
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
    fun loadCsv(context: Context, documentUri: String): String? =
        loadCsv(
            preferences(context),
            documentUri,
            { plainText, purpose -> RecentDocumentCrypto.encrypt(plainText, purpose) },
            { encrypted, purpose -> RecentDocumentCrypto.decrypt(encrypted, purpose) }
        )

    /** Injectable storage/crypto boundary for deterministic migration-failure verification. */
    internal fun loadCsv(
        prefs: android.content.SharedPreferences,
        documentUri: String,
        encrypt: (String, String) -> String,
        decrypt: (String, String) -> String
    ): String? {
        if (!isValidUri(documentUri)) return null
        val encryptedKey = csvEncryptedKey(documentUri)
        val encrypted = prefs.getString(encryptedKey, null)
        if (encrypted != null) {
            return try {
                val content = decrypt(encrypted, csvPurpose(documentUri))
                validateContent(content)
                prefs.edit().remove(legacyCsvKey(documentUri)).commit()
                content
            } catch (_: Exception) {
                // Preserve both records on authentication/key failure. Never use plaintext fallback.
                null
            }
        }

        val legacyKey = legacyCsvKey(documentUri)
        val legacyContent = prefs.getString(legacyKey, null) ?: return null
        try {
            validateContent(legacyContent)
        } catch (_: Exception) {
            return null
        }
        val ciphertext = try {
            encrypt(legacyContent, csvPurpose(documentUri))
        } catch (_: Exception) {
            return legacyContent
        }
        val committed = prefs.edit().putString(encryptedKey, ciphertext).commit()
        val readBackVerified = committed && runCatching {
            val stored = prefs.getString(encryptedKey, null)
                ?: throw IllegalStateException("Encrypted CSV draft was not committed.")
            decrypt(stored, csvPurpose(documentUri)) == legacyContent
        }.getOrDefault(false)
        if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
            prefs.edit().remove(legacyKey).commit()
        }
        return legacyContent
    }
    /** Blocking storage operation. UI code should use [saveCsvAsync]. */
    fun saveCsv(context: Context, documentUri: String, content: String): Boolean =
        saveCsv(
            preferences(context),
            documentUri,
            content,
            { plainText, purpose -> RecentDocumentCrypto.encrypt(plainText, purpose) },
            { encrypted, purpose -> RecentDocumentCrypto.decrypt(encrypted, purpose) }
        )

    /** Injectable storage/crypto boundary for deterministic failure-path verification. */
    internal fun saveCsv(
        prefs: android.content.SharedPreferences,
        documentUri: String,
        content: String,
        encrypt: (String, String) -> String,
        decrypt: (String, String) -> String
    ): Boolean {
        val legacyKey = if (isValidUri(documentUri)) legacyCsvKey(documentUri) else null
        return try {
            require(isValidUri(documentUri)) { "CSV recovery reference is invalid." }
            validateContent(content)
            val encryptedKey = csvEncryptedKey(documentUri)
            val canReplaceDraft = DraftMigrationPolicy.canReplaceEncryptedValue(
                prefs.contains(encryptedKey),
                prefs.getString(encryptedKey, null)
            ) { value ->
                validateContent(decrypt(value, csvPurpose(documentUri)))
                true
            }
            val canReplaceLastUri = DraftMigrationPolicy.canReplaceEncryptedValue(
                prefs.contains(LAST_CSV_URI_KEY),
                prefs.getString(LAST_CSV_URI_KEY, null)
            ) { value ->
                require(isValidUri(decrypt(value, LAST_CSV_URI_PURPOSE)))
                true
            }
            if (!canReplaceDraft || !canReplaceLastUri) return false

            val ciphertext = encrypt(content, csvPurpose(documentUri))
            val encryptedUri = encrypt(documentUri, LAST_CSV_URI_PURPOSE)
            val committed = prefs.edit()
                .putString(encryptedKey, ciphertext)
                .putString(LAST_CSV_URI_KEY, encryptedUri)
                .commit()
            val readBackVerified = committed && runCatching {
                val storedDraft = prefs.getString(encryptedKey, null)
                    ?: throw IllegalStateException("Encrypted CSV draft was not committed.")
                val storedUri = prefs.getString(LAST_CSV_URI_KEY, null)
                    ?: throw IllegalStateException("Encrypted document reference was not committed.")
                decrypt(storedDraft, csvPurpose(documentUri)) == content &&
                    decrypt(storedUri, LAST_CSV_URI_PURPOSE) == documentUri
            }.getOrDefault(false)
            if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
                prefs.edit()
                    .remove(LEGACY_LAST_CSV_URI_KEY)
                    .remove(legacyKey!!)
                    .commit()
            }
            committed && readBackVerified
        } catch (_: Exception) {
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
                val decrypted = RecentDocumentCrypto.decrypt(encrypted, LAST_CSV_URI_PURPOSE)
                    .takeIf(::isValidUri)
                if (decrypted != null) prefs.edit().remove(LEGACY_LAST_CSV_URI_KEY).commit()
                decrypted
            } catch (_: Exception) {
                // Preserve both records on key/authentication failure; never use plaintext fallback.
                null
            }
        }

        val legacy = prefs.getString(LEGACY_LAST_CSV_URI_KEY, null) ?: return null
        if (!isValidUri(legacy)) return null
        migrateLegacyCsvEntries(prefs)
        val ciphertext = try {
            RecentDocumentCrypto.encrypt(legacy, LAST_CSV_URI_PURPOSE)
        } catch (_: Exception) {
            return null
        }
        val committed = prefs.edit().putString(LAST_CSV_URI_KEY, ciphertext).commit()
        val readBackVerified = committed && runCatching {
            val stored = prefs.getString(LAST_CSV_URI_KEY, null)
                ?: throw IllegalStateException("Encrypted document reference was not committed.")
            RecentDocumentCrypto.decrypt(stored, LAST_CSV_URI_PURPOSE) == legacy
        }.getOrDefault(false)
        if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
            prefs.edit().remove(LEGACY_LAST_CSV_URI_KEY).commit()
        }
        return legacy
    }

    /** Blocking storage operation. UI code should use [clearCsvAsync]. */
    fun clearCsv(context: Context, documentUri: String): Boolean {
        if (!isValidUri(documentUri)) return false
        return try {
            val prefs = preferences(context)
            val editor = prefs.edit()
                .remove(csvEncryptedKey(documentUri))
                .remove(legacyCsvKey(documentUri))
            val encryptedLastUri = prefs.getString(LAST_CSV_URI_KEY, null)
            if (encryptedLastUri != null) {
                val shouldClearEncryptedPointer = try {
                    RecentDocumentCrypto.decrypt(encryptedLastUri, LAST_CSV_URI_PURPOSE) == documentUri
                } catch (_: Exception) {
                    // A Keystore failure must not erase a pointer that may be recoverable later.
                    false
                }
                if (shouldClearEncryptedPointer) editor.remove(LAST_CSV_URI_KEY)
            }
            val legacyLastUri = prefs.getString(LEGACY_LAST_CSV_URI_KEY, null)
            if (legacyLastUri == documentUri) editor.remove(LEGACY_LAST_CSV_URI_KEY)
            editor.commit()
        } catch (_: Exception) {
            false
        }
    }
    /** Blocking storage operation. UI code should use [loadPresentationAsync]. */
    fun loadPresentation(context: Context): String? =
        loadPresentation(
            preferences(context),
            { plainText, purpose -> RecentDocumentCrypto.encrypt(plainText, purpose) },
            { encrypted, purpose -> RecentDocumentCrypto.decrypt(encrypted, purpose) }
        )

    /** Injectable storage/crypto boundary for deterministic migration-failure verification. */
    internal fun loadPresentation(
        prefs: android.content.SharedPreferences,
        encrypt: (String, String) -> String,
        decrypt: (String, String) -> String
    ): String? {
        val encrypted = prefs.getString(PRESENTATION_KEY, null)
        if (encrypted != null) {
            return try {
                val content = decrypt(encrypted, PRESENTATION_PURPOSE)
                validateContent(content)
                prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
                content
            } catch (_: Exception) {
                // Preserve both records on authentication/key failure; do not use plaintext fallback.
                null
            }
        }

        val legacy = prefs.getString(LEGACY_PRESENTATION_KEY, null) ?: return null
        try {
            validateContent(legacy)
        } catch (_: Exception) {
            return null
        }
        val ciphertext = try {
            encrypt(legacy, PRESENTATION_PURPOSE)
        } catch (_: Exception) {
            return legacy
        }
        val committed = prefs.edit().putString(PRESENTATION_KEY, ciphertext).commit()
        val readBackVerified = committed && runCatching {
            val stored = prefs.getString(PRESENTATION_KEY, null)
                ?: throw IllegalStateException("Encrypted presentation draft was not committed.")
            decrypt(stored, PRESENTATION_PURPOSE) == legacy
        }.getOrDefault(false)
        if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
            prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
        }
        return legacy
    }
    /** Blocking storage operation. UI code should use [savePresentationAsync]. */
    fun savePresentation(context: Context, content: String): Boolean =
        savePresentation(
            preferences(context),
            content,
            { plainText, purpose -> RecentDocumentCrypto.encrypt(plainText, purpose) },
            { encrypted, purpose -> RecentDocumentCrypto.decrypt(encrypted, purpose) }
        )

    /** Injectable storage/crypto boundary for deterministic failure-path verification. */
    internal fun savePresentation(
        prefs: android.content.SharedPreferences,
        content: String,
        encrypt: (String, String) -> String,
        decrypt: (String, String) -> String
    ): Boolean {
        return try {
            validateContent(content)
            val canReplace = DraftMigrationPolicy.canReplaceEncryptedValue(
                prefs.contains(PRESENTATION_KEY),
                prefs.getString(PRESENTATION_KEY, null)
            ) { value ->
                validateContent(decrypt(value, PRESENTATION_PURPOSE))
                true
            }
            if (!canReplace) return false

            val ciphertext = encrypt(content, PRESENTATION_PURPOSE)
            val committed = prefs.edit().putString(PRESENTATION_KEY, ciphertext).commit()
            val readBackVerified = committed && runCatching {
                val stored = prefs.getString(PRESENTATION_KEY, null)
                    ?: throw IllegalStateException("Encrypted presentation draft was not committed.")
                decrypt(stored, PRESENTATION_PURPOSE) == content
            }.getOrDefault(false)
            if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
                prefs.edit().remove(LEGACY_PRESENTATION_KEY).commit()
            }
            committed && readBackVerified
        } catch (_: Exception) {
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

    fun hasPresentationDraft(context: Context): Boolean {
        val prefs = preferences(context)
        return prefs.contains(PRESENTATION_KEY) || prefs.contains(LEGACY_PRESENTATION_KEY)
    }

    suspend fun loadCsvAsync(context: Context, documentUri: String): String? =
        withContext(Dispatchers.IO) { ioMutex.withLock { loadCsv(context, documentUri) } }

    suspend fun saveCsvAsync(context: Context, documentUri: String, content: String): Boolean =
        withContext(Dispatchers.IO) { ioMutex.withLock { saveCsv(context, documentUri, content) } }

    suspend fun loadLatestCsvUriAsync(context: Context): String? =
        withContext(Dispatchers.IO) { ioMutex.withLock { loadLatestCsvUri(context) } }

    suspend fun clearCsvAsync(context: Context, documentUri: String): Boolean =
        withContext(Dispatchers.IO) { ioMutex.withLock { clearCsv(context, documentUri) } }

    suspend fun loadPresentationAsync(context: Context): String? =
        withContext(Dispatchers.IO) { ioMutex.withLock { loadPresentation(context) } }

    suspend fun savePresentationAsync(context: Context, content: String): Boolean =
        withContext(Dispatchers.IO) { ioMutex.withLock { savePresentation(context, content) } }

    suspend fun clearPresentationAsync(context: Context): Boolean =
        withContext(Dispatchers.IO) { ioMutex.withLock { clearPresentation(context) } }

    suspend fun hasCsvDraftAsync(context: Context, documentUri: String): Boolean =
        withContext(Dispatchers.IO) { ioMutex.withLock { hasCsvDraft(context, documentUri) } }

    suspend fun hasPresentationDraftAsync(context: Context): Boolean =
        withContext(Dispatchers.IO) { ioMutex.withLock { hasPresentationDraft(context) } }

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
                val encryptedKey = csvEncryptedKey(uri)
                // Do not replace an existing encrypted value from a legacy migration pass.
                // loadCsv owns validation/cleanup for an existing ciphertext; overwriting it
                // here could destroy the only recoverable encrypted copy.
                if (prefs.contains(encryptedKey)) return@forEach
                val encrypted = RecentDocumentCrypto.encrypt(content, csvPurpose(uri))
                val committed = prefs.edit().putString(encryptedKey, encrypted).commit()
                val readBackVerified = committed && runCatching {
                    val stored = prefs.getString(encryptedKey, null)
                        ?: throw IllegalStateException("Encrypted CSV draft was not committed.")
                    RecentDocumentCrypto.decrypt(stored, csvPurpose(uri)) == content
                }.getOrDefault(false)
                if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
                    prefs.edit().remove(legacyKey).commit()
                }
            } catch (_: Exception) {
                // Preserve malformed or un-migrated legacy values for explicit recovery.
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
    const val MAX_SLIDES = 100
    const val MAX_SLIDE_TEXT_CHARS = 32_767
    private const val MAX_SLIDE_TEXT_BYTES = MAX_SLIDE_TEXT_CHARS * 4
    private const val MAX_ENCODED_PART_CHARS = ((MAX_SLIDE_TEXT_BYTES + 2) / 3) * 4
    private const val MAX_DRAFT_BYTES = 10 * 1024 * 1024

    fun encode(slides: List<Pair<String, String>>): String {
        require(slides.size in 1..MAX_SLIDES) {
            "Presentation slide count is outside the supported limit."
        }
        val encodedSlides = ArrayList<String>(slides.size)
        var encodedBytes = 0L
        slides.forEach { (title, body) ->
            val encodedTitle = encodePart(title)
            val encodedBody = encodePart(body)
            encodedBytes += encodedTitle.length.toLong() + encodedBody.length.toLong() + 1L
            require(encodedBytes <= MAX_DRAFT_BYTES.toLong()) {
                "Presentation recovery data exceeds the 10 MB limit."
            }
            encodedSlides += "$encodedTitle.$encodedBody"
        }
        val encoded = encodedSlides.joinToString("\n")
        require(encoded.length <= MAX_DRAFT_BYTES) {
            "Presentation recovery data exceeds the 10 MB limit."
        }
        return encoded
    }

    fun decode(value: String): List<Pair<String, String>> {
        require(value.length <= MAX_DRAFT_BYTES) {
            "Presentation recovery data exceeds the 10 MB limit."
        }
        if (value.isBlank()) return emptyList()
        val slides = ArrayList<Pair<String, String>>()
        value.lineSequence().forEach { line ->
            require(slides.size < MAX_SLIDES) { "Presentation contains too many slides." }
            val separator = line.indexOf('.')
            require(separator >= 0) { "Invalid presentation recovery data." }
            val title = decodePart(line.substring(0, separator))
            val body = decodePart(line.substring(separator + 1))
            validatePart(title)
            validatePart(body)
            slides += title to body
        }
        return slides
    }

    private fun validatePart(value: String) {
        require(value.length <= MAX_SLIDE_TEXT_CHARS) {
            "Slide text exceeds the supported character limit."
        }
        require(value.toByteArray(Charsets.UTF_8).size <= MAX_SLIDE_TEXT_BYTES) {
            "Slide text exceeds the supported byte limit."
        }
    }

    private fun encodePart(value: String): String {
        validatePart(value)
        return Base64.getUrlEncoder().withoutPadding()
            .encodeToString(value.toByteArray(Charsets.UTF_8))
    }

    private fun decodePart(value: String): String {
        require(value.length <= MAX_ENCODED_PART_CHARS) {
            "Presentation recovery field is too large."
        }
        val bytes = try {
            Base64.getUrlDecoder().decode(value)
        } catch (failure: IllegalArgumentException) {
            throw IllegalArgumentException("Presentation recovery field is malformed.", failure)
        }
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        return try {
            decoder.decode(ByteBuffer.wrap(bytes)).toString()
        } catch (failure: CharacterCodingException) {
            throw IllegalArgumentException("Presentation recovery field is not valid UTF-8.", failure)
        }
    }
}
