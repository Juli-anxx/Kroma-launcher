package com.example.ui.screens

import android.graphics.Rect
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.model.AppNotificationBadge
import com.example.model.DrawerSurfaceStyle
import com.example.model.LauncherSettings
import com.example.ui.components.DrawerTranslucentBackdrop
import com.example.ui.components.ExpressiveAppIcon
import com.example.ui.components.KromaMaterialRole
import com.example.ui.components.KromaMaterialSurface
import com.example.ui.theme.AdaptiveFlexText
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/**
 * Kroma Expressive App Drawer:
 * - Clean tonal M3 Expressive canvas (no glass box wrapping the grid).
 * - Fixed top pill search bar.
 * - Expressive FilterChip auto-category strip (Social, Media, Trabajo, Finanzas, Juegos, Web, Útiles, Sistema).
 * - On-device time-of-day suggestions strip ("Para tu mañana / tarde / noche") above the grid.
 * - Live magnifying A–Z index rail with 1.6x/1.3x/1.1x fastSpatialSpec magnification + haptic ticks.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppDrawerScreen(
    isLoading: Boolean,
    settings: LauncherSettings,
    drawerApps: List<AppInfo>,
    suggestedApps: List<AppInfo> = emptyList(),
    suggestedHeaderLabel: String = "",
    availableCategories: List<AppCategory>,
    selectedCategory: AppCategory,
    query: String,
    doubleTapShortcuts: Map<String, String>,
    notificationBadgesFlow: StateFlow<Map<String, AppNotificationBadge>>? = null,
    drawerProgressProvider: () -> Float = { 1f },
    onSelectCategory: (AppCategory) -> Unit,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onAddAppToHome: (AppInfo) -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val dragToHomeThresholdPx = remember(density) { with(density) { 48.dp.toPx() } }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    val showSuggestionsHeader = settings.showDrawerSuggestions &&
        query.isBlank() &&
        selectedCategory == AppCategory.ALL &&
        suggestedApps.isNotEmpty()
    val headerOffset = if (showSuggestionsHeader) 1 else 0

    val letterIndexMap = remember(drawerApps, headerOffset) {
        val map = LinkedHashMap<Char, Int>()
        drawerApps.forEachIndexed { idx, app ->
            val first = app.label.trim().firstOrNull()?.uppercaseChar() ?: '#'
            val key = if (first in 'A'..'Z') first else '#'
            if (key !in map) map[key] = idx + headerOffset
        }
        map
    }
    val letters = remember(letterIndexMap) { letterIndexMap.keys.toList() }
    val showIndex = settings.showAlphabetIndex && query.isBlank() && letters.size >= 3
    val isTranslucentSurface = settings.drawerSurfaceStyle != DrawerSurfaceStyle.SOLID

    var activeLetterIndex by remember { mutableStateOf<Int?>(null) }
    var isScrubbingIndex by remember { mutableStateOf(false) }
    var railHeightPx by remember { mutableIntStateOf(1) }

    val activeLetter = activeLetterIndex?.let { letters.getOrNull(it) }

    LaunchedEffect(activeLetterIndex, isScrubbingIndex) {
        if (activeLetterIndex != null && !isScrubbingIndex) {
            delay(650L)
            activeLetterIndex = null
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .testTag("app_drawer_screen")
    ) {
        DrawerTranslucentBackdrop(
            wallpaperPreset = settings.wallpaperPreset,
            customWallpaperUri = settings.customWallpaperUri,
            surfaceStyle = settings.drawerSurfaceStyle,
            materialStyle = settings.materialStyle,
            progressProvider = drawerProgressProvider,
            modifier = Modifier
                .fillMaxSize()
                .testTag("drawer_translucent_backdrop")
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .widthIn(max = 680.dp)
        ) {
            // Pull-down dismiss handle (48dp accessible touch target)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(KromaSpacing.touchTargetMin)
                    .pointerInput(Unit) {
                        var sum = 0f
                        detectVerticalDragGestures(
                            onDragStart = { sum = 0f },
                            onVerticalDrag = { _, delta -> sum += delta },
                            onDragEnd = {
                                if (sum > 48f) onClose()
                            }
                        )
                    }
                    .clickable(onClick = onClose)
                    .testTag("drawer_close_handle")
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(KromaPillShape)
                        .background(scheme.onSurfaceVariant.copy(alpha = 0.32f))
                )
            }

            // Fixed pill search bar at the top styled with active KromaMaterialSurface
            KromaMaterialSurface(
                shape = KromaPillShape,
                role = KromaMaterialRole.PILL,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KromaSpacing.md)
                    .testTag("drawer_search_pill")
            ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = KromaSpacing.md, end = KromaSpacing.xs)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_sym_search),
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                TextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar aplicaciones…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = scheme.primary
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (drawerApps.isNotEmpty()) {
                                onLaunchApp(drawerApps.first(), null, null)
                            }
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("drawer_search_field")
                )
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("drawer_search_clear")
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sym_close),
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            }

            // Expressive FilterChip auto-category strip with Google Sans Flex adaptive weight
            if (settings.showDrawerCategories && availableCategories.size > 1 && query.isBlank()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                    contentPadding = PaddingValues(
                        horizontal = KromaSpacing.md,
                        vertical = KromaSpacing.sm
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drawer_category_chips")
                ) {
                    items(availableCategories, key = { it.name }) { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectCategory(category)
                                scope.launch { gridState.animateScrollToItem(0) }
                            },
                            label = {
                                AdaptiveFlexText(
                                    text = category.shortName,
                                    active = selected,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(
                                        if (selected) R.drawable.ic_sym_check else category.iconRes
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            shape = if (selected) KromaPillShape else MaterialTheme.shapes.medium,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = if (isTranslucentSurface) {
                                    scheme.surfaceContainerLow.copy(alpha = 0.72f)
                                } else {
                                    Color.Transparent
                                },
                                selectedContainerColor = scheme.primaryContainer,
                                selectedLabelColor = scheme.onPrimaryContainer,
                                selectedLeadingIconColor = scheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("drawer_cat_${category.name.lowercase()}")
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(KromaSpacing.sm))
            }

            // 4 or 5 column direct app grid + live magnifying A–Z index rail
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val columns = if (maxWidth >= 480.dp) 5 else 4
                val iconDp = (46f * settings.iconScale).dp

                when {
                    isLoading && drawerApps.isEmpty() -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            LoadingIndicator(
                                color = scheme.primary,
                                modifier = Modifier.testTag("drawer_loading_indicator")
                            )
                        }
                    }

                    drawerApps.isEmpty() -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(KromaSpacing.xl)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_apps),
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(KromaSpacing.sm))
                            Text(
                                text = if (query.isNotBlank()) "Sin coincidencias para \"$query\"" else "Sin aplicaciones",
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            state = gridState,
                            columns = GridCells.Fixed(columns),
                            contentPadding = PaddingValues(
                                start = KromaSpacing.md,
                                end = if (showIndex) 40.dp else KromaSpacing.md,
                                top = KromaSpacing.sm,
                                bottom = KromaSpacing.lg
                            ),
                            verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.xs),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // On-device time-of-day smart suggestions card (zero cloud)
                            if (showSuggestionsHeader) {
                                item(
                                    key = "drawer_time_suggestions",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
                                    KromaMaterialSurface(
                                        shape = MaterialTheme.shapes.extraLarge,
                                        role = KromaMaterialRole.CARD,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = KromaSpacing.xs)
                                            .testTag("drawer_time_suggestions")
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                                            modifier = Modifier.padding(
                                                horizontal = KromaSpacing.md,
                                                vertical = KromaSpacing.md
                                            )
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.xs)
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_sym_timer),
                                                    contentDescription = null,
                                                    tint = scheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = suggestedHeaderLabel.ifBlank { "Sugeridas para ahora" },
                                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                                    color = scheme.onSurfaceVariant
                                                )
                                            }
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                suggestedApps.take(4).forEach { app ->
                                                    val secondaryPkg = doubleTapShortcuts[app.packageName]
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .pointerInput(app.packageName, dragToHomeThresholdPx) {
                                                                var dragY = 0f
                                                                var pinnedByDrag = false
                                                                detectDragGesturesAfterLongPress(
                                                                    onDragStart = {
                                                                        dragY = 0f
                                                                        pinnedByDrag = false
                                                                    },
                                                                    onDrag = { change, dragAmount ->
                                                                        dragY += dragAmount.y
                                                                        if (!pinnedByDrag && dragY < -dragToHomeThresholdPx) {
                                                                            pinnedByDrag = true
                                                                            change.consume()
                                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                            onAddAppToHome(app)
                                                                        }
                                                                    },
                                                                    onDragEnd = { dragY = 0f },
                                                                    onDragCancel = { dragY = 0f }
                                                                )
                                                            }
                                                    ) {
                                                        ExpressiveAppIcon(
                                                            app = app,
                                                            iconShapeStyle = settings.iconShapeStyle,
                                                            iconSize = iconDp,
                                                            showLabel = true,
                                                            overWallpaper = false,
                                                            themedIcons = settings.themedIcons,
                                                            notificationCount = app.notificationCount,
                                                            notificationBadgesFlow = notificationBadgesFlow,
                                                            showNotificationBadges = settings.showNotificationBadges,
                                                            onClick = { onLaunchApp(app, null, null) },
                                                            onClickWithBounds = { view, rect -> onLaunchApp(app, view, rect) },
                                                            onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                                                            onLongClick = { onLongPressApp(app) }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            items(drawerApps, key = { it.componentKey }) { app ->
                                val secondaryPkg = doubleTapShortcuts[app.packageName]
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.pointerInput(app.packageName, dragToHomeThresholdPx) {
                                        var dragY = 0f
                                        var pinnedByDrag = false
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                dragY = 0f
                                                pinnedByDrag = false
                                            },
                                            onDrag = { change, dragAmount ->
                                                dragY += dragAmount.y
                                                if (!pinnedByDrag && dragY < -dragToHomeThresholdPx) {
                                                    pinnedByDrag = true
                                                    change.consume()
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onAddAppToHome(app)
                                                }
                                            },
                                            onDragEnd = { dragY = 0f },
                                            onDragCancel = { dragY = 0f }
                                        )
                                    }
                                ) {
                                    ExpressiveAppIcon(
                                        app = app,
                                        iconShapeStyle = settings.iconShapeStyle,
                                        iconSize = iconDp,
                                        showLabel = true,
                                        overWallpaper = false,
                                        themedIcons = settings.themedIcons,
                                        notificationCount = app.notificationCount,
                                        notificationBadgesFlow = notificationBadgesFlow,
                                        showNotificationBadges = settings.showNotificationBadges,
                                        onClick = { onLaunchApp(app, null, null) },
                                        onClickWithBounds = { view, rect -> onLaunchApp(app, view, rect) },
                                        onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                                        onLongClick = { onLongPressApp(app) }
                                    )
                                }
                            }
                        }

                        if (showIndex) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = KromaSpacing.xs, top = KromaSpacing.md, bottom = KromaSpacing.lg)
                                    .width(34.dp)
                                    .fillMaxHeight()
                                    .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
                                    .pointerInput(letters) {
                                        detectVerticalDragGestures(
                                            onDragStart = { offset ->
                                                isScrubbingIndex = true
                                                val frac = (offset.y / railHeightPx.toFloat()).coerceIn(0f, 0.999f)
                                                val idx = (frac * letters.size).toInt().coerceIn(0, letters.lastIndex)
                                                if (activeLetterIndex != idx) {
                                                    activeLetterIndex = idx
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    val targetAppIdx = letterIndexMap[letters[idx]] ?: 0
                                                    scope.launch { gridState.animateScrollToItem(targetAppIdx) }
                                                }
                                            },
                                            onVerticalDrag = { change, _ ->
                                                change.consume()
                                                val frac = (change.position.y / railHeightPx.toFloat()).coerceIn(0f, 0.999f)
                                                val idx = (frac * letters.size).toInt().coerceIn(0, letters.lastIndex)
                                                if (activeLetterIndex != idx) {
                                                    activeLetterIndex = idx
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    val targetAppIdx = letterIndexMap[letters[idx]] ?: 0
                                                    scope.launch { gridState.animateScrollToItem(targetAppIdx) }
                                                }
                                            },
                                            onDragEnd = { isScrubbingIndex = false },
                                            onDragCancel = { isScrubbingIndex = false }
                                        )
                                    }
                                    .testTag("drawer_alphabet_index")
                            ) {
                                letters.forEachIndexed { idx, letter ->
                                    val dist = activeLetterIndex?.let { abs(it - idx) } ?: 99
                                    val targetScale = when (dist) {
                                        0 -> 1.6f
                                        1 -> 1.3f
                                        2 -> 1.1f
                                        else -> 1.0f
                                    }
                                    val targetShiftX = when (dist) {
                                        0 -> -14f
                                        1 -> -7f
                                        2 -> -3f
                                        else -> 0f
                                    }
                                    val animatedScale by animateFloatAsState(
                                        targetValue = targetScale,
                                        animationSpec = motion.fastSpatialSpec(),
                                        label = "idx_scale_$idx"
                                    )
                                    val animatedShiftX by animateFloatAsState(
                                        targetValue = targetShiftX,
                                        animationSpec = motion.fastSpatialSpec(),
                                        label = "idx_shift_$idx"
                                    )

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .clickable {
                                                activeLetterIndex = idx
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                val targetAppIdx = letterIndexMap[letter] ?: 0
                                                scope.launch { gridState.animateScrollToItem(targetAppIdx) }
                                            }
                                            .testTag("drawer_index_letter_$letter")
                                    ) {
                                        AdaptiveFlexText(
                                            text = letter.toString(),
                                            active = dist == 0,
                                            style = MaterialTheme.typography.labelSmall,
                                            inactiveWeight = if (dist == 1) 560f else 440f,
                                            activeWeight = 760f,
                                            color = if (dist == 0) {
                                                scheme.primary
                                            } else if (dist == 1) {
                                                scheme.onSurface
                                            } else {
                                                scheme.onSurfaceVariant.copy(alpha = 0.72f)
                                            },
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = animatedScale
                                                scaleY = animatedScale
                                                translationX = animatedShiftX
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = activeLetter != null,
                            enter = scaleIn(
                                initialScale = 0.55f,
                                animationSpec = motion.fastSpatialSpec()
                            ),
                            exit = scaleOut(
                                targetScale = 0.55f,
                                animationSpec = motion.fastSpatialSpec()
                            ),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .testTag("drawer_alphabet_bubble")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(MaterialTheme.shapes.extraLarge)
                                    .background(scheme.primaryContainer)
                            ) {
                                Text(
                                    text = (activeLetter ?: 'A').toString().uppercase(Locale.getDefault()),
                                    style = MaterialTheme.typography.displayMediumEmphasized,
                                    color = scheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
