package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.EdgePanelSide
import com.example.model.GestureAction
import com.example.model.GlassStyle
import com.example.ui.components.AppOptionsSheet
import com.example.ui.components.ExpressiveGlassSurface
import com.example.ui.components.FolderPopupOverlay
import com.example.ui.components.OneUiEdgeHandle
import com.example.ui.components.OneUiEdgePanelOverlay
import com.example.ui.components.VaultLockOverlay
import com.example.ui.components.WallpaperBackdrop
import com.example.viewmodel.LauncherNavEvent
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

private data class LauncherNavDestination(
    val pageIndex: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val launcherDestinations = listOf(
    LauncherNavDestination(0, R.string.nav_widgets, Icons.Rounded.Widgets, Icons.Outlined.Widgets, "nav_focus"),
    LauncherNavDestination(1, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    LauncherNavDestination(2, R.string.nav_drawer, Icons.Rounded.Apps, Icons.Outlined.Apps, "nav_drawer")
)

@Composable
fun KromaLauncherRoot(
    viewModel: LauncherViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.navEvents.collect { event ->
            when (event) {
                is LauncherNavEvent.NavigateToPage -> {
                    pagerState.animateScrollToPage(event.pageIndex)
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

    val anyFullOverlayOpen = state.isSearchOpen ||
        state.isStudioOpen ||
        state.isEdgePanelOpen ||
        state.openFolderId != null ||
        state.isVaultPromptOpen ||
        state.isVaultSetupOpen

    BackHandler(enabled = pagerState.currentPage != 1 && !anyFullOverlayOpen) {
        scope.launch { pagerState.animateScrollToPage(1) }
    }

    val glassStyle = state.settings.glassStyle
    val targetBlurDp = when {
        anyFullOverlayOpen -> (glassStyle.blurDp + 6f).dp
        pagerState.currentPage != 1 -> glassStyle.blurDp.dp
        else -> 0.dp
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed parallax expressive wallpaper with live Android 12+ GPU blur
        WallpaperBackdrop(
            wallpaperPreset = state.settings.wallpaperPreset,
            customWallpaperUri = state.settings.customWallpaperUri,
            glassStyle = glassStyle,
            targetBlurDp = targetBlurDp,
            pageOffsetProvider = { (pagerState.currentPage - 1) + pagerState.currentPageOffsetFraction }
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedWidth = maxWidth >= 700.dp

            if (isExpandedWidth) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(
                            alpha = (glassStyle.surfaceAlpha + 0.16f).coerceAtMost(0.90f)
                        ),
                        modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        launcherDestinations.forEach { dest ->
                            val selected = pagerState.currentPage == dest.pageIndex
                            NavigationRailItem(
                                selected = selected,
                                onClick = { scope.launch { pagerState.animateScrollToPage(dest.pageIndex) } },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        NavigationRailItem(
                            selected = state.isSearchOpen,
                            onClick = { viewModel.openSearch() },
                            icon = { Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_open_search)) },
                            label = { Text("Buscar") }
                        )
                        NavigationRailItem(
                            selected = state.isStudioOpen,
                            onClick = { viewModel.openStudio() },
                            icon = { Icon(Icons.Rounded.Palette, contentDescription = stringResource(R.string.cd_open_studio)) },
                            label = { Text("Studio") }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    LauncherPagerContent(
                        pagerState = pagerState,
                        state = state,
                        viewModel = viewModel,
                        onNavigatePage = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
                        modifier = Modifier.weight(1f).navigationBarsPadding()
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    LauncherPagerContent(
                        pagerState = pagerState,
                        state = state,
                        viewModel = viewModel,
                        onNavigatePage = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
                        modifier = Modifier.weight(1f)
                    )

                    ExpressiveFloatingBottomDock(
                        currentPage = pagerState.currentPage,
                        glassStyle = glassStyle,
                        onSelectPage = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Feature 2: One UI Edge Panel Handle (visible when enabled & no modal overlay open)
        if (state.settings.edgePanelEnabled && !anyFullOverlayOpen) {
            OneUiEdgeHandle(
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

        // Feature 2: One UI Edge Panel Slide-Over Sidebar
        AnimatedVisibility(
            visible = state.isEdgePanelOpen,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                slideInHorizontally(initialOffsetX = { w ->
                    if (state.settings.edgePanelSide == EdgePanelSide.RIGHT) w / 3 else -w / 3
                }),
            exit = fadeOut() + slideOutHorizontally(targetOffsetX = { w ->
                if (state.settings.edgePanelSide == EdgePanelSide.RIGHT) w / 3 else -w / 3
            })
        ) {
            OneUiEdgePanelOverlay(
                side = state.settings.edgePanelSide,
                favoriteApps = state.homeApps.ifEmpty { state.recentApps },
                glassStyle = glassStyle,
                iconShapeStyle = state.settings.iconShapeStyle,
                torchOn = state.devicePulse.torchOn,
                oneHandedMode = state.settings.oneHandedMode,
                onDismiss = viewModel::closeEdgePanel,
                onLaunchApp = viewModel::launchApp,
                onToggleTorch = viewModel::toggleTorch,
                onOpenCalculator = { viewModel.openSearch("25 * 4") },
                onToggleOneHanded = { viewModel.setOneHandedMode(!state.settings.oneHandedMode) },
                onOpenSettings = { viewModel.executeSystemAction("settings") },
                onOpenStudio = viewModel::openStudio
            )
        }

        // Feature 3: Expandable Folder Pop-up Overlay
        val activeFolder = state.folders.firstOrNull { it.id == state.openFolderId }
        AnimatedVisibility(
            visible = activeFolder != null,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)),
            exit = fadeOut()
        ) {
            if (activeFolder != null) {
                FolderPopupOverlay(
                    folder = activeFolder,
                    allApps = state.allApps,
                    glassStyle = glassStyle,
                    iconShapeStyle = state.settings.iconShapeStyle,
                    themedIcons = state.settings.themedIcons,
                    onDismiss = viewModel::closeFolder,
                    onLaunchApp = viewModel::launchApp,
                    onLongPressApp = viewModel::openAppOptions,
                    onToggleExpandedStyle = { viewModel.toggleFolderExpandedStyle(activeFolder.id) },
                    onRenameFolder = { newName -> viewModel.renameFolder(activeFolder.id, newName) },
                    onToggleAppInFolder = { pkg -> viewModel.toggleAppInFolder(activeFolder.id, pkg) },
                    onDeleteFolder = { viewModel.deleteFolder(activeFolder.id) }
                )
            }
        }

        AnimatedVisibility(
            visible = state.isSearchOpen,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                slideInVertically(initialOffsetY = { it / 10 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 10 })
        ) {
            UniversalSearchOverlay(
                query = state.searchQuery,
                mathResult = state.mathResult,
                matchingApps = state.searchMatchingApps,
                matchingActions = state.searchMatchingActions,
                recentApps = state.recentApps,
                iconShapeStyle = state.settings.iconShapeStyle,
                themedIcons = state.settings.themedIcons,
                glassStyle = glassStyle,
                onQueryChange = viewModel::updateSearchQuery,
                onLaunchApp = viewModel::launchApp,
                onLongPressApp = viewModel::openAppOptions,
                onExecuteAction = viewModel::executeSystemAction,
                onWebSearch = viewModel::openWebSearch,
                onClose = viewModel::closeSearch
            )
        }

        AnimatedVisibility(
            visible = state.isStudioOpen,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                slideInVertically(initialOffsetY = { it / 8 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 8 })
        ) {
            KromaStudioOverlay(
                settings = state.settings,
                onClose = viewModel::closeStudio,
                onSetDefaultLauncher = viewModel::openDefaultHomeSettings,
                onSelectPalette = viewModel::setPalette,
                onSelectThemeMode = viewModel::setThemeMode,
                onSelectGlassStyle = viewModel::setGlassStyle,
                onSelectWallpaper = viewModel::setWallpaper,
                onPickCustomWallpaperUri = viewModel::setCustomWallpaperUri,
                onSelectHomeLayout = viewModel::setHomeLayout,
                onSelectClockStyle = viewModel::setClockStyle,
                onSelectIconShape = viewModel::setIconShape,
                onSetIconScale = viewModel::setIconScale,
                onSetShowHomeLabels = viewModel::setShowHomeLabels,
                onSetThemedIcons = viewModel::setThemedIcons,
                onSelectCategoryBarPos = viewModel::setCategoryBarPosition,
                onSelectProfile = { profile -> viewModel.applyHomeProfile(profile) },
                onSetAutoProfileByTime = viewModel::setAutoProfileByTime,
                onSetShowSmartStack = viewModel::setShowSmartStack,
                onSetOneHandedMode = viewModel::setOneHandedMode,
                onSetEdgePanelEnabled = viewModel::setEdgePanelEnabled,
                onSelectEdgePanelSide = viewModel::setEdgePanelSide,
                onSetShowAlphabetIndex = viewModel::setShowAlphabetIndex,
                onOpenVaultPinSetup = viewModel::openVaultPinSetup,
                onCreateFolder = { name -> viewModel.createFolder(name) },
                onCycleSwipeDown = { viewModel.setSwipeDownAction(nextGestureAction(state.settings.swipeDownAction)) },
                onCycleSwipeUp = { viewModel.setSwipeUpAction(nextGestureAction(state.settings.swipeUpAction)) },
                onCycleDoubleTap = { viewModel.setDoubleTapAction(nextGestureAction(state.settings.doubleTapAction)) }
            )
        }

        // Feature 5a: Biometric + PIN Vault Lock Overlay
        AnimatedVisibility(
            visible = state.isVaultPromptOpen || state.isVaultSetupOpen,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)),
            exit = fadeOut()
        ) {
            VaultLockOverlay(
                isSetupMode = state.isVaultSetupOpen,
                expectedPin = state.settings.vaultPin,
                glassStyle = glassStyle,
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
                folders = state.folders,
                onDismiss = viewModel::closeAppOptions,
                onLaunch = { viewModel.launchApp(selectedApp) },
                onTogglePin = { viewModel.togglePinApp(selectedApp) },
                onAssignCategory = { cat -> viewModel.assignCategory(selectedApp, cat) },
                onAssignDoubleTap = { pkg -> viewModel.assignDoubleTapShortcut(selectedApp.packageName, pkg) },
                onToggleAppInFolder = viewModel::toggleAppInFolder,
                onCreateFolderWithApp = { name, pkg -> viewModel.createFolder(name, pkg) },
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
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
        )
    }
}

@Composable
private fun LauncherPagerContent(
    pagerState: PagerState,
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    onNavigatePage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 0,
        modifier = modifier.fillMaxSize()
    ) { page ->
        when (page) {
            0 -> FocusHubScreen(
                glassStyle = state.settings.glassStyle,
                devicePulse = state.devicePulse,
                quickNotes = state.quickNotes,
                focusDurationMinutes = state.focusDurationMinutes,
                focusRemainingSeconds = state.focusRemainingSeconds,
                focusRunning = state.focusRunning,
                oneHandedMode = state.settings.oneHandedMode,
                onSetFocusDuration = viewModel::setFocusDuration,
                onToggleFocusTimer = viewModel::toggleFocusTimer,
                onResetFocusTimer = viewModel::resetFocusTimer,
                onAddNote = viewModel::addQuickNote,
                onToggleNote = viewModel::toggleNoteCompleted,
                onDeleteNote = viewModel::deleteQuickNote,
                onToggleTorch = viewModel::toggleTorch,
                onVolumeChange = viewModel::setMediaVolume,
                onSystemAction = viewModel::executeSystemAction
            )

            1 -> HomeScreen(
                settings = state.settings,
                allApps = state.allApps,
                homeApps = state.homeApps,
                folders = state.folders,
                quickNotes = state.quickNotes,
                doubleTapShortcuts = state.doubleTapShortcuts,
                devicePulse = state.devicePulse,
                focusRunning = state.focusRunning,
                focusRemainingSeconds = state.focusRemainingSeconds,
                onToggleFocusTimer = viewModel::toggleFocusTimer,
                onToggleNoteCompleted = viewModel::toggleNoteCompleted,
                onSelectProfile = { profile -> viewModel.applyHomeProfile(profile) },
                onToggleOneHanded = { viewModel.setOneHandedMode(!state.settings.oneHandedMode) },
                onOpenFolder = viewModel::openFolder,
                onCreateFolder = { name -> viewModel.createFolder(name) },
                onToggleTorch = viewModel::toggleTorch,
                onLaunchApp = viewModel::launchApp,
                onLaunchPackage = viewModel::launchPackageByName,
                onLongPressApp = viewModel::openAppOptions,
                onOpenSearch = { viewModel.openSearch() },
                onOpenStudio = viewModel::openStudio,
                onOpenDrawer = { onNavigatePage(2) },
                onOpenFocusHub = { onNavigatePage(0) },
                onSwipeDown = { viewModel.triggerGesture(state.settings.swipeDownAction) },
                onSwipeUp = { viewModel.triggerGesture(state.settings.swipeUpAction) },
                onDoubleTapCanvas = { viewModel.triggerGesture(state.settings.doubleTapAction) }
            )

            2 -> AppDrawerScreen(
                settings = state.settings,
                selectedCategory = state.selectedCategory,
                availableCategories = state.availableCategories,
                drawerApps = state.drawerApps,
                doubleTapShortcuts = state.doubleTapShortcuts,
                isVaultProtected = state.settings.vaultPin.isNotEmpty(),
                onLockVault = viewModel::lockVault,
                onSelectCategory = viewModel::selectCategory,
                onCycleSort = viewModel::cycleDrawerSortMode,
                onOpenSearch = { viewModel.openSearch() },
                onLaunchApp = viewModel::launchApp,
                onLaunchPackage = viewModel::launchPackageByName,
                onLongPressApp = viewModel::openAppOptions
            )
        }
    }
}

/**
 * iOS Liquid Glass Floating Capsule Dock × Material 3 Expressive Morphing Active Pill.
 */
@Composable
private fun ExpressiveFloatingBottomDock(
    currentPage: Int,
    glassStyle: GlassStyle,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        ExpressiveGlassSurface(
            glassStyle = glassStyle,
            shape = RoundedCornerShape(36.dp),
            tintColor = scheme.surfaceContainerHigh,
            alphaOverride = (glassStyle.surfaceAlpha + 0.14f).coerceAtMost(0.92f),
            borderWidth = 1.2.dp
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                launcherDestinations.forEach { dest ->
                    val selected = currentPage == dest.pageIndex
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) scheme.primary else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "dock_pill_bg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                        label = "dock_pill_fg"
                    )
                    val cornerRadius by animateDpAsState(
                        targetValue = if (selected) 26.dp else 18.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "dock_pill_corner"
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(cornerRadius))
                            .background(pillBg)
                            .clickable { onSelectPage(dest.pageIndex) }
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                            .testTag(dest.tag)
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = stringResource(dest.labelRes),
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(dest.labelRes),
                                style = MaterialTheme.typography.labelLarge,
                                color = contentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun nextGestureAction(current: GestureAction): GestureAction {
    val all = GestureAction.entries
    return all[(all.indexOf(current) + 1) % all.size]
}
