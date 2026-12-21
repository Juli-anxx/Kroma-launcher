package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EdgePanelSide
import com.example.model.GestureAction
import com.example.model.HomeProfile
import com.example.model.IconShapeStyle
import com.example.model.InstalledIconPack
import com.example.model.LauncherSettings
import com.example.model.ThemeMode
import com.example.model.WallpaperPreset
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaShapes
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.toComposeShape
import com.example.ui.theme.wallpaperSwatchGradient
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class StudioRailSection(
    val label: String,
    @DrawableRes val iconRes: Int
) {
    APPEARANCE("Apariencia", R.drawable.ic_sym_wallpaper),
    ICONS("Iconos", R.drawable.ic_sym_palette),
    SYSTEM("Sistema", R.drawable.ic_sym_tune)
}

/**
 * Kroma Expressive Settings:
 * - MediumFlexibleTopAppBar, Carousels, Connected ToggleButtons, Slider, SegmentedListItem.
 * - Includes Wallpapers, Modes (Casa/Trabajo/Noche + auto schedule), Icon Shapes & Packs,
 *   Gestures & Edge Panel, Notification Badges, Calendar live line permission, and SAF Backup/Restore.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun KromaStudioOverlay(
    settings: LauncherSettings,
    installedIconPacks: List<InstalledIconPack> = emptyList(),
    hasNotificationAccess: Boolean = false,
    hasCalendarPermission: Boolean = false,
    hasAccessibilityAccess: Boolean = false,
    initialTab: Int = 0,
    onClose: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenMediaAccessDialog: () -> Unit = {},
    onOpenAccessibilityDialog: () -> Unit = {},
    onRequestCalendarPermission: () -> Unit = {},
    onSelectProfile: (HomeProfile) -> Unit = {},
    onSetAutoProfileByTime: (Boolean) -> Unit = {},
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onPickCustomWallpaperUri: (String) -> Unit,
    onSelectIconShape: (IconShapeStyle) -> Unit,
    onSelectIconPack: (String?) -> Unit = {},
    onSetIconScale: (Float) -> Unit,
    onSetShowHomeLabels: (Boolean) -> Unit,
    onSetShowNotificationBadges: (Boolean) -> Unit = {},
    onSetThemedIcons: (Boolean) -> Unit,
    onSetEdgePanelEnabled: (Boolean) -> Unit = {},
    onSetEdgePanelSide: (EdgePanelSide) -> Unit = {},
    onSetSwipeDownAction: (GestureAction) -> Unit = {},
    onSetDoubleTapAction: (GestureAction) -> Unit = {},
    onSetDockSwipeCyclesMode: (Boolean) -> Unit = {},
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    onOpenVaultPinSetup: () -> Unit,
    onOpenFocusSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val scheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val haptic = LocalHapticFeedback.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var showAdvanced by rememberSaveable { mutableStateOf(false) }
    var selectedRailIndex by rememberSaveable(initialTab) {
        mutableIntStateOf(if (initialTab == 0) 0 else 1)
    }

    val listState = rememberLazyListState()
    LaunchedEffect(initialTab) {
        if (initialTab == 1) {
            listState.animateScrollToItem(index = 1)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickCustomWallpaperUri(uri.toString())
        }
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (showAdvanced) 180f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "advanced_chevron"
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .testTag("kroma_studio_overlay"),
        containerColor = scheme.surface,
        topBar = {
            MediumFlexibleTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.studio_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                subtitle = {
                    Text(
                        text = stringResource(R.string.studio_subtitle),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClose()
                        },
                        modifier = Modifier.testTag("studio_close_button")
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sym_close),
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = scheme.surface,
                    scrolledContainerColor = scheme.surfaceContainerLow,
                    titleContentColor = scheme.onSurface,
                    navigationIconContentColor = scheme.onSurface
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            val isWide = maxWidth >= 600.dp

            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = scheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .testTag("studio_navigation_rail")
                    ) {
                        Spacer(modifier = Modifier.height(KromaSpacing.md))
                        StudioRailSection.entries.forEachIndexed { idx, section ->
                            val selected = selectedRailIndex == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedRailIndex = idx
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(section.iconRes),
                                        contentDescription = section.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = section.label,
                                        style = if (selected) {
                                            MaterialTheme.typography.labelMediumEmphasized
                                        } else {
                                            MaterialTheme.typography.labelMedium
                                        }
                                    )
                                }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 680.dp)
                                .testTag("studio_list"),
                            contentPadding = PaddingValues(horizontal = KromaSpacing.lg, vertical = KromaSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
                        ) {
                            when (StudioRailSection.entries[selectedRailIndex]) {
                                StudioRailSection.APPEARANCE -> {
                                    item {
                                        WallpaperCarouselSection(
                                            selectedPreset = settings.wallpaperPreset,
                                            onSelectWallpaper = { preset ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (preset == WallpaperPreset.CUSTOM_PHOTO) {
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(
                                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                                        )
                                                    )
                                                } else {
                                                    onSelectWallpaper(preset)
                                                }
                                            }
                                        )
                                    }
                                    item {
                                        ModesSection(
                                            activeProfile = settings.activeProfile,
                                            autoProfileByTime = settings.autoProfileByTime,
                                            onSelectProfile = onSelectProfile,
                                            onSetAutoProfileByTime = onSetAutoProfileByTime
                                        )
                                    }
                                    item {
                                        ThemeModeSection(
                                            selectedMode = settings.themeMode,
                                            onSelectThemeMode = { mode ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectThemeMode(mode)
                                            }
                                        )
                                    }
                                }

                                StudioRailSection.ICONS -> {
                                    item {
                                        IconsCustomizationSection(
                                            settings = settings,
                                            installedIconPacks = installedIconPacks,
                                            onSelectIconShape = { style ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectIconShape(style)
                                            },
                                            onSelectIconPack = { pkg ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectIconPack(pkg)
                                            },
                                            onSetIconScale = onSetIconScale,
                                            onSetShowHomeLabels = { checked ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSetShowHomeLabels(checked)
                                            },
                                            onSetShowNotificationBadges = onSetShowNotificationBadges
                                        )
                                    }
                                }

                                StudioRailSection.SYSTEM -> {
                                    item {
                                        DefaultLauncherSegmentedCard(
                                            hasNotificationAccess = hasNotificationAccess,
                                            hasCalendarPermission = hasCalendarPermission,
                                            onSetDefaultLauncher = onSetDefaultLauncher,
                                            onOpenMediaAccessDialog = onOpenMediaAccessDialog,
                                            onRequestCalendarPermission = onRequestCalendarPermission
                                        )
                                    }
                                    item {
                                        GesturesAndEdgeSection(
                                            settings = settings,
                                            hasAccessibilityAccess = hasAccessibilityAccess,
                                            onSetEdgePanelEnabled = onSetEdgePanelEnabled,
                                            onSetEdgePanelSide = onSetEdgePanelSide,
                                            onSetSwipeDownAction = onSetSwipeDownAction,
                                            onSetDoubleTapAction = onSetDoubleTapAction,
                                            onSetDockSwipeCyclesMode = onSetDockSwipeCyclesMode,
                                            onOpenAccessibilityDialog = onOpenAccessibilityDialog
                                        )
                                    }
                                    item {
                                        BackupRestoreSection(
                                            onExportBackup = onExportBackup,
                                            onImportBackup = onImportBackup
                                        )
                                    }
                                    item {
                                        AdvancedSettingsSection(
                                            settings = settings,
                                            expanded = true,
                                            chevronRotation = 180f,
                                            onToggleExpand = { showAdvanced = !showAdvanced },
                                            onSetThemedIcons = onSetThemedIcons,
                                            onOpenVaultPinSetup = onOpenVaultPinSetup,
                                            onOpenFocusSheet = onOpenFocusSheet
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .testTag("studio_list"),
                        contentPadding = PaddingValues(horizontal = KromaSpacing.lg, vertical = KromaSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
                    ) {
                        item(key = "wallpapers") {
                            WallpaperCarouselSection(
                                selectedPreset = settings.wallpaperPreset,
                                onSelectWallpaper = { preset ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (preset == WallpaperPreset.CUSTOM_PHOTO) {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    } else {
                                        onSelectWallpaper(preset)
                                    }
                                }
                            )
                        }

                        item(key = "modes") {
                            ModesSection(
                                activeProfile = settings.activeProfile,
                                autoProfileByTime = settings.autoProfileByTime,
                                onSelectProfile = onSelectProfile,
                                onSetAutoProfileByTime = onSetAutoProfileByTime
                            )
                        }

                        item(key = "theme") {
                            ThemeModeSection(
                                selectedMode = settings.themeMode,
                                onSelectThemeMode = { mode ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectThemeMode(mode)
                                }
                            )
                        }

                        item(key = "icons") {
                            IconsCustomizationSection(
                                settings = settings,
                                installedIconPacks = installedIconPacks,
                                onSelectIconShape = { style ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectIconShape(style)
                                },
                                onSelectIconPack = { pkg ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectIconPack(pkg)
                                },
                                onSetIconScale = onSetIconScale,
                                onSetShowHomeLabels = { checked ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSetShowHomeLabels(checked)
                                },
                                onSetShowNotificationBadges = onSetShowNotificationBadges
                            )
                        }

                        item(key = "gestures_edge") {
                            GesturesAndEdgeSection(
                                settings = settings,
                                hasAccessibilityAccess = hasAccessibilityAccess,
                                onSetEdgePanelEnabled = onSetEdgePanelEnabled,
                                onSetEdgePanelSide = onSetEdgePanelSide,
                                onSetSwipeDownAction = onSetSwipeDownAction,
                                onSetDoubleTapAction = onSetDoubleTapAction,
                                onSetDockSwipeCyclesMode = onSetDockSwipeCyclesMode,
                                onOpenAccessibilityDialog = onOpenAccessibilityDialog
                            )
                        }

                        item(key = "default_launcher") {
                            DefaultLauncherSegmentedCard(
                                hasNotificationAccess = hasNotificationAccess,
                                hasCalendarPermission = hasCalendarPermission,
                                onSetDefaultLauncher = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSetDefaultLauncher()
                                },
                                onOpenMediaAccessDialog = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenMediaAccessDialog()
                                },
                                onRequestCalendarPermission = onRequestCalendarPermission
                            )
                        }

                        item(key = "backup_restore") {
                            BackupRestoreSection(
                                onExportBackup = onExportBackup,
                                onImportBackup = onImportBackup
                            )
                        }

                        item(key = "advanced") {
                            AdvancedSettingsSection(
                                settings = settings,
                                expanded = showAdvanced,
                                chevronRotation = chevronRotation,
                                onToggleExpand = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showAdvanced = !showAdvanced
                                },
                                onSetThemedIcons = { checked ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSetThemedIcons(checked)
                                },
                                onOpenVaultPinSetup = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenVaultPinSetup()
                                },
                                onOpenFocusSheet = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenFocusSheet()
                                }
                            )
                        }

                        item(key = "bottom_spacer") {
                            Spacer(modifier = Modifier.height(KromaSpacing.lg))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ModesSection(
    activeProfile: HomeProfile,
    autoProfileByTime: Boolean,
    onSelectProfile: (HomeProfile) -> Unit,
    onSetAutoProfileByTime: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val modes = HomeProfile.primaryModes

    SettingsSectionCard(
        title = "Modos de pantalla",
        subtitle = "Cambia apps de Inicio, fondo, acento y widgets según tu momento"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
        ) {
            modes.forEachIndexed { index, mode ->
                val selected = activeProfile == mode
                val shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
                ToggleButton(
                    checked = selected,
                    onCheckedChange = { onSelectProfile(mode) },
                    shapes = shapes,
                    colors = ToggleButtonDefaults.colors(
                        containerColor = scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurfaceVariant,
                        checkedContainerColor = scheme.primaryContainer,
                        checkedContentColor = scheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(KromaSpacing.touchTargetMin)
                        .semantics { role = Role.RadioButton }
                        .testTag("studio_mode_${mode.name.lowercase()}")
                ) {
                    Icon(
                        painter = painterResource(if (selected) R.drawable.ic_sym_check else mode.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = mode.label,
                        style = if (selected) {
                            MaterialTheme.typography.labelLargeEmphasized
                        } else {
                            MaterialTheme.typography.labelLarge
                        }
                    )
                }
            }
        }

        SegmentedListItem(
            onClick = { onSetAutoProfileByTime(!autoProfileByTime) },
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
            colors = ListItemDefaults.segmentedColors(
                containerColor = scheme.surfaceContainer,
                contentColor = scheme.onSurface
            ),
            supportingContent = {
                Text(
                    text = "Trabajo (9–17h), Casa (18–20h), Noche (21–5h)",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            },
            trailingContent = {
                Switch(
                    checked = autoProfileByTime,
                    onCheckedChange = onSetAutoProfileByTime,
                    modifier = Modifier.testTag("studio_auto_mode_switch")
                )
            }
        ) {
            Text(
                text = "Cambio automático por horario",
                style = MaterialTheme.typography.bodyMediumEmphasized
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun GesturesAndEdgeSection(
    settings: LauncherSettings,
    hasAccessibilityAccess: Boolean,
    onSetEdgePanelEnabled: (Boolean) -> Unit,
    onSetEdgePanelSide: (EdgePanelSide) -> Unit,
    onSetSwipeDownAction: (GestureAction) -> Unit,
    onSetDoubleTapAction: (GestureAction) -> Unit,
    onSetDockSwipeCyclesMode: (Boolean) -> Unit,
    onOpenAccessibilityDialog: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    val swipeDownOptions = listOf(GestureAction.OPEN_SEARCH, GestureAction.EXPAND_NOTIFICATIONS)
    val doubleTapOptions = listOf(GestureAction.SLEEP_SCREEN, GestureAction.OPEN_SEARCH, GestureAction.TOGGLE_TORCH)

    SettingsSectionCard(
        title = "Gestos y Panel de borde",
        subtitle = "Control rápido inspirado en gestos de una sola mano"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            SegmentedListItem(
                onClick = { onSetEdgePanelEnabled(!settings.edgePanelEnabled) },
                shapes = ListItemDefaults.segmentedShapes(index = 0, count = 5),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Apps rápidas, modos y portapapeles desde el borde (${settings.edgePanelSide.label})",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.edgePanelEnabled,
                        onCheckedChange = onSetEdgePanelEnabled,
                        modifier = Modifier.testTag("studio_edge_panel_switch")
                    )
                }
            ) {
                Text(
                    text = "Panel lateral Edge",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = {
                    val nextSide = if (settings.edgePanelSide == EdgePanelSide.RIGHT) {
                        EdgePanelSide.LEFT
                    } else {
                        EdgePanelSide.RIGHT
                    }
                    onSetEdgePanelSide(nextSide)
                },
                shapes = ListItemDefaults.segmentedShapes(index = 1, count = 5),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Lado actual: ${settings.edgePanelSide.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Text(
                        text = "Cambiar",
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = scheme.primary
                    )
                }
            ) {
                Text(
                    text = "Posición del panel lateral",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = {
                    val idx = swipeDownOptions.indexOf(settings.swipeDownAction).coerceAtLeast(0)
                    onSetSwipeDownAction(swipeDownOptions[(idx + 1) % swipeDownOptions.size])
                },
                shapes = ListItemDefaults.segmentedShapes(index = 2, count = 5),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = settings.swipeDownAction.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.primary
                    )
                },
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_chevron_right),
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant
                    )
                }
            ) {
                Text(
                    text = "Deslizar hacia abajo",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = {
                    val idx = doubleTapOptions.indexOf(settings.doubleTapAction).coerceAtLeast(0)
                    onSetDoubleTapAction(doubleTapOptions[(idx + 1) % doubleTapOptions.size])
                },
                shapes = ListItemDefaults.segmentedShapes(index = 3, count = 5),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    val suffix = if (settings.doubleTapAction == GestureAction.SLEEP_SCREEN && !hasAccessibilityAccess) {
                        " (requiere servicio)"
                    } else {
                        ""
                    }
                    Text(
                        text = "${settings.doubleTapAction.label}$suffix",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.primary
                    )
                },
                trailingContent = {
                    if (!hasAccessibilityAccess) {
                        Text(
                            text = "Activar",
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = scheme.primary,
                            modifier = Modifier.clickable(onClick = onOpenAccessibilityDialog)
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_sym_check),
                            contentDescription = null,
                            tint = scheme.primary
                        )
                    }
                }
            ) {
                Text(
                    text = "Doble toque en fondo vacío",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = { onSetDockSwipeCyclesMode(!settings.dockSwipeCyclesMode) },
                shapes = ListItemDefaults.segmentedShapes(index = 4, count = 5),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Deslizar horizontal en el dock cambia entre Casa, Trabajo y Noche",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.dockSwipeCyclesMode,
                        onCheckedChange = onSetDockSwipeCyclesMode
                    )
                }
            ) {
                Text(
                    text = "Cambiar modo desde el dock",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BackupRestoreSection(
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    SettingsSectionCard(
        title = "Copia de seguridad",
        subtitle = "Guarda o restaura toda tu configuración, modos, pilas y carpetas en JSON"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            SegmentedListItem(
                onClick = onExportBackup,
                shapes = ListItemDefaults.segmentedShapes(index = 0, count = 2),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_backup),
                        contentDescription = null,
                        tint = scheme.primary
                    )
                },
                supportingContent = {
                    Text(
                        text = "Exportar archivo .json en la carpeta que elijas",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.testTag("studio_export_backup")
            ) {
                Text(
                    text = "Guardar copia de seguridad",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
            SegmentedListItem(
                onClick = onImportBackup,
                shapes = ListItemDefaults.segmentedShapes(index = 1, count = 2),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_refresh),
                        contentDescription = null,
                        tint = scheme.primary
                    )
                },
                supportingContent = {
                    Text(
                        text = "Recuperar una copia previa desde tu dispositivo",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.testTag("studio_import_backup")
            ) {
                Text(
                    text = "Restaurar copia de seguridad",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun WallpaperCarouselSection(
    selectedPreset: WallpaperPreset,
    onSelectWallpaper: (WallpaperPreset) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val presets = WallpaperPreset.entries
    val carouselState = rememberCarouselState { presets.size }

    SettingsSectionCard(
        title = "Fondo",
        subtitle = "El color dinámico se adapta al fondo elegido"
    ) {
        HorizontalMultiBrowseCarousel(
            state = carouselState,
            preferredItemWidth = 112.dp,
            itemSpacing = KromaSpacing.sm,
            contentPadding = PaddingValues(vertical = KromaSpacing.xs),
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .testTag("studio_wallpaper_carousel")
        ) { index ->
            val preset = presets[index]
            val selected = selectedPreset == preset
            val gradient = wallpaperSwatchGradient(preset, scheme)
            val label = when (preset) {
                WallpaperPreset.DYNAMIC_MESH -> "Aura"
                WallpaperPreset.CUSTOM_PHOTO -> "Tu foto"
                else -> preset.label
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .maskClip(KromaShapes.large)
                    .background(Brush.verticalGradient(gradient))
                    .clickable { onSelectWallpaper(preset) }
                    .padding(KromaSpacing.sm)
                    .testTag("studio_wallpaper_${preset.name.lowercase()}")
            ) {
                if (preset == WallpaperPreset.CUSTOM_PHOTO && !selected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_wallpaper),
                        contentDescription = null,
                        tint = scheme.onSurface,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(24.dp)
                    )
                }

                if (selected) {
                    Surface(
                        shape = KromaPillShape,
                        color = scheme.primary,
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sym_check),
                            contentDescription = null,
                            tint = scheme.onPrimary,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(14.dp)
                        )
                    }
                }

                Surface(
                    shape = KromaPillShape,
                    color = scheme.surfaceContainer.copy(alpha = 0.86f),
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Text(
                        text = label,
                        style = if (selected) {
                            MaterialTheme.typography.labelSmallEmphasized
                        } else {
                            MaterialTheme.typography.labelSmall
                        },
                        color = if (selected) scheme.primary else scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeModeSection(
    selectedMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val modes = ThemeMode.entries

    SettingsSectionCard(title = "Tema") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
        ) {
            modes.forEachIndexed { index, mode ->
                val selected = selectedMode == mode
                val shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
                ToggleButton(
                    checked = selected,
                    onCheckedChange = { onSelectThemeMode(mode) },
                    shapes = shapes,
                    colors = ToggleButtonDefaults.colors(
                        containerColor = scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurfaceVariant,
                        checkedContainerColor = scheme.primaryContainer,
                        checkedContentColor = scheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(KromaSpacing.touchTargetMin)
                        .semantics { role = Role.RadioButton }
                        .testTag("studio_theme_${mode.name.lowercase()}")
                ) {
                    if (selected) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sym_check),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = mode.label,
                        style = if (selected) {
                            MaterialTheme.typography.labelLargeEmphasized
                        } else {
                            MaterialTheme.typography.labelLarge
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun IconsCustomizationSection(
    settings: LauncherSettings,
    installedIconPacks: List<InstalledIconPack>,
    onSelectIconShape: (IconShapeStyle) -> Unit,
    onSelectIconPack: (String?) -> Unit,
    onSetIconScale: (Float) -> Unit,
    onSetShowHomeLabels: (Boolean) -> Unit,
    onSetShowNotificationBadges: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val styles = IconShapeStyle.entries
    val shapeCarouselState = rememberCarouselState { styles.size }
    val packCount = installedIconPacks.size + 1
    val packCarouselState = rememberCarouselState { packCount }

    val sliderState = rememberSliderState(settings.iconScale, 0, 0.85f..1.15f)
    LaunchedEffect(settings.iconScale) {
        if (abs(sliderState.value - settings.iconScale) > 0.005f) {
            sliderState.value = settings.iconScale
        }
    }

    SettingsSectionCard(
        title = "Iconos",
        subtitle = "Forma Expressive, packs (appfilter + máscaras), insignias y escala"
    ) {
        HorizontalMultiBrowseCarousel(
            state = shapeCarouselState,
            preferredItemWidth = 96.dp,
            itemSpacing = KromaSpacing.sm,
            contentPadding = PaddingValues(vertical = KromaSpacing.xs),
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .testTag("studio_icon_shape_carousel")
        ) { index ->
            val style = styles[index]
            val selected = settings.iconShapeStyle == style

            Surface(
                onClick = { onSelectIconShape(style) },
                color = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxSize()
                    .maskClip(KromaShapes.large)
                    .testTag("studio_shape_${style.name.lowercase()}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(KromaSpacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(style.toComposeShape())
                            .background(
                                if (selected) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.35f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_check),
                                contentDescription = null,
                                tint = scheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(KromaSpacing.sm))
                    Text(
                        text = style.label,
                        style = if (selected) {
                            MaterialTheme.typography.labelMediumEmphasized
                        } else {
                            MaterialTheme.typography.labelMedium
                        },
                        color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Text(
            text = "Paquete de iconos",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurface,
            modifier = Modifier.padding(top = KromaSpacing.sm)
        )
        HorizontalMultiBrowseCarousel(
            state = packCarouselState,
            preferredItemWidth = 108.dp,
            itemSpacing = KromaSpacing.sm,
            contentPadding = PaddingValues(vertical = KromaSpacing.xs),
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .testTag("studio_icon_pack_carousel")
        ) { index ->
            val pack = if (index == 0) null else installedIconPacks[index - 1]
            val selected = settings.iconPackPackage == pack?.packageName
            val packLabel = pack?.label ?: "Sistema"
            val tagKey = pack?.packageName ?: "system"

            Surface(
                onClick = { onSelectIconPack(pack?.packageName) },
                color = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxSize()
                    .maskClip(KromaShapes.large)
                    .testTag("studio_icon_pack_$tagKey")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(KromaSpacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(settings.iconShapeStyle.toComposeShape())
                            .background(
                                if (selected) scheme.primary else scheme.surfaceContainerHighest
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (pack?.icon != null) {
                            Image(
                                bitmap = pack.icon,
                                contentDescription = packLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                painter = painterResource(
                                    if (selected) R.drawable.ic_sym_check else R.drawable.ic_sym_apps
                                ),
                                contentDescription = null,
                                tint = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(KromaSpacing.sm))
                    Text(
                        text = packLabel,
                        style = if (selected) {
                            MaterialTheme.typography.labelMediumEmphasized
                        } else {
                            MaterialTheme.typography.labelMedium
                        },
                        color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (installedIconPacks.isEmpty()) {
            Text(
                text = "Compatible con packs estándar (Nova / Smart Launcher). Mantén pulsada cualquier app para cambiar su icono individual.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }

        val percent = (sliderState.value * 100f).roundToInt()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = KromaSpacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tamaño",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = scheme.primary
            )
        }
        Slider(
            state = sliderState,
            onValueChange = { next ->
                sliderState.value = next
                onSetIconScale(next)
            },
            colors = SliderDefaults.colors(
                thumbColor = scheme.primary,
                activeTrackColor = scheme.primary,
                inactiveTrackColor = scheme.surfaceContainerHighest
            ),
            modifier = Modifier.testTag("studio_icon_scale_slider")
        )

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            SegmentedListItem(
                onClick = { onSetShowHomeLabels(!settings.showHomeLabels) },
                shapes = ListItemDefaults.segmentedShapes(index = 0, count = 2),
                colors = ListItemDefaults.segmentedColors(
                    containerColor = scheme.surfaceContainer,
                    contentColor = scheme.onSurface
                ),
                supportingContent = {
                    Text(
                        text = "Mostrar nombres debajo de los iconos",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.showHomeLabels,
                        onCheckedChange = onSetShowHomeLabels,
                        modifier = Modifier.testTag("studio_show_labels_switch")
                    )
                }
            ) {
                Text(
                    text = "Etiquetas en inicio",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = { onSetShowNotificationBadges(!settings.showNotificationBadges) },
                shapes = ListItemDefaults.segmentedShapes(index = 1, count = 2),
                colors = ListItemDefaults.segmentedColors(
                    containerColor = scheme.surfaceContainer,
                    contentColor = scheme.onSurface
                ),
                supportingContent = {
                    Text(
                        text = "Contador real sobre iconos y vista previa al mantener pulsado",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.showNotificationBadges,
                        onCheckedChange = onSetShowNotificationBadges,
                        modifier = Modifier.testTag("studio_badges_switch")
                    )
                }
            ) {
                Text(
                    text = "Insignias de notificaciones",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DefaultLauncherSegmentedCard(
    hasNotificationAccess: Boolean,
    hasCalendarPermission: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onOpenMediaAccessDialog: () -> Unit,
    onRequestCalendarPermission: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        SegmentedListItem(
            onClick = onSetDefaultLauncher,
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 3),
            colors = ListItemDefaults.segmentedColors(
                containerColor = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer
            ),
            leadingContent = {
                Icon(
                    painter = painterResource(R.drawable.ic_sym_home_filled),
                    contentDescription = null,
                    tint = scheme.onPrimaryContainer
                )
            },
            supportingContent = {
                Text(
                    text = "Abre los ajustes de pantalla de inicio de Android",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            },
            trailingContent = {
                Icon(
                    painter = painterResource(R.drawable.ic_sym_chevron_right),
                    contentDescription = null,
                    tint = scheme.onPrimaryContainer
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_default_launcher_button")
        ) {
            Text(
                text = stringResource(R.string.set_default_launcher),
                style = MaterialTheme.typography.titleMediumEmphasized
            )
        }

        SegmentedListItem(
            onClick = onOpenMediaAccessDialog,
            shapes = ListItemDefaults.segmentedShapes(index = 1, count = 3),
            colors = ListItemDefaults.segmentedColors(
                containerColor = if (hasNotificationAccess) scheme.surfaceContainerLow else scheme.secondaryContainer,
                contentColor = if (hasNotificationAccess) scheme.onSurface else scheme.onSecondaryContainer
            ),
            leadingContent = {
                Icon(
                    painter = painterResource(
                        if (hasNotificationAccess) R.drawable.ic_sym_check else R.drawable.ic_sym_music_note
                    ),
                    contentDescription = null,
                    tint = if (hasNotificationAccess) scheme.primary else scheme.onSecondaryContainer
                )
            },
            supportingContent = {
                Text(
                    text = stringResource(
                        if (hasNotificationAccess) {
                            R.string.media_access_subtitle_granted
                        } else {
                            R.string.media_access_subtitle_needed
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasNotificationAccess) {
                        scheme.onSurfaceVariant
                    } else {
                        scheme.onSecondaryContainer.copy(alpha = 0.85f)
                    }
                )
            },
            trailingContent = {
                Icon(
                    painter = painterResource(R.drawable.ic_sym_chevron_right),
                    contentDescription = null,
                    tint = if (hasNotificationAccess) scheme.onSurfaceVariant else scheme.onSecondaryContainer
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_media_access_button")
        ) {
            Text(
                text = stringResource(R.string.media_access_title),
                style = MaterialTheme.typography.titleMediumEmphasized
            )
        }

        SegmentedListItem(
            onClick = onRequestCalendarPermission,
            shapes = ListItemDefaults.segmentedShapes(index = 2, count = 3),
            colors = ListItemDefaults.segmentedColors(
                containerColor = scheme.surfaceContainerLow,
                contentColor = scheme.onSurface
            ),
            leadingContent = {
                Icon(
                    painter = painterResource(
                        if (hasCalendarPermission) R.drawable.ic_sym_check else R.drawable.ic_sym_calendar_today
                    ),
                    contentDescription = null,
                    tint = scheme.primary
                )
            },
            supportingContent = {
                Text(
                    text = if (hasCalendarPermission) {
                        "Activo · muestra tu próximo evento bajo el reloj y en la Isla Kroma"
                    } else {
                        "Opcional · muestra tu próximo evento en Inicio sin usar la nube"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            },
            trailingContent = {
                Icon(
                    painter = painterResource(R.drawable.ic_sym_chevron_right),
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_calendar_permission_button")
        ) {
            Text(
                text = "Eventos de calendario en Inicio",
                style = MaterialTheme.typography.titleMediumEmphasized
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AdvancedSettingsSection(
    settings: LauncherSettings,
    expanded: Boolean,
    chevronRotation: Float,
    onToggleExpand: () -> Unit,
    onSetThemedIcons: (Boolean) -> Unit,
    onOpenVaultPinSetup: () -> Unit,
    onOpenFocusSheet: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme

    Surface(
        shape = KromaShapes.extraLarge,
        color = scheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = motionScheme.defaultSpatialSpec())
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = KromaSpacing.lg, vertical = KromaSpacing.md)
                    .testTag("studio_advanced_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Avanzados",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = scheme.onSurface
                )
                Icon(
                    painter = painterResource(R.drawable.ic_sym_expand_more),
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.rotate(chevronRotation)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = KromaSpacing.md, end = KromaSpacing.md, bottom = KromaSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    SegmentedListItem(
                        onClick = { onSetThemedIcons(!settings.themedIcons) },
                        shapes = ListItemDefaults.segmentedShapes(index = 0, count = 3),
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = scheme.surfaceContainer,
                            contentColor = scheme.onSurface
                        ),
                        leadingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_palette),
                                contentDescription = null,
                                tint = scheme.primary
                            )
                        },
                        supportingContent = {
                            Text(
                                text = "Solo usa la capa monocromática Material You cuando la app la incluye; el resto conserva su color",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Switch(
                                checked = settings.themedIcons,
                                onCheckedChange = onSetThemedIcons,
                                modifier = Modifier.testTag("studio_themed_icons_switch")
                            )
                        }
                    ) {
                        Text(
                            text = "Iconos tematizados Material You",
                            style = MaterialTheme.typography.bodyMediumEmphasized
                        )
                    }

                    SegmentedListItem(
                        onClick = onOpenVaultPinSetup,
                        shapes = ListItemDefaults.segmentedShapes(index = 1, count = 3),
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = scheme.surfaceContainer,
                            contentColor = scheme.onSurface
                        ),
                        leadingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_lock),
                                contentDescription = null,
                                tint = scheme.primary
                            )
                        },
                        supportingContent = {
                            Text(
                                text = if (settings.vaultPin.length == 4) {
                                    "PIN activo · pulsa para cambiar"
                                } else {
                                    "Protege apps ocultas con PIN"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_chevron_right),
                                contentDescription = null,
                                tint = scheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.testTag("studio_vault_pin_button")
                    ) {
                        Text(
                            text = "Bóveda con PIN",
                            style = MaterialTheme.typography.bodyMediumEmphasized
                        )
                    }

                    SegmentedListItem(
                        onClick = onOpenFocusSheet,
                        shapes = ListItemDefaults.segmentedShapes(index = 2, count = 3),
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = scheme.surfaceContainer,
                            contentColor = scheme.onSurface
                        ),
                        leadingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_timer),
                                contentDescription = null,
                                tint = scheme.primary
                            )
                        },
                        supportingContent = {
                            Text(
                                text = "También accesible deslizando a la derecha en inicio",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_chevron_right),
                                contentDescription = null,
                                tint = scheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.testTag("studio_open_focus_button")
                    ) {
                        Text(
                            text = "Centro de Enfoque",
                            style = MaterialTheme.typography.bodyMediumEmphasized
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = KromaShapes.extraLarge,
        color = scheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KromaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = scheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}
