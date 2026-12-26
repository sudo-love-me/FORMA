package org.forma.app

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.caverock.androidsvg.SVG

private const val BRAND_TAG = "FormaBrandLogo"

/** Renders the bundled, local FORMA brand lockup without network access. */
@Composable
internal fun FormaBrandLogo(modifier: Modifier = Modifier.height(104.dp)) {
    val context = LocalContext.current
    val bitmap = remember(context) {
        runCatching {
            val svg = SVG.getFromAsset(context.assets, "brand/forma-logo.svg")
            svg.setDocumentWidth("1600px")
            svg.setDocumentHeight("500px")
            Bitmap.createBitmap(1600, 500, Bitmap.Config.ARGB_8888).also { target ->
                val canvas = AndroidCanvas(target)
                canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
                svg.renderToCanvas(canvas)
            }
        }.onFailure { Log.e(BRAND_TAG, "Unable to render bundled FORMA logo", it) }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "FORMA Office — King Scorpion logo",
            modifier = modifier.fillMaxWidth(),
            contentScale = ContentScale.Fit
        )
    }
}
