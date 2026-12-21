package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppInfo
import com.example.model.DevicePulse
import com.example.model.GlassStyle
import com.example.model.HomeProfile
import com.example.model.IconShapeStyle
import com.example.model.LauncherFolder
import com.example.model.QuickNote
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.toComposeShape
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Feature 1: Pilas de Widgets (Smart Stack — One UI / iOS style).
 * Swipeable 4-widget translucent Liquid Glass stack: Focus Timer, Quick Notes, Device Pulse, Active Routine.
 */
@Composable
fun SmartStackWidget(
    glassStyle: GlassStyle,
    focusRemainingSeconds: Int,
    focusRunning: Boolean,
    quickNotes: List<QuickNote>,
    devicePulse: DevicePulse,
    activeProfile: HomeProfile,
    onToggleFocusTimer: () -> Unit,
    onToggleNoteCompleted: (String) -> Unit,
    onSelectProfile: (HomeProfile) -> Unit,
    onOpenFocusHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    val scope = rememberCoroutineScope()

    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(28.dp),
        tintColor = scheme.surfaceContainerHigh,
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_stack_widget")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 0,
                contentPadding = PaddingValues(horizontal = 14.dp),
                pageSpacing = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
            ) { page ->
                when (page) {
                    0 -> SmartStackFocusPage(
                        remainingSeconds = focusRemainingSeconds,
                        running = focusRunning,
                        onToggleTimer = onToggleFocusTimer,
                        onOpenFocusHub = onOpenFocusHub
                    )
                    1 -> SmartStackNotesPage(
                        notes = quickNotes,
                        onToggleNote = onToggleNoteCompleted,
                        onOpenFocusHub = onOpenFocusHub
                    )
                    2 -> SmartStackPulsePage(
                        pulse = devicePulse,
                        onOpenFocusHub = onOpenFocusHub
                    )
                    else -> SmartStackProfilePage(
                        activeProfile = activeProfile,
                        onSelectProfile = onSelectProfile
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Interactive stack page dots (One UI / iOS pill indicators)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                val labels = listOf("Enfoque", "Notas", "Pulso", "Rutina")
                repeat(4) { idx ->
                    val active = pagerState.currentPage == idx
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 20.dp else 6.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "stack_dot_w"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (active) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.32f),
                        label = "stack_dot_c"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                            .testTag("smart_stack_dot_${labels[idx]}")
                    )
                }
            }
        }
    }
}

@Composable
private fun SmartStackFocusPage(
    remainingSeconds: Int,
    running: Boolean,
    onToggleTimer: () -> Unit,
    onOpenFocusHub: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val mm = remainingSeconds / 60
    val ss = remainingSeconds % 60
    val formatted = String.format(Locale.getDefault(), "%02d:%02d", mm, ss)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenFocusHub)
            .padding(horizontal = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (running) scheme.primaryContainer else scheme.surfaceContainerHighest.copy(alpha = 0.7f))
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = if (running) scheme.onPrimaryContainer else scheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (running) "Enfoque en curso" else "Temporizador de enfoque",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatted,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = scheme.onSurface
            )
        }
        FilledTonalIconButton(
            onClick = onToggleTimer,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = if (running) scheme.primary else scheme.secondaryContainer,
                contentColor = if (running) scheme.onPrimary else scheme.onSecondaryContainer
            ),
            modifier = Modifier.testTag("smart_stack_focus_toggle")
        ) {
            Icon(
                imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (running) "Pausar enfoque" else "Iniciar enfoque"
            )
        }
    }
}

@Composable
private fun SmartStackNotesPage(
    notes: List<QuickNote>,
    onToggleNote: (String) -> Unit,
    onOpenFocusHub: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val pending = remember(notes) { notes.filter { !it.completed }.take(2) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenFocusHub)
            .padding(horizontal = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(scheme.tertiaryContainer.copy(alpha = 0.85f))
        ) {
            Icon(
                imageVector = Icons.Rounded.NoteAlt,
                contentDescription = null,
                tint = scheme.onTertiaryContainer,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (pending.isEmpty()) {
                Text(
                    text = "Notas rápidas",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant
                )
                Text(
                    text = "Todo al día • Toca para añadir una idea",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                pending.forEach { note ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleNote(note.id) }
                            .padding(vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (note.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "Marcar nota",
                            tint = scheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = note.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface,
                            textDecoration = if (note.completed) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartStackPulsePage(
    pulse: DevicePulse,
    onOpenFocusHub: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenFocusHub)
            .padding(horizontal = 2.dp)
    ) {
        PulseMiniMetric(
            icon = if (pulse.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
            value = "${pulse.batteryPercent}%",
            label = if (pulse.isCharging) "Cargando" else "Batería",
            tint = scheme.primary,
            modifier = Modifier.weight(1f)
        )
        PulseMiniMetric(
            icon = Icons.Rounded.Storage,
            value = String.format(Locale.getDefault(), "%.1f GB", pulse.freeStorageGb),
            label = "Libre",
            tint = scheme.secondary,
            modifier = Modifier.weight(1f)
        )
        PulseMiniMetric(
            icon = Icons.Rounded.Memory,
            value = "${pulse.usedRamPercent}%",
            label = "RAM",
            tint = scheme.tertiary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PulseMiniMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(scheme.surfaceContainerHighest.copy(alpha = 0.5f))
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                color = scheme.onSurface,
                maxLines = 1
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun SmartStackProfilePage(
    activeProfile: HomeProfile,
    onSelectProfile: (HomeProfile) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Rutinas de Inicio • ${activeProfile.label}",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            HomeProfile.entries.forEach { profile ->
                val selected = profile == activeProfile
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selected) scheme.primary else scheme.surfaceContainerHighest.copy(alpha = 0.55f)
                        )
                        .clickable { onSelectProfile(profile) }
                        .testTag("stack_profile_${profile.name}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = profile.icon,
                            contentDescription = profile.label,
                            tint = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = profile.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) scheme.onPrimary else scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Feature 3: Carpetas Expandibles / Pop-up (One UI + Smart Launcher style).
 */
@Composable
fun SmartFolderStrip(
    folders: List<LauncherFolder>,
    allApps: List<AppInfo>,
    glassStyle: GlassStyle,
    iconShapeStyle: IconShapeStyle,
    onOpenFolder: (String) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onCreateFolder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val appByPkg = remember(allApps) { allApps.associateBy { it.packageName } }
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_folder_strip")
    ) {
        items(folders, key = { it.id }) { folder ->
            val folderApps = remember(folder.packageNames, appByPkg) {
                folder.packageNames.mapNotNull { appByPkg[it] }
            }
            if (folder.isExpandedLarge) {
                // One UI / iOS Large Expanded Folder Tile (direct launch first 3 apps + open folder button)
                ExpressiveGlassSurface(
                    glassStyle = glassStyle,
                    shape = RoundedCornerShape(24.dp),
                    tintColor = scheme.surfaceContainerHigh,
                    modifier = Modifier.testTag("folder_tile_${folder.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        folderApps.take(3).forEach { app ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(iconShapeStyle.toComposeShape())
                                    .background(scheme.surfaceContainerHighest.copy(alpha = 0.65f))
                                    .clickable { onLaunchApp(app) }
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon,
                                        contentDescription = app.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().padding(3.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Apps,
                                        contentDescription = app.label,
                                        tint = scheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(scheme.primaryContainer.copy(alpha = 0.85f))
                                .clickable { onOpenFolder(folder.id) }
                                .testTag("folder_expand_more_${folder.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = "Abrir carpeta ${folder.name}",
                                tint = scheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                // Compact 2×2 translucent glass folder preview pill
                ExpressiveGlassSurface(
                    glassStyle = glassStyle,
                    shape = RoundedCornerShape(24.dp),
                    tintColor = scheme.surfaceContainerHigh,
                    onClick = { onOpenFolder(folder.id) },
                    modifier = Modifier.testTag("folder_tile_${folder.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        // 2×2 mini icon preview
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(scheme.surfaceContainerHighest.copy(alpha = 0.65f))
                                .padding(4.dp)
                        ) {
                            val mini = folderApps.take(4)
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                                MiniFolderDot(mini.getOrNull(0), Modifier.weight(1f))
                                MiniFolderDot(mini.getOrNull(1), Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                                MiniFolderDot(mini.getOrNull(2), Modifier.weight(1f))
                                MiniFolderDot(mini.getOrNull(3), Modifier.weight(1f))
                            }
                        }
                        Column {
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${folderApps.size} apps",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item(key = "add_folder_btn") {
            ExpressiveGlassSurface(
                glassStyle = glassStyle,
                shape = RoundedCornerShape(24.dp),
                tintColor = scheme.surfaceContainer,
                alphaOverride = (glassStyle.surfaceAlpha * 0.85f).coerceAtLeast(0.28f),
                onClick = { showCreateDialog = true },
                modifier = Modifier.testTag("add_folder_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CreateNewFolder,
                        contentDescription = "Crear carpeta",
                        tint = scheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Carpeta",
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateFolderDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreateFolder(name)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun MiniFolderDot(app: AppInfo?, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(4.dp))
            .background(if (app != null) Color.Transparent else scheme.outlineVariant.copy(alpha = 0.25f))
    ) {
        if (app?.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (app != null) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(10.dp)
            )
        }
    }
}

@Composable
fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Folder, contentDescription = null) },
        title = { Text("Nueva carpeta inteligente") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = { Text("Ej. Redes, Trabajo, Juegos...") },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_folder_input")
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.ifBlank { "Carpeta" }) },
                modifier = Modifier.testTag("create_folder_confirm")
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun FolderPopupOverlay(
    folder: LauncherFolder,
    allApps: List<AppInfo>,
    glassStyle: GlassStyle,
    iconShapeStyle: IconShapeStyle,
    themedIcons: Boolean,
    onDismiss: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onToggleExpandedStyle: () -> Unit,
    onRenameFolder: (String) -> Unit,
    onToggleAppInFolder: (String) -> Unit,
    onDeleteFolder: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val scheme = MaterialTheme.colorScheme
    val appByPkg = remember(allApps) { allApps.associateBy { it.packageName } }
    val folderApps = remember(folder.packageNames, appByPkg) {
        folder.packageNames.mapNotNull { appByPkg[it] }
    }
    var editingName by remember(folder.id) { mutableStateOf(false) }
    var draftName by remember(folder.id, folder.name) { mutableStateOf(folder.name) }
    var managingApps by remember(folder.id) { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
            .testTag("folder_popup_overlay")
    ) {
        ExpressiveGlassSurface(
            glassStyle = glassStyle,
            shape = RoundedCornerShape(34.dp),
            tintColor = scheme.surfaceContainerLow,
            alphaOverride = (glassStyle.surfaceAlpha + 0.34f).coerceAtMost(0.95f),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header with editable folder title + close
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (editingName) {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            onRenameFolder(draftName)
                            editingName = false
                        }) {
                            Icon(Icons.Rounded.Check, contentDescription = "Guardar nombre")
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { editingName = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Renombrar carpeta")
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar carpeta")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedContent(targetState = managingApps, label = "folder_mode") { isManaging ->
                    if (isManaging) {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 300.dp)
                        ) {
                            items(allApps, key = { it.packageName }) { app ->
                                val inFolder = app.packageName in folder.packageNames
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onToggleAppInFolder(app.packageName) }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Checkbox(
                                        checked = inFolder,
                                        onCheckedChange = { onToggleAppInFolder(app.packageName) }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    if (app.icon != null) {
                                        Image(
                                            bitmap = app.icon,
                                            contentDescription = app.label,
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = scheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 300.dp)
                        ) {
                            items(folderApps, key = { it.packageName }) { app ->
                                ExpressiveAppIcon(
                                    app = app,
                                    iconShapeStyle = iconShapeStyle,
                                    iconSize = 54.dp,
                                    showLabel = true,
                                    themedIcons = themedIcons,
                                    glassStyle = glassStyle,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onLongPressApp(app) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Folder expressive controls: Expand/Compact, Manage Apps, Delete
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExpressiveGlassSurface(
                        glassStyle = glassStyle,
                        shape = RoundedCornerShape(18.dp),
                        tintColor = if (folder.isExpandedLarge) scheme.primaryContainer else scheme.surfaceContainerHigh,
                        onClick = onToggleExpandedStyle,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("folder_toggle_expand")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = if (folder.isExpandedLarge) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                                contentDescription = null,
                                tint = if (folder.isExpandedLarge) scheme.onPrimaryContainer else scheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (folder.isExpandedLarge) "Compactar" else "Expandir",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (folder.isExpandedLarge) scheme.onPrimaryContainer else scheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }

                    ExpressiveGlassSurface(
                        glassStyle = glassStyle,
                        shape = RoundedCornerShape(18.dp),
                        tintColor = if (managingApps) scheme.secondaryContainer else scheme.surfaceContainerHigh,
                        onClick = { managingApps = !managingApps },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("folder_manage_apps")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = if (managingApps) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = null,
                                tint = if (managingApps) scheme.onSecondaryContainer else scheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (managingApps) "Listo" else "Apps",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (managingApps) scheme.onSecondaryContainer else scheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }

                    FilledTonalIconButton(
                        onClick = onDeleteFolder,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = scheme.errorContainer,
                            contentColor = scheme.onErrorContainer
                        ),
                        modifier = Modifier.testTag("folder_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar carpeta"
                        )
                    }
                }
            }
        }
    }
}
