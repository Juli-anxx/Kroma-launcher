package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DevicePulse
import com.example.model.GlassStyle
import com.example.model.QuickNote
import com.example.ui.components.ExpressiveGlassSurface
import com.example.ui.components.ExpressiveSegmentedGroup
import com.example.ui.theme.ExpressiveCloverShape
import com.example.ui.theme.ExpressiveCookieShape
import com.example.ui.theme.MonoFontFamily
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FocusHubScreen(
    glassStyle: GlassStyle,
    devicePulse: DevicePulse,
    quickNotes: List<QuickNote>,
    focusDurationMinutes: Int,
    focusRemainingSeconds: Int,
    focusRunning: Boolean,
    oneHandedMode: Boolean = false,
    onSetFocusDuration: (Int) -> Unit,
    onToggleFocusTimer: () -> Unit,
    onResetFocusTimer: () -> Unit,
    onAddNote: (String) -> Unit,
    onToggleNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onToggleTorch: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onSystemAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val oneHandTopSpace by animateDpAsState(
        targetValue = if (oneHandedMode) 76.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "focus_one_hand_top"
    )

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("focus_hub_screen")
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(top = oneHandTopSpace, bottom = 4.dp)) {
                    Text(
                        text = "Centro de Enfoque",
                        style = MaterialTheme.typography.headlineLarge,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "Control Center translúcido, widgets y pulso vivo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            // 1. Frosted Expressive Pomodoro Bento Card
            item {
                FocusTimerBentoCard(
                    glassStyle = glassStyle,
                    durationMinutes = focusDurationMinutes,
                    remainingSeconds = focusRemainingSeconds,
                    isRunning = focusRunning,
                    onSelectMinutes = onSetFocusDuration,
                    onToggle = onToggleFocusTimer,
                    onReset = onResetFocusTimer
                )
            }

            // 2. iOS Control Center × M3 Expressive Quick Controls Glass Card
            item {
                QuickControlsBentoCard(
                    glassStyle = glassStyle,
                    devicePulse = devicePulse,
                    onToggleTorch = onToggleTorch,
                    onVolumeChange = onVolumeChange,
                    onSystemAction = onSystemAction
                )
            }

            // 3. Frosted Quick Notes Expressive Card
            item {
                QuickNotesBentoCard(
                    glassStyle = glassStyle,
                    notes = quickNotes,
                    onAddNote = onAddNote,
                    onToggleNote = onToggleNote,
                    onDeleteNote = onDeleteNote
                )
            }

            // 4. Live Device Pulse Glass Metrics
            item {
                DevicePulseBentoCard(
                    glassStyle = glassStyle,
                    devicePulse = devicePulse
                )
            }

            // 5. Interactive Expressive Breathing Glass Card
            item {
                BreathingMomentCard(glassStyle = glassStyle)
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun FocusTimerBentoCard(
    glassStyle: GlassStyle,
    durationMinutes: Int,
    remainingSeconds: Int,
    isRunning: Boolean,
    onSelectMinutes: (Int) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val progress = (remainingSeconds.toFloat() / (durationMinutes * 60f).coerceAtLeast(1f)).coerceIn(0f, 1f)

    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(34.dp),
        tintColor = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer,
        alphaOverride = (glassStyle.surfaceAlpha + 0.16f).coerceAtMost(0.90f),
        modifier = Modifier.fillMaxWidth().testTag("focus_timer_card")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isRunning) "En sesión profunda" else "Modo Enfoque",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.ROOT, "%02d:%02d", mins, secs),
                        style = MaterialTheme.typography.displayMedium.copy(fontFamily = MonoFontFamily)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("focus_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_focus_reset)
                        )
                    }
                    ExpressiveGlassSurface(
                        glassStyle = glassStyle,
                        shape = ExpressiveCloverShape,
                        tintColor = scheme.primary,
                        contentColor = scheme.onPrimary,
                        alphaOverride = 0.96f,
                        onClick = onToggle,
                        modifier = Modifier.size(56.dp).testTag("focus_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_focus_play_pause),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = scheme.primary,
                trackColor = scheme.onPrimaryContainer.copy(alpha = 0.18f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(14.dp))

            ExpressiveSegmentedGroup(
                items = listOf(15, 25, 45),
                selectedItem = durationMinutes,
                labelOf = { "$it min" },
                glassStyle = glassStyle,
                onSelect = onSelectMinutes,
                tagPrefix = "focus_preset"
            )
        }
    }
}

@Composable
private fun QuickControlsBentoCard(
    glassStyle: GlassStyle,
    devicePulse: DevicePulse,
    onToggleTorch: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onSystemAction: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(34.dp),
        tintColor = scheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Control Center",
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickControlTile(
                    glassStyle = glassStyle,
                    icon = if (devicePulse.torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    label = "Linterna",
                    active = devicePulse.torchOn,
                    onClick = onToggleTorch,
                    modifier = Modifier.weight(1f).testTag("quick_torch_tile")
                )
                QuickControlTile(
                    glassStyle = glassStyle,
                    icon = Icons.Rounded.Wifi,
                    label = "Wi-Fi",
                    active = false,
                    onClick = { onSystemAction("wifi") },
                    modifier = Modifier.weight(1f).testTag("quick_wifi_tile")
                )
                QuickControlTile(
                    glassStyle = glassStyle,
                    icon = Icons.Rounded.Bluetooth,
                    label = "Bluetooth",
                    active = false,
                    onClick = { onSystemAction("bluetooth") },
                    modifier = Modifier.weight(1f).testTag("quick_bt_tile")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickControlTile(
                    glassStyle = glassStyle,
                    icon = Icons.Rounded.Brightness6,
                    label = "Pantalla",
                    active = false,
                    onClick = { onSystemAction("display") },
                    modifier = Modifier.weight(1f)
                )
                QuickControlTile(
                    glassStyle = glassStyle,
                    icon = Icons.Rounded.Settings,
                    label = "Ajustes",
                    active = false,
                    onClick = { onSystemAction("settings") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // iOS-style Chunky Translucent Pill Volume Bar
            IosGlassVolumeBar(
                glassStyle = glassStyle,
                volumePercent = devicePulse.mediaVolumePercent,
                onVolumeChange = onVolumeChange
            )
        }
    }
}

@Composable
private fun IosGlassVolumeBar(
    glassStyle: GlassStyle,
    volumePercent: Int,
    onVolumeChange: (Int) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var widthPx by remember { mutableIntStateOf(1) }
    val fraction by animateFloatAsState(
        targetValue = (volumePercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "vol_fraction"
    )

    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(24.dp),
        tintColor = scheme.surfaceContainerHighest,
        alphaOverride = (glassStyle.surfaceAlpha + 0.10f).coerceAtMost(0.88f),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val pct = ((offset.x / widthPx.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
                    onVolumeChange(pct)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pct = ((change.position.x / widthPx.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
                    onVolumeChange(pct)
                }
            }
            .testTag("ios_glass_volume_bar")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Luminous pill fill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction.coerceAtLeast(0.08f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(scheme.primary.copy(alpha = 0.84f))
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Volumen multimedia",
                        tint = if (fraction > 0.25f) scheme.onPrimary else scheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Volumen",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (fraction > 0.35f) scheme.onPrimary else scheme.onSurface
                    )
                }
                Text(
                    text = "$volumePercent%",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = if (fraction > 0.85f) scheme.onPrimary else scheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun QuickControlTile(
    glassStyle: GlassStyle,
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (active) scheme.secondary else scheme.surfaceContainerHigh,
        label = "tile_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (active) scheme.onSecondary else scheme.onSurface,
        label = "tile_fg"
    )
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(24.dp),
        tintColor = bg,
        contentColor = fg,
        alphaOverride = if (active) 0.92f else (glassStyle.surfaceAlpha + 0.08f).coerceAtMost(0.88f),
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickNotesBentoCard(
    glassStyle: GlassStyle,
    notes: List<QuickNote>,
    onAddNote: (String) -> Unit,
    onToggleNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var draft by remember { mutableStateOf("") }

    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(34.dp),
        tintColor = scheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().testTag("quick_notes_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Notas expresivas",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Text(
                    text = "${notes.count { !it.completed }} pendientes",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.primary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Anota una idea rápida…") },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (draft.isNotBlank()) {
                                onAddNote(draft)
                                draft = ""
                            }
                        }
                    ),
                    modifier = Modifier.weight(1f).testTag("quick_note_input")
                )
                FilledTonalIconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onAddNote(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier.testTag("quick_note_add_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_add_note)
                    )
                }
            }

            if (notes.isEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Tus notas rápidas aparecerán aquí, listas con un toque.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    notes.take(6).forEach { note ->
                        val noteBg = when (note.colorIndex % 3) {
                            0 -> scheme.secondaryContainer.copy(alpha = 0.55f)
                            1 -> scheme.tertiaryContainer.copy(alpha = 0.55f)
                            else -> scheme.surfaceContainerHigh.copy(alpha = 0.65f)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(noteBg)
                                .clickable { onToggleNote(note.id) }
                                .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (note.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (note.completed) scheme.primary else scheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = note.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = if (note.completed) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (note.completed) scheme.onSurfaceVariant else scheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDeleteNote(note.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_note),
                                    tint = scheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DevicePulseBentoCard(
    glassStyle: GlassStyle,
    devicePulse: DevicePulse
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        PulseMetricPill(
            glassStyle = glassStyle,
            icon = if (devicePulse.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
            value = "${devicePulse.batteryPercent}%",
            label = if (devicePulse.isCharging) "Cargando" else "Batería",
            containerColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
            modifier = Modifier.weight(1f)
        )
        PulseMetricPill(
            glassStyle = glassStyle,
            icon = Icons.Rounded.Storage,
            value = String.format(Locale.ROOT, "%.1f GB", devicePulse.freeStorageGb),
            label = "Libre",
            containerColor = scheme.tertiaryContainer,
            contentColor = scheme.onTertiaryContainer,
            modifier = Modifier.weight(1f)
        )
        PulseMetricPill(
            glassStyle = glassStyle,
            icon = Icons.Rounded.Memory,
            value = "${devicePulse.usedRamPercent}%",
            label = "RAM",
            containerColor = scheme.surfaceContainerHigh,
            contentColor = scheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PulseMetricPill(
    glassStyle: GlassStyle,
    icon: ImageVector,
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(28.dp),
        tintColor = containerColor,
        contentColor = contentColor,
        alphaOverride = (glassStyle.surfaceAlpha + 0.14f).coerceAtMost(0.90f),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun BreathingMomentCard(glassStyle: GlassStyle) {
    val scheme = MaterialTheme.colorScheme
    var breathingActive by remember { mutableStateOf(false) }

    val pulseScale: Float
    val rotation: Float
    if (breathingActive) {
        val transition = rememberInfiniteTransition(label = "breathing_orb")
        val animatedScale by transition.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breath_scale"
        )
        val animatedRot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 20_000),
                repeatMode = RepeatMode.Restart
            ),
            label = "breath_rot"
        )
        pulseScale = animatedScale
        rotation = animatedRot
    } else {
        pulseScale = 1f
        rotation = 0f
    }

    ExpressiveGlassSurface(
        glassStyle = glassStyle,
        shape = RoundedCornerShape(34.dp),
        tintColor = scheme.tertiaryContainer,
        contentColor = scheme.onTertiaryContainer,
        alphaOverride = (glassStyle.surfaceAlpha + 0.14f).coerceAtMost(0.90f),
        onClick = { breathingActive = !breathingActive },
        modifier = Modifier.fillMaxWidth().testTag("breathing_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(20.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        rotationZ = rotation
                    }
                    .clip(ExpressiveCookieShape)
                    .background(scheme.tertiary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SelfImprovement,
                    contentDescription = null,
                    tint = scheme.onTertiary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (breathingActive) "Inhala lento… exhala" else "Pausa consciente",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (breathingActive) "Toca de nuevo para detener" else "Toca para activar un ciclo de respiración 4–4",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onTertiaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}
