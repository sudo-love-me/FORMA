package org.forma.app

import android.content.Context
import java.util.Base64

/**
 * Encrypted crash recovery for XLSX workbooks.
 *
 * Workbook drafts are isolated from CSV, note and presentation drafts so
 * independent editor features do not contend over the same persistence API.
 * Plaintext workbook bytes are never written to ordinary preferences.
 */
object WorkbookDraftStore {
    data class WorkbookDraft(val workbookId: String, val bytes: ByteArray)
    enum class SaveResult { SAVED, EXISTING_RECOVERY, FAILED }

    private const val PREFERENCES = "forma_editor_drafts"
    private const val MAX_WORKBOOK_DRAFT_BYTES = 5 * 1024 * 1024
    private const val MAX_WORKBOOK_ID_LENGTH = 128
    private const val MAX_ENCRYPTED_ID_LENGTH = ((MAX_WORKBOOK_ID_LENGTH + 29 + 2) / 3) * 4
    private const val LAST_WORKBOOK_KEY = "last_workbook_draft_encrypted_v1"
    private const val LAST_WORKBOOK_PURPOSE = "last_workbook_draft_id"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun save(context: Context, workbookId: String, bytes: ByteArray): SaveResult {
        if (!isValidWorkbookId(workbookId) || bytes.isEmpty() || bytes.size > MAX_WORKBOOK_DRAFT_BYTES) {
            return SaveResult.FAILED
        }
        return try {
            val prefs = preferences(context)
            val existingEncryptedId = prefs.getString(LAST_WORKBOOK_KEY, null)
            if (existingEncryptedId != null) {
                if (existingEncryptedId.length > MAX_ENCRYPTED_ID_LENGTH) return SaveResult.FAILED
                val existingId = RecentDocumentCrypto.decrypt(existingEncryptedId, LAST_WORKBOOK_PURPOSE)
                if (!isValidWorkbookId(existingId)) return SaveResult.FAILED
                if (existingId != workbookId) return SaveResult.EXISTING_RECOVERY
            }

            val encoded = Base64.getEncoder().encodeToString(bytes)
            val encryptedDraft = RecentDocumentCrypto.encrypt(encoded, workbookPurpose(workbookId))
            val encryptedId = RecentDocumentCrypto.encrypt(workbookId, LAST_WORKBOOK_PURPOSE)
            if (prefs.edit()
                    .putString(workbookEncryptedKey(workbookId), encryptedDraft)
                    .putString(LAST_WORKBOOK_KEY, encryptedId)
                    .commit()
            ) SaveResult.SAVED else SaveResult.FAILED
        } catch (_: Exception) {
            SaveResult.FAILED
        }
    }

    fun loadLatest(context: Context): WorkbookDraft? {
        val prefs = preferences(context)
        val encryptedId = prefs.getString(LAST_WORKBOOK_KEY, null) ?: return null
        if (encryptedId.length > MAX_ENCRYPTED_ID_LENGTH) return null
        return try {
            val workbookId = RecentDocumentCrypto.decrypt(encryptedId, LAST_WORKBOOK_PURPOSE)
            if (!isValidWorkbookId(workbookId)) return null
            val encryptedDraft = prefs.getString(workbookEncryptedKey(workbookId), null) ?: return null
            val maxEncodedLength = ((MAX_WORKBOOK_DRAFT_BYTES + 2) / 3) * 4
            val maxCiphertextLength = ((maxEncodedLength + 29 + 2) / 3) * 4
            if (encryptedDraft.length > maxCiphertextLength) return null
            val encoded = RecentDocumentCrypto.decrypt(encryptedDraft, workbookPurpose(workbookId))
            if (encoded.isEmpty() || encoded.length > maxEncodedLength) return null
            val bytes = Base64.getDecoder().decode(encoded)
            bytes.takeIf { it.isNotEmpty() && it.size <= MAX_WORKBOOK_DRAFT_BYTES }
                ?.let { WorkbookDraft(workbookId, it) }
        } catch (_: Exception) {
            // Preserve authenticated ciphertext when the Keystore is temporarily unavailable.
            null
        }
    }

    fun clear(context: Context, workbookId: String): Boolean {
        if (!isValidWorkbookId(workbookId)) return false
        val prefs = preferences(context)
        val editor = prefs.edit().remove(workbookEncryptedKey(workbookId))
        val encryptedId = prefs.getString(LAST_WORKBOOK_KEY, null)
        if (encryptedId != null && encryptedId.length <= MAX_ENCRYPTED_ID_LENGTH) {
            val isLatest = try {
                RecentDocumentCrypto.decrypt(encryptedId, LAST_WORKBOOK_PURPOSE) == workbookId
            } catch (_: Exception) {
                false
            }
            if (isLatest) editor.remove(LAST_WORKBOOK_KEY)
        }
        return editor.commit()
    }

    private fun workbookEncryptedKey(id: String): String =
        "workbook_encrypted_" + java.security.MessageDigest.getInstance("SHA-256")
            .digest(id.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun workbookPurpose(id: String): String =
        "workbook_draft_" + java.security.MessageDigest.getInstance("SHA-256")
            .digest(id.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    internal fun isValidWorkbookId(id: String): Boolean =
        id.isNotBlank() && id.length <= MAX_WORKBOOK_ID_LENGTH && id.all {
            it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it == '-' || it == '_'
        }
}
