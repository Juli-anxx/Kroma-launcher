package com.example.ui.screens

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AppOptionsSheet
import com.example.ui.components.HomeCustomizeSheet
import com.example.ui.components.VaultLockOverlay
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.components.WidgetPickerSheet
import com.example.ui.theme.KromaSpacing
import com.example.viewmodel.LauncherNavEvent
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

/**
 * Kroma Expressive Gesture-Native Root:
 * - Zero bottom nav bar, zero top app bar on Home.
 * - 1:1 finger-tracking App Drawer from pixel 1 with Animatable + VelocityTracker.
 *   On release, velocity decides (short flick up opens; releasing partway with low/down velocity
 *   returns with bouncy gelatinous spring inheriting initialVelocity from MaterialTheme.motionScheme).
 * - Swipe DOWN -> ExpandedFullScreenContainedSearchBar.
 * - Swipe RIGHT -> Focus Sheet (3 clean tonal blocks).
 * - Long-press empty Home -> ModalBottomSheet (Widgets, Fondo, Ajustes) with real AppWidgetHost bind/configure flow.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KromaLauncherRoot(
    viewModel: LauncherViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val motionScheme = MaterialTheme.motionScheme

    // 1:1 Finger-tracking Drawer progress: 0f = closed (Home), 1f = fully open
    val drawerProgress = remember { Animatable(0f) }

    // Pending widget bind / configure state
    var pendingWidgetId by remember { mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID) }
    var pendingWidgetInfo by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }

    val widgetConfigureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        val info = pendingWidgetInfo
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        pendingWidgetInfo = null
        if (result.resultCode == Activity.RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID && info != null) {
            viewModel.addPlacedWidget(id, info)
        } else {
            viewModel.widgetManager.deleteWidgetId(id)
        }
    }

    fun finalizeOrConfigureWidget(appWidgetId: Int, providerInfo: AppWidgetProviderInfo) {
        val configureIntent = if (viewModel.widgetManager.requiresConfiguration(providerInfo)) {
            viewModel.widgetManager.buildConfigureIntent(appWidgetId, providerInfo)
        } else {
            null
        }
        if (configureIntent != null) {
            pendingWidgetId = appWidgetId
            pendingWidgetInfo = providerInfo
            runCatching {
                widgetConfigureLauncher.launch(configureIntent)
            }.onFailure {
                // Fallback if target configure activity isn't exported
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                pendingWidgetInfo = null
                viewModel.addPlacedWidget(appWidgetId, providerInfo)
            }
        } else {
            viewModel.addPlacedWidget(appWidgetId, providerInfo)
        }
    }

    val widgetBindLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        val info = pendingWidgetInfo
        if (result.resultCode == Activity.RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID && info != null) {
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            pendingWidgetInfo = null
            finalizeOrConfigureWidget(id, info)
        } else {
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            pendingWidgetInfo = null
            viewModel.widgetManager.deleteWidgetId(id)
        }
    }

    fun startAddWidgetFlow(providerInfo: AppWidgetProviderInfo) {
        val provider = providerInfo.provider ?: return
        val appWidgetId = viewModel.widgetManager.allocateWidgetId()
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val allowed = viewModel.widgetManager.tryBindWidget(appWidgetId, provider)
        if (allowed) {
            finalizeOrConfigureWidget(appWidgetId, providerInfo)
        } else {
            pendingWidgetId = appWidgetId
            pendingWidgetInfo = providerInfo
            val bindIntent = viewModel.widgetManager.buildBindIntent(appWidgetId, provider)
            runCatching {
                widgetBindLauncher.launch(bindIntent)
            }.onFailure {
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                pendingWidgetInfo = null
                viewModel.widgetManager.deleteWidgetId(appWidgetId)
            }
        }
    }

    fun settleDrawerTo(target: Float, initialVelocity: Float = 0f) {
        scope.launch {
            drawerProgress.animateTo(
                targetValue = target,
                animationSpec = motionScheme.defaultSpatialSpec(),
                initialVelocity = initialVelocity
            )
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (target == 0f && state.drawerQuery.isNotEmpty()) {
                viewModel.updateDrawerQuery("")
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navEvents.collect { event ->
            when (event) {
                is LauncherNavEvent.NavigateToPage -> {
                    when (event.pageIndex) {
                        0 -> viewModel.openFocusSheet()
                        2 -> settleDrawerTo(1f)
                        else -> settleDrawerTo(0f)
                    }
                }
            }
        }
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val anyOverlayOpen = state.isSearchOpen ||
        state.isStudioOpen ||
        state.isFocusSheetOpen ||
        state.isHomeMenuOpen ||
        state.isWidgetPickerOpen ||
        state.isVaultPromptOpen ||
        state.isVaultSetupOpen

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val drawerTravelPx = (screenHeightPx * 0.72f).coerceAtLeast(1f)

        // Full-bleed crisp wallpaper with subtle physical depth scale as Drawer rises
        WallpaperBackdrop(
            wallpaperPreset = state.settings.wallpaperPreset,
            customWallpaperUri = state.settings.customWallpaperUri,
            scaleProvider = { 1.0f + (drawerProgress.value * 0.04f) }
        )

        // Home Layer with 1:1 finger-tracking vertical drag + VelocityTracker
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = drawerProgress.value
                    val s = 1f - (p * 0.05f)
                    scaleX = s
                    scaleY = s
                    alpha = (1f - p * 1.15f).coerceIn(0f, 1f)
                }
                .pointerInput(anyOverlayOpen, drawerTravelPx) {
                    if (anyOverlayOpen) return@pointerInput
                    var dragSumY = 0f
                    var draggingDrawer = false
                    val velocityTracker = VelocityTracker()

                    detectVerticalDragGestures(
                        onDragStart = {
                            dragSumY = 0f
                            draggingDrawer = drawerProgress.value > 0.01f
                            velocityTracker.resetTracking()
                        },
                        onVerticalDrag = { change, dragAmount ->
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            dragSumY += dragAmount
                            if (dragSumY < 0f || draggingDrawer) {
                                draggingDrawer = true
                                val next = (drawerProgress.value - (dragAmount / drawerTravelPx))
                                    .coerceIn(0f, 1f)
                                scope.launch { drawerProgress.snapTo(next) }
                            }
                        },
                        onDragEnd = {
                            val velY = velocityTracker.calculateVelocity().y // negative = upward flick
                            if (draggingDrawer) {
                                val normalizedVelocity = (-velY / drawerTravelPx).coerceIn(-6f, 6f)
                                val target = when {
                                    velY < -520f -> 1f // short upward flick opens immediately
                                    velY > 520f -> 0f  // downward flick closes
                                    drawerProgress.value >= 0.36f -> 1f
                                    else -> 0f
                                }
                                settleDrawerTo(target = target, initialVelocity = normalizedVelocity)
                            } else if (dragSumY > 84f || velY > 650f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.openSearch()
                            }
                            draggingDrawer = false
                            dragSumY = 0f
                        },
                        onDragCancel = {
                            if (draggingDrawer) {
                                settleDrawerTo(if (drawerProgress.value > 0.5f) 1f else 0f)
                            }
                            draggingDrawer = false
                            dragSumY = 0f
                        }
                    )
                }
                .pointerInput(anyOverlayOpen) {
                    if (anyOverlayOpen) return@pointerInput
                    var dragSumX = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dragSumX = 0f },
                        onHorizontalDrag = { _, delta -> dragSumX += delta },
                        onDragEnd = {
                            if (dragSumX > 100f && drawerProgress.value < 0.05f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.openFocusSheet()
                            }
                            dragSumX = 0f
                        },
                        onDragCancel = { dragSumX = 0f }
                    )
                }
        ) {
            HomeScreen(
                isLoading = state.isLoading,
                settings = state.settings,
                dockApps = state.dockApps,
                homeApps = state.homeApps,
                placedWidgets = state.placedWidgets,
                editingWidgetId = state.editingWidgetId,
                widgetManager = viewModel.widgetManager,
                doubleTapShortcuts = state.doubleTapShortcuts,
                devicePulse = state.devicePulse,
                focusRunning = state.focusRunning,
                focusRemainingSeconds = state.focusRemainingSeconds,
                drawerProgressProvider = { drawerProgress.value },
                onToggleFocusTimer = viewModel::toggleFocusTimer,
                onToggleTorch = viewModel::toggleTorch,
                onLaunchApp = { app, view, rect -> viewModel.launchApp(app, view, rect) },
                onLaunchPackage = viewModel::launchPackageByName,
                onLongPressApp = viewModel::openAppOptions,
                onOpenHomeMenu = viewModel::openHomeMenu,
                onOpenFocusSheet = viewModel::openFocusSheet,
                onSetEditingWidget = viewModel::setEditingWidget,
                onMoveWidget = viewModel::movePlacedWidget,
                onResizeWidget = viewModel::resizePlacedWidget,
                onRemoveWidget = viewModel::removePlacedWidget
            )
        }

        // Finger-tracking App Drawer Layer (rendered whenever progress > 0.002f)
        if (drawerProgress.value > 0.002f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = drawerProgress.value
                        translationY = (1f - p) * screenHeightPx
                        alpha = (p * 1.4f).coerceIn(0f, 1f)
                    }
            ) {
                AppDrawerScreen(
                    isLoading = state.isLoading,
                    settings = state.settings,
                    drawerApps = state.drawerApps,
                    availableCategories = state.availableCategories,
                    selectedCategory = state.selectedCategory,
                    query = state.drawerQuery,
                    doubleTapShortcuts = state.doubleTapShortcuts,
                    onSelectCategory = viewModel::selectCategory,
                    onQueryChange = viewModel::updateDrawerQuery,
                    onLaunchApp = { app, view, rect ->
                        viewModel.launchApp(app, view, rect)
                        settleDrawerTo(0f)
                    },
                    onLaunchPackage = { pkg ->
                        viewModel.launchPackageByName(pkg)
                        settleDrawerTo(0f)
                    },
                    onLongPressApp = viewModel::openAppOptions,
                    onClose = { settleDrawerTo(0f) }
                )
            }
        }

        // Focus Sheet (slides in from left using slowSpatialSpec for full-screen motion)
        AnimatedVisibility(
            visible = state.isFocusSheetOpen,
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = motionScheme.slowSpatialSpec()
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = motionScheme.defaultSpatialSpec()
            )
        ) {
            FocusHubScreen(
                devicePulse = state.devicePulse,
                quickNotes = state.quickNotes,
                focusDurationMinutes = state.focusDurationMinutes,
                focusRemainingSeconds = state.focusRemainingSeconds,
                focusRunning = state.focusRunning,
                onSetFocusDuration = viewModel::setFocusDuration,
                onToggleFocusTimer = viewModel::toggleFocusTimer,
                onResetFocusTimer = viewModel::resetFocusTimer,
                onAddNote = viewModel::addQuickNote,
                onToggleNote = viewModel::toggleNoteCompleted,
                onDeleteNote = viewModel::deleteQuickNote,
                onClose = viewModel::closeFocusSheet
            )
        }

        // Universal Search (ExpandedFullScreenContainedSearchBar with motionScheme slowSpatialSpec)
        AnimatedVisibility(
            visible = state.isSearchOpen,
            enter = slideInVertically(
                initialOffsetY = { -it / 4 },
                animationSpec = motionScheme.defaultSpatialSpec()
            ),
            exit = slideOutVertically(
                targetOffsetY = { -it / 4 },
                animationSpec = motionScheme.fastSpatialSpec()
            )
        ) {
            UniversalSearchOverlay(
                query = state.searchQuery,
                mathResult = state.mathResult,
                matchingApps = state.searchMatchingApps,
                matchingActions = state.searchMatchingActions,
                recentApps = state.recentApps,
                iconShapeStyle = state.settings.iconShapeStyle,
                themedIcons = state.settings.themedIcons,
                onQueryChange = viewModel::updateSearchQuery,
                onLaunchApp = { app, view, rect -> viewModel.launchApp(app, view, rect) },
                onLongPressApp = viewModel::openAppOptions,
                onExecuteAction = viewModel::executeSystemAction,
                onWebSearch = viewModel::openWebSearch,
                onClose = viewModel::closeSearch
            )
        }

        // Kroma Expressive Settings (with MediumFlexibleTopAppBar, Carousels, SegmentedListItem, adaptive Rail)
        AnimatedVisibility(
            visible = state.isStudioOpen,
            enter = slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = motionScheme.slowSpatialSpec()
            ),
            exit = slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = motionScheme.defaultSpatialSpec()
            )
        ) {
            KromaStudioOverlay(
                settings = state.settings,
                initialTab = state.studioInitialTab,
                onClose = viewModel::closeStudio,
                onSetDefaultLauncher = viewModel::openDefaultHomeSettings,
                onSelectThemeMode = viewModel::setThemeMode,
                onSelectWallpaper = viewModel::setWallpaper,
                onPickCustomWallpaperUri = viewModel::setCustomWallpaperUri,
                onSelectIconShape = viewModel::setIconShape,
                onSetIconScale = viewModel::setIconScale,
                onSetShowHomeLabels = viewModel::setShowHomeLabels,
                onSetThemedIcons = viewModel::setThemedIcons,
                onOpenVaultPinSetup = viewModel::openVaultPinSetup,
                onOpenFocusSheet = {
                    viewModel.closeStudio()
                    viewModel.openFocusSheet()
                }
            )
        }

        // Long-press empty Home wallpaper ModalBottomSheet (Widgets, Fondo, Ajustes)
        if (state.isHomeMenuOpen) {
            HomeCustomizeSheet(
                onOpenWidgets = viewModel::openWidgetPicker,
                onOpenWallpaper = { viewModel.openStudio(initialTab = 0) },
                onOpenSettings = { viewModel.openStudio(initialTab = 1) },
                onDismiss = viewModel::closeHomeMenu
            )
        }

        // Real Android AppWidget Picker Sheet grouped by host app
        if (state.isWidgetPickerOpen) {
            WidgetPickerSheet(
                isLoading = state.isLoadingWidgets,
                groups = state.widgetProviderGroups,
                onSelectWidget = { item ->
                    startAddWidgetFlow(item.providerInfo)
                },
                onDismiss = viewModel::closeWidgetPicker
            )
        }

        // Vault PIN / Biometrics Overlay
        AnimatedVisibility(
            visible = state.isVaultPromptOpen || state.isVaultSetupOpen,
            enter = slideInVertically(
                initialOffsetY = { it / 3 },
                animationSpec = motionScheme.defaultSpatialSpec()
            ),
            exit = slideOutVertically(
                targetOffsetY = { it / 3 },
                animationSpec = motionScheme.fastSpatialSpec()
            )
        ) {
            VaultLockOverlay(
                isSetupMode = state.isVaultSetupOpen,
                expectedPin = state.settings.vaultPin,
                glassStyle = state.settings.glassStyle,
                onDismiss = viewModel::dismissVaultPrompt,
                onUnlocked = viewModel::unlockVaultAndShowHidden,
                onSavePin = viewModel::saveVaultPin
            )
        }

        state.selectedAppForSheet?.let { selectedApp ->
            val currentDoubleTapPkg = state.doubleTapShortcuts[selectedApp.packageName]
            val currentDoubleTapApp = state.allApps.firstOrNull { it.packageName == currentDoubleTapPkg }
            AppOptionsSheet(
                app = selectedApp,
                isPinned = selectedApp.packageName in state.pinnedPackages,
                isHidden = selectedApp.packageName in state.hiddenPackages,
                iconShapeStyle = state.settings.iconShapeStyle,
                currentDoubleTapTarget = currentDoubleTapApp,
                allApps = state.allApps,
                onDismiss = viewModel::closeAppOptions,
                onLaunch = { viewModel.launchApp(selectedApp) },
                onTogglePin = { viewModel.togglePinApp(selectedApp) },
                onAssignCategory = { cat -> viewModel.assignCategory(selectedApp, cat) },
                onAssignDoubleTap = { pkg -> viewModel.assignDoubleTapShortcut(selectedApp.packageName, pkg) },
                onToggleHidden = { viewModel.toggleHideApp(selectedApp) },
                onOpenAppInfo = { viewModel.openAppInfo(selectedApp) },
                onUninstall = { viewModel.requestUninstall(selectedApp) }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = KromaSpacing.lg, start = KromaSpacing.md, end = KromaSpacing.md)
        )
    }
}
