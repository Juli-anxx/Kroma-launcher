package com.example.ui.components

import android.graphics.Rect
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppInfo
import com.example.model.EdgePanelSide
import com.example.model.HomeProfile
import com.example.model.IconShapeStyle
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.toComposeShape

/**
 * Sleek One UI-inspired Edge Handle:
 * Discreet translucent strip anchored to RIGHT or LEFT screen edge.
 * Swipe inward or tap to morph open the Edge Panel.
 */
@Composable
fun EdgePanelHandle(
    side: EdgePanelSide,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    Box(
        contentAlignment = if (side == EdgePanelSide.RIGHT) Alignment.CenterEnd else Alignment.CenterStart,
        modifier = modifier
            .width(32.dp)
            .height(104.dp)
            .pointerInput(side) {
                var sumX = 0f
                detectHorizontalDragGestures(
                    onDragStart = { sumX = 0f },
                    onHorizontalDrag = { _, delta -> sumX += delta },
                    onDragEnd = {
                        val triggered = if (side == EdgePanelSide.RIGHT) sumX < -28f else sumX > 28f
                        if (triggered) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpen()
                        }
                        sumX = 0f
                    }
                )
            }
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpen()
            }
            .testTag("edge_panel_handle")
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 3.dp)
                .width(5.dp)
                .height(64.dp)
                .clip(KromaPillShape)
                .background(scheme.primaryContainer.copy(alpha = 0.78f))
        )
    }
}

/**
 * Configurable Edge Panel with gelatinous M3 Expressive spatial morph:
 * - Configurable quick apps (with inline editor).
 * - Real quick actions (Linterna, Búsqueda, Enfoque, Modo Casa/Trabajo/Noche).
 * - Live system clipboard entries (tap to re-copy or search).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EdgePanelOverlay(
    side: EdgePanelSide,
    edgeApps: List<AppInfo>,
    allApps: List<AppInfo>,
    clipboardHistory: List<String>,
    activeProfile: HomeProfile,
    torchOn: Boolean,
    iconShapeStyle: IconShapeStyle,
    themedIcons: Boolean,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onToggleEdgeApp: (String) -> Unit,
    onCopyClip: (String) -> Unit,
    onSearchClip: (String) -> Unit,
    onToggleTorch: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFocus: () -> Unit,
    onCycleMode: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    var editingApps by remember { mutableStateOf(false) }

    Box(
        contentAlignment = if (side == EdgePanelSide.RIGHT) Alignment.CenterEnd else Alignment.CenterStart,
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.scrim.copy(alpha = 0.34f))
            .clickable(onClick = onDismiss)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = KromaSpacing.sm, vertical = KromaSpacing.xl)
            .testTag("edge_panel_overlay")
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = scheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            modifier = Modifier
                .width(if (editingApps) 276.dp else 212.dp)
                .fillMaxHeight(0.78f)
                .clickable(enabled = false) {}
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(KromaSpacing.md)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (editingApps) "Elegir apps" else "Panel Kroma",
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                editingApps = !editingApps
                            },
                            modifier = Modifier.testTag("edge_panel_edit_button")
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (editingApps) R.drawable.ic_sym_check else R.drawable.ic_sym_tune
                                ),
                                contentDescription = if (editingApps) "Listo" else "Configurar panel",
                                tint = scheme.primary
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("edge_panel_close")
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_close),
                                contentDescription = "Cerrar panel",
                                tint = scheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (editingApps) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(KromaSpacing.xs),
                        modifier = Modifier.weight(1f)
                    ) {
                        val edgePkgs = edgeApps.map { it.packageName }.toSet()
                        items(allApps, key = { it.packageName }) { app ->
                            val selected = app.packageName in edgePkgs
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = KromaSpacing.touchTargetMin)
                                    .clip(MaterialTheme.shapes.large)
                                    .background(if (selected) scheme.primaryContainer.copy(alpha = 0.6f) else scheme.surfaceContainer)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleEdgeApp(app.packageName)
                                    }
                                    .padding(horizontal = KromaSpacing.sm, vertical = KromaSpacing.xs)
                            ) {
                                AppIconArtwork(
                                    app = app,
                                    shape = iconShapeStyle.toComposeShape(),
                                    size = 32.dp,
                                    themedIcons = themedIcons
                                )
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    painter = painterResource(
                                        if (selected) R.drawable.ic_sym_check_circle_filled else R.drawable.ic_sym_circle_outline
                                    ),
                                    contentDescription = null,
                                    tint = if (selected) scheme.primary else scheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Quick Actions row
                        item {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FilledTonalIconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleTorch()
                                    },
                                    modifier = Modifier.testTag("edge_action_torch")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_flashlight),
                                        contentDescription = "Linterna",
                                        tint = if (torchOn) scheme.primary else scheme.onSurface
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        onDismiss()
                                        onOpenSearch()
                                    },
                                    modifier = Modifier.testTag("edge_action_search")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_search),
                                        contentDescription = "Buscar"
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        onDismiss()
                                        onOpenFocus()
                                    },
                                    modifier = Modifier.testTag("edge_action_focus")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_timer),
                                        contentDescription = "Enfoque"
                                    )
                                }
                            }
                        }

                        // Active Mode quick switcher pill
                        item {
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCycleMode()
                                },
                                shape = KromaPillShape,
                                color = scheme.primaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = KromaSpacing.touchTargetMin)
                                    .testTag("edge_action_mode")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                                    modifier = Modifier.padding(horizontal = KromaSpacing.md)
                                ) {
                                    Icon(
                                        painter = painterResource(activeProfile.iconRes),
                                        contentDescription = null,
                                        tint = scheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Modo · ${activeProfile.label}",
                                        style = MaterialTheme.typography.labelLargeEmphasized,
                                        color = scheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Configurable Quick Apps
                        if (edgeApps.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Accesos",
                                    style = MaterialTheme.typography.labelSmallEmphasized,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                            items(edgeApps, key = { it.componentKey }) { app ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = KromaSpacing.touchTargetMin)
                                        .clip(MaterialTheme.shapes.large)
                                        .background(scheme.surfaceContainer)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDismiss()
                                            onLaunchApp(app, null, null)
                                        }
                                        .padding(horizontal = KromaSpacing.sm, vertical = KromaSpacing.xs)
                                        .testTag("edge_app_${app.packageName}")
                                ) {
                                    AppIconArtwork(
                                        app = app,
                                        shape = iconShapeStyle.toComposeShape(),
                                        size = 34.dp,
                                        themedIcons = themedIcons
                                    )
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyMediumEmphasized,
                                        color = scheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Live Clipboard section
                        item {
                            Spacer(modifier = Modifier.height(KromaSpacing.xs))
                            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.45f))
                            Spacer(modifier = Modifier.height(KromaSpacing.xs))
                            Text(
                                text = "Portapapeles",
                                style = MaterialTheme.typography.labelSmallEmphasized,
                                color = scheme.onSurfaceVariant
                            )
                        }

                        if (clipboardHistory.isEmpty()) {
                            item {
                                Text(
                                    text = "Copia texto en cualquier app y aparecerá aquí.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(clipboardHistory.take(4)) { clipText ->
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCopyClip(clipText)
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    color = scheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("edge_clip_item")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.xs),
                                        modifier = Modifier.padding(KromaSpacing.sm)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sym_content_copy),
                                            contentDescription = null,
                                            tint = scheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = clipText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = {
                                                onDismiss()
                                                onSearchClip(clipText)
                                            }
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_sym_search),
                                                contentDescription = "Buscar texto copiado",
                                                tint = scheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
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
