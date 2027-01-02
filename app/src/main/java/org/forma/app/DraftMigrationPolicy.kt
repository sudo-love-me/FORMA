package org.forma.app

/** A legacy recovery source is removable only after a committed and verified replacement. */
internal object DraftMigrationPolicy {
    fun shouldRemoveLegacySource(writeCommitted: Boolean, readBackVerified: Boolean): Boolean =
        writeCommitted && readBackVerified
}
