package org.forma.app

import android.content.Context
import androidx.activity.ComponentActivity
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

internal suspend fun loadCsv(context: Context, uri: Uri): List<List<String>> = withContext(Dispatchers.IO) {
    val input = context.contentResolver.openInputStream(uri)
        ?: throw java.io.FileNotFoundException("FORMA could not find this CSV file.")
    val bytes = input.use { stream ->
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            total += count
            require(total <= CsvDocument.MAX_CSV_BYTES) { "This CSV is larger than FORMA's 1 MB preview limit." }
            output.write(buffer, 0, count)
        }
        output.toByteArray()
    }
    CsvDocument.parseUtf8(bytes)
}

@Composable
fun CsvViewerScreen(uri: Uri, onClose: () -> Unit) {
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()
    var rows by remember(uri) { mutableStateOf<List<List<String>>>(emptyList()) }
    var error by remember(uri) { mutableStateOf<String?>(null) }
    var loading by remember(uri) { mutableStateOf(true) }

    LaunchedEffect(uri) {
        loading = true
        error = null
        try {
            rows = loadCsv(context, uri)
        } catch (failure: Exception) {
            error = failure.message ?: "FORMA could not read this CSV file."
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CSV table", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onClose) { Text("Close") }
        }
        Text(
            "Read-only preview · up to 1 MB, 5,000 rows and 100 columns",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        when {
            loading -> Text("Loading table…")
            error != null -> Text(error!!)
            rows.isEmpty() -> Text("This CSV file is empty.")
            else -> {
                Text("${rows.size} rows · ${rows.maxOfOrNull { it.size } ?: 0} columns")
                LazyColumn(modifier = Modifier.weight(1f)) {
                    itemsIndexed(rows, key = { index, _ -> index }) { rowIndex, cells ->
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            cells.forEachIndexed { columnIndex, cell ->
                                Surface(
                                    modifier = Modifier.padding(end = 1.dp, bottom = 1.dp),
                                    color = if (rowIndex == 0) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = cell.ifEmpty { " " },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (rowIndex == 0) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 4
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun CsvEditorScreen(uri: Uri, onClose: () -> Unit, onSave: (String) -> Unit, onReselect: () -> Unit, onDiscard: suspend () -> Boolean) {
    val context = LocalContext.current
    val draftScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    var rows by remember(uri) { mutableStateOf<List<List<String>>>(emptyList()) }
    var error by remember(uri) { mutableStateOf<String?>(null) }
    var loading by remember(uri) { mutableStateOf(true) }
    var canReselect by remember(uri) { mutableStateOf(false) }
    var pasteMessage by remember(uri) { mutableStateOf<String?>(null) }
    var recoveredDraft by remember(uri) { mutableStateOf(false) }
    var draftActionError by remember(uri) { mutableStateOf<String?>(null) }
    var shouldPersistDraft by remember(uri) { mutableStateOf(true) }
    var selectedCell by remember(uri) { mutableStateOf<Pair<Int, Int>?>(null) }
    var editHistory by remember(uri) { mutableStateOf(CsvEditHistory()) }

    LaunchedEffect(uri) {
        loading = true
        error = null
        canReselect = false
        try {
            val recovered = EditorDraftStore.loadCsvAsync(context, uri.toString())
            recoveredDraft = recovered != null
            val loadedRows = if (recovered != null) CsvDocument.parse(recovered) else loadCsv(context, uri)
            rows = loadedRows
            editHistory = CsvEditHistory(loadedRows)
        } catch (failure: Exception) {
            error = failure.message ?: "FORMA could not read this CSV file."
            canReselect = isRecoverableDocumentAccessFailure(failure)
        } finally {
            loading = false
        }
    }

    LaunchedEffect(uri, rows, loading, error, shouldPersistDraft) {
        if (!loading && error == null && shouldPersistDraft) {
            delay(400)
            EditorDraftStore.saveCsvAsync(context, uri.toString(), CsvDocument.serialize(rows))
        }
    }

    val lifecycle = (context as? ComponentActivity)?.lifecycle
    val latestRows by rememberUpdatedState(rows)
    val latestReady by rememberUpdatedState(!loading && error == null)
    val latestShouldPersist by rememberUpdatedState(shouldPersistDraft)
    DisposableEffect(lifecycle, uri) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && latestReady && latestShouldPersist) {
                draftScope.launch {
                    if (latestShouldPersist) {
                        EditorDraftStore.saveCsvAsync(context, uri.toString(), CsvDocument.serialize(latestRows))
                    }
                }
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    fun commitRows(nextRows: List<List<String>>) {
        rows = editHistory.record(nextRows)
    }

    fun undoEdit() {
        rows = editHistory.undo() ?: rows
    }

    fun redoEdit() {
        rows = editHistory.redo() ?: rows
    }

    fun updateCell(rowIndex: Int, columnIndex: Int, value: String) {
        rows = editHistory.recordCellEdit(
            rows.mapIndexed { index, row ->
                if (index != rowIndex) row
                else row.toMutableList().also { it[columnIndex] = value }
            },
            rowIndex,
            columnIndex
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Edit CSV", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onClose) { Text("Close") }
        }
        Text(
            "Edits stay local and recover automatically after an app restart. Save creates a new CSV copy; the original is not overwritten.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        draftActionError?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }
        when {
            loading -> Text("Loading table…")
            error != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(error!!)
                if (canReselect) Button(onClick = onReselect) { Text("Choose this file again") }
            }
            else -> {
                if (recoveredDraft) {
                    Text("Recovered your unsaved CSV edits from this device.", color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = ::undoEdit, enabled = editHistory.canUndo) { Text("Undo") }
                    Button(onClick = ::redoEdit, enabled = editHistory.canRedo) { Text("Redo") }
                    Button(onClick = {
                        if (rows.size < 5000) {
                            val columns = rows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                            commitRows(rows + listOf(List(columns) { "" }))
                        }
                    }, enabled = rows.size < 5000) { Text("Add row") }
                    Button(onClick = {
                        if (rows.all { it.size < 100 }) {
                            commitRows(if (rows.isEmpty()) listOf(listOf("")) else rows.map { it + "" })
                        }
                    }, enabled = rows.all { it.size < 100 }) { Text("Add column") }
                    Button(onClick = { onSave(CsvDocument.serializeForSpreadsheet(rows)) }) { Text("Save as…") }
                    Button(onClick = {
                        shouldPersistDraft = false
                        draftActionError = null
                        draftScope.launch {
                            if (onDiscard()) {
                                onClose()
                            } else {
                                shouldPersistDraft = true
                                draftActionError = "FORMA could not securely clear this draft. Your content has been retained; try again."
                            }
                        }
                    }) { Text("Discard draft") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            selectedCell?.let { (rowIndex, columnIndex) ->
                                val value = rows.getOrNull(rowIndex)?.getOrNull(columnIndex).orEmpty()
                                clipboardManager.setText(AnnotatedString(value))
                                pasteMessage = "Copied selected cell."
                            }
                        },
                        enabled = selectedCell != null
                    ) { Text("Copy cell") }
                    Button(
                        onClick = {
                            selectedCell?.let { (rowIndex, columnIndex) ->
                                val value = rows.getOrNull(rowIndex)?.getOrNull(columnIndex)
                                if (value != null) {
                                    clipboardManager.setText(AnnotatedString(value))
                                    commitRows(CsvDocument.clearCell(rows, rowIndex, columnIndex))
                                    pasteMessage = "Cut selected cell."
                                }
                            }
                        },
                        enabled = selectedCell?.let { (rowIndex, columnIndex) ->
                            rows.getOrNull(rowIndex)?.getOrNull(columnIndex) != null
                        } == true
                    ) { Text("Cut cell") }
                    Button(
                        onClick = {
                            val selection = selectedCell
                            val clipboardText = clipboardManager.getText()?.text
                            if (selection == null) {
                                pasteMessage = "Select a starting cell before pasting."
                            } else if (clipboardText.isNullOrEmpty()) {
                                pasteMessage = "The clipboard is empty."
                            } else {
                                try {
                                    val pastedRows = CsvDocument.parseClipboardTable(clipboardText)
                                    commitRows(CsvDocument.paste(rows, selection.first, selection.second, pastedRows))
                                    pasteMessage = "Pasted ${pastedRows.size} rows from the clipboard."
                                } catch (failure: Exception) {
                                    pasteMessage = failure.message ?: "FORMA could not paste this clipboard table."
                                }
                            }
                        },
                        enabled = selectedCell != null
                    ) { Text("Paste table") }
                    Text(
                        "Paste tab-separated cells starting at the selected cell.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                pasteMessage?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            selectedCell?.let { (rowIndex, columnIndex) ->
                                commitRows(CsvDocument.insertRow(rows, rowIndex))
                                selectedCell = rowIndex to columnIndex.coerceAtMost(rows[rowIndex].lastIndex)
                            }
                        },
                        enabled = selectedCell?.let { it.first in rows.indices && rows.size < 5000 } == true
                    ) { Text("Insert row above") }
                    Button(
                        onClick = {
                            selectedCell?.let { (rowIndex, columnIndex) ->
                                commitRows(CsvDocument.insertColumn(rows, columnIndex))
                                selectedCell = rowIndex to columnIndex
                            }
                        },
                        enabled = selectedCell?.let {
                            it.first in rows.indices && it.second in 0..(rows.maxOfOrNull { row -> row.size } ?: 0) &&
                                (rows.maxOfOrNull { row -> row.size } ?: 0) < 100
                        } == true
                    ) { Text("Insert column left") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            selectedCell?.let { (rowIndex, _) ->
                                commitRows(CsvDocument.removeRow(rows, rowIndex))
                                selectedCell = null
                            }
                        },
                        enabled = selectedCell?.let { it.first in rows.indices } == true
                    ) { Text("Delete selected row") }
                    Button(
                        onClick = {
                            selectedCell?.let { (_, columnIndex) ->
                                commitRows(CsvDocument.removeColumn(rows, columnIndex))
                                selectedCell = null
                            }
                        },
                        enabled = selectedCell?.let { it.second in 0 until (rows.maxOfOrNull { row -> row.size } ?: 0) } == true
                    ) { Text("Delete selected column") }
                }
                Text(
                    selectedCell?.let { "Selected: row ${it.first + 1}, column ${it.second + 1}" }
                        ?: "Tap a cell to select its row or column",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("${rows.size} rows · ${rows.maxOfOrNull { it.size } ?: 0} columns")
                LazyColumn(modifier = Modifier.weight(1f)) {
                    itemsIndexed(rows, key = { index, _ -> index }) { rowIndex, cells ->
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            cells.forEachIndexed { columnIndex, cell ->
                                val isSelectedCell = selectedCell == (rowIndex to columnIndex)
                                val isSelectedAxis = selectedCell?.let {
                                    it.first == rowIndex || it.second == columnIndex
                                } == true
                                val selectionTargetColor = if (isSelectedCell) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else if (isSelectedAxis) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                                val selectionColor by animateColorAsState(
                                    targetValue = selectionTargetColor,
                                    animationSpec = tween(
                                        if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0
                                    ),
                                    label = "csv-cell-selection-feedback"
                                )
                                OutlinedTextField(
                                    value = cell,
                                    onValueChange = { updateCell(rowIndex, columnIndex, it) },
                                    modifier = Modifier.width(170.dp)
                                        .semantics { this.selected = isSelectedCell }
                                        .onFocusChanged { focus ->
                                        if (focus.isFocused) {
                                            editHistory.endEditGroup()
                                            selectedCell = rowIndex to columnIndex
                                        }
                                    },
                                    label = {
                                        Text(
                                            if (isSelectedCell) "Selected"
                                            else if (rowIndex == 0) "Header ${columnIndex + 1}"
                                            else "Cell ${columnIndex + 1}"
                                        )
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = selectionColor,
                                        unfocusedContainerColor = selectionColor
                                    ),
                                    singleLine = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
