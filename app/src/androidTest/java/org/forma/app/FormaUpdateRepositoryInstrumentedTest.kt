package org.forma.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class FormaUpdateRepositoryInstrumentedTest {
    @Test
    fun parsesPublishedStableReleaseAndBoundedApkMetadata() {
        val digest = "a".repeat(64)
        val release = FormaUpdateRepository.parseLatestRelease(
            releaseJson(digest = "sha256:$digest")
        )

        assertEquals("v1.0.0", release.tagName)
        assertEquals("1.0.0", release.versionName)
        assertEquals("FORMA 1.0.0", release.releaseTitle)
        assertEquals(4096L, release.apkSizeBytes)
        assertEquals(digest, release.apkSha256)
        assertTrue(release.apkUrl.endsWith("/v1.0.0/FORMA.apk"))
    }

    @Test
    fun rejectsDraftAndPrereleaseReleases() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaUpdateRepository.parseLatestRelease(releaseJson(draft = true))
        }
        assertThrows(IllegalArgumentException::class.java) {
            FormaUpdateRepository.parseLatestRelease(releaseJson(prerelease = true))
        }
    }

    @Test
    fun rejectsInvalidVersionTagsAndReleaseAssetUrls() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaUpdateRepository.parseLatestRelease(releaseJson(tag = "v1.0.0-rc.1"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            FormaUpdateRepository.parseLatestRelease(
                releaseJson(url = "https://github.com/sudo-love-me/FORMA/releases/download/v0.9.0/FORMA.apk")
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            FormaUpdateRepository.parseLatestRelease(
                releaseJson(url = "https://example.invalid/sudo-love-me/FORMA/releases/download/v1.0.0/FORMA.apk")
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            FormaUpdateRepository.parseLatestRelease(
                releaseJson(url = "https://github.com/sudo-love-me/FORMA/releases/download/v1.0.0/other.apk")
            )
        }
    }

    @Test
    fun rejectsAmbiguousApkAssetsAndOutOfBoundsSizes() {
        assertThrows(IOException::class.java) {
            FormaUpdateRepository.parseLatestRelease(releaseJson(assetCount = 2))
        }
        assertThrows(IllegalArgumentException::class.java) {
            FormaUpdateRepository.parseLatestRelease(releaseJson(size = 0L))
        }
        assertThrows(IllegalArgumentException::class.java) {
            FormaUpdateRepository.parseLatestRelease(releaseJson(size = 200L * 1024L * 1024L + 1L))
        }
    }

    @Test
    fun missingIntegrityDigestRemainsUntrusted() {
        val release = FormaUpdateRepository.parseLatestRelease(releaseJson(digest = null))
        assertNull(release.apkSha256)
    }

    @Test
    fun rejectsOversizedReleaseMetadataBeforeParsing() {
        assertThrows(IllegalArgumentException::class.java) {
            FormaUpdateRepository.parseLatestRelease(" ".repeat(1024 * 1024 + 1))
        }
    }

    private fun releaseJson(
        draft: Boolean = false,
        prerelease: Boolean = false,
        tag: String = "v1.0.0",
        url: String = "https://github.com/sudo-love-me/FORMA/releases/download/v1.0.0/FORMA.apk",
        size: Long = 4096L,
        digest: String? = "sha256:" + "a".repeat(64),
        assetCount: Int = 1
    ): String {
        val assets = JSONArray()
        repeat(assetCount) {
            val asset = JSONObject()
                .put("name", "FORMA.apk")
                .put("browser_download_url", url)
                .put("size", size)
            if (digest != null) asset.put("digest", digest)
            assets.put(asset)
        }
        return JSONObject()
            .put("draft", draft)
            .put("prerelease", prerelease)
            .put("tag_name", tag)
            .put("name", "FORMA 1.0.0")
            .put("body", "What's New\nStable updater improvements.")
            .put("assets", assets)
            .toString()
    }
}
