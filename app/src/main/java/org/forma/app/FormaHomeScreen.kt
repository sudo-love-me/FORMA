package org.forma.app

import android.widget.Toast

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
import androidx.compose.ui.platform.LocalContext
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
    onOpenDiscover: () -> Unit
) {
    var activeFileTab by remember { mutableStateOf("Recent") }
    val context = LocalContext.current
    var quickActionOrder by remember { mutableStateOf(listOf("PDF Signature", "Image to PDF", "PDF to Word", "Export as PDF", "Templates", "Slides")) }
    val visibleRecent = recentDocuments.filter {
        it.displayName.contains(searchQuery, ignoreCase = true)
    }
    val homeActions = listOf(
        FormaHomeAction("Edit PDF", "Add an annotation to a PDF") { onToolSelected(FormaDocumentTool.EDIT_PDF) },
        FormaHomeAction("Convert", "Extract text from a supported PDF") { onToolSelected(FormaDocumentTool.CONVERT) },
        FormaHomeAction("Create", "Start a new document") { onCreateNote() },
        FormaHomeAction("PDF Signature", "Draw, save and position a transparent signature") { onToolSelected(FormaDocumentTool.PDF_SIGNATURE) },
        FormaHomeAction("Image to PDF", "Create a PDF from an image") { onToolSelected(FormaDocumentTool.IMAGE_TO_PDF) },
        FormaHomeAction("PDF to Word", "Extract selectable PDF text") { onToolSelected(FormaDocumentTool.PDF_TO_WORD) },
        FormaHomeAction("Slides", "Create a presentation outline") { onCreatePresentation() },
        FormaHomeAction("Scan", "Capture paper pages and save a PDF") { onScan() },
        FormaHomeAction("Browse files", "Open a file from this device") { onOpenDocument() },
        FormaHomeAction("Share a file", "Use Android's installed sharing options") { onShareDocument() }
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
                            Column(Modifier.weight(1f)) {
                                Text("Quick tools", style = MaterialTheme.typography.titleMedium)
                                Text("Move cards to arrange your workspace", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("CUSTOMIZE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            quickActionOrder.forEach { title ->
                                val index = quickActionOrder.indexOf(title)
                                val click: () -> Unit = when (title) {
                                    "PDF Signature" -> ({ onToolSelected(FormaDocumentTool.PDF_SIGNATURE) })
                                    "Image to PDF" -> ({ onToolSelected(FormaDocumentTool.IMAGE_TO_PDF) })
                                    "PDF to Word" -> ({ onToolSelected(FormaDocumentTool.PDF_TO_WORD) })
                                    "Templates" -> onOpenDiscover
                                    "Slides" -> onCreatePresentation
                                    else -> ({
                                        Toast.makeText(context, "Export as PDF is coming soon.", Toast.LENGTH_SHORT).show()
                                    })
                                }
                                HomeQuickToolCard(
                                    title = title,
                                    iconAsset = when (title) {
                                        "PDF Signature" -> "signature"
                                        "Image to PDF" -> "picture_as_pdf"
                                        "PDF to Word" -> "description"
                                        "Export as PDF" -> "picture_as_pdf"
                                        "Templates" -> "folder_open"
                                        else -> "slideshow"
                                    },
                                    modifier = Modifier.width(116.dp),
                                    onClick = click,
                                    onMoveEarlier = {
                                        if (index > 0) quickActionOrder = quickActionOrder.toMutableList().apply {
                                            add(index - 1, removeAt(index))
                                        }
                                    },
                                    onMoveLater = {
                                        if (index < quickActionOrder.lastIndex) quickActionOrder = quickActionOrder.toMutableList().apply {
                                            add(index + 1, removeAt(index))
                                        }
                                    },
                                    canMoveEarlier = index > 0,
                                    canMoveLater = index < quickActionOrder.lastIndex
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
            if (activeFileTab == "Recent" || activeFileTab == "Starred") {
                val tabDocuments = if (activeFileTab == "Starred") visibleRecent.filter { it.uri in starredDocuments } else visibleRecent
                if (tabDocuments.isNotEmpty()) {
                    item {
                        Text("Recent files", modifier = Modifier.padding(horizontal = 20.dp), style = MaterialTheme.typography.titleLarge)
                    }
                    items(tabDocuments.take(8), key = { it.uri }) { document ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(Modifier.weight(1f).clickable { onOpenRecent(document) }, verticalAlignment = Alignment.CenterVertically) {
                                FormaSvgIcon("description", null, Modifier.size(24.dp), tint = FormaRust)
                                Spacer(Modifier.width(12.dp))
                                Text(document.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            FormaSvgIcon(
                                if (document.uri in starredDocuments) "star" else "star_outline",
                                if (document.uri in starredDocuments) "Remove from Starred" else "Add to Starred",
                                Modifier.size(24.dp).clickable { onToggleStar(document) },
                                tint = if (document.uri in starredDocuments) FormaRust else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    item {
                        Text(
                            if (searchQuery.isBlank()) "Your recent documents will appear here." else "No recent files match \"$searchQuery\".",
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                item {
                    Text(
                        if (activeFileTab == "Shared") "Shared files are not available in this prototype yet."
                        else if (searchQuery.isBlank()) "Star files from Recent to keep them here." else "No starred files match this search.",
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
    onClick: () -> Unit,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    canMoveEarlier: Boolean,
    canMoveLater: Boolean
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(
                modifier = Modifier.size(30.dp).clickable(onClick = onClick),
                shape = RoundedCornerShape(11.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    FormaSvgIcon(iconAsset, null, Modifier.size(18.dp), tint = FormaRust)
                }
            }
            Text(
                title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "↑",
                    modifier = Modifier.clickable(enabled = canMoveEarlier, onClick = onMoveEarlier).padding(horizontal = 8.dp, vertical = 2.dp),
                    color = if (canMoveEarlier) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    "↓",
                    modifier = Modifier.clickable(enabled = canMoveLater, onClick = onMoveLater).padding(horizontal = 8.dp, vertical = 2.dp),
                    color = if (canMoveLater) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}
