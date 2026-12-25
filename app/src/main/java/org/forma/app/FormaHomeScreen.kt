package org.forma.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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

private val FormaRust = Color(0xFFB86A4D)
private val FormaMetal = Color(0xFF9A9DA1)
private val FormaBlue = Color(0xFF4D83E6)

@Composable
internal fun FormaHeader(
    onSearch: () -> Unit,
    onScan: () -> Unit,
    onProfile: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.background, shadowElevation = 0.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(width = 72.dp, height = 48.dp).clickable(onClick = onProfile),
                color = Color.Transparent
            ) {
                Box(contentAlignment = Alignment.CenterStart) {
                    Text(
                        text = "FORMA",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .width(42.dp)
                            .height(3.dp)
                            .background(FormaRust, RoundedCornerShape(2.dp))
                    )
                }
            }
            Surface(
                modifier = Modifier.weight(1f).clickable(onClick = onSearch),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, FormaMetal.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⌕", color = FormaMetal, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(8.dp))
                    Text("Search", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text("▣", color = FormaMetal, style = MaterialTheme.typography.titleLarge)
                }
            }
            Surface(
                modifier = Modifier.clickable(onClick = onScan),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, FormaMetal.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("♧", color = FormaMetal, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.width(8.dp))
                    Text("✦", color = FormaRust, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
internal fun FormaHomeContent(
    modifier: Modifier = Modifier,
    recentDocuments: List<RecentDocument>,
    onOpenDocument: () -> Unit,
    onCreateNote: () -> Unit,
    onCreatePresentation: () -> Unit,
    onOpenRecent: (RecentDocument) -> Unit
) {
    var activeFileTab by remember { mutableStateOf("This Device") }
    var searchText by remember { mutableStateOf("") }
    val visibleRecent = recentDocuments.filter {
        activeFileTab != "This Device" || it.displayName.contains(searchText, ignoreCase = true)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    FeatureCard(
                        title = "Edit PDF",
                        subtitle = "Edit, annotate, and sign with ease",
                        tint = Color(0xFFE7DAD8),
                        foreground = Color(0xFF292321),
                        symbol = "✎",
                        onClick = onOpenDocument
                    )
                    FeatureCard(
                        title = "Convert",
                        subtitle = "Any format, one workspace",
                        tint = Color(0xFFD8E5EA),
                        foreground = Color(0xFF202A30),
                        symbol = "⇄",
                        onClick = onOpenDocument
                    )
                    FeatureCard(
                        title = "Create",
                        subtitle = "Start a new document",
                        tint = Color(0xFFE5DED3),
                        foreground = Color(0xFF292321),
                        symbol = "＋",
                        onClick = onCreateNote
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAction("✎", "PDF Signature", onOpenDocument)
                    QuickAction("▧", "Image to PDF", onOpenDocument)
                    QuickAction("⇄", "PDF to Word", onOpenDocument)
                    QuickAction("▤", "New document", onCreateNote)
                    QuickAction("▥", "Slides", onCreatePresentation)
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(26.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("This Device", "Recent", "Shared", "Starred").forEach { tab ->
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
            item {
                Button(
                    onClick = onOpenDocument,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("▣", color = FormaBlue, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(10.dp))
                    Text("Import from Local", style = MaterialTheme.typography.titleMedium)
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenDocument).padding(horizontal = 22.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = FormaBlue, modifier = Modifier.size(52.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("➤", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("FORMA Transfer Assistant", style = MaterialTheme.typography.titleMedium)
                        Text("Cross-device file transfer", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)
                        .border(1.dp, FormaMetal.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 18.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Open files from supported Android document providers",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Text(
                        "PDF, images, TXT, CSV and other supported documents",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Button(onClick = onOpenDocument) { Text("Import") }
                }
            }
            if (activeFileTab == "This Device" || activeFileTab == "Recent") {
                if (visibleRecent.isNotEmpty()) {
                    item {
                        Text("Recent files", modifier = Modifier.padding(horizontal = 20.dp), style = MaterialTheme.typography.titleLarge)
                    }
                    items(visibleRecent.take(8), key = { it.uri }) { document ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenRecent(document) }
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("▤", color = FormaRust, style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.width(12.dp))
                            Text(document.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                } else {
                    item {
                        Text(
                            "Your recent documents will appear here.",
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                item {
                    Text(
                        if (activeFileTab == "Shared") "Shared files will appear here when sharing is available."
                        else "Starred files will appear here when favourites are available.",
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item { Spacer(Modifier.height(90.dp)) }
        }
        FloatingActionButton(
            onClick = onCreateNote,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 22.dp, bottom = 18.dp),
            containerColor = FormaBlue,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Text("+", style = MaterialTheme.typography.headlineLarge)
        }
    }
}

@Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    tint: Color,
    foreground: Color,
    symbol: String,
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
            Text(symbol, color = FormaRust, style = MaterialTheme.typography.displaySmall)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, color = foreground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = foreground.copy(alpha = 0.68f), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun QuickAction(symbol: String, label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(symbol, color = FormaRust, style = MaterialTheme.typography.titleMedium)
            Text(label, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
internal fun FormaUtilityContent(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onAction) { Text(actionLabel) }
    }
}
