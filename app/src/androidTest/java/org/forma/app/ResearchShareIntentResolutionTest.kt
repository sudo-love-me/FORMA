package org.forma.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResearchShareIntentResolutionTest {
    @Test
    fun mainActivityAcceptsPlainTextSharesOnly() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val packageManager = context.packageManager

        val packageInfo = packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        assertFalse(
            "Research Online must not request direct network access.",
            packageInfo.requestedPermissions?.contains(Manifest.permission.INTERNET) == true
        )

        val plainTextIntent = Intent(Intent.ACTION_SEND).setType("text/plain")
        val plainTextTargets = packageManager.queryIntentActivities(
            plainTextIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        )
        assertTrue(
            "FORMA should appear as a target for explicit plain-text sharing.",
            plainTextTargets.any {
                it.activityInfo.packageName == context.packageName &&
                    it.activityInfo.name == MainActivity::class.java.name
            }
        )

        val pdfShareIntent = Intent(Intent.ACTION_SEND).setType("application/pdf")
        val pdfShareTargets = packageManager.queryIntentActivities(
            pdfShareIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        )
        assertFalse(
            "FORMA's research share receiver must not accept arbitrary document attachments.",
            pdfShareTargets.any {
                it.activityInfo.packageName == context.packageName &&
                    it.activityInfo.name == MainActivity::class.java.name
            }
        )
    }
}
