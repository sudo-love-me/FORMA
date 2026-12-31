package org.forma.app.sheets

import org.forma.app.WorkbookDraftStore
import org.forma.app.FormaMotionPolicy
import org.forma.app.FormaMotionStatusText
import org.forma.app.rememberFormaMotionEnabled
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.floor
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.forma.app.EditorDraftStore
import org.forma.app.sheets.XlsxCodec

private enum class RibbonTab(val label: String) {
    HOME("Home"), INSERT("Insert"), DRAW("Draw"), FORMULAS("Formulas"),
    DATA("Data"), REVIEW("Review"), VIEW("View")
}

@Composable
fun FormaSheetsScreen(
    initialWorkbook: Workbook = Workbook.blank(),
    onClose: () -> Unit,
    onSave: (Workbook) -> Unit,
    onOpen: () -> Unit
) {
    var workbook by remember(initialWorkbook) { mutableStateOf(initialWorkbook) }
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()
    var selectedAddress by remember { mutableStateOf(CellAddress(1, 1)) }
    var formulaInput by remember { mutableStateOf("") }
    var ribbon by remember { mutableStateOf(RibbonTab.HOME) }
    var showRibbon by remember { mutableStateOf(false) }
    var showSectionNav by remember { mutableStateOf(false) }
    var formulaMenuExpanded by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    // Temporary drag previews; the workbook model is updated once per completed gesture.
    val columnWidthPreviews = remember { mutableStateMapOf<Int, androidx.compose.ui.unit.Dp>() }
    val rowHeightPreviews = remember { mutableStateMapOf<Int, androidx.compose.ui.unit.Dp>() }
    val density = LocalDensity.current
    var showWorkbookMenu by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var renameValue by remember { mutableStateOf("") }
    var showNewSheet by remember { mutableStateOf(false) }
    var newSheetName by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Ready") }
    val undoStack = remember { mutableStateListOf<Workbook>() }
    val redoStack = remember { mutableStateListOf<Workbook>() }
    val activeSheet = workbook.activeSheet()
    val selectedRecord = activeSheet.cell(selectedAddress)

    LaunchedEffect(workbook) {
        delay(650)
        val recoveryResult = withContext(Dispatchers.IO) {
            try {
                val bytes = XlsxCodec.export(workbook)
                WorkbookDraftStore.save(context, workbook.id, bytes)
            } catch (_: Exception) {
                WorkbookDraftStore.SaveResult.FAILED
            }
        }
        status = when (recoveryResult) {
            WorkbookDraftStore.SaveResult.SAVED -> "Encrypted recovery saved"
            WorkbookDraftStore.SaveResult.EXISTING_RECOVERY ->
                "Another unsaved workbook is waiting. Return to Workbook Home to recover or discard it before editing a new workbook."
            WorkbookDraftStore.SaveResult.FAILED ->
                "Encrypted recovery unavailable; export your workbook"
        }
    }

    fun commit(next: Workbook) {
        if (next == workbook) return
        undoStack.add(workbook)
        if (undoStack.size > 100) undoStack.removeAt(0)
        redoStack.clear()
        workbook = next
    }

    fun updateSelected(value: String) {
        val parsed: CellValue = when {
            value.startsWith("=") -> try {
                CellValue.Formula(value)
            } catch (_: IllegalArgumentException) {
                status = "Formula exceeds the supported limit"
                return
            }
            value.isEmpty() -> CellValue.Blank
            value.toDoubleOrNull()?.isFinite() == true -> CellValue.Number(value.toDouble())
            else -> try {
                CellValue.Text(value)
            } catch (_: IllegalArgumentException) {
                status = "Cell text exceeds the supported limit"
                return
            }
        }
        try {
            val updatedSheet = activeSheet.withCell(selectedAddress, selectedRecord.copy(value = parsed))
            commit(workbook.copy(sheets = workbook.sheets.map { if (it.id == activeSheet.id) updatedSheet else it }))
            status = "Saved locally in this editing session"
        } catch (_: IllegalArgumentException) {
            status = "Worksheet cell limit reached"
        }
    }

    fun select(address: CellAddress) {
        selectedAddress = address
        val value = activeSheet.cell(address).value
        formulaInput = when (value) {
            CellValue.Blank -> ""
            is CellValue.Text -> value.value
            is CellValue.Number -> value.value.toString()
            is CellValue.BooleanValue -> if (value.value) "TRUE" else "FALSE"
            is CellValue.Formula -> value.expression
            is CellValue.Error -> "#${value.code.name}!"
        }
    }

    fun updateStyle(transform: (CellStyle) -> CellStyle) {
        val current = activeSheet.cell(selectedAddress)
        val nextSheet = activeSheet.withCell(selectedAddress, current.copy(style = transform(current.style)))
        commit(workbook.copy(sheets = workbook.sheets.map { if (it.id == activeSheet.id) nextSheet else it }))
    }

    if (showSearchDialog) {
        AlertDialog(
            onDismissRequest = { showSearchDialog = false },
            title = { Text("Find in worksheet") },
            text = {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(WorkbookLimits.MAX_CELL_TEXT_LENGTH) },
                    singleLine = true,
                    placeholder = { Text("Find text", fontSize = 13.sp) }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val needle = searchQuery.trim()
                    if (needle.isEmpty()) {
                        status = "Enter text to find"
                    } else {
                        val match = activeSheet.cells.entries.asSequence()
                            .filter { (_, record) ->
                                val content = when (val value = record.value) {
                                    is CellValue.Text -> value.value
                                    is CellValue.Formula -> value.expression
                                    is CellValue.Number -> value.value.toString()
                                    is CellValue.BooleanValue -> value.value.toString()
                                    is CellValue.Error -> value.code.name
                                    CellValue.Blank -> ""
                                }
                                content.contains(needle, ignoreCase = true)
                            }
                            .minWithOrNull(compareBy({ it.key.row }, { it.key.column }))
                        if (match != null) {
                            select(match.key)
                            status = "Found " + match.key
                            showSearchDialog = false
                        } else {
                            status = "No matching cell found"
                        }
                    }
                }) { Text("Find") }
            },
            dismissButton = { TextButton(onClick = { showSearchDialog = false }) { Text("Cancel") } }
        )
    }

    if (showRename) {
        AlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text("Rename worksheet") },
            text = {
                OutlinedTextField(
                    value = renameValue,
                    onValueChange = { renameValue = it.take(WorkbookLimits.MAX_SHEET_NAME_LENGTH) },
                    singleLine = true,
                    label = { Text("Worksheet name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    try {
                        Worksheet.validateSheetName(renameValue)
                        require(workbook.sheets.none { it.id != activeSheet.id && it.name.equals(renameValue, true) })
                        commit(workbook.copy(sheets = workbook.sheets.map {
                            if (it.id == activeSheet.id) it.copy(name = renameValue) else it
                        }))
                        showRename = false
                    } catch (_: IllegalArgumentException) {
                        status = "Invalid or duplicate worksheet name"
                    }
                }) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { showRename = false }) { Text("Cancel") } }
        )
    }

    if (showNewSheet) {
        AlertDialog(
            onDismissRequest = { showNewSheet = false },
            title = { Text("New worksheet") },
            text = {
                OutlinedTextField(
                    value = newSheetName,
                    onValueChange = { newSheetName = it.take(WorkbookLimits.MAX_SHEET_NAME_LENGTH) },
                    singleLine = true,
                    label = { Text("Worksheet name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    try {
                        Worksheet.validateSheetName(newSheetName)
                        val id = "sheet-${workbook.sheets.size + 1}-${System.nanoTime()}"
                        commit(workbook.withSheet(Worksheet(id, newSheetName)).withActiveSheet(id))
                        showNewSheet = false
                    } catch (_: IllegalArgumentException) {
                        status = "Invalid or duplicate worksheet name"
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewSheet = false }) { Text("Cancel") } }
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight
        // Worksheet dimensions are stored in Excel units (column characters and row points).
        // The display conversion is intentionally stable across orientation changes.
        fun columnWidth(index: Int) = columnWidthPreviews[index] ?: ((activeSheet.columnWidths[index] ?: 8.43) * 7.5).dp
        fun rowHeight(index: Int) = rowHeightPreviews[index] ?: ((activeSheet.rowHeights[index] ?: 15.0) * 1.8).dp
        val displayColumns = if (isLandscape) 32 else 20
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            Modifier.fillMaxWidth().height(if (isLandscape) 48.dp else 56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            androidx.compose.material3.IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
                Text("×", fontSize = 26.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    workbook.name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isLandscape) {
                    Text(
                        "FORMA Sheets",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Box {
                TextButton(
                    onClick = { showWorkbookMenu = true },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) { Text("⋮", fontSize = 22.sp) }
                DropdownMenu(
                    expanded = showWorkbookMenu,
                    onDismissRequest = { showWorkbookMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("New workbook") },
                        onClick = {
                            showWorkbookMenu = false
                            commit(Workbook.blank())
                            selectedAddress = CellAddress(1, 1)
                            formulaInput = ""
                            status = "New workbook"
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Open workbook") },
                        onClick = { showWorkbookMenu = false; onOpen() }
                    )
                    DropdownMenuItem(
                        text = { Text("Save workbook") },
                        onClick = { showWorkbookMenu = false; onSave(workbook) }
                    )
                }
            }
        }


        val formulaEngine = remember(activeSheet) { FormulaEngine(activeSheet) }
        val displayRows = 500
        val gridHorizontalScroll = rememberScrollState()
        val frozenRows = activeSheet.frozenRows.coerceIn(0, displayRows - 1)
        val frozenColumns = activeSheet.frozenColumns.coerceIn(0, displayColumns - 1)
        val frozenPaneWidth = (1..frozenColumns)
            .fold(48.dp) { total, column -> total + columnWidth(column) }

        Box(Modifier.fillMaxWidth().height(32.dp).clipToBounds()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(gridHorizontalScroll)
                    .background(Color(0xFF262626))
            ) {
                GridHeaderCell("#", 48.dp)
                repeat(frozenColumns) { column ->
                    Box(
                        Modifier.width(columnWidth(column + 1)).height(32.dp)
                            .background(Color(0xFF262626))
                    )
                }
                for (column in frozenColumns until displayColumns) {
                    SheetColumnHeader(
                        column = column + 1,
                        width = columnWidth(column + 1),
                        sheetId = activeSheet.id,
                        savedWidth = activeSheet.columnWidths[column + 1],
                        density = density,
                        currentWidth = { columnWidth(column + 1) },
                        onPreview = { index, preview -> columnWidthPreviews[index] = preview },
                        onCancel = { index -> columnWidthPreviews.remove(index) },
                        onCommit = { index, finalWidth ->
                            val finalWidthUnits = (finalWidth.value.toDouble() / 7.5).coerceIn(2.0, 255.0)
                            val updatedSheet = activeSheet.copy(
                                columnWidths = activeSheet.columnWidths + (index to finalWidthUnits)
                            )
                            commit(workbook.copy(sheets = workbook.sheets.map {
                                if (it.id == activeSheet.id) updatedSheet else it
                            }))
                            columnWidthPreviews.remove(index)
                        }
                    )
                }
            }
            Row(
                Modifier.width(frozenPaneWidth).fillMaxSize().clipToBounds()
                    .background(Color(0xFF262626))
            ) {
                GridHeaderCell("#", 48.dp)
                repeat(frozenColumns) { column ->
                    SheetColumnHeader(
                        column = column + 1,
                        width = columnWidth(column + 1),
                        sheetId = activeSheet.id,
                        savedWidth = activeSheet.columnWidths[column + 1],
                        density = density,
                        currentWidth = { columnWidth(column + 1) },
                        onPreview = { index, preview -> columnWidthPreviews[index] = preview },
                        onCancel = { index -> columnWidthPreviews.remove(index) },
                        onCommit = { index, finalWidth ->
                            val finalWidthUnits = (finalWidth.value.toDouble() / 7.5).coerceIn(2.0, 255.0)
                            val updatedSheet = activeSheet.copy(
                                columnWidths = activeSheet.columnWidths + (index to finalWidthUnits)
                            )
                            commit(workbook.copy(sheets = workbook.sheets.map {
                                if (it.id == activeSheet.id) updatedSheet else it
                            }))
                            columnWidthPreviews.remove(index)
                        }
                    )
                }
            }
        }

        Column(Modifier.weight(1f)) {
            if (frozenRows > 0) {
                Column {
                    (1..frozenRows).forEach { row ->
                        SheetGridRow(
                            row = row,
                            displayColumns = displayColumns,
                            frozenColumns = frozenColumns,
                            frozenPaneWidth = frozenPaneWidth,
                            horizontalScroll = gridHorizontalScroll,
                            activeSheet = activeSheet,
                            formulaEngine = formulaEngine,
                            selectedAddress = selectedAddress,
                            rowHeight = rowHeight(row),
                            columnWidth = ::columnWidth,
                            density = density,
                            currentRowHeight = { rowHeight(row) },
                            onSelect = ::select,
                            onRowHeightPreview = { index, preview -> rowHeightPreviews[index] = preview },
                            onRowHeightCancel = { index -> rowHeightPreviews.remove(index) },
                            onRowHeightCommit = { index, finalHeight ->
                                val finalHeightPoints = (finalHeight.value.toDouble() / 1.8).coerceIn(8.0, 409.0)
                                val updatedSheet = activeSheet.copy(
                                    rowHeights = activeSheet.rowHeights + (index to finalHeightPoints)
                                )
                                commit(workbook.copy(sheets = workbook.sheets.map {
                                    if (it.id == activeSheet.id) updatedSheet else it
                                }))
                                rowHeightPreviews.remove(index)
                            }
                        )
                    }
                }
            }
            LazyColumn(Modifier.weight(1f)) {
                items((frozenRows + 1..displayRows).toList(), key = { it }) { row ->
                    SheetGridRow(
                        row = row,
                        displayColumns = displayColumns,
                        frozenColumns = frozenColumns,
                        frozenPaneWidth = frozenPaneWidth,
                        horizontalScroll = gridHorizontalScroll,
                        activeSheet = activeSheet,
                        formulaEngine = formulaEngine,
                        selectedAddress = selectedAddress,
                        rowHeight = rowHeight(row),
                        columnWidth = ::columnWidth,
                        density = density,
                        currentRowHeight = { rowHeight(row) },
                        onSelect = ::select,
                        onRowHeightPreview = { index, preview -> rowHeightPreviews[index] = preview },
                        onRowHeightCancel = { index -> rowHeightPreviews.remove(index) },
                        onRowHeightCommit = { index, finalHeight ->
                            val finalHeightPoints = (finalHeight.value.toDouble() / 1.8).coerceIn(8.0, 409.0)
                            val updatedSheet = activeSheet.copy(
                                rowHeights = activeSheet.rowHeights + (index to finalHeightPoints)
                            )
                            commit(workbook.copy(sheets = workbook.sheets.map {
                                if (it.id == activeSheet.id) updatedSheet else it
                            }))
                            rowHeightPreviews.remove(index)
                        }
                    )
                }
            }
        }


        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 8.dp, vertical = if (isLandscape) 2.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box {
                TextButton(
                    onClick = { formulaMenuExpanded = true },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) { Text("fx ▾", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface) }
                DropdownMenu(expanded = formulaMenuExpanded, onDismissRequest = { formulaMenuExpanded = false }) {
                    FormulaFunctionCatalog.all.forEach { function ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(function.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        function.syntax,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                formulaInput = "=${function.name}("
                                formulaMenuExpanded = false
                                status = "Enter arguments, then apply the formula"
                            }
                        )
                    }
                }
            }
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                Text(selectedAddress.toString(), Modifier.padding(horizontal = 7.dp, vertical = 6.dp), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            OutlinedTextField(
                value = formulaInput,
                onValueChange = { formulaInput = it.take(WorkbookLimits.MAX_FORMULA_LENGTH) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Value or formula", fontSize = 13.sp, maxLines = 1) },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
            )
            TextButton(modifier = Modifier.semantics { contentDescription = "Apply formula or cell value" }, onClick = { updateSelected(formulaInput) }) { Text("✓") }
        }

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 4.dp, vertical = if (isLandscape) 0.dp else 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            workbook.sheets.forEach { sheet ->
                Surface(
                    color = if (sheet.id == workbook.activeSheetId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.clickable {
                        workbook = workbook.withActiveSheet(sheet.id)
                        selectedAddress = CellAddress(1, 1)
                        formulaInput = ""
                    }
                ) {
                    Text(sheet.name, Modifier.padding(horizontal = 14.dp, vertical = 9.dp), fontWeight = if (sheet.id == workbook.activeSheetId) FontWeight.Bold else FontWeight.Normal)
                }
            }
            TextButton(onClick = { newSheetName = "Sheet${workbook.sheets.size + 1}"; showNewSheet = true }) { Text("+") }
            TextButton(onClick = { showRename = true; renameValue = activeSheet.name }) { Text("Rename") }
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = showRibbon,
            enter = if (motionEnabled) {
                androidx.compose.animation.fadeIn(
                    androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                ) + androidx.compose.animation.slideInVertically(
                    androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                ) { it / 10 }
            } else {
                androidx.compose.animation.EnterTransition.None
            },
            exit = if (motionEnabled) {
                androidx.compose.animation.fadeOut(
                    androidx.compose.animation.core.tween(FormaMotionPolicy.MICRO_DURATION_MS)
                )
            } else {
                androidx.compose.animation.ExitTransition.None
            }
        ) {
        androidx.compose.animation.AnimatedVisibility(
            visible = showSectionNav,
            enter = if (motionEnabled) {
                androidx.compose.animation.fadeIn(
                    androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                ) + androidx.compose.animation.slideInVertically(
                    androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                ) { it / 10 }
            } else {
                androidx.compose.animation.EnterTransition.None
            },
            exit = if (motionEnabled) {
                androidx.compose.animation.fadeOut(
                    androidx.compose.animation.core.tween(FormaMotionPolicy.MICRO_DURATION_MS)
                )
            } else {
                androidx.compose.animation.ExitTransition.None
            }
        ) {
            Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                RibbonTab.entries.forEach { tab ->
                    TextButton(
                        onClick = { ribbon = tab; showSectionNav = false },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(tab.label, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start,
                            fontWeight = if (ribbon == tab) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
        Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
            when (ribbon) {
                RibbonTab.HOME -> Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = if (isLandscape) 1.dp else 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    TextButton(onClick = {
                        if (undoStack.isNotEmpty()) {
                            redoStack.add(workbook)
                            workbook = undoStack.removeAt(undoStack.lastIndex)
                            select(selectedAddress)
                        }
                    }, enabled = undoStack.isNotEmpty()) { Text("Undo") }
                    TextButton(onClick = {
                        if (redoStack.isNotEmpty()) {
                            undoStack.add(workbook)
                            workbook = redoStack.removeAt(redoStack.lastIndex)
                            select(selectedAddress)
                        }
                    }, enabled = redoStack.isNotEmpty()) { Text("Redo") }
                    TextButton(onClick = { updateStyle { it.copy(bold = !it.bold) } }) { Text("B") }
                    TextButton(onClick = { updateStyle { it.copy(italic = !it.italic) } }) { Text("I") }
                    TextButton(onClick = { updateStyle { it.copy(underline = !it.underline) } }) { Text("U") }
                    TextButton(onClick = { updateStyle { it.copy(wrapText = !it.wrapText) } }) { Text("Wrap") }
                    TextButton(onClick = { updateStyle { it.copy(horizontalAlignment = HorizontalAlignment.LEFT) } }) { Text("Left") }
                    TextButton(onClick = { updateStyle { it.copy(horizontalAlignment = HorizontalAlignment.CENTER) } }) { Text("Center") }
                    TextButton(onClick = { updateStyle { it.copy(horizontalAlignment = HorizontalAlignment.RIGHT) } }) { Text("Right") }
                    TextButton(onClick = { updateStyle { it.copy(numberFormat = "#,##0.00") } }) { Text("Number") }
                    TextButton(onClick = { updateStyle { it.copy(numberFormat = "$#,##0.00") } }) { Text("Currency") }
                    TextButton(onClick = { updateStyle { it.copy(numberFormat = "0.00%") } }) { Text("Percent") }
                    TextButton(onClick = { updateStyle { it.copy(numberFormat = "mm-dd-yy") } }) { Text("Date") }
                    TextButton(onClick = { updateStyle { it.copy(numberFormat = "General") } }) { Text("General") }
                    TextButton(onClick = { updateStyle { it.copy(fillColorArgb = 0xFFFFE699L) } }) { Text("Fill") }
                    TextButton(onClick = { updateStyle { it.copy(textColorArgb = 0xFF1F4E78L) } }) { Text("Font color") }
                }
                RibbonTab.INSERT -> Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = if (isLandscape) 1.dp else 6.dp)) {
                    TextButton(onClick = { showNewSheet = true }) { Text("New sheet") }
                    TextButton(onClick = { status = "Charts are planned for a later compatibility milestone" }) { Text("Chart") }
                    TextButton(onClick = { status = "Table formatting is not available yet" }) { Text("Table") }
                }
                RibbonTab.DRAW -> Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = if (isLandscape) 1.dp else 6.dp)) {
                    TextButton(onClick = { status = "Drawing tools are not available yet" }) { Text("Pen") }
                    TextButton(onClick = { status = "Drawing tools are not available yet" }) { Text("Highlighter") }
                    TextButton(onClick = { status = "Drawing tools are not available yet" }) { Text("Eraser") }
                }
                RibbonTab.FORMULAS -> Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = if (isLandscape) 1.dp else 6.dp)) {
                    FormulaFunctionCatalog.quickAccess.forEach { function ->
                        TextButton(onClick = {
                            formulaInput = "=${function.name}("
                            status = "Enter arguments, then apply the formula"
                        }) { Text(function.name) }
                    }
                }
                RibbonTab.DATA -> Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = if (isLandscape) 1.dp else 6.dp)) {
                    TextButton(onClick = { status = "Sort and filter are not available yet" }) { Text("Sort") }
                    TextButton(onClick = { status = "Filter is not available yet" }) { Text("Filter") }
                }
                RibbonTab.REVIEW -> Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = if (isLandscape) 1.dp else 6.dp)) {
                    TextButton(onClick = { status = "Comments are not available yet" }) { Text("New comment") }
                }
                RibbonTab.VIEW -> Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = if (isLandscape) 1.dp else 6.dp)) {
                    TextButton(onClick = {
                        if (activeSheet.frozenRows == 0 && selectedAddress.row <= 1) {
                            status = "Select a row below the rows you want to freeze."
                        } else {
                            val next = activeSheet.copy(
                                frozenRows = if (activeSheet.frozenRows == 0) selectedAddress.row - 1 else 0
                            )
                            commit(workbook.copy(sheets = workbook.sheets.map {
                                if (it.id == activeSheet.id) next else it
                            }))
                        }
                    }) { Text(if (activeSheet.frozenRows == 0) "Freeze rows" else "Unfreeze rows") }
                    TextButton(onClick = {
                        if (activeSheet.frozenColumns == 0 && selectedAddress.column <= 1) {
                            status = "Select a column to the right of the columns you want to freeze."
                        } else {
                            val next = activeSheet.copy(
                                frozenColumns = if (activeSheet.frozenColumns == 0) selectedAddress.column - 1 else 0
                            )
                            commit(workbook.copy(sheets = workbook.sheets.map {
                                if (it.id == activeSheet.id) next else it
                            }))
                        }
                    }) { Text(if (activeSheet.frozenColumns == 0) "Freeze columns" else "Unfreeze columns") }
                    TextButton(onClick = { showRename = true; renameValue = activeSheet.name }) { Text("Rename sheet") }
                }
            }
        }
        }

        Row(
            Modifier.fillMaxWidth().height(if (isLandscape) 42.dp else 48.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!showRibbon) {
                TextButton(modifier = Modifier.semantics { contentDescription = "Show toolbar" }, onClick = { showRibbon = true; showSectionNav = false },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("▤", fontSize = 22.sp, fontWeight = FontWeight.Medium)
                }
                TextButton(modifier = Modifier.semantics { contentDescription = "Find in worksheet" }, onClick = { showSearchDialog = true },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 9.dp, vertical = 4.dp)) { Text("⌕", fontSize = 23.sp) }
                TextButton(modifier = Modifier.semantics { contentDescription = "Filter controls are not available yet" }, onClick = { status = "Filter controls are not available yet" },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 9.dp, vertical = 4.dp)) { Text("▽", fontSize = 20.sp) }
                TextButton(modifier = Modifier.semantics { contentDescription = "Apply yellow fill color to selected cells" }, onClick = { updateStyle { it.copy(fillColorArgb = 0xFFFFE699L) } },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 9.dp, vertical = 4.dp)) { Text("▰", fontSize = 19.sp, color = Color(0xFFE0B900)) }
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                TextButton(onClick = { showRibbon = true; showSectionNav = false },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("⌃", fontSize = 22.sp) }
            } else {
                TextButton(modifier = Modifier.semantics { contentDescription = "Open toolbar sections" }, onClick = { showSectionNav = !showSectionNav },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("Home", fontWeight = FontWeight.SemiBold) }
                TextButton(modifier = Modifier.semantics { contentDescription = "Suggested actions are not available yet" }, onClick = { status = "Suggested actions are not available yet" },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("♧", fontSize = 21.sp) }
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                TextButton(modifier = Modifier.semantics { contentDescription = "Undo" }, onClick = {
                    if (undoStack.isNotEmpty()) {
                        redoStack.add(workbook)
                        workbook = undoStack.removeAt(undoStack.lastIndex)
                        select(selectedAddress)
                    }
                }, enabled = undoStack.isNotEmpty(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("↶", fontSize = 22.sp) }
                TextButton(modifier = Modifier.semantics { contentDescription = "Redo" }, onClick = {
                    if (redoStack.isNotEmpty()) {
                        undoStack.add(workbook)
                        workbook = redoStack.removeAt(redoStack.lastIndex)
                        select(selectedAddress)
                    }
                }, enabled = redoStack.isNotEmpty(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("↷", fontSize = 22.sp) }
                TextButton(modifier = Modifier.semantics { contentDescription = "Hide toolbar" }, onClick = { showRibbon = false; showSectionNav = false },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 7.dp, vertical = 4.dp)) { Text("⌄", fontSize = 20.sp) }
            }
        }
        FormaMotionStatusText(
            text = status,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = if (isLandscape) 1.dp else 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        }
    }
}

@Composable
private fun GridHeaderCell(
    label: String,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp = 32.dp
) {
    Box(
        Modifier.width(width).height(height).background(Color(0xFF262626))
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant).padding(horizontal = 5.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}


@Composable
private fun SheetColumnHeader(
    column: Int,
    width: androidx.compose.ui.unit.Dp,
    sheetId: String,
    savedWidth: Double?,
    density: androidx.compose.ui.unit.Density,
    currentWidth: () -> androidx.compose.ui.unit.Dp,
    onPreview: (Int, androidx.compose.ui.unit.Dp) -> Unit,
    onCancel: (Int) -> Unit,
    onCommit: (Int, androidx.compose.ui.unit.Dp) -> Unit
) {
    Box(Modifier.width(width).height(32.dp)) {
        GridHeaderCell(columnLabel(column), width)
        Box(
            Modifier.align(Alignment.CenterEnd).width(12.dp).fillMaxSize()
                .pointerInput(sheetId, column, savedWidth) {
                    detectDragGestures(
                        onDragEnd = { onCommit(column, currentWidth()) },
                        onDragCancel = { onCancel(column) }
                    ) { change, drag ->
                        change.consume()
                        val delta = with(density) { drag.x.toDp() }
                        onPreview(column, (currentWidth() + delta).coerceIn(40.dp, 320.dp))
                    }
                }
        ) {
            Box(
                Modifier.align(Alignment.CenterEnd).width(2.dp).fillMaxSize()
                    .background(Color(0xFF858585))
            )
        }
    }
}

@Composable
private fun SheetRowHeader(
    row: Int,
    height: androidx.compose.ui.unit.Dp,
    sheetId: String,
    savedHeight: Double?,
    density: androidx.compose.ui.unit.Density,
    currentHeight: () -> androidx.compose.ui.unit.Dp,
    onPreview: (Int, androidx.compose.ui.unit.Dp) -> Unit,
    onCancel: (Int) -> Unit,
    onCommit: (Int, androidx.compose.ui.unit.Dp) -> Unit
) {
    Box(Modifier.width(48.dp).height(height)) {
        GridHeaderCell(row.toString(), 48.dp, height)
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(10.dp)
                .pointerInput(sheetId, row, savedHeight) {
                    detectDragGestures(
                        onDragEnd = { onCommit(row, currentHeight()) },
                        onDragCancel = { onCancel(row) }
                    ) { change, drag ->
                        change.consume()
                        val delta = with(density) { drag.y.toDp() }
                        onPreview(row, (currentHeight() + delta).coerceIn(24.dp, 120.dp))
                    }
                }
        ) {
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth(0.35f)
                    .height(2.dp).background(Color(0xFF858585))
            )
        }
    }
}

@Composable
private fun SheetGridCell(
    address: CellAddress,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    record: CellRecord,
    formulaEngine: FormulaEngine,
    selected: Boolean,
    onSelect: (CellAddress) -> Unit
) {
    val raw = record.value
    val evaluated = if (raw is CellValue.Formula) formulaEngine.evaluate(address) else raw
    val display = formatCellValue(evaluated, record.style)
    val decoration = when {
        record.style.underline && record.style.strikeThrough ->
            TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
        record.style.underline -> TextDecoration.Underline
        record.style.strikeThrough -> TextDecoration.LineThrough
        else -> TextDecoration.None
    }
    Box(
        Modifier.width(width).height(height)
            .background(Color.White)
            .border(
                width = if (selected) 2.dp else 0.5.dp,
                color = if (selected) Color(0xFF217346) else Color(0xFFD9D9D9)
            )
            .clickable { onSelect(address) }
            .padding(horizontal = 5.dp, vertical = 8.dp),
        contentAlignment = when (record.style.verticalAlignment) {
            VerticalAlignment.TOP -> Alignment.TopStart
            VerticalAlignment.CENTER -> Alignment.Center
            VerticalAlignment.BOTTOM -> Alignment.BottomStart
        }
    ) {
        Text(
            display,
            fontSize = record.style.fontSizeSp.sp,
            maxLines = if (record.style.wrapText) 3 else 1,
            softWrap = record.style.wrapText,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (record.style.bold) FontWeight.Bold else FontWeight.Normal,
            fontStyle = if (record.style.italic) FontStyle.Italic else FontStyle.Normal,
            textDecoration = decoration,
            textAlign = when (record.style.horizontalAlignment) {
                HorizontalAlignment.LEFT, HorizontalAlignment.GENERAL -> TextAlign.Start
                HorizontalAlignment.CENTER -> TextAlign.Center
                HorizontalAlignment.RIGHT -> TextAlign.End
            },
            color = if (record.style.textColorArgb != null) Color(record.style.textColorArgb.toInt()) else Color(0xFF111111)
        )
    }
}

@Composable
private fun SheetGridRow(
    row: Int,
    displayColumns: Int,
    frozenColumns: Int,
    frozenPaneWidth: androidx.compose.ui.unit.Dp,
    horizontalScroll: androidx.compose.foundation.ScrollState,
    activeSheet: Worksheet,
    formulaEngine: FormulaEngine,
    selectedAddress: CellAddress,
    rowHeight: androidx.compose.ui.unit.Dp,
    columnWidth: (Int) -> androidx.compose.ui.unit.Dp,
    density: androidx.compose.ui.unit.Density,
    currentRowHeight: () -> androidx.compose.ui.unit.Dp,
    onSelect: (CellAddress) -> Unit,
    onRowHeightPreview: (Int, androidx.compose.ui.unit.Dp) -> Unit,
    onRowHeightCancel: (Int) -> Unit,
    onRowHeightCommit: (Int, androidx.compose.ui.unit.Dp) -> Unit
) {
    Box(Modifier.fillMaxWidth().height(rowHeight).clipToBounds()) {
        Row(Modifier.fillMaxWidth().horizontalScroll(horizontalScroll)) {
            Box(Modifier.width(48.dp).height(rowHeight))
            repeat(frozenColumns) { columnIndex ->
                Box(
                    Modifier.width(columnWidth(columnIndex + 1)).height(rowHeight)
                        .background(Color.White)
                )
            }
            for (columnIndex in frozenColumns until displayColumns) {
                val column = columnIndex + 1
                val address = CellAddress(row, column)
                SheetGridCell(
                    address = address,
                    width = columnWidth(column),
                    height = rowHeight,
                    record = activeSheet.cell(address),
                    formulaEngine = formulaEngine,
                    selected = selectedAddress == address,
                    onSelect = onSelect
                )
            }
        }

        // The overlay keeps row numbers and frozen cells stationary while the
        // underlying worksheet row shares one horizontal scroll position.
        Row(Modifier.width(frozenPaneWidth).fillMaxHeight().clipToBounds()) {
            SheetRowHeader(
                row = row,
                height = rowHeight,
                sheetId = activeSheet.id,
                savedHeight = activeSheet.rowHeights[row],
                density = density,
                currentHeight = currentRowHeight,
                onPreview = onRowHeightPreview,
                onCancel = onRowHeightCancel,
                onCommit = onRowHeightCommit
            )
            repeat(frozenColumns) { columnIndex ->
                val column = columnIndex + 1
                val address = CellAddress(row, column)
                SheetGridCell(
                    address = address,
                    width = columnWidth(column),
                    height = rowHeight,
                    record = activeSheet.cell(address),
                    formulaEngine = formulaEngine,
                    selected = selectedAddress == address,
                    onSelect = onSelect
                )
            }
        }
    }
}

private fun formatCellValue(value: CellValue, style: CellStyle): String = when (value) {
    CellValue.Blank -> ""
    is CellValue.Text -> value.value
    is CellValue.BooleanValue -> if (value.value) "TRUE" else "FALSE"
    is CellValue.Error -> "#${value.code.name}!"
    is CellValue.Formula -> value.expression
    is CellValue.Number -> try {
        when (style.numberFormat) {
            "General" -> if (value.value % 1.0 == 0.0) value.value.toLong().toString() else value.value.toString()
            "mm-dd-yy" -> LocalDate.of(1899, 12, 30).plusDays(floor(value.value).toLong()).format(DateTimeFormatter.ofPattern("MM-dd-yy"))
            else -> DecimalFormat(style.numberFormat).format(value.value)
        }
    } catch (_: Exception) { value.value.toString() }
}
private fun columnLabel(column: Int): String {
    var current = column
    val result = StringBuilder()
    while (current > 0) {
        val remainder = (current - 1) % 26
        result.append(('A'.code + remainder).toChar())
        current = (current - 1) / 26
    }
    return result.reverse().toString()
}
