package org.forma.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class FormaCollection(
    val id: String,
    val name: String,
    val icon: String,
    val documentUris: Set<String>,
    val documentNames: Map<String, String> = emptyMap()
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
    private const val maximumTotalDocumentReferences = 20_000L
    private const val maximumSerializedBytes = 1_048_576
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

    internal fun hasReferencesToTree(context: Context, treeUri: android.net.Uri): Boolean? =
        synchronized(lock) {
            val collections = read(context) ?: return null
            collections.any { collection ->
                collection.documentUris.any { uri ->
                    RecentDocumentStore.documentBelongsToTree(uri, treeUri)
                }
            }
        }

    internal fun referencesToDocuments(
        context: Context,
        uriValues: Set<String>
    ): Set<String>? = synchronized(lock) {
        if (uriValues.isEmpty()) return emptySet()
        val collections = read(context) ?: return null
        val references = LinkedHashSet<String>()
        collections.forEach { collection ->
            collection.documentUris.forEach { uri ->
                if (uri in uriValues) references.add(uri)
            }
        }
        references
    }

    /**
     * Returns null when encrypted data exists but cannot be authenticated or parsed.
     * Mutation methods use this distinction to avoid overwriting data after a key failure.
     */
    private fun read(context: Context): List<FormaCollection>? {
        val encrypted = preferences(context).getString(encryptedKey, null) ?: return emptyList()
        return try {
            val json = RecentDocumentCrypto.decrypt(encrypted, encryptedKey)
            require(json.toByteArray(Charsets.UTF_8).size <= maximumSerializedBytes) {
                "Stored collection metadata exceeds the supported size."
            }
            val array = JSONArray(json)
            require(array.length() <= maximumCollections) {
                "Stored collection metadata exceeds the collection limit."
            }

            val parsed = mutableListOf<FormaCollection>()
            var totalReferences = 0L
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index)
                    ?: throw IllegalArgumentException("Stored collection entry is invalid.")
                val id = item.optString("id")
                val name = sanitizeName(item.optString("name"))
                val icon = item.optString("icon").takeIf { it in allowedIcons } ?: "folder"
                val documentsJson = item.optJSONArray("documents") ?: JSONArray()
                val legacyUris = item.optJSONArray("uris") ?: JSONArray()
                require(documentsJson.length() <= maximumDocumentsPerCollection &&
                    legacyUris.length() <= maximumDocumentsPerCollection
                ) { "A stored collection exceeds the file limit." }

                totalReferences += documentsJson.length().toLong() + legacyUris.length().toLong()
                require(totalReferences <= maximumTotalDocumentReferences) {
                    "Stored collection metadata exceeds the total file-reference limit."
                }

                val documentNames = linkedMapOf<String, String>()
                for (documentIndex in 0 until documentsJson.length()) {
                    val document = documentsJson.optJSONObject(documentIndex)
                        ?: throw IllegalArgumentException("Stored collection file entry is invalid.")
                    val uri = document.optString("uri")
                    val displayName = sanitizeDisplayName(document.optString("name"))
                    require(isValidUri(uri) && displayName.isNotBlank()) {
                        "Stored collection file reference is invalid."
                    }
                    documentNames[uri] = displayName
                }

                // Read the original URI-only format defensively if an early draft was installed.
                for (uriIndex in 0 until legacyUris.length()) {
                    val uri = legacyUris.optString(uriIndex)
                    require(isValidUri(uri)) { "Stored legacy collection file reference is invalid." }
                    if (uri !in documentNames) documentNames[uri] = "Untitled file"
                }

                require(isValidId(id) && name.isNotBlank()) {
                    "Stored collection identity or name is invalid."
                }
                parsed += FormaCollection(id, name, icon, documentNames.keys, documentNames)
            }
            require(parsed.map { it.id }.distinct().size == parsed.size) {
                "Stored collection identifiers are duplicated."
            }
            parsed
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

    fun addDocument(context: Context, id: String, uri: String, displayName: String): List<FormaCollection> =
        updateDocuments(context, id, uri, displayName, add = true)

    fun removeDocument(context: Context, id: String, uri: String): List<FormaCollection> =
        updateDocuments(context, id, uri, null, add = false)

    /**
     * Replaces collection membership in one encrypted write. This avoids repeated
     * synchronous commits when users select many files at once.
     */
    fun setDocuments(context: Context, id: String, documents: Map<String, String>): List<FormaCollection> =
        synchronized(lock) {
            if (!isValidId(id) || documents.size > maximumDocumentsPerCollection ||
                documents.any { (uri, name) -> !isValidUri(uri) || sanitizeDisplayName(name).isBlank() }
            ) {
                return read(context) ?: emptyList()
            }
            val current = read(context) ?: return emptyList()
            if (current.none { it.id == id }) return current
            val safeDocuments = documents.mapValues { (_, name) -> sanitizeDisplayName(name) }
            val updated = current.map { collection ->
                if (collection.id == id) {
                    collection.copy(documentUris = safeDocuments.keys, documentNames = safeDocuments)
                } else collection
            }
            if (save(context, updated)) updated else current
        }

    private fun updateDocuments(
        context: Context,
        id: String,
        uri: String,
        displayName: String?,
        add: Boolean
    ): List<FormaCollection> = synchronized(lock) {
        if (!isValidId(id) || !isValidUri(uri)) return read(context) ?: emptyList()
        val current = read(context) ?: return emptyList()
        val target = current.firstOrNull { it.id == id } ?: return current
        val updatedNames = target.documentNames.toMutableMap()
        if (add) {
            if (target.documentUris.size >= maximumDocumentsPerCollection && uri !in target.documentUris) return current
            val safeName = sanitizeDisplayName(displayName.orEmpty())
            if (safeName.isBlank()) return current
            updatedNames[uri] = safeName
        } else {
            updatedNames.remove(uri)
        }
        val updated = current.map {
            if (it.id == id) it.copy(documentUris = updatedNames.keys, documentNames = updatedNames) else it
        }
        if (save(context, updated)) updated else current
    }

    private fun save(context: Context, collections: List<FormaCollection>): Boolean = try {
        require(collections.size <= maximumCollections) {
            "The collection limit has been reached."
        }
        val totalReferences = collections.sumOf { it.documentUris.size.toLong() }
        require(totalReferences <= maximumTotalDocumentReferences) {
            "The total collection file-reference limit has been reached."
        }
        require(collections.all { collection ->
            collection.documentUris.size <= maximumDocumentsPerCollection &&
                collection.documentUris.all(::isValidUri) &&
                isValidId(collection.id) &&
                sanitizeName(collection.name).isNotBlank()
        }) { "Collection data failed validation." }

        val array = JSONArray()
        collections.forEach { collection ->
            val documents = JSONArray()
            collection.documentUris.forEach { uri ->
                documents.put(
                    JSONObject()
                        .put("uri", uri)
                        .put("name", sanitizeDisplayName(collection.documentNames[uri].orEmpty()))
                )
            }
            array.put(
                JSONObject()
                    .put("id", collection.id)
                    .put("name", sanitizeName(collection.name))
                    .put("icon", collection.icon.takeIf { it in allowedIcons } ?: "folder")
                    .put("documents", documents)
            )
        }
        val serialized = array.toString()
        require(serialized.toByteArray(Charsets.UTF_8).size <= maximumSerializedBytes) {
            "Collection metadata exceeds the 1 MB storage limit. Remove some files or collections and try again."
        }
        val ciphertext = RecentDocumentCrypto.encrypt(serialized, encryptedKey)
        preferences(context).edit().putString(encryptedKey, ciphertext).commit()
    } catch (_: Exception) {
        false
    }

    private fun sanitizeName(value: String): String =
        value.filterNot { it.isISOControl() || it == '/' || it == '\\' }
            .trim()
            .take(maximumNameLength)

    private fun sanitizeDisplayName(value: String): String =
        value.filterNot { it.isISOControl() }.trim().take(255).ifBlank { "Untitled file" }

    private fun isValidId(value: String): Boolean =
        value.length in 1..64 && value.all { it.isLetterOrDigit() || it == '-' }

    private fun isValidUri(value: String): Boolean =
        value.length in 1..8192 && value.startsWith("content://", ignoreCase = true)
}
