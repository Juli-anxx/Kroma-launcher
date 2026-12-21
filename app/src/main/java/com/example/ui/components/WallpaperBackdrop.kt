package com.example.ui.components

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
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

/**
 * Crisp full-bleed wallpaper engineered for locked 120/144 Hz rendering:
 * - Zero heavy full-screen blur that drops frames.
 * - Gentle atmospheric edge vignette only so editorial Fraunces clock and plain icon labels remain effortless to read.
 */
@Composable
fun WallpaperBackdrop(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    scaleProvider: () -> Float = { 1f },
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(
            targetState = Pair(wallpaperPreset, customWallpaperUri),
            animationSpec = spring(stiffness = Spring.StiffnessLow),
            label = "wallpaper_crossfade",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = scaleProvider()
                    scaleX = s
                    scaleY = s
                }
        ) { (preset, customUri) ->
            WallpaperArtLayer(
                preset = preset,
                customUri = customUri,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Subtle atmospheric legibility gradient — wallpaper shines through untouched in the center
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.22f),
                        0.32f to Color.Transparent,
                        0.68f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.34f)
                    )
                )
        )
    }
}

/**
 * Local hardware-blurred frosted glass pill used EXCLUSIVELY for the floating 4-app Dock and the Live Capsule.
 * Blurs ONLY the small clipped pill bounds so 120/144 Hz smoothness is preserved everywhere, with zero bright border.
 */
@Composable
fun FrostedPillContainer(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val localBlurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(radius = 22.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
    } else {
        Modifier
    }

    Box(
        modifier = modifier.clip(shape)
    ) {
        // Real blurred slice of the active wallpaper behind this small pill
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(localBlurMod)
        ) {
            WallpaperArtLayer(
                preset = wallpaperPreset,
                customUri = customWallpaperUri,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.6f
                        scaleY = 1.6f
                    }
            )
        }

        // Translucent tonal frost tint — zero glowing rim border, zero harsh shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    scheme.surfaceContainerHigh.copy(
                        alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.56f else 0.78f
                    )
                )
        )

        content()
    }
}

@Composable
private fun WallpaperArtLayer(
    preset: WallpaperPreset,
    customUri: String?,
    modifier: Modifier = Modifier
) {
    when (preset) {
        WallpaperPreset.TERRACOTA_ART -> Image(
            painter = painterResource(id = R.drawable.img_wall_terracota_1797861705523),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        WallpaperPreset.BOSQUE_ART -> Image(
            painter = painterResource(id = R.drawable.img_wall_bosque_1797861709630),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        WallpaperPreset.COBALTO_ART -> Image(
            painter = painterResource(id = R.drawable.img_wall_cobalto_1797861710161),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        WallpaperPreset.CUSTOM_PHOTO -> {
            if (!customUri.isNullOrBlank()) {
                AsyncImage(
                    model = customUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                )
            } else {
                StaticExpressiveAura(modifier = modifier)
            }
        }
        WallpaperPreset.DYNAMIC_MESH -> StaticExpressiveAura(modifier = modifier)
    }
}

/**
 * Calm, zero-jank monochromatic tonal atmospheric mesh for Aura preset (no idle infinite loop burning frames).
 */
@Composable
private fun StaticExpressiveAura(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val bg = scheme.background
    val c1 = scheme.primaryContainer
    val c2 = scheme.secondaryContainer
    val accent = scheme.primary

    Canvas(modifier = modifier.background(bg)) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c1.copy(alpha = 0.85f), Color.Transparent),
                center = Offset(w * 0.24f, h * 0.22f),
                radius = w * 0.90f
            ),
            radius = w * 0.90f,
            center = Offset(w * 0.24f, h * 0.22f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c2.copy(alpha = 0.72f), Color.Transparent),
                center = Offset(w * 0.82f, h * 0.62f),
                radius = w * 0.80f
            ),
            radius = w * 0.80f,
            center = Offset(w * 0.82f, h * 0.62f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.68f, h * 0.16f),
                radius = w * 0.56f
            ),
            radius = w * 0.56f,
            center = Offset(w * 0.68f, h * 0.16f)
        )
    }
}
