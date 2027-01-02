package org.forma.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResearchShareIntentResolutionTest {
    @Test
    fun mainActivityAcceptsPlainTextSharesOnlyWithUpdaterNetworkPermission() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val packageManager = context.packageManager

        val packageInfo = packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        assertTrue(
            "The in-app GitHub updater requires the INTERNET permission.",
            packageInfo.requestedPermissions?.contains(Manifest.permission.INTERNET) == true
        )

        val plainTextIntent = Intent(Intent.ACTION_SEND).setType("text/plain")
        val plainTextTargets = packageManager.queryIntentActivities(
            plainTextIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        )
        val formaPlainTextTargets = plainTextTargets.filter {
            it.activityInfo.packageName == context.packageName
        }
        assertEquals(
            "FORMA must expose exactly one plain-text Sharesheet target.",
            1,
            formaPlainTextTargets.size
        )
        assertEquals(
            "MainActivity must be the canonical research Sharesheet target.",
            MainActivity::class.java.name,
            formaPlainTextTargets.single().activityInfo.name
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
