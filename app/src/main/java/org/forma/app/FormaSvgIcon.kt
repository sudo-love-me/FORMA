package org.forma.app

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.RectF
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.caverock.androidsvg.SVG

private const val ICON_TAG = "FormaSvgIcon"
private const val ICON_BITMAP_SIZE = 144

/**
 * Loads a bundled Material Symbols SVG once per asset name.
 *
 * Only compile-time app assets are accepted. The function never loads remote
 * SVG, user-provided markup, or file-system paths.
 */
@Composable
internal fun FormaSvgIcon(
    assetName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val bitmap = remember(context, assetName) {
        require(assetName.matches(Regex("[a-z_]+"))) {
            "Invalid bundled icon asset name"
        }
        fun renderBundledIcon(name: String): Bitmap {
            val svg = SVG.getFromAsset(
                context.assets,
                "icons/material-symbols-rounded/$name.svg"
            )
            svg.setDocumentWidth("${ICON_BITMAP_SIZE}px")
            svg.setDocumentHeight("${ICON_BITMAP_SIZE}px")
            return Bitmap.createBitmap(
                ICON_BITMAP_SIZE,
                ICON_BITMAP_SIZE,
                Bitmap.Config.ARGB_8888
            ).also { target ->
                val canvas = AndroidCanvas(target)
                canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
                svg.renderToCanvas(canvas)
            }
        }
        try {
            renderBundledIcon(assetName)
        } catch (exception: Exception) {
            Log.e(ICON_TAG, "Unable to render bundled SVG icon: $assetName", exception)
            try {
                renderBundledIcon("description")
            } catch (fallbackException: Exception) {
                Log.e(ICON_TAG, "Unable to render fallback SVG icon", fallbackException)
                null
            }
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            colorFilter = ColorFilter.tint(tint)
        )
    } else if (contentDescription != null) {
        Box(
            modifier = modifier.semantics {
                this.contentDescription = contentDescription
            }
        )
    } else {
        Box(modifier = modifier)
    }
}
