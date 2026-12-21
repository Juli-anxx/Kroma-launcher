package com.example.model

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import com.example.R

enum class AppCategory(
    val displayName: String,
    val shortName: String,
    @DrawableRes val iconRes: Int
) {
    ALL("Todas", "Todas", R.drawable.ic_sym_apps),
    COMMUNICATION("Comunicación", "Social", R.drawable.ic_sym_chat),
    INTERNET("Internet", "Web", R.drawable.ic_sym_public),
    MEDIA("Multimedia", "Media", R.drawable.ic_sym_play_circle),
    PRODUCTIVITY("Productividad", "Trabajo", R.drawable.ic_sym_work),
    UTILITIES("Utilidades", "Útiles", R.drawable.ic_sym_build),
    GAMES("Juegos", "Juegos", R.drawable.ic_sym_games),
    SYSTEM("Sistema", "Sistema", R.drawable.ic_sym_settings),
    HIDDEN("Ocultas", "Ocultas", R.drawable.ic_sym_visibility_off);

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

/**
 * Persisted Android AppWidget placed on Kroma's Home screen.
 */
data class PlacedWidget(
    val appWidgetId: Int,
    val providerPackage: String,
    val providerClass: String,
    val colSpan: Int = 4,
    val rowSpan: Int = 2,
    val orderIndex: Int = 0
) {
    val componentName: ComponentName get() = ComponentName(providerPackage, providerClass)
}

/**
 * Individual widget provider option displayed inside the real Widget Picker.
 */
data class WidgetProviderItem(
    val providerInfo: AppWidgetProviderInfo,
    val label: String,
    val preview: ImageBitmap?,
    val defaultColSpan: Int,
    val defaultRowSpan: Int
)

/**
 * Widgets grouped by their host application in the Widget Picker.
 */
data class WidgetProviderGroup(
    val appLabel: String,
    val packageName: String,
    val appIcon: ImageBitmap?,
    val widgets: List<WidgetProviderItem>
)

enum class HomeLayoutMode(val label: String, val subtitle: String) {
    FLOWER("Flor", "Pétalos radiales"),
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
    SCALLOP("Suave"),
    CLOVER("Orgánico"),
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
    DYNAMIC_MESH("Aura"),
    CUSTOM_PHOTO("Tu foto")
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
    OPEN_SEARCH("Búsqueda"),
    OPEN_DRAWER("Abrir cajón de apps"),
    OPEN_FOCUS_HUB("Centro de enfoque"),
    OPEN_STUDIO("Abrir ajustes"),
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
    @DrawableRes val iconRes: Int,
    val recommendedPalette: PalettePreset,
    val recommendedWallpaper: WallpaperPreset,
    val recommendedTheme: ThemeMode,
    val recommendedLayout: HomeLayoutMode
) {
    LIBRE(
        label = "Libre",
        subtitle = "Tu diseño personal",
        iconRes = R.drawable.ic_sym_sunny,
        recommendedPalette = PalettePreset.TERRACOTA,
        recommendedWallpaper = WallpaperPreset.TERRACOTA_ART,
        recommendedTheme = ThemeMode.DARK,
        recommendedLayout = HomeLayoutMode.GRID
    ),
    TRABAJO(
        label = "Trabajo",
        subtitle = "Enfoque y productividad",
        iconRes = R.drawable.ic_sym_work,
        recommendedPalette = PalettePreset.COBALTO,
        recommendedWallpaper = WallpaperPreset.COBALTO_ART,
        recommendedTheme = ThemeMode.DARK,
        recommendedLayout = HomeLayoutMode.GRID
    ),
    NOCHE(
        label = "Noche",
        subtitle = "Calma y confort visual",
        iconRes = R.drawable.ic_sym_nights_stay,
        recommendedPalette = PalettePreset.ORQUIDEA,
        recommendedWallpaper = WallpaperPreset.DYNAMIC_MESH,
        recommendedTheme = ThemeMode.DARK,
        recommendedLayout = HomeLayoutMode.GRID
    ),
    FIN_DE_SEMANA(
        label = "Descanso",
        subtitle = "Creativo y relajado",
        iconRes = R.drawable.ic_sym_weekend,
        recommendedPalette = PalettePreset.BOSQUE,
        recommendedWallpaper = WallpaperPreset.BOSQUE_ART,
        recommendedTheme = ThemeMode.DARK,
        recommendedLayout = HomeLayoutMode.GRID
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
    LIQUID("Translúcido", "Blur localizado suave", 22f, 0.44f, 0.0f),
    FROSTED("Escarchado", "Translucidez equilibrada", 14f, 0.62f, 0.0f),
    TONAL("Tonal", "Superficies tonales puras", 0f, 0.88f, 0.0f)
}

data class LauncherSettings(
    val palettePreset: PalettePreset = PalettePreset.TERRACOTA,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.TERRACOTA_ART,
    val customWallpaperUri: String? = null,
    val glassStyle: GlassStyle = GlassStyle.LIQUID,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.GRID,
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
    val showSmartStack: Boolean = false,
    val oneHandedMode: Boolean = false,
    val edgePanelEnabled: Boolean = false,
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
    @DrawableRes val iconRes: Int
)
