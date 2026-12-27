package org.forma.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject

data class RecentDocument(
    val uri: String,
    val displayName: String
) {
    fun hasPersistedReadAccess(persistedReadUris: Set<String>): Boolean {
        if (!RecentDocumentStore.isValidDocumentUri(uri)) return false
        if (uri in persistedReadUris) return true
        return try {
            val documentUri = Uri.parse(uri)
            if (!DocumentsContract.isTreeUri(documentUri)) return false
            val rootTreeUri = DocumentsContract.buildTreeDocumentUri(
                documentUri.authority,
                DocumentsContract.getTreeDocumentId(documentUri)
            )
            rootTreeUri.toString() in persistedReadUris
        } catch (_: Exception) {
            false
        }
    }
}

object RecentDocumentStore {
    private const val preferencesName = "forma_recent_documents"
    private const val documentsPurpose = "recent_documents_v1"
    private const val starredPurpose = "starred_documents_v1"
    private const val legacyDocumentsKey = "documents"
    private const val encryptedDocumentsKey = "documents_encrypted_v1"
    private const val legacyStarredKey = "starred_documents"
    private const val encryptedStarredKey = "starred_documents_encrypted_v1"
    private const val maximumRecentDocuments = 15
    private const val maximumStarredDocuments = 100
    private const val maximumUriCharacters = 8_192
    private const val maximumDisplayNameCharacters = 255
    private const val maximumMetadataBytes = 4 * 1024 * 1024

    fun loadStarred(context: Context): Set<String> {
        val preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        val encrypted = preferences.getString(encryptedStarredKey, null)
        if (encrypted != null) {
            // Keep ciphertext if the keystore is temporarily unavailable. Never replace it
            // with plaintext or destroy it merely because decryption could not run now.
            val plaintext = FormaSecureStorage.decrypt(encrypted, starredPurpose) ?: run {
                val legacyPlaintext = FormaSecureStorage.decryptLegacy(encrypted) ?: return emptySet()
                if (legacyPlaintext.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes ||
                    !isStarredPayload(legacyPlaintext)
                ) return emptySet()
                val migrated = decodeStringSet(legacyPlaintext)
                if (!saveStarred(context, migrated)) return emptySet()
                return migrated
            }
            if (plaintext.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return emptySet()
            return decodeStringSet(plaintext)
        }

        // Migrate only bounded URI values; the encrypted replacement is committed before
        // the legacy plaintext preference is removed.
        val legacy = preferences.getStringSet(legacyStarredKey, emptySet()).orEmpty().toSet()
        val validLegacy = legacy.asSequence()
            .filter(::isValidDocumentUri)
            .take(maximumStarredDocuments)
            .toSet()
        if (validLegacy.isNotEmpty() && !saveStarred(context, validLegacy)) return emptySet()
        if (validLegacy.isEmpty()) preferences.edit().remove(legacyStarredKey).commit()
        return validLegacy
    }

    fun isStarred(context: Context, uri: String): Boolean = uri in loadStarred(context)

    fun setStarred(context: Context, uri: String, starred: Boolean): Set<String> {
        if (!isValidDocumentUri(uri)) return loadStarred(context)
        val current = loadStarred(context)
        if (starred && uri !in current && current.size >= maximumStarredDocuments) return current
        val updated = current.toMutableSet().apply {
            if (starred) add(uri) else remove(uri)
        }
        return if (saveStarred(context, updated)) updated else current
    }

    fun load(context: Context): List<RecentDocument> {
        val preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        val encrypted = preferences.getString(encryptedDocumentsKey, null)
        val serialized = if (encrypted != null) {
            // Preserve ciphertext if the keystore is temporarily unavailable or the key is
            // locked. Migrate v1 ciphertext only after a successful authenticated legacy read.
            FormaSecureStorage.decrypt(encrypted, documentsPurpose) ?: run {
                val legacyPlaintext = FormaSecureStorage.decryptLegacy(encrypted) ?: return emptyList()
                if (legacyPlaintext.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes ||
                    !isDocumentsPayload(legacyPlaintext)
                ) return emptyList()
                if (!persistEncryptedDocuments(context, legacyPlaintext)) return emptyList()
                legacyPlaintext
            }
        } else {
            // Migrate legacy plaintext only when the encrypted replacement is committed.
            val legacy = preferences.getString(legacyDocumentsKey, null) ?: return emptyList()
            if (!persistEncryptedDocuments(context, legacy)) return emptyList()
            legacy
        }

        if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) {
            // Keep the authenticated payload intact; do not parse oversized metadata into memory.
            return emptyList()
        }

        val persistedUris = context.contentResolver.persistedUriPermissions
            .filter { it.isReadPermission }
            .map { it.uri.toString() }
            .toSet()

        return try {
            val array = JSONArray(serialized)
            val validDocuments = buildList {
                for (index in 0 until minOf(array.length(), maximumRecentDocuments)) {
                    val item = array.optJSONObject(index) ?: continue
                    val uri = item.optString("uri")
                    if (!isValidDocumentUri(uri)) continue
                    val document = RecentDocument(
                        uri = uri,
                        displayName = sanitizeDisplayName(item.optString("name"))
                    )
                    if (document.hasPersistedReadAccess(persistedUris)) add(document)
                }
            }.distinctBy { it.uri }.take(maximumRecentDocuments)

            if (validDocuments.size != array.length()) save(context, validDocuments)
            validDocuments
        } catch (_: Exception) {
            preferences.edit().remove(encryptedDocumentsKey).remove(legacyDocumentsKey).apply()
            emptyList()
        }
    }

    fun hasPersistedReadAccess(context: Context, uri: Uri): Boolean {
        val persistedUris = context.contentResolver.persistedUriPermissions
            .filter { it.isReadPermission }
            .map { it.uri.toString() }
            .toSet()
        return RecentDocument(uri.toString(), "").hasPersistedReadAccess(persistedUris)
    }

    fun remember(context: Context, uri: Uri): List<RecentDocument> {
        if (!isValidDocumentUri(uri.toString())) return load(context)
        // Child document URIs inside a selected tree inherit the tree grant and are not
        // independently persistable. Only request a new grant when no existing tree grant covers it.
        var newlyAcquiredGrant: Uri? = null
        if (!hasPersistedReadAccess(context, uri)) {
            try {
                val grantUri = persistedGrantUri(uri)
                context.contentResolver.takePersistableUriPermission(
                    grantUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                newlyAcquiredGrant = grantUri
            } catch (_: SecurityException) {
                return load(context)
            } catch (_: IllegalArgumentException) {
                return load(context)
            }
        }

        val document = RecentDocument(uri.toString(), sanitizeDisplayName(queryDisplayName(context, uri)))
        val current = load(context)
        val updated = (listOf(document) + current.filterNot { it.uri == document.uri })
            .take(maximumRecentDocuments)
        if (save(context, updated)) return updated

        // Do not retain a new persistent URI grant if the encrypted recent entry was not saved.
        newlyAcquiredGrant?.let { releaseReadGrant(context, it) }
        return current
    }

    fun remove(context: Context, document: RecentDocument): List<RecentDocument> {
        val current = load(context)
        val updated = current.filterNot { it.uri == document.uri }
        if (!save(context, updated)) return current
        val starredAfter = setStarred(context, document.uri, false)
        val removedGrant = persistedGrantUri(Uri.parse(document.uri))
        val grantStillUsedByRecent = updated.any { item ->
            persistedGrantUri(Uri.parse(item.uri)) == removedGrant
        }
        val grantStillUsedByStarred = starredAfter.any { starredUri ->
            persistedGrantUri(Uri.parse(starredUri)) == removedGrant
        }
        if (!grantStillUsedByRecent && !grantStillUsedByStarred) {
            releaseReadGrant(context, removedGrant)
        }
        return updated
    }

    private fun persistedGrantUri(uri: Uri): Uri {
        return try {
            if (DocumentsContract.isTreeUri(uri)) {
                val authority = uri.authority ?: return uri
                DocumentsContract.buildTreeDocumentUri(
                    authority,
                    DocumentsContract.getTreeDocumentId(uri)
                )
            } else {
                uri
            }
        } catch (_: Exception) {
            uri
        }
    }

    private fun releaseReadGrant(context: Context, uri: Uri) {
        try {
            context.contentResolver.releasePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // The recent entry is removed even if the provider has already revoked access.
        } catch (_: IllegalArgumentException) {
            // The URI may no longer have a persisted grant.
        }
    }

    private fun save(context: Context, documents: List<RecentDocument>): Boolean {
        val boundedDocuments = documents.take(maximumRecentDocuments)
        if (boundedDocuments.any { !isValidDocumentUri(it.uri) }) return false
        val array = JSONArray()
        boundedDocuments.forEach { item ->
            array.put(
                JSONObject()
                    .put("uri", item.uri)
                    .put("name", sanitizeDisplayName(item.displayName))
            )
        }
        val serialized = array.toString()
        if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return false
        return persistEncryptedDocuments(context, serialized)
    }

    private fun persistEncryptedDocuments(context: Context, serialized: String): Boolean {
        val preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) {
            preferences.edit().remove(legacyDocumentsKey).commit()
            return false
        }
        val encrypted = try {
            FormaSecureStorage.encrypt(serialized, documentsPurpose)
        } catch (_: Exception) {
            // Never fall back to plaintext when Android Keystore is unavailable.
            preferences.edit().remove(legacyDocumentsKey).commit()
            return false
        }
        return try {
            preferences.edit()
                .putString(encryptedDocumentsKey, encrypted)
                .remove(legacyDocumentsKey)
                .commit()
        } catch (_: Exception) {
            false
        }
    }

    private fun saveStarred(context: Context, uris: Set<String>): Boolean {
        if (uris.size > maximumStarredDocuments || uris.any { !isValidDocumentUri(it) }) return false
        val preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        val array = JSONArray()
        uris.forEach { uri -> array.put(uri) }
        val serialized = array.toString()
        if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) {
            preferences.edit().remove(legacyStarredKey).commit()
            return false
        }
        val encrypted = try {
            FormaSecureStorage.encrypt(serialized, starredPurpose)
        } catch (_: Exception) {
            // Starred metadata is optional; fail closed rather than writing plaintext identifiers.
            preferences.edit().remove(legacyStarredKey).commit()
            return false
        }
        return try {
            preferences.edit()
                .putString(encryptedStarredKey, encrypted)
                .remove(legacyStarredKey)
                .commit()
        } catch (_: Exception) {
            false
        }
    }

    internal fun isValidDocumentUri(uri: String): Boolean {
        if (uri.isBlank() || uri.length > maximumUriCharacters) return false
        if (uri.any { Character.isISOControl(it) }) return false
        val parsed = Uri.parse(uri)
        return parsed.scheme.equals("content", ignoreCase = true) &&
            !parsed.authority.isNullOrBlank()
    }

    internal fun sanitizeDisplayName(value: String): String {
        val sanitized = value
            .filterNot { Character.isISOControl(it) }
            .take(maximumDisplayNameCharacters)
            .trim()
        return sanitized.ifBlank { "Untitled file" }
    }

    private fun isDocumentsPayload(serialized: String): Boolean = try {
        val array = JSONArray(serialized)
        (0 until array.length()).all { array.optJSONObject(it) != null }
    } catch (_: Exception) {
        false
    }

    private fun isStarredPayload(serialized: String): Boolean = try {
        val array = JSONArray(serialized)
        (0 until array.length()).all { array.get(it) is String }
    } catch (_: Exception) {
        false
    }

    private fun decodeStringSet(serialized: String): Set<String> {
        return try {
            val array = JSONArray(serialized)
            buildSet {
                for (index in 0 until minOf(array.length(), maximumStarredDocuments)) {
                    val value = array.optString(index)
                    if (isValidDocumentUri(value)) add(value)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                } else {
                    null
                }
            }?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "Untitled file"
        } catch (_: Exception) {
            uri.lastPathSegment ?: "Untitled file"
        }
    }
}
