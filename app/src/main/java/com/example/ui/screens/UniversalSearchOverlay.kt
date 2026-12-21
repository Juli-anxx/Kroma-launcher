package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppInfo
import com.example.model.GlassStyle
import com.example.model.IconShapeStyle
import com.example.model.QuickSystemAction
import com.example.ui.components.ExpressiveAppIcon
import com.example.ui.components.ExpressiveGlassSurface
import com.example.ui.theme.ExpressiveCloverShape
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.toComposeShape

@Composable
fun UniversalSearchOverlay(
    query: String,
    mathResult: String?,
    matchingApps: List<AppInfo>,
    matchingActions: List<QuickSystemAction>,
    recentApps: List<AppInfo>,
    iconShapeStyle: IconShapeStyle,
    themedIcons: Boolean,
    glassStyle: GlassStyle,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onExecuteAction: (String) -> Unit,
    onWebSearch: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val scheme = MaterialTheme.colorScheme
    val backdropAlpha = when (glassStyle) {
        GlassStyle.LIQUID -> 0.56f
        GlassStyle.FROSTED -> 0.72f
        GlassStyle.TONAL -> 0.92f
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(scheme.surface.copy(alpha = backdropAlpha))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("universal_search_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            // iOS Spotlight × M3 Expressive Frosted Glass Search Pill
            ExpressiveGlassSurface(
                glassStyle = glassStyle,
                shape = RoundedCornerShape(32.dp),
                tintColor = scheme.surfaceContainerHighest,
                alphaOverride = (glassStyle.surfaceAlpha + 0.24f).coerceAtMost(0.94f),
                borderWidth = 1.2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("search_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                    TextField(
                        value = query,
                        onValueChange = onQueryChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (matchingApps.isNotEmpty()) {
                                    onLaunchApp(matchingApps.first())
                                } else if (query.isNotBlank()) {
                                    onWebSearch(query)
                                }
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                            .testTag("search_text_field")
                    )
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("search_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (mathResult != null) {
                    item(key = "math_result") {
                        ExpressiveGlassSurface(
                            glassStyle = glassStyle,
                            shape = RoundedCornerShape(30.dp),
                            tintColor = scheme.primaryContainer,
                            contentColor = scheme.onPrimaryContainer,
                            alphaOverride = (glassStyle.surfaceAlpha + 0.28f).coerceAtMost(0.94f),
                            modifier = Modifier.fillMaxWidth().testTag("search_math_card")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(ExpressiveCloverShape)
                                        .background(scheme.primary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Calculate,
                                        contentDescription = null,
                                        tint = scheme.onPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "$query =",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = mathResult,
                                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFontFamily)
                                    )
                                }
                            }
                        }
                    }
                }

                if (query.isBlank()) {
                    if (recentApps.isNotEmpty()) {
                        item(key = "recent_header") {
                            Text(
                                text = "Sugerencias Spotlight",
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        item(key = "recent_row") {
                            ExpressiveGlassSurface(
                                glassStyle = glassStyle,
                                shape = RoundedCornerShape(30.dp),
                                tintColor = scheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
                                ) {
                                    items(recentApps, key = { it.componentKey }) { app ->
                                        ExpressiveAppIcon(
                                            app = app,
                                            iconShapeStyle = iconShapeStyle,
                                            iconSize = 50.dp,
                                            showLabel = true,
                                            themedIcons = themedIcons,
                                            glassStyle = glassStyle,
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { onLongPressApp(app) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "tip_card") {
                        ExpressiveGlassSurface(
                            glassStyle = glassStyle,
                            shape = RoundedCornerShape(28.dp),
                            tintColor = scheme.secondaryContainer,
                            contentColor = scheme.onSecondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Escribe una app, \"Wi-Fi\", \"Linterna\" o una operación como 45 * 12.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                } else {
                    if (matchingApps.isNotEmpty()) {
                        item(key = "apps_section") {
                            Text(
                                text = "Aplicaciones (${matchingApps.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        items(matchingApps, key = { it.componentKey }) { app ->
                            ExpressiveGlassSurface(
                                glassStyle = glassStyle,
                                shape = RoundedCornerShape(24.dp),
                                tintColor = scheme.surfaceContainerLow,
                                onClick = { onLaunchApp(app) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(iconShapeStyle.toComposeShape())
                                            .background(scheme.surfaceContainerHigh)
                                    ) {
                                        if (app.icon != null) {
                                            Image(
                                                bitmap = app.icon,
                                                contentDescription = app.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(iconShapeStyle.toComposeShape())
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.category.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (matchingActions.isNotEmpty()) {
                        item(key = "actions_section") {
                            Text(
                                text = "Acciones rápidas",
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        items(matchingActions, key = { it.id }) { action ->
                            ExpressiveGlassSurface(
                                glassStyle = glassStyle,
                                shape = RoundedCornerShape(24.dp),
                                tintColor = scheme.tertiaryContainer,
                                contentColor = scheme.onTertiaryContainer,
                                onClick = { onExecuteAction(action.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(scheme.tertiary)
                                    ) {
                                        Icon(
                                            imageVector = action.icon,
                                            contentDescription = null,
                                            tint = scheme.onTertiary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = action.title,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = action.subtitle,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "web_search_pill") {
                        ExpressiveGlassSurface(
                            glassStyle = glassStyle,
                            shape = RoundedCornerShape(26.dp),
                            tintColor = scheme.secondaryContainer,
                            contentColor = scheme.onSecondaryContainer,
                            onClick = { onWebSearch(query) },
                            modifier = Modifier.fillMaxWidth().testTag("search_web_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Icon(imageVector = Icons.Rounded.Public, contentDescription = null)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "${stringResource(R.string.search_web)}: \"$query\"",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
