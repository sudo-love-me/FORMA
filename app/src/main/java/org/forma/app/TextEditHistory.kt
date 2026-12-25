package org.forma.app

/**
 * Small, bounded undo/redo history for a plain-text document.
 *
 * The history stores text snapshots only; it does not persist document content.
 * The existing local draft store remains responsible for crash recovery.
 */
internal class TextEditHistory(private val limit: Int = 50) {
    private val undoEntries = ArrayDeque<String>()
    private val redoEntries = ArrayDeque<String>()

    init {
        require(limit > 0) { "History limit must be positive." }
    }

    val canUndo: Boolean get() = undoEntries.isNotEmpty()
    val canRedo: Boolean get() = redoEntries.isNotEmpty()

    fun record(previousText: String) {
        pushBounded(undoEntries, previousText)
        redoEntries.clear()
    }

    fun undo(currentText: String): String? {
        if (undoEntries.isEmpty()) return null
        pushBounded(redoEntries, currentText)
        return undoEntries.removeLast()
    }

    fun redo(currentText: String): String? {
        if (redoEntries.isEmpty()) return null
        pushBounded(undoEntries, currentText)
        return redoEntries.removeLast()
    }

    private fun pushBounded(stack: ArrayDeque<String>, value: String) {
        stack.addLast(value)
        while (stack.size > limit) stack.removeFirst()
    }
}
