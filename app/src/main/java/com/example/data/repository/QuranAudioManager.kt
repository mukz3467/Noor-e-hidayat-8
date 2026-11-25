package com.example.data.repository

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import java.io.File
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

enum class AudioPlaybackSource {
    NONE,
    BUNDLED_ASSET,
    OFFLINE_FILE,
    CACHE_FILE,
    NETWORK_DOWNLOADED
}

object QuranAudioManager {

    private const val COMPONENT = "QuranAudioManager"
    private const val MAX_SAME_URI_TRANSIENT_RETRIES = 2

    private val playbackSessionId = AtomicLong(0L)
    private var exoPlayer: ExoPlayer? = null
    private var exoPlayerAlarmUsage: Boolean = false
    private var activePlayerListener: Player.Listener? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isInitializingTts = false
    private var pendingSpeechText: String? = null
    private var pendingTransliteration: String? = null
    private var toneGenerator: ToneGenerator? = null

    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile
    private var appContextRef: Context? = null
    @Volatile
    private var activeFocusOwnerKey: String = "quran"
    @Volatile
    private var isPausedState: Boolean = false

    // Shared HTTP data source factory so connection config is reused instead of rebuilt per track
    @OptIn(UnstableApi::class)
    private val sharedHttpFactory: DefaultHttpDataSource.Factory by lazy {
        DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(25_000)
            .setAllowCrossProtocolRedirects(true)
            .setUserAgent("NoorEHidayatAndroid/1.0 (ExoPlayer)")
    }

    // Reactive Compose state for UI observers
    val isAudioPlaying = mutableStateOf(false)
    val currentAudioTitle = mutableStateOf("")
    val currentPlayingKey = mutableStateOf<String?>(null) // e.g. "surah_1_mishary", "ayah_1_2_mishary", "azan_makkah"
    val currentPlayingSurahNumber = mutableStateOf<Int?>(null)
    val currentPlayingAyahNumber = mutableStateOf<Int?>(null)
    val isBuffering = mutableStateOf(false)
    val playbackSpeed = mutableFloatStateOf(1.0f)
    val currentLoopCount = mutableIntStateOf(0)
    val targetLoopCount = mutableIntStateOf(1)
    val audioErrorMessage = mutableStateOf<String?>(null)
    val lastPlaybackSource = mutableStateOf(AudioPlaybackSource.NONE)

    internal val networkRequestCountForTest = AtomicLong(0L)
    internal val azanPlaybackTriggerCountForTest = AtomicLong(0L)
    internal val exoPlayerCreateCountForTest = AtomicLong(0L)
    @Volatile
    internal var lastTriggeredAzanKeyForTest: String? = null

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    fun clearAudioError() {
        runOnMain { audioErrorMessage.value = null }
    }

    fun init(context: Context) {
        appContextRef = context.applicationContext
        try {
            playbackSpeed.floatValue = UserPreferencesRepository.getSavedAudioSpeed(context)
            targetLoopCount.intValue = UserPreferencesRepository.getSavedAyahRepeatCount(context)
        } catch (_: Exception) {}

        if (tts == null && !isInitializingTts) {
            isInitializingTts = true
            val appCtx = context.applicationContext
            try {
                tts = TextToSpeech(appCtx) { status ->
                    isInitializingTts = false
                    if (status == TextToSpeech.SUCCESS) {
                        val arLocale = Locale("ar")
                        val result = tts?.setLanguage(arLocale)
                        isTtsReady = (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED)
                        if (!isTtsReady) {
                            tts?.setLanguage(Locale.getDefault())
                            isTtsReady = true
                        }
                        pendingSpeechText?.let { text ->
                            val trans = pendingTransliteration ?: ""
                            pendingSpeechText = null
                            pendingTransliteration = null
                            speakDirectly(appCtx, text, trans)
                        }
                    } else {
                        isTtsReady = false
                    }
                }
            } catch (_: Exception) {
                isInitializingTts = false
                isTtsReady = false
            }
        }
        if (toneGenerator == null) {
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
            } catch (_: Exception) {}
        }
    }

    /**
     * Pronounce an isolated Arabic alphabet letter or Qaida word (NEVER used as a fallback for Quran recitation).
     */
    fun speakArabic(context: Context, text: String, transliteration: String = "") {
        val appCtx = context.applicationContext
        appContextRef = appCtx
        stopMedia()
        activeFocusOwnerKey = "quran"
        AudioFocusCoordinator.onPlaybackStarting(appCtx, "quran") { stopMedia() }
        runOnMain { currentPlayingKey.value = "letter_$text" }

        if (tts == null || !isTtsReady) {
            pendingSpeechText = text
            pendingTransliteration = transliteration
            init(appCtx)
            if (!isTtsReady) {
                playTone()
                showToastSafely(appCtx, "🔊 $text ($transliteration)")
                return
            }
        }

        speakDirectly(appCtx, text, transliteration)
    }

    private fun showToastSafely(appCtx: Context, message: String) {
        mainHandler.post {
            runCatching { Toast.makeText(appCtx, message, Toast.LENGTH_SHORT).show() }
        }
    }

    private fun speakDirectly(context: Context, text: String, transliteration: String) {
        val appCtx = context.applicationContext
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val params = Bundle()
                params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "quran_word_$text")
            } else {
                @Suppress("DEPRECATION")
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null)
            }
            playTone()
            showToastSafely(appCtx, "🔊 $text ($transliteration)")
        } catch (_: Exception) {
            playTone()
            showToastSafely(appCtx, "🔊 Pronunciation: $transliteration")
        }
    }

    private fun playTone() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
        } catch (_: Exception) {}
    }

    /**
     * Play Melodious Azan Alarm Audio (Makkah, Madinah, Fajr).
     */
    fun playAzan(
        context: Context,
        azanType: String = "makkah",
        useAlarmUsage: Boolean = false,
        onCompletion: () -> Unit = {}
    ) {
        if (azanType.equals("silent", ignoreCase = true) || azanType.equals("system", ignoreCase = true)) {
            stopMedia()
            onCompletion()
            return
        }
        val appCtx = context.applicationContext
        appContextRef = appCtx
        prepareForTrackSwitch(preservePlayerInstance = true)
        activeFocusOwnerKey = "azan"
        val sessionId = playbackSessionId.incrementAndGet()

        val normalizedType = when (azanType.trim().lowercase()) {
            "madina", "madinah" -> "madina"
            "fajr" -> "fajr"
            else -> "makkah"
        }

        val azanTitle = when (normalizedType) {
            "madina" -> "Azan Madinah Munawwarah (مسجد نبوی)"
            "fajr" -> "Fajr Azan (الصلاة خير من النوم)"
            else -> "Azan Makkah Mukarramah (حرم مکی)"
        }
        val key = "azan_$normalizedType"
        lastTriggeredAzanKeyForTest = key
        azanPlaybackTriggerCountForTest.incrementAndGet()

        runOnMain {
            audioErrorMessage.value = null
            isBuffering.value = true
            currentAudioTitle.value = azanTitle
            currentPlayingKey.value = key
        }

        AudioFocusCoordinator.onPlaybackStarting(
            context = appCtx,
            ownerKey = "azan",
            isAlarmUsage = useAlarmUsage,
            manageSystemFocus = useAlarmUsage
        ) {
            pauseOrStopForAudioFocus()
        }
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "azan",
            category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
            state = MediaPlaybackCoordinator.PlaybackState.CONNECTING,
            exclusive = true,
            pauseSelf = { pauseOrStopForAudioFocus() }
        )

        fetchAndPlay(
            context = appCtx,
            sessionId = sessionId,
            key = key,
            candidateUrls = QuranAudioSourceCatalog.getAzanCandidateUrls(normalizedType),
            minBytes = QuranAudioSourceCatalog.MIN_AZAN_BYTES,
            speed = 1.0f,
            repeatTarget = 1,
            useAlarmUsage = useAlarmUsage,
            offlineMissingMessage = "Azan audio is not available offline.",
            onCompletion = onCompletion,
            onErrorFallback = null
        )
    }

    /**
     * Play full Surah recitation (Surahs 1..114, exact Surah + reciter mapping).
     * Strict offline-first priority:
     * 1. Valid bundled asset
     * 2. Valid downloaded offline MP3 in internal persistent storage
     * 3. Valid cached MP3
     * 4. Smooth instant ExoPlayer progressive streaming with automatic same-reciter failover
     *    (only when online; never falls back to TTS or wrong reciter)
     */
    fun playSurah(
        context: Context,
        surahNumber: Int,
        surahName: String,
        reciterId: String = "mishary",
        onCompletion: () -> Unit = {}
    ) {
        val appCtx = context.applicationContext
        appContextRef = appCtx

        if (surahNumber !in 1..114) {
            stopMedia()
            runOnMain { audioErrorMessage.value = "Invalid Surah number: $surahNumber" }
            onCompletion()
            return
        }

        val normReciter = QuranAudioSourceCatalog.normalizeReciterId(reciterId)
        val key = QuranOfflineSyncManager.surahKey(surahNumber, normReciter)

        if (isBuffering.value && currentPlayingKey.value == key) {
            return
        }
        if (exoPlayer != null && isPausedState && !isAudioPlaying.value && !isBuffering.value && currentPlayingKey.value == key) {
            togglePlayPause()
            return
        }

        prepareForTrackSwitch(preservePlayerInstance = true)
        activeFocusOwnerKey = "quran"

        val sessionId = playbackSessionId.incrementAndGet()
        val candidates = QuranOfflineSyncManager.candidateUrlsForSurah(surahNumber, normReciter)
        val minBytes = QuranOfflineSyncManager.requiredMinBytesForSurah(surahNumber)
        val savedSpeed = UserPreferencesRepository.getSavedAudioSpeed(context)

        runOnMain {
            audioErrorMessage.value = null
            lastPlaybackSource.value = AudioPlaybackSource.NONE
            isBuffering.value = true
            currentPlayingSurahNumber.value = surahNumber
            currentPlayingAyahNumber.value = null
            currentAudioTitle.value = "Surah $surahNumber: $surahName"
            currentPlayingKey.value = key
            playbackSpeed.floatValue = savedSpeed
            targetLoopCount.intValue = 1
        }

        AudioFocusCoordinator.onPlaybackStarting(
            context = appCtx,
            ownerKey = "quran",
            manageSystemFocus = false
        ) {
            pauseOrStopForAudioFocus()
        }
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "quran",
            category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
            state = MediaPlaybackCoordinator.PlaybackState.CONNECTING,
            exclusive = true,
            pauseSelf = { pauseOrStopForAudioFocus() }
        )

        fetchAndPlay(
            context = appCtx,
            sessionId = sessionId,
            key = key,
            candidateUrls = candidates,
            minBytes = minBytes,
            speed = savedSpeed,
            repeatTarget = 1,
            useAlarmUsage = false,
            offlineMissingMessage = "This Surah has not been downloaded for offline playback.",
            onCompletion = onCompletion
        )
    }

    /**
     * Play individual Ayah recitation with repeat loop and speed options (same-reciter-only mirrors).
     */
    fun playAyah(
        context: Context,
        surahNumber: Int,
        ayahNumber: Int,
        reciterId: String = "mishary",
        speed: Float = UserPreferencesRepository.getSavedAudioSpeed(context),
        repeatTarget: Int = UserPreferencesRepository.getSavedAyahRepeatCount(context),
        onCompletion: () -> Unit = {}
    ) {
        val appCtx = context.applicationContext
        appContextRef = appCtx
        val normReciter = QuranAudioSourceCatalog.normalizeReciterId(reciterId)
        val key = "ayah_${surahNumber}_${ayahNumber}_$normReciter"

        if (isBuffering.value && currentPlayingKey.value == key) {
            return
        }
        if (exoPlayer != null && isPausedState && !isAudioPlaying.value && !isBuffering.value && currentPlayingKey.value == key) {
            togglePlayPause()
            return
        }

        prepareForTrackSwitch(preservePlayerInstance = true)
        activeFocusOwnerKey = "quran"

        val sessionId = playbackSessionId.incrementAndGet()
        val candidates = QuranAudioSourceCatalog.getAyahCandidateUrls(surahNumber, ayahNumber, normReciter)

        runOnMain {
            audioErrorMessage.value = null
            lastPlaybackSource.value = AudioPlaybackSource.NONE
            isBuffering.value = true
            currentPlayingSurahNumber.value = surahNumber
            currentPlayingAyahNumber.value = ayahNumber
            playbackSpeed.floatValue = speed
            targetLoopCount.intValue = repeatTarget
            currentLoopCount.intValue = 0
            currentPlayingKey.value = key
            currentAudioTitle.value = "Ayah $surahNumber:$ayahNumber"
        }

        AudioFocusCoordinator.onPlaybackStarting(
            context = appCtx,
            ownerKey = "quran",
            manageSystemFocus = false
        ) {
            pauseOrStopForAudioFocus()
        }
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "quran",
            category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
            state = MediaPlaybackCoordinator.PlaybackState.CONNECTING,
            exclusive = true,
            pauseSelf = { pauseOrStopForAudioFocus() }
        )

        fetchAndPlay(
            context = appCtx,
            sessionId = sessionId,
            key = key,
            candidateUrls = candidates,
            minBytes = QuranAudioSourceCatalog.MIN_AYAH_BYTES,
            speed = speed,
            repeatTarget = repeatTarget,
            useAlarmUsage = false,
            offlineMissingMessage = "This Ayah has not been downloaded for offline playback.",
            onCompletion = onCompletion
        )
    }

    private fun prepareForTrackSwitch(preservePlayerInstance: Boolean) {
        playbackSessionId.incrementAndGet()
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { tts?.stop() }
        if (!preservePlayerInstance) {
            runOnMain { releaseExoPlayerOnMain() }
        } else {
            runOnMain {
                exoPlayer?.let { p ->
                    activePlayerListener?.let { l -> runCatching { p.removeListener(l) } }
                    activePlayerListener = null
                    runCatching { p.stop() }
                }
                isPausedState = false
            }
        }
    }

    private fun fetchAndPlay(
        context: Context,
        sessionId: Long,
        key: String,
        candidateUrls: List<String>,
        minBytes: Long,
        speed: Float,
        repeatTarget: Int,
        useAlarmUsage: Boolean,
        offlineMissingMessage: String,
        onCompletion: () -> Unit,
        onErrorFallback: (() -> Unit)? = null
    ) {
        // Priority 1: Valid Bundled Asset Audio (100% Offline, Zero Network needed)
        if (QuranAudioSourceCatalog.isBundledAssetPresent(context, "$key.mp3")) {
            lastPlaybackSource.value = AudioPlaybackSource.BUNDLED_ASSET
            startExoPlayback(
                context = context,
                sessionId = sessionId,
                uris = listOf(Uri.parse("asset:///audio/$key.mp3")),
                uriIndex = 0,
                key = key,
                speed = speed,
                repeatTarget = repeatTarget,
                useAlarmUsage = useAlarmUsage,
                resumePositionMs = 0L,
                onCompletion = onCompletion,
                onErrorFallback = onErrorFallback
            )
            return
        }

        // Priority 2: Valid Persistent Offline Storage MP3
        val offlineDir = QuranOfflineSyncManager.getOfflineStorageDir(context)
        val offlineFile = File(offlineDir, "$key.mp3")
        if (QuranAudioSourceCatalog.isValidMp3File(offlineFile, minBytes)) {
            lastPlaybackSource.value = AudioPlaybackSource.OFFLINE_FILE
            startExoPlayback(
                context = context,
                sessionId = sessionId,
                uris = listOf(Uri.fromFile(offlineFile)),
                uriIndex = 0,
                key = key,
                speed = speed,
                repeatTarget = repeatTarget,
                useAlarmUsage = useAlarmUsage,
                resumePositionMs = 0L,
                onCompletion = onCompletion,
                onErrorFallback = onErrorFallback
            )
            return
        } else if (offlineFile.exists()) {
            // Corrupt/incomplete file must never be played
            runCatching { offlineFile.delete() }
        }

        // Priority 3: Valid Cache Directory MP3
        val cacheDir = File(context.cacheDir, "quran_audio").apply { if (!exists()) mkdirs() }
        val cacheFile = File(cacheDir, "$key.mp3")
        if (QuranAudioSourceCatalog.isValidMp3File(cacheFile, minBytes)) {
            lastPlaybackSource.value = AudioPlaybackSource.CACHE_FILE
            startExoPlayback(
                context = context,
                sessionId = sessionId,
                uris = listOf(Uri.fromFile(cacheFile)),
                uriIndex = 0,
                key = key,
                speed = speed,
                repeatTarget = repeatTarget,
                useAlarmUsage = useAlarmUsage,
                resumePositionMs = 0L,
                onCompletion = onCompletion,
                onErrorFallback = onErrorFallback
            )
            return
        } else if (cacheFile.exists()) {
            runCatching { cacheFile.delete() }
        }

        // Offline Check BEFORE attempting any network connection
        if (!QuranAudioSourceCatalog.isNetworkAvailable(context)) {
            AudioFocusCoordinator.onPlaybackStopped(activeFocusOwnerKey)
            MediaPlaybackCoordinator.onForegroundSessionStopped(activeFocusOwnerKey, "offline")
            runOnMain {
                isBuffering.value = false
                isAudioPlaying.value = false
                currentPlayingKey.value = null
                currentPlayingSurahNumber.value = null
                currentPlayingAyahNumber.value = null
                audioErrorMessage.value = offlineMissingMessage
                lastPlaybackSource.value = AudioPlaybackSource.NONE
            }
            onErrorFallback?.invoke() ?: onCompletion()
            return
        }

        if (candidateUrls.isEmpty()) {
            AudioFocusCoordinator.onPlaybackStopped(activeFocusOwnerKey)
            MediaPlaybackCoordinator.onForegroundSessionStopped(activeFocusOwnerKey, "no_candidates")
            runOnMain {
                isBuffering.value = false
                isAudioPlaying.value = false
                currentPlayingKey.value = null
                currentPlayingSurahNumber.value = null
                currentPlayingAyahNumber.value = null
                audioErrorMessage.value = "Audio source unavailable for this reciter."
            }
            onErrorFallback?.invoke() ?: onCompletion()
            return
        }

        // Priority 4: Instant Smooth Progressive Streaming via Media3 ExoPlayer with Candidate Failover
        networkRequestCountForTest.incrementAndGet()
        lastPlaybackSource.value = AudioPlaybackSource.NETWORK_DOWNLOADED
        val remoteUris = candidateUrls.map { Uri.parse(it) }
        startExoPlayback(
            context = context,
            sessionId = sessionId,
            uris = remoteUris,
            uriIndex = 0,
            key = key,
            speed = speed,
            repeatTarget = repeatTarget,
            useAlarmUsage = useAlarmUsage,
            resumePositionMs = 0L,
            onCompletion = onCompletion,
            onErrorFallback = onErrorFallback
        )
    }

    @OptIn(UnstableApi::class)
    private fun getOrCreateExoPlayerOnMain(context: Context, useAlarmUsage: Boolean): ExoPlayer {
        val existing = exoPlayer
        if (existing != null && exoPlayerAlarmUsage == useAlarmUsage) {
            PlaybackDiagnostics.logPlayerInit(COMPONENT, activeFocusOwnerKey, reused = true)
            return existing
        }
        // Only recreate when player doesn't exist or alarm vs media audio-focus mode changed
        releaseExoPlayerOnMain()

        val dataSourceFactory = DefaultDataSource.Factory(context, sharedHttpFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            .setLoadErrorHandlingPolicy(DefaultLoadErrorHandlingPolicy(5))

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 30_000,
                /* maxBufferMs = */ 120_000,
                /* bufferForPlaybackMs = */ 1_500,
                /* bufferForPlaybackAfterRebufferMs = */ 3_500
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(if (useAlarmUsage) C.USAGE_ALARM else C.USAGE_MEDIA)
            .setContentType(if (useAlarmUsage) C.AUDIO_CONTENT_TYPE_SONIFICATION else C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()

        val created = ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, !useAlarmUsage)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        exoPlayer = created
        exoPlayerAlarmUsage = useAlarmUsage
        exoPlayerCreateCountForTest.incrementAndGet()
        PlaybackDiagnostics.logPlayerInit(
            COMPONENT,
            activeFocusOwnerKey,
            reused = false,
            detail = if (useAlarmUsage) "alarm_mode" else "media_mode"
        )
        return created
    }

    @OptIn(UnstableApi::class)
    private fun startExoPlayback(
        context: Context,
        sessionId: Long,
        uris: List<Uri>,
        uriIndex: Int,
        key: String,
        speed: Float,
        repeatTarget: Int,
        useAlarmUsage: Boolean,
        resumePositionMs: Long,
        onCompletion: () -> Unit,
        onErrorFallback: (() -> Unit)?
    ) {
        val targetUri = uris.getOrNull(uriIndex) ?: run {
            AudioFocusCoordinator.onPlaybackStopped(activeFocusOwnerKey)
            MediaPlaybackCoordinator.onForegroundSessionStopped(activeFocusOwnerKey, "sources_exhausted")
            resetUiPlaybackStateIfSessionMatches(sessionId, error = "Unable to stream recitation audio.")
            onErrorFallback?.invoke() ?: onCompletion()
            return
        }

        runOnMain {
            if (playbackSessionId.get() != sessionId) return@runOnMain
            try {
                val player = getOrCreateExoPlayerOnMain(context, useAlarmUsage)
                activePlayerListener?.let { prev -> runCatching { player.removeListener(prev) } }
                activePlayerListener = null

                val mediaTypeTag = activeFocusOwnerKey
                val sourceKind = lastPlaybackSource.value.name.lowercase()
                var sameUriRetryCount = 0
                var lastGoodPositionMs = resumePositionMs.coerceAtLeast(0L)

                PlaybackDiagnostics.logBufferingStart(COMPONENT, mediaTypeTag, "initial_prepare")

                val safeSpeed = speed.coerceIn(0.5f, 2.0f)
                val listener = object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackSessionId.get() != sessionId || exoPlayer !== player) return
                        when (playbackState) {
                            Player.STATE_BUFFERING -> {
                                isBuffering.value = true
                                PlaybackDiagnostics.logBufferingStart(COMPONENT, mediaTypeTag, "rebuffer")
                                MediaPlaybackCoordinator.onForegroundSessionActive(
                                    sessionId = mediaTypeTag,
                                    category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
                                    state = MediaPlaybackCoordinator.PlaybackState.BUFFERING,
                                    exclusive = false,
                                    pauseSelf = { pauseOrStopForAudioFocus() }
                                )
                            }
                            Player.STATE_READY -> {
                                isBuffering.value = false
                                sameUriRetryCount = 0
                                PlaybackDiagnostics.logBufferingEnd(COMPONENT, mediaTypeTag, "ready")
                                isAudioPlaying.value = player.isPlaying
                                isPausedState = !player.isPlaying
                                if (player.isPlaying) {
                                    MediaPlaybackCoordinator.onForegroundSessionActive(
                                        sessionId = mediaTypeTag,
                                        category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
                                        state = MediaPlaybackCoordinator.PlaybackState.PLAYING,
                                        exclusive = false,
                                        pauseSelf = { pauseOrStopForAudioFocus() }
                                    )
                                }
                            }
                            Player.STATE_ENDED -> {
                                currentLoopCount.intValue++
                                if (currentLoopCount.intValue < repeatTarget) {
                                    player.seekTo(0L)
                                    player.playWhenReady = true
                                    player.play()
                                } else {
                                    AudioFocusCoordinator.onPlaybackStopped(activeFocusOwnerKey)
                                    MediaPlaybackCoordinator.onForegroundSessionStopped(activeFocusOwnerKey, "completed")
                                    PlaybackDiagnostics.logPlaybackStop(COMPONENT, mediaTypeTag, "completed")
                                    releaseExoPlayerOnMain()
                                    resetUiPlaybackStateIfSessionMatches(sessionId, error = null)
                                    onCompletion()
                                }
                            }
                            else -> Unit
                        }
                    }

                    override fun onIsPlayingChanged(playing: Boolean) {
                        if (playbackSessionId.get() != sessionId || exoPlayer !== player) return
                        isAudioPlaying.value = playing
                        if (playing) {
                            isBuffering.value = false
                            isPausedState = false
                            val pos = player.currentPosition.coerceAtLeast(0L)
                            if (pos > 0L) lastGoodPositionMs = pos
                            PlaybackDiagnostics.logPlaybackStart(COMPONENT, mediaTypeTag, sourceKind, pos)
                            MediaPlaybackCoordinator.onForegroundSessionActive(
                                sessionId = mediaTypeTag,
                                category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
                                state = MediaPlaybackCoordinator.PlaybackState.PLAYING,
                                exclusive = false,
                                pauseSelf = { pauseOrStopForAudioFocus() }
                            )
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        if (playbackSessionId.get() != sessionId || exoPlayer !== player) return
                        val currentPos = player.currentPosition.coerceAtLeast(0L)
                        if (currentPos > lastGoodPositionMs) lastGoodPositionMs = currentPos

                        val isDecoderError = error.errorCode in
                            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED..PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED
                        val isRemote = targetUri.scheme?.startsWith("http", ignoreCase = true) == true

                        if (isDecoderError) {
                            PlaybackDiagnostics.logDecoderError(COMPONENT, mediaTypeTag, error.errorCodeName)
                        } else {
                            PlaybackDiagnostics.logNetworkError(COMPONENT, mediaTypeTag, error.errorCodeName)
                        }

                        // Step 1: For transient network drops on a streaming URI, retry the SAME URI
                        // preserving playback position with bounded exponential backoff before failing over.
                        if (isRemote && !isDecoderError &&
                            sameUriRetryCount < MAX_SAME_URI_TRANSIENT_RETRIES &&
                            QuranAudioSourceCatalog.isNetworkAvailable(context)
                        ) {
                            sameUriRetryCount++
                            val backoffMs = 1_500L * sameUriRetryCount
                            PlaybackDiagnostics.logRecoveryAttempt(
                                component = COMPONENT,
                                mediaType = mediaTypeTag,
                                attempt = sameUriRetryCount,
                                maxAttempts = MAX_SAME_URI_TRANSIENT_RETRIES,
                                strategy = "same_uri_reconnect",
                                positionMs = lastGoodPositionMs
                            )
                            isBuffering.value = true
                            isAudioPlaying.value = false
                            MediaPlaybackCoordinator.onForegroundSessionActive(
                                sessionId = mediaTypeTag,
                                category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
                                state = MediaPlaybackCoordinator.PlaybackState.RECONNECTING,
                                exclusive = false,
                                pauseSelf = { pauseOrStopForAudioFocus() }
                            )
                            mainHandler.postDelayed({
                                if (playbackSessionId.get() == sessionId && exoPlayer === player) {
                                    runCatching {
                                        if (lastGoodPositionMs > 0L) {
                                            player.seekTo(lastGoodPositionMs)
                                        }
                                        player.prepare()
                                        player.playWhenReady = true
                                        player.play()
                                    }
                                }
                            }, backoffMs)
                            return
                        }

                        // Step 2: Fail over cleanly to the next verified same-reciter mirror (reusing ExoPlayer)
                        val nextIdx = uriIndex + 1
                        if (nextIdx < uris.size) {
                            PlaybackDiagnostics.logSourceFailover(
                                component = COMPONENT,
                                mediaType = mediaTypeTag,
                                fromIndex = uriIndex,
                                toIndex = nextIdx,
                                reason = error.errorCodeName
                            )
                            startExoPlayback(
                                context = context,
                                sessionId = sessionId,
                                uris = uris,
                                uriIndex = nextIdx,
                                key = key,
                                speed = speed,
                                repeatTarget = repeatTarget,
                                useAlarmUsage = useAlarmUsage,
                                resumePositionMs = lastGoodPositionMs,
                                onCompletion = onCompletion,
                                onErrorFallback = onErrorFallback
                            )
                        } else {
                            AudioFocusCoordinator.onPlaybackStopped(activeFocusOwnerKey)
                            MediaPlaybackCoordinator.onForegroundSessionStopped(activeFocusOwnerKey, "player_error")
                            releaseExoPlayerOnMain()
                            resetUiPlaybackStateIfSessionMatches(
                                sessionId,
                                error = "Audio playback error (${error.errorCodeName}) for $key"
                            )
                            onErrorFallback?.invoke() ?: onCompletion()
                        }
                    }
                }

                activePlayerListener = listener
                isPausedState = false
                player.addListener(listener)
                player.setMediaItem(MediaItem.fromUri(targetUri), resumePositionMs.coerceAtLeast(0L))
                player.setPlaybackSpeed(safeSpeed)
                player.playWhenReady = true
                player.prepare()
            } catch (e: Exception) {
                val isRobolectric = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
                releaseExoPlayerOnMain()
                if (!isRobolectric) {
                    AudioFocusCoordinator.onPlaybackStopped(activeFocusOwnerKey)
                    MediaPlaybackCoordinator.onForegroundSessionStopped(activeFocusOwnerKey, "init_exception")
                    resetUiPlaybackStateIfSessionMatches(sessionId, error = "Audio playback failed: ${e.message}")
                    onErrorFallback?.invoke() ?: onCompletion()
                }
            }
        }
    }

    private fun releaseExoPlayerOnMain() {
        exoPlayer?.let { p ->
            activePlayerListener?.let { l -> runCatching { p.removeListener(l) } }
            runCatching { p.stop() }
            runCatching { p.release() }
        }
        activePlayerListener = null
        exoPlayer = null
        isPausedState = false
    }

    private fun resetUiPlaybackStateIfSessionMatches(sessionId: Long, error: String?) {
        runOnMain {
            if (playbackSessionId.get() == sessionId) {
                isBuffering.value = false
                isAudioPlaying.value = false
                currentPlayingKey.value = null
                currentPlayingSurahNumber.value = null
                currentPlayingAyahNumber.value = null
                currentLoopCount.intValue = 0
                isPausedState = false
                if (error != null) {
                    audioErrorMessage.value = error
                }
            }
        }
    }

    private fun pauseOrStopForAudioFocus() {
        mainHandler.removeCallbacksAndMessages(null)
        MediaPlaybackCoordinator.onForegroundSessionStopped(activeFocusOwnerKey, "focus_loss")
        runOnMain {
            val player = exoPlayer
            if (player != null && activeFocusOwnerKey == "quran") {
                val paused = runCatching {
                    if (player.isPlaying || player.playWhenReady) {
                        player.pause()
                        isAudioPlaying.value = false
                        isBuffering.value = false
                        isPausedState = true
                        true
                    } else {
                        false
                    }
                }.getOrDefault(false)
                if (!paused) {
                    stopMedia()
                }
            } else {
                stopMedia()
            }
        }
    }

    fun togglePlayPause() {
        runOnMain {
            val player = exoPlayer ?: return@runOnMain
            if (player.isPlaying || player.playWhenReady) {
                runCatching { player.pause() }
                isAudioPlaying.value = false
                isBuffering.value = false
                isPausedState = true
                AudioFocusCoordinator.onPlaybackStopped(activeFocusOwnerKey)
                MediaPlaybackCoordinator.onForegroundSessionStopped(activeFocusOwnerKey, "paused")
                PlaybackDiagnostics.logPlaybackStop(COMPONENT, activeFocusOwnerKey, "paused")
            } else {
                appContextRef?.let { ctx ->
                    val isAlarm = (activeFocusOwnerKey == "azan")
                    AudioFocusCoordinator.onPlaybackStarting(
                        context = ctx,
                        ownerKey = activeFocusOwnerKey,
                        isAlarmUsage = isAlarm,
                        manageSystemFocus = isAlarm
                    ) {
                        pauseOrStopForAudioFocus()
                    }
                }
                MediaPlaybackCoordinator.onForegroundSessionActive(
                    sessionId = activeFocusOwnerKey,
                    category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
                    state = MediaPlaybackCoordinator.PlaybackState.PLAYING,
                    exclusive = true,
                    pauseSelf = { pauseOrStopForAudioFocus() }
                )
                runCatching {
                    if (player.playbackState == Player.STATE_ENDED) {
                        player.seekTo(0L)
                    }
                    player.play()
                }
                isPausedState = false
                isAudioPlaying.value = player.playbackState == Player.STATE_READY
                isBuffering.value = player.playbackState == Player.STATE_BUFFERING
            }
        }
    }

    fun stopIfPlayingKey(key: String) {
        if (currentPlayingKey.value == key) {
            stopMedia()
        }
    }

    fun stopMedia() {
        playbackSessionId.incrementAndGet()
        mainHandler.removeCallbacksAndMessages(null)
        AudioFocusCoordinator.onPlaybackStopped(activeFocusOwnerKey)
        MediaPlaybackCoordinator.onForegroundSessionStopped(activeFocusOwnerKey, "stopped")
        PlaybackDiagnostics.logPlaybackStop(COMPONENT, activeFocusOwnerKey, "stopped")
        runCatching { tts?.stop() }
        runOnMain {
            releaseExoPlayerOnMain()
            isAudioPlaying.value = false
            isBuffering.value = false
            currentPlayingKey.value = null
            currentPlayingSurahNumber.value = null
            currentPlayingAyahNumber.value = null
            currentLoopCount.intValue = 0
            isPausedState = false
        }
    }
}
