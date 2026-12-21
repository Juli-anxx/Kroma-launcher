package com.example.viewmodel

import android.app.Application
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.DeviceTelemetryHelper
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.MathEvaluator
import com.example.data.PersistedLauncherData
import com.example.data.RawInstalledApp
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.model.CategoryBarPosition
import com.example.model.ClockStyle
import com.example.model.DevicePulse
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
import com.example.model.QuickSystemAction
import com.example.model.ThemeMode
import com.example.model.WallpaperPreset
import com.example.model.WidgetProviderGroup
import com.example.widget.KromaAppWidgetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.UUID

sealed interface LauncherNavEvent {
    data class NavigateToPage(val pageIndex: Int) : LauncherNavEvent
}

data class LauncherUiState(
    val isLoading: Boolean = true,
    val settings: LauncherSettings = LauncherSettings(),
    val allApps: List<AppInfo> = emptyList(),
    val dockApps: List<AppInfo> = emptyList(),
    val homeApps: List<AppInfo> = emptyList(),
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val doubleTapShortcuts: Map<String, String> = emptyMap(),
    val folders: List<LauncherFolder> = emptyList(),
    val openFolderId: String? = null,
    val selectedCategory: AppCategory = AppCategory.ALL,
    val availableCategories: List<AppCategory> = listOf(AppCategory.ALL),
    val drawerApps: List<AppInfo> = emptyList(),
    val drawerQuery: String = "",
    val searchQuery: String = "",
    val mathResult: String? = null,
    val searchMatchingApps: List<AppInfo> = emptyList(),
    val searchMatchingActions: List<QuickSystemAction> = emptyList(),
    val recentApps: List<AppInfo> = emptyList(),
    val devicePulse: DevicePulse = DevicePulse(),
    val quickNotes: List<QuickNote> = emptyList(),
    val focusDurationMinutes: Int = 25,
    val focusRemainingSeconds: Int = 25 * 60,
    val focusRunning: Boolean = false,
    val selectedAppForSheet: AppInfo? = null,
    val isSearchOpen: Boolean = false,
    val isStudioOpen: Boolean = false,
    val studioInitialTab: Int = 0,
    val isHomeMenuOpen: Boolean = false,
    val isWidgetPickerOpen: Boolean = false,
    val isLoadingWidgets: Boolean = false,
    val widgetProviderGroups: List<WidgetProviderGroup> = emptyList(),
    val placedWidgets: List<PlacedWidget> = emptyList(),
    val editingWidgetId: Int? = null,
    val isFocusSheetOpen: Boolean = false,
    val isEdgePanelOpen: Boolean = false,
    val isVaultUnlocked: Boolean = false,
    val isVaultPromptOpen: Boolean = false,
    val isVaultSetupOpen: Boolean = false,
    val statusMessage: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = LauncherPreferencesRepository(application)
    private val appsRepo = InstalledAppsRepository(application)
    private val telemetry = DeviceTelemetryHelper(application)
    val widgetManager = KromaAppWidgetManager(application)

    private val rawAppsFlow = MutableStateFlow<List<RawInstalledApp>>(emptyList())

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _navEvents = MutableSharedFlow<LauncherNavEvent>(extraBufferCapacity = 4)
    val navEvents: SharedFlow<LauncherNavEvent> = _navEvents.asSharedFlow()

    private var refreshJob: Job? = null
    private var focusJob: Job? = null
    private var torchEnabled = false

    private val systemActions = listOf(
        QuickSystemAction(
            id = "wifi",
            title = "Wi-Fi",
            subtitle = "Redes inalámbricas",
            keywords = listOf("wifi", "wi-fi", "internet", "red", "datos"),
            iconRes = R.drawable.ic_sym_wifi
        ),
        QuickSystemAction(
            id = "bluetooth",
            title = "Bluetooth",
            subtitle = "Dispositivos conectados",
            keywords = listOf("bluetooth", "bt", "audifonos", "auriculares"),
            iconRes = R.drawable.ic_sym_bluetooth
        ),
        QuickSystemAction(
            id = "display",
            title = "Pantalla y brillo",
            subtitle = "Ajustes visuales",
            keywords = listOf("pantalla", "brillo", "display", "oscuro"),
            iconRes = R.drawable.ic_sym_display
        ),
        QuickSystemAction(
            id = "sound",
            title = "Sonido y vibración",
            subtitle = "Volumen y tonos",
            keywords = listOf("sonido", "volumen", "audio", "vibracion", "silencio"),
            iconRes = R.drawable.ic_sym_graphic_eq
        ),
        QuickSystemAction(
            id = "battery",
            title = "Batería",
            subtitle = "Energía y ahorro",
            keywords = listOf("bateria", "energia", "carga", "battery"),
            iconRes = R.drawable.ic_sym_battery_charging
        ),
        QuickSystemAction(
            id = "torch",
            title = "Linterna",
            subtitle = "Encender o apagar flash",
            keywords = listOf("linterna", "flash", "luz", "torch"),
            iconRes = R.drawable.ic_sym_flashlight
        ),
        QuickSystemAction(
            id = "default_home",
            title = "Launcher predeterminado",
            subtitle = "Elegir Kroma como pantalla de inicio",
            keywords = listOf("launcher", "inicio", "predeterminado", "home", "kroma"),
            iconRes = R.drawable.ic_sym_home
        ),
        QuickSystemAction(
            id = "settings",
            title = "Ajustes del dispositivo",
            subtitle = "Configuración de Android",
            keywords = listOf("ajustes", "configuracion", "sistema", "settings"),
            iconRes = R.drawable.ic_sym_settings
        )
    )

    init {
        refreshInstalledApps()
        observeCombinedState()
        startTelemetryTicker()
    }

    private fun observeCombinedState() {
        viewModelScope.launch {
            combine(rawAppsFlow, prefsRepo.launcherDataFlow) { rawApps, persisted ->
                projectState(rawApps, persisted, _uiState.value.selectedCategory, _uiState.value.searchQuery)
            }
                .flowOn(Dispatchers.Default)
                .collect { projected ->
                    // Auto-apply time-based routine if enabled and mismatched
                    if (projected.settings.autoProfileByTime) {
                        val scheduled = detectScheduledProfile()
                        if (scheduled != projected.settings.activeProfile) {
                            applyHomeProfile(scheduled, silent = true)
                        }
                    }

                    _uiState.update { current ->
                        val filteredDrawer = filterDrawerByQuery(projected.drawerApps, current.drawerQuery)
                        current.copy(
                            isLoading = false,
                            settings = projected.settings,
                            allApps = projected.allApps,
                            dockApps = projected.dockApps,
                            homeApps = projected.homeApps,
                            pinnedPackages = projected.pinnedPackages,
                            hiddenPackages = projected.hiddenPackages,
                            doubleTapShortcuts = projected.doubleTapShortcuts,
                            folders = projected.folders,
                            selectedCategory = projected.selectedCategory,
                            availableCategories = projected.availableCategories,
                            drawerApps = filteredDrawer,
                            recentApps = projected.recentApps,
                            searchMatchingApps = projected.searchMatchingApps,
                            searchMatchingActions = projected.searchMatchingActions,
                            mathResult = projected.mathResult,
                            quickNotes = projected.quickNotes,
                            placedWidgets = projected.placedWidgets
                        )
                    }
                    if (projected.hadOrphanedWidgets) {
                        prefsRepo.savePlacedWidgets(projected.placedWidgets)
                    }
                }
        }
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (true) {
                val pulse = withContext(Dispatchers.IO) {
                    telemetry.readDevicePulse(torchEnabled)
                }
                _uiState.update { it.copy(devicePulse = pulse) }
                delay(15_000L)
            }
        }
    }

    fun refreshInstalledApps() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val loaded = appsRepo.loadRawInstalledApps()
            rawAppsFlow.value = loaded
        }
    }

    private data class ProjectedData(
        val settings: LauncherSettings,
        val allApps: List<AppInfo>,
        val dockApps: List<AppInfo>,
        val homeApps: List<AppInfo>,
        val pinnedPackages: List<String>,
        val hiddenPackages: Set<String>,
        val doubleTapShortcuts: Map<String, String>,
        val folders: List<LauncherFolder>,
        val selectedCategory: AppCategory,
        val availableCategories: List<AppCategory>,
        val drawerApps: List<AppInfo>,
        val recentApps: List<AppInfo>,
        val searchMatchingApps: List<AppInfo>,
        val searchMatchingActions: List<QuickSystemAction>,
        val mathResult: String?,
        val quickNotes: List<QuickNote>,
        val placedWidgets: List<PlacedWidget>,
        val hadOrphanedWidgets: Boolean
    )

    private fun projectState(
        rawApps: List<RawInstalledApp>,
        persisted: PersistedLauncherData,
        requestedCategory: AppCategory,
        query: String
    ): ProjectedData {
        val apps = rawApps.map { raw ->
            AppInfo(
                packageName = raw.packageName,
                activityName = raw.activityName,
                label = raw.label,
                category = persisted.categoryOverrides[raw.packageName] ?: raw.defaultCategory,
                icon = raw.icon,
                isSystemApp = raw.isSystemApp,
                launchCount = persisted.launchCounts[raw.packageName] ?: 0,
                lastLaunchedAt = persisted.lastLaunched[raw.packageName] ?: 0L
            )
        }

        val effectivePins = if (persisted.pinnedPackages.isNotEmpty()) {
            persisted.pinnedPackages.filter { pkg -> apps.any { it.packageName == pkg } }
        } else {
            selectSmartDefaultHomeApps(apps).map { it.packageName }
        }

        val appByPkg = apps.associateBy { it.packageName }
        val pinnedResolved = effectivePins.mapNotNull { appByPkg[it] }
        val dockApps = pinnedResolved.take(4)
        val homeApps = pinnedResolved.drop(4).take(8)

        // Seed 1 smart expandable folder from real installed apps on first launch
        val effectiveFolders = if (persisted.foldersInitialized) {
            persisted.folders.map { folder ->
                folder.copy(packageNames = folder.packageNames.filter { it in appByPkg })
            }.filter { it.packageNames.isNotEmpty() }
        } else if (apps.size >= 4) {
            val remaining = apps.filter { it.packageName !in effectivePins }.take(4)
                .ifEmpty { apps.take(4) }
            listOf(
                LauncherFolder(
                    id = "default_essentials",
                    name = "Esenciales",
                    packageNames = remaining.map { it.packageName },
                    isExpandedLarge = false
                )
            )
        } else {
            emptyList()
        }

        val visibleApps = apps.filter { it.packageName !in persisted.hiddenPackages }
        val nonEmptyCategories = AppCategory.assignableCategories.filter { cat ->
            visibleApps.any { it.category == cat }
        }
        val availableCats = buildList {
            add(AppCategory.ALL)
            addAll(nonEmptyCategories)
            if (persisted.hiddenPackages.any { it in appByPkg } || persisted.settings.vaultPin.isNotEmpty()) {
                add(AppCategory.HIDDEN)
            }
        }

        val currentCat = if (requestedCategory in availableCats) requestedCategory else AppCategory.ALL

        val drawerList = filterAndSortDrawerApps(
            allApps = apps,
            hiddenPackages = persisted.hiddenPackages,
            category = currentCat,
            sortMode = persisted.settings.drawerSortMode
        )

        val recent = visibleApps
            .filter { it.lastLaunchedAt > 0L || it.launchCount > 0 }
            .sortedWith(compareByDescending<AppInfo> { it.lastLaunchedAt }.thenByDescending { it.launchCount })
            .take(6)
            .ifEmpty { homeApps.take(6) }

        val (matchingApps, matchingActions, mathRes) = computeSearchResults(query, visibleApps)

        val validWidgets = widgetManager.pruneOrphanedWidgets(persisted.placedWidgets)
        val hadOrphans = validWidgets.size != persisted.placedWidgets.size

        return ProjectedData(
            settings = persisted.settings,
            allApps = apps,
            dockApps = dockApps,
            homeApps = homeApps,
            pinnedPackages = effectivePins,
            hiddenPackages = persisted.hiddenPackages,
            doubleTapShortcuts = persisted.doubleTapShortcuts,
            folders = effectiveFolders,
            selectedCategory = currentCat,
            availableCategories = availableCats,
            drawerApps = drawerList,
            recentApps = recent,
            searchMatchingApps = matchingApps,
            searchMatchingActions = matchingActions,
            mathResult = mathRes,
            quickNotes = persisted.quickNotes,
            placedWidgets = validWidgets,
            hadOrphanedWidgets = hadOrphans
        )
    }

    private fun selectSmartDefaultHomeApps(apps: List<AppInfo>): List<AppInfo> {
        val priorityHints = listOf(
            "dialer", "phone", "messaging", "messages", "chrome", "browser",
            "camera", "photos", "gallery", "calendar", "clock", "settings",
            "maps", "youtube", "gmail", "contacts"
        )
        val picked = mutableListOf<AppInfo>()
        for (hint in priorityHints) {
            val match = apps.firstOrNull { app ->
                app !in picked && (
                    app.packageName.lowercase(Locale.ROOT).contains(hint) ||
                        app.label.lowercase(Locale.ROOT).contains(hint)
                    )
            }
            if (match != null) picked.add(match)
            if (picked.size >= 12) break
        }
        for (app in apps) {
            if (picked.size >= 12) break
            if (app !in picked) picked.add(app)
        }
        return picked
    }

    private fun filterDrawerByQuery(apps: List<AppInfo>, query: String): List<AppInfo> {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) return apps
        return apps.filter { app ->
            app.label.lowercase(Locale.getDefault()).contains(q) ||
                app.packageName.lowercase(Locale.ROOT).contains(q)
        }
    }

    fun updateDrawerQuery(query: String) {
        val state = _uiState.value
        val base = filterAndSortDrawerApps(
            allApps = state.allApps,
            hiddenPackages = state.hiddenPackages,
            category = AppCategory.ALL,
            sortMode = DrawerSortMode.ALPHABETICAL
        )
        _uiState.update {
            it.copy(
                drawerQuery = query,
                drawerApps = filterDrawerByQuery(base, query)
            )
        }
    }

    private fun filterAndSortDrawerApps(
        allApps: List<AppInfo>,
        hiddenPackages: Set<String>,
        category: AppCategory,
        sortMode: DrawerSortMode
    ): List<AppInfo> {
        val filtered = when (category) {
            AppCategory.ALL -> allApps.filter { it.packageName !in hiddenPackages }
            AppCategory.HIDDEN -> allApps.filter { it.packageName in hiddenPackages }
            else -> allApps.filter { it.packageName !in hiddenPackages && it.category == category }
        }
        return when (sortMode) {
            DrawerSortMode.ALPHABETICAL -> filtered.sortedBy { it.label.lowercase(Locale.getDefault()) }
            DrawerSortMode.MOST_USED -> filtered.sortedWith(
                compareByDescending<AppInfo> { it.launchCount }
                    .thenBy { it.label.lowercase(Locale.getDefault()) }
            )
            DrawerSortMode.RECENT -> filtered.sortedWith(
                compareByDescending<AppInfo> { it.lastLaunchedAt }
                    .thenBy { it.label.lowercase(Locale.getDefault()) }
            )
        }
    }

    // Categories & Vault gating
    fun selectCategory(category: AppCategory) {
        val state = _uiState.value
        if (category == AppCategory.HIDDEN && state.settings.vaultPin.isNotEmpty() && !state.isVaultUnlocked) {
            _uiState.update { it.copy(isVaultPromptOpen = true) }
            return
        }
        val updated = filterAndSortDrawerApps(
            allApps = state.allApps,
            hiddenPackages = state.hiddenPackages,
            category = category,
            sortMode = state.settings.drawerSortMode
        )
        _uiState.update { it.copy(selectedCategory = category, drawerApps = updated) }
    }

    fun unlockVaultAndShowHidden() {
        val state = _uiState.value
        val updated = filterAndSortDrawerApps(
            allApps = state.allApps,
            hiddenPackages = state.hiddenPackages,
            category = AppCategory.HIDDEN,
            sortMode = state.settings.drawerSortMode
        )
        _uiState.update {
            it.copy(
                isVaultUnlocked = true,
                isVaultPromptOpen = false,
                selectedCategory = AppCategory.HIDDEN,
                drawerApps = updated
            )
        }
        showMessage("Bóveda desbloqueada")
    }

    fun lockVault() {
        val state = _uiState.value
        val fallbackCat = if (state.selectedCategory == AppCategory.HIDDEN) AppCategory.ALL else state.selectedCategory
        val updated = filterAndSortDrawerApps(
            allApps = state.allApps,
            hiddenPackages = state.hiddenPackages,
            category = fallbackCat,
            sortMode = state.settings.drawerSortMode
        )
        _uiState.update {
            it.copy(
                isVaultUnlocked = false,
                selectedCategory = fallbackCat,
                drawerApps = updated
            )
        }
        showMessage("Bóveda bloqueada")
    }

    fun dismissVaultPrompt() {
        _uiState.update { it.copy(isVaultPromptOpen = false, isVaultSetupOpen = false) }
    }

    fun openVaultPinSetup() {
        _uiState.update { it.copy(isVaultSetupOpen = true) }
    }

    fun saveVaultPin(pin: String) {
        updateSettings { it.copy(vaultPin = pin) }
        _uiState.update { it.copy(isVaultSetupOpen = false, isVaultUnlocked = false) }
        showMessage(if (pin.isEmpty()) "Bloqueo de bóveda desactivado" else "PIN de bóveda guardado")
    }

    fun cycleDrawerSortMode() {
        val modes = DrawerSortMode.entries
        val next = modes[(modes.indexOf(_uiState.value.settings.drawerSortMode) + 1) % modes.size]
        updateSettings { it.copy(drawerSortMode = next) }
        showMessage("Orden: ${next.label}")
    }

    fun launchApp(
        app: AppInfo,
        sourceView: android.view.View? = null,
        sourceBounds: android.graphics.Rect? = null
    ) {
        val launched = appsRepo.launchApp(app.packageName, sourceView, sourceBounds)
        if (launched) {
            viewModelScope.launch {
                prefsRepo.recordAppLaunch(app.packageName, System.currentTimeMillis())
            }
            _uiState.update {
                it.copy(
                    isSearchOpen = false,
                    isEdgePanelOpen = false,
                    isFocusSheetOpen = false,
                    openFolderId = null
                )
            }
        } else {
            showMessage("No se pudo abrir ${app.label}")
        }
    }

    fun launchPackageByName(packageName: String) {
        val app = _uiState.value.allApps.firstOrNull { it.packageName == packageName }
        if (app != null) {
            launchApp(app)
        } else {
            appsRepo.launchApp(packageName)
        }
    }

    fun openAppOptions(app: AppInfo) {
        _uiState.update { it.copy(selectedAppForSheet = app) }
    }

    fun closeAppOptions() {
        _uiState.update { it.copy(selectedAppForSheet = null) }
    }

    fun togglePinApp(app: AppInfo) {
        viewModelScope.launch {
            val current = _uiState.value.pinnedPackages.toMutableList()
            val added = if (app.packageName in current) {
                current.remove(app.packageName)
                false
            } else {
                if (current.size >= 12) {
                    showMessage("Máximo 12 apps en Inicio")
                    return@launch
                }
                current.add(app.packageName)
                true
            }
            prefsRepo.savePinnedPackages(current)
            showMessage(if (added) "${app.label} fijada en Inicio" else "${app.label} quitada de Inicio")
        }
    }

    // Expandable Folders CRUD (Feature 3)
    fun openFolder(folderId: String) {
        _uiState.update { it.copy(openFolderId = folderId) }
    }

    fun closeFolder() {
        _uiState.update { it.copy(openFolderId = null) }
    }

    fun createFolder(name: String, initialPackage: String? = null) {
        val cleanName = name.trim().ifEmpty { "Carpeta" }
        viewModelScope.launch {
            val current = _uiState.value.folders
            val seedPkgs = if (initialPackage != null) {
                listOf(initialPackage)
            } else {
                _uiState.value.allApps.take(4).map { it.packageName }
            }
            val newFolder = LauncherFolder(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                packageNames = seedPkgs,
                isExpandedLarge = false
            )
            prefsRepo.saveFolders(current + newFolder)
            showMessage("Carpeta \"$cleanName\" creada")
        }
    }

    fun toggleAppInFolder(folderId: String, packageName: String) {
        viewModelScope.launch {
            val updated = _uiState.value.folders.map { folder ->
                if (folder.id == folderId) {
                    val list = folder.packageNames.toMutableList()
                    if (!list.remove(packageName)) list.add(packageName)
                    folder.copy(packageNames = list)
                } else {
                    folder
                }
            }.filter { it.packageNames.isNotEmpty() }
            prefsRepo.saveFolders(updated)
            showMessage("Carpeta actualizada")
        }
    }

    fun toggleFolderExpandedStyle(folderId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.folders.map { folder ->
                if (folder.id == folderId) folder.copy(isExpandedLarge = !folder.isExpandedLarge) else folder
            }
            prefsRepo.saveFolders(updated)
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val updated = _uiState.value.folders.map { folder ->
                if (folder.id == folderId) folder.copy(name = clean) else folder
            }
            prefsRepo.saveFolders(updated)
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.folders.filterNot { it.id == folderId }
            prefsRepo.saveFolders(updated)
            _uiState.update { it.copy(openFolderId = null) }
            showMessage("Carpeta eliminada")
        }
    }

    // Edge Panel (Feature 2)
    fun openEdgePanel() {
        _uiState.update { it.copy(isEdgePanelOpen = true) }
    }

    fun closeEdgePanel() {
        _uiState.update { it.copy(isEdgePanelOpen = false) }
    }

    // Home Profiles / Routines (Feature 6)
    fun applyHomeProfile(profile: HomeProfile, silent: Boolean = false) {
        updateSettings { current ->
            current.copy(
                activeProfile = profile,
                palettePreset = profile.recommendedPalette,
                wallpaperPreset = profile.recommendedWallpaper,
                themeMode = profile.recommendedTheme,
                homeLayoutMode = profile.recommendedLayout
            )
        }
        if (!silent) {
            showMessage("Rutina activada: ${profile.label}")
        }
    }

    private fun detectScheduledProfile(): HomeProfile {
        val cal = Calendar.getInstance()
        val day = cal.get(Calendar.DAY_OF_WEEK)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val isWeekend = day == Calendar.SATURDAY || day == Calendar.SUNDAY
        return when {
            hour >= 21 || hour < 6 -> HomeProfile.NOCHE
            isWeekend -> HomeProfile.FIN_DE_SEMANA
            hour in 9..17 -> HomeProfile.TRABAJO
            else -> HomeProfile.LIBRE
        }
    }

    fun assignCategory(app: AppInfo, category: AppCategory) {
        viewModelScope.launch {
            prefsRepo.setCategoryOverride(app.packageName, category)
            showMessage("${app.label} → ${category.displayName}")
        }
    }

    fun toggleHideApp(app: AppInfo) {
        viewModelScope.launch {
            val wasHidden = app.packageName in _uiState.value.hiddenPackages
            prefsRepo.toggleHiddenPackage(app.packageName)
            showMessage(if (wasHidden) "${app.label} visible de nuevo" else "${app.label} movida a Ocultas")
        }
    }

    fun assignDoubleTapShortcut(primaryPackage: String, secondaryPackage: String?) {
        viewModelScope.launch {
            prefsRepo.setDoubleTapShortcut(primaryPackage, secondaryPackage)
            val secondaryLabel = _uiState.value.allApps.firstOrNull { it.packageName == secondaryPackage }?.label
            showMessage(
                if (secondaryLabel != null) "Doble toque asignado a $secondaryLabel"
                else "Doble toque eliminado"
            )
        }
    }

    fun openAppInfo(app: AppInfo) {
        closeAppOptions()
        appsRepo.openAppInfo(app.packageName)
    }

    fun requestUninstall(app: AppInfo) {
        closeAppOptions()
        appsRepo.requestUninstall(app.packageName)
    }

    fun openSearch(initialQuery: String = "") {
        _uiState.update {
            it.copy(
                isSearchOpen = true,
                isStudioOpen = false,
                isEdgePanelOpen = false
            )
        }
        if (initialQuery.isNotEmpty()) {
            updateSearchQuery(initialQuery)
        }
    }

    fun closeSearch() {
        _uiState.update {
            it.copy(
                isSearchOpen = false,
                searchQuery = "",
                mathResult = null,
                searchMatchingApps = emptyList(),
                searchMatchingActions = emptyList()
            )
        }
    }

    fun updateSearchQuery(query: String) {
        val visibleApps = _uiState.value.allApps.filter { it.packageName !in _uiState.value.hiddenPackages }
        val (matchingApps, matchingActions, mathRes) = computeSearchResults(query, visibleApps)
        _uiState.update {
            it.copy(
                searchQuery = query,
                mathResult = mathRes,
                searchMatchingApps = matchingApps,
                searchMatchingActions = matchingActions
            )
        }
    }

    private fun computeSearchResults(
        query: String,
        visibleApps: List<AppInfo>
    ): Triple<List<AppInfo>, List<QuickSystemAction>, String?> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return Triple(emptyList(), emptyList(), null)
        val q = trimmed.lowercase(Locale.getDefault())
        val math = MathEvaluator.evaluateOrNull(trimmed)
        val apps = visibleApps.filter { app ->
            app.label.lowercase(Locale.getDefault()).contains(q) ||
                app.category.displayName.lowercase(Locale.getDefault()).contains(q) ||
                app.packageName.lowercase(Locale.ROOT).contains(q)
        }.sortedWith(
            compareByDescending<AppInfo> { it.label.lowercase(Locale.getDefault()).startsWith(q) }
                .thenByDescending { it.launchCount }
                .thenBy { it.label.lowercase(Locale.getDefault()) }
        ).take(12)

        val actions = systemActions.filter { action ->
            action.title.lowercase(Locale.getDefault()).contains(q) ||
                action.subtitle.lowercase(Locale.getDefault()).contains(q) ||
                action.keywords.any { it.contains(q) }
        }
        return Triple(apps, actions, math)
    }

    fun executeSystemAction(actionId: String) {
        when (actionId) {
            "wifi" -> appsRepo.openSystemSettings(Settings.ACTION_WIFI_SETTINGS)
            "bluetooth" -> appsRepo.openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
            "display" -> appsRepo.openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS)
            "sound" -> appsRepo.openSystemSettings(Settings.ACTION_SOUND_SETTINGS)
            "battery" -> appsRepo.openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
            "torch" -> toggleTorch()
            "default_home" -> appsRepo.openDefaultHomeSettings()
            "settings" -> appsRepo.openSystemSettings(Settings.ACTION_SETTINGS)
        }
        if (_uiState.value.isSearchOpen) closeSearch()
        if (_uiState.value.isEdgePanelOpen) closeEdgePanel()
    }

    fun openWebSearch(query: String) {
        if (query.isNotBlank()) {
            appsRepo.openWebSearch(query.trim())
            closeSearch()
        }
    }

    fun openDefaultHomeSettings() {
        appsRepo.openDefaultHomeSettings()
    }

    fun startWidgetHostListening() {
        widgetManager.startListeningSafe()
    }

    fun stopWidgetHostListening() {
        widgetManager.stopListeningSafe()
    }

    fun validatePlacedWidgets() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = _uiState.value.placedWidgets
            if (current.isEmpty()) return@launch
            val valid = widgetManager.pruneOrphanedWidgets(current)
            if (valid.size != current.size) {
                prefsRepo.savePlacedWidgets(valid)
            }
        }
    }

    fun openHomeMenu() {
        _uiState.update {
            it.copy(
                isHomeMenuOpen = true,
                editingWidgetId = null
            )
        }
    }

    fun closeHomeMenu() {
        _uiState.update { it.copy(isHomeMenuOpen = false) }
    }

    fun openWidgetPicker() {
        _uiState.update {
            it.copy(
                isHomeMenuOpen = false,
                isWidgetPickerOpen = true,
                isLoadingWidgets = true
            )
        }
        viewModelScope.launch {
            val groups = widgetManager.loadInstalledProviderGroups()
            _uiState.update {
                it.copy(
                    isLoadingWidgets = false,
                    widgetProviderGroups = groups
                )
            }
        }
    }

    fun closeWidgetPicker() {
        _uiState.update { it.copy(isWidgetPickerOpen = false) }
    }

    fun addPlacedWidget(appWidgetId: Int, providerInfo: AppWidgetProviderInfo) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val provider = providerInfo.provider ?: return
        val colSpan = KromaAppWidgetManager.computeCellSpan(providerInfo.minWidth, maxSpan = 4)
        val rowSpan = KromaAppWidgetManager.computeCellSpan(providerInfo.minHeight, maxSpan = 3)
        viewModelScope.launch {
            val current = _uiState.value.placedWidgets.filterNot { it.appWidgetId == appWidgetId }
            val next = current + PlacedWidget(
                appWidgetId = appWidgetId,
                providerPackage = provider.packageName,
                providerClass = provider.className,
                colSpan = colSpan,
                rowSpan = rowSpan,
                orderIndex = current.size
            )
            prefsRepo.savePlacedWidgets(next)
            _uiState.update { it.copy(isWidgetPickerOpen = false, editingWidgetId = null) }
            showMessage("Widget agregado a la pantalla principal")
        }
    }

    fun removePlacedWidget(appWidgetId: Int) {
        viewModelScope.launch {
            widgetManager.deleteWidgetId(appWidgetId)
            val updated = _uiState.value.placedWidgets
                .filterNot { it.appWidgetId == appWidgetId }
                .mapIndexed { idx, w -> w.copy(orderIndex = idx) }
            prefsRepo.savePlacedWidgets(updated)
            _uiState.update {
                it.copy(editingWidgetId = if (it.editingWidgetId == appWidgetId) null else it.editingWidgetId)
            }
            showMessage("Widget eliminado")
        }
    }

    fun resizePlacedWidget(appWidgetId: Int, colSpan: Int, rowSpan: Int) {
        viewModelScope.launch {
            val updated = _uiState.value.placedWidgets.map { w ->
                if (w.appWidgetId == appWidgetId) {
                    w.copy(colSpan = colSpan.coerceIn(2, 4), rowSpan = rowSpan.coerceIn(1, 3))
                } else {
                    w
                }
            }
            prefsRepo.savePlacedWidgets(updated)
        }
    }

    fun movePlacedWidget(appWidgetId: Int, delta: Int) {
        viewModelScope.launch {
            val current = _uiState.value.placedWidgets.toMutableList()
            val idx = current.indexOfFirst { it.appWidgetId == appWidgetId }
            if (idx == -1) return@launch
            val targetIdx = (idx + delta).coerceIn(0, current.lastIndex)
            if (targetIdx == idx) return@launch
            val item = current.removeAt(idx)
            current.add(targetIdx, item)
            val reindexed = current.mapIndexed { i, w -> w.copy(orderIndex = i) }
            prefsRepo.savePlacedWidgets(reindexed)
        }
    }

    fun setEditingWidget(appWidgetId: Int?) {
        _uiState.update { it.copy(editingWidgetId = appWidgetId) }
    }

    fun openStudio(initialTab: Int = 0) {
        _uiState.update {
            it.copy(
                isStudioOpen = true,
                studioInitialTab = initialTab,
                isHomeMenuOpen = false,
                isWidgetPickerOpen = false,
                isSearchOpen = false,
                isFocusSheetOpen = false,
                isEdgePanelOpen = false,
                editingWidgetId = null
            )
        }
    }

    fun closeStudio() {
        _uiState.update { it.copy(isStudioOpen = false) }
    }

    fun openFocusSheet() {
        _uiState.update {
            it.copy(
                isFocusSheetOpen = true,
                isHomeMenuOpen = false,
                isWidgetPickerOpen = false,
                isSearchOpen = false,
                isStudioOpen = false,
                editingWidgetId = null
            )
        }
    }

    fun closeFocusSheet() {
        _uiState.update { it.copy(isFocusSheetOpen = false) }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            prefsRepo.updateSettings(transform)
        }
    }

    fun setPalette(preset: PalettePreset) = updateSettings { it.copy(palettePreset = preset) }
    fun setThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }
    fun setWallpaper(preset: WallpaperPreset) = updateSettings { current ->
        val syncedPalette = when (preset) {
            WallpaperPreset.TERRACOTA_ART -> PalettePreset.TERRACOTA
            WallpaperPreset.BOSQUE_ART -> PalettePreset.BOSQUE
            WallpaperPreset.COBALTO_ART -> PalettePreset.COBALTO
            WallpaperPreset.DYNAMIC_MESH -> current.palettePreset
            WallpaperPreset.CUSTOM_PHOTO -> PalettePreset.DINAMICO
        }
        current.copy(wallpaperPreset = preset, palettePreset = syncedPalette)
    }
    fun setCustomWallpaperUri(uri: String) = updateSettings {
        it.copy(
            wallpaperPreset = WallpaperPreset.CUSTOM_PHOTO,
            customWallpaperUri = uri,
            palettePreset = PalettePreset.DINAMICO
        )
    }
    fun setGlassStyle(style: GlassStyle) = updateSettings { it.copy(glassStyle = style) }
    fun setHomeLayout(mode: HomeLayoutMode) = updateSettings { it.copy(homeLayoutMode = mode) }
    fun setClockStyle(style: ClockStyle) = updateSettings { it.copy(clockStyle = style) }
    fun setIconShape(shape: IconShapeStyle) = updateSettings { it.copy(iconShapeStyle = shape) }
    fun setIconScale(scale: Float) = updateSettings { it.copy(iconScale = scale.coerceIn(0.85f, 1.2f)) }
    fun setShowHomeLabels(show: Boolean) = updateSettings { it.copy(showHomeLabels = show) }
    fun setThemedIcons(themed: Boolean) = updateSettings { it.copy(themedIcons = themed) }
    fun setCategoryBarPosition(pos: CategoryBarPosition) = updateSettings { it.copy(categoryBarPosition = pos) }
    fun setSwipeDownAction(action: GestureAction) = updateSettings { it.copy(swipeDownAction = action) }
    fun setSwipeUpAction(action: GestureAction) = updateSettings { it.copy(swipeUpAction = action) }
    fun setDoubleTapAction(action: GestureAction) = updateSettings { it.copy(doubleTapAction = action) }
    fun setShowSmartStack(show: Boolean) = updateSettings { it.copy(showSmartStack = show) }
    fun setOneHandedMode(enabled: Boolean) {
        updateSettings { it.copy(oneHandedMode = enabled) }
        showMessage(if (enabled) "Modo Una Mano activado" else "Modo Una Mano desactivado")
    }
    fun setEdgePanelEnabled(enabled: Boolean) = updateSettings { it.copy(edgePanelEnabled = enabled) }
    fun setEdgePanelSide(side: EdgePanelSide) = updateSettings { it.copy(edgePanelSide = side) }
    fun setShowAlphabetIndex(show: Boolean) = updateSettings { it.copy(showAlphabetIndex = show) }
    fun setAutoProfileByTime(enabled: Boolean) = updateSettings { it.copy(autoProfileByTime = enabled) }

    fun triggerGesture(action: GestureAction) {
        when (action) {
            GestureAction.OPEN_SEARCH -> openSearch()
            GestureAction.OPEN_DRAWER -> _navEvents.tryEmit(LauncherNavEvent.NavigateToPage(2))
            GestureAction.OPEN_FOCUS_HUB -> _navEvents.tryEmit(LauncherNavEvent.NavigateToPage(0))
            GestureAction.OPEN_STUDIO -> openStudio()
            GestureAction.TOGGLE_TORCH -> toggleTorch()
            GestureAction.OPEN_SETTINGS -> appsRepo.openSystemSettings(Settings.ACTION_SETTINGS)
        }
    }

    fun toggleTorch() {
        viewModelScope.launch {
            val next = !torchEnabled
            val actual = withContext(Dispatchers.IO) { telemetry.setTorchEnabled(next) }
            torchEnabled = actual
            _uiState.update { it.copy(devicePulse = it.devicePulse.copy(torchOn = actual)) }
            showMessage(if (actual) "Linterna encendida" else if (next) "Flash no disponible en este dispositivo" else "Linterna apagada")
        }
    }

    fun setMediaVolume(percent: Int) {
        _uiState.update { it.copy(devicePulse = it.devicePulse.copy(mediaVolumePercent = percent)) }
        viewModelScope.launch(Dispatchers.IO) {
            telemetry.setMediaVolumePercent(percent)
        }
    }

    fun setFocusDuration(minutes: Int) {
        focusJob?.cancel()
        _uiState.update {
            it.copy(
                focusDurationMinutes = minutes,
                focusRemainingSeconds = minutes * 60,
                focusRunning = false
            )
        }
    }

    fun toggleFocusTimer() {
        if (_uiState.value.focusRunning) {
            focusJob?.cancel()
            _uiState.update { it.copy(focusRunning = false) }
        } else {
            val currentRemaining = _uiState.value.focusRemainingSeconds.let {
                if (it <= 0) _uiState.value.focusDurationMinutes * 60 else it
            }
            _uiState.update { it.copy(focusRunning = true, focusRemainingSeconds = currentRemaining) }
            focusJob?.cancel()
            focusJob = viewModelScope.launch {
                while (_uiState.value.focusRemainingSeconds > 0 && _uiState.value.focusRunning) {
                    delay(1_000L)
                    _uiState.update { state ->
                        val next = (state.focusRemainingSeconds - 1).coerceAtLeast(0)
                        state.copy(
                            focusRemainingSeconds = next,
                            focusRunning = next > 0 && state.focusRunning
                        )
                    }
                }
                if (_uiState.value.focusRemainingSeconds == 0) {
                    showMessage("¡Sesión de enfoque completada!")
                }
            }
        }
    }

    fun resetFocusTimer() {
        focusJob?.cancel()
        _uiState.update {
            it.copy(
                focusRemainingSeconds = it.focusDurationMinutes * 60,
                focusRunning = false
            )
        }
    }

    fun addQuickNote(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val current = _uiState.value.quickNotes
            val note = QuickNote(
                id = UUID.randomUUID().toString(),
                text = clean,
                completed = false,
                colorIndex = current.size % 3
            )
            prefsRepo.saveQuickNotes(listOf(note) + current)
        }
    }

    fun toggleNoteCompleted(noteId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.quickNotes.map {
                if (it.id == noteId) it.copy(completed = !it.completed) else it
            }
            prefsRepo.saveQuickNotes(updated)
        }
    }

    fun deleteQuickNote(noteId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.quickNotes.filterNot { it.id == noteId }
            prefsRepo.saveQuickNotes(updated)
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun showMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    override fun onCleared() {
        super.onCleared()
        if (torchEnabled) {
            telemetry.setTorchEnabled(false)
        }
    }
}
