package com.example.model

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.example.R

enum class AppCategory(
    val displayName: String,
    val shortName: String,
    @DrawableRes val iconRes: Int
) {
    ALL("Todas", "Todas", R.drawable.ic_sym_apps),
    COMMUNICATION("Social y mensajes", "Social", R.drawable.ic_sym_chat),
    MEDIA("Multimedia", "Media", R.drawable.ic_sym_play_circle),
    PRODUCTIVITY("Trabajo", "Trabajo", R.drawable.ic_sym_work),
    FINANCE("Finanzas", "Finanzas", R.drawable.ic_sym_account_balance),
    GAMES("Juegos", "Juegos", R.drawable.ic_sym_games),
    INTERNET("Internet", "Web", R.drawable.ic_sym_public),
    UTILITIES("Utilidades", "Útiles", R.drawable.ic_sym_build),
    SYSTEM("Sistema", "Sistema", R.drawable.ic_sym_settings),
    HIDDEN("Ocultas", "Ocultas", R.drawable.ic_sym_visibility_off);

    companion object {
        val assignableCategories = listOf(
            COMMUNICATION, MEDIA, PRODUCTIVITY, FINANCE, GAMES, INTERNET, UTILITIES, SYSTEM
        )

        fun fromKey(key: String?): AppCategory? =
            entries.firstOrNull { it.name == key }
    }
}

@Immutable
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val icon: ImageBitmap?,
    val monochromeIcon: ImageBitmap? = null,
    val isSystemApp: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L,
    val notificationCount: Int = 0
) {
    val componentKey: String get() = "$packageName/$activityName"
}

/**
 * Discovered third-party Android icon pack (ADW / Nova / Lawnchair / Smart Launcher appfilter standard).
 */
@Immutable
data class InstalledIconPack(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?
)

/**
 * Per-app custom icon override chosen from an installed icon pack or Photo Picker gallery image.
 */
@Immutable
data class CustomIconOverride(
    val sourceType: String, // "PACK" or "FILE"
    val value: String,      // drawable name (for PACK) or local file path (for FILE)
    val packPackage: String? = null
)

/**
 * Persisted Android AppWidget placed inside a Kroma Home WidgetStack.
 */
@Immutable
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
 * Smart Launcher-inspired Stackable Widget cell:
 * Holds 1 or more real Android AppWidgets in the same grid slot, remembers which widget
 * is active (`activeIndex`), and optionally scopes visibility to a HomeProfile mode.
 */
@Immutable
data class WidgetStack(
    val id: String,
    val widgets: List<PlacedWidget>,
    val activeIndex: Int = 0,
    val colSpan: Int = 4,
    val rowSpan: Int = 2,
    val orderIndex: Int = 0,
    val profileScope: HomeProfile? = null
) {
    val safeActiveIndex: Int
        get() = if (widgets.isEmpty()) 0 else activeIndex.coerceIn(0, widgets.lastIndex)

    val activeWidget: PlacedWidget?
        get() = widgets.getOrNull(safeActiveIndex)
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

/**
 * Notification preview data model for app badge display.
 */
@Immutable
data class NotificationPreview(
    val key: String,
    val title: String,
    val text: String,
    val postedAt: Long
)

@Immutable
data class AppNotificationBadge(
    val packageName: String,
    val count: Int,
    val previews: List<NotificationPreview> = emptyList()
)

@Immutable
data class ActiveCallState(
    val isActive: Boolean = false,
    val callerName: String? = null,
    val packageName: String? = null
)

@Immutable
data class UpcomingCalendarEvent(
    val title: String,
    val startTimeMillis: Long,
    val formattedTime: String
)

@Immutable
data class ContactSearchResult(
    val id: String,
    val displayName: String,
    val phoneNumber: String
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
    OPEN_SEARCH("Búsqueda universal"),
    OPEN_DRAWER("Abrir cajón de apps"),
    EXPAND_NOTIFICATIONS("Panel de notificaciones"),
    SLEEP_SCREEN("Bloquear pantalla"),
    OPEN_OVERVIEW("Vista general de modos"),
    SWITCH_MODE("Cambiar modo"),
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
        label = "Casa",
        subtitle = "Tu espacio personal",
        iconRes = R.drawable.ic_sym_home_filled,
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
    );

    companion object {
        val primaryModes: List<HomeProfile> = listOf(LIBRE, TRABAJO, NOCHE)
    }
}

@Immutable
data class LauncherFolder(
    val id: String,
    val name: String,
    val packageNames: List<String>,
    val isExpandedLarge: Boolean = false,
    val isAutoNamed: Boolean = true
)

@Immutable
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

/**
 * App-wide Material 3 Expressive surface material applied live to Dock, Drawer, Search,
 * Isla Kroma, Smart Folders, and Settings cards.
 */
enum class AppMaterialStyle(
    val label: String,
    val subtitle: String
) {
    FROSTED("Frosted", "Blur profundo con tinte mate esmerilado"),
    TRANSLUCID("Translucid", "Tinte translúcido ligero que insinúa el fondo"),
    GLASS("Glass", "Cristal translúcido con borde luminoso y reflejo suave")
}

enum class DrawerSurfaceStyle(val label: String) {
    TRANSLUCENT("Translúcido"),
    SOLID("Sólido"),
    AUTO("Automático")
}

enum class SearchBarPosition(val label: String) {
    BELOW_DOCK("Debajo del dock"),
    ABOVE_DOCK("Encima del dock")
}

enum class SearchPillIntensity(val label: String) {
    SUBTLE("Suave"),
    BALANCED("Equilibrado"),
    VIVID("Intenso")
}

@Immutable
data class LauncherSettings(
    val palettePreset: PalettePreset = PalettePreset.TERRACOTA,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.TERRACOTA_ART,
    val customWallpaperUri: String? = null,
    val glassStyle: GlassStyle = GlassStyle.LIQUID,
    val materialStyle: AppMaterialStyle = AppMaterialStyle.FROSTED,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.GRID,
    val clockStyle: ClockStyle = ClockStyle.EDITORIAL,
    val showLiveLineOnHome: Boolean = true,
    val iconShapeStyle: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val iconScale: Float = 1.0f,
    val showHomeLabels: Boolean = true,
    val themedIcons: Boolean = false,
    val iconPackPackage: String? = null,
    val showNotificationBadges: Boolean = true,
    val drawerSurfaceStyle: DrawerSurfaceStyle = DrawerSurfaceStyle.AUTO,
    val showDrawerSuggestions: Boolean = true,
    val showDrawerCategories: Boolean = true,
    val categoryBarPosition: CategoryBarPosition = CategoryBarPosition.RIGHT,
    val drawerSortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
    val swipeDownAction: GestureAction = GestureAction.OPEN_SEARCH,
    val swipeUpAction: GestureAction = GestureAction.OPEN_DRAWER,
    val doubleTapAction: GestureAction = GestureAction.OPEN_OVERVIEW,
    val pinchAction: GestureAction = GestureAction.OPEN_OVERVIEW,
    val dockSwipeCyclesMode: Boolean = true,
    val showSearchPillOnHome: Boolean = true,
    val searchBarPosition: SearchBarPosition = SearchBarPosition.BELOW_DOCK,
    val searchPillIntensity: SearchPillIntensity = SearchPillIntensity.BALANCED,
    val islandEnabled: Boolean = true,
    val islandShowMedia: Boolean = true,
    val islandShowFocus: Boolean = true,
    val islandShowCalendar: Boolean = true,
    val islandShowChargingAndTorch: Boolean = true,
    val showSmartStack: Boolean = false,
    val oneHandedMode: Boolean = false,
    val edgePanelEnabled: Boolean = true,
    val edgePanelSide: EdgePanelSide = EdgePanelSide.RIGHT,
    val showAlphabetIndex: Boolean = true,
    val activeProfile: HomeProfile = HomeProfile.LIBRE,
    val autoProfileByTime: Boolean = false,
    val vaultPin: String = ""
)

@Immutable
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

/**
 * Live media playback state for Isla Kroma.
 * Never fabricates generic placeholder copy — shows real metadata or icon+wave only.
 */
@Immutable
data class MediaIslandState(
    val isVisible: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val artwork: ImageBitmap? = null,
    val sourcePackage: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val pausedSinceMs: Long? = null
) {
    val hasRealMetadata: Boolean get() = !title.isNullOrBlank()
    val hasTimeline: Boolean get() = durationMs > 0L
}

@Immutable
data class QuickSystemAction(
    val id: String,
    val title: String,
    val subtitle: String,
    val keywords: List<String>,
    @DrawableRes val iconRes: Int,
    val payload: String? = null
)
