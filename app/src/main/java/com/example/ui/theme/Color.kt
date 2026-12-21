package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.model.PalettePreset
import com.example.model.WallpaperPreset

/**
 * Single-accent monochromatic Material 3 Expressive tonal palettes derived directly from each wallpaper.
 * No competing secondary/tertiary hues — secondary and tertiary stay strictly tonal siblings of primary.
 */

// 1. Terracota (Warm Clay single accent)
val TerracotaLight = lightColorScheme(
    primary = Color(0xFFA64628),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6DDD4),
    onPrimaryContainer = Color(0xFF391105),
    secondary = Color(0xFF7A594E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E2DC),
    onSecondaryContainer = Color(0xFF2D1710),
    tertiary = Color(0xFF8C5A4B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF4E4DF),
    onTertiaryContainer = Color(0xFF341810),
    background = Color(0xFFFCF7F5),
    onBackground = Color(0xFF1F1917),
    surface = Color(0xFFFCF7F5),
    onSurface = Color(0xFF1F1917),
    surfaceVariant = Color(0xFFF1E3DE),
    onSurfaceVariant = Color(0xFF534540),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7EFEA),
    surfaceContainer = Color(0xFFF2E7E2),
    surfaceContainerHigh = Color(0xFFECDFDA),
    surfaceContainerHighest = Color(0xFFE5D7D1),
    outline = Color(0xFF857570),
    outlineVariant = Color(0xFFD8C6BF)
)

val TerracotaDark = darkColorScheme(
    primary = Color(0xFFECA086),
    onPrimary = Color(0xFF4B1807),
    primaryContainer = Color(0xFF6B2A15),
    onPrimaryContainer = Color(0xFFFFDFD5),
    secondary = Color(0xFFD4B5AA),
    onSecondary = Color(0xFF3A241D),
    secondaryContainer = Color(0xFF4E352D),
    onSecondaryContainer = Color(0xFFF3DFD8),
    tertiary = Color(0xFFCBB0A7),
    onTertiary = Color(0xFF34221C),
    tertiaryContainer = Color(0xFF442F28),
    onTertiaryContainer = Color(0xFFECDAD4),
    background = Color(0xFF15100E),
    onBackground = Color(0xFFF1E4DF),
    surface = Color(0xFF15100E),
    onSurface = Color(0xFFF1E4DF),
    surfaceVariant = Color(0xFF4C3F3B),
    onSurfaceVariant = Color(0xFFCBB9B2),
    surfaceContainerLowest = Color(0xFF100C0A),
    surfaceContainerLow = Color(0xFF1E1715),
    surfaceContainer = Color(0xFF241C1A),
    surfaceContainerHigh = Color(0xFF2E2522),
    surfaceContainerHighest = Color(0xFF392F2C),
    outline = Color(0xFF94837D),
    outlineVariant = Color(0xFF4A3D39)
)

// 2. Bosque (Botanical Sage single accent)
val BosqueLight = lightColorScheme(
    primary = Color(0xFF286845),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD2EBD9),
    onPrimaryContainer = Color(0xFF062313),
    secondary = Color(0xFF526659),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDEAE1),
    onSecondaryContainer = Color(0xFF122118),
    tertiary = Color(0xFF456654),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD7E8DE),
    onTertiaryContainer = Color(0xFF0E2117),
    background = Color(0xFFF5FAF6),
    onBackground = Color(0xFF161D18),
    surface = Color(0xFFF5FAF6),
    onSurface = Color(0xFF161D18),
    surfaceVariant = Color(0xFFDDE7E0),
    onSurfaceVariant = Color(0xFF414C44),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF5F0),
    surfaceContainer = Color(0xFFE7EFE9),
    surfaceContainerHigh = Color(0xFFE0E9E2),
    surfaceContainerHighest = Color(0xFFD8E3DB),
    outline = Color(0xFF707C73),
    outlineVariant = Color(0xFFC0CCC3)
)

val BosqueDark = darkColorScheme(
    primary = Color(0xFF8FD4A8),
    onPrimary = Color(0xFF04381E),
    primaryContainer = Color(0xFF155132),
    onPrimaryContainer = Color(0xFFD2EBD9),
    secondary = Color(0xFFB4C9BA),
    onSecondary = Color(0xFF203327),
    secondaryContainer = Color(0xFF33473A),
    onSecondaryContainer = Color(0xFFDDEAE1),
    tertiary = Color(0xFFA9C3B2),
    onTertiary = Color(0xFF1B2E22),
    tertiaryContainer = Color(0xFF2C4034),
    onTertiaryContainer = Color(0xFFD4E5DA),
    background = Color(0xFF0E1410),
    onBackground = Color(0xFFE0E8E2),
    surface = Color(0xFF0E1410),
    onSurface = Color(0xFFE0E8E2),
    surfaceVariant = Color(0xFF3E4941),
    onSurfaceVariant = Color(0xFFBBC7BE),
    surfaceContainerLowest = Color(0xFF090E0B),
    surfaceContainerLow = Color(0xFF161D18),
    surfaceContainer = Color(0xFF1C231E),
    surfaceContainerHigh = Color(0xFF252E28),
    surfaceContainerHighest = Color(0xFF303933),
    outline = Color(0xFF869289),
    outlineVariant = Color(0xFF3E4941)
)

// 3. Cobalto (Mineral Slate Blue single accent)
val CobaltoLight = lightColorScheme(
    primary = Color(0xFF3352B8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE3FA),
    onPrimaryContainer = Color(0xFF091B57),
    secondary = Color(0xFF565E78),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE1E5F3),
    onSecondaryContainer = Color(0xFF171E33),
    tertiary = Color(0xFF4A5985),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDCE2F5),
    onTertiaryContainer = Color(0xFF121C3A),
    background = Color(0xFFF8F9FD),
    onBackground = Color(0xFF181B23),
    surface = Color(0xFFF8F9FD),
    onSurface = Color(0xFF181B23),
    surfaceVariant = Color(0xFFE0E3F0),
    onSurfaceVariant = Color(0xFF454856),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F3FA),
    surfaceContainer = Color(0xFFEBEEF7),
    surfaceContainerHigh = Color(0xFFE4E7F2),
    surfaceContainerHighest = Color(0xFFDDE1EE),
    outline = Color(0xFF747888),
    outlineVariant = Color(0xFFC4C8D8)
)

val CobaltoDark = darkColorScheme(
    primary = Color(0xFFAEC0FF),
    onPrimary = Color(0xFF0D236B),
    primaryContainer = Color(0xFF213C92),
    onPrimaryContainer = Color(0xFFDCE3FA),
    secondary = Color(0xFFBDC3DA),
    onSecondary = Color(0xFF272E44),
    secondaryContainer = Color(0xFF394058),
    onSecondaryContainer = Color(0xFFE0E4F4),
    tertiary = Color(0xFFB3BCD8),
    onTertiary = Color(0xFF202944),
    tertiaryContainer = Color(0xFF323C59),
    onTertiaryContainer = Color(0xFFD9E0F6),
    background = Color(0xFF0E111A),
    onBackground = Color(0xFFE2E5F0),
    surface = Color(0xFF0E111A),
    onSurface = Color(0xFFE2E5F0),
    surfaceVariant = Color(0xFF404454),
    onSurfaceVariant = Color(0xFFC1C5D5),
    surfaceContainerLowest = Color(0xFF090B12),
    surfaceContainerLow = Color(0xFF161A26),
    surfaceContainer = Color(0xFF1B202E),
    surfaceContainerHigh = Color(0xFF252A3A),
    surfaceContainerHighest = Color(0xFF303647),
    outline = Color(0xFF8B90A1),
    outlineVariant = Color(0xFF404454)
)

// 4. Orquídea (Velvet Plum single accent)
val OrquideaLight = lightColorScheme(
    primary = Color(0xFF8B3B66),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6DCE9),
    onPrimaryContainer = Color(0xFF380923),
    secondary = Color(0xFF6D5762),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF0E1E8),
    onSecondaryContainer = Color(0xFF26171F),
    tertiary = Color(0xFF7B5469),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF2DFEA),
    onTertiaryContainer = Color(0xFF2F1423),
    background = Color(0xFFFCF8FA),
    onBackground = Color(0xFF201A1D),
    surface = Color(0xFFFCF8FA),
    onSurface = Color(0xFF201A1D),
    surfaceVariant = Color(0xFFEFE0E8),
    onSurfaceVariant = Color(0xFF50434A),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6EEF2),
    surfaceContainer = Color(0xFFF1E7EC),
    surfaceContainerHigh = Color(0xFFEBE0E6),
    surfaceContainerHighest = Color(0xFFE4D8DF),
    outline = Color(0xFF82737B),
    outlineVariant = Color(0xFFD5C4CC)
)

val OrquideaDark = darkColorScheme(
    primary = Color(0xFFE8A8C8),
    onPrimary = Color(0xFF4D1434),
    primaryContainer = Color(0xFF6C264C),
    onPrimaryContainer = Color(0xFFF6DCE9),
    secondary = Color(0xFFD1BCC7),
    onSecondary = Color(0xFF382730),
    secondaryContainer = Color(0xFF4D3A44),
    onSecondaryContainer = Color(0xFFF0E1E8),
    tertiary = Color(0xFFCBB4C1),
    onTertiary = Color(0xFF33222B),
    tertiaryContainer = Color(0xFF46333E),
    onTertiaryContainer = Color(0xFFEEDBE6),
    background = Color(0xFF161014),
    onBackground = Color(0xFFEFE1E8),
    surface = Color(0xFF161014),
    onSurface = Color(0xFFEFE1E8),
    surfaceVariant = Color(0xFF4A3D44),
    onSurfaceVariant = Color(0xFFCBBAC3),
    surfaceContainerLowest = Color(0xFF100B0E),
    surfaceContainerLow = Color(0xFF1F171C),
    surfaceContainer = Color(0xFF251C21),
    surfaceContainerHigh = Color(0xFF2F252B),
    surfaceContainerHighest = Color(0xFF3A3036),
    outline = Color(0xFF93838C),
    outlineVariant = Color(0xFF4A3D44)
)

fun effectivePaletteForWallpaper(
    wallpaperPreset: WallpaperPreset,
    fallback: PalettePreset
): PalettePreset = when (wallpaperPreset) {
    WallpaperPreset.TERRACOTA_ART -> PalettePreset.TERRACOTA
    WallpaperPreset.BOSQUE_ART -> PalettePreset.BOSQUE
    WallpaperPreset.COBALTO_ART -> PalettePreset.COBALTO
    WallpaperPreset.DYNAMIC_MESH -> fallback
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

fun palettePreviewSwatches(preset: PalettePreset): List<Color> =
    when (preset) {
        PalettePreset.TERRACOTA -> listOf(Color(0xFFA64628), Color(0xFFECA086))
        PalettePreset.BOSQUE -> listOf(Color(0xFF286845), Color(0xFF8FD4A8))
        PalettePreset.COBALTO -> listOf(Color(0xFF3352B8), Color(0xFFAEC0FF))
        PalettePreset.ORQUIDEA -> listOf(Color(0xFF8B3B66), Color(0xFFE8A8C8))
        PalettePreset.DINAMICO -> listOf(Color(0xFF5E6A85), Color(0xFFB8C4DC))
    }
