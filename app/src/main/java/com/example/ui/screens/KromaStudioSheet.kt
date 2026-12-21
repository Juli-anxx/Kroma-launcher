package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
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
import com.example.model.IconShapeStyle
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
 * - Uses MediumFlexibleTopAppBar ONLY here (never on Home).
 * - HorizontalMultiBrowseCarousel for Wallpapers and Icon Shape styles.
 * - Connected ToggleButton ButtonGroup for Theme Mode.
 * - Slider with rememberSliderState for Icon Size.
 * - SegmentedListItem for switches, Default Launcher, and collapsible Avanzados.
 * - Adaptive NavigationRail on Medium/Expanded widths (>= 600dp).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun KromaStudioOverlay(
    settings: LauncherSettings,
    initialTab: Int = 0,
    onClose: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onPickCustomWallpaperUri: (String) -> Unit,
    onSelectIconShape: (IconShapeStyle) -> Unit,
    onSetIconScale: (Float) -> Unit,
    onSetShowHomeLabels: (Boolean) -> Unit,
    onSetThemedIcons: (Boolean) -> Unit,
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
                                            onSelectIconShape = { style ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectIconShape(style)
                                            },
                                            onSetIconScale = onSetIconScale,
                                            onSetShowHomeLabels = { checked ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSetShowHomeLabels(checked)
                                            }
                                        )
                                    }
                                }

                                StudioRailSection.SYSTEM -> {
                                    item {
                                        DefaultLauncherSegmentedCard(
                                            onSetDefaultLauncher = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSetDefaultLauncher()
                                            }
                                        )
                                    }
                                    item {
                                        AdvancedSettingsSection(
                                            settings = settings,
                                            expanded = true,
                                            chevronRotation = 180f,
                                            onToggleExpand = { showAdvanced = !showAdvanced },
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
                        // 1. Wallpaper Carousel (drives Kroma's dynamic accent color)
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

                        // 2. Theme Mode Connected ButtonGroup
                        item(key = "theme") {
                            ThemeModeSection(
                                selectedMode = settings.themeMode,
                                onSelectThemeMode = { mode ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectThemeMode(mode)
                                }
                            )
                        }

                        // 3. Icons: Multi-browse Carousel + rememberSliderState Slider + Labels SegmentedListItem
                        item(key = "icons") {
                            IconsCustomizationSection(
                                settings = settings,
                                onSelectIconShape = { style ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectIconShape(style)
                                },
                                onSetIconScale = onSetIconScale,
                                onSetShowHomeLabels = { checked ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSetShowHomeLabels(checked)
                                }
                            )
                        }

                        // 4. Default Launcher Action (SegmentedListItem)
                        item(key = "default_launcher") {
                            DefaultLauncherSegmentedCard(
                                onSetDefaultLauncher = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSetDefaultLauncher()
                                }
                            )
                        }

                        // 5. Collapsible Advanced Section (SegmentedListItem items)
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
    onSelectIconShape: (IconShapeStyle) -> Unit,
    onSetIconScale: (Float) -> Unit,
    onSetShowHomeLabels: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val styles = IconShapeStyle.entries
    val shapeCarouselState = rememberCarouselState { styles.size }

    val sliderState = rememberSliderState(settings.iconScale, 0, 0.85f..1.15f)
    LaunchedEffect(settings.iconScale) {
        if (abs(sliderState.value - settings.iconScale) > 0.005f) {
            sliderState.value = settings.iconScale
        }
    }

    SettingsSectionCard(
        title = "Iconos",
        subtitle = "Forma uniforme y escala en la cuadrícula"
    ) {
        // Icon Shape Multi-Browse Carousel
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

        // Icon Scale Slider using rememberSliderState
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

        // Labels toggle in SegmentedListItem
        SegmentedListItem(
            onClick = { onSetShowHomeLabels(!settings.showHomeLabels) },
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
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
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DefaultLauncherSegmentedCard(
    onSetDefaultLauncher: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    SegmentedListItem(
        onClick = onSetDefaultLauncher,
        shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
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
                                text = "Tematización completa con el color del fondo",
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
                            text = "Iconos tematizados",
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
