package com.example.ui.components

import android.appwidget.AppWidgetHostView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.PlacedWidget
import com.example.model.WidgetProviderGroup
import com.example.model.WidgetProviderItem
import com.example.ui.theme.KromaNestedCardShape
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.KromaTopSheetShape
import com.example.widget.KromaAppWidgetManager

/**
 * Long-press empty Home wallpaper menu (ModalBottomSheet + SegmentedListItem):
 * Offers Widgets, Fondo, and Ajustes — never clutters Home at rest.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeCustomizeSheet(
    onOpenWidgets: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
        scrimColor = scheme.scrim.copy(alpha = 0.32f),
        shape = KromaTopSheetShape,
        modifier = Modifier.testTag("home_customize_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = KromaSpacing.lg)
                .padding(bottom = KromaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
        ) {
            Text(
                text = "Personalizar inicio",
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = scheme.onSurface,
                modifier = Modifier.padding(bottom = KromaSpacing.sm)
            )

            val entries = listOf(
                Triple(R.drawable.ic_sym_widgets, "Widgets" to "Agrega widgets reales de tus apps", "home_menu_widgets"),
                Triple(R.drawable.ic_sym_wallpaper, "Fondo" to "Fondo y color dinámico de Kroma", "home_menu_wallpaper"),
                Triple(R.drawable.ic_sym_tune, "Ajustes" to "Iconos, tema y launcher predeterminado", "home_menu_settings")
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                entries.forEachIndexed { index, (iconRes, copy, tag) ->
                    val (title, subtitle) = copy
                    SegmentedListItem(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when (index) {
                                0 -> onOpenWidgets()
                                1 -> onOpenWallpaper()
                                else -> onOpenSettings()
                            }
                        },
                        shapes = ListItemDefaults.segmentedShapes(index = index, count = entries.size),
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = scheme.surfaceContainerHigh
                        ),
                        leadingContent = {
                            Surface(
                                shape = KromaPillShape,
                                color = scheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(iconRes),
                                        contentDescription = null,
                                        tint = scheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        },
                        supportingContent = {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_chevron_right),
                                contentDescription = null,
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        modifier = Modifier.testTag(tag)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = scheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

/**
 * Real Android Widget Picker grouped by host app with real widget previews & cell sizes.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WidgetPickerSheet(
    isLoading: Boolean,
    groups: List<WidgetProviderGroup>,
    onSelectWidget: (WidgetProviderItem) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var expandedPkg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
        scrimColor = scheme.scrim.copy(alpha = 0.32f),
        shape = KromaTopSheetShape,
        modifier = Modifier.testTag("widget_picker_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = KromaSpacing.md)
                .padding(bottom = KromaSpacing.lg)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KromaSpacing.sm, vertical = KromaSpacing.sm)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Widgets",
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "Toca cualquier widget para añadirlo al inicio",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                FilledTonalIconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("widget_picker_close")
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_close),
                        contentDescription = "Cerrar selector de widgets"
                    )
                }
            }

            Spacer(modifier = Modifier.height(KromaSpacing.sm))

            when {
                isLoading -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    ) {
                        LoadingIndicator(
                            color = scheme.primary,
                            modifier = Modifier.testTag("widget_picker_loading")
                        )
                    }
                }

                groups.isEmpty() -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(KromaSpacing.lg)
                    ) {
                        Text(
                            text = "No se encontraron widgets instalados en este dispositivo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        contentPadding = PaddingValues(bottom = KromaSpacing.lg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 520.dp)
                            .testTag("widget_picker_list")
                    ) {
                        itemsIndexed(groups, key = { _, g -> g.packageName }) { idx, group ->
                            val isExpanded = expandedPkg == group.packageName || groups.size <= 3
                            Column(
                                modifier = Modifier.animateContentSize(
                                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                                )
                            ) {
                                SegmentedListItem(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        expandedPkg = if (expandedPkg == group.packageName) null else group.packageName
                                    },
                                    shapes = ListItemDefaults.segmentedShapes(index = idx, count = groups.size),
                                    colors = ListItemDefaults.segmentedColors(
                                        containerColor = scheme.surfaceContainerHigh
                                    ),
                                    leadingContent = {
                                        if (group.appIcon != null) {
                                            Image(
                                                bitmap = group.appIcon,
                                                contentDescription = group.appLabel,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(MaterialTheme.shapes.small)
                                            )
                                        } else {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_sym_widgets),
                                                contentDescription = null,
                                                tint = scheme.primary
                                            )
                                        }
                                    },
                                    supportingContent = {
                                        val countLabel = if (group.widgets.size == 1) "1 widget" else "${group.widgets.size} widgets"
                                        Text(
                                            text = countLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurfaceVariant
                                        )
                                    },
                                    trailingContent = {
                                        Icon(
                                            painter = painterResource(
                                                if (isExpanded) R.drawable.ic_sym_arrow_up else R.drawable.ic_sym_expand_more
                                            ),
                                            contentDescription = null,
                                            tint = scheme.onSurfaceVariant
                                        )
                                    }
                                ) {
                                    Text(
                                        text = group.appLabel,
                                        style = MaterialTheme.typography.titleMediumEmphasized,
                                        color = scheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (isExpanded) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                horizontal = KromaSpacing.sm,
                                                vertical = KromaSpacing.sm
                                            )
                                    ) {
                                        group.widgets.forEach { item ->
                                            WidgetPreviewCard(
                                                item = item,
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onSelectWidget(item)
                                                }
                                            )
                                        }
                                    }
                                }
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
private fun WidgetPreviewCard(
    item: WidgetProviderItem,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = KromaNestedCardShape,
        color = scheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.md),
            modifier = Modifier
                .fillMaxWidth()
                .padding(KromaSpacing.md)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 96.dp, height = 64.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(scheme.surfaceContainerHighest)
            ) {
                if (item.preview != null) {
                    Image(
                        bitmap = item.preview,
                        contentDescription = item.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(KromaSpacing.xs)
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_widgets),
                        contentDescription = null,
                        tint = scheme.primary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(KromaSpacing.xs))
                Surface(
                    shape = KromaPillShape,
                    color = scheme.secondaryContainer
                ) {
                    Text(
                        text = "${item.defaultColSpan} × ${item.defaultRowSpan} celdas",
                        style = MaterialTheme.typography.labelSmallEmphasized,
                        color = scheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = KromaSpacing.sm, vertical = 2.dp)
                    )
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_sym_add),
                contentDescription = "Añadir ${item.label}",
                tint = scheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Renders real hosted Android AppWidgetHostViews on Home with real cell spans,
 * plus long-press edit controls for moving, resizing (with updateAppWidgetSize), and removing.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeWidgetSection(
    widgets: List<PlacedWidget>,
    editingWidgetId: Int?,
    widgetManager: KromaAppWidgetManager,
    onSetEditingWidget: (Int?) -> Unit,
    onMoveWidget: (Int, Int) -> Unit,
    onResizeWidget: (Int, Int, Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (widgets.isEmpty()) return
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    Column(
        verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_widgets_section")
    ) {
        widgets.forEachIndexed { index, placed ->
            val isEditing = editingWidgetId == placed.appWidgetId
            val widthFraction = (placed.colSpan / 4f).coerceIn(0.5f, 1f)
            val heightDp = (placed.rowSpan * 84).dp

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
            ) {
                val targetWidthDp = (maxWidth.value * widthFraction).toInt().coerceAtLeast(140)
                val targetHeightDp = heightDp.value.toInt()

                Column(
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .combinedClickable(
                            onClick = {
                                if (isEditing) onSetEditingWidget(null)
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSetEditingWidget(if (isEditing) null else placed.appWidgetId)
                            }
                        )
                        .testTag("home_widget_${placed.appWidgetId}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heightDp)
                            .clip(MaterialTheme.shapes.extraLarge)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                val container = FrameLayout(ctx)
                                val hostView = widgetManager.createHostView(
                                    hostContext = ctx,
                                    placedWidget = placed,
                                    widthDp = targetWidthDp,
                                    heightDp = targetHeightDp
                                )
                                if (hostView != null) {
                                    (hostView.parent as? ViewGroup)?.removeView(hostView)
                                    container.addView(
                                        hostView,
                                        FrameLayout.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                    )
                                }
                                container
                            },
                            update = { container ->
                                val child = container.getChildAt(0) as? AppWidgetHostView
                                if (child != null) {
                                    widgetManager.applyWidgetSize(child, targetWidthDp, targetHeightDp)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(heightDp)
                        )
                    }

                    AnimatedVisibility(
                        visible = isEditing,
                        enter = scaleIn(
                            initialScale = 0.85f,
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                        ) + fadeIn(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()),
                        exit = scaleOut(
                            targetScale = 0.85f,
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                        ) + fadeOut(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec())
                    ) {
                        Surface(
                            shape = KromaPillShape,
                            color = scheme.surfaceContainerHigh,
                            tonalElevation = 4.dp,
                            modifier = Modifier
                                .padding(top = KromaSpacing.sm)
                                .fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = KromaSpacing.sm, vertical = KromaSpacing.xs)
                            ) {
                                FilledTonalIconButton(
                                    onClick = { onMoveWidget(placed.appWidgetId, -1) },
                                    enabled = index > 0,
                                    modifier = Modifier.testTag("widget_move_up_${placed.appWidgetId}")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_arrow_up),
                                        contentDescription = "Subir widget"
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { onMoveWidget(placed.appWidgetId, 1) },
                                    enabled = index < widgets.lastIndex,
                                    modifier = Modifier.testTag("widget_move_down_${placed.appWidgetId}")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_arrow_down),
                                        contentDescription = "Bajar widget"
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        val nextCol = if (placed.colSpan >= 4) 2 else 4
                                        val nextRow = if (placed.rowSpan >= 3) 1 else placed.rowSpan + 1
                                        onResizeWidget(placed.appWidgetId, nextCol, nextRow)
                                    },
                                    modifier = Modifier.testTag("widget_resize_${placed.appWidgetId}")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_resize),
                                        contentDescription = "Cambiar tamaño del widget"
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { onRemoveWidget(placed.appWidgetId) },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = scheme.errorContainer,
                                        contentColor = scheme.onErrorContainer
                                    ),
                                    modifier = Modifier.testTag("widget_remove_${placed.appWidgetId}")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_delete),
                                        contentDescription = "Quitar widget"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
