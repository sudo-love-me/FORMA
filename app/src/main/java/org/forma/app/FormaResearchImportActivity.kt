package org.forma.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Narrow Android Sharesheet target for user-selected research text.
 *
 * The imported content is held only in this Activity's memory. It is not saved, logged,
 * fetched, forwarded, or sent to an inference runtime.
 */
class FormaResearchImportActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val validation = try {
            val incomingIntent = intent
            val clipData = incomingIntent?.clipData
            var clipDataHasUri = false
            var clipDataHasIntent = false
            var clipDataInvalid = false
            val clipDataText: List<CharSequence?>? = if (clipData == null) {
                null
            } else if (clipData.itemCount !in 1..FormaResearchImportPolicy.MAX_CLIP_ITEMS) {
                clipDataInvalid = true
                emptyList()
            } else {
                buildList {
                    for (index in 0 until clipData.itemCount) {
                        val item = clipData.getItemAt(index)
                        if (item.uri != null) clipDataHasUri = true
                        if (item.intent != null) clipDataHasIntent = true
                        add(item.text)
                    }
                }
            }

            FormaResearchImportPolicy.validate(
                action = incomingIntent?.action,
                mimeType = incomingIntent?.type,
                text = incomingIntent?.getCharSequenceExtra(Intent.EXTRA_TEXT),
                subject = incomingIntent?.getCharSequenceExtra(Intent.EXTRA_SUBJECT),
                hasStream = incomingIntent?.hasExtra(Intent.EXTRA_STREAM) == true,
                hasDataUri = incomingIntent?.data != null,
                clipDataText = clipDataText,
                clipDataHasUri = clipDataHasUri,
                clipDataHasIntent = clipDataHasIntent,
                clipDataInvalid = clipDataInvalid
            )
        } catch (_: Exception) {
            FormaResearchImportPolicy.Result.Rejected(
                FormaResearchImportPolicy.Rejection.UNSUPPORTED_PAYLOAD
            )
        }

        val preferences = getSharedPreferences("forma_preferences", MODE_PRIVATE)
        val darkTheme = when (preferences.getString("theme_mode", "dark")) {
            "light" -> false
            else -> true
        }
        val storedFontScale = preferences.getFloat("font_scale", 1f)
        val fontScale = if (storedFontScale.isFinite()) storedFontScale.coerceIn(0.85f, 1.2f) else 1f

        setContent {
            FormaTheme(darkTheme = darkTheme, fontScale = fontScale) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    when (validation) {
                        is FormaResearchImportPolicy.Result.Rejected -> {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Cannot import this share", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "FORMA accepts bounded plain text only. This item was not imported.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                OutlinedButton(onClick = { finish() }) { Text("Close") }
                            }
                        }
                        is FormaResearchImportPolicy.Result.Accepted -> {
                            val source = validation.source
                            var confirmed by remember { mutableStateOf(false) }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Review research source", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "This content came from another app. Treat it as unverified source material.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                source.title?.let {
                                    Text(it, style = MaterialTheme.typography.titleMedium)
                                }
                                source.httpsUrl?.let {
                                    Text("Source URL: $it", style = MaterialTheme.typography.bodySmall)
                                }
                                if (source.isUrlOnly) {
                                    Text(
                                        "Only a link was shared. FORMA will not open or download it automatically. " +
                                            "Return to your browser and share selected page text.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                } else {
                                    Text(
                                        "Selected text · ${source.text.length} characters",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Surface(
                                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        Text(
                                            source.text,
                                            modifier = Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                if (confirmed) {
                                    Text(
                                        "Source confirmed for this temporary session. Local AI research generation is not configured yet. " +
                                            "The source will be discarded when this screen closes.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                } else if (!source.isUrlOnly) {
                                    Button(
                                        onClick = { confirmed = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Confirm source for this session")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { finish() },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (confirmed) "Close and discard session" else "Discard source")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
