package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.EdgePanelSide
import com.example.ui.components.AppOptionsSheet
import com.example.ui.components.EdgePanelHandle
import com.example.ui.components.EdgePanelOverlay
import com.example.ui.components.HomeCustomizeSheet
import com.example.ui.components.HomeOverviewSheet
import com.example.ui.components.SmartFolderOverlay
import com.example.ui.components.VaultLockOverlay
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.components.WidgetPickerSheet
import com.example.ui.theme.KromaSpacing
import com.example.viewmodel.LauncherNavEvent
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

/**
 * Kroma Flagship Gesture-Native Root:
 * - 1:1 finger-tracking App Drawer from pixel 1 with Animatable + VelocityTracker.
 * - Configurable Swipe DOWN (Search or Notification Shade), Double-Tap (Lock Screen / etc.),
 *   Pinch inward (Mode Overview), Swipe RIGHT (Focus Sheet), and Dock horizontal swipe (Mode Cycle).
 * - Configurable Edge Panel (right or left) with gelatinous Expressive spatial morph.
 * - Stackable Widgets, Smart Self-Naming Folders, Per-App Custom Icons via Photo Picker, and SAF Backup/Restore.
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

    val drawerProgress = remember { Animatable(0f) }

    // Pending widget bind / configure state
    var pendingWidgetId by remember { mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID) }
    var pendingWidgetInfo by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }

    // Pending per-app custom gallery icon target package
    var pendingCustomIconPkg by remember { mutableStateOf<String?>(null) }

    // Runtime permission launchers (zero-permission Photo Picker & SAF used for media/backup)
    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.onPermissionsUpdated()
    }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.onPermissionsUpdated()
    }

    val appIconPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val pkg = pendingCustomIconPkg
        pendingCustomIconPkg = null
        if (uri != null && !pkg.isNullOrBlank()) {
            viewModel.setCustomGalleryIcon(pkg, uri)
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(uri)
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importBackupFromUri(uri)
        }
    }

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
        state.isOverviewOpen ||
        state.isWidgetPickerOpen ||
        state.isEdgePanelOpen ||
        state.openFolderId != null ||
        state.isVaultPromptOpen ||
        state.isVaultSetupOpen ||
        state.isMediaAccessDialogOpen ||
        state.isAccessibilityDialogOpen

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val drawerTravelPx = (screenHeightPx * 0.72f).coerceAtLeast(1f)

        WallpaperBackdrop(
            wallpaperPreset = state.settings.wallpaperPreset,
            customWallpaperUri = state.settings.customWallpaperUri,
            scaleProvider = { 1.0f + (drawerProgress.value * 0.04f) }
        )

        // Home Layer with 1:1 finger-tracking vertical drag, swipe-right Focus, and pinch Overview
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
                .pointerInput(anyOverlayOpen, state.settings.pinchAction) {
                    if (anyOverlayOpen) return@pointerInput
                    var zoomAccum = 1f
                    var triggeredPinch = false
                    detectTransformGestures { _, _, zoom, _ ->
                        if (zoom != 1f && drawerProgress.value < 0.05f) {
                            zoomAccum *= zoom
                            if (zoomAccum < 0.84f && !triggeredPinch) {
                                triggeredPinch = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.executeGesture(state.settings.pinchAction)
                                zoomAccum = 1f
                            } else if (zoomAccum > 1.02f) {
                                zoomAccum = 1f
                                triggeredPinch = false
                            }
                        }
                    }
                }
                .pointerInput(anyOverlayOpen, drawerTravelPx, state.settings.swipeDownAction) {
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
                            val velY = velocityTracker.calculateVelocity().y
                            if (draggingDrawer) {
                                val normalizedVelocity = (-velY / drawerTravelPx).coerceIn(-6f, 6f)
                                val target = when {
                                    velY < -520f -> 1f
                                    velY > 520f -> 0f
                                    drawerProgress.value >= 0.36f -> 1f
                                    else -> 0f
                                }
                                settleDrawerTo(target = target, initialVelocity = normalizedVelocity)
                            } else if (dragSumY > 84f || velY > 650f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.executeGesture(state.settings.swipeDownAction)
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
                folders = state.folders,
                allApps = state.allApps,
                widgetStacks = state.visibleWidgetStacks,
                editingStackId = state.editingStackId,
                widgetManager = viewModel.widgetManager,
                doubleTapShortcuts = state.doubleTapShortcuts,
                devicePulse = state.devicePulse,
                mediaState = state.mediaState,
                activeCall = state.activeCall,
                upcomingEvent = state.upcomingEvent,
                hasNotificationAccess = state.hasNotificationAccess,
                focusRunning = state.focusRunning,
                focusRemainingSeconds = state.focusRemainingSeconds,
                drawerProgressProvider = { drawerProgress.value },
                onToggleFocusTimer = viewModel::toggleFocusTimer,
                onToggleTorch = viewModel::toggleTorch,
                onMediaPlayPause = viewModel::toggleMediaPlayPause,
                onMediaNext = viewModel::skipMediaNext,
                onMediaPrevious = viewModel::skipMediaPrevious,
                onOpenMediaApp = viewModel::openActiveMediaApp,
                onRequestMediaAccess = viewModel::openMediaAccessDialog,
                onOpenCalendar = viewModel::openCalendarApp,
                onOpenCallApp = viewModel::launchPackageByName,
                onLaunchApp = { app, view, rect -> viewModel.launchApp(app, view, rect) },
                onLaunchPackage = viewModel::launchPackageByName,
                onLongPressApp = viewModel::openAppOptions,
                onOpenFolder = viewModel::openFolder,
                onOpenHomeMenu = viewModel::openHomeMenu,
                onDoubleTapHome = { viewModel.executeGesture(state.settings.doubleTapAction) },
                onCycleMode = viewModel::cycleHomeProfile,
                onOpenFocusSheet = viewModel::openFocusSheet,
                onSetEditingStack = viewModel::setEditingStack,
                onSelectStackWidgetIndex = viewModel::selectStackWidgetIndex,
                onAddWidgetToStack = { stackId -> viewModel.openWidgetPicker(targetStackId = stackId) },
                onReorderWidgetInStack = viewModel::reorderWidgetInStack,
                onResizeStack = viewModel::resizeWidgetStack,
                onToggleStackProfileScope = viewModel::toggleStackProfileScope,
                onRemoveWidgetFromStack = viewModel::removeWidgetFromStack
            )
        }

        // Discreet One UI-style Edge Handle when Edge Panel is enabled and Home is at rest
        if (state.settings.edgePanelEnabled && !anyOverlayOpen && drawerProgress.value < 0.05f) {
            EdgePanelHandle(
                side = state.settings.edgePanelSide,
                onOpen = viewModel::openEdgePanel,
                modifier = Modifier.align(
                    if (state.settings.edgePanelSide == EdgePanelSide.RIGHT) {
                        Alignment.CenterEnd
                    } else {
                        Alignment.CenterStart
                    }
                )
            )
        }

        // Finger-tracking App Drawer Layer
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
                    suggestedApps = state.suggestedApps,
                    suggestedHeaderLabel = state.suggestedHeaderLabel,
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

        // Morphing Smart Folder Overlay
        val activeFolder = state.folders.firstOrNull { it.id == state.openFolderId }
        AnimatedVisibility(
            visible = activeFolder != null,
            enter = scaleIn(
                initialScale = 0.78f,
                animationSpec = motionScheme.defaultSpatialSpec()
            ) + fadeIn(animationSpec = motionScheme.fastEffectsSpec()),
            exit = scaleOut(
                targetScale = 0.78f,
                animationSpec = motionScheme.fastSpatialSpec()
            ) + fadeOut(animationSpec = motionScheme.fastEffectsSpec())
        ) {
            if (activeFolder != null) {
                val appByPkg = remember(state.allApps) { state.allApps.associateBy { it.packageName } }
                val folderApps = remember(activeFolder, appByPkg) {
                    activeFolder.packageNames.mapNotNull { appByPkg[it] }
                }
                SmartFolderOverlay(
                    folder = activeFolder,
                    folderApps = folderApps,
                    allApps = state.allApps.filter { it.packageName !in state.hiddenPackages },
                    iconShapeStyle = state.settings.iconShapeStyle,
                    themedIcons = state.settings.themedIcons,
                    showBadges = state.settings.showNotificationBadges,
                    onLaunchApp = { app, view, rect -> viewModel.launchApp(app, view, rect) },
                    onLongPressApp = viewModel::openAppOptions,
                    onRenameFolder = viewModel::renameFolder,
                    onToggleAppInFolder = viewModel::toggleAppInFolder,
                    onDeleteFolder = viewModel::deleteFolder,
                    onDismiss = viewModel::closeFolder
                )
            }
        }

        // Morphing Edge Panel Overlay (gelatinous slide + scale via MotionScheme)
        AnimatedVisibility(
            visible = state.isEdgePanelOpen,
            enter = slideInHorizontally(
                initialOffsetX = { width ->
                    if (state.settings.edgePanelSide == EdgePanelSide.RIGHT) width / 2 else -width / 2
                },
                animationSpec = motionScheme.defaultSpatialSpec()
            ) + scaleIn(
                initialScale = 0.92f,
                animationSpec = motionScheme.defaultSpatialSpec()
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { width ->
                    if (state.settings.edgePanelSide == EdgePanelSide.RIGHT) width / 2 else -width / 2
                },
                animationSpec = motionScheme.fastSpatialSpec()
            ) + scaleOut(
                targetScale = 0.92f,
                animationSpec = motionScheme.fastSpatialSpec()
            )
        ) {
            EdgePanelOverlay(
                side = state.settings.edgePanelSide,
                edgeApps = state.edgePanelApps,
                allApps = state.allApps.filter { it.packageName !in state.hiddenPackages },
                clipboardHistory = state.clipboardHistory,
                activeProfile = state.settings.activeProfile,
                torchOn = state.devicePulse.torchOn,
                iconShapeStyle = state.settings.iconShapeStyle,
                themedIcons = state.settings.themedIcons,
                onLaunchApp = { app, view, rect -> viewModel.launchApp(app, view, rect) },
                onToggleEdgeApp = viewModel::toggleEdgePanelApp,
                onCopyClip = viewModel::copyClipToClipboard,
                onSearchClip = { clip -> viewModel.openSearch(clip) },
                onToggleTorch = viewModel::toggleTorch,
                onOpenSearch = { viewModel.openSearch() },
                onOpenFocus = viewModel::openFocusSheet,
                onCycleMode = { viewModel.cycleHomeProfile(1) },
                onDismiss = viewModel::closeEdgePanel
            )
        }

        // Focus Sheet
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

        // Universal Search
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
                matchingContacts = state.searchMatchingContacts,
                matchingActions = state.searchMatchingActions,
                recentApps = state.recentApps,
                hasContactsPermission = state.hasContactsPermission,
                iconShapeStyle = state.settings.iconShapeStyle,
                themedIcons = state.settings.themedIcons,
                onQueryChange = viewModel::updateSearchQuery,
                onLaunchApp = { app, view, rect -> viewModel.launchApp(app, view, rect) },
                onLongPressApp = viewModel::openAppOptions,
                onExecuteAction = viewModel::executeSystemAction,
                onRequestContactsPermission = {
                    contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                },
                onCallNumber = viewModel::callNumber,
                onMessageNumber = viewModel::messageNumber,
                onStartQuickTimer = viewModel::startQuickTimerMinutes,
                onWebSearch = viewModel::openWebSearch,
                onClose = viewModel::closeSearch
            )
        }

        // Kroma Expressive Settings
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
                installedIconPacks = state.installedIconPacks,
                hasNotificationAccess = state.hasNotificationAccess,
                hasCalendarPermission = state.hasCalendarPermission,
                hasAccessibilityAccess = state.hasAccessibilityAccess,
                initialTab = state.studioInitialTab,
                onClose = viewModel::closeStudio,
                onSetDefaultLauncher = viewModel::openDefaultHomeSettings,
                onOpenMediaAccessDialog = viewModel::openMediaAccessDialog,
                onOpenAccessibilityDialog = viewModel::openAccessibilityDialog,
                onRequestCalendarPermission = {
                    calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                },
                onSelectProfile = viewModel::applyHomeProfile,
                onSetAutoProfileByTime = viewModel::setAutoProfileByTime,
                onSelectThemeMode = viewModel::setThemeMode,
                onSelectWallpaper = viewModel::setWallpaper,
                onPickCustomWallpaperUri = viewModel::setCustomWallpaperUri,
                onSelectIconShape = viewModel::setIconShape,
                onSelectIconPack = viewModel::setIconPack,
                onSetIconScale = viewModel::setIconScale,
                onSetShowHomeLabels = viewModel::setShowHomeLabels,
                onSetShowNotificationBadges = viewModel::setShowNotificationBadges,
                onSetThemedIcons = viewModel::setThemedIcons,
                onSetEdgePanelEnabled = viewModel::setEdgePanelEnabled,
                onSetEdgePanelSide = viewModel::setEdgePanelSide,
                onSetSwipeDownAction = viewModel::setSwipeDownAction,
                onSetDoubleTapAction = viewModel::setDoubleTapAction,
                onSetDockSwipeCyclesMode = viewModel::setDockSwipeCyclesMode,
                onExportBackup = {
                    exportBackupLauncher.launch("kroma_backup.json")
                },
                onImportBackup = {
                    importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                onOpenVaultPinSetup = viewModel::openVaultPinSetup,
                onOpenFocusSheet = {
                    viewModel.closeStudio()
                    viewModel.openFocusSheet()
                }
            )
        }

        // Long-press empty Home wallpaper ModalBottomSheet (Widgets, Fondo, Ajustes, Modos)
        if (state.isHomeMenuOpen) {
            HomeCustomizeSheet(
                activeProfile = state.settings.activeProfile,
                onOpenWidgets = { viewModel.openWidgetPicker(targetStackId = null) },
                onOpenWallpaper = { viewModel.openStudio(initialTab = 0) },
                onOpenSettings = { viewModel.openStudio(initialTab = 1) },
                onOpenOverview = viewModel::openOverview,
                onDismiss = viewModel::closeHomeMenu
            )
        }

        // Pinch-to-overview ModalBottomSheet (Casa / Trabajo / Noche)
        if (state.isOverviewOpen) {
            HomeOverviewSheet(
                activeProfile = state.settings.activeProfile,
                autoProfileByTime = state.settings.autoProfileByTime,
                stackCount = state.widgetStacks.size,
                folderCount = state.folders.size,
                onSelectProfile = viewModel::applyHomeProfile,
                onToggleAutoProfile = viewModel::setAutoProfileByTime,
                onOpenWidgets = { viewModel.openWidgetPicker(targetStackId = null) },
                onOpenWallpaper = { viewModel.openStudio(initialTab = 0) },
                onDismiss = viewModel::closeOverview
            )
        }

        // Real Android AppWidget Picker Sheet (new stack OR add into existing stack)
        if (state.isWidgetPickerOpen) {
            WidgetPickerSheet(
                isLoading = state.isLoadingWidgets,
                groups = state.widgetProviderGroups,
                targetStackId = state.pendingTargetStackId,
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

        // App Options Bottom Sheet (Live Notification Previews, Custom Icon, Category Override, Smart Folders)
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
                folders = state.folders,
                notificationBadge = state.notificationBadges[selectedApp.packageName],
                installedIconPacks = state.installedIconPacks,
                activeIconPack = state.settings.iconPackPackage,
                hasCustomIcon = selectedApp.packageName in state.customIconOverrides,
                onDismiss = viewModel::closeAppOptions,
                onLaunch = { viewModel.launchApp(selectedApp) },
                onTogglePin = { viewModel.togglePinApp(selectedApp) },
                onAssignCategory = { cat -> viewModel.assignCategory(selectedApp, cat) },
                onAssignDoubleTap = { pkg -> viewModel.assignDoubleTapShortcut(selectedApp.packageName, pkg) },
                onToggleAppInFolder = viewModel::toggleAppInFolder,
                onCreateFolderWithApp = viewModel::createFolder,
                onPickGalleryIcon = {
                    pendingCustomIconPkg = selectedApp.packageName
                    appIconPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onPickPackIcon = { packPkg, drawableName ->
                    viewModel.setCustomPackIcon(selectedApp.packageName, packPkg, drawableName)
                },
                onResetCustomIcon = { viewModel.resetCustomIcon(selectedApp.packageName) },
                onBrowsePackIcons = viewModel::browsePackIcons,
                onToggleHidden = { viewModel.toggleHideApp(selectedApp) },
                onOpenAppInfo = { viewModel.openAppInfo(selectedApp) },
                onUninstall = { viewModel.requestUninstall(selectedApp) }
            )
        }

        // Notification Access Explanation Dialog
        if (state.isMediaAccessDialogOpen) {
            AlertDialog(
                onDismissRequest = viewModel::dismissMediaAccessDialog,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_music_note),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = {
                    Text(
                        text = stringResource(R.string.media_access_dialog_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.media_access_dialog_body),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = viewModel::openNotificationAccessSettings,
                        modifier = Modifier.testTag("media_access_confirm")
                    ) {
                        Text(text = stringResource(R.string.media_access_dialog_confirm))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::dismissMediaAccessDialog,
                        modifier = Modifier.testTag("media_access_dismiss")
                    ) {
                        Text(text = stringResource(R.string.media_access_dialog_dismiss))
                    }
                },
                modifier = Modifier.testTag("media_access_dialog")
            )
        }

        // Minimal Accessibility Service Dialog (only for Double-Tap Sleep & Pull Notification Shade)
        if (state.isAccessibilityDialogOpen) {
            AlertDialog(
                onDismissRequest = viewModel::dismissAccessibilityDialog,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_lock),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = {
                    Text(
                        text = stringResource(R.string.accessibility_dialog_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.accessibility_dialog_body),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = viewModel::openAccessibilitySettings,
                        modifier = Modifier.testTag("accessibility_confirm")
                    ) {
                        Text(text = stringResource(R.string.accessibility_dialog_confirm))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::dismissAccessibilityDialog,
                        modifier = Modifier.testTag("accessibility_dismiss")
                    ) {
                        Text(text = stringResource(R.string.media_access_dialog_dismiss))
                    }
                },
                modifier = Modifier.testTag("accessibility_dialog")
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
