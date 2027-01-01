package org.forma.app

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.nio.charset.CharacterCodingException

internal object FormaAiPalette {
    val SlateBlue = Color(0xFF315C75)
    val SageGreen = Color(0xFF557D78)
    val Rust = Color(0xFFB5380C)
    val LightBackground = Color(0xFFF5F7F8)
    val DarkBackground = Color(0xFF10171D)
    val LightSurface = Color(0xFFFFFFFF)
    val DarkSurface = Color(0xFF1A252D)
    val LightSurfaceVariant = Color(0xFFEAF0F2)
    val DarkSurfaceVariant = Color(0xFF24333D)
    val LightText = Color(0xFF17232B)
    val DarkText = Color(0xFFF1F5F6)
    val LightMuted = Color(0xFF52636C)
    val DarkMuted = Color(0xFFB5C1C7)
}

internal object FormaAiTextNoteReader {
    const val MAX_TEXT_BYTES = 40 * 1024
    const val MAX_TEXT_CHARS = 10_000

    fun read(input: InputStream): String {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(4 * 1024)
        var totalBytes = 0

        while (true) {
            val count = input.read(buffer)
            if (count < 0) break

            if (count == 0) {
                val nextByte = input.read()
                if (nextByte < 0) break
                require(totalBytes < MAX_TEXT_BYTES) {
                    "Selected text note exceeds the supported size."
                }
                output.write(nextByte)
                totalBytes++
                continue
            }

            require(count <= MAX_TEXT_BYTES - totalBytes) {
                "Selected text note exceeds the supported size."
            }
            output.write(buffer, 0, count)
            totalBytes += count
        }

        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        val decoded = try {
            decoder.decode(ByteBuffer.wrap(output.toByteArray())).toString()
        } catch (failure: CharacterCodingException) {
            throw IllegalArgumentException("Selected text note is not valid UTF-8.", failure)
        }

        require(decoded.isNotBlank()) { "Selected text note is empty." }
        require(decoded.length <= MAX_TEXT_CHARS) {
            "Selected text note exceeds the supported character limit."
        }
        require(decoded.none { it.isISOControl() && it != '\n' && it != '\r' && it != '\t' }) {
            "Selected text note contains unsupported control characters."
        }
        return decoded
    }
}

internal fun isFormaAiSupportedLocalTextProvider(authority: String?): Boolean =
    authority == "com.android.externalstorage.documents" ||
        authority == "com.android.providers.downloads.documents" ||
        authority == "com.android.providers.media.documents"

internal fun readFormaAiSelectedTextNote(context: Context, uri: Uri): String {
    require(RecentDocumentStore.isValidDocumentUri(uri.toString())) {
        "Selected document reference is not supported."
    }
    require(isFormaAiSupportedLocalTextProvider(uri.authority)) {
        "Choose a text note stored on this device. Connected providers are not supported."
    }
    val mimeType = context.contentResolver.getType(uri)
        ?.substringBefore(';')
        ?.trim()
    require(mimeType.equals("text/plain", ignoreCase = true)) {
        "Choose a plain-text note."
    }
    val input = context.contentResolver.openInputStream(uri)
        ?: throw IllegalStateException("Selected text note could not be opened.")
    return input.use(FormaAiTextNoteReader::read)
}

@Composable
internal fun FormaAiHomeScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val pageBackground = if (isDark) FormaAiPalette.DarkBackground else FormaAiPalette.LightBackground
    val surfaceColor = if (isDark) FormaAiPalette.DarkSurface else FormaAiPalette.LightSurface
    val surfaceVariant = if (isDark) FormaAiPalette.DarkSurfaceVariant else FormaAiPalette.LightSurfaceVariant
    val foreground = if (isDark) FormaAiPalette.DarkText else FormaAiPalette.LightText
    val muted = if (isDark) FormaAiPalette.DarkMuted else FormaAiPalette.LightMuted

    var studySets by remember { mutableStateOf(emptyList<StudySet>()) }
    var isStudyLoading by remember { mutableStateOf(true) }
    var studyLoadFailed by remember { mutableStateOf(false) }
    var selectedStudySetId by remember { mutableStateOf<String?>(null) }

    var selectedWorkText by remember { mutableStateOf<String?>(null) }
    var isWorkLoading by remember { mutableStateOf(false) }
    var workStatus by remember { mutableStateOf<String?>(null) }
    var researchQuery by remember { mutableStateOf("") }
    var researchStatus by remember { mutableStateOf<String?>(null) }
    var showResearchDisclosure by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            val loadedSets = withContext(Dispatchers.IO) { StudySetStore.load(context) }
            studySets = loadedSets.filter { it.notes.isNotBlank() }
            studyLoadFailed = false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            studyLoadFailed = true
            Log.w("FormaAiPilot", "Encrypted Study Studio context could not be loaded.")
        } finally {
            isStudyLoading = false
        }
    }

    val selectedStudySet = studySets.firstOrNull { it.id == selectedStudySetId }
    val openTextNote = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            selectedWorkText = null
            workStatus = "Checking the selected on-device text note."
            isWorkLoading = true
            scope.launch {
                try {
                    selectedWorkText = withContext(Dispatchers.IO) {
                        readFormaAiSelectedTextNote(context, uri)
                    }
                    workStatus = "Text note selected. Review the exact content below before any future AI operation."
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    selectedWorkText = null
                    workStatus = "This source could not be accepted. Choose a plain-text note stored on this device."
                    Log.w("FormaAiPilot", "Selected Work context failed local validation.")
                } finally {
                    isWorkLoading = false
                }
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = pageBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        "FORMA AI",
                        color = foreground,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Local-first AI workspace preview; generation is not configured",
                        color = muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                TextButton(onClick = onClose) {
                    Text("Close", color = foreground)
                }
            }

            FormaAiSectionCard(
                title = "STUDY",
                subtitle = "Planned: understand lessons, revise and prepare for examinations.",
                accent = FormaAiPalette.SlateBlue,
                surfaceColor = surfaceColor,
                foreground = foreground,
                muted = muted
            ) {
                Text(
                    "Explain selected Study Studio notes",
                    color = foreground,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                when {
                    isStudyLoading -> Text("Loading the encrypted Study Studio library…", color = muted)
                    studyLoadFailed -> Text(
                        "Secure Study Studio storage is unavailable. Your notes were not loaded.",
                        color = foreground
                    )
                    studySets.isEmpty() -> Text(
                        "No saved Study Studio notes are available. Create or save notes in Study Studio first.",
                        color = muted
                    )
                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            studySets.forEach { set ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = selectedStudySetId == set.id,
                                            onClick = { selectedStudySetId = set.id },
                                            role = Role.RadioButton
                                        )
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedStudySetId == set.id,
                                        onClick = null
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            set.title,
                                            color = foreground,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            set.notes.length.toString() + " characters of saved notes",
                                            color = muted,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedStudySet != null) {
                    HorizontalDivider(color = muted.copy(alpha = 0.25f))
                    Text(
                        "Context preview · " + selectedStudySet.title,
                        color = foreground,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 190.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {
                            Text(selectedStudySet.notes, color = foreground, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = FormaAiPalette.SlateBlue.copy(alpha = 0.28f),
                        disabledContentColor = foreground
                    )
                ) {
                    Text("Explain selected notes")
                }
                Text(
                    "Local AI runtime is not configured. No AI generation is running; the selected notes remain on this device.",
                    color = muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            FormaAiSectionCard(
                title = "WORK",
                subtitle = "Planned: turn selected notes into a structured report outline.",
                accent = FormaAiPalette.SageGreen,
                surfaceColor = surfaceColor,
                foreground = foreground,
                muted = muted
            ) {
                Text(
                    "Create a report outline from selected notes",
                    color = foreground,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Choose a plain-text note stored on this device. Connected or cloud document providers are not supported.",
                    color = muted,
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedButton(
                    onClick = { openTextNote.launch(arrayOf("text/plain")) },
                    enabled = !isWorkLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isWorkLoading) "Checking selected note…" else "Choose an on-device text note")
                }
                val workText = selectedWorkText
                if (workText != null) {
                    HorizontalDivider(color = muted.copy(alpha = 0.25f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Selected text note · " + workText.length + " characters",
                            color = foreground,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = {
                            selectedWorkText = null
                            workStatus = null
                        }) {
                            Text("Clear", color = foreground)
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 190.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {
                            Text(workText, color = foreground, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = FormaAiPalette.SageGreen.copy(alpha = 0.30f),
                        disabledContentColor = foreground.copy(alpha = 0.65f)
                    )
                ) {
                    Text("Create report outline")
                }
                Text(
                    "Local AI runtime is not configured. The selected note stays temporary in memory and is not sent anywhere.",
                    color = muted,
                    style = MaterialTheme.typography.bodySmall
                )
                workStatus?.let {
                    Text(it, color = muted, style = MaterialTheme.typography.bodySmall)
                }
            }

            FormaAiSectionCard(
                title = "RESEARCH",
                subtitle = "Search outside FORMA and review sources in the app you choose.",
                accent = FormaAiPalette.Rust,
                surfaceColor = surfaceColor,
                foreground = foreground,
                muted = muted
            ) {
                Text(
                    "Search opens outside FORMA. Only the query below is sent to the search app you choose; " +
                        "your Study Studio notes and selected work documents are not attached.",
                    color = foreground,
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = researchQuery,
                    onValueChange = {
                        researchQuery = FormaResearchQueryPolicy.limitInput(it)
                        researchStatus = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("What do you want to research?") },
                    supportingText = { Text("Up to ${FormaResearchQueryPolicy.MAX_QUERY_CHARS} characters. Do not enter private or sensitive information.") },
                    singleLine = true,
                    maxLines = 1
                )
                Button(
                    onClick = {
                        val validated = FormaResearchQueryPolicy.validate(researchQuery)
                        if (validated == null) {
                            researchStatus = "Enter a valid search query without control characters."
                        } else {
                            researchQuery = validated
                            showResearchDisclosure = true
                            researchStatus = null
                        }
                    },
                    enabled = researchQuery.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = FormaAiPalette.Rust)
                ) {
                    Text("Search online")
                }
                Text(
                    "Search results remain in the external app. Source import into FORMA is not available in this build. " +
                        "No search results or private notes are returned to FORMA; local AI synthesis is not configured.",
                    color = muted,
                    style = MaterialTheme.typography.bodySmall
                )
                researchStatus?.let {
                    Text(it, color = muted, style = MaterialTheme.typography.bodySmall)
                }
                if (showResearchDisclosure) {
                    AlertDialog(
                        onDismissRequest = { showResearchDisclosure = false },
                        title = { Text("Search outside FORMA?") },
                        text = {
                            Text(
                                text = "FORMA will open the Android search chooser with your query. " +
                                    "The search app or provider you select may receive and retain the query, " +
                                    "your IP address and other data under its own policies. FORMA does not " +
                                    "send your documents or notes. Your internet provider may charge for data. " +
                                    "Continue only if this query contains no private or sensitive information.",
                                modifier = Modifier
                                    .heightIn(max = 240.dp)
                                    .verticalScroll(rememberScrollState())
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showResearchDisclosure = false
                                    val query = FormaResearchQueryPolicy.validate(researchQuery)
                                    if (query != null) {
                                        try {
                                            val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                                                putExtra(SearchManager.QUERY, query)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(searchIntent, "Choose search app")
                                            )
                                            researchStatus = "Search chooser opened. The query is sent only if you select a search app."
                                        } catch (_: ActivityNotFoundException) {
                                            researchStatus = "No compatible search app was found. Open your browser and search manually."
                                        } catch (_: SecurityException) {
                                            researchStatus = "The selected search app could not be opened. Open your browser and search manually."
                                        }
                                    } else {
                                        researchStatus = "The query changed and is no longer valid. Review it and try again."
                                    }
                                }
                            ) {
                                Text("Continue")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showResearchDisclosure = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, FormaAiPalette.Rust.copy(alpha = 0.45f)),
                colors = CardDefaults.cardColors(containerColor = surfaceColor)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "AI STATUS · NOT CONFIGURED",
                        color = foreground,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "This screen is the pilot interface only. No model, inference engine, cloud service or simulated response is connected. Study Studio and the rest of FORMA remain usable without AI.",
                        color = muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun FormaAiSectionCard(
    title: String,
    subtitle: String,
    accent: Color,
    surfaceColor: Color,
    foreground: Color,
    muted: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.40f)),
        colors = CardDefaults.cardColors(containerColor = surfaceColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.padding(top = 2.dp),
                    shape = RoundedCornerShape(3.dp),
                    color = accent
                ) {
                    Spacer(modifier = Modifier.padding(horizontal = 2.dp, vertical = 14.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, color = foreground, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            content()
        }
    }
}
