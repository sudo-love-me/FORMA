package org.forma.app.sheets

import android.content.Context
import org.forma.app.RecentDocumentCrypto

/** Encrypted crash recovery for the active workbook. No plaintext workbook is persisted. */
internal object WorkbookDraftStore {
    private const val PREFERENCES = "forma_sheets_workbook"
    private const val DRAFT_KEY = "active_workbook_encrypted_v1"
    private const val PURPOSE = "sheets_active_workbook_v1"

    fun load(context: Context): Workbook? {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val encrypted = preferences.getString(DRAFT_KEY, null) ?: return null
        return try {
            WorkbookBinaryCodec.decode(RecentDocumentCrypto.decrypt(encrypted, PURPOSE))
        } catch (_: Exception) {
            // Keep authenticated ciphertext if the Keystore is temporarily unavailable.
            null
        }
    }

    fun save(context: Context, workbook: Workbook): Boolean {
        return try {
            val encoded = WorkbookBinaryCodec.encode(workbook)
            val encrypted = RecentDocumentCrypto.encrypt(encoded, PURPOSE)
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                .edit().putString(DRAFT_KEY, encrypted).commit()
        } catch (_: Exception) {
            false
        }
    }

    fun clear(context: Context): Boolean =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit().remove(DRAFT_KEY).commit()
}
