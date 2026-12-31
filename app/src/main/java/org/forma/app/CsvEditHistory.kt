package org.forma.app

/**
 * Bounded in-memory undo/redo history for one CSV editing session.
 * Consecutive keystrokes in the same cell are grouped into one undo step.
 */
internal class CsvEditHistory(
    initialRows: List<List<String>> = emptyList(),
    private val maxHistory: Int = 50
) {
    var current: List<List<String>> = initialRows.map { it.toList() }
        private set

    private val undoStack = mutableListOf<List<List<String>>>()
    private val redoStack = mutableListOf<List<List<String>>>()
    private var activeCellEdit: Pair<Int, Int>? = null
    private var activeCellHasChange = false

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    init {
        require(maxHistory > 0) { "Undo history limit must be positive." }
    }

    fun record(nextRows: List<List<String>>): List<List<String>> {
        endEditGroup()
        return recordSnapshot(nextRows)
    }

    fun recordCellEdit(
        nextRows: List<List<String>>,
        rowIndex: Int,
        columnIndex: Int
    ): List<List<String>> {
        val cell = rowIndex to columnIndex
        if (cell != activeCellEdit) {
            activeCellEdit = cell
            activeCellHasChange = false
        }
        val snapshot = nextRows.map { it.toList() }
        if (snapshot == current) return current
        if (!activeCellHasChange) pushUndo(current)
        current = snapshot
        activeCellHasChange = true
        redoStack.clear()
        return current
    }

    /** Ends typing coalescence when focus moves or a non-cell action occurs. */
    fun endEditGroup() {
        activeCellEdit = null
        activeCellHasChange = false
    }

    private fun recordSnapshot(nextRows: List<List<String>>): List<List<String>> {
        val snapshot = nextRows.map { it.toList() }
        if (snapshot == current) return current
        pushUndo(current)
        current = snapshot
        redoStack.clear()
        return current
    }

    private fun updateActiveCellSnapshot(nextRows: List<List<String>>): List<List<String>> {
        val snapshot = nextRows.map { it.toList() }
        if (snapshot == current) return current
        if (undoStack.isEmpty()) {
            pushUndo(current)
        }
        current = snapshot
        redoStack.clear()
        return current
    }

    private fun pushUndo(snapshot: List<List<String>>) {
        undoStack.add(snapshot.map { it.toList() })
        if (undoStack.size > maxHistory) undoStack.removeAt(0)
    }

    fun undo(): List<List<String>>? {
        endEditGroup()
        if (!canUndo) return null
        redoStack.add(current)
        current = undoStack.removeAt(undoStack.lastIndex)
        return current
    }

    fun redo(): List<List<String>>? {
        endEditGroup()
        if (!canRedo) return null
        pushUndo(current)
        current = redoStack.removeAt(redoStack.lastIndex)
        return current
    }
}
