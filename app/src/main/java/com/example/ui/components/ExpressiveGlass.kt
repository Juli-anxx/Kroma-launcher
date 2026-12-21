package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.GlassStyle

/**
 * Translucent Liquid Glass × Material 3 Expressive container.
 * Combines tonal glass translucency, directional specular sheen, and luminous refraction rim borders
 * without triggering expensive concave elevation shadows.
 */
@Composable
fun ExpressiveGlassSurface(
    glassStyle: GlassStyle,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(30.dp),
    tintColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    alphaOverride: Float? = null,
    borderWidth: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val baseAlpha = (alphaOverride ?: glassStyle.surfaceAlpha).coerceIn(0.18f, 0.96f)
    val specular = glassStyle.specularAlpha

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glass_press_scale"
    )

    val sheenHighlight = if (isDarkSurface) {
        Color.White.copy(alpha = specular * 0.42f)
    } else {
        Color.White.copy(alpha = specular * 0.85f)
    }
    val sheenMid = Color.White.copy(alpha = specular * 0.06f)
    val sheenBottom = MaterialTheme.colorScheme.primary.copy(alpha = specular * 0.16f)

    val rimTop = if (isDarkSurface) {
        Color.White.copy(alpha = (specular * 1.15f).coerceAtMost(0.46f))
    } else {
        Color.White.copy(alpha = (specular * 1.6f).coerceAtMost(0.75f))
    }
    val rimBottom = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)

    val glassBrush = Brush.linearGradient(
        colors = listOf(sheenHighlight, sheenMid, sheenBottom),
        start = Offset(0f, 0f),
        end = Offset(700f, 900f)
    )
    val borderBrush = Brush.verticalGradient(
        colors = listOf(rimTop, rimBottom)
    )

    val clickableMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(tintColor.copy(alpha = baseAlpha))
            .background(glassBrush)
            .border(width = borderWidth, brush = borderBrush, shape = shape)
            .then(clickableMod)
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

/**
 * Full Material 3 Expressive Connected Segmented Button Group with spring-morphing corner radii.
 */
@Composable
fun <T> ExpressiveSegmentedGroup(
    items: List<T>,
    selectedItem: T,
    labelOf: (T) -> String,
    glassStyle: GlassStyle,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "seg"
) {
    val scheme = MaterialTheme.colorScheme
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(26.dp),
        tintColor = scheme.surfaceContainerHighest,
        alphaOverride = (glassStyle.surfaceAlpha + 0.08f).coerceAtMost(0.88f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            items.forEach { item ->
                val selected = item == selectedItem
                val bg by animateColorAsState(
                    targetValue = if (selected) scheme.primary else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "seg_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                    label = "seg_fg"
                )
                val corner by animateDpAsState(
                    targetValue = if (selected) 22.dp else 14.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "seg_corner"
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(corner))
                        .background(bg)
                        .clickable { onSelect(item) }
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                        .testTag("${tagPrefix}_${labelOf(item)}")
                ) {
                    Text(
                        text = labelOf(item),
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
