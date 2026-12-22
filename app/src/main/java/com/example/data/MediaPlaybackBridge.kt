package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.MediaIslandState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Zero-permission live audio bridge for Isla Kroma.
 *
 * Uses Android's standard `AudioManager.AudioPlaybackCallback` and `AudioManager.dispatchMediaKeyEvent`
 * (no `NotificationListenerService` or restricted permissions required):
 * - Detects real media/audio playback and drives the Isla Kroma wave + icon indicator.
 * - Routes Play/Pause, Next, and Previous directly to the active system audio player via media key events.
 * - Auto-retires cleanly after prolonged pause (`PAUSE_AUTO_HIDE_MS`) so the capsule never lingers.
 */
class MediaPlaybackBridge(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = runCatching {
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }.getOrNull()

    private val mainHandler = Handler(Looper.getMainLooper())

    // Shared with KromaNotificationListenerService: when notification access is
    // granted, the listener publishes the real media session here and this bridge
    // (and the island) show real title/artist/artwork instead of generic audio.
    private val _mediaState get() = sharedMediaState
    val mediaState: StateFlow<MediaIslandState> = sharedMediaState.asStateFlow()

    private var listening = false
    private var audioCallbackRegistered = false

    private val autoHideRunnable = Runnable {
        val current = _mediaState.value
        if (!current.isPlaying && current.isVisible) {
            if (sessionController == null) _mediaState.value = MediaIslandState()
            else _mediaState.update { it.copy(isVisible = false, isPlaying = false) }
        }
    }

    private val playbackCallback: AudioManager.AudioPlaybackCallback? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            object : AudioManager.AudioPlaybackCallback() {
                override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
                    val mediaPlaying = configs.orEmpty().any { cfg ->
                        val usage = cfg.audioAttributes.usage
                        usage == AudioAttributes.USAGE_MEDIA || usage == AudioAttributes.USAGE_GAME
                    } || (audioManager?.isMusicActive == true)
                    onPlaybackActiveChanged(mediaPlaying)
                }
            }
        } else {
            null
        }

    fun startListening() {
        listening = true
        refreshAudioState()

        if (!audioCallbackRegistered) {
            val cb = playbackCallback
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && cb != null) {
                runCatching {
                    audioManager?.registerAudioPlaybackCallback(cb, mainHandler)
                    audioCallbackRegistered = true
                }
            }
        }
    }

    fun refreshAudioState() {
        val active = runCatching { audioManager?.isMusicActive == true }.getOrDefault(false)
        onPlaybackActiveChanged(active)
    }

    fun stopListening() {
        listening = false
        mainHandler.removeCallbacks(autoHideRunnable)

        if (audioCallbackRegistered) {
            val cb = playbackCallback
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && cb != null) {
                runCatching { audioManager?.unregisterAudioPlaybackCallback(cb) }
            }
            audioCallbackRegistered = false
        }
    }

    fun release() {
        stopListening()
    }

    internal fun onPlaybackActiveChanged(isPlaying: Boolean, nowMs: Long = System.currentTimeMillis()) {
        val current = _mediaState.value
        if (isPlaying) {
            mainHandler.removeCallbacks(autoHideRunnable)
            _mediaState.update {
                it.copy(
                    isVisible = true,
                    isPlaying = true,
                    pausedSinceMs = null
                )
            }
        } else if (current.isVisible) {
            val pausedSince = current.pausedSinceMs ?: nowMs
            val elapsed = nowMs - pausedSince
            if (elapsed >= PAUSE_AUTO_HIDE_MS) {
                mainHandler.removeCallbacks(autoHideRunnable)
                if (sessionController == null) _mediaState.value = MediaIslandState()
                else _mediaState.update { it.copy(isVisible = false, isPlaying = false) }
            } else {
                _mediaState.update {
                    it.copy(
                        isPlaying = false,
                        pausedSinceMs = pausedSince
                    )
                }
                mainHandler.removeCallbacks(autoHideRunnable)
                mainHandler.postDelayed(
                    autoHideRunnable,
                    (PAUSE_AUTO_HIDE_MS - elapsed).coerceAtLeast(1_000L)
                )
            }
        }
    }

    fun togglePlayPause() {
        val controller = sessionController
        if (controller != null) {
            runCatching {
                if (_mediaState.value.isPlaying) controller.transportControls.pause()
                else controller.transportControls.play()
            }
            return
        }
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        val nextPlaying = !_mediaState.value.isPlaying
        onPlaybackActiveChanged(nextPlaying)
    }

    fun skipNext() {
        val controller = sessionController
        if (controller != null) {
            runCatching { controller.transportControls.skipToNext() }
            return
        }
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    }

    fun skipPrevious() {
        val controller = sessionController
        if (controller != null) {
            runCatching { controller.transportControls.skipToPrevious() }
            return
        }
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val am = audioManager ?: return
        runCatching {
            val eventTime = SystemClock.uptimeMillis()
            am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0))
            am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    internal data class ExtractedMediaMetadata(
        val title: String?,
        val artist: String?,
        val album: String?,
        val durationMs: Long,
        val inlineBitmap: Bitmap?,
        val artworkUri: String?
    )

    companion object {
        const val PAUSE_AUTO_HIDE_MS = 25_000L

        private val sharedMediaState = MutableStateFlow(MediaIslandState())

        @Volatile
        private var sessionController: MediaController? = null

        /** Called by KromaNotificationListenerService with the real active session. */
        fun publishSessionState(controller: MediaController, state: MediaIslandState) {
            sessionController = controller
            sharedMediaState.value = state
        }

        fun clearSessionState() {
            sessionController = null
            val current = sharedMediaState.value
            if (current.hasRealMetadata) {
                sharedMediaState.value = MediaIslandState(
                    isVisible = current.isPlaying,
                    isPlaying = current.isPlaying
                )
            }
        }
        private const val MAX_ARTWORK_PX = 256

        internal fun isPlaybackStateActive(state: Int?): Boolean =
            state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING

        internal fun isPlaybackStatePaused(state: Int?): Boolean =
            state == PlaybackState.STATE_PAUSED ||
                state == PlaybackState.STATE_FAST_FORWARDING ||
                state == PlaybackState.STATE_REWINDING

        internal fun extractMetadataFields(metadata: MediaMetadata?): ExtractedMediaMetadata {
            if (metadata == null) {
                return ExtractedMediaMetadata(null, null, null, 0L, null, null)
            }
            val title = listOf(
                metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE),
                metadata.getString(MediaMetadata.METADATA_KEY_TITLE)
            ).firstOrNull { !it.isNullOrBlank() }?.trim()

            val artist = listOf(
                metadata.getString(MediaMetadata.METADATA_KEY_ARTIST),
                metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE),
                metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST),
                metadata.getString(MediaMetadata.METADATA_KEY_AUTHOR)
            ).firstOrNull { !it.isNullOrBlank() }?.trim()

            val album = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM)?.trim()?.takeIf { it.isNotEmpty() }
            val durationMs = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION).coerceAtLeast(0L)

            val bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: metadata.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: metadata.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)

            val uri = listOf(
                metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI),
                metadata.getString(MediaMetadata.METADATA_KEY_ART_URI),
                metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)
            ).firstOrNull { !it.isNullOrBlank() }

            return ExtractedMediaMetadata(
                title = title,
                artist = artist,
                album = album,
                durationMs = durationMs,
                inlineBitmap = bitmap,
                artworkUri = uri
            )
        }

        internal fun computeInterpolatedPositionMs(
            basePositionMs: Long,
            playbackSpeed: Float,
            lastUpdateElapsedMs: Long,
            nowElapsedMs: Long,
            durationMs: Long,
            isPlaying: Boolean
        ): Long {
            val clampedBase = basePositionMs.coerceAtLeast(0L)
            val raw = if (isPlaying && lastUpdateElapsedMs > 0L) {
                val deltaMs = (nowElapsedMs - lastUpdateElapsedMs).coerceAtLeast(0L)
                val speed = if (playbackSpeed > 0f) playbackSpeed else 1f
                clampedBase + (deltaMs * speed).toLong()
            } else {
                clampedBase
            }
            return if (durationMs > 0L) raw.coerceIn(0L, durationMs) else raw.coerceAtLeast(0L)
        }

        internal fun scaleToImageBitmap(bitmap: Bitmap): ImageBitmap? {
            if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) return null
            val maxDim = max(bitmap.width, bitmap.height)
            val finalBitmap = if (maxDim > MAX_ARTWORK_PX) {
                val ratio = MAX_ARTWORK_PX.toFloat() / maxDim.toFloat()
                val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
                val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
            } else {
                bitmap
            }
            return finalBitmap.asImageBitmap()
        }
    }
}
