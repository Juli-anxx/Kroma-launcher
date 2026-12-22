package com.example.ui.screens

import android.graphics.Rect
import android.view.View
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberContainedSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppInfo
import com.example.model.ContactSearchResult
import com.example.model.IconShapeStyle
import com.example.model.QuickSystemAction
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import com.example.ui.components.AppIconArtwork
import com.example.ui.components.ExpressiveAppIcon
import com.example.ui.components.KromaMaterialRole
import com.example.ui.components.KromaMaterialSurface
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.toComposeShape

private sealed interface ParsedQuickCommand {
    data class Call(val target: String) : ParsedQuickCommand
    data class Message(val target: String) : ParsedQuickCommand
    data class StartTimer(val minutes: Int) : ParsedQuickCommand
}

private fun parseQuickCommand(rawQuery: String): ParsedQuickCommand? {
    val q = rawQuery.trim()
    val lower = q.lowercase()
    return when {
        (lower.startsWith("llamar ") || lower.startsWith("call ")) && q.substringAfter(' ').isNotBlank() -> {
            val num = q.substringAfter(' ').trim()
            if (num.any { it.isDigit() }) ParsedQuickCommand.Call(num) else null
        }

        (lower.startsWith("mensaje ") || lower.startsWith("sms ")) && q.substringAfter(' ').isNotBlank() -> {
            val num = q.substringAfter(' ').trim()
            if (num.any { it.isDigit() }) ParsedQuickCommand.Message(num) else null
        }

        lower.startsWith("temporizador ") || lower.startsWith("timer ") || lower.startsWith("enfoque ") -> {
            val mins = Regex("\\d+").find(lower)?.value?.toIntOrNull()
            if (mins != null && mins in 1..180) ParsedQuickCommand.StartTimer(mins) else null
        }

        else -> null
    }
}

/**
 * Kroma Expressive Universal Search:
 * - Official Material 3 1.5.0 ExpandedFullScreenContainedSearchBar.
 * - Filters real apps, real Contacts (with Call & SMS actions), dynamic quick commands
 *   (llamar, mensaje, temporizador), instant calculator, real Android settings, and web fallback.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UniversalSearchOverlay(
    query: String,
    mathResult: String?,
    matchingApps: List<AppInfo>,
    matchingContacts: List<ContactSearchResult> = emptyList(),
    matchingActions: List<QuickSystemAction>,
    recentApps: List<AppInfo>,
    hasContactsPermission: Boolean = false,
    iconShapeStyle: IconShapeStyle,
    themedIcons: Boolean,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (AppInfo, View?, Rect?) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onExecuteAction: (String) -> Unit,
    onRequestContactsPermission: () -> Unit = {},
    onCallNumber: (String) -> Unit = {},
    onMessageNumber: (String) -> Unit = {},
    onStartQuickTimer: (Int) -> Unit = {},
    onWebSearch: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val scheme = MaterialTheme.colorScheme
    val focusRequester = remember { FocusRequester() }
    val searchBarState = rememberContainedSearchBarState(initialValue = SearchBarValue.Expanded)
    val parsedCommand = remember(query) { parseQuickCommand(query) }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    LaunchedEffect(searchBarState.currentValue) {
        if (searchBarState.currentValue == SearchBarValue.Collapsed) {
            onClose()
        }
    }

    KromaMaterialSurface(
        shape = RectangleShape,
        role = KromaMaterialRole.OVERLAY,
        modifier = modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true }
            .testTag("universal_search_overlay")
    ) {
        ExpandedFullScreenContainedSearchBar(
            state = searchBarState,
            colors = SearchBarDefaults.colors(
                containerColor = Color.Transparent,
                dividerColor = scheme.outlineVariant.copy(alpha = 0.35f)
            ),
            inputField = {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = {
                        when {
                            parsedCommand is ParsedQuickCommand.Call -> {
                                onCallNumber(parsedCommand.target)
                                onClose()
                            }
                            parsedCommand is ParsedQuickCommand.Message -> {
                                onMessageNumber(parsedCommand.target)
                                onClose()
                            }
                            parsedCommand is ParsedQuickCommand.StartTimer -> {
                                onStartQuickTimer(parsedCommand.minutes)
                                onClose()
                            }
                            matchingApps.isNotEmpty() -> {
                                onLaunchApp(matchingApps.first(), null, null)
                                onClose()
                            }
                            matchingContacts.isNotEmpty() -> {
                                onCallNumber(matchingContacts.first().phoneNumber)
                                onClose()
                            }
                            matchingActions.isNotEmpty() -> onExecuteAction(matchingActions.first().id)
                            query.isNotBlank() -> onWebSearch(query)
                        }
                    },
                    expanded = true,
                    onExpandedChange = { expanded ->
                        if (!expanded) onClose()
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("search_back_button")
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_arrow_back),
                                contentDescription = stringResource(R.string.cd_close)
                            )
                        }
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("search_clear_button")
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_sym_close),
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .focusRequester(focusRequester)
                        .semantics { traversalIndex = 0f }
                        .testTag("search_text_field")
                )
            },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    horizontal = KromaSpacing.md,
                    vertical = KromaSpacing.md
                ),
                verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding()
                    .semantics { traversalIndex = 1f }
            ) {
                if (query.isBlank()) {
                    if (recentApps.isNotEmpty()) {
                        item {
                            Text(
                                text = "Recientes",
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = KromaSpacing.xs)
                            )
                            Spacer(modifier = Modifier.height(KromaSpacing.sm))
                            Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = scheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = KromaSpacing.sm, vertical = KromaSpacing.md)
                                ) {
                                    recentApps.take(4).forEach { app ->
                                        ExpressiveAppIcon(
                                            app = app,
                                            iconShapeStyle = iconShapeStyle,
                                            iconSize = 50.dp,
                                            showLabel = true,
                                            overWallpaper = false,
                                            themedIcons = themedIcons,
                                            onClick = {
                                                onLaunchApp(app, null, null)
                                                onClose()
                                            },
                                            onClickWithBounds = { view, rect ->
                                                onLaunchApp(app, view, rect)
                                                onClose()
                                            },
                                            onLongClick = { onLongPressApp(app) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Accesos rápidos",
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = KromaSpacing.xs)
                        )
                        Spacer(modifier = Modifier.height(KromaSpacing.sm))
                        val quickHints = listOf(
                            Triple("wifi", "Wi-Fi", R.drawable.ic_sym_wifi),
                            Triple("bluetooth", "Bluetooth", R.drawable.ic_sym_bluetooth),
                            Triple("torch", "Linterna", R.drawable.ic_sym_flashlight),
                            Triple("default_home", "Launcher predeterminado", R.drawable.ic_sym_home)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            quickHints.forEachIndexed { idx, (id, label, iconRes) ->
                                SegmentedListItem(
                                    onClick = { onExecuteAction(id) },
                                    shapes = ListItemDefaults.segmentedShapes(index = idx, count = quickHints.size),
                                    colors = ListItemDefaults.segmentedColors(
                                        containerColor = scheme.surfaceContainerLow
                                    ),
                                    leadingContent = {
                                        Icon(
                                            painter = painterResource(iconRes),
                                            contentDescription = null,
                                            tint = scheme.primary
                                        )
                                    },
                                    trailingContent = {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sym_chevron_right),
                                            contentDescription = null,
                                            tint = scheme.onSurfaceVariant
                                        )
                                    },
                                    modifier = Modifier.testTag("search_quick_$id")
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleSmallEmphasized,
                                        color = scheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Instant Math Calculator Result
                    if (mathResult != null) {
                        item {
                            SegmentedListItem(
                                onClick = {},
                                shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
                                colors = ListItemDefaults.segmentedColors(
                                    containerColor = scheme.primaryContainer
                                ),
                                leadingContent = {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(KromaPillShape)
                                            .background(scheme.primary)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sym_calculate),
                                            contentDescription = null,
                                            tint = scheme.onPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                },
                                supportingContent = {
                                    Text(
                                        text = "$query =",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = scheme.onPrimaryContainer
                                    )
                                },
                                modifier = Modifier.testTag("search_math_card")
                            ) {
                                Text(
                                    text = mathResult,
                                    style = MaterialTheme.typography.headlineMediumEmphasized,
                                    color = scheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Dynamic Quick Command (llamar, mensaje, temporizador)
                    if (parsedCommand != null) {
                        item {
                            val (title, subtitle, iconRes, onAction) = when (parsedCommand) {
                                is ParsedQuickCommand.Call -> Quad(
                                    "Llamar a ${parsedCommand.target}",
                                    "Abrir marcador del sistema",
                                    R.drawable.ic_sym_call
                                ) {
                                    onCallNumber(parsedCommand.target)
                                    onClose()
                                }

                                is ParsedQuickCommand.Message -> Quad(
                                    "Enviar mensaje a ${parsedCommand.target}",
                                    "Abrir app de mensajes",
                                    R.drawable.ic_sym_chat
                                ) {
                                    onMessageNumber(parsedCommand.target)
                                    onClose()
                                }

                                is ParsedQuickCommand.StartTimer -> Quad(
                                    "Temporizador de ${parsedCommand.minutes} min",
                                    "Iniciar sesión en Isla Kroma",
                                    R.drawable.ic_sym_timer_filled
                                ) {
                                    onStartQuickTimer(parsedCommand.minutes)
                                    onClose()
                                }
                            }
                            SegmentedListItem(
                                onClick = onAction,
                                shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
                                colors = ListItemDefaults.segmentedColors(
                                    containerColor = scheme.primaryContainer
                                ),
                                leadingContent = {
                                    Icon(
                                        painter = painterResource(iconRes),
                                        contentDescription = null,
                                        tint = scheme.onPrimaryContainer
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                },
                                modifier = Modifier.testTag("search_quick_command_card")
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = scheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Matching Apps in SegmentedListItem group
                    if (matchingApps.isNotEmpty()) {
                        item {
                            Text(
                                text = "Aplicaciones",
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = KromaSpacing.xs)
                            )
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                matchingApps.forEachIndexed { idx, app ->
                                    SegmentedListItem(
                                        onClick = {
                                            onLaunchApp(app, null, null)
                                            onClose()
                                        },
                                        shapes = ListItemDefaults.segmentedShapes(index = idx, count = matchingApps.size),
                                        colors = ListItemDefaults.segmentedColors(
                                            containerColor = scheme.surfaceContainerLow
                                        ),
                                        leadingContent = {
                                            AppIconArtwork(
                                                app = app,
                                                shape = iconShapeStyle.toComposeShape(),
                                                size = 40.dp,
                                                themedIcons = themedIcons
                                            )
                                        },
                                        supportingContent = {
                                            Text(
                                                text = app.category.displayName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = scheme.onSurfaceVariant
                                            )
                                        },
                                        modifier = Modifier.testTag("search_app_${app.packageName}")
                                    ) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.titleSmallEmphasized,
                                            color = scheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Matching Real Contacts (or crisp permission CTA)
                    if (matchingContacts.isNotEmpty()) {
                        item {
                            Text(
                                text = "Contactos",
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = KromaSpacing.xs)
                            )
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                matchingContacts.forEachIndexed { idx, contact ->
                                    SegmentedListItem(
                                        onClick = {
                                            onCallNumber(contact.phoneNumber)
                                            onClose()
                                        },
                                        shapes = ListItemDefaults.segmentedShapes(index = idx, count = matchingContacts.size),
                                        colors = ListItemDefaults.segmentedColors(
                                            containerColor = scheme.surfaceContainerLow
                                        ),
                                        leadingContent = {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(KromaPillShape)
                                                    .background(scheme.secondaryContainer)
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_sym_person),
                                                    contentDescription = null,
                                                    tint = scheme.onSecondaryContainer,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        },
                                        supportingContent = {
                                            Text(
                                                text = contact.phoneNumber,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = scheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        trailingContent = {
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        onCallNumber(contact.phoneNumber)
                                                        onClose()
                                                    },
                                                    modifier = Modifier.testTag("search_contact_call_${contact.id}")
                                                ) {
                                                    Icon(
                                                        painter = painterResource(R.drawable.ic_sym_call),
                                                        contentDescription = "Llamar a ${contact.displayName}",
                                                        tint = scheme.primary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        onMessageNumber(contact.phoneNumber)
                                                        onClose()
                                                    },
                                                    modifier = Modifier.testTag("search_contact_sms_${contact.id}")
                                                ) {
                                                    Icon(
                                                        painter = painterResource(R.drawable.ic_sym_chat),
                                                        contentDescription = "Mensaje a ${contact.displayName}",
                                                        tint = scheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        },
                                        modifier = Modifier.testTag("search_contact_${contact.id}")
                                    ) {
                                        Text(
                                            text = contact.displayName,
                                            style = MaterialTheme.typography.titleSmallEmphasized,
                                            color = scheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    } else if (query.trim().length >= 2 && !hasContactsPermission) {
                        item {
                            SegmentedListItem(
                                onClick = onRequestContactsPermission,
                                shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
                                colors = ListItemDefaults.segmentedColors(
                                    containerColor = scheme.surfaceContainerLow
                                ),
                                leadingContent = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_person),
                                        contentDescription = null,
                                        tint = scheme.primary
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = "Busca personas para llamar o escribir sin salir del buscador",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                modifier = Modifier.testTag("search_contacts_permission")
                            ) {
                                Text(
                                    text = stringResource(R.string.search_contacts_permission_cta),
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = scheme.onSurface
                                )
                            }
                        }
                    }

                    // System Actions in SegmentedListItem group
                    if (matchingActions.isNotEmpty()) {
                        item {
                            Text(
                                text = "Sistema",
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = KromaSpacing.xs)
                            )
                        }
                        itemsIndexed(matchingActions, key = { _, a -> a.id }) { idx, action ->
                            SegmentedListItem(
                                onClick = { onExecuteAction(action.id) },
                                shapes = ListItemDefaults.segmentedShapes(index = idx, count = matchingActions.size),
                                colors = ListItemDefaults.segmentedColors(
                                    containerColor = scheme.surfaceContainerLow
                                ),
                                leadingContent = {
                                    Icon(
                                        painter = painterResource(action.iconRes),
                                        contentDescription = null,
                                        tint = scheme.primary
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = action.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                modifier = Modifier.testTag("search_action_${action.id}")
                            ) {
                                Text(
                                    text = action.title,
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = scheme.onSurface
                                )
                            }
                        }
                    }

                    // Web Search fallback in SegmentedListItem
                    item {
                        SegmentedListItem(
                            onClick = { onWebSearch(query) },
                            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
                            colors = ListItemDefaults.segmentedColors(
                                containerColor = scheme.secondaryContainer
                            ),
                            leadingContent = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_sym_public),
                                    contentDescription = null,
                                    tint = scheme.onSecondaryContainer
                                )
                            },
                            modifier = Modifier.testTag("search_web_card")
                        ) {
                            Text(
                                text = "${stringResource(R.string.search_web)}: \"$query\"",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = scheme.onSecondaryContainer,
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

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
