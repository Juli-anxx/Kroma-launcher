package com.example.ui.components

import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.WallpaperPreset
import com.example.ui.theme.KromaColorTokens
import com.example.ui.theme.KromaPillShape

/**
 * Full-bleed crisp wallpaper for 120/144 Hz frame pacing:
 * - Zero full-screen blur or idle animation loops.
 * - Subtle top/bottom vignette for clock and icon legibility without containers.
 * - Zero hardcoded hex values — reads strictly from KromaColorTokens and MaterialTheme.colorScheme.
 */
@Composable
fun WallpaperBackdrop(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    scaleProvider: () -> Float = { 1.0f },
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme

    Box(modifier = modifier.fillMaxSize()) {
        val layerModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val s = scaleProvider()
                scaleX = s
                scaleY = s
            }

        WallpaperImageLayer(
            wallpaperPreset = wallpaperPreset,
            customWallpaperUri = customWallpaperUri,
            modifier = layerModifier
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to KromaColorTokens.WallpaperVignetteEdge,
                        0.28f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to KromaColorTokens.WallpaperVignetteBottom
                    )
                )
        )
    }
}

@Composable
internal fun WallpaperImageLayer(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme

    when (wallpaperPreset) {
        WallpaperPreset.TERRACOTA_ART -> {
            Image(
                painter = painterResource(id = R.drawable.img_wall_terracota_1797861705523),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }

        WallpaperPreset.BOSQUE_ART -> {
            Image(
                painter = painterResource(id = R.drawable.img_wall_bosque_1797861709630),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }

        WallpaperPreset.COBALTO_ART -> {
            Image(
                painter = painterResource(id = R.drawable.img_wall_cobalto_1797861710161),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }

        WallpaperPreset.CUSTOM_PHOTO -> {
            if (!customWallpaperUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(customWallpaperUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                )
            } else {
                StaticAuraCanvas(scheme.primary, scheme.primaryContainer, scheme.surface, modifier)
            }
        }

        WallpaperPreset.DYNAMIC_MESH -> {
            StaticAuraCanvas(scheme.primary, scheme.primaryContainer, scheme.surface, modifier)
        }
    }
}

@Composable
private fun StaticAuraCanvas(
    primary: Color,
    primaryContainer: Color,
    surface: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.background(surface)) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(surface, primaryContainer.copy(alpha = 0.52f), surface)
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(w * 0.24f, h * 0.22f),
                radius = w * 0.82f
            ),
            radius = w * 0.82f,
            center = Offset(w * 0.24f, h * 0.22f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryContainer.copy(alpha = 0.48f), Color.Transparent),
                center = Offset(w * 0.80f, h * 0.78f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.80f, h * 0.78f)
        )
    }
}

/**
 * Localized frosted glass surface used EXCLUSIVELY for the floating dock and live Kroma capsule.
 * Applies hardware RenderEffect blur (API 31+) strictly clipped to the pill bounds — zero
 * full-screen blur overhead and zero glowing border.
 */
@Composable
fun FrostedPillContainer(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    shape: Shape = KromaPillShape,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(22.dp)
    } else {
        Modifier
    }

    Box(modifier = modifier.clip(shape)) {
        WallpaperImageLayer(
            wallpaperPreset = wallpaperPreset,
            customWallpaperUri = customWallpaperUri,
            modifier = Modifier
                .matchParentSize()
                .then(blurModifier)
                .graphicsLayer { alpha = 0.60f }
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(scheme.surfaceContainerHigh.copy(alpha = 0.74f))
        )
        content()
    }
}
