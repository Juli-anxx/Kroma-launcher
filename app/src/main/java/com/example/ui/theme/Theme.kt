package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.model.PalettePreset
import com.example.model.ThemeMode
import com.example.model.WallpaperPreset

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KromaTheme(
    palettePreset: PalettePreset = PalettePreset.TERRACOTA,
    wallpaperPreset: WallpaperPreset = WallpaperPreset.TERRACOTA_ART,
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val effectivePreset = effectivePaletteForWallpaper(wallpaperPreset, palettePreset)
    val colorScheme = if (effectivePreset == PalettePreset.DINAMICO && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        paletteColorScheme(effectivePreset, darkTheme)
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = KromaShapes,
        typography = KromaTypography,
        content = content
    )
}
