package org.forma.app

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.caverock.androidsvg.SVG
import java.util.zip.GZIPInputStream

private const val BRAND_TAG = "FormaBrandArtwork"

@Composable
internal fun FormaBrandLogo(modifier: Modifier = Modifier.height(112.dp)) {
    FormaBrandArtwork("brand/forma-app-logo.svg.gz", 1024, 1024,
        "FORMA black and red metallic scorpion app logo", modifier)
}

@Composable
internal fun FormaBrandBanner(modifier: Modifier = Modifier.height(150.dp)) {
    FormaBrandArtwork("brand/forma-banner.svg.gz", 1024, 500,
        "FORMA metallic scorpion brand banner", modifier)
}

@Composable
private fun FormaBrandArtwork(
    assetName: String,
    width: Int,
    height: Int,
    description: String,
    modifier: Modifier
) {
    val context = LocalContext.current
    val bitmap = remember(context, assetName) {
        runCatching {
            val svg = context.assets.open(assetName).use { input ->
                GZIPInputStream(input).use { SVG.getFromInputStream(it) }
            }
            svg.setDocumentWidth("${width}px")
            svg.setDocumentHeight("${height}px")
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { target ->
                val canvas = AndroidCanvas(target)
                canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
                svg.renderToCanvas(canvas)
            }
        }.onFailure { Log.e(BRAND_TAG, "Unable to render bundled FORMA artwork: $assetName", it) }.getOrNull()
    }
    if (bitmap != null) {
        Image(bitmap.asImageBitmap(), contentDescription = description,
            modifier = modifier.fillMaxWidth(), contentScale = ContentScale.Fit)
    }
}
