package com.example.ui.screens

import android.graphics.Rect
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppInfo
import com.example.model.DevicePulse
import com.example.model.LauncherSettings
import com.example.model.PlacedWidget
import com.example.ui.components.ExpressiveAppIcon
import com.example.ui.components.FrostedPillContainer
import com.example.ui.components.HomeWidgetSection
import com.example.ui.theme.KromaColorTokens
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import com.example.widget.KromaAppWidgetManager
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Kroma Expressive Home Screen:
 * - Zero top app bar, zero bottom nav bar, zero wrapping glass boxes around clock or icons.
 * - Editorial Google Sans Flex wide/rounded clock (displayLargeEmphasized) left-aligned on wallpaper.
 * - Live-only Isla Kroma capsule: absent at rest, expands/collapses via spatial size & corner morph (never fade).
 * - Real Android AppWidgets hosted via AppWidgetHostView.
 * - Direct 4-column app grid with plain soft-shadow labels.
 * - Floating HorizontalFloatingToolbar dock inside localized blur pill, translating downward with drawer progress.
 * - Long-press empty canvas opens Expressive ModalBottomSheet (Widgets, Fondo, Ajustes).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    isLoading: Boolean,
    settings: LauncherSettings,
    dockApps: List<AppInfo>,
    homeApps: List<AppInfo>,
    placedWidgets: List<PlacedWidget>,
    editingWidgetId: Int?,
    widgetManager: KromaAppWidgetManager,
    doubleTapShortcuts: Map<String, String>,
    devicePulse: DevicePulse,
    focusRunning: Boolean,
    focusRemainingSeconds: Int,
    drawerProgressProvider: () -> Float,
    onToggleFocusTimer: () -> Unit,
    onToggleTorch: () -> Unit,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onOpenHomeMenu: () -> Unit,
    onOpenFocusSheet: () -> Unit,
    onSetEditingWidget: (Int?) -> Unit,
    onMoveWidget: (Int, Int) -> Unit,
    onResizeWidget: (Int, Int, Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val hasLiveActivity = focusRunning || devicePulse.isMusicActive || devicePulse.torchOn
    val dockSlidePx = with(density) { 128.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true }
            .testTag("home_screen")
    ) {
        // Background long-press detector on empty wallpaper -> Widgets / Fondo / Ajustes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(editingWidgetId) {
                    detectTapGestures(
                        onTap = {
                            if (editingWidgetId != null) onSetEditingWidget(null)
                        },
                        onLongPress = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenHomeMenu()
                        }
                    )
                }
                .testTag("home_empty_canvas")
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(bottom = KromaSpacing.md)
        ) {
            // Live-only Isla Kroma Capsule — absent at rest; spatial size + corner morph when active
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = KromaSpacing.sm, start = KromaSpacing.lg, end = KromaSpacing.lg)
                    .semantics { traversalIndex = 0f }
            ) {
                LiveKromaCapsule(
                    visible = hasLiveActivity,
                    settings = settings,
                    focusRunning = focusRunning,
                    focusRemainingSeconds = focusRemainingSeconds,
                    isMusicActive = devicePulse.isMusicActive,
                    torchOn = devicePulse.torchOn,
                    onToggleFocusTimer = onToggleFocusTimer,
                    onToggleTorch = onToggleTorch,
                    onOpenFocusSheet = onOpenFocusSheet
                )
            }

            // Editorial Google Sans Flex wide & rounded clock (no box)
            EditorialClock(
                nowMillis = nowMillis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = KromaSpacing.lg,
                        end = KromaSpacing.lg,
                        top = if (hasLiveActivity) KromaSpacing.md else KromaSpacing.xl + KromaSpacing.sm
                    )
                    .semantics { traversalIndex = 1f }
            )

            // Middle canvas: real Android widgets if placed, otherwise pure breathing wallpaper space
            if (placedWidgets.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = KromaSpacing.lg, vertical = KromaSpacing.md)
                        .semantics { traversalIndex = 2f }
                ) {
                    HomeWidgetSection(
                        widgets = placedWidgets,
                        editingWidgetId = editingWidgetId,
                        widgetManager = widgetManager,
                        onSetEditingWidget = onSetEditingWidget,
                        onMoveWidget = onMoveWidget,
                        onResizeWidget = onResizeWidget,
                        onRemoveWidget = onRemoveWidget
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            // Loading indicator on initial cold load, or 4-column direct app grid over wallpaper
            if (isLoading && homeApps.isEmpty() && dockApps.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = KromaSpacing.xl)
                ) {
                    LoadingIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("home_loading_indicator")
                    )
                }
            } else if (homeApps.isNotEmpty()) {
                val scaledIconDp = (54f * settings.iconScale).dp
                val rows = homeApps.take(8).chunked(4)
                Column(
                    verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KromaSpacing.md)
                        .semantics { traversalIndex = 3f }
                        .testTag("home_apps_grid")
                ) {
                    rows.forEach { rowApps ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (slot in 0 until 4) {
                                val app = rowApps.getOrNull(slot)
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (app != null) {
                                        val secondaryPkg = doubleTapShortcuts[app.packageName]
                                        ExpressiveAppIcon(
                                            app = app,
                                            iconShapeStyle = settings.iconShapeStyle,
                                            iconSize = scaledIconDp,
                                            showLabel = settings.showHomeLabels,
                                            overWallpaper = true,
                                            themedIcons = settings.themedIcons,
                                            onClick = { onLaunchApp(app, null, null) },
                                            onClickWithBounds = { view, rect -> onLaunchApp(app, view, rect) },
                                            onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                                            onLongClick = { onLongPressApp(app) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(KromaSpacing.lg))
            }

            // Floating Expressive HorizontalFloatingToolbar dock with localized blur,
            // smoothly translating down as the App Drawer rises
            if (dockApps.isNotEmpty()) {
                FloatingExpressiveDock(
                    apps = dockApps.take(4),
                    settings = settings,
                    doubleTapShortcuts = doubleTapShortcuts,
                    onLaunchApp = onLaunchApp,
                    onLaunchPackage = onLaunchPackage,
                    onLongPressApp = onLongPressApp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KromaSpacing.lg)
                        .graphicsLayer {
                            val p = drawerProgressProvider()
                            translationY = p * dockSlidePx
                            alpha = (1f - p * 1.3f).coerceIn(0f, 1f)
                        }
                        .semantics { traversalIndex = 4f }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EditorialClock(
    nowMillis: Long,
    modifier: Modifier = Modifier
) {
    val localeEs = remember { Locale.forLanguageTag("es-ES") }
    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", localeEs).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEEE, d 'de' MMMM", localeEs)
            .format(Date(nowMillis))
            .replaceFirstChar { it.uppercase(localeEs) }
    }

    val textShadow = remember {
        Shadow(
            color = KromaColorTokens.OnWallpaperShadow,
            offset = Offset(0f, 3f),
            blurRadius = 12f
        )
    }

    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier.testTag("home_editorial_clock")
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.displayLargeEmphasized.copy(shadow = textShadow),
            color = KromaColorTokens.OnWallpaperPrimary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(KromaSpacing.xs))
        Text(
            text = dateText,
            style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
            color = KromaColorTokens.OnWallpaperSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Live-only Isla Kroma Capsule:
 * Appears ONLY when Focus timer, audio playback, or torch is active.
 * Interruptible size and corner morph via MaterialTheme.motionScheme.defaultSpatialSpec(), never fade.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LiveKromaCapsule(
    visible: Boolean,
    settings: LauncherSettings,
    focusRunning: Boolean,
    focusRemainingSeconds: Int,
    isMusicActive: Boolean,
    torchOn: Boolean,
    onToggleFocusTimer: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenFocusSheet: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptic = LocalHapticFeedback.current

    val mins = focusRemainingSeconds / 60
    val secs = focusRemainingSeconds % 60
    val timerLabel = String.format(Locale.ROOT, "%02d:%02d", mins, secs)

    val cornerDp by animateDpAsState(
        targetValue = if (expanded) 28.dp else 40.dp,
        animationSpec = motion.defaultSpatialSpec(),
        label = "capsule_corner_morph"
    )

    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            initialScale = 0.45f,
            animationSpec = motion.defaultSpatialSpec()
        ) + expandIn(
            expandFrom = Alignment.Center,
            animationSpec = motion.defaultSpatialSpec()
        ),
        exit = scaleOut(
            targetScale = 0.45f,
            animationSpec = motion.fastSpatialSpec()
        ) + shrinkOut(
            shrinkTowards = Alignment.Center,
            animationSpec = motion.fastSpatialSpec()
        )
    ) {
        FrostedPillContainer(
            wallpaperPreset = settings.wallpaperPreset,
            customWallpaperUri = settings.customWallpaperUri,
            shape = RoundedCornerShape(cornerDp),
            modifier = Modifier
                .animateContentSize(animationSpec = motion.defaultSpatialSpec())
                .heightIn(min = KromaSpacing.touchTargetMin)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    expanded = !expanded
                }
                .testTag("kroma_live_capsule")
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = if (expanded) KromaSpacing.md else KromaSpacing.md,
                    vertical = if (expanded) KromaSpacing.md else 12.dp
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(KromaPillShape)
                            .background(scheme.primary)
                    ) {
                        Icon(
                            painter = painterResource(
                                when {
                                    focusRunning -> R.drawable.ic_sym_timer_filled
                                    isMusicActive -> R.drawable.ic_sym_graphic_eq
                                    else -> R.drawable.ic_sym_flashlight
                                }
                            ),
                            contentDescription = null,
                            tint = scheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = when {
                            focusRunning -> "Enfoque  $timerLabel"
                            isMusicActive -> "Reproduciendo audio"
                            else -> "Linterna activa"
                        },
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = scheme.onSurface,
                        maxLines = 1
                    )
                }

                if (expanded) {
                    Spacer(modifier = Modifier.height(KromaSpacing.sm))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
                    ) {
                        if (focusRunning) {
                            IconButton(
                                onClick = onToggleFocusTimer,
                                modifier = Modifier
                                    .clip(KromaPillShape)
                                    .background(scheme.primary)
                            ) {
                                Icon(
                                    painter = painterResource(
                                        if (focusRunning) R.drawable.ic_sym_pause_filled else R.drawable.ic_sym_play_filled
                                    ),
                                    contentDescription = stringResource(R.string.cd_focus_play_pause),
                                    tint = scheme.onPrimary
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .heightIn(min = KromaSpacing.touchTargetMin)
                                    .clip(KromaPillShape)
                                    .background(scheme.surfaceContainerHighest)
                                    .clickable {
                                        expanded = false
                                        onOpenFocusSheet()
                                    }
                                    .padding(horizontal = KromaSpacing.md)
                            ) {
                                Text(
                                    text = "Ver Enfoque",
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = scheme.onSurface
                                )
                            }
                        }
                        if (torchOn) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .heightIn(min = KromaSpacing.touchTargetMin)
                                    .clip(KromaPillShape)
                                    .background(scheme.primaryContainer)
                                    .clickable {
                                        onToggleTorch()
                                        expanded = false
                                    }
                                    .padding(horizontal = KromaSpacing.md)
                            ) {
                                Text(
                                    text = "Apagar linterna",
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = scheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating pill Dock built on Material 3 Expressive HorizontalFloatingToolbar
 * with localized frosted wallpaper blur and zero bright border.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FloatingExpressiveDock(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    doubleTapShortcuts: Map<String, String>,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockIconDp = (50f * settings.iconScale).dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        FrostedPillContainer(
            wallpaperPreset = settings.wallpaperPreset,
            customWallpaperUri = settings.customWallpaperUri,
            shape = KromaPillShape,
            modifier = Modifier.testTag("home_floating_dock")
        ) {
            HorizontalFloatingToolbar(
                expanded = true,
                colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                    toolbarContainerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(horizontal = KromaSpacing.md, vertical = KromaSpacing.sm),
                shape = KromaPillShape,
                expandedShadowElevation = 0.dp,
                collapsedShadowElevation = 0.dp
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    apps.forEach { app ->
                        val secondaryPkg = doubleTapShortcuts[app.packageName]
                        ExpressiveAppIcon(
                            app = app,
                            iconShapeStyle = settings.iconShapeStyle,
                            iconSize = dockIconDp,
                            showLabel = false,
                            overWallpaper = true,
                            themedIcons = settings.themedIcons,
                            onClick = { onLaunchApp(app, null, null) },
                            onClickWithBounds = { view, rect -> onLaunchApp(app, view, rect) },
                            onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                            onLongClick = { onLongPressApp(app) }
                        )
                    }
                }
            }
        }
    }
}
