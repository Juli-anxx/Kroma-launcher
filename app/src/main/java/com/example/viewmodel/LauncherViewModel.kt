package com.example.viewmodel

import android.app.Application
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.DeviceTelemetryHelper
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.LocalDeviceQueries
import com.example.data.MathEvaluator
import com.example.data.MediaPlaybackBridge
import com.example.service.KromaAccessibilityService
import com.example.data.PersistedLauncherData
import com.example.data.RawInstalledApp
import com.example.data.SmartFolderNamer
import com.example.data.TimeOfDayIntelligence
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.model.AppMaterialStyle
import com.example.model.AppNotificationBadge
import com.example.model.CategoryBarPosition
import com.example.model.ClockStyle
import com.example.model.ContactSearchResult
import com.example.model.CustomIconOverride
import com.example.model.DevicePulse
import com.example.model.DrawerSortMode
import com.example.model.DrawerSurfaceStyle
import com.example.model.EdgePanelSide
import com.example.model.GestureAction
import com.example.model.GlassStyle
import com.example.model.HomeLayoutMode
import com.example.model.HomeProfile
import com.example.model.IconShapeStyle
import com.example.model.InstalledIconPack
import com.example.model.LauncherFolder
import com.example.model.LauncherSettings
import com.example.model.MediaIslandState
import com.example.model.PalettePreset
import com.example.model.PlacedWidget
import com.example.model.QuickNote
import com.example.model.QuickSystemAction
import com.example.model.SearchBarPosition
import com.example.model.SearchPillIntensity
import com.example.model.ThemeMode
import com.example.model.UpcomingCalendarEvent
import com.example.model.WallpaperPreset
import com.example.model.WidgetProviderGroup
import com.example.model.WidgetStack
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
    val edgePanelApps: List<AppInfo> = emptyList(),
    val edgePanelPackages: List<String> = emptyList(),
    val clipboardHistory: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val customIconOverrides: Map<String, CustomIconOverride> = emptyMap(),
    val doubleTapShortcuts: Map<String, String> = emptyMap(),
    val folders: List<LauncherFolder> = emptyList(),
    val openFolderId: String? = null,
    val selectedCategory: AppCategory = AppCategory.ALL,
    val availableCategories: List<AppCategory> = listOf(AppCategory.ALL),
    val drawerApps: List<AppInfo> = emptyList(),
    val suggestedApps: List<AppInfo> = emptyList(),
    val suggestedHeaderLabel: String = "",
    val drawerQuery: String = "",
    val searchQuery: String = "",
    val mathResult: String? = null,
    val searchMatchingApps: List<AppInfo> = emptyList(),
    val searchMatchingContacts: List<ContactSearchResult> = emptyList(),
    val searchMatchingActions: List<QuickSystemAction> = emptyList(),
    val recentApps: List<AppInfo> = emptyList(),
    val devicePulse: DevicePulse = DevicePulse(),
    val mediaState: MediaIslandState = MediaIslandState(),
    val upcomingEvent: UpcomingCalendarEvent? = null,
    val quickNotes: List<QuickNote> = emptyList(),
    val focusDurationMinutes: Int = 25,
    val focusRemainingSeconds: Int = 25 * 60,
    val focusRunning: Boolean = false,
    val selectedAppForSheet: AppInfo? = null,
    val isSearchOpen: Boolean = false,
    val searchOpenedFromBottom: Boolean = false,
    val isStudioOpen: Boolean = false,
    val studioInitialTab: Int = 0,
    val isHomeMenuOpen: Boolean = false,
    val isOverviewOpen: Boolean = false,
    val isWidgetPickerOpen: Boolean = false,
    val pendingTargetStackId: String? = null,
    val isLoadingWidgets: Boolean = false,
    val widgetProviderGroups: List<WidgetProviderGroup> = emptyList(),
    val placedWidgets: List<PlacedWidget> = emptyList(),
    val widgetStacks: List<WidgetStack> = emptyList(),
    val visibleWidgetStacks: List<WidgetStack> = emptyList(),
    val editingStackId: String? = null,
    val isFocusSheetOpen: Boolean = false,
    val isEdgePanelOpen: Boolean = false,
    val isVaultUnlocked: Boolean = false,
    val isVaultPromptOpen: Boolean = false,
    val isVaultSetupOpen: Boolean = false,
    val installedIconPacks: List<InstalledIconPack> = emptyList(),
    val hasContactsPermission: Boolean = false,
    val hasCalendarPermission: Boolean = false,
    val statusMessage: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = LauncherPreferencesRepository(application)
    private val appsRepo = InstalledAppsRepository(application)
    private val telemetry = DeviceTelemetryHelper(application)
    private val mediaBridge = MediaPlaybackBridge(application)
    val widgetManager = KromaAppWidgetManager(application)

    private val rawAppsFlow = MutableStateFlow<List<RawInstalledApp>>(emptyList())

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    // Decoupled high-frequency flows so 120Hz Home/Drawer grids skip full-tree recompositions
    private val _notificationBadges = MutableStateFlow<Map<String, AppNotificationBadge>>(emptyMap())
    val notificationBadges: StateFlow<Map<String, AppNotificationBadge>> = _notificationBadges.asStateFlow()

    private val _devicePulse = MutableStateFlow(DevicePulse())
    val devicePulse: StateFlow<DevicePulse> = _devicePulse.asStateFlow()

    private val _navEvents = MutableSharedFlow<LauncherNavEvent>(extraBufferCapacity = 4)
    val navEvents: SharedFlow<LauncherNavEvent> = _navEvents.asSharedFlow()

    private var refreshJob: Job? = null
    private var focusJob: Job? = null
    private var contactSearchJob: Job? = null
    private var torchEnabled = false
    private var loadedIconPackPackage: String? = null
    private var loadedIconShapeKey: String = IconShapeStyle.SQUIRCLE.name
    private var loadedCustomIconsKey: String = ""
    private var hasInitializedIconConfig = false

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
        refreshInstalledIconPacks()
        observeCombinedState()
        observeMediaAndSystemServices()
        refreshSystemBindings()
        startTelemetryTicker()
    }

    private fun observeMediaAndSystemServices() {
        viewModelScope.launch {
            mediaBridge.mediaState.collect { media ->
                _uiState.update { it.copy(mediaState = media) }
            }
        }
    }

    fun startMediaListening() = mediaBridge.startListening()
    fun stopMediaListening() = mediaBridge.stopListening()
    fun toggleMediaPlayPause() = mediaBridge.togglePlayPause()
    fun skipMediaNext() = mediaBridge.skipNext()
    fun skipMediaPrevious() = mediaBridge.skipPrevious()

    fun refreshSystemBindings() {
        mediaBridge.refreshAudioState()
        val app = getApplication<Application>()
        val contactsGranted = LocalDeviceQueries.hasContactsPermission(app)
        val calendarGranted = LocalDeviceQueries.hasCalendarPermission(app)
        _uiState.update {
            it.copy(
                hasContactsPermission = contactsGranted,
                hasCalendarPermission = calendarGranted
            )
        }
        refreshUpcomingCalendarEvent()
        refreshClipboard()
    }

    fun onPermissionsUpdated() {
        refreshSystemBindings()
        val q = _uiState.value.searchQuery
        if (q.trim().length >= 2) {
            triggerContactsSearch(q)
        }
    }

    fun refreshUpcomingCalendarEvent() {
        viewModelScope.launch(Dispatchers.IO) {
            val event = LocalDeviceQueries.queryNextUpcomingEvent(getApplication())
            _uiState.update { it.copy(upcomingEvent = event) }
        }
    }

    fun refreshClipboard() {
        val clip = LocalDeviceQueries.readPrimaryClipboardText(getApplication()) ?: return
        _uiState.update { current ->
            val updated = (listOf(clip) + current.clipboardHistory.filterNot { it == clip }).take(6)
            current.copy(clipboardHistory = updated)
        }
    }

    fun copyClipToClipboard(text: String) {
        LocalDeviceQueries.copyToClipboard(getApplication(), text)
        showMessage("Copiado al portapapeles")
    }

    fun openActiveMediaApp() {
        val current = _uiState.value
        val targetPkg = current.mediaState.sourcePackage
            ?: current.allApps.firstOrNull { app ->
                val p = app.packageName.lowercase(Locale.ROOT)
                val l = app.label.lowercase(Locale.ROOT)
                p.contains("bitchord") || l.contains("bitchord") ||
                    p.contains("spotify") || p.contains("music") || p.contains("audio") ||
                    p.contains("youtube.music") || app.category == AppCategory.MEDIA
            }?.packageName
        if (!targetPkg.isNullOrBlank()) {
            appsRepo.launchApp(targetPkg)
        }
    }

    fun openCalendarApp() = appsRepo.openCalendarApp()
    fun callNumber(phoneNumber: String) = appsRepo.openDialer(phoneNumber)
    fun messageNumber(phoneNumber: String) = appsRepo.openSmsComposer(phoneNumber)

    fun startQuickTimerMinutes(minutes: Int) {
        setFocusDuration(minutes)
        toggleFocusTimer()
        showMessage("Temporizador de $minutes min iniciado")
    }

    private fun observeCombinedState() {
        viewModelScope.launch {
            combine(
                rawAppsFlow,
                prefsRepo.launcherDataFlow
            ) { rawApps, persisted ->
                projectState(
                    rawApps = rawApps,
                    persisted = persisted,
                    requestedCategory = _uiState.value.selectedCategory,
                    query = _uiState.value.searchQuery
                )
            }
                .flowOn(Dispatchers.Default)
                .collect { projected ->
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
                            edgePanelApps = projected.edgePanelApps,
                            edgePanelPackages = projected.edgePanelPackages,
                            hiddenPackages = projected.hiddenPackages,
                            customIconOverrides = projected.customIconOverrides,
                            doubleTapShortcuts = projected.doubleTapShortcuts,
                            folders = projected.folders,
                            selectedCategory = projected.selectedCategory,
                            availableCategories = projected.availableCategories,
                            drawerApps = filteredDrawer,
                            suggestedApps = projected.suggestedApps,
                            suggestedHeaderLabel = projected.suggestedHeaderLabel,
                            recentApps = projected.recentApps,
                            searchMatchingApps = projected.searchMatchingApps,
                            searchMatchingActions = projected.searchMatchingActions,
                            mathResult = projected.mathResult,
                            quickNotes = projected.quickNotes,
                            placedWidgets = projected.placedWidgets,
                            widgetStacks = projected.widgetStacks,
                            visibleWidgetStacks = projected.visibleWidgetStacks
                        )
                    }

                    if (projected.hadOrphanedWidgets) {
                        prefsRepo.saveWidgetStacks(projected.widgetStacks)
                    }

                    val targetPack = projected.settings.iconPackPackage
                    val targetShape = projected.settings.iconShapeStyle.name
                    val customKey = projected.customIconOverrides.entries
                        .sortedBy { it.key }
                        .joinToString("|") { "${it.key}=${it.value.sourceType}:${it.value.packPackage}:${it.value.value}" }

                    if (!hasInitializedIconConfig ||
                        targetPack != loadedIconPackPackage ||
                        targetShape != loadedIconShapeKey ||
                        customKey != loadedCustomIconsKey
                    ) {
                        val packOrShapeChanged = hasInitializedIconConfig &&
                            (targetPack != loadedIconPackPackage || targetShape != loadedIconShapeKey)
                        hasInitializedIconConfig = true
                        loadedIconPackPackage = targetPack
                        loadedIconShapeKey = targetShape
                        loadedCustomIconsKey = customKey
                        if (packOrShapeChanged) {
                            appsRepo.invalidateAllIcons()
                        }
                        refreshInstalledApps(
                            iconPackPackage = targetPack,
                            shapeKey = targetShape,
                            customIconOverrides = projected.customIconOverrides
                        )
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
                _devicePulse.value = pulse
                refreshUpcomingCalendarEvent()
                delay(15_000L)
            }
        }
    }

    fun refreshInstalledApps(
        iconPackPackage: String? = loadedIconPackPackage,
        shapeKey: String = loadedIconShapeKey,
        customIconOverrides: Map<String, CustomIconOverride> = _uiState.value.customIconOverrides
    ) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val loaded = appsRepo.loadRawInstalledApps(
                iconPackPackage = iconPackPackage,
                shapeKey = shapeKey,
                customIconOverrides = customIconOverrides
            )
            rawAppsFlow.value = loaded
        }
    }

    fun refreshInstalledIconPacks() {
        viewModelScope.launch {
            val packs = appsRepo.discoverInstalledIconPacks()
            _uiState.update { it.copy(installedIconPacks = packs) }
        }
    }

    fun onPackageChanged(packageName: String?) {
        if (!packageName.isNullOrBlank()) {
            appsRepo.invalidatePackage(packageName)
            if (packageName == loadedIconPackPackage) {
                appsRepo.invalidateAllIcons()
            }
        } else {
            appsRepo.invalidateAllIcons()
        }
        refreshInstalledApps()
        refreshInstalledIconPacks()
    }

    private data class ProjectedData(
        val settings: LauncherSettings,
        val allApps: List<AppInfo>,
        val dockApps: List<AppInfo>,
        val homeApps: List<AppInfo>,
        val pinnedPackages: List<String>,
        val edgePanelApps: List<AppInfo>,
        val edgePanelPackages: List<String>,
        val hiddenPackages: Set<String>,
        val customIconOverrides: Map<String, CustomIconOverride>,
        val doubleTapShortcuts: Map<String, String>,
        val folders: List<LauncherFolder>,
        val selectedCategory: AppCategory,
        val availableCategories: List<AppCategory>,
        val drawerApps: List<AppInfo>,
        val suggestedApps: List<AppInfo>,
        val suggestedHeaderLabel: String,
        val recentApps: List<AppInfo>,
        val searchMatchingApps: List<AppInfo>,
        val searchMatchingActions: List<QuickSystemAction>,
        val mathResult: String?,
        val quickNotes: List<QuickNote>,
        val placedWidgets: List<PlacedWidget>,
        val widgetStacks: List<WidgetStack>,
        val visibleWidgetStacks: List<WidgetStack>,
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
                monochromeIcon = raw.monochromeIcon,
                isSystemApp = raw.isSystemApp,
                launchCount = persisted.launchCounts[raw.packageName] ?: 0,
                lastLaunchedAt = persisted.lastLaunched[raw.packageName] ?: 0L,
                notificationCount = 0
            )
        }

        val appByPkg = apps.associateBy { it.packageName }
        val activeProfile = persisted.settings.activeProfile

        val baseDefaultPins = if (persisted.pinnedPackages.isNotEmpty()) {
            persisted.pinnedPackages.filter { it in appByPkg }
        } else {
            selectSmartDefaultHomeApps(apps).map { it.packageName }
        }

        val modeSavedPins = persisted.profilePinnedPackages[activeProfile]
            ?.filter { it in appByPkg }
            .orEmpty()

        val effectivePins = when {
            modeSavedPins.isNotEmpty() -> modeSavedPins
            activeProfile == HomeProfile.LIBRE -> baseDefaultPins
            else -> selectModeTailoredHomeApps(apps, baseDefaultPins, activeProfile).map { it.packageName }
        }

        val pinnedResolved = effectivePins.mapNotNull { appByPkg[it] }
        val dockApps = (baseDefaultPins.mapNotNull { appByPkg[it] }.take(4))
            .ifEmpty { pinnedResolved.take(4) }
        val dockSet = dockApps.map { it.packageName }.toSet()
        val homeApps = pinnedResolved.filter { it.packageName !in dockSet }.take(8)

        val effectiveEdgePkgs = if (persisted.edgePanelPackages.isNotEmpty()) {
            persisted.edgePanelPackages.filter { it in appByPkg }
        } else {
            apps.filter { it.packageName !in persisted.hiddenPackages }
                .sortedByDescending { it.launchCount }
                .take(6)
                .map { it.packageName }
        }
        val edgeApps = effectiveEdgePkgs.mapNotNull { appByPkg[it] }

        // Only user-created folders appear on Home (no unrequested junk folder on first launch)
        val effectiveFolders = persisted.folders.map { folder ->
            val validPkgs = folder.packageNames.filter { it in appByPkg }
            val resolvedName = if (folder.isAutoNamed && validPkgs.isNotEmpty()) {
                SmartFolderNamer.suggestName(validPkgs.mapNotNull { appByPkg[it] })
            } else {
                folder.name
            }
            folder.copy(name = resolvedName, packageNames = validPkgs)
        }.filter { it.packageNames.isNotEmpty() }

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

        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeBucket = TimeOfDayIntelligence.bucketForHour(currentHour)
        val suggested = TimeOfDayIntelligence.suggestAppsForHour(
            apps = visibleApps,
            hourlyLaunchCounts = persisted.hourlyLaunchCounts,
            hourOfDay = currentHour,
            limit = 4
        )
        val suggestedLabel = TimeOfDayIntelligence.bucketLabel(timeBucket)

        val recent = visibleApps
            .filter { it.lastLaunchedAt > 0L || it.launchCount > 0 }
            .sortedWith(compareByDescending<AppInfo> { it.lastLaunchedAt }.thenByDescending { it.launchCount })
            .take(6)
            .ifEmpty { homeApps.take(6) }

        val (matchingApps, matchingActions, mathRes) = computeSearchResults(query, visibleApps)

        // Prune orphaned widget IDs across all stacks
        var hadOrphans = false
        val prunedStacks = persisted.widgetStacks.mapNotNull { stack ->
            val validWidgets = widgetManager.pruneOrphanedWidgets(stack.widgets)
            if (validWidgets.size != stack.widgets.size) hadOrphans = true
            if (validWidgets.isEmpty()) {
                null
            } else {
                stack.copy(
                    widgets = validWidgets,
                    activeIndex = stack.activeIndex.coerceIn(0, validWidgets.lastIndex)
                )
            }
        }
        val visibleStacks = prunedStacks.filter { stack ->
            stack.profileScope == null || stack.profileScope == activeProfile
        }

        return ProjectedData(
            settings = persisted.settings,
            allApps = apps,
            dockApps = dockApps,
            homeApps = homeApps,
            pinnedPackages = effectivePins,
            edgePanelApps = edgeApps,
            edgePanelPackages = effectiveEdgePkgs,
            hiddenPackages = persisted.hiddenPackages,
            customIconOverrides = persisted.customIconOverrides,
            doubleTapShortcuts = persisted.doubleTapShortcuts,
            folders = effectiveFolders,
            selectedCategory = currentCat,
            availableCategories = availableCats,
            drawerApps = drawerList,
            suggestedApps = suggested,
            suggestedHeaderLabel = suggestedLabel,
            recentApps = recent,
            searchMatchingApps = matchingApps,
            searchMatchingActions = matchingActions,
            mathResult = mathRes,
            quickNotes = persisted.quickNotes,
            placedWidgets = prunedStacks.flatMap { it.widgets },
            widgetStacks = prunedStacks,
            visibleWidgetStacks = visibleStacks,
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

    private fun selectModeTailoredHomeApps(
        apps: List<AppInfo>,
        basePins: List<String>,
        profile: HomeProfile
    ): List<AppInfo> {
        val appByPkg = apps.associateBy { it.packageName }
        val dock = basePins.take(4).mapNotNull { appByPkg[it] }
        val dockPkgs = dock.map { it.packageName }.toSet()
        val preferredCategories = when (profile) {
            HomeProfile.TRABAJO -> setOf(AppCategory.PRODUCTIVITY, AppCategory.FINANCE, AppCategory.COMMUNICATION, AppCategory.UTILITIES)
            HomeProfile.NOCHE -> setOf(AppCategory.MEDIA, AppCategory.COMMUNICATION, AppCategory.UTILITIES)
            HomeProfile.FIN_DE_SEMANA -> setOf(AppCategory.MEDIA, AppCategory.GAMES, AppCategory.COMMUNICATION)
            HomeProfile.LIBRE -> AppCategory.assignableCategories.toSet()
        }
        val candidates = apps
            .filter { it.packageName !in dockPkgs && it.category in preferredCategories }
            .sortedByDescending { it.launchCount }
            .take(8)
        val fallback = apps.filter { it.packageName !in dockPkgs && it !in candidates }
            .take((8 - candidates.size).coerceAtLeast(0))
        return dock + candidates + fallback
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
            val activeProfile = _uiState.value.settings.activeProfile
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
            prefsRepo.saveProfilePinnedPackages(activeProfile, current)
            showMessage(
                if (added) "${app.label} fijada en ${activeProfile.label}"
                else "${app.label} quitada de ${activeProfile.label}"
            )
        }
    }

    /**
     * Pins an app directly from the App Drawer onto the Home screen without duplicates
     * and smoothly returns to the Home screen.
     */
    fun addAppFromDrawerToHome(app: AppInfo) {
        viewModelScope.launch {
            val activeProfile = _uiState.value.settings.activeProfile
            val current = _uiState.value.pinnedPackages.toMutableList()
            if (app.packageName in current) {
                showMessage("${app.label} ya está en la pantalla principal")
                _navEvents.tryEmit(LauncherNavEvent.NavigateToPage(1))
                return@launch
            }
            if (current.size >= 12) {
                showMessage("Máximo 12 apps en Inicio")
                return@launch
            }
            current.add(app.packageName)
            prefsRepo.saveProfilePinnedPackages(activeProfile, current)
            _navEvents.tryEmit(LauncherNavEvent.NavigateToPage(1))
            showMessage("${app.label} añadida a Inicio")
        }
    }

    // Per-app Custom Icons (Gallery Photo Picker or installed Icon Pack)
    suspend fun browsePackIcons(packPackage: String, query: String): List<Pair<String, ImageBitmap>> =
        appsRepo.browsePackIcons(packPackage, query)

    fun setCustomGalleryIcon(packageName: String, uri: Uri) {
        viewModelScope.launch {
            val savedPath = appsRepo.saveCustomIconFromGallery(packageName, uri)
            if (savedPath != null) {
                appsRepo.invalidatePackage(packageName)
                prefsRepo.setCustomIconOverride(
                    packageName,
                    CustomIconOverride(sourceType = "FILE", value = savedPath)
                )
                showMessage("Icono personalizado aplicado")
            } else {
                showMessage("No se pudo cargar la imagen")
            }
        }
    }

    fun setCustomPackIcon(packageName: String, packPackage: String, drawableName: String) {
        viewModelScope.launch {
            appsRepo.invalidatePackage(packageName)
            prefsRepo.setCustomIconOverride(
                packageName,
                CustomIconOverride(sourceType = "PACK", value = drawableName, packPackage = packPackage)
            )
            showMessage("Icono del pack aplicado")
        }
    }

    fun resetCustomIcon(packageName: String) {
        viewModelScope.launch {
            appsRepo.invalidatePackage(packageName)
            prefsRepo.setCustomIconOverride(packageName, null)
            showMessage("Icono original restaurado")
        }
    }

    // Smart Self-Naming Folders CRUD
    fun openFolder(folderId: String) {
        _uiState.update { it.copy(openFolderId = folderId) }
    }

    fun closeFolder() {
        _uiState.update { it.copy(openFolderId = null) }
    }

    fun createFolder(name: String, initialPackage: String? = null) {
        viewModelScope.launch {
            val current = _uiState.value.folders
            val allAppsByPkg = _uiState.value.allApps.associateBy { it.packageName }
            val seedPkgs = if (initialPackage != null) {
                listOf(initialPackage)
            } else {
                _uiState.value.allApps.take(4).map { it.packageName }
            }
            val seedApps = seedPkgs.mapNotNull { allAppsByPkg[it] }
            val manualName = name.trim()
            val isAuto = manualName.isEmpty()
            val finalName = if (isAuto) SmartFolderNamer.suggestName(seedApps) else manualName
            val newFolder = LauncherFolder(
                id = UUID.randomUUID().toString(),
                name = finalName,
                packageNames = seedPkgs,
                isExpandedLarge = false,
                isAutoNamed = isAuto
            )
            prefsRepo.saveFolders(current + newFolder)
            showMessage("Carpeta \"$finalName\" creada")
        }
    }

    fun toggleAppInFolder(folderId: String, packageName: String) {
        viewModelScope.launch {
            val allAppsByPkg = _uiState.value.allApps.associateBy { it.packageName }
            val updated = _uiState.value.folders.map { folder ->
                if (folder.id == folderId) {
                    val list = folder.packageNames.toMutableList()
                    if (!list.remove(packageName)) list.add(packageName)
                    val nextName = if (folder.isAutoNamed && list.isNotEmpty()) {
                        SmartFolderNamer.suggestName(list.mapNotNull { allAppsByPkg[it] })
                    } else {
                        folder.name
                    }
                    folder.copy(name = nextName, packageNames = list)
                } else {
                    folder
                }
            }.filter { it.packageNames.isNotEmpty() }
            prefsRepo.saveFolders(updated)
            if (updated.none { it.id == _uiState.value.openFolderId }) {
                _uiState.update { it.copy(openFolderId = null) }
            }
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val updated = _uiState.value.folders.map { folder ->
                if (folder.id == folderId) folder.copy(name = clean, isAutoNamed = false) else folder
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

    // Edge Panel (One UI-inspired)
    fun openEdgePanel() {
        refreshClipboard()
        _uiState.update { it.copy(isEdgePanelOpen = true) }
    }

    fun closeEdgePanel() {
        _uiState.update { it.copy(isEdgePanelOpen = false) }
    }

    fun toggleEdgePanelApp(packageName: String) {
        viewModelScope.launch {
            val current = _uiState.value.edgePanelPackages.toMutableList()
            if (!current.remove(packageName)) {
                if (current.size >= 8) {
                    showMessage("Máximo 8 apps en el panel lateral")
                    return@launch
                }
                current.add(packageName)
            }
            prefsRepo.saveEdgePanelPackages(current)
        }
    }

    // Modes: Casa / Trabajo / Noche (manual, dock swipe, overview, or scheduled)
    fun openOverview() {
        _uiState.update {
            it.copy(
                isOverviewOpen = true,
                isHomeMenuOpen = false,
                editingStackId = null
            )
        }
    }

    fun closeOverview() {
        _uiState.update { it.copy(isOverviewOpen = false) }
    }

    fun applyHomeProfile(profile: HomeProfile, silent: Boolean = false) {
        updateSettings { current ->
            current.copy(
                activeProfile = profile,
                palettePreset = profile.recommendedPalette,
                wallpaperPreset = profile.recommendedWallpaper,
                themeMode = profile.recommendedTheme
            )
        }
        if (!silent) {
            showMessage("Modo ${profile.label} activado")
        }
    }

    fun cycleHomeProfile(delta: Int = 1) {
        val modes = HomeProfile.primaryModes
        val currentIdx = modes.indexOf(_uiState.value.settings.activeProfile).coerceAtLeast(0)
        val nextIdx = (currentIdx + delta + modes.size) % modes.size
        applyHomeProfile(modes[nextIdx])
    }

    private fun detectScheduledProfile(): HomeProfile {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return when {
            hour >= 21 || hour < 6 -> HomeProfile.NOCHE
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

    // Universal Search (Apps + Real Contacts + Quick Commands + Math + System Settings)
    fun openSearch(initialQuery: String = "", fromBottom: Boolean = false) {
        _uiState.update {
            it.copy(
                isSearchOpen = true,
                searchOpenedFromBottom = fromBottom,
                isStudioOpen = false,
                isEdgePanelOpen = false
            )
        }
        if (initialQuery.isNotEmpty()) {
            updateSearchQuery(initialQuery)
        }
    }

    fun closeSearch() {
        contactSearchJob?.cancel()
        _uiState.update {
            it.copy(
                isSearchOpen = false,
                searchOpenedFromBottom = false,
                searchQuery = "",
                mathResult = null,
                searchMatchingApps = emptyList(),
                searchMatchingContacts = emptyList(),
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
        triggerContactsSearch(query)
    }

    private fun triggerContactsSearch(query: String) {
        contactSearchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.update { it.copy(searchMatchingContacts = emptyList()) }
            return
        }
        contactSearchJob = viewModelScope.launch(Dispatchers.IO) {
            val contacts = LocalDeviceQueries.searchContacts(getApplication(), query, limit = 5)
            _uiState.update { it.copy(searchMatchingContacts = contacts) }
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

    // Stackable Widgets Host & Persistence
    fun startWidgetHostListening() = widgetManager.startListeningSafe()
    fun stopWidgetHostListening() = widgetManager.stopListeningSafe()

    fun validatePlacedWidgets() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentStacks = _uiState.value.widgetStacks
            if (currentStacks.isEmpty()) return@launch
            var changed = false
            val validStacks = currentStacks.mapNotNull { stack ->
                val validWidgets = widgetManager.pruneOrphanedWidgets(stack.widgets)
                if (validWidgets.size != stack.widgets.size) changed = true
                if (validWidgets.isEmpty()) null
                else stack.copy(
                    widgets = validWidgets,
                    activeIndex = stack.activeIndex.coerceIn(0, validWidgets.lastIndex)
                )
            }
            if (changed) {
                prefsRepo.saveWidgetStacks(validStacks)
            }
        }
    }

    fun openHomeMenu() {
        _uiState.update {
            it.copy(
                isHomeMenuOpen = true,
                editingStackId = null
            )
        }
    }

    fun closeHomeMenu() {
        _uiState.update { it.copy(isHomeMenuOpen = false) }
    }

    fun openWidgetPicker(targetStackId: String? = null) {
        _uiState.update {
            it.copy(
                isHomeMenuOpen = false,
                isOverviewOpen = false,
                isWidgetPickerOpen = true,
                pendingTargetStackId = targetStackId,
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
        _uiState.update {
            it.copy(
                isWidgetPickerOpen = false,
                pendingTargetStackId = null
            )
        }
    }

    fun addPlacedWidget(appWidgetId: Int, providerInfo: AppWidgetProviderInfo) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val provider = providerInfo.provider ?: return
        val colSpan = KromaAppWidgetManager.computeCellSpan(providerInfo.minWidth, maxSpan = 4)
        val rowSpan = KromaAppWidgetManager.computeCellSpan(providerInfo.minHeight, maxSpan = 3)
        val targetStackId = _uiState.value.pendingTargetStackId

        viewModelScope.launch {
            val currentStacks = _uiState.value.widgetStacks
            val newWidget = PlacedWidget(
                appWidgetId = appWidgetId,
                providerPackage = provider.packageName,
                providerClass = provider.className,
                colSpan = colSpan,
                rowSpan = rowSpan,
                orderIndex = 0
            )
            val updatedStacks = if (targetStackId != null && currentStacks.any { it.id == targetStackId }) {
                currentStacks.map { stack ->
                    if (stack.id == targetStackId) {
                        val nextWidgets = stack.widgets.filterNot { it.appWidgetId == appWidgetId } +
                            newWidget.copy(orderIndex = stack.widgets.size)
                        stack.copy(
                            widgets = nextWidgets,
                            activeIndex = nextWidgets.lastIndex
                        )
                    } else {
                        stack
                    }
                }
            } else {
                currentStacks + WidgetStack(
                    id = "stack_${UUID.randomUUID().toString().take(8)}",
                    widgets = listOf(newWidget),
                    activeIndex = 0,
                    colSpan = colSpan,
                    rowSpan = rowSpan,
                    orderIndex = currentStacks.size,
                    profileScope = null
                )
            }
            prefsRepo.saveWidgetStacks(updatedStacks)
            _uiState.update {
                it.copy(
                    isWidgetPickerOpen = false,
                    pendingTargetStackId = null,
                    editingStackId = null
                )
            }
            showMessage(
                if (targetStackId != null) "Widget añadido a la pila"
                else "Widget agregado a la pantalla principal"
            )
        }
    }

    fun selectStackWidgetIndex(stackId: String, index: Int) {
        viewModelScope.launch {
            val updated = _uiState.value.widgetStacks.map { stack ->
                if (stack.id == stackId && stack.widgets.isNotEmpty()) {
                    stack.copy(activeIndex = index.coerceIn(0, stack.widgets.lastIndex))
                } else {
                    stack
                }
            }
            prefsRepo.saveWidgetStacks(updated)
        }
    }

    fun reorderWidgetInStack(stackId: String, fromIndex: Int, delta: Int) {
        viewModelScope.launch {
            val updated = _uiState.value.widgetStacks.map { stack ->
                if (stack.id == stackId && stack.widgets.size > 1) {
                    val list = stack.widgets.toMutableList()
                    val safeFrom = fromIndex.coerceIn(0, list.lastIndex)
                    val target = (safeFrom + delta).coerceIn(0, list.lastIndex)
                    if (safeFrom == target) return@map stack
                    val moved = list.removeAt(safeFrom)
                    list.add(target, moved)
                    stack.copy(
                        widgets = list.mapIndexed { idx, w -> w.copy(orderIndex = idx) },
                        activeIndex = target
                    )
                } else {
                    stack
                }
            }
            prefsRepo.saveWidgetStacks(updated)
        }
    }

    fun resizeWidgetStack(stackId: String, colSpan: Int, rowSpan: Int) {
        viewModelScope.launch {
            val updated = _uiState.value.widgetStacks.map { stack ->
                if (stack.id == stackId) {
                    stack.copy(
                        colSpan = colSpan.coerceIn(2, 4),
                        rowSpan = rowSpan.coerceIn(1, 3)
                    )
                } else {
                    stack
                }
            }
            prefsRepo.saveWidgetStacks(updated)
        }
    }

    fun toggleStackProfileScope(stackId: String) {
        val activeProfile = _uiState.value.settings.activeProfile
        viewModelScope.launch {
            var scopedToProfile = false
            val updated = _uiState.value.widgetStacks.map { stack ->
                if (stack.id == stackId) {
                    val nextScope = if (stack.profileScope == null) activeProfile else null
                    scopedToProfile = nextScope != null
                    stack.copy(profileScope = nextScope)
                } else {
                    stack
                }
            }
            prefsRepo.saveWidgetStacks(updated)
            showMessage(
                if (scopedToProfile) "Pila visible solo en ${activeProfile.label}"
                else "Pila visible en todos los modos"
            )
        }
    }

    fun removeWidgetFromStack(stackId: String, appWidgetId: Int) {
        viewModelScope.launch {
            widgetManager.deleteWidgetId(appWidgetId)
            val updated = _uiState.value.widgetStacks.mapNotNull { stack ->
                if (stack.id != stackId) {
                    stack
                } else {
                    val remaining = stack.widgets
                        .filterNot { it.appWidgetId == appWidgetId }
                        .mapIndexed { idx, w -> w.copy(orderIndex = idx) }
                    if (remaining.isEmpty()) null
                    else stack.copy(
                        widgets = remaining,
                        activeIndex = stack.activeIndex.coerceIn(0, remaining.lastIndex)
                    )
                }
            }.mapIndexed { idx, s -> s.copy(orderIndex = idx) }
            prefsRepo.saveWidgetStacks(updated)
            _uiState.update { current ->
                current.copy(
                    editingStackId = if (updated.none { it.id == current.editingStackId }) null else current.editingStackId
                )
            }
            showMessage("Widget eliminado")
        }
    }

    fun setEditingStack(stackId: String?) {
        _uiState.update { it.copy(editingStackId = stackId) }
    }

    // Full JSON Backup & Restore via Android SAF
    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = prefsRepo.exportBackupJson()
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: error("Stream unavailable")
                }
            }
            showMessage(
                if (result.isSuccess) "Copia de seguridad guardada"
                else "No se pudo guardar la copia"
            )
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    }.orEmpty()
                    if (raw.isBlank()) false else prefsRepo.importBackupJson(raw)
                }.getOrDefault(false)
            }
            if (ok) {
                appsRepo.invalidateAllIcons()
                refreshInstalledApps()
                showMessage("Copia de seguridad restaurada")
            } else {
                showMessage("Archivo de copia no válido")
            }
        }
    }

    fun openStudio(initialTab: Int = 0) {
        _uiState.update {
            it.copy(
                isStudioOpen = true,
                studioInitialTab = initialTab,
                isHomeMenuOpen = false,
                isOverviewOpen = false,
                isWidgetPickerOpen = false,
                isSearchOpen = false,
                isFocusSheetOpen = false,
                isEdgePanelOpen = false,
                editingStackId = null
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
                isOverviewOpen = false,
                isWidgetPickerOpen = false,
                isSearchOpen = false,
                isStudioOpen = false,
                isEdgePanelOpen = false,
                editingStackId = null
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

    fun setThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }
    fun setMaterialStyle(style: AppMaterialStyle) = updateSettings { it.copy(materialStyle = style) }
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
    fun setIconShape(shape: IconShapeStyle) = updateSettings { it.copy(iconShapeStyle = shape) }
    fun setIconScale(scale: Float) = updateSettings { it.copy(iconScale = scale.coerceIn(0.85f, 1.2f)) }
    fun setShowHomeLabels(show: Boolean) = updateSettings { it.copy(showHomeLabels = show) }
    fun setThemedIcons(themed: Boolean) = updateSettings { it.copy(themedIcons = themed) }
    fun setShowNotificationBadges(show: Boolean) = updateSettings { it.copy(showNotificationBadges = show) }
    fun setIconPack(packPackage: String?) {
        appsRepo.invalidateAllIcons()
        updateSettings { it.copy(iconPackPackage = packPackage) }
    }
    fun setSwipeDownAction(action: GestureAction) = updateSettings { it.copy(swipeDownAction = action) }
    fun setDoubleTapAction(action: GestureAction) = updateSettings { it.copy(doubleTapAction = action) }
    fun setPinchAction(action: GestureAction) = updateSettings { it.copy(pinchAction = action) }
    fun setDockSwipeCyclesMode(enabled: Boolean) = updateSettings { it.copy(dockSwipeCyclesMode = enabled) }
    fun setEdgePanelEnabled(enabled: Boolean) = updateSettings { it.copy(edgePanelEnabled = enabled) }
    fun setEdgePanelSide(side: EdgePanelSide) = updateSettings { it.copy(edgePanelSide = side) }
    fun setAutoProfileByTime(enabled: Boolean) = updateSettings { it.copy(autoProfileByTime = enabled) }
    fun setClockStyle(style: ClockStyle) = updateSettings { it.copy(clockStyle = style) }
    fun setShowLiveLineOnHome(show: Boolean) = updateSettings { it.copy(showLiveLineOnHome = show) }
    fun setDrawerSurfaceStyle(style: DrawerSurfaceStyle) = updateSettings { it.copy(drawerSurfaceStyle = style) }
    fun setDrawerSortMode(mode: DrawerSortMode) = updateSettings { it.copy(drawerSortMode = mode) }
    fun setShowDrawerSuggestions(show: Boolean) = updateSettings { it.copy(showDrawerSuggestions = show) }
    fun setShowDrawerCategories(show: Boolean) = updateSettings { it.copy(showDrawerCategories = show) }
    fun setShowAlphabetIndex(show: Boolean) = updateSettings { it.copy(showAlphabetIndex = show) }
    fun setShowSearchPillOnHome(show: Boolean) = updateSettings { it.copy(showSearchPillOnHome = show) }
    fun setSearchBarPosition(position: SearchBarPosition) = updateSettings { it.copy(searchBarPosition = position) }
    fun setSearchPillIntensity(intensity: SearchPillIntensity) = updateSettings { it.copy(searchPillIntensity = intensity) }
    fun setIslandEnabled(enabled: Boolean) = updateSettings { it.copy(islandEnabled = enabled) }
    fun setIslandShowMedia(show: Boolean) = updateSettings { it.copy(islandShowMedia = show) }
    fun setIslandShowFocus(show: Boolean) = updateSettings { it.copy(islandShowFocus = show) }
    fun setIslandShowCalendar(show: Boolean) = updateSettings { it.copy(islandShowCalendar = show) }
    fun setIslandShowChargingAndTorch(show: Boolean) = updateSettings { it.copy(islandShowChargingAndTorch = show) }

    fun executeGesture(action: GestureAction) {
        when (action) {
            GestureAction.OPEN_SEARCH -> openSearch()
            GestureAction.OPEN_DRAWER -> _navEvents.tryEmit(LauncherNavEvent.NavigateToPage(2))
            GestureAction.EXPAND_NOTIFICATIONS -> if (!KromaAccessibilityService.performExpandNotifications()) openSearch()
            GestureAction.SLEEP_SCREEN -> if (!KromaAccessibilityService.performLockScreen()) openOverview()
            GestureAction.OPEN_OVERVIEW -> openOverview()
            GestureAction.SWITCH_MODE -> cycleHomeProfile(1)
            GestureAction.OPEN_FOCUS_HUB -> openFocusSheet()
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
            _devicePulse.update { it.copy(torchOn = actual) }
            showMessage(if (actual) "Linterna encendida" else if (next) "Flash no disponible en este dispositivo" else "Linterna apagada")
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
        mediaBridge.release()
        if (torchEnabled) {
            telemetry.setTorchEnabled(false)
        }
    }
}
