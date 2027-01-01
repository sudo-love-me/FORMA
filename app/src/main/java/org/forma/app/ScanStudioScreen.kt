package org.forma.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

internal enum class ScanStudioSection {
    LIBRARY,
    TOOLKIT
}

@Composable
internal fun FormaScanScreen(
    modifier: Modifier = Modifier,
    onSaved: () -> Unit,
    recentDocuments: List<RecentDocument>,
    onOpenRecent: (RecentDocument) -> Unit,
    onToolSelected: (FormaDocumentTool) -> Unit,
    onOpenStudyStudio: () -> Unit,
    selectedSection: ScanStudioSection,
    onSectionSelected: (ScanStudioSection) -> Unit,
    isCapturing: Boolean,
    onCaptureChanged: (Boolean) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val motionEnabled = rememberFormaMotionEnabled()

    BackHandler(enabled = !isCapturing && selectedSection != ScanStudioSection.TOOLKIT) {
        onSectionSelected(ScanStudioSection.TOOLKIT)
    }

    if (isCapturing) {
        FormaCameraCaptureScreen(
            modifier = modifier,
            onClose = { onCaptureChanged(false) },
            onSaved = onSaved
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = selectedSection,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                fadeIn(tween(if (motionEnabled) FormaMotionPolicy.SHORT_DURATION_MS else 0)) togetherWith
                    fadeOut(tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0))
            },
            label = "scan-studio-section"
        ) { section ->
            when (section) {
                ScanStudioSection.TOOLKIT -> ScanToolkitContent(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onQuickScan = { onCaptureChanged(true) },
                    onToolSelected = onToolSelected,
                    onOpenStudyStudio = onOpenStudyStudio
                )
                ScanStudioSection.LIBRARY -> ScanLibraryContent(
                    documents = recentDocuments,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onOpenRecent = onOpenRecent
                )
            }
        }

    }
}

@Composable
private fun ScanToolkitContent(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onQuickScan: () -> Unit,
    onToolSelected: (FormaDocumentTool) -> Unit,
    onOpenStudyStudio: () -> Unit
) {
    val normalizedQuery = searchQuery.trim()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Scan Studio", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Scan, organize and work with your documents.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { onSearchQueryChange(it.take(80)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                placeholder = { Text("Search tools and features") },
                leadingIcon = {
                    FormaSvgIcon("search", "Search tools", Modifier.size(21.dp))
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = { onSearchQueryChange("") }) { Text("Clear") }
                    }
                }
            )
        }
        if (normalizedQuery.isBlank() || "document scanner".contains(normalizedQuery, true) || "scan".contains(normalizedQuery, true)) {
            item {
                Text("FEATURED", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1.12f).height(190.dp).clickable(onClick = onQuickScan),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF263D55))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            FormaSvgIcon("document_scanner", "Document scanner", Modifier.size(34.dp), Color.White)
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("Document Scanner", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("Capture paper pages and save them as a PDF.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE1EAF2))
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.weight(0.88f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ScanFeaturedMiniCard(
                            title = "ID & Photo",
                            subtitle = "ID images and photos",
                            icon = "image",
                            background = Color(0xFF465044),
                            available = false
                        )
                        ScanFeaturedMiniCard(
                            title = "Study Studio",
                            subtitle = "Study sets and flashcards",
                            icon = "slideshow",
                            background = Color(0xFF51415F),
                            available = true,
                            onClick = onOpenStudyStudio
                        )
                    }
                }
            }
        }
        item {
            Text("EXPLORE TOOLS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Tools are grouped by what you need to do.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            ScanToolCategoryCard(
                title = "Scanning",
                description = "Capture paper documents and multi-page scans.",
                icon = "document_scanner",
                status = "Available",
                enabled = true,
                onClick = onQuickScan,
                matches = normalizedQuery.isBlank() || listOf("scanning", "scan", "document").any { it.contains(normalizedQuery, true) || normalizedQuery.contains(it, true) }
            )
            ScanToolCategoryCard(
                title = "Convert",
                description = "Extract selectable PDF text into Word or plain text.",
                icon = "swap_horiz",
                status = "Available",
                enabled = true,
                onClick = { onToolSelected(FormaDocumentTool.CONVERT) },
                matches = normalizedQuery.isBlank() || listOf("convert", "pdf to word", "image to pdf", "extract text").any { it.contains(normalizedQuery, true) || normalizedQuery.contains(it, true) }
            )
            ScanToolCategoryCard(
                title = "Study Tools",
                description = "Create study sets, write notes and review your own flashcards offline.",
                icon = "description",
                status = "Available",
                enabled = true,
                onClick = onOpenStudyStudio,
                matches = normalizedQuery.isBlank() || listOf("study", "notes", "flashcards").any { it.contains(normalizedQuery, true) || normalizedQuery.contains(it, true) }
            )
            ScanToolCategoryCard(
                title = "ID & Receipts",
                description = "ID-card capture, ID photos and receipt organization.",
                icon = "image",
                status = "Planned",
                enabled = false,
                onClick = {},
                matches = normalizedQuery.isBlank() || listOf("id", "photo", "receipt", "passport").any { it.contains(normalizedQuery, true) || normalizedQuery.contains(it, true) }
            )
            ScanToolCategoryCard(
                title = "Page Editing",
                description = "Add a short text note to a selected PDF page.",
                icon = "edit_document",
                status = "Available",
                enabled = true,
                onClick = { onToolSelected(FormaDocumentTool.EDIT_PDF) },
                matches = normalizedQuery.isBlank() || listOf("page", "edit", "editing", "signature", "pdf").any { it.contains(normalizedQuery, true) || normalizedQuery.contains(it, true) }
            )
        }
        item {
            Text(
                "Study sets are stored locally using encrypted Android Keystore-backed storage. AI generation is not included. ID & Receipts remain planned.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScanFeaturedMiniCard(
    title: String,
    subtitle: String,
    icon: String,
    background: Color,
    available: Boolean,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth().height(90.dp).clickable(enabled = available, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            FormaSvgIcon(icon, title, Modifier.size(25.dp), Color.White)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFFE8E8E8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!available) {
                    Text("Coming later", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE8E8E8))
                }
            }
        }
    }
}

@Composable
private fun ScanToolCategoryCard(
    title: String,
    description: String,
    icon: String,
    status: String,
    enabled: Boolean,
    onClick: () -> Unit,
    matches: Boolean
) {
    if (!matches) return
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 9.dp)
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(13.dp), color = MaterialTheme.colorScheme.surface) {
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    FormaSvgIcon(icon, title, Modifier.size(23.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(status, style = MaterialTheme.typography.labelSmall, color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                if (enabled) FormaSvgIcon("chevron_right", "Open " + title, Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ScanLibraryContent(
    documents: List<RecentDocument>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenRecent: (RecentDocument) -> Unit
) {
    val visibleDocuments = documents.filter {
        searchQuery.isBlank() || it.displayName.contains(searchQuery.trim(), ignoreCase = true)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Scan Library", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Documents you have recently saved or opened in FORMA.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { onSearchQueryChange(it.take(80)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                placeholder = { Text("Search your library") },
                leadingIcon = { FormaSvgIcon("search", "Search library", Modifier.size(21.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) TextButton(onClick = { onSearchQueryChange("") }) { Text("Clear") }
                }
            )
        }
        if (visibleDocuments.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormaSvgIcon("folder_open", "Empty scan library", Modifier.size(38.dp))
                        Text(if (documents.isEmpty()) "Your library is empty" else "No matching documents", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (documents.isEmpty()) "Scans you save and documents you open will appear here."
                            else "Try another search term.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            item {
                Text(visibleDocuments.size.toString() + " recent item(s)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(visibleDocuments, key = { it.uri }) { document ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenRecent(document) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FormaSvgIcon("picture_as_pdf", "Document", Modifier.size(25.dp))
                        Text(
                            document.displayName.ifBlank { "Untitled document" },
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        FormaSvgIcon("chevron_right", "Open document", Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun ScanStudioBottomBar(
    selectedSection: ScanStudioSection,
    onBack: () -> Unit,
    onLibrary: () -> Unit,
    onToolkit: () -> Unit,
    onQuickScan: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScanNavigationIcon("chevron_left", "Back to Home", onBack, selected = false)
                ScanNavigationIcon("folder_open", "Scan Library", onLibrary, selected = selectedSection == ScanStudioSection.LIBRARY)
                ScanNavigationIcon("explore", "Scan Toolkit", onToolkit, selected = selectedSection == ScanStudioSection.TOOLKIT)
            }
        }
        Spacer(Modifier.width(12.dp))
        FloatingActionButton(
            onClick = onQuickScan,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            FormaSvgIcon("document_scanner", "Quick scan", Modifier.size(25.dp), MaterialTheme.colorScheme.onPrimary)
        }
    }
}

@Composable
private fun ScanNavigationIcon(
    asset: String,
    description: String,
    onClick: () -> Unit,
    selected: Boolean
) {
    val motionEnabled = rememberFormaMotionEnabled()
    val background by animateColorAsState(
        targetValue = if (selected) Color.White else Color.Transparent,
        animationSpec = tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0),
        label = "scan-nav-background-" + description
    )
    val tint by animateColorAsState(
        targetValue = if (selected) Color(0xFF263D55) else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(if (motionEnabled) FormaMotionPolicy.MICRO_DURATION_MS else 0),
        label = "scan-nav-icon-tint-" + description
    )
    Box(
        modifier = Modifier.size(48.dp).clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        FormaSvgIcon(asset, description, Modifier.size(23.dp), tint)
    }
}
