package com.example.ui.components

import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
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
import com.example.model.AppMaterialStyle
import com.example.model.DrawerSurfaceStyle
import com.example.model.SearchPillIntensity
import com.example.model.WallpaperPreset
import com.example.ui.theme.KromaColorTokens
import com.example.ui.theme.KromaPillShape

/**
 * Shared live backdrop & material state distributed via CompositionLocal so Dock, Drawer,
 * Search, Isla Kroma, Smart Folders, and Settings cards morph in unison when the user switches
 * between FROSTED, TRANSLUCID, and GLASS or changes wallpapers.
 */
@Immutable
data class KromaMaterialBackdropState(
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.TERRACOTA_ART,
    val customWallpaperUri: String? = null,
    val materialStyle: AppMaterialStyle = AppMaterialStyle.FROSTED
)

val LocalKromaMaterialBackdrop = compositionLocalOf { KromaMaterialBackdropState() }

/**
 * Role tuning for KromaMaterialSurface so each surface preserves crisp legibility while
 * remaining unmistakably FROSTED, TRANSLUCID, or GLASS.
 */
enum class KromaMaterialRole {
    PILL,
    CARD,
    OVERLAY
}

private data class MaterialTargetParams(
    val blurDp: Float,
    val wallpaperAlpha: Float,
    val tintAlpha: Float,
    val accentWashAlpha: Float,
    val borderAlpha: Float,
    val specularAlpha: Float
)

private fun targetParamsFor(
    style: AppMaterialStyle,
    role: KromaMaterialRole,
    isLightSurface: Boolean
): MaterialTargetParams {
    val lightBoost = if (isLightSurface) 0.06f else 0f
    return when (style) {
        AppMaterialStyle.FROSTED -> when (role) {
            KromaMaterialRole.PILL -> MaterialTargetParams(
                blurDp = 28f,
                wallpaperAlpha = 0.66f,
                tintAlpha = (0.76f + lightBoost).coerceAtMost(0.88f),
                accentWashAlpha = 0.24f,
                borderAlpha = 0.14f,
                specularAlpha = 0.0f
            )
            KromaMaterialRole.CARD -> MaterialTargetParams(
                blurDp = 26f,
                wallpaperAlpha = 0.56f,
                tintAlpha = (0.82f + lightBoost).coerceAtMost(0.92f),
                accentWashAlpha = 0.22f,
                borderAlpha = 0.14f,
                specularAlpha = 0.0f
            )
            KromaMaterialRole.OVERLAY -> MaterialTargetParams(
                blurDp = 30f,
                wallpaperAlpha = 0.62f,
                tintAlpha = (0.80f + lightBoost).coerceAtMost(0.90f),
                accentWashAlpha = 0.26f,
                borderAlpha = 0.16f,
                specularAlpha = 0.0f
            )
        }

        AppMaterialStyle.TRANSLUCID -> when (role) {
            KromaMaterialRole.PILL -> MaterialTargetParams(
                blurDp = 12f,
                wallpaperAlpha = 0.54f,
                tintAlpha = (0.60f + lightBoost).coerceAtMost(0.76f),
                accentWashAlpha = 0.20f,
                borderAlpha = 0.22f,
                specularAlpha = 0.06f
            )
            KromaMaterialRole.CARD -> MaterialTargetParams(
                blurDp = 10f,
                wallpaperAlpha = 0.44f,
                tintAlpha = (0.70f + lightBoost).coerceAtMost(0.84f),
                accentWashAlpha = 0.18f,
                borderAlpha = 0.22f,
                specularAlpha = 0.05f
            )
            KromaMaterialRole.OVERLAY -> MaterialTargetParams(
                blurDp = 14f,
                wallpaperAlpha = 0.52f,
                tintAlpha = (0.66f + lightBoost).coerceAtMost(0.80f),
                accentWashAlpha = 0.22f,
                borderAlpha = 0.24f,
                specularAlpha = 0.07f
            )
        }

        AppMaterialStyle.GLASS -> when (role) {
            KromaMaterialRole.PILL -> MaterialTargetParams(
                blurDp = 18f,
                wallpaperAlpha = 0.48f,
                tintAlpha = (0.48f + lightBoost).coerceAtMost(0.68f),
                accentWashAlpha = 0.22f,
                borderAlpha = 0.64f,
                specularAlpha = 0.26f
            )
            KromaMaterialRole.CARD -> MaterialTargetParams(
                blurDp = 16f,
                wallpaperAlpha = 0.38f,
                tintAlpha = (0.60f + lightBoost).coerceAtMost(0.76f),
                accentWashAlpha = 0.20f,
                borderAlpha = 0.58f,
                specularAlpha = 0.22f
            )
            KromaMaterialRole.OVERLAY -> MaterialTargetParams(
                blurDp = 20f,
                wallpaperAlpha = 0.44f,
                tintAlpha = (0.56f + lightBoost).coerceAtMost(0.74f),
                accentWashAlpha = 0.24f,
                borderAlpha = 0.62f,
                specularAlpha = 0.24f
            )
        }
    }
}

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun interpolatedParamsFor(
    continuousPosition: Float,
    role: KromaMaterialRole,
    isLightSurface: Boolean
): MaterialTargetParams {
    val styles = AppMaterialStyle.entries
    val clamped = continuousPosition.coerceIn(0f, styles.lastIndex.toFloat())
    val lowIdx = clamped.toInt().coerceIn(0, styles.lastIndex)
    val highIdx = (lowIdx + 1).coerceAtMost(styles.lastIndex)
    val frac = clamped - lowIdx
    val a = targetParamsFor(styles[lowIdx], role, isLightSurface)
    val b = targetParamsFor(styles[highIdx], role, isLightSurface)
    return MaterialTargetParams(
        blurDp = lerpFloat(a.blurDp, b.blurDp, frac),
        wallpaperAlpha = lerpFloat(a.wallpaperAlpha, b.wallpaperAlpha, frac),
        tintAlpha = lerpFloat(a.tintAlpha, b.tintAlpha, frac),
        accentWashAlpha = lerpFloat(a.accentWashAlpha, b.accentWashAlpha, frac),
        borderAlpha = lerpFloat(a.borderAlpha, b.borderAlpha, frac),
        specularAlpha = lerpFloat(a.specularAlpha, b.specularAlpha, frac)
    )
}

/**
 * Unified Material 3 Expressive surface engine for Kroma:
 * - FROSTED: deep wallpaper blur + matte dynamic color-scheme tint (never flat gray).
 * - TRANSLUCID: light blur + translucent dynamic tint revealing wallpaper depth.
 * - GLASS: higher transparency + luminous gradient rim + soft crystal reflection sheen.
 * - Smoothly morphs blur, tint, opacity, border, and specular highlight via MaterialTheme.motionScheme
 *   when switching materials or scrubbing continuously (`continuousPosition`).
 * - Automatic text/icon contrast guaranteed across light and dark dynamic themes.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KromaMaterialSurface(
    shape: Shape = KromaPillShape,
    role: KromaMaterialRole = KromaMaterialRole.CARD,
    wallpaperPreset: WallpaperPreset? = null,
    customWallpaperUri: String? = null,
    materialStyle: AppMaterialStyle? = null,
    continuousPosition: Float? = null,
    accentBoost: Float = 1f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val backdrop = LocalKromaMaterialBackdrop.current
    val effectiveWallpaper = wallpaperPreset ?: backdrop.wallpaperPreset
    val effectiveCustomUri = customWallpaperUri ?: backdrop.customWallpaperUri
    val effectiveStyle = materialStyle ?: backdrop.materialStyle

    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val isLightSurface = scheme.surface.luminance() > 0.5f

    val target = if (continuousPosition != null) {
        interpolatedParamsFor(continuousPosition, role, isLightSurface)
    } else {
        targetParamsFor(effectiveStyle, role, isLightSurface)
    }

    val blurDp by animateFloatAsState(
        targetValue = target.blurDp,
        animationSpec = motion.defaultSpatialSpec(),
        label = "kroma_mat_blur"
    )
    val wallpaperAlpha by animateFloatAsState(
        targetValue = target.wallpaperAlpha,
        animationSpec = motion.defaultEffectsSpec(),
        label = "kroma_mat_wall_alpha"
    )
    val tintAlpha by animateFloatAsState(
        targetValue = target.tintAlpha,
        animationSpec = motion.defaultEffectsSpec(),
        label = "kroma_mat_tint_alpha"
    )
    val accentWashAlpha by animateFloatAsState(
        targetValue = (target.accentWashAlpha * accentBoost).coerceIn(0f, 0.58f),
        animationSpec = motion.defaultEffectsSpec(),
        label = "kroma_mat_accent_alpha"
    )
    val borderAlpha by animateFloatAsState(
        targetValue = target.borderAlpha,
        animationSpec = motion.defaultEffectsSpec(),
        label = "kroma_mat_border_alpha"
    )
    val specularAlpha by animateFloatAsState(
        targetValue = target.specularAlpha,
        animationSpec = motion.defaultEffectsSpec(),
        label = "kroma_mat_specular_alpha"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 0.5f) {
        Modifier.blur(blurDp.dp)
    } else {
        Modifier
    }

    val rimColorTop = if (isLightSurface) {
        scheme.surfaceBright.copy(alpha = (borderAlpha * 1.15f).coerceAtMost(0.92f))
    } else {
        scheme.primaryContainer.copy(alpha = (borderAlpha * 0.95f).coerceAtMost(0.82f))
    }
    val rimColorMid = scheme.outlineVariant.copy(alpha = (borderAlpha * 0.45f).coerceAtMost(0.55f))
    val rimColorBottom = scheme.tertiaryContainer.copy(alpha = (borderAlpha * 0.60f).coerceAtMost(0.65f))

    val sheenHighlight = if (isLightSurface) {
        scheme.surfaceBright
    } else {
        scheme.onSurface
    }

    Box(
        modifier = modifier
            .clip(shape)
            .border(
                border = BorderStroke(
                    width = if (borderAlpha > 0.35f) 1.25.dp else 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(rimColorTop, rimColorMid, rimColorBottom)
                    )
                ),
                shape = shape
            )
    ) {
        WallpaperImageLayer(
            wallpaperPreset = effectiveWallpaper,
            customWallpaperUri = effectiveCustomUri,
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = 1.08f
                    scaleY = 1.08f
                    alpha = wallpaperAlpha
                }
                .then(blurModifier)
        )
        // Dynamic color-scheme base tint (adapts to light/dark + wallpaper palette; zero flat gray)
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(scheme.surfaceContainerHigh.copy(alpha = tintAlpha))
        )
        // Dynamic palette wash derived from primaryContainer + secondaryContainer + tertiaryContainer
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        0.0f to scheme.primaryContainer.copy(alpha = accentWashAlpha),
                        0.55f to scheme.secondaryContainer.copy(alpha = accentWashAlpha * 0.62f),
                        1.0f to scheme.tertiaryContainer.copy(alpha = accentWashAlpha * 0.80f)
                    )
                )
        )
        // Soft crystal diagonal specular reflection (prominent on GLASS, gentle on TRANSLUCID, off on FROSTED)
        if (specularAlpha > 0.005f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            0.0f to sheenHighlight.copy(alpha = specularAlpha),
                            0.36f to sheenHighlight.copy(alpha = specularAlpha * 0.28f),
                            0.62f to Color.Transparent,
                            1.0f to scheme.primaryContainer.copy(alpha = specularAlpha * 0.35f)
                        )
                    )
            )
        }
        content()
    }
}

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
 * Translucent App Drawer backdrop driven by both `DrawerSurfaceStyle` and the active app-wide
 * `AppMaterialStyle` (FROSTED / TRANSLUCID / GLASS) with smooth MotionScheme transitions and
 * continuous gesture-tracking opacity/blur (`progressProvider`).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DrawerTranslucentBackdrop(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    surfaceStyle: DrawerSurfaceStyle,
    materialStyle: AppMaterialStyle = LocalKromaMaterialBackdrop.current.materialStyle,
    progressProvider: () -> Float = { 1f },
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val progress = progressProvider().coerceIn(0f, 1f)
    val isLightSurface = scheme.surface.luminance() > 0.5f

    val useTranslucent = when (surfaceStyle) {
        DrawerSurfaceStyle.TRANSLUCENT -> true
        DrawerSurfaceStyle.SOLID -> false
        DrawerSurfaceStyle.AUTO -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }

    val targetBlur = when (materialStyle) {
        AppMaterialStyle.FROSTED -> 30f
        AppMaterialStyle.TRANSLUCID -> 12f
        AppMaterialStyle.GLASS -> 18f
    }
    val targetBaseAlpha = when (materialStyle) {
        AppMaterialStyle.FROSTED -> if (isLightSurface) 0.82f else 0.76f
        AppMaterialStyle.TRANSLUCID -> if (isLightSurface) 0.66f else 0.60f
        AppMaterialStyle.GLASS -> if (isLightSurface) 0.56f else 0.50f
    }
    val targetAccentAlpha = when (materialStyle) {
        AppMaterialStyle.FROSTED -> if (isLightSurface) 0.22f else 0.28f
        AppMaterialStyle.TRANSLUCID -> if (isLightSurface) 0.16f else 0.22f
        AppMaterialStyle.GLASS -> if (isLightSurface) 0.20f else 0.26f
    }
    val targetSheenAlpha = when (materialStyle) {
        AppMaterialStyle.FROSTED -> 0.0f
        AppMaterialStyle.TRANSLUCID -> 0.05f
        AppMaterialStyle.GLASS -> 0.18f
    }

    val animatedBlur by animateFloatAsState(
        targetValue = targetBlur,
        animationSpec = motion.defaultSpatialSpec(),
        label = "drawer_mat_blur"
    )
    val animatedBaseAlpha by animateFloatAsState(
        targetValue = targetBaseAlpha,
        animationSpec = motion.defaultEffectsSpec(),
        label = "drawer_mat_base_alpha"
    )
    val animatedAccentAlpha by animateFloatAsState(
        targetValue = targetAccentAlpha,
        animationSpec = motion.defaultEffectsSpec(),
        label = "drawer_mat_accent_alpha"
    )
    val animatedSheenAlpha by animateFloatAsState(
        targetValue = targetSheenAlpha,
        animationSpec = motion.defaultEffectsSpec(),
        label = "drawer_mat_sheen_alpha"
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (useTranslucent) {
            val blurRadius = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (animatedBlur * progress).dp
            } else {
                0.dp
            }
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.5.dp) {
                Modifier.blur(blurRadius)
            } else {
                Modifier
            }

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

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = (0.28f + 0.72f * progress).coerceIn(0f, 1f) }
                    .background(
                        Brush.verticalGradient(
                            0.0f to scheme.surface.copy(alpha = (animatedBaseAlpha + 0.04f).coerceAtMost(0.92f)),
                            0.45f to scheme.surfaceContainerLow.copy(alpha = animatedBaseAlpha),
                            1.0f to scheme.surface.copy(alpha = (animatedBaseAlpha + 0.08f).coerceAtMost(0.94f))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = progress }
                    .background(
                        Brush.verticalGradient(
                            0.0f to scheme.primaryContainer.copy(alpha = animatedAccentAlpha),
                            0.55f to scheme.secondaryContainer.copy(alpha = animatedAccentAlpha * 0.55f),
                            1.0f to Color.Transparent
                        )
                    )
            )
            if (animatedSheenAlpha > 0.005f) {
                val sheenTint = if (isLightSurface) scheme.surfaceBright else scheme.onSurface
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = progress }
                        .background(
                            Brush.linearGradient(
                                0.0f to sheenTint.copy(alpha = animatedSheenAlpha),
                                0.35f to Color.Transparent,
                                1.0f to scheme.tertiaryContainer.copy(alpha = animatedSheenAlpha * 0.55f)
                            )
                        )
                )
            }
        } else {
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
 * Localized material pill surface used by the floating dock and Live Isla Kroma capsule.
 * Automatically morphs between FROSTED, TRANSLUCID, and GLASS via KromaMaterialSurface.
 */
@Composable
fun FrostedPillContainer(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    shape: Shape = KromaPillShape,
    materialStyle: AppMaterialStyle? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    KromaMaterialSurface(
        shape = shape,
        role = KromaMaterialRole.PILL,
        wallpaperPreset = wallpaperPreset,
        customWallpaperUri = customWallpaperUri,
        materialStyle = materialStyle,
        modifier = modifier,
        content = content
    )
}

/**
 * Thumb-reachable Bottom Search Pill container blending the active app-wide Material
 * (FROSTED / TRANSLUCID / GLASS) with the user's dynamic gradient intensity preference.
 */
@Composable
fun MatteGradientPillContainer(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    intensity: SearchPillIntensity,
    shape: Shape = KromaPillShape,
    materialStyle: AppMaterialStyle? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val accentBoost = when (intensity) {
        SearchPillIntensity.SUBTLE -> 0.72f
        SearchPillIntensity.BALANCED -> 1.12f
        SearchPillIntensity.VIVID -> 1.75f
    }

    KromaMaterialSurface(
        shape = shape,
        role = KromaMaterialRole.PILL,
        wallpaperPreset = wallpaperPreset,
        customWallpaperUri = customWallpaperUri,
        materialStyle = materialStyle,
        accentBoost = accentBoost,
        modifier = modifier,
        content = content
    )
}
