package org.forma.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract

internal fun canReplaceStoredSafTreeReference(hasStoredReference: Boolean, previousUriAvailable: Boolean): Boolean =
    !hasStoredReference || previousUriAvailable

/** Unknown encrypted references must conservatively retain the SAF read grant. */
internal fun shouldKeepSafTreeReadGrant(
    browserReference: Boolean?,
    recentDocumentReference: Boolean?,
    collectionReference: Boolean?
): Boolean =
    browserReference != false ||
        recentDocumentReference != false ||
        collectionReference != false

/**
 * Persists the user-selected SAF tree URI using the app's hardware-backed encrypted metadata key.
 * The actual document permission remains managed by Android's Storage Access Framework.
 */
internal object SafTreeStore {
    private const val preferencesName = "forma_saf_tree"
    private const val encryptedTreeUriKey = "selected_tree_encrypted_v1"
    private const val encryptionPurpose = "selected_saf_tree_uri_v1"

    private fun preferences(context: Context) =
        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    fun load(context: Context): Uri? {
        val uri = decryptStoredTreeUri(context) ?: return null
        val hasReadGrant = try {
            context.contentResolver.persistedUriPermissions.any {
                it.uri == uri && it.isReadPermission
            }
        } catch (_: Exception) {
            return null
        }
        return uri.takeIf { hasReadGrant }
    }

    private fun decryptStoredTreeUri(context: Context): Uri? {
        val encrypted = try {
            preferences(context).getString(encryptedTreeUriKey, null)
        } catch (_: Exception) {
            return null
        } ?: return null
        val uri = try {
            Uri.parse(RecentDocumentCrypto.decrypt(encrypted, encryptionPurpose))
        } catch (_: Exception) {
            // Keep encrypted state intact if the Keystore is temporarily unavailable.
            return null
        }
        return uri.takeIf(::isValidTreeUri)
    }

    fun save(context: Context, uri: Uri): Boolean {
        if (!isValidTreeUri(uri)) return false
        val hasPreviousReference = try {
            preferences(context).contains(encryptedTreeUriKey)
        } catch (_: Exception) {
            return false
        }
        val previousUri = decryptStoredTreeUri(context)
        if (!canReplaceStoredSafTreeReference(hasPreviousReference, previousUri != null)) {
            // Preserve an encrypted reference and its SAF grant when the URI cannot be identified.
            return false
        }

        val resolver = context.contentResolver
        val existingPermission = try {
            resolver.persistedUriPermissions.firstOrNull { it.uri == uri }
        } catch (_: Exception) {
            return false
        }
        val alreadyPersisted = existingPermission?.isReadPermission == true
        if (
            existingPermission?.isWritePermission == true &&
            !DefaultOutputDirectoryStore.referencesTree(context, uri)
        ) {
            // Keep the in-app browser read-only unless the same tree is also the
            // explicitly selected default output folder.
            try {
                resolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            } catch (_: SecurityException) {
                return false
            } catch (_: IllegalArgumentException) {
                return false
            } catch (failure: RuntimeException) {
                logFormaFileFailure("FORMA_SAF", "Release unneeded write grant", failure)
                return false
            }
        }
        var acquiredNewGrant = false

        if (!alreadyPersisted) {
            // The browser itself only needs read access. A separate, explicit default-output
            // setting may retain a write grant for this same tree.
            try {
                resolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                acquiredNewGrant = true
            } catch (_: SecurityException) {
                return false
            } catch (_: IllegalArgumentException) {
                return false
            } catch (failure: RuntimeException) {
                logFormaFileFailure("FORMA_SAF", "Persist selected tree grant", failure)
                releaseNewlyAcquiredReadGrant(context, uri)
                return false
            }
        }

        val encrypted = try {
            RecentDocumentCrypto.encrypt(uri.toString(), encryptionPurpose)
        } catch (_: Exception) {
            if (acquiredNewGrant) releaseNewlyAcquiredReadGrant(context, uri)
            return false
        }

        val saved = try {
            preferences(context).edit().putString(encryptedTreeUriKey, encrypted).commit()
        } catch (_: Exception) {
            false
        }
        if (!saved && acquiredNewGrant) releaseNewlyAcquiredReadGrant(context, uri)
        if (saved && previousUri != null && previousUri != uri) {
            try {
                releaseTreeGrantIfUnused(context, previousUri)
            } catch (_: Exception) {
                // Preserve the old grant if reference cleanup cannot be verified.
            }
        }
        return saved
    }

    fun clear(context: Context): Boolean {
        val prefs = try {
            preferences(context)
        } catch (_: Exception) {
            return false
        }
        val encrypted = try {
            prefs.getString(encryptedTreeUriKey, null)
        } catch (_: Exception) {
            return false
        } ?: return true
        val uri = decryptStoredTreeUri(context)
            ?: return false // Do not clear the only encrypted reference if secure storage is unavailable.
        val removed = try {
            prefs.edit().remove(encryptedTreeUriKey).commit()
        } catch (_: Exception) {
            false
        }
        if (!removed) return false
        if (isValidTreeUri(uri)) {
            try {
                releaseTreeGrantIfUnused(context, uri)
            } catch (_: Exception) {
                // The setting is cleared; retain any grant whose remaining references are uncertain.
            }
        }
        return true
    }

    internal fun releaseTreeGrantIfUnused(context: Context, documentUri: Uri) {
        val authority = documentUri.authority ?: return
        if (!documentUri.scheme.equals("content", ignoreCase = true)) return
        // Recent files and collections store child document URIs, not only the tree URI.
        // Both URI forms carry the original tree ID in the SAF URI path.
        val treeUri = try {
            val treeDocumentId = DocumentsContract.getTreeDocumentId(documentUri)
            DocumentsContract.buildTreeDocumentUri(authority, treeDocumentId)
        } catch (_: IllegalArgumentException) {
            // Ordinary single-document URIs have no tree grant to release.
            return
        }
        val defaultOutputReference =
            DefaultOutputDirectoryStore.referencesTree(context, treeUri)
        if (defaultOutputReference) return

        // Distinguish an absent browser reference from an encrypted reference that
        // cannot currently be read. Unknown state must retain the read grant.
        val browserReference: Boolean? = try {
            val prefs = preferences(context)
            if (!prefs.contains(encryptedTreeUriKey)) {
                false
            } else {
                val encrypted = prefs.getString(encryptedTreeUriKey, null)
                val storedUri = encrypted?.let { value ->
                    try {
                        Uri.parse(RecentDocumentCrypto.decrypt(value, encryptionPurpose))
                    } catch (_: Exception) {
                        null
                    }
                }
                if (storedUri == null || !isValidTreeUri(storedUri)) null
                else storedUri == treeUri
            }
        } catch (_: Exception) {
            null
        }
        val recentDocumentReference =
            RecentDocumentStore.hasReferencesToTree(context, treeUri)
        val collectionReference =
            FormaCollectionStore.hasReferencesToTree(context, treeUri)

        if (shouldKeepSafTreeReadGrant(
                browserReference,
                recentDocumentReference,
                collectionReference
            )
        ) {
            // These remaining features need read access only. Do not retain the
            // default-output write grant after its explicit setting is removed.
            releaseWriteGrant(context, treeUri)
            return
        }
        releaseGrant(context, treeUri)
    }

    private fun isValidTreeUri(uri: Uri): Boolean {
        val value = uri.toString()
        if (value.isBlank() || value.length > 8_192 || value.any { Character.isISOControl(it) }) {
            return false
        }
        return uri.scheme.equals("content", ignoreCase = true) &&
            !uri.authority.isNullOrBlank() &&
            DocumentsContract.isTreeUri(uri)
    }

    private fun releaseWriteGrant(context: Context, uri: Uri) {
        val permission = try {
            context.contentResolver.persistedUriPermissions.firstOrNull { it.uri == uri }
        } catch (_: Exception) {
            return
        } ?: return
        if (!permission.isWritePermission) return
        try {
            context.contentResolver.releasePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Android may already have revoked the write grant.
        } catch (_: IllegalArgumentException) {
            // The provider may no longer recognize the URI.
        } catch (failure: RuntimeException) {
            logFormaFileFailure("FORMA_SAF", "Release tree write grant", failure)
        }
    }

    private fun releaseNewlyAcquiredReadGrant(context: Context, uri: Uri) {
        val permission = try {
            context.contentResolver.persistedUriPermissions.firstOrNull { it.uri == uri }
        } catch (_: Exception) {
            return
        } ?: return
        if (!permission.isReadPermission) return
        try {
            // Only roll back the read flag acquired by SafTreeStore. A pre-existing
            // write flag may belong to DefaultOutputDirectoryStore and must be preserved.
            context.contentResolver.releasePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Permission may already have been revoked by Android or the provider.
        } catch (_: IllegalArgumentException) {
            // Provider no longer recognizes the persisted grant.
        } catch (failure: RuntimeException) {
            logFormaFileFailure("FORMA_SAF", "Release newly acquired tree read grant", failure)
        }
    }
}
