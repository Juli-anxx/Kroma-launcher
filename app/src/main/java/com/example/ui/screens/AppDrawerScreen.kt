package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.model.CategoryBarPosition
import com.example.model.DrawerSortMode
import com.example.model.GlassStyle
import com.example.model.LauncherSettings
import com.example.ui.components.ExpressiveAppIcon
import com.example.ui.components.ExpressiveGlassSurface
import com.example.ui.theme.ExpressiveCloverShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AppDrawerScreen(
    settings: LauncherSettings,
    selectedCategory: AppCategory,
    availableCategories: List<AppCategory>,
    drawerApps: List<AppInfo>,
    doubleTapShortcuts: Map<String, String>,
    isVaultProtected: Boolean = false,
    onLockVault: () -> Unit = {},
    onSelectCategory: (AppCategory) -> Unit,
    onCycleSort: () -> Unit,
    onOpenSearch: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val glassStyle = settings.glassStyle
    val oneHandTopSpace by animateDpAsState(
        targetValue = if (settings.oneHandedMode) 76.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "drawer_one_hand_top"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp)
            .testTag("app_drawer_screen")
    ) {
        if (oneHandTopSpace > 2.dp) {
            Box(
                contentAlignment = Alignment.BottomStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(oneHandTopSpace)
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Cajón de Apps",
                    style = MaterialTheme.typography.headlineLarge,
                    color = scheme.onSurface.copy(alpha = 0.86f)
                )
            }
        }

        // Expressive Smart Category Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                ExpressiveGlassSurface(
                    glassStyle = glassStyle,
                    shape = ExpressiveCloverShape,
                    tintColor = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    alphaOverride = (glassStyle.surfaceAlpha + 0.22f).coerceAtMost(0.92f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = selectedCategory.icon,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = selectedCategory.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${drawerApps.size} apps • ${settings.drawerSortMode.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selectedCategory == AppCategory.HIDDEN && isVaultProtected) {
                    ExpressiveGlassSurface(
                        glassStyle = glassStyle,
                        shape = CircleShape,
                        tintColor = scheme.errorContainer,
                        contentColor = scheme.onErrorContainer,
                        onClick = onLockVault,
                        modifier = Modifier.testTag("drawer_lock_vault_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Bloquear bóveda",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Bloquear",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                ExpressiveGlassSurface(
                    glassStyle = glassStyle,
                    shape = CircleShape,
                    tintColor = scheme.surfaceContainerHigh,
                    contentColor = scheme.onSurface,
                    onClick = onCycleSort,
                    modifier = Modifier.testTag("drawer_sort_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Cambiar orden",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = settings.drawerSortMode.label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                ExpressiveGlassSurface(
                    glassStyle = glassStyle,
                    shape = CircleShape,
                    tintColor = scheme.surfaceContainerHigh,
                    contentColor = scheme.onSurface
                ) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("drawer_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_open_search)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (settings.categoryBarPosition) {
            CategoryBarPosition.LEFT -> {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    VerticalCategoryRail(
                        categories = availableCategories,
                        selectedCategory = selectedCategory,
                        glassStyle = glassStyle,
                        onSelectCategory = onSelectCategory,
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp)
                    )
                    DrawerAppsGrid(
                        apps = drawerApps,
                        settings = settings,
                        doubleTapShortcuts = doubleTapShortcuts,
                        onLaunchApp = onLaunchApp,
                        onLaunchPackage = onLaunchPackage,
                        onLongPressApp = onLongPressApp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            CategoryBarPosition.RIGHT -> {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    DrawerAppsGrid(
                        apps = drawerApps,
                        settings = settings,
                        doubleTapShortcuts = doubleTapShortcuts,
                        onLaunchApp = onLaunchApp,
                        onLaunchPackage = onLaunchPackage,
                        onLongPressApp = onLongPressApp,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalCategoryRail(
                        categories = availableCategories,
                        selectedCategory = selectedCategory,
                        glassStyle = glassStyle,
                        onSelectCategory = onSelectCategory,
                        modifier = Modifier.padding(start = 6.dp, end = 10.dp)
                    )
                }
            }

            CategoryBarPosition.BOTTOM -> {
                Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    DrawerAppsGrid(
                        apps = drawerApps,
                        settings = settings,
                        doubleTapShortcuts = doubleTapShortcuts,
                        onLaunchApp = onLaunchApp,
                        onLaunchPackage = onLaunchPackage,
                        onLongPressApp = onLongPressApp,
                        modifier = Modifier.weight(1f)
                    )
                    HorizontalCategoryBar(
                        categories = availableCategories,
                        selectedCategory = selectedCategory,
                        glassStyle = glassStyle,
                        onSelectCategory = onSelectCategory,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerAppsGrid(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    doubleTapShortcuts: Map<String, String>,
    onLaunchApp: (AppInfo) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    if (apps.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.fillMaxSize().padding(24.dp)
        ) {
            ExpressiveGlassSurface(
                glassStyle = settings.glassStyle,
                shape = RoundedCornerShape(30.dp),
                tintColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Sin apps en esta categoría",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Mantén pulsada una app para moverla aquí.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    val iconDp = (52f * settings.iconScale).dp
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme

    // Feature 5b: Smart Launcher Alphabet Index (A–Z)
    val letterIndexMap = remember(apps) {
        val map = LinkedHashMap<Char, Int>()
        apps.forEachIndexed { idx, app ->
            val first = app.label.trim().firstOrNull()?.uppercaseChar() ?: '#'
            val key = if (first in 'A'..'Z') first else '#'
            if (key !in map) map[key] = idx
        }
        map
    }
    val letters = remember(letterIndexMap) { letterIndexMap.keys.toList() }
    val showIndex = settings.showAlphabetIndex &&
        settings.drawerSortMode == DrawerSortMode.ALPHABETICAL &&
        letters.size >= 3

    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var railHeightPx by remember { mutableIntStateOf(1) }

    LaunchedEffect(activeLetter) {
        if (activeLetter != null) {
            delay(850L)
            activeLetter = null
        }
    }

    ExpressiveGlassSurface(
        glassStyle = settings.glassStyle,
        shape = RoundedCornerShape(34.dp),
        tintColor = scheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(minSize = 80.dp),
                contentPadding = PaddingValues(
                    start = 10.dp,
                    end = if (showIndex) 34.dp else 10.dp,
                    top = 14.dp,
                    bottom = 14.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(apps, key = { it.componentKey }) { app ->
                    val secondaryPkg = doubleTapShortcuts[app.packageName]
                    ExpressiveAppIcon(
                        app = app,
                        iconShapeStyle = settings.iconShapeStyle,
                        iconSize = iconDp,
                        showLabel = true,
                        themedIcons = settings.themedIcons,
                        glassStyle = settings.glassStyle,
                        hasDoubleTapShortcut = secondaryPkg != null,
                        onClick = { onLaunchApp(app) },
                        onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                        onLongClick = { onLongPressApp(app) }
                    )
                }
            }

            if (showIndex) {
                // Sleek vertical A–Z glass fast-scroller rail
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp, top = 12.dp, bottom = 12.dp)
                        .width(26.dp)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(scheme.surfaceContainerHighest.copy(alpha = 0.42f))
                        .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
                        .pointerInput(letters) {
                            detectVerticalDragGestures { change, _ ->
                                change.consume()
                                val frac = (change.position.y / railHeightPx.toFloat()).coerceIn(0f, 0.999f)
                                val idx = (frac * letters.size).toInt().coerceIn(0, letters.lastIndex)
                                val letter = letters[idx]
                                activeLetter = letter
                                val targetAppIdx = letterIndexMap[letter] ?: 0
                                scope.launch { gridState.scrollToItem(targetAppIdx) }
                            }
                        }
                        .testTag("drawer_alphabet_index")
                ) {
                    letters.forEach { letter ->
                        val isCurrent = activeLetter == letter
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clickable {
                                    activeLetter = letter
                                    val targetAppIdx = letterIndexMap[letter] ?: 0
                                    scope.launch { gridState.animateScrollToItem(targetAppIdx) }
                                }
                        ) {
                            Text(
                                text = letter.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                color = if (isCurrent) scheme.primary else scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Floating Liquid Glass letter bubble during A–Z jump
            androidx.compose.animation.AnimatedVisibility(
                visible = activeLetter != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                ExpressiveGlassSurface(
                    glassStyle = settings.glassStyle,
                    shape = ExpressiveCloverShape,
                    tintColor = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    alphaOverride = 0.94f,
                    modifier = Modifier.size(76.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = (activeLetter ?: 'A').toString().uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.displaySmall,
                            color = scheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalCategoryRail(
    categories: List<AppCategory>,
    selectedCategory: AppCategory,
    glassStyle: GlassStyle,
    onSelectCategory: (AppCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(32.dp),
        tintColor = scheme.surfaceContainerHigh,
        modifier = modifier
            .padding(vertical = 4.dp)
            .width(64.dp)
            .fillMaxHeight()
    ) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(categories, key = { it.name }) { category ->
                val selected = category == selectedCategory
                val bgColor by animateColorAsState(
                    targetValue = if (selected) scheme.primary else scheme.surfaceContainerHighest.copy(alpha = 0.40f),
                    label = "rail_bg"
                )
                val fgColor by animateColorAsState(
                    targetValue = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                    label = "rail_fg"
                )
                val cornerRadius by animateDpAsState(
                    targetValue = if (selected) 16.dp else 26.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "rail_shape"
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(cornerRadius))
                        .background(bgColor)
                        .clickable { onSelectCategory(category) }
                        .testTag("category_tab_${category.name}")
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.displayName,
                        tint = fgColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HorizontalCategoryBar(
    categories: List<AppCategory>,
    selectedCategory: AppCategory,
    glassStyle: GlassStyle,
    onSelectCategory: (AppCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(32.dp),
        tintColor = scheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth()
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
        ) {
            items(categories, key = { it.name }) { category ->
                val selected = category == selectedCategory
                val bgColor by animateColorAsState(
                    targetValue = if (selected) scheme.primary else scheme.surfaceContainerHighest.copy(alpha = 0.40f),
                    label = "hbar_bg"
                )
                val fgColor by animateColorAsState(
                    targetValue = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                    label = "hbar_fg"
                )
                val cornerRadius by animateDpAsState(
                    targetValue = if (selected) 18.dp else 26.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "hbar_shape"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(cornerRadius))
                        .background(bgColor)
                        .clickable { onSelectCategory(category) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("category_tab_${category.name}")
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.displayName,
                        tint = fgColor,
                        modifier = Modifier.size(18.dp)
                    )
                    if (selected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = category.shortName,
                            style = MaterialTheme.typography.labelLarge,
                            color = fgColor
                        )
                    }
                }
            }
        }
    }
}
