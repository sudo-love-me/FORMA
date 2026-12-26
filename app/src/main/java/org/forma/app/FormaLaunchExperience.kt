package org.forma.app

import android.graphics.Color as AndroidColor
import android.provider.Settings
import android.util.Log
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.GZIPInputStream

private const val FIRST_LAUNCH_DURATION_MS = 5_600L
private const val RETURNING_LAUNCH_DURATION_MS = 1_500L
private const val FIRST_LAUNCH_FALLBACK_MS = 6_400L
private const val RETURNING_LAUNCH_FALLBACK_MS = 1_700L

/** Plays the bundled FORMA sequence locally. The entire screen is a tap-to-open surface. */
@Composable
internal fun FormaLaunchExperience(
    isFirstLaunch: Boolean,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val finishState = rememberUpdatedState(onFinished)
    val finished = remember { AtomicBoolean(false) }
    val finish = remember {
        {
            if (finished.compareAndSet(false, true)) {
                Log.i("FORMA_LAUNCH_TRACE", "Launch finish callback invoked; firstLaunch=$isFirstLaunch")
                finishState.value.invoke()
            }
        }
    }
    val animationsEnabled = remember {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }.getOrDefault(true)
    }

    if (!animationsEnabled) {
        LaunchedEffect(Unit) { finish() }
        Box(Modifier.fillMaxSize().background(Color.Black))
        return
    }

    val webView = remember(isFirstLaunch) {
        WebView(context).apply {
            setBackgroundColor(AndroidColor.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.blockNetworkLoads = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest
                ): Boolean {
                    if (request.url.scheme == "forma" &&
                        request.url.host == "animation-finished"
                    ) {
                        finish()
                    }
                    return true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    Log.i("FORMA_LAUNCH_TRACE", "Launch HTML page finished loading")
                    if (!isFirstLaunch && view != null) {
                        val playbackRate =
                            FIRST_LAUNCH_DURATION_MS.toFloat() /
                                RETURNING_LAUNCH_DURATION_MS.toFloat()
                        view.evaluateJavascript(
                            "document.getAnimations().forEach(function(animation) {" +
                                "animation.playbackRate = $playbackRate;" +
                                "});",
                            null
                        )
                    }
                }
            }
            val html = context.assets.open("brand/forma-launch-animation.html.gz").use { input ->
                GZIPInputStream(input).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
            loadDataWithBaseURL("https://forma.invalid/", html, "text/html", "UTF-8", null)
        }
    }

    val fallbackDuration = if (isFirstLaunch) {
        FIRST_LAUNCH_FALLBACK_MS
    } else {
        RETURNING_LAUNCH_FALLBACK_MS
    }
    LaunchedEffect(webView, fallbackDuration) {
        delay(fallbackDuration)
        finish()
    }
    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(factory = { webView }, modifier = Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().clickable(
                enabled = true,
                onClickLabel = "Open FORMA now",
                role = Role.Button,
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = finish
            )
        )
    }
}
