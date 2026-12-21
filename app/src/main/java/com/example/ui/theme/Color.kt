package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.model.PalettePreset
import com.example.model.WallpaperPreset

/**
 * Material 3 Expressive tonal palettes with complete primary, secondary, and tertiary roles
 * (containers + on* pairs) and a single protagonist accent derived from each wallpaper.
 * All hex color tokens live exclusively in this file — zero raw hex codes in composables.
 */

object KromaColorTokens {
    val ScrimBase = Color(0xFF000000)
    val OnWallpaperPrimary = Color(0xFFFFFFFF)
    val OnWallpaperSecondary = Color(0xDEFFFFFF)
    val OnWallpaperShadow = Color(0x66000000)
    val WallpaperVignetteEdge = Color(0x52000000)
    val WallpaperVignetteBottom = Color(0x66000000)
    val WallpaperBaseFallback = Color(0xFF141218)
    val AuraAccentSoft = Color(0xFF3E295A)
}

// 1. Terracota (Warm Clay single protagonist accent)
val TerracotaLight = lightColorScheme(
    primary = Color(0xFFA64628),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBD0),
    onPrimaryContainer = Color(0xFF3A0F03),
    secondary = Color(0xFF77574D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF6DED6),
    onSecondaryContainer = Color(0xFF2C160F),
    tertiary = Color(0xFF6B5D2F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF4E1A7),
    onTertiaryContainer = Color(0xFF231B00),
    background = Color(0xFFFFF8F6),
    onBackground = Color(0xFF221A17),
    surface = Color(0xFFFFF8F6),
    onSurface = Color(0xFF221A17),
    surfaceVariant = Color(0xFFF4DDD6),
    onSurfaceVariant = Color(0xFF53433E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFEF1EC),
    surfaceContainer = Color(0xFFF8EBE6),
    surfaceContainerHigh = Color(0xFFF2E5E1),
    surfaceContainerHighest = Color(0xFFECDFDB),
    outline = Color(0xFF85736E),
    outlineVariant = Color(0xFFD8C2BC),
    scrim = KromaColorTokens.ScrimBase
)

val TerracotaDark = darkColorScheme(
    primary = Color(0xFFFFB59D),
    onPrimary = Color(0xFF5B1B06),
    primaryContainer = Color(0xFF812E14),
    onPrimaryContainer = Color(0xFFFFDBD0),
    secondary = Color(0xFFE7BDB0),
    onSecondary = Color(0xFF442A22),
    secondaryContainer = Color(0xFF5D4037),
    onSecondaryContainer = Color(0xFFFFDBD0),
    tertiary = Color(0xFFD7C58D),
    onTertiary = Color(0xFF3A2F05),
    tertiaryContainer = Color(0xFF52461A),
    onTertiaryContainer = Color(0xFFF4E1A7),
    background = Color(0xFF191210),
    onBackground = Color(0xFFF0DFDA),
    surface = Color(0xFF191210),
    onSurface = Color(0xFFF0DFDA),
    surfaceVariant = Color(0xFF53433E),
    onSurfaceVariant = Color(0xFFD8C2BC),
    surfaceContainerLowest = Color(0xFF140D0B),
    surfaceContainerLow = Color(0xFF221A17),
    surfaceContainer = Color(0xFF261E1B),
    surfaceContainerHigh = Color(0xFF312825),
    surfaceContainerHighest = Color(0xFF3C3330),
    outline = Color(0xFFA08D87),
    outlineVariant = Color(0xFF53433E),
    scrim = KromaColorTokens.ScrimBase
)

// 2. Bosque (Botanical Sage single protagonist accent)
val BosqueLight = lightColorScheme(
    primary = Color(0xFF256A46),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFACF2C4),
    onPrimaryContainer = Color(0xFF002111),
    secondary = Color(0xFF4E6354),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1E8D6),
    onSecondaryContainer = Color(0xFF0C1F14),
    tertiary = Color(0xFF3C6472),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC0E9FA),
    onTertiaryContainer = Color(0xFF001F28),
    background = Color(0xFFF5FBF5),
    onBackground = Color(0xFF171D19),
    surface = Color(0xFFF5FBF5),
    onSurface = Color(0xFF171D19),
    surfaceVariant = Color(0xFFDCE5DD),
    onSurfaceVariant = Color(0xFF414943),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF5EF),
    surfaceContainer = Color(0xFFE9EFEA),
    surfaceContainerHigh = Color(0xFFE4EAE4),
    surfaceContainerHighest = Color(0xFFDEE4DF),
    outline = Color(0xFF717972),
    outlineVariant = Color(0xFFC0C9C1),
    scrim = KromaColorTokens.ScrimBase
)

val BosqueDark = darkColorScheme(
    primary = Color(0xFF90D5A9),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF055230),
    onPrimaryContainer = Color(0xFFACF2C4),
    secondary = Color(0xFFB5CCBA),
    onSecondary = Color(0xFF213528),
    secondaryContainer = Color(0xFF374B3E),
    onSecondaryContainer = Color(0xFFD1E8D6),
    tertiary = Color(0xFFA4CDDD),
    onTertiary = Color(0xFF053542),
    tertiaryContainer = Color(0xFF224C59),
    onTertiaryContainer = Color(0xFFC0E9FA),
    background = Color(0xFF0F1511),
    onBackground = Color(0xFFDEE4DF),
    surface = Color(0xFF0F1511),
    onSurface = Color(0xFFDEE4DF),
    surfaceVariant = Color(0xFF414943),
    onSurfaceVariant = Color(0xFFC0C9C1),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF171D19),
    surfaceContainer = Color(0xFF1B211D),
    surfaceContainerHigh = Color(0xFF252B27),
    surfaceContainerHighest = Color(0xFF303632),
    outline = Color(0xFF8A938C),
    outlineVariant = Color(0xFF414943),
    scrim = KromaColorTokens.ScrimBase
)

// 3. Cobalto (Mineral Slate Blue single protagonist accent)
val CobaltoLight = lightColorScheme(
    primary = Color(0xFF3856BA),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE1FF),
    onPrimaryContainer = Color(0xFF001552),
    secondary = Color(0xFF595E72),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDEE1F9),
    onSecondaryContainer = Color(0xFF161B2C),
    tertiary = Color(0xFF745470),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD7F7),
    onTertiaryContainer = Color(0xFF2B122A),
    background = Color(0xFFFAF8FF),
    onBackground = Color(0xFF1A1B21),
    surface = Color(0xFFFAF8FF),
    onSurface = Color(0xFF1A1B21),
    surfaceVariant = Color(0xFFE2E1EC),
    onSurfaceVariant = Color(0xFF45464F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F3FA),
    surfaceContainer = Color(0xFFEDEDFA),
    surfaceContainerHigh = Color(0xFFE7E7F0),
    surfaceContainerHighest = Color(0xFFE2E2EA),
    outline = Color(0xFF767680),
    outlineVariant = Color(0xFFC6C5D0),
    scrim = KromaColorTokens.ScrimBase
)

val CobaltoDark = darkColorScheme(
    primary = Color(0xFFB7C4FF),
    onPrimary = Color(0xFF002582),
    primaryContainer = Color(0xFF1D3CA0),
    onPrimaryContainer = Color(0xFFDCE1FF),
    secondary = Color(0xFFC2C5DD),
    onSecondary = Color(0xFF2B3042),
    secondaryContainer = Color(0xFF424659),
    onSecondaryContainer = Color(0xFFDEE1F9),
    tertiary = Color(0xFFE3BADA),
    onTertiary = Color(0xFF422740),
    tertiaryContainer = Color(0xFF5B3D58),
    onTertiaryContainer = Color(0xFFFFD7F7),
    background = Color(0xFF121318),
    onBackground = Color(0xFFE2E2EA),
    surface = Color(0xFF121318),
    onSurface = Color(0xFFE2E2EA),
    surfaceVariant = Color(0xFF45464F),
    onSurfaceVariant = Color(0xFFC6C5D0),
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = Color(0xFF1A1B21),
    surfaceContainer = Color(0xFF1E1F25),
    surfaceContainerHigh = Color(0xFF282A30),
    surfaceContainerHighest = Color(0xFF33343B),
    outline = Color(0xFF90909A),
    outlineVariant = Color(0xFF45464F),
    scrim = KromaColorTokens.ScrimBase
)

// 4. Orquídea (Velvet Plum single protagonist accent)
val OrquideaLight = lightColorScheme(
    primary = Color(0xFF8B3F6B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8EB),
    onPrimaryContainer = Color(0xFF390725),
    secondary = Color(0xFF715764),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFCD9E9),
    onSecondaryContainer = Color(0xFF291520),
    tertiary = Color(0xFF80543C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBCA),
    onTertiaryContainer = Color(0xFF311303),
    background = Color(0xFFFFF8F9),
    onBackground = Color(0xFF21191D),
    surface = Color(0xFFFFF8F9),
    onSurface = Color(0xFF21191D),
    surfaceVariant = Color(0xFFF0DDE5),
    onSurfaceVariant = Color(0xFF504349),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF0F5),
    surfaceContainer = Color(0xFFF7EAEF),
    surfaceContainerHigh = Color(0xFFF1E5E9),
    surfaceContainerHighest = Color(0xFFEBDFE4),
    outline = Color(0xFF82737A),
    outlineVariant = Color(0xFFD3C2C9),
    scrim = KromaColorTokens.ScrimBase
)

val OrquideaDark = darkColorScheme(
    primary = Color(0xFFFFB0DA),
    onPrimary = Color(0xFF55113B),
    primaryContainer = Color(0xFF702852),
    onPrimaryContainer = Color(0xFFFFD8EB),
    secondary = Color(0xFFDFBECD),
    onSecondary = Color(0xFF402A35),
    secondaryContainer = Color(0xFF58404C),
    onSecondaryContainer = Color(0xFFFCD9E9),
    tertiary = Color(0xFFF4BA9C),
    onTertiary = Color(0xFF4B2713),
    tertiaryContainer = Color(0xFF653D27),
    onTertiaryContainer = Color(0xFFFFDBCA),
    background = Color(0xFF181115),
    onBackground = Color(0xFFEBDFE4),
    surface = Color(0xFF181115),
    onSurface = Color(0xFFEBDFE4),
    surfaceVariant = Color(0xFF504349),
    onSurfaceVariant = Color(0xFFD3C2C9),
    surfaceContainerLowest = Color(0xFF130C10),
    surfaceContainerLow = Color(0xFF21191D),
    surfaceContainer = Color(0xFF251D21),
    surfaceContainerHigh = Color(0xFF30272C),
    surfaceContainerHighest = Color(0xFF3B3236),
    outline = Color(0xFF9C8D93),
    outlineVariant = Color(0xFF504349),
    scrim = KromaColorTokens.ScrimBase
)

fun effectivePaletteForWallpaper(
    wallpaperPreset: WallpaperPreset,
    fallback: PalettePreset
): PalettePreset = when (wallpaperPreset) {
    WallpaperPreset.TERRACOTA_ART -> PalettePreset.TERRACOTA
    WallpaperPreset.BOSQUE_ART -> PalettePreset.BOSQUE
    WallpaperPreset.COBALTO_ART -> PalettePreset.COBALTO
    WallpaperPreset.DYNAMIC_MESH -> PalettePreset.ORQUIDEA
    WallpaperPreset.CUSTOM_PHOTO -> PalettePreset.DINAMICO
}

fun paletteColorScheme(preset: PalettePreset, darkTheme: Boolean): ColorScheme =
    when (preset) {
        PalettePreset.TERRACOTA -> if (darkTheme) TerracotaDark else TerracotaLight
        PalettePreset.BOSQUE -> if (darkTheme) BosqueDark else BosqueLight
        PalettePreset.COBALTO -> if (darkTheme) CobaltoDark else CobaltoLight
        PalettePreset.ORQUIDEA -> if (darkTheme) OrquideaDark else OrquideaLight
        PalettePreset.DINAMICO -> if (darkTheme) TerracotaDark else TerracotaLight
    }

fun wallpaperSwatchGradient(preset: WallpaperPreset, scheme: ColorScheme): List<Color> =
    when (preset) {
        WallpaperPreset.TERRACOTA_ART -> listOf(Color(0xFF42221B), Color(0xFFD97254))
        WallpaperPreset.BOSQUE_ART -> listOf(Color(0xFF173127), Color(0xFF5FA686))
        WallpaperPreset.COBALTO_ART -> listOf(Color(0xFF172742), Color(0xFF6B9AE8))
        WallpaperPreset.DYNAMIC_MESH -> listOf(Color(0xFF2B1D3B), Color(0xFFB58AE0))
        WallpaperPreset.CUSTOM_PHOTO -> listOf(scheme.surfaceContainerHighest, scheme.primaryContainer)
    }
