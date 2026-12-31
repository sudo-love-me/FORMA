package org.forma.app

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
