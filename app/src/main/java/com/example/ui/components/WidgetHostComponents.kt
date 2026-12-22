package com.example.ui.components

import android.appwidget.AppWidgetHostView
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.HomeProfile
import com.example.model.WidgetProviderGroup
import com.example.model.WidgetProviderItem
import com.example.model.WidgetStack
import com.example.ui.theme.AdaptiveFlexText
import com.example.ui.theme.KromaNestedCardShape
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.KromaTopSheetShape
import com.example.widget.KromaAppWidgetManager
import kotlin.math.abs

/**
 * Long-press empty Home wallpaper menu (ModalBottomSheet + SegmentedListItem):
 * Offers Widgets, Fondo, Ajustes, and Modos — never clutters Home at rest.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeCustomizeSheet(
    activeProfile: HomeProfile,
    onOpenWidgets: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOverview: () -> Unit,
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
                Triple(R.drawable.ic_sym_widgets, "Widgets apilables" to "Agrega o apila widgets reales de tus apps", "home_menu_widgets"),
                Triple(R.drawable.ic_sym_layers, "Modos · ${activeProfile.label}" to "Cambia entre Casa, Trabajo y Noche", "home_menu_modes"),
                Triple(R.drawable.ic_sym_wallpaper, "Fondo" to "Fondo y color dinámico de Kroma", "home_menu_wallpaper"),
                Triple(R.drawable.ic_sym_tune, "Ajustes" to "Iconos, gestos, panel de borde y respaldo", "home_menu_settings")
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                entries.forEachIndexed { index, (iconRes, copy, tag) ->
                    val (title, subtitle) = copy
                    SegmentedListItem(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when (index) {
                                0 -> onOpenWidgets()
                                1 -> onOpenOverview()
                                2 -> onOpenWallpaper()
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
 * Pinch-to-overview ModalBottomSheet showing Casa, Trabajo, and Noche Mode screens,
 * auto-schedule toggle, and fast jumps to Widgets & Wallpapers.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeOverviewSheet(
    activeProfile: HomeProfile,
    autoProfileByTime: Boolean,
    stackCount: Int,
    folderCount: Int,
    onSelectProfile: (HomeProfile) -> Unit,
    onToggleAutoProfile: (Boolean) -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
        scrimColor = scheme.scrim.copy(alpha = 0.34f),
        shape = KromaTopSheetShape,
        modifier = Modifier.testTag("home_overview_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = KromaSpacing.lg)
                .padding(bottom = KromaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
        ) {
            Column {
                Text(
                    text = "Vista general de Kroma",
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = scheme.onSurface
                )
                Text(
                    text = "$stackCount pilas de widgets · $folderCount carpetas inteligentes",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                modifier = Modifier.fillMaxWidth()
            ) {
                HomeProfile.primaryModes.forEach { profile ->
                    val selected = activeProfile == profile
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectProfile(profile)
                            onDismiss()
                        },
                        shape = MaterialTheme.shapes.extraLarge,
                        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .height(116.dp)
                            .testTag("overview_mode_${profile.name.lowercase()}")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(KromaSpacing.md)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(KromaPillShape)
                                    .background(if (selected) scheme.primary else scheme.surfaceContainerHighest)
                            ) {
                                Icon(
                                    painter = painterResource(profile.iconRes),
                                    contentDescription = profile.label,
                                    tint = if (selected) scheme.onPrimary else scheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                AdaptiveFlexText(
                                    text = profile.label,
                                    active = selected,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (selected) "Activo" else profile.recommendedPalette.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) scheme.primary else scheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            SegmentedListItem(
                onClick = { onToggleAutoProfile(!autoProfileByTime) },
                shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
                colors = ListItemDefaults.segmentedColors(containerColor = scheme.surfaceContainerHigh),
                supportingContent = {
                    Text(
                        text = "Cambia entre Trabajo, Casa y Noche según la hora",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    androidx.compose.material3.Switch(
                        checked = autoProfileByTime,
                        onCheckedChange = onToggleAutoProfile
                    )
                },
                modifier = Modifier.testTag("overview_auto_mode_switch")
            ) {
                Text(
                    text = "Cambio automático por horario",
                    style = MaterialTheme.typography.titleSmallEmphasized
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    onClick = {
                        onDismiss()
                        onOpenWidgets()
                    },
                    shape = KromaPillShape,
                    color = scheme.secondaryContainer,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = KromaSpacing.touchTargetMin)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = KromaSpacing.md)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sym_widgets),
                            contentDescription = null,
                            tint = scheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(KromaSpacing.xs))
                        Text(
                            text = "Widgets",
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = scheme.onSecondaryContainer
                        )
                    }
                }
                Surface(
                    onClick = {
                        onDismiss()
                        onOpenWallpaper()
                    },
                    shape = KromaPillShape,
                    color = scheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = KromaSpacing.touchTargetMin)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = KromaSpacing.md)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sym_wallpaper),
                            contentDescription = null,
                            tint = scheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(KromaSpacing.xs))
                        Text(
                            text = "Fondo",
                            style = MaterialTheme.typography.labelLargeEmphasized,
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
 * Supports creating a new stack OR appending directly into an existing WidgetStack.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WidgetPickerSheet(
    isLoading: Boolean,
    groups: List<WidgetProviderGroup>,
    targetStackId: String? = null,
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
                        text = if (targetStackId != null) "Agregar a la pila" else "Widgets",
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = scheme.onSurface
                    )
                    Text(
                        text = if (targetStackId != null) {
                            "Elige un widget para apilar en esta misma celda"
                        } else {
                            "Toca cualquier widget para añadirlo al inicio"
                        },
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
 * Smart Launcher-style Stackable Widgets host on Home:
 * - Multiple real Android AppWidgetHostViews share the same cell.
 * - Vertical swipe on the stack or tapping indicator dots switches between widgets
 *   with Material 3 Expressive spatial morph (`MaterialTheme.motionScheme.defaultSpatialSpec()`).
 * - Long-press opens stack edit pill: Add widget to stack, Reorder inside stack, Resize,
 *   Mode scope toggle, and Remove active widget.
 * - Active index persists across restarts.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeWidgetSection(
    stacks: List<WidgetStack>,
    editingStackId: String?,
    activeProfile: HomeProfile,
    widgetManager: KromaAppWidgetManager,
    onSetEditingStack: (String?) -> Unit,
    onSelectStackWidgetIndex: (String, Int) -> Unit,
    onAddWidgetToStack: (String) -> Unit,
    onReorderWidgetInStack: (String, Int, Int) -> Unit,
    onResizeStack: (String, Int, Int) -> Unit,
    onToggleStackProfileScope: (String) -> Unit,
    onRemoveWidgetFromStack: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (stacks.isEmpty()) return
    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptic = LocalHapticFeedback.current

    Column(
        verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_widgets_section")
    ) {
        stacks.forEach { stack ->
            val activeWidget = stack.activeWidget ?: return@forEach
            val activeIdx = stack.safeActiveIndex
            val isEditing = editingStackId == stack.id
            var previewCols by remember(stack.id, stack.colSpan) { mutableIntStateOf(stack.colSpan.coerceIn(1, 4)) }
            var previewRows by remember(stack.id, stack.rowSpan) { mutableIntStateOf(stack.rowSpan.coerceIn(1, 5)) }
            val activeCols = if (isEditing) previewCols else stack.colSpan.coerceIn(1, 4)
            val activeRows = if (isEditing) previewRows else stack.rowSpan.coerceIn(1, 5)
            val widthFraction = (activeCols / 4f).coerceIn(0.25f, 1f)
            val heightDp = (activeRows * 84).dp
            var lastDirection by remember(stack.id) { mutableIntStateOf(1) }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = motion.defaultSpatialSpec())
            ) {
                val cellWidthPx = with(LocalDensity.current) { (maxWidth / 4f).toPx().coerceAtLeast(1f) }
                val cellHeightPx = with(LocalDensity.current) { 84.dp.toPx().coerceAtLeast(1f) }
                val targetWidthDp = (maxWidth.value * widthFraction).toInt().coerceAtLeast(88)
                val targetHeightDp = heightDp.value.toInt()

                Column(
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .combinedClickable(
                            onClick = {
                                if (isEditing) onSetEditingStack(null)
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSetEditingStack(if (isEditing) null else stack.id)
                            }
                        )
                        .testTag("home_widget_stack_${stack.id}")
                ) {
                    ResizableWidgetFrame(
                        stackId = stack.id,
                        isEditing = isEditing,
                        previewCols = activeCols,
                        previewRows = activeRows,
                        cellWidthPx = cellWidthPx,
                        cellHeightPx = cellHeightPx,
                        onPreviewChange = { cols, rows ->
                            if (cols != previewCols || rows != previewRows) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                previewCols = cols
                                previewRows = rows
                            }
                        },
                        onCommitResize = { cols, rows ->
                            onResizeStack(stack.id, cols, rows)
                        }
                    ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heightDp)
                            .clip(MaterialTheme.shapes.extraLarge)
                            .pointerInput(stack.id, stack.widgets.size, activeIdx) {
                                if (stack.widgets.size <= 1) return@pointerInput
                                var verticalSum = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { verticalSum = 0f },
                                    onVerticalDrag = { change, dragAmount ->
                                        verticalSum += dragAmount
                                        if (kotlin.math.abs(verticalSum) > 24f) {
                                            change.consume()
                                        }
                                    },
                                    onDragEnd = {
                                        if (verticalSum < -48f) {
                                            lastDirection = 1
                                            val nextIdx = (activeIdx + 1) % stack.widgets.size
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectStackWidgetIndex(stack.id, nextIdx)
                                        } else if (verticalSum > 48f) {
                                            lastDirection = -1
                                            val prevIdx = (activeIdx - 1 + stack.widgets.size) % stack.widgets.size
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectStackWidgetIndex(stack.id, prevIdx)
                                        }
                                        verticalSum = 0f
                                    }
                                )
                            }
                    ) {
                        AnimatedContent(
                            targetState = activeWidget,
                            transitionSpec = {
                                val dir = lastDirection
                                (slideInVertically(
                                    initialOffsetY = { full -> (full * 0.25f * dir).toInt() },
                                    animationSpec = motion.defaultSpatialSpec()
                                ) + scaleIn(
                                    initialScale = 0.94f,
                                    animationSpec = motion.defaultSpatialSpec()
                                ) + fadeIn(animationSpec = motion.defaultEffectsSpec()))
                                    .togetherWith(
                                        slideOutVertically(
                                            targetOffsetY = { full -> (-full * 0.25f * dir).toInt() },
                                            animationSpec = motion.fastSpatialSpec()
                                        ) + scaleOut(
                                            targetScale = 0.94f,
                                            animationSpec = motion.fastSpatialSpec()
                                        ) + fadeOut(animationSpec = motion.fastEffectsSpec())
                                    )
                            },
                            label = "widget_stack_morph_${stack.id}"
                        ) { hostedWidget ->
                            AndroidView(
                                factory = { ctx ->
                                    val container = KromaWidgetStackContainer(ctx).apply {
                                        canSwipeVertically = stack.widgets.size > 1
                                        onLongPressDetected = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onSetEditingStack(if (editingStackId == stack.id) null else stack.id)
                                        }
                                        onVerticalSwipeDetected = { dir ->
                                            if (stack.widgets.size > 1) {
                                                lastDirection = dir
                                                val targetIdx = if (dir > 0) {
                                                    (stack.safeActiveIndex + 1) % stack.widgets.size
                                                } else {
                                                    (stack.safeActiveIndex - 1 + stack.widgets.size) % stack.widgets.size
                                                }
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectStackWidgetIndex(stack.id, targetIdx)
                                            }
                                        }
                                    }
                                    val hostView = widgetManager.createHostView(
                                        hostContext = ctx,
                                        placedWidget = hostedWidget,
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
                                    container.canSwipeVertically = stack.widgets.size > 1
                                    container.onLongPressDetected = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onSetEditingStack(if (editingStackId == stack.id) null else stack.id)
                                    }
                                    container.onVerticalSwipeDetected = { dir ->
                                        if (stack.widgets.size > 1) {
                                            lastDirection = dir
                                            val targetIdx = if (dir > 0) {
                                                (stack.safeActiveIndex + 1) % stack.widgets.size
                                            } else {
                                                (stack.safeActiveIndex - 1 + stack.widgets.size) % stack.widgets.size
                                            }
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectStackWidgetIndex(stack.id, targetIdx)
                                        }
                                    }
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

                        // Tappable indicator dots on the right edge when stacked (>1 widget)
                        if (stack.widgets.size > 1) {
                            Surface(
                                shape = KromaPillShape,
                                color = scheme.surfaceContainer.copy(alpha = 0.78f),
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = KromaSpacing.xs)
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        lastDirection = 1
                                        val nextIdx = (activeIdx + 1) % stack.widgets.size
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectStackWidgetIndex(stack.id, nextIdx)
                                    }
                                    .testTag("widget_stack_dots_${stack.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                ) {
                                    stack.widgets.forEachIndexed { dotIdx, _ ->
                                        val isCurrent = dotIdx == activeIdx
                                        val dotHeight by animateDpAsState(
                                            targetValue = if (isCurrent) 16.dp else 6.dp,
                                            animationSpec = motion.fastSpatialSpec(),
                                            label = "stack_dot_height_${stack.id}_$dotIdx"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(width = 6.dp, height = dotHeight)
                                                .clip(KromaPillShape)
                                                .background(
                                                    if (isCurrent) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.45f)
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }

                    // Long-press Expressive stack editor toolbar
                    AnimatedVisibility(
                        visible = isEditing,
                        enter = scaleIn(
                            initialScale = 0.85f,
                            animationSpec = motion.fastSpatialSpec()
                        ) + fadeIn(animationSpec = motion.fastEffectsSpec()),
                        exit = scaleOut(
                            targetScale = 0.85f,
                            animationSpec = motion.fastSpatialSpec()
                        ) + fadeOut(animationSpec = motion.fastEffectsSpec())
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
                                    .padding(horizontal = KromaSpacing.xs, vertical = KromaSpacing.xs)
                            ) {
                                if (stack.widgets.size > 1) {
                                    Surface(
                                        shape = KromaPillShape,
                                        color = scheme.secondaryContainer,
                                        modifier = Modifier.testTag("stack_counter_${stack.id}")
                                    ) {
                                        Text(
                                            text = "${activeIdx + 1}/${stack.widgets.size}",
                                            style = MaterialTheme.typography.labelSmallEmphasized,
                                            color = scheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onAddWidgetToStack(stack.id)
                                    },
                                    modifier = Modifier.testTag("stack_add_widget_${stack.id}")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_add),
                                        contentDescription = "Agregar widget a la pila"
                                    )
                                }
                                if (stack.widgets.size > 1) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onReorderWidgetInStack(stack.id, activeIdx, -1)
                                        },
                                        enabled = activeIdx > 0,
                                        modifier = Modifier.testTag("stack_reorder_up_${stack.id}")
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sym_arrow_up),
                                            contentDescription = "Subir en la pila"
                                        )
                                    }
                                    FilledTonalIconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onReorderWidgetInStack(stack.id, activeIdx, 1)
                                        },
                                        enabled = activeIdx < stack.widgets.lastIndex,
                                        modifier = Modifier.testTag("stack_reorder_down_${stack.id}")
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sym_arrow_down),
                                            contentDescription = "Bajar en la pila"
                                        )
                                    }
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleStackProfileScope(stack.id)
                                    },
                                    colors = if (stack.profileScope != null) {
                                        IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = scheme.primaryContainer,
                                            contentColor = scheme.onPrimaryContainer
                                        )
                                    } else {
                                        IconButtonDefaults.filledTonalIconButtonColors()
                                    },
                                    modifier = Modifier.testTag("stack_scope_${stack.id}")
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            stack.profileScope?.iconRes ?: R.drawable.ic_sym_layers
                                        ),
                                        contentDescription = if (stack.profileScope != null) {
                                            "Solo en modo ${stack.profileScope.label}"
                                        } else {
                                            "Visible en todos los modos (toca para fijar en ${activeProfile.label})"
                                        }
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        val nextCol = if (stack.colSpan >= 4) 2 else 4
                                        val nextRow = if (stack.rowSpan >= 3) 1 else stack.rowSpan + 1
                                        onResizeStack(stack.id, nextCol, nextRow)
                                    },
                                    modifier = Modifier.testTag("stack_resize_${stack.id}")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_resize),
                                        contentDescription = "Cambiar tamaño de la pila"
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { onRemoveWidgetFromStack(stack.id, activeWidget.appWidgetId) },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = scheme.errorContainer,
                                        contentColor = scheme.onErrorContainer
                                    ),
                                    modifier = Modifier.testTag("stack_remove_${stack.id}")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_delete),
                                        contentDescription = "Quitar widget de la pila"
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

/**
 * Interactive Expressive resize frame shown around a WidgetStack while in edit mode:
 * - Primary accent border + live `cols × rows` pill badge.
 * - Right drag handle adjusts column span (1..4) and bottom drag handle adjusts row span (1..5),
 *   each reserving a 48dp accessible touch target via `minimumInteractiveComponentSize()`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ResizableWidgetFrame(
    stackId: String,
    isEditing: Boolean,
    previewCols: Int,
    previewRows: Int,
    cellWidthPx: Float,
    cellHeightPx: Float,
    onPreviewChange: (cols: Int, rows: Int) -> Unit,
    onCommitResize: (cols: Int, rows: Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var dragAccumX by remember(stackId, isEditing) { mutableFloatStateOf(0f) }
    var dragAccumY by remember(stackId, isEditing) { mutableFloatStateOf(0f) }
    var startCols by remember(stackId, isEditing) { mutableIntStateOf(previewCols) }
    var startRows by remember(stackId, isEditing) { mutableIntStateOf(previewRows) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isEditing) {
                    Modifier
                        .border(
                            border = BorderStroke(2.dp, scheme.primary),
                            shape = MaterialTheme.shapes.extraLarge
                        )
                        .testTag("widget_resize_frame_$stackId")
                } else {
                    Modifier
                }
            )
    ) {
        content()

        if (isEditing) {
            // Live cell dimensions pill badge
            Surface(
                shape = KromaPillShape,
                color = scheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(KromaSpacing.sm)
                    .testTag("widget_resize_badge_$stackId")
            ) {
                Text(
                    text = "$previewCols × $previewRows",
                    style = MaterialTheme.typography.labelSmallEmphasized,
                    color = scheme.onPrimary,
                    modifier = Modifier.padding(horizontal = KromaSpacing.sm, vertical = 2.dp)
                )
            }

            // Right drag handle for horizontal width resize (1..4 cols)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .minimumInteractiveComponentSize()
                    .pointerInput(stackId, cellWidthPx) {
                        detectDragGestures(
                            onDragStart = {
                                dragAccumX = 0f
                                startCols = previewCols
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumX += dragAmount.x
                                val deltaCols = (dragAccumX / cellWidthPx).toInt()
                                val nextCols = (startCols + deltaCols).coerceIn(1, 4)
                                onPreviewChange(nextCols, previewRows)
                            },
                            onDragEnd = {
                                val deltaCols = (dragAccumX / cellWidthPx).toInt()
                                val finalCols = (startCols + deltaCols).coerceIn(1, 4)
                                onCommitResize(finalCols, previewRows)
                                dragAccumX = 0f
                            },
                            onDragCancel = {
                                onPreviewChange(startCols, previewRows)
                                dragAccumX = 0f
                            }
                        )
                    }
                    .testTag("widget_resize_handle_right_$stackId")
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 8.dp, height = 34.dp)
                        .clip(KromaPillShape)
                        .background(scheme.primary)
                        .border(1.5.dp, scheme.onPrimary, KromaPillShape)
                )
            }

            // Bottom drag handle for vertical height resize (1..5 rows)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .minimumInteractiveComponentSize()
                    .pointerInput(stackId, cellHeightPx) {
                        detectDragGestures(
                            onDragStart = {
                                dragAccumY = 0f
                                startRows = previewRows
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumY += dragAmount.y
                                val deltaRows = (dragAccumY / cellHeightPx).toInt()
                                val nextRows = (startRows + deltaRows).coerceIn(1, 5)
                                onPreviewChange(previewCols, nextRows)
                            },
                            onDragEnd = {
                                val deltaRows = (dragAccumY / cellHeightPx).toInt()
                                val finalRows = (startRows + deltaRows).coerceIn(1, 5)
                                onCommitResize(previewCols, finalRows)
                                dragAccumY = 0f
                            },
                            onDragCancel = {
                                onPreviewChange(previewCols, startRows)
                                dragAccumY = 0f
                            }
                        )
                    }
                    .testTag("widget_resize_handle_bottom_$stackId")
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 34.dp, height = 8.dp)
                        .clip(KromaPillShape)
                        .background(scheme.primary)
                        .border(1.5.dp, scheme.onPrimary, KromaPillShape)
                )
            }
        }
    }
}

/**
 * Custom FrameLayout wrapper for live Android AppWidgetHostViews so that:
 * - Normal taps pass untouched to the hosted widget.
 * - Vertical swipes (when stack has >1 widget) are intercepted cleanly to switch stacked widgets.
 * - Long-presses anywhere on the widget reliably open the stack editor without being swallowed
 *   by the child AppWidgetHostView.
 */
private class KromaWidgetStackContainer(context: Context) : FrameLayout(context) {
    var canSwipeVertically: Boolean = false
    var onLongPressDetected: (() -> Unit)? = null
    var onVerticalSwipeDetected: ((direction: Int) -> Unit)? = null

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val longPressTimeoutMs = ViewConfiguration.getLongPressTimeout().toLong()
    private val mainHandler = Handler(Looper.getMainLooper())

    private var downX = 0f
    private var downY = 0f
    private var lastY = 0f
    private var interceptedVertical = false
    private var longPressTriggered = false

    private val longPressRunnable = Runnable {
        if (!interceptedVertical) {
            longPressTriggered = true
            onLongPressDetected?.invoke()
            parent?.requestDisallowInterceptTouchEvent(true)
        }
    }

    private fun cancelLongPressTimer() {
        mainHandler.removeCallbacks(longPressRunnable)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                lastY = ev.y
                interceptedVertical = false
                longPressTriggered = false
                cancelLongPressTimer()
                mainHandler.postDelayed(longPressRunnable, longPressTimeoutMs)
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = ev.x - downX
                val dy = ev.y - downY
                if (abs(dx) > touchSlop || abs(dy) > touchSlop) {
                    cancelLongPressTimer()
                }
                if (canSwipeVertically && abs(dy) > touchSlop && abs(dy) > abs(dx) * 1.15f) {
                    interceptedVertical = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return true
                }
                if (longPressTriggered) {
                    return true
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                cancelLongPressTimer()
                if (longPressTriggered) {
                    longPressTriggered = false
                    return true
                }
            }
        }
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                lastY = event.y
            }

            MotionEvent.ACTION_UP -> {
                cancelLongPressTimer()
                if (interceptedVertical) {
                    val totalDy = event.y - downY
                    if (totalDy < -touchSlop * 1.5f) {
                        onVerticalSwipeDetected?.invoke(1)
                    } else if (totalDy > touchSlop * 1.5f) {
                        onVerticalSwipeDetected?.invoke(-1)
                    }
                    interceptedVertical = false
                    return true
                }
                if (longPressTriggered) {
                    longPressTriggered = false
                    return true
                }
            }

            MotionEvent.ACTION_CANCEL -> {
                cancelLongPressTimer()
                interceptedVertical = false
                longPressTriggered = false
            }
        }
        return interceptedVertical || longPressTriggered || super.onTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        cancelLongPressTimer()
        super.onDetachedFromWindow()
    }
}
