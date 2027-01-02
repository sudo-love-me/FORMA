package org.forma.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

internal data class FormaReleaseNoteSection(val title: String, val body: String)

internal fun parseFormaReleaseNotes(markdown: String): List<FormaReleaseNoteSection> {
    val heading = Regex(
        "^\\s{0,3}(?:#{1,3}\\s*)?(?:\\*\\*)?(What's New|What's Current|What's Fixed)(?:\\*\\*)?\\s*:?[ \\t]*$",
        RegexOption.IGNORE_CASE
    )
    val sections = mutableListOf<FormaReleaseNoteSection>()
    var currentTitle: String? = null
    val currentBody = StringBuilder()
    fun flush() {
        val title = currentTitle ?: return
        val body = currentBody.toString().trim()
        if (body.isNotEmpty()) sections += FormaReleaseNoteSection(title, body)
        currentBody.clear()
    }
    markdown.lineSequence().forEach { line ->
        val match = heading.matchEntire(line)
        if (match != null) {
            flush()
            currentTitle = when (match.groupValues[1].lowercase(Locale.ROOT)) {
                "what's new" -> "What's New"
                "what's current" -> "What's Current"
                else -> "What's Fixed"
            }
        } else if (currentTitle != null) {
            currentBody.append(line).append('\n')
        }
    }
    flush()
    return sections
}

internal data class FormaInstalledVersion(val versionName: String, val versionCode: Long)

internal data class FormaUpdateRelease(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val apkUrl: String,
    val apkSizeBytes: Long,
    val apkSha256: String?
)

internal object FormaUpdateRepository {
    private const val PACKAGE_NAME = "org.forma.app"
    private const val RELEASE_API_URL = "https://api.github.com/repos/sudo-love-me/FORMA/releases/latest"
    private const val MAX_METADATA_BYTES = 1024L * 1024L
    private const val MAX_APK_BYTES = 200L * 1024L * 1024L
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val BUFFER_SIZE = 32 * 1024
    private val allowedDownloadHosts = setOf(
        "github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com"
    )

    fun installedVersion(context: Context): FormaInstalledVersion {
        val info = packageInfo(context.packageManager, context.packageName, includeSigners = false)
        return FormaInstalledVersion(info.versionName ?: "Unknown", PackageInfoCompat.getLongVersionCode(info))
    }

    suspend fun fetchLatestStableRelease(context: Context): FormaUpdateRelease? =
        withContext(Dispatchers.IO) {
            val connection = (URL(RELEASE_API_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                instanceFollowRedirects = false
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "FORMA-Android-Updater")
            }
            try {
                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) return@withContext null
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("GitHub release check failed (HTTP $responseCode).")
                }
                val output = java.io.ByteArrayOutputStream()
                connection.inputStream.use { input ->
                    val buffer = ByteArray(8 * 1024)
                    var total = 0L
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        if (count == 0) continue
                        total += count
                        if (total > MAX_METADATA_BYTES) {
                            throw IOException("Release metadata exceeded the allowed size.")
                        }
                        output.write(buffer, 0, count)
                    }
                }
                parseLatestRelease(output.toString(Charsets.UTF_8.name()))
            } finally {
                connection.disconnect()
            }
        }

    internal fun parseLatestRelease(jsonText: String): FormaUpdateRelease {
        require(jsonText.length <= MAX_METADATA_BYTES) { "Release metadata is too large." }
        val root = JSONObject(jsonText)
        require(!root.optBoolean("draft", true)) { "Draft releases are not eligible." }
        require(!root.optBoolean("prerelease", true)) { "Prereleases are not eligible." }
        val tag = root.optString("tag_name").trim()
        val version = tag.removePrefix("v")
        require(isValidStableVersion(version)) { "Release tag is not a valid stable version." }
        val assets = root.optJSONArray("assets")
            ?: throw IOException("Release does not contain an APK asset.")
        var selected: JSONObject? = null
        for (index in 0 until assets.length()) {
            val asset = assets.optJSONObject(index) ?: continue
            val name = asset.optString("name")
            if (name.equals("FORMA.apk", true) || name.equals("forma-$version.apk", true)) {
                if (selected != null) throw IOException("Release contains ambiguous APK assets.")
                selected = asset
            }
        }
        val apk = selected ?: throw IOException("Stable release does not contain a supported APK asset.")
        val apkUrl = apk.optString("browser_download_url").trim()
        val assetName = apk.optString("name").trim()
        val expectedAssetPath = "/sudo-love-me/FORMA/releases/download/$tag/$assetName"
        val uri = runCatching { Uri.parse(apkUrl) }.getOrNull()
        require(uri?.scheme == "https" && uri.host == "github.com" && uri.userInfo == null &&
            uri.query == null && uri.fragment == null && (uri.port == -1 || uri.port == 443) &&
            uri.path == expectedAssetPath
        ) { "APK URL does not match the approved repository, release tag and asset." }
        val size = apk.optLong("size", -1L)
        require(size in 1L..MAX_APK_BYTES) { "APK size is missing or outside the supported limit." }
        val digestField = apk.optString("digest").trim()
        val digest = digestField.takeIf { it.startsWith("sha256:", true) }
            ?.substringAfter(':')?.lowercase(Locale.ROOT)
            ?.takeIf { it.matches(Regex("[a-f0-9]{64}")) }
        return FormaUpdateRelease(
            tagName = tag,
            versionName = version,
            releaseTitle = root.optString("name").ifBlank { "FORMA $version" }.take(160),
            releaseNotes = root.optString("body").take(20_000),
            apkUrl = apkUrl,
            apkSizeBytes = size,
            apkSha256 = digest
        )
    }

    suspend fun downloadAndVerify(
        context: Context,
        release: FormaUpdateRelease,
        onProgress: (Long, Long) -> Unit,
        onVerifying: () -> Unit = {}
    ): File = withContext(Dispatchers.IO) {
        val expectedDigest = release.apkSha256
            ?: throw IOException("Release does not publish a SHA-256 APK digest.")
        val current = installedVersion(context)
        require(compareStableVersions(release.versionName, current.versionName) > 0) {
            "Available release is not newer than installed version."
        }
        val directory = File(context.cacheDir, "updates")
        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("Could not prepare private update storage.")
        }
        if (!directory.isDirectory) throw IOException("Private update storage is unavailable.")
        cleanupStaleUpdateArtifacts(directory)

        val temporary = File.createTempFile("forma-update-", ".part", directory)
        var currentUrl = URL(release.apkUrl)
        var connection: HttpURLConnection? = null
        var redirectCount = 0
        try {
            while (true) {
                val host = currentUrl.host.lowercase(Locale.ROOT)
                if (currentUrl.protocol != "https" || host !in allowedDownloadHosts ||
                    Uri.parse(currentUrl.toString()).userInfo != null
                ) {
                    throw IOException("APK URL or redirect host is not approved.")
                }
                val candidate = (currentUrl.openConnection() as HttpURLConnection).apply {
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    setRequestProperty("Accept", "application/vnd.android.package-archive")
                    setRequestProperty("User-Agent", "FORMA-Android-Updater")
                }
                connection = candidate
                val responseCode = candidate.responseCode
                if (responseCode in 300..399) {
                    val location = candidate.getHeaderField("Location")
                    candidate.disconnect()
                    if (redirectCount >= 5 || location.isNullOrBlank()) {
                        throw IOException("APK download exceeded the allowed redirect policy.")
                    }
                    currentUrl = URL(currentUrl, location)
                    redirectCount++
                    continue
                }
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("APK download failed (HTTP $responseCode).")
                }
                break
            }
            val activeConnection = connection ?: throw IOException("APK download connection was unavailable.")
            val responseLength = activeConnection.contentLengthLong
            if (responseLength !in 1L..MAX_APK_BYTES || responseLength != release.apkSizeBytes) {
                throw IOException("APK size does not match release metadata.")
            }
            val digest = MessageDigest.getInstance("SHA-256")
            var downloaded = 0L
            var lastReportedBytes = 0L
            activeConnection.inputStream.use { input ->
                temporary.outputStream().buffered().use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        if (count == 0) continue
                        downloaded += count
                        if (downloaded > MAX_APK_BYTES || downloaded > release.apkSizeBytes) {
                            throw IOException("APK download exceeded declared size.")
                        }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                        if (downloaded - lastReportedBytes >= 1024L * 1024L || downloaded == release.apkSizeBytes) {
                            lastReportedBytes = downloaded
                            onProgress(downloaded, release.apkSizeBytes)
                        }
                    }
                }
            }
            if (downloaded != release.apkSizeBytes) throw IOException("APK download was incomplete.")
            onVerifying()
            currentCoroutineContext().ensureActive()
            val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
            if (!sha256Matches(expectedDigest, actual)) throw IOException("APK SHA-256 verification failed.")
            verifyApkIdentity(context, temporary)
            val destination = File(directory, "forma-update-${release.versionName}.apk")
            if (destination.exists() && !destination.delete()) {
                throw IOException("Could not replace an older cached update.")
            }
            if (!temporary.renameTo(destination)) throw IOException("Could not finalize the verified APK.")
            destination
        } catch (failure: Throwable) {
            if (temporary.exists() && !temporary.delete()) {
                android.util.Log.w("FormaUpdater", "Unable to remove incomplete update file.")
            }
            throw failure
        } finally {
            connection?.disconnect()
        }
    }

    internal fun cleanupStaleUpdateArtifacts(directory: File) {
        if (!directory.exists()) return
        if (!directory.isDirectory) throw IOException("Private update storage is unavailable.")
        val entries = directory.listFiles()
            ?: throw IOException("Could not inspect private update storage.")
        entries.filter { entry ->
            entry.isFile && entry.name.startsWith("forma-update-") &&
                (entry.name.endsWith(".part") || entry.name.endsWith(".apk"))
        }.forEach { staleArtifact ->
            if (!staleArtifact.delete()) {
                throw IOException("Could not remove a stale updater artifact.")
            }
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    fun requestInstallPermissionIntent(context: Context): Intent =
        Intent(
            android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:" + context.packageName)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun installerIntent(context: Context, apk: File): Intent {
        require(apk.isFile && apk.parentFile?.canonicalFile ==
            File(context.cacheDir, "updates").canonicalFile
        ) { "APK is not in FORMA's private update directory." }
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", apk)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    internal fun isValidStableVersion(version: String): Boolean =
        Regex("^(0|[1-9][0-9]{0,8})\\.(0|[1-9][0-9]{0,8})\\.(0|[1-9][0-9]{0,8})$").matches(version)

    internal fun compareStableVersions(first: String, second: String): Int {
        require(isValidStableVersion(first)) { "Invalid first stable version." }
        val secondStable = second.substringBefore('-')
        require(isValidStableVersion(secondStable)) { "Invalid installed version." }
        val left = first.split('.').map(String::toLong)
        val right = secondStable.split('.').map(String::toLong)
        for (index in 0..2) {
            val comparison = left[index].compareTo(right[index])
            if (comparison != 0) return comparison
        }
        return if (second.contains('-')) 1 else 0
    }

    internal fun sha256Matches(expected: String, actual: String): Boolean =
        expected.matches(Regex("[a-fA-F0-9]{64}")) &&
            actual.matches(Regex("[a-fA-F0-9]{64}")) &&
            MessageDigest.isEqual(
                expected.lowercase(Locale.ROOT).toByteArray(Charsets.US_ASCII),
                actual.lowercase(Locale.ROOT).toByteArray(Charsets.US_ASCII)
            )

    private fun verifyApkIdentity(context: Context, apk: File) {
        val archive = context.packageManager.getPackageArchiveInfo(
            apk.absolutePath, signingInfoFlag()
        ) ?: throw IOException("Android could not inspect the downloaded APK.")
        if (archive.packageName != PACKAGE_NAME || archive.packageName != context.packageName) {
            throw IOException("Downloaded APK belongs to a different application.")
        }
        val installed = packageInfo(context.packageManager, context.packageName, includeSigners = true)
        if (PackageInfoCompat.getLongVersionCode(archive) <= PackageInfoCompat.getLongVersionCode(installed)) {
            throw IOException("Downloaded APK version code is not newer than installed version.")
        }
        val installedSigners = signerDigests(installed)
        val downloadedSigners = signerDigests(archive)
        if (installedSigners.isEmpty() || installedSigners != downloadedSigners) {
            throw IOException("Downloaded APK signing certificate does not match this installation.")
        }
    }

    @Suppress("DEPRECATION")
    private fun signingInfoFlag(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }

    @Suppress("DEPRECATION")
    private fun packageInfo(manager: PackageManager, packageName: String, includeSigners: Boolean): PackageInfo {
        val flags = if (includeSigners) signingInfoFlag() else 0
        return manager.getPackageInfo(packageName, flags)
    }

    @Suppress("DEPRECATION")
    private fun signerDigests(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners?.toList().orEmpty()
        } else {
            info.signatures?.toList().orEmpty()
        }
        return signatures.map { signature ->
            MessageDigest.getInstance("SHA-256").digest(signature.toByteArray())
                .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        }.toSet()
    }
}
