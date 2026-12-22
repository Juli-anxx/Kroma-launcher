package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppCategory
import com.example.model.AppMaterialStyle
import com.example.model.CategoryBarPosition
import com.example.model.ClockStyle
import com.example.model.CustomIconOverride
import com.example.model.DrawerSortMode
import com.example.model.DrawerSurfaceStyle
import com.example.model.EdgePanelSide
import com.example.model.GestureAction
import com.example.model.GlassStyle
import com.example.model.HomeLayoutMode
import com.example.model.HomeProfile
import com.example.model.IconShapeStyle
import com.example.model.LauncherFolder
import com.example.model.LauncherSettings
import com.example.model.PalettePreset
import com.example.model.PlacedWidget
import com.example.model.QuickNote
import com.example.model.SearchBarPosition
import com.example.model.SearchPillIntensity
import com.example.model.ThemeMode
import com.example.model.WallpaperPreset
import com.example.model.WidgetStack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

private val Context.kromaDataStore: DataStore<Preferences> by preferencesDataStore(name = "kroma_launcher_prefs")

data class PersistedLauncherData(
    val settings: LauncherSettings = LauncherSettings(),
    val pinnedPackages: List<String> = emptyList(),
    val profilePinnedPackages: Map<HomeProfile, List<String>> = emptyMap(),
    val edgePanelPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val categoryOverrides: Map<String, AppCategory> = emptyMap(),
    val customIconOverrides: Map<String, CustomIconOverride> = emptyMap(),
    val doubleTapShortcuts: Map<String, String> = emptyMap(),
    val launchCounts: Map<String, Int> = emptyMap(),
    val lastLaunched: Map<String, Long> = emptyMap(),
    val hourlyLaunchCounts: Map<String, List<Int>> = emptyMap(),
    val quickNotes: List<QuickNote> = emptyList(),
    val folders: List<LauncherFolder> = emptyList(),
    val foldersInitialized: Boolean = false,
    val placedWidgets: List<PlacedWidget> = emptyList(),
    val widgetStacks: List<WidgetStack> = emptyList()
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val PALETTE = stringPreferencesKey("palette_preset")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WALLPAPER = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val GLASS_STYLE = stringPreferencesKey("glass_style")
        val MATERIAL_STYLE = stringPreferencesKey("material_style")
        val HOME_LAYOUT = stringPreferencesKey("home_layout_mode")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val SHOW_LIVE_LINE = booleanPreferencesKey("show_live_line")
        val ICON_SHAPE = stringPreferencesKey("icon_shape_style")
        val ICON_SCALE = floatPreferencesKey("icon_scale")
        val SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
        val THEMED_ICONS = booleanPreferencesKey("themed_icons")
        val ICON_PACK_PACKAGE = stringPreferencesKey("icon_pack_package")
        val SHOW_NOTIFICATION_BADGES = booleanPreferencesKey("show_notification_badges")
        val DRAWER_SURFACE_STYLE = stringPreferencesKey("drawer_surface_style")
        val SHOW_DRAWER_SUGGESTIONS = booleanPreferencesKey("show_drawer_suggestions")
        val SHOW_DRAWER_CATEGORIES = booleanPreferencesKey("show_drawer_categories")
        val CATEGORY_BAR_POS = stringPreferencesKey("category_bar_pos")
        val DRAWER_SORT = stringPreferencesKey("drawer_sort")
        val SWIPE_DOWN = stringPreferencesKey("gesture_swipe_down")
        val SWIPE_UP = stringPreferencesKey("gesture_swipe_up")
        val DOUBLE_TAP = stringPreferencesKey("gesture_double_tap")
        val PINCH_ACTION = stringPreferencesKey("gesture_pinch")
        val DOCK_SWIPE_MODE = booleanPreferencesKey("dock_swipe_mode")
        val SHOW_SEARCH_PILL = booleanPreferencesKey("show_search_pill")
        val SEARCH_BAR_POSITION = stringPreferencesKey("search_bar_position")
        val SEARCH_PILL_INTENSITY = stringPreferencesKey("search_pill_intensity")
        val ISLAND_ENABLED = booleanPreferencesKey("island_enabled")
        val ISLAND_SHOW_MEDIA = booleanPreferencesKey("island_show_media")
        val ISLAND_SHOW_FOCUS = booleanPreferencesKey("island_show_focus")
        val ISLAND_SHOW_CALENDAR = booleanPreferencesKey("island_show_calendar")
        val ISLAND_SHOW_CHARGING_TORCH = booleanPreferencesKey("island_show_charging_torch")

        val SHOW_SMART_STACK = booleanPreferencesKey("show_smart_stack")
        val ONE_HANDED_MODE = booleanPreferencesKey("one_handed_mode")
        val EDGE_PANEL_ENABLED = booleanPreferencesKey("edge_panel_enabled")
        val EDGE_PANEL_SIDE = stringPreferencesKey("edge_panel_side")
        val SHOW_ALPHABET_INDEX = booleanPreferencesKey("show_alphabet_index")
        val ACTIVE_PROFILE = stringPreferencesKey("active_profile")
        val AUTO_PROFILE_TIME = booleanPreferencesKey("auto_profile_time")
        val VAULT_PIN = stringPreferencesKey("vault_pin")

        val PINNED_PACKAGES_JSON = stringPreferencesKey("pinned_packages_json")
        val PROFILE_PINS_JSON = stringPreferencesKey("profile_pins_json")
        val EDGE_PANEL_APPS_JSON = stringPreferencesKey("edge_panel_apps_json")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val CATEGORY_OVERRIDES_JSON = stringPreferencesKey("category_overrides_json")
        val CUSTOM_ICONS_JSON = stringPreferencesKey("custom_icons_json")
        val DOUBLE_TAP_MAP_JSON = stringPreferencesKey("double_tap_map_json")
        val LAUNCH_COUNTS_JSON = stringPreferencesKey("launch_counts_json")
        val LAST_LAUNCHED_JSON = stringPreferencesKey("last_launched_json")
        val HOURLY_LAUNCHES_JSON = stringPreferencesKey("hourly_launches_json")
        val QUICK_NOTES_JSON = stringPreferencesKey("quick_notes_json")
        val FOLDERS_JSON = stringPreferencesKey("folders_json")
        val FOLDERS_INIT = booleanPreferencesKey("folders_init")
        val PLACED_WIDGETS_JSON = stringPreferencesKey("placed_widgets_json")
        val WIDGET_STACKS_JSON = stringPreferencesKey("widget_stacks_json")
    }

    private fun readSettings(prefs: Preferences): LauncherSettings = LauncherSettings(
        palettePreset = enumOrDefault(prefs[Keys.PALETTE], PalettePreset.TERRACOTA),
        themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
        wallpaperPreset = enumOrDefault(prefs[Keys.WALLPAPER], WallpaperPreset.TERRACOTA_ART),
        customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
        glassStyle = enumOrDefault(prefs[Keys.GLASS_STYLE], GlassStyle.LIQUID),
        materialStyle = enumOrDefault(prefs[Keys.MATERIAL_STYLE], AppMaterialStyle.FROSTED),
        homeLayoutMode = enumOrDefault(prefs[Keys.HOME_LAYOUT], HomeLayoutMode.GRID),
        clockStyle = enumOrDefault(prefs[Keys.CLOCK_STYLE], ClockStyle.EDITORIAL),
        showLiveLineOnHome = prefs[Keys.SHOW_LIVE_LINE] ?: true,
        iconShapeStyle = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeStyle.SQUIRCLE),
        iconScale = (prefs[Keys.ICON_SCALE] ?: 1.0f).coerceIn(0.85f, 1.2f),
        showHomeLabels = prefs[Keys.SHOW_HOME_LABELS] ?: true,
        themedIcons = prefs[Keys.THEMED_ICONS] ?: false,
        iconPackPackage = prefs[Keys.ICON_PACK_PACKAGE],
        showNotificationBadges = prefs[Keys.SHOW_NOTIFICATION_BADGES] ?: true,
        drawerSurfaceStyle = enumOrDefault(prefs[Keys.DRAWER_SURFACE_STYLE], DrawerSurfaceStyle.AUTO),
        showDrawerSuggestions = prefs[Keys.SHOW_DRAWER_SUGGESTIONS] ?: true,
        showDrawerCategories = prefs[Keys.SHOW_DRAWER_CATEGORIES] ?: true,
        categoryBarPosition = enumOrDefault(prefs[Keys.CATEGORY_BAR_POS], CategoryBarPosition.RIGHT),
        drawerSortMode = enumOrDefault(prefs[Keys.DRAWER_SORT], DrawerSortMode.ALPHABETICAL),
        swipeDownAction = enumOrDefault(prefs[Keys.SWIPE_DOWN], GestureAction.OPEN_SEARCH).let {
            if (it == GestureAction.EXPAND_NOTIFICATIONS || it == GestureAction.SLEEP_SCREEN) {
                GestureAction.OPEN_SEARCH
            } else {
                it
            }
        },
        swipeUpAction = enumOrDefault(prefs[Keys.SWIPE_UP], GestureAction.OPEN_DRAWER),
        doubleTapAction = enumOrDefault(prefs[Keys.DOUBLE_TAP], GestureAction.OPEN_OVERVIEW).let {
            if (it == GestureAction.SLEEP_SCREEN || it == GestureAction.EXPAND_NOTIFICATIONS) {
                GestureAction.OPEN_OVERVIEW
            } else {
                it
            }
        },
        pinchAction = enumOrDefault(prefs[Keys.PINCH_ACTION], GestureAction.OPEN_OVERVIEW),
        dockSwipeCyclesMode = prefs[Keys.DOCK_SWIPE_MODE] ?: true,
        showSearchPillOnHome = prefs[Keys.SHOW_SEARCH_PILL] ?: true,
        searchBarPosition = enumOrDefault(prefs[Keys.SEARCH_BAR_POSITION], SearchBarPosition.BELOW_DOCK),
        searchPillIntensity = enumOrDefault(prefs[Keys.SEARCH_PILL_INTENSITY], SearchPillIntensity.BALANCED),
        islandEnabled = prefs[Keys.ISLAND_ENABLED] ?: true,
        islandShowMedia = prefs[Keys.ISLAND_SHOW_MEDIA] ?: true,
        islandShowFocus = prefs[Keys.ISLAND_SHOW_FOCUS] ?: true,
        islandShowCalendar = prefs[Keys.ISLAND_SHOW_CALENDAR] ?: true,
        islandShowChargingAndTorch = prefs[Keys.ISLAND_SHOW_CHARGING_TORCH] ?: true,
        showSmartStack = prefs[Keys.SHOW_SMART_STACK] ?: false,
        oneHandedMode = prefs[Keys.ONE_HANDED_MODE] ?: false,
        edgePanelEnabled = prefs[Keys.EDGE_PANEL_ENABLED] ?: true,
        edgePanelSide = enumOrDefault(prefs[Keys.EDGE_PANEL_SIDE], EdgePanelSide.RIGHT),
        showAlphabetIndex = prefs[Keys.SHOW_ALPHABET_INDEX] ?: true,
        activeProfile = enumOrDefault(prefs[Keys.ACTIVE_PROFILE], HomeProfile.LIBRE),
        autoProfileByTime = prefs[Keys.AUTO_PROFILE_TIME] ?: false,
        vaultPin = prefs[Keys.VAULT_PIN] ?: ""
    )

    val launcherDataFlow: Flow<PersistedLauncherData> = context.kromaDataStore.data.map { prefs ->
        val legacyWidgets = decodePlacedWidgets(prefs[Keys.PLACED_WIDGETS_JSON])
        val rawStacks = prefs[Keys.WIDGET_STACKS_JSON]
        val stacks = if (!rawStacks.isNullOrBlank()) {
            decodeWidgetStacks(rawStacks)
        } else {
            legacyWidgets.mapIndexed { idx, w ->
                WidgetStack(
                    id = "stack_${w.appWidgetId}",
                    widgets = listOf(w),
                    activeIndex = 0,
                    colSpan = w.colSpan,
                    rowSpan = w.rowSpan,
                    orderIndex = idx
                )
            }
        }
        val flattenedWidgets = stacks.flatMap { it.widgets }.ifEmpty { legacyWidgets }

        PersistedLauncherData(
            settings = readSettings(prefs),
            pinnedPackages = decodeStringList(prefs[Keys.PINNED_PACKAGES_JSON]),
            profilePinnedPackages = decodeProfilePins(prefs[Keys.PROFILE_PINS_JSON]),
            edgePanelPackages = decodeStringList(prefs[Keys.EDGE_PANEL_APPS_JSON]),
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            categoryOverrides = decodeCategoryMap(prefs[Keys.CATEGORY_OVERRIDES_JSON]),
            customIconOverrides = decodeCustomIcons(prefs[Keys.CUSTOM_ICONS_JSON]),
            doubleTapShortcuts = decodeStringMap(prefs[Keys.DOUBLE_TAP_MAP_JSON]),
            launchCounts = decodeIntMap(prefs[Keys.LAUNCH_COUNTS_JSON]),
            lastLaunched = decodeLongMap(prefs[Keys.LAST_LAUNCHED_JSON]),
            hourlyLaunchCounts = decodeHourlyMap(prefs[Keys.HOURLY_LAUNCHES_JSON]),
            quickNotes = decodeNotes(prefs[Keys.QUICK_NOTES_JSON]),
            folders = decodeFolders(prefs[Keys.FOLDERS_JSON]),
            foldersInitialized = prefs[Keys.FOLDERS_INIT] ?: false,
            placedWidgets = flattenedWidgets,
            widgetStacks = stacks
        )
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.kromaDataStore.edit { prefs ->
            writeSettingsToPrefs(prefs, transform(readSettings(prefs)))
        }
    }

    private fun writeSettingsToPrefs(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        updated: LauncherSettings
    ) {
        prefs[Keys.PALETTE] = updated.palettePreset.name
        prefs[Keys.THEME_MODE] = updated.themeMode.name
        prefs[Keys.WALLPAPER] = updated.wallpaperPreset.name
        if (updated.customWallpaperUri != null) {
            prefs[Keys.CUSTOM_WALLPAPER_URI] = updated.customWallpaperUri
        } else {
            prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
        }
        prefs[Keys.GLASS_STYLE] = updated.glassStyle.name
        prefs[Keys.MATERIAL_STYLE] = updated.materialStyle.name
        prefs[Keys.HOME_LAYOUT] = updated.homeLayoutMode.name
        prefs[Keys.CLOCK_STYLE] = updated.clockStyle.name
        prefs[Keys.SHOW_LIVE_LINE] = updated.showLiveLineOnHome
        prefs[Keys.ICON_SHAPE] = updated.iconShapeStyle.name
        prefs[Keys.ICON_SCALE] = updated.iconScale
        prefs[Keys.SHOW_HOME_LABELS] = updated.showHomeLabels
        prefs[Keys.THEMED_ICONS] = updated.themedIcons
        if (!updated.iconPackPackage.isNullOrBlank()) {
            prefs[Keys.ICON_PACK_PACKAGE] = updated.iconPackPackage
        } else {
            prefs.remove(Keys.ICON_PACK_PACKAGE)
        }
        prefs[Keys.SHOW_NOTIFICATION_BADGES] = updated.showNotificationBadges
        prefs[Keys.DRAWER_SURFACE_STYLE] = updated.drawerSurfaceStyle.name
        prefs[Keys.SHOW_DRAWER_SUGGESTIONS] = updated.showDrawerSuggestions
        prefs[Keys.SHOW_DRAWER_CATEGORIES] = updated.showDrawerCategories
        prefs[Keys.CATEGORY_BAR_POS] = updated.categoryBarPosition.name
        prefs[Keys.DRAWER_SORT] = updated.drawerSortMode.name
        prefs[Keys.SWIPE_DOWN] = updated.swipeDownAction.name
        prefs[Keys.SWIPE_UP] = updated.swipeUpAction.name
        prefs[Keys.DOUBLE_TAP] = updated.doubleTapAction.name
        prefs[Keys.PINCH_ACTION] = updated.pinchAction.name
        prefs[Keys.DOCK_SWIPE_MODE] = updated.dockSwipeCyclesMode
        prefs[Keys.SHOW_SEARCH_PILL] = updated.showSearchPillOnHome
        prefs[Keys.SEARCH_BAR_POSITION] = updated.searchBarPosition.name
        prefs[Keys.SEARCH_PILL_INTENSITY] = updated.searchPillIntensity.name
        prefs[Keys.ISLAND_ENABLED] = updated.islandEnabled
        prefs[Keys.ISLAND_SHOW_MEDIA] = updated.islandShowMedia
        prefs[Keys.ISLAND_SHOW_FOCUS] = updated.islandShowFocus
        prefs[Keys.ISLAND_SHOW_CALENDAR] = updated.islandShowCalendar
        prefs[Keys.ISLAND_SHOW_CHARGING_TORCH] = updated.islandShowChargingAndTorch
        prefs[Keys.SHOW_SMART_STACK] = updated.showSmartStack
        prefs[Keys.ONE_HANDED_MODE] = updated.oneHandedMode
        prefs[Keys.EDGE_PANEL_ENABLED] = updated.edgePanelEnabled
        prefs[Keys.EDGE_PANEL_SIDE] = updated.edgePanelSide.name
        prefs[Keys.SHOW_ALPHABET_INDEX] = updated.showAlphabetIndex
        prefs[Keys.ACTIVE_PROFILE] = updated.activeProfile.name
        prefs[Keys.AUTO_PROFILE_TIME] = updated.autoProfileByTime
        prefs[Keys.VAULT_PIN] = updated.vaultPin
    }

    suspend fun savePinnedPackages(packages: List<String>) {
        context.kromaDataStore.edit { prefs ->
            prefs[Keys.PINNED_PACKAGES_JSON] = encodeStringList(packages)
        }
    }

    suspend fun saveProfilePinnedPackages(profile: HomeProfile, packages: List<String>) {
        context.kromaDataStore.edit { prefs ->
            val map = decodeProfilePins(prefs[Keys.PROFILE_PINS_JSON]).toMutableMap()
            map[profile] = packages
            prefs[Keys.PROFILE_PINS_JSON] = encodeProfilePins(map)
            if (profile == HomeProfile.LIBRE) {
                prefs[Keys.PINNED_PACKAGES_JSON] = encodeStringList(packages)
            }
        }
    }

    suspend fun saveEdgePanelPackages(packages: List<String>) {
        context.kromaDataStore.edit { prefs ->
            prefs[Keys.EDGE_PANEL_APPS_JSON] = encodeStringList(packages)
        }
    }

    suspend fun saveFolders(folders: List<LauncherFolder>) {
        context.kromaDataStore.edit { prefs ->
            prefs[Keys.FOLDERS_JSON] = encodeFolders(folders)
            prefs[Keys.FOLDERS_INIT] = true
        }
    }

    suspend fun toggleHiddenPackage(packageName: String) {
        context.kromaDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(packageName)) {
                current.remove(packageName)
            }
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    suspend fun setCategoryOverride(packageName: String, category: AppCategory) {
        context.kromaDataStore.edit { prefs ->
            val map = decodeCategoryMap(prefs[Keys.CATEGORY_OVERRIDES_JSON]).toMutableMap()
            map[packageName] = category
            prefs[Keys.CATEGORY_OVERRIDES_JSON] = encodeCategoryMap(map)
        }
    }

    suspend fun setCustomIconOverride(packageName: String, override: CustomIconOverride?) {
        context.kromaDataStore.edit { prefs ->
            val map = decodeCustomIcons(prefs[Keys.CUSTOM_ICONS_JSON]).toMutableMap()
            if (override == null) {
                map.remove(packageName)
            } else {
                map[packageName] = override
            }
            prefs[Keys.CUSTOM_ICONS_JSON] = encodeCustomIcons(map)
        }
    }

    suspend fun setDoubleTapShortcut(primaryPackage: String, secondaryPackage: String?) {
        context.kromaDataStore.edit { prefs ->
            val map = decodeStringMap(prefs[Keys.DOUBLE_TAP_MAP_JSON]).toMutableMap()
            if (secondaryPackage == null) {
                map.remove(primaryPackage)
            } else {
                map[primaryPackage] = secondaryPackage
            }
            prefs[Keys.DOUBLE_TAP_MAP_JSON] = encodeStringMap(map)
        }
    }

    suspend fun recordAppLaunch(packageName: String, timestamp: Long) {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val bucket = TimeOfDayIntelligence.bucketForHour(cal.get(Calendar.HOUR_OF_DAY))

        context.kromaDataStore.edit { prefs ->
            val counts = decodeIntMap(prefs[Keys.LAUNCH_COUNTS_JSON]).toMutableMap()
            counts[packageName] = (counts[packageName] ?: 0) + 1
            prefs[Keys.LAUNCH_COUNTS_JSON] = encodeIntMap(counts)

            val recent = decodeLongMap(prefs[Keys.LAST_LAUNCHED_JSON]).toMutableMap()
            recent[packageName] = timestamp
            prefs[Keys.LAST_LAUNCHED_JSON] = encodeLongMap(recent)

            val hourly = decodeHourlyMap(prefs[Keys.HOURLY_LAUNCHES_JSON]).toMutableMap()
            val buckets = (hourly[packageName] ?: listOf(0, 0, 0, 0)).toMutableList()
            while (buckets.size < 4) buckets.add(0)
            buckets[bucket] = buckets[bucket] + 1
            hourly[packageName] = buckets
            prefs[Keys.HOURLY_LAUNCHES_JSON] = encodeHourlyMap(hourly)
        }
    }

    suspend fun saveQuickNotes(notes: List<QuickNote>) {
        context.kromaDataStore.edit { prefs ->
            prefs[Keys.QUICK_NOTES_JSON] = encodeNotes(notes)
        }
    }

    suspend fun savePlacedWidgets(widgets: List<PlacedWidget>) {
        val stacks = widgets.mapIndexed { idx, w ->
            WidgetStack(
                id = "stack_${w.appWidgetId}",
                widgets = listOf(w),
                activeIndex = 0,
                colSpan = w.colSpan,
                rowSpan = w.rowSpan,
                orderIndex = idx
            )
        }
        saveWidgetStacks(stacks)
    }

    suspend fun saveWidgetStacks(stacks: List<WidgetStack>) {
        val flattened = stacks.flatMap { it.widgets }
        context.kromaDataStore.edit { prefs ->
            prefs[Keys.WIDGET_STACKS_JSON] = encodeWidgetStacks(stacks)
            prefs[Keys.PLACED_WIDGETS_JSON] = encodePlacedWidgets(flattened)
        }
    }

    /**
     * Serializes the entire Kroma configuration into a portable JSON backup string
     * that the user can save anywhere via Android Storage Access Framework (SAF).
     */
    suspend fun exportBackupJson(): String {
        val data = launcherDataFlow.first()
        return encodeFullBackupJson(data)
    }

    /**
     * Restores a complete Kroma configuration from a previously exported JSON backup string.
     */
    suspend fun importBackupJson(rawJson: String): Boolean {
        val parsed = decodeFullBackupJson(rawJson) ?: return false
        context.kromaDataStore.edit { prefs ->
            writeSettingsToPrefs(prefs, parsed.settings)
            prefs[Keys.PINNED_PACKAGES_JSON] = encodeStringList(parsed.pinnedPackages)
            prefs[Keys.PROFILE_PINS_JSON] = encodeProfilePins(parsed.profilePinnedPackages)
            prefs[Keys.EDGE_PANEL_APPS_JSON] = encodeStringList(parsed.edgePanelPackages)
            prefs[Keys.HIDDEN_PACKAGES] = parsed.hiddenPackages
            prefs[Keys.CATEGORY_OVERRIDES_JSON] = encodeCategoryMap(parsed.categoryOverrides)
            prefs[Keys.CUSTOM_ICONS_JSON] = encodeCustomIcons(parsed.customIconOverrides)
            prefs[Keys.DOUBLE_TAP_MAP_JSON] = encodeStringMap(parsed.doubleTapShortcuts)
            prefs[Keys.LAUNCH_COUNTS_JSON] = encodeIntMap(parsed.launchCounts)
            prefs[Keys.LAST_LAUNCHED_JSON] = encodeLongMap(parsed.lastLaunched)
            prefs[Keys.HOURLY_LAUNCHES_JSON] = encodeHourlyMap(parsed.hourlyLaunchCounts)
            prefs[Keys.QUICK_NOTES_JSON] = encodeNotes(parsed.quickNotes)
            prefs[Keys.FOLDERS_JSON] = encodeFolders(parsed.folders)
            prefs[Keys.FOLDERS_INIT] = true
            prefs[Keys.WIDGET_STACKS_JSON] = encodeWidgetStacks(parsed.widgetStacks)
            prefs[Keys.PLACED_WIDGETS_JSON] = encodePlacedWidgets(parsed.widgetStacks.flatMap { it.widgets })
        }
        return true
    }

    companion object {
        private const val BACKUP_SCHEMA_VERSION = 1

        internal fun encodeFullBackupJson(data: PersistedLauncherData): String {
            val root = JSONObject()
            root.put("kromaBackupVersion", BACKUP_SCHEMA_VERSION)
            root.put("exportedAt", System.currentTimeMillis())

            val s = data.settings
            root.put(
                "settings",
                JSONObject().apply {
                    put("palettePreset", s.palettePreset.name)
                    put("themeMode", s.themeMode.name)
                    put("wallpaperPreset", s.wallpaperPreset.name)
                    put("customWallpaperUri", s.customWallpaperUri ?: JSONObject.NULL)
                    put("glassStyle", s.glassStyle.name)
                    put("materialStyle", s.materialStyle.name)
                    put("homeLayoutMode", s.homeLayoutMode.name)
                    put("clockStyle", s.clockStyle.name)
                    put("showLiveLineOnHome", s.showLiveLineOnHome)
                    put("iconShapeStyle", s.iconShapeStyle.name)
                    put("iconScale", s.iconScale.toDouble())
                    put("showHomeLabels", s.showHomeLabels)
                    put("themedIcons", s.themedIcons)
                    put("iconPackPackage", s.iconPackPackage ?: JSONObject.NULL)
                    put("showNotificationBadges", s.showNotificationBadges)
                    put("drawerSurfaceStyle", s.drawerSurfaceStyle.name)
                    put("showDrawerSuggestions", s.showDrawerSuggestions)
                    put("showDrawerCategories", s.showDrawerCategories)
                    put("drawerSortMode", s.drawerSortMode.name)
                    put("swipeDownAction", s.swipeDownAction.name)
                    put("swipeUpAction", s.swipeUpAction.name)
                    put("doubleTapAction", s.doubleTapAction.name)
                    put("pinchAction", s.pinchAction.name)
                    put("dockSwipeCyclesMode", s.dockSwipeCyclesMode)
                    put("showSearchPillOnHome", s.showSearchPillOnHome)
                    put("searchBarPosition", s.searchBarPosition.name)
                    put("searchPillIntensity", s.searchPillIntensity.name)
                    put("islandEnabled", s.islandEnabled)
                    put("islandShowMedia", s.islandShowMedia)
                    put("islandShowFocus", s.islandShowFocus)
                    put("islandShowCalendar", s.islandShowCalendar)
                    put("islandShowChargingAndTorch", s.islandShowChargingAndTorch)
                    put("edgePanelEnabled", s.edgePanelEnabled)
                    put("edgePanelSide", s.edgePanelSide.name)
                    put("showAlphabetIndex", s.showAlphabetIndex)
                    put("activeProfile", s.activeProfile.name)
                    put("autoProfileByTime", s.autoProfileByTime)
                }
            )

            root.put("pinnedPackages", JSONArray(encodeStringList(data.pinnedPackages)))
            root.put("profilePinnedPackages", JSONObject(encodeProfilePins(data.profilePinnedPackages)))
            root.put("edgePanelPackages", JSONArray(encodeStringList(data.edgePanelPackages)))
            root.put("hiddenPackages", JSONArray().apply { data.hiddenPackages.forEach { put(it) } })
            root.put("categoryOverrides", JSONObject(encodeCategoryMap(data.categoryOverrides)))
            root.put("customIconOverrides", JSONObject(encodeCustomIcons(data.customIconOverrides)))
            root.put("doubleTapShortcuts", JSONObject(encodeStringMap(data.doubleTapShortcuts)))
            root.put("launchCounts", JSONObject(encodeIntMap(data.launchCounts)))
            root.put("lastLaunched", JSONObject(encodeLongMap(data.lastLaunched)))
            root.put("hourlyLaunchCounts", JSONObject(encodeHourlyMap(data.hourlyLaunchCounts)))
            root.put("quickNotes", JSONArray(encodeNotes(data.quickNotes)))
            root.put("folders", JSONArray(encodeFolders(data.folders)))
            root.put("widgetStacks", JSONArray(encodeWidgetStacks(data.widgetStacks)))
            return root.toString(2)
        }

        internal fun decodeFullBackupJson(rawJson: String): PersistedLauncherData? = runCatching {
            val root = JSONObject(rawJson)
            if (root.optInt("kromaBackupVersion", 0) < 1) return null
            val sObj = root.optJSONObject("settings") ?: return null
            val settings = LauncherSettings(
                palettePreset = enumOrDefaultStatic(sObj.optString("palettePreset"), PalettePreset.TERRACOTA),
                themeMode = enumOrDefaultStatic(sObj.optString("themeMode"), ThemeMode.DARK),
                wallpaperPreset = enumOrDefaultStatic(sObj.optString("wallpaperPreset"), WallpaperPreset.TERRACOTA_ART),
                customWallpaperUri = sObj.optString("customWallpaperUri").takeIf { it.isNotBlank() && it != "null" },
                glassStyle = enumOrDefaultStatic(sObj.optString("glassStyle"), GlassStyle.LIQUID),
                materialStyle = enumOrDefaultStatic(sObj.optString("materialStyle"), AppMaterialStyle.FROSTED),
                homeLayoutMode = enumOrDefaultStatic(sObj.optString("homeLayoutMode"), HomeLayoutMode.GRID),
                clockStyle = enumOrDefaultStatic(sObj.optString("clockStyle"), ClockStyle.EDITORIAL),
                showLiveLineOnHome = sObj.optBoolean("showLiveLineOnHome", true),
                iconShapeStyle = enumOrDefaultStatic(sObj.optString("iconShapeStyle"), IconShapeStyle.SQUIRCLE),
                iconScale = sObj.optDouble("iconScale", 1.0).toFloat().coerceIn(0.85f, 1.2f),
                showHomeLabels = sObj.optBoolean("showHomeLabels", true),
                themedIcons = sObj.optBoolean("themedIcons", false),
                iconPackPackage = sObj.optString("iconPackPackage").takeIf { it.isNotBlank() && it != "null" },
                showNotificationBadges = sObj.optBoolean("showNotificationBadges", true),
                drawerSurfaceStyle = enumOrDefaultStatic(sObj.optString("drawerSurfaceStyle"), DrawerSurfaceStyle.AUTO),
                showDrawerSuggestions = sObj.optBoolean("showDrawerSuggestions", true),
                showDrawerCategories = sObj.optBoolean("showDrawerCategories", true),
                drawerSortMode = enumOrDefaultStatic(sObj.optString("drawerSortMode"), DrawerSortMode.ALPHABETICAL),
                swipeDownAction = enumOrDefaultStatic(sObj.optString("swipeDownAction"), GestureAction.OPEN_SEARCH).let {
                    if (it == GestureAction.EXPAND_NOTIFICATIONS || it == GestureAction.SLEEP_SCREEN) GestureAction.OPEN_SEARCH else it
                },
                swipeUpAction = enumOrDefaultStatic(sObj.optString("swipeUpAction"), GestureAction.OPEN_DRAWER),
                doubleTapAction = enumOrDefaultStatic(sObj.optString("doubleTapAction"), GestureAction.OPEN_OVERVIEW).let {
                    if (it == GestureAction.SLEEP_SCREEN || it == GestureAction.EXPAND_NOTIFICATIONS) GestureAction.OPEN_OVERVIEW else it
                },
                pinchAction = enumOrDefaultStatic(sObj.optString("pinchAction"), GestureAction.OPEN_OVERVIEW),
                dockSwipeCyclesMode = sObj.optBoolean("dockSwipeCyclesMode", true),
                showSearchPillOnHome = sObj.optBoolean("showSearchPillOnHome", true),
                searchBarPosition = enumOrDefaultStatic(sObj.optString("searchBarPosition"), SearchBarPosition.BELOW_DOCK),
                searchPillIntensity = enumOrDefaultStatic(sObj.optString("searchPillIntensity"), SearchPillIntensity.BALANCED),
                islandEnabled = sObj.optBoolean("islandEnabled", true),
                islandShowMedia = sObj.optBoolean("islandShowMedia", true),
                islandShowFocus = sObj.optBoolean("islandShowFocus", true),
                islandShowCalendar = sObj.optBoolean("islandShowCalendar", true),
                islandShowChargingAndTorch = sObj.optBoolean("islandShowChargingAndTorch", true),
                edgePanelEnabled = sObj.optBoolean("edgePanelEnabled", true),
                edgePanelSide = enumOrDefaultStatic(sObj.optString("edgePanelSide"), EdgePanelSide.RIGHT),
                showAlphabetIndex = sObj.optBoolean("showAlphabetIndex", true),
                activeProfile = enumOrDefaultStatic(sObj.optString("activeProfile"), HomeProfile.LIBRE),
                autoProfileByTime = sObj.optBoolean("autoProfileByTime", false)
            )
            val hiddenArr = root.optJSONArray("hiddenPackages") ?: JSONArray()
            val hidden = buildSet {
                for (i in 0 until hiddenArr.length()) add(hiddenArr.getString(i))
            }
            val stacks = decodeWidgetStacks(root.optJSONArray("widgetStacks")?.toString())

            PersistedLauncherData(
                settings = settings,
                pinnedPackages = decodeStringList(root.optJSONArray("pinnedPackages")?.toString()),
                profilePinnedPackages = decodeProfilePins(root.optJSONObject("profilePinnedPackages")?.toString()),
                edgePanelPackages = decodeStringList(root.optJSONArray("edgePanelPackages")?.toString()),
                hiddenPackages = hidden,
                categoryOverrides = decodeCategoryMap(root.optJSONObject("categoryOverrides")?.toString()),
                customIconOverrides = decodeCustomIcons(root.optJSONObject("customIconOverrides")?.toString()),
                doubleTapShortcuts = decodeStringMap(root.optJSONObject("doubleTapShortcuts")?.toString()),
                launchCounts = decodeIntMap(root.optJSONObject("launchCounts")?.toString()),
                lastLaunched = decodeLongMap(root.optJSONObject("lastLaunched")?.toString()),
                hourlyLaunchCounts = decodeHourlyMap(root.optJSONObject("hourlyLaunchCounts")?.toString()),
                quickNotes = decodeNotes(root.optJSONArray("quickNotes")?.toString()),
                folders = decodeFolders(root.optJSONArray("folders")?.toString()),
                foldersInitialized = true,
                placedWidgets = stacks.flatMap { it.widgets },
                widgetStacks = stacks
            )
        }.getOrNull()

        private inline fun <reified T : Enum<T>> enumOrDefaultStatic(raw: String?, fallback: T): T =
            raw?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: fallback

        private fun encodeStringList(list: List<String>): String =
            JSONArray().apply { list.forEach { put(it) } }.toString()

        private fun decodeStringList(raw: String?): List<String> = runCatching {
            if (raw.isNullOrBlank()) return emptyList()
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }
        }.getOrDefault(emptyList())

        private fun encodeStringMap(map: Map<String, String>): String =
            JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

        private fun decodeStringMap(raw: String?): Map<String, String> = runCatching {
            if (raw.isNullOrBlank()) return emptyMap()
            val obj = JSONObject(raw)
            buildMap { obj.keys().forEach { key -> put(key, obj.getString(key)) } }
        }.getOrDefault(emptyMap())

        private fun encodeProfilePins(map: Map<HomeProfile, List<String>>): String =
            JSONObject().apply {
                map.forEach { (profile, list) ->
                    put(profile.name, JSONArray().apply { list.forEach { put(it) } })
                }
            }.toString()

        private fun decodeProfilePins(raw: String?): Map<HomeProfile, List<String>> = runCatching {
            if (raw.isNullOrBlank()) return emptyMap()
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    val profile = HomeProfile.entries.firstOrNull { it.name == key } ?: return@forEach
                    val arr = obj.optJSONArray(key) ?: return@forEach
                    put(profile, List(arr.length()) { arr.getString(it) })
                }
            }
        }.getOrDefault(emptyMap())

        private fun encodeCategoryMap(map: Map<String, AppCategory>): String =
            JSONObject().apply { map.forEach { (k, v) -> put(k, v.name) } }.toString()

        private fun decodeCategoryMap(raw: String?): Map<String, AppCategory> = runCatching {
            if (raw.isNullOrBlank()) return emptyMap()
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    AppCategory.fromKey(obj.optString(key))?.let { put(key, it) }
                }
            }
        }.getOrDefault(emptyMap())

        private fun encodeCustomIcons(map: Map<String, CustomIconOverride>): String =
            JSONObject().apply {
                map.forEach { (pkg, item) ->
                    put(
                        pkg,
                        JSONObject().apply {
                            put("type", item.sourceType)
                            put("val", item.value)
                            if (item.packPackage != null) put("pack", item.packPackage)
                        }
                    )
                }
            }.toString()

        private fun decodeCustomIcons(raw: String?): Map<String, CustomIconOverride> = runCatching {
            if (raw.isNullOrBlank()) return emptyMap()
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { pkg ->
                    val entry = obj.optJSONObject(pkg) ?: return@forEach
                    val type = entry.optString("type")
                    val value = entry.optString("val")
                    if (type.isNotBlank() && value.isNotBlank()) {
                        put(
                            pkg,
                            CustomIconOverride(
                                sourceType = type,
                                value = value,
                                packPackage = entry.optString("pack").takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyMap())

        private fun encodeIntMap(map: Map<String, Int>): String =
            JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

        private fun decodeIntMap(raw: String?): Map<String, Int> = runCatching {
            if (raw.isNullOrBlank()) return emptyMap()
            val obj = JSONObject(raw)
            buildMap { obj.keys().forEach { key -> put(key, obj.optInt(key, 0)) } }
        }.getOrDefault(emptyMap())

        private fun encodeLongMap(map: Map<String, Long>): String =
            JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

        private fun decodeLongMap(raw: String?): Map<String, Long> = runCatching {
            if (raw.isNullOrBlank()) return emptyMap()
            val obj = JSONObject(raw)
            buildMap { obj.keys().forEach { key -> put(key, obj.optLong(key, 0L)) } }
        }.getOrDefault(emptyMap())

        private fun encodeHourlyMap(map: Map<String, List<Int>>): String =
            JSONObject().apply {
                map.forEach { (pkg, buckets) ->
                    put(pkg, JSONArray().apply { buckets.forEach { put(it) } })
                }
            }.toString()

        private fun decodeHourlyMap(raw: String?): Map<String, List<Int>> = runCatching {
            if (raw.isNullOrBlank()) return emptyMap()
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { pkg ->
                    val arr = obj.optJSONArray(pkg) ?: return@forEach
                    put(pkg, List(arr.length()) { arr.optInt(it, 0) })
                }
            }
        }.getOrDefault(emptyMap())

        private fun encodeNotes(notes: List<QuickNote>): String {
            val arr = JSONArray()
            notes.forEach { note ->
                arr.put(
                    JSONObject().apply {
                        put("id", note.id)
                        put("text", note.text)
                        put("completed", note.completed)
                        put("colorIndex", note.colorIndex)
                        put("createdAt", note.createdAt)
                    }
                )
            }
            return arr.toString()
        }

        private fun decodeNotes(raw: String?): List<QuickNote> = runCatching {
            if (raw.isNullOrBlank()) return emptyList()
            val arr = JSONArray(raw)
            List(arr.length()) { index ->
                val obj = arr.getJSONObject(index)
                QuickNote(
                    id = obj.getString("id"),
                    text = obj.getString("text"),
                    completed = obj.optBoolean("completed", false),
                    colorIndex = obj.optInt("colorIndex", 0),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())

        private fun encodeFolders(folders: List<LauncherFolder>): String {
            val arr = JSONArray()
            folders.forEach { folder ->
                arr.put(
                    JSONObject().apply {
                        put("id", folder.id)
                        put("name", folder.name)
                        put("expanded", folder.isExpandedLarge)
                        put("auto", folder.isAutoNamed)
                        put("pkgs", JSONArray().apply { folder.packageNames.forEach { put(it) } })
                    }
                )
            }
            return arr.toString()
        }

        private fun decodeFolders(raw: String?): List<LauncherFolder> = runCatching {
            if (raw.isNullOrBlank()) return emptyList()
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                val pkgsArr = obj.optJSONArray("pkgs") ?: JSONArray()
                val pkgs = List(pkgsArr.length()) { pkgsArr.getString(it) }
                LauncherFolder(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    packageNames = pkgs,
                    isExpandedLarge = obj.optBoolean("expanded", false),
                    isAutoNamed = obj.optBoolean("auto", true)
                )
            }
        }.getOrDefault(emptyList())

        private fun encodePlacedWidgets(widgets: List<PlacedWidget>): String {
            val arr = JSONArray()
            widgets.forEachIndexed { idx, w ->
                arr.put(
                    JSONObject().apply {
                        put("id", w.appWidgetId)
                        put("pkg", w.providerPackage)
                        put("cls", w.providerClass)
                        put("col", w.colSpan)
                        put("row", w.rowSpan)
                        put("ord", idx)
                    }
                )
            }
            return arr.toString()
        }

        private fun decodePlacedWidgets(raw: String?): List<PlacedWidget> = runCatching {
            if (raw.isNullOrBlank()) return emptyList()
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                PlacedWidget(
                    appWidgetId = obj.getInt("id"),
                    providerPackage = obj.getString("pkg"),
                    providerClass = obj.getString("cls"),
                    colSpan = obj.optInt("col", 4).coerceIn(1, 4),
                    rowSpan = obj.optInt("row", 2).coerceIn(1, 3),
                    orderIndex = obj.optInt("ord", idx)
                )
            }.sortedBy { it.orderIndex }
        }.getOrDefault(emptyList())

        internal fun encodeWidgetStacks(stacks: List<WidgetStack>): String {
            val arr = JSONArray()
            stacks.forEachIndexed { idx, stack ->
                arr.put(
                    JSONObject().apply {
                        put("id", stack.id)
                        put("active", stack.safeActiveIndex)
                        put("col", stack.colSpan)
                        put("row", stack.rowSpan)
                        put("ord", idx)
                        if (stack.profileScope != null) put("scope", stack.profileScope.name)
                        put("widgets", JSONArray(encodePlacedWidgets(stack.widgets)))
                    }
                )
            }
            return arr.toString()
        }

        internal fun decodeWidgetStacks(raw: String?): List<WidgetStack> = runCatching {
            if (raw.isNullOrBlank()) return emptyList()
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                val widgets = decodePlacedWidgets(obj.optJSONArray("widgets")?.toString())
                val scopeRaw = obj.optString("scope").takeIf { it.isNotBlank() }
                val scope = scopeRaw?.let { name -> HomeProfile.entries.firstOrNull { it.name == name } }
                WidgetStack(
                    id = obj.getString("id"),
                    widgets = widgets,
                    activeIndex = obj.optInt("active", 0).coerceIn(0, (widgets.size - 1).coerceAtLeast(0)),
                    colSpan = obj.optInt("col", 4).coerceIn(1, 4),
                    rowSpan = obj.optInt("row", 2).coerceIn(1, 3),
                    orderIndex = obj.optInt("ord", idx),
                    profileScope = scope
                )
            }.filter { it.widgets.isNotEmpty() }.sortedBy { it.orderIndex }
        }.getOrDefault(emptyList())
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T =
        raw?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: fallback
}
