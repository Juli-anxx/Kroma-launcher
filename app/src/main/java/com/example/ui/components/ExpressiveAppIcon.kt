package com.example.ui.components

import android.graphics.Rect
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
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
import com.example.model.IconShapeStyle
import com.example.ui.theme.KromaColorTokens
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.toComposeShape
import com.example.ui.theme.toPressedShape
import kotlin.math.roundToInt

/**
 * Kroma Expressive App Icon:
 * - Press feedback: scales to 0.9f with subtle corner morph using MaterialTheme.motionScheme.fastSpatialSpec()
 *   and rebounds cleanly on release.
 * - Full-color icons by default or full M3 themed monochrome (primaryContainer + onPrimaryContainer, never desaturated gray).
 * - Captures window bounds so apps open cleanly from the tapped icon via ActivityOptions.makeClipRevealAnimation.
 * - Plain readable labels with subtle shadow protection over wallpaper (no pill behind each name).
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveAppIcon(
    app: AppInfo,
    iconShapeStyle: IconShapeStyle,
    iconSize: Dp = 54.dp,
    showLabel: Boolean = true,
    overWallpaper: Boolean = true,
    themedIcons: Boolean = false,
    onClick: () -> Unit,
    onClickWithBounds: ((View, Rect) -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val hostView = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    var iconBounds by remember { mutableStateOf<Rect?>(null) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "icon_press_scale"
    )

    val activeShape = if (pressed) iconShapeStyle.toPressedShape() else iconShapeStyle.toComposeShape()
    val containerBg = if (themedIcons) scheme.primaryContainer else scheme.surfaceContainerHigh

    val themedColorFilter = remember(themedIcons, scheme.onPrimaryContainer) {
        if (themedIcons) {
            ColorFilter.tint(scheme.onPrimaryContainer, BlendMode.SrcIn)
        } else {
            null
        }
    }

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
                    val rect = iconBounds
                    if (onClickWithBounds != null && rect != null) {
                        onClickWithBounds(hostView, rect)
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
            .padding(vertical = KromaSpacing.xs)
            .testTag("app_icon_${app.packageName}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(iconSize)
                .onGloballyPositioned { coords ->
                    val b = coords.boundsInWindow()
                    iconBounds = Rect(
                        b.left.roundToInt(),
                        b.top.roundToInt(),
                        b.right.roundToInt(),
                        b.bottom.roundToInt()
                    )
                }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(activeShape)
                .background(containerBg)
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    colorFilter = themedColorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (themedIcons) KromaSpacing.sm else 0.dp)
                        .clip(activeShape)
                )
            } else {
                Text(
                    text = app.label.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = if (themedIcons) scheme.onPrimaryContainer else scheme.primary
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = if (overWallpaper) {
                    MaterialTheme.typography.labelMedium.copy(shadow = wallpaperTextShadow)
                } else {
                    MaterialTheme.typography.labelMedium
                },
                color = if (overWallpaper) KromaColorTokens.OnWallpaperPrimary else scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}
