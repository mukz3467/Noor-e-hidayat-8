package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.live.HarameynLiveSourceResolver
import com.example.data.live.HarameynLiveSources
import com.example.data.live.HarameynLiveStreamPrefs
import com.example.data.live.LiveConnectionPhase
import com.example.data.live.LiveStreamSourceId
import com.example.data.media.MediaImageLoaderConfig
import com.example.data.media.MediaPlaybackCoordinator
import com.example.data.media.PlaybackDiagnostics
import com.example.data.media.YouTubePlaybackStallDetector
import com.example.data.repository.AudioFocusCoordinator
import com.example.data.repository.AudioPlaybackSource
import com.example.data.repository.HarameynLocation
import com.example.data.repository.QuranAudioManager
import com.example.data.repository.YouTubeRepository
import com.example.ui.components.HarameynLivePlayerConfig
import com.example.ui.components.YouTubeIFramePlayerConfig
import com.example.ui.viewmodel.LiveStreamViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MediaPlaybackStabilityTest {

    private lateinit var context: Context
    private val originalClient = YouTubeRepository.httpClient

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        MediaPlaybackCoordinator.resetForTest()
        MediaPlaybackCoordinator.setResumeGracePeriodForTest(0L)
        PlaybackDiagnostics.clearForTest()
        HarameynLiveStreamPrefs.clearForTest(context)
        HarameynLiveSourceResolver.sequencePollDelayMsOverrideForTest = 0L
        HarameynLiveSourceResolver.requireSequenceAdvancementForTest = true
        YouTubeRepository.clearTestCaches()
        YouTubeRepository.networkChecker = { true }
        QuranAudioManager.stopMedia()
        QuranAudioManager.networkRequestCountForTest.set(0L)
        QuranAudioManager.exoPlayerCreateCountForTest.set(0L)
        ShadowLooper.idleMainLooper()
    }

    @After
    fun tearDown() {
        QuranAudioManager.stopMedia()
        ShadowLooper.idleMainLooper()
        YouTubeRepository.httpClient = originalClient
        YouTubeRepository.networkChecker = null
        YouTubeRepository.clearTestCaches()
        HarameynLiveStreamPrefs.clearForTest(context)
        HarameynLiveSourceResolver.sequencePollDelayMsOverrideForTest = null
        HarameynLiveSourceResolver.requireSequenceAdvancementForTest = true
        MediaPlaybackCoordinator.resetForTest()
        PlaybackDiagnostics.clearForTest()
    }

    private fun buildMockClient(handler: (Request) -> Response): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(Interceptor { chain -> handler(chain.request()) })
            .build()
    }

    private fun okText(req: Request, body: String, mime: String = "application/x-mpegURL"): Response =
        Response.Builder()
            .request(req).protocol(Protocol.HTTP_1_1).code(200).message("OK")
            .body(body.toResponseBody(mime.toMediaType())).build()

    private fun okTsBytes(req: Request): Response {
        val bytes = ByteArray(188) { idx -> if (idx == 0) 0x47.toByte() else ((idx * 13) % 251).toByte() }
        return Response.Builder()
            .request(req).protocol(Protocol.HTTP_1_1).code(200).message("OK")
            .body(bytes.toResponseBody("video/mp2t".toMediaType())).build()
    }

    private fun errResp(req: Request, code: Int = 503): Response =
        Response.Builder()
            .request(req).protocol(Protocol.HTTP_1_1).code(code).message("Error")
            .body("".toResponseBody("text/plain".toMediaType())).build()

    private fun waitForVm(vm: LiveStreamViewModel, predicate: (com.example.ui.viewmodel.LiveStreamUiState) -> Boolean) {
        val deadline = System.currentTimeMillis() + 5_000L
        while (System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper()
            if (predicate(vm.uiState.value)) return
            Thread.sleep(20)
        }
    }

    // =========================================================================
    // 1. Background downloads pause completely during ANY foreground playback
    //    and resume ONLY after ALL foreground media players stop.
    // =========================================================================

    @Test
    fun testBackgroundDownloadsPauseForAllForegroundMediaTypesAndResumeOnlyWhenAllStop() = runBlocking {
        val pauseEvents = AtomicInteger(0)
        val resumeEvents = AtomicInteger(0)
        MediaPlaybackCoordinator.registerBackgroundController(
            id = "test_bg_downloader",
            onPause = { pauseEvents.incrementAndGet() },
            onResume = { resumeEvents.incrementAndGet() }
        )

        assertTrue("Background downloads should initially be allowed", MediaPlaybackCoordinator.isBackgroundNetworkAllowed())

        // Start foreground video connecting -> immediately pauses background downloads
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "youtube_video",
            category = MediaPlaybackCoordinator.MediaCategory.VIDEO,
            state = MediaPlaybackCoordinator.PlaybackState.CONNECTING,
            exclusive = false
        )
        assertFalse("Background downloads must pause when video connects", MediaPlaybackCoordinator.isBackgroundNetworkAllowed())
        assertTrue(MediaPlaybackCoordinator.areBackgroundDownloadsPaused.value)
        assertEquals(1, pauseEvents.get())
        assertEquals(0, resumeEvents.get())

        // Transition through BUFFERING -> RECONNECTING -> PLAYING: must NEVER resume
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "youtube_video",
            category = MediaPlaybackCoordinator.MediaCategory.VIDEO,
            state = MediaPlaybackCoordinator.PlaybackState.BUFFERING,
            exclusive = false
        )
        assertFalse(MediaPlaybackCoordinator.isBackgroundNetworkAllowed())

        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "youtube_video",
            category = MediaPlaybackCoordinator.MediaCategory.VIDEO,
            state = MediaPlaybackCoordinator.PlaybackState.RECONNECTING,
            exclusive = false
        )
        assertFalse(MediaPlaybackCoordinator.isBackgroundNetworkAllowed())

        // A background coroutine awaiting permission MUST stay suspended while playback is active
        val bgResumed = CompletableDeferred<Boolean>()
        val waiter = launch(Dispatchers.Default) {
            MediaPlaybackCoordinator.awaitBackgroundNetworkAllowed()
            bgResumed.complete(true)
        }

        // Also register a second non-exclusive session (e.g. probe + audio) to verify ALL must stop
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "podcast_audio",
            category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
            state = MediaPlaybackCoordinator.PlaybackState.PLAYING,
            exclusive = false
        )
        assertEquals(1, MediaPlaybackCoordinator.activeAudioPlayerCount.value)
        assertEquals(1, MediaPlaybackCoordinator.activeVideoPlayerCount.value)

        // Stopping only video must NOT resume background downloads while audio is still active
        MediaPlaybackCoordinator.onForegroundSessionStopped("youtube_video", "stopped")
        assertFalse("Background must stay paused while another foreground player is active", MediaPlaybackCoordinator.isBackgroundNetworkAllowed())
        assertFalse("Background coroutine must remain suspended", bgResumed.isCompleted)
        assertEquals(0, resumeEvents.get())

        // Stopping the final foreground player resumes background downloads
        MediaPlaybackCoordinator.onForegroundSessionStopped("podcast_audio", "stopped")
        assertTrue("Background downloads must resume after all foreground players stop", MediaPlaybackCoordinator.isBackgroundNetworkAllowed())
        assertTrue(withTimeout(2_000L) { bgResumed.await() })
        assertEquals(1, resumeEvents.get())
        waiter.cancel()

        // Verify diagnostics recorded both pause & resume
        val events = PlaybackDiagnostics.recentEvents()
        assertTrue(events.any { it.type == PlaybackDiagnostics.EventType.BG_DOWNLOADS_PAUSED })
        assertTrue(events.any { it.type == PlaybackDiagnostics.EventType.BG_DOWNLOADS_RESUMED })
    }

    @Test
    fun testMediaAwareImageInterceptorPausesNetworkFetchesDuringPlayback() {
        val networkCalls = AtomicInteger(0)
        val client = OkHttpClient.Builder()
            .addInterceptor(MediaImageLoaderConfig.MediaAwareImageNetworkInterceptor())
            .addInterceptor(Interceptor { chain ->
                networkCalls.incrementAndGet()
                okText(chain.request(), "img", "image/jpeg")
            })
            .build()

        // Activate live video foreground session
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "live_video",
            category = MediaPlaybackCoordinator.MediaCategory.VIDEO,
            state = MediaPlaybackCoordinator.PlaybackState.PLAYING
        )

        val completed = AtomicBoolean(false)
        val worker = Thread {
            val req = Request.Builder().url("https://i.ytimg.com/vi/abc12345678/hqdefault.jpg").build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) completed.set(true)
            }
        }
        worker.start()

        // Give interceptor time to block while live video is playing
        Thread.sleep(250L)
        assertEquals("Uncached thumbnail fetch must not hit network while live video is playing", 0, networkCalls.get())
        assertFalse(completed.get())

        // Stop foreground playback -> thumbnail fetch proceeds cleanly
        MediaPlaybackCoordinator.onForegroundSessionStopped("live_video", "user_left")
        worker.join(3_000L)
        assertTrue("Thumbnail fetch should complete once foreground media stops", completed.get())
        assertEquals(1, networkCalls.get())
    }

    // =========================================================================
    // 2. Prevention of duplicate active players (Audio + Video + Live)
    // =========================================================================

    @Test
    fun testExclusiveCoordinatorPreventsDuplicateSimultaneousPlayers() {
        var quranPaused = false
        var youtubePaused = false
        var livePaused = false

        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "quran",
            category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
            state = MediaPlaybackCoordinator.PlaybackState.PLAYING,
            exclusive = true,
            pauseSelf = { quranPaused = true }
        )
        assertEquals(1, MediaPlaybackCoordinator.activeAudioPlayerCount.value)
        assertEquals(0, MediaPlaybackCoordinator.activeVideoPlayerCount.value)

        // Starting YouTube video must automatically pause Quran audio
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "youtube_video",
            category = MediaPlaybackCoordinator.MediaCategory.VIDEO,
            state = MediaPlaybackCoordinator.PlaybackState.PLAYING,
            exclusive = true,
            pauseSelf = { youtubePaused = true }
        )
        assertTrue("Quran audio must be paused when YouTube video starts", quranPaused)
        assertEquals(0, MediaPlaybackCoordinator.activeAudioPlayerCount.value)
        assertEquals(1, MediaPlaybackCoordinator.activeVideoPlayerCount.value)

        // Starting Harameyn Live video must automatically pause YouTube video
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "live_video",
            category = MediaPlaybackCoordinator.MediaCategory.VIDEO,
            state = MediaPlaybackCoordinator.PlaybackState.CONNECTING,
            exclusive = true,
            pauseSelf = { livePaused = true }
        )
        assertTrue("YouTube video must be paused when Live video starts", youtubePaused)
        assertFalse(livePaused)
        assertEquals(1, MediaPlaybackCoordinator.activeVideoPlayerCount.value)

        // Starting Podcast audio must automatically pause Live video
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "podcast",
            category = MediaPlaybackCoordinator.MediaCategory.AUDIO,
            state = MediaPlaybackCoordinator.PlaybackState.BUFFERING,
            exclusive = true
        )
        assertTrue("Live video must be paused when Podcast starts", livePaused)
        assertEquals(1, MediaPlaybackCoordinator.activeAudioPlayerCount.value)
        assertEquals(0, MediaPlaybackCoordinator.activeVideoPlayerCount.value)

        // AudioFocusCoordinator also strictly enforces single active owner
        var firstAudioPaused = false
        AudioFocusCoordinator.onPlaybackStarting(context, "quran", manageSystemFocus = false) {
            firstAudioPaused = true
        }
        AudioFocusCoordinator.onPlaybackStarting(context, "podcast", manageSystemFocus = false) {}
        assertTrue("AudioFocusCoordinator must pause previous audio owner", firstAudioPaused)
    }

    // =========================================================================
    // 3. Audio player lifecycle (QuranAudioManager reuse, bundled local priority, release)
    // =========================================================================

    @Test
    fun testQuranAudioManagerPrefersBundledAudioReusesExoPlayerAndReleasesOnStop() {
        QuranAudioManager.init(context)
        ShadowLooper.idleMainLooper()

        // Play bundled Surah 1 (Al-Fatiha) -> must use BUNDLED_ASSET with ZERO network requests
        QuranAudioManager.playSurah(context, surahNumber = 1, surahName = "Al-Fatiha")
        ShadowLooper.idleMainLooper()

        assertEquals(AudioPlaybackSource.BUNDLED_ASSET, QuranAudioManager.lastPlaybackSource.value)
        assertEquals(0L, QuranAudioManager.networkRequestCountForTest.get())
        assertEquals(1L, QuranAudioManager.exoPlayerCreateCountForTest.get())
        assertFalse(
            "Background downloads must be paused while Quran audio is active",
            MediaPlaybackCoordinator.isBackgroundNetworkAllowed()
        )

        // Switch to another bundled Surah 112 (Al-Ikhlas) -> MUST reuse existing ExoPlayer instance!
        QuranAudioManager.playSurah(context, surahNumber = 112, surahName = "Al-Ikhlas")
        ShadowLooper.idleMainLooper()

        assertEquals(AudioPlaybackSource.BUNDLED_ASSET, QuranAudioManager.lastPlaybackSource.value)
        assertEquals(0L, QuranAudioManager.networkRequestCountForTest.get())
        assertEquals(
            "Switching Surahs must reuse ExoPlayer instead of destroying/recreating it",
            1L,
            QuranAudioManager.exoPlayerCreateCountForTest.get()
        )

        // Stop playback -> releases ExoPlayer and resumes background downloads
        QuranAudioManager.stopMedia()
        ShadowLooper.idleMainLooper()

        assertFalse(QuranAudioManager.isAudioPlaying.value)
        assertFalse(QuranAudioManager.isBuffering.value)
        assertNull(QuranAudioManager.currentPlayingKey.value)
        assertTrue(
            "Background downloads must resume after Quran audio stops",
            MediaPlaybackCoordinator.isBackgroundNetworkAllowed()
        )
    }

    // =========================================================================
    // 4. YouTube video stall detection & bounded position-preserving recovery
    // =========================================================================

    @Test
    fun testYouTubeStallDetectorDistinguishesPauseBufferingStallOfflineAndBoundsRetries() {
        val detector = YouTubePlaybackStallDetector(
            bufferGraceMs = 3_000L,
            stallThresholdMs = 9_000L,
            maxRecoveryAttempts = 2
        )

        // 1. Normal advancing playback -> PLAYING
        val e1 = detector.onSample(currentTimeSec = 10.0, isPaused = false, isEnded = false, readyState = 4, isOnline = true, nowMs = 1_000L)
        assertEquals(YouTubePlaybackStallDetector.HealthState.PLAYING, e1.state)
        assertEquals(YouTubePlaybackStallDetector.RecoveryAction.NONE, e1.action)

        val e2 = detector.onSample(currentTimeSec = 15.6, isPaused = false, isEnded = false, readyState = 4, isOnline = true, nowMs = 6_600L)
        assertEquals(YouTubePlaybackStallDetector.HealthState.PLAYING, e2.state)
        assertEquals(15, e2.resumePositionSec)

        // 2. Intentional user pause -> PAUSED, NEVER triggers stall or recovery even after 60s
        val p1 = detector.onSample(currentTimeSec = 15.6, isPaused = true, isEnded = false, readyState = 4, isOnline = true, nowMs = 66_600L)
        assertEquals(YouTubePlaybackStallDetector.HealthState.PAUSED, p1.state)
        assertEquals(YouTubePlaybackStallDetector.RecoveryAction.NONE, p1.action)

        // 3. Resume -> currentTime freezes at 15.6 while !paused -> BUFFERING at +4s
        val b1 = detector.onSample(currentTimeSec = 15.6, isPaused = false, isEnded = false, readyState = 1, isOnline = true, nowMs = 70_600L)
        assertEquals(YouTubePlaybackStallDetector.HealthState.BUFFERING, b1.state)
        assertEquals(YouTubePlaybackStallDetector.RecoveryAction.NONE, b1.action)

        // 4. Still frozen at +10s -> STALLED -> Attempt 1 = IN_PLACE_NUDGE (no WebView reload!)
        val s1 = detector.onSample(currentTimeSec = 15.6, isPaused = false, isEnded = false, readyState = 1, isOnline = true, nowMs = 76_600L)
        assertEquals(YouTubePlaybackStallDetector.HealthState.STALLED, s1.state)
        assertEquals(YouTubePlaybackStallDetector.RecoveryAction.IN_PLACE_NUDGE, s1.action)
        assertEquals(1, s1.recoveryAttempt)
        assertEquals(15, s1.resumePositionSec)

        // 5. Still frozen +10s later -> STALLED -> Attempt 2 = RELOAD_PRESERVING_POSITION at 15s
        val s2 = detector.onSample(currentTimeSec = 15.6, isPaused = false, isEnded = false, readyState = 1, isOnline = true, nowMs = 86_600L)
        assertEquals(YouTubePlaybackStallDetector.HealthState.STALLED, s2.state)
        assertEquals(YouTubePlaybackStallDetector.RecoveryAction.RELOAD_PRESERVING_POSITION, s2.action)
        assertEquals(2, s2.recoveryAttempt)
        assertEquals(15, s2.resumePositionSec)

        // Verify startSeconds URL helper preserves position cleanly
        val resumedUrl = YouTubeIFramePlayerConfig.buildDirectEmbedUrl(
            videoId = "abc12345678",
            autoplay = true,
            useNoCookie = false,
            startSeconds = s2.resumePositionSec
        )
        assertTrue("Resumed URL must include &start=15", resumedUrl.endsWith("&start=15"))

        // 6. Still frozen +10s later -> EXHAUSTED_FAIL (prevents infinite reload loop!)
        val fail = detector.onSample(currentTimeSec = 15.6, isPaused = false, isEnded = false, readyState = 1, isOnline = true, nowMs = 96_600L)
        assertEquals(YouTubePlaybackStallDetector.HealthState.FAILED, fail.state)
        assertEquals(YouTubePlaybackStallDetector.RecoveryAction.EXHAUSTED_FAIL, fail.action)

        // 7. Offline transition & automatic network restore preserves playback position
        val off = detector.onSample(currentTimeSec = 15.6, isPaused = false, isEnded = false, readyState = 0, isOnline = false, nowMs = 100_000L)
        assertEquals(YouTubePlaybackStallDetector.HealthState.OFFLINE, off.state)
        assertEquals(YouTubePlaybackStallDetector.RecoveryAction.NONE, off.action)

        val restored = detector.onNetworkRestored(nowMs = 105_000L)
        assertNotNull(restored)
        assertEquals(YouTubePlaybackStallDetector.RecoveryAction.RELOAD_PRESERVING_POSITION, restored!!.action)
        assertEquals(15, restored.resumePositionSec)
    }

    // =========================================================================
    // 5. HLS playlist & real media segment + advancing sequence verification
    // =========================================================================

    @Test
    fun testHlsVerificationRejectsBrokenSegmentsFrozenSequenceAndSelectsLowestProbeVariant() {
        val masterWithMultipleBitrates = """
            #EXTM3U
            #EXT-X-VERSION:3
            #EXT-X-STREAM-INF:BANDWIDTH=3500000,RESOLUTION=1920x1080
            high_1080p.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=450000,RESOLUTION=426x240
            low_240p.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=1200000,RESOLUTION=1280x720
            mid_720p.m3u8
        """.trimIndent()

        // Lowest-bandwidth variant must be selected for lightweight mobile probing
        val selectedVariant = HarameynLiveSourceResolver.selectProbeVariantPath(masterWithMultipleBitrates)
        assertEquals("low_240p.m3u8", selectedVariant)

        val makkahHdSource = HarameynLiveSources.MAKKAH_SOURCES.first { it.id == LiveStreamSourceId.OFFICIAL_HD_HLS }

        // Case A: Media segment returns 404 -> MUST REJECT even though playlist text looks valid
        val brokenSegmentClient = buildMockClient { req ->
            val url = req.url.toString()
            when {
                url == HarameynLiveSources.MAKKAH_HD_HLS -> okText(req, masterWithMultipleBitrates)
                url.endsWith("low_240p.m3u8") -> okText(
                    req,
                    """
                    #EXTM3U
                    #EXT-X-VERSION:3
                    #EXT-X-TARGETDURATION:6
                    #EXT-X-MEDIA-SEQUENCE:100
                    #EXTINF:6.0,
                    chunk_100.ts
                    """.trimIndent()
                )
                url.endsWith(".ts") -> errResp(req, 404)
                else -> errResp(req, 404)
            }
        }
        val brokenSegOutcome = HarameynLiveSourceResolver.probeSource(makkahHdSource, brokenSegmentClient)
        assertNull("HLS source with unreachable .ts segments must be rejected", brokenSegOutcome.resolved)

        // Case B: Media segment returns HTML error page with HTTP 200 -> MUST REJECT
        val htmlSegmentClient = buildMockClient { req ->
            val url = req.url.toString()
            when {
                url == HarameynLiveSources.MAKKAH_HD_HLS -> okText(req, masterWithMultipleBitrates)
                url.endsWith("low_240p.m3u8") -> okText(
                    req,
                    """
                    #EXTM3U
                    #EXT-X-VERSION:3
                    #EXT-X-TARGETDURATION:6
                    #EXT-X-MEDIA-SEQUENCE:100
                    #EXTINF:6.0,
                    chunk_100.ts
                    """.trimIndent()
                )
                url.endsWith(".ts") -> okText(req, "<html><body>Not a video segment</body></html>", "text/html")
                else -> errResp(req, 404)
            }
        }
        val htmlSegOutcome = HarameynLiveSourceResolver.probeSource(makkahHdSource, htmlSegmentClient)
        assertNull("HLS source serving HTML instead of binary media segments must be rejected", htmlSegOutcome.resolved)

        // Case C: Frozen #EXT-X-MEDIA-SEQUENCE across polls -> MUST REJECT
        val frozenSeqClient = buildMockClient { req ->
            val url = req.url.toString()
            when {
                url == HarameynLiveSources.MAKKAH_HD_HLS -> okText(req, masterWithMultipleBitrates)
                url.endsWith("low_240p.m3u8") -> okText(
                    req,
                    """
                    #EXTM3U
                    #EXT-X-VERSION:3
                    #EXT-X-TARGETDURATION:6
                    #EXT-X-MEDIA-SEQUENCE:777
                    #EXTINF:6.0,
                    chunk_777.ts
                    """.trimIndent()
                )
                url.endsWith(".ts") -> okTsBytes(req)
                else -> errResp(req, 404)
            }
        }
        val frozenOutcome = HarameynLiveSourceResolver.probeSource(makkahHdSource, frozenSeqClient)
        assertNull("HLS source with non-advancing media sequence must be rejected", frozenOutcome.resolved)

        // Case D: Reachable binary .ts segments AND advancing #EXT-X-MEDIA-SEQUENCE -> ACCEPTED
        val seq = AtomicInteger(800)
        val healthyClient = buildMockClient { req ->
            val url = req.url.toString()
            when {
                url == HarameynLiveSources.MAKKAH_HD_HLS -> okText(req, masterWithMultipleBitrates)
                url.endsWith("low_240p.m3u8") -> {
                    val s = seq.incrementAndGet()
                    okText(
                        req,
                        """
                        #EXTM3U
                        #EXT-X-VERSION:3
                        #EXT-X-TARGETDURATION:6
                        #EXT-X-MEDIA-SEQUENCE:$s
                        #EXTINF:6.0,
                        chunk_$s.ts
                        """.trimIndent()
                    )
                }
                url.endsWith(".ts") -> okTsBytes(req)
                else -> errResp(req, 404)
            }
        }
        val healthyOutcome = HarameynLiveSourceResolver.probeSource(makkahHdSource, healthyClient)
        assertNotNull("Healthy HLS source with real segments and advancing sequence must be accepted", healthyOutcome.resolved)
        assertEquals(HarameynLiveSources.MAKKAH_HD_HLS, healthyOutcome.resolved?.hlsStreamUrl)
    }

    // =========================================================================
    // 6. Automatic fallback source selection & Makkah/Madinah isolation +
    //    network disconnect/reconnect without loops
    // =========================================================================

    @Test
    fun testAutomaticFallbackWhenPrimaryHlsFrozenAndNetworkReconnectHandling() {
        val relaySeq = AtomicInteger(5000)
        val masterMakkah = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=600000\nsaudi_quran_v.m3u8"
        val masterPrimary = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=900000\nprimary_frozen.m3u8"

        YouTubeRepository.httpClient = buildMockClient { req ->
            val url = req.url.toString()
            when {
                // Primary HD HLS has frozen sequence -> must automatically fail over!
                url == HarameynLiveSources.MAKKAH_HD_HLS -> okText(req, masterPrimary)
                url.endsWith("primary_frozen.m3u8") -> okText(
                    req,
                    "#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXT-X-MEDIA-SEQUENCE:10\n#EXTINF:6.0,\nseg_10.ts"
                )
                // Source 2 YouTube returns 503
                url.contains("oembed") -> errResp(req, 503)
                // Source 3 Quran Hayat Makkah HLS is healthy with advancing sequence & valid .ts
                url == HarameynLiveSources.MAKKAH_QURAN_HAYAT_HLS -> okText(req, masterMakkah)
                url.endsWith("saudi_quran_v.m3u8") -> {
                    val s = relaySeq.incrementAndGet()
                    okText(req, "#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXT-X-MEDIA-SEQUENCE:$s\n#EXTINF:6.0,\nseg_$s.ts")
                }
                url.endsWith(".ts") -> okTsBytes(req)
                else -> errResp(req, 404)
            }
        }

        val vm = LiveStreamViewModel(context.applicationContext as Application)
        try {
            // Automatically skips frozen Source 1 & unreachable Source 2 -> lands on verified Source 3 (Makkah!)
            waitForVm(vm) { it.activeSource?.config?.id == LiveStreamSourceId.QURAN_HAYAT_HLS }
            val state = vm.uiState.value
            assertEquals(HarameynLocation.MAKKAH, state.selectedLocation)
            assertEquals(LiveStreamSourceId.QURAN_HAYAT_HLS, state.activeSource?.config?.id)
            assertTrue(state.activeSource!!.hlsStreamUrl!!.contains("saudi_quran"))
            assertFalse(state.activeSource!!.hlsStreamUrl!!.contains("saudi_sunnah"))

            // Background downloads must be paused during live probing!
            assertFalse(MediaPlaybackCoordinator.isBackgroundNetworkAllowed())

            // Simulate network disconnect -> clean OFFLINE and background downloads released
            YouTubeRepository.networkChecker = { false }
            vm.onNetworkConnectivityChanged(false)
            assertEquals(LiveConnectionPhase.OFFLINE, vm.uiState.value.phase)
            assertNull(vm.uiState.value.activeSource)
            assertTrue(MediaPlaybackCoordinator.isBackgroundNetworkAllowed())

            // Simulate network reconnect -> recovers automatically to verified Makkah source
            YouTubeRepository.networkChecker = { true }
            vm.onNetworkConnectivityChanged(true)
            waitForVm(vm) { it.activeSource?.config?.id == LiveStreamSourceId.QURAN_HAYAT_HLS }
            assertEquals(LiveStreamSourceId.QURAN_HAYAT_HLS, vm.uiState.value.activeSource?.config?.id)

            // Verify structured failover diagnostics logged
            val events = PlaybackDiagnostics.recentEvents()
            assertTrue(events.any { it.type == PlaybackDiagnostics.EventType.SOURCE_FAILOVER })
        } finally {
            vm.cancelActiveOperations()
        }
    }

    // =========================================================================
    // 7. Structured diagnostics & fatal HTTP / decoder helpers
    // =========================================================================

    @Test
    fun testStructuredDiagnosticsPrivacyAndRebufferDurationMeasurement() {
        PlaybackDiagnostics.clearForTest()

        PlaybackDiagnostics.logPlayerInit("TestPlayer", "audio", reused = true)
        PlaybackDiagnostics.logPlaybackStart("TestPlayer", "audio", sourceKind = "https://cdn.example/track.mp3?token=SECRET123&email=user@example.com")
        PlaybackDiagnostics.logBufferingStart("TestPlayer", "audio", "network_jitter")
        Thread.sleep(25L)
        val rebufferMs = PlaybackDiagnostics.logBufferingEnd("TestPlayer", "audio", "ready")
        PlaybackDiagnostics.logDecoderError("TestPlayer", "video", "DECODER_INIT_FAILED")
        PlaybackDiagnostics.logRendererCrash("TestPlayer", "video", didCrash = true, attempt = 1)

        assertTrue("Rebuffer duration should be measured in ms", rebufferMs >= 15L)

        val events = PlaybackDiagnostics.recentEvents()
        assertEquals(6, events.size)
        // Privacy verification: query params / secrets must be stripped
        val startEvt = events.first { it.type == PlaybackDiagnostics.EventType.PLAYBACK_START }
        val sourceMeta = startEvt.metadata["source"].orEmpty()
        assertFalse("Query params / secrets must never be logged", sourceMeta.contains("SECRET123"))
        assertFalse("PII in query strings must never be logged", sourceMeta.contains("user@example.com"))

        // Verify HarameynLivePlayerConfig helpers
        assertTrue(HarameynLivePlayerConfig.isFatalHttpStatus(403))
        assertTrue(HarameynLivePlayerConfig.isFatalHttpStatus(404))
        assertTrue(HarameynLivePlayerConfig.isFatalHttpStatus(410))
        assertFalse(HarameynLivePlayerConfig.isFatalHttpStatus(503))
    }
}
