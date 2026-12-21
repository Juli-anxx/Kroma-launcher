package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

/**
 * Minimal, zero-content-reading AccessibilityService dedicated solely to executing user-triggered
 * launcher gestures that Android restricts to AccessibilityService:
 * - Double-tap empty Home to sleep / lock screen (`GLOBAL_ACTION_LOCK_SCREEN`, API 28+).
 * - Swipe down on Home to pull down the notification shade (`GLOBAL_ACTION_NOTIFICATIONS`).
 *
 * `canRetrieveWindowContent` is explicitly false in XML config; Kroma never inspects screen content.
 */
class KromaAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRef = WeakReference(this)
        _isConnected.value = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally unused: Kroma never observes window or input events.
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instanceRef = null
        _isConnected.value = false
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        instanceRef = null
        _isConnected.value = false
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var instanceRef: WeakReference<KromaAccessibilityService>? = null

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        fun isEnabled(context: Context): Boolean {
            if (instanceRef?.get() != null) return true
            val component = ComponentName(context.applicationContext, KromaAccessibilityService::class.java)
            val enabled = runCatching {
                Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                )
            }.getOrNull().orEmpty()
            if (enabled.isBlank()) return false
            val full = component.flattenToString()
            val short = component.flattenToShortString()
            return enabled.split(':').any { entry ->
                entry.equals(full, ignoreCase = true) ||
                    entry.equals(short, ignoreCase = true) ||
                    ComponentName.unflattenFromString(entry) == component
            }
        }

        fun performLockScreen(): Boolean {
            val svc = instanceRef?.get() ?: return false
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                runCatching { svc.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) }.getOrDefault(false)
            } else {
                false
            }
        }

        fun performExpandNotifications(): Boolean {
            val svc = instanceRef?.get() ?: return false
            return runCatching { svc.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS) }.getOrDefault(false)
        }

        fun buildSettingsIntent(): Intent =
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
    }
}
