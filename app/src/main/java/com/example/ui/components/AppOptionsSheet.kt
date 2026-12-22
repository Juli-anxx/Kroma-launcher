package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.model.AppNotificationBadge
import com.example.model.IconShapeStyle
import com.example.model.InstalledIconPack
import com.example.model.LauncherFolder
import com.example.ui.theme.KromaNestedCardShape
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.KromaTopSheetShape
import com.example.ui.theme.toComposeShape

private enum class AppOptionsSection {
    MAIN,
    DOUBLE_TAP,
    FOLDER,
    CUSTOM_ICON
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppOptionsSheet(
    app: AppInfo,
    isPinned: Boolean,
    isHidden: Boolean,
    iconShapeStyle: IconShapeStyle,
    currentDoubleTapTarget: AppInfo?,
    allApps: List<AppInfo>,
    folders: List<LauncherFolder> = emptyList(),
    notificationBadge: AppNotificationBadge? = null,
    installedIconPacks: List<InstalledIconPack> = emptyList(),
    activeIconPack: String? = null,
    hasCustomIcon: Boolean = false,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onTogglePin: () -> Unit,
    onAssignCategory: (AppCategory) -> Unit,
    onAssignDoubleTap: (String?) -> Unit,
    onToggleAppInFolder: (String, String) -> Unit = { _, _ -> },
    onCreateFolderWithApp: (String, String) -> Unit = { _, _ -> },
    onPickGalleryIcon: () -> Unit = {},
    onPickPackIcon: (String, String) -> Unit = { _, _ -> },
    onResetCustomIcon: () -> Unit = {},
    onBrowsePackIcons: suspend (String, String) -> List<Pair<String, ImageBitmap>> = { _, _ -> emptyList() },
    onToggleHidden: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var section by remember(app.packageName) { mutableStateOf(AppOptionsSection.MAIN) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
        scrimColor = scheme.scrim.copy(alpha = 0.32f),
        shape = KromaTopSheetShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = KromaSpacing.lg)
                .padding(bottom = KromaSpacing.lg)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppIconArtwork(
                    app = app,
                    shape = iconShapeStyle.toComposeShape(),
                    size = 54.dp,
                    themedIcons = false
                )
                Spacer(modifier = Modifier.width(KromaSpacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${app.category.displayName} · ${app.launchCount} aperturas",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                if (notificationBadge != null && notificationBadge.count > 0) {
                    Surface(
                        shape = KromaPillShape,
                        color = scheme.primaryContainer
                    ) {
                        Text(
                            text = "${notificationBadge.count}",
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = scheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = KromaSpacing.sm, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(KromaSpacing.md))

            when (section) {
                AppOptionsSection.DOUBLE_TAP -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "App al hacer doble toque",
                            style = MaterialTheme.typography.titleMediumEmphasized
                        )
                        TextButton(onClick = { section = AppOptionsSection.MAIN }) {
                            Text("Volver")
                        }
                    }
                    if (currentDoubleTapTarget != null) {
                        TextButton(
                            onClick = {
                                onAssignDoubleTap(null)
                                section = AppOptionsSection.MAIN
                                onDismiss()
                            }
                        ) {
                            Text("Quitar atajo actual (${currentDoubleTapTarget.label})")
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                    ) {
                        items(allApps.filter { it.packageName != app.packageName }, key = { it.packageName }) { target ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = KromaSpacing.touchTargetMin)
                                    .clip(MaterialTheme.shapes.large)
                                    .clickable {
                                        onAssignDoubleTap(target.packageName)
                                        section = AppOptionsSection.MAIN
                                        onDismiss()
                                    }
                                    .padding(horizontal = KromaSpacing.md, vertical = KromaSpacing.sm)
                            ) {
                                if (target.icon != null) {
                                    Image(
                                        bitmap = target.icon,
                                        contentDescription = target.label,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(MaterialTheme.shapes.small)
                                    )
                                    Spacer(modifier = Modifier.width(KromaSpacing.md))
                                }
                                Text(
                                    text = target.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                AppOptionsSection.FOLDER -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Carpetas inteligentes",
                            style = MaterialTheme.typography.titleMediumEmphasized
                        )
                        TextButton(onClick = { section = AppOptionsSection.MAIN }) {
                            Text("Volver")
                        }
                    }
                    Spacer(modifier = Modifier.height(KromaSpacing.xs))
                    ExpressiveSheetActionPill(
                        iconRes = R.drawable.ic_sym_add,
                        label = "Nueva carpeta inteligente",
                        containerColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer,
                        onClick = {
                            onCreateFolderWithApp("", app.packageName)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_create_smart_folder")
                    )
                    if (folders.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(KromaSpacing.sm))
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(KromaSpacing.xs),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp)
                        ) {
                            items(folders, key = { it.id }) { folder ->
                                val member = app.packageName in folder.packageNames
                                Surface(
                                    onClick = {
                                        onToggleAppInFolder(folder.id, app.packageName)
                                        onDismiss()
                                    },
                                    shape = KromaNestedCardShape,
                                    color = if (member) scheme.secondaryContainer else scheme.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = KromaSpacing.touchTargetMin)
                                            .padding(horizontal = KromaSpacing.md, vertical = KromaSpacing.sm)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_sym_folder),
                                                contentDescription = null,
                                                tint = scheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = folder.name,
                                                style = MaterialTheme.typography.titleSmallEmphasized,
                                                color = scheme.onSurface
                                            )
                                        }
                                        Text(
                                            text = if (member) "Quitar" else "Añadir",
                                            style = MaterialTheme.typography.labelLargeEmphasized,
                                            color = scheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AppOptionsSection.CUSTOM_ICON -> {
                    var selectedPack by remember(installedIconPacks, activeIconPack) {
                        mutableStateOf(
                            activeIconPack ?: installedIconPacks.firstOrNull()?.packageName
                        )
                    }
                    var iconQuery by remember { mutableStateOf("") }
                    var packEntries by remember { mutableStateOf<List<Pair<String, ImageBitmap>>>(emptyList()) }
                    var loadingPack by remember { mutableStateOf(false) }

                    LaunchedEffect(selectedPack, iconQuery) {
                        val pack = selectedPack
                        if (pack != null) {
                            loadingPack = true
                            packEntries = onBrowsePackIcons(pack, iconQuery)
                            loadingPack = false
                        } else {
                            packEntries = emptyList()
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Cambiar icono",
                            style = MaterialTheme.typography.titleMediumEmphasized
                        )
                        TextButton(onClick = { section = AppOptionsSection.MAIN }) {
                            Text("Volver")
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ExpressiveSheetActionPill(
                            iconRes = R.drawable.ic_sym_image,
                            label = "Desde galería",
                            containerColor = scheme.primaryContainer,
                            contentColor = scheme.onPrimaryContainer,
                            onClick = {
                                onPickGalleryIcon()
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_icon_from_gallery")
                        )
                        if (hasCustomIcon) {
                            ExpressiveSheetActionPill(
                                iconRes = R.drawable.ic_sym_refresh,
                                label = "Restaurar",
                                containerColor = scheme.surfaceContainerHighest,
                                contentColor = scheme.onSurface,
                                onClick = {
                                    onResetCustomIcon()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sheet_icon_reset")
                            )
                        }
                    }

                    if (installedIconPacks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(KromaSpacing.md))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.xs),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(installedIconPacks, key = { it.packageName }) { pack ->
                                val active = selectedPack == pack.packageName
                                FilterChip(
                                    selected = active,
                                    onClick = { selectedPack = pack.packageName },
                                    label = { Text(pack.label, maxLines = 1) },
                                    shape = if (active) KromaPillShape else MaterialTheme.shapes.medium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(KromaSpacing.xs))
                        OutlinedTextField(
                            value = iconQuery,
                            onValueChange = { iconQuery = it },
                            singleLine = true,
                            placeholder = { Text("Filtrar iconos del pack…") },
                            shape = KromaPillShape,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(KromaSpacing.sm))
                        if (loadingPack) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                LoadingIndicator(color = scheme.primary)
                            }
                        } else if (packEntries.isNotEmpty() && selectedPack != null) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                                verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                                contentPadding = PaddingValues(vertical = KromaSpacing.xs),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 220.dp)
                            ) {
                                items(packEntries, key = { it.first }) { (drawableName, bitmap) ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(iconShapeStyle.toComposeShape())
                                            .background(scheme.surfaceContainerHigh)
                                            .clickable {
                                                onPickPackIcon(selectedPack!!, drawableName)
                                                onDismiss()
                                            }
                                            .padding(6.dp)
                                    ) {
                                        Image(
                                            bitmap = bitmap,
                                            contentDescription = drawableName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(42.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AppOptionsSection.MAIN -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Live Notification Previews (when Notification Listener has active notifications for this app)
                        if (notificationBadge != null && notificationBadge.previews.isNotEmpty()) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = scheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sheet_notification_previews")
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(KromaSpacing.xs),
                                    modifier = Modifier.padding(KromaSpacing.md)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.xs)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sym_notifications),
                                            contentDescription = null,
                                            tint = scheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Notificaciones recientes",
                                            style = MaterialTheme.typography.labelLargeEmphasized,
                                            color = scheme.primary
                                        )
                                    }
                                    notificationBadge.previews.take(3).forEach { preview ->
                                        Column {
                                            if (preview.title.isNotBlank()) {
                                                Text(
                                                    text = preview.title,
                                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                                    color = scheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (preview.text.isNotBlank()) {
                                                Text(
                                                    text = preview.text,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = scheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ExpressiveSheetActionPill(
                                iconRes = R.drawable.ic_sym_open_in_new,
                                label = "Abrir",
                                containerColor = scheme.primaryContainer,
                                contentColor = scheme.onPrimaryContainer,
                                onClick = {
                                    onDismiss()
                                    onLaunch()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sheet_open_app")
                            )
                            ExpressiveSheetActionPill(
                                iconRes = R.drawable.ic_sym_pin,
                                label = if (isPinned) "Quitar de Inicio" else "Añadir a Inicio",
                                containerColor = scheme.secondaryContainer,
                                contentColor = scheme.onSecondaryContainer,
                                onClick = {
                                    onTogglePin()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sheet_pin_app")
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ExpressiveSheetActionPill(
                                iconRes = R.drawable.ic_sym_image,
                                label = "Icono",
                                containerColor = scheme.surfaceContainerHigh,
                                contentColor = scheme.onSurface,
                                onClick = { section = AppOptionsSection.CUSTOM_ICON },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sheet_custom_icon")
                            )
                            ExpressiveSheetActionPill(
                                iconRes = R.drawable.ic_sym_folder,
                                label = "Carpeta",
                                containerColor = scheme.surfaceContainerHigh,
                                contentColor = scheme.onSurface,
                                onClick = { section = AppOptionsSection.FOLDER },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sheet_folder_action")
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ExpressiveSheetActionPill(
                                iconRes = R.drawable.ic_sym_double_arrow,
                                label = if (currentDoubleTapTarget != null) "2× ${currentDoubleTapTarget.label}" else "Doble toque",
                                containerColor = scheme.tertiaryContainer,
                                contentColor = scheme.onTertiaryContainer,
                                onClick = { section = AppOptionsSection.DOUBLE_TAP },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sheet_double_tap")
                            )
                            ExpressiveSheetActionPill(
                                iconRes = if (isHidden) R.drawable.ic_sym_visibility else R.drawable.ic_sym_visibility_off,
                                label = if (isHidden) "Mostrar" else "Ocultar",
                                containerColor = scheme.surfaceContainerHighest,
                                contentColor = scheme.onSurface,
                                onClick = {
                                    onToggleHidden()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sheet_hide_app")
                            )
                        }

                        // Persistent Manual Category Override strip
                        Text(
                            text = "Categoría en el cajón",
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = KromaSpacing.xs)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.xs),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sheet_category_override")
                        ) {
                            items(AppCategory.assignableCategories, key = { it.name }) { cat ->
                                val selected = app.category == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onAssignCategory(cat)
                                        onDismiss()
                                    },
                                    label = { Text(cat.shortName) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(
                                                if (selected) R.drawable.ic_sym_check else cat.iconRes
                                            ),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    shape = if (selected) KromaPillShape else MaterialTheme.shapes.medium,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = scheme.primaryContainer,
                                        selectedLabelColor = scheme.onPrimaryContainer,
                                        selectedLeadingIconColor = scheme.onPrimaryContainer
                                    )
                                )
                            }
                        }

                        HorizontalDivider(
                            color = scheme.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(vertical = KromaSpacing.xs)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ExpressiveSheetActionPill(
                                iconRes = R.drawable.ic_sym_info,
                                label = "Info de app",
                                containerColor = scheme.surfaceContainerHigh,
                                contentColor = scheme.onSurface,
                                onClick = onOpenAppInfo,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sheet_app_info")
                            )
                            if (!app.isSystemApp) {
                                ExpressiveSheetActionPill(
                                    iconRes = R.drawable.ic_sym_delete,
                                    label = "Desinstalar",
                                    containerColor = scheme.errorContainer,
                                    contentColor = scheme.onErrorContainer,
                                    onClick = onUninstall,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sheet_uninstall_app")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveSheetActionPill(
    @DrawableRes iconRes: Int,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = containerColor,
        contentColor = contentColor,
        shape = KromaNestedCardShape,
        modifier = modifier.heightIn(min = 52.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = KromaSpacing.md, vertical = KromaSpacing.sm)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(KromaSpacing.sm))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLargeEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
