package com.example.ui.components

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.GlassStyle
import com.example.model.WallpaperPreset
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WallpaperBackdrop(
    wallpaperPreset: WallpaperPreset,
    customWallpaperUri: String?,
    glassStyle: GlassStyle,
    targetBlurDp: Dp,
    pageOffsetProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val animatedBlur by animateDpAsState(
        targetValue = targetBlurDp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "wallpaper_blur"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && animatedBlur > 0.5.dp) {
        Modifier.blur(radius = animatedBlur, edgeTreatment = BlurredEdgeTreatment.Rectangle)
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(
            targetState = Pair(wallpaperPreset, customWallpaperUri),
            animationSpec = tween(durationMillis = 380),
            label = "wallpaper_crossfade",
            modifier = Modifier.fillMaxSize().then(blurModifier)
        ) { (preset, customUri) ->
            // Reading pageOffsetProvider ONLY inside graphicsLayer avoids recomposition during swipes
            val parallaxModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.08f
                    scaleY = 1.08f
                    translationX = -pageOffsetProvider() * 32f
                }

            when (preset) {
                WallpaperPreset.TERRACOTA_ART -> Image(
                    painter = painterResource(id = R.drawable.img_wall_terracota_1797861705523),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = parallaxModifier
                )
                WallpaperPreset.BOSQUE_ART -> Image(
                    painter = painterResource(id = R.drawable.img_wall_bosque_1797861709630),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = parallaxModifier
                )
                WallpaperPreset.COBALTO_ART -> Image(
                    painter = painterResource(id = R.drawable.img_wall_cobalto_1797861710161),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = parallaxModifier
                )
                WallpaperPreset.CUSTOM_PHOTO -> {
                    if (!customUri.isNullOrBlank()) {
                        AsyncImage(
                            model = customUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = parallaxModifier
                        )
                    } else {
                        DynamicExpressiveMesh(modifier = Modifier.fillMaxSize())
                    }
                }
                WallpaperPreset.DYNAMIC_MESH -> DynamicExpressiveMesh(modifier = Modifier.fillMaxSize())
            }
        }

        // Lighter scrim in Liquid Glass mode so vibrant colors glow through frosted glass panels
        val baseScrimFactor = when (glassStyle) {
            GlassStyle.LIQUID -> if (targetBlurDp > 0.dp) 0.32f else 0.18f
            GlassStyle.FROSTED -> if (targetBlurDp > 0.dp) 0.42f else 0.24f
            GlassStyle.TONAL -> 0.34f
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to scheme.surface.copy(alpha = baseScrimFactor),
                        0.5f to scheme.surface.copy(alpha = baseScrimFactor + 0.08f),
                        1.0f to scheme.surface.copy(alpha = (baseScrimFactor + 0.38f).coerceAtMost(0.76f))
                    )
                )
        )
    }
}

@Composable
private fun DynamicExpressiveMesh(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "mesh_motion")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mesh_phase"
    )

    val bg = scheme.background
    val c1 = scheme.primaryContainer
    val c2 = scheme.secondaryContainer
    val c3 = scheme.tertiaryContainer
    val accent = scheme.primary

    Canvas(modifier = modifier.background(bg)) {
        val w = size.width
        val h = size.height

        val o1 = Offset(
            x = w * (0.28f + 0.12f * cos(phase)),
            y = h * (0.22f + 0.08f * sin(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c1.copy(alpha = 0.85f), Color.Transparent),
                center = o1,
                radius = w * 0.82f
            ),
            radius = w * 0.82f,
            center = o1
        )

        val o2 = Offset(
            x = w * (0.78f + 0.10f * sin(phase * 0.8f)),
            y = h * (0.55f + 0.10f * cos(phase * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c2.copy(alpha = 0.75f), Color.Transparent),
                center = o2,
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = o2
        )

        val o3 = Offset(
            x = w * (0.35f + 0.12f * sin(phase + 1.5f)),
            y = h * (0.85f + 0.06f * cos(phase + 1.5f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c3.copy(alpha = 0.8f), Color.Transparent),
                center = o3,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = o3
        )

        val o4 = Offset(x = w * 0.7f, y = h * 0.18f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.30f), Color.Transparent),
                center = o4,
                radius = w * 0.50f
            ),
            radius = w * 0.50f,
            center = o4
        )
    }
}
