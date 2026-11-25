package com.example.data.media

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Single source of truth for all active foreground audio and video playback sessions
 * across Quran recitation, Azan, Dua Qari, Podcasts, YouTube Lectures, and Harameyn Live streams.
 *
 * Guarantees:
 * 1. Nonessential background downloads/syncs pause IMMEDIATELY when ANY foreground media
 *    player enters CONNECTING, BUFFERING, RECONNECTING, or PLAYING.
 * 2. Background downloads NEVER resume while any player is buffering, reconnecting, or playing.
 * 3. Background downloads resume only after ALL foreground players have stopped (plus a short
 *    settle grace period to prevent thrashing during track/source switches).
 * 4. Enforces single active foreground media session so multiple players cannot play simultaneously.
 */
object MediaPlaybackCoordinator {

    enum class MediaCategory {
        AUDIO,
        VIDEO
    }

    enum class PlaybackState {
        CONNECTING,
        BUFFERING,
        PLAYING,
        RECONNECTING
    }

    data class ActiveSession(
        val sessionId: String,
        val category: MediaCategory,
        val state: PlaybackState,
        val startedAtMs: Long,
        val pauseCallback: (() -> Unit)?
    )

    private data class BackgroundController(
        val id: String,
        val onPause: (reason: String) -> Unit,
        val onResume: () -> Unit
    )

    private const val DEFAULT_RESUME_GRACE_PERIOD_MS = 1_500L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lock = Any()
    private val sessions = LinkedHashMap<String, ActiveSession>()
    private val bgControllers = LinkedHashMap<String, BackgroundController>()

    @Volatile
    private var resumeGracePeriodMs: Long = DEFAULT_RESUME_GRACE_PERIOD_MS
    private var pendingResumeJob: Job? = null

    private val _isAnyForegroundMediaActive = MutableStateFlow(false)
    val isAnyForegroundMediaActive: StateFlow<Boolean> = _isAnyForegroundMediaActive.asStateFlow()

    private val _areBackgroundDownloadsPaused = MutableStateFlow(false)
    val areBackgroundDownloadsPaused: StateFlow<Boolean> = _areBackgroundDownloadsPaused.asStateFlow()

    private val _activeAudioPlayerCount = MutableStateFlow(0)
    val activeAudioPlayerCount: StateFlow<Int> = _activeAudioPlayerCount.asStateFlow()

    private val _activeVideoPlayerCount = MutableStateFlow(0)
    val activeVideoPlayerCount: StateFlow<Int> = _activeVideoPlayerCount.asStateFlow()

    /**
     * Registers or updates a foreground media session.
     * When [exclusive] is true (default), any other currently active foreground sessions are
     * immediately paused/stopped via their registered callbacks to prevent simultaneous playback.
     */
    fun onForegroundSessionActive(
        sessionId: String,
        category: MediaCategory,
        state: PlaybackState,
        exclusive: Boolean = true,
        pauseSelf: (() -> Unit)? = null
    ) {
        val sessionsToPause = ArrayList<Pair<String, () -> Unit>>()
        var controllersToPause: List<BackgroundController> = emptyList()
        var newlyPausedBackground = false
        var countChanged = false
        var audioCount = 0
        var videoCount = 0

        synchronized(lock) {
            val prevAudio = sessions.values.count { it.category == MediaCategory.AUDIO }
            val prevVideo = sessions.values.count { it.category == MediaCategory.VIDEO }
            val wasPaused = _areBackgroundDownloadsPaused.value

            // Cancel any scheduled background resume immediately
            pendingResumeJob?.cancel()
            pendingResumeJob = null

            if (exclusive) {
                val otherIds = sessions.keys.filter { it != sessionId }.toList()
                for (otherId in otherIds) {
                    val removed = sessions.remove(otherId)
                    removed?.pauseCallback?.let { cb -> sessionsToPause.add(otherId to cb) }
                }
            }

            val existing = sessions[sessionId]
            sessions[sessionId] = ActiveSession(
                sessionId = sessionId,
                category = category,
                state = state,
                startedAtMs = existing?.startedAtMs ?: System.currentTimeMillis(),
                pauseCallback = pauseSelf ?: existing?.pauseCallback
            )

            audioCount = sessions.values.count { it.category == MediaCategory.AUDIO }
            videoCount = sessions.values.count { it.category == MediaCategory.VIDEO }
            countChanged = (audioCount != prevAudio || videoCount != prevVideo)

            _activeAudioPlayerCount.value = audioCount
            _activeVideoPlayerCount.value = videoCount
            _isAnyForegroundMediaActive.value = sessions.isNotEmpty()

            if (!wasPaused && sessions.isNotEmpty()) {
                _areBackgroundDownloadsPaused.value = true
                newlyPausedBackground = true
                controllersToPause = bgControllers.values.toList()
            }
        }

        if (countChanged) {
            PlaybackDiagnostics.logActivePlayersChanged(audioCount, videoCount, sessionId)
        }
        if (newlyPausedBackground) {
            PlaybackDiagnostics.logBackgroundDownloadsPaused(sessionId, audioCount, videoCount)
            controllersToPause.forEach { controller ->
                runCatching { controller.onPause("foreground_${sessionId}_${state.name.lowercase()}") }
            }
        }
        sessionsToPause.forEach { (_, cb) ->
            runCatching { cb() }
        }
    }

    /**
     * Marks a foreground session as stopped/paused/idle.
     * Background downloads resume only after ALL foreground sessions have stopped.
     */
    fun onForegroundSessionStopped(sessionId: String, reason: String = "stopped") {
        var countChanged = false
        var audioCount = 0
        var videoCount = 0
        var shouldScheduleResume = false
        val graceMs = resumeGracePeriodMs

        synchronized(lock) {
            val prevAudio = sessions.values.count { it.category == MediaCategory.AUDIO }
            val prevVideo = sessions.values.count { it.category == MediaCategory.VIDEO }
            val removed = sessions.remove(sessionId)
            audioCount = sessions.values.count { it.category == MediaCategory.AUDIO }
            videoCount = sessions.values.count { it.category == MediaCategory.VIDEO }
            countChanged = (removed != null && (audioCount != prevAudio || videoCount != prevVideo))

            _activeAudioPlayerCount.value = audioCount
            _activeVideoPlayerCount.value = videoCount
            _isAnyForegroundMediaActive.value = sessions.isNotEmpty()

            if (sessions.isEmpty() && _areBackgroundDownloadsPaused.value) {
                shouldScheduleResume = true
                pendingResumeJob?.cancel()
                pendingResumeJob = null
            }
        }

        if (countChanged) {
            PlaybackDiagnostics.logActivePlayersChanged(audioCount, videoCount, "$sessionId:$reason")
        }

        if (shouldScheduleResume) {
            if (graceMs <= 0L) {
                resumeBackgroundDownloadsIfClear(reason)
            } else {
                val job = scope.launch {
                    delay(graceMs)
                    resumeBackgroundDownloadsIfClear(reason)
                }
                synchronized(lock) {
                    if (sessions.isEmpty()) {
                        pendingResumeJob = job
                    } else {
                        job.cancel()
                    }
                }
            }
        }
    }

    private fun resumeBackgroundDownloadsIfClear(reason: String) {
        val controllersToResume: List<BackgroundController>
        synchronized(lock) {
            if (sessions.isNotEmpty() || !_areBackgroundDownloadsPaused.value) {
                return
            }
            _areBackgroundDownloadsPaused.value = false
            pendingResumeJob = null
            controllersToResume = bgControllers.values.toList()
        }
        PlaybackDiagnostics.logBackgroundDownloadsResumed(reason)
        controllersToResume.forEach { controller ->
            runCatching { controller.onResume() }
        }
    }

    /**
     * Registers a background downloader/sync controller so it is immediately notified
     * when foreground playback begins and when all foreground playback has stopped.
     */
    fun registerBackgroundController(
        id: String,
        onPause: (reason: String) -> Unit,
        onResume: () -> Unit
    ) {
        val currentlyPaused: Boolean
        synchronized(lock) {
            bgControllers[id] = BackgroundController(id, onPause, onResume)
            currentlyPaused = _areBackgroundDownloadsPaused.value
        }
        if (currentlyPaused) {
            runCatching { onPause("registered_while_foreground_active") }
        }
    }

    fun unregisterBackgroundController(id: String) {
        synchronized(lock) {
            bgControllers.remove(id)
        }
    }

    /**
     * Returns true ONLY when no foreground audio or video player is connecting,
     * buffering, reconnecting, or actively playing.
     */
    fun isBackgroundNetworkAllowed(): Boolean = !_areBackgroundDownloadsPaused.value

    /**
     * Suspends indefinitely until all foreground audio and video players have stopped.
     * Never resumes on a fixed timeout while playback is still active.
     */
    suspend fun awaitBackgroundNetworkAllowed() {
        if (!_areBackgroundDownloadsPaused.value) return
        _areBackgroundDownloadsPaused.first { !it }
    }

    /**
     * Blocking wait for OkHttp interceptors / background IO threads, respecting thread
     * interruption and custom abort checks (e.g., OkHttp call cancellation).
     * Returns true if background network became allowed, false if aborted/interrupted.
     */
    fun awaitBackgroundNetworkAllowedBlocking(
        pollIntervalMs: Long = 150L,
        shouldAbort: () -> Boolean = { false }
    ): Boolean {
        while (_areBackgroundDownloadsPaused.value) {
            if (shouldAbort() || Thread.currentThread().isInterrupted) {
                return false
            }
            try {
                Thread.sleep(pollIntervalMs)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                return false
            }
        }
        return !shouldAbort()
    }

    fun activeSessionIds(): Set<String> = synchronized(lock) {
        sessions.keys.toSet()
    }

    fun activeSessionSnapshot(): List<ActiveSession> = synchronized(lock) {
        sessions.values.toList()
    }

    fun setResumeGracePeriodForTest(gracePeriodMs: Long) {
        resumeGracePeriodMs = gracePeriodMs.coerceAtLeast(0L)
    }

    fun resetForTest() {
        synchronized(lock) {
            pendingResumeJob?.cancel()
            pendingResumeJob = null
            sessions.clear()
            bgControllers.clear()
            _isAnyForegroundMediaActive.value = false
            _areBackgroundDownloadsPaused.value = false
            _activeAudioPlayerCount.value = 0
            _activeVideoPlayerCount.value = 0
            resumeGracePeriodMs = DEFAULT_RESUME_GRACE_PERIOD_MS
        }
    }
}
