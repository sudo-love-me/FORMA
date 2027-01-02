package org.forma.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.KeyInfo
import android.util.Base64
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import org.json.JSONArray
import org.json.JSONObject
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.CipherInputStream
import javax.crypto.CipherOutputStream
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec

data class RecentDocument(
    val uri: String,
    val displayName: String
) {
    fun hasPersistedReadAccess(persistedReadUris: Set<String>): Boolean =
        uri.isNotBlank() && uri in persistedReadUris
}

internal data class RecentDocumentImportResult(
    val documents: List<RecentDocument>,
    val importedCount: Int,
    val failedCount: Int
)

internal fun documentImportStatusMessage(importedCount: Int, failedCount: Int): String? {
    require(importedCount >= 0 && failedCount >= 0) {
        "Document import counts cannot be negative."
    }
    return when {
        importedCount == 0 && failedCount == 0 -> null
        importedCount > 0 && failedCount == 0 -> null
        importedCount > 0 ->
            "$importedCount file(s) added. $failedCount could not be added. Check file access and secure storage, then retry."
        else ->
            "No files were added. Check the selected file access and secure storage, then try again."
    }
}

internal fun shouldReleaseNewlyAcquiredDocumentGrant(
    newlyAcquired: Boolean,
    recentReference: Boolean?,
    collectionReference: Boolean?
): Boolean = newlyAcquired && recentReference == false && collectionReference == false

/**
 * Encrypts document identifiers and names with an AES-256-GCM key held by Android Keystore.
 * The key is non-exportable. Ciphertext is authenticated with a purpose-specific AAD value.
 */
internal object RecentDocumentCrypto {
    private const val keyAlias = "forma_app_data_aes_gcm_v1"
    private const val transformation = "AES/GCM/NoPadding"
    private const val tagLengthBits = 128
    private const val ivLengthBytes = 12
    private const val payloadVersion = 1
    private const val maximumPlaintextBytes = 12 * 1024 * 1024
    private const val maximumEncodedPayloadCharacters = 16_800_000
    private const val authenticationTagBytes = tagLengthBits / 8
    private const val streamPayloadVersion = 1
    private const val streamHeaderBytes = 1 + ivLengthBytes
    private const val HARDWARE_BACKED_UNAVAILABLE_MESSAGE = "Hardware-backed secure storage is unavailable."
    private val lock = Any()

    fun encrypt(plainText: String, purpose: String): String = synchronized(lock) {
        val plaintext = plainText.toByteArray(Charsets.UTF_8)
        if (plaintext.size > maximumPlaintextBytes) {
            throw GeneralSecurityException("Stored secure data exceeds the supported size limit.")
        }
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        cipher.updateAAD(aad(purpose))
        val encrypted = cipher.doFinal(plaintext)
        val payload = byteArrayOf(payloadVersion.toByte()) + cipher.iv + encrypted
        val encoded = Base64.encodeToString(payload, Base64.NO_WRAP)
        if (encoded.length > maximumEncodedPayloadCharacters) {
            throw GeneralSecurityException("Stored secure data exceeds the supported encoded size limit.")
        }
        encoded
    }

    fun decrypt(encodedPayload: String, purpose: String): String = synchronized(lock) {
        if (encodedPayload.isBlank() || encodedPayload.length > maximumEncodedPayloadCharacters) {
            throw GeneralSecurityException("Stored secure data exceeds the supported encoded size limit.")
        }
        val payload = try {
            Base64.decode(encodedPayload, Base64.NO_WRAP)
        } catch (failure: IllegalArgumentException) {
            throw GeneralSecurityException("Stored secure data is malformed.", failure)
        }
        if (payload.size <= 1 + ivLengthBytes + authenticationTagBytes ||
            payload.size > 1 + ivLengthBytes + maximumPlaintextBytes + authenticationTagBytes ||
            payload[0].toInt() != payloadVersion
        ) {
            throw GeneralSecurityException("Stored secure data has an unsupported or oversized format.")
        }
        val iv = payload.copyOfRange(1, 1 + ivLengthBytes)
        val encrypted = payload.copyOfRange(1 + ivLengthBytes, payload.size)
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(tagLengthBits, iv))
        cipher.updateAAD(aad(purpose))
        val plaintext = cipher.doFinal(encrypted)
        if (plaintext.size > maximumPlaintextBytes) {
            throw GeneralSecurityException("Stored secure data exceeds the supported plaintext size limit.")
        }
        String(plaintext, Charsets.UTF_8)
    }

    /**
     * Creates an authenticated-encryption stream for sensitive temporary files.
     * The file header contains only a format version and the random GCM IV.
     * Callers must bound plaintext writes and close the stream to persist the GCM tag.
     */
    internal fun createEncryptedOutputStream(file: File, purpose: String): OutputStream =
        synchronized(lock) {
            require(purpose.isNotBlank()) { "Encrypted file purpose is required." }
            val output = FileOutputStream(file, false)
            try {
                val cipher = Cipher.getInstance(transformation)
                cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
                cipher.updateAAD(aad(purpose))
                val iv = cipher.iv
                if (iv.size != ivLengthBytes) {
                    throw GeneralSecurityException("The secure file encryption IV has an unsupported size.")
                }
                output.write(streamPayloadVersion)
                output.write(iv)
                CipherOutputStream(output, cipher)
            } catch (failure: Exception) {
                try {
                    output.close()
                } catch (closeFailure: Exception) {
                    failure.addSuppressed(closeFailure)
                }
                if (file.exists() && !file.delete()) {
                    failure.addSuppressed(IOException("Could not remove an incomplete encrypted file."))
                }
                throw failure
            }
        }

    /**
     * Opens a bounded authenticated-encryption stream. Consumers must read to EOF before
     * trusting decoded content; GCM verifies its authentication tag only at stream completion.
     */
    internal fun openDecryptedInputStream(
        file: File,
        purpose: String,
        maximumPlaintextBytes: Long
    ): InputStream {
        require(purpose.isNotBlank()) { "Encrypted file purpose is required." }
        require(maximumPlaintextBytes > 0L) { "Encrypted file size limit must be positive." }
        if (maximumPlaintextBytes > Long.MAX_VALUE - streamHeaderBytes - authenticationTagBytes) {
            throw GeneralSecurityException("The encrypted file size limit is invalid.")
        }
        val minimumFileBytes = streamHeaderBytes.toLong() + authenticationTagBytes + 1L
        val maximumFileBytes = streamHeaderBytes.toLong() + maximumPlaintextBytes + authenticationTagBytes
        if (!file.isFile || file.length() !in minimumFileBytes..maximumFileBytes) {
            throw GeneralSecurityException("The encrypted temporary file is missing, empty, or outside its size limit.")
        }

        val input = FileInputStream(file)
        try {
            val dataInput = DataInputStream(input)
            val version = dataInput.readUnsignedByte()
            if (version != streamPayloadVersion) {
                throw GeneralSecurityException("The encrypted temporary file has an unsupported format.")
            }
            val iv = ByteArray(ivLengthBytes)
            dataInput.readFully(iv)
            val cipher = synchronized(lock) {
                Cipher.getInstance(transformation).apply {
                    init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(tagLengthBits, iv))
                    updateAAD(aad(purpose))
                }
            }
            return BoundedInputStream(CipherInputStream(input, cipher), maximumPlaintextBytes)
        } catch (failure: Exception) {
            try {
                input.close()
            } catch (closeFailure: Exception) {
                failure.addSuppressed(closeFailure)
            }
            throw failure
        }
    }

    private class BoundedInputStream(
        input: InputStream,
        private val maximumBytes: Long
    ) : FilterInputStream(input) {
        private var bytesRead = 0L

        override fun read(): Int {
            if (bytesRead >= maximumBytes) {
                val extra = super.read()
                if (extra < 0) return -1
                throw IOException("The decrypted temporary file exceeds its size limit.")
            }
            val value = super.read()
            if (value >= 0) bytesRead++
            return value
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
            if (offset < 0 || length < 0 || offset > buffer.size || length > buffer.size - offset) {
                throw IndexOutOfBoundsException("Invalid input buffer range.")
            }
            if (length == 0) return 0
            val remaining = maximumBytes - bytesRead
            if (remaining <= 0L) {
                val extra = super.read()
                if (extra < 0) return -1
                throw IOException("The decrypted temporary file exceeds its size limit.")
            }
            val boundedLength = minOf(length.toLong(), remaining).toInt()
            val count = super.read(buffer, offset, boundedLength)
            if (count > 0) bytesRead += count.toLong()
            return count
        }

        override fun skip(byteCount: Long): Long {
            if (byteCount <= 0L) return 0L
            val buffer = ByteArray(8 * 1024)
            var skipped = 0L
            while (skipped < byteCount) {
                val requested = minOf(buffer.size.toLong(), byteCount - skipped).toInt()
                val count = read(buffer, 0, requested)
                if (count < 0) break
                if (count == 0) continue
                skipped += count.toLong()
            }
            return skipped
        }
    }

    /** Reads the complete stream so AES-GCM authentication is verified before accepting the file. */
    internal fun verifyEncryptedFile(file: File, purpose: String, maximumPlaintextBytes: Long): Long {
        var totalBytes = 0L
        openDecryptedInputStream(file, purpose, maximumPlaintextBytes).use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                if (count == 0) continue
                totalBytes += count
                if (totalBytes > maximumPlaintextBytes) {
                    throw GeneralSecurityException("The decrypted temporary file exceeds its size limit.")
                }
            }
        }
        if (totalBytes == 0L) {
            throw GeneralSecurityException("The encrypted temporary file contains no content.")
        }
        return totalBytes
    }

    /**
     * Reports whether this device can use the app's required hardware-backed key.
     * Does not provide or permit a software-key fallback.
     */
    internal const val HARDWARE_BACKED_PROBE_KEY_ALIAS = "forma_hardware_capability_probe_v1"

    /**
     * Checks hardware-backed key support using a dedicated temporary alias.
     * The production app-data key is never created or modified by this probe.
     */
    internal fun isHardwareBackedKeyAvailable(): Boolean = synchronized(lock) {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            if (keyStore.containsAlias(HARDWARE_BACKED_PROBE_KEY_ALIAS)) {
                keyStore.deleteEntry(HARDWARE_BACKED_PROBE_KEY_ALIAS)
            }

            val generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            )
            generator.init(
                KeyGenParameterSpec.Builder(
                    HARDWARE_BACKED_PROBE_KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setKeySize(256)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(true)
                    .build()
            )
            requireHardwareBacked(generator.generateKey())
            true
        } catch (failure: GeneralSecurityException) {
            if (failure.message == HARDWARE_BACKED_UNAVAILABLE_MESSAGE) {
                false
            } else {
                throw failure
            }
        } finally {
            if (keyStore.containsAlias(HARDWARE_BACKED_PROBE_KEY_ALIAS)) {
                keyStore.deleteEntry(HARDWARE_BACKED_PROBE_KEY_ALIAS)
            }
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(keyAlias, null) as? SecretKey)?.let { existingKey ->
            requireHardwareBacked(existingKey)
            return existingKey
        }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey().also(::requireHardwareBacked)
    }

    private fun requireHardwareBacked(secretKey: SecretKey) {
        val factory = SecretKeyFactory.getInstance(secretKey.algorithm, "AndroidKeyStore")
        val keyInfo = factory.getKeySpec(secretKey, KeyInfo::class.java) as? KeyInfo
            ?: throw GeneralSecurityException("Keystore hardware security metadata is unavailable.")
        if (!keyInfo.isInsideSecureHardware) {
            throw GeneralSecurityException(HARDWARE_BACKED_UNAVAILABLE_MESSAGE)
        }
    }

    private fun aad(purpose: String): ByteArray =
        "FORMA|app-data|v1|$purpose".toByteArray(Charsets.UTF_8)
}

object RecentDocumentStore {
    private const val preferencesName = "forma_recent_documents"
    private const val legacyDocumentsKey = "documents"
    private const val legacyStarredKey = "starred_documents"
    private const val encryptedDocumentsKey = "documents_encrypted_v1"
    private const val encryptedStarredKey = "starred_encrypted_v1"
    private const val maximumRecentDocuments = 500
    private const val maximumUriLength = 8192
    private const val maximumDisplayNameLength = 255
    private const val maximumMetadataBytes = 4 * 1024 * 1024
    private const val maximumStarredDocuments = 100

    private fun preferences(context: Context) =
        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    fun loadStarred(context: Context): Set<String> {
        val prefs = preferences(context)
        val encrypted = prefs.getString(encryptedStarredKey, null)
        if (encrypted != null) {
            return try {
                val serialized = RecentDocumentCrypto.decrypt(encrypted, encryptedStarredKey)
                if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) {
                    return emptySet()
                }
                val decoded = decodeStringSet(serialized)
                // A valid authenticated value is authoritative; only then retire old metadata.
                prefs.edit().remove(legacyStarredKey).commit()
                decoded
            } catch (_: Exception) {
                // Keep encrypted and legacy records for recovery/diagnosis. Never use plaintext
                // as a fallback when authenticated decryption or parsing fails.
                emptySet()
            }
        }

        val legacy = prefs.getStringSet(legacyStarredKey, null) ?: return emptySet()
        val sanitized = legacy.asSequence().filter(::isValidDocumentUri).take(maximumStarredDocuments).toSet()
        val serialized = encodeStringSet(sanitized)
        if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return emptySet()
        return try {
            val ciphertext = RecentDocumentCrypto.encrypt(serialized, encryptedStarredKey)
            val committed = prefs.edit().putString(encryptedStarredKey, ciphertext).commit()
            val readBackVerified = committed && runCatching {
                val stored = prefs.getString(encryptedStarredKey, null)
                    ?: throw IllegalStateException("Encrypted starred metadata was not committed.")
                RecentDocumentCrypto.decrypt(stored, encryptedStarredKey) == serialized
            }.getOrDefault(false)
            if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
                prefs.edit().remove(legacyStarredKey).commit()
            }
            if (readBackVerified) sanitized else emptySet()
        } catch (_: Exception) {
            // Keep the only legacy source if encryption or persistence fails.
            emptySet()
        }
    }

    fun isStarred(context: Context, uri: String): Boolean =
        isValidDocumentUri(uri) && uri in loadStarred(context)

    /**
     * Checks the currently granted read path for a saved document. Tree-scoped child
     * documents are authorized by their persisted parent tree grant.
     */
    fun hasReadAccess(context: Context, uriValue: String): Boolean {
        if (!isValidDocumentUri(uriValue)) return false
        return try {
            val uri = Uri.parse(uriValue)
            val persistedUris = context.contentResolver.persistedUriPermissions
                .filter { it.isReadPermission }
                .map { it.uri.toString() }
                .toSet()
            uriValue in persistedUris ||
                hasPersistedTreeAccess(uriValue, persistedUris) ||
                (uri.authority == "media" && formaCanReadMediaUri(context, uri))
        } catch (_: Exception) {
            false
        }
    }

    internal fun hasReferencesToTree(context: Context, treeUri: Uri): Boolean? {
        val prefs = preferences(context)
        if (prefs.contains(legacyDocumentsKey) || prefs.contains(legacyStarredKey)) return null
        return try {
            prefs.getString(encryptedDocumentsKey, null)?.let {
                val serialized = RecentDocumentCrypto.decrypt(it, encryptedDocumentsKey)
                if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return null
            }
            prefs.getString(encryptedStarredKey, null)?.let {
                val serialized = RecentDocumentCrypto.decrypt(it, encryptedStarredKey)
                if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return null
            }
            load(context).any { documentBelongsToTree(it.uri, treeUri) } ||
                loadStarred(context).any { documentBelongsToTree(it, treeUri) }
        } catch (_: Exception) {
            // Unknown means preserve the grant; a Keystore failure must not revoke access to data.
            null
        }
    }

    /**
     * Reads encrypted references once for a bounded import batch, without filtering by current
     * SAF permission. A null result means metadata is unreadable and must not be overwritten.
     */
    internal fun loadReferenceSnapshot(context: Context): Set<String>? {
        val prefs = preferences(context)
        if (prefs.contains(legacyDocumentsKey) || prefs.contains(legacyStarredKey)) return null
        return try {
            val references = LinkedHashSet<String>()
            prefs.getString(encryptedDocumentsKey, null)?.let { encrypted ->
                val serialized = RecentDocumentCrypto.decrypt(encrypted, encryptedDocumentsKey)
                if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return null
                val array = JSONArray(serialized)
                if (array.length() > maximumRecentDocuments) return null
                for (index in 0 until array.length()) {
                    val uri = array.optJSONObject(index)?.optString("uri").orEmpty()
                    if (isValidDocumentUri(uri)) references.add(uri)
                }
            }
            prefs.getString(encryptedStarredKey, null)?.let { encrypted ->
                val serialized = RecentDocumentCrypto.decrypt(encrypted, encryptedStarredKey)
                references.addAll(decodeStringSet(serialized))
            }
            references
        } catch (_: Exception) {
            null
        }
    }

    fun setStarred(context: Context, uri: String, starred: Boolean): Set<String> {
        if (!isValidDocumentUri(uri)) return loadStarred(context)
        val current = loadStarred(context)
        if (!canReplaceStarredMetadata(context)) return current
        if (starred && uri !in current && current.size >= maximumStarredDocuments) return current
        val updated = current.toMutableSet().apply {
            if (starred) add(uri) else remove(uri)
        }
        val serialized = encodeStringSet(updated)
        if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return current
        return try {
            val ciphertext = RecentDocumentCrypto.encrypt(serialized, encryptedStarredKey)
            val prefs = preferences(context)
            val committed = prefs.edit().putString(encryptedStarredKey, ciphertext).commit()
            val readBackVerified = committed && runCatching {
                val stored = prefs.getString(encryptedStarredKey, null)
                    ?: throw IllegalStateException("Encrypted starred metadata was not committed.")
                RecentDocumentCrypto.decrypt(stored, encryptedStarredKey) == serialized
            }.getOrDefault(false)
            if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
                prefs.edit().remove(legacyStarredKey).commit()
            }
            if (readBackVerified) updated else loadStarred(context)
        } catch (_: Exception) {
            loadStarred(context)
        }
    }

    fun load(context: Context): List<RecentDocument> {
        val prefs = preferences(context)
        val encrypted = prefs.getString(encryptedDocumentsKey, null)
        val serialized = if (encrypted != null) {
            try {
                val decoded = RecentDocumentCrypto.decrypt(encrypted, encryptedDocumentsKey)
                if (decoded.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return emptyList()
                decoded
            } catch (_: Exception) {
                // Authentication or key failure must not cause plaintext fallback. Preserve both
                // records so a transient Keystore problem cannot destroy the recovery source.
                return emptyList()
            }
        } else {
            val legacy = prefs.getString(legacyDocumentsKey, null) ?: return emptyList()
            if (legacy.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return emptyList()
            try {
                val ciphertext = RecentDocumentCrypto.encrypt(legacy, encryptedDocumentsKey)
                val committed = prefs.edit().putString(encryptedDocumentsKey, ciphertext).commit()
                val readBackVerified = committed && runCatching {
                    val stored = prefs.getString(encryptedDocumentsKey, null)
                        ?: throw IllegalStateException("Encrypted recent metadata was not committed.")
                    RecentDocumentCrypto.decrypt(stored, encryptedDocumentsKey) == legacy
                }.getOrDefault(false)
                if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
                    prefs.edit().remove(legacyDocumentsKey).commit()
                }
                if (readBackVerified) legacy else return emptyList()
            } catch (_: Exception) {
                // Retain the only legacy record when secure migration fails.
                return emptyList()
            }
        }

        if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return emptyList()

        val persistedUris = try {
            context.contentResolver.persistedUriPermissions
                .filter { it.isReadPermission }
                .map { it.uri.toString() }
                .toSet()
        } catch (_: Exception) {
            return emptyList()
        }

        return try {
            val array = JSONArray(serialized)
            // Retire legacy metadata only after authenticated decryption and JSON parsing succeed.
            prefs.edit().remove(legacyDocumentsKey).commit()
            val validDocuments = buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val uri = item.optString("uri")
                    val name = sanitizeDisplayName(item.optString("name"))
                    val document = RecentDocument(uri, name)
                    if (isValidDocumentUri(uri) && (document.hasPersistedReadAccess(persistedUris) || hasPersistedTreeAccess(uri, persistedUris) || (Uri.parse(uri).authority == "media" && formaCanReadMediaUri(context, Uri.parse(uri))))) {
                        add(document)
                    }
                }
            }.distinctBy { it.uri }.take(maximumRecentDocuments)

            if (validDocuments.size != array.length()) save(context, validDocuments)
            validDocuments
        } catch (_: Exception) {
            // Preserve authenticated bytes on parse failure for forward-compatible recovery.
            // Never return partially parsed metadata or fall back to unauthenticated plaintext.
            emptyList()
        }
    }

    /**
     * Stores a MediaStore URI without requesting a persistable document-provider grant.
     * Access remains governed by Android's media permission and may disappear when revoked.
     */
    fun rememberMedia(context: Context, uri: Uri, displayName: String): List<RecentDocument> {
        val uriValue = uri.toString()
        if (!isValidDocumentUri(uriValue) || uri.authority != "media") return load(context)
        val safeName = sanitizeDisplayName(displayName)
        if (safeName.isBlank()) return load(context)
        val document = RecentDocument(uriValue, safeName)
        val updated = (listOf(document) + load(context).filterNot { it.uri == uriValue })
            .take(maximumRecentDocuments)
        return if (save(context, updated)) updated else load(context)
    }

    /**
     * Registers a file created beneath a user-selected SAF tree. The persisted tree grant,
     * not a fabricated per-file grant, authorizes later access to this child document URI.
     */
    fun rememberRestored(
        context: Context,
        uri: Uri,
        displayName: String
    ): List<RecentDocument> {
        if (uri.scheme != "content" || uri.authority.isNullOrBlank() ||
            !DocumentsContract.isDocumentUri(context, uri)
        ) return load(context)
        val persistedUris = try {
            context.contentResolver.persistedUriPermissions
                .filter { it.isReadPermission }
                .map { it.uri.toString() }
                .toSet()
        } catch (_: Exception) {
            return load(context)
        }
        if (!hasPersistedTreeAccess(uri.toString(), persistedUris)) return load(context)

        val safeName = sanitizeDisplayName(displayName)
        if (safeName.isBlank()) return load(context)

        val document = RecentDocument(uri.toString(), safeName)
        val updated = (listOf(document) + load(context).filterNot { it.uri == document.uri })
            .take(maximumRecentDocuments)
        return if (save(context, updated)) updated else load(context)
    }

    private fun hasPersistedTreeAccess(uri: String, persistedUris: Set<String>): Boolean =
        persistedUris.any { treeUriValue ->
            val treeUri = try {
                Uri.parse(treeUriValue)
            } catch (_: Exception) {
                return@any false
            }
            documentBelongsToTree(uri, treeUri)
        }

    internal fun documentBelongsToTree(uriValue: String, treeUri: Uri): Boolean {
        if (!isValidDocumentUri(uriValue) || !DocumentsContract.isTreeUri(treeUri)) return false
        val documentUri = try {
            Uri.parse(uriValue)
        } catch (_: Exception) {
            return false
        }
        if (!documentUri.scheme.equals("content", ignoreCase = true) ||
            documentUri.authority != treeUri.authority
        ) return false
        return try {
            DocumentsContract.getDocumentId(documentUri).isNotBlank() &&
                DocumentsContract.getTreeDocumentId(documentUri) ==
                DocumentsContract.getTreeDocumentId(treeUri)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    /**
     * Registers selected SAF document URIs as library references. Library import passes a
     * verified user-selected destination copy here; the original source is never moved or
     * modified. Grants are persisted before metadata is committed and rolled back only when
     * the failed write leaves no known recent/starred/collection reference.
     */
    internal fun rememberSelected(
        context: Context,
        selectedUris: List<Uri>
    ): RecentDocumentImportResult {
        // Bound both the processed selection and deduplication set. The Android picker
        // has already materialized its result list, but FORMA must not create another
        // unbounded collection from provider-controlled selection counts.
        val limitedSelection = selectedUris.take(maximumRecentDocuments)
        val batch = limitedSelection.distinctBy { it.toString() }
        var failedCount = selectedUris.size - limitedSelection.size
        if (batch.isEmpty()) {
            return RecentDocumentImportResult(load(context), 0, failedCount)
        }

        // Migrate any legacy starred metadata before inspecting encrypted references.
        loadStarred(context)
        val currentDocuments = load(context)
        val recentReferences = loadReferenceSnapshot(context)
            ?: return RecentDocumentImportResult(currentDocuments, 0, failedCount + batch.size)
        val importedDocuments = mutableListOf<RecentDocument>()
        val newlyAcquiredGrants = mutableListOf<Pair<Uri, String>>()

        for (uri in batch) {
            val uriValue = uri.toString()
            if (!isValidDocumentUri(uriValue)) {
                failedCount++
                continue
            }

            if (!hasReadAccess(context, uriValue)) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    newlyAcquiredGrants.add(uri to uriValue)
                } catch (_: SecurityException) {
                    failedCount++
                    continue
                } catch (_: IllegalArgumentException) {
                    failedCount++
                    continue
                } catch (failure: RuntimeException) {
                    logFormaFileFailure("FormaFiles", "Persist selected document grant", failure)
                    failedCount++
                    continue
                }
            }

            if (!hasReadAccess(context, uriValue)) {
                newlyAcquiredGrants.removeAll { it.second == uriValue }
                releaseNewlyAcquiredReadGrant(context, uri)
                failedCount++
                continue
            }

            importedDocuments.add(
                RecentDocument(uriValue, queryDisplayName(context, uri))
            )
        }

        if (importedDocuments.isEmpty()) {
            return RecentDocumentImportResult(load(context), 0, failedCount)
        }

        val updated = (importedDocuments + currentDocuments.filterNot { existing ->
            importedDocuments.any { it.uri == existing.uri }
        }).distinctBy { it.uri }.take(maximumRecentDocuments)

        if (save(context, updated)) {
            return RecentDocumentImportResult(updated, importedDocuments.size, failedCount)
        }

        val collectionReferences = FormaCollectionStore.referencesToDocuments(
            context,
            newlyAcquiredGrants.mapTo(LinkedHashSet()) { it.second }
        )
        newlyAcquiredGrants.forEach { (uri, uriValue) ->
            val collectionReference = collectionReferences?.contains(uriValue)
            if (
                shouldReleaseNewlyAcquiredDocumentGrant(
                    newlyAcquired = true,
                    recentReference = uriValue in recentReferences,
                    collectionReference = collectionReference
                )
            ) {
                releaseNewlyAcquiredReadGrant(context, uri)
            }
        }
        return RecentDocumentImportResult(load(context), 0, failedCount + importedDocuments.size)
    }

    fun remember(context: Context, uri: Uri): List<RecentDocument> =
        rememberSelected(context, listOf(uri)).documents

    private fun releaseNewlyAcquiredReadGrant(context: Context, uri: Uri) {
        try {
            context.contentResolver.releasePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Android or the provider may already have revoked the grant.
        } catch (_: IllegalArgumentException) {
            // The provider may no longer recognize the URI.
        } catch (failure: RuntimeException) {
            logFormaFileFailure("FormaFiles", "Release unreferenced document grant", failure)
        }
    }

    fun remove(context: Context, document: RecentDocument): List<RecentDocument> {
        if (!isValidDocumentUri(document.uri)) return load(context)
        val updated = load(context).filterNot { it.uri == document.uri }
        if (!save(context, updated)) return load(context)
        setStarred(context, document.uri, false)

        val uri = Uri.parse(document.uri)
        if (!DocumentsContract.isTreeUri(uri)) {
            try {
                context.contentResolver.releasePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // The encrypted recent entry is removed even if the provider has revoked access.
            } catch (_: IllegalArgumentException) {
                // The URI may no longer have a persisted grant.
            } catch (failure: RuntimeException) {
                logFormaFileFailure("FormaFiles", "Release removed document grant", failure)
            }
        }
        // Tree grants are released by the caller after recent and collection references are updated.
        return updated
    }

    private fun save(context: Context, documents: List<RecentDocument>): Boolean {
        if (documents.size > maximumRecentDocuments || !canReplaceRecentMetadata(context)) return false
        return try {
            val array = JSONArray()
            documents.forEach { item ->
                if (isValidDocumentUri(item.uri)) {
                    array.put(
                        JSONObject()
                            .put("uri", item.uri)
                            .put("name", sanitizeDisplayName(item.displayName))
                    )
                }
            }
            val serialized = array.toString()
            if (serialized.toByteArray(Charsets.UTF_8).size > maximumMetadataBytes) return false
            val ciphertext = RecentDocumentCrypto.encrypt(serialized, encryptedDocumentsKey)
            val prefs = preferences(context)
            val committed = prefs.edit().putString(encryptedDocumentsKey, ciphertext).commit()
            val readBackVerified = committed && runCatching {
                val stored = prefs.getString(encryptedDocumentsKey, null)
                    ?: throw IllegalStateException("Encrypted recent metadata was not committed.")
                RecentDocumentCrypto.decrypt(stored, encryptedDocumentsKey) == serialized
            }.getOrDefault(false)
            if (DraftMigrationPolicy.shouldRemoveLegacySource(committed, readBackVerified)) {
                prefs.edit().remove(legacyDocumentsKey).commit()
            }
            readBackVerified
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Refuse to replace metadata when an older source remains or an existing authenticated
     * payload cannot be decrypted and parsed. A failed read must never turn a later add/star
     * action into an overwrite of the only recoverable metadata.
     */
    private fun canReplaceStarredMetadata(context: Context): Boolean {
        val prefs = preferences(context)
        if (prefs.contains(legacyStarredKey)) return false
        val encrypted = prefs.getString(encryptedStarredKey, null) ?: return true
        return runCatching {
            val serialized = RecentDocumentCrypto.decrypt(encrypted, encryptedStarredKey)
            require(serialized.toByteArray(Charsets.UTF_8).size <= maximumMetadataBytes)
            decodeStringSet(serialized)
            true
        }.getOrDefault(false)
    }

    private fun canReplaceRecentMetadata(context: Context): Boolean {
        val prefs = preferences(context)
        if (prefs.contains(legacyDocumentsKey)) return false
        val encrypted = prefs.getString(encryptedDocumentsKey, null) ?: return true
        return runCatching {
            val serialized = RecentDocumentCrypto.decrypt(encrypted, encryptedDocumentsKey)
            require(serialized.toByteArray(Charsets.UTF_8).size <= maximumMetadataBytes)
            val array = JSONArray(serialized)
            require(array.length() <= maximumRecentDocuments)
            true
        }.getOrDefault(false)
    }

    private fun encodeStringSet(values: Set<String>): String {
        require(values.size <= maximumStarredDocuments) { "Too many starred documents." }
        val array = JSONArray()
        values.filter(::isValidDocumentUri).forEach { value -> array.put(value) }
        return array.toString()
    }

    private fun decodeStringSet(serialized: String): Set<String> {
        require(serialized.toByteArray(Charsets.UTF_8).size <= maximumMetadataBytes) {
            "Starred document metadata is too large."
        }
        val array = JSONArray(serialized)
        require(array.length() <= maximumStarredDocuments) { "Too many starred documents." }
        return buildSet {
            for (index in 0 until array.length()) {
                val value = array.optString(index)
                if (isValidDocumentUri(value)) add(value)
            }
        }
    }

    internal fun isValidDocumentUri(value: String): Boolean {
        if (value.isBlank() || value.length > maximumUriLength) return false
        if (value.any { Character.isISOControl(it) }) return false

        return try {
            // java.net.URI is available in local JVM tests; Android Uri is a platform
            // type and is not reliably executable in the plain unit-test runtime.
            val uri = java.net.URI(value)
            uri.scheme.equals("content", ignoreCase = true) &&
                !uri.rawAuthority.isNullOrBlank() &&
                !uri.rawPath.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    internal fun sanitizeDisplayName(value: String): String =
        value.filterNot { it.isISOControl() }.trim().take(maximumDisplayNameLength)
            .ifBlank { "Untitled file" }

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
            }?.let(::sanitizeDisplayName) ?: sanitizeDisplayName(uri.lastPathSegment ?: "")
        } catch (_: Exception) {
            sanitizeDisplayName(uri.lastPathSegment ?: "")
        }
    }
}
