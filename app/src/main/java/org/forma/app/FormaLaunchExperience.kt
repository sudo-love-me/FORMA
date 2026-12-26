package org.forma.app

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.asImageBitmap
import com.caverock.androidsvg.SVG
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
import kotlin.math.max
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
    val scorpionArtwork = remember(context) {
        runCatching {
            val svg = context.assets.open("brand/forma-scorpion.svg").use { input ->
                SVG.getFromInputStream(input)
            }
            // Render once at 2x source resolution; every animation frame reuses
            // this immutable bitmap instead of rebuilding dozens of vector paths.
            svg.setDocumentWidth("880px")
            svg.setDocumentHeight("620px")
            Bitmap.createBitmap(880, 620, Bitmap.Config.ARGB_8888).also { bitmap ->
                svg.renderToCanvas(AndroidCanvas(bitmap))
            }.asImageBitmap()
        }.onFailure {
            Log.e(TRACE, "Unable to load canonical banner scorpion artwork", it)
        }.getOrNull()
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
            drawScorpion(t, scorpionArtwork)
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
private fun DrawScope.drawScorpion(t: Float, artwork: androidx.compose.ui.graphics.ImageBitmap?) {
    if (t < .8f || artwork == null) return

    val jumpProgress = phase(t, 5f, .45f)
    val settle = smooth(jumpProgress)
    val x = mix(walkX(minOf(t, 4.6f)), 200f, settle)
    val y = mix(415f, 278f, settle) - 150f * sin(PI.toFloat() * jumpProgress)
    val bodyScale = mix(.94f, .88f, settle)
    val gaitTime = minOf(t, 4.7f)
    // The original banner scorpion faces right. Mirror it only during the
    // return leap so its pincers lead toward the silver F.
    val facingX = if (t >= 5f && settle < .92f) -bodyScale else bodyScale
    val walking = t < 4.7f

    withTransform({
        translate(x, y)
        scale(facingX, bodyScale, Offset.Zero)
        rotate(
            (-3.5f * sin(gaitTime * 2.2f) * (1f - settle)) +
                (-7f * sin(PI.toFloat() * jumpProgress)),
            Offset.Zero
        )
    }) {
        // Legs are drawn from the same path coordinates and finish used by
        // the banner artwork, but remain independent articulated limbs.
        drawScorpionLegs(gaitTime, jumpProgress, foreground = false, walking = walking)

        // Exact banner body, armor, tail and pincers; the leg paths are
        // intentionally separated so their joints can animate independently.
        drawImage(
            image = artwork,
            dstOffset = IntOffset(-153, -215),
            dstSize = IntSize(360, 254)
        )

        drawScorpionLegs(gaitTime, jumpProgress, foreground = true, walking = walking)
    }
}

private fun DrawScope.drawScorpionLegs(
    gaitTime: Float,
    jumpProgress: Float,
    foreground: Boolean,
    walking: Boolean
) {
    // Convert the banner SVG's inner scorpion-group coordinates into the
    // bitmap's destination coordinates. The scale preserves its original
    // 1.8x SVG group transform and exact limb proportions.
    withTransform({
        translate(-35.18f, -0.5f)
        scale(1.473f, 1.473f, Offset.Zero)
    }) {
        val roots = if (foreground) {
            arrayOf(
                floatArrayOf(-26f, -24f, -52f, -40f, -66f, -13f, -70f, 0f),
                floatArrayOf(-10f, -21f, -26f, -38f, -34f, -13f, -36f, 0f),
                floatArrayOf(8f, -21f, 12f, -36f, 6f, -13f, 4f, 0f),
                floatArrayOf(22f, -23f, 40f, -33f, 37f, -13f, 36f, 0f)
            )
        } else {
            arrayOf(
                floatArrayOf(-22f, -34f, -42f, -58f, -60f, -13f, -64f, 0f),
                floatArrayOf(-6f, -34f, -20f, -60f, -31f, -13f, -34f, 0f),
                floatArrayOf(10f, -34f, 18f, -58f, 10f, -13f, 8f, 0f),
                floatArrayOf(24f, -34f, 42f, -56f, 45f, -13f, 46f, 0f)
            )
        }
        val rust = if (foreground) Color(0xFFA83216) else Color(0xFF5A1A0C)
        val shadow = if (foreground) Color(0xFF1C0806) else Color(0xFF120605)
        val jump = smooth(jumpProgress)
        roots.forEachIndexed { index, leg ->
            val stagger = index * PI.toFloat() + if (foreground) PI.toFloat() * .55f else 0f
            val stride = if (walking) sin(gaitTime * 2f * PI.toFloat() * 1.65f + stagger) else 0f
            val lift = if (walking) maxOf(0f, cos(gaitTime * 2f * PI.toFloat() * 1.65f + stagger)) * 5f else 0f

            val rootX = leg[0]
            val rootY = leg[1]
            val kneeX = leg[2] - stride * 2.2f
            val kneeY = leg[3] + lift * .25f + jump * 7f
            val ankleX = leg[4] + stride * 5.5f * (1f - jump) - jump * 3f
            val ankleY = leg[5] - lift - jump * 8f
            val footX = leg[6] + stride * 6.5f * (1f - jump) - jump * 5f
            val footY = leg[7] - lift - jump * 6f

            drawLine(rust, Offset(rootX, rootY), Offset(kneeX, kneeY), 6f, cap = StrokeCap.Round)
            drawLine(rust, Offset(kneeX, kneeY), Offset(ankleX, ankleY), 6f, cap = StrokeCap.Round)
            drawLine(rust, Offset(ankleX, ankleY), Offset(footX, footY), 6f, cap = StrokeCap.Round)
            drawLine(shadow, Offset(rootX, rootY), Offset(kneeX, kneeY), 3f, cap = StrokeCap.Round)
            drawLine(shadow, Offset(kneeX, kneeY), Offset(ankleX, ankleY), 3f, cap = StrokeCap.Round)
            drawLine(shadow, Offset(ankleX, ankleY), Offset(footX, footY), 3f, cap = StrokeCap.Round)
        }
    }
}
