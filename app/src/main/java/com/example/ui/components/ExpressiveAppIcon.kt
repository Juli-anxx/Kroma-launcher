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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppIconRenderer
import com.example.model.AppInfo
import com.example.model.AppNotificationBadge
import com.example.model.IconShapeStyle
import com.example.ui.theme.KromaColorTokens
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.toComposeShape
import com.example.ui.theme.toPressedShape
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

/**
 * Shared icon artwork renderer guaranteeing:
 * 1. Normal mode: ALWAYS renders the app's real full-color icon with ZERO tinting, cleanly clipped
 *    to Kroma's chosen Expressive shape mask.
 * 2. Themed Material You mode: ONLY tints the app's genuine validated Android 13+ monochrome layer
 *    (`app.monochromeIcon`) over `primaryContainer`. If the app does not ship a monochrome layer,
 *    renders its real full-color icon — never a blank colored circle or invented glyph.
 * 3. Fallback: If `app.icon` is ever missing, immediately falls back to the system's real icon for
 *    that app (`getApplicationIcon` -> `defaultActivityIcon`) so no empty slot ever appears.
 */
@Composable
fun AppIconArtwork(
    app: AppInfo,
    shape: Shape,
    size: Dp,
    themedIcons: Boolean,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    val monochromeBitmap = if (themedIcons) app.monochromeIcon else null
    val fallbackFullColor = remember(app.packageName, app.icon) {
        if (app.icon != null) {
            null
        } else {
            val pm = context.packageManager
            runCatching {
                AppIconRenderer.renderDrawable(
                    pm.getApplicationIcon(app.packageName),
                    extractMonochrome = false
                )?.fullColor
            }.getOrNull() ?: runCatching {
                AppIconRenderer.renderDrawable(
                    pm.defaultActivityIcon,
                    extractMonochrome = false
                )?.fullColor
            }.getOrNull()
        }
    }

    val resolvedFullColor = app.icon ?: fallbackFullColor

    if (monochromeBitmap != null) {
        val monoTint = remember(scheme.onPrimaryContainer) {
            ColorFilter.tint(scheme.onPrimaryContainer, BlendMode.SrcIn)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(scheme.primaryContainer)
        ) {
            Image(
                bitmap = monochromeBitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = monoTint,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else if (resolvedFullColor != null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(shape)
        ) {
            Image(
                bitmap = resolvedFullColor,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(scheme.surfaceContainerHigh)
        ) {
            Text(
                text = app.label.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface
            )
        }
    }
}

/**
 * Kroma Expressive App Icon:
 * - Press feedback: scales to 0.9f with subtle corner morph using MaterialTheme.motionScheme.fastSpatialSpec()
 *   and rebounds cleanly on release.
 * - Full-color icons by default; real Material You monochrome layer ONLY when enabled and provided by the app.
 * - Captures window bounds so apps open cleanly from the tapped icon via ActivityOptions.makeClipRevealAnimation.
 * - Plain readable labels with subtle shadow protection over wallpaper (no pill behind each name).
 */
@Composable
fun NotificationCountBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    if (count <= 0) return
    val scheme = MaterialTheme.colorScheme
    val label = if (count > 99) "99+" else count.toString()
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(com.example.ui.theme.KromaPillShape)
            .background(scheme.primary)
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun IsolatedIconBadgeOverlay(
    packageName: String,
    fallbackCount: Int,
    badgesFlow: StateFlow<Map<String, AppNotificationBadge>>?,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val liveCount = if (badgesFlow != null) {
        val badges by badgesFlow.collectAsStateWithLifecycle()
        badges[packageName]?.count ?: fallbackCount
    } else {
        fallbackCount
    }
    if (liveCount > 0) {
        NotificationCountBadge(
            count = liveCount,
            modifier = modifier.testTag("badge_$packageName")
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveAppIcon(
    app: AppInfo,
    iconShapeStyle: IconShapeStyle,
    iconSize: Dp = 54.dp,
    showLabel: Boolean = true,
    overWallpaper: Boolean = true,
    themedIcons: Boolean = false,
    notificationCount: Int = 0,
    notificationBadgesFlow: StateFlow<Map<String, AppNotificationBadge>>? = null,
    showNotificationBadges: Boolean = true,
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
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            AppIconArtwork(
                app = app,
                shape = activeShape,
                size = iconSize,
                themedIcons = themedIcons,
                modifier = Modifier
                    .onGloballyPositioned { coords ->
                        val b = coords.boundsInWindow()
                        iconBounds = Rect(
                            b.left.roundToInt(),
                            b.top.roundToInt(),
                            b.right.roundToInt(),
                            b.bottom.roundToInt()
                        )
                    }
            )
            IsolatedIconBadgeOverlay(
                packageName = app.packageName,
                fallbackCount = notificationCount,
                badgesFlow = notificationBadgesFlow,
                enabled = showNotificationBadges,
                modifier = Modifier.align(Alignment.TopEnd)
            )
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
