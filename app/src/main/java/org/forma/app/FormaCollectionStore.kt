package org.forma.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class FormaCollection(
    val id: String,
    val name: String,
    val icon: String,
    val documentUris: Set<String>
)

/**
 * Stores collection metadata encrypted at rest. Collection entries are references to
 * existing document URIs; adding a file to a collection never copies or moves the file.
 */
internal object FormaCollectionStore {
    private const val preferencesName = "forma_collections"
    private const val encryptedKey = "collections_encrypted_v1"
    private const val maximumCollections = 100
    private const val maximumDocumentsPerCollection = 500
    private const val maximumNameLength = 48
    private val lock = Any()
    private val allowedIcons = setOf(
        "folder", "briefcase", "graduation-cap", "receipt", "heart", "bookmark"
    )

    private fun preferences(context: Context) =
        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    fun load(context: Context): List<FormaCollection> = synchronized(lock) {
        read(context) ?: emptyList()
    }

    /**
     * Returns null when encrypted data exists but cannot be authenticated or parsed.
     * Mutation methods use this distinction to avoid overwriting data after a key failure.
     */
    private fun read(context: Context): List<FormaCollection>? {
        val encrypted = preferences(context).getString(encryptedKey, null) ?: return emptyList()
        return try {
            val json = RecentDocumentCrypto.decrypt(encrypted, encryptedKey)
            val array = JSONArray(json)
            buildList {
                for (index in 0 until minOf(array.length(), maximumCollections)) {
                    val item = array.optJSONObject(index) ?: continue
                    val id = item.optString("id")
                    val name = sanitizeName(item.optString("name"))
                    val icon = item.optString("icon").takeIf { it in allowedIcons } ?: "folder"
                    val urisJson = item.optJSONArray("uris") ?: JSONArray()
                    val uris = buildSet {
                        for (uriIndex in 0 until minOf(urisJson.length(), maximumDocumentsPerCollection)) {
                            val uri = urisJson.optString(uriIndex)
                            if (isValidUri(uri)) add(uri)
                        }
                    }
                    if (isValidId(id) && name.isNotBlank()) {
                        add(FormaCollection(id, name, icon, uris))
                    }
                }
            }.distinctBy { it.id }
        } catch (_: Exception) {
            // Preserve the encrypted record on authentication, key or parsing failure.
            null
        }
    }

    fun create(context: Context, name: String, icon: String = "folder"): List<FormaCollection> =
        synchronized(lock) {
            val current = read(context) ?: return emptyList()
            val safeName = sanitizeName(name)
            if (safeName.isBlank() || current.size >= maximumCollections) return current
            if (current.any { it.name.equals(safeName, ignoreCase = true) }) return current
            val collection = FormaCollection(
                id = UUID.randomUUID().toString(),
                name = safeName,
                icon = icon.takeIf { it in allowedIcons } ?: "folder",
                documentUris = emptySet()
            )
            val updated = current + collection
            if (save(context, updated)) updated else current
        }

    fun rename(context: Context, id: String, name: String): List<FormaCollection> =
        synchronized(lock) {
            if (!isValidId(id)) return read(context) ?: emptyList()
            val current = read(context) ?: return emptyList()
            val safeName = sanitizeName(name)
            if (safeName.isBlank() || current.any { it.id != id && it.name.equals(safeName, true) }) {
                return current
            }
            val updated = current.map { if (it.id == id) it.copy(name = safeName) else it }
            if (save(context, updated)) updated else current
        }

    fun delete(context: Context, id: String): List<FormaCollection> = synchronized(lock) {
        if (!isValidId(id)) return read(context) ?: emptyList()
        val current = read(context) ?: return emptyList()
        val updated = current.filterNot { it.id == id }
        if (updated.size == current.size) return current
        if (save(context, updated)) updated else current
    }

    fun addDocument(context: Context, id: String, uri: String): List<FormaCollection> =
        updateDocuments(context, id, uri, add = true)

    fun removeDocument(context: Context, id: String, uri: String): List<FormaCollection> =
        updateDocuments(context, id, uri, add = false)

    /**
     * Replaces collection membership in one encrypted write. This avoids repeated
     * synchronous commits when users select many files at once.
     */
    fun setDocuments(context: Context, id: String, uris: Set<String>): List<FormaCollection> =
        synchronized(lock) {
            if (!isValidId(id) || uris.size > maximumDocumentsPerCollection || uris.any { !isValidUri(it) }) {
                return read(context) ?: emptyList()
            }
            val current = read(context) ?: return emptyList()
            if (current.none { it.id == id }) return current
            val updated = current.map { collection ->
                if (collection.id == id) collection.copy(documentUris = uris.toSet()) else collection
            }
            if (save(context, updated)) updated else current
        }

    private fun updateDocuments(
        context: Context,
        id: String,
        uri: String,
        add: Boolean
    ): List<FormaCollection> = synchronized(lock) {
        if (!isValidId(id) || !isValidUri(uri)) return read(context) ?: emptyList()
        val current = read(context) ?: return emptyList()
        val target = current.firstOrNull { it.id == id } ?: return current
        val updatedUris = target.documentUris.toMutableSet()
        if (add) {
            if (updatedUris.size >= maximumDocumentsPerCollection && uri !in updatedUris) return current
            updatedUris.add(uri)
        } else {
            updatedUris.remove(uri)
        }
        val updated = current.map {
            if (it.id == id) it.copy(documentUris = updatedUris) else it
        }
        if (save(context, updated)) updated else current
    }

    private fun save(context: Context, collections: List<FormaCollection>): Boolean = try {
        val array = JSONArray()
        collections.take(maximumCollections).forEach { collection ->
            if (!isValidId(collection.id)) return@forEach
            val uris = JSONArray()
            collection.documentUris.filter(::isValidUri)
                .take(maximumDocumentsPerCollection)
                .forEach(uris::put)
            array.put(
                JSONObject()
                    .put("id", collection.id)
                    .put("name", sanitizeName(collection.name))
                    .put("icon", collection.icon.takeIf { it in allowedIcons } ?: "folder")
                    .put("uris", uris)
            )
        }
        val ciphertext = RecentDocumentCrypto.encrypt(array.toString(), encryptedKey)
        preferences(context).edit().putString(encryptedKey, ciphertext).commit()
    } catch (_: Exception) {
        false
    }

    private fun sanitizeName(value: String): String =
        value.filterNot { it.isISOControl() || it == '/' || it == '\\' }
            .trim()
            .take(maximumNameLength)

    private fun isValidId(value: String): Boolean =
        value.length in 1..64 && value.all { it.isLetterOrDigit() || it == '-' }

    private fun isValidUri(value: String): Boolean =
        value.length in 1..8192 && value.startsWith("content://", ignoreCase = true)
}
