package org.forma.app

import android.graphics.Paint
import android.graphics.Typeface
import android.provider.Settings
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.sin

private val Ink = Color(0xFF050609)
private val Silver = Color(0xFFDDE2E8)
private val Chrome = Color(0xFF454D58)
private val Crimson = Color(0xFFB5122B)

@Composable
internal fun FormaLaunchExperience(onFinished: () -> Unit) {
    val context = LocalContext.current
    var progress by remember { mutableFloatStateOf(0f) }
    val animationsEnabled = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        }.getOrDefault(true)
    }

    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            onFinished()
            return@LaunchedEffect
        }
        var start = 0L
        while (progress < 1f) {
            withFrameNanos { now ->
                if (start == 0L) start = now
                progress = ((now - start) / 5_600_000_000f).coerceIn(0f, 1f)
            }
        }
        onFinished()
    }

    Box(
        Modifier.fillMaxSize().background(Ink)
            .clickable { onFinished() }
            .semantics { contentDescription = "FORMA launch animation. Tap to continue." }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val word = "FORMA"
            val textSize = (w * 0.105f).coerceIn(38f, 100f)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Silver.value.toLong().toInt()
                this.textSize = textSize
                typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
                letterSpacing = 0.12f
            }
            val widths = word.map { paint.measureText(it.toString()) }
            val gap = textSize * 0.11f
            val totalWidth = widths.sum() + gap * 4f
            val startX = (w - totalWidth) / 2f
            val baseline = h * 0.60f
            val fProgress = easeOut((progress / 0.15f).coerceIn(0f, 1f))
            val f = Path().apply {
                moveTo(w * .40f, h * (.12f - .12f * fProgress))
                lineTo(w * .60f, h * (.12f - .12f * fProgress))
                lineTo(w * .575f, h * (.17f - .12f * fProgress))
                lineTo(w * .445f, h * (.17f - .12f * fProgress))
                lineTo(w * .43f, h * (.205f - .12f * fProgress))
                lineTo(w * .56f, h * (.205f - .12f * fProgress))
                lineTo(w * .54f, h * (.255f - .12f * fProgress))
                lineTo(w * .415f, h * (.255f - .12f * fProgress))
                close()
            }
            drawPath(f, Silver.copy(alpha = easeOut((progress / .10f).coerceIn(0f, 1f))))

            val walk = easeInOut(((progress - .15f) / .69f).coerceIn(0f, 1f))
            val resolve = easeInOut(((progress - .84f) / .16f).coerceIn(0f, 1f))
            val walkX = w * (.10f + .80f * walk)
            val scorpionX = walkX + (w * .50f - walkX) * resolve
            val revealEdge = walkX - textSize * .12f
            var x = startX
            word.forEachIndexed { i, c ->
                val width = widths[i]
                if (revealEdge >= x + width * .78f || progress >= .84f) {
                    drawIntoCanvas { canvas -> canvas.nativeCanvas.drawText(c.toString(), x, baseline, paint) }
                }
                x += width + gap
            }

            val scale = (textSize / 76f).coerceIn(.68f, 1.18f) * (1f - .34f * easeOut(resolve))
            val y = baseline - textSize * .30f
            val body = Offset(scorpionX, y)
            val stroke = 3.2f * scale

            // Eight legs: four distinct, downward-facing pairs under the abdomen.
            val legPairs = listOf(
                Pair(-.34f, -.24f), Pair(-.17f, -.08f), Pair(.08f, .12f), Pair(.29f, .30f)
            )
            legPairs.forEachIndexed { i, pair ->
                val gait = if (progress < .84f) sin(progress * 88f + i * 1.7f) * textSize * .035f else 0f
                for (side in listOf(-1f, 1f)) {
                    val hip = Offset(scorpionX + textSize * pair.first, y + textSize * .10f)
                    val knee = Offset(scorpionX + textSize * (pair.first + side * .16f), y + textSize * .31f)
                    val foot = Offset(scorpionX + textSize * (pair.first + side * .30f), y + textSize * (.60f + gait / textSize))
                    drawLine(Color(0xFF080A0E), hip, knee, stroke * 2.1f, cap = StrokeCap.Round)
                    drawLine(Chrome, hip, knee, stroke, cap = StrokeCap.Round)
                    drawLine(Chrome, knee, foot, stroke * .8f, cap = StrokeCap.Round)
                    drawLine(Silver.copy(alpha = .7f), knee, foot, stroke * .22f, cap = StrokeCap.Round)
                }
            }

            // Long segmented abdomen, oriented in the direction of travel.
            drawOval(Color(0xFF080A0D), topLeft = Offset(scorpionX - textSize * .34f, y - textSize * .16f), size = androidx.compose.ui.geometry.Size(textSize * .72f, textSize * .43f))
            drawOval(Chrome, topLeft = Offset(scorpionX - textSize * .32f, y - textSize * .15f), size = androidx.compose.ui.geometry.Size(textSize * .68f, textSize * .40f), style = Stroke(stroke))
            for (i in 0..3) {
                val sx = scorpionX - textSize * .24f + i * textSize * .16f
                drawLine(Crimson, Offset(sx, y - textSize * .13f), Offset(sx + textSize * .015f, y + textSize * .17f), stroke * 1.05f)
                drawLine(Silver.copy(alpha = .45f), Offset(sx, y - textSize * .10f), Offset(sx + textSize * .015f, y + textSize * .02f), stroke * .22f)
            }
            // Head and thorax.
            drawOval(Color(0xFF090B0F), topLeft = Offset(scorpionX + textSize * .22f, y - textSize * .19f), size = androidx.compose.ui.geometry.Size(textSize * .29f, textSize * .38f))
            drawOval(Crimson, topLeft = Offset(scorpionX + textSize * .30f, y - textSize * .16f), size = androidx.compose.ui.geometry.Size(textSize * .10f, textSize * .10f))
            // Two unmistakable forward pincers.
            for (side in listOf(-1f, 1f)) {
                val base = Offset(scorpionX + textSize * .43f, y + side * textSize * .015f)
                val wrist = Offset(scorpionX + textSize * .62f, y + side * textSize * .12f)
                val tip = Offset(scorpionX + textSize * .76f, y + side * textSize * .24f)
                drawLine(Chrome, base, wrist, stroke * 1.7f, cap = StrokeCap.Round)
                drawLine(Crimson, wrist, tip, stroke * 1.35f, cap = StrokeCap.Round)
                drawLine(Silver, tip, Offset(tip.x + textSize * .11f, tip.y - side * textSize * .12f), stroke, cap = StrokeCap.Round)
                drawLine(Silver, tip, Offset(tip.x + textSize * .11f, tip.y + side * textSize * .12f), stroke, cap = StrokeCap.Round)
            }
            // Raised, segmented tail curls backwards over the body and ends in a stinger.
            val tail = Path().apply {
                moveTo(scorpionX - textSize * .24f, y - textSize * .02f)
                cubicTo(scorpionX - textSize * .55f, y - textSize * .30f, scorpionX - textSize * .48f, y - textSize * .90f, scorpionX - textSize * .08f, y - textSize * .92f)
                cubicTo(scorpionX + textSize * .10f, y - textSize * .94f, scorpionX + textSize * .16f, y - textSize * .78f, scorpionX + textSize * .12f, y - textSize * .64f)
            }
            drawPath(tail, Color(0xFF07090D), style = Stroke(stroke * 2.9f, cap = StrokeCap.Round))
            drawPath(tail, Chrome, style = Stroke(stroke * 1.8f, cap = StrokeCap.Round))
            for (i in 1..5) {
                val t = i / 6f
                val px = scorpionX - textSize * .48f + textSize * .42f * t
                val py = y - textSize * (.32f + .60f * sin(t * Math.PI).toFloat())
                drawCircle(Crimson, stroke * 1.35f, Offset(px, py))
                drawCircle(Silver.copy(alpha = .75f), stroke * .36f, Offset(px - stroke * .35f, py - stroke * .4f))
            }
            val stinger = Path().apply {
                moveTo(scorpionX + textSize * .12f, y - textSize * .64f)
                quadraticTo(scorpionX + textSize * .34f, y - textSize * .78f, scorpionX + textSize * .29f, y - textSize * .48f)
                quadraticTo(scorpionX + textSize * .20f, y - textSize * .56f, scorpionX + textSize * .12f, y - textSize * .64f)
            }
            drawPath(stinger, Crimson)
            drawPath(stinger, Silver.copy(alpha = .75f), style = Stroke(stroke * .28f))

            val underline = easeOut(((progress - .84f) / .16f).coerceIn(0f, 1f))
            if (underline > 0f) {
                drawLine(Crimson, Offset(startX, baseline + textSize * .30f), Offset(startX + totalWidth * underline, baseline + textSize * .30f), 3.5f, cap = StrokeCap.Round)
            }
        }
    }
}

private fun easeOut(v: Float) = 1f - (1f - v) * (1f - v)
private fun easeInOut(v: Float) = v * v * (3f - 2f * v)
