package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwipeDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppInfo
import com.example.model.EdgePanelSide
import com.example.model.GlassStyle
import com.example.model.IconShapeStyle
import com.example.ui.theme.toComposeShape

/**
 * Feature 2: One UI Edge Panel Handle.
 * Discreet translucent vertical glass pill on the chosen screen edge with a full 48dp touch target.
 */
@Composable
fun OneUiEdgeHandle(
    side: EdgePanelSide,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isRight = side == EdgePanelSide.RIGHT

    Box(
        contentAlignment = if (isRight) Alignment.CenterEnd else Alignment.CenterStart,
        modifier = modifier
            .width(48.dp)
            .height(104.dp)
            .semantics { contentDescription = "Abrir Panel Edge" }
            .pointerInput(side) {
                var accum = 0f
                detectHorizontalDragGestures(
                    onDragStart = { accum = 0f },
                    onHorizontalDrag = { _, dragAmount -> accum += dragAmount },
                    onDragEnd = {
                        if ((isRight && accum < -24f) || (!isRight && accum > 24f)) {
                            onOpen()
                        }
                    }
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onOpen
            )
            .padding(horizontal = 4.dp)
            .testTag("edge_panel_handle")
    ) {
        Box(
            modifier = Modifier
                .width(7.dp)
                .height(74.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                            scheme.primary.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.35f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.45f),
                    shape = CircleShape
                )
        )
    }
}

/**
 * Feature 2: One UI Edge Panel Slide-Over Sidebar.
 * Frosted Liquid Glass drawer holding favorite apps and express tools.
 */
@Composable
fun OneUiEdgePanelOverlay(
    side: EdgePanelSide,
    favoriteApps: List<AppInfo>,
    glassStyle: GlassStyle,
    iconShapeStyle: IconShapeStyle,
    torchOn: Boolean,
    oneHandedMode: Boolean,
    onDismiss: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onToggleTorch: () -> Unit,
    onOpenCalculator: () -> Unit,
    onToggleOneHanded: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStudio: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val scheme = MaterialTheme.colorScheme
    val isRight = side == EdgePanelSide.RIGHT

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.32f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 20.dp)
            .testTag("edge_panel_overlay")
    ) {
        ExpressiveGlassSurface(
            glassStyle = glassStyle,
            shape = RoundedCornerShape(32.dp),
            tintColor = scheme.surfaceContainerLow,
            alphaOverride = (glassStyle.surfaceAlpha + 0.30f).coerceAtMost(0.94f),
            modifier = Modifier
                .align(if (isRight) Alignment.CenterEnd else Alignment.CenterStart)
                .width(188.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Panel Edge",
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("edge_panel_close")) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar Panel Edge",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Favorite apps vertical shortcut list
                if (favoriteApps.isNotEmpty()) {
                    Text(
                        text = "Apps rápidas",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                    )
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 228.dp)
                    ) {
                        items(favoriteApps.take(6), key = { it.packageName }) { app ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(scheme.surfaceContainerHigh.copy(alpha = 0.55f))
                                    .clickable { onLaunchApp(app) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(iconShapeStyle.toComposeShape())
                                        .background(scheme.surfaceContainerHighest)
                                ) {
                                    if (app.icon != null) {
                                        Image(
                                            bitmap = app.icon,
                                            contentDescription = app.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().padding(2.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Apps,
                                            contentDescription = app.label,
                                            tint = scheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.45f))
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Herramientas",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EdgeToolButton(
                        icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = if (torchOn) "Linterna ON" else "Linterna",
                        active = torchOn,
                        onClick = onToggleTorch,
                        testTagName = "edge_tool_torch"
                    )
                    EdgeToolButton(
                        icon = Icons.Rounded.Calculate,
                        label = "Calculadora",
                        active = false,
                        onClick = onOpenCalculator,
                        testTagName = "edge_tool_calc"
                    )
                    EdgeToolButton(
                        icon = Icons.Rounded.SwipeDown,
                        label = if (oneHandedMode) "Una mano ON" else "Una mano",
                        active = oneHandedMode,
                        onClick = onToggleOneHanded,
                        testTagName = "edge_tool_one_hand"
                    )
                    EdgeToolButton(
                        icon = Icons.Rounded.Palette,
                        label = "Kroma Studio",
                        active = false,
                        onClick = onOpenStudio,
                        testTagName = "edge_tool_studio"
                    )
                    EdgeToolButton(
                        icon = Icons.Rounded.Settings,
                        label = "Ajustes",
                        active = false,
                        onClick = onOpenSettings,
                        testTagName = "edge_tool_settings"
                    )
                }
            }
        }
    }
}

@Composable
private fun EdgeToolButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTagName: String
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (active) scheme.primaryContainer else scheme.surfaceContainerHigh.copy(alpha = 0.62f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTagName)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) scheme.onPrimaryContainer else scheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) scheme.onPrimaryContainer else scheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
