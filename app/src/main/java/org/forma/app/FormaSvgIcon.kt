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

private val ALLOWED_ICON_ASSETS = setOf(
    "add", "description", "document_scanner", "draw", "edit_document",
    "explore", "folder_open", "home", "person", "picture_as_pdf",
    "search", "send", "signature", "slideshow", "swap_horiz", "upload_file"
)

internal fun isAllowedFormaIconAsset(assetName: String): Boolean =
    assetName in ALLOWED_ICON_ASSETS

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
        if (!isAllowedFormaIconAsset(assetName)) {
            // Do not derive asset paths from arbitrary caller input.
            Log.w(ICON_TAG, "Rejected unsupported bundled icon asset")
            return@remember null
        }
        try {
            val svg = SVG.getFromAsset(
                context.assets,
                "icons/material-symbols-rounded/$assetName.svg"
            )
            Bitmap.createBitmap(
                ICON_BITMAP_SIZE,
                ICON_BITMAP_SIZE,
                Bitmap.Config.ARGB_8888
            ).also { target ->
                svg.renderToCanvas(
                    AndroidCanvas(target),
                    RectF(0f, 0f, ICON_BITMAP_SIZE.toFloat(), ICON_BITMAP_SIZE.toFloat())
                )
            }
        } catch (exception: Exception) {
            Log.e(ICON_TAG, "Unable to render bundled icon: $assetName", exception)
            null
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
