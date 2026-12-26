package org.forma.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import android.provider.Settings
import android.graphics.Paint
import android.graphics.Typeface
import kotlinx.coroutines.withFrameNanos

private val FormaInk = Color(0xFF080A0D)
private val FormaChrome = Color(0xFFBFC6CF)
private val FormaCrimson = Color(0xFFB5162D)

/**
 * Offline launch identity animation. The scorpion reveals each letter only after
 * passing its position. Tapping anywhere skips directly to the completed mark.
 */
@Composable
internal fun FormaLaunchExperience(onFinished: () -> Unit) {
    val context = LocalContext.current
    var progress by remember { mutableFloatStateOf(0f) }
    val animationsEnabled = remember {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }.getOrDefault(true)
    }

    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            onFinished()
            return@LaunchedEffect
        }
        var startNanos = 0L
        while (progress < 1f) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                progress = ((frameNanos - startNanos) / 5_600_000_000f).coerceIn(0f, 1f)
            }
        }
        onFinished()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(FormaInk)
            .clickable { onFinished() }
            .semantics { contentDescription = "FORMA launch animation. Tap to continue." }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val word = "FORMA"
            val textSize = (w * 0.115f).coerceIn(42f, 112f)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(220, 225, 232)
                textSize = textSize
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
                letterSpacingCompat = 0f
            }
            val widths = word.map { paint.measureText(it.toString()) }
            val gap = textSize * 0.055f
            val totalWidth = widths.sum() + gap * (word.length - 1)
            val startX = (w - totalWidth) / 2f
            val baseline = h * 0.56f
            val emblemProgress = (progress / 0.16f).coerceIn(0f, 1f)
            val emblemY = -h * 0.10f + (h * 0.29f * easeOut(emblemProgress))
            val emblemAlpha = (progress / 0.10f).coerceIn(0f, 1f)

            // Standalone geometric F monogram: no shield or enclosing plate.
            val emblem = Path().apply {
                moveTo(w * 0.43f, emblemY)
                lineTo(w * 0.57f, emblemY)
                lineTo(w * 0.55f, emblemY + h * 0.045f)
                lineTo(w * 0.47f, emblemY + h * 0.045f)
                lineTo(w * 0.46f, emblemY + h * 0.075f)
                lineTo(w * 0.54f, emblemY + h * 0.075f)
                lineTo(w * 0.52f, emblemY + h * 0.12f)
                lineTo(w * 0.44f, emblemY + h * 0.12f)
                close()
            }
            drawPath(emblem, FormaChrome.copy(alpha = emblemAlpha))

            val walkStart = w * 0.12f
            val walkEnd = w * 0.83f
            val walkProgress = ((progress - 0.16f) / 0.68f).coerceIn(0f, 1f)
            val scorpionX = walkStart + (walkEnd - walkStart) * easeInOut(walkProgress)
            val revealFront = scorpionX - w * 0.025f

            var cursorX = startX
            word.forEachIndexed { index, letter ->
                val letterWidth = widths[index]
                if (revealFront >= cursorX + letterWidth * 0.82f || progress >= 0.84f) {
                    drawIntoCanvas { canvas ->
                        paint.color = android.graphics.Color.rgb(220, 225, 232)
                        canvas.nativeCanvas.drawText(letter.toString(), cursorX, baseline, paint)
                    }
                }
                cursorX += letterWidth + gap
            }

            // Black-chrome body and crimson segmented plates.
            val bodyY = baseline - textSize * 0.32f
            val scale = (textSize / 78f).coerceIn(0.62f, 1.25f)
            val legStroke = 3.4f * scale
            val bodyRadius = 12f * scale
            val bodyCenter = Offset(scorpionX, bodyY)
            val chromeStroke = Stroke(width = legStroke, cap = StrokeCap.Round)
            val legs = listOf(
                Triple(-1f, -0.18f, 0.34f), Triple(-1f, 0.02f, 0.56f),
                Triple(-1f, 0.20f, 0.76f), Triple(-0.45f, 0.34f, 0.94f),
                Triple(1f, -0.18f, 0.34f), Triple(1f, 0.02f, 0.56f),
                Triple(1f, 0.20f, 0.76f), Triple(0.45f, 0.34f, 0.94f)
            )
            legs.forEachIndexed { index, leg ->
                val side = leg.first
                val yFactor = leg.second
                val reach = leg.third
                val phase = if (index % 2 == 0) 1f else -1f
                val foot = Offset(
                    scorpionX + side * textSize * reach * 0.30f,
                    bodyY + textSize * (0.22f + (if (progress < 0.84f) phase * 0.018f else 0f))
                )
                val knee = Offset(scorpionX + side * textSize * 0.20f, bodyY + textSize * yFactor)
                drawLine(Color(0xFF454D57), bodyCenter, knee, legStroke, cap = StrokeCap.Round)
                drawLine(FormaChrome, knee, foot, legStroke * 0.82f, cap = StrokeCap.Round)
            }
            drawCircle(Color(0xFF171B21), bodyRadius * 1.48f, bodyCenter)
            drawCircle(FormaCrimson, bodyRadius * 0.88f, bodyCenter)
            drawLine(FormaChrome, Offset(scorpionX - bodyRadius, bodyY), Offset(scorpionX + bodyRadius, bodyY), 1.2f * scale)

            // Curved, visibly segmented tail arches above the body.
            val tail = Path().apply {
                moveTo(scorpionX - bodyRadius * 0.55f, bodyY - bodyRadius * 0.45f)
                cubicTo(
                    scorpionX - textSize * 0.30f, bodyY - textSize * 0.70f,
                    scorpionX - textSize * 0.25f, bodyY - textSize * 1.18f,
                    scorpionX + textSize * 0.04f, bodyY - textSize * 1.08f
                )
            }
            drawPath(tail, Color(0xFF555E69), style = Stroke(width = legStroke * 1.7f, cap = StrokeCap.Round))
            for (segment in 1..3) {
                val t = segment / 4f
                val sx = scorpionX - textSize * 0.28f + textSize * 0.32f * t
                val sy = bodyY - textSize * (0.63f + 0.43f * t)
                drawCircle(FormaCrimson, 3.1f * scale, Offset(sx, sy))
            }
            drawCircle(FormaCrimson, 4.4f * scale, Offset(scorpionX + textSize * 0.04f, bodyY - textSize * 1.08f))

            // Two open pincers lead the walk.
            for (side in listOf(-1f, 1f)) {
                val shoulder = Offset(scorpionX + side * bodyRadius * 0.82f, bodyY - bodyRadius * 0.1f)
                val clawBase = Offset(scorpionX + side * textSize * 0.36f, bodyY - textSize * 0.12f)
                drawLine(FormaCrimson, shoulder, clawBase, legStroke * 1.2f, cap = StrokeCap.Round)
                drawLine(FormaChrome, clawBase, Offset(clawBase.x + side * textSize * 0.10f, clawBase.y - textSize * 0.11f), legStroke, cap = StrokeCap.Round)
                drawLine(FormaChrome, clawBase, Offset(clawBase.x + side * textSize * 0.10f, clawBase.y + textSize * 0.10f), legStroke, cap = StrokeCap.Round)
            }

            val underlineProgress = ((progress - 0.84f) / 0.16f).coerceIn(0f, 1f)
            if (underlineProgress > 0f) {
                drawLine(
                    FormaCrimson,
                    Offset(startX, baseline + textSize * 0.28f),
                    Offset(startX + totalWidth * easeOut(underlineProgress), baseline + textSize * 0.28f),
                    3.2f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun easeOut(value: Float): Float = 1f - (1f - value) * (1f - value)
private fun easeInOut(value: Float): Float = value * value * (3f - 2f * value)

// Android's Paint does not expose a portable letter-spacing property.
private var Paint.letterSpacingCompat: Float
    get() = 0f
    set(@Suppress("UNUSED_PARAMETER") value) { }
