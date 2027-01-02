package org.forma.app


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.TextButton
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val FormaRust = Color(0xFFB5380C)
private val FormaMetal = Color(0xFF9A9DA1)

private data class FormaHomeAction(
    val title: String,
    val description: String,
    val action: () -> Unit
)

@Composable
internal fun FormaHomeContent(
    modifier: Modifier = Modifier,
    recentDocuments: List<RecentDocument>,
    starredDocuments: Set<String>,
    onToggleStar: (RecentDocument) -> Unit,
    searchQuery: String,
    onOpenDocument: () -> Unit,
    onCreateNote: () -> Unit,
    onCreatePresentation: () -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onToolSelected: (FormaDocumentTool) -> Unit,
    onScan: () -> Unit,
    onShareDocument: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenStudyStudio: () -> Unit,
    onOpenResearchOnline: () -> Unit,
    onOpenFormaAi: () -> Unit
) {
    var activeFileTab by remember { mutableStateOf("Recent") }
    val motionEnabled = rememberFormaMotionEnabled()
    val visibleRecent = recentDocuments.filter {
        it.displayName.contains(searchQuery, ignoreCase = true)
    }
    val homeActions = listOf(
        FormaHomeAction("FORMA AI", "Preview local Study and Work context; AI generation is not configured") { onOpenFormaAi() },
        FormaHomeAction("Edit PDF", "Add an annotation to a PDF") { onToolSelected(FormaDocumentTool.EDIT_PDF) },
        FormaHomeAction("Convert", "Extract text from a supported PDF") { onToolSelected(FormaDocumentTool.CONVERT) },
        FormaHomeAction("Create", "Start a new document") { onCreateNote() },
        FormaHomeAction("PDF Signature", "Draw, save and position a transparent signature") { onToolSelected(FormaDocumentTool.PDF_SIGNATURE) },
        FormaHomeAction("Image to PDF", "Create a PDF from an image") { onToolSelected(FormaDocumentTool.IMAGE_TO_PDF) },
        FormaHomeAction("PDF to Word", "Extract selectable PDF text") { onToolSelected(FormaDocumentTool.PDF_TO_WORD) },
        FormaHomeAction("Slides", "Create a presentation outline") { onCreatePresentation() },
        FormaHomeAction("Scan", "Capture paper pages and save a PDF") { onScan() },
        FormaHomeAction("Study Studio", "Create offline study sets and flashcards") { onOpenStudyStudio() },
        FormaHomeAction("Browse files", "Open a file from this device") { onOpenDocument() },
        FormaHomeAction("Share a file", "Use Android's installed sharing options") { onShareDocument() },
        FormaHomeAction("Research Online", "Search with an external app and review shared sources") { onOpenResearchOnline() }
    )
    val matchingActions = homeActions.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, true) || it.description.contains(searchQuery, true)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (searchQuery.isBlank()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF15191F),
                        shadowElevation = 1.dp
                    ) {
                        FormaBrandBanner(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp).height(150.dp)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        FeatureCard(
                            title = "Edit PDF",
                            subtitle = "Add an annotation to a PDF",
                            tint = Color(0xFFE7DAD8),
                            foreground = Color(0xFF292321),
                            iconAsset = "edit_document",
                            onClick = { onToolSelected(FormaDocumentTool.EDIT_PDF) }
                        )
                        FeatureCard(
                            title = "Convert",
                            subtitle = "Extract text from a supported PDF",
                            tint = Color(0xFFD8E5EA),
                            foreground = Color(0xFF202A30),
                            iconAsset = "swap_horiz",
                            onClick = { onToolSelected(FormaDocumentTool.CONVERT) }
                        )
                        FeatureCard(
                            title = "Create",
                            subtitle = "Start a new document",
                            tint = Color(0xFFE5DED3),
                            foreground = Color(0xFF292321),
                            iconAsset = "add",
                            onClick = onCreateNote
                        )
                    }
                }
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Quick tools", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val quickTools = listOf(
                                "FORMA AI" to "description",
                                "PDF Signature" to "signature",
                                "Image to PDF" to "picture_as_pdf",
                                "PDF to Word" to "description",
                                "Export as PDF" to "picture_as_pdf",
                                "Templates" to "folder_open",
                                "Slides" to "slideshow",
                                "Study Studio" to "description",
                                "Research Online" to "search"
                            )
                            quickTools.forEach { (title, iconAsset) ->
                                val click: () -> Unit = when (title) {
                                    "FORMA AI" -> onOpenFormaAi
                                    "PDF Signature" -> ({ onToolSelected(FormaDocumentTool.PDF_SIGNATURE) })
                                    "Image to PDF" -> ({ onToolSelected(FormaDocumentTool.IMAGE_TO_PDF) })
                                    "PDF to Word" -> ({ onToolSelected(FormaDocumentTool.PDF_TO_WORD) })
                                    "Templates" -> onOpenDiscover
                                    "Slides" -> onCreatePresentation
                                    "Study Studio" -> onOpenStudyStudio
                                    "Research Online" -> onOpenResearchOnline
                                    "Export as PDF" -> ({ onToolSelected(FormaDocumentTool.EXPORT_AS_PDF) })
                                    else -> onCreateNote
                                }
                                HomeQuickToolCard(
                                    title = title,
                                    iconAsset = iconAsset,
                                    modifier = Modifier.width(112.dp),
                                    onClick = click
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Search results", style = MaterialTheme.typography.titleLarge)
                        if (matchingActions.isEmpty() && visibleRecent.isEmpty()) {
                            Text("No recent files or actions match \"$searchQuery\".", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        matchingActions.forEach { result ->
                            FormaToolActionCard(
                                result.title,
                                result.description,
                                Modifier.fillMaxWidth(),
                                onClick = result.action
                            )
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(26.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Recent", "Shared", "Starred").forEach { tab ->
                        Column(
                            modifier = Modifier.clickable { activeFileTab = tab }.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                tab,
                                color = if (activeFileTab == tab) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (activeFileTab == tab) FontWeight.SemiBold else FontWeight.Normal
                            )
                            Box(
                                Modifier.width(if (activeFileTab == tab) 34.dp else 0.dp)
                                    .height(3.dp)
                                    .background(if (activeFileTab == tab) FormaMetal else Color.Transparent, CircleShape)
                            )
                        }
                    }
                }
            }
            if (searchQuery.isBlank()) item {
                Button(
                    onClick = onOpenDocument,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    FormaSvgIcon("upload_file", null, Modifier.size(24.dp), tint = FormaRust)
                    Spacer(Modifier.width(10.dp))
                    Text("Browse this device", style = MaterialTheme.typography.titleMedium)
                }
            }
            if (searchQuery.isBlank()) item {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onShareDocument).padding(horizontal = 22.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = FormaRust, modifier = Modifier.size(52.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            FormaSvgIcon("send", null, Modifier.size(26.dp), tint = Color.White)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Share a file", style = MaterialTheme.typography.titleMedium)
                        Text("Send using Android's installed sharing options", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                AnimatedContent(
                    targetState = activeFileTab,
                    transitionSpec = {
                        if (motionEnabled) {
                            fadeIn(animationSpec = tween(FormaMotion.HOME_TAB_ENTER_MS)) togetherWith
                                fadeOut(animationSpec = tween(FormaMotion.HOME_TAB_EXIT_MS))
                        } else {
                            fadeIn(animationSpec = tween(0)) togetherWith
                                fadeOut(animationSpec = tween(0))
                        }
                    },
                    label = "home-file-tab-content"
                ) { selectedFileTab ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (selectedFileTab == "Recent" || selectedFileTab == "Starred") {
                            val tabDocuments = if (selectedFileTab == "Starred") {
                                visibleRecent.filter { it.uri in starredDocuments }
                            } else {
                                visibleRecent
                            }
                            if (tabDocuments.isNotEmpty()) {
                                Text(
                                    "Recent files",
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                tabDocuments.take(8).forEach { document ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            Modifier.weight(1f).clickable { onOpenRecent(document) },
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            FormaSvgIcon("description", null, Modifier.size(24.dp), tint = FormaRust)
                                            Spacer(Modifier.width(12.dp))
                                            Text(document.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        FormaSvgIcon(
                                            if (document.uri in starredDocuments) "star" else "star_outline",
                                            if (document.uri in starredDocuments) "Remove from Starred" else "Add to Starred",
                                            Modifier.size(24.dp).clickable { onToggleStar(document) },
                                            tint = if (document.uri in starredDocuments) FormaRust
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    when (selectedFileTab) {
                                        "Recent" -> if (searchQuery.isBlank()) {
                                            "Your recent documents will appear here."
                                        } else {
                                            "No recent files match \"$searchQuery\"."
                                        }
                                        "Starred" -> if (searchQuery.isBlank()) {
                                            "Star files from Recent to keep them here."
                                        } else {
                                            "No starred files match this search."
                                        }
                                        else -> ""
                                    },
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                if (searchQuery.isBlank()) "Shared files are not available in this prototype yet."
                                else "No shared files match this search.",
                                modifier = Modifier.padding(horizontal = 20.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(90.dp)) }
        }

    }
}

@Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    tint: Color,
    foreground: Color,
    iconAsset: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.width(280.dp).height(150.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = tint
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FormaSvgIcon(iconAsset, null, Modifier.size(42.dp), tint = FormaRust)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, color = foreground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = foreground.copy(alpha = 0.68f), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun HomeQuickToolCard(
    title: String,
    iconAsset: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(68.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
        ) {
            FormaSvgIcon(iconAsset, null, Modifier.size(20.dp), tint = FormaRust)
            Text(
                title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Clip
            )
        }
    }
}
