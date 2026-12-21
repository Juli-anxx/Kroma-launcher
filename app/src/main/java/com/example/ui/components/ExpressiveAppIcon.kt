package com.example.ui.components

import android.graphics.Rect
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppInfo
import com.example.model.GlassStyle
import com.example.model.IconShapeStyle
import com.example.ui.theme.toComposeShape
import kotlin.math.roundToInt

/**
 * Clean 2026 flagship app icon:
 * - Scales to 0.92 with physical spring bounce on touch.
 * - Captures exact window bounds so the app launches visually from the icon.
 * - Plain text label with subtle soft shadow on wallpaper (zero pill background, zero glowing rim border).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveAppIcon(
    app: AppInfo,
    iconShapeStyle: IconShapeStyle,
    iconSize: Dp = 54.dp,
    showLabel: Boolean = true,
    overWallpaper: Boolean = true,
    themedIcons: Boolean = false,
    @Suppress("UNUSED_PARAMETER") glassStyle: GlassStyle = GlassStyle.LIQUID,
    @Suppress("UNUSED_PARAMETER") hasDoubleTapShortcut: Boolean = false,
    onClick: () -> Unit,
    onClickWithBounds: ((View, Rect) -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val hostView = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var iconBounds by remember { mutableStateOf<Rect?>(null) }

    // Physical spring 0.92 press feedback
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = 0.56f,
            stiffness = 520f
        ),
        label = "icon_press_scale"
    )

    val shape = iconShapeStyle.toComposeShape()
    val scheme = MaterialTheme.colorScheme

    val grayscaleFilter = remember(themedIcons) {
        if (themedIcons) {
            val matrix = ColorMatrix().apply { setToSaturation(0.12f) }
            ColorFilter.colorMatrix(matrix)
        } else {
            null
        }
    }

    val labelColor = if (overWallpaper) Color.White else scheme.onSurface
    val labelShadow = if (overWallpaper) {
        Shadow(
            color = Color.Black.copy(alpha = 0.58f),
            offset = Offset(0f, 2f),
            blurRadius = 8f
        )
    } else {
        null
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .widthIn(min = 56.dp, max = 88.dp)
            .clip(RoundedCornerShape(16.dp))
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    val b = iconBounds
                    if (onClickWithBounds != null && b != null) {
                        onClickWithBounds(hostView, b)
                    } else {
                        onClick()
                    }
                },
                onDoubleClick = onDoubleClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("app_icon_${app.packageName}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(iconSize)
                .onGloballyPositioned { coords ->
                    val rect = coords.boundsInWindow()
                    iconBounds = Rect(
                        rect.left.roundToInt(),
                        rect.top.roundToInt(),
                        rect.right.roundToInt(),
                        rect.bottom.roundToInt()
                    )
                }
                .clip(shape)
                .background(
                    if (themedIcons) scheme.primaryContainer
                    else scheme.surfaceContainerHigh.copy(alpha = if (overWallpaper) 0.35f else 0.72f)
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
                        .padding(if (themedIcons) 8.dp else 0.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = app.label,
                    tint = if (themedIcons) scheme.onPrimaryContainer else scheme.primary,
                    modifier = Modifier.size(iconSize * 0.50f)
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelMedium.copy(shadow = labelShadow),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
