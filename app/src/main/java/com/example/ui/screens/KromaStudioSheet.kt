package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.InstalledIconPack
import com.example.model.LauncherSettings
import com.example.model.WallpaperPreset
import com.example.ui.theme.AdaptiveFlexText
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import kotlinx.coroutines.launch

private enum class StudioSection(
    val label: String,
    @DrawableRes val iconRes: Int,
    val tabTag: String,
    val firstItemIndex: Int
) {
    INICIO("Inicio", R.drawable.ic_sym_home_filled, "studio_tab_inicio", 0),
    CAJON("Cajón", R.drawable.ic_sym_apps, "studio_tab_cajon", 6),
    ISLA("Isla", R.drawable.ic_sym_music_note, "studio_tab_isla", 8),
    GESTOS("Gestos y Modos", R.drawable.ic_sym_layers, "studio_tab_gestos", 10),
    SISTEMA("Sistema", R.drawable.ic_sym_tune, "studio_tab_sistema", 13)
}

/**
 * Kroma Complete Five-Section Expressive Settings:
 * 1. Inicio (Fondo, Tema & Reloj Google Sans Flex, Buscador inferior, Iconos)
 * 2. Cajón (Superficie translúcida/sólida/auto, Orden, Sugerencias, Categorías, Índice A–Z)
 * 3. Isla (Interruptor maestro + filtros de Medios, Enfoque, Eventos, Batería/Linterna)
 * 4. Gestos y Modos (Casa/Trabajo/Noche + horario, Panel Edge, Deslizar, Doble toque, Pellizco, Dock)
 * 5. Sistema (Launcher predeterminado, Calendario, Bóveda con PIN, Copia de seguridad JSON)
 *
 * Every control applies live, persists in DataStore + JSON backup, and uses AdaptiveFlexText
 * so active section tabs and selected options thicken via Google Sans Flex's real `wght` axis.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun KromaStudioOverlay(
    settings: LauncherSettings,
    installedIconPacks: List<InstalledIconPack> = emptyList(),
    hasCalendarPermission: Boolean = false,
    initialTab: Int = 0,
    actions: KromaStudioActions,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = actions.onClose)

    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val clampedInitial = initialTab.coerceIn(0, StudioSection.entries.lastIndex)
    var selectedRailIndex by rememberSaveable(initialTab) { mutableIntStateOf(clampedInitial) }

    val listState = rememberLazyListState()
    val tabsListState = rememberLazyListState()

    LaunchedEffect(clampedInitial) {
        val target = StudioSection.entries[clampedInitial].firstItemIndex
        if (target > 0) {
            listState.scrollToItem(target)
        }
    }

    val activeScrollSection by remember {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            StudioSection.entries.lastOrNull { firstIdx >= it.firstItemIndex } ?: StudioSection.INICIO
        }
    }

    LaunchedEffect(activeScrollSection) {
        tabsListState.animateScrollToItem(activeScrollSection.ordinal)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            actions.onPickCustomWallpaperUri(uri.toString())
        }
    }

    val handleWallpaperClick: (WallpaperPreset) -> Unit = { preset ->
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (preset == WallpaperPreset.CUSTOM_PHOTO) {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } else {
            actions.onSelectWallpaper(preset)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .testTag("kroma_studio_overlay"),
        containerColor = scheme.surface,
        topBar = {
            MediumFlexibleTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.studio_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                subtitle = {
                    Text(
                        text = stringResource(R.string.studio_subtitle),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            actions.onClose()
                        },
                        modifier = Modifier.testTag("studio_close_button")
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sym_close),
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = scheme.surface,
                    scrolledContainerColor = scheme.surfaceContainerLow,
                    titleContentColor = scheme.onSurface,
                    navigationIconContentColor = scheme.onSurface
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            val isWide = maxWidth >= 600.dp

            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = scheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .testTag("studio_navigation_rail")
                    ) {
                        Spacer(modifier = Modifier.height(KromaSpacing.md))
                        StudioSection.entries.forEachIndexed { idx, section ->
                            val selected = selectedRailIndex == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedRailIndex = idx
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(section.iconRes),
                                        contentDescription = section.label
                                    )
                                },
                                label = {
                                    AdaptiveFlexText(
                                        text = section.label,
                                        active = selected,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag(section.tabTag)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 680.dp)
                                .testTag("studio_list"),
                            contentPadding = PaddingValues(horizontal = KromaSpacing.lg, vertical = KromaSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
                        ) {
                            when (StudioSection.entries[selectedRailIndex]) {
                                StudioSection.INICIO -> {
                                    item {
                                        WallpaperCarouselSection(
                                            selectedPreset = settings.wallpaperPreset,
                                            onSelectWallpaper = handleWallpaperClick
                                        )
                                    }
                                    item {
                                        MaterialSelectorSection(
                                            selectedStyle = settings.materialStyle,
                                            onSelectMaterialStyle = actions.onSelectMaterialStyle
                                        )
                                    }
                                    item {
                                        ThemeAndClockSection(
                                            settings = settings,
                                            onSelectThemeMode = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                actions.onSelectThemeMode(it)
                                            },
                                            onSelectClockStyle = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                actions.onSelectClockStyle(it)
                                            },
                                            onSetShowLiveLineOnHome = actions.onSetShowLiveLineOnHome
                                        )
                                    }
                                    item {
                                        BottomSearchSettingsSection(
                                            settings = settings,
                                            onSetShowSearchPill = actions.onSetShowSearchPillOnHome,
                                            onSelectPosition = actions.onSelectSearchBarPosition,
                                            onSelectIntensity = actions.onSelectSearchPillIntensity
                                        )
                                    }
                                    item {
                                        IconsCustomizationSection(
                                            settings = settings,
                                            installedIconPacks = installedIconPacks,
                                            onSelectIconShape = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                actions.onSelectIconShape(it)
                                            },
                                            onSelectIconPack = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                actions.onSelectIconPack(it)
                                            },
                                            onSetIconScale = actions.onSetIconScale,
                                            onSetShowHomeLabels = actions.onSetShowHomeLabels,
                                            onSetThemedIcons = actions.onSetThemedIcons
                                        )
                                    }
                                }

                                StudioSection.CAJON -> {
                                    item {
                                        DrawerSettingsSection(
                                            settings = settings,
                                            onSelectSurfaceStyle = actions.onSelectDrawerSurfaceStyle,
                                            onSelectSortMode = actions.onSelectDrawerSortMode,
                                            onSetShowSuggestions = actions.onSetShowDrawerSuggestions,
                                            onSetShowCategories = actions.onSetShowDrawerCategories,
                                            onSetShowAlphabetIndex = actions.onSetShowAlphabetIndex
                                        )
                                    }
                                }

                                StudioSection.ISLA -> {
                                    item {
                                        IslandSettingsSection(
                                            settings = settings,
                                            onSetIslandEnabled = actions.onSetIslandEnabled,
                                            onSetIslandShowMedia = actions.onSetIslandShowMedia,
                                            onSetIslandShowFocus = actions.onSetIslandShowFocus,
                                            onSetIslandShowCalendar = actions.onSetIslandShowCalendar,
                                            onSetIslandShowChargingAndTorch = actions.onSetIslandShowChargingAndTorch,
                                            onOpenFocusSheet = actions.onOpenFocusSheet
                                        )
                                    }
                                }

                                StudioSection.GESTOS -> {
                                    item {
                                        ModesSection(
                                            activeProfile = settings.activeProfile,
                                            autoProfileByTime = settings.autoProfileByTime,
                                            onSelectProfile = actions.onSelectProfile,
                                            onSetAutoProfileByTime = actions.onSetAutoProfileByTime
                                        )
                                    }
                                    item {
                                        GesturesAndEdgeSection(
                                            settings = settings,
                                            onSetEdgePanelEnabled = actions.onSetEdgePanelEnabled,
                                            onSetEdgePanelSide = actions.onSetEdgePanelSide,
                                            onSetSwipeDownAction = actions.onSetSwipeDownAction,
                                            onSetDoubleTapAction = actions.onSetDoubleTapAction,
                                            onSetPinchAction = actions.onSetPinchAction,
                                            onSetDockSwipeCyclesMode = actions.onSetDockSwipeCyclesMode
                                        )
                                    }
                                }

                                StudioSection.SISTEMA -> {
                                    item {
                                        SystemIntegrationSection(
                                            settings = settings,
                                            hasCalendarPermission = hasCalendarPermission,
                                            onSetDefaultLauncher = actions.onSetDefaultLauncher,
                                            onRequestCalendarPermission = actions.onRequestCalendarPermission,
                                            onOpenVaultPinSetup = actions.onOpenVaultPinSetup
                                        )
                                    }
                                    item {
                                        BackupRestoreSection(
                                            onExportBackup = actions.onExportBackup,
                                            onImportBackup = actions.onImportBackup
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Pinned 5-section pill strip with live Google Sans Flex weight animation
                    LazyRow(
                        state = tabsListState,
                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                        contentPadding = PaddingValues(horizontal = KromaSpacing.lg, vertical = KromaSpacing.xs),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(scheme.surface)
                            .testTag("studio_section_tabs")
                    ) {
                        itemsIndexed(StudioSection.entries, key = { _, s -> s.name }) { _, section ->
                            val selected = activeScrollSection == section
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch {
                                        listState.animateScrollToItem(section.firstItemIndex)
                                    }
                                },
                                label = {
                                    AdaptiveFlexText(
                                        text = section.label,
                                        active = selected,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(section.iconRes),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                shape = if (selected) KromaPillShape else MaterialTheme.shapes.medium,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = scheme.primaryContainer,
                                    selectedLabelColor = scheme.onPrimaryContainer,
                                    selectedLeadingIconColor = scheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag(section.tabTag)
                            )
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .testTag("studio_list"),
                        contentPadding = PaddingValues(horizontal = KromaSpacing.lg, vertical = KromaSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
                    ) {
                        // --- 1. INICIO (indices 0..5) ---
                        item(key = "header_inicio") {
                            StudioSectionHeader(
                                title = "Inicio",
                                subtitle = "Fondo, material de superficies, reloj editorial, buscador e iconos",
                                tag = "studio_section_inicio"
                            )
                        }
                        item(key = "wallpapers") {
                            WallpaperCarouselSection(
                                selectedPreset = settings.wallpaperPreset,
                                onSelectWallpaper = handleWallpaperClick
                            )
                        }
                        item(key = "material_selector") {
                            MaterialSelectorSection(
                                selectedStyle = settings.materialStyle,
                                onSelectMaterialStyle = actions.onSelectMaterialStyle
                            )
                        }
                        item(key = "theme_clock") {
                            ThemeAndClockSection(
                                settings = settings,
                                onSelectThemeMode = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    actions.onSelectThemeMode(it)
                                },
                                onSelectClockStyle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    actions.onSelectClockStyle(it)
                                },
                                onSetShowLiveLineOnHome = actions.onSetShowLiveLineOnHome
                            )
                        }
                        item(key = "bottom_search") {
                            BottomSearchSettingsSection(
                                settings = settings,
                                onSetShowSearchPill = actions.onSetShowSearchPillOnHome,
                                onSelectPosition = actions.onSelectSearchBarPosition,
                                onSelectIntensity = actions.onSelectSearchPillIntensity
                            )
                        }
                        item(key = "icons") {
                            IconsCustomizationSection(
                                settings = settings,
                                installedIconPacks = installedIconPacks,
                                onSelectIconShape = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    actions.onSelectIconShape(it)
                                },
                                onSelectIconPack = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    actions.onSelectIconPack(it)
                                },
                                onSetIconScale = actions.onSetIconScale,
                                onSetShowHomeLabels = actions.onSetShowHomeLabels,
                                onSetThemedIcons = actions.onSetThemedIcons
                            )
                        }

                        // --- 2. CAJÓN (indices 5..6) ---
                        item(key = "header_cajon") {
                            StudioSectionHeader(
                                title = "Cajón",
                                subtitle = "Translucidez adaptativa, orden y ayudas rápidas",
                                tag = "studio_section_cajon"
                            )
                        }
                        item(key = "drawer_settings") {
                            DrawerSettingsSection(
                                settings = settings,
                                onSelectSurfaceStyle = actions.onSelectDrawerSurfaceStyle,
                                onSelectSortMode = actions.onSelectDrawerSortMode,
                                onSetShowSuggestions = actions.onSetShowDrawerSuggestions,
                                onSetShowCategories = actions.onSetShowDrawerCategories,
                                onSetShowAlphabetIndex = actions.onSetShowAlphabetIndex
                            )
                        }

                        // --- 3. ISLA (indices 7..8) ---
                        item(key = "header_isla") {
                            StudioSectionHeader(
                                title = "Isla",
                                subtitle = "Controla qué eventos aparecen en la Isla Kroma",
                                tag = "studio_section_isla"
                            )
                        }
                        item(key = "island_settings") {
                            IslandSettingsSection(
                                settings = settings,
                                onSetIslandEnabled = actions.onSetIslandEnabled,
                                onSetIslandShowMedia = actions.onSetIslandShowMedia,
                                onSetIslandShowFocus = actions.onSetIslandShowFocus,
                                onSetIslandShowCalendar = actions.onSetIslandShowCalendar,
                                onSetIslandShowChargingAndTorch = actions.onSetIslandShowChargingAndTorch,
                                onOpenFocusSheet = actions.onOpenFocusSheet
                            )
                        }

                        // --- 4. GESTOS Y MODOS (indices 9..11) ---
                        item(key = "header_gestos") {
                            StudioSectionHeader(
                                title = "Gestos y Modos",
                                subtitle = "Perfiles por horario, atajos de gesto y panel Edge",
                                tag = "studio_section_gestos"
                            )
                        }
                        item(key = "modes") {
                            ModesSection(
                                activeProfile = settings.activeProfile,
                                autoProfileByTime = settings.autoProfileByTime,
                                onSelectProfile = actions.onSelectProfile,
                                onSetAutoProfileByTime = actions.onSetAutoProfileByTime
                            )
                        }
                        item(key = "gestures_edge") {
                            GesturesAndEdgeSection(
                                settings = settings,
                                onSetEdgePanelEnabled = actions.onSetEdgePanelEnabled,
                                onSetEdgePanelSide = actions.onSetEdgePanelSide,
                                onSetSwipeDownAction = actions.onSetSwipeDownAction,
                                onSetDoubleTapAction = actions.onSetDoubleTapAction,
                                onSetPinchAction = actions.onSetPinchAction,
                                onSetDockSwipeCyclesMode = actions.onSetDockSwipeCyclesMode
                            )
                        }

                        // --- 5. SISTEMA (indices 12..14) ---
                        item(key = "header_sistema") {
                            StudioSectionHeader(
                                title = "Sistema",
                                subtitle = "Launcher predeterminado, calendario, bóveda y respaldo",
                                tag = "studio_section_sistema"
                            )
                        }
                        item(key = "system_integration") {
                            SystemIntegrationSection(
                                settings = settings,
                                hasCalendarPermission = hasCalendarPermission,
                                onSetDefaultLauncher = actions.onSetDefaultLauncher,
                                onRequestCalendarPermission = actions.onRequestCalendarPermission,
                                onOpenVaultPinSetup = actions.onOpenVaultPinSetup
                            )
                        }
                        item(key = "backup_restore") {
                            BackupRestoreSection(
                                onExportBackup = actions.onExportBackup,
                                onImportBackup = actions.onImportBackup
                            )
                        }

                        item(key = "bottom_spacer") {
                            Spacer(modifier = Modifier.height(KromaSpacing.lg))
                        }
                    }
                }
            }
        }
    }
}
