package com.example.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Material 3 Expressive Typography powered by Google Sans Flex variable font (Latin subset).
 * Axes utilized: wght, wdth, opsz, ROND.
 * All 15 base styles and 15 emphasized styles are defined explicitly (in M3 1.5.0 emphasized
 * styles are not auto-derived from base styles).
 */

@OptIn(ExperimentalTextApi::class)
private fun googleSansFlex(
    weight: Int,
    width: Float = 100f,
    opticalSize: Float = 16f,
    roundness: Float = 25f
): FontFamily = FontFamily(
    Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight(weight),
        variationSettings = FontVariation.Settings(
            FontVariation.weight(weight),
            FontVariation.width(width),
            FontVariation.opticalSizing(opticalSize.sp),
            FontVariation.Setting("ROND", roundness)
        )
    )
)

// Variable font instances for Kroma's typographic scale
private val GoogleSansFlexClockEmphasized = googleSansFlex(
    weight = 700,
    width = 118f,
    opticalSize = 72f,
    roundness = 100f
)

private val GoogleSansFlexDisplayEmphasized = googleSansFlex(
    weight = 680,
    width = 112f,
    opticalSize = 48f,
    roundness = 90f
)

private val GoogleSansFlexHeadlineEmphasized = googleSansFlex(
    weight = 660,
    width = 106f,
    opticalSize = 28f,
    roundness = 80f
)

private val GoogleSansFlexTitleEmphasized = googleSansFlex(
    weight = 650,
    width = 104f,
    opticalSize = 20f,
    roundness = 70f
)

private val GoogleSansFlexLabelEmphasized = googleSansFlex(
    weight = 650,
    width = 102f,
    opticalSize = 14f,
    roundness = 60f
)

private val GoogleSansFlexRegular = googleSansFlex(
    weight = 440,
    width = 100f,
    opticalSize = 15f,
    roundness = 25f
)

private val GoogleSansFlexMedium = googleSansFlex(
    weight = 520,
    width = 100f,
    opticalSize = 15f,
    roundness = 35f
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
    // Base 15 styles — clean, balanced, flat & legible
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
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = GoogleSansFlexRegular,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = GoogleSansFlexMedium,
        fontWeight = FontWeight.Medium,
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
        letterSpacing = (-2.2).sp,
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
        fontWeight = FontWeight(650),
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexTitleEmphasized,
        fontWeight = FontWeight(650),
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexTitleEmphasized,
        fontWeight = FontWeight(650),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexTitleEmphasized,
        fontWeight = FontWeight(600),
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(600),
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(600),
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(650),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(650),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexLabelEmphasized,
        fontWeight = FontWeight(650),
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.25.sp,
        fontFeatureSettings = "tnum"
    )
)
