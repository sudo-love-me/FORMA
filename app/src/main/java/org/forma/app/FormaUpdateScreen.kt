package org.forma.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import java.util.Date

@Composable
internal fun FormaUpdateScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("forma_preferences", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val animationsEnabled = rememberFormaMotionEnabled()
    val installed = remember { FormaUpdateRepository.installedVersion(context) }
    var automaticChecks by remember { mutableStateOf(preferences.getBoolean(KEY_AUTO_CHECK, true)) }
    var latestRelease by remember { mutableStateOf<FormaUpdateRelease?>(null) }
    var checkedAt by remember { mutableStateOf(preferences.getLong(KEY_LAST_CHECKED, 0L)) }
    var isChecking by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var isVerifying by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    val animatedDownloadProgress by animateFloatAsState(
        targetValue = downloadProgress,
        animationSpec = tween(durationMillis = if (animationsEnabled) 180 else 0),
        label = "forma-update-download-progress"
    )
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    val hasVerifiedDownload = downloadedApk?.isFile == true
    var status by rememberSaveable { mutableStateOf("Check GitHub for the latest stable FORMA release.") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    suspend fun checkForUpdates() {
        if (isChecking || isDownloading) return
        isChecking = true
        latestRelease = null
        errorMessage = null
        status = "Checking for the latest version…"
        try {
            val release = FormaUpdateRepository.fetchLatestStableRelease(context)
            latestRelease = release
            checkedAt = System.currentTimeMillis()
            preferences.edit().putLong(KEY_LAST_CHECKED, checkedAt).apply()
            status = when {
                release == null -> "No stable release has been published yet."
                FormaUpdateRepository.compareStableVersions(release.versionName, installed.versionName) > 0 ->
                    "A new stable version is available."
                else -> "You're up to date."
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            errorMessage = "FORMA couldn't check for updates. Check your connection and try again."
            status = errorMessage ?: "Update check failed."
            android.util.Log.w("FormaUpdater", "Release check failed: " + failure.javaClass.simpleName)
        } finally {
            isChecking = false
        }
    }

    LaunchedEffect(automaticChecks) {
        if (!automaticChecks) return@LaunchedEffect
        val elapsed = System.currentTimeMillis() - checkedAt
        if (checkedAt == 0L || elapsed >= CHECK_INTERVAL_MS || elapsed < 0L) checkForUpdates()
    }

    val release = latestRelease
    val updateAvailable = release != null && runCatching {
        FormaUpdateRepository.compareStableVersions(release.versionName, installed.versionName) > 0
    }.getOrDefault(false)
    val digestAvailable = release?.apkSha256 != null

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        UpdateInfoCard(title = "FORMA Version") {
            Text(installed.versionName, style = MaterialTheme.typography.headlineSmall)
            Text("Version code ${installed.versionCode}", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (release != null) {
                Spacer(Modifier.height(6.dp))
                Text("Latest stable version", style = MaterialTheme.typography.labelMedium)
                Text(release.versionName, style = MaterialTheme.typography.titleLarge)
            }
        }
        UpdateInfoCard(title = "Update status") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if ((isChecking || isDownloading) && animationsEnabled) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else if (!isChecking && !isDownloading) {
                    Text(if (updateAvailable) "↑" else if (errorMessage == null && release != null) "✓" else "•",
                        style = MaterialTheme.typography.titleLarge)
                }
                Text(status, style = MaterialTheme.typography.bodyMedium)
            }
            if (checkedAt > 0L) {
                Text("Last checked: " + DateFormat.getMediumDateFormat(context).format(Date(checkedAt)) +
                    " " + DateFormat.getTimeFormat(context).format(Date(checkedAt)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        Button(onClick = { scope.launch { checkForUpdates() } },
            enabled = !isChecking && !isDownloading, modifier = Modifier.fillMaxWidth()) {
            if (isChecking && animationsEnabled) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.size(10.dp))
            }
            Text("Check for Updates")
        }
        AnimatedVisibility(visible = updateAvailable && release != null) {
            UpdateInfoCard(title = "Update available") {
                Text("FORMA ${release?.versionName ?: ""} is ready to download.",
                    style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                if (!digestAvailable) {
                    Text("This release has no verifiable APK SHA-256 digest. Installation is disabled.",
                        color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        val selectedRelease = release ?: return@Button
                        downloadJob = scope.launch {
                            isDownloading = true
                            downloadProgress = 0f
                            isVerifying = false
                            downloadedApk = null
                            errorMessage = null
                            status = "Downloading and verifying the APK…"
                            try {
                                val apk = FormaUpdateRepository.downloadAndVerify(
                                    context = context,
                                    release = selectedRelease,
                                    onProgress = { downloaded, total ->
                                        scope.launch {
                                            if (downloadJob?.isActive == true) {
                                                downloadProgress = if (total > 0L)
                                                    (downloaded.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
                                                else 0f
                                            }
                                        }
                                    },
                                    onVerifying = {
                                        scope.launch {
                                            if (downloadJob?.isActive == true) {
                                                isVerifying = true
                                                status = "Verifying APK integrity and signing identity…"
                                            }
                                        }
                                    }
                                )
                                downloadedApk = apk
                                status = "APK verified. Android installation confirmation is next."
                            } catch (cancelled: CancellationException) {
                                errorMessage = null
                                status = "Download cancelled. No update was installed; your existing app and files are unchanged."
                                throw cancelled
                            } catch (failure: Exception) {
                                errorMessage = "The update could not be verified or downloaded. No installation was started."
                                status = errorMessage ?: "Update download failed."
                                android.util.Log.w("FormaUpdater", "APK update failed: " + failure.javaClass.simpleName)
                            } finally {
                                isDownloading = false
                                isVerifying = false
                                downloadJob = null
                            }
                        }
                    },
                    enabled = digestAvailable && !isDownloading && !hasVerifiedDownload,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isDownloading && animationsEnabled) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.size(10.dp))
                    }
                    Text(if (isDownloading) "Downloading…" else if (hasVerifiedDownload) "Downloaded" else "Update Now")
                }
                if (isDownloading || hasVerifiedDownload) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Download",
                                color = if (!isVerifying && !hasVerifiedDownload) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (!isVerifying && !hasVerifiedDownload) FontWeight.SemiBold else FontWeight.Normal)
                            Text("Verify",
                                color = if (isVerifying || hasVerifiedDownload) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isVerifying || hasVerifiedDownload) FontWeight.SemiBold else FontWeight.Normal)
                            Text("Ready",
                                color = if (hasVerifiedDownload) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (hasVerifiedDownload) FontWeight.SemiBold else FontWeight.Normal)
                        }
                        when {
                            isVerifying -> {
                                if (animationsEnabled) {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                } else {
                                    Text("Verifying integrity and signing identity…",
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            hasVerifiedDownload -> {
                                LinearProgressIndicator(
                                    progress = { 1f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("Verified APK ready to install",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            else -> {
                                LinearProgressIndicator(
                                    progress = { animatedDownloadProgress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("${(downloadProgress * 100f).toInt()}% downloaded",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (isDownloading) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = { downloadJob?.cancel() },
                                enabled = downloadJob?.isActive == true,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isVerifying) "Cancel verification" else "Cancel download")
                            }
                        }
                    }
                }
            }
        }
        downloadedApk?.takeIf { it.isFile }?.let { apk ->
            UpdateInfoCard(title = "Verified update ready") {
                Text("The APK passed integrity, package, version and signing-certificate checks.")
                Button(onClick = {
                    try {
                        if (!FormaUpdateRepository.canRequestPackageInstalls(context)) {
                            context.startActivity(FormaUpdateRepository.requestInstallPermissionIntent(context))
                            status = "Allow FORMA to install updates, return here, then tap Install update."
                        } else {
                            context.startActivity(FormaUpdateRepository.installerIntent(context, apk))
                            status = "Android's installer was opened. Confirm the update there."
                        }
                    } catch (failure: ActivityNotFoundException) {
                        errorMessage = "Android's package installer is not available on this device."
                        status = errorMessage ?: "Installer unavailable."
                    } catch (failure: Exception) {
                        errorMessage = "FORMA couldn't open Android's installer. The verified APK remains available to retry."
                        status = errorMessage ?: "Installer could not be opened."
                        android.util.Log.w("FormaUpdater", "Installer handoff failed: " + failure.javaClass.simpleName)
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Install update") }
                Text("Android will ask you to confirm installation. FORMA cannot install an APK silently.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        val releaseNotes = release?.releaseNotes?.trim().orEmpty()
        val noteSections = remember(releaseNotes) { parseFormaReleaseNotes(releaseNotes) }
        if (noteSections.isNotEmpty()) {
            noteSections.forEach { section ->
                UpdateInfoCard(title = section.title) {
                    Text(section.body, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            UpdateInfoCard(title = "Release Notes") {
                Text(
                    when {
                        release == null -> "Release notes will appear here when a stable GitHub release is available."
                        releaseNotes.isBlank() -> "The publisher has not supplied release notes for this version."
                        else -> releaseNotes
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        UpdateInfoCard(title = "Update Settings") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Automatic update checks", style = MaterialTheme.typography.titleSmall)
                    Text("When you open this screen, check if the last check was more than 24 hours ago. Manual checks remain available when this is off.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = automaticChecks, onCheckedChange = { enabled ->
                    automaticChecks = enabled
                    preferences.edit().putBoolean(KEY_AUTO_CHECK, enabled).apply()
                })
            }
        }
    }
}

@Composable
private fun UpdateInfoCard(title: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

private const val KEY_AUTO_CHECK = "automatic_update_checks"
private const val KEY_LAST_CHECKED = "last_update_check_millis"
private const val CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L
