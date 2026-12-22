package com.example.ui.components

import android.graphics.Rect
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppInfo
import com.example.model.IconShapeStyle
import com.example.model.LauncherFolder
import com.example.ui.theme.KromaColorTokens
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.toComposeShape
import com.example.ui.theme.toPressedShape

/**
 * Compact Smart Folder tile for Home with 2×2 mini app icon preview and Expressive press morph.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SmartFolderTile(
    folder: LauncherFolder,
    apps: List<AppInfo>,
    iconShapeStyle: IconShapeStyle,
    iconSize: Dp = 54.dp,
    showLabel: Boolean = true,
    themedIcons: Boolean = false,
    showBadges: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "folder_press_scale"
    )
    val shape = if (pressed) iconShapeStyle.toPressedShape() else iconShapeStyle.toComposeShape()
    val totalBadges = if (showBadges) apps.sumOf { it.notificationCount } else 0

    val wallpaperTextShadow = remember {
        Shadow(
            color = KromaColorTokens.OnWallpaperShadow,
            offset = Offset(0f, 2f),
            blurRadius = 8f
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .widthIn(min = KromaSpacing.touchTargetMin, max = iconSize + 24.dp)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(vertical = KromaSpacing.xs)
            .testTag("smart_folder_${folder.id}")
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            KromaMaterialSurface(
                shape = shape,
                role = KromaMaterialRole.PILL,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                ) {
                    val previewApps = apps.take(4)
                    val miniSize = (iconSize - 18.dp) / 2
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        previewApps.getOrNull(0)?.let { app ->
                            AppIconArtwork(
                                app = app,
                                shape = iconShapeStyle.toComposeShape(),
                                size = miniSize,
                                themedIcons = themedIcons
                            )
                        }
                        previewApps.getOrNull(1)?.let { app ->
                            AppIconArtwork(
                                app = app,
                                shape = iconShapeStyle.toComposeShape(),
                                size = miniSize,
                                themedIcons = themedIcons
                            )
                        }
                    }
                    if (previewApps.size > 2) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            previewApps.getOrNull(2)?.let { app ->
                                AppIconArtwork(
                                    app = app,
                                    shape = iconShapeStyle.toComposeShape(),
                                    size = miniSize,
                                    themedIcons = themedIcons
                                )
                            }
                            previewApps.getOrNull(3)?.let { app ->
                                AppIconArtwork(
                                    app = app,
                                    shape = iconShapeStyle.toComposeShape(),
                                    size = miniSize,
                                    themedIcons = themedIcons
                                )
                            }
                        }
                    }
                }
            }
            }

            if (totalBadges > 0) {
                NotificationCountBadge(
                    count = totalBadges,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelMedium.copy(shadow = wallpaperTextShadow),
                color = KromaColorTokens.OnWallpaperPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}

/**
 * Morphing Smart Folder Overlay:
 * Opens smoothly from its tile with Material 3 Expressive spatial scale/expand,
 * supports launching apps, live rename (disabling auto-name), adding/removing apps, or deleting.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SmartFolderOverlay(
    folder: LauncherFolder,
    folderApps: List<AppInfo>,
    allApps: List<AppInfo>,
    iconShapeStyle: IconShapeStyle,
    themedIcons: Boolean,
    showBadges: Boolean,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onToggleAppInFolder: (String, String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    var editingName by remember(folder.id) { mutableStateOf(false) }
    var pickingApps by remember(folder.id) { mutableStateOf(false) }
    var nameDraft by remember(folder.id, folder.name) { mutableStateOf(folder.name) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.scrim.copy(alpha = 0.48f))
            .clickable(onClick = onDismiss)
            .padding(KromaSpacing.lg)
            .testTag("smart_folder_overlay")
    ) {
        KromaMaterialSurface(
            shape = MaterialTheme.shapes.extraLarge,
            role = KromaMaterialRole.OVERLAY,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .clickable(enabled = false) {}
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                modifier = Modifier.padding(KromaSpacing.lg)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (editingName) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it },
                            singleLine = true,
                            label = { Text("Nombre de carpeta") },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                onRenameFolder(folder.id, nameDraft)
                                editingName = false
                            },
                            modifier = Modifier.testTag("folder_save_name")
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_check),
                                contentDescription = "Guardar nombre",
                                tint = scheme.primary
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { editingName = true }
                        ) {
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.headlineSmallEmphasized,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (folder.isAutoNamed) "Nombre inteligente · toca para editar" else "${folderApps.size} apps",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(KromaSpacing.xs)) {
                            FilledTonalIconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    pickingApps = !pickingApps
                                },
                                modifier = Modifier.testTag("folder_toggle_picker")
                            ) {
                                Icon(
                                    painter = painterResource(
                                        if (pickingApps) R.drawable.ic_sym_check else R.drawable.ic_sym_add
                                    ),
                                    contentDescription = if (pickingApps) "Listo" else "Editar apps de carpeta"
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { onDeleteFolder(folder.id) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = scheme.errorContainer,
                                    contentColor = scheme.onErrorContainer
                                ),
                                modifier = Modifier.testTag("folder_delete_button")
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_sym_delete),
                                    contentDescription = "Eliminar carpeta"
                                )
                            }
                        }
                    }
                }

                if (pickingApps) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(KromaSpacing.xs),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        items(allApps, key = { it.packageName }) { app ->
                            val inFolder = app.packageName in folder.packageNames
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = KromaSpacing.touchTargetMin)
                                    .clip(MaterialTheme.shapes.large)
                                    .background(if (inFolder) scheme.primaryContainer.copy(alpha = 0.55f) else scheme.surfaceContainer)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleAppInFolder(folder.id, app.packageName)
                                    }
                                    .padding(horizontal = KromaSpacing.md, vertical = KromaSpacing.xs)
                            ) {
                                AppIconArtwork(
                                    app = app,
                                    shape = iconShapeStyle.toComposeShape(),
                                    size = 36.dp,
                                    themedIcons = themedIcons
                                )
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyMediumEmphasized,
                                    color = scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    painter = painterResource(
                                        if (inFolder) R.drawable.ic_sym_check_circle_filled else R.drawable.ic_sym_circle_outline
                                    ),
                                    contentDescription = null,
                                    tint = if (inFolder) scheme.primary else scheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(vertical = KromaSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        items(folderApps, key = { it.componentKey }) { app ->
                            ExpressiveAppIcon(
                                app = app,
                                iconShapeStyle = iconShapeStyle,
                                iconSize = 52.dp,
                                showLabel = true,
                                overWallpaper = false,
                                themedIcons = themedIcons,
                                notificationCount = if (showBadges) app.notificationCount else 0,
                                onClick = {
                                    onDismiss()
                                    onLaunchApp(app, null, null)
                                },
                                onClickWithBounds = { view, rect ->
                                    onDismiss()
                                    onLaunchApp(app, view, rect)
                                },
                                onLongClick = {
                                    onDismiss()
                                    onLongPressApp(app)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
