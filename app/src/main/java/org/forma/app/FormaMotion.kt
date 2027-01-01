package org.forma.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import android.animation.ValueAnimator
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Shared timing and platform-motion policy for selected FORMA UI transitions.
 *
 * Business operations must never depend on these values or on animation completion.
 */
internal object FormaMotionPolicy {
    const val MICRO_DURATION_MS = 120
    const val SHORT_DURATION_MS = 180
    const val STANDARD_DURATION_MS = 240
    const val EMPHASIS_DURATION_MS = 320

    fun isAnimationEnabled(
        platformAnimatorsEnabled: Boolean,
        animatorDurationScale: Float,
        transitionAnimationScale: Float,
        windowAnimationScale: Float
    ): Boolean {
        return platformAnimatorsEnabled &&
            animatorDurationScale.isFinite() && animatorDurationScale > 0f &&
            transitionAnimationScale.isFinite() && transitionAnimationScale > 0f &&
            windowAnimationScale.isFinite() && windowAnimationScale > 0f
    }
}

/**
 * Observes Android's animator and transition animation settings for the lifetime
 * of the calling composition. The observer is always unregistered on disposal.
 *
 * Android's animator duration scale is a platform signal, not a complete
 * reduced-motion accessibility preference; this policy remains intentionally
 * extensible.
 */
private val LocalFormaMotionEnabled = staticCompositionLocalOf { false }

/**
 * Installs one screen-tree motion policy observer for the whole FORMA UI.
 * Descendants read the same state, avoiding one ContentObserver per card or
 * status label while keeping policy updates live and disposal deterministic.
 */
@Composable
internal fun FormaMotionProvider(content: @Composable () -> Unit) {
    val motionEnabled = rememberPlatformFormaMotionEnabled()
    CompositionLocalProvider(LocalFormaMotionEnabled provides motionEnabled, content = content)
}

@Composable
internal fun rememberFormaMotionEnabled(): Boolean = LocalFormaMotionEnabled.current

@Composable
private fun rememberPlatformFormaMotionEnabled(): Boolean {
    val context = LocalContext.current
    var motionEnabled by remember(context) {
        mutableStateOf(isFormaMotionEnabled(context))
    }

    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                motionEnabled = isFormaMotionEnabled(context)
            }
        }
        var observerRegistered = false

        try {
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer
            )
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.TRANSITION_ANIMATION_SCALE),
                false,
                observer
            )
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.WINDOW_ANIMATION_SCALE),
                false,
                observer
            )
            observerRegistered = true
            motionEnabled = isFormaMotionEnabled(context)
        } catch (_: RuntimeException) {
            // If platform settings cannot be observed, fail closed: render without motion.
            motionEnabled = false
            try {
                resolver.unregisterContentObserver(observer)
            } catch (_: RuntimeException) {
                // Cleanup is best-effort; no animation state is allowed to depend on it.
            }
        }

        onDispose {
            if (observerRegistered) {
                try {
                    resolver.unregisterContentObserver(observer)
                } catch (_: RuntimeException) {
                    // Disposal must not crash the screen if the provider is unavailable.
                }
            }
        }
    }

    return motionEnabled
}

private fun isFormaMotionEnabled(context: Context): Boolean {
    return try {
        val resolver = context.contentResolver
        val animatorScale = Settings.Global.getFloat(
            resolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        val transitionScale = Settings.Global.getFloat(
            resolver,
            Settings.Global.TRANSITION_ANIMATION_SCALE,
            1f
        )
        val windowScale = Settings.Global.getFloat(
            resolver,
            Settings.Global.WINDOW_ANIMATION_SCALE,
            1f
        )
        FormaMotionPolicy.isAnimationEnabled(
            platformAnimatorsEnabled = ValueAnimator.areAnimatorsEnabled(),
            animatorDurationScale = animatorScale,
            transitionAnimationScale = transitionScale,
            windowAnimationScale = windowScale
        )
    } catch (_: RuntimeException) {
        // Settings access is not required for functionality; unavailable settings disable motion.
        false
    }
}

/**
 * Animates changes to non-sensitive, user-facing operation status text.
 * A null status renders no content. Callers must still derive status from the
 * real operation state; this helper does not imply operation completion.
 */
@Composable
internal fun FormaMotionStatusText(
    text: String?,
    modifier: Modifier = Modifier,
    style: TextStyle? = null,
    color: Color? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val motionEnabled = rememberFormaMotionEnabled()
    AnimatedContent(
        targetState = text,
        modifier = modifier,
        transitionSpec = {
            if (motionEnabled) {
                fadeIn(tween(FormaMotionPolicy.SHORT_DURATION_MS)) +
                    slideInVertically(tween(FormaMotionPolicy.SHORT_DURATION_MS)) { it / 8 } togetherWith
                    fadeOut(tween(FormaMotionPolicy.MICRO_DURATION_MS)) +
                    slideOutVertically(tween(FormaMotionPolicy.MICRO_DURATION_MS)) { -it / 8 }
            } else {
                EnterTransition.None togetherWith ExitTransition.None
            }
        },
        label = "forma-operation-status"
    ) { currentText ->
        if (currentText != null) {
            Text(
                text = currentText,
                style = style ?: MaterialTheme.typography.bodySmall,
                color = color ?: MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = maxLines,
                overflow = overflow
            )
        }
    }
}
