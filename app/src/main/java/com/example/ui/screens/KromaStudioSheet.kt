package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CategoryBarPosition
import com.example.model.ClockStyle
import com.example.model.EdgePanelSide
import com.example.model.GestureAction
import com.example.model.GlassStyle
import com.example.model.HomeLayoutMode
import com.example.model.HomeProfile
import com.example.model.IconShapeStyle
import com.example.model.LauncherSettings
import com.example.model.PalettePreset
import com.example.model.ThemeMode
import com.example.model.WallpaperPreset
import com.example.ui.components.CreateFolderDialog
import com.example.ui.components.ExpressiveGlassSurface
import com.example.ui.components.ExpressiveSegmentedGroup
import com.example.ui.theme.palettePreviewSwatches
import com.example.ui.theme.toComposeShape
import kotlin.math.roundToInt

@Composable
fun KromaStudioOverlay(
    settings: LauncherSettings,
    onClose: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onSelectPalette: (PalettePreset) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectGlassStyle: (GlassStyle) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onPickCustomWallpaperUri: (String) -> Unit,
    onSelectHomeLayout: (HomeLayoutMode) -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onSelectIconShape: (IconShapeStyle) -> Unit,
    onSetIconScale: (Float) -> Unit,
    onSetShowHomeLabels: (Boolean) -> Unit,
    onSetThemedIcons: (Boolean) -> Unit,
    onSelectCategoryBarPos: (CategoryBarPosition) -> Unit,
    onSelectProfile: (HomeProfile) -> Unit,
    onSetAutoProfileByTime: (Boolean) -> Unit,
    onSetShowSmartStack: (Boolean) -> Unit,
    onSetOneHandedMode: (Boolean) -> Unit,
    onSetEdgePanelEnabled: (Boolean) -> Unit,
    onSelectEdgePanelSide: (EdgePanelSide) -> Unit,
    onSetShowAlphabetIndex: (Boolean) -> Unit,
    onOpenVaultPinSetup: () -> Unit,
    onCreateFolder: (String) -> Unit,
    onCycleSwipeDown: () -> Unit,
    onCycleSwipeUp: () -> Unit,
    onCycleDoubleTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    var showCreateFolderDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onPickCustomWallpaperUri(uri.toString())
            }
        }
    )

    val scheme = MaterialTheme.colorScheme
    val glassStyle = settings.glassStyle
    val backdropAlpha = when (glassStyle) {
        GlassStyle.LIQUID -> 0.54f
        GlassStyle.FROSTED -> 0.72f
        GlassStyle.TONAL -> 0.94f
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(scheme.surface.copy(alpha = backdropAlpha))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("kroma_studio_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
        ) {
            // Studio Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.studio_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = scheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.studio_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                ExpressiveGlassSurface(
                    glassStyle = glassStyle,
                    shape = CircleShape,
                    tintColor = scheme.surfaceContainerHigh
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("studio_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Default Launcher Hero Banner
                item {
                    ExpressiveGlassSurface(
                        glassStyle = glassStyle,
                        shape = RoundedCornerShape(32.dp),
                        tintColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer,
                        alphaOverride = (glassStyle.surfaceAlpha + 0.26f).coerceAtMost(0.94f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Rounded.Home, contentDescription = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Haz de Kroma tu pantalla principal",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Activa Kroma en los ajustes de inicio de Android para usarlo cada vez que pulses Home.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onSetDefaultLauncher,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.testTag("studio_default_launcher_button")
                            ) {
                                Text(stringResource(R.string.set_default_launcher))
                            }
                        }
                    }
                }

                // NEW: Efecto Cristal & Translucidez (iOS Liquid Glass × M3 Expressive)
                item {
                    StudioSectionCard(
                        title = "Cristal y translucidez (Liquid Glass)",
                        glassStyle = glassStyle
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BlurOn,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = glassStyle.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                        ExpressiveSegmentedGroup(
                            items = GlassStyle.entries,
                            selectedItem = settings.glassStyle,
                            labelOf = { it.label },
                            glassStyle = glassStyle,
                            onSelect = onSelectGlassStyle,
                            tagPrefix = "studio_glass"
                        )
                    }
                }

                // Feature 6: Rutinas y Perfiles de Inicio (Trabajo, Noche, Descanso, Libre)
                item {
                    StudioSectionCard(
                        title = "Rutinas y perfiles de inicio",
                        glassStyle = glassStyle
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HomeProfile.entries.chunked(2).forEach { pair ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    pair.forEach { profile ->
                                        val selected = settings.activeProfile == profile
                                        ExpressiveGlassSurface(
                                            glassStyle = glassStyle,
                                            shape = RoundedCornerShape(22.dp),
                                            tintColor = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                                            contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
                                            alphaOverride = if (selected) 0.90f else (glassStyle.surfaceAlpha + 0.12f).coerceAtMost(0.90f),
                                            borderWidth = if (selected) 2.dp else 1.dp,
                                            onClick = { onSelectProfile(profile) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("studio_profile_${profile.name}")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                            ) {
                                                Icon(
                                                    imageVector = profile.icon,
                                                    contentDescription = profile.label,
                                                    tint = if (selected) scheme.onPrimaryContainer else scheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        text = profile.label,
                                                        style = MaterialTheme.typography.titleSmall
                                                    )
                                                    Text(
                                                        text = profile.subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) scheme.onPrimaryContainer.copy(alpha = 0.8f)
                                                        else scheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            StudioToggleRow(
                                title = "Cambio automático por horario",
                                subtitle = "Alterna entre Trabajo, Noche y Descanso según la hora",
                                checked = settings.autoProfileByTime,
                                onCheckedChange = onSetAutoProfileByTime
                            )
                        }
                    }
                }

                // Features 1, 2, 3, 4, 5: Funciones Inteligentes One UI + Smart Launcher
                item {
                    StudioSectionCard(
                        title = "Funciones One UI & Smart Launcher",
                        glassStyle = glassStyle
                    ) {
                        StudioToggleRow(
                            title = "Pila de Widgets (Smart Stack)",
                            subtitle = "Tarjeta deslizable en Inicio con Enfoque, Notas, Pulso y Rutinas",
                            checked = settings.showSmartStack,
                            onCheckedChange = onSetShowSmartStack
                        )
                        StudioToggleRow(
                            title = "Modo Una Mano inteligente",
                            subtitle = "Baja los controles y apps a la zona del pulgar al estilo One UI",
                            checked = settings.oneHandedMode,
                            onCheckedChange = onSetOneHandedMode
                        )
                        StudioToggleRow(
                            title = "Panel Edge lateral",
                            subtitle = "Pestaña de cristal con apps favoritas y herramientas exprés",
                            checked = settings.edgePanelEnabled,
                            onCheckedChange = onSetEdgePanelEnabled
                        )
                        if (settings.edgePanelEnabled) {
                            Spacer(modifier = Modifier.height(6.dp))
                            ExpressiveSegmentedGroup(
                                items = EdgePanelSide.entries,
                                selectedItem = settings.edgePanelSide,
                                labelOf = { "Borde ${it.label}" },
                                glassStyle = glassStyle,
                                onSelect = onSelectEdgePanelSide,
                                tagPrefix = "studio_edge_side"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        StudioToggleRow(
                            title = "Índice alfabético A–Z en el cajón",
                            subtitle = "Salto instantáneo por inicial al ordenar alfabéticamente",
                            checked = settings.showAlphabetIndex,
                            onCheckedChange = onSetShowAlphabetIndex
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilledTonalButton(
                                onClick = onOpenVaultPinSetup,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_vault_pin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (settings.vaultPin.isEmpty()) "PIN Bóveda" else "Cambiar PIN"
                                )
                            }

                            FilledTonalButton(
                                onClick = { showCreateFolderDialog = true },
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_create_folder_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CreateNewFolder,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Nueva carpeta")
                            }
                        }
                    }
                }

                // 1. Atmósfera de color & Tema
                item {
                    StudioSectionCard(title = "Atmósfera de color", glassStyle = glassStyle) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(PalettePreset.entries) { preset ->
                                val selected = settings.palettePreset == preset
                                val swatches = palettePreviewSwatches(preset)
                                ExpressiveGlassSurface(
                                    glassStyle = glassStyle,
                                    shape = RoundedCornerShape(24.dp),
                                    tintColor = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                                    contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
                                    alphaOverride = if (selected) 0.90f else (glassStyle.surfaceAlpha + 0.14f).coerceAtMost(0.90f),
                                    borderWidth = if (selected) 2.dp else 1.dp,
                                    onClick = { onSelectPalette(preset) },
                                    modifier = Modifier.testTag("studio_palette_${preset.name}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                            swatches.forEach { swatchColor ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(swatchColor)
                                                        .border(1.5.dp, scheme.surface, CircleShape)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        ExpressiveSegmentedGroup(
                            items = ThemeMode.entries,
                            selectedItem = settings.themeMode,
                            labelOf = { it.label },
                            glassStyle = glassStyle,
                            onSelect = onSelectThemeMode,
                            tagPrefix = "studio_theme"
                        )
                    }
                }

                // 2. Fondos de pantalla
                item {
                    StudioSectionCard(title = "Fondos expresivos", glassStyle = glassStyle) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(
                                listOf(
                                    WallpaperPreset.TERRACOTA_ART to R.drawable.img_wall_terracota_1797861705523,
                                    WallpaperPreset.BOSQUE_ART to R.drawable.img_wall_bosque_1797861709630,
                                    WallpaperPreset.COBALTO_ART to R.drawable.img_wall_cobalto_1797861710161
                                )
                            ) { (preset, resId) ->
                                val selected = settings.wallpaperPreset == preset
                                Box(
                                    modifier = Modifier
                                        .size(width = 86.dp, height = 128.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) scheme.primary else scheme.outlineVariant,
                                            shape = RoundedCornerShape(22.dp)
                                        )
                                        .clickable { onSelectWallpaper(preset) }
                                        .testTag("studio_wall_${preset.name}")
                                ) {
                                    Image(
                                        painter = painterResource(id = resId),
                                        contentDescription = preset.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (selected) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(scheme.primary)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = scheme.onPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurface,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(6.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(scheme.surface.copy(alpha = 0.78f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            item {
                                val selected = settings.wallpaperPreset == WallpaperPreset.DYNAMIC_MESH
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(width = 86.dp, height = 128.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(scheme.primaryContainer, scheme.secondaryContainer, scheme.tertiaryContainer)
                                            )
                                        )
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) scheme.primary else scheme.outlineVariant,
                                            shape = RoundedCornerShape(22.dp)
                                        )
                                        .clickable { onSelectWallpaper(WallpaperPreset.DYNAMIC_MESH) }
                                        .testTag("studio_wall_DYNAMIC_MESH")
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = scheme.onPrimaryContainer
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Aura Viva",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = scheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }

                            item {
                                val selected = settings.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(width = 86.dp, height = 128.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(scheme.surfaceContainerHigh.copy(alpha = 0.78f))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) scheme.primary else scheme.outlineVariant,
                                            shape = RoundedCornerShape(22.dp)
                                        )
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("studio_wall_custom_photo")
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddPhotoAlternate,
                                            contentDescription = "Elegir foto",
                                            tint = scheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Tu Foto",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = scheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Disposición de Inicio (Smart Launcher Engine)
                item {
                    StudioSectionCard(title = "Motor de inicio (Smart Layout)", glassStyle = glassStyle) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HomeLayoutMode.entries.chunked(2).forEach { pair ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    pair.forEach { mode ->
                                        val selected = settings.homeLayoutMode == mode
                                        ExpressiveGlassSurface(
                                            glassStyle = glassStyle,
                                            shape = RoundedCornerShape(24.dp),
                                            tintColor = if (selected) scheme.secondaryContainer else scheme.surfaceContainerHigh,
                                            contentColor = if (selected) scheme.onSecondaryContainer else scheme.onSurface,
                                            alphaOverride = if (selected) 0.90f else (glassStyle.surfaceAlpha + 0.12f).coerceAtMost(0.90f),
                                            borderWidth = if (selected) 2.dp else 1.dp,
                                            onClick = { onSelectHomeLayout(mode) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("studio_layout_${mode.name}")
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Text(
                                                    text = mode.label,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = mode.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (selected) scheme.onSecondaryContainer.copy(alpha = 0.85f)
                                                    else scheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Reloj Expresivo
                item {
                    StudioSectionCard(title = "Reloj expresivo", glassStyle = glassStyle) {
                        ExpressiveSegmentedGroup(
                            items = ClockStyle.entries,
                            selectedItem = settings.clockStyle,
                            labelOf = { it.label },
                            glassStyle = glassStyle,
                            onSelect = onSelectClockStyle,
                            tagPrefix = "studio_clock"
                        )
                    }
                }

                // 5. Iconos Expresivos
                item {
                    StudioSectionCard(title = "Forma y estilo de iconos", glassStyle = glassStyle) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(IconShapeStyle.entries) { style ->
                                val selected = settings.iconShapeStyle == style
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onSelectIconShape(style) }
                                        .padding(6.dp)
                                        .testTag("studio_shape_${style.name}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(style.toComposeShape())
                                            .background(if (selected) scheme.primary else scheme.surfaceContainerHighest.copy(alpha = 0.72f))
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = scheme.onPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) scheme.primary else scheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Tamaño de iconos", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${(settings.iconScale * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.primary
                            )
                        }
                        Slider(
                            value = settings.iconScale,
                            onValueChange = onSetIconScale,
                            valueRange = 0.85f..1.2f
                        )

                        StudioToggleRow(
                            title = "Etiquetas en pantalla de inicio",
                            subtitle = "Muestra los nombres bajo los iconos",
                            checked = settings.showHomeLabels,
                            onCheckedChange = onSetShowHomeLabels
                        )
                        StudioToggleRow(
                            title = "Iconos tematizados Material You",
                            subtitle = "Aplica armonía tonal expresiva a tus iconos",
                            checked = settings.themedIcons,
                            onCheckedChange = onSetThemedIcons
                        )
                    }
                }

                // 6. Barra de Categorías
                item {
                    StudioSectionCard(title = "Barra de categorías del cajón", glassStyle = glassStyle) {
                        ExpressiveSegmentedGroup(
                            items = CategoryBarPosition.entries,
                            selectedItem = settings.categoryBarPosition,
                            labelOf = { it.label },
                            glassStyle = glassStyle,
                            onSelect = onSelectCategoryBarPos,
                            tagPrefix = "studio_catbar"
                        )
                    }
                }

                // 7. Gestos en Inicio
                item {
                    StudioSectionCard(title = "Gestos inteligentes en inicio", glassStyle = glassStyle) {
                        GestureRow(
                            gestureLabel = "Deslizar hacia abajo",
                            action = settings.swipeDownAction,
                            glassStyle = glassStyle,
                            onClick = onCycleSwipeDown
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        GestureRow(
                            gestureLabel = "Deslizar hacia arriba",
                            action = settings.swipeUpAction,
                            glassStyle = glassStyle,
                            onClick = onCycleSwipeUp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        GestureRow(
                            gestureLabel = "Doble toque en fondo",
                            action = settings.doubleTapAction,
                            glassStyle = glassStyle,
                            onClick = onCycleDoubleTap
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    if (showCreateFolderDialog) {
        CreateFolderDialog(
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = { name ->
                onCreateFolder(name)
                showCreateFolderDialog = false
            }
        )
    }
}

@Composable
private fun StudioSectionCard(
    title: String,
    glassStyle: GlassStyle,
    content: @Composable () -> Unit
) {
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(30.dp),
        tintColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun GestureRow(
    gestureLabel: String,
    action: GestureAction,
    glassStyle: GlassStyle,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(20.dp),
        tintColor = scheme.surfaceContainerHigh,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Gesture,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = gestureLabel, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = action.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.primary
                )
            }
            Text(
                text = "Cambiar",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
        }
    }
}
