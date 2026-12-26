package org.forma.app.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

private enum class RibbonTab(val title: String) {
    HOME("Home"), INSERT("Insert"), FORMULAS("Formulas"),
    DATA("Data"), REVIEW("Review"), VIEW("View")
}

/** Excel-familiar mobile workbook editor. Unsupported commands are explicitly labelled. */
@Composable
fun FormaSheetsEditorScreen(
    initialWorkbook: Workbook = Workbook.blank(),
    onClose: () -> Unit,
    onWorkbookChanged: (Workbook) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycle = (context as? ComponentActivity)?.lifecycle
    val saveScope = rememberCoroutineScope()
    var workbook by remember { mutableStateOf(WorkbookDraftStore.load(context) ?: initialWorkbook) }
    val latestWorkbook by rememberUpdatedState(workbook)
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                saveScope.launch(Dispatchers.IO) {
                    WorkbookDraftStore.save(context, latestWorkbook)
                }
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }
    LaunchedEffect(workbook) {
        delay(350)
        withContext(Dispatchers.IO) {
            WorkbookDraftStore.save(context, workbook)
        }
    }
    var selected by remember { mutableStateOf(CellAddress(1, 1)) }
    var input by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(RibbonTab.HOME) }
    var renameId by remember { mutableStateOf<String?>(null) }
    var renameText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    val undo = remember { mutableStateListOf<Workbook>() }
    val redo = remember { mutableStateListOf<Workbook>() }
    val sheet = workbook.activeSheet()
    val record = sheet.cell(selected)
    val formulaEngine = remember(sheet) { FormulaEngine(sheet) }
    val result = remember(formulaEngine, selected) { formulaEngine.evaluate(selected) }
    LaunchedEffect(sheet.id, selected, record.value) {
        input = record.value.editorText()
    }

    fun publish(next: Workbook) {
        if (next == workbook) return
        undo.add(workbook)
        if (undo.size > 100) undo.removeAt(0)
        redo.clear()
        workbook = next
        onWorkbookChanged(next)
    }

    fun select(address: CellAddress) {
        selected = address
        input = when (val value = sheet.cell(address).value) {
            is CellValue.Text -> value.value
            is CellValue.Number -> value.value.toString()
            is CellValue.BooleanValue -> if (value.value) "TRUE" else "FALSE"
            is CellValue.Formula -> value.expression
            else -> ""
        }
    }

    fun applyInput() {
        try {
            val value = when {
                input.isBlank() -> CellValue.Blank
                input.startsWith("=") -> CellValue.Formula(input)
                input.equals("TRUE", true) -> CellValue.BooleanValue(true)
                input.equals("FALSE", true) -> CellValue.BooleanValue(false)
                input.toDoubleOrNull()?.isFinite() == true -> CellValue.Number(input.toDouble())
                else -> CellValue.Text(input)
            }
            val changed = sheet.withCell(selected, CellRecord(value, record.style))
            publish(workbook.copy(sheets = workbook.sheets.map { if (it.id == sheet.id) changed else it }))
            message = "Updated ${selected}"
        } catch (failure: IllegalArgumentException) {
            message = failure.message ?: "Invalid cell value."
        } catch (_: Exception) {
            message = "FORMA could not update this cell."
        }
    }

    fun styleSelected(transform: (CellStyle) -> CellStyle) {
        val changed = sheet.withCell(selected, CellRecord(record.value, transform(record.style)))
        publish(workbook.copy(sheets = workbook.sheets.map { if (it.id == sheet.id) changed else it }))
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = {
                WorkbookDraftStore.save(context, workbook)
                onClose()
            }) { Text("Close") }
            Column(Modifier.weight(1f)) {
                Text(workbook.name, fontWeight = FontWeight.SemiBold)
                Text("Workbook", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(enabled = undo.isNotEmpty(), onClick = {
                if (undo.isNotEmpty()) {
                    redo.add(workbook)
                    workbook = undo.removeAt(undo.lastIndex)
                    onWorkbookChanged(workbook)
                    input = workbook.activeSheet().cell(selected).value.editorText()
                }
            }) { Text("Undo") }
            TextButton(enabled = redo.isNotEmpty(), onClick = {
                if (redo.isNotEmpty()) {
                    undo.add(workbook)
                    workbook = redo.removeAt(redo.lastIndex)
                    onWorkbookChanged(workbook)
                    input = workbook.activeSheet().cell(selected).value.editorText()
                }
            }) { Text("Redo") }
        }

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.surfaceVariant)) {
            RibbonTab.values().forEach { item ->
                TextButton(onClick = { tab = item }) {
                    Text(item.title, fontWeight = if (tab == item) FontWeight.Bold else FontWeight.Normal,
                        color = if (tab == item) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (tab) {
                RibbonTab.HOME -> {
                    TextButton(onClick = { styleSelected { it.copy(bold = !it.bold) } }) { Text("B") }
                    TextButton(onClick = { styleSelected { it.copy(italic = !it.italic) } }) { Text("Italic") }
                    TextButton(onClick = { styleSelected { it.copy(underline = !it.underline) } }) { Text("Underline") }
                    TextButton(onClick = { styleSelected { it.copy(horizontalAlignment = HorizontalAlignment.LEFT) } }) { Text("Left") }
                    TextButton(onClick = { styleSelected { it.copy(horizontalAlignment = HorizontalAlignment.CENTER) } }) { Text("Center") }
                    TextButton(onClick = { styleSelected { it.copy(horizontalAlignment = HorizontalAlignment.RIGHT) } }) { Text("Right") }
                }
                RibbonTab.INSERT -> Text("Select a cell, then enter content in the formula bar.")
                RibbonTab.FORMULAS -> listOf("SUM", "AVERAGE", "MIN", "MAX", "COUNT", "IF").forEach { fn ->
                    TextButton(onClick = { input = "=${fn}(" }) { Text(fn) }
                }
                RibbonTab.DATA -> Text("Sort and filters: not implemented")
                RibbonTab.REVIEW -> Text("Comments and protection: not implemented")
                RibbonTab.VIEW -> Text("Freeze panes and zoom: not implemented")
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(selected.toString(), Modifier.padding(10.dp), fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f).padding(start = 8.dp),
                singleLine = true,
                label = { Text("Formula bar") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
            Button(onClick = ::applyInput, modifier = Modifier.padding(start = 6.dp)) { Text("Apply") }
        }
        Text("fx   ${result.displayText()}", Modifier.padding(horizontal = 12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        val columns = 1..12
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.surfaceVariant)) {
            Box(Modifier.width(44.dp).height(32.dp), contentAlignment = Alignment.Center) { Text("#") }
            columns.forEach { col ->
                Box(Modifier.width(104.dp).height(32.dp).border(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    contentAlignment = Alignment.Center) {
                    Text(CellAddress(1, col).toString().dropLastWhile(Char::isDigit),
                        style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        LazyColumn(Modifier.weight(1f)) {
            items((1..60).toList(), key = { it }) { row ->
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    Box(Modifier.width(44.dp).height(40.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        contentAlignment = Alignment.Center) {
                        Text(row.toString(), style = MaterialTheme.typography.labelSmall)
                    }
                    columns.forEach { col ->
                        val address = CellAddress(row, col)
                        val cell = sheet.cell(address)
                        val value = if (cell.value is CellValue.Formula) {
                            formulaEngine.evaluate(address).displayText()
                        } else cell.value.displayText()
                        val selectedCell = address == selected
                        Box(
                            Modifier.width(104.dp).height(40.dp)
                                .background(if (selectedCell) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface)
                                .border(if (selectedCell) 1.5.dp else 0.5.dp,
                                    if (selectedCell) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant)
                                .clickable { select(address) }.padding(horizontal = 5.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(value, maxLines = 1, style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (cell.style.bold) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.surfaceVariant),
            verticalAlignment = Alignment.CenterVertically) {
            workbook.sheets.forEach { item ->
                TextButton(onClick = {
                    workbook = workbook.withActiveSheet(item.id)
                    selected = CellAddress(1, 1)
                    input = workbook.activeSheet().cell(selected).value.editorText()
                }) {
                    Text(item.name, fontWeight = if (item.id == workbook.activeSheetId) FontWeight.Bold
                        else FontWeight.Normal)
                }
                TextButton(onClick = { renameId = item.id; renameText = item.name }) { Text("Rename") }
            }
            TextButton(onClick = {
                try {
                    val nextIndex = workbook.sheets.size + 1
                    val next = Worksheet("sheet-${nextIndex}", "Sheet${nextIndex}")
                    publish(workbook.withSheet(next).withActiveSheet(next.id))
                    selected = CellAddress(1, 1)
                    input = ""
                } catch (failure: IllegalArgumentException) {
                    message = failure.message ?: "Could not add worksheet."
                }
            }) { Text("+ Sheet") }
        }
        message?.let { Text(it, Modifier.padding(8.dp), style = MaterialTheme.typography.labelSmall) }
    }

    if (renameId != null) {
        AlertDialog(
            onDismissRequest = { renameId = null },
            title = { Text("Rename worksheet") },
            text = {
                OutlinedTextField(value = renameText, onValueChange = {
                    renameText = it.take(WorkbookLimits.MAX_SHEET_NAME_LENGTH)
                }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    try {
                        Worksheet.validateSheetName(renameText)
                        val id = renameId
                        publish(workbook.copy(sheets = workbook.sheets.map {
                            if (it.id == id) it.copy(name = renameText) else it
                        }))
                        renameId = null
                        message = "Worksheet renamed"
                    } catch (failure: IllegalArgumentException) {
                        message = failure.message ?: "Invalid worksheet name."
                    }
                }) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { renameId = null }) { Text("Cancel") } }
        )
    }
}

private fun CellValue.editorText(): String = when (this) {
    is CellValue.Text -> value
    is CellValue.Number -> value.toString()
    is CellValue.BooleanValue -> if (value) "TRUE" else "FALSE"
    is CellValue.Formula -> expression
    else -> ""
}

private fun CellValue.displayText(): String = when (this) {
    CellValue.Blank -> ""
    is CellValue.Text -> value
    is CellValue.Number -> value.toString()
    is CellValue.BooleanValue -> if (value) "TRUE" else "FALSE"
    is CellValue.Formula -> expression
    is CellValue.Error -> when (code) {
        ErrorCode.DIV_ZERO -> "#DIV/0!"
        ErrorCode.REF -> "#REF!"
        ErrorCode.NAME -> "#NAME?"
        ErrorCode.NUM -> "#NUM!"
        ErrorCode.NA -> "#N/A"
        ErrorCode.CIRCULAR -> "#CIRCULAR!"
        else -> "#VALUE!"
    }
}
