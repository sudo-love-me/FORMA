package org.forma.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject

data class RecentDocument(
    val uri: String,
    val displayName: String
) {
    fun hasPersistedReadAccess(persistedReadUris: Set<String>): Boolean =
        uri.isNotBlank() && uri in persistedReadUris
}

object RecentDocumentStore {
    private const val preferencesName = "forma_recent_documents"
    private const val documentsKey = "documents"
    private const val maximumRecentDocuments = 100
    private const val starredKey = "starred_documents"

    fun loadStarred(context: Context): Set<String> = context
        .getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        .getStringSet(starredKey, emptySet())?.toSet().orEmpty()

    fun isStarred(context: Context, uri: String): Boolean = uri in loadStarred(context)

    fun setStarred(context: Context, uri: String, starred: Boolean): Set<String> {
        val updated = loadStarred(context).toMutableSet().apply {
            if (starred) add(uri) else remove(uri)
        }
        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
            .edit().putStringSet(starredKey, updated).apply()
        return updated
    }

    fun load(context: Context): List<RecentDocument> {
        val preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        val saved = preferences.getString(documentsKey, null) ?: return emptyList()
        val persistedUris = context.contentResolver.persistedUriPermissions
            .filter { it.isReadPermission }
            .map { it.uri.toString() }
            .toSet()

        return try {
            val array = JSONArray(saved)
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

            // Persist the pruned list so revoked or malformed entries do not reappear.
            if (validDocuments.size != array.length()) save(context, validDocuments)
            validDocuments
        } catch (_: Exception) {
            // Remove corrupt preference data instead of retrying the same broken payload.
            preferences.edit().remove(documentsKey).apply()
            emptyList()
        }
    }

    fun remember(context: Context, uri: Uri): List<RecentDocument> {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            return load(context)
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
        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
            .edit()
            .putString(documentsKey, array.toString())
            .apply()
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
