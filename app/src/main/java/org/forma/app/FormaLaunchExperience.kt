package org.forma.app

import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val TRACE = "FORMA_LAUNCH_TRACE"
private const val FULL_MS = 5_600
private const val RETURN_MS = 1_500
private val SilverStops = arrayOf(
    0f to Color.White, .3f to Color(0xFFC3C8CE), .52f to Color(0xFF747A82),
    .62f to Color(0xFFEEF1F4), 1f to Color(0xFF858B93)
)
private val ShellStops = arrayOf(
    0f to Color(0xFFE8604C), .2f to Color(0xFF9E1515), .43f to Color(0xFF5A1C0B),
    .66f to Color(0xFF180807), 1f to Color(0xFF050303)
)
private val Red = Color(0xFFE50914)
private fun path(data: String) = PathParser().parsePathString(data).toPath().apply {
    fillType = PathFillType.EvenOdd
}
private val FPath by lazy {
    path("M250 70H442L412 114H290Q268 114 262 132H394L368 172H248L220 250H166L218 112Q230 72 250 70Z")
}
private val ScorpionStingerPath by lazy { path("M-83 -128Q-70 -149 -66 -174Q-54 -156 -66 -130L-75 -117Z") }
private val ScorpionClawUpperPath by lazy { path("M91 -38Q111 -57 133 -46Q143 -40 145 -28Q131 -36 119 -33Q108 -29 100 -20Z") }
private val ScorpionClawLowerPath by lazy { path("M94 -25Q113 -8 137 -15Q146 -18 151 -29Q136 -25 123 -29Q109 -34 99 -39Z") }
private val ScorpionTailPoints = listOf(
    Offset(-88f, -30f), Offset(-120f, -49f), Offset(-139f, -78f),
    Offset(-133f, -108f), Offset(-108f, -128f), Offset(-79f, -126f)
)
private val Letters by lazy {
    listOf(
        87f to "M0 0H52L54 18H51Q47 4 30 4H19V32H28Q38 32 39 23H42V46H39Q38 36 28 36H19V59Q19 67 27 68V70H0V68Q7 67 7 59V11Q7 3 0 2Z",
        163f to "M34-1C55-1 68 15 68 35S55 71 34 71S0 55 0 35S13-1 34-1ZM34 2C21 2 14 16 14 35S21 68 34 68S54 54 54 35S47 2 34 2Z",
        253f to "M0 0H32Q58 0 58 18Q58 33 40 36L60 65Q63 68 68 68V70H52L28 38H19V59Q19 67 27 68V70H0V68Q7 67 7 59V11Q7 3 0 2ZM19 3V35H29Q44 35 44 19Q44 3 29 3Z",
        343f to "M0 70V68Q8 67 9 60L13 6Q11 2 4 2V0H22L44 52L65 0H82V2Q74 3 74 11V59Q74 67 82 68V70H54V68Q62 67 62 59V9L38 70H36L15 14L12 60Q13 67 20 68V70Z",
        447f to "M32 0H38L64 61Q67 68 72 68V70H44V68Q53 68 50 61L44 46H20L15 60Q13 67 22 68V70H0V68Q7 67 10 60ZM32 17L21 43H43Z"
    ).map { (x, d) -> x to path(d) }
}
private fun clamp(v: Float) = v.coerceIn(0f, 1f)
private fun smooth(v: Float) = v * v * (3f - 2f * v)
private fun phase(t: Float, start: Float, length: Float) = clamp((t - start) / length)
private fun mix(a: Float, b: Float, p: Float) = a + (b - a) * p
private fun walkX(t: Float): Float {
    if (t < 1.6f) {
        val p = phase(t, .8f, .8f)
        return mix(-100f, 166f, p * (1.65f - .65f * p))
    }
    val tail = when {
        t < 2.4f -> mix(108f, 172f, phase(t, 1.6f, .8f))
        t < 3.6f -> mix(172f, 312f, phase(t, 2.4f, 1.2f))
        else -> mix(312f, 462f, phase(t, 3.6f, 1f))
    }
    return tail + 58f
}

/** Offline, native Compose launch animation based on the supplied FORMA vector choreography. */
@Composable
internal fun FormaLaunchExperience(isFirstLaunch: Boolean, onFinished: () -> Unit) {
    val context = LocalContext.current
    val callback = rememberUpdatedState(onFinished)
    val completed = remember { AtomicBoolean(false) }
    val finish = remember {
        {
            if (completed.compareAndSet(false, true)) {
                Log.i(TRACE, "Native launch animation completed")
                callback.value.invoke()
            }
        }
    }
    val motionEnabled = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        }.onFailure { Log.w(TRACE, "Unable to read animation scale; retaining standard motion") }
            .getOrDefault(true)
    }
    val timeline = remember { Animatable(0f) }
    LaunchedEffect(isFirstLaunch, motionEnabled) {
        if (!motionEnabled) {
            Log.i(TRACE, "Native launch animation skipped for reduced motion")
            finish()
        } else {
            Log.i(TRACE, "Native launch animation started; firstLaunch=$isFirstLaunch")
            val durationMs = if (isFirstLaunch) FULL_MS else RETURN_MS
            // Use the Android main looper for the safety deadline. Compose's
            // animation frame clock can stall independently of Handler scheduling,
            // so a coroutine timeout tied to the animation context is not sufficient.
            val mainHandler = Handler(Looper.getMainLooper())
            val watchdog = Runnable {
                Log.w(TRACE, "Launch animation exceeded its completion deadline; opening workspace")
                finish()
            }
            if (!mainHandler.postDelayed(watchdog, durationMs + 2_000L)) {
                Log.e(TRACE, "Unable to schedule launch completion watchdog; opening workspace")
                finish()
                return@LaunchedEffect
            }
            try {
                timeline.animateTo(
                    1f,
                    tween(durationMillis = durationMs, easing = LinearEasing)
                )
                finish()
            } finally {
                mainHandler.removeCallbacks(watchdog)
            }
        }
    }
    Canvas(
        Modifier.fillMaxSize().background(Color.Black).clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClickLabel = "Open FORMA now",
            onClick = finish
        ).semantics { contentDescription = "FORMA launch animation. Tap to continue." }
    ) {
        val t = timeline.value * 5.6f
        val unit = minOf(size.width / 600f, size.height / 1067f)
        withTransform({
            translate((size.width - 600f * unit) / 2f, (size.height - 1067f * unit) / 2f)
            scale(unit, unit, Offset.Zero)
            clipRect(0f, 0f, 600f, 1067f)
            translate(0f, 260f)
        }) {
            drawGlow(260f, 256f, 180f, 14f, if (t < .52f) 0f else clamp(1f - (t - .52f) / .8f))
            val drop = phase(t, 0f, .8f)
            val dropY = if (drop < .65f) -620f * (1f - (drop / .65f) * (drop / .65f))
                else -24f * sin((drop - .65f) / .35f * PI.toFloat())
            withTransform({ translate(-45f, dropY) }) { drawSilver(FPath) }
            if (t >= 1.6f) {
                val wipe = if (t < 4.6f) walkX(t) - 58f else 600f
                withTransform({
                    clipRect(0f, 340f, wipe, 420f)
                    translate(285f, 350f)
                    scale(.78f, .78f, Offset.Zero)
                    translate(-303f, -350f)
                }) {
                    Letters.forEach { (x, letter) ->
                        withTransform({ translate(x, 350f) }) { drawSilver(letter) }
                    }
                }
            }
            drawUnderline(t)
            drawScorpion(t)
        }
    }
}

private fun DrawScope.drawSilver(p: Path) {
    val b = p.getBounds()
    drawPath(p, Brush.linearGradient(*SilverStops, start = b.topLeft,
        end = Offset(b.left + b.width * .2f, b.bottom)))
    // Use one clipped gradient instead of hundreds of scanline draw calls.
    // The previous per-frame loop made the intro expensive on software-backed
    // and emulator renderers, delaying the first useful frame.
    clipPath(p) {
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = .16f),
                .48f to Color.Transparent,
                1f to Color.Black.copy(alpha = .12f),
                startY = b.top,
                endY = b.bottom
            ),
            topLeft = b.topLeft,
            size = androidx.compose.ui.geometry.Size(b.width, b.height)
        )
    }
    drawPath(p, Color.White.copy(alpha = .6f), style = Stroke(1f))
}
private fun DrawScope.drawGlow(x: Float, y: Float, rx: Float, ry: Float, alpha: Float) {
    if (alpha <= 0f) return
    withTransform({ translate(x, y); scale(1f, ry / rx, Offset.Zero) }) {
        drawCircle(Brush.radialGradient(
            0f to Red.copy(alpha = .8f), 1f to Color.Transparent,
            center = Offset.Zero, radius = rx
        ), radius = rx, alpha = alpha)
    }
}
private fun DrawScope.drawUnderline(t: Float) {
    drawGlow(286f, 430f, 230f, 20f, .7f * phase(t, 4.8f, .8f))
    val w = 424f * smooth(phase(t, 4.6f, .9f))
    if (w > 0f) drawRect(
        Brush.horizontalGradient(
            0f to Color.Transparent, .2f to Red, .5f to Color(0xFFFFC2C8),
            .8f to Red, 1f to Color.Transparent, startX = 74f, endX = 74f + w
        ), Offset(74f, 429f), androidx.compose.ui.geometry.Size(w, 3f)
    )
}
private fun DrawScope.drawScorpion(t: Float) {
    if (t < .8f) return

    // Keep the original choreography and endpoint, but give the animal a
    // substantially larger silhouette and a more articulated, armored form.
    val settle = smooth(phase(t, 5f, .45f))
    val x = mix(walkX(minOf(t, 4.6f)), 200f, settle)
    val y = mix(415f, 278f, settle) - 150f * sin(PI.toFloat() * phase(t, 5f, .45f))
    val bodyScale = mix(.94f, .88f, settle)
    val gaitTime = minOf(t, 4.7f)
    // The scorpion travels back toward the silver F during its leap.
    // Face left while airborne, then turn back toward the F as it lands.
    // This keeps the claws leading the movement instead of the tail.
    val facingX = if (t >= 5f && settle < .92f) -bodyScale else bodyScale

    withTransform({
        translate(x, y)
        scale(facingX, bodyScale, Offset.Zero)
        rotate(-3.5f * sin(gaitTime * 2.2f) * (1f - settle), Offset.Zero)
    }) {
        val armor = Brush.linearGradient(
            0f to Color(0xFF7D201A),
            .16f to Color(0xFF34100E),
            .38f to Color(0xFF080909),
            .58f to Color(0xFF242326),
            .76f to Color(0xFF090707),
            1f to Color(0xFF7B211B),
            start = Offset(-80f, -150f),
            end = Offset(100f, 10f)
        )
        val redEdge = Color(0xFFB52B22)
        val hotEdge = Color(0xFFE45A43)
        val darkMetal = Color(0xFF08090B)
        val jointMetal = Color(0xFF282326)

        // Rear abdomen: overlapping armored tergites with dark seams and
        // narrow crimson reflections rather than a single smooth oval.
        val abdomen = Path().apply {
            moveTo(-52f, -49f)
            cubicTo(-83f, -58f, -111f, -45f, -117f, -25f)
            cubicTo(-123f, -6f, -105f, 8f, -76f, 7f)
            cubicTo(-52f, 6f, -34f, -8f, -27f, -27f)
            cubicTo(-22f, -39f, -34f, -48f, -52f, -49f)
            close()
        }
        drawPath(abdomen, darkMetal)
        for (segment in 0..4) {
            val sx = -111f + segment * 17f
            val sy = -25f + 3f * sin(segment * .7f)
            val plate = Path().apply {
                moveTo(sx, sy - 17f)
                cubicTo(sx + 9f, sy - 23f, sx + 20f, sy - 18f, sx + 23f, sy - 7f)
                cubicTo(sx + 25f, sy + 3f, sx + 16f, sy + 12f, sx + 5f, sy + 11f)
                cubicTo(sx - 3f, sy + 8f, sx - 5f, sy - 7f, sx, sy - 17f)
                close()
            }
            drawPath(plate, armor)
            drawPath(plate, redEdge.copy(alpha = .75f), style = Stroke(1.6f))
            drawLine(
                Color(0xFFFF8264).copy(alpha = .42f),
                Offset(sx + 3f, sy - 13f),
                Offset(sx + 13f, sy - 15f),
                1.1f
            )
        }

        // Eight jointed walking legs. Each has a shadow, an armored upper
        // segment, a bright rim, visible joints and a tapered lower segment.
        for (i in 0..7) {
            val side = if (i < 4) -1f else 1f
            val n = i % 4
            val stride = sin(gaitTime * 12f + n * PI.toFloat() + if (side < 0f) 0f else PI.toFloat())
            val lift = maxOf(0f, stride) * 8f * (1f - settle)
            val hipX = -43f + n * 16f
            val hipY = if (side < 0f) -38f else -19f
            val kneeX = hipX + (n - 1.35f) * 17f + stride * 8f
            val kneeY = hipY + side * 27f - lift
            val footX = kneeX + (n - 1.3f) * 13f + stride * 12f
            val footY = 8f - lift * .45f
            val upper = Path().apply {
                moveTo(hipX, hipY)
                quadraticTo(hipX + 7f, hipY + side * 10f, kneeX, kneeY)
            }
            val lower = Path().apply {
                moveTo(kneeX, kneeY)
                quadraticTo(kneeX + 4f, kneeY + side * 12f, footX, footY)
            }
            drawPath(upper, Color(0xFF020303), style = Stroke(10f, cap = StrokeCap.Round))
            drawPath(lower, Color(0xFF020303), style = Stroke(7f, cap = StrokeCap.Round))
            drawPath(upper, armor, style = Stroke(6f, cap = StrokeCap.Round))
            drawPath(lower, Color(0xFF292326), style = Stroke(3.6f, cap = StrokeCap.Round))
            drawPath(upper, redEdge.copy(alpha = .8f), style = Stroke(1.1f, cap = StrokeCap.Round))
            drawCircle(jointMetal, 4.8f, Offset(kneeX, kneeY))
            drawCircle(hotEdge.copy(alpha = .75f), 1.35f, Offset(kneeX - 1f, kneeY - 1f))
            drawCircle(darkMetal, 3.2f, Offset(hipX, hipY))
            drawLine(Color(0xFF8D3028), Offset(footX - 3f, footY), Offset(footX + 3f, footY + 1f), 1.5f)
        }

        // Main carapace, with a raised central ridge, segmented side plates,
        // subtle pitting and a specular highlight along the upper shell.
        val carapace = Path().apply {
            moveTo(-58f, -45f)
            cubicTo(-48f, -67f, -17f, -76f, 13f, -65f)
            cubicTo(35f, -58f, 49f, -43f, 51f, -25f)
            cubicTo(53f, -9f, 38f, 1f, 13f, 1f)
            lineTo(-39f, -4f)
            cubicTo(-63f, -10f, -73f, -27f, -58f, -45f)
            close()
        }
        drawPath(carapace, Color(0xFF020303))
        drawPath(carapace, armor)
        drawPath(carapace, redEdge, style = Stroke(2f))
        val ridge = Path().apply {
            moveTo(-47f, -48f)
            cubicTo(-22f, -72f, 13f, -68f, 37f, -45f)
        }
        drawPath(ridge, Color(0xFFFF8062).copy(alpha = .58f), style = Stroke(2f, cap = StrokeCap.Round))
        drawPath(ridge, Color.White.copy(alpha = .18f), style = Stroke(1f, cap = StrokeCap.Round))
        for (i in 0..5) {
            val px = -42f + i * 14f
            drawCircle(Color(0xFFB63A2D).copy(alpha = .42f), 1.15f, Offset(px, -40f + (i % 2) * 5f))
        }

        // Tail is built from individually articulated armored rings. The
        // segments follow a controlled curve and lead to a distinct stinger.
        for (i in 0 until ScorpionTailPoints.lastIndex) {
            val a = ScorpionTailPoints[i]
            val b = ScorpionTailPoints[i + 1]
            val control = Offset((a.x + b.x) * .5f - 5f, (a.y + b.y) * .5f - 5f)
            val segment = Path().apply {
                moveTo(a.x, a.y)
                quadraticTo(control.x, control.y, b.x, b.y)
            }
            drawPath(segment, Color(0xFF020303), style = Stroke(20f - i * 1.4f, cap = StrokeCap.Round))
            drawPath(segment, armor, style = Stroke(15f - i * 1.1f, cap = StrokeCap.Round))
            drawPath(segment, redEdge.copy(alpha = .9f), style = Stroke(1.5f, cap = StrokeCap.Round))
            drawCircle(jointMetal, 3.2f - i * .15f, b)
            drawCircle(hotEdge.copy(alpha = .7f), 1.1f, Offset(b.x - 1f, b.y - 1f))
        }
        val stinger = ScorpionStingerPath
        drawPath(stinger, Color(0xFF020303))
        drawPath(stinger, Brush.linearGradient(
            0f to Color(0xFFB83A2D), .35f to Color(0xFF171012), 1f to Color(0xFF050505),
            start = Offset(-84f, -170f), end = Offset(-62f, -120f)
        ))
        drawPath(stinger, hotEdge.copy(alpha = .85f), style = Stroke(1.2f))
        drawLine(Color.White.copy(alpha = .45f), Offset(-73f, -159f), Offset(-70f, -143f), 1f)

        // Two powerful forward pedipalps with separate pincers and hooked
        // fingers. They are intentionally distinct from the walking legs.
        val armLeft = Path().apply {
            moveTo(35f, -43f); cubicTo(52f, -59f, 72f, -60f, 86f, -46f)
            cubicTo(95f, -37f, 99f, -26f, 105f, -23f)
        }
        val armRight = Path().apply {
            moveTo(29f, -20f); cubicTo(48f, -6f, 70f, -8f, 86f, -20f)
            cubicTo(96f, -27f, 102f, -30f, 109f, -28f)
        }
        for (arm in listOf(armLeft, armRight)) {
            drawPath(arm, Color(0xFF020303), style = Stroke(13f, cap = StrokeCap.Round))
            drawPath(arm, armor, style = Stroke(9f, cap = StrokeCap.Round))
            drawPath(arm, redEdge, style = Stroke(1.4f, cap = StrokeCap.Round))
        }
        val clawUpper = ScorpionClawUpperPath
        val clawLower = ScorpionClawLowerPath
        for (claw in listOf(clawUpper, clawLower)) {
            drawPath(claw, Color(0xFF020303))
            drawPath(claw, armor)
            drawPath(claw, hotEdge.copy(alpha = .9f), style = Stroke(1.5f))
        }
        drawCircle(Color(0xFFFF6B51), 2.2f, Offset(28f, -49f))
        drawCircle(Color(0xFF350C0B), 4.5f, Offset(28f, -49f), style = Stroke(1.2f))
        drawLine(Color.White.copy(alpha = .3f), Offset(-26f, -61f), Offset(3f, -65f), 1.1f)
    }
}

