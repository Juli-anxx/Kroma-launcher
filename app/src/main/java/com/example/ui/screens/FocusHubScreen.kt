package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DevicePulse
import com.example.model.QuickNote
import com.example.ui.theme.FrauncesEditorialAccentFamily
import com.example.ui.theme.KromaNestedCardShape
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaShapes
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.RoundedPolygonShape
import java.util.Locale

/**
 * Kroma Expressive Focus Sheet:
 * - Triggered via swipe-right gesture on Home (or from the live capsule / Settings).
 * - Maximum 3 clean tonal Material 3 Expressive blocks:
 *   1. Focus Timer (connected ButtonGroup for 15/25/45 + LinearWavyProgressIndicator + MaterialShapes completion badge)
 *   2. Quick Notes (SegmentedListItem list)
 *   3. Read-only Device Telemetry (real battery, storage, RAM — zero fake toggles)
 * - Adaptive 2-pane layout on Medium/Expanded widths (>= 600dp).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FocusHubScreen(
    devicePulse: DevicePulse,
    quickNotes: List<QuickNote>,
    focusDurationMinutes: Int,
    focusRemainingSeconds: Int,
    focusRunning: Boolean,
    onSetFocusDuration: (Int) -> Unit,
    onToggleFocusTimer: () -> Unit,
    onResetFocusTimer: () -> Unit,
    onAddNote: (String) -> Unit,
    onToggleNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    var noteDraft by rememberSaveable { mutableStateOf("") }

    Surface(
        color = scheme.surface,
        modifier = modifier
            .fillMaxSize()
            .testTag("focus_hub_screen")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 600.dp

            if (isWide) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 960.dp)
                        .padding(horizontal = KromaSpacing.lg, vertical = KromaSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
                ) {
                    FocusHeader(
                        onClose = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClose()
                        }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.lg)
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                            contentPadding = PaddingValues(bottom = KromaSpacing.lg)
                        ) {
                            item {
                                FocusTimerBlock(
                                    durationMinutes = focusDurationMinutes,
                                    remainingSeconds = focusRemainingSeconds,
                                    running = focusRunning,
                                    onSelectDuration = { mins ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSetFocusDuration(mins)
                                    },
                                    onToggleRun = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleFocusTimer()
                                    },
                                    onReset = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onResetFocusTimer()
                                    }
                                )
                            }
                            item {
                                DeviceTelemetryBlock(devicePulse = devicePulse)
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                            contentPadding = PaddingValues(bottom = KromaSpacing.lg)
                        ) {
                            item {
                                QuickNotesBlock(
                                    notes = quickNotes,
                                    draft = noteDraft,
                                    onDraftChange = { noteDraft = it },
                                    onSubmit = {
                                        if (noteDraft.isNotBlank()) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onAddNote(noteDraft)
                                            noteDraft = ""
                                        }
                                    },
                                    onToggle = { id ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleNote(id)
                                    },
                                    onDelete = onDeleteNote
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp),
                    contentPadding = PaddingValues(horizontal = KromaSpacing.lg, vertical = KromaSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
                ) {
                    item {
                        FocusHeader(
                            onClose = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onClose()
                            }
                        )
                    }

                    // Block 1: Focus Timer
                    item {
                        FocusTimerBlock(
                            durationMinutes = focusDurationMinutes,
                            remainingSeconds = focusRemainingSeconds,
                            running = focusRunning,
                            onSelectDuration = { mins ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSetFocusDuration(mins)
                            },
                            onToggleRun = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFocusTimer()
                            },
                            onReset = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onResetFocusTimer()
                            }
                        )
                    }

                    // Block 2: Quick Notes
                    item {
                        QuickNotesBlock(
                            notes = quickNotes,
                            draft = noteDraft,
                            onDraftChange = { noteDraft = it },
                            onSubmit = {
                                if (noteDraft.isNotBlank()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAddNote(noteDraft)
                                    noteDraft = ""
                                }
                            },
                            onToggle = { id ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleNote(id)
                            },
                            onDelete = onDeleteNote
                        )
                    }

                    // Block 3: Read-only Device Telemetry (real system sensors, zero fake toggles)
                    item {
                        DeviceTelemetryBlock(devicePulse = devicePulse)
                    }

                    item {
                        Spacer(modifier = Modifier.height(KromaSpacing.lg))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FocusHeader(
    onClose: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = KromaSpacing.sm, bottom = KromaSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Enfoque",
                style = MaterialTheme.typography.headlineLargeEmphasized,
                color = scheme.onSurface
            )
            Spacer(modifier = Modifier.height(KromaSpacing.xs))
            Text(
                text = "Sesión, notas y estado real",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        }
        FilledTonalIconButton(
            onClick = onClose,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = scheme.surfaceContainerHigh,
                contentColor = scheme.onSurface
            ),
            modifier = Modifier
                .size(KromaSpacing.touchTargetMin)
                .testTag("focus_close_button")
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_sym_close),
                contentDescription = stringResource(R.string.cd_close)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FocusTimerBlock(
    durationMinutes: Int,
    remainingSeconds: Int,
    running: Boolean,
    onSelectDuration: (Int) -> Unit,
    onToggleRun: () -> Unit,
    onReset: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val totalSeconds = (durationMinutes * 60).coerceAtLeast(1)
    val rawProgress = (1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "focus_progress"
    )

    val isCompleted = remainingSeconds == 0
    val completionShape = remember { RoundedPolygonShape(MaterialShapes.VerySunny) }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formatted = String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
    val presets = remember { listOf(15, 25, 45) }

    Surface(
        shape = KromaShapes.extraLarge,
        color = scheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("focus_timer_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KromaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
                ) {
                    Icon(
                        painter = painterResource(
                            if (running) R.drawable.ic_sym_timer_filled else R.drawable.ic_sym_timer
                        ),
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Temporizador",
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = scheme.onSurface
                    )
                }

                if (running) {
                    Surface(
                        shape = KromaPillShape,
                        color = scheme.primaryContainer
                    ) {
                        Text(
                            text = "En cápsula",
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = scheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.displayMediumEmphasized,
                    color = scheme.onSurface
                )

                // Punctual MaterialShapes + optional Fraunces editorial accent on timer completion
                AnimatedVisibility(
                    visible = isCompleted,
                    enter = scaleIn(animationSpec = motionScheme.defaultSpatialSpec()),
                    exit = scaleOut(animationSpec = motionScheme.fastSpatialSpec())
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(completionShape)
                                .background(scheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_check),
                                contentDescription = null,
                                tint = scheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "Listo",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FrauncesEditorialAccentFamily
                            ),
                            color = scheme.primary
                        )
                    }
                }
            }

            // Official Material 3 Expressive LinearWavyProgressIndicator
            LinearWavyProgressIndicator(
                progress = { animatedProgress },
                color = scheme.primary,
                trackColor = scheme.surfaceContainerHighest,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_wavy_progress")
            )

            // Official Material 3 Expressive connected ButtonGroup for 15 / 25 / 45 min
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
            ) {
                presets.forEachIndexed { index, preset ->
                    val selected = durationMinutes == preset
                    val shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        presets.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    }
                    ToggleButton(
                        checked = selected,
                        onCheckedChange = { onSelectDuration(preset) },
                        shapes = shapes,
                        colors = ToggleButtonDefaults.colors(
                            containerColor = scheme.surfaceContainerHigh,
                            contentColor = scheme.onSurfaceVariant,
                            checkedContainerColor = scheme.primaryContainer,
                            checkedContentColor = scheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(KromaSpacing.touchTargetMin)
                            .semantics { role = Role.RadioButton }
                            .testTag("focus_preset_$preset")
                    ) {
                        if (selected) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sym_check),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = "$preset min",
                            style = if (selected) {
                                MaterialTheme.typography.labelLargeEmphasized
                            } else {
                                MaterialTheme.typography.labelLarge
                            }
                        )
                    }
                }
            }

            // Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onToggleRun,
                    shape = KromaPillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("focus_play_pause_button")
                ) {
                    Icon(
                        painter = painterResource(
                            if (running) R.drawable.ic_sym_pause_filled else R.drawable.ic_sym_play_filled
                        ),
                        contentDescription = stringResource(R.string.cd_focus_play_pause),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(KromaSpacing.sm))
                    Text(
                        text = if (running) "Pausar" else "Iniciar",
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }

                FilledTonalIconButton(
                    onClick = onReset,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurface
                    ),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("focus_reset_button")
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_refresh),
                        contentDescription = stringResource(R.string.cd_focus_reset)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuickNotesBlock(
    notes: List<QuickNote>,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    Surface(
        shape = KromaShapes.extraLarge,
        color = scheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quick_notes_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KromaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
        ) {
            Text(
                text = "Notas rápidas",
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = scheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    placeholder = {
                        Text(
                            text = "Anota una idea…",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    singleLine = true,
                    shape = KromaPillShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = scheme.primary,
                        unfocusedBorderColor = scheme.outlineVariant,
                        focusedContainerColor = scheme.surfaceContainer,
                        unfocusedContainerColor = scheme.surfaceContainer
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_note_input")
                )

                FilledTonalIconButton(
                    onClick = onSubmit,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .size(KromaSpacing.touchTargetMin)
                        .testTag("add_note_button")
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_add),
                        contentDescription = stringResource(R.string.cd_add_note)
                    )
                }
            }

            if (notes.isEmpty()) {
                Text(
                    text = "Sin pendientes por ahora.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    notes.forEachIndexed { index, note ->
                        SegmentedListItem(
                            onClick = { onToggle(note.id) },
                            shapes = ListItemDefaults.segmentedShapes(index = index, count = notes.size),
                            colors = ListItemDefaults.segmentedColors(
                                containerColor = scheme.surfaceContainer,
                                contentColor = scheme.onSurface
                            ),
                            leadingContent = {
                                Icon(
                                    painter = painterResource(
                                        if (note.completed) {
                                            R.drawable.ic_sym_check_circle_filled
                                        } else {
                                            R.drawable.ic_sym_circle_outline
                                        }
                                    ),
                                    contentDescription = null,
                                    tint = if (note.completed) scheme.primary else scheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = { onDelete(note.id) },
                                    modifier = Modifier.testTag("delete_note_${note.id}")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sym_delete),
                                        contentDescription = stringResource(R.string.cd_delete_note),
                                        tint = scheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            modifier = Modifier.testTag("note_item_${note.id}")
                        ) {
                            Text(
                                text = note.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = if (note.completed) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    }
                                ),
                                color = if (note.completed) scheme.onSurfaceVariant else scheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DeviceTelemetryBlock(
    devicePulse: DevicePulse
) {
    val scheme = MaterialTheme.colorScheme

    Surface(
        shape = KromaShapes.extraLarge,
        color = scheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("device_telemetry_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KromaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KromaSpacing.md)
        ) {
            Text(
                text = "Dispositivo",
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = scheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(KromaSpacing.sm)
            ) {
                TelemetryMetricTile(
                    iconRes = if (devicePulse.isCharging) {
                        R.drawable.ic_sym_battery_charging
                    } else {
                        R.drawable.ic_sym_battery
                    },
                    value = "${devicePulse.batteryPercent}%",
                    label = if (devicePulse.isCharging) "Cargando" else "Batería",
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    iconRes = R.drawable.ic_sym_storage,
                    value = String.format(Locale.getDefault(), "%.0f GB", devicePulse.freeStorageGb),
                    label = "Libre",
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    iconRes = R.drawable.ic_sym_memory,
                    value = "${devicePulse.usedRamPercent}%",
                    label = "RAM",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TelemetryMetricTile(
    @DrawableRes iconRes: Int,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = KromaNestedCardShape,
        color = scheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = KromaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(KromaSpacing.xs)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = scheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
