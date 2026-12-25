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
        if (uri.isBlank()) return false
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
    private const val legacyDocumentsKey = "documents"
    private const val encryptedDocumentsKey = "documents_encrypted_v1"
    private const val legacyStarredKey = "starred_documents"
    private const val encryptedStarredKey = "starred_documents_encrypted_v1"
    private const val maximumRecentDocuments = 15

    fun loadStarred(context: Context): Set<String> {
        val preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        val encrypted = preferences.getString(encryptedStarredKey, null)
        if (encrypted != null) {
            val plaintext = FormaSecureStorage.decrypt(encrypted)
            if (plaintext == null) {
                preferences.edit().remove(encryptedStarredKey).apply()
                return emptySet()
            }
            return decodeStringSet(plaintext)
        }

        // Migrate legacy plaintext URI values once, then remove the plaintext preference.
        val legacy = preferences.getStringSet(legacyStarredKey, emptySet()).orEmpty().toSet()
        if (legacy.isNotEmpty()) {
            saveStarred(context, legacy)
        }
        preferences.edit().remove(legacyStarredKey).apply()
        return legacy
    }

    fun isStarred(context: Context, uri: String): Boolean = uri in loadStarred(context)

    fun setStarred(context: Context, uri: String, starred: Boolean): Set<String> {
        val updated = loadStarred(context).toMutableSet().apply {
            if (starred) add(uri) else remove(uri)
        }
        saveStarred(context, updated)
        return updated
    }

    fun load(context: Context): List<RecentDocument> {
        val preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        val encrypted = preferences.getString(encryptedDocumentsKey, null)
        val serialized = if (encrypted != null) {
            FormaSecureStorage.decrypt(encrypted) ?: run {
                preferences.edit().remove(encryptedDocumentsKey).apply()
                return emptyList()
            }
        } else {
            // Migrate the previous unencrypted history without retaining its plaintext copy.
            preferences.getString(legacyDocumentsKey, null)?.also { legacy ->
                persistEncryptedDocuments(context, legacy)
                preferences.edit().remove(legacyDocumentsKey).apply()
            } ?: return emptyList()
        }

        val persistedUris = context.contentResolver.persistedUriPermissions
            .filter { it.isReadPermission }
            .map { it.uri.toString() }
            .toSet()

        return try {
            val array = JSONArray(serialized)
            val validDocuments = buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val document = RecentDocument(
                        uri = item.optString("uri"),
                        displayName = item.optString("name").ifBlank { "Untitled file" }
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
        // Child document URIs inside a selected tree inherit the tree grant and are not
        // independently persistable. Only request a new grant when no existing tree grant covers it.
        if (!hasPersistedReadAccess(context, uri)) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                return load(context)
            } catch (_: IllegalArgumentException) {
                return load(context)
            }
        }

        val document = RecentDocument(uri.toString(), queryDisplayName(context, uri))
        val updated = (listOf(document) + load(context).filterNot { it.uri == document.uri })
            .take(maximumRecentDocuments)
        save(context, updated)
        return updated
    }

    fun remove(context: Context, document: RecentDocument): List<RecentDocument> {
        val updated = load(context).filterNot { it.uri == document.uri }
        save(context, updated)
        setStarred(context, document.uri, false)
        try {
            context.contentResolver.releasePersistableUriPermission(
                Uri.parse(document.uri),
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // The recent entry is removed even if the provider has already revoked access.
        } catch (_: IllegalArgumentException) {
            // The URI may no longer have a persisted grant.
        }
        return updated
    }

    private fun save(context: Context, documents: List<RecentDocument>) {
        val array = JSONArray()
        documents.take(maximumRecentDocuments).forEach { item ->
            array.put(
                JSONObject()
                    .put("uri", item.uri)
                    .put("name", item.displayName)
            )
        }
        persistEncryptedDocuments(context, array.toString())
    }

    private fun persistEncryptedDocuments(context: Context, serialized: String) {
        val preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        try {
            val encrypted = FormaSecureStorage.encrypt(serialized)
            preferences.edit()
                .putString(encryptedDocumentsKey, encrypted)
                .remove(legacyDocumentsKey)
                .apply()
        } catch (_: Exception) {
            // Never fall back to plaintext when Android Keystore is unavailable.
            preferences.edit().remove(encryptedDocumentsKey).remove(legacyDocumentsKey).apply()
        }
    }

    private fun saveStarred(context: Context, uris: Set<String>) {
        val preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        val array = JSONArray()
        uris.forEach { uri -> array.put(uri) }
        try {
            preferences.edit()
                .putString(encryptedStarredKey, FormaSecureStorage.encrypt(array.toString()))
                .remove(legacyStarredKey)
                .apply()
        } catch (_: Exception) {
            // Starred metadata is optional; fail closed rather than writing plaintext identifiers.
            preferences.edit().remove(encryptedStarredKey).remove(legacyStarredKey).apply()
        }
    }

    private fun decodeStringSet(serialized: String): Set<String> {
        return try {
            val array = JSONArray(serialized)
            buildSet {
                for (index in 0 until array.length()) {
                    val value = array.optString(index)
                    if (value.isNotBlank()) add(value)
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
