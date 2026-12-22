package com.example.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.roundToInt

/**
 * Material 3 Expressive Typography powered by the real Google Sans Flex variable font (`google_sans_flex.ttf`).
 * Verified variable axes in font binary:
 * - `wght`: 1..1000
 * - `wdth`: 25..151
 * - `opsz`: 1..144
 * - `ROND`: 0..100
 *
 * All 15 base styles and 15 emphasized styles are explicitly configured (in M3 1.5.0 emphasized
 * styles are not auto-derived). Also provides `AdaptiveFlexText` and a zero-allocation quantized
 * variable-weight pool so active elements smoothly animate `wght` + `ROND` without changing `fontSize`.
 */

@OptIn(ExperimentalTextApi::class)
fun createGoogleSansFlexFamily(
    weight: Int,
    width: Float = 100f,
    opticalSize: Float = 16f,
    roundness: Float = 25f
): FontFamily {
    val clampedWeight = weight.coerceIn(100, 900)
    val clampedWidth = width.coerceIn(75f, 150f)
    val clampedOpsz = opticalSize.coerceIn(8f, 144f)
    val clampedRound = roundness.coerceIn(0f, 100f)
    return FontFamily(
        Font(
            resId = R.font.google_sans_flex,
            weight = FontWeight(clampedWeight),
            variationSettings = FontVariation.Settings(
                FontVariation.weight(clampedWeight),
                FontVariation.width(clampedWidth),
                FontVariation.opticalSizing(clampedOpsz.sp),
                FontVariation.Setting("ROND", clampedRound)
            )
        )
    )
}

/**
 * Pre-built quantized pool of Google Sans Flex variable FontFamily instances across weight 400..760
 * (step 20, 19 entries). Animating `wght` + `ROND` looks up an existing FontFamily with zero GC churn
 * at 120/144 Hz while keeping `fontSize` strictly constant.
 */
object GoogleSansFlexVariablePool {
    const val MIN_WEIGHT = 400
    const val MAX_WEIGHT = 760
    const val STEP = 20

    private val entries: List<FontFamily> = (MIN_WEIGHT..MAX_WEIGHT step STEP).map { w ->
        val t = ((w - MIN_WEIGHT).toFloat() / (MAX_WEIGHT - MIN_WEIGHT).toFloat()).coerceIn(0f, 1f)
        val roundness = 25f + (t * 60f) // 25 -> 85 as element becomes active
        val width = 100f + (t * 4f)     // subtle 100 -> 104 optical compensation
        createGoogleSansFlexFamily(
            weight = w,
            width = width,
            opticalSize = 14f,
            roundness = roundness
        )
    }

    fun familyForAnimatedWeight(weight: Float): FontFamily {
        val clamped = weight.roundToInt().coerceIn(MIN_WEIGHT, MAX_WEIGHT)
        val idx = ((clamped - MIN_WEIGHT) / STEP).coerceIn(0, entries.lastIndex)
        return entries[idx]
    }
}

/**
 * Text composable that smoothly animates Google Sans Flex's real `wght` (and `ROND`) variable axis
 * between `inactiveWeight` and `activeWeight` using `MaterialTheme.motionScheme.fastSpatialSpec()`
 * WITHOUT changing `fontSize` — ideal for active chips, tabs, letters, and selected options.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdaptiveFlexText(
    text: String,
    active: Boolean,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    inactiveWeight: Float = 440f,
    activeWeight: Float = 720f,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null
) {
    val animatedWeight by animateFloatAsState(
        targetValue = if (active) activeWeight else inactiveWeight,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "gsf_adaptive_weight"
    )
    val variableFamily = GoogleSansFlexVariablePool.familyForAnimatedWeight(animatedWeight)
    Text(
        text = text,
        style = style.copy(
            fontFamily = variableFamily,
            fontWeight = FontWeight(animatedWeight.roundToInt().coerceIn(100, 900))
        ),
        color = color,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
        modifier = modifier
    )
}

// Expressive variable font instances for Kroma's dual typographic scale (Base vs Emphasized)
private val GoogleSansFlexClockEmphasized = createGoogleSansFlexFamily(
    weight = 700,
    width = 122f,
    opticalSize = 78f,
    roundness = 100f
)

private val GoogleSansFlexDisplayEmphasized = createGoogleSansFlexFamily(
    weight = 680,
    width = 114f,
    opticalSize = 48f,
    roundness = 92f
)

private val GoogleSansFlexHeadlineEmphasized = createGoogleSansFlexFamily(
    weight = 660,
    width = 108f,
    opticalSize = 28f,
    roundness = 82f
)

private val GoogleSansFlexTitleEmphasized = createGoogleSansFlexFamily(
    weight = 660,
    width = 105f,
    opticalSize = 20f,
    roundness = 72f
)

private val GoogleSansFlexLabelEmphasized = createGoogleSansFlexFamily(
    weight = 660,
    width = 103f,
    opticalSize = 14f,
    roundness = 68f
)

private val GoogleSansFlexRegular = createGoogleSansFlexFamily(
    weight = 430,
    width = 100f,
    opticalSize = 15f,
    roundness = 22f
)

private val GoogleSansFlexMedium = createGoogleSansFlexFamily(
    weight = 510,
    width = 100f,
    opticalSize = 15f,
    roundness = 30f
)

/**
 * Optional Fraunces editorial accent used strictly in one punctual decorative place
 * (e.g., Focus completion signature), never as the UI typography system.
 */
val FrauncesEditorialAccentFamily = FontFamily(
    Font(R.font.fraunces, FontWeight.SemiBold, FontStyle.Italic)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val KromaTypography = Typography(
    // Base 15 styles — crisp, neutral labels & readable body copy
    displayLarge = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 64.sp,
        lineHeight = 68.sp,
        letterSpacing = (-1.5).sp,
        fontFeatureSettings = "tnum"
    ),
    displayMedium = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum"
    ),
    displaySmall = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = GoogleSansFlexRegular,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = GoogleSansFlexRegular,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily = GoogleSansFlexRegular,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelLarge = TextStyle(
        fontFamily = GoogleSansFlexRegular,
        fontWeight = FontWeight(440),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = GoogleSansFlexRegular,
        fontWeight = FontWeight(430),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = GoogleSansFlexRegular,
        fontWeight = FontWeight(440),
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.25.sp,
        fontFeatureSettings = "tnum"
    ),

    // Explicit 15 Emphasized styles — wide, rounded, expressive variable Google Sans Flex
    displayLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexClockEmphasized,
        fontWeight = FontWeight(700),
        fontSize = 78.sp,
        lineHeight = 80.sp,
        letterSpacing = (-2.0).sp,
        fontFeatureSettings = "tnum"
    ),
    displayMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexDisplayEmphasized,
        fontWeight = FontWeight(680),
        fontSize = 52.sp,
        lineHeight = 56.sp,
        letterSpacing = (-1.2).sp,
        fontFeatureSettings = "tnum"
    ),
    displaySmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexDisplayEmphasized,
        fontWeight = FontWeight(680),
        fontSize = 38.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexHeadlineEmphasized,
        fontWeight = FontWeight(660),
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexHeadlineEmphasized,
        fontWeight = FontWeight(660),
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexHeadlineEmphasized,
        fontWeight = FontWeight(660),
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexTitleEmphasized,
        fontWeight = FontWeight(660),
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexTitleEmphasized,
        fontWeight = FontWeight(660),
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexTitleEmphasized,
        fontWeight = FontWeight(660),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexTitleEmphasized,
        fontWeight = FontWeight(620),
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(620),
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(620),
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(660),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(660),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(660),
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.25.sp,
        fontFeatureSettings = "tnum"
    )
)
