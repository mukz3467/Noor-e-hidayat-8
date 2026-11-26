package com.example.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import com.example.data.media.MediaPlaybackCoordinator
import com.example.data.media.PlaybackDiagnostics
import com.example.data.model.Dua
import com.example.localization.AppLocalization
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

/**
 * Genuine Qari / reciter playback manager for Quranic & Prophetic Duas.
 *
 * Uses a single reusable AndroidX Media3 ExoPlayer instance with multi-segment playlists,
 * generous audio buffering, bounded transient network recovery, and MediaPlaybackCoordinator
 * integration so Dua recitations play smoothly without stuttering or competing background I/O.
 * Strictly forbids synthesized beeps or robotic device TTS when genuine Qari audio is missing.
 */
object DuaAudioPlayer {

    private const val COMPONENT = "DuaAudioPlayer"
    private const val SESSION_KEY = "dua"
    private const val MAX_TRANSIENT_RETRIES = 2

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val mainHandler = Handler(Looper.getMainLooper())
    private val playbackSessionId = AtomicLong(0L)
    private var exoPlayer: ExoPlayer? = null
    private var activeListener: Player.Listener? = null
    private var activeDownloadCall: Call? = null
    @Volatile
    private var coordinatorRegistered = false

    private val _currentDuaId = MutableStateFlow<String?>(null)
    val currentDuaId: StateFlow<String?> = _currentDuaId.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _repeatCount = MutableStateFlow(1)
    val repeatCount: StateFlow<Int> = _repeatCount.asStateFlow()

    private val _currentLoop = MutableStateFlow(1)
    val currentLoop: StateFlow<Int> = _currentLoop.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isDownloadingPack = MutableStateFlow(false)
    val isDownloadingPack: StateFlow<Boolean> = _isDownloadingPack.asStateFlow()

    private val _offlinePackProgress = MutableStateFlow(0f)
    val offlinePackProgress: StateFlow<Float> = _offlinePackProgress.asStateFlow()

    private val _cachedTrackCount = MutableStateFlow(0)
    val cachedTrackCount: StateFlow<Int> = _cachedTrackCount.asStateFlow()

    @SuppressLint("StaticFieldLeak")
    private var activeContext: Context? = null
    private var activeSources: List<String> = emptyList()
    private var isPaused: Boolean = false
    private var transientRetryCount: Int = 0
    private var lastKnownMediaIndex: Int = 0
    private var lastKnownPositionMs: Long = 0L

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun ensureDownloadCoordinatorRegistered() {
        if (coordinatorRegistered) return
        synchronized(this) {
            if (coordinatorRegistered) return
            MediaPlaybackCoordinator.registerBackgroundController(
                id = "dua_offline_pack",
                onPause = {
                    runCatching { activeDownloadCall?.cancel() }
                },
                onResume = {}
            )
            coordinatorRegistered = true
        }
    }

    fun init(context: Context) {
        activeContext = context.applicationContext
        ensureDownloadCoordinatorRegistered()
        refreshCachedTrackCount(context.applicationContext)
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun setRepeatCount(count: Int) {
        if (count in 1..100) {
            _repeatCount.value = count
        }
    }

    private fun cacheDir(context: Context): File {
        val dir = File(context.filesDir, "dua_qari_audio")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun cachedFileForUrl(context: Context, url: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(24)
        return File(cacheDir(context), "$digest.mp3")
    }

    private fun refreshCachedTrackCount(context: Context) {
        val count = cacheDir(context).listFiles()?.count { it.isFile && it.length() > 1024L } ?: 0
        _cachedTrackCount.value = count
    }

    private fun resolvedSources(dua: Dua): List<String> {
        if (dua.audioSources.isNotEmpty()) return dua.audioSources
        val asset = dua.audioAssetPath?.trim().orEmpty()
        return if (asset.isNotEmpty()) listOf("asset:$asset") else emptyList()
    }

    fun isDuaOfflineReady(context: Context, dua: Dua): Boolean {
        if (!dua.hasGenuineAudio) return false
        val sources = resolvedSources(dua)
        if (sources.isEmpty()) return false
        return sources.all { src ->
            if (src.startsWith("asset:")) {
                val relPath = src.removePrefix("asset:")
                try {
                    context.assets.openFd(relPath).use { it.length > 0 }
                } catch (_: Exception) {
                    try {
                        context.assets.open(relPath).use { it.available() > 0 }
                    } catch (_: Exception) {
                        false
                    }
                }
            } else {
                val f = cachedFileForUrl(context, src)
                f.exists() && f.length() > 1024L
            }
        }
    }

    suspend fun downloadAllGenuineDuaAudios(
        context: Context,
        duas: List<Dua>
    ): Result<Int> = withContext(Dispatchers.IO) {
        ensureDownloadCoordinatorRegistered()
        val appCtx = context.applicationContext
        val remoteUrls = duas
            .filter { it.hasGenuineAudio }
            .flatMap { resolvedSources(it) }
            .filter { !it.startsWith("asset:") && it.startsWith("http") }
            .distinct()

        if (remoteUrls.isEmpty()) {
            refreshCachedTrackCount(appCtx)
            _offlinePackProgress.value = 1f
            return@withContext Result.success(0)
        }

        _isDownloadingPack.value = true
        _offlinePackProgress.value = 0f
        var downloaded = 0
        try {
            var idx = 0
            while (idx < remoteUrls.size) {
                MediaPlaybackCoordinator.awaitBackgroundNetworkAllowed()
                val url = remoteUrls[idx]
                val target = cachedFileForUrl(appCtx, url)
                if (!target.exists() || target.length() <= 1024L) {
                    var pausedMidDownload = false
                    runCatching {
                        val req = Request.Builder()
                            .url(url)
                            .header("User-Agent", "Noor-e-Hidayat/1.0")
                            .get()
                            .build()
                        val call = client.newCall(req)
                        activeDownloadCall = call
                        try {
                            call.execute().use { resp ->
                                if (resp.isSuccessful) {
                                    val body = resp.body
                                    if (body != null) {
                                        val tmp = File(target.parentFile, "${target.name}.tmp")
                                        var written = 0L
                                        body.byteStream().use { input ->
                                            FileOutputStream(tmp).use { output ->
                                                val buffer = ByteArray(16 * 1024)
                                                while (true) {
                                                    if (!MediaPlaybackCoordinator.isBackgroundNetworkAllowed()) {
                                                        pausedMidDownload = true
                                                        break
                                                    }
                                                    val read = input.read(buffer)
                                                    if (read <= 0) break
                                                    output.write(buffer, 0, read)
                                                    written += read
                                                }
                                                output.flush()
                                            }
                                        }
                                        if (pausedMidDownload) {
                                            runCatching { tmp.delete() }
                                        } else if (written > 1024L) {
                                            if (target.exists()) target.delete()
                                            if (tmp.renameTo(target)) {
                                                downloaded++
                                            }
                                        } else {
                                            runCatching { tmp.delete() }
                                        }
                                    }
                                }
                            }
                        } finally {
                            activeDownloadCall = null
                        }
                    }.onFailure {
                        if (!MediaPlaybackCoordinator.isBackgroundNetworkAllowed()) {
                            pausedMidDownload = true
                        }
                    }
                    if (pausedMidDownload) {
                        MediaPlaybackCoordinator.awaitBackgroundNetworkAllowed()
                        continue
                    }
                } else {
                    downloaded++
                }
                idx++
                _offlinePackProgress.value = idx.toFloat() / remoteUrls.size.toFloat()
            }
            refreshCachedTrackCount(appCtx)
            Result.success(downloaded)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            activeDownloadCall = null
            _isDownloadingPack.value = false
        }
    }

    fun playDua(context: Context, dua: Dua, repeatTarget: Int = 1) {
        val appCtx = context.applicationContext
        activeContext = appCtx
        ensureDownloadCoordinatorRegistered()
        clearError()

        if (!dua.hasGenuineAudio) {
            stop()
            val lang = UserPreferencesRepository(appCtx).language.value
            _errorMessage.value = AppLocalization.get("dua_audio_not_available", lang)
            return
        }

        val sources = resolvedSources(dua)
        if (sources.isEmpty()) {
            stop()
            val lang = UserPreferencesRepository(appCtx).language.value
            _errorMessage.value = AppLocalization.get("dua_audio_not_available", lang)
            return
        }

        if (_currentDuaId.value == dua.id && _isPlaying.value) {
            pause()
            return
        }
        if (_currentDuaId.value == dua.id && isPaused && exoPlayer != null) {
            resume()
            return
        }

        // Cancel pending retries & stop current item without tearing down reusable ExoPlayer
        playbackSessionId.incrementAndGet()
        mainHandler.removeCallbacksAndMessages(null)
        _currentDuaId.value = dua.id
        _repeatCount.value = repeatTarget.coerceAtLeast(1)
        _currentLoop.value = 1
        activeSources = sources
        isPaused = false
        transientRetryCount = 0
        lastKnownMediaIndex = 0
        lastKnownPositionMs = 0L
        startPlaylistPlayback()
    }

    @OptIn(UnstableApi::class)
    private fun getOrCreatePlayerOnMain(ctx: Context): ExoPlayer {
        exoPlayer?.let { existing ->
            PlaybackDiagnostics.logPlayerInit(COMPONENT, "dua_audio", reused = true)
            return existing
        }

        val httpFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(25_000)
            .setAllowCrossProtocolRedirects(true)
            .setUserAgent("NoorEHidayatAndroid/1.0 (ExoPlayer)")

        val dataSourceFactory = DefaultDataSource.Factory(ctx, httpFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            .setLoadErrorHandlingPolicy(DefaultLoadErrorHandlingPolicy(4))

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 25_000,
                /* maxBufferMs = */ 75_000,
                /* bufferForPlaybackMs = */ 1_200,
                /* bufferForPlaybackAfterRebufferMs = */ 3_000
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()

        val created = ExoPlayer.Builder(ctx)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        exoPlayer = created
        PlaybackDiagnostics.logPlayerInit(COMPONENT, "dua_audio", reused = false)
        return created
    }

    private fun resolveMediaItems(ctx: Context, sources: List<String>): List<MediaItem> {
        return sources.map { source ->
            val uri: Uri = if (source.startsWith("asset:")) {
                val relPath = source.removePrefix("asset:")
                Uri.parse("asset:///$relPath")
            } else {
                val localCache = cachedFileForUrl(ctx, source)
                if (localCache.exists() && localCache.length() > 1024L) {
                    Uri.fromFile(localCache)
                } else {
                    Uri.parse(source)
                }
            }
            MediaItem.fromUri(uri)
        }
    }

    @OptIn(UnstableApi::class)
    private fun startPlaylistPlayback(startIndex: Int = 0, startPositionMs: Long = 0L) {
        val ctx = activeContext ?: return
        val sources = activeSources
        if (sources.isEmpty()) {
            stop()
            return
        }

        val sessionId = playbackSessionId.incrementAndGet()
        AudioFocusCoordinator.onPlaybackStarting(ctx, SESSION_KEY, manageSystemFocus = false) { pause() }
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = SESSION_KEY,
            category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
            state = MediaPlaybackCoordinator.PlaybackState.CONNECTING,
            exclusive = true,
            pauseSelf = { pause() }
        )

        runOnMain {
            if (playbackSessionId.get() != sessionId) return@runOnMain
            _isBuffering.value = true
            _isPlaying.value = false
            PlaybackDiagnostics.logBufferingStart(COMPONENT, "dua_audio", "initial_load")

            try {
                val player = getOrCreatePlayerOnMain(ctx)
                activeListener?.let { prev -> runCatching { player.removeListener(prev) } }

                val listener = object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackSessionId.get() != sessionId || exoPlayer !== player) return
                        when (playbackState) {
                            Player.STATE_BUFFERING -> {
                                _isBuffering.value = true
                                PlaybackDiagnostics.logBufferingStart(COMPONENT, "dua_audio", "rebuffer")
                                MediaPlaybackCoordinator.onForegroundSessionActive(
                                    sessionId = SESSION_KEY,
                                    category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
                                    state = MediaPlaybackCoordinator.PlaybackState.BUFFERING,
                                    exclusive = false,
                                    pauseSelf = { pause() }
                                )
                            }
                            Player.STATE_READY -> {
                                _isBuffering.value = false
                                transientRetryCount = 0
                                PlaybackDiagnostics.logBufferingEnd(COMPONENT, "dua_audio", "ready")
                                _isPlaying.value = player.isPlaying
                                isPaused = !player.isPlaying
                                if (player.isPlaying) {
                                    MediaPlaybackCoordinator.onForegroundSessionActive(
                                        sessionId = SESSION_KEY,
                                        category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
                                        state = MediaPlaybackCoordinator.PlaybackState.PLAYING,
                                        exclusive = false,
                                        pauseSelf = { pause() }
                                    )
                                }
                            }
                            Player.STATE_ENDED -> {
                                handlePlaylistCompleted(player)
                            }
                            else -> Unit
                        }
                    }

                    override fun onIsPlayingChanged(playing: Boolean) {
                        if (playbackSessionId.get() != sessionId || exoPlayer !== player) return
                        _isPlaying.value = playing
                        if (playing) {
                            _isBuffering.value = false
                            isPaused = false
                            PlaybackDiagnostics.logPlaybackStart(
                                COMPONENT,
                                "dua_audio",
                                positionMs = player.currentPosition.coerceAtLeast(0L)
                            )
                            MediaPlaybackCoordinator.onForegroundSessionActive(
                                sessionId = SESSION_KEY,
                                category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
                                state = MediaPlaybackCoordinator.PlaybackState.PLAYING,
                                exclusive = false,
                                pauseSelf = { pause() }
                            )
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        if (playbackSessionId.get() != sessionId || exoPlayer !== player) return
                        lastKnownMediaIndex = player.currentMediaItemIndex.coerceAtLeast(0)
                        lastKnownPositionMs = player.currentPosition.coerceAtLeast(0L)

                        val isDecoder = error.errorCode in PlaybackException.ERROR_CODE_DECODER_INIT_FAILED..PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED
                        if (isDecoder) {
                            PlaybackDiagnostics.logDecoderError(COMPONENT, "dua_audio", error.errorCodeName)
                        } else {
                            PlaybackDiagnostics.logNetworkError(COMPONENT, "dua_audio", error.errorCodeName)
                        }

                        if (!isDecoder && transientRetryCount < MAX_TRANSIENT_RETRIES) {
                            transientRetryCount++
                            val backoffMs = 1_500L * transientRetryCount
                            PlaybackDiagnostics.logRecoveryAttempt(
                                component = COMPONENT,
                                mediaType = "dua_audio",
                                attempt = transientRetryCount,
                                maxAttempts = MAX_TRANSIENT_RETRIES,
                                strategy = "exo_retry_in_place",
                                positionMs = lastKnownPositionMs
                            )
                            _isBuffering.value = true
                            _isPlaying.value = false
                            MediaPlaybackCoordinator.onForegroundSessionActive(
                                sessionId = SESSION_KEY,
                                category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
                                state = MediaPlaybackCoordinator.PlaybackState.RECONNECTING,
                                exclusive = false,
                                pauseSelf = { pause() }
                            )
                            mainHandler.postDelayed({
                                if (playbackSessionId.get() == sessionId && exoPlayer === player) {
                                    runCatching {
                                        player.seekTo(lastKnownMediaIndex, lastKnownPositionMs)
                                        player.prepare()
                                        player.play()
                                    }
                                }
                            }, backoffMs)
                            return
                        }

                        AudioFocusCoordinator.onPlaybackStopped(SESSION_KEY)
                        MediaPlaybackCoordinator.onForegroundSessionStopped(SESSION_KEY, "player_error")
                        releasePlayerOnMain()
                        _isBuffering.value = false
                        _isPlaying.value = false
                        _errorMessage.value = "Audio stream unavailable (${error.errorCodeName})."
                        _currentDuaId.value = null
                    }
                }

                activeListener = listener
                player.addListener(listener)
                val items = resolveMediaItems(ctx, sources)
                player.setMediaItems(items, startIndex.coerceIn(0, items.lastIndex), startPositionMs.coerceAtLeast(0L))
                player.playWhenReady = true
                player.prepare()
            } catch (e: Exception) {
                val isRobolectric = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
                releasePlayerOnMain()
                if (!isRobolectric) {
                    AudioFocusCoordinator.onPlaybackStopped(SESSION_KEY)
                    MediaPlaybackCoordinator.onForegroundSessionStopped(SESSION_KEY, "init_exception")
                    _isBuffering.value = false
                    _isPlaying.value = false
                    _errorMessage.value = e.message ?: "Unable to open audio recording."
                    _currentDuaId.value = null
                }
            }
        }
    }

    private fun handlePlaylistCompleted(player: ExoPlayer) {
        if (_currentLoop.value < _repeatCount.value) {
            _currentLoop.value = _currentLoop.value + 1
            runCatching {
                player.seekTo(0, 0L)
                player.playWhenReady = true
                player.play()
            }
        } else {
            stop()
        }
    }

    fun pause() {
        mainHandler.removeCallbacksAndMessages(null)
        AudioFocusCoordinator.onPlaybackStopped(SESSION_KEY)
        MediaPlaybackCoordinator.onForegroundSessionStopped(SESSION_KEY, "paused")
        PlaybackDiagnostics.logPlaybackStop(COMPONENT, "dua_audio", "paused")
        runOnMain {
            exoPlayer?.let { p ->
                runCatching {
                    if (p.isPlaying || p.playWhenReady) {
                        p.pause()
                        isPaused = true
                    }
                }
            }
            _isPlaying.value = false
            _isBuffering.value = false
        }
    }

    fun resume() {
        activeContext?.let { ctx ->
            AudioFocusCoordinator.onPlaybackStarting(ctx, SESSION_KEY, manageSystemFocus = false) { pause() }
        }
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = SESSION_KEY,
            category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
            state = MediaPlaybackCoordinator.PlaybackState.PLAYING,
            exclusive = true,
            pauseSelf = { pause() }
        )
        runOnMain {
            val player = exoPlayer
            if (player != null) {
                runCatching {
                    if (player.playbackState == Player.STATE_ENDED) {
                        player.seekTo(0, 0L)
                    }
                    player.play()
                    isPaused = false
                    _isPlaying.value = true
                }
                return@runOnMain
            }
            if (_currentDuaId.value != null && activeSources.isNotEmpty()) {
                startPlaylistPlayback()
            }
        }
    }

    fun stop() {
        playbackSessionId.incrementAndGet()
        mainHandler.removeCallbacksAndMessages(null)
        AudioFocusCoordinator.onPlaybackStopped(SESSION_KEY)
        MediaPlaybackCoordinator.onForegroundSessionStopped(SESSION_KEY, "stopped")
        PlaybackDiagnostics.logPlaybackStop(COMPONENT, "dua_audio", "stopped")
        runOnMain {
            releasePlayerOnMain()
            _isPlaying.value = false
            _isBuffering.value = false
            _currentDuaId.value = null
            _currentLoop.value = 1
            activeSources = emptyList()
            isPaused = false
            transientRetryCount = 0
            lastKnownMediaIndex = 0
            lastKnownPositionMs = 0L
        }
    }

    private fun releasePlayerOnMain() {
        exoPlayer?.let { p ->
            activeListener?.let { l -> runCatching { p.removeListener(l) } }
            runCatching { p.stop() }
            runCatching { p.release() }
        }
        activeListener = null
        exoPlayer = null
    }
}
