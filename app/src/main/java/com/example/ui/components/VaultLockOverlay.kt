package com.example.ui.components

import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlassStyle
import com.example.ui.theme.KromaPillShape
import com.example.ui.theme.KromaSpacing
import com.example.ui.theme.RoundedPolygonShape

/**
 * Private Vault PIN & Biometric Overlay using M3 Expressive tokens, MaterialShapes badge,
 * MaterialTheme.motionScheme specs, and Material Symbols Rounded vector drawables.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VaultLockOverlay(
    isSetupMode: Boolean,
    expectedPin: String,
    glassStyle: GlassStyle,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit,
    onSavePin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scheme = MaterialTheme.colorScheme

    var entered by remember { mutableStateOf("") }
    var firstSetupPin by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val badgeShape = remember { RoundedPolygonShape(MaterialShapes.Cookie9Sided) }

    fun handleDigit(digit: String) {
        if (entered.length >= 4) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorMsg = null
        val next = entered + digit
        entered = next
        if (next.length == 4) {
            if (isSetupMode) {
                val first = firstSetupPin
                if (first == null) {
                    firstSetupPin = next
                    entered = ""
                } else if (first == next) {
                    onSavePin(next)
                } else {
                    errorMsg = "Los PIN no coinciden. Inténtalo de nuevo."
                    firstSetupPin = null
                    entered = ""
                }
            } else {
                if (expectedPin.isEmpty() || next == expectedPin) {
                    onUnlocked()
                } else {
                    errorMsg = "PIN incorrecto"
                    entered = ""
                }
            }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(scheme.scrim.copy(alpha = 0.32f))
            .background(scheme.surface.copy(alpha = 0.94f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(KromaSpacing.lg)
            .testTag("vault_lock_overlay")
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = scheme.surfaceContainerLow,
            tonalElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(KromaSpacing.lg)
            ) {
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilledTonalIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("vault_close_button")
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sym_close),
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(badgeShape)
                        .background(scheme.primaryContainer)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sym_lock),
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(KromaSpacing.md))

                Text(
                    text = when {
                        isSetupMode && firstSetupPin == null -> "Crea tu PIN de bóveda"
                        isSetupMode -> "Confirma tu PIN"
                        else -> "Bóveda privada"
                    },
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isSetupMode) {
                        "Protege tus apps ocultas con 4 dígitos"
                    } else {
                        "Ingresa tu PIN o usa biometría"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(KromaSpacing.lg))

                Row(horizontalArrangement = Arrangement.spacedBy(KromaSpacing.md)) {
                    for (i in 0 until 4) {
                        val filled = i < entered.length
                        val dotColor by animateColorAsState(
                            targetValue = if (filled) scheme.primary else scheme.surfaceContainerHighest,
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "pin_dot_$i"
                        )
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(KromaPillShape)
                                .background(dotColor)
                        )
                    }
                }

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(KromaSpacing.sm))
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.labelMediumEmphasized,
                        color = scheme.error
                    )
                }

                Spacer(modifier = Modifier.height(KromaSpacing.lg))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf(if (!isSetupMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) "BIO" else "", "0", "DEL")
                )
                Column(verticalArrangement = Arrangement.spacedBy(KromaSpacing.sm)) {
                    rows.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(KromaSpacing.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "" -> Spacer(modifier = Modifier.size(64.dp))
                                    "BIO" -> {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(KromaPillShape)
                                                .background(scheme.secondaryContainer)
                                                .clickable {
                                                    triggerPlatformBiometric(
                                                        context = context,
                                                        onSuccess = onUnlocked,
                                                        onError = { errorMsg = it }
                                                    )
                                                }
                                                .testTag("vault_biometric_button")
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_sym_fingerprint),
                                                contentDescription = "Desbloquear con biometría",
                                                tint = scheme.onSecondaryContainer,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }

                                    "DEL" -> {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(KromaPillShape)
                                                .background(scheme.surfaceContainerHigh)
                                                .clickable {
                                                    if (entered.isNotEmpty()) {
                                                        entered = entered.dropLast(1)
                                                    }
                                                }
                                                .testTag("vault_delete_digit")
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_sym_backspace),
                                                contentDescription = "Borrar dígito",
                                                tint = scheme.onSurface,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    else -> {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(KromaPillShape)
                                                .background(scheme.surfaceContainerHigh)
                                                .clickable { handleDigit(key) }
                                                .testTag("vault_key_$key")
                                        ) {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.headlineSmallEmphasized,
                                                color = scheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isSetupMode && expectedPin.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(KromaSpacing.md))
                    FilledTonalButton(
                        onClick = { onSavePin("") },
                        modifier = Modifier.testTag("vault_remove_pin")
                    ) {
                        Text("Desactivar PIN de bóveda")
                    }
                }
            }
        }
    }
}

private fun triggerPlatformBiometric(
    context: Context,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onError("Biometría disponible desde Android 9")
        return
    }
    runCatching {
        val prompt = BiometricPrompt.Builder(context)
            .setTitle("Bóveda Privada Kroma")
            .setSubtitle("Confirma tu identidad para ver apps ocultas")
            .setNegativeButton("Usar PIN", context.mainExecutor) { _, _ -> }
            .build()
        prompt.authenticate(
            CancellationSignal(),
            context.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                    ) {
                        onError(errString?.toString() ?: "No se pudo autenticar")
                    }
                }
            }
        )
    }.onFailure {
        onError("Biometría no configurada en este dispositivo")
    }
}
