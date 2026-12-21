package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DoubleArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppInfo
import com.example.model.GlassStyle
import com.example.model.IconShapeStyle
import com.example.ui.theme.toComposeShape

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveAppIcon(
    app: AppInfo,
    iconShapeStyle: IconShapeStyle,
    iconSize: Dp = 56.dp,
    showLabel: Boolean = true,
    themedIcons: Boolean = false,
    glassStyle: GlassStyle = GlassStyle.LIQUID,
    hasDoubleTapShortcut: Boolean = false,
    onClick: () -> Unit,
    onDoubleClick: (() -> Unit)? = null,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "icon_press_scale"
    )

    val shape = iconShapeStyle.toComposeShape()
    val scheme = MaterialTheme.colorScheme

    val grayscaleFilter = remember(themedIcons) {
        if (themedIcons) {
            val matrix = ColorMatrix().apply { setToSaturation(0.15f) }
            ColorFilter.colorMatrix(matrix)
        } else {
            null
        }
    }

    val containerAlpha = when (glassStyle) {
        GlassStyle.LIQUID -> 0.56f
        GlassStyle.FROSTED -> 0.74f
        GlassStyle.TONAL -> 0.94f
    }

    val glossBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = glassStyle.specularAlpha * 0.65f),
            Color.Transparent,
            Color.Black.copy(alpha = 0.08f)
        )
    )
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = (glassStyle.specularAlpha * 1.2f).coerceAtMost(0.48f)),
            scheme.outlineVariant.copy(alpha = 0.25f)
        )
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .widthIn(min = 64.dp, max = 88.dp)
            .clip(RoundedCornerShape(18.dp))
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick,
                onDoubleClick = onDoubleClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("app_icon_${app.packageName}")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(
                        if (themedIcons) scheme.primaryContainer.copy(alpha = containerAlpha + 0.12f)
                        else scheme.surfaceContainerHigh.copy(alpha = containerAlpha)
                    )
                    .background(glossBrush)
                    .border(
                        width = 1.dp,
                        brush = rimBrush,
                        shape = shape
                    )
            ) {
                if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        colorFilter = grayscaleFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (themedIcons) 9.dp else 4.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = app.label,
                        tint = if (themedIcons) scheme.onPrimaryContainer else scheme.primary,
                        modifier = Modifier.size(iconSize * 0.52f)
                    )
                }
            }

            if (hasDoubleTapShortcut) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(scheme.tertiary)
                        .border(1.5.dp, scheme.surface, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DoubleArrow,
                        contentDescription = null,
                        tint = scheme.onTertiary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(scheme.surface.copy(alpha = if (glassStyle == GlassStyle.LIQUID) 0.28f else 0.14f))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}
