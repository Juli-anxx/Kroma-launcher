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
import com.example.model.CategoryBarPosition
import com.example.model.ClockStyle
import com.example.model.DrawerSortMode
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
import com.example.model.ThemeMode
import com.example.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.kromaDataStore: DataStore<Preferences> by preferencesDataStore(name = "kroma_launcher_prefs")

data class PersistedLauncherData(
    val settings: LauncherSettings = LauncherSettings(),
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val categoryOverrides: Map<String, AppCategory> = emptyMap(),
    val doubleTapShortcuts: Map<String, String> = emptyMap(),
    val launchCounts: Map<String, Int> = emptyMap(),
    val lastLaunched: Map<String, Long> = emptyMap(),
    val quickNotes: List<QuickNote> = emptyList(),
    val folders: List<LauncherFolder> = emptyList(),
    val foldersInitialized: Boolean = false,
    val placedWidgets: List<PlacedWidget> = emptyList()
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val PALETTE = stringPreferencesKey("palette_preset")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WALLPAPER = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val GLASS_STYLE = stringPreferencesKey("glass_style")
        val HOME_LAYOUT = stringPreferencesKey("home_layout_mode")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val ICON_SHAPE = stringPreferencesKey("icon_shape_style")
        val ICON_SCALE = floatPreferencesKey("icon_scale")
        val SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
        val THEMED_ICONS = booleanPreferencesKey("themed_icons")
        val CATEGORY_BAR_POS = stringPreferencesKey("category_bar_pos")
        val DRAWER_SORT = stringPreferencesKey("drawer_sort")
        val SWIPE_DOWN = stringPreferencesKey("gesture_swipe_down")
        val SWIPE_UP = stringPreferencesKey("gesture_swipe_up")
        val DOUBLE_TAP = stringPreferencesKey("gesture_double_tap")
        val SHOW_SEARCH_PILL = booleanPreferencesKey("show_search_pill")

        val SHOW_SMART_STACK = booleanPreferencesKey("show_smart_stack")
        val ONE_HANDED_MODE = booleanPreferencesKey("one_handed_mode")
        val EDGE_PANEL_ENABLED = booleanPreferencesKey("edge_panel_enabled")
        val EDGE_PANEL_SIDE = stringPreferencesKey("edge_panel_side")
        val SHOW_ALPHABET_INDEX = booleanPreferencesKey("show_alphabet_index")
        val ACTIVE_PROFILE = stringPreferencesKey("active_profile")
        val AUTO_PROFILE_TIME = booleanPreferencesKey("auto_profile_time")
        val VAULT_PIN = stringPreferencesKey("vault_pin")

        val PINNED_PACKAGES_JSON = stringPreferencesKey("pinned_packages_json")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val CATEGORY_OVERRIDES_JSON = stringPreferencesKey("category_overrides_json")
        val DOUBLE_TAP_MAP_JSON = stringPreferencesKey("double_tap_map_json")
        val LAUNCH_COUNTS_JSON = stringPreferencesKey("launch_counts_json")
        val LAST_LAUNCHED_JSON = stringPreferencesKey("last_launched_json")
        val QUICK_NOTES_JSON = stringPreferencesKey("quick_notes_json")
        val FOLDERS_JSON = stringPreferencesKey("folders_json")
        val FOLDERS_INIT = booleanPreferencesKey("folders_init")
        val PLACED_WIDGETS_JSON = stringPreferencesKey("placed_widgets_json")
    }

    private fun readSettings(prefs: Preferences): LauncherSettings = LauncherSettings(
        palettePreset = enumOrDefault(prefs[Keys.PALETTE], PalettePreset.TERRACOTA),
        themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
        wallpaperPreset = enumOrDefault(prefs[Keys.WALLPAPER], WallpaperPreset.TERRACOTA_ART),
        customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
        glassStyle = enumOrDefault(prefs[Keys.GLASS_STYLE], GlassStyle.LIQUID),
        homeLayoutMode = enumOrDefault(prefs[Keys.HOME_LAYOUT], HomeLayoutMode.GRID),
        clockStyle = enumOrDefault(prefs[Keys.CLOCK_STYLE], ClockStyle.EDITORIAL),
        iconShapeStyle = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeStyle.SQUIRCLE),
        iconScale = (prefs[Keys.ICON_SCALE] ?: 1.0f).coerceIn(0.85f, 1.2f),
        showHomeLabels = prefs[Keys.SHOW_HOME_LABELS] ?: true,
        themedIcons = prefs[Keys.THEMED_ICONS] ?: false,
        categoryBarPosition = enumOrDefault(prefs[Keys.CATEGORY_BAR_POS], CategoryBarPosition.RIGHT),
        drawerSortMode = enumOrDefault(prefs[Keys.DRAWER_SORT], DrawerSortMode.ALPHABETICAL),
        swipeDownAction = enumOrDefault(prefs[Keys.SWIPE_DOWN], GestureAction.OPEN_SEARCH),
        swipeUpAction = enumOrDefault(prefs[Keys.SWIPE_UP], GestureAction.OPEN_DRAWER),
        doubleTapAction = enumOrDefault(prefs[Keys.DOUBLE_TAP], GestureAction.OPEN_STUDIO),
        showSearchPillOnHome = prefs[Keys.SHOW_SEARCH_PILL] ?: true,
        showSmartStack = prefs[Keys.SHOW_SMART_STACK] ?: false,
        oneHandedMode = prefs[Keys.ONE_HANDED_MODE] ?: false,
        edgePanelEnabled = prefs[Keys.EDGE_PANEL_ENABLED] ?: false,
        edgePanelSide = enumOrDefault(prefs[Keys.EDGE_PANEL_SIDE], EdgePanelSide.RIGHT),
        showAlphabetIndex = prefs[Keys.SHOW_ALPHABET_INDEX] ?: true,
        activeProfile = enumOrDefault(prefs[Keys.ACTIVE_PROFILE], HomeProfile.LIBRE),
        autoProfileByTime = prefs[Keys.AUTO_PROFILE_TIME] ?: false,
        vaultPin = prefs[Keys.VAULT_PIN] ?: ""
    )

    val launcherDataFlow: Flow<PersistedLauncherData> = context.kromaDataStore.data.map { prefs ->
        PersistedLauncherData(
            settings = readSettings(prefs),
            pinnedPackages = decodeStringList(prefs[Keys.PINNED_PACKAGES_JSON]),
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            categoryOverrides = decodeCategoryMap(prefs[Keys.CATEGORY_OVERRIDES_JSON]),
            doubleTapShortcuts = decodeStringMap(prefs[Keys.DOUBLE_TAP_MAP_JSON]),
            launchCounts = decodeIntMap(prefs[Keys.LAUNCH_COUNTS_JSON]),
            lastLaunched = decodeLongMap(prefs[Keys.LAST_LAUNCHED_JSON]),
            quickNotes = decodeNotes(prefs[Keys.QUICK_NOTES_JSON]),
            folders = decodeFolders(prefs[Keys.FOLDERS_JSON]),
            foldersInitialized = prefs[Keys.FOLDERS_INIT] ?: false,
            placedWidgets = decodePlacedWidgets(prefs[Keys.PLACED_WIDGETS_JSON])
        )
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.kromaDataStore.edit { prefs ->
            val updated = transform(readSettings(prefs))
            prefs[Keys.PALETTE] = updated.palettePreset.name
            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.WALLPAPER] = updated.wallpaperPreset.name
            if (updated.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = updated.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.GLASS_STYLE] = updated.glassStyle.name
            prefs[Keys.HOME_LAYOUT] = updated.homeLayoutMode.name
            prefs[Keys.CLOCK_STYLE] = updated.clockStyle.name
            prefs[Keys.ICON_SHAPE] = updated.iconShapeStyle.name
            prefs[Keys.ICON_SCALE] = updated.iconScale
            prefs[Keys.SHOW_HOME_LABELS] = updated.showHomeLabels
            prefs[Keys.THEMED_ICONS] = updated.themedIcons
            prefs[Keys.CATEGORY_BAR_POS] = updated.categoryBarPosition.name
            prefs[Keys.DRAWER_SORT] = updated.drawerSortMode.name
            prefs[Keys.SWIPE_DOWN] = updated.swipeDownAction.name
            prefs[Keys.SWIPE_UP] = updated.swipeUpAction.name
            prefs[Keys.DOUBLE_TAP] = updated.doubleTapAction.name
            prefs[Keys.SHOW_SEARCH_PILL] = updated.showSearchPillOnHome
            prefs[Keys.SHOW_SMART_STACK] = updated.showSmartStack
            prefs[Keys.ONE_HANDED_MODE] = updated.oneHandedMode
            prefs[Keys.EDGE_PANEL_ENABLED] = updated.edgePanelEnabled
            prefs[Keys.EDGE_PANEL_SIDE] = updated.edgePanelSide.name
            prefs[Keys.SHOW_ALPHABET_INDEX] = updated.showAlphabetIndex
            prefs[Keys.ACTIVE_PROFILE] = updated.activeProfile.name
            prefs[Keys.AUTO_PROFILE_TIME] = updated.autoProfileByTime
            prefs[Keys.VAULT_PIN] = updated.vaultPin
        }
    }

    suspend fun savePinnedPackages(packages: List<String>) {
        context.kromaDataStore.edit { prefs ->
            prefs[Keys.PINNED_PACKAGES_JSON] = encodeStringList(packages)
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
        context.kromaDataStore.edit { prefs ->
            val counts = decodeIntMap(prefs[Keys.LAUNCH_COUNTS_JSON]).toMutableMap()
            counts[packageName] = (counts[packageName] ?: 0) + 1
            prefs[Keys.LAUNCH_COUNTS_JSON] = encodeIntMap(counts)

            val recent = decodeLongMap(prefs[Keys.LAST_LAUNCHED_JSON]).toMutableMap()
            recent[packageName] = timestamp
            prefs[Keys.LAST_LAUNCHED_JSON] = encodeLongMap(recent)
        }
    }

    suspend fun saveQuickNotes(notes: List<QuickNote>) {
        context.kromaDataStore.edit { prefs ->
            prefs[Keys.QUICK_NOTES_JSON] = encodeNotes(notes)
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T =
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
        buildMap {
            obj.keys().forEach { key -> put(key, obj.getString(key)) }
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

    private fun encodeIntMap(map: Map<String, Int>): String =
        JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

    private fun decodeIntMap(raw: String?): Map<String, Int> = runCatching {
        if (raw.isNullOrBlank()) return emptyMap()
        val obj = JSONObject(raw)
        buildMap {
            obj.keys().forEach { key -> put(key, obj.optInt(key, 0)) }
        }
    }.getOrDefault(emptyMap())

    private fun encodeLongMap(map: Map<String, Long>): String =
        JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

    private fun decodeLongMap(raw: String?): Map<String, Long> = runCatching {
        if (raw.isNullOrBlank()) return emptyMap()
        val obj = JSONObject(raw)
        buildMap {
            obj.keys().forEach { key -> put(key, obj.optLong(key, 0L)) }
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
                isExpandedLarge = obj.optBoolean("expanded", false)
            )
        }
    }.getOrDefault(emptyList())

    suspend fun savePlacedWidgets(widgets: List<PlacedWidget>) {
        context.kromaDataStore.edit { prefs ->
            prefs[Keys.PLACED_WIDGETS_JSON] = encodePlacedWidgets(widgets)
        }
    }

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
}
