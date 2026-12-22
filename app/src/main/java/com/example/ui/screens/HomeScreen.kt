package com.example.ui.screens

import android.graphics.Rect
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AppInfo
import com.example.model.AppNotificationBadge
import com.example.model.ClockStyle
import com.example.model.DevicePulse
import com.example.model.HomeProfile
import com.example.model.LauncherFolder
import com.example.model.LauncherSettings
import com.example.model.MediaIslandState
import com.example.model.SearchBarPosition
import com.example.model.UpcomingCalendarEvent
import com.example.model.WidgetStack
import com.example.ui.components.ExpressiveAppIcon
import com.example.ui.components.FrostedPillContainer
import com.example.ui.components.HomeWidgetSection
import com.example.ui.components.MatteGradientPillContainer
import com.example.ui.components.SmartFolderTile
import com.example.ui.theme.KromaColorTokens
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import com.example.widget.KromaAppWidgetManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface HomeGridSlot {
    data class FolderSlot(val folder: LauncherFolder, val apps: List<AppInfo>) : HomeGridSlot
    data class AppSlot(val app: AppInfo) : HomeGridSlot
}

/**
 * Kroma Flagship Expressive Home Screen:
 * - Zero top app bar, zero bottom nav bar, zero wrapping glass boxes around clock or icons.
 * - Editorial Google Sans Flex clock + date + clean live context line (next event, battery, mode).
 * - Live-only Isla Kroma capsule: Active Call, Focus Timer, Real Media, Imminent Event, Charging, Torch.
 * - Stackable Android AppWidgets hosted via AppWidgetHostView with Expressive morph.
 * - Direct 4-column grid combining Smart Folders and Apps with notification count badges.
 * - Floating HorizontalFloatingToolbar dock with localized blur and horizontal swipe to cycle modes.
 * - Double-tap empty canvas executes configurable gesture (default: lock screen); long-press opens Home menu.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    isLoading: Boolean,
    settings: LauncherSettings,
    dockApps: List<AppInfo>,
    homeApps: List<AppInfo>,
    folders: List<LauncherFolder> = emptyList(),
    allApps: List<AppInfo> = emptyList(),
    widgetStacks: List<WidgetStack> = emptyList(),
    editingStackId: String? = null,
    widgetManager: KromaAppWidgetManager,
    doubleTapShortcuts: Map<String, String>,
    devicePulse: DevicePulse = DevicePulse(),
    devicePulseFlow: StateFlow<DevicePulse>? = null,
    notificationBadgesFlow: StateFlow<Map<String, AppNotificationBadge>>? = null,
    mediaState: MediaIslandState = MediaIslandState(),
    upcomingEvent: UpcomingCalendarEvent? = null,
    focusRunning: Boolean,
    focusRemainingSeconds: Int,
    drawerProgressProvider: () -> Float,
    onToggleFocusTimer: () -> Unit,
    onToggleTorch: () -> Unit,
    onMediaPlayPause: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onMediaPrevious: () -> Unit = {},
    onOpenMediaApp: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onOpenFolder: (String) -> Unit = {},
    onOpenHomeMenu: () -> Unit = {},
    onOpenWallpaperAndStyle: () -> Unit = {},
    onOpenWidgets: () -> Unit = {},
    onOpenHomeSettings: () -> Unit = {},
    onDoubleTapHome: () -> Unit = {},
    onCycleMode: (Int) -> Unit = {},
    onOpenFocusSheet: () -> Unit,
    onOpenSearchFromBottom: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onSetEditingStack: (String?) -> Unit = {},
    onSelectStackWidgetIndex: (String, Int) -> Unit = { _, _ -> },
    onAddWidgetToStack: (String) -> Unit = {},
    onReorderWidgetInStack: (String, Int, Int) -> Unit = { _, _, _ -> },
    onResizeStack: (String, Int, Int) -> Unit = { _, _, _ -> },
    onToggleStackProfileScope: (String) -> Unit = {},
    onRemoveWidgetFromStack: (String, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val livePulse = if (devicePulseFlow != null) {
        devicePulseFlow.collectAsStateWithLifecycle().value
    } else {
        devicePulse
    }
    var showPixelMenu by remember { mutableStateOf(false) }
    var pixelMenuOffset by remember { mutableStateOf(Offset.Zero) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val isEventImminent = upcomingEvent != null &&
        (upcomingEvent.startTimeMillis - nowMillis) in -60_000L..(45 * 60_000L)

    val effectiveFocusLive = settings.islandEnabled && settings.islandShowFocus && focusRunning
    val effectiveMediaLive = settings.islandEnabled && settings.islandShowMedia && mediaState.isVisible
    val effectiveEventLive = settings.islandEnabled && settings.islandShowCalendar && isEventImminent
    val effectiveChargingLive = settings.islandEnabled && settings.islandShowChargingAndTorch && livePulse.isCharging
    val effectiveTorchLive = settings.islandEnabled && settings.islandShowChargingAndTorch && livePulse.torchOn

    val hasLiveActivity = effectiveFocusLive ||
        effectiveMediaLive ||
        effectiveEventLive ||
        effectiveChargingLive ||
        effectiveTorchLive

    val dockSlidePx = with(density) { 128.dp.toPx() }
    val allAppsByPkg = remember(allApps) { allApps.associateBy { it.packageName } }
    val gridSlots = remember(folders, homeApps, allAppsByPkg) {
        val list = mutableListOf<HomeGridSlot>()
        folders.forEach { folder ->
            val resolved = folder.packageNames.mapNotNull { allAppsByPkg[it] }
            if (resolved.isNotEmpty()) {
                list += HomeGridSlot.FolderSlot(folder, resolved)
            }
        }
        homeApps.forEach { app ->
            list += HomeGridSlot.AppSlot(app)
        }
        list.take(8)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true }
            .testTag("home_screen")
    ) {
        // Background tap/double-tap/long-press detector on empty wallpaper
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(editingStackId) {
                    detectTapGestures(
                        onTap = {
                            if (showPixelMenu) showPixelMenu = false
                            if (editingStackId != null) onSetEditingStack(null)
                        },
                        onDoubleTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDoubleTapHome()
                        },
                        onLongPress = { offset ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            pixelMenuOffset = offset
                            showPixelMenu = true
                        }
                    )
                }
                .testTag("home_empty_canvas")
        )

        // Pixel-style floating context menu anchored directly at the long-press coordinates
        PixelHomeLongPressMenu(
            expanded = showPixelMenu,
            pressOffset = pixelMenuOffset,
            onDismiss = { showPixelMenu = false },
            onWallpaperAndStyle = {
                showPixelMenu = false
                onOpenWallpaperAndStyle()
            },
            onWidgets = {
                showPixelMenu = false
                onOpenWidgets()
            },
            onHomeSettings = {
                showPixelMenu = false
                onOpenHomeSettings()
            }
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
                    focusRunning = effectiveFocusLive,
                    focusRemainingSeconds = focusRemainingSeconds,
                    mediaState = if (effectiveMediaLive) mediaState else MediaIslandState(),
                    imminentEvent = if (effectiveEventLive) upcomingEvent else null,
                    devicePulse = livePulse.copy(
                        isCharging = effectiveChargingLive,
                        torchOn = effectiveTorchLive
                    ),
                    onToggleFocusTimer = onToggleFocusTimer,
                    onToggleTorch = onToggleTorch,
                    onMediaPlayPause = onMediaPlayPause,
                    onMediaNext = onMediaNext,
                    onMediaPrevious = onMediaPrevious,
                    onOpenMediaApp = onOpenMediaApp,
                    onOpenCalendar = onOpenCalendar,
                    onOpenFocusSheet = onOpenFocusSheet
                )
            }

            // Editorial Google Sans Flex wide clock + date + single live line (zero boxes)
            EditorialClock(
                nowMillis = nowMillis,
                clockStyle = settings.clockStyle,
                showLiveLine = settings.showLiveLineOnHome,
                devicePulse = livePulse,
                activeProfile = settings.activeProfile,
                upcomingEvent = upcomingEvent,
                onOpenCalendar = onOpenCalendar,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = KromaSpacing.lg,
                        end = KromaSpacing.lg,
                        top = if (hasLiveActivity) KromaSpacing.md else KromaSpacing.xl + KromaSpacing.sm
                    )
                    .semantics { traversalIndex = 1f }
            )

            // Middle canvas: stackable real Android widgets if placed, otherwise pure breathing wallpaper space
            if (widgetStacks.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = KromaSpacing.lg, vertical = KromaSpacing.md)
                        .semantics { traversalIndex = 2f }
                ) {
                    HomeWidgetSection(
                        stacks = widgetStacks,
                        editingStackId = editingStackId,
                        activeProfile = settings.activeProfile,
                        widgetManager = widgetManager,
                        onSetEditingStack = onSetEditingStack,
                        onSelectStackWidgetIndex = onSelectStackWidgetIndex,
                        onAddWidgetToStack = onAddWidgetToStack,
                        onReorderWidgetInStack = onReorderWidgetInStack,
                        onResizeStack = onResizeStack,
                        onToggleStackProfileScope = onToggleStackProfileScope,
                        onRemoveWidgetFromStack = onRemoveWidgetFromStack
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            // Loading indicator on initial cold load, or 4-column direct app + smart folder grid
            if (isLoading && gridSlots.isEmpty() && dockApps.isEmpty()) {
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
            } else if (gridSlots.isNotEmpty()) {
                val scaledIconDp = (54f * settings.iconScale).dp
                val rows = gridSlots.chunked(4)
                Column(
                    verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KromaSpacing.md)
                        .semantics { traversalIndex = 3f }
                        .testTag("home_apps_grid")
                ) {
                    rows.forEach { rowSlots ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (slot in 0 until 4) {
                                val item = rowSlots.getOrNull(slot)
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    when (item) {
                                        is HomeGridSlot.FolderSlot -> {
                                            SmartFolderTile(
                                                folder = item.folder,
                                                apps = item.apps,
                                                iconShapeStyle = settings.iconShapeStyle,
                                                iconSize = scaledIconDp,
                                                showLabel = settings.showHomeLabels,
                                                themedIcons = settings.themedIcons,
                                                showBadges = settings.showNotificationBadges,
                                                onClick = { onOpenFolder(item.folder.id) }
                                            )
                                        }

                                        is HomeGridSlot.AppSlot -> {
                                            val app = item.app
                                            val secondaryPkg = doubleTapShortcuts[app.packageName]
                                            ExpressiveAppIcon(
                                                app = app,
                                                iconShapeStyle = settings.iconShapeStyle,
                                                iconSize = scaledIconDp,
                                                showLabel = settings.showHomeLabels,
                                                overWallpaper = true,
                                                themedIcons = settings.themedIcons,
                                                notificationCount = app.notificationCount,
                                                notificationBadgesFlow = notificationBadgesFlow,
                                                showNotificationBadges = settings.showNotificationBadges,
                                                onClick = { onLaunchApp(app, null, null) },
                                                onClickWithBounds = { view, rect -> onLaunchApp(app, view, rect) },
                                                onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                                                onLongClick = { onLongPressApp(app) }
                                            )
                                        }

                                        null -> Unit
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(KromaSpacing.lg))
            }

            // Bottom thumb-reachable area: Floating Expressive Dock + Matte Gradient Bottom Search Pill
            val bottomFadeModifier = Modifier.graphicsLayer {
                val p = drawerProgressProvider()
                translationY = p * dockSlidePx
                alpha = (1f - p * 1.3f).coerceIn(0f, 1f)
            }

            val showBottomSearchAboveDock = settings.showSearchPillOnHome &&
                settings.searchBarPosition == SearchBarPosition.ABOVE_DOCK
            val showBottomSearchBelowDock = settings.showSearchPillOnHome &&
                settings.searchBarPosition == SearchBarPosition.BELOW_DOCK

            if (showBottomSearchAboveDock) {
                BottomSearchPill(
                    settings = settings,
                    onOpenSearch = onOpenSearchFromBottom,
                    onOpenDrawer = onOpenDrawer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KromaSpacing.lg)
                        .then(bottomFadeModifier)
                        .semantics { traversalIndex = 4f }
                )
                if (dockApps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(KromaSpacing.sm))
                }
            }

            if (dockApps.isNotEmpty()) {
                FloatingExpressiveDock(
                    apps = dockApps.take(4),
                    settings = settings,
                    doubleTapShortcuts = doubleTapShortcuts,
                    notificationBadgesFlow = notificationBadgesFlow,
                    onLaunchApp = onLaunchApp,
                    onLaunchPackage = onLaunchPackage,
                    onLongPressApp = onLongPressApp,
                    onCycleMode = onCycleMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KromaSpacing.lg)
                        .then(bottomFadeModifier)
                        .semantics { traversalIndex = 5f }
                )
            }

            if (showBottomSearchBelowDock) {
                if (dockApps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(KromaSpacing.sm))
                }
                BottomSearchPill(
                    settings = settings,
                    onOpenSearch = onOpenSearchFromBottom,
                    onOpenDrawer = onOpenDrawer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KromaSpacing.lg)
                        .then(bottomFadeModifier)
                        .semantics { traversalIndex = 6f }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EditorialClock(
    nowMillis: Long,
    clockStyle: ClockStyle,
    showLiveLine: Boolean,
    devicePulse: DevicePulse,
    activeProfile: HomeProfile,
    upcomingEvent: UpcomingCalendarEvent?,
    onOpenCalendar: () -> Unit,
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

    // Build clean live line (no boxes): next event if granted, battery %, active mode if non-default
    val liveParts = remember(upcomingEvent, devicePulse.batteryPercent, devicePulse.isCharging, activeProfile) {
        buildList {
            if (upcomingEvent != null) {
                add("${upcomingEvent.formattedTime} ${upcomingEvent.title}")
            }
            val batteryText = if (devicePulse.isCharging) {
                "${devicePulse.batteryPercent}% cargando"
            } else {
                "${devicePulse.batteryPercent}%"
            }
            add(batteryText)
            if (activeProfile != HomeProfile.LIBRE) {
                add("Modo ${activeProfile.label}")
            }
        }
    }

    val scheme = MaterialTheme.colorScheme
    val hoursText = remember(nowMillis) {
        SimpleDateFormat("HH", localeEs).format(Date(nowMillis))
    }
    val minutesText = remember(nowMillis) {
        SimpleDateFormat("mm", localeEs).format(Date(nowMillis))
    }

    val horizontalAlign = when (clockStyle) {
        ClockStyle.EDITORIAL -> Alignment.Start
        ClockStyle.PILL_DUAL -> Alignment.CenterHorizontally
        ClockStyle.ORGANIC_BLOB -> Alignment.Start
    }

    Column(
        horizontalAlignment = horizontalAlign,
        modifier = modifier.testTag("home_editorial_clock")
    ) {
        when (clockStyle) {
            ClockStyle.EDITORIAL -> {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLargeEmphasized.copy(shadow = textShadow),
                    color = KromaColorTokens.OnWallpaperPrimary,
                    maxLines = 1
                )
            }

            ClockStyle.PILL_DUAL -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
                ) {
                    Text(
                        text = hoursText,
                        style = MaterialTheme.typography.displayLargeEmphasized.copy(shadow = textShadow),
                        color = KromaColorTokens.OnWallpaperPrimary,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(28.dp)
                            .clip(KromaPillShape)
                            .background(scheme.primaryContainer.copy(alpha = 0.92f))
                    )
                    Text(
                        text = minutesText,
                        style = MaterialTheme.typography.displayLarge.copy(shadow = textShadow),
                        color = KromaColorTokens.OnWallpaperPrimary.copy(alpha = 0.92f),
                        maxLines = 1
                    )
                }
            }

            ClockStyle.ORGANIC_BLOB -> {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayMediumEmphasized.copy(shadow = textShadow),
                        color = KromaColorTokens.OnWallpaperPrimary,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .clip(KromaPillShape)
                            .background(scheme.primaryContainer.copy(alpha = 0.85f))
                            .padding(horizontal = KromaSpacing.sm, vertical = 2.dp)
                    ) {
                        Text(
                            text = activeProfile.label,
                            style = MaterialTheme.typography.labelSmallEmphasized,
                            color = scheme.onPrimaryContainer,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(KromaSpacing.xs))
        Text(
            text = dateText,
            style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
            color = KromaColorTokens.OnWallpaperSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showLiveLine) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.xs),
                modifier = Modifier
                    .then(
                        if (upcomingEvent != null) {
                            Modifier.clickable(onClick = onOpenCalendar)
                        } else {
                            Modifier
                        }
                    )
                    .testTag("home_live_line")
            ) {
                Icon(
                    painter = painterResource(
                        when {
                            upcomingEvent != null -> R.drawable.ic_sym_calendar_today
                            devicePulse.isCharging -> R.drawable.ic_sym_battery_charging
                            else -> activeProfile.iconRes
                        }
                    ),
                    contentDescription = null,
                    tint = KromaColorTokens.OnWallpaperSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = liveParts.joinToString(" · "),
                    style = MaterialTheme.typography.labelLarge.copy(shadow = textShadow),
                    color = KromaColorTokens.OnWallpaperSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Live-only Isla Kroma Capsule:
 * Priority: Active Call -> Focus Timer -> Real Media -> Imminent Calendar Event -> Charging -> Torch.
 * Absent at rest. Interruptible spatial size & corner morph via MaterialTheme.motionScheme.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LiveKromaCapsule(
    visible: Boolean,
    settings: LauncherSettings,
    focusRunning: Boolean,
    focusRemainingSeconds: Int,
    mediaState: MediaIslandState,
    imminentEvent: UpcomingCalendarEvent? = null,
    devicePulse: DevicePulse = DevicePulse(),
    onToggleFocusTimer: () -> Unit,
    onToggleTorch: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onOpenMediaApp: () -> Unit,
    onOpenCalendar: () -> Unit = {},
    onOpenFocusSheet: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(visible) {
        if (!visible) expanded = false
    }

    val mins = focusRemainingSeconds / 60
    val secs = focusRemainingSeconds % 60
    val timerLabel = String.format(Locale.ROOT, "%02d:%02d", mins, secs)

    val cornerDp by animateDpAsState(
        targetValue = if (expanded) 28.dp else 40.dp,
        animationSpec = motion.defaultSpatialSpec(),
        label = "capsule_corner_morph"
    )

    val showFocusPrimary = focusRunning
    val showMediaPrimary = !showFocusPrimary && mediaState.isVisible
    val showEventPrimary = !showFocusPrimary && !showMediaPrimary && imminentEvent != null
    val showChargingPrimary = !showFocusPrimary && !showMediaPrimary && !showEventPrimary && devicePulse.isCharging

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
            materialStyle = settings.materialStyle,
            shape = RoundedCornerShape(cornerDp),
            modifier = Modifier
                .widthIn(max = if (expanded) 340.dp else 284.dp)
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
                    horizontal = KromaSpacing.md,
                    vertical = if (expanded) KromaSpacing.md else 12.dp
                )
            ) {
                when {
                    showMediaPrimary -> {
                        val trackIdentity = Triple(
                            mediaState.sourcePackage,
                            mediaState.title,
                            mediaState.artist
                        )
                        if (!expanded) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                                modifier = Modifier.testTag("kroma_media_compact")
                            ) {
                                AnimatedContent(
                                    targetState = trackIdentity,
                                    transitionSpec = {
                                        (fadeIn(animationSpec = motion.defaultEffectsSpec()) +
                                            scaleIn(initialScale = 0.88f, animationSpec = motion.defaultSpatialSpec()))
                                            .togetherWith(
                                                fadeOut(animationSpec = motion.fastEffectsSpec()) +
                                                    scaleOut(targetScale = 0.88f, animationSpec = motion.fastSpatialSpec())
                                            )
                                    },
                                    label = "compact_track_morph"
                                ) { _ ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
                                    ) {
                                        MediaArtworkThumb(
                                            mediaState = mediaState,
                                            size = 28.dp,
                                            onClick = null
                                        )
                                        if (mediaState.hasRealMetadata) {
                                            Text(
                                                text = mediaState.title.orEmpty(),
                                                style = MaterialTheme.typography.labelLargeEmphasized,
                                                color = scheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.widthIn(max = 160.dp)
                                            )
                                        }
                                    }
                                }
                                AudioWaveBars(
                                    isPlaying = mediaState.isPlaying,
                                    color = scheme.primary
                                )
                            }
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kroma_media_expanded")
                            ) {
                                AnimatedContent(
                                    targetState = trackIdentity,
                                    transitionSpec = {
                                        (fadeIn(animationSpec = motion.defaultEffectsSpec()) +
                                            scaleIn(initialScale = 0.92f, animationSpec = motion.defaultSpatialSpec()))
                                            .togetherWith(
                                                fadeOut(animationSpec = motion.fastEffectsSpec()) +
                                                    scaleOut(targetScale = 0.92f, animationSpec = motion.fastSpatialSpec())
                                            )
                                    },
                                    label = "expanded_track_morph"
                                ) { _ ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        MediaArtworkThumb(
                                            mediaState = mediaState,
                                            size = 56.dp,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onOpenMediaApp()
                                            },
                                            modifier = Modifier.testTag("kroma_media_artwork")
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            if (mediaState.hasRealMetadata) {
                                                Text(
                                                    text = mediaState.title.orEmpty(),
                                                    style = MaterialTheme.typography.titleMediumEmphasized,
                                                    color = scheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (!mediaState.artist.isNullOrBlank()) {
                                                    Text(
                                                        text = mediaState.artist,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = scheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            } else {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
                                                ) {
                                                    AudioWaveBars(
                                                        isPlaying = mediaState.isPlaying,
                                                        color = scheme.primary
                                                    )
                                                    Box(
                                                        contentAlignment = Alignment.CenterStart,
                                                        modifier = Modifier
                                                            .heightIn(min = KromaSpacing.touchTargetMin)
                                                            .clip(KromaPillShape)
                                                            .clickable {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                onOpenMediaApp()
                                                            }
                                                            .padding(horizontal = KromaSpacing.xs)
                                                    ) {
                                                        Text(
                                                            text = stringResource(R.string.cd_media_open_app),
                                                            style = MaterialTheme.typography.labelLargeEmphasized,
                                                            color = scheme.primary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (mediaState.hasRealMetadata) {
                                            AudioWaveBars(
                                                isPlaying = mediaState.isPlaying,
                                                color = scheme.primary
                                            )
                                        }
                                    }
                                }

                                if (mediaState.hasTimeline) {
                                    val fraction = (mediaState.positionMs.toFloat() / mediaState.durationMs.coerceAtLeast(1L).toFloat())
                                        .coerceIn(0f, 1f)
                                    val animatedProgress by animateFloatAsState(
                                        targetValue = fraction,
                                        animationSpec = motion.defaultEffectsSpec(),
                                        label = "media_wavy_progress"
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(KromaSpacing.xs)) {
                                        LinearWavyProgressIndicator(
                                            progress = { animatedProgress },
                                            amplitude = { if (mediaState.isPlaying) 1f else 0f },
                                            color = scheme.primary,
                                            trackColor = scheme.surfaceContainerHighest,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("kroma_media_progress")
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = formatMediaTime(mediaState.positionMs),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = scheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = formatMediaTime(mediaState.durationMs),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = scheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onMediaPrevious()
                                        },
                                        modifier = Modifier.testTag("kroma_media_prev")
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sym_skip_previous),
                                            contentDescription = stringResource(R.string.cd_media_previous),
                                            tint = scheme.onSurface
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onMediaPlayPause()
                                        },
                                        modifier = Modifier
                                            .clip(KromaPillShape)
                                            .background(scheme.primary)
                                            .testTag("kroma_media_play_pause")
                                    ) {
                                        Icon(
                                            painter = painterResource(
                                                if (mediaState.isPlaying) {
                                                    R.drawable.ic_sym_pause_filled
                                                } else {
                                                    R.drawable.ic_sym_play_filled
                                                }
                                            ),
                                            contentDescription = stringResource(
                                                if (mediaState.isPlaying) R.string.cd_media_pause else R.string.cd_media_play
                                            ),
                                            tint = scheme.onPrimary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onMediaNext()
                                        },
                                        modifier = Modifier.testTag("kroma_media_next")
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sym_skip_next),
                                            contentDescription = stringResource(R.string.cd_media_next),
                                            tint = scheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    showEventPrimary && imminentEvent != null -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                            modifier = Modifier.testTag("kroma_event_capsule")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(KromaPillShape)
                                    .background(scheme.primary)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_sym_calendar_today),
                                    contentDescription = null,
                                    tint = scheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "${imminentEvent.formattedTime} · ${imminentEvent.title}",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 200.dp)
                            )
                        }
                        if (expanded) {
                            Spacer(modifier = Modifier.height(KromaSpacing.sm))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = KromaSpacing.touchTargetMin)
                                    .clip(KromaPillShape)
                                    .background(scheme.primaryContainer)
                                    .clickable {
                                        expanded = false
                                        onOpenCalendar()
                                    }
                                    .padding(horizontal = KromaSpacing.md)
                            ) {
                                Text(
                                    text = "Abrir calendario",
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = scheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    showChargingPrimary -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                            modifier = Modifier.testTag("kroma_charging_capsule")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(KromaPillShape)
                                    .background(scheme.primary)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_sym_battery_charging),
                                    contentDescription = null,
                                    tint = scheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "Cargando · ${devicePulse.batteryPercent}%",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = scheme.onSurface,
                                maxLines = 1
                            )
                        }
                        if (expanded) {
                            Spacer(modifier = Modifier.height(KromaSpacing.sm))
                            val chargeProgress = (devicePulse.batteryPercent / 100f).coerceIn(0f, 1f)
                            LinearWavyProgressIndicator(
                                progress = { chargeProgress },
                                color = scheme.primary,
                                trackColor = scheme.surfaceContainerHighest,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (devicePulse.torchOn) {
                                Spacer(modifier = Modifier.height(KromaSpacing.sm))
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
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

                    else -> {
                        // Focus timer or Torch live capsule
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
                                        if (focusRunning) R.drawable.ic_sym_timer_filled else R.drawable.ic_sym_flashlight
                                    ),
                                    contentDescription = null,
                                    tint = scheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = if (focusRunning) "Enfoque  $timerLabel" else "Linterna activa",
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
                                if (devicePulse.torchOn) {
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
    }
}

@Composable
private fun MediaArtworkThumb(
    mediaState: MediaIslandState,
    size: androidx.compose.ui.unit.Dp,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = if (size >= 48.dp) MaterialTheme.shapes.medium else KromaPillShape
    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(scheme.primaryContainer)
            .then(clickModifier)
    ) {
        if (mediaState.artwork != null) {
            Image(
                bitmap = mediaState.artwork,
                contentDescription = mediaState.title ?: "Abrir reproductor",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_sym_music_note),
                contentDescription = "Abrir reproductor",
                tint = scheme.onPrimaryContainer,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AudioWaveBars(
    isPlaying: Boolean,
    color: Color
) {
    val motion = MaterialTheme.motionScheme
    var step by remember { mutableStateOf(0) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                step = (step + 1) % 4
                delay(240L)
            }
        }
    }

    val targets = remember(isPlaying, step) {
        if (!isPlaying) {
            listOf(0.32f, 0.32f, 0.32f, 0.32f)
        } else {
            when (step) {
                0 -> listOf(0.45f, 0.95f, 0.60f, 0.85f)
                1 -> listOf(0.85f, 0.45f, 0.95f, 0.50f)
                2 -> listOf(0.55f, 0.80f, 0.40f, 0.95f)
                else -> listOf(0.95f, 0.55f, 0.80f, 0.45f)
            }
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(18.dp)
            .testTag("kroma_media_wave")
    ) {
        targets.forEachIndexed { idx, target ->
            val fraction by animateFloatAsState(
                targetValue = target,
                animationSpec = motion.fastSpatialSpec(),
                label = "wave_bar_$idx"
            )
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp * fraction)
                    .clip(KromaPillShape)
                    .background(color)
            )
        }
    }
}

private fun formatMediaTime(ms: Long): String {
    val totalSeconds = (ms / 1_000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
}

/**
 * Floating pill Dock built on Material 3 Expressive HorizontalFloatingToolbar
 * with localized frosted wallpaper blur, badges, and horizontal swipe to cycle Modes.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FloatingExpressiveDock(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    doubleTapShortcuts: Map<String, String>,
    notificationBadgesFlow: StateFlow<Map<String, AppNotificationBadge>>? = null,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onCycleMode: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockIconDp = (50f * settings.iconScale).dp
    val haptic = LocalHapticFeedback.current
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        FrostedPillContainer(
            wallpaperPreset = settings.wallpaperPreset,
            customWallpaperUri = settings.customWallpaperUri,
            materialStyle = settings.materialStyle,
            shape = KromaPillShape,
            modifier = Modifier
                .then(
                    if (settings.dockSwipeCyclesMode) {
                        Modifier.pointerInput(settings.activeProfile) {
                            detectHorizontalDragGestures(
                                onDragStart = { dragAccum = 0f },
                                onHorizontalDrag = { _, delta -> dragAccum += delta },
                                onDragEnd = {
                                    if (dragAccum > 64f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCycleMode(-1)
                                    } else if (dragAccum < -64f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCycleMode(1)
                                    }
                                    dragAccum = 0f
                                }
                            )
                        }
                    } else {
                        Modifier
                    }
                )
                .testTag("home_floating_dock")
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
                            notificationCount = app.notificationCount,
                            notificationBadgesFlow = notificationBadgesFlow,
                            showNotificationBadges = settings.showNotificationBadges,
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

/**
 * Thumb-reachable Bottom Search Pill:
 * - Matte translucent multi-stop gradient pulling dynamic tones from MaterialTheme.colorScheme.
 * - Tapping morphs smoothly from the bottom into Universal Search.
 * - Includes an accessible 48dp quick-drawer action button on the trailing end.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BottomSearchPill(
    settings: LauncherSettings,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        MatteGradientPillContainer(
            wallpaperPreset = settings.wallpaperPreset,
            customWallpaperUri = settings.customWallpaperUri,
            intensity = settings.searchPillIntensity,
            materialStyle = settings.materialStyle,
            shape = KromaPillShape,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenSearch()
                }
                .testTag("home_bottom_search_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = KromaSpacing.md, end = KromaSpacing.xs)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(KromaPillShape)
                        .background(scheme.primaryContainer.copy(alpha = 0.85f))
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_search),
                        contentDescription = stringResource(R.string.cd_open_search),
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenDrawer()
                    },
                    modifier = Modifier.testTag("home_search_pill_drawer_button")
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_apps),
                        contentDescription = stringResource(R.string.cd_open_drawer),
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Pixel-style floating context menu anchored directly at the long-press point on Home wallpaper.
 * Provides quick access to Wallpaper & style, Widgets, and Home screen settings.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PixelHomeLongPressMenu(
    expanded: Boolean,
    pressOffset: Offset,
    onDismiss: () -> Unit,
    onWallpaperAndStyle: () -> Unit,
    onWidgets: () -> Unit,
    onHomeSettings: () -> Unit
) {
    val density = LocalDensity.current
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val dpOffset = with(density) {
        DpOffset(
            x = pressOffset.x.toDp().coerceAtLeast(16.dp),
            y = pressOffset.y.toDp().coerceAtLeast(16.dp)
        )
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        offset = dpOffset,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = scheme.surfaceContainerHigh,
        modifier = Modifier.testTag("pixel_home_long_press_menu")
    ) {
        DropdownMenuItem(
            text = {
                Text(
                    text = "Fondo de pantalla y estilo",
                    style = MaterialTheme.typography.bodyLargeEmphasized,
                    color = scheme.onSurface
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_sym_wallpaper),
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            },
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onWallpaperAndStyle()
            },
            modifier = Modifier.testTag("home_menu_wallpaper")
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = "Widgets",
                    style = MaterialTheme.typography.bodyLargeEmphasized,
                    color = scheme.onSurface
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_sym_widgets),
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            },
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onWidgets()
            },
            modifier = Modifier.testTag("home_menu_widgets")
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = "Configuración de la pantalla principal",
                    style = MaterialTheme.typography.bodyLargeEmphasized,
                    color = scheme.onSurface
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_sym_tune),
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            },
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onHomeSettings()
            },
            modifier = Modifier.testTag("home_menu_settings")
        )
    }
}
