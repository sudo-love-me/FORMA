package org.forma.app

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract

internal data class FormaSafEntry(
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val modifiedAt: Long,
    val canRead: Boolean,
    val canWrite: Boolean
)

internal object FormaSafFiles {
    const val MAX_CHILDREN_PER_FOLDER = 1_000

    private data class DocumentMetadata(
        val documentId: String,
        val displayName: String?,
        val mimeType: String
    )

    fun rootDocumentUri(treeUri: Uri): Uri {
        requireTreeUri(treeUri)
        return DocumentsContract.buildDocumentUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri)
        )
    }

    fun listChildren(
        context: Context,
        treeUri: Uri,
        parentDocumentUri: Uri
    ): List<FormaSafEntry> {
        val parent = requireTreeDocument(context, treeUri, parentDocumentUri)
        if (parent.mimeType != DocumentsContract.Document.MIME_TYPE_DIR) {
            throw IllegalArgumentException("The selected item is not a folder.")
        }

        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
            treeUri,
            parent.documentId
        )
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )
        val entries = ArrayList<FormaSafEntry>()
        val seenDocumentIds = HashSet<String>()
        val cursor = context.contentResolver.query(childrenUri, projection, null, null, null)
            ?: throw IllegalStateException("The document provider could not list this folder.")

        cursor.use { result ->
            val idIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
            val modifiedIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            require(idIndex >= 0 && mimeIndex >= 0) {
                "The document provider returned incomplete folder metadata."
            }

            while (result.moveToNext()) {
                if (entries.size >= MAX_CHILDREN_PER_FOLDER) {
                    throw IllegalStateException(
                        "This folder contains more than $MAX_CHILDREN_PER_FOLDER items. Open a subfolder or narrow the folder."
                    )
                }

                val documentId = result.getString(idIndex)
                val displayName = if (nameIndex >= 0 && !result.isNull(nameIndex)) {
                    result.getString(nameIndex)
                } else {
                    null
                }
                val mimeType = if (!result.isNull(mimeIndex)) result.getString(mimeIndex) else null
                if (!isSafeProviderMetadata(documentId, displayName, mimeType)) {
                    throw IllegalStateException("The document provider returned invalid or oversized item metadata.")
                }
                val safeDocumentId = documentId!!
                if (!seenDocumentIds.add(safeDocumentId)) {
                    throw IllegalStateException("The document provider returned a duplicate item identifier.")
                }

                val safeMimeType = mimeType.orEmpty()
                val isDirectory = safeMimeType == DocumentsContract.Document.MIME_TYPE_DIR
                val sizeBytes = if (!isDirectory && sizeIndex >= 0 && !result.isNull(sizeIndex)) {
                    result.getLong(sizeIndex).coerceAtLeast(0L)
                } else {
                    0L
                }
                val modifiedAt = if (modifiedIndex >= 0 && !result.isNull(modifiedIndex)) {
                    result.getLong(modifiedIndex).coerceAtLeast(0L)
                } else {
                    0L
                }
                val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, safeDocumentId)
                validateTreeDocumentUri(context, treeUri, childUri, safeDocumentId)

                entries += FormaSafEntry(
                    uri = childUri,
                    name = displayName?.takeIf { it.isNotBlank() } ?: "Untitled",
                    mimeType = safeMimeType,
                    isDirectory = isDirectory,
                    sizeBytes = sizeBytes,
                    modifiedAt = modifiedAt,
                    canRead = true,
                    // The picker persists read access only. Do not advertise write access.
                    canWrite = false
                )
            }
        }

        return entries.sortedWith(
            compareByDescending<FormaSafEntry> { it.isDirectory }
                .thenBy { it.name.lowercase() }
        )
    }

    private fun requireTreeDocument(
        context: Context,
        treeUri: Uri,
        documentUri: Uri
    ): DocumentMetadata {
        requireTreeUri(treeUri)
        validateTreeDocumentUri(context, treeUri, documentUri, null)
        val hasReadGrant = try {
            context.contentResolver.persistedUriPermissions.any {
                it.uri == treeUri && it.isReadPermission
            }
        } catch (failure: Exception) {
            throw SecurityException("FORMA could not verify access to the selected folder.", failure)
        }
        if (!hasReadGrant) {
            throw SecurityException("Folder access has expired. Choose the folder again.")
        }
        return queryDocument(context, documentUri)
    }

    private fun queryDocument(context: Context, documentUri: Uri): DocumentMetadata {
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        val cursor = context.contentResolver.query(documentUri, projection, null, null, null)
            ?: throw IllegalStateException("The document provider could not read this folder.")
        cursor.use { result ->
            if (!result.moveToFirst()) {
                throw IllegalStateException("The selected folder is no longer available.")
            }
            val idIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val documentId = if (idIndex >= 0 && !result.isNull(idIndex)) {
                result.getString(idIndex)
            } else {
                DocumentsContract.getDocumentId(documentUri)
            }
            val displayName = if (nameIndex >= 0 && !result.isNull(nameIndex)) {
                result.getString(nameIndex)
            } else {
                null
            }
            val mimeType = if (mimeIndex >= 0 && !result.isNull(mimeIndex)) {
                result.getString(mimeIndex)
            } else {
                null
            }
            val expectedDocumentId = DocumentsContract.getDocumentId(documentUri)
            if (!isSafeProviderMetadata(documentId, displayName, mimeType) ||
                documentId != expectedDocumentId
            ) {
                throw IllegalStateException("The document provider returned invalid or inconsistent folder metadata.")
            }
            return DocumentMetadata(documentId!!, displayName, mimeType.orEmpty())
        }
    }

    private fun validateTreeDocumentUri(
        context: Context,
        treeUri: Uri,
        documentUri: Uri,
        expectedDocumentId: String?
    ) {
        val value = documentUri.toString()
        require(value.isNotBlank() && value.length <= 8_192 &&
            value.none { Character.isISOControl(it) } &&
            documentUri.scheme.equals("content", ignoreCase = true) &&
            documentUri.authority == treeUri.authority &&
            DocumentsContract.isDocumentUri(context, documentUri)
        ) { "This item is not a valid document-provider document." }

        val rootId = DocumentsContract.getTreeDocumentId(treeUri)
        val documentTreeId = try {
            DocumentsContract.getTreeDocumentId(documentUri)
        } catch (failure: IllegalArgumentException) {
            throw IllegalArgumentException("This item is outside the selected folder.", failure)
        }
        require(documentTreeId == rootId) { "This item is outside the selected folder." }
        if (expectedDocumentId != null) {
            require(DocumentsContract.getDocumentId(documentUri) == expectedDocumentId) {
                "The document provider returned an inconsistent item identifier."
            }
        }
    }

    private fun requireTreeUri(uri: Uri) {
        val value = uri.toString()
        require(value.isNotBlank() && value.length <= 8_192 &&
            value.none { Character.isISOControl(it) } &&
            uri.scheme.equals("content", ignoreCase = true) &&
            !uri.authority.isNullOrBlank() &&
            DocumentsContract.isTreeUri(uri)
        ) { "Choose a folder using Android's folder picker." }
    }

    internal fun isSafeProviderMetadata(
        documentId: String?,
        displayName: String?,
        mimeType: String?
    ): Boolean {
        if (documentId.isNullOrBlank() || documentId.length > 4_096) return false
        if (documentId.any { Character.isISOControl(it) }) return false
        if (displayName != null && displayName.length > 255) return false
        if (displayName != null && displayName.any { Character.isISOControl(it) }) return false
        if (mimeType != null && mimeType.length > 255) return false
        if (mimeType != null && mimeType.any { Character.isISOControl(it) }) return false
        return true
    }

    internal fun validateName(rawName: String): String {
        val name = rawName.trim()
        require(name.isNotEmpty()) { "Enter a name." }
        require(name.length <= 128) { "Names must be 128 characters or fewer." }
        require(name != "." && name != "..") { "That name is not allowed." }
        require(name.none { it == '/' || it == '\\' || it.code < 0x20 }) {
            "Names cannot contain path separators or control characters."
        }
        return name
    }

    internal fun validateMoveTarget(
        sourceUri: String,
        targetParentUri: String,
        sourceIsDirectory: Boolean,
        targetIsDescendant: Boolean
    ) {
        if (sourceIsDirectory && (sourceUri == targetParentUri || targetIsDescendant)) {
            throw IllegalArgumentException("A folder cannot be moved inside itself or one of its descendants.")
        }
    }
}
