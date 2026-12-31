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
import android.animation.ValueAnimator
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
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

    fun isAnimationEnabled(platformAnimatorsEnabled: Boolean): Boolean =
        platformAnimatorsEnabled
}

internal val LocalFormaMotionEnabled = staticCompositionLocalOf { true }

/**
 * Observes Android's animator and transition animation settings for the lifetime
 * of the calling composition. The observer is always unregistered on disposal.
 *
 * Android's animator duration scale is a platform signal, not a complete
 * reduced-motion accessibility preference; this policy remains intentionally
 * extensible.
 */
@Composable
internal fun rememberFormaMotionEnabled(): Boolean {
    val context = LocalContext.current
    var motionEnabled by remember(context) {
        mutableStateOf(FormaMotionPolicy.isAnimationEnabled(ValueAnimator.areAnimatorsEnabled()))
    }

    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                motionEnabled = FormaMotionPolicy.isAnimationEnabled(ValueAnimator.areAnimatorsEnabled())
            }
        }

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
        motionEnabled = FormaMotionPolicy.isAnimationEnabled(ValueAnimator.areAnimatorsEnabled())

        onDispose {
            resolver.unregisterContentObserver(observer)
        }
    }

    return motionEnabled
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
    color: Color? = null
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
                color = color ?: MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
