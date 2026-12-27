package org.forma.app

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.KeyInfo
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec

/**
 * Small authenticated-encryption wrapper for locally stored document identifiers and names.
 * The AES key is generated and retained by Android Keystore; plaintext never reaches preferences.
 */
internal object FormaSecureStorage {
    private const val keyAlias = "forma_local_document_metadata_v1"
    private const val transformation = "AES/GCM/NoPadding"
    private const val ivLengthBytes = 12
    private const val authenticationTagBits = 128
    private const val maxPlaintextBytes = 8_388_608
    private const val maxEncodedPayloadChars = 11_200_000

    @Synchronized
    fun encrypt(plaintext: String, purpose: String): String {
        require(plaintext.isNotEmpty()) { "Cannot encrypt an empty value." }
        val plaintextBytes = plaintext.toByteArray(Charsets.UTF_8)
        require(plaintextBytes.size <= maxPlaintextBytes) {
            "Document metadata exceeds FORMA's supported size."
        }
        require(purpose.isNotBlank() && purpose.length <= 128) { "Encryption purpose is invalid." }
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        cipher.updateAAD(purpose.toByteArray(Charsets.UTF_8))
        val ciphertext = cipher.doFinal(plaintextBytes)
        val payload = cipher.iv + ciphertext
        return Base64.encodeToString(payload, Base64.NO_WRAP)
    }

    @Synchronized
    fun decrypt(encodedPayload: String, purpose: String): String? =
        decryptInternal(encodedPayload, purpose)

    /**
     * Reads ciphertext written by the v1 metadata store before purpose-bound AAD was added.
     * Callers must immediately re-encrypt successful legacy reads with [encrypt].
     */
    @Synchronized
    fun decryptLegacy(encodedPayload: String): String? =
        decryptInternal(encodedPayload, null)

    private fun decryptInternal(encodedPayload: String, purpose: String?): String? {
        if (encodedPayload.isBlank() || encodedPayload.length > maxEncodedPayloadChars) return null
        if (purpose != null && (purpose.isBlank() || purpose.length > 128)) return null
        return try {
            val payload = Base64.decode(encodedPayload, Base64.NO_WRAP)
            if (payload.size <= ivLengthBytes + 16 ||
                payload.size > maxPlaintextBytes + ivLengthBytes + 16
            ) return null
            val iv = payload.copyOfRange(0, ivLengthBytes)
            val ciphertext = payload.copyOfRange(ivLengthBytes, payload.size)
            val cipher = Cipher.getInstance(transformation)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateKey(),
                GCMParameterSpec(authenticationTagBits, iv)
            )
            purpose?.let { cipher.updateAAD(it.toByteArray(Charsets.UTF_8)) }
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            // Authentication failures and invalidated keys fail closed.
            null
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val key = keyStore.getKey(keyAlias, null) as? SecretKey ?: run {
            val generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            )
            val specification = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
            generator.init(specification)
            generator.generateKey()
        }

        val keyInfo = SecretKeyFactory.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        ).getKeySpec(key, KeyInfo::class.java) as KeyInfo
        if (!keyInfo.isInsideSecureHardware) {
            keyStore.deleteEntry(keyAlias)
            throw IllegalStateException("Hardware-backed Android Keystore is required for document metadata.")
        }
        return key
    }
}
