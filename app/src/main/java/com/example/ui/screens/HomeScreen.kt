package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwipeDown
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppInfo
import com.example.model.ClockStyle
import com.example.model.DevicePulse
import com.example.model.GlassStyle
import com.example.model.HomeLayoutMode
import com.example.model.HomeProfile
import com.example.model.LauncherFolder
import com.example.model.LauncherSettings
import com.example.model.QuickNote
import com.example.ui.components.ExpressiveAppIcon
import com.example.ui.components.ExpressiveGlassSurface
import com.example.ui.components.SmartFolderStrip
import com.example.ui.components.SmartStackWidget
import com.example.ui.theme.ExpressiveCloverShape
import com.example.ui.theme.ExpressiveCookieShape
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    allApps: List<AppInfo>,
    homeApps: List<AppInfo>,
    folders: List<LauncherFolder>,
    quickNotes: List<QuickNote>,
    doubleTapShortcuts: Map<String, String>,
    devicePulse: DevicePulse,
    focusRunning: Boolean,
    focusRemainingSeconds: Int,
    onToggleFocusTimer: () -> Unit,
    onToggleNoteCompleted: (String) -> Unit,
    onSelectProfile: (HomeProfile) -> Unit,
    onToggleOneHanded: () -> Unit,
    onOpenFolder: (String) -> Unit,
    onCreateFolder: (String) -> Unit,
    onToggleTorch: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenFocusHub: () -> Unit,
    onSwipeDown: () -> Unit,
    onSwipeUp: () -> Unit,
    onDoubleTapCanvas: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    var verticalDragSum by remember { mutableFloatStateOf(0f) }

    // One UI Reachability Mode: smooth animated top breathing zone pushing controls into lower thumb reach
    val oneHandTopSpace by animateDpAsState(
        targetValue = if (settings.oneHandedMode) 68.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "home_one_hand_top"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Background-only gesture canvas so foreground icons, buttons, and pills never lose touches
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(settings.doubleTapAction) {
                    detectTapGestures(onDoubleTap = { onDoubleTapCanvas() })
                }
                .pointerInput(settings.swipeDownAction, settings.swipeUpAction) {
                    detectVerticalDragGestures(
                        onDragStart = { verticalDragSum = 0f },
                        onVerticalDrag = { _, dragAmount -> verticalDragSum += dragAmount },
                        onDragEnd = {
                            when {
                                verticalDragSum > 110f -> onSwipeDown()
                                verticalDragSum < -110f -> onSwipeUp()
                            }
                            verticalDragSum = 0f
                        },
                        onDragCancel = { verticalDragSum = 0f }
                    )
                }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp, bottom = 10.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
        ) {
            // One UI Reachability editorial spacer header
            if (oneHandTopSpace > 2.dp) {
                Box(
                    contentAlignment = Alignment.BottomStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(oneHandTopSpace)
                        .padding(bottom = 8.dp)
                        .testTag("home_one_handed_header")
                ) {
                    Text(
                        text = "Kroma • ${settings.activeProfile.label}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
            }

            // Top bar: iOS Dynamic Island × M3 Expressive Live Capsule + Glass Studio trigger
            KromaDynamicIslandHeader(
                nowMillis = nowMillis,
                devicePulse = devicePulse,
                glassStyle = settings.glassStyle,
                activeProfile = settings.activeProfile,
                oneHandedMode = settings.oneHandedMode,
                focusRunning = focusRunning,
                focusRemainingSeconds = focusRemainingSeconds,
                onToggleFocusTimer = onToggleFocusTimer,
                onToggleTorch = onToggleTorch,
                onToggleOneHanded = onToggleOneHanded,
                onCycleProfile = {
                    val entries = HomeProfile.entries
                    val next = entries[(entries.indexOf(settings.activeProfile) + 1) % entries.size]
                    onSelectProfile(next)
                },
                onOpenFocusHub = onOpenFocusHub,
                onOpenStudio = onOpenStudio
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Sculpted Material 3 Expressive × Liquid Glass Clock
            ExpressiveClockSection(
                clockStyle = settings.clockStyle,
                glassStyle = settings.glassStyle,
                nowMillis = nowMillis,
                onClick = onOpenStudio
            )

            // Feature 1: Pilas de Widgets (Smart Stack — One UI / iOS)
            if (settings.showSmartStack) {
                Spacer(modifier = Modifier.height(10.dp))
                SmartStackWidget(
                    glassStyle = settings.glassStyle,
                    focusRemainingSeconds = focusRemainingSeconds,
                    focusRunning = focusRunning,
                    quickNotes = quickNotes,
                    devicePulse = devicePulse,
                    activeProfile = settings.activeProfile,
                    onToggleFocusTimer = onToggleFocusTimer,
                    onToggleNoteCompleted = onToggleNoteCompleted,
                    onSelectProfile = onSelectProfile,
                    onOpenFocusHub = onOpenFocusHub
                )
            }

            // Smart Launcher Icon Layout Canvas (Flower, Arch, Grid, Honeycomb)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                AnimatedContent(
                    targetState = settings.homeLayoutMode,
                    transitionSpec = {
                        (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                            scaleIn(
                                initialScale = 0.92f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )) togetherWith fadeOut()
                    },
                    label = "home_layout_switch"
                ) { layoutMode ->
                    val scaledIconDp = (54f * settings.iconScale).dp
                    when (layoutMode) {
                        HomeLayoutMode.FLOWER -> FlowerHomeLayout(
                            apps = homeApps,
                            settings = settings,
                            iconSize = scaledIconDp,
                            doubleTapShortcuts = doubleTapShortcuts,
                            onLaunchApp = onLaunchApp,
                            onLaunchPackage = onLaunchPackage,
                            onLongPressApp = onLongPressApp
                        )
                        HomeLayoutMode.ARCH -> ArchHomeLayout(
                            apps = homeApps,
                            settings = settings,
                            iconSize = scaledIconDp,
                            doubleTapShortcuts = doubleTapShortcuts,
                            onLaunchApp = onLaunchApp,
                            onLaunchPackage = onLaunchPackage,
                            onLongPressApp = onLongPressApp
                        )
                        HomeLayoutMode.GRID -> GridHomeLayout(
                            apps = homeApps,
                            settings = settings,
                            iconSize = scaledIconDp,
                            doubleTapShortcuts = doubleTapShortcuts,
                            onLaunchApp = onLaunchApp,
                            onLaunchPackage = onLaunchPackage,
                            onLongPressApp = onLongPressApp
                        )
                        HomeLayoutMode.HONEYCOMB -> HoneycombHomeLayout(
                            apps = homeApps,
                            settings = settings,
                            iconSize = scaledIconDp,
                            doubleTapShortcuts = doubleTapShortcuts,
                            onLaunchApp = onLaunchApp,
                            onLaunchPackage = onLaunchPackage,
                            onLongPressApp = onLongPressApp
                        )
                    }
                }
            }

            // Feature 3: Carpetas Expandibles / Pop-up Strip right above thumb search pill
            if (folders.isNotEmpty() || allApps.isNotEmpty()) {
                SmartFolderStrip(
                    folders = folders,
                    allApps = allApps,
                    glassStyle = settings.glassStyle,
                    iconShapeStyle = settings.iconShapeStyle,
                    onOpenFolder = onOpenFolder,
                    onLaunchApp = onLaunchApp,
                    onCreateFolder = onCreateFolder
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // iOS Spotlight × M3 Expressive Translucent Floating Search Pill
            if (settings.showSearchPillOnHome) {
                ExpressiveSearchPill(
                    glassStyle = settings.glassStyle,
                    onSearchClick = onOpenSearch,
                    onDrawerClick = onOpenDrawer,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * "Isla Kroma": iOS Dynamic Island meets Material 3 Expressive spring-morphing live capsule.
 * Tapping expands inline quick controls (Focus timer, Torch, Focus Hub) without leaving Home.
 */
@Composable
private fun KromaDynamicIslandHeader(
    nowMillis: Long,
    devicePulse: DevicePulse,
    glassStyle: GlassStyle,
    activeProfile: HomeProfile,
    oneHandedMode: Boolean,
    focusRunning: Boolean,
    focusRemainingSeconds: Int,
    onToggleFocusTimer: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleOneHanded: () -> Unit,
    onCycleProfile: () -> Unit,
    onOpenFocusHub: () -> Unit,
    onOpenStudio: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val greeting = remember(nowMillis) {
        val hour = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Buenos días"
            in 12..19 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }
    val mins = focusRemainingSeconds / 60
    val secs = focusRemainingSeconds % 60
    val timerLabel = String.format(Locale.ROOT, "%02d:%02d", mins, secs)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Dynamic Island Morphing Pill
            ExpressiveGlassSurface(
                glassStyle = glassStyle,
                shape = RoundedCornerShape(if (expanded) 26.dp else 50.dp),
                tintColor = if (focusRunning) scheme.tertiaryContainer else scheme.surfaceContainerLowest,
                contentColor = if (focusRunning) scheme.onTertiaryContainer else scheme.onSurface,
                alphaOverride = if (glassStyle == GlassStyle.LIQUID) 0.68f else 0.86f,
                onClick = { expanded = !expanded },
                modifier = Modifier
                    .weight(1f, fill = false)
                    .testTag("home_status_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (focusRunning) scheme.tertiary else scheme.primary)
                    ) {
                        Icon(
                            imageVector = if (focusRunning) Icons.Rounded.Timer else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (focusRunning) scheme.onTertiary else scheme.onPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (focusRunning) "Enfoque $timerLabel" else greeting,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = if (focusRunning) MonoFontFamily else MaterialTheme.typography.labelLarge.fontFamily
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = if (devicePulse.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = scheme.secondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${devicePulse.batteryPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = scheme.onSurfaceVariant
                    )
                    if (devicePulse.torchOn) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(scheme.secondary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Frosted Glass Kroma Studio Pill
            ExpressiveGlassSurface(
                glassStyle = glassStyle,
                shape = CircleShape,
                tintColor = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                alphaOverride = (glassStyle.surfaceAlpha + 0.16f).coerceAtMost(0.92f),
                onClick = onOpenStudio,
                modifier = Modifier.testTag("home_studio_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = stringResource(R.string.cd_open_studio),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Studio",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Expanded Dynamic Island Live Control Drawer
        AnimatedVisibility(visible = expanded) {
            ExpressiveGlassSurface(
                glassStyle = glassStyle,
                shape = RoundedCornerShape(28.dp),
                tintColor = scheme.surfaceContainerLowest,
                alphaOverride = (glassStyle.surfaceAlpha + 0.24f).coerceAtMost(0.92f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .testTag("dynamic_island_expanded")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Quick Pomodoro Play/Pause pill
                        ExpressiveGlassSurface(
                            glassStyle = glassStyle,
                            shape = RoundedCornerShape(20.dp),
                            tintColor = if (focusRunning) scheme.tertiary else scheme.primaryContainer,
                            contentColor = if (focusRunning) scheme.onTertiary else scheme.onPrimaryContainer,
                            alphaOverride = 0.88f,
                            onClick = onToggleFocusTimer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = if (focusRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_focus_play_pause),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = timerLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily)
                                )
                            }
                        }

                        // Quick Torch pill
                        ExpressiveGlassSurface(
                            glassStyle = glassStyle,
                            shape = RoundedCornerShape(20.dp),
                            tintColor = if (devicePulse.torchOn) scheme.secondary else scheme.surfaceContainerHigh,
                            contentColor = if (devicePulse.torchOn) scheme.onSecondary else scheme.onSurface,
                            alphaOverride = 0.86f,
                            onClick = onToggleTorch,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = if (devicePulse.torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                    contentDescription = stringResource(R.string.cd_toggle_flashlight),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Linterna",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        // Open Focus Hub button
                        ExpressiveGlassSurface(
                            glassStyle = glassStyle,
                            shape = CircleShape,
                            tintColor = scheme.surfaceContainerHigh,
                            contentColor = scheme.primary,
                            alphaOverride = 0.85f,
                            onClick = {
                                expanded = false
                                onOpenFocusHub()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Rounded.Widgets,
                                    contentDescription = "Abrir Enfoque",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Row 2: One-Handed Mode toggle + Active Routine Profile cycle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ExpressiveGlassSurface(
                            glassStyle = glassStyle,
                            shape = RoundedCornerShape(20.dp),
                            tintColor = if (oneHandedMode) scheme.primary else scheme.surfaceContainerHigh,
                            contentColor = if (oneHandedMode) scheme.onPrimary else scheme.onSurface,
                            alphaOverride = 0.86f,
                            onClick = onToggleOneHanded,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("island_one_hand_toggle")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwipeDown,
                                    contentDescription = "Modo Una Mano",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (oneHandedMode) "Una mano ON" else "Una mano",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }

                        ExpressiveGlassSurface(
                            glassStyle = glassStyle,
                            shape = RoundedCornerShape(20.dp),
                            tintColor = scheme.secondaryContainer,
                            contentColor = scheme.onSecondaryContainer,
                            alphaOverride = 0.88f,
                            onClick = onCycleProfile,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("island_profile_cycle")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = activeProfile.icon,
                                    contentDescription = "Cambiar rutina",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = activeProfile.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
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
private fun ExpressiveClockSection(
    clockStyle: ClockStyle,
    glassStyle: GlassStyle,
    nowMillis: Long,
    onClick: () -> Unit
) {
    val localeEs = remember { Locale("es", "ES") }
    val hours = remember(nowMillis) { SimpleDateFormat("HH", localeEs).format(Date(nowMillis)) }
    val minutes = remember(nowMillis) { SimpleDateFormat("mm", localeEs).format(Date(nowMillis)) }
    val dateLabel = remember(nowMillis) {
        SimpleDateFormat("EEEE, d 'de' MMMM", localeEs)
            .format(Date(nowMillis))
            .replaceFirstChar { it.uppercase(localeEs) }
    }
    val dayNumber = remember(nowMillis) { SimpleDateFormat("d", localeEs).format(Date(nowMillis)) }
    val monthShort = remember(nowMillis) {
        SimpleDateFormat("MMM", localeEs).format(Date(nowMillis)).uppercase(localeEs)
    }

    val scheme = MaterialTheme.colorScheme

    AnimatedContent(
        targetState = clockStyle,
        label = "clock_style_transition"
    ) { style ->
        when (style) {
            ClockStyle.EDITORIAL -> {
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .clickable(onClick = onClick)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("home_clock_editorial")
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = hours,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 80.sp,
                                lineHeight = 76.sp
                            ),
                            color = scheme.primary
                        )
                        Text(
                            text = ":",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 68.sp,
                                lineHeight = 72.sp
                            ),
                            color = scheme.secondary.copy(alpha = 0.85f)
                        )
                        Text(
                            text = minutes,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 80.sp,
                                lineHeight = 76.sp
                            ),
                            color = scheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    ExpressiveGlassSurface(
                        glassStyle = glassStyle,
                        shape = RoundedCornerShape(18.dp),
                        tintColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer,
                        alphaOverride = (glassStyle.surfaceAlpha + 0.14f).coerceAtMost(0.90f)
                    ) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            ClockStyle.PILL_DUAL -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_clock_pill")
                ) {
                    ExpressiveGlassSurface(
                        glassStyle = glassStyle,
                        shape = RoundedCornerShape(32.dp),
                        tintColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer,
                        alphaOverride = (glassStyle.surfaceAlpha + 0.14f).coerceAtMost(0.90f),
                        onClick = onClick,
                        modifier = Modifier.weight(1.4f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                            Text(
                                text = "$hours:$minutes",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    ExpressiveGlassSurface(
                        glassStyle = glassStyle,
                        shape = ExpressiveCloverShape,
                        tintColor = scheme.secondaryContainer,
                        contentColor = scheme.onSecondaryContainer,
                        alphaOverride = (glassStyle.surfaceAlpha + 0.18f).coerceAtMost(0.92f),
                        onClick = onClick,
                        modifier = Modifier.size(96.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = dayNumber,
                                style = MaterialTheme.typography.headlineLarge
                            )
                            Text(
                                text = monthShort,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            ClockStyle.ORGANIC_BLOB -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_clock_organic")
                ) {
                    ExpressiveGlassSurface(
                        glassStyle = glassStyle,
                        shape = ExpressiveCookieShape,
                        tintColor = scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurface,
                        alphaOverride = (glassStyle.surfaceAlpha + 0.16f).coerceAtMost(0.90f),
                        borderWidth = 1.4.dp,
                        onClick = onClick,
                        modifier = Modifier.size(164.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize().padding(16.dp)
                        ) {
                            Text(
                                text = "$hours:$minutes",
                                style = MaterialTheme.typography.displaySmall,
                                color = scheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$dayNumber $monthShort",
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlowerHomeLayout(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    iconSize: Dp,
    doubleTapShortcuts: Map<String, String>,
    onLaunchApp: (AppInfo) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit
) {
    if (apps.isEmpty()) {
        EmptyHomeHint(settings.glassStyle)
        return
    }

    val centerApp = apps.first()
    val petalApps = apps.drop(1).take(6)

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_layout_flower")
    ) {
        val minDimDp = if (maxWidth < maxHeight) maxWidth else maxHeight
        val radiusDp = (minDimDp * 0.34f).coerceIn(96.dp, 138.dp)
        val radiusPx = with(LocalDensity.current) { radiusDp.toPx() }

        // Luminous Liquid Glass organic halo behind Smart Flower petals
        Box(
            modifier = Modifier
                .size((radiusDp * 2.0f).coerceAtMost(256.dp))
                .clip(ExpressiveCookieShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = settings.glassStyle.specularAlpha),
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        )
                    ),
                    shape = ExpressiveCookieShape
                )
        )

        val centerSecondary = doubleTapShortcuts[centerApp.packageName]
        ExpressiveAppIcon(
            app = centerApp,
            iconShapeStyle = settings.iconShapeStyle,
            iconSize = iconSize + 8.dp,
            showLabel = settings.showHomeLabels,
            themedIcons = settings.themedIcons,
            glassStyle = settings.glassStyle,
            hasDoubleTapShortcut = centerSecondary != null,
            onClick = { onLaunchApp(centerApp) },
            onDoubleClick = centerSecondary?.let { pkg -> { onLaunchPackage(pkg) } },
            onLongClick = { onLongPressApp(centerApp) }
        )

        petalApps.forEachIndexed { index, app ->
            val angleRad = (-PI / 2.0) + (2.0 * PI * index / petalApps.size.coerceAtLeast(1))
            val dx = (radiusPx * cos(angleRad)).roundToInt()
            val dy = (radiusPx * sin(angleRad)).roundToInt()
            val secondaryPkg = doubleTapShortcuts[app.packageName]

            ExpressiveAppIcon(
                app = app,
                iconShapeStyle = settings.iconShapeStyle,
                iconSize = iconSize,
                showLabel = settings.showHomeLabels,
                themedIcons = settings.themedIcons,
                glassStyle = settings.glassStyle,
                hasDoubleTapShortcut = secondaryPkg != null,
                onClick = { onLaunchApp(app) },
                onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                onLongClick = { onLongPressApp(app) },
                modifier = Modifier.offset { IntOffset(dx, dy) }
            )
        }
    }
}

@Composable
private fun ArchHomeLayout(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    iconSize: Dp,
    doubleTapShortcuts: Map<String, String>,
    onLaunchApp: (AppInfo) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit
) {
    if (apps.isEmpty()) {
        EmptyHomeHint(settings.glassStyle)
        return
    }
    val visible = apps.take(7)

    BoxWithConstraints(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 16.dp)
            .testTag("home_layout_arch")
    ) {
        val density = LocalDensity.current
        val radiusX = with(density) { (maxWidth * 0.37f).coerceIn(108.dp, 168.dp).toPx() }
        val radiusY = with(density) { (maxHeight * 0.38f).coerceIn(76.dp, 134.dp).toPx() }
        val liftPx = with(density) { 36.dp.toPx() }

        val inner = visible.take(3)
        val outer = visible.drop(3)

        outer.forEachIndexed { idx, app ->
            val t = if (outer.size == 1) 0.5f else idx.toFloat() / (outer.size - 1).toFloat()
            val angle = PI * (1.0 - t)
            val dx = (radiusX * cos(angle)).roundToInt()
            val dy = (-radiusY * sin(angle) - liftPx).roundToInt()
            val secondaryPkg = doubleTapShortcuts[app.packageName]

            ExpressiveAppIcon(
                app = app,
                iconShapeStyle = settings.iconShapeStyle,
                iconSize = iconSize,
                showLabel = settings.showHomeLabels,
                themedIcons = settings.themedIcons,
                glassStyle = settings.glassStyle,
                hasDoubleTapShortcut = secondaryPkg != null,
                onClick = { onLaunchApp(app) },
                onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                onLongClick = { onLongPressApp(app) },
                modifier = Modifier.offset { IntOffset(dx, dy) }
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            inner.forEach { app ->
                val secondaryPkg = doubleTapShortcuts[app.packageName]
                ExpressiveAppIcon(
                    app = app,
                    iconShapeStyle = settings.iconShapeStyle,
                    iconSize = iconSize + 2.dp,
                    showLabel = settings.showHomeLabels,
                    themedIcons = settings.themedIcons,
                    glassStyle = settings.glassStyle,
                    hasDoubleTapShortcut = secondaryPkg != null,
                    onClick = { onLaunchApp(app) },
                    onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                    onLongClick = { onLongPressApp(app) }
                )
            }
        }
    }
}

@Composable
private fun GridHomeLayout(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    iconSize: Dp,
    doubleTapShortcuts: Map<String, String>,
    onLaunchApp: (AppInfo) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit
) {
    if (apps.isEmpty()) {
        EmptyHomeHint(settings.glassStyle)
        return
    }
    val rows = apps.take(12).chunked(4)

    ExpressiveGlassSurface(
        glassStyle = settings.glassStyle,
        shape = RoundedCornerShape(34.dp),
        tintColor = MaterialTheme.colorScheme.surfaceContainerLow,
        alphaOverride = (settings.glassStyle.surfaceAlpha - 0.06f).coerceAtLeast(0.28f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_layout_grid")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 18.dp, horizontal = 10.dp)
        ) {
            rows.forEach { rowApps ->
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowApps.forEach { app ->
                        val secondaryPkg = doubleTapShortcuts[app.packageName]
                        ExpressiveAppIcon(
                            app = app,
                            iconShapeStyle = settings.iconShapeStyle,
                            iconSize = iconSize,
                            showLabel = settings.showHomeLabels,
                            themedIcons = settings.themedIcons,
                            glassStyle = settings.glassStyle,
                            hasDoubleTapShortcut = secondaryPkg != null,
                            onClick = { onLaunchApp(app) },
                            onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                            onLongClick = { onLongPressApp(app) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoneycombHomeLayout(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    iconSize: Dp,
    doubleTapShortcuts: Map<String, String>,
    onLaunchApp: (AppInfo) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit
) {
    if (apps.isEmpty()) {
        EmptyHomeHint(settings.glassStyle)
        return
    }
    val row1 = apps.take(3)
    val row2 = apps.drop(3).take(4)
    val row3 = apps.drop(7).take(3)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_layout_honeycomb")
    ) {
        listOf(row1, row2, row3).filter { it.isNotEmpty() }.forEach { rowApps ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowApps.forEach { app ->
                    val secondaryPkg = doubleTapShortcuts[app.packageName]
                    ExpressiveAppIcon(
                        app = app,
                        iconShapeStyle = settings.iconShapeStyle,
                        iconSize = iconSize,
                        showLabel = settings.showHomeLabels,
                        themedIcons = settings.themedIcons,
                        glassStyle = settings.glassStyle,
                        hasDoubleTapShortcut = secondaryPkg != null,
                        onClick = { onLaunchApp(app) },
                        onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                        onLongClick = { onLongPressApp(app) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHomeHint(glassStyle: GlassStyle) {
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(28.dp),
        tintColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "Mantén pulsada cualquier app en el cajón para fijarla aquí.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )
    }
}

@Composable
private fun ExpressiveSearchPill(
    glassStyle: GlassStyle,
    onSearchClick: () -> Unit,
    onDrawerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(32.dp),
        tintColor = scheme.surfaceContainerHighest,
        alphaOverride = (glassStyle.surfaceAlpha + 0.14f).coerceAtMost(0.90f),
        onClick = onSearchClick,
        modifier = modifier.testTag("home_search_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(scheme.primary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.cd_open_search),
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.search_placeholder),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface.copy(alpha = 0.80f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onDrawerClick,
                modifier = Modifier.testTag("home_quick_drawer_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = stringResource(R.string.cd_open_drawer),
                    tint = scheme.primary
                )
            }
        }
    }
}
