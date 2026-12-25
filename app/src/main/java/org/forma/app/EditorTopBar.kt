package org.forma.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Shared editor header with text-labelled navigation and primary action. */
@Composable
fun EditorTopBar(
    title: String,
    status: String,
    actionLabel: String,
    onBack: () -> Unit,
    onAction: () -> Unit,
    actionEnabled: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Column(
            modifier = Modifier.weight(1f).widthIn(min = 0.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(\n                title,\n                style = MaterialTheme.typography.titleLarge,\n                maxLines = 1,\n                overflow = TextOverflow.Ellipsis\n            )
            Text(
                status,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        TextButton(onClick = onAction, enabled = actionEnabled) { Text(actionLabel) }
    }
}
