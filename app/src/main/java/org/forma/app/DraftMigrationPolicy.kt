package org.forma.app

/** A legacy recovery source is removable only after a committed and verified replacement. */
internal object DraftMigrationPolicy {
    fun shouldRemoveLegacySource(writeCommitted: Boolean, readBackVerified: Boolean): Boolean =
        writeCommitted && readBackVerified

    /**
     * An existing encrypted value is replaceable only after it can still be authenticated and
     * decoded. This prevents a transient Keystore/authentication failure from turning a later
     * autosave into an overwrite of the only recoverable ciphertext.
     */
    fun canReplaceEncryptedValue(
        valuePresent: Boolean,
        encryptedValue: String?,
        validateExisting: (String) -> Boolean
    ): Boolean {
        if (!valuePresent) return true
        if (encryptedValue.isNullOrBlank()) return false
        return runCatching { validateExisting(encryptedValue) }.getOrDefault(false)
    }
}
