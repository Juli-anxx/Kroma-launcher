package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.model.IconShapeStyle
import com.example.model.LauncherFolder
import com.example.ui.theme.KromaNestedCardShape
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.KromaTopSheetShape
import com.example.ui.theme.toComposeShape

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
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onTogglePin: () -> Unit,
    onAssignCategory: (AppCategory) -> Unit,
    onAssignDoubleTap: (String?) -> Unit,
    onToggleAppInFolder: (String, String) -> Unit = { _, _ -> },
    onCreateFolderWithApp: (String, String) -> Unit = { _, _ -> },
    onToggleHidden: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pickingDoubleTap by remember { mutableStateOf(false) }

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(iconShapeStyle.toComposeShape())
                        .background(scheme.surfaceContainerHigh)
                ) {
                    if (app.icon != null) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(iconShapeStyle.toComposeShape())
                        )
                    }
                }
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
            }

            Spacer(modifier = Modifier.height(KromaSpacing.md))

            if (pickingDoubleTap) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "App al hacer doble toque",
                        style = MaterialTheme.typography.titleMediumEmphasized
                    )
                    TextButton(onClick = { pickingDoubleTap = false }) {
                        Text("Volver")
                    }
                }
                if (currentDoubleTapTarget != null) {
                    TextButton(
                        onClick = {
                            onAssignDoubleTap(null)
                            pickingDoubleTap = false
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
                                    pickingDoubleTap = false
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
            } else {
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
                        label = if (isPinned) "Desfijar" else "Fijar",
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

                Spacer(modifier = Modifier.height(KromaSpacing.sm))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExpressiveSheetActionPill(
                        iconRes = R.drawable.ic_sym_double_arrow,
                        label = if (currentDoubleTapTarget != null) "2× ${currentDoubleTapTarget.label}" else "Doble toque",
                        containerColor = scheme.tertiaryContainer,
                        contentColor = scheme.onTertiaryContainer,
                        onClick = { pickingDoubleTap = true },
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

                Spacer(modifier = Modifier.height(KromaSpacing.md))
                HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(KromaSpacing.sm))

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
