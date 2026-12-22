package com.example.ui.components

import android.net.Uri
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DrawerSurfaceStyle
import com.example.model.SearchPillIntensity
import com.example.model.WallpaperPreset
import com.example.ui.theme.KromaColorTokens
import com.example.ui.theme.KromaPillShape

/**
 * Full-bleed crisp wallpaper for 120/144 Hz frame pacing:
 * - Zero full-screen blur or idle animation loops on resting Home.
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
 * Translucent App Drawer backdrop:
 * - Renders hardware RenderEffect wallpaper blur (API 31+) with dynamic tint derived from the
 *   active wallpaper's Material 3 color scheme.
 * - Opacity and blur radius continuously follow the opening gesture (`progressProvider`).
 * - Automatic contrast adaptation based on surface luminance (light vs dark theme) so labels
 *   and icons stay razor-sharp over any wallpaper.
 * - Respects user preference: `TRANSLUCENT`, `SOLID`, or `AUTO`.
 */
@Composable
fun DrawerTranslucentBackdrop(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    surfaceStyle: DrawerSurfaceStyle,
    progressProvider: () -> Float = { 1f },
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val progress = progressProvider().coerceIn(0f, 1f)
    val isLightSurface = scheme.surface.luminance() > 0.5f

    val useTranslucent = when (surfaceStyle) {
        DrawerSurfaceStyle.TRANSLUCENT -> true
        DrawerSurfaceStyle.SOLID -> false
        DrawerSurfaceStyle.AUTO -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (useTranslucent) {
            val blurRadius = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (28f * progress).dp
            } else {
                0.dp
            }
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.5.dp) {
                Modifier.blur(blurRadius)
            } else {
                Modifier
            }

            // Blurred wallpaper layer scaled subtly to hide blur edge artifacts
            WallpaperImageLayer(
                wallpaperPreset = wallpaperPreset,
                customWallpaperUri = customWallpaperUri,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.06f
                        scaleY = 1.06f
                        alpha = (0.35f + 0.65f * progress).coerceIn(0f, 1f)
                    }
                    .then(blurModifier)
            )

            // Adaptive dynamic wallpaper tint with automatic light/dark contrast floor
            val topAlpha = if (isLightSurface) 0.80f else 0.74f
            val midAlpha = if (isLightSurface) 0.76f else 0.70f
            val bottomAlpha = if (isLightSurface) 0.86f else 0.82f
            val accentVeilAlpha = if (isLightSurface) 0.18f else 0.24f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = (0.28f + 0.72f * progress).coerceIn(0f, 1f) }
                    .background(
                        Brush.verticalGradient(
                            0.0f to scheme.surface.copy(alpha = topAlpha),
                            0.45f to scheme.surfaceContainerLow.copy(alpha = midAlpha),
                            1.0f to scheme.surface.copy(alpha = bottomAlpha)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = progress }
                    .background(
                        Brush.verticalGradient(
                            0.0f to scheme.primaryContainer.copy(alpha = accentVeilAlpha),
                            0.55f to scheme.secondaryContainer.copy(alpha = accentVeilAlpha * 0.55f),
                            1.0f to Color.Transparent
                        )
                    )
            )
        } else {
            // Solid crisp M3 tonal surface whose opacity smoothly tracks the opening gesture
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = (0.65f + 0.35f * progress).coerceIn(0f, 1f) }
                    .background(scheme.surface)
            )
        }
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

/**
 * Matte translucent pill with dynamic multi-stop gradient drawn exclusively from the active
 * Material 3 color scheme, tailored for the thumb-reachable Bottom Search Pill.
 */
@Composable
fun MatteGradientPillContainer(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    intensity: SearchPillIntensity,
    shape: Shape = KromaPillShape,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isLight = scheme.surface.luminance() > 0.5f
    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(24.dp)
    } else {
        Modifier
    }

    val (surfaceAlpha, primaryAlpha, secondaryAlpha, rimAlpha) = when (intensity) {
        SearchPillIntensity.SUBTLE -> arrayOf(
            if (isLight) 0.72f else 0.66f,
            0.14f,
            0.10f,
            0.18f
        )
        SearchPillIntensity.BALANCED -> arrayOf(
            if (isLight) 0.80f else 0.74f,
            0.26f,
            0.20f,
            0.26f
        )
        SearchPillIntensity.VIVID -> arrayOf(
            if (isLight) 0.86f else 0.80f,
            0.44f,
            0.34f,
            0.36f
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .border(
                BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = rimAlpha)),
                shape = shape
            )
    ) {
        WallpaperImageLayer(
            wallpaperPreset = wallpaperPreset,
            customWallpaperUri = customWallpaperUri,
            modifier = Modifier
                .matchParentSize()
                .then(blurModifier)
                .graphicsLayer { alpha = 0.52f }
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(scheme.surfaceContainerHigh.copy(alpha = surfaceAlpha))
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to scheme.primaryContainer.copy(alpha = primaryAlpha),
                        0.52f to scheme.surfaceContainerHighest.copy(alpha = secondaryAlpha * 0.8f),
                        1.0f to scheme.tertiaryContainer.copy(alpha = secondaryAlpha)
                    )
                )
        )
        content()
    }
}
