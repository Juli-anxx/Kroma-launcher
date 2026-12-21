package com.example.ui.screens

import android.graphics.Rect
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppInfo
import com.example.model.DevicePulse
import com.example.model.LauncherSettings
import com.example.ui.components.ExpressiveAppIcon
import com.example.ui.components.FrostedPillContainer
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Kroma 2026 Home Screen:
 * - Zero wrapping glass boxes around clock or icons; pure full-bleed wallpaper.
 * - Editorial Fraunces SemiBold Italic clock top-left with small date below.
 * - Live-only Magic Capsule (absent at rest; gelatinous spring morph when timer/music/torch is active).
 * - Direct 4-column app grid with plain soft-shadow labels.
 * - Floating translucent 4-app pill dock with localized wallpaper blur and zero bright border.
 * - Long-press empty space opens Kroma Settings with subtle haptic feedback.
 */
@Composable
fun HomeScreen(
    settings: LauncherSettings,
    dockApps: List<AppInfo>,
    homeApps: List<AppInfo>,
    doubleTapShortcuts: Map<String, String>,
    devicePulse: DevicePulse,
    focusRunning: Boolean,
    focusRemainingSeconds: Int,
    onToggleFocusTimer: () -> Unit,
    onToggleTorch: () -> Unit,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onOpenStudio: () -> Unit,
    onOpenFocusSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val hasLiveActivity = focusRunning || devicePulse.isMusicActive || devicePulse.torchOn

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen")
    ) {
        // Background-only long-press detector on empty wallpaper to open Kroma Settings
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenStudio()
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
                .padding(bottom = 14.dp)
        ) {
            // Live-only Magic Capsule — does NOT exist at rest; gelatinous spring morph when active
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 24.dp, end = 24.dp)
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

            // Editorial Clock: Fraunces SemiBold Italic, left-aligned, generous margin, zero box
            EditorialClock(
                nowMillis = nowMillis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 28.dp, end = 28.dp, top = if (hasLiveActivity) 18.dp else 44.dp)
            )

            // Pure breathing space — wallpaper fully visible without containers
            Spacer(modifier = Modifier.weight(1f))

            // 4-Column direct app grid over wallpaper (plain soft-shadow labels, zero boxes)
            if (homeApps.isNotEmpty()) {
                val scaledIconDp = (54f * settings.iconScale).dp
                val rows = homeApps.take(8).chunked(4)
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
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
                Spacer(modifier = Modifier.height(22.dp))
            }

            // Floating translucent 4-app pill dock with localized wallpaper blur and zero bright border
            if (dockApps.isNotEmpty()) {
                FloatingBlurDock(
                    apps = dockApps.take(4),
                    settings = settings,
                    doubleTapShortcuts = doubleTapShortcuts,
                    onLaunchApp = onLaunchApp,
                    onLaunchPackage = onLaunchPackage,
                    onLongPressApp = onLongPressApp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun EditorialClock(
    nowMillis: Long,
    modifier: Modifier = Modifier
) {
    val localeEs = remember { Locale("es", "ES") }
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
            color = Color.Black.copy(alpha = 0.38f),
            offset = Offset(0f, 3f),
            blurRadius = 14f
        )
    }

    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier.testTag("home_editorial_clock")
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.displayLarge.copy(shadow = textShadow),
            color = Color.White,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = dateText,
            style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
            color = Color.White.copy(alpha = 0.86f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Live-only Kroma Capsule:
 * Appears ONLY when Focus timer, music, or flashlight is active.
 * Expands and collapses with a physical gelatinous spring morph — never a linear fade.
 */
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
    val haptic = LocalHapticFeedback.current

    val mins = focusRemainingSeconds / 60
    val secs = focusRemainingSeconds % 60
    val timerLabel = String.format(Locale.ROOT, "%02d:%02d", mins, secs)

    val gelatinousSpring = spring<Float>(
        dampingRatio = 0.56f,
        stiffness = 340f
    )
    val gelatinousSizeSpring = spring<IntSize>(
        dampingRatio = 0.58f,
        stiffness = 320f
    )

    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(initialScale = 0.35f, animationSpec = gelatinousSpring) +
            expandIn(expandFrom = Alignment.Center, animationSpec = gelatinousSizeSpring),
        exit = scaleOut(targetScale = 0.35f, animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
            shrinkOut(shrinkTowards = Alignment.Center, animationSpec = spring(stiffness = Spring.StiffnessMedium))
    ) {
        FrostedPillContainer(
            wallpaperPreset = settings.wallpaperPreset,
            customWallpaperUri = settings.customWallpaperUri,
            shape = RoundedCornerShape(if (expanded) 28.dp else 50.dp),
            modifier = Modifier
                .animateContentSize(animationSpec = gelatinousSizeSpring)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    expanded = !expanded
                }
                .testTag("kroma_live_capsule")
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = if (expanded) 18.dp else 14.dp,
                    vertical = if (expanded) 14.dp else 9.dp
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(scheme.primary)
                    ) {
                        Icon(
                            imageVector = when {
                                focusRunning -> Icons.Rounded.Timer
                                isMusicActive -> Icons.Rounded.GraphicEq
                                else -> Icons.Rounded.FlashlightOn
                            },
                            contentDescription = null,
                            tint = scheme.onPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = when {
                            focusRunning -> "Enfoque  $timerLabel"
                            isMusicActive -> "Reproduciendo audio"
                            else -> "Linterna activa"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface,
                        maxLines = 1
                    )
                }

                if (expanded) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (focusRunning) {
                            IconButton(
                                onClick = onToggleFocusTimer,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(scheme.primary)
                            ) {
                                Icon(
                                    imageVector = if (focusRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_focus_play_pause),
                                    tint = scheme.onPrimary
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(scheme.surfaceContainerHighest)
                                    .clickable {
                                        expanded = false
                                        onOpenFocusSheet()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "Ver Enfoque",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = scheme.onSurface
                                )
                            }
                        }
                        if (torchOn) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(scheme.primaryContainer)
                                    .clickable {
                                        onToggleTorch()
                                        expanded = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "Apagar linterna",
                                    style = MaterialTheme.typography.labelLarge,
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

@Composable
private fun FloatingBlurDock(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    doubleTapShortcuts: Map<String, String>,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockIconDp = (52f * settings.iconScale).dp

    FrostedPillContainer(
        wallpaperPreset = settings.wallpaperPreset,
        customWallpaperUri = settings.customWallpaperUri,
        shape = RoundedCornerShape(34.dp),
        modifier = modifier.testTag("home_floating_dock")
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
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
