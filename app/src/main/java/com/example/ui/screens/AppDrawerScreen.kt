package com.example.ui.screens

import android.graphics.Rect
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppInfo
import com.example.model.LauncherSettings
import com.example.ui.components.ExpressiveAppIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Kroma 2026 App Drawer:
 * - Clean tonal Material 3 Expressive canvas (no glass box wrapping the grid, no heavy full-screen blur).
 * - Fixed pill search bar at the top filtering installed apps instantly.
 * - 4 or 5 columns with compact icons.
 * - Discreet A–Z index rail only (no competing category sidebar).
 */
@Composable
fun AppDrawerScreen(
    settings: LauncherSettings,
    drawerApps: List<AppInfo>,
    query: String,
    doubleTapShortcuts: Map<String, String>,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    val letterIndexMap = remember(drawerApps) {
        val map = LinkedHashMap<Char, Int>()
        drawerApps.forEachIndexed { idx, app ->
            val first = app.label.trim().firstOrNull()?.uppercaseChar() ?: '#'
            val key = if (first in 'A'..'Z') first else '#'
            if (key !in map) map[key] = idx
        }
        map
    }
    val letters = remember(letterIndexMap) { letterIndexMap.keys.toList() }
    val showIndex = query.isBlank() && letters.size >= 3

    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var railHeightPx by remember { mutableIntStateOf(1) }

    LaunchedEffect(activeLetter) {
        if (activeLetter != null) {
            delay(750L)
            activeLetter = null
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(scheme.surface.copy(alpha = 0.96f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("app_drawer_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            // Subtle pull-down drag handle to dismiss the drawer smoothly
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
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
                        .clip(CircleShape)
                        .background(scheme.onSurfaceVariant.copy(alpha = 0.28f))
                )
            }

            // Fixed pill search bar at the top
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainerHigh)
                    .padding(start = 16.dp, end = 6.dp)
                    .testTag("drawer_search_pill")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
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
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 4 or 5 column direct app grid (no glass card container) + discreet A–Z index
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val columns = if (maxWidth >= 460.dp) 5 else 4
                val iconDp = (46f * settings.iconScale).dp

                if (drawerApps.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = scheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (query.isNotBlank()) "Sin coincidencias para \"$query\"" else "Sin aplicaciones",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(columns),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = if (showIndex) 32.dp else 16.dp,
                            top = 8.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(drawerApps, key = { it.componentKey }) { app ->
                            val secondaryPkg = doubleTapShortcuts[app.packageName]
                            ExpressiveAppIcon(
                                app = app,
                                iconShapeStyle = settings.iconShapeStyle,
                                iconSize = iconDp,
                                showLabel = true,
                                overWallpaper = false,
                                themedIcons = settings.themedIcons,
                                onClick = { onLaunchApp(app, null, null) },
                                onClickWithBounds = { view, rect -> onLaunchApp(app, view, rect) },
                                onDoubleClick = secondaryPkg?.let { pkg -> { onLaunchPackage(pkg) } },
                                onLongClick = { onLongPressApp(app) }
                            )
                        }
                    }

                    if (showIndex) {
                        // Discreet, slim alphabetical index rail on the right edge
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 4.dp, top = 16.dp, bottom = 24.dp)
                                .width(22.dp)
                                .fillMaxHeight()
                                .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
                                .pointerInput(letters) {
                                    detectVerticalDragGestures { change, _ ->
                                        change.consume()
                                        val frac = (change.position.y / railHeightPx.toFloat()).coerceIn(0f, 0.999f)
                                        val idx = (frac * letters.size).toInt().coerceIn(0, letters.lastIndex)
                                        val letter = letters[idx]
                                        if (activeLetter != letter) {
                                            activeLetter = letter
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val targetAppIdx = letterIndexMap[letter] ?: 0
                                            scope.launch { gridState.scrollToItem(targetAppIdx) }
                                        }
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
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val targetAppIdx = letterIndexMap[letter] ?: 0
                                            scope.launch { gridState.animateScrollToItem(targetAppIdx) }
                                        }
                                ) {
                                    Text(
                                        text = letter.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        color = if (isCurrent) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.56f)
                                    )
                                }
                            }
                        }
                    }

                    // Clean tonal spring-animated letter badge while scrubbing A–Z
                    androidx.compose.animation.AnimatedVisibility(
                        visible = activeLetter != null,
                        enter = scaleIn(
                            initialScale = 0.6f,
                            animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium)
                        ),
                        exit = scaleOut(
                            targetScale = 0.6f,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium)
                        ),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(scheme.primaryContainer)
                        ) {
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
}
