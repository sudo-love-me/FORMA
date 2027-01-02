package org.forma.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalFormaDefaultOutputDirectory = staticCompositionLocalOf<Uri?> { null }
internal typealias FormaDefaultOutputContinuation = (Uri?) -> Unit
internal typealias FormaDefaultOutputPromptRequest = (FormaDefaultOutputContinuation) -> Boolean
internal val LocalFormaRequestDefaultOutputDirectory = staticCompositionLocalOf<FormaDefaultOutputPromptRequest?> { null }

private val createDocumentMimeTypePattern =
    Regex("[A-Za-z0-9!#&^_.+-]+/[A-Za-z0-9!#&^_.+-]+")

internal fun isValidCreateDocumentMimeType(value: String): Boolean =
    value.length in 1..128 && createDocumentMimeTypePattern.matches(value)

internal fun missingPersistableGrantFlags(existingFlags: Int, requiredFlags: Int): Int =
    requiredFlags and existingFlags.inv()

internal fun shouldPromptForDefaultOutputDirectory(
    defaultDirectoryStateLoaded: Boolean,
    hasDefaultDirectory: Boolean,
    hasStoredReference: Boolean,
    canSafelyModifyStoredReference: Boolean,
    firstExportPromptHandled: Boolean,
    revokedReferencePromptHandled: Boolean
): Boolean = defaultDirectoryStateLoaded &&
    !hasDefaultDirectory &&
    canSafelyModifyStoredReference &&
    if (hasStoredReference) !revokedReferencePromptHandled else !firstExportPromptHandled

internal fun canModifyStoredDefaultOutputReference(
    hasStoredReference: Boolean,
    encryptedUriReadable: Boolean
): Boolean = !hasStoredReference || encryptedUriReadable

internal fun <T> shouldDeferCreateDocumentLaunch(
    hasDefaultDirectory: Boolean,
    requestDefaultOutputDirectory: (((T?) -> Unit) -> Boolean)?,
    continuation: (T?) -> Unit
): Boolean =
    !hasDefaultDirectory && requestDefaultOutputDirectory?.invoke(continuation) == true

internal fun launchFormaCreateDocument(
    launcher: androidx.activity.result.ActivityResultLauncher<FormaCreateDocumentRequest>,
    request: FormaCreateDocumentRequest,
    defaultOutputDirectory: Uri?,
    requestDefaultOutputDirectory: FormaDefaultOutputPromptRequest?
) {
    val continuation: FormaDefaultOutputContinuation = { selectedDirectory ->
        launcher.launch(request.copy(initialDirectory = selectedDirectory))
    }
    if (shouldDeferCreateDocumentLaunch(defaultOutputDirectory != null, requestDefaultOutputDirectory, continuation)) {
        return
    }
    continuation(defaultOutputDirectory)
}

internal data class FormaCreateDocumentRequest(
    val mimeType: String,
    val fileName: String,
    val initialDirectory: Uri?
)

/**
 * Opens Android's directory picker at the remembered folder when the persisted grant is valid.
 * The picker still requires the user to select and confirm the destination directory.
 */
internal class FormaOpenDocumentTreeContract :
    ActivityResultContract<Uri?, Uri?>() {

    override fun createIntent(context: Context, input: Uri?): Intent =
        Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
            )
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                input != null &&
                DefaultOutputDirectoryStore.hasReadWriteGrant(context, input)
            ) {
                putExtra(DocumentsContract.EXTRA_INITIAL_URI, input)
            }
        }

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? {
        if (resultCode != Activity.RESULT_OK) return null
        return intent?.data?.takeIf { DefaultOutputDirectoryStore.isValidTreeUri(it) }
    }
}

/**
 * Uses Android's create-document picker while asking it to start in FORMA's optional
 * user-selected output folder. The user still confirms the filename and destination.
 * If the saved SAF grant is no longer valid, the picker opens without an initial URI.
 */
internal class FormaCreateDocumentContract :
    ActivityResultContract<FormaCreateDocumentRequest, Uri?>() {

    override fun createIntent(context: Context, input: FormaCreateDocumentRequest): Intent {
        val mimeType = input.mimeType
        require(isValidCreateDocumentMimeType(mimeType)) {
            "The requested document type is invalid."
        }

        return Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mimeType
            putExtra(Intent.EXTRA_TITLE, sanitizeCreateDocumentTitle(input.fileName))
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            )

            val directory = input.initialDirectory
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                directory != null &&
                DefaultOutputDirectoryStore.hasReadWriteGrant(context, directory)
            ) {
                putExtra(DocumentsContract.EXTRA_INITIAL_URI, directory)
            }
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? {
        if (resultCode != Activity.RESULT_OK) return null
        return intent?.data?.takeIf(::isValidCreateDocumentResultUri)
    }
}

internal fun isValidCreateDocumentResultUri(uri: Uri): Boolean {
    // A provider result must identify a document path, not just a content authority.
    val value = uri.toString()
    if (value.isBlank() || value.length > 8_192 || value.any { Character.isISOControl(it) }) {
        return false
    }
    return uri.scheme.equals("content", ignoreCase = true) &&
        !uri.authority.isNullOrBlank() &&
        !uri.path.isNullOrBlank() &&
        !DocumentsContract.isTreeUri(uri)
}

internal fun sanitizeCreateDocumentTitle(value: String): String {
    val sanitized = StringBuilder(minOf(value.length, 255))
    val scanLimit = minOf(value.length, 1_024)
    var index = 0
    while (index < scanLimit && sanitized.length < 255) {
        val character = value[index]
        when {
            Character.isHighSurrogate(character) -> {
                if (index + 1 < scanLimit && Character.isLowSurrogate(value[index + 1])) {
                    if (sanitized.length + 2 > 255) break
                    sanitized.append(character)
                    sanitized.append(value[index + 1])
                    index += 2
                } else {
                    // Drop an unpaired high surrogate rather than pass malformed UTF-16 to a provider.
                    index += 1
                }
            }
            Character.isLowSurrogate(character) -> {
                // Drop an unpaired low surrogate.
                index += 1
            }
            else -> {
                when {
                    Character.isISOControl(character) -> Unit
                    character == '/' || character == '\\' -> sanitized.append('_')
                    else -> sanitized.append(character)
                }
                index += 1
            }
        }
    }
    val result = sanitized.toString().trim()
    return result.ifBlank { "FORMA-document" }
}

/**
 * Stores the user's default output folder URI encrypted with the existing hardware-backed
 * Android Keystore metadata key. SAF remains the authority for the persisted read/write grant.
 */
internal object DefaultOutputDirectoryStore {
    private const val preferencesName = "forma_default_output"
    private const val encryptedUriKey = "default_output_tree_encrypted_v1"
    private const val encryptionPurpose = "default_output_tree_uri_v1"
    private val requiredGrantFlags =
        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

    private fun preferences(context: Context) =
        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    fun load(context: Context): Uri? {
        val uri = decryptStoredUri(context) ?: return null
        return uri.takeIf { hasReadWriteGrant(context, it) }
    }

    fun save(context: Context, uri: Uri): Boolean {
        if (!isValidTreeUri(uri)) return false

        val resolver = context.contentResolver
        val hasPreviousReference = hasStoredReference(context)
        val previousUri = decryptStoredUri(context)
        if (hasPreviousReference && previousUri == null) {
            // Do not overwrite an encrypted reference that cannot be safely identified.
            return false
        }

        val existing = try {
            resolver.persistedUriPermissions.firstOrNull { it.uri == uri }
        } catch (_: Exception) {
            return false
        }
        val existingFlags =
            (if (existing?.isReadPermission == true) Intent.FLAG_GRANT_READ_URI_PERMISSION else 0) or
                (if (existing?.isWritePermission == true) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0)
        val newlyAcquiredFlags = missingPersistableGrantFlags(existingFlags, requiredGrantFlags)

        if (newlyAcquiredFlags != 0) {
            try {
                resolver.takePersistableUriPermission(uri, newlyAcquiredFlags)
            } catch (_: SecurityException) {
                releaseAddedFlags(context, uri, newlyAcquiredFlags)
                return false
            } catch (_: IllegalArgumentException) {
                releaseAddedFlags(context, uri, newlyAcquiredFlags)
                return false
            } catch (failure: RuntimeException) {
                logFormaFileFailure("FORMA_SAF", "Persist default output grant", failure)
                releaseAddedFlags(context, uri, newlyAcquiredFlags)
                return false
            }
        }

        if (!hasReadWriteGrant(context, uri)) {
            releaseAddedFlags(context, uri, newlyAcquiredFlags)
            return false
        }

        val encrypted = try {
            RecentDocumentCrypto.encrypt(uri.toString(), encryptionPurpose)
        } catch (_: Exception) {
            releaseAddedFlags(context, uri, newlyAcquiredFlags)
            return false
        }
        if (encrypted.isBlank() || encrypted.length > 16_384) {
            releaseAddedFlags(context, uri, newlyAcquiredFlags)
            return false
        }

        val stored = try {
            preferences(context).edit().putString(encryptedUriKey, encrypted).commit()
        } catch (_: Exception) {
            false
        }
        if (!stored) {
            releaseAddedFlags(context, uri, newlyAcquiredFlags)
            return false
        }

        if (previousUri != null && previousUri != uri) {
            try {
                SafTreeStore.releaseTreeGrantIfUnused(context, previousUri)
            } catch (_: Exception) {
                // Keep the old grant if reference cleanup cannot be verified.
            }
        }
        return true
    }

    fun clear(context: Context): Boolean {
        if (!hasStoredReference(context)) return true
        val uri = decryptStoredUri(context)
            ?: return false // Preserve the reference and grant if its encrypted URI cannot be identified.
        val removed = try {
            preferences(context).edit().remove(encryptedUriKey).commit()
        } catch (_: Exception) {
            false
        }
        if (!removed) return false

        try {
            SafTreeStore.releaseTreeGrantIfUnused(context, uri)
        } catch (_: Exception) {
            // The setting is cleared; retain any grant whose remaining references are uncertain.
        }
        return true
    }

    fun hasReadWriteGrant(context: Context, uri: Uri): Boolean {
        if (!isValidTreeUri(uri)) return false
        return try {
            context.contentResolver.persistedUriPermissions.any {
                it.uri == uri && it.isReadPermission && it.isWritePermission
            }
        } catch (_: Exception) {
            false
        }
    }

    fun hasStoredReference(context: Context): Boolean = try {
        preferences(context).contains(encryptedUriKey)
    } catch (_: Exception) {
        true
    }

    /**
     * Whether a stored reference can be safely replaced or cleared. An unreadable encrypted
     * reference must remain untouched because its SAF grant cannot be identified for cleanup.
     */
    fun canSafelyModifyStoredReference(context: Context): Boolean =
        canModifyStoredDefaultOutputReference(
            hasStoredReference = hasStoredReference(context),
            encryptedUriReadable = decryptStoredUri(context) != null
        )

    internal fun referencesTree(context: Context, uri: Uri): Boolean {
        val encrypted = try {
            preferences(context).getString(encryptedUriKey, null)
        } catch (_: Exception) {
            return true
        } ?: return false
        val storedUri = try {
            Uri.parse(RecentDocumentCrypto.decrypt(encrypted, encryptionPurpose))
        } catch (_: Exception) {
            // Preserve SAF grants while an encrypted reference exists but cannot be decrypted.
            return true
        }
        return storedUri == uri
    }

    private fun decryptStoredUri(context: Context): Uri? {
        val encrypted = try {
            preferences(context).getString(encryptedUriKey, null)
        } catch (_: Exception) {
            return null
        } ?: return null
        val uri = try {
            Uri.parse(RecentDocumentCrypto.decrypt(encrypted, encryptionPurpose))
        } catch (_: Exception) {
            return null
        }
        return uri.takeIf(::isValidTreeUri)
    }

    internal fun isValidTreeUri(uri: Uri): Boolean {
        val value = uri.toString()
        if (value.isBlank() || value.length > 8_192 || value.any { Character.isISOControl(it) }) {
            return false
        }
        return uri.scheme.equals("content", ignoreCase = true) &&
            !uri.authority.isNullOrBlank() &&
            DocumentsContract.isTreeUri(uri)
    }

    private fun releaseAddedFlags(context: Context, uri: Uri, flags: Int) {
        if (flags == 0) return
        try {
            context.contentResolver.releasePersistableUriPermission(uri, flags)
        } catch (_: SecurityException) {
            // Android or the document provider may already have revoked the grant.
        } catch (_: IllegalArgumentException) {
            // The provider may no longer recognize the URI.
        } catch (failure: RuntimeException) {
            logFormaFileFailure("FORMA_SAF", "Release default output grant", failure)
        }
    }
}
