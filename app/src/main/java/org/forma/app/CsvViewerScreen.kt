package org.forma.app

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private suspend fun loadCsv(context: Context, uri: Uri): List<List<String>> = withContext(Dispatchers.IO) {
    val input = context.contentResolver.openInputStream(uri)
        ?: throw IllegalStateException("FORMA could not open this CSV file.")
    val bytes = input.use { stream ->
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            total += count
            require(total <= 1_048_576) { "This CSV is larger than FORMA's 1 MB preview limit." }
            output.write(buffer, 0, count)
        }
        output.toByteArray()
    }
    CsvDocument.parse(bytes.toString(Charsets.UTF_8))
}

@Composable
fun CsvViewerScreen(uri: Uri, onClose: () -> Unit) {
    val context = LocalContext.current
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
