package com.example.media

import android.app.Notification
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.model.ActiveCallState
import com.example.model.AppNotificationBadge
import com.example.model.NotificationPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * NotificationListenerService powering:
 * 1. `MediaSessionManager.getActiveSessions(componentName)` for live Isla Kroma music metadata.
 * 2. Real unread notification badges & long-press notification previews per app.
 * 3. Live active call detection (`Notification.CATEGORY_CALL`) for Isla Kroma.
 *
 * All data stays strictly in volatile memory on device; never persisted or transmitted.
 */
class KromaNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
        refreshNotifications()
    }

    override fun onListenerDisconnected() {
        _isConnected.value = false
        _notificationBadges.value = emptyMap()
        _activeCall.value = ActiveCallState()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshNotifications()
    }

    private fun refreshNotifications() {
        val active = runCatching { activeNotifications }.getOrNull().orEmpty()
        val (badges, callState) = buildSnapshotFromNotifications(active, packageName)
        _notificationBadges.value = badges
        _activeCall.value = callState
    }

    companion object {
        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _notificationBadges = MutableStateFlow<Map<String, AppNotificationBadge>>(emptyMap())
        val notificationBadges: StateFlow<Map<String, AppNotificationBadge>> = _notificationBadges.asStateFlow()

        private val _activeCall = MutableStateFlow(ActiveCallState())
        val activeCall: StateFlow<ActiveCallState> = _activeCall.asStateFlow()

        fun componentName(context: Context): ComponentName =
            ComponentName(context.applicationContext, KromaNotificationListenerService::class.java)

        fun isNotificationAccessGranted(context: Context): Boolean {
            val component = componentName(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                val nm = runCatching {
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                }.getOrNull()
                if (nm != null) {
                    val granted = runCatching { nm.isNotificationListenerAccessGranted(component) }
                        .getOrNull()
                    if (granted != null) return granted
                }
            }
            val flat = runCatching {
                Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            }.getOrNull().orEmpty()
            if (flat.isBlank()) return false
            val fullName = component.flattenToString()
            val shortName = component.flattenToShortString()
            return flat.split(':').any { entry ->
                entry.equals(fullName, ignoreCase = true) ||
                    entry.equals(shortName, ignoreCase = true) ||
                    ComponentName.unflattenFromString(entry) == component
            }
        }

        fun buildSettingsIntent(): Intent =
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        internal fun buildSnapshotFromNotifications(
            notifications: Array<out StatusBarNotification>,
            selfPackage: String
        ): Pair<Map<String, AppNotificationBadge>, ActiveCallState> {
            val byPkg = LinkedHashMap<String, MutableList<NotificationPreview>>()
            var callState = ActiveCallState()

            for (sbn in notifications) {
                val pkg = sbn.packageName ?: continue
                if (pkg == selfPackage || pkg == "android" || pkg == "com.android.systemui") continue
                val n = sbn.notification ?: continue
                val flags = n.flags

                // Detect live active voice/video call notification
                if (n.category == Notification.CATEGORY_CALL) {
                    val extras = n.extras
                    val caller = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
                        ?.takeIf { it.isNotEmpty() }
                    callState = ActiveCallState(
                        isActive = true,
                        callerName = caller,
                        packageName = pkg
                    )
                }

                // Skip group summary headers and silent ongoing foreground service notifications for badge counts
                val isGroupSummary = (flags and Notification.FLAG_GROUP_SUMMARY) != 0
                val isOngoing = (flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
                    (flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
                if (isGroupSummary || isOngoing) continue

                val extras = n.extras
                val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val text = (
                    extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)
                        ?: extras?.getCharSequence(Notification.EXTRA_TEXT)
                    )?.toString()?.trim().orEmpty()

                val list = byPkg.getOrPut(pkg) { mutableListOf() }
                list.add(
                    NotificationPreview(
                        key = sbn.key ?: "${pkg}_${sbn.id}",
                        title = title,
                        text = text,
                        postedAt = sbn.postTime
                    )
                )
            }

            val badges = byPkg.mapValues { (pkg, previews) ->
                val sorted = previews.sortedByDescending { it.postedAt }
                AppNotificationBadge(
                    packageName = pkg,
                    count = sorted.size,
                    previews = sorted.take(4)
                )
            }
            return badges to callState
        }
    }
}
