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
    fun listChildren(context: Context, directoryUri: Uri): List<FormaSafEntry> {
        val directory = DocumentFile.fromTreeUri(context, directoryUri)
            ?: throw IllegalArgumentException("This folder is not an accessible document-provider folder.")
        if (!directory.isDirectory || !directory.canRead()) {
            throw SecurityException("FORMA cannot read this folder. Choose it again or select another folder.")
        }
        return directory.listFiles().map { file ->
            FormaSafEntry(
                uri = file.uri,
                name = file.name?.takeIf { it.isNotBlank() } ?: "Untitled",
                mimeType = file.type.orEmpty(),
                isDirectory = file.isDirectory,
                sizeBytes = if (file.isFile) file.length().coerceAtLeast(0L) else 0L,
                modifiedAt = file.lastModified().coerceAtLeast(0L),
                canRead = file.canRead(),
                canWrite = file.canWrite()
            )
        }.sortedWith(compareByDescending<FormaSafEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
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
        val item = DocumentFile.fromTreeUri(context, uri)
            ?: throw IllegalArgumentException("This item is no longer available.")
        if (!item.canWrite()) throw SecurityException("The provider does not allow renaming this item.")
        if (!item.renameTo(name)) throw IllegalStateException("The provider could not rename this item.")
    }

    fun delete(context: Context, uri: Uri) {
        val item = DocumentFile.fromTreeUri(context, uri)
            ?: throw IllegalArgumentException("This item is no longer available.")
        if (!item.canWrite()) throw SecurityException("The provider does not allow deleting this item.")
        if (!item.delete()) throw IllegalStateException("The provider could not delete this item.")
    }

    fun copyToFolder(context: Context, sourceUri: Uri, targetFolderUri: Uri): Uri {
        val source = DocumentFile.fromTreeUri(context, sourceUri)
            ?: throw IllegalArgumentException("The source item is no longer available.")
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
        val source = DocumentFile.fromTreeUri(context, sourceUri)
            ?: throw IllegalArgumentException("The source item is no longer available.")
        val sourceParent = requireWritableDirectory(context, sourceParentUri)
        val targetParent = requireWritableDirectory(context, targetParentUri)
        if (source.isDirectory && targetParent.uri == source.uri) {
            throw IllegalArgumentException("A folder cannot be moved inside itself.")
        }
        if (sourceParent.uri == targetParent.uri) return
        DocumentsContract.moveDocument(
            context.contentResolver,
            source.uri,
            sourceParent.uri,
            targetParent.uri
        ) ?: throw IllegalStateException("This provider does not support moving.")
    }

    private fun requireWritableDirectory(context: Context, uri: Uri): DocumentFile {
        val directory = DocumentFile.fromTreeUri(context, uri)
            ?: throw IllegalArgumentException("This folder is no longer available.")
        if (!directory.isDirectory || !directory.canWrite()) {
            throw SecurityException("The provider does not allow changes in this folder.")
        }
        return directory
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
