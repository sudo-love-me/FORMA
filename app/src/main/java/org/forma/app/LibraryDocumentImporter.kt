package org.forma.app

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.DocumentsContract
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.io.InputStream
import java.io.InterruptedIOException
import java.io.OutputStream
import java.security.MessageDigest

/**
 * Copies a user-selected source into a user-selected SAF destination.
 *
 * The source is never moved, modified or deleted. The destination becomes the
 * library reference only after a bounded copy and SHA-256 read-back verification.
 */
internal object LibraryDocumentImporter {
    const val MAX_SELECTED_DOCUMENTS = 10
    const val MAX_DOCUMENT_BYTES = 250L * 1024L * 1024L
    const val MAX_BATCH_BYTES = 500L * 1024L * 1024L
    private const val COPY_TIMEOUT_MILLIS = 5L * 60L * 1_000L
    const val METADATA_QUERY_TIMEOUT_MILLIS = 30L * 1_000L
    private const val BUFFER_SIZE = 8 * 1024
    private const val LOG_TAG = "FORMA_LIBRARY_IMPORT"
    private const val FALLBACK_NAME = "FORMA-imported-document"
    private const val FALLBACK_MIME_TYPE = "application/octet-stream"
    private const val HEX_CHARS = "0123456789abcdef"

    internal data class CopyDigest(val bytesCopied: Long, val sha256: String)
    internal data class LibraryDocumentCopyResult(
        val documents: List<RecentDocument>,
        val bytesCopied: Long
    )

    suspend fun destinationRequest(
        context: Context,
        sourceUri: Uri,
        initialDirectory: Uri?,
        maximumAllowedBytes: Long = MAX_DOCUMENT_BYTES
    ): FormaCreateDocumentRequest {
        return try {
            withTimeout(METADATA_QUERY_TIMEOUT_MILLIS) {
                runInterruptible(Dispatchers.IO) {
                    destinationRequestBlocking(
                        context,
                        sourceUri,
                        initialDirectory,
                        maximumAllowedBytes
                    )
                }
            }
        } catch (timeout: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            throw IOException("The selected document provider did not respond in time.", timeout)
        }
    }

    private fun destinationRequestBlocking(
        context: Context,
        sourceUri: Uri,
        initialDirectory: Uri?,
        maximumAllowedBytes: Long
    ): FormaCreateDocumentRequest {
        require(
            RecentDocumentStore.isValidDocumentUri(sourceUri.toString()) &&
                !DocumentsContract.isTreeUri(sourceUri)
        ) {
            "The selected source document is invalid."
        }
        require(maximumAllowedBytes in 1L..MAX_DOCUMENT_BYTES) {
            "The remaining import allowance is invalid."
        }
        val reportedSize = querySourceSize(context, sourceUri)
        if (reportedSize != null && reportedSize > maximumAllowedBytes) {
            throw IOException("The selected file exceeds the remaining import size allowance.")
        }
        val displayName = queryDisplayName(context, sourceUri)
        val mimeType = queryMimeType(context, sourceUri)
        return FormaCreateDocumentRequest(mimeType, displayName, initialDirectory)
    }

    suspend fun copyAndRemember(
        context: Context,
        sourceUri: Uri,
        destinationUri: Uri,
        maximumAllowedBytes: Long = MAX_DOCUMENT_BYTES
    ): LibraryDocumentCopyResult {
        require(maximumAllowedBytes in 1L..MAX_DOCUMENT_BYTES) {
            "The remaining import allowance is invalid."
        }
        return try {
            withTimeout(COPY_TIMEOUT_MILLIS) {
                runInterruptible(Dispatchers.IO) {
                    copyAndRememberBlocking(context, sourceUri, destinationUri, maximumAllowedBytes)
                }
            }
        } catch (timeout: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            throw IOException("The selected file could not be copied within the supported time limit.", timeout)
        }
    }

    internal fun copyBoundedStream(
        input: InputStream,
        output: OutputStream,
        maximumBytes: Long = MAX_DOCUMENT_BYTES
    ): CopyDigest {
        require(maximumBytes > 0L) { "The import size limit must be positive." }
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(BUFFER_SIZE)
        var total = 0L

        while (true) {
            if (Thread.currentThread().isInterrupted) {
                throw InterruptedIOException("The document copy was interrupted.")
            }

            val read = input.read(buffer)
            if (read < 0) break

            val count = if (read == 0) {
                val singleByte = input.read()
                if (singleByte < 0) break
                buffer[0] = singleByte.toByte()
                1
            } else {
                read
            }

            total = try {
                Math.addExact(total, count.toLong())
            } catch (overflow: ArithmeticException) {
                throw IOException("The selected file exceeds the supported size.", overflow)
            }
            if (total > maximumBytes) {
                throw IOException("The selected file exceeds the remaining import size allowance.")
            }

            digest.update(buffer, 0, count)
            output.write(buffer, 0, count)
        }

        output.flush()
        return CopyDigest(total, toHex(digest.digest()))
    }

    private fun copyAndRememberBlocking(
        context: Context,
        sourceUri: Uri,
        destinationUri: Uri,
        maximumAllowedBytes: Long
    ): LibraryDocumentCopyResult {
        if (!RecentDocumentStore.isValidDocumentUri(sourceUri.toString()) || DocumentsContract.isTreeUri(sourceUri)) {
            throw IOException("The selected source document is invalid.")
        }
        if (!isValidCreateDocumentResultUri(destinationUri)) {
            throw IOException("The selected destination is invalid.")
        }
        if (sourceUri == destinationUri) {
            throw IOException("The source and destination must be different.")
        }

        val resolver = context.contentResolver
        try {
            val reportedSize = querySourceSize(context, sourceUri)
            if (reportedSize != null && reportedSize > maximumAllowedBytes) {
                throw IOException("The selected file exceeds the remaining import size allowance.")
            }

            val copied = resolver.openInputStream(sourceUri)?.use { input ->
                resolver.openOutputStream(destinationUri, "wt")?.use { output ->
                    copyBoundedStream(input, output, maximumAllowedBytes)
                } ?: throw IOException("The selected destination could not be opened.")
            } ?: throw IOException("The selected source could not be opened.")

            val verified = resolver.openInputStream(destinationUri)?.use { input ->
                copyBoundedStream(input, DiscardingOutputStream, maximumAllowedBytes)
            } ?: throw IOException("The copied file could not be read back for verification.")

            if (
                copied.bytesCopied != verified.bytesCopied ||
                !MessageDigest.isEqual(
                    copied.sha256.toByteArray(Charsets.US_ASCII),
                    verified.sha256.toByteArray(Charsets.US_ASCII)
                )
            ) {
                throw IOException("The copied file did not pass read-back verification.")
            }

            val result = RecentDocumentStore.rememberSelected(context, listOf(destinationUri))
            if (result.importedCount != 1 || result.failedCount != 0) {
                throw IOException("The copied file could not be added to secure library storage.")
            }
            return LibraryDocumentCopyResult(result.documents, copied.bytesCopied)
        } catch (failure: Exception) {
            deleteIncompleteDestination(context, destinationUri)
            throw failure
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        val value = try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index) else null
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
        return sanitizeCreateDocumentTitle(value?.takeIf { it.isNotBlank() } ?: FALLBACK_NAME)
    }

    private fun queryMimeType(context: Context, uri: Uri): String {
        val value = try {
            context.contentResolver.getType(uri)
        } catch (_: Exception) {
            null
        }
        return value?.takeIf(::isValidCreateDocumentMimeType) ?: FALLBACK_MIME_TYPE
    }

    private fun querySourceSize(context: Context, uri: Uri): Long? {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (!cursor.moveToFirst()) null
                else {
                    val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (index < 0 || cursor.isNull(index)) null
                    else cursor.getLong(index).takeIf { it >= 0L }
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    internal fun discardUnusedDestination(context: Context, destinationUri: Uri) {
        if (isValidCreateDocumentResultUri(destinationUri)) {
            deleteIncompleteDestination(context, destinationUri)
        }
    }

    private fun deleteIncompleteDestination(context: Context, destinationUri: Uri) {
        try {
            val deleted = DocumentsContract.deleteDocument(context.contentResolver, destinationUri)
            if (!deleted) {
                Log.w(LOG_TAG, "event=partial_destination_cleanup_not_confirmed")
            }
        } catch (cleanupFailure: Exception) {
            Log.w(
                LOG_TAG,
                "event=partial_destination_cleanup_failed exception=${cleanupFailure.javaClass.simpleName}"
            )
        }
    }

    private fun toHex(bytes: ByteArray): String {
        val result = CharArray(bytes.size * 2)
        bytes.forEachIndexed { index, byte ->
            val value = byte.toInt() and 0xff
            result[index * 2] = HEX_CHARS[value ushr 4]
            result[index * 2 + 1] = HEX_CHARS[value and 0x0f]
        }
        return String(result)
    }

    private object DiscardingOutputStream : OutputStream() {
        override fun write(value: Int) = Unit
        override fun write(buffer: ByteArray, offset: Int, length: Int) = Unit
    }
}
