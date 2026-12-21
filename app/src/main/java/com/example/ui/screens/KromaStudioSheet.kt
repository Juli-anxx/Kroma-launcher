package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.IconShapeStyle
import com.example.model.LauncherSettings
import com.example.model.ThemeMode
import com.example.model.WallpaperPreset
import com.example.ui.theme.toComposeShape
import kotlin.math.roundToInt

/**
 * Kroma 2026 Settings:
 * - Single uncluttered screen of essential preferences:
 *   Fondo, Tema, Forma de iconos, Tamaño, Etiquetas, Launcher predeterminado.
 * - Secondary tools tucked quietly inside a collapsible "Avanzados" section.
 * - Authentic Kroma identity (zero references to third-party launchers or OSes).
 */
@Composable
fun KromaStudioOverlay(
    settings: LauncherSettings,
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
    val haptic = LocalHapticFeedback.current
    var showAdvanced by rememberSaveable { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickCustomWallpaperUri(uri.toString())
        }
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (showAdvanced) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "advanced_chevron"
    )

    Surface(
        color = scheme.surface,
        modifier = modifier
            .fillMaxSize()
            .testTag("kroma_studio_overlay")
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .testTag("studio_list"),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Editorial Title Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.studio_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.studio_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant
                            )
                        }
                        FilledTonalIconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onClose()
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = scheme.surfaceContainerHigh,
                                contentColor = scheme.onSurface
                            ),
                            modifier = Modifier.testTag("studio_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close)
                            )
                        }
                    }
                }

                // 1. Wallpaper (automatically drives Kroma's single accent color)
                item {
                    SettingsSectionCard(
                        title = "Fondo",
                        subtitle = "El color de acento se adapta al fondo elegido"
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(WallpaperPreset.entries, key = { it.name }) { preset ->
                                val selected = settings.wallpaperPreset == preset
                                WallpaperSwatchItem(
                                    preset = preset,
                                    selected = selected,
                                    onClick = {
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
                        }
                    }
                }

                // 2. Theme Mode
                item {
                    SettingsSectionCard(title = "Tema") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = settings.themeMode == mode
                                val bg by animateColorAsState(
                                    targetValue = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "theme_bg"
                                )
                                val fg by animateColorAsState(
                                    targetValue = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "theme_fg"
                                )
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectThemeMode(mode)
                                    },
                                    shape = CircleShape,
                                    color = bg,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("studio_theme_${mode.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = fg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Icons: Shape, Size & Home Labels
                item {
                    SettingsSectionCard(title = "Iconos") {
                        // Shape row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(IconShapeStyle.entries, key = { it.name }) { style ->
                                val selected = settings.iconShapeStyle == style
                                val bg by animateColorAsState(
                                    targetValue = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "shape_bg"
                                )
                                val fg by animateColorAsState(
                                    targetValue = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "shape_fg"
                                )
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectIconShape(style)
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = bg,
                                    modifier = Modifier
                                        .testTag("studio_shape_${style.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(style.toComposeShape())
                                                .background(if (selected) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.35f))
                                        )
                                        Text(
                                            text = style.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = fg
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Icon size slider
                        val percent = (settings.iconScale * 100f).roundToInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.primary
                            )
                        }
                        Slider(
                            value = settings.iconScale,
                            onValueChange = onSetIconScale,
                            valueRange = 0.85f..1.15f,
                            colors = SliderDefaults.colors(
                                thumbColor = scheme.primary,
                                activeTrackColor = scheme.primary,
                                inactiveTrackColor = scheme.surfaceContainerHighest
                            ),
                            modifier = Modifier.testTag("studio_icon_scale_slider")
                        )

                        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))

                        // Labels toggle
                        SettingsToggleRow(
                            title = "Etiquetas en inicio",
                            subtitle = "Mostrar nombres debajo de los iconos",
                            checked = settings.showHomeLabels,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSetShowHomeLabels(it)
                            },
                            testTagName = "studio_show_labels_switch"
                        )
                    }
                }

                // 4. Default Launcher Action
                item {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetDefaultLauncher()
                        },
                        shape = RoundedCornerShape(24.dp),
                        color = scheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_default_launcher_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = scheme.onPrimaryContainer
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.set_default_launcher),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = scheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Abre los ajustes de pantalla de inicio de Android",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = scheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // 5. Collapsible Advanced Section
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = scheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showAdvanced = !showAdvanced
                                    }
                                    .padding(horizontal = 20.dp, vertical = 18.dp)
                                    .testTag("studio_advanced_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Avanzados",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = scheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = scheme.onSurfaceVariant,
                                    modifier = Modifier.rotate(chevronRotation)
                                )
                            }

                            AnimatedVisibility(visible = showAdvanced) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 20.dp, end = 20.dp, bottom = 18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))

                                    SettingsToggleRow(
                                        title = "Iconos monocromáticos",
                                        subtitle = "Tiñe los iconos con el color del fondo",
                                        checked = settings.themedIcons,
                                        onCheckedChange = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSetThemedIcons(it)
                                        },
                                        testTagName = "studio_themed_icons_switch"
                                    )

                                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))

                                    AdvancedActionRow(
                                        icon = Icons.Rounded.Lock,
                                        title = "Bóveda con PIN",
                                        subtitle = if (settings.vaultPin.length == 4) {
                                            "PIN activo · pulsa para cambiar"
                                        } else {
                                            "Protege apps ocultas con PIN"
                                        },
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenVaultPinSetup()
                                        },
                                        testTagName = "studio_vault_pin_button"
                                    )

                                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))

                                    AdvancedActionRow(
                                        icon = Icons.Rounded.Timer,
                                        title = "Centro de Enfoque",
                                        subtitle = "También accesible deslizando a la derecha en inicio",
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenFocusSheet()
                                        },
                                        testTagName = "studio_open_focus_button"
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = scheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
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

@Composable
private fun WallpaperSwatchItem(
    preset: WallpaperPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val gradient = when (preset) {
        WallpaperPreset.TERRACOTA_ART -> listOf(Color(0xFF42221B), Color(0xFFD97254))
        WallpaperPreset.BOSQUE_ART -> listOf(Color(0xFF173127), Color(0xFF5FA686))
        WallpaperPreset.COBALTO_ART -> listOf(Color(0xFF172742), Color(0xFF6B9AE8))
        WallpaperPreset.DYNAMIC_MESH -> listOf(Color(0xFF2B1D3B), Color(0xFFB58AE0))
        WallpaperPreset.CUSTOM_PHOTO -> listOf(scheme.surfaceContainerHighest, scheme.primaryContainer)
    }
    val label = when (preset) {
        WallpaperPreset.DYNAMIC_MESH -> "Aura"
        WallpaperPreset.CUSTOM_PHOTO -> "Tu foto"
        else -> preset.label
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag("studio_wallpaper_${preset.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .size(width = 68.dp, height = 88.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            if (preset == WallpaperPreset.CUSTOM_PHOTO && !selected) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    tint = scheme.onSurface
                )
            }
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = scheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(16.dp)
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) scheme.primary else scheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTagName: String
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTagName)
        )
    }
}

@Composable
private fun AdvancedActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTagName: String
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag(testTagName),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = scheme.onSurfaceVariant
        )
    }
}
