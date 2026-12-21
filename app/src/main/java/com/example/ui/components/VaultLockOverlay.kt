package com.example.ui.components

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.GlassStyle
import com.example.ui.theme.MonoFontFamily

/**
 * Feature 5a: Bóveda de Apps con bloqueo biométrico (API 28+) + PIN Liquid Glass.
 * Supports both Unlock mode and Setup/Remove PIN mode.
 */
@Composable
fun VaultLockOverlay(
    isSetupMode: Boolean,
    expectedPin: String,
    glassStyle: GlassStyle,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit,
    onSavePin: (String) -> Unit
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme

    var enteredPin by remember(isSetupMode) { mutableStateOf("") }
    var errorMessage by remember(isSetupMode) { mutableStateOf<String?>(null) }

    val canUseBiometrics = remember(context, isSetupMode) {
        !isSetupMode &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
    }

    fun handleDigit(digit: String) {
        if (enteredPin.length >= 4) return
        errorMessage = null
        val updated = enteredPin + digit
        enteredPin = updated
        if (updated.length == 4) {
            if (isSetupMode) {
                onSavePin(updated)
            } else {
                if (updated == expectedPin) {
                    onUnlocked()
                } else {
                    errorMessage = "PIN incorrecto. Intenta de nuevo."
                    enteredPin = ""
                }
            }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
            .testTag("vault_lock_overlay")
    ) {
        ExpressiveGlassSurface(
            glassStyle = glassStyle,
            shape = RoundedCornerShape(34.dp),
            tintColor = scheme.surfaceContainerLow,
            alphaOverride = (glassStyle.surfaceAlpha + 0.36f).coerceAtMost(0.95f),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar bóveda")
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(scheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = if (isSetupMode) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isSetupMode) "PIN de Bóveda" else "Bóveda de Apps",
                    style = MaterialTheme.typography.headlineSmall,
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isSetupMode) {
                        "Elige 4 dígitos para proteger tus apps ocultas"
                    } else {
                        "Ingresa tu PIN de 4 dígitos para acceder"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 4 animated PIN dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { idx ->
                        val filled = idx < enteredPin.length
                        val dotColor by animateColorAsState(
                            targetValue = when {
                                errorMessage != null -> scheme.error
                                filled -> scheme.primary
                                else -> scheme.outlineVariant.copy(alpha = 0.55f)
                            },
                            label = "pin_dot_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .size(if (filled) 16.dp else 14.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.error,
                    modifier = Modifier.height(18.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3×4 tactile Liquid Glass Keypad
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowDigits ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowDigits.forEach { d ->
                                VaultPinKey(
                                    label = d,
                                    onClick = { handleDigit(d) },
                                    testTagName = "vault_pin_$d"
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left bottom slot: Biometrics trigger (if available) or empty spacer
                        if (canUseBiometrics) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(scheme.tertiaryContainer)
                                    .clickable {
                                        launchPlatformBiometricPrompt(
                                            context = context,
                                            onSuccess = onUnlocked,
                                            onError = { msg -> errorMessage = msg }
                                        )
                                    }
                                    .testTag("vault_biometric_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fingerprint,
                                    contentDescription = "Desbloquear con biometría",
                                    tint = scheme.onTertiaryContainer,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(64.dp))
                        }

                        VaultPinKey(
                            label = "0",
                            onClick = { handleDigit("0") },
                            testTagName = "vault_pin_0"
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(scheme.surfaceContainerHighest.copy(alpha = 0.7f))
                                .clickable {
                                    if (enteredPin.isNotEmpty()) {
                                        enteredPin = enteredPin.dropLast(1)
                                    }
                                }
                                .testTag("vault_pin_backspace")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Borrar dígito",
                                tint = scheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                if (isSetupMode && expectedPin.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(
                        onClick = { onSavePin("") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("vault_remove_pin")
                    ) {
                        Text(
                            text = "Quitar bloqueo con PIN",
                            color = scheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultPinKey(
    label: String,
    onClick: () -> Unit,
    testTagName: String
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerHigh.copy(alpha = 0.85f))
            .clickable(onClick = onClick)
            .testTag(testTagName)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = scheme.onSurface
        )
    }
}

private fun launchPlatformBiometricPrompt(
    context: Context,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onError("Usa tu PIN en esta versión de Android")
        return
    }
    runCatching {
        val executor = context.mainExecutor
        val cancellationSignal = CancellationSignal()
        val prompt = BiometricPrompt.Builder(context)
            .setTitle("Bóveda de Apps Kroma")
            .setSubtitle("Confirma tu identidad para ver apps ocultas")
            .setNegativeButton("Usar PIN", executor) { _, _ -> }
            .build()

        prompt.authenticate(
            cancellationSignal,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                    ) {
                        onError("Biometría no disponible; ingresa tu PIN")
                    }
                }
            }
        )
    }.onFailure {
        onError("Biometría no disponible; ingresa tu PIN")
    }
}
