package com.example.data

import android.app.ActivityOptions
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.media.KromaNotificationListenerService
import com.example.model.MediaIslandState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Real live media session bridge for Isla Kroma.
 *
 * Primary source (when Notification Access is granted):
 * - Uses `MediaSessionManager.getActiveSessions(componentName)` + `OnActiveSessionsChangedListener`
 *   and attaches live `MediaController.Callback` listeners to every active session.
 * - Reads real title, artist, album, album artwork (bitmap or content URI), playback state,
 *   live interpolated position, and duration.
 * - Routes Play/Pause, Next, and Previous directly to `MediaController.TransportControls`, and
 *   opens the active player via `sessionActivity` or package launch intent.
 * - Updates automatically on track change, metadata change, or player switch (e.g. BitChord, Spotify).
 *
 * Fallback (before Notification Access is granted):
 * - Uses `AudioManager.AudioPlaybackCallback` purely to detect real audio playback and drive
 *   icon + wave only (never invents generic text like "Reproduciendo audio").
 * - Auto-retires cleanly after prolonged pause (`PAUSE_AUTO_HIDE_MS`).
 */
class MediaPlaybackBridge(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = runCatching {
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }.getOrNull()
    private val mediaSessionManager = runCatching {
        appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    }.getOrNull()

    private val mainHandler = Handler(Looper.getMainLooper())
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _mediaState = MutableStateFlow(MediaIslandState())
    val mediaState: StateFlow<MediaIslandState> = _mediaState.asStateFlow()

    private val _hasNotificationAccess = MutableStateFlow(
        KromaNotificationListenerService.isNotificationAccessGranted(appContext)
    )
    val hasNotificationAccess: StateFlow<Boolean> = _hasNotificationAccess.asStateFlow()

    private var listening = false
    private var sessionListenerRegistered = false
    private var audioCallbackRegistered = false
    private var listenerConnectionJob: Job? = null
    private var artworkLoadJob: Job? = null

    private val trackedControllers = linkedMapOf<MediaController, MediaController.Callback>()
    private var primaryController: MediaController? = null
    private var cachedArtworkKey: String? = null
    private var cachedArtworkBitmap: ImageBitmap? = null
    private var lastPausedAtMs: Long? = null
    private var lastActivePackage: String? = null

    private val autoHideRunnable = Runnable {
        val current = _mediaState.value
        if (!current.isPlaying && current.isVisible) {
            lastPausedAtMs = null
            _mediaState.value = MediaIslandState()
        }
    }

    private val positionTickerRunnable = object : Runnable {
        override fun run() {
            if (!listening) return
            val controller = primaryController
            if (controller != null && _mediaState.value.isPlaying) {
                val pb = controller.playbackState
                val duration = _mediaState.value.durationMs
                if (pb != null && duration > 0L) {
                    val livePos = computeInterpolatedPositionMs(
                        basePositionMs = pb.position,
                        playbackSpeed = pb.playbackSpeed,
                        lastUpdateElapsedMs = pb.lastPositionUpdateTime,
                        nowElapsedMs = SystemClock.elapsedRealtime(),
                        durationMs = duration,
                        isPlaying = isPlaybackStateActive(pb.state)
                    )
                    _mediaState.update { it.copy(positionMs = livePos) }
                }
                mainHandler.postDelayed(this, POSITION_TICK_MS)
            }
        }
    }

    private val activeSessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        mainHandler.post {
            bindControllers(controllers.orEmpty())
        }
    }

    private val playbackCallback: AudioManager.AudioPlaybackCallback? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            object : AudioManager.AudioPlaybackCallback() {
                override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
                    // When live MediaSession controllers exist, they are the authoritative source
                    if (_hasNotificationAccess.value && trackedControllers.isNotEmpty()) {
                        refreshFromActiveControllers()
                        return
                    }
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
        val wasListening = listening
        listening = true
        refreshNotificationAccessAndBind()

        if (!audioCallbackRegistered) {
            val cb = playbackCallback
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && cb != null) {
                runCatching {
                    audioManager?.registerAudioPlaybackCallback(cb, mainHandler)
                    audioCallbackRegistered = true
                }
            }
        }

        if (!wasListening) {
            listenerConnectionJob?.cancel()
            listenerConnectionJob = ioScope.launch {
                KromaNotificationListenerService.isConnected.collect {
                    mainHandler.post {
                        if (listening) {
                            refreshNotificationAccessAndBind()
                        }
                    }
                }
            }
        }
    }

    fun refreshNotificationAccessAndBind() {
        val granted = KromaNotificationListenerService.isNotificationAccessGranted(appContext)
        _hasNotificationAccess.value = granted

        if (granted) {
            attachMediaSessionManager()
        } else {
            detachMediaSessionManager()
            syncFallbackAudioState()
        }
    }

    fun stopListening() {
        listening = false
        mainHandler.removeCallbacks(autoHideRunnable)
        mainHandler.removeCallbacks(positionTickerRunnable)
        listenerConnectionJob?.cancel()
        listenerConnectionJob = null
        artworkLoadJob?.cancel()
        artworkLoadJob = null
        detachMediaSessionManager()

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
        ioScope.cancel()
    }

    private fun attachMediaSessionManager() {
        val msm = mediaSessionManager ?: return
        val component = KromaNotificationListenerService.componentName(appContext)
        if (!sessionListenerRegistered) {
            runCatching {
                msm.addOnActiveSessionsChangedListener(activeSessionsListener, component, mainHandler)
                sessionListenerRegistered = true
            }
        }
        val active = runCatching { msm.getActiveSessions(component) }.getOrNull().orEmpty()
        bindControllers(active)
    }

    private fun detachMediaSessionManager() {
        if (sessionListenerRegistered) {
            runCatching {
                mediaSessionManager?.removeOnActiveSessionsChangedListener(activeSessionsListener)
            }
            sessionListenerRegistered = false
        }
        clearTrackedControllers()
    }

    private fun clearTrackedControllers() {
        trackedControllers.forEach { (controller, cb) ->
            runCatching { controller.unregisterCallback(cb) }
        }
        trackedControllers.clear()
        primaryController = null
    }

    private fun bindControllers(controllers: List<MediaController>) {
        val incomingTokens = controllers.map { it.sessionToken }.toSet()

        // Unregister controllers that disappeared
        val toRemove = trackedControllers.keys.filter { it.sessionToken !in incomingTokens }
        for (old in toRemove) {
            val cb = trackedControllers.remove(old)
            if (cb != null) runCatching { old.unregisterCallback(cb) }
        }

        // Register callbacks on any newly seen controllers
        val existingTokens = trackedControllers.keys.map { it.sessionToken }.toSet()
        for (controller in controllers) {
            if (controller.sessionToken !in existingTokens) {
                val callback = object : MediaController.Callback() {
                    override fun onPlaybackStateChanged(state: PlaybackState?) {
                        refreshFromActiveControllers()
                    }

                    override fun onMetadataChanged(metadata: MediaMetadata?) {
                        refreshFromActiveControllers()
                    }

                    override fun onSessionDestroyed() {
                        mainHandler.post {
                            if (listening) attachMediaSessionManager()
                        }
                    }
                }
                runCatching {
                    controller.registerCallback(callback, mainHandler)
                    trackedControllers[controller] = callback
                }
            }
        }

        refreshFromActiveControllers()
    }

    private fun refreshFromActiveControllers(nowMs: Long = System.currentTimeMillis()) {
        val controllers = trackedControllers.keys.toList()
        val chosen = selectBestController(controllers, lastActivePackage)
        primaryController = chosen

        if (chosen == null) {
            mainHandler.removeCallbacks(positionTickerRunnable)
            mainHandler.removeCallbacks(autoHideRunnable)
            lastPausedAtMs = null
            _mediaState.value = MediaIslandState()
            return
        }

        val pb = chosen.playbackState
        val stateCode = pb?.state ?: PlaybackState.STATE_NONE
        val isPlaying = isPlaybackStateActive(stateCode)
        val isPaused = isPlaybackStatePaused(stateCode)

        if (!isPlaying && !isPaused) {
            mainHandler.removeCallbacks(positionTickerRunnable)
            mainHandler.removeCallbacks(autoHideRunnable)
            lastPausedAtMs = null
            _mediaState.value = MediaIslandState()
            return
        }

        val meta = chosen.metadata
        val pkg = chosen.packageName
        if (isPlaying) {
            lastActivePackage = pkg
            lastPausedAtMs = null
            mainHandler.removeCallbacks(autoHideRunnable)
        } else {
            val pausedSince = lastPausedAtMs ?: nowMs
            lastPausedAtMs = pausedSince
            val elapsed = nowMs - pausedSince
            if (elapsed >= PAUSE_AUTO_HIDE_MS) {
                mainHandler.removeCallbacks(positionTickerRunnable)
                mainHandler.removeCallbacks(autoHideRunnable)
                lastPausedAtMs = null
                _mediaState.value = MediaIslandState()
                return
            } else {
                mainHandler.removeCallbacks(autoHideRunnable)
                mainHandler.postDelayed(
                    autoHideRunnable,
                    (PAUSE_AUTO_HIDE_MS - elapsed).coerceAtLeast(1_000L)
                )
            }
        }

        val parsed = extractMetadataFields(meta)
        val hasTitle = !parsed.title.isNullOrBlank()
        val durationMs = parsed.durationMs.coerceAtLeast(0L)
        val positionMs = if (pb != null && durationMs > 0L) {
            computeInterpolatedPositionMs(
                basePositionMs = pb.position,
                playbackSpeed = pb.playbackSpeed,
                lastUpdateElapsedMs = pb.lastPositionUpdateTime,
                nowElapsedMs = SystemClock.elapsedRealtime(),
                durationMs = durationMs,
                isPlaying = isPlaying
            )
        } else {
            0L
        }

        // If a session has no real metadata and is only paused (not playing), hide cleanly
        if (!hasTitle && !isPlaying) {
            mainHandler.removeCallbacks(positionTickerRunnable)
            _mediaState.value = MediaIslandState()
            return
        }

        val artworkKey = buildString {
            append(pkg)
            append('|')
            append(parsed.title.orEmpty())
            append('|')
            append(parsed.album.orEmpty())
            append('|')
            append(parsed.artworkUri.orEmpty())
            append('|')
            append(parsed.inlineBitmap?.generationId ?: 0)
        }

        val immediateArtwork: ImageBitmap? = if (artworkKey == cachedArtworkKey) {
            cachedArtworkBitmap
        } else if (parsed.inlineBitmap != null) {
            scaleToImageBitmap(parsed.inlineBitmap)?.also { bmp ->
                cachedArtworkKey = artworkKey
                cachedArtworkBitmap = bmp
            }
        } else {
            null
        }

        _mediaState.value = MediaIslandState(
            isVisible = true,
            isPlaying = isPlaying,
            title = parsed.title,
            artist = parsed.artist,
            album = parsed.album,
            artwork = immediateArtwork ?: _mediaState.value.takeIf { it.sourcePackage == pkg }?.artwork,
            sourcePackage = pkg,
            positionMs = positionMs,
            durationMs = durationMs,
            pausedSinceMs = lastPausedAtMs
        )

        if (immediateArtwork == null && artworkKey != cachedArtworkKey) {
            resolveAsyncArtwork(
                artworkKey = artworkKey,
                artworkUri = parsed.artworkUri,
                sourcePackage = pkg
            )
        }

        mainHandler.removeCallbacks(positionTickerRunnable)
        if (isPlaying && durationMs > 0L) {
            mainHandler.postDelayed(positionTickerRunnable, POSITION_TICK_MS)
        }
    }

    private fun resolveAsyncArtwork(
        artworkKey: String,
        artworkUri: String?,
        sourcePackage: String
    ) {
        artworkLoadJob?.cancel()
        artworkLoadJob = ioScope.launch {
            val loaded: ImageBitmap? = loadArtworkFromUri(artworkUri)
                ?: loadAppIconFallback(sourcePackage)
            withContext(Dispatchers.Main) {
                cachedArtworkKey = artworkKey
                cachedArtworkBitmap = loaded
                _mediaState.update { current ->
                    if (current.isVisible && current.sourcePackage == sourcePackage) {
                        current.copy(artwork = loaded)
                    } else {
                        current
                    }
                }
            }
        }
    }

    private fun loadArtworkFromUri(uriString: String?): ImageBitmap? {
        if (uriString.isNullOrBlank()) return null
        return runCatching {
            val uri = Uri.parse(uriString)
            if (uri.scheme != "content" && uri.scheme != "file" && uri.scheme != "android.resource") {
                return null
            }
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                val raw = BitmapFactory.decodeStream(stream) ?: return null
                scaleToImageBitmap(raw)
            }
        }.getOrNull()
    }

    private fun loadAppIconFallback(packageName: String): ImageBitmap? {
        return runCatching {
            val drawable = appContext.packageManager.getApplicationIcon(packageName)
            AppIconRenderer.renderDrawable(drawable, sizePx = 128, extractMonochrome = false)?.fullColor
        }.getOrNull()
    }

    private fun syncFallbackAudioState() {
        val active = runCatching { audioManager?.isMusicActive == true }.getOrDefault(false)
        onPlaybackActiveChanged(active)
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
                _mediaState.value = MediaIslandState()
            } else {
                _mediaState.update {
                    it.copy(
                        isPlaying = false,
                        pausedSinceMs = pausedSince
                    )
                }
                mainHandler.removeCallbacks(autoHideRunnable)
                mainHandler.postDelayed(autoHideRunnable, (PAUSE_AUTO_HIDE_MS - elapsed).coerceAtLeast(1_000L))
            }
        }
    }

    fun togglePlayPause() {
        val controller = primaryController
        if (controller != null) {
            runCatching {
                val state = controller.playbackState?.state
                if (isPlaybackStateActive(state)) {
                    controller.transportControls.pause()
                } else {
                    controller.transportControls.play()
                }
            }.onFailure {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            }
            return
        }
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        val nextPlaying = !_mediaState.value.isPlaying
        onPlaybackActiveChanged(nextPlaying)
    }

    fun skipNext() {
        val controller = primaryController
        if (controller != null) {
            runCatching {
                controller.transportControls.skipToNext()
            }.onFailure {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            }
            return
        }
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    }

    fun skipPrevious() {
        val controller = primaryController
        if (controller != null) {
            runCatching {
                controller.transportControls.skipToPrevious()
            }.onFailure {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            }
            return
        }
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }

    /**
     * Opens the exact active media player session via its `PendingIntent` if available,
     * returning true if launched so callers can fall back to package launch otherwise.
     */
    fun launchActiveSessionActivity(): Boolean {
        val sessionActivity = primaryController?.sessionActivity ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val options = ActivityOptions.makeBasic()
                    .setPendingIntentBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                    )
                sessionActivity.send(appContext, 0, null, null, null, null, options.toBundle())
            } else {
                sessionActivity.send()
            }
            true
        }.getOrDefault(false)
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
        private const val POSITION_TICK_MS = 1_000L
        private const val MAX_ARTWORK_PX = 256

        internal fun isPlaybackStateActive(state: Int?): Boolean =
            state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING

        internal fun isPlaybackStatePaused(state: Int?): Boolean =
            state == PlaybackState.STATE_PAUSED ||
                state == PlaybackState.STATE_FAST_FORWARDING ||
                state == PlaybackState.STATE_REWINDING

        internal fun selectBestController(
            controllers: List<MediaController>,
            preferredPackage: String?
        ): MediaController? {
            if (controllers.isEmpty()) return null
            val active = controllers.filter { isPlaybackStateActive(it.playbackState?.state) }
            if (active.isNotEmpty()) {
                return active.firstOrNull { hasTitleMetadata(it.metadata) } ?: active.first()
            }
            val paused = controllers.filter { isPlaybackStatePaused(it.playbackState?.state) }
            if (paused.isNotEmpty()) {
                return paused.firstOrNull {
                    it.packageName == preferredPackage && hasTitleMetadata(it.metadata)
                } ?: paused.firstOrNull { hasTitleMetadata(it.metadata) }
            }
            return null
        }

        private fun hasTitleMetadata(metadata: MediaMetadata?): Boolean {
            if (metadata == null) return false
            val t = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?: metadata.getString(MediaMetadata.METADATA_KEY_TITLE)
            return !t.isNullOrBlank()
        }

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
