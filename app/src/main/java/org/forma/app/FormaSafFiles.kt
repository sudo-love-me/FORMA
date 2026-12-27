package org.forma.app

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile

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

    fun listChildren(context: Context, directoryUri: Uri): List<FormaSafEntry> {
        requireTreeUri(directoryUri)
        val directory = DocumentFile.fromTreeUri(context, directoryUri)
            ?: throw IllegalArgumentException("This folder is not an accessible document-provider folder.")
        if (!directory.isDirectory || !directory.canRead()) {
            throw SecurityException("FORMA cannot read this folder. Choose it again or select another folder.")
        }

        val documentId = DocumentsContract.getDocumentId(directory.uri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(directory.uri, documentId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            DocumentsContract.Document.COLUMN_FLAGS
        )
        val entries = ArrayList<FormaSafEntry>()
        val seenDocumentIds = HashSet<String>()

        val cursor = context.contentResolver.query(childrenUri, projection, null, null, null)
            ?: throw IllegalStateException("The document provider could not list this folder.")
        cursor.use { result ->
            val idIndex = result.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIndex = result.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIndex = result.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
            val modifiedIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            val flagsIndex = result.getColumnIndex(DocumentsContract.Document.COLUMN_FLAGS)

            while (result.moveToNext()) {
                if (entries.size >= MAX_CHILDREN_PER_FOLDER) {
                    throw IllegalStateException(
                        "This folder contains more than $MAX_CHILDREN_PER_FOLDER items. Open a subfolder or narrow the folder."
                    )
                }

                val childDocumentId = result.getString(idIndex)
                val rawName = result.getString(nameIndex)
                val rawMimeType = result.getString(mimeIndex)
                if (!isSafeProviderMetadata(childDocumentId, rawName, rawMimeType)) {
                    throw IllegalStateException("The document provider returned invalid or oversized item metadata.")
                }
                val safeDocumentId = childDocumentId!!
                if (!seenDocumentIds.add(safeDocumentId)) {
                    throw IllegalStateException("The document provider returned a duplicate item identifier.")
                }

                val name = rawName?.takeIf { it.isNotBlank() } ?: "Untitled"
                val mimeType = rawMimeType.orEmpty()
                val isDirectory = mimeType == DocumentsContract.Document.MIME_TYPE_DIR
                val flags = if (flagsIndex >= 0 && !result.isNull(flagsIndex)) result.getInt(flagsIndex) else 0
                val writableFlags = DocumentsContract.Document.FLAG_SUPPORTS_WRITE or
                    DocumentsContract.Document.FLAG_SUPPORTS_DELETE or
                    DocumentsContract.Document.FLAG_SUPPORTS_RENAME or
                    DocumentsContract.Document.FLAG_DIR_SUPPORTS_CREATE
                val canWrite = flags and writableFlags != 0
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

                entries += FormaSafEntry(
                    uri = DocumentsContract.buildDocumentUriUsingTree(directory.uri, safeDocumentId),
                    name = name,
                    mimeType = mimeType,
                    isDirectory = isDirectory,
                    sizeBytes = sizeBytes,
                    modifiedAt = modifiedAt,
                    canRead = true,
                    canWrite = canWrite
                )
            }
        }

        return entries.sortedWith(
            compareByDescending<FormaSafEntry> { it.isDirectory }.thenBy { it.name.lowercase() }
        )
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

    fun createFolder(context: Context, parentUri: Uri, rawName: String): Uri {
        val name = validateName(rawName)
        val parent = requireWritableDirectory(context, parentUri)
        require(parent.findFile(name) == null) { "A file or folder with that name already exists." }
        return (parent.createDirectory(name)
            ?: throw IllegalStateException("The document provider could not create this folder.")).uri
    }

    fun rename(context: Context, uri: Uri, rawName: String) {
        val name = validateName(rawName)
        val item = requireDocument(context, uri)
        if (!item.canWrite()) throw SecurityException("The provider does not allow renaming this item.")
        if (!item.renameTo(name)) throw IllegalStateException("The provider could not rename this item.")
    }

    fun delete(context: Context, uri: Uri) {
        val item = requireDocument(context, uri)
        if (!item.canWrite()) throw SecurityException("The provider does not allow deleting this item.")
        if (!item.delete()) throw IllegalStateException("The provider could not delete this item.")
    }

    fun copyToFolder(context: Context, sourceUri: Uri, targetFolderUri: Uri): Uri {
        val source = requireDocument(context, sourceUri)
        val target = requireWritableDirectory(context, targetFolderUri)
        if (source.isDirectory) throw IllegalArgumentException("Folder copying is not supported yet.")
        if (!source.canRead()) throw SecurityException("FORMA cannot read the source file.")
        return DocumentsContract.copyDocument(context.contentResolver, source.uri, target.uri)
            ?: throw IllegalStateException("This provider does not support copying.")
    }

    fun moveToFolder(
        context: Context,
        sourceUri: Uri,
        sourceParentUri: Uri,
        targetParentUri: Uri
    ) {
        val source = requireDocument(context, sourceUri)
        val sourceParent = requireWritableDirectory(context, sourceParentUri)
        val targetParent = requireWritableDirectory(context, targetParentUri)
        if (source.isDirectory) {
            val targetIsDescendant = try {
                DocumentsContract.isChildDocument(
                    context.contentResolver,
                    source.uri,
                    targetParent.uri
                )
            } catch (failure: Exception) {
                throw IllegalStateException(
                    "FORMA could not verify that the destination is outside the source folder.",
                    failure
                )
            }
            validateMoveTarget(source.uri.toString(), targetParent.uri.toString(), true, targetIsDescendant)
        }
        if (sourceParent.uri == targetParent.uri) return
        DocumentsContract.moveDocument(
            context.contentResolver,
            source.uri,
            sourceParent.uri,
            targetParent.uri
        ) ?: throw IllegalStateException("This provider does not support moving.")
    }

    private fun requireTreeUri(uri: Uri) {
        require(uri.scheme.equals("content", ignoreCase = true) && !uri.authority.isNullOrBlank()) {
            "This folder is not a valid document-provider URI."
        }
        require(DocumentsContract.isTreeUri(uri)) {
            "Choose a folder using Android's folder picker."
        }
    }

    private fun requireDocument(context: Context, uri: Uri): DocumentFile {
        if (!DocumentsContract.isDocumentUri(context, uri)) {
            throw IllegalArgumentException("This item is not a valid document-provider document.")
        }
        return DocumentFile.fromSingleUri(context, uri)
            ?: throw IllegalArgumentException("This item is no longer available.")
    }

    private fun requireWritableDirectory(context: Context, uri: Uri): DocumentFile {
        requireTreeUri(uri)
        val directory = DocumentFile.fromTreeUri(context, uri)
            ?: throw IllegalArgumentException("This folder is no longer available.")
        if (!directory.isDirectory || !directory.canWrite()) {
            throw SecurityException("The provider does not allow changes in this folder.")
        }
        return directory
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

    internal fun validateName(rawName: String): String {
        val name = rawName.trim()
        require(name.isNotEmpty()) { "Enter a name." }
        require(name.length <= 128) { "Names must be 128 characters or fewer." }
        require(name != "." && name != "..") { "That name is not allowed." }
        require(name.none { it == '/' || it.code == 92 || it.code < 0x20 }) {
            "Names cannot contain path separators or control characters."
        }
        return name
    }
}
