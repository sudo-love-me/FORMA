package org.forma.app

/** Stable UI states used to recover a Library import interrupted by Activity recreation. */
internal object LibraryImportStatus {
    const val CHOOSING_BATCH_DESTINATIONS =
        "Choose where to save a copy of each selected document."
    const val CHOOSING_DOCUMENT_DESTINATION =
        "Choose where to save a copy of the selected document."
    const val COPYING_DOCUMENT =
        "Copying the selected document to your chosen destination."
    const val INTERRUPTED =
        "Import was interrupted. The source was not modified. The selected destination may contain a partial copy; review it before retrying."

    fun recoveryMessage(importActive: Boolean, currentStatus: String?): String? {
        if (importActive) return null
        return when (currentStatus) {
            CHOOSING_BATCH_DESTINATIONS,
            CHOOSING_DOCUMENT_DESTINATION,
            COPYING_DOCUMENT -> INTERRUPTED
            else -> null
        }
    }
}
