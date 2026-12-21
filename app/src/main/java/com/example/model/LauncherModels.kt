package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppCategory(
    val displayName: String,
    val shortName: String,
    val icon: ImageVector
) {
    ALL("Todas", "Todas", Icons.Rounded.Apps),
    COMMUNICATION("Comunicación", "Social", Icons.Rounded.ChatBubble),
    INTERNET("Internet", "Web", Icons.Rounded.Language),
    MEDIA("Multimedia", "Media", Icons.Rounded.PlayCircle),
    PRODUCTIVITY("Productividad", "Trabajo", Icons.Rounded.Work),
    UTILITIES("Utilidades", "Útiles", Icons.Rounded.Build),
    GAMES("Juegos", "Juegos", Icons.Rounded.SportsEsports),
    SYSTEM("Sistema", "Sistema", Icons.Rounded.Settings),
    HIDDEN("Ocultas", "Ocultas", Icons.Rounded.VisibilityOff);

    companion object {
        val assignableCategories = listOf(
            COMMUNICATION, INTERNET, MEDIA, PRODUCTIVITY, UTILITIES, GAMES, SYSTEM
        )

        fun fromKey(key: String?): AppCategory? =
            entries.firstOrNull { it.name == key }
    }
}

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val icon: ImageBitmap?,
    val isSystemApp: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L
) {
    val componentKey: String get() = "$packageName/$activityName"
}

enum class HomeLayoutMode(val label: String, val subtitle: String) {
    FLOWER("Flor", "Pétalos radiales al estilo Smart"),
    ARCH("Arco", "Ergonómico para una sola mano"),
    GRID("Cuadrícula", "Orden expresivo adaptable"),
    HONEYCOMB("Colmena", "Trama orgánica escalonada")
}

enum class ClockStyle(val label: String) {
    EDITORIAL("Editorial"),
    PILL_DUAL("Píldora Dual"),
    ORGANIC_BLOB("Escultura")
}

enum class IconShapeStyle(val label: String) {
    SQUIRCLE("Squircle"),
    CIRCLE("Círculo"),
    SCALLOP("Flor"),
    CLOVER("Trébol"),
    PEBBLE("Guijarro"),
    TEARDROP("Gota")
}

enum class CategoryBarPosition(val label: String) {
    BOTTOM("Inferior"),
    RIGHT("Derecha"),
    LEFT("Izquierda")
}

enum class PalettePreset(val label: String) {
    TERRACOTA("Terracota"),
    BOSQUE("Bosque"),
    COBALTO("Cobalto"),
    ORQUIDEA("Orquídea"),
    DINAMICO("Dinámico")
}

enum class WallpaperPreset(val label: String) {
    TERRACOTA_ART("Terracota"),
    BOSQUE_ART("Bosque"),
    COBALTO_ART("Cobalto"),
    DYNAMIC_MESH("Aura Viva"),
    CUSTOM_PHOTO("Mi Foto")
}

enum class ThemeMode(val label: String) {
    DARK("Oscuro"),
    LIGHT("Claro"),
    SYSTEM("Sistema")
}

enum class DrawerSortMode(val label: String) {
    ALPHABETICAL("A–Z"),
    MOST_USED("Más usadas"),
    RECENT("Recientes")
}

enum class GestureAction(val label: String) {
    OPEN_SEARCH("Búsqueda inteligente"),
    OPEN_DRAWER("Abrir cajón de apps"),
    OPEN_FOCUS_HUB("Centro de enfoque"),
    OPEN_STUDIO("Abrir Kroma Studio"),
    TOGGLE_TORCH("Encender/apagar linterna"),
    OPEN_SETTINGS("Ajustes del sistema")
}

enum class EdgePanelSide(val label: String) {
    RIGHT("Derecha"),
    LEFT("Izquierda")
}

enum class HomeProfile(
    val label: String,
    val subtitle: String,
    val icon: ImageVector,
    val recommendedPalette: PalettePreset,
    val recommendedWallpaper: WallpaperPreset,
    val recommendedTheme: ThemeMode,
    val recommendedLayout: HomeLayoutMode
) {
    LIBRE(
        label = "Libre",
        subtitle = "Tu diseño personal",
        icon = Icons.Rounded.WbSunny,
        recommendedPalette = PalettePreset.TERRACOTA,
        recommendedWallpaper = WallpaperPreset.TERRACOTA_ART,
        recommendedTheme = ThemeMode.DARK,
        recommendedLayout = HomeLayoutMode.FLOWER
    ),
    TRABAJO(
        label = "Trabajo",
        subtitle = "Enfoque y productividad",
        icon = Icons.Rounded.Work,
        recommendedPalette = PalettePreset.COBALTO,
        recommendedWallpaper = WallpaperPreset.COBALTO_ART,
        recommendedTheme = ThemeMode.DARK,
        recommendedLayout = HomeLayoutMode.GRID
    ),
    NOCHE(
        label = "Noche",
        subtitle = "Calma y confort visual",
        icon = Icons.Rounded.NightsStay,
        recommendedPalette = PalettePreset.ORQUIDEA,
        recommendedWallpaper = WallpaperPreset.DYNAMIC_MESH,
        recommendedTheme = ThemeMode.DARK,
        recommendedLayout = HomeLayoutMode.ARCH
    ),
    FIN_DE_SEMANA(
        label = "Descanso",
        subtitle = "Creativo y relajado",
        icon = Icons.Rounded.Weekend,
        recommendedPalette = PalettePreset.BOSQUE,
        recommendedWallpaper = WallpaperPreset.BOSQUE_ART,
        recommendedTheme = ThemeMode.DARK,
        recommendedLayout = HomeLayoutMode.HONEYCOMB
    )
}

data class LauncherFolder(
    val id: String,
    val name: String,
    val packageNames: List<String>,
    val isExpandedLarge: Boolean = false
)

data class QuickNote(
    val id: String,
    val text: String,
    val completed: Boolean = false,
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

enum class GlassStyle(
    val label: String,
    val subtitle: String,
    val blurDp: Float,
    val surfaceAlpha: Float,
    val specularAlpha: Float
) {
    LIQUID("Cristal Líquido", "Blur vivo estilo iOS + brillo especular", 20f, 0.44f, 0.34f),
    FROSTED("Escarchado", "Translucidez equilibrada", 14f, 0.62f, 0.24f),
    TONAL("M3 Tonal", "Superficies sólidas expresivas", 4f, 0.84f, 0.12f)
}

data class LauncherSettings(
    val palettePreset: PalettePreset = PalettePreset.TERRACOTA,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.TERRACOTA_ART,
    val customWallpaperUri: String? = null,
    val glassStyle: GlassStyle = GlassStyle.LIQUID,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.FLOWER,
    val clockStyle: ClockStyle = ClockStyle.EDITORIAL,
    val iconShapeStyle: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val iconScale: Float = 1.0f,
    val showHomeLabels: Boolean = true,
    val themedIcons: Boolean = false,
    val categoryBarPosition: CategoryBarPosition = CategoryBarPosition.RIGHT,
    val drawerSortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
    val swipeDownAction: GestureAction = GestureAction.OPEN_SEARCH,
    val swipeUpAction: GestureAction = GestureAction.OPEN_DRAWER,
    val doubleTapAction: GestureAction = GestureAction.OPEN_STUDIO,
    val showSearchPillOnHome: Boolean = true,
    // New 6 flagship features
    val showSmartStack: Boolean = true,
    val oneHandedMode: Boolean = false,
    val edgePanelEnabled: Boolean = true,
    val edgePanelSide: EdgePanelSide = EdgePanelSide.RIGHT,
    val showAlphabetIndex: Boolean = true,
    val activeProfile: HomeProfile = HomeProfile.LIBRE,
    val autoProfileByTime: Boolean = false,
    val vaultPin: String = ""
)

data class DevicePulse(
    val batteryPercent: Int = 85,
    val isCharging: Boolean = false,
    val freeStorageGb: Float = 0f,
    val totalStorageGb: Float = 0f,
    val usedRamPercent: Int = 0,
    val mediaVolumePercent: Int = 60,
    val torchOn: Boolean = false,
    val isMusicActive: Boolean = false
)

data class QuickSystemAction(
    val id: String,
    val title: String,
    val subtitle: String,
    val keywords: List<String>,
    val icon: ImageVector
)
