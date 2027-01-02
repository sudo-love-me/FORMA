package org.forma.app

import org.forma.app.sheets.FormaSheetsScreen
import org.forma.app.sheets.Workbook
import org.forma.app.sheets.XlsxCodec
import org.forma.app.sheets.XlsxExportVerifier

import android.content.ActivityNotFoundException
import android.content.Context
import android.view.ViewTreeObserver
import android.content.Intent
import android.content.ClipData
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.provider.Settings as AndroidSettings
import java.io.ByteArrayOutputStream
import android.widget.Toast
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.LocalIndication
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

class MainActivity : ComponentActivity() {
    private val externalOpenUri = mutableStateOf<Uri?>(null)
    private val externalResearchShare = mutableStateOf<ResearchShareDraft?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        externalOpenUri.value = intent?.takeIf { it.action == Intent.ACTION_VIEW }?.data
        externalResearchShare.value = readResearchShare(intent)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContent {
            val preferences = getSharedPreferences("forma_preferences", Context.MODE_PRIVATE)
            var themeMode by remember {
                mutableStateOf(preferences.getString("theme_mode", "dark") ?: "dark")
            }
            var fontScale by remember {
                mutableStateOf(preferences.getFloat("font_scale", 1f))
            }
            val darkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            FormaTheme(darkTheme = darkTheme, fontScale = fontScale) {
                SideEffect {
                    val systemBarColor = if (darkTheme) {
                        android.graphics.Color.rgb(23, 17, 15)
                    } else {
                        android.graphics.Color.rgb(250, 248, 246)
                    }
                    window.statusBarColor = systemBarColor
                    window.navigationBarColor = systemBarColor
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                        window.isStatusBarContrastEnforced = true
                        window.isNavigationBarContrastEnforced = true
                    }
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !darkTheme
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                }
                val isFirstLaunch = remember {
                    !preferences.getBoolean("has_seen_launch_experience", false)
                }
                var showLaunchExperience by rememberSaveable { mutableStateOf(true) }
                Surface(
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (showLaunchExperience) {
                        FormaLaunchExperience(
                            isFirstLaunch = isFirstLaunch,
                            onFinished = {
                                if (isFirstLaunch) {
                                    preferences.edit()
                                        .putBoolean("has_seen_launch_experience", true)
                                        .apply()
                                }
                                showLaunchExperience = false
                            }
                        )
                    } else {
                        FormaWorkspace(
                            themeMode = themeMode,
                            fontScale = fontScale,
                            onFontScaleChange = { selected ->
                                fontScale = selected
                                preferences.edit().putFloat("font_scale", selected).apply()
                            },
                            onThemeModeChange = { selected ->
                                themeMode = selected
                                preferences.edit().putString("theme_mode", selected).apply()
                            },
                            externalOpenUri = externalOpenUri.value,
                            onExternalOpenHandled = { externalOpenUri.value = null },
                            externalResearchShare = externalResearchShare.value,
                            onExternalResearchShareHandled = { externalResearchShare.value = null }
                        )
                    }
                }
            }
        }
    }

    private fun readResearchShare(incoming: Intent?): ResearchShareDraft? {
        if (incoming?.action != Intent.ACTION_SEND || incoming.type != "text/plain") return null
        return try {
            val clipData = incoming.clipData
            var clipDataHasUri = false
            var clipDataHasIntent = false
            var clipDataInvalid = false
            val clipDataText: List<CharSequence?>? = if (clipData == null) {
                null
            } else if (clipData.itemCount !in 1..ResearchShareDraft.MAX_CLIP_ITEMS) {
                clipDataInvalid = true
                emptyList()
            } else {
                buildList {
                    for (index in 0 until clipData.itemCount) {
                        val item = clipData.getItemAt(index)
                        if (item.uri != null) clipDataHasUri = true
                        if (item.intent != null) clipDataHasIntent = true
                        add(item.text)
                    }
                }
            }
            ResearchShareDraft.fromUntrustedPayload(
                text = incoming.getCharSequenceExtra(Intent.EXTRA_TEXT),
                title = incoming.getCharSequenceExtra(Intent.EXTRA_SUBJECT),
                hasStream = incoming.hasExtra(Intent.EXTRA_STREAM),
                hasDataUri = incoming.data != null,
                clipDataText = clipDataText,
                clipDataHasUri = clipDataHasUri,
                clipDataHasIntent = clipDataHasIntent,
                clipDataInvalid = clipDataInvalid
            )
        } catch (_: Exception) {
            // Cross-app Intent extras and ClipData are untrusted; fail closed without logging content.
            Toast.makeText(this, "The shared text is invalid or exceeds FORMA's research source limit.", Toast.LENGTH_LONG).show()
            null
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        externalOpenUri.value = intent.takeIf { it.action == Intent.ACTION_VIEW }?.data
        externalResearchShare.value = readResearchShare(intent)
    }
}


@Composable
private fun FormaSheetsHomeScreen(
    recentWorkbooks: List<RecentDocument>,
    recoverableDraftAvailable: Boolean,
    onRecoverDraft: () -> Unit,
    onDiscardRecovery: () -> Unit,
    onClose: () -> Unit,
    onCreateBlank: () -> Unit,
    onOpen: () -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onCreateTemplate: (String) -> Unit
) {
    val motionEnabled = rememberFormaMotionEnabled()
    val isWide = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showAllRecent by rememberSaveable { mutableStateOf(false) }
    var showDiscardRecoveryConfirmation by remember { mutableStateOf(false) }
    val filteredWorkbooks = recentWorkbooks.filter { it.displayName.contains(searchQuery, ignoreCase = true) }
    if (showDiscardRecoveryConfirmation) {
        AlertDialog(
            onDismissRequest = { showDiscardRecoveryConfirmation = false },
            title = { Text("Discard recovery copy?") },
            text = { Text("This permanently removes the encrypted unsaved workbook copy. Recover it or export it before discarding if you still need the changes.") },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardRecoveryConfirmation = false
                    onDiscardRecovery()
                }) { Text("Discard") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardRecoveryConfirmation = false }) { Text("Keep recovery") }
            }
        )
    }
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(horizontal = if (isWide) 28.dp else 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(42.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
                    Text("▦", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
                Text("FORMA Sheets", color = MaterialTheme.colorScheme.onSurface, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { searchExpanded = !searchExpanded; if (!searchExpanded) searchQuery = "" }) { Text("⌕", color = MaterialTheme.colorScheme.onSurface, fontSize = 23.sp) }
                TextButton(onClick = onClose) { Text("Close", color = MaterialTheme.colorScheme.primary) }
            }
        }
        if (searchExpanded) {
            OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it.take(120) }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Search workbooks") })
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Good morning", color = MaterialTheme.colorScheme.onSurface, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
            Text("What would you like to work on?", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        }
        if (isWide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SheetsHomeActionCard("▤", "Blank workbook", "Start from scratch", onCreateBlank, Modifier.weight(1f))
                SheetsHomeActionCard("▱", "Open workbook", "Browse device files", onOpen, Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SheetsHomeActionCard("▤", "Blank workbook", "Start from scratch", onCreateBlank, Modifier.fillMaxWidth())
                SheetsHomeActionCard("▱", "Open workbook", "Browse device files", onOpen, Modifier.fillMaxWidth())
            }
        }
        if (recoverableDraftAvailable) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SheetsHomeActionCard(
                    "↶",
                    "Recover unsaved workbook",
                    "Restore your last encrypted session",
                    onRecoverDraft,
                    Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = { showDiscardRecoveryConfirmation = true },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Discard recovery copy", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Recent workbooks", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = { showAllRecent = !showAllRecent }) {
                Text(if (showAllRecent) "Show less" else "See all", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
            }
        }
        if (filteredWorkbooks.isEmpty()) {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(if (searchQuery.isBlank()) "No recent workbooks" else "No matching workbooks", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                Text(if (searchQuery.isBlank()) "Create a workbook or open an existing .xlsx file to see it here." else "Try another workbook name.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        } else {
            filteredWorkbooks.take(if (showAllRecent) 12 else 4).forEach { document ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onOpenRecent(document) }
                        .background(MaterialTheme.colorScheme.surfaceContainer).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SheetsWorkbookPreview()
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(document.displayName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("XLSX · On this device", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                    Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 26.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Templates", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("3 templates", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
        }
        FormaFinite3DCarousel(
            items = listOf("Budget", "Invoice", "Schedule"),
            itemKey = { it },
            modifier = Modifier.fillMaxWidth().height(258.dp),
            motionEnabled = motionEnabled,
            onItemActivated = { template ->
                onCreateTemplate(if (template == "Budget") "Monthly Budget" else template)
            },
            content = { template, cardModifier, _, onClick ->
                SheetsTemplateCard(
                    name = template,
                    modifier = cardModifier.fillMaxSize(),
                    onClick = onClick
                )
            }
        )
        Spacer(Modifier.height(12.dp))
    }
}

internal object FormaMotion {
    const val MICRO_DURATION_MS = FormaMotionPolicy.MICRO_DURATION_MS
    const val SEARCH_TEXT_FADE_MS = 135
    const val SEARCH_CLEAR_DURATION_MS = 145
    const val SEARCH_RESET_DELAY_MS = 45
    const val PRESSED_SCALE = 0.975f
    const val PRESS_SPRING_DAMPING = 0.72f
    const val PRESS_SPRING_STIFFNESS = 700f
    const val DESTINATION_FADE_DURATION_MS = FormaMotionPolicy.SHORT_DURATION_MS
    const val DESTINATION_START_ALPHA = 0.88f
    const val DESTINATION_START_SCALE = 0.985f
    const val HOME_TAB_ENTER_MS = 160
    const val HOME_TAB_EXIT_MS = FormaMotionPolicy.MICRO_DURATION_MS
}

@Composable
private fun rememberFormaDestinationTransition(destinationKey: String): Modifier {
    val motionEnabled = rememberFormaMotionEnabled()
    val alpha = remember { Animatable(1f) }
    val scale = remember { Animatable(1f) }

    LaunchedEffect(destinationKey, motionEnabled) {
        if (!motionEnabled) {
            alpha.snapTo(1f)
            scale.snapTo(1f)
            return@LaunchedEffect
        }

        alpha.snapTo(FormaMotion.DESTINATION_START_ALPHA)
        scale.snapTo(FormaMotion.DESTINATION_START_SCALE)

        kotlinx.coroutines.coroutineScope {
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = FormaMotion.DESTINATION_FADE_DURATION_MS,
                        easing = FastOutSlowInEasing
                    )
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.9f,
                        stiffness = 600f
                    )
                )
            }
        }
    }

    return Modifier.graphicsLayer {
        this.alpha = alpha.value
        scaleX = scale.value
        scaleY = scale.value
    }
}

private data class FormaPressState(
    val interactionSource: MutableInteractionSource,
    val scale: Float
)

@Composable
private fun rememberFormaImeVisibility(): Boolean {
    val rootView = LocalView.current
    val imeVisibleState = remember(rootView) { mutableStateOf(false) }

    DisposableEffect(rootView) {
        if (rootView != null) {
            val listener = ViewTreeObserver.OnGlobalLayoutListener {
                val visible = ViewCompat.getRootWindowInsets(rootView)
                    ?.isVisible(WindowInsetsCompat.Type.ime()) == true
                if (imeVisibleState.value != visible) {
                    imeVisibleState.value = visible
                }
            }
            rootView.viewTreeObserver.addOnGlobalLayoutListener(listener)
            ViewCompat.requestApplyInsets(rootView)
            onDispose {
                if (rootView.viewTreeObserver.isAlive) {
                    rootView.viewTreeObserver.removeOnGlobalLayoutListener(listener)
                }
            }
        } else {
            onDispose {}
        }
    }

    return imeVisibleState.value
}

@Composable
private fun rememberFormaPressState(): FormaPressState {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val motionEnabled = rememberFormaMotionEnabled()
    val scale by animateFloatAsState(
        targetValue = if (motionEnabled && isPressed) FormaMotion.PRESSED_SCALE else 1f,
        animationSpec = if (motionEnabled) {
            spring(
                dampingRatio = FormaMotion.PRESS_SPRING_DAMPING,
                stiffness = FormaMotion.PRESS_SPRING_STIFFNESS
            )
        } else {
            tween(durationMillis = 0)
        },
        label = "forma-press-feedback"
    )
    return FormaPressState(interactionSource, scale)
}

@Composable
private fun SheetsHomeActionCard(
    symbol: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pressState = rememberFormaPressState()
    Row(
        modifier.clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .scale(pressState.scale)
            .clickable(
                interactionSource = pressState.interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(42.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Text(symbol, color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 25.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SheetsWorkbookPreview() {
    Column(
        Modifier.size(width = 54.dp, height = 42.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFF263A30)).padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        repeat(3) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { index ->
                    Box(Modifier.weight(1f).fillMaxSize().background(if (index == 0) Color(0xFF65B987) else Color(0xFF52665A)))
                }
            }
        }
    }
}

@Composable
private fun SheetsTemplateCard(name: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val pressState = rememberFormaPressState()
    Column(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .scale(pressState.scale)
            .clickable(
                interactionSource = pressState.interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        SheetsWorkbookPreview()
        Text(name, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
private fun FormaTheme(darkTheme: Boolean, fontScale: Float = 1f, content: @Composable () -> Unit) {
    val lightColors = lightColorScheme(
        primary = Color(0xFFB5380C),
        onPrimary = Color.White,
        secondary = Color(0xFF80513D),
        background = Color(0xFFFAF8F6),
        surface = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFF1E9E4),
        primaryContainer = Color(0xFFF8E3D8),
        onPrimaryContainer = Color(0xFF4C1A08)
    )
    val darkColors = darkColorScheme(
        primary = Color(0xFFFFB59A),
        onPrimary = Color(0xFF5C1B00),
        secondary = Color(0xFFE5B9A7),
        background = Color(0xFF17110F),
        surface = Color(0xFF211815),
        surfaceContainer = Color(0xFF30221D),
        primaryContainer = Color(0xFF72331C),
        onPrimaryContainer = Color(0xFFFFDBCC)
    )
    val density = androidx.compose.ui.platform.LocalDensity.current
    FormaMotionProvider {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(density.density, density.fontScale * fontScale)
        ) {
            MaterialTheme(
                colorScheme = if (darkTheme) darkColors else lightColors,
                content = content
            )
        }
    }
}

@Composable
private fun FormaSearchPlaceholder(
    text: String,
    animate: Boolean
) {
    val motionEnabled = rememberFormaMotionEnabled()
    if (!animate || !motionEnabled) {
        Text(
            text,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "search-placeholder-shimmer")
    val shimmerOffset by transition.animateFloat(
        initialValue = -260f,
        targetValue = 420f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "search-placeholder-shimmer-offset"
    )
    val baseColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    val highlightColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseColor, baseColor, highlightColor, baseColor),
        start = Offset(shimmerOffset, 0f),
        end = Offset(shimmerOffset + 120f, 0f)
    )
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge.copy(brush = shimmerBrush)
    )
}

private enum class WorkspaceTab(val label: String, val iconAsset: String) {
    HOME("Home", "home"),
    FILES("Files", "folder_open"),
    SCAN("Scan", "document_scanner"),
    CREATE("Discover", "explore"),
    SETTINGS("Settings", "settings")
}

private suspend fun loadImagePreview(context: Context, uri: Uri): Bitmap = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        ?: throw java.io.FileNotFoundException("FORMA could not find this image.")
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        throw IllegalArgumentException("This image format could not be decoded.")
    }
    val maxDimension = 2048
    var sampleSize = 1
    while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        ?: throw java.io.FileNotFoundException("FORMA could not read this image.")
}

@Composable
private fun ImageViewerScreen(uri: Uri, modifier: Modifier = Modifier, onClose: () -> Unit, onReselect: () -> Unit) {
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()
    var bitmap by remember(uri) { mutableStateOf<Bitmap?>(null) }
    var error by remember(uri) { mutableStateOf<String?>(null) }
    var loading by remember(uri) { mutableStateOf(true) }
    var canReselect by remember(uri) { mutableStateOf(false) }

    LaunchedEffect(uri) {
        loading = true
        error = null
        canReselect = false
        try {
            bitmap = loadImagePreview(context, uri)
        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
            error = safeFormaFileError(failure, "FORMA could not display this image.")
            canReselect = isRecoverableDocumentAccessFailure(failure)
        } finally {
            loading = false
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onClose) { Text("Close image") }
        when {
            loading -> Text("Loading image…")
            error != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(error!!)
                if (canReselect) Button(onClick = onReselect) { Text("Choose this file again") }
            }
            bitmap != null -> androidx.compose.animation.AnimatedVisibility(
                visible = !loading && error == null,
                enter = if (motionEnabled) {
                    fadeIn(animationSpec = tween(FormaMotionPolicy.SHORT_DURATION_MS)) +
                        scaleIn(
                            initialScale = 0.985f,
                            animationSpec = tween(FormaMotionPolicy.SHORT_DURATION_MS)
                        )
                } else {
                    androidx.compose.animation.EnterTransition.None
                },
                exit = if (motionEnabled) {
                    fadeOut(animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS))
                } else {
                    androidx.compose.animation.ExitTransition.None
                },
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Image preview",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

private data class PdfPageResult(
    val bitmap: Bitmap,
    val pageCount: Int
)

private fun queryPdfSize(context: Context, uri: Uri): Long? {
    return context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.SIZE),
        null,
        null,
        null
    )?.use { cursor ->
        val sizeColumn = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (!cursor.moveToFirst() || sizeColumn < 0 || cursor.isNull(sizeColumn)) {
            null
        } else {
            cursor.getLong(sizeColumn).takeIf { it > 0L }
        }
    }
}

private suspend fun renderPdfPage(
    context: Context,
    uri: Uri,
    pageIndex: Int
): PdfPageResult {
    var bitmapPendingOwnership: Bitmap? = null
    return try {
        val result = withContext(Dispatchers.IO) {
            val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
                ?: throw java.io.FileNotFoundException("FORMA could not find this PDF.")
            descriptor.use { fileDescriptor ->
                val descriptorSize = fileDescriptor.statSize.takeIf { it > 0L }
                val providerSize = queryPdfSize(context, uri)
                val verifiedSize = listOfNotNull(descriptorSize, providerSize).maxOrNull()
                validatePdfInputSize(verifiedSize)

                PdfRenderer(fileDescriptor).use { renderer ->
                    validatePdfPageCount(renderer.pageCount)
                    if (pageIndex !in 0 until renderer.pageCount) {
                        throw IndexOutOfBoundsException("That PDF page does not exist.")
                    }
                    renderer.openPage(pageIndex).use { page ->
                        val renderSize = calculatePdfRenderSize(page.width, page.height)
                        val bitmap = Bitmap.createBitmap(
                            renderSize.width,
                            renderSize.height,
                            Bitmap.Config.ARGB_8888
                        )
                        bitmapPendingOwnership = bitmap
                        try {
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            PdfPageResult(bitmap, renderer.pageCount)
                        } catch (failure: Throwable) {
                            bitmap.recycle()
                            bitmapPendingOwnership = null
                            throw failure
                        }
                    }
                }
            }
        }
        // Ownership transfers to PdfReaderScreen, which recycles the bitmap on disposal.
        bitmapPendingOwnership = null
        result
    } catch (failure: Throwable) {
        bitmapPendingOwnership?.recycle()
        throw failure
    }
}

@Composable
private fun PdfReaderScreen(
    uri: Uri,
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    onReselect: () -> Unit
) {
    val context = LocalContext.current
    var pageIndex by rememberSaveable(uri.toString()) { mutableStateOf(0) }
    var pageCount by rememberSaveable(uri.toString()) { mutableStateOf(0) }
    var pageInput by rememberSaveable(uri.toString()) { mutableStateOf("1") }
    var pageBitmap by remember(uri.toString(), pageIndex) { mutableStateOf<Bitmap?>(null) }
    DisposableEffect(pageBitmap) {
        val bitmapToRelease = pageBitmap
        onDispose { bitmapToRelease?.recycle() }
    }
    var errorMessage by remember(uri.toString(), pageIndex) { mutableStateOf<String?>(null) }
    var isLoading by remember(uri.toString(), pageIndex) { mutableStateOf(true) }
    var canReselect by remember(uri.toString(), pageIndex) { mutableStateOf(false) }

    LaunchedEffect(uri, pageIndex) {
        isLoading = true
        errorMessage = null
        canReselect = false
        try {
            val result = renderPdfPage(context, uri, pageIndex)
            pageBitmap = result.bitmap
            pageCount = result.pageCount
            pageInput = (pageIndex + 1).toString()
        } catch (error: Exception) {
            pageBitmap = null
            errorMessage = safeFormaFileError(error, "FORMA could not render this PDF page.")
            canReselect = isRecoverableDocumentAccessFailure(error)
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onClose) { Text("Close PDF") }
            if (pageCount > 0) {
                Text("Page ${pageIndex + 1} of $pageCount")
            }
        }
        when {
            isLoading -> Text("Loading PDF page…")
            errorMessage != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(errorMessage!!)
                if (canReselect) Button(onClick = onReselect) { Text("Choose this file again") }
            }
            pageBitmap != null -> Image(
                bitmap = pageBitmap!!.asImageBitmap(),
                contentDescription = "PDF page ${pageIndex + 1}",
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentScale = ContentScale.Fit
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = { pageIndex = (pageIndex - 1).coerceAtLeast(0) }, enabled = pageIndex > 0) {
                Text("Previous")
            }
            OutlinedTextField(
                value = pageInput,
                onValueChange = { pageInput = it.filter { character -> character in '0'..'9' }.take(10) },
                modifier = Modifier.width(76.dp),
                label = { Text("Page") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Button(
                onClick = {
                    val requestedIndex = parsePdfPageNumber(pageInput, pageCount)
                    if (requestedIndex != null) {
                        pageIndex = requestedIndex
                    } else {
                        Toast.makeText(
                            context,
                            "Enter a page between 1 and $pageCount.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                enabled = pageCount > 0 && pageInput.isNotBlank()
            ) { Text("Go") }
            Button(
                onClick = { pageIndex = (pageIndex + 1).coerceAtMost(pageCount - 1) },
                enabled = pageCount > 0 && pageIndex < pageCount - 1
            ) { Text("Next") }
        }
    }
}

private fun openWithInstalledApp(
    context: Context,
    document: RecentDocument,
    mimeType: String
) {
    val uri = Uri.parse(document.uri)
    val safeMimeType = mimeType.takeIf { it.isNotBlank() } ?: "*/*"
    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, safeMimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(
            Intent.createChooser(viewIntent, "Open ${document.displayName} with")
        )
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No installed app can open this file type.",
            Toast.LENGTH_LONG
        ).show()
    } catch (_: SecurityException) {
        Toast.makeText(
            context,
            "FORMA could not access this file. Try selecting it again.",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun shareRecentDocument(
    context: Context,
    document: RecentDocument,
    mimeType: String
) {
    val uri = Uri.parse(document.uri)
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType.takeIf { it.isNotBlank() } ?: "*/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newUri(context.contentResolver, "FORMA file", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(Intent.createChooser(shareIntent, "Share ${document.displayName}"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No compatible app is available to share this file.", Toast.LENGTH_LONG).show()
    } catch (_: SecurityException) {
        Toast.makeText(context, "FORMA can no longer access this file. Select it again before sharing.", Toast.LENGTH_LONG).show()
    } catch (_: Exception) {
        Toast.makeText(context, "FORMA could not open the share menu for this file.", Toast.LENGTH_LONG).show()
    }
}

private fun openSharedStorageFile(context: Context, file: java.io.File) {
    try {
        val root = android.os.Environment.getExternalStorageDirectory().canonicalFile
        val candidate = file.canonicalFile
        val rootPrefix = root.path.trimEnd(java.io.File.separatorChar) + java.io.File.separator
        if (!formaHasAllFilesAccess(context) ||
            !(candidate.path == root.path || candidate.path.startsWith(rootPrefix)) ||
            !candidate.isFile || !candidate.canRead()
        ) {
            Toast.makeText(context, "This file is no longer accessible. Refresh storage access and try again.", Toast.LENGTH_LONG).show()
            return
        }
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            context.packageName + ".files",
            candidate
        )
        val mimeType = android.webkit.MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(candidate.extension.lowercase()) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Open " + candidate.name + " with")
        val transition = android.app.ActivityOptions.makeCustomAnimation(
            context,
            android.R.anim.fade_in,
            android.R.anim.fade_out
        )
        context.startActivity(chooser, transition.toBundle())
    } catch (_: android.content.ActivityNotFoundException) {
        Toast.makeText(context, "No installed app can open this file type.", Toast.LENGTH_LONG).show()
    } catch (_: SecurityException) {
        Toast.makeText(context, "FORMA could not securely open this file.", Toast.LENGTH_LONG).show()
    } catch (_: java.io.IOException) {
        Toast.makeText(context, "FORMA could not verify this file's location.", Toast.LENGTH_LONG).show()
    } catch (_: IllegalArgumentException) {
        Toast.makeText(context, "FORMA could not create a secure file link.", Toast.LENGTH_LONG).show()
    }
}

private fun formaHasAllFilesAccess(context: Context): Boolean =
    android.os.Build.VERSION.SDK_INT >= 30 && android.os.Environment.isExternalStorageManager()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormaWorkspace(
    themeMode: String,
    fontScale: Float,
    onFontScaleChange: (Float) -> Unit,
    onThemeModeChange: (String) -> Unit,
    externalOpenUri: Uri?,
    onExternalOpenHandled: () -> Unit,
    externalResearchShare: ResearchShareDraft?,
    onExternalResearchShareHandled: () -> Unit
) {
    val context = LocalContext.current
    val isImeVisible = rememberFormaImeVisibility()
    val workspaceScope = rememberCoroutineScope()
    val draftScope = rememberCoroutineScope()
    val restoredDraft = remember { TextDraftStore.load(context) }
    var selectedTab by rememberSaveable { mutableStateOf(WorkspaceTab.HOME) }
    var scanStudioSection by rememberSaveable { mutableStateOf(ScanStudioSection.TOOLKIT) }
    var isScanCapturing by rememberSaveable { mutableStateOf(false) }
    var fileSearchQuery by rememberSaveable { mutableStateOf("") }
    var searchFocused by remember { mutableStateOf(false) }
    var isSearchClearing by remember { mutableStateOf(false) }
    val motionEnabled = rememberFormaMotionEnabled()
    val searchTextAlpha by animateFloatAsState(
        targetValue = if (isSearchClearing) 0f else 1f,
        animationSpec = tween(
            durationMillis = if (motionEnabled) FormaMotion.SEARCH_TEXT_FADE_MS else 0
        ),
        label = "search-clear-dissolve"
    )
    var activeToolName by rememberSaveable { mutableStateOf<String?>(null) }
    var isStudyStudioOpen by rememberSaveable { mutableStateOf(false) }
    var isResearchOnlineOpen by rememberSaveable { mutableStateOf(false) }
    var isFormaAiOpen by rememberSaveable { mutableStateOf(false) }
    var recentDocuments by remember { mutableStateOf(RecentDocumentStore.load(context)) }
    var filesImportStatus by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingLibraryImportUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var pendingLibraryImportIndex by remember { mutableStateOf(0) }
    var pendingLibraryImportCopiedCount by remember { mutableStateOf(0) }
    var pendingLibraryImportCopiedBytes by remember { mutableStateOf(0L) }
    var pendingLibraryImportFailedCount by remember { mutableStateOf(0) }
    var pendingLibraryImportActive by remember { mutableStateOf(false) }

    LaunchedEffect(pendingLibraryImportActive, filesImportStatus) {
        LibraryImportStatus.recoveryMessage(
            importActive = pendingLibraryImportActive,
            currentStatus = filesImportStatus
        )?.let { recoveredStatus ->
            filesImportStatus = recoveredStatus
        }
    }
    var starredDocumentUris by remember { mutableStateOf(RecentDocumentStore.loadStarred(context)) }
    var formaCollections by remember { mutableStateOf(FormaCollectionStore.load(context)) }
    val workspacePreferences = remember { context.getSharedPreferences("forma_preferences", Context.MODE_PRIVATE) }
    var recentFilesGrid by remember { mutableStateOf(workspacePreferences.getBoolean("recent_files_grid", false)) }
    var recentFilesExpanded by remember { mutableStateOf(workspacePreferences.getBoolean("recent_files_expanded", true)) }
    var isCreatingNote by rememberSaveable { mutableStateOf(restoredDraft != null) }
    var textNoteSaveStatus by remember { mutableStateOf<String?>(null) }
    var docxSaveStatus by remember { mutableStateOf<String?>(null) }
    var pendingCsvContent by remember { mutableStateOf<String?>(null) }
    var pendingPresentationContent by remember { mutableStateOf<String?>(null) }
    var noteTitle by rememberSaveable { mutableStateOf(restoredDraft?.title ?: "Untitled note") }
    var noteBody by rememberSaveable { mutableStateOf(restoredDraft?.body ?: "") }
    var editorHeading by rememberSaveable { mutableStateOf(restoredDraft?.heading ?: "New text note") }
    var saveButtonLabel by rememberSaveable { mutableStateOf(restoredDraft?.saveLabel ?: "Save note") }
    var noteUri by rememberSaveable { mutableStateOf(restoredDraft?.uri) }
    var pdfUri by rememberSaveable { mutableStateOf<String?>(null) }
    var imageUri by rememberSaveable { mutableStateOf<String?>(null) }
    var docxTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var docxText by remember { mutableStateOf<String?>(null) }
    var docxEditing by rememberSaveable { mutableStateOf(false) }
    var pendingDocxBytes by remember { mutableStateOf<ByteArray?>(null) }
    var csvUri by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingExternalUri by remember { mutableStateOf<Uri?>(null) }
    var pendingExternalName by remember { mutableStateOf<String?>(null) }
    var pendingExternalMime by remember { mutableStateOf<String?>(null) }
    var openPdfToolkitOnLaunch by rememberSaveable { mutableStateOf(false) }
    var selectedSafTreeUri by remember { mutableStateOf<Uri?>(null) }
    var safTreeLoaded by remember { mutableStateOf(false) }
    var defaultOutputDirectoryUri by remember { mutableStateOf<Uri?>(null) }
    var defaultOutputDirectoryStored by remember { mutableStateOf(false) }
    var defaultOutputDirectoryReferenceIdentifiable by remember { mutableStateOf(true) }
    var defaultOutputDirectoryLoaded by remember { mutableStateOf(false) }
    // This prompt is transient and paired with an in-memory continuation; do not restore it without its callback.
    var showDefaultOutputDirectoryPrompt by remember { mutableStateOf(false) }
    var pendingDefaultOutputContinuation by remember {
        mutableStateOf<FormaDefaultOutputContinuation?>(null)
    }

    fun resumePendingCreateDocument() {
        val continuation = pendingDefaultOutputContinuation ?: return
        pendingDefaultOutputContinuation = null
        try {
            continuation(defaultOutputDirectoryUri)
        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
            logFormaFileFailure("FORMA_SAF", "Deferred save-picker launch", failure)
            Toast.makeText(
                context,
                safeFormaFileError(failure, "FORMA could not open Android's save picker. Your work is still available."),
                Toast.LENGTH_LONG
            ).show()
        }
    }
    fun finishLibraryImport(cancelledByUser: Boolean) {
        val copied = pendingLibraryImportCopiedCount
        val remaining = if (cancelledByUser) {
            (pendingLibraryImportUris.size - pendingLibraryImportIndex).coerceAtLeast(0)
        } else {
            0
        }
        val failed = pendingLibraryImportFailedCount + remaining
        val message = when {
            cancelledByUser && copied == 0 -> "Import cancelled. No files were copied."
            cancelledByUser -> "Import cancelled. $copied file(s) copied; $failed not copied."
            failed > 0 -> "$copied file(s) copied. $failed could not be copied."
            else -> "$copied file(s) copied to your FORMA library."
        }
        filesImportStatus = message
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        pendingLibraryImportActive = false
        pendingLibraryImportUris = emptyList()
        pendingLibraryImportIndex = 0
        pendingLibraryImportCopiedCount = 0
        pendingLibraryImportCopiedBytes = 0L
        pendingLibraryImportFailedCount = 0
    }

    var isCreatingSheets by rememberSaveable { mutableStateOf(false) }
    var showSheetsHome by rememberSaveable { mutableStateOf(false) }
    var sheetsWorkbook by remember { mutableStateOf<Workbook?>(null) }
    var recoverableWorkbookDraft by remember { mutableStateOf<WorkbookDraftStore.WorkbookDraft?>(null) }
    var pendingXlsxBytes by remember { mutableStateOf<ByteArray?>(null) }
    var pendingWorkbookId by remember { mutableStateOf<String?>(null) }
    var isCreatingPresentation by rememberSaveable { mutableStateOf(false) }
    var showDocsTutorial by rememberSaveable { mutableStateOf(false) }
    var galleryOpen by rememberSaveable { mutableStateOf(false) }
    var mediaPermissionRefresh by remember { mutableStateOf(0) }
    var showFileAccessDialog by rememberSaveable { mutableStateOf(false) }
    var pendingFilesTabOpen by rememberSaveable { mutableStateOf(false) }
    var isChoosingSafFolder by remember { mutableStateOf(false) }
    var fileAccessRefresh by remember { mutableStateOf(0) }
    var fileAccessChoice by rememberSaveable {
        mutableStateOf(workspacePreferences.getString("file_access_choice", "not_asked") ?: "not_asked")
    }

    // Gate file-centric workspace actions on an explicit, persisted folder grant.
    // SAF remains scoped to the chosen folder; it is not unrestricted device storage access.
    fun ensureFileAccess(): Boolean {
        if (!safTreeLoaded) {
            Toast.makeText(
                context,
                "FORMA is restoring file access. Try again in a moment.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }
        if (selectedSafTreeUri == null && !formaHasAllFilesAccess(context)) {
            showFileAccessDialog = true
            return false
        }
        return true
    }

    LaunchedEffect(context) {
        val recoveredCsvUri = EditorDraftStore.loadLatestCsvUriAsync(context)
        if (recoveredCsvUri != null) csvUri = recoveredCsvUri
        if (EditorDraftStore.loadPresentationAsync(context) != null) isCreatingPresentation = true
        try {
            selectedSafTreeUri = withContext(Dispatchers.IO) { SafTreeStore.load(context) }
        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
            selectedSafTreeUri = null
            Log.w("FORMA_SAF", "Could not restore selected folder permission: ${failure.javaClass.simpleName}")
        } finally {
            safTreeLoaded = true
        }
        try {
            defaultOutputDirectoryUri = withContext(Dispatchers.IO) {
                DefaultOutputDirectoryStore.load(context)
            }
            defaultOutputDirectoryStored = withContext(Dispatchers.IO) {
                DefaultOutputDirectoryStore.hasStoredReference(context)
            }
            defaultOutputDirectoryReferenceIdentifiable = withContext(Dispatchers.IO) {
                DefaultOutputDirectoryStore.canSafelyModifyStoredReference(context)
            }
        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
            defaultOutputDirectoryUri = null
            defaultOutputDirectoryStored = true
            defaultOutputDirectoryReferenceIdentifiable = false
            Log.w("FORMA_SAF", "Default output folder restore failed: " + failure.javaClass.simpleName)
        } finally {
            defaultOutputDirectoryLoaded = true
        }
    }

    LaunchedEffect(safTreeLoaded, pendingFilesTabOpen, selectedSafTreeUri) {
        if (!safTreeLoaded || !pendingFilesTabOpen) return@LaunchedEffect

        if (selectedSafTreeUri != null || formaHasAllFilesAccess(context)) {
            selectedTab = WorkspaceTab.FILES
            pendingFilesTabOpen = false
        } else {
            showFileAccessDialog = true
        }
    }

    LaunchedEffect(showSheetsHome) {
        recoverableWorkbookDraft = if (showSheetsHome) {
            withContext(Dispatchers.IO) { WorkbookDraftStore.loadLatest(context) }
        } else {
            null
        }
    }

    LaunchedEffect(isCreatingSheets, sheetsWorkbook) {
        if (isCreatingSheets && sheetsWorkbook == null) {
            // Activity state can restore the editor flag without the in-memory workbook.
            // Return to Workbook Home and offer the encrypted recovery draft instead
            // of silently opening a new blank workbook.
            recoverableWorkbookDraft = withContext(Dispatchers.IO) {
                WorkbookDraftStore.loadLatest(context)
            }
            isCreatingSheets = false
            showSheetsHome = true
        }
    }

    val latestFileAccessChoice by rememberUpdatedState(fileAccessChoice)
    DisposableEffect(context) {
        val lifecycle = (context as? ComponentActivity)?.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                fileAccessRefresh++
                if (!isChoosingSafFolder) {
                    workspaceScope.launch {
                        // Revalidate persisted SAF grants whenever FORMA returns to the foreground.
                        // Skip the picker-return lifecycle event to avoid racing its result callback.
                        val restoredTree = withContext(Dispatchers.IO) { SafTreeStore.load(context) }
                        selectedSafTreeUri = restoredTree
                        if (restoredTree == null && latestFileAccessChoice == "selected") {
                            fileAccessChoice = "denied"
                            workspacePreferences.edit().putString("file_access_choice", "denied").apply()
                        } else if (restoredTree != null) {
                            fileAccessChoice = "selected"
                            workspacePreferences.edit().putString("file_access_choice", "selected").apply()
                        }

                        if (formaHasAllFilesAccess(context)) {
                            fileAccessChoice = "all_files"
                            workspacePreferences.edit().putString("file_access_choice", "all_files").apply()
                        } else if (
                            workspacePreferences.getString("file_access_choice", latestFileAccessChoice) == "all_files_pending"
                        ) {
                            fileAccessChoice = "denied"
                            workspacePreferences.edit().putString("file_access_choice", "denied").apply()
                        }

                        defaultOutputDirectoryUri = withContext(Dispatchers.IO) {
                            DefaultOutputDirectoryStore.load(context)
                        }
                        defaultOutputDirectoryStored = withContext(Dispatchers.IO) {
                            DefaultOutputDirectoryStore.hasStoredReference(context)
                        }
                        defaultOutputDirectoryReferenceIdentifiable = withContext(Dispatchers.IO) {
                            DefaultOutputDirectoryStore.canSafelyModifyStoredReference(context)
                        }
                    }
                }
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    val hasOpenWorkspace = showFileAccessDialog || showSheetsHome || isStudyStudioOpen || isResearchOnlineOpen || isFormaAiOpen || activeToolName != null || pdfUri != null || imageUri != null || docxText != null || csvUri != null ||
        isCreatingSheets || isCreatingPresentation || isCreatingNote || showDocsTutorial || galleryOpen || selectedTab != WorkspaceTab.HOME
    BackHandler(enabled = hasOpenWorkspace && !isStudyStudioOpen) {
        when (resolveFormaPrimaryDestination(isResearchOnlineOpen, isFormaAiOpen)) {
            FormaPrimaryDestination.RESEARCH_ONLINE -> isResearchOnlineOpen = false
            FormaPrimaryDestination.AI_HOME -> isFormaAiOpen = false
            null -> when {
                isStudyStudioOpen -> isStudyStudioOpen = false
                activeToolName != null -> activeToolName = null
                isCreatingSheets -> { isCreatingSheets = false; sheetsWorkbook = null; showSheetsHome = true }
                showSheetsHome -> showSheetsHome = false
                showDocsTutorial -> showDocsTutorial = false
                galleryOpen -> galleryOpen = false
                pdfUri != null -> { pdfUri = null; openPdfToolkitOnLaunch = false }
                imageUri != null -> imageUri = null
                docxText != null -> { if (docxEditing) docxEditing = false else { docxText = null; docxTitle = null } }
                csvUri != null -> csvUri = null
                isCreatingPresentation -> isCreatingPresentation = false
                isCreatingNote -> isCreatingNote = false
                selectedTab != WorkspaceTab.HOME -> selectedTab = WorkspaceTab.HOME
            }
        }
    }

    LaunchedEffect(isCreatingNote, noteTitle, noteBody, editorHeading, saveButtonLabel) {
        if (isCreatingNote) {
            delay(500)
            TextDraftStore.save(
                context,
                TextDraft(
                    title = noteTitle,
                    body = noteBody,
                    heading = editorHeading,
                    saveLabel = saveButtonLabel,
                    uri = noteUri
                )
            )
        }
    }

    // Flush the current note draft when Android backgrounds or stops the activity.
    // This complements the debounce so the last edits are not dependent on the
    // 500 ms timer completing before the process is reclaimed.
    val lifecycle = (context as? ComponentActivity)?.lifecycle
    val latestNoteDraft by rememberUpdatedState(
        TextDraft(
            title = noteTitle,
            body = noteBody,
            heading = editorHeading,
            saveLabel = saveButtonLabel,
            uri = noteUri
        )
    )
    LaunchedEffect(isCreatingNote, noteUri) {
        if (isCreatingNote) textNoteSaveStatus = null
    }

    LaunchedEffect(docxTitle, docxEditing) {
        if (docxEditing) docxSaveStatus = null
    }

    val latestIsCreatingNote by rememberUpdatedState(isCreatingNote)
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && latestIsCreatingNote) {
                TextDraftStore.save(context, latestNoteDraft)
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        if (restoredDraft != null) {
            Toast.makeText(context, "Recovered your unsaved text draft.", Toast.LENGTH_LONG).show()
        }
    }

    val saveDocx = rememberLauncherForActivityResult(
        contract = FormaCreateDocumentContract()
    ) { uri: Uri? ->
        val bytes = pendingDocxBytes
        if (uri == null) {
            docxSaveStatus = "Save cancelled. Your Word edits remain open."
            Toast.makeText(context, "Save cancelled. Your Word edits remain open.", Toast.LENGTH_LONG).show()
        } else if (bytes != null) {
            docxSaveStatus = "Saving and verifying Word copy…"
            val expectedText = docxText.orEmpty()
            workspaceScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri, "wt")
                            ?: throw IllegalStateException("The selected location could not be opened.")
                        output.use { stream ->
                            stream.write(bytes)
                            stream.flush()
                        }
                        val verification = readDocxText(context, uri)
                        require(verification.trim() == expectedText.trim()) {
                            "The saved Word copy did not pass content verification."
                        }
                    }
                    recentDocuments = withContext(Dispatchers.IO) {
                        RecentDocumentStore.remember(context, uri)
                    }
                    pendingDocxBytes = null
                    docxSaveStatus = "Word copy saved and verified."
                    docxEditing = false
                    Toast.makeText(context, "Word document saved and verified.", Toast.LENGTH_LONG).show()
                } catch (failure: Exception) {
                    val detail = "Choose another location and try again."
                    docxSaveStatus = "Word copy wasn't saved or verified. Your edits remain open. $detail"
            rethrowIfFormaCancellation(failure)
                    Log.w("FormaDocx", "DOCX export failed: " + failure.javaClass.simpleName)
                    Toast.makeText(
                        context,
                        "Word document wasn't saved. Your edits remain open. " +
                            safeFormaFileError(failure, "Choose another location and try again."),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    val saveCsv = rememberLauncherForActivityResult(
        contract = FormaCreateDocumentContract()
    ) { uri: Uri? ->
        if (uri == null) {
            Toast.makeText(context, "Save cancelled. Your CSV edits are still here.", Toast.LENGTH_LONG).show()
        } else {
            val content = pendingCsvContent
            if (content != null) {
                val sourceCsvUri = csvUri
                workspaceScope.launch {
                    try {
                        val updated = withContext(Dispatchers.IO) {
                            val output = context.contentResolver.openOutputStream(uri, "wt")
                                ?: throw IllegalStateException("The selected location could not be opened.")
                            output.bufferedWriter(Charsets.UTF_8).use { it.write(content) }
                            RecentDocumentStore.remember(context, uri)
                        }
                        recentDocuments = updated
                        pendingCsvContent = null
                        sourceCsvUri?.let { sourceUri ->
                            draftScope.launch { EditorDraftStore.clearCsvAsync(context, sourceUri) }
                        }
                        csvUri = null
                        Toast.makeText(context, "CSV copy saved.", Toast.LENGTH_SHORT).show()
                    } catch (failure: Exception) {
                        rethrowIfFormaCancellation(failure)
                        val detail = safeFormaFileError(failure, "The storage provider could not write the file.")
                        Toast.makeText(
                            context,
                            "CSV wasn't saved. Your edits are still open. $detail",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    val saveXlsx = rememberLauncherForActivityResult(
        contract = FormaCreateDocumentContract()
    ) { uri: Uri? ->
        val bytes = pendingXlsxBytes
        if (uri == null) {
            pendingXlsxBytes = null
            pendingWorkbookId = null
            Toast.makeText(context, "Save cancelled. Your workbook remains open.", Toast.LENGTH_LONG).show()
        } else if (bytes != null) {
            workspaceScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri, "wt")
                            ?: throw IllegalStateException("The selected location could not be opened.")
                        output.use { stream ->
                            stream.write(bytes)
                            stream.flush()
                        }

                        // Keep the encrypted recovery draft until the provider confirms
                        // the complete exported payload can be read back unchanged.
                        val verificationInput = context.contentResolver.openInputStream(uri)
                            ?: throw IllegalStateException("The exported workbook could not be reopened for verification.")
                        verificationInput.use { stream ->
                            XlsxExportVerifier.verify(bytes, stream)
                        }
                    }
                    val workbookIdToClear = pendingWorkbookId
                    val (updatedRecentDocuments, recoveryCleared) = withContext(Dispatchers.IO) {
                        val updated = RecentDocumentStore.remember(context, uri)
                        val cleared = workbookIdToClear?.let { WorkbookDraftStore.clear(context, it) } ?: true
                        updated to cleared
                    }
                    recentDocuments = updatedRecentDocuments
                    pendingWorkbookId = null
                    val message = if (recoveryCleared) {
                        "XLSX workbook exported and verified."
                    } else {
                        "XLSX exported and verified; encrypted recovery copy was retained."
                    }
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                    Toast.makeText(context, "Workbook export failed or could not be verified. Your encrypted recovery copy is retained. " +
                        safeFormaFileError(failure, "Storage provider error."), Toast.LENGTH_LONG).show()
                } finally {
                    pendingXlsxBytes = null
                    pendingWorkbookId = null
                }
            }
        }
    }

    val savePresentation = rememberLauncherForActivityResult(
        contract = FormaCreateDocumentContract()
    ) { uri: Uri? ->
        if (uri == null) {
            Toast.makeText(context, "Export cancelled. Your slides are still here.", Toast.LENGTH_LONG).show()
        } else {
            val content = pendingPresentationContent
            if (content != null) {
                workspaceScope.launch {
                    try {
                        val updated = withContext(Dispatchers.IO) {
                            val output = context.contentResolver.openOutputStream(uri, "wt")
                                ?: throw IllegalStateException("The selected location could not be opened.")
                            output.bufferedWriter(Charsets.UTF_8).use { it.write(content) }
                            RecentDocumentStore.remember(context, uri)
                        }
                        recentDocuments = updated
                        pendingPresentationContent = null
                        draftScope.launch { EditorDraftStore.clearPresentationAsync(context) }
                        isCreatingPresentation = false
                        Toast.makeText(context, "Presentation exported as Markdown.", Toast.LENGTH_SHORT).show()
                    } catch (failure: Exception) {
                        rethrowIfFormaCancellation(failure)
                        val detail = safeFormaFileError(failure, "The storage provider could not write the file.")
                        Toast.makeText(
                            context,
                            "Export failed. Your slides are still here. $detail",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    val saveNoteAs = rememberLauncherForActivityResult(
        contract = FormaCreateDocumentContract()
    ) { uri: Uri? ->
        if (uri == null) {
            textNoteSaveStatus = "Save cancelled. Your text draft is safe."
            Toast.makeText(context, "Save cancelled. Your text draft is safe.", Toast.LENGTH_LONG).show()
        } else {
            textNoteSaveStatus = "Saving text note…"
            val content = noteBody
            workspaceScope.launch {
                try {
                    val updated = withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri, "wt")
                            ?: throw IllegalStateException("The selected location could not be opened.")
                        output.bufferedWriter(Charsets.UTF_8).use { it.write(content) }
                        val savedDocuments = RecentDocumentStore.remember(context, uri)
                        TextDraftStore.clear(context)
                        savedDocuments
                    }
                    recentDocuments = updated
                    noteUri = uri.toString()
                    textNoteSaveStatus = "Text note saved."
                    Toast.makeText(context, "Text note saved.", Toast.LENGTH_SHORT).show()
                    isCreatingNote = false
                } catch (failure: Exception) {
                    rethrowIfFormaCancellation(failure)
                    val detail = safeFormaFileError(failure, "The storage provider could not write the file.")
                    textNoteSaveStatus = "Note wasn't saved. Your draft is still available. $detail"
                    Toast.makeText(
                        context,
                        textNoteSaveStatus,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    val openDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            workspaceScope.launch {
                try {
                    val (updated, mimeType, displayName) = runInterruptible(Dispatchers.IO) {
                        require(
                            uri.scheme.equals("content", ignoreCase = true) &&
                                !uri.authority.isNullOrBlank() &&
                                !uri.path.isNullOrBlank()
                        ) { "The selected document location is invalid." }
                        val savedDocuments = RecentDocumentStore.remember(context, uri)
                        val resolvedMimeType = context.contentResolver.getType(uri)
                            .orEmpty()
                            .lowercase(java.util.Locale.ROOT)
                        val safeDisplayName = savedDocuments
                            .firstOrNull { it.uri == uri.toString() }
                            ?.displayName
                            ?: "Selected file"
                        Triple(savedDocuments, resolvedMimeType, safeDisplayName)
                    }
                    recentDocuments = updated
                    when {
                        mimeType == "application/pdf" || displayName.endsWith(".pdf", true) -> {
                            pdfUri = uri.toString()
                        }
                        mimeType.startsWith("image/") -> {
                            imageUri = uri.toString()
                        }
                        mimeType == "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" ||
                            displayName.endsWith(".xlsx", true) -> {
                            val imported = runInterruptible(Dispatchers.IO) {
                                val input = context.contentResolver.openInputStream(uri)
                                    ?: throw IllegalStateException("Could not read this workbook.")
                                val bytes = input.use { stream ->
                                    readBoundedDocumentBytes(stream, 25L * 1024L * 1024L)
                                }
                                XlsxCodec.import(bytes, "Imported workbook")
                            }
                            sheetsWorkbook = imported
                            showSheetsHome = false
                            isCreatingSheets = true
                        }
                        mimeType == "text/csv" || displayName.endsWith(".csv", true) -> {
                            csvUri = uri.toString()
                        }
                        mimeType == "text/plain" || displayName.endsWith(".txt", true) -> {
                            val bytes = runInterruptible(Dispatchers.IO) {
                                val input = context.contentResolver.openInputStream(uri)
                                    ?: throw IllegalStateException("Could not read this file.")
                                input.use { stream ->
                                    readBoundedDocumentBytes(stream, 1_048_576L)
                                }
                            }
                            noteTitle = displayName.substringBeforeLast('.', displayName)
                            noteBody = bytes.toString(Charsets.UTF_8)
                            noteUri = uri.toString()
                            editorHeading = "Edit text file"
                            saveButtonLabel = "Save"
                            isCreatingNote = true
                        }
                        else -> {
                            openWithInstalledApp(
                                context,
                                RecentDocument(uri.toString(), displayName),
                                mimeType
                            )
                        }
                    }
                } catch (failure: Exception) {
                    rethrowIfFormaCancellation(failure)
                    Toast.makeText(
                        context,
                        safeFormaFileError(failure, "FORMA could not open the selected document."),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    var launchNextLibraryImportDestination: (suspend () -> Unit)? = null

    val importDestinationLauncher = rememberLauncherForActivityResult(
        contract = FormaCreateDocumentContract()
    ) { destinationUri: Uri? ->
        if (pendingLibraryImportActive) {
            if (destinationUri == null) {
                finishLibraryImport(cancelledByUser = true)
            } else {
                val sourceUri = pendingLibraryImportUris.getOrNull(pendingLibraryImportIndex)
                if (sourceUri == null) {
                    finishLibraryImport(cancelledByUser = false)
                } else {
                    workspaceScope.launch {
                        filesImportStatus = LibraryImportStatus.COPYING_DOCUMENT
                        try {
                            val remainingBatchBytes =
                                LibraryDocumentImporter.MAX_BATCH_BYTES - pendingLibraryImportCopiedBytes
                            if (remainingBatchBytes <= 0L) {
                                throw java.io.IOException("The import batch size limit has been reached.")
                            }
                            val result = LibraryDocumentImporter.copyAndRemember(
                                context,
                                sourceUri,
                                destinationUri,
                                minOf(LibraryDocumentImporter.MAX_DOCUMENT_BYTES, remainingBatchBytes)
                            )
                            recentDocuments = result.documents
                            pendingLibraryImportCopiedCount += 1
                            pendingLibraryImportCopiedBytes += result.bytesCopied
                        } catch (cancelled: kotlinx.coroutines.CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            rethrowIfFormaCancellation(failure)
                            logFormaFileFailure("FORMA_FILES", "Copy selected document", failure)
                            pendingLibraryImportFailedCount += 1
                            filesImportStatus = safeFormaFileError(
                                failure,
                                "FORMA could not copy the selected document. Check access and available storage, then try again."
                            )
                        }

                        pendingLibraryImportIndex += 1
                        if (pendingLibraryImportIndex < pendingLibraryImportUris.size) {
                            launchNextLibraryImportDestination?.invoke()
                        } else {
                            finishLibraryImport(cancelledByUser = false)
                        }
                    }
                }
            }
        } else if (destinationUri != null) {
            // The Activity may have been recreated while Android's picker was open.
            // The URI may refer to an existing user document, so never delete it here.
            filesImportStatus = LibraryImportStatus.INTERRUPTED
            Toast.makeText(context, filesImportStatus, Toast.LENGTH_LONG).show()
        }
    }

    launchNextLibraryImportDestination = {
        while (
            pendingLibraryImportActive &&
            pendingLibraryImportIndex < pendingLibraryImportUris.size
        ) {
            val sourceUri = pendingLibraryImportUris[pendingLibraryImportIndex]
            try {
                val remainingBatchBytes =
                    LibraryDocumentImporter.MAX_BATCH_BYTES - pendingLibraryImportCopiedBytes
                if (remainingBatchBytes <= 0L) {
                    throw java.io.IOException("The import batch size limit has been reached.")
                }
                val request = LibraryDocumentImporter.destinationRequest(
                    context,
                    sourceUri,
                    defaultOutputDirectoryUri,
                    minOf(LibraryDocumentImporter.MAX_DOCUMENT_BYTES, remainingBatchBytes)
                )
                filesImportStatus = LibraryImportStatus.CHOOSING_DOCUMENT_DESTINATION
                importDestinationLauncher.launch(request)
                break
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                rethrowIfFormaCancellation(failure)
                logFormaFileFailure("FORMA_FILES", "Prepare document destination", failure)
                pendingLibraryImportFailedCount += 1
                pendingLibraryImportIndex += 1
                filesImportStatus = safeFormaFileError(
                    failure,
                    "FORMA could not prepare the selected document for copying."
                )
            }
        }
        if (
            pendingLibraryImportActive &&
            pendingLibraryImportIndex >= pendingLibraryImportUris.size
        ) {
            finishLibraryImport(cancelledByUser = false)
        }
    }

    fun startLibraryImport(selectedUris: List<Uri>) {
        if (pendingLibraryImportActive) {
            Toast.makeText(
                context,
                "Finish the current file import before starting another.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val bounded = selectedUris.take(LibraryDocumentImporter.MAX_SELECTED_DOCUMENTS)
        pendingLibraryImportUris = bounded
        pendingLibraryImportIndex = 0
        pendingLibraryImportCopiedCount = 0
        pendingLibraryImportCopiedBytes = 0L
        pendingLibraryImportFailedCount =
            (selectedUris.size - bounded.size).coerceAtLeast(0)
        pendingLibraryImportActive = bounded.isNotEmpty()
        if (selectedUris.size > bounded.size) {
            Toast.makeText(
                context,
                "FORMA imports up to ${LibraryDocumentImporter.MAX_SELECTED_DOCUMENTS} files per batch. Additional selections were skipped.",
                Toast.LENGTH_LONG
            ).show()
        }
        if (bounded.isEmpty()) {
            filesImportStatus = "No supported documents were selected."
            return
        }
        filesImportStatus = LibraryImportStatus.CHOOSING_BATCH_DESTINATIONS
        workspaceScope.launch {
            launchNextLibraryImportDestination?.invoke()
        }
    }

    val importDocuments = rememberLauncherForActivityResult(
        contract = FormaOpenMultipleDocumentsContract()
    ) { selectedUris: List<Uri> ->
        if (selectedUris.isNotEmpty()) startLibraryImport(selectedUris)
    }

    val galleryPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        mediaPermissionRefresh++
    }

    val shareDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            workspaceScope.launch {
                try {
                    val mimeType = runInterruptible(Dispatchers.IO) {
                        context.contentResolver.getType(uri) ?: "*/*"
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = mimeType
                        putExtra(Intent.EXTRA_STREAM, uri)
                        clipData = ClipData.newUri(context.contentResolver, "FORMA file", uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share file with"))
                } catch (failure: Exception) {
                    rethrowIfFormaCancellation(failure)
                    Toast.makeText(
                        context,
                        "FORMA could not open the Android share menu. Try another file.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    val chooseDefaultOutputDirectory = rememberLauncherForActivityResult(
        contract = FormaOpenDocumentTreeContract()
    ) { uri: Uri? ->
        workspaceScope.launch {
            if (uri == null) {
                Toast.makeText(context, "No default save folder was selected. Android's normal save picker will open.", Toast.LENGTH_SHORT).show()
                resumePendingCreateDocument()
                return@launch
            }
            try {
                val saved = withContext(Dispatchers.IO) {
                    DefaultOutputDirectoryStore.save(context, uri)
                }
                defaultOutputDirectoryUri = withContext(Dispatchers.IO) {
                    DefaultOutputDirectoryStore.load(context)
                }
                defaultOutputDirectoryStored = withContext(Dispatchers.IO) {
                    DefaultOutputDirectoryStore.hasStoredReference(context)
                }
                defaultOutputDirectoryReferenceIdentifiable = withContext(Dispatchers.IO) {
                    DefaultOutputDirectoryStore.canSafelyModifyStoredReference(context)
                }
                if (saved && defaultOutputDirectoryUri != null) {
                    workspacePreferences.edit().putBoolean("default_output_directory_revoked_prompted", false).apply()
                    Toast.makeText(context, "Default save folder remembered. Choose the filename and confirm the save.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        context,
                        if (defaultOutputDirectoryStored && !defaultOutputDirectoryReferenceIdentifiable) {
                            "FORMA preserved an existing encrypted folder reference that secure storage could not identify. Android's normal save picker will be used."
                        } else {
                            "FORMA could not securely remember that folder. Android's normal save picker will be used."
                        },
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                logFormaFileFailure("FORMA_SAF", "Default output folder save", failure)
                Toast.makeText(
                    context,
                    safeFormaFileError(failure, "FORMA could not remember that folder. Android's normal save picker will be used."),
                    Toast.LENGTH_LONG
                ).show()
            }
            resumePendingCreateDocument()
        }
    }

    fun launchDefaultOutputDirectoryPicker(initialUri: Uri?) {
        try {
            chooseDefaultOutputDirectory.launch(initialUri)
        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
            logFormaFileFailure("FORMA_SAF", "Default output folder picker launch", failure)
            Toast.makeText(
                context,
                safeFormaFileError(
                    failure,
                    "FORMA could not open the folder picker. Android's normal save picker will be used."
                ),
                Toast.LENGTH_LONG
            ).show()
            resumePendingCreateDocument()
        }
    }

    val chooseSafFolder = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        isChoosingSafFolder = false
        if (uri != null) {
            workspaceScope.launch {
                val saved = withContext(Dispatchers.IO) { SafTreeStore.save(context, uri) }
                if (saved) {
                    selectedSafTreeUri = uri
                    fileAccessChoice = "selected"
                    workspacePreferences.edit().putString("file_access_choice", "selected").apply()
                    if (pendingFilesTabOpen) {
                        selectedTab = WorkspaceTab.FILES
                        pendingFilesTabOpen = false
                    }
                    Toast.makeText(context, "Folder access saved securely.", Toast.LENGTH_SHORT).show()
                } else {
                    pendingFilesTabOpen = false
                    Toast.makeText(
                        context,
                        "FORMA could not securely save access to this folder. No folder data was changed.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        } else {
            pendingFilesTabOpen = false
        }
    }

    val openRecentDocument: (RecentDocument) -> Unit = { document ->
        workspaceScope.launch {
            try {
                val uri = Uri.parse(document.uri)
                val (type, textBytes) = runInterruptible(Dispatchers.IO) {
                    if (!RecentDocumentStore.hasReadAccess(context, document.uri)) {
                        throw SecurityException("FORMA no longer has permission to open this file.")
                    }
                    val resolvedType = context.contentResolver.getType(uri)
                        .orEmpty()
                        .lowercase(java.util.Locale.ROOT)
                    val isCsv = resolvedType == "text/csv" || document.displayName.endsWith(".csv", true)
                    val bytes = if (
                        !isCsv &&
                        (resolvedType == "text/plain" || document.displayName.endsWith(".txt", true))
                    ) {
                        val input = context.contentResolver.openInputStream(uri)
                            ?: throw java.io.FileNotFoundException("The document provider could not find this file.")
                        input.use { stream -> readBoundedDocumentBytes(stream, 1_048_576L) }
                    } else {
                        null
                    }
                    resolvedType to bytes
                }
                when {
                    type == "application/pdf" || document.displayName.endsWith(".pdf", true) -> {
                        pdfUri = document.uri
                    }
                    type.startsWith("image/") -> {
                        imageUri = document.uri
                    }
                    type == "text/csv" || document.displayName.endsWith(".csv", true) -> {
                        csvUri = document.uri
                    }
                    type == "text/plain" || document.displayName.endsWith(".txt", true) -> {
                        val bytes = textBytes
                            ?: throw java.io.FileNotFoundException("The document provider could not read this file.")
                        noteTitle = document.displayName.substringBeforeLast('.', document.displayName)
                        noteBody = bytes.toString(Charsets.UTF_8)
                        noteUri = uri.toString()
                        editorHeading = "Edit text file"
                        saveButtonLabel = "Save"
                        isCreatingNote = true
                    }
                    else -> openWithInstalledApp(context, document, type)
                }
            } catch (failure: Exception) {
                rethrowIfFormaCancellation(failure)
                if (isRecoverableDocumentAccessFailure(failure)) {
                    recentDocuments = withContext(Dispatchers.IO) {
                        RecentDocumentStore.remove(context, document)
                    }
                    Toast.makeText(
                        context,
                        "FORMA can no longer access ${document.displayName}. Select the file again to restore access.",
                        Toast.LENGTH_LONG
                    ).show()
                    if (ensureFileAccess()) {
                        openDocument.launch(arrayOf("*/*"))
                    }
                } else {
                    Toast.makeText(
                        context,
                        safeFormaFileError(failure, "FORMA could not open this file."),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    LaunchedEffect(externalResearchShare) {
        if (externalResearchShare != null) {
            isStudyStudioOpen = false
            isResearchOnlineOpen = true
        }
    }

    LaunchedEffect(externalOpenUri) {
        val uri = externalOpenUri ?: return@LaunchedEffect
        try {
            require(uri.scheme.equals("content", ignoreCase = true) && !uri.authority.isNullOrBlank()) {
                "Android supplied an unsupported file location."
            }
            val (providerDisplayName, mimeType) = try {
                withTimeout(30_000L) {
                    withContext(Dispatchers.IO) {
                        val cancellationSignal = CancellationSignal()
                        val cancellationHandle = registerFormaProviderCancellation(
                            currentCoroutineContext().job
                        ) {
                            cancellationSignal.cancel()
                        }
                        try {
                            runInterruptible {
                                val displayName = context.contentResolver.query(
                                    uri,
                                    arrayOf(OpenableColumns.DISPLAY_NAME),
                                    null,
                                    null,
                                    null,
                                    cancellationSignal
                                )?.use { cursor ->
                                    if (cursor.moveToFirst()) {
                                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                                        if (nameIndex >= 0) cursor.getString(nameIndex) else null
                                    } else {
                                        null
                                    }
                                }
                                val resolvedMimeType = context.contentResolver.getType(uri)
                                    .orEmpty()
                                    .lowercase(java.util.Locale.ROOT)
                                displayName to resolvedMimeType
                            }
                        } catch (failure: Exception) {
                            cancellationSignal.cancel()
                            currentCoroutineContext().ensureActive()
                            throw failure
                        } finally {
                            cancellationHandle.dispose()
                        }
                    }
                }
            } catch (timeout: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                throw java.io.IOException(
                    "The selected document provider did not respond in time.",
                    timeout
                )
            }
            val displayName = providerDisplayName
                ?.filterNot { it.isISOControl() }
                ?.take(255)
                ?.takeIf { it.isNotBlank() }
                ?: "Opened file"
            val supported = mimeType == "application/pdf" || displayName.endsWith(".pdf", true) ||
                mimeType.startsWith("image/") ||
                mimeType == "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" || displayName.endsWith(".xlsx", true) ||
                mimeType == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" || displayName.endsWith(".docx", true) ||
                mimeType == "text/csv" || displayName.endsWith(".csv", true) ||
                mimeType == "text/plain" || displayName.endsWith(".txt", true)
            require(supported) {
                "FORMA does not support this file type yet. Choose a supported PDF, Word, Excel, CSV, image, or text file."
            }
            pendingExternalUri = uri
            pendingExternalName = displayName
            pendingExternalMime = mimeType
        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
            Log.w("FormaExternalOpen", "External file open failed: " + failure.javaClass.simpleName)
            Toast.makeText(
                context,
                safeFormaFileError(failure, "FORMA could not open the selected file."),
                Toast.LENGTH_LONG
            ).show()
        } finally {
            onExternalOpenHandled()
        }
    }

    val handleExternalFileAction: (String) -> Unit = { action ->
        val uri = pendingExternalUri
        val displayName = pendingExternalName ?: "Opened file"
        if (uri == null) {
            Toast.makeText(context, "The selected file is no longer available. Open it again from My Files.", Toast.LENGTH_LONG).show()
        } else {
            pendingExternalUri = null
            pendingExternalName = null
            pendingExternalMime = null
            workspaceScope.launch {
                try {
                    when (action) {
                        "view_pdf" -> pdfUri = uri.toString()
                        "file_toolkit" -> {
                            openPdfToolkitOnLaunch = true
                            pdfUri = uri.toString()
                        }
                        "view_image" -> imageUri = uri.toString()
                        "edit_csv" -> csvUri = uri.toString()
                        "edit_xlsx" -> {
                            val imported = withContext(Dispatchers.IO) {
                                val input = context.contentResolver.openInputStream(uri)
                                    ?: throw IllegalStateException("FORMA could not read this workbook.")
                                val bytes = input.use { stream ->
                                    val output = ByteArrayOutputStream()
                                    val buffer = ByteArray(8192)
                                    var total = 0
                                    while (true) {
                                        val count = stream.read(buffer)
                                        if (count < 0) break
                                        total = Math.addExact(total, count)
                                        require(total <= 25 * 1024 * 1024) { "Workbook exceeds the 25 MB import limit." }
                                        output.write(buffer, 0, count)
                                    }
                                    output.toByteArray()
                                }
                                XlsxCodec.import(bytes, displayName.substringBeforeLast('.', "Imported workbook"))
                            }
                            sheetsWorkbook = imported
                            showSheetsHome = false
                            isCreatingSheets = true
                        }
                        "read_docx", "edit_docx" -> {
                            val text = withContext(Dispatchers.IO) { readDocxText(context, uri) }
                            docxTitle = displayName
                            docxText = text
                            docxEditing = action == "edit_docx"
                        }
                        "edit_text" -> {
                            val bytes = withContext(Dispatchers.IO) {
                                val input = context.contentResolver.openInputStream(uri)
                                    ?: throw IllegalStateException("FORMA could not read this text file.")
                                input.use { stream ->
                                    val output = ByteArrayOutputStream()
                                    val buffer = ByteArray(8192)
                                    var total = 0
                                    while (true) {
                                        val count = stream.read(buffer)
                                        if (count < 0) break
                                        total = Math.addExact(total, count)
                                        require(total <= 1_048_576) { "This text file is larger than FORMA's 1 MB editor limit." }
                                        output.write(buffer, 0, count)
                                    }
                                    output.toByteArray()
                                }
                            }
                            noteTitle = displayName.substringBeforeLast('.', displayName)
                            noteBody = bytes.toString(Charsets.UTF_8)
                            noteUri = null
                            editorHeading = "Opened text file"
                            saveButtonLabel = "Save as"
                            isCreatingNote = true
                        }
                    }
                } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                    Log.w("FormaExternalOpen", "Selected file action failed: " + failure.javaClass.simpleName)
                    Toast.makeText(context, safeFormaFileError(failure, "FORMA could not open this file."), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    if (pendingExternalUri != null) {
        val name = pendingExternalName ?: "Selected file"
        val mime = pendingExternalMime.orEmpty()
        val isPdf = mime == "application/pdf" || name.endsWith(".pdf", true)
        val isDocx = mime == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" || name.endsWith(".docx", true)
        val actions = when {
            isPdf -> listOf("View PDF" to "view_pdf", "File Toolkit" to "file_toolkit")
            mime.startsWith("image/") || name.endsWith(".jpg", true) || name.endsWith(".jpeg", true) || name.endsWith(".png", true) ->
                listOf("View image" to "view_image")
            mime == "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" || name.endsWith(".xlsx", true) ->
                listOf("Edit workbook" to "edit_xlsx")
            isDocx -> listOf("Edit Word document" to "edit_docx", "Read Word document" to "read_docx")
            mime == "text/csv" || name.endsWith(".csv", true) -> listOf("Edit spreadsheet" to "edit_csv")
            else -> listOf("Edit text" to "edit_text")
        }
        val detail = when {
            isDocx -> "Choose Edit to change the extracted text and export a new DOCX copy. Original Word formatting and embedded objects are not retained."
            isPdf -> "View the document or open the PDF File Toolkit for export utilities."
            else -> "Choose an action to open this file in the appropriate FORMA workspace."
        }
        PremiumExternalFileDialog(
            fileName = name,
            fileType = name.substringAfterLast('.', "FILE").take(8),
            detail = detail,
            actions = actions,
            onAction = handleExternalFileAction,
            onDismiss = {
                pendingExternalUri = null
                pendingExternalName = null
                pendingExternalMime = null
            }
        )
    }

    val recoverRecentDocument: (String?) -> Unit = { failedUri ->
        failedUri?.let { value ->
            recentDocuments.firstOrNull { it.uri == value }?.let { document ->
                recentDocuments = RecentDocumentStore.remove(context, document)
            }
        }
        pdfUri = null
        imageUri = null
        csvUri = null
        Toast.makeText(
            context,
            "The document is no longer available. Select it again to restore access.",
            Toast.LENGTH_LONG
        ).show()
        if (ensureFileAccess()) {
            openDocument.launch(arrayOf("*/*"))
        }
    }

    if (showFileAccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showFileAccessDialog = false
                pendingFilesTabOpen = false
                fileAccessChoice = "denied"
                workspacePreferences.edit().putString("file_access_choice", "denied").apply()
            },
            title = { Text("Choose a folder for FORMA Files") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Android does not provide a general storage permission for ordinary file browsing. Choose a folder in the system picker to grant FORMA scoped access to that folder only.")
                    Text("FORMA will not receive unrestricted access to your device storage. You can remove this folder access later in Files settings.")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFileAccessDialog = false
                        isChoosingSafFolder = true
                        try {
                            chooseSafFolder.launch(null)
                        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                            isChoosingSafFolder = false
                            pendingFilesTabOpen = false
                            Log.w("FORMA_SAF", "Could not launch the folder picker: " + failure.javaClass.simpleName)
                            Toast.makeText(context, "The folder picker could not be opened. Try again.", Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Choose folder") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFileAccessDialog = false
                        pendingFilesTabOpen = false
                        fileAccessChoice = "denied"
                        workspacePreferences.edit().putString("file_access_choice", "denied").apply()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Not now") }
            },
        )
    }

    if (showDefaultOutputDirectoryPrompt) {
        AlertDialog(
            onDismissRequest = {
                showDefaultOutputDirectoryPrompt = false
                workspacePreferences.edit().apply {
                    if (defaultOutputDirectoryStored) putBoolean("default_output_directory_revoked_prompted", true)
                    else putBoolean("default_output_directory_prompted", true)
                }
                resumePendingCreateDocument()
            },
            title = { Text("Choose a default save folder?") },
            text = {
                Text(
                    "FORMA can remember a folder for new documents and exports. If you choose one, this save will continue in Android’s save picker with that folder selected when supported. If you skip or cancel, Android’s normal save picker opens. You still confirm each filename and save; existing files are not moved."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDefaultOutputDirectoryPrompt = false
                        workspacePreferences.edit().apply {
                            if (defaultOutputDirectoryStored) putBoolean("default_output_directory_revoked_prompted", true)
                            else putBoolean("default_output_directory_prompted", true)
                        }
                        launchDefaultOutputDirectoryPicker(defaultOutputDirectoryUri)
                    }
                ) { Text("Choose folder") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDefaultOutputDirectoryPrompt = false
                        workspacePreferences.edit().apply {
                            if (defaultOutputDirectoryStored) putBoolean("default_output_directory_revoked_prompted", true)
                            else putBoolean("default_output_directory_prompted", true)
                        }
                        resumePendingCreateDocument()
                    }
                ) { Text("Not now") }
            }
        )
    }

    val openSheets: () -> Unit = {
        showSheetsHome = true
    }

    val createSheetsWorkbook: (String?) -> Unit = { templateName ->
        val workbook = when (templateName) {
            "Monthly Budget" -> {
                val base = Workbook.blank("Monthly Budget")
                val sheet = base.activeSheet()
                    .withCell(org.forma.app.sheets.CellAddress(1, 1), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Category")))
                    .withCell(org.forma.app.sheets.CellAddress(1, 2), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Budget")))
                    .withCell(org.forma.app.sheets.CellAddress(1, 3), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Actual")))
                    .withCell(org.forma.app.sheets.CellAddress(1, 4), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Difference")))
                base.copy(sheets = listOf(sheet))
            }
            "Invoice" -> {
                val base = Workbook.blank("Invoice")
                val sheet = base.activeSheet()
                    .withCell(org.forma.app.sheets.CellAddress(1, 1), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("INVOICE")))
                    .withCell(org.forma.app.sheets.CellAddress(3, 1), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Description")))
                    .withCell(org.forma.app.sheets.CellAddress(3, 2), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Quantity")))
                    .withCell(org.forma.app.sheets.CellAddress(3, 3), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Unit price")))
                    .withCell(org.forma.app.sheets.CellAddress(3, 4), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Total")))
                base.copy(sheets = listOf(sheet))
            }
            "Schedule" -> {
                val base = Workbook.blank("Schedule")
                val sheet = base.activeSheet()
                    .withCell(org.forma.app.sheets.CellAddress(1, 1), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Task")))
                    .withCell(org.forma.app.sheets.CellAddress(1, 2), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Start")))
                    .withCell(org.forma.app.sheets.CellAddress(1, 3), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Due")))
                    .withCell(org.forma.app.sheets.CellAddress(1, 4), org.forma.app.sheets.CellRecord(org.forma.app.sheets.CellValue.Text("Status")))
                base.copy(sheets = listOf(sheet))
            }
            else -> Workbook.blank()
        }
        sheetsWorkbook = workbook
        showSheetsHome = false
        isCreatingSheets = true
    }

    val openRecentWorkbook: (RecentDocument) -> Unit = { document ->
        workspaceScope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    if (!RecentDocumentStore.hasReadAccess(context, document.uri)) {
                        throw SecurityException("FORMA no longer has permission to access this workbook. Select it again.")
                    }
                    val input = context.contentResolver.openInputStream(Uri.parse(document.uri))
                        ?: throw java.io.FileNotFoundException("Workbook could not be opened.")
                    input.use { stream ->
                        val output = ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val count = stream.read(buffer)
                            if (count < 0) break
                            total = Math.addExact(total, count)
                            require(total <= 25 * 1024 * 1024) { "Workbook exceeds the 25 MB import limit." }
                            output.write(buffer, 0, count)
                        }
                        output.toByteArray()
                    }
                }
                val imported = withContext(Dispatchers.Default) {
                    XlsxCodec.import(bytes, document.displayName.substringBeforeLast('.', document.displayName))
                }
                sheetsWorkbook = imported
                showSheetsHome = false
                isCreatingSheets = true
                recentDocuments = withContext(Dispatchers.IO) {
                    RecentDocumentStore.remember(context, Uri.parse(document.uri))
                }
            } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                Toast.makeText(context, "Workbook could not be safely opened: " +
                    safeFormaFileError(failure, "Unsupported workbook file."), Toast.LENGTH_LONG).show()
                recentDocuments = withContext(Dispatchers.IO) { RecentDocumentStore.load(context) }
            }
        }
    }

    val primaryDestination = resolveFormaPrimaryDestination(
        isResearchOnlineOpen = isResearchOnlineOpen,
        isFormaAiOpen = isFormaAiOpen
    )
    val destinationKey = when {
        primaryDestination == FormaPrimaryDestination.RESEARCH_ONLINE -> "research-online"
        showSheetsHome -> "sheets-home"
        isCreatingSheets -> "sheets-editor"
        primaryDestination == FormaPrimaryDestination.AI_HOME -> "forma-ai-home"
        isStudyStudioOpen -> "study-studio"
        activeToolName != null -> "document-tool:$activeToolName"
        pdfUri != null -> "pdf-reader"
        imageUri != null -> "image-viewer"
        csvUri != null -> "csv-editor"
        isCreatingPresentation -> "presentation-editor"
        docxText != null && docxEditing -> "docx-editor"
        docxText != null -> "docx-preview"
        showDocsTutorial -> "docs-tutorial"
        isCreatingNote -> "text-note-editor"
        galleryOpen -> "gallery"
        else -> "workspace:${selectedTab.name}"
    }
    val destinationTransition = rememberFormaDestinationTransition(destinationKey)

    val isViewingExternalDocument = pdfUri != null || imageUri != null || docxText != null || csvUri != null || isCreatingNote
    val navVisible = primaryDestination == null && !isStudyStudioOpen && activeToolName == null && !isCreatingSheets && !isCreatingPresentation && !showSheetsHome && !galleryOpen && !isViewingExternalDocument && !isImeVisible && !(selectedTab == WorkspaceTab.SCAN && isScanCapturing)

    val requestDefaultOutputDirectory: FormaDefaultOutputPromptRequest = { continuation ->
        if (!defaultOutputDirectoryLoaded) {
            Toast.makeText(context, "FORMA is still restoring the saved folder setting. This save will use Android's normal picker.", Toast.LENGTH_SHORT).show()
            false
        } else if (pendingDefaultOutputContinuation != null) {
            Toast.makeText(context, "Finish the current save-location choice before starting another export.", Toast.LENGTH_SHORT).show()
            true
        } else if (
            shouldPromptForDefaultOutputDirectory(
                defaultOutputDirectoryLoaded,
                defaultOutputDirectoryUri != null,
                defaultOutputDirectoryStored,
                defaultOutputDirectoryReferenceIdentifiable,
                workspacePreferences.getBoolean("default_output_directory_prompted", false),
                workspacePreferences.getBoolean("default_output_directory_revoked_prompted", false)
            )
        ) {
            pendingDefaultOutputContinuation = continuation
            showDefaultOutputDirectoryPrompt = true
            true
        } else {
            false
        }
    }

    CompositionLocalProvider(
        LocalFormaDefaultOutputDirectory provides defaultOutputDirectoryUri,
        LocalFormaRequestDefaultOutputDirectory provides requestDefaultOutputDirectory
    ) {
    Scaffold(
        topBar = {
            if (primaryDestination == null && !isStudyStudioOpen && !isCreatingSheets && !isCreatingPresentation && !showSheetsHome && activeToolName == null && selectedTab != WorkspaceTab.SCAN) {
                if (selectedTab == WorkspaceTab.HOME || selectedTab == WorkspaceTab.FILES) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        OutlinedTextField(
                            value = fileSearchQuery,
                            onValueChange = { value ->
                                if (!isSearchClearing) fileSearchQuery = value.take(120)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .onFocusChanged { searchFocused = it.isFocused },
                            enabled = true,
                            readOnly = isSearchClearing,
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = searchTextAlpha)
                            ),
                            placeholder = {
                                FormaSearchPlaceholder(
                                    text = if (selectedTab == WorkspaceTab.HOME) {
                                        "Search recent files and actions"
                                    } else {
                                        "Search recent files"
                                    },
                                    animate = !searchFocused && fileSearchQuery.isBlank()
                                )
                            },
                            leadingIcon = {
                                FormaSvgIcon("search", "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                            trailingIcon = if (fileSearchQuery.isNotEmpty()) {
                                {
                                    AnimatedVisibility(
                                        visible = !isSearchClearing,
                                        enter = if (motionEnabled) {
                                            fadeIn(animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS)) +
                                                scaleIn(initialScale = 0.88f, animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS))
                                        } else {
                                            androidx.compose.animation.EnterTransition.None
                                        },
                                        exit = if (motionEnabled) {
                                            fadeOut(animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS)) +
                                                scaleOut(targetScale = 0.88f, animationSpec = tween(FormaMotionPolicy.MICRO_DURATION_MS))
                                        } else {
                                            ExitTransition.None
                                        }
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (!isSearchClearing) {
                                                    isSearchClearing = true
                                                    workspaceScope.launch {
                                                        delay(FormaMotion.SEARCH_CLEAR_DURATION_MS.toLong())
                                                        fileSearchQuery = ""
                                                        delay(FormaMotion.SEARCH_RESET_DELAY_MS.toLong())
                                                        isSearchClearing = false
                                                    }
                                                }
                                            },
                                            modifier = Modifier.semantics {
                                                contentDescription = "Clear search"
                                            }
                                        ) {
                                            Text(
                                                "×",
                                                fontSize = 24.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                null
                            }
                        )
                    }
                } else {
                    CenterAlignedTopAppBar(
                        title = { Text("FORMA", style = MaterialTheme.typography.titleLarge) }
                    )
                }
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = navVisible,
                enter = if (motionEnabled) {
                    fadeIn(animationSpec = tween(FormaMotionPolicy.STANDARD_DURATION_MS)) +
                        slideInVertically(animationSpec = tween(FormaMotionPolicy.STANDARD_DURATION_MS)) { height -> height / 3 }
                } else {
                    androidx.compose.animation.EnterTransition.None
                },
                exit = if (!motionEnabled || isImeVisible) {
                    ExitTransition.None
                } else {
                    fadeOut(animationSpec = tween(FormaMotionPolicy.SHORT_DURATION_MS)) +
                        slideOutVertically(animationSpec = tween(FormaMotionPolicy.SHORT_DURATION_MS)) { height -> height / 3 }
                }
            ) {
                AnimatedContent(
                    targetState = selectedTab == WorkspaceTab.SCAN,
                    transitionSpec = {
                        if (!motionEnabled) {
                            androidx.compose.animation.EnterTransition.None togetherWith ExitTransition.None
                        } else if (targetState) {
                            (fadeIn(tween(FormaMotionPolicy.STANDARD_DURATION_MS)) +
                                slideInVertically(tween(FormaMotionPolicy.STANDARD_DURATION_MS)) { height -> height / 3 }) togetherWith
                                (fadeOut(tween(FormaMotionPolicy.SHORT_DURATION_MS)) +
                                    slideOutVertically(tween(FormaMotionPolicy.SHORT_DURATION_MS)) { height -> -height / 3 })
                        } else {
                            (fadeIn(tween(FormaMotionPolicy.STANDARD_DURATION_MS)) +
                                slideInVertically(tween(FormaMotionPolicy.STANDARD_DURATION_MS)) { height -> -height / 3 }) togetherWith
                                (fadeOut(tween(FormaMotionPolicy.SHORT_DURATION_MS)) +
                                    slideOutVertically(tween(FormaMotionPolicy.SHORT_DURATION_MS)) { height -> height / 3 })
                        }
                    },
                    label = "primary-secondary-navigation-transition"
                ) { isScanNavigation ->
                    if (isScanNavigation) {
                        ScanStudioBottomBar(
                            selectedSection = scanStudioSection,
                            onBack = { selectedTab = WorkspaceTab.HOME },
                            onLibrary = { scanStudioSection = ScanStudioSection.LIBRARY },
                            onToolkit = { scanStudioSection = ScanStudioSection.TOOLKIT },
                            onQuickScan = { isScanCapturing = true }
                        )
                    } else {
                        val navShape = RoundedCornerShape(percent = 50)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(top = 4.dp, bottom = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .shadow(18.dp, navShape)
                                    .clip(navShape)
                                    .background(
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.surface.copy(alpha = 0.48f),
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
                                            )
                                        ),
                                        navShape
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                                        shape = navShape
                                    )
                            ) {
                                val tabCount = WorkspaceTab.entries.size
                                val slotWidth = maxWidth / tabCount
                                val selectedIndex = WorkspaceTab.entries.indexOf(selectedTab)
                                val selectedPillWidth = (slotWidth - 4.dp).coerceAtLeast(40.dp)
                                val motionEnabled = rememberFormaMotionEnabled()
                                val pillOffset by animateDpAsState(
                                    targetValue = slotWidth * selectedIndex + (slotWidth - selectedPillWidth) / 2,
                                    animationSpec = if (motionEnabled) {
                                        spring(
                                            dampingRatio = 0.78f,
                                            stiffness = 420f
                                        )
                                    } else {
                                        tween(durationMillis = 0)
                                    },
                                    label = "navigation-selection-glide"
                                )
                                Box(
                                    modifier = Modifier
                                        .offset(x = pillOffset, y = 4.dp)
                                        .size(width = selectedPillWidth, height = 56.dp)
                                        .background(Color.White, CircleShape)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(64.dp),
                                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    WorkspaceTab.entries.forEach { tab ->
                                        val isSelected = selectedTab == tab
                                        val pressState = rememberFormaPressState()
                                        val selectionScale by animateFloatAsState(
                                            targetValue = if (isSelected) 1f else 0.96f,
                                            animationSpec = if (motionEnabled) {
                                                spring(
                                                    dampingRatio = 0.76f,
                                                    stiffness = 520f
                                                )
                                            } else {
                                                tween(durationMillis = 0)
                                            },
                                            label = "navigation-item-scale"
                                        )
                                        val iconTint by animateColorAsState(
                                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            animationSpec = tween(
                                                durationMillis = if (motionEnabled) FormaMotionPolicy.SHORT_DURATION_MS else 0
                                            ),
                                            label = "navigation-icon-tint"
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f).fillMaxSize()
                                                .scale(pressState.scale * selectionScale)
                                                .clickable(
                                                    interactionSource = pressState.interactionSource,
                                                    indication = LocalIndication.current
                                                ) {
                                                    if (tab == WorkspaceTab.FILES) {
                                                        // Wait for persisted SAF grants to restore before
                                                        // deciding whether the user needs the folder picker.
                                                        pendingFilesTabOpen = true
                                                    } else {
                                                        pendingFilesTabOpen = false
                                                        selectedTab = tab
                                                    }
                                                }
                                                .padding(horizontal = 4.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier.size(24.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                FormaSvgIcon(
                                                    assetName = tab.iconAsset,
                                                    contentDescription = tab.label,
                                                    modifier = Modifier.size(20.dp),
                                                    tint = iconTint
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize().then(
                if (isCreatingPresentation) Modifier.padding(padding) else Modifier
            )
        ) {
            Box(Modifier.fillMaxSize().then(destinationTransition)) {
        if (showSheetsHome) {
            FormaSheetsHomeScreen(
                recentWorkbooks = recentDocuments.filter { it.displayName.endsWith(".xlsx", ignoreCase = true) },
                recoverableDraftAvailable = recoverableWorkbookDraft != null,
                onRecoverDraft = {
                    val draft = recoverableWorkbookDraft
                    if (draft != null) {
                        workspaceScope.launch {
                            try {
                                val restored = withContext(Dispatchers.Default) {
                                    XlsxCodec.import(draft.bytes, "Recovered workbook", draft.workbookId)
                                }
                                sheetsWorkbook = restored
                                showSheetsHome = false
                                isCreatingSheets = true
                            } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                                Toast.makeText(
                                    context,
                                    "Encrypted workbook recovery failed. The recovery copy was retained. " +
                                        safeFormaFileError(failure, "Unsupported workbook data."),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                },
                onDiscardRecovery = {
                    val draft = recoverableWorkbookDraft
                    if (draft != null) {
                        workspaceScope.launch {
                            val cleared = withContext(Dispatchers.IO) {
                                WorkbookDraftStore.clear(context, draft.workbookId)
                            }
                            if (cleared) {
                                recoverableWorkbookDraft = null
                                Toast.makeText(context, "Encrypted recovery copy discarded.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Recovery copy could not be discarded. Try again.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                onClose = { showSheetsHome = false },
                onCreateBlank = { createSheetsWorkbook(null) },
                onOpen = { if (ensureFileAccess()) openDocument.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/octet-stream")) },
                onOpenRecent = { document -> if (ensureFileAccess()) openRecentWorkbook(document) },
                onCreateTemplate = { template -> createSheetsWorkbook(template) }
            )
        } else if (isCreatingSheets) {
            FormaSheetsScreen(
                initialWorkbook = sheetsWorkbook ?: Workbook.blank(),
                onClose = { isCreatingSheets = false; sheetsWorkbook = null; showSheetsHome = true },
                onOpen = { if (ensureFileAccess()) openDocument.launch(arrayOf(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/octet-stream"
                )) },
                onSave = { workbook ->
                    workspaceScope.launch {
                        if (!ensureFileAccess()) return@launch
                        try {
                            val bytes = withContext(Dispatchers.IO) { XlsxCodec.export(workbook) }
                            pendingXlsxBytes = bytes
                            pendingWorkbookId = workbook.id
                            launchFormaCreateDocument(saveXlsx, FormaCreateDocumentRequest("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", workbook.name.take(200).ifBlank { "FORMA-Workbook" } + ".xlsx", defaultOutputDirectoryUri), defaultOutputDirectoryUri, requestDefaultOutputDirectory)
                        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                            Toast.makeText(context, "Workbook export failed: " +
                                safeFormaFileError(failure, "Unsupported workbook content."), Toast.LENGTH_LONG).show()
                        }
                    }
                }
            )
        } else if (primaryDestination == FormaPrimaryDestination.RESEARCH_ONLINE) {
            ResearchOnlineScreen(
                pendingShare = externalResearchShare,
                onShareHandled = onExternalResearchShareHandled,
                onOpenSearchApp = { query ->
                    try {
                        val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                            putExtra(android.app.SearchManager.QUERY, query)
                        }
                        context.startActivity(Intent.createChooser(searchIntent, "Choose a search app"))
                        true
                    } catch (_: ActivityNotFoundException) {
                        false
                    } catch (_: SecurityException) {
                        false
                    }
                },
                onClose = { isResearchOnlineOpen = false }
            )
        } else if (primaryDestination == FormaPrimaryDestination.AI_HOME) {
            FormaAiHomeScreen(onClose = { isFormaAiOpen = false })
        } else if (isStudyStudioOpen) {
            StudyStudioScreen(onClose = { isStudyStudioOpen = false })
        } else if (activeToolName != null) {
            FormaDocumentToolScreen(
                tool = FormaDocumentTool.valueOf(activeToolName!!),
                onClose = { activeToolName = null },
                onSaved = { recentDocuments = RecentDocumentStore.load(context) }
            )
        } else if (pdfUri != null) {
            DocumentStudioPdfReader(
                uri = Uri.parse(pdfUri),
                modifier = Modifier.padding(top = padding.calculateTopPadding()),
                onClose = { pdfUri = null; openPdfToolkitOnLaunch = false },
                openToolkitOnLaunch = openPdfToolkitOnLaunch,
                onReselect = { recoverRecentDocument(pdfUri) }
            )
        } else if (imageUri != null) {
            ImageViewerScreen(
                uri = Uri.parse(imageUri),
                modifier = Modifier.padding(top = padding.calculateTopPadding()),
                onClose = { imageUri = null },
                onReselect = { recoverRecentDocument(imageUri) }
            )
        } else if (csvUri != null) {
            CsvEditorScreen(
                uri = Uri.parse(csvUri),
                onClose = { csvUri = null },
                onSave = { content ->
                    pendingCsvContent = content
                    val defaultName = if (csvUri?.startsWith("content://org.forma.app.sheets/") == true) {
                        "FORMA-Sheet.csv"
                    } else {
                        "FORMA-table.csv"
                    }
                    if (ensureFileAccess()) launchFormaCreateDocument(saveCsv, FormaCreateDocumentRequest("text/csv", defaultName, defaultOutputDirectoryUri), defaultOutputDirectoryUri, requestDefaultOutputDirectory)
                },
                onReselect = { recoverRecentDocument(csvUri) },
                onDiscard = {
                    csvUri?.let { documentUri -> EditorDraftStore.clearCsvAsync(context, documentUri) } ?: false
                }
            )
        } else if (isCreatingPresentation) {
            PresentationEditorScreen(
                onClose = { isCreatingPresentation = false },
                onSave = { content ->
                    pendingPresentationContent = content
                    if (ensureFileAccess()) launchFormaCreateDocument(savePresentation, FormaCreateDocumentRequest("text/markdown", "FORMA-presentation.md", defaultOutputDirectoryUri), defaultOutputDirectoryUri, requestDefaultOutputDirectory)
                }
            )
        } else if (docxText != null) {
            val docxMotionEnabled = rememberFormaMotionEnabled()
            AnimatedContent(
                targetState = docxEditing,
                transitionSpec = {
                    if (docxMotionEnabled) {
                        fadeIn(tween(FormaMotionPolicy.SHORT_DURATION_MS)) +
                            slideInHorizontally(tween(FormaMotionPolicy.SHORT_DURATION_MS)) { it / 12 } togetherWith
                            fadeOut(tween(FormaMotionPolicy.MICRO_DURATION_MS))
                    } else {
                        androidx.compose.animation.EnterTransition.None togetherWith
                            androidx.compose.animation.ExitTransition.None
                    }
                },
                label = "docx-preview-editor-transition"
            ) { editing ->
            if (editing) {
                DocxEditorScreen(
                    title = docxTitle ?: "Word document",
                    modifier = Modifier.padding(top = padding.calculateTopPadding()),
                    text = docxText.orEmpty(),
                    saveStatus = docxSaveStatus,
                    onTextChange = { docxText = it },
                    onSave = {
                        if (!ensureFileAccess()) return@DocxEditorScreen
                        try {
                            docxSaveStatus = "Preparing Word copy…"
                            pendingDocxBytes = createDocxFromPlainText(docxText.orEmpty())
                            val baseName = (docxTitle ?: "Document").substringBeforeLast('.', "Document")
                                .take(120).ifBlank { "Document" }
                            launchFormaCreateDocument(saveDocx, FormaCreateDocumentRequest("application/vnd.openxmlformats-officedocument.wordprocessingml.document", "$baseName-edited.docx", defaultOutputDirectoryUri), defaultOutputDirectoryUri, requestDefaultOutputDirectory)
                        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                            Toast.makeText(context, safeFormaFileError(failure, "FORMA could not prepare this Word copy."), Toast.LENGTH_LONG).show()
                        }
                    },
                    onClose = { docxText = null; docxTitle = null; docxEditing = false }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize()
                        .padding(top = padding.calculateTopPadding())
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Word document", style = MaterialTheme.typography.titleLarge)
                        Row {
                            TextButton(onClick = { docxEditing = true }) { Text("Edit") }
                            TextButton(onClick = { docxText = null; docxTitle = null }) { Text("Close") }
                        }
                    }
                    Text(docxTitle ?: "DOCX file", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Read-only preview. Text and paragraph breaks are extracted locally. Original Word layout, tables, images, charts, and advanced formatting may not be preserved.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Text(
                            docxText.orEmpty(),
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            }
        } else if (showDocsTutorial) {
            DocsTutorialScreen(modifier = Modifier.padding(top = padding.calculateTopPadding()), onClose = { showDocsTutorial = false })
        } else if (isCreatingNote) {
            TextNoteEditor(
                modifier = Modifier.padding(top = padding.calculateTopPadding()),
                heading = editorHeading,
                saveLabel = saveButtonLabel,
                title = noteTitle,
                body = noteBody,
                onTitleChange = { noteTitle = it },
                onBodyChange = { noteBody = it },
                saveStatus = textNoteSaveStatus,
                onSave = {
                    val existingUri = noteUri
                    if (existingUri == null) {
                        textNoteSaveStatus = "Choose a location to save the text note."
                        val baseName = noteTitle.trim().ifBlank { "Untitled note" }
                        val fileName = if (baseName.endsWith(".txt", ignoreCase = true)) baseName else "$baseName.txt"
                        if (ensureFileAccess()) launchFormaCreateDocument(saveNoteAs, FormaCreateDocumentRequest("text/plain", fileName, defaultOutputDirectoryUri), defaultOutputDirectoryUri, requestDefaultOutputDirectory)
                    } else if (ensureFileAccess()) {
                        textNoteSaveStatus = "Saving text note…"
                        val content = noteBody
                        workspaceScope.launch {
                            try {
                                val updated = withContext(Dispatchers.IO) {
                                    val uri = Uri.parse(existingUri)
                                    val output = context.contentResolver.openOutputStream(uri, "wt")
                                        ?: throw IllegalStateException("The original file could not be opened for saving.")
                                    output.bufferedWriter(Charsets.UTF_8).use { it.write(content) }
                                    val savedDocuments = RecentDocumentStore.remember(context, uri)
                                    TextDraftStore.clear(context)
                                    savedDocuments
                                }
                                recentDocuments = updated
                                textNoteSaveStatus = "Text note saved."
                                Toast.makeText(context, "Changes saved.", Toast.LENGTH_SHORT).show()
                                isCreatingNote = false
                            } catch (failure: Exception) {
                                rethrowIfFormaCancellation(failure)
                                textNoteSaveStatus = "Couldn't save changes. Your draft is safe. ${safeFormaFileError(failure, "Please try Save as.")}"
                                Toast.makeText(context, textNoteSaveStatus, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                onSaveAs = {
                    textNoteSaveStatus = "Choose a location to save the text note."
                    val baseName = noteTitle.trim().ifBlank { "Untitled note" }
                    val fileName = if (baseName.endsWith(".txt", ignoreCase = true)) baseName else "$baseName.txt"
                    if (ensureFileAccess()) launchFormaCreateDocument(saveNoteAs, FormaCreateDocumentRequest("text/plain", fileName, defaultOutputDirectoryUri), defaultOutputDirectoryUri, requestDefaultOutputDirectory)
                },
                onDiscard = {
                    TextDraftStore.clear(context)
                    isCreatingNote = false
                }
            )
        } else if (galleryOpen) {
            FormaGalleryScreen(
                modifier = Modifier.padding(
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding()
                ),
                access = formaMediaAccess(context),
                hasVideoAccess = formaHasVideoAccess(context),
                permissionRefresh = mediaPermissionRefresh,
                onRequestAccess = { galleryPermission.launch(formaMediaPermissionNames()) },
                onRequestVideoAccess = { galleryPermission.launch(formaVideoPermissionNames()) },
                onOpen = { item ->
                    if (item.mimeType.startsWith("image/")) {
                        imageUri = item.uri.toString()
                        galleryOpen = false
                    } else {
                        try {
                            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(item.uri, item.mimeType)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(viewIntent, "Open video with"))
                        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                            Toast.makeText(context, "No installed app can play this video.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onImport = { selected ->
                    try {
                        selected.forEach { item ->
                            RecentDocumentStore.rememberMedia(context, item.uri, item.displayName)
                        }
                        recentDocuments = RecentDocumentStore.load(context)
                        val storedCount = selected.count { item ->
                            recentDocuments.any { document -> document.uri == item.uri.toString() }
                        }
                        if (storedCount == selected.size) {
                            galleryOpen = false
                            Toast.makeText(context, "$storedCount media item(s) added to Files.", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Only $storedCount of ${selected.size} media item(s) could be saved to the library. Check secure storage and gallery access.", Toast.LENGTH_LONG).show()
                        }
                    } catch (_: Exception) {
                        Toast.makeText(context, "Could not add selected media. Check secure storage and gallery permission, then try again.", Toast.LENGTH_LONG).show()
                    }
                },
                onClose = { galleryOpen = false }
            )
        } else when (selectedTab) {
            WorkspaceTab.HOME -> FormaHomeContent(
                modifier = Modifier.padding(top = padding.calculateTopPadding()),
                recentDocuments = recentDocuments,
                starredDocuments = starredDocumentUris,
                onToggleStar = { document -> starredDocumentUris = RecentDocumentStore.setStarred(context, document.uri, document.uri !in starredDocumentUris) },
                searchQuery = fileSearchQuery,
                onOpenDocument = { if (ensureFileAccess()) openDocument.launch(arrayOf("*/*")) },
                onCreateNote = {
                    noteTitle = "Untitled note"
                    noteBody = ""
                    noteUri = null
                    editorHeading = "New text note"
                    saveButtonLabel = "Save note"
                    isCreatingNote = true
                },
                onCreatePresentation = { isCreatingPresentation = true },
                onOpenRecent = { document -> if (ensureFileAccess()) openRecentDocument(document) },
                onToolSelected = { if (ensureFileAccess()) activeToolName = it.name },
                onScan = { selectedTab = WorkspaceTab.SCAN },
                onShareDocument = { if (ensureFileAccess()) shareDocument.launch(arrayOf("*/*")) },
                onOpenDiscover = { selectedTab = WorkspaceTab.CREATE },
                onOpenStudyStudio = { isStudyStudioOpen = true },
                onOpenResearchOnline = { isResearchOnlineOpen = true },
                onOpenFormaAi = { isFormaAiOpen = true }
            )
            WorkspaceTab.SCAN -> FormaScanScreen(
                modifier = Modifier.padding(top = padding.calculateTopPadding()),
                onSaved = { recentDocuments = RecentDocumentStore.load(context) },
                recentDocuments = recentDocuments,
                onOpenRecent = { document -> if (ensureFileAccess()) openRecentDocument(document) },
                onToolSelected = { if (ensureFileAccess()) activeToolName = it.name },
                onOpenStudyStudio = { isStudyStudioOpen = true },
                selectedSection = scanStudioSection,
                onSectionSelected = { scanStudioSection = it },
                isCapturing = isScanCapturing,
                onCaptureChanged = { isScanCapturing = it }
            )
            WorkspaceTab.CREATE -> CreateContent(
                modifier = Modifier.padding(top = padding.calculateTopPadding()),
                onCreateNote = {
                    noteTitle = "Untitled note"
                    noteBody = ""
                    noteUri = null
                    editorHeading = "New text note"
                    saveButtonLabel = "Save note"
                    isCreatingNote = true
                },
                onCreateTemplate = { templateName ->
                    val template = FormaDocumentTemplates.find(templateName)
                    if (template == null) {
                        Toast.makeText(context, "This template is not available.", Toast.LENGTH_SHORT).show()
                    } else if (template.opensPresentation) {
                        isCreatingPresentation = true
                    } else {
                        noteTitle = template.title
                        noteBody = template.body
                        noteUri = null
                        editorHeading = template.heading
                        saveButtonLabel = "Save document"
                        isCreatingNote = true
                    }
                },
                onCreatePresentation = { isCreatingPresentation = true },
                onOpenDocument = { if (ensureFileAccess()) openDocument.launch(arrayOf("*/*")) },
                onOpenDocsTutorial = { showDocsTutorial = true },
                onToolSelected = { if (ensureFileAccess()) activeToolName = it.name },
                onScan = { selectedTab = WorkspaceTab.SCAN },
                onShareDocument = { if (ensureFileAccess()) shareDocument.launch(arrayOf("*/*")) },
                onCreateSheets = openSheets
            )
            WorkspaceTab.FILES -> FormaFilesScreen(
                modifier = Modifier.padding(top = padding.calculateTopPadding()),
                recentDocuments = recentDocuments,
                starredDocuments = starredDocumentUris,
                collections = formaCollections,
                onToggleStar = { document -> starredDocumentUris = RecentDocumentStore.setStarred(context, document.uri, document.uri !in starredDocumentUris) },
                onCreateCollection = { name ->
                    val updated = FormaCollectionStore.create(context, name)
                    if (updated.size > formaCollections.size) {
                        formaCollections = updated
                    } else {
                        Toast.makeText(context, "The collection could not be saved. Check secure storage and the collection name.", Toast.LENGTH_LONG).show()
                    }
                },
                onRenameCollection = { id, name ->
                    val updated = FormaCollectionStore.rename(context, id, name)
                    if (updated != formaCollections) formaCollections = updated
                    else Toast.makeText(context, "The collection name was not changed. Check the name and secure storage.", Toast.LENGTH_LONG).show()
                },
                onDeleteCollection = { id ->
                    val removedUris = formaCollections.firstOrNull { it.id == id }?.documentUris.orEmpty()
                    val updated = FormaCollectionStore.delete(context, id)
                    if (updated != formaCollections) {
                        formaCollections = updated
                        workspaceScope.launch(Dispatchers.IO) {
                            removedUris.forEach { SafTreeStore.releaseTreeGrantIfUnused(context, Uri.parse(it)) }
                        }
                    } else {
                        Toast.makeText(context, "The collection could not be deleted. Check secure storage.", Toast.LENGTH_LONG).show()
                    }
                },
                onAddDocumentToCollection = { id, uri, displayName ->
                    if (!RecentDocumentStore.hasReadAccess(context, uri)) {
                        Toast.makeText(context, "This file is no longer accessible. Select it again before organizing it.", Toast.LENGTH_LONG).show()
                    } else {
                        val existingCollection = formaCollections.firstOrNull { it.id == id }
                        if (existingCollection != null && uri in existingCollection.documentUris) {
                            Toast.makeText(context, "This file is already in that collection.", Toast.LENGTH_SHORT).show()
                        } else {
                            val updated = FormaCollectionStore.addDocument(context, id, uri, displayName)
                            if (updated != formaCollections) formaCollections = updated
                            else Toast.makeText(context, "The file could not be added. The collection may be full or secure storage unavailable.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onRemoveDocumentFromCollection = { id, uri ->
                    val updated = FormaCollectionStore.removeDocument(context, id, uri)
                    if (updated != formaCollections) {
                        formaCollections = updated
                        workspaceScope.launch(Dispatchers.IO) {
                            SafTreeStore.releaseTreeGrantIfUnused(context, Uri.parse(uri))
                        }
                    } else {
                        Toast.makeText(context, "The file could not be removed from this collection.", Toast.LENGTH_LONG).show()
                    }
                },
                onSetCollectionDocuments = { id, documents ->
                    val existingUris = formaCollections.firstOrNull { it.id == id }?.documentUris.orEmpty()
                    val newlyAddedUris = documents.keys - existingUris
                    if (documents.size > 500 || newlyAddedUris.any { !RecentDocumentStore.hasReadAccess(context, it) }) {
                        Toast.makeText(context, "One or more newly selected files are no longer accessible. Refresh the library and try again.", Toast.LENGTH_LONG).show()
                    } else {
                        val removedUris = existingUris - documents.keys
                        val updated = FormaCollectionStore.setDocuments(context, id, documents)
                        if (updated != formaCollections) {
                            formaCollections = updated
                            workspaceScope.launch(Dispatchers.IO) {
                                removedUris.forEach { SafTreeStore.releaseTreeGrantIfUnused(context, Uri.parse(it)) }
                            }
                        } else {
                            Toast.makeText(context, "The collection could not be updated. Check secure storage and available capacity.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                searchQuery = fileSearchQuery,
                onSearchQueryChange = { fileSearchQuery = it },
                recentFilesGrid = recentFilesGrid,
                recentFilesExpanded = recentFilesExpanded,
                onRecentFilesGridChange = { selected ->
                    recentFilesGrid = selected
                    workspacePreferences.edit().putBoolean("recent_files_grid", selected).apply()
                },
                onRecentFilesExpandedChange = { expanded ->
                    recentFilesExpanded = expanded
                    workspacePreferences.edit().putBoolean("recent_files_expanded", expanded).apply()
                },
                onImportDocuments = {
                    filesImportStatus = null
                    if (!safTreeLoaded) {
                        Toast.makeText(
                            context,
                            "FORMA is restoring file access. Try again in a moment.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        // The first SAF picker grants read access to each source. A second save picker
                        // asks for the destination; FORMA copies the source and never moves it.
                        try {
                            importDocuments.launch(arrayOf("*/*"))
                        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                            logFormaFileFailure("FORMA_FILES", "Open document picker", failure)
                            val importError = safeFormaFileError(
                                failure,
                                "FORMA could not open the Android file picker. Try again."
                            )
                            filesImportStatus = importError
                            Toast.makeText(context, importError, Toast.LENGTH_LONG).show()
                        }
                    }
                },
                importStatus = filesImportStatus,
                hasAllFilesAccess = formaHasAllFilesAccess(context),
                onOpenStorageFile = { file ->
                    if (formaHasAllFilesAccess(context)) {
                        openSharedStorageFile(context, file)
                    } else {
                        Toast.makeText(
                            context,
                            "Device Storage browsing requires the optional All files access setting. You can still use the scoped FORMA folder and Android file picker.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                onOpenGallery = { if (ensureFileAccess()) galleryOpen = true }, 
                onCreateNote = {
                    noteTitle = "Untitled note"
                    noteBody = ""
                    noteUri = null
                    editorHeading = "New text note"
                    saveButtonLabel = "Save note"
                    isCreatingNote = true
                },
                onOpenRecent = { document -> if (ensureFileAccess()) openRecentDocument(document) },
                onShareDocument = { document ->
                    if (ensureFileAccess()) {
                        workspaceScope.launch {
                            try {
                                val mimeType = runInterruptible(Dispatchers.IO) {
                                    if (!RecentDocumentStore.hasReadAccess(context, document.uri)) {
                                        throw SecurityException("FORMA no longer has permission to share this file.")
                                    }
                                    context.contentResolver.getType(Uri.parse(document.uri)) ?: "*/*"
                                }
                                shareRecentDocument(context, document, mimeType)
                            } catch (failure: Exception) {
                                rethrowIfFormaCancellation(failure)
                                Toast.makeText(
                                    context,
                                    safeFormaFileError(failure, "FORMA could not share this file."),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                },
                onRemoveRecent = { document ->
                    recentDocuments = RecentDocumentStore.remove(context, document)
                    formaCollections.forEach { collection ->
                        formaCollections = FormaCollectionStore.removeDocument(context, collection.id, document.uri)
                    }
                    workspaceScope.launch(Dispatchers.IO) {
                        SafTreeStore.releaseTreeGrantIfUnused(context, Uri.parse(document.uri))
                    }
                },
                isSafTreeLoaded = safTreeLoaded,
                selectedSafTreeUri = selectedSafTreeUri,
                onChooseSafFolder = { chooseSafFolder.launch(null) },
                onRemoveSafFolder = {
                    workspaceScope.launch {
                        val cleared = withContext(Dispatchers.IO) { SafTreeStore.clear(context) }
                        if (cleared) {
                            selectedSafTreeUri = null
                            Toast.makeText(context, "Selected folder removed.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(
                                context,
                                "FORMA could not safely remove this folder reference. Secure storage was left intact.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                onOpenSafFile = { uri, displayName, _ ->
                    if (ensureFileAccess()) {
                        workspaceScope.launch {
                            try {
                                val updated = withContext(Dispatchers.IO) {
                                    RecentDocumentStore.rememberRestored(context, uri, displayName)
                                }
                                recentDocuments = updated
                                openRecentDocument(RecentDocument(uri.toString(), displayName))
                            } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                                Toast.makeText(
                                    context,
                                    safeFormaFileError(failure, "FORMA could not open this folder item."),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }
            )
            WorkspaceTab.SETTINGS -> SettingsContent(
                modifier = Modifier.padding(top = padding.calculateTopPadding()),
                themeMode = themeMode,
                fontScale = fontScale,
                onFontScaleChange = onFontScaleChange,
                onThemeModeChange = onThemeModeChange,
                onOpenHelp = { showDocsTutorial = true },
                fileAccessChoice = fileAccessChoice,
                fileAccessRefresh = fileAccessRefresh,
                onRequestAllFilesAccess = {
                    if (android.os.Build.VERSION.SDK_INT >= 30) {
                        try {
                            context.startActivity(Intent(
                                AndroidSettings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                Uri.parse("package:" + context.packageName)
                            ))
                        } catch (_: Exception) {
                            Toast.makeText(context, "Android file-access settings could not be opened.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onSelectFiles = {
                    filesImportStatus = null
                    if (!safTreeLoaded) {
                        Toast.makeText(
                            context,
                            "FORMA is restoring file access. Try again in a moment.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        // The first SAF picker grants read access to each source. A second save picker
                        // asks for the destination; FORMA copies the source and never moves it.
                        try {
                            importDocuments.launch(arrayOf("*/*"))
                        } catch (failure: Exception) {
            rethrowIfFormaCancellation(failure)
                            logFormaFileFailure("FORMA_FILES", "Open document picker", failure)
                            val importError = safeFormaFileError(
                                failure,
                                "FORMA could not open the Android file picker. Try again."
                            )
                            filesImportStatus = importError
                            Toast.makeText(context, importError, Toast.LENGTH_LONG).show()
                        }
                    }
                },
                defaultOutputDirectoryConfigured = defaultOutputDirectoryUri != null,
                defaultOutputDirectoryStored = defaultOutputDirectoryStored,
                defaultOutputDirectoryReferenceIdentifiable = defaultOutputDirectoryReferenceIdentifiable,
                onChooseDefaultOutputDirectory = { launchDefaultOutputDirectoryPicker(defaultOutputDirectoryUri) },
                onClearDefaultOutputDirectory = {
                    workspaceScope.launch {
                        val cleared = withContext(Dispatchers.IO) {
                            DefaultOutputDirectoryStore.clear(context)
                        }
                        if (cleared) {
                            defaultOutputDirectoryUri = null
                            defaultOutputDirectoryStored = false
                            defaultOutputDirectoryReferenceIdentifiable = true
                            Toast.makeText(context, "Default save folder cleared.", Toast.LENGTH_SHORT).show()
                        } else {
                            defaultOutputDirectoryReferenceIdentifiable = withContext(Dispatchers.IO) {
                                DefaultOutputDirectoryStore.canSafelyModifyStoredReference(context)
                            }
                            Toast.makeText(context, "FORMA could not safely clear the saved folder reference.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                recentDocuments = recentDocuments,
                starredDocumentUris = starredDocumentUris,
                collections = formaCollections,
                mediaPermissionRefresh = mediaPermissionRefresh,
                onRequestGalleryAccess = { galleryPermission.launch(formaMediaPermissionNames()) },
                onOpenFiles = { if (ensureFileAccess()) selectedTab = WorkspaceTab.FILES },
                onRestoreCompleted = { restored, restoredCollections ->
                    restored.forEach { item ->
                        RecentDocumentStore.rememberRestored(context, Uri.parse(item.uri), item.displayName)
                    }
                    recentDocuments = RecentDocumentStore.load(context)
                    restoredCollections.forEach { restoredCollection ->
                        val existingNames = formaCollections.map { it.name.lowercase(java.util.Locale.ROOT) }.toSet()
                        val baseName = restoredCollection.name.take(48).trim().ifBlank { "Restored collection" }
                        var candidateName = if (baseName.lowercase(java.util.Locale.ROOT) in existingNames) {
                            "${baseName.take(37)} (Restored)"
                        } else {
                            baseName
                        }
                        var suffix = 2
                        while (formaCollections.any { it.name.equals(candidateName, ignoreCase = true) }) {
                            val suffixText = " ($suffix)"
                            candidateName = baseName.take((48 - suffixText.length).coerceAtLeast(1)) + suffixText
                            suffix++
                        }
                        val previousIds = formaCollections.map { it.id }.toSet()
                        val created = FormaCollectionStore.create(context, candidateName, restoredCollection.icon)
                        val newCollection = created.firstOrNull { it.id !in previousIds && it.name == candidateName }
                        if (newCollection == null) {
                            Toast.makeText(context, "A restored collection could not be saved. Existing collections were preserved.", Toast.LENGTH_LONG).show()
                        } else {
                            formaCollections = created
                            val accessibleDocuments = restoredCollection.documents
                                .filterKeys { RecentDocumentStore.hasReadAccess(context, it) }
                            if (accessibleDocuments.isNotEmpty()) {
                                val updated = FormaCollectionStore.setDocuments(context, newCollection.id, accessibleDocuments)
                                val savedDocuments = updated.firstOrNull { it.id == newCollection.id }?.documentNames
                                if (savedDocuments == accessibleDocuments) {
                                    formaCollections = updated
                                } else {
                                    Toast.makeText(context, "The restored collection was created, but some file links could not be saved.", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                }
            )
        }
            }

        }
    }
    }
}

@Composable
private fun FilesContent(
    modifier: Modifier = Modifier,
    recentDocuments: List<RecentDocument>,
    starredDocuments: Set<String>,
    onToggleStar: (RecentDocument) -> Unit,
    searchQuery: String,
    recentFilesGrid: Boolean,
    recentFilesExpanded: Boolean,
    onRecentFilesGridChange: (Boolean) -> Unit,
    onRecentFilesExpandedChange: (Boolean) -> Unit,
    onOpenDocument: () -> Unit,
    onCreateNote: () -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onRemoveRecent: (RecentDocument) -> Unit
) {
    val filteredDocuments = recentDocuments.filter { it.displayName.contains(searchQuery, ignoreCase = true) }
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(20.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("YOUR LIBRARY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("Files", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Choose a document from your device or a connected document provider.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onOpenDocument) { Text("Browse files") }
                TextButton(onClick = onCreateNote) { Text("New document") }
            }
            RecentFilesControls(
                expanded = recentFilesExpanded,
                grid = recentFilesGrid,
                onExpandedChange = onRecentFilesExpandedChange,
                onGridChange = onRecentFilesGridChange
            )
        }
        if (filteredDocuments.isEmpty()) {
            item {
                Text(
                    if (searchQuery.isBlank()) "Files you open will appear here." else "No recent files match \"$searchQuery\".",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (recentFilesExpanded) {
            if (recentFilesGrid) {
                items(filteredDocuments.chunked(2), key = { row -> row.first().uri }) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { document ->
                            RecentDocumentCard(
                                document,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenRecent(document) },
                                onRemove = { onRemoveRecent(document) },
                                isStarred = document.uri in starredDocuments,
                                onToggleStar = { onToggleStar(document) }
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                items(filteredDocuments, key = { it.uri }) { document ->
                    RecentDocumentCard(
                        document,
                        onClick = { onOpenRecent(document) },
                        onRemove = { onRemoveRecent(document) },
                        isStarred = document.uri in starredDocuments,
                        onToggleStar = { onToggleStar(document) }
                    )
                }
            }
        }
        item {
            Text(
                "FORMA includes native previews for plain text, PDF, images and CSV tables. Office document editing is still in development.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


@Composable
private fun CreateContent(
    modifier: Modifier = Modifier,
    onCreateNote: () -> Unit,
    onCreateTemplate: (String) -> Unit,
    onCreatePresentation: () -> Unit,
    onOpenDocument: () -> Unit,
    onOpenDocsTutorial: () -> Unit,
    onToolSelected: (FormaDocumentTool) -> Unit,
    onScan: () -> Unit,
    onShareDocument: () -> Unit,
    onCreateSheets: () -> Unit
) {
    val motionEnabled = rememberFormaMotionEnabled()
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("DISCOVER", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("Tools, features & templates", style = MaterialTheme.typography.headlineMedium)
            Text("Explore creative tools and document workflows in one place.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AI TOOLS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("Work smarter with AI", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("These capabilities are planned and are not active in this build.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("AI Extraction", style = MaterialTheme.typography.titleMedium)
                            Text("Recognize printed text and multilingual handwriting in images.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Planned · OCR engine not integrated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("AI Translation", style = MaterialTheme.typography.titleMedium)
                            Text("Translate selected text between supported languages.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Planned · Translation engine not integrated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.padding(10.dp)) {
                                Text("AI Spell Checker", style = MaterialTheme.typography.titleSmall)
                                Text("Planned", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.padding(10.dp)) {
                                Text("AI Text to Speech", style = MaterialTheme.typography.titleSmall)
                                Text("Planned", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("OTHER TOOLS", style = MaterialTheme.typography.titleLarge)
            Text("Available document and file tools", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FormaToolActionCard("Edit PDF", "Add a text annotation to page one") { onToolSelected(FormaDocumentTool.EDIT_PDF) }
                FormaToolActionCard("PDF Signature", "Create and place a signature on a PDF") { onToolSelected(FormaDocumentTool.PDF_SIGNATURE) }
                FormaToolActionCard("Convert PDF", "Extract selectable text to Word or plain text") { onToolSelected(FormaDocumentTool.CONVERT) }
                FormaToolActionCard("PDF to Word", "Create a basic DOCX from selectable PDF text") { onToolSelected(FormaDocumentTool.PDF_TO_WORD) }
                FormaToolActionCard("Export as PDF", "Create a paginated PDF from a text, Markdown or CSV document") {
                    onToolSelected(FormaDocumentTool.EXPORT_AS_PDF)
                }
                FormaToolActionCard("Image to PDF", "Create a PDF from an image") { onToolSelected(FormaDocumentTool.IMAGE_TO_PDF) }
                FormaToolActionCard("Scan documents", "Capture multiple paper pages into a PDF") { onScan() }
                FormaToolActionCard("Share a file", "Open Android's installed sharing options") { onShareDocument() }
                FormaToolActionCard("Browse files", "Open a file from your device") { onOpenDocument() }
                FormaToolActionCard("PDF Reader", "Open and navigate PDF documents") { onOpenDocument() }
                FormaToolActionCard("CSV Editor", "Open and edit supported CSV tables") { onOpenDocument() }
                FormaToolActionCard("Sheets", "Create and edit Excel-compatible workbooks") { onCreateSheets() }
                FormaToolActionCard("Image Preview", "Open supported image files") { onOpenDocument() }
            }
        }
        item {
            Text("TEMPLATES", style = MaterialTheme.typography.titleLarge)
            Text("Explore ready-made starting points for everyday work.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val templateCards = listOf(
                Triple("Resume", "PERSONAL", Color(0xFFE9DCD2)),
                Triple("Business Proposal", "BUSINESS", Color(0xFFD9E4E7)),
                Triple("Meeting Notes", "PRODUCTIVITY", Color(0xFFE4E5D8)),
                Triple("Invoice", "BUSINESS", Color(0xFFEADFC9)),
                Triple("Project Plan", "PLANNING", Color(0xFFDCD8E9)),
                Triple("Presentation", "SLIDES", Color(0xFFE8D7D5))
            )
            FormaFinite3DCarousel(
                items = templateCards,
                itemKey = { it.first },
                modifier = Modifier.fillMaxWidth().height(258.dp),
                motionEnabled = motionEnabled,
                onItemActivated = { template -> onCreateTemplate(template.first) },
                content = { template, cardModifier, _, onClick ->
                    FormaTemplatePreviewCard(
                        title = template.first,
                        category = template.second,
                        accent = template.third,
                        modifier = cardModifier.fillMaxSize(),
                        onClick = onClick
                    )
                }
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FormaToolActionCard("Document starter", "Start a new text document") { onCreateNote() }
                FormaToolActionCard("Presentation outline", "Start a slide-by-slide outline") { onCreatePresentation() }
                FormaToolActionCard("Getting started with Docs", "Learn the current document workflow") { onOpenDocsTutorial() }
            }
        }
    }
}


@Composable
private fun FormaTemplatePreviewCard(
    title: String,
    category: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val pressState = rememberFormaPressState()
    Card(
        modifier = modifier
            .scale(pressState.scale)
            .clickable(
                interactionSource = pressState.interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth().height(116.dp),
                color = accent,
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.fillMaxWidth(0.55f).height(8.dp).background(Color(0xFF49433F).copy(alpha = 0.78f), RoundedCornerShape(4.dp)))
                    Box(Modifier.fillMaxWidth(0.88f).height(5.dp).background(Color(0xFF49433F).copy(alpha = 0.24f), RoundedCornerShape(4.dp)))
                    Box(Modifier.fillMaxWidth(0.72f).height(5.dp).background(Color(0xFF49433F).copy(alpha = 0.24f), RoundedCornerShape(4.dp)))
                    Spacer(Modifier.height(2.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.weight(1f).height(43.dp).background(Color.White.copy(alpha = 0.52f), RoundedCornerShape(5.dp)))
                        Box(Modifier.weight(1f).height(43.dp).background(Color(0xFF49433F).copy(alpha = 0.12f), RoundedCornerShape(5.dp)))
                    }
                }
            }
            Text(category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text("Preview template", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TextNoteEditor(
    modifier: Modifier = Modifier,
    heading: String,
    saveLabel: String,
    title: String,
    body: String,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    saveStatus: String?,
    onSave: () -> Unit,
    onSaveAs: () -> Unit,
    onDiscard: () -> Unit
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()
    var showDiscardConfirmation by remember { mutableStateOf(false) }
    val editHistory = remember { TextEditHistory() }
    var historyVersion by remember { mutableStateOf(0) }
    val canUndo = remember(historyVersion) { editHistory.canUndo }
    val canRedo = remember(historyVersion) { editHistory.canRedo }
    val wordCount = body.trim().takeIf { it.isNotEmpty() }
        ?.split(Regex("\\s+"))?.size ?: 0

    Column(
        modifier = modifier.fillMaxSize().imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("FORMA DOCS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(heading, style = MaterialTheme.typography.headlineMedium)
            Text(
                "A focused space for your ideas. Your recovery draft stays on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Document name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("WRITING", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "$wordCount words · ${body.length} characters",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        enabled = canUndo,
                        onClick = {
                            editHistory.undo(body)?.let { previous ->
                                onBodyChange(previous)
                                historyVersion++
                            }
                        }
                    ) { Text("Undo") }
                    TextButton(
                        enabled = canRedo,
                        onClick = {
                            editHistory.redo(body)?.let { next ->
                                onBodyChange(next)
                                historyVersion++
                            }
                        }
                    ) { Text("Redo") }
                }
                OutlinedTextField(
                    value = body,
                    onValueChange = { updated ->
                        if (updated != body) {
                            editHistory.record(body)
                            historyVersion++
                            onBodyChange(updated)
                        }
                    },
                    placeholder = { Text("Start writing…") },
                    modifier = Modifier.fillMaxWidth()
                        .bringIntoViewRequester(bringIntoViewRequester)
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                coroutineScope.launch {
                                    delay(250)
                                    bringIntoViewRequester.bringIntoView()
                                }
                            }
                        },
                    minLines = 14
                )
            }
        }

        Text(
            "Plain text · Local recovery · No automatic uploads",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = onSave, modifier = Modifier.weight(1f)) { Text(saveLabel) }
            TextButton(onClick = onSaveAs, modifier = Modifier.weight(1f)) { Text("Save as") }
        }
        FormaMotionStatusText(
            text = saveStatus,
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(
            onClick = { showDiscardConfirmation = true },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Discard draft") }
    }
    if (showDiscardConfirmation) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirmation = false },
            title = { Text("Discard this draft?") },
            text = { Text("Your unsaved changes will be permanently discarded.") },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardConfirmation = false
                    onDiscard()
                }) { Text("Discard") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirmation = false }) { Text("Cancel") }
            }
        )
    }
}
@Composable
private fun RecentFilesControls(
    expanded: Boolean,
    grid: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onGridChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Recent files", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onGridChange(false) }, enabled = grid) { Text("List") }
            Button(onClick = { onGridChange(true) }, enabled = !grid) { Text("Grid") }
            Button(onClick = { onExpandedChange(!expanded) }) {
                Text(if (expanded) "Hide" else "Show")
            }
        }
    }
}

@Composable
private fun RecentDocumentCard(
    document: RecentDocument,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    isStarred: Boolean,
    onToggleStar: () -> Unit
) {
    val pressState = rememberFormaPressState()
    Card(
        modifier = modifier.fillMaxWidth().scale(pressState.scale),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().clickable(
                    interactionSource = pressState.interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick
                )
            ) {
                Text(document.displayName, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Tap to open in FORMA or a compatible app",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                TextButton(onClick = onToggleStar) {
                    FormaSvgIcon(if (isStarred) "star" else "star_outline", null, Modifier.width(20.dp).height(20.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(if (isStarred) "Starred" else "Star")
                }
                Button(onClick = onRemove) { Text("Remove") }
            }
        }
    }
}

@Composable
private fun SettingsContent(
    modifier: Modifier = Modifier,
    themeMode: String,
    fontScale: Float,
    onFontScaleChange: (Float) -> Unit,
    onThemeModeChange: (String) -> Unit,
    onOpenHelp: () -> Unit,
    fileAccessChoice: String,
    fileAccessRefresh: Int,
    onRequestAllFilesAccess: () -> Unit,
    onSelectFiles: () -> Unit,
    defaultOutputDirectoryConfigured: Boolean,
    defaultOutputDirectoryStored: Boolean,
    defaultOutputDirectoryReferenceIdentifiable: Boolean,
    onChooseDefaultOutputDirectory: () -> Unit,
    onClearDefaultOutputDirectory: () -> Unit,
    recentDocuments: List<RecentDocument>,
    starredDocumentUris: Set<String>,
    collections: List<FormaCollection>,
    mediaPermissionRefresh: Int,
    onRequestGalleryAccess: () -> Unit,
    onOpenFiles: () -> Unit,
    onRestoreCompleted: (List<RestoredDocument>, List<RestoredCollection>) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val settingsDestinationTransition = rememberFormaDestinationTransition(
        selectedCategory ?: "settings-category-list"
    )
    val versionInfo = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).let { info ->
                (info.versionName ?: "Unknown") + " (" + info.versionCode + ")"
            }
        }.getOrDefault("Unknown")
    }
    val galleryAccess = remember(mediaPermissionRefresh) { formaMediaAccess(context) }
    val allFilesAccess = remember(fileAccessRefresh) { formaHasAllFilesAccess(context) }
    val cameraGranted = androidx.core.content.ContextCompat.checkSelfPermission(
        context, android.Manifest.permission.CAMERA
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED

    BackHandler(enabled = selectedCategory != null) {
        selectedCategory = null
    }

    val categories = listOf(
        SettingsCategory(
            "Appearance",
            "Theme, language and text size",
            "settings",
            "appearance theme auto automatic system light dark language display font size small medium large"
        ),
        SettingsCategory(
            "Permissions & Privacy",
            "App permissions and how your data is handled",
            "description",
            "permissions permission camera access privacy data policy legal terms storage files default save folder output directory save location"
        ),
        SettingsCategory(
            "Help & Feedback",
            "Guides and ways to reach the FORMA team",
            "send",
            "help guide support troubleshooting feedback contact facebook"
        ),
        SettingsCategory(
            "Backup & Restore",
            "Create encrypted or unencrypted backups and restore document contents",
            "description",
            "backup restore archive encrypted password export import recover files documents"
        ),
        SettingsCategory(
            "Check for Updates",
            "View the latest version and release notes",
            "rotate_right",
            "updates update version changelog whats new whats current whats fixed download install"
        ),
        SettingsCategory(
            "About FORMA",
            "Version and application information",
            "home",
            "about version build app information offline workspace"
        )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize()
            .then(settingsDestinationTransition)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 136.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (selectedCategory == null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Settings", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Make FORMA feel right for the way you work.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(80) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Search settings") },
                    placeholder = { Text("Find a setting") },
                    leadingIcon = {
                        FormaSvgIcon(
                            assetName = "search",
                            contentDescription = null,
                            modifier = Modifier.width(20.dp).height(20.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            TextButton(onClick = { searchQuery = "" }) {
                                Text("Clear")
                            }
                        }
                    }
                )
            }
            val searchTerms = searchQuery
                .trim()
                .lowercase()
                .split(Regex("\\s+"))
                .filter(String::isNotBlank)
            val visibleCategories = categories.filter { category ->
                val searchableText = listOf(
                    category.title,
                    category.subtitle,
                    category.searchTerms
                ).joinToString(" ").lowercase()
                searchTerms.isEmpty() || searchTerms.all(searchableText::contains)
            }
            if (visibleCategories.isEmpty()) {
                item {
                    Text(
                        "No settings found.",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            items(visibleCategories, key = { it.title }) { category ->
                SettingsCategoryRow(category = category, onClick = {
                    selectedCategory = category.title
                    searchQuery = ""
                })
            }
            item {
                Text(
                    "FORMA • Offline-first workspace",
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            item {
                TextButton(onClick = { selectedCategory = null }) {
                    Text("←  All settings")
                }
                Text(
                    selectedCategory ?: "Settings",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            when (selectedCategory) {
                "Appearance" -> {
                    item {
                        SettingsDetailCard(title = "Theme") {
                            Text(
                                "Choose how FORMA looks. Auto follows your Android system theme.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("system" to "Auto", "light" to "Light", "dark" to "Dark").forEach { (value, label) ->
                                    val selected = themeMode == value
                                    Surface(
                                        modifier = Modifier.weight(1f).clickable { onThemeModeChange(value) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surface
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            androidx.compose.material3.RadioButton(
                                                selected = selected,
                                                onClick = { onThemeModeChange(value) }
                                            )
                                            Text(label, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        SettingsDetailCard(title = "Display language") {
                            Text("System default", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "FORMA currently follows your device language. Additional in-app translations are not available yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        SettingsDetailCard(title = "Font size") {
                            val selectedLabel = when {
                                kotlin.math.abs(fontScale - 0.85f) < 0.02f -> "Small"
                                kotlin.math.abs(fontScale - 1.2f) < 0.02f -> "Large"
                                else -> "Medium"
                            }
                            Text(
                                "Current size: $selectedLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Small" to 0.85f, "Medium" to 1.0f, "Large" to 1.2f).forEach { (label, scale) ->
                                    val selected = kotlin.math.abs(fontScale - scale) < 0.02f
                                    Surface(
                                        modifier = Modifier.weight(1f).clickable { onFontScaleChange(scale) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surface
                                    ) {
                                        Text(
                                            label,
                                            modifier = Modifier.padding(vertical = 14.dp),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.SemiBold
                                                else androidx.compose.ui.text.font.FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "Permissions & Privacy" -> {
                    item {
                        SettingsDetailCard(title = "Files access") {
                            Text(
                                if (allFilesAccess) "All files access is enabled. Android grants broad read/write access to shared storage; protected app-private directories remain restricted."
                                else "Selected-file access works without broad storage permission. You choose which files FORMA can use, or optionally enable All files access.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "Status: " + when {
                                    allFilesAccess -> "All files access allowed"
                                    fileAccessChoice == "denied" -> "Not allowed"
                                    else -> "Selected-file access"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onSelectFiles, modifier = Modifier.fillMaxWidth()) {
                                Text("Select files")
                            }
                            if (android.os.Build.VERSION.SDK_INT >= 30) {
                                Button(onClick = onRequestAllFilesAccess, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (allFilesAccess) "Manage all files access" else "Allow access to all files")
                                }
                            }
                            Text(
                                "All files access is optional. Android controls this special permission in system Settings, and you can revoke it there at any time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        SettingsDetailCard(title = "Default save folder") {
                            Text(
                                when {
                                    defaultOutputDirectoryConfigured ->
                                        "A default folder is selected. Supported Android save dialogs will open there when possible."
                                    defaultOutputDirectoryStored && !defaultOutputDirectoryReferenceIdentifiable ->
                                        "A saved folder reference cannot currently be decrypted with secure storage. FORMA will use Android's normal save picker and preserve the encrypted reference. Replacement and clearing are disabled until the reference can be identified safely."
                                    defaultOutputDirectoryStored ->
                                        "A folder reference is saved, but Android no longer reports the required read and write access. Choose another folder or clear the saved reference."
                                    else ->
                                        "No default save folder is selected. FORMA will use Android's normal save-location picker."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "You confirm each file name and save. FORMA does not move existing files. Android controls the folder grant, which you can replace or clear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onChooseDefaultOutputDirectory,
                                enabled = !defaultOutputDirectoryStored || defaultOutputDirectoryReferenceIdentifiable,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (defaultOutputDirectoryConfigured) "Change default folder" else "Choose default folder")
                            }
                            if (defaultOutputDirectoryStored) {
                                TextButton(
                                    onClick = onClearDefaultOutputDirectory,
                                    enabled = defaultOutputDirectoryReferenceIdentifiable,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Clear default folder")
                                }
                            }
                        }
                    }
                    item {
                        SettingsDetailCard(title = "Gallery access") {
                            val accessLabel = when (galleryAccess) {
                                FormaMediaAccess.FULL -> "Full access"
                                FormaMediaAccess.LIMITED -> "Selected photos and videos"
                                FormaMediaAccess.NONE -> "Not allowed"
                            }
                            Text(accessLabel, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Used only when you open Gallery in Files. FORMA requests access to photos and videos, not unrestricted access to documents or the entire filesystem.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onRequestGalleryAccess, modifier = Modifier.fillMaxWidth()) {
                                Text(if (galleryAccess == FormaMediaAccess.NONE) "Request gallery access" else "Review gallery access")
                            }
                            TextButton(
                                onClick = {
                                    val intent = Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.parse("package:" + context.packageName)
                                    }
                                    runCatching { context.startActivity(intent) }
                                        .onFailure {
                                            Toast.makeText(context, "App settings could not be opened.", Toast.LENGTH_SHORT).show()
                                        }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Manage permissions in Android settings") }
                        }
                    }
                    item {
                        SettingsDetailCard(title = "Camera access") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(if (cameraGranted) "Allowed" else "Not allowed", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        "Required only when you use Scan.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = {
                                    val intent = Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.parse("package:" + context.packageName)
                                    }
                                    runCatching { context.startActivity(intent) }
                                        .onFailure {
                                            Toast.makeText(context, "App settings could not be opened.", Toast.LENGTH_SHORT).show()
                                        }
                                }) { Text("Manage") }
                            }
                            Text(
                                "Android controls camera permission. FORMA cannot override your system choice.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        SettingsDetailCard(title = "Privacy") {
                            Text(
                                "This development build does not require an account and does not integrate cloud AI or automatic document uploads. Supported document operations run locally. Documents are opened and saved through Android's system document picker, and FORMA receives access only to files you select. You may optionally choose a default output folder; FORMA stores its folder identifier encrypted with the Android Keystore-backed metadata key and requests only the folder-scoped read/write grant returned by Android's Storage Access Framework. Supported save dialogs open in that folder, but you still confirm each filename and save. If the grant is revoked or unavailable, FORMA falls back to the normal Android save picker. FORMA does not move existing files automatically. An optional All files access mode can be enabled in Android Settings for broader shared-storage file management; it is never enabled silently and can be revoked in system Settings. Gallery access is separately requested only when you open Gallery and is limited to photos and videos; Android may grant full or selected-media access. Temporary scan images are held in app cache while a scan is in progress and are removed after a successful save or when the scan is discarded. Recent-file and collection names, along with document identifiers and collection membership, are encrypted at rest with a hardware-backed Android Keystore key. If secure hardware is unavailable, FORMA does not expose or persist recent-file metadata. Camera access is requested only when you open Scan; gallery access is requested only when you open Gallery. Captured pages are used to create the PDF you choose to save.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    item {
                        SettingsDetailCard(title = "Legal information") {
                            Text(
                                "FORMA is an experimental development preview. Features and supported file handling may change. Keep independent copies of important files. FORMA's backup exports the contents of files currently in Your Document Library together with Collections and their organization; verify each backup and retain its password separately. Review generated documents before relying on them. The PDF signature tool places a visual image and is not a certificate-backed digital signature. AI features shown in Discover are planned and are not available in this build. These draft terms require legal review before public distribution.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                "Backup & Restore" -> {
                    item {
                        SettingsDetailCard(title = "Protect your documents") {
                            BackupRestorePanel(
                                documents = recentDocuments,
                                starredUris = starredDocumentUris,
                                collections = collections,
                                onOpenFiles = onOpenFiles,
                                onRestoreCompleted = onRestoreCompleted
                            )
                        }
                    }
                }
                "Help & Feedback" -> {
                    item {
                        SettingsDetailCard(title = "Help centre") {
                            Text(
                                "Guides and troubleshooting for the current prototype.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onOpenHelp, modifier = Modifier.fillMaxWidth()) {
                                Text("Open help")
                            }
                        }
                    }
                    item {
                        SettingsDetailCard(title = "Facebook") {
                            Text(
                                "Open the official FORMA page.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/indoscorpius"))
                                    runCatching { context.startActivity(intent) }
                                        .onFailure {
                                            Toast.makeText(context, "Facebook could not be opened.", Toast.LENGTH_SHORT).show()
                                        }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Visit FORMA on Facebook") }
                        }
                    }
                }
                "Check for Updates" -> {
                    item {
                        FormaUpdateScreen(modifier = Modifier.fillMaxWidth())
                    }
                }
                "About FORMA" -> {
                    item {
                        SettingsDetailCard(title = "FORMA Office") {
                            Text(
                                "An offline-first workspace for documents and creative work.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            androidx.compose.material3.HorizontalDivider()
                            Text("Version", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(versionInfo, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}

private data class SettingsCategory(
    val title: String,
    val subtitle: String,
    val iconAsset: String,
    val searchTerms: String
)

@Composable
private fun SettingsCategoryRow(category: SettingsCategory, onClick: () -> Unit) {
    val pressState = rememberFormaPressState()
    Card(
        modifier = Modifier.fillMaxWidth()
            .scale(pressState.scale)
            .clickable(
                interactionSource = pressState.interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 17.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                FormaSvgIcon(
                    assetName = category.iconAsset,
                    contentDescription = null,
                    modifier = Modifier.padding(11.dp).width(23.dp).height(23.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(category.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    category.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsDetailCard(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(title, style = MaterialTheme.typography.titleMedium)
                content()
            }
        )
    }
}

@Composable
private fun DocsTutorialScreen(modifier: Modifier = Modifier, onClose: () -> Unit) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("FORMA Docs: getting started", style = MaterialTheme.typography.headlineMedium)
            Text(
                "A beginner-friendly guide to the document workflow currently available in FORMA.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onClose) { Text("Close tutorial") }
        }
        item { TutorialStep("1. Open or create", "From Home, choose Open a file to select a text document, or choose New text note to start a plain-text document. FORMA uses Android’s document picker, so you choose where your file lives.") }
        item { TutorialStep("2. Write comfortably", "Tap the file name to change it, then write in the main text area. The editor keeps the active text field in view when the keyboard appears. Your unsaved draft is saved locally for recovery.") }
        item { TutorialStep("3. Save your work", "Choose Save to update the original file when it was opened for editing. Choose Save as to create a separate copy in a location you select. If a storage provider cannot update the original, your draft remains available and you can use Save as.") }
        item { TutorialStep("4. Discard carefully", "Discard draft removes the unsaved draft only after you confirm. Choose Cancel if you want to return to editing.") }
        item { TutorialStep("5. Find recent files", "Files you open or save appear in Recent Files. Switch between List and Grid, or hide the section. These display preferences are remembered on this device; hiding the section does not delete its entries.") }
        item { TutorialStep("6. Keep your files private", "FORMA’s current document workflow works locally and does not upload your text. You choose the storage location through Android’s file picker. Keep a separate backup of important documents.") }
        item {
            Text("What is not available yet", style = MaterialTheme.typography.titleLarge)
            Text("Full DOCX/ODT editing, rich text formatting, page layout, and collaborative editing are not part of the current Docs prototype. The current editor is for plain-text files.")
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Finish tutorial") }
        }
    }
}

@Composable
private fun TutorialStep(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
