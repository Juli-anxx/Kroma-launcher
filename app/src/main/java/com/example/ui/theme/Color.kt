package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.model.PalettePreset

// 1. Terracota Solar (Warm Clay Coral + Marigold + Deep Espresso)
val TerracotaLight = lightColorScheme(
    primary = Color(0xFFB8431F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBD0),
    onPrimaryContainer = Color(0xFF3E0D00),
    secondary = Color(0xFF8C5C00),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDEA8),
    onSecondaryContainer = Color(0xFF2D1B00),
    tertiary = Color(0xFF5D5392),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE5DEFF),
    onTertiaryContainer = Color(0xFF1A0D4A),
    background = Color(0xFFFFF8F5),
    onBackground = Color(0xFF231917),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF231917),
    surfaceVariant = Color(0xFFF6DDD5),
    onSurfaceVariant = Color(0xFF53433E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF1EC),
    surfaceContainer = Color(0xFFFCE7E0),
    surfaceContainerHigh = Color(0xFFF5DDD5),
    surfaceContainerHighest = Color(0xFFEED3CA),
    outline = Color(0xFF86736D),
    outlineVariant = Color(0xFFD9C2BA)
)

val TerracotaDark = darkColorScheme(
    primary = Color(0xFFFFB59D),
    onPrimary = Color(0xFF631900),
    primaryContainer = Color(0xFF932D0C),
    onPrimaryContainer = Color(0xFFFFDBD0),
    secondary = Color(0xFFFFC25B),
    onSecondary = Color(0xFF492E00),
    secondaryContainer = Color(0xFF6A4400),
    onSecondaryContainer = Color(0xFFFFDEA8),
    tertiary = Color(0xFFC8BFFF),
    onTertiary = Color(0xFF2F2460),
    tertiaryContainer = Color(0xFF453B78),
    onTertiaryContainer = Color(0xFFE5DEFF),
    background = Color(0xFF1A110E),
    onBackground = Color(0xFFF5DED7),
    surface = Color(0xFF1A110E),
    onSurface = Color(0xFFF5DED7),
    surfaceVariant = Color(0xFF53433E),
    onSurfaceVariant = Color(0xFFD9C2BA),
    surfaceContainerLowest = Color(0xFF140C09),
    surfaceContainerLow = Color(0xFF231916),
    surfaceContainer = Color(0xFF271D1A),
    surfaceContainerHigh = Color(0xFF322724),
    surfaceContainerHighest = Color(0xFF3E322E),
    outline = Color(0xFFA18C85),
    outlineVariant = Color(0xFF53433E)
)

// 2. Bosque Eléctrico (Botanical Emerald + Chartreuse Lime + Pine)
val BosqueLight = lightColorScheme(
    primary = Color(0xFF1B6D44),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA7F5C0),
    onPrimaryContainer = Color(0xFF002111),
    secondary = Color(0xFF5B6600),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDFEE67),
    onSecondaryContainer = Color(0xFF1A1E00),
    tertiary = Color(0xFF006879),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFAEEBFF),
    onTertiaryContainer = Color(0xFF001F26),
    background = Color(0xFFF4FBF5),
    onBackground = Color(0xFF161D18),
    surface = Color(0xFFF4FBF5),
    onSurface = Color(0xFF161D18),
    surfaceVariant = Color(0xFFDCE6DC),
    onSurfaceVariant = Color(0xFF404941),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF6EF),
    surfaceContainer = Color(0xFFE7F0E9),
    surfaceContainerHigh = Color(0xFFE0EAE2),
    surfaceContainerHighest = Color(0xFFD9E4DB),
    outline = Color(0xFF707A71),
    outlineVariant = Color(0xFFC0C9C0)
)

val BosqueDark = darkColorScheme(
    primary = Color(0xFF8BD8A5),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF00522F),
    onPrimaryContainer = Color(0xFFA7F5C0),
    secondary = Color(0xFFC4D34E),
    onSecondary = Color(0xFF2E3500),
    secondaryContainer = Color(0xFF444D00),
    onSecondaryContainer = Color(0xFFDFEE67),
    tertiary = Color(0xFF83D3E6),
    onTertiary = Color(0xFF003640),
    tertiaryContainer = Color(0xFF004E5C),
    onTertiaryContainer = Color(0xFFAEEBFF),
    background = Color(0xFF0E1510),
    onBackground = Color(0xFFDDE5DD),
    surface = Color(0xFF0E1510),
    onSurface = Color(0xFFDDE5DD),
    surfaceVariant = Color(0xFF404941),
    onSurfaceVariant = Color(0xFFC0C9C0),
    surfaceContainerLowest = Color(0xFF09100B),
    surfaceContainerLow = Color(0xFF161D18),
    surfaceContainer = Color(0xFF1A211C),
    surfaceContainerHigh = Color(0xFF242C26),
    surfaceContainerHighest = Color(0xFF2F3731),
    outline = Color(0xFF8A938A),
    outlineVariant = Color(0xFF404941)
)

// 3. Cobalto Pop (Electric Ultramarine + Tangerine + Ink)
val CobaltoLight = lightColorScheme(
    primary = Color(0xFF234AE8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF00115A),
    secondary = Color(0xFFB74E00),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDBC8),
    onSecondaryContainer = Color(0xFF3C1600),
    tertiary = Color(0xFF7E3BA3),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF6D9FF),
    onTertiaryContainer = Color(0xFF30004B),
    background = Color(0xFFFAF9FF),
    onBackground = Color(0xFF191B24),
    surface = Color(0xFFFAF9FF),
    onSurface = Color(0xFF191B24),
    surfaceVariant = Color(0xFFE1E2F1),
    onSurfaceVariant = Color(0xFF444653),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F3FD),
    surfaceContainer = Color(0xFFEDEDF8),
    surfaceContainerHigh = Color(0xFFE7E7F3),
    surfaceContainerHighest = Color(0xFFE1E1EE),
    outline = Color(0xFF747685),
    outlineVariant = Color(0xFFC5C6D5)
)

val CobaltoDark = darkColorScheme(
    primary = Color(0xFFB8C4FF),
    onPrimary = Color(0xFF00208D),
    primaryContainer = Color(0xFF0032C6),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFFFFB68B),
    onSecondary = Color(0xFF612700),
    secondaryContainer = Color(0xFF8A3900),
    onSecondaryContainer = Color(0xFFFFDBC8),
    tertiary = Color(0xFFE8B4FF),
    onTertiary = Color(0xFF4B0C6F),
    tertiaryContainer = Color(0xFF652389),
    onTertiaryContainer = Color(0xFFF6D9FF),
    background = Color(0xFF0D101B),
    onBackground = Color(0xFFE3E4F2),
    surface = Color(0xFF0D101B),
    onSurface = Color(0xFFE3E4F2),
    surfaceVariant = Color(0xFF444653),
    onSurfaceVariant = Color(0xFFC5C6D5),
    surfaceContainerLowest = Color(0xFF080A14),
    surfaceContainerLow = Color(0xFF151825),
    surfaceContainer = Color(0xFF1A1D2B),
    surfaceContainerHigh = Color(0xFF252837),
    surfaceContainerHighest = Color(0xFF303343),
    outline = Color(0xFF8E909F),
    outlineVariant = Color(0xFF444653)
)

// 4. Orquídea Neo (Expressive Magenta-Plum + Fresh Mint + Velvet)
val OrquideaLight = lightColorScheme(
    primary = Color(0xFFA71F79),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8EB),
    onPrimaryContainer = Color(0xFF3C0029),
    secondary = Color(0xFF006B58),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF89F8DC),
    onSecondaryContainer = Color(0xFF002019),
    tertiary = Color(0xFF8E4D00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCBE),
    onTertiaryContainer = Color(0xFF2E1500),
    background = Color(0xFFFFF8F9),
    onBackground = Color(0xFF22191E),
    surface = Color(0xFFFFF8F9),
    onSurface = Color(0xFF22191E),
    surfaceVariant = Color(0xFFF3DDE7),
    onSurfaceVariant = Color(0xFF52434B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFEFF6),
    surfaceContainer = Color(0xFFFCE6F0),
    surfaceContainerHigh = Color(0xFFF6DEE9),
    surfaceContainerHighest = Color(0xFFEFD6E2),
    outline = Color(0xFF85737B),
    outlineVariant = Color(0xFFD7C1CB)
)

val OrquideaDark = darkColorScheme(
    primary = Color(0xFFFFAEDB),
    onPrimary = Color(0xFF630046),
    primaryContainer = Color(0xFF870060),
    onPrimaryContainer = Color(0xFFFFD8EB),
    secondary = Color(0xFF6BDBBF),
    onSecondary = Color(0xFF00382D),
    secondaryContainer = Color(0xFF005142),
    onSecondaryContainer = Color(0xFF89F8DC),
    tertiary = Color(0xFFFFB870),
    onTertiary = Color(0xFF4C2700),
    tertiaryContainer = Color(0xFF6C3A00),
    onTertiaryContainer = Color(0xFFFFDCBE),
    background = Color(0xFF181017),
    onBackground = Color(0xFFF1DFE8),
    surface = Color(0xFF181017),
    onSurface = Color(0xFFF1DFE8),
    surfaceVariant = Color(0xFF52434B),
    onSurfaceVariant = Color(0xFFD7C1CB),
    surfaceContainerLowest = Color(0xFF120B11),
    surfaceContainerLow = Color(0xFF211820),
    surfaceContainer = Color(0xFF261C24),
    surfaceContainerHigh = Color(0xFF31272F),
    surfaceContainerHighest = Color(0xFF3C313A),
    outline = Color(0xFF9F8C95),
    outlineVariant = Color(0xFF52434B)
)

fun paletteColorScheme(preset: PalettePreset, darkTheme: Boolean): ColorScheme =
    when (preset) {
        PalettePreset.TERRACOTA -> if (darkTheme) TerracotaDark else TerracotaLight
        PalettePreset.BOSQUE -> if (darkTheme) BosqueDark else BosqueLight
        PalettePreset.COBALTO -> if (darkTheme) CobaltoDark else CobaltoLight
        PalettePreset.ORQUIDEA -> if (darkTheme) OrquideaDark else OrquideaLight
        PalettePreset.DINAMICO -> if (darkTheme) CobaltoDark else CobaltoLight
    }

fun palettePreviewSwatches(preset: PalettePreset): List<Color> =
    when (preset) {
        PalettePreset.TERRACOTA -> listOf(Color(0xFFB8431F), Color(0xFFFFC25B), Color(0xFF5D5392))
        PalettePreset.BOSQUE -> listOf(Color(0xFF1B6D44), Color(0xFFC4D34E), Color(0xFF006879))
        PalettePreset.COBALTO -> listOf(Color(0xFF234AE8), Color(0xFFFF9248), Color(0xFF7E3BA3))
        PalettePreset.ORQUIDEA -> listOf(Color(0xFFA71F79), Color(0xFF6BDBBF), Color(0xFFFFB870))
        PalettePreset.DINAMICO -> listOf(Color(0xFF6750A4), Color(0xFF00A693), Color(0xFFFF7A59))
    }
