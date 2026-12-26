package org.forma.app

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlinx.coroutines.delay

private val FormaBlack = Color(0xFF050609)
private val FormaSilver = Color(0xFFE6E9EE)
private val FormaRed = Color(0xFF9F1025)

/** Minimal, vector-only FORMA monogram intro. No video, bitmap, mascot, or wordmark. */
@Composable
internal fun FormaLaunchExperience(onFinished: () -> Unit) {
    val context = LocalContext.current
    val animationsEnabled = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        }.getOrDefault(true)
    }
    var revealed by remember { mutableStateOf(!animationsEnabled) }
    val reveal by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "forma-monogram-reveal"
    )

    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            onFinished()
        } else {
            revealed = true
            delay(1_250)
            onFinished()
        }
    }

    Box(
        Modifier.fillMaxSize()
            .background(FormaBlack)
            .clickable { onFinished() }
            .semantics { contentDescription = "FORMA F monogram. Tap to continue." }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val unit = size.minDimension
            val fWidth = unit * .62f
            val fHeight = unit * .68f
            val left = (size.width - fWidth) / 2f
            val top = (size.height - fHeight) / 2f
            val sx = fWidth / 394f
            val sy = fHeight / 348f
            val f = Path().apply {
                moveTo(left + 85f * sx, top + 10f * sy)
                lineTo(left + 394f * sx, top + 10f * sy)
                lineTo(left + 362f * sx, top + 73f * sy)
                lineTo(left + 171f * sx, top + 73f * sy)
                lineTo(left + 154f * sx, top + 135f * sy)
                lineTo(left + 330f * sx, top + 135f * sy)
                lineTo(left + 299f * sx, top + 197f * sy)
                lineTo(left + 123f * sx, top + 197f * sy)
                lineTo(left + 71f * sx, top + 358f * sy)
                lineTo(left, top + 358f * sy)
                lineTo(left + 91f * sx, top + 88f * sy)
                close()
            }
            val alpha = reveal.coerceIn(0f, 1f)
            drawPath(
                path = f,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, Color(0xFF9CA6B2), FormaSilver, Color(0xFF687481), Color(0xFFE8EBEF)),
                    start = Offset(left, top),
                    end = Offset(left + fWidth, top + fHeight)
                ),
                alpha = alpha
            )
            drawPath(
                path = f,
                color = FormaRed.copy(alpha = alpha * .8f),
                style = Stroke(width = (unit * .008f).coerceAtLeast(1.5f))
            )
            // A single restrained red glint beneath the monogram.
            if (alpha > .9f) {
                drawLine(
                    color = FormaRed.copy(alpha = (alpha - .9f) * 2.5f),
                    start = Offset(size.width * .34f, size.height * .78f),
                    end = Offset(size.width * .66f, size.height * .78f),
                    strokeWidth = (unit * .004f).coerceAtLeast(1f)
                )
            }
        }
    }
}
