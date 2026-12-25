package org.forma.app

/**
 * Bounded in-memory undo/redo history for one CSV editing session.
 * Each committed table change is one undo step.
 */
internal class CsvEditHistory(
    initialRows: List<List<String>> = emptyList(),
    private val maxHistory: Int = 50
) {
    var current: List<List<String>> = initialRows.map { it.toList() }
        private set

    private val undoStack = mutableListOf<List<List<String>>>()
    private val redoStack = mutableListOf<List<List<String>>>()

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    init {
        require(maxHistory > 0) { "Undo history limit must be positive." }
    }

    fun record(nextRows: List<List<String>>): List<List<String>> {
        val snapshot = nextRows.map { it.toList() }
        if (snapshot == current) return current
        undoStack.add(current)
        if (undoStack.size > maxHistory) undoStack.removeAt(0)
        current = snapshot
        redoStack.clear()
        return current
    }

    fun undo(): List<List<String>>? {
        if (!canUndo) return null
        redoStack.add(current)
        current = undoStack.removeAt(undoStack.lastIndex)
        return current
    }

    fun redo(): List<List<String>>? {
        if (!canRedo) return null
        undoStack.add(current)
        if (undoStack.size > maxHistory) undoStack.removeAt(0)
        current = redoStack.removeAt(redoStack.lastIndex)
        return current
    }
}
