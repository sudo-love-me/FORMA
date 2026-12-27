package org.forma.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract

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
        val encrypted = preferences(context).getString(encryptedTreeUriKey, null) ?: return null
        val uri = try {
            Uri.parse(RecentDocumentCrypto.decrypt(encrypted, encryptionPurpose))
        } catch (_: Exception) {
            // Keep encrypted state intact if the Keystore is temporarily unavailable.
            return null
        }
        if (!isValidTreeUri(uri)) return null
        val hasReadGrant = context.contentResolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission
        }
        return uri.takeIf { hasReadGrant }
    }

    fun save(context: Context, uri: Uri): Boolean {
        if (!isValidTreeUri(uri)) return false
        val resolver = context.contentResolver
        val alreadyPersisted = resolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission
        }
        var acquiredNewGrant = false

        if (!alreadyPersisted) {
            try {
                resolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                acquiredNewGrant = true
            } catch (_: SecurityException) {
                try {
                    resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    acquiredNewGrant = true
                } catch (_: SecurityException) {
                    return false
                } catch (_: IllegalArgumentException) {
                    return false
                }
            } catch (_: IllegalArgumentException) {
                return false
            }
        }

        val encrypted = try {
            RecentDocumentCrypto.encrypt(uri.toString(), encryptionPurpose)
        } catch (_: Exception) {
            if (acquiredNewGrant) releaseGrant(context, uri)
            return false
        }

        val saved = try {
            preferences(context).edit().putString(encryptedTreeUriKey, encrypted).commit()
        } catch (_: Exception) {
            false
        }
        if (!saved && acquiredNewGrant) releaseGrant(context, uri)
        return saved
    }

    fun clear(context: Context): Boolean {
        val prefs = preferences(context)
        val encrypted = prefs.getString(encryptedTreeUriKey, null) ?: return true
        val uri = try {
            Uri.parse(RecentDocumentCrypto.decrypt(encrypted, encryptionPurpose))
        } catch (_: Exception) {
            // Do not clear the only encrypted reference if secure storage is unavailable.
            return false
        }
        val removed = try {
            prefs.edit().remove(encryptedTreeUriKey).commit()
        } catch (_: Exception) {
            false
        }
        if (!removed) return false
        if (isValidTreeUri(uri)) releaseGrant(context, uri)
        return true
    }

    private fun isValidTreeUri(uri: Uri): Boolean =
        uri.scheme.equals("content", ignoreCase = true) &&
            !uri.authority.isNullOrBlank() &&
            DocumentsContract.isTreeUri(uri)

    private fun releaseGrant(context: Context, uri: Uri) {
        val permission = context.contentResolver.persistedUriPermissions.firstOrNull { it.uri == uri }
            ?: return
        val flags = (if (permission.isReadPermission) Intent.FLAG_GRANT_READ_URI_PERMISSION else 0) or
            (if (permission.isWritePermission) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0)
        if (flags == 0) return
        try {
            context.contentResolver.releasePersistableUriPermission(uri, flags)
        } catch (_: SecurityException) {
            // Permission may already have been revoked by Android or the provider.
        } catch (_: IllegalArgumentException) {
            // Provider no longer recognizes the persisted grant.
        }
    }
}
