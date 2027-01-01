package org.forma.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
internal fun FormaExportPdfPreview() {
    val motionEnabled = rememberFormaMotionEnabled()
    AnimatedVisibility(
        visible = true,
        enter = if (motionEnabled) {
            fadeIn(tween(FormaMotionPolicy.SHORT_DURATION_MS)) +
                scaleIn(tween(FormaMotionPolicy.SHORT_DURATION_MS), initialScale = 0.97f)
        } else {
            EnterTransition.None
        },
        exit = if (motionEnabled) {
            fadeOut(tween(FormaMotionPolicy.MICRO_DURATION_MS)) +
                scaleOut(tween(FormaMotionPolicy.MICRO_DURATION_MS), targetScale = 0.97f)
        } else {
            ExitTransition.None
        }
    ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormaSvgIcon("picture_as_pdf", "PDF export", Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Export preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("A clean, paginated PDF copy", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth().then(
                if (motionEnabled) {
                    Modifier.animateContentSize(tween(FormaMotionPolicy.STANDARD_DURATION_MS))
                } else {
                    Modifier
                }
            ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(0.68f).aspectRatio(0.707f),
                    shape = RoundedCornerShape(5.dp),
                    color = Color.White,
                    shadowElevation = 5.dp
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("FORMA DOCUMENTS", color = Color(0xFF6658DC), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text("Project Overview", color = Color(0xFF242638), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        repeat(3) { index ->
                            Box(
                                Modifier.fillMaxWidth(if (index == 2) 0.62f else 1f).height(4.dp)
                                    .clip(RoundedCornerShape(4.dp)).background(Color(0xFFE7E8EE))
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        repeat(7) { index ->
                            Box(
                                Modifier.fillMaxWidth(if (index % 3 == 2) 0.72f else 1f).height(3.dp)
                                    .clip(RoundedCornerShape(4.dp)).background(Color(0xFFEDEEF2))
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("FORMA", color = Color(0xFF989BA8), style = MaterialTheme.typography.labelSmall)
                            Text("PDF", color = Color(0xFF6658DC), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { FormaExportDetail("description", "Text & Markdown") }
            Box(Modifier.weight(1f)) { FormaExportDetail("save", "On-device") }
        }
    }
    }
}

@Composable
private fun FormaExportDetail(icon: String, label: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            FormaSvgIcon(icon, label, Modifier.size(17.dp), tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
internal fun FormaSlidePreview(title: String, body: String, index: Int, count: Int) {
    val motionEnabled = rememberFormaMotionEnabled()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormaSvgIcon("slideshow", "Presentation preview", Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Slide preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Your content, in presentation format", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth().then(
                if (motionEnabled) {
                    Modifier.animateContentSize(tween(FormaMotionPolicy.STANDARD_DURATION_MS))
                } else {
                    Modifier
                }
            ),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF20243A))
        ) {
            AnimatedContent(
                targetState = Triple(title, body, index),
                transitionSpec = {
                    if (motionEnabled) {
                        fadeIn(tween(FormaMotionPolicy.SHORT_DURATION_MS)) togetherWith
                            fadeOut(tween(FormaMotionPolicy.MICRO_DURATION_MS)) using
                            SizeTransform(clip = false)
                    } else {
                        EnterTransition.None togetherWith ExitTransition.None
                    }
                },
                label = "slide-preview"
            ) { target ->
                Column(
                    Modifier.fillMaxWidth().heightIn(min = 170.dp).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "FORMA PRESENTATION",
                            color = Color(0xFFC7C3FF),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            target.first.ifBlank { "Untitled slide" },
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            target.second.ifBlank { "Add your key points in the editor below." },
                            color = Color(0xFFD1D2DF),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "IDEAS INTO IMPACT",
                            color = Color(0xFFB9B6EF),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            "%02d / %02d".format(target.third + 1, count),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
