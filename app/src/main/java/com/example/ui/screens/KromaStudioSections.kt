package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.media.KromaNotificationListenerService
import com.example.service.KromaAccessibilityService
import com.example.R
import com.example.model.AppMaterialStyle
import com.example.model.ClockStyle
import com.example.model.DrawerSortMode
import com.example.model.DrawerSurfaceStyle
import com.example.model.EdgePanelSide
import com.example.model.GestureAction
import com.example.model.HomeProfile
import com.example.model.IconShapeStyle
import com.example.model.InstalledIconPack
import com.example.model.LauncherSettings
import com.example.model.SearchBarPosition
import com.example.model.SearchPillIntensity
import com.example.model.ThemeMode
import com.example.model.WallpaperPreset
import com.example.ui.components.KromaMaterialRole
import com.example.ui.components.KromaMaterialSurface
import com.example.ui.components.LocalKromaMaterialBackdrop
import com.example.ui.components.WallpaperImageLayer
import com.example.ui.theme.AdaptiveFlexText
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaShapes
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.toComposeShape
import com.example.ui.theme.wallpaperSwatchGradient
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Strongly-typed live callbacks for all 5 Settings sections:
 * Inicio, Cajón, Isla, Gestos y Modos, Sistema.
 */
data class KromaStudioActions(
    val onClose: () -> Unit,
    val onSetDefaultLauncher: () -> Unit,
    val onRequestCalendarPermission: () -> Unit = {},
    val onSelectProfile: (HomeProfile) -> Unit = {},
    val onSetAutoProfileByTime: (Boolean) -> Unit = {},
    val onSelectThemeMode: (ThemeMode) -> Unit,
    val onSelectMaterialStyle: (AppMaterialStyle) -> Unit = {},
    val onSelectWallpaper: (WallpaperPreset) -> Unit,
    val onPickCustomWallpaperUri: (String) -> Unit,
    val onSelectClockStyle: (ClockStyle) -> Unit = {},
    val onSetShowLiveLineOnHome: (Boolean) -> Unit = {},
    val onSetShowSearchPillOnHome: (Boolean) -> Unit = {},
    val onSelectSearchBarPosition: (SearchBarPosition) -> Unit = {},
    val onSelectSearchPillIntensity: (SearchPillIntensity) -> Unit = {},
    val onSelectIconShape: (IconShapeStyle) -> Unit,
    val onSelectIconPack: (String?) -> Unit = {},
    val onSetIconScale: (Float) -> Unit,
    val onSetShowHomeLabels: (Boolean) -> Unit,
    val onSetThemedIcons: (Boolean) -> Unit,
    val onSelectDrawerSurfaceStyle: (DrawerSurfaceStyle) -> Unit = {},
    val onSelectDrawerSortMode: (DrawerSortMode) -> Unit = {},
    val onSetShowDrawerSuggestions: (Boolean) -> Unit = {},
    val onSetShowDrawerCategories: (Boolean) -> Unit = {},
    val onSetShowAlphabetIndex: (Boolean) -> Unit = {},
    val onSetIslandEnabled: (Boolean) -> Unit = {},
    val onSetIslandShowMedia: (Boolean) -> Unit = {},
    val onSetIslandShowFocus: (Boolean) -> Unit = {},
    val onSetIslandShowCalendar: (Boolean) -> Unit = {},
    val onSetIslandShowChargingAndTorch: (Boolean) -> Unit = {},
    val onSetEdgePanelEnabled: (Boolean) -> Unit = {},
    val onSetEdgePanelSide: (EdgePanelSide) -> Unit = {},
    val onSetSwipeDownAction: (GestureAction) -> Unit = {},
    val onSetDoubleTapAction: (GestureAction) -> Unit = {},
    val onSetPinchAction: (GestureAction) -> Unit = {},
    val onSetDockSwipeCyclesMode: (Boolean) -> Unit = {},
    val onExportBackup: () -> Unit = {},
    val onImportBackup: () -> Unit = {},
    val onOpenVaultPinSetup: () -> Unit,
    val onOpenFocusSheet: () -> Unit
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun StudioSectionHeader(
    title: String,
    subtitle: String,
    tag: String
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = KromaSpacing.sm, bottom = KromaSpacing.xs)
            .testTag(tag)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            color = scheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SettingsSectionCard(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    KromaMaterialSurface(
        shape = KromaShapes.extraLarge,
        role = KromaMaterialRole.CARD,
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

/**
 * Interactive App-Wide Material Selector (FROSTED / TRANSLUCID / GLASS):
 * - Tap any connected option OR swipe horizontally across the live preview/controls to melt
 *   continuously between Frosted, Translucid, and Glass with MaterialTheme.motionScheme.
 * - Live wallpaper preview behind the card demonstrates blur, dynamic tint, border sheen,
 *   and automatic text/icon contrast immediately.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialSelectorSection(
    selectedStyle: AppMaterialStyle,
    onSelectMaterialStyle: (AppMaterialStyle) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val backdrop = LocalKromaMaterialBackdrop.current
    val haptic = LocalHapticFeedback.current
    val styles = AppMaterialStyle.entries

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPosition by remember(selectedStyle) { mutableFloatStateOf(selectedStyle.ordinal.toFloat()) }
    var dragWidthPx by remember { mutableFloatStateOf(1f) }

    val previewStyle = if (isScrubbing) {
        styles[scrubPosition.roundToInt().coerceIn(0, styles.lastIndex)]
    } else {
        selectedStyle
    }

    SettingsSectionCard(
        title = "Material de superficies",
        subtitle = "Aplica a dock, cajón, buscador, Isla, carpetas y tarjetas. Toca o desliza."
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_material_selector")
        ) {
            // Live interactive preview over the active wallpaper (supports horizontal swipe scrubbing)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(MaterialTheme.shapes.large)
                    .onSizeChanged { dragWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(selectedStyle, dragWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                isScrubbing = true
                                scrubPosition = selectedStyle.ordinal.toFloat()
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val prevSnap = scrubPosition.roundToInt()
                                val deltaSlots = (dragAmount / (dragWidthPx * 0.42f))
                                scrubPosition = (scrubPosition + deltaSlots).coerceIn(0f, styles.lastIndex.toFloat())
                                val nextSnap = scrubPosition.roundToInt()
                                if (nextSnap != prevSnap) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onDragEnd = {
                                val target = styles[scrubPosition.roundToInt().coerceIn(0, styles.lastIndex)]
                                isScrubbing = false
                                if (target != selectedStyle) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectMaterialStyle(target)
                                }
                            },
                            onDragCancel = {
                                isScrubbing = false
                                scrubPosition = selectedStyle.ordinal.toFloat()
                            }
                        )
                    }
                    .testTag("studio_material_preview")
            ) {
                WallpaperImageLayer(
                    wallpaperPreset = backdrop.wallpaperPreset,
                    customWallpaperUri = backdrop.customWallpaperUri,
                    modifier = Modifier.fillMaxSize()
                )
                KromaMaterialSurface(
                    shape = KromaPillShape,
                    role = KromaMaterialRole.PILL,
                    materialStyle = previewStyle,
                    continuousPosition = if (isScrubbing) scrubPosition else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = KromaSpacing.md)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = KromaSpacing.md, vertical = KromaSpacing.sm)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(KromaPillShape)
                                .background(scheme.primaryContainer)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_layers),
                                contentDescription = null,
                                tint = scheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            AdaptiveFlexText(
                                text = previewStyle.label,
                                active = true,
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = previewStyle.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            ExpressiveConnectedToggleRow(
                options = styles,
                selected = previewStyle,
                labelOf = { it.label },
                tagOf = { "studio_material_${it.name.lowercase()}" },
                onSelect = { style ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectMaterialStyle(style)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun <T> ExpressiveConnectedToggleRow(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    tagOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            val shapes = when {
                options.size == 1 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                index == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            ToggleButton(
                checked = isSelected,
                onCheckedChange = { onSelect(option) },
                shapes = shapes,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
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
                    .testTag(tagOf(option))
            ) {
                if (isSelected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_check),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                AdaptiveFlexText(
                    text = labelOf(option),
                    active = isSelected,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SECTION 1: INICIO
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun WallpaperCarouselSection(
    selectedPreset: WallpaperPreset,
    onSelectWallpaper: (WallpaperPreset) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val presets = WallpaperPreset.entries
    val carouselState = rememberCarouselState { presets.size }

    SettingsSectionCard(
        title = "Fondo y color dinámico",
        subtitle = "La paleta de Kroma se adapta al fondo elegido"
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
                    AdaptiveFlexText(
                        text = label,
                        active = selected,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) scheme.primary else scheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun ThemeAndClockSection(
    settings: LauncherSettings,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onSetShowLiveLineOnHome: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    SettingsSectionCard(
        title = "Tema y reloj editorial",
        subtitle = "Google Sans Flex con ejes variables reales"
    ) {
        ExpressiveConnectedToggleRow(
            options = ThemeMode.entries,
            selected = settings.themeMode,
            labelOf = { it.label },
            tagOf = { "studio_theme_${it.name.lowercase()}" },
            onSelect = onSelectThemeMode
        )

        Text(
            text = "Estilo del reloj",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurface,
            modifier = Modifier.padding(top = KromaSpacing.xs)
        )
        ExpressiveConnectedToggleRow(
            options = ClockStyle.entries,
            selected = settings.clockStyle,
            labelOf = {
                when (it) {
                    ClockStyle.EDITORIAL -> "Editorial"
                    ClockStyle.PILL_DUAL -> "Dual"
                    ClockStyle.ORGANIC_BLOB -> "Escultura"
                }
            },
            tagOf = { "studio_clock_${it.name.lowercase()}" },
            onSelect = onSelectClockStyle
        )

        SegmentedListItem(
            onClick = { onSetShowLiveLineOnHome(!settings.showLiveLineOnHome) },
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
            colors = ListItemDefaults.segmentedColors(
                containerColor = scheme.surfaceContainer,
                contentColor = scheme.onSurface
            ),
            supportingContent = {
                Text(
                    text = "Muestra próximo evento, batería y modo activo bajo la fecha",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            },
            trailingContent = {
                Switch(
                    checked = settings.showLiveLineOnHome,
                    onCheckedChange = onSetShowLiveLineOnHome,
                    modifier = Modifier.testTag("studio_live_line_switch")
                )
            }
        ) {
            Text(
                text = "Línea viva bajo el reloj",
                style = MaterialTheme.typography.bodyMediumEmphasized
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun BottomSearchSettingsSection(
    settings: LauncherSettings,
    onSetShowSearchPill: (Boolean) -> Unit,
    onSelectPosition: (SearchBarPosition) -> Unit,
    onSelectIntensity: (SearchPillIntensity) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    SettingsSectionCard(
        title = "Buscador inferior",
        subtitle = "Píldora al alcance del pulgar con degradado mate dinámico"
    ) {
        SegmentedListItem(
            onClick = { onSetShowSearchPill(!settings.showSearchPillOnHome) },
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
            colors = ListItemDefaults.segmentedColors(
                containerColor = scheme.surfaceContainer,
                contentColor = scheme.onSurface
            ),
            supportingContent = {
                Text(
                    text = "Se expande con morph al buscador universal",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            },
            trailingContent = {
                Switch(
                    checked = settings.showSearchPillOnHome,
                    onCheckedChange = onSetShowSearchPill,
                    modifier = Modifier.testTag("studio_search_pill_switch")
                )
            }
        ) {
            Text(
                text = "Mostrar buscador inferior",
                style = MaterialTheme.typography.bodyMediumEmphasized
            )
        }

        if (settings.showSearchPillOnHome) {
            Text(
                text = "Posición respecto al dock",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface,
                modifier = Modifier.padding(top = KromaSpacing.xs)
            )
            ExpressiveConnectedToggleRow(
                options = SearchBarPosition.entries,
                selected = settings.searchBarPosition,
                labelOf = { it.label },
                tagOf = { "studio_search_pos_${it.name.lowercase()}" },
                onSelect = onSelectPosition
            )

            Text(
                text = "Intensidad del degradado",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface,
                modifier = Modifier.padding(top = KromaSpacing.xs)
            )
            ExpressiveConnectedToggleRow(
                options = SearchPillIntensity.entries,
                selected = settings.searchPillIntensity,
                labelOf = { it.label },
                tagOf = { "studio_search_intensity_${it.name.lowercase()}" },
                onSelect = onSelectIntensity
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun IconsCustomizationSection(
    settings: LauncherSettings,
    installedIconPacks: List<InstalledIconPack>,
    onSelectIconShape: (IconShapeStyle) -> Unit,
    onSelectIconPack: (String?) -> Unit,
    onSetIconScale: (Float) -> Unit,
    onSetShowHomeLabels: (Boolean) -> Unit,
    onSetThemedIcons: (Boolean) -> Unit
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
        subtitle = "Forma Expressive, packs (appfilter + máscaras), tamaño y Material You"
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
                    AdaptiveFlexText(
                        text = style.label,
                        active = selected,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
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
                    AdaptiveFlexText(
                        text = packLabel,
                        active = selected,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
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
                onClick = { onSetThemedIcons(!settings.themedIcons) },
                shapes = ListItemDefaults.segmentedShapes(index = 1, count = 2),
                colors = ListItemDefaults.segmentedColors(
                    containerColor = scheme.surfaceContainer,
                    contentColor = scheme.onSurface
                ),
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
        }
    }
}

// ---------------------------------------------------------------------------
// SECTION 2: CAJÓN
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DrawerSettingsSection(
    settings: LauncherSettings,
    onSelectSurfaceStyle: (DrawerSurfaceStyle) -> Unit,
    onSelectSortMode: (DrawerSortMode) -> Unit,
    onSetShowSuggestions: (Boolean) -> Unit,
    onSetShowCategories: (Boolean) -> Unit,
    onSetShowAlphabetIndex: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    SettingsSectionCard(
        title = "Superficie y orden",
        subtitle = "Blur del fondo de pantalla con tinte dinámico y contraste automático"
    ) {
        Text(
            text = "Fondo del cajón",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurface
        )
        ExpressiveConnectedToggleRow(
            options = DrawerSurfaceStyle.entries,
            selected = settings.drawerSurfaceStyle,
            labelOf = { it.label },
            tagOf = { "studio_drawer_surface_${it.name.lowercase()}" },
            onSelect = onSelectSurfaceStyle
        )

        Text(
            text = "Orden de aplicaciones",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurface,
            modifier = Modifier.padding(top = KromaSpacing.xs)
        )
        ExpressiveConnectedToggleRow(
            options = DrawerSortMode.entries,
            selected = settings.drawerSortMode,
            labelOf = { it.label },
            tagOf = { "studio_drawer_sort_${it.name.lowercase()}" },
            onSelect = onSelectSortMode
        )

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            SegmentedListItem(
                onClick = { onSetShowSuggestions(!settings.showDrawerSuggestions) },
                shapes = ListItemDefaults.segmentedShapes(index = 0, count = 3),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Sugiere tus apps más usadas según mañana, tarde o noche",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.showDrawerSuggestions,
                        onCheckedChange = onSetShowSuggestions,
                        modifier = Modifier.testTag("studio_drawer_suggestions_switch")
                    )
                }
            ) {
                Text(
                    text = "Sugerencias por horario",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = { onSetShowCategories(!settings.showDrawerCategories) },
                shapes = ListItemDefaults.segmentedShapes(index = 1, count = 3),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Barra de chips inteligentes (Social, Media, Trabajo, Juegos…)",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.showDrawerCategories,
                        onCheckedChange = onSetShowCategories,
                        modifier = Modifier.testTag("studio_drawer_categories_switch")
                    )
                }
            ) {
                Text(
                    text = "Categorías automáticas",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = { onSetShowAlphabetIndex(!settings.showAlphabetIndex) },
                shapes = ListItemDefaults.segmentedShapes(index = 2, count = 3),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Barra lateral A–Z con lupa viva al deslizar",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.showAlphabetIndex,
                        onCheckedChange = onSetShowAlphabetIndex,
                        modifier = Modifier.testTag("studio_alphabet_index_switch")
                    )
                }
            ) {
                Text(
                    text = "Índice alfabético A–Z",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SECTION 3: ISLA
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun IslandSettingsSection(
    settings: LauncherSettings,
    onSetIslandEnabled: (Boolean) -> Unit,
    onSetIslandShowMedia: (Boolean) -> Unit,
    onSetIslandShowFocus: (Boolean) -> Unit,
    onSetIslandShowCalendar: (Boolean) -> Unit,
    onSetIslandShowChargingAndTorch: (Boolean) -> Unit,
    onOpenFocusSheet: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    SettingsSectionCard(
        title = "Isla Kroma",
        subtitle = "Cápsula viva arriba: solo aparece cuando hay actividad real"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            SegmentedListItem(
                onClick = { onSetIslandEnabled(!settings.islandEnabled) },
                shapes = ListItemDefaults.segmentedShapes(index = 0, count = 8),
                colors = ListItemDefaults.segmentedColors(
                    containerColor = if (settings.islandEnabled) scheme.primaryContainer else scheme.surfaceContainer,
                    contentColor = if (settings.islandEnabled) scheme.onPrimaryContainer else scheme.onSurface
                ),
                supportingContent = {
                    Text(
                        text = if (settings.islandEnabled) {
                            "Activa en la pantalla de inicio"
                        } else {
                            "Oculta por completo en inicio"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (settings.islandEnabled) {
                            scheme.onPrimaryContainer.copy(alpha = 0.85f)
                        } else {
                            scheme.onSurfaceVariant
                        }
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.islandEnabled,
                        onCheckedChange = onSetIslandEnabled,
                        modifier = Modifier.testTag("studio_island_enabled_switch")
                    )
                }
            ) {
                Text(
                    text = "Activar Isla Kroma",
                    style = MaterialTheme.typography.titleSmallEmphasized
                )
            }

            SegmentedListItem(
                onClick = { onSetIslandShowMedia(!settings.islandShowMedia) },
                enabled = settings.islandEnabled,
                shapes = ListItemDefaults.segmentedShapes(index = 1, count = 8),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Onda viva y controles rápidos al reproducir audio",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.islandShowMedia,
                        enabled = settings.islandEnabled,
                        onCheckedChange = onSetIslandShowMedia,
                        modifier = Modifier.testTag("studio_island_media_switch")
                    )
                }
            ) {
                Text(
                    text = "Medios y reproducción",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = { onSetIslandShowFocus(!settings.islandShowFocus) },
                enabled = settings.islandEnabled,
                shapes = ListItemDefaults.segmentedShapes(index = 2, count = 8),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Cuenta regresiva activa del Centro de Enfoque",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.islandShowFocus,
                        enabled = settings.islandEnabled,
                        onCheckedChange = onSetIslandShowFocus,
                        modifier = Modifier.testTag("studio_island_focus_switch")
                    )
                }
            ) {
                Text(
                    text = "Temporizador de enfoque",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = { onSetIslandShowCalendar(!settings.islandShowCalendar) },
                enabled = settings.islandEnabled,
                shapes = ListItemDefaults.segmentedShapes(index = 3, count = 8),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Avisa cuando un evento está por comenzar (45 min antes)",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.islandShowCalendar,
                        enabled = settings.islandEnabled,
                        onCheckedChange = onSetIslandShowCalendar,
                        modifier = Modifier.testTag("studio_island_calendar_switch")
                    )
                }
            ) {
                Text(
                    text = "Eventos próximos",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = { onSetIslandShowChargingAndTorch(!settings.islandShowChargingAndTorch) },
                enabled = settings.islandEnabled,
                shapes = ListItemDefaults.segmentedShapes(index = 4, count = 8),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = "Estado de carga rápida y acceso para apagar la linterna",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.islandShowChargingAndTorch,
                        enabled = settings.islandEnabled,
                        onCheckedChange = onSetIslandShowChargingAndTorch,
                        modifier = Modifier.testTag("studio_island_charging_switch")
                    )
                }
            ) {
                Text(
                    text = "Batería y linterna",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = onOpenFocusSheet,
                shapes = ListItemDefaults.segmentedShapes(index = 5, count = 8),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_timer),
                        contentDescription = null,
                        tint = scheme.primary
                    )
                },
                supportingContent = {
                    Text(
                        text = "Abre el temporizador y notas rápidas ahora mismo",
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

            // Acceso a notificaciones: sesión de música real en la Isla.
            val context = LocalContext.current
            var notifAccess by remember { mutableStateOf(KromaNotificationListenerService.isEnabled(context)) }
            var a11yAccess by remember { mutableStateOf(KromaAccessibilityService.isEnabled(context)) }
            val lifecycleOwner = LocalLifecycleOwner.current
            androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        notifAccess = KromaNotificationListenerService.isEnabled(context)
                        a11yAccess = KromaAccessibilityService.isEnabled(context)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            SegmentedListItem(
                onClick = { context.startActivity(KromaNotificationListenerService.buildSettingsIntent()) },
                shapes = ListItemDefaults.segmentedShapes(index = 6, count = 8),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = if (notifAccess) {
                            "Activo: la Isla muestra título, artista y carátula reales"
                        } else {
                            "Toca para permitirlo y ver la música real en la Isla"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = notifAccess,
                        onCheckedChange = {
                            context.startActivity(KromaNotificationListenerService.buildSettingsIntent())
                        },
                        modifier = Modifier.testTag("studio_notification_access_switch")
                    )
                }
            ) {
                Text(
                    text = "Acceso a notificaciones",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = { context.startActivity(KromaAccessibilityService.buildSettingsIntent()) },
                shapes = ListItemDefaults.segmentedShapes(index = 7, count = 8),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = if (a11yAccess) {
                            "Activo: doble toque bloquea y el gesto baja notificaciones"
                        } else {
                            "Toca para permitirlo: gestos de bloquear y notificaciones"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Switch(
                        checked = a11yAccess,
                        onCheckedChange = {
                            context.startActivity(KromaAccessibilityService.buildSettingsIntent())
                        },
                        modifier = Modifier.testTag("studio_accessibility_access_switch")
                    )
                }
            ) {
                Text(
                    text = "Accesibilidad para gestos",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SECTION 4: GESTOS Y MODOS
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ModesSection(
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
                    AdaptiveFlexText(
                        text = mode.label,
                        active = selected,
                        style = MaterialTheme.typography.labelLarge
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
internal fun GesturesAndEdgeSection(
    settings: LauncherSettings,
    onSetEdgePanelEnabled: (Boolean) -> Unit,
    onSetEdgePanelSide: (EdgePanelSide) -> Unit,
    onSetSwipeDownAction: (GestureAction) -> Unit,
    onSetDoubleTapAction: (GestureAction) -> Unit,
    onSetPinchAction: (GestureAction) -> Unit,
    onSetDockSwipeCyclesMode: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    val swipeDownOptions = listOf(
        GestureAction.OPEN_SEARCH,
        GestureAction.OPEN_OVERVIEW,
        GestureAction.OPEN_FOCUS_HUB,
        GestureAction.OPEN_STUDIO
    )
    val doubleTapOptions = listOf(
        GestureAction.OPEN_OVERVIEW,
        GestureAction.OPEN_SEARCH,
        GestureAction.TOGGLE_TORCH,
        GestureAction.SWITCH_MODE
    )
    val pinchOptions = listOf(
        GestureAction.OPEN_OVERVIEW,
        GestureAction.OPEN_STUDIO,
        GestureAction.OPEN_FOCUS_HUB,
        GestureAction.SWITCH_MODE
    )

    SettingsSectionCard(
        title = "Gestos y Panel lateral",
        subtitle = "Cada gesto se aplica al instante en la pantalla de inicio"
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
                    val idx = swipeDownOptions.indexOf(settings.swipeDownAction).coerceAtLeast(0)
                    onSetSwipeDownAction(swipeDownOptions[(idx + 1) % swipeDownOptions.size])
                },
                shapes = ListItemDefaults.segmentedShapes(index = 1, count = 5),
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
                },
                modifier = Modifier.testTag("studio_gesture_swipe_down")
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
                shapes = ListItemDefaults.segmentedShapes(index = 2, count = 5),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = settings.doubleTapAction.label,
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
                },
                modifier = Modifier.testTag("studio_gesture_double_tap")
            ) {
                Text(
                    text = "Doble toque en fondo vacío",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = {
                    val idx = pinchOptions.indexOf(settings.pinchAction).coerceAtLeast(0)
                    onSetPinchAction(pinchOptions[(idx + 1) % pinchOptions.size])
                },
                shapes = ListItemDefaults.segmentedShapes(index = 3, count = 5),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainer),
                supportingContent = {
                    Text(
                        text = settings.pinchAction.label,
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
                },
                modifier = Modifier.testTag("studio_gesture_pinch")
            ) {
                Text(
                    text = "Pellizcar hacia adentro",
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
                        onCheckedChange = onSetDockSwipeCyclesMode,
                        modifier = Modifier.testTag("studio_dock_swipe_mode_switch")
                    )
                }
            ) {
                Text(
                    text = "Cambiar modo desde el dock",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }

        if (settings.edgePanelEnabled) {
            Text(
                text = "Lado del panel Edge",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface,
                modifier = Modifier.padding(top = KromaSpacing.xs)
            )
            ExpressiveConnectedToggleRow(
                options = EdgePanelSide.entries,
                selected = settings.edgePanelSide,
                labelOf = { it.label },
                tagOf = { "studio_edge_side_${it.name.lowercase()}" },
                onSelect = onSetEdgePanelSide
            )
        }
    }
}

// ---------------------------------------------------------------------------
// SECTION 5: SISTEMA
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SystemIntegrationSection(
    settings: LauncherSettings,
    hasCalendarPermission: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onOpenVaultPinSetup: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    SettingsSectionCard(
        title = "Integración y privacidad",
        subtitle = "Permisos opcionales, pantalla principal y bóveda local"
    ) {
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
                onClick = onRequestCalendarPermission,
                shapes = ListItemDefaults.segmentedShapes(index = 1, count = 3),
                colors = ListItemDefaults.segmentedColors(
                    containerColor = scheme.surfaceContainer,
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
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }

            SegmentedListItem(
                onClick = onOpenVaultPinSetup,
                shapes = ListItemDefaults.segmentedShapes(index = 2, count = 3),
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
                            "Protege apps ocultas con PIN de 4 dígitos"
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
                    .testTag("studio_vault_pin_button")
            ) {
                Text(
                    text = "Bóveda con PIN",
                    style = MaterialTheme.typography.bodyMediumEmphasized
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun BackupRestoreSection(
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
