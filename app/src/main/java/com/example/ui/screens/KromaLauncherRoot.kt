package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AppOptionsSheet
import com.example.ui.components.VaultLockOverlay
import com.example.ui.components.WallpaperBackdrop
import com.example.viewmodel.LauncherNavEvent
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Kroma 2026 Gesture-Native Root:
 * - Zero bottom navigation tabs.
 * - Swipe UP anywhere on Home: App Drawer tracks your finger live and rebounds with physical spring physics.
 * - Swipe DOWN anywhere on Home: Universal Search opens with spring physics.
 * - Swipe RIGHT on Home: Focus Sheet slides in with spring physics.
 * - Long-press empty Home wallpaper: Kroma Settings opens with haptic feedback.
 * - Zero full-screen wallpaper blur so 120/144 Hz frame pacing stays rock solid.
 */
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

    // Finger-tracking Drawer progress: 0f = closed (Home), 1f = fully open
    val drawerProgress = remember { Animatable(0f) }

    val drawerSpring = remember {
        spring<Float>(
            dampingRatio = 0.72f,
            stiffness = 380f
        )
    }
    val sheetIntSpring = remember {
        spring<IntOffset>(
            dampingRatio = 0.78f,
            stiffness = 400f
        )
    }

    fun animateDrawerTo(target: Float) {
        scope.launch {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            drawerProgress.animateTo(target, animationSpec = drawerSpring)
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
                        2 -> animateDrawerTo(1f)
                        else -> animateDrawerTo(0f)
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
        state.isVaultPromptOpen ||
        state.isVaultSetupOpen

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        // Full-bleed crisp wallpaper with subtle physical depth scale as Drawer rises
        WallpaperBackdrop(
            wallpaperPreset = state.settings.wallpaperPreset,
            customWallpaperUri = state.settings.customWallpaperUri,
            scaleProvider = { 1.02f + (drawerProgress.value * 0.04f) }
        )

        // Home Layer with finger-tracking swipe-up (Drawer), swipe-down (Search), swipe-right (Focus)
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
                .pointerInput(anyOverlayOpen, screenHeightPx) {
                    if (anyOverlayOpen) return@pointerInput
                    var dragSumY = 0f
                    var draggingDrawer = false
                    detectVerticalDragGestures(
                        onDragStart = {
                            dragSumY = 0f
                            draggingDrawer = drawerProgress.value > 0.02f
                        },
                        onVerticalDrag = { _, dragAmount ->
                            dragSumY += dragAmount
                            if (dragSumY < -12f || draggingDrawer) {
                                draggingDrawer = true
                                val next = (drawerProgress.value - (dragAmount / (screenHeightPx * 0.65f)))
                                    .coerceIn(0f, 1f)
                                scope.launch { drawerProgress.snapTo(next) }
                            }
                        },
                        onDragEnd = {
                            if (draggingDrawer) {
                                val openTarget = if (drawerProgress.value > 0.24f) 1f else 0f
                                animateDrawerTo(openTarget)
                            } else if (dragSumY > 96f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.openSearch()
                            }
                            draggingDrawer = false
                            dragSumY = 0f
                        },
                        onDragCancel = {
                            if (draggingDrawer) {
                                animateDrawerTo(if (drawerProgress.value > 0.5f) 1f else 0f)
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
                            if (dragSumX > 110f && drawerProgress.value < 0.05f) {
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
                settings = state.settings,
                dockApps = state.dockApps,
                homeApps = state.homeApps,
                doubleTapShortcuts = state.doubleTapShortcuts,
                devicePulse = state.devicePulse,
                focusRunning = state.focusRunning,
                focusRemainingSeconds = state.focusRemainingSeconds,
                onToggleFocusTimer = viewModel::toggleFocusTimer,
                onToggleTorch = viewModel::toggleTorch,
                onLaunchApp = { app, view, rect -> viewModel.launchApp(app, view, rect) },
                onLaunchPackage = viewModel::launchPackageByName,
                onLongPressApp = viewModel::openAppOptions,
                onOpenStudio = viewModel::openStudio,
                onOpenFocusSheet = viewModel::openFocusSheet
            )
        }

        // Finger-tracking App Drawer Layer (rendered whenever progress > 0.005f)
        if (drawerProgress.value > 0.005f) {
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
                    settings = state.settings,
                    drawerApps = state.drawerApps,
                    query = state.drawerQuery,
                    doubleTapShortcuts = state.doubleTapShortcuts,
                    onQueryChange = viewModel::updateDrawerQuery,
                    onLaunchApp = { app, view, rect ->
                        viewModel.launchApp(app, view, rect)
                        animateDrawerTo(0f)
                    },
                    onLaunchPackage = { pkg ->
                        viewModel.launchPackageByName(pkg)
                        animateDrawerTo(0f)
                    },
                    onLongPressApp = viewModel::openAppOptions,
                    onClose = { animateDrawerTo(0f) }
                )
            }
        }

        // Focus Sheet (slides in from left via swipe-right gesture or live capsule — never a bottom tab)
        AnimatedVisibility(
            visible = state.isFocusSheetOpen,
            enter = slideInHorizontally(initialOffsetX = { -it }, animationSpec = sheetIntSpring),
            exit = slideOutHorizontally(targetOffsetX = { -it }, animationSpec = sheetIntSpring)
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

        // Universal Search (slides in from top via swipe-down gesture with physical spring)
        AnimatedVisibility(
            visible = state.isSearchOpen,
            enter = slideInVertically(initialOffsetY = { -it / 3 }, animationSpec = sheetIntSpring),
            exit = slideOutVertically(targetOffsetY = { -it / 3 }, animationSpec = sheetIntSpring)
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

        // Streamlined Kroma Settings (opened via long-press on empty Home canvas)
        AnimatedVisibility(
            visible = state.isStudioOpen,
            enter = slideInVertically(initialOffsetY = { it / 2 }, animationSpec = sheetIntSpring),
            exit = slideOutVertically(targetOffsetY = { it / 2 }, animationSpec = sheetIntSpring)
        ) {
            KromaStudioOverlay(
                settings = state.settings,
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

        // Vault PIN / Biometrics Overlay (when configured from Settings -> Avanzados)
        AnimatedVisibility(
            visible = state.isVaultPromptOpen || state.isVaultSetupOpen,
            enter = slideInVertically(initialOffsetY = { it / 3 }, animationSpec = sheetIntSpring),
            exit = slideOutVertically(targetOffsetY = { it / 3 }, animationSpec = sheetIntSpring)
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
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
        )
    }
}
