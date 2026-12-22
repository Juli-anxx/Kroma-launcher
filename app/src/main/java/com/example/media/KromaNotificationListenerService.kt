package com.example.media

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.data.MediaPlaybackBridge
import com.example.model.MediaIslandState

/**
 * Notification access for Isla Kroma, restored outside AI Studio.
 *
 * The listener grant is what lets [MediaSessionManager.getActiveSessions] return the
 * real media sessions (BitChord, Spotify, YouTube...), so the island shows the real
 * title, artist, artwork, position and duration and controls the actual session.
 * Notification contents themselves are never read or stored; only media session
 * metadata is published to [MediaPlaybackBridge].
 */
class KromaNotificationListenerService : NotificationListenerService() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var sessionManager: MediaSessionManager? = null
    private var controllers: List<MediaController> = emptyList()
    private val callbacks = mutableMapOf<MediaController, MediaController.Callback>()

    private val sessionsListener =
        MediaSessionManager.OnActiveSessionsChangedListener { list ->
            bindControllers(list.orEmpty())
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        sessionManager = manager
        val component = ComponentName(this, KromaNotificationListenerService::class.java)
        runCatching {
            manager?.addOnActiveSessionsChangedListener(sessionsListener, component, mainHandler)
            bindControllers(manager?.getActiveSessions(component).orEmpty())
        }
    }

    override fun onListenerDisconnected() {
        runCatching { sessionManager?.removeOnActiveSessionsChangedListener(sessionsListener) }
        bindControllers(emptyList())
        MediaPlaybackBridge.clearSessionState()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Media notifications changing usually means the session changed too.
        refreshSessions()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshSessions()
    }

    private fun refreshSessions() {
        val component = ComponentName(this, KromaNotificationListenerService::class.java)
        runCatching { bindControllers(sessionManager?.getActiveSessions(component).orEmpty()) }
    }

    private fun bindControllers(list: List<MediaController>) {
        val removed = controllers.filter { it !in list }
        removed.forEach { controller ->
            callbacks.remove(controller)?.let { runCatching { controller.unregisterCallback(it) } }
        }
        controllers = list
        list.forEach { controller ->
            if (controller !in callbacks) {
                val callback = object : MediaController.Callback() {
                    override fun onPlaybackStateChanged(state: PlaybackState?) = publish()
                    override fun onMetadataChanged(metadata: MediaMetadata?) = publish()
                    override fun onSessionDestroyed() = refreshSessions()
                }
                callbacks[controller] = callback
                runCatching { controller.registerCallback(callback, mainHandler) }
            }
        }
        publish()
    }

    private fun publish() {
        val active = controllers.firstOrNull {
            MediaPlaybackBridge.isPlaybackStateActive(it.playbackState?.state)
        } ?: controllers.firstOrNull {
            MediaPlaybackBridge.isPlaybackStatePaused(it.playbackState?.state)
        }
        if (active == null) {
            MediaPlaybackBridge.clearSessionState()
            return
        }
        val state = active.playbackState
        val playing = MediaPlaybackBridge.isPlaybackStateActive(state?.state)
        val extracted = MediaPlaybackBridge.extractMetadataFields(active.metadata)
        val position = if (state != null) {
            MediaPlaybackBridge.computeInterpolatedPositionMs(
                basePositionMs = state.position,
                playbackSpeed = state.playbackSpeed,
                lastUpdateElapsedMs = state.lastPositionUpdateTime,
                nowElapsedMs = android.os.SystemClock.elapsedRealtime(),
                durationMs = extracted.durationMs,
                isPlaying = playing
            )
        } else 0L
        MediaPlaybackBridge.publishSessionState(
            controller = active,
            state = MediaIslandState(
                isVisible = true,
                isPlaying = playing,
                title = extracted.title,
                artist = extracted.artist,
                album = extracted.album,
                artwork = extracted.inlineBitmap?.let { MediaPlaybackBridge.scaleToImageBitmap(it) },
                sourcePackage = active.packageName,
                positionMs = position,
                durationMs = extracted.durationMs,
                pausedSinceMs = if (playing) null else System.currentTimeMillis()
            )
        )
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val component = ComponentName(
                context.applicationContext,
                KromaNotificationListenerService::class.java
            )
            val enabled = runCatching {
                Settings.Secure.getString(
                    context.contentResolver,
                    "enabled_notification_listeners"
                )
            }.getOrNull().orEmpty()
            if (enabled.isBlank()) return false
            return enabled.split(':').any { entry ->
                ComponentName.unflattenFromString(entry) == component
            }
        }

        fun buildSettingsIntent(): android.content.Intent =
            android.content.Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
    }
}
