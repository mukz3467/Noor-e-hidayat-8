package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.live.LivePlayerTransport
import com.example.data.live.ResolvedLiveStreamSource
import com.example.data.media.MediaImageLoaderConfig
import com.example.data.media.MediaPlaybackCoordinator
import com.example.data.media.PlaybackDiagnostics
import com.example.data.model.AppLanguage
import com.example.data.repository.AudioFocusCoordinator
import com.example.localization.AppLocalization
import com.example.ui.components.FullscreenVideoController.Companion.findActivity
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicBoolean

object HarameynLivePlayerConfig {
    const val LIVE_JS_BRIDGE_NAME = "NoorLiveBridge"
    const val YOUTUBE_LIVE_START_TIMEOUT_MS = 16_000L
    const val HLS_LIVE_START_TIMEOUT_MS = 18_000L
    const val HLS_REBUFFER_STALL_TIMEOUT_MS = 22_000L
    const val MAX_HLS_AUTO_RETRIES = 2
    val HLS_RETRY_BACKOFF_MS = longArrayOf(1_500L, 3_500L)
    const val HLS_INITIAL_BITRATE_ESTIMATE_BPS = 1_000_000L

    /**
     * Injected into YouTube live embeds to detect:
     * 1. Real playback errors / unavailable live streams / sign-in walls -> immediate automatic fallback.
     * 2. Active live video playback (`!paused && readyState >= 2 && currentTime > 0` with live indicator)
     *    -> confirms LIVE only when playback actually starts.
     * 3. User pause vs buffering vs genuine stalls -> distinguishes intentional pause from stalls.
     */
    internal const val LIVE_PLAYBACK_MONITOR_JS = """
        (function() {
          if (window.__noorLiveMonitorAttached) return;
          window.__noorLiveMonitorAttached = true;
          var confirmedLive = false;
          var failed = false;
          var wasPaused = false;
          var lastCurrentTime = -1;
          var stallTicks = 0;

          function reportError(code, reason) {
            if (failed) return;
            failed = true;
            if (window.NoorLiveBridge && window.NoorLiveBridge.onLiveError) {
              window.NoorLiveBridge.onLiveError(code, reason || 'Playback error');
            }
          }

          function reportLive() {
            if (failed) return;
            confirmedLive = true;
            wasPaused = false;
            if (window.NoorLiveBridge && window.NoorLiveBridge.onLiveConfirmed) {
              window.NoorLiveBridge.onLiveConfirmed();
            }
          }

          function reportPaused() {
            if (failed || !confirmedLive || wasPaused) return;
            wasPaused = true;
            if (window.NoorLiveBridge && window.NoorLiveBridge.onLivePaused) {
              window.NoorLiveBridge.onLivePaused();
            }
          }

          function reportBuffering() {
            if (failed || !confirmedLive) return;
            if (window.NoorLiveBridge && window.NoorLiveBridge.onLiveBuffering) {
              window.NoorLiveBridge.onLiveBuffering();
            }
          }

          function inspectPlayer() {
            if (failed) return true;
            try {
              var bodyText = (document.body && document.body.innerText) ? document.body.innerText : '';
              var errEl = document.querySelector('.ytp-error, .ytp-error-content-wrap-reason, .ytp-offline-slate');
              if ((errEl && errEl.offsetParent !== null) ||
                  /Video unavailable|This live stream recording is not available|This live stream is unavailable|This live stream has ended|Live stream offline|Sign in to confirm|Playback on other websites has been disabled|Private video|This video is unavailable/i.test(bodyText)) {
                var m = bodyText.match(/\b(100|101|150|152|153)\b/);
                var code = m ? parseInt(m[1], 10) : 150;
                reportError(code, 'YouTube live stream unavailable or restricted');
                return true;
              }

              var v = document.querySelector('video');
              if (v) {
                if (v.error) {
                  reportError(v.error.code || 500, 'Video media error');
                  return true;
                }
                var playerEl = document.querySelector('.html5-video-player');
                var playerHasLiveClass = !!(playerEl && (playerEl.classList.contains('ytp-live') || playerEl.classList.contains('ytp-live-dvr')));
                var liveBadge = document.querySelector('.ytp-live-badge');
                var hasVisibleLiveBadge = !!(liveBadge && liveBadge.offsetParent !== null && getComputedStyle(liveBadge).display !== 'none');
                var isLiveWindow = (!isFinite(v.duration) || v.duration === 0 || playerHasLiveClass || hasVisibleLiveBadge);

                if (v.paused && confirmedLive && !v.ended) {
                  stallTicks = 0;
                  reportPaused();
                  return false;
                }

                if (!v.paused && v.readyState >= 2 && v.currentTime > 0 && isLiveWindow) {
                  if (v.currentTime !== lastCurrentTime) {
                    stallTicks = 0;
                    lastCurrentTime = v.currentTime;
                    if (!confirmedLive || wasPaused) {
                      reportLive();
                    }
                  } else if (confirmedLive) {
                    stallTicks++;
                    if (stallTicks === 4) {
                      reportBuffering();
                    } else if (stallTicks >= 16) {
                      reportError(408, 'Live stream stalled');
                      return true;
                    }
                  }
                } else if (confirmedLive) {
                  if (v.ended) {
                    reportError(410, 'Live broadcast ended');
                    return true;
                  }
                  if (!v.paused && v.currentTime === lastCurrentTime) {
                    stallTicks++;
                    if (stallTicks === 4) {
                      reportBuffering();
                    } else if (stallTicks >= 16) {
                      reportError(408, 'Live stream stalled');
                      return true;
                    }
                  } else {
                    stallTicks = 0;
                    lastCurrentTime = v.currentTime;
                  }
                }
              }
            } catch (e) {}
            return false;
          }

          setTimeout(inspectPlayer, 800);
          var timer = setInterval(function() {
            if (inspectPlayer()) {
              clearInterval(timer);
            }
          }, 1200);
        })();
    """

    fun isFatalHttpStatus(statusCode: Int): Boolean {
        return statusCode == 403 || statusCode == 404 || statusCode == 410 || statusCode == 451
    }

    fun isDecoderPlaybackError(errorCode: Int): Boolean {
        return errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
            errorCode == PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED ||
            errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED ||
            errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES ||
            errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED
    }
}

private class LiveYouTubeJsBridge(
    private val onConfirmed: () -> Unit,
    private val onPaused: () -> Unit,
    private val onBuffering: () -> Unit,
    private val onError: (Int, String) -> Unit
) {
    @JavascriptInterface
    fun onLiveConfirmed() {
        onConfirmed()
    }

    @JavascriptInterface
    fun onLivePaused() {
        onPaused()
    }

    @JavascriptInterface
    fun onLiveBuffering() {
        onBuffering()
    }

    @JavascriptInterface
    fun onLiveError(code: Int, reason: String?) {
        onError(code, reason ?: "Playback error ($code)")
    }
}

/**
 * Dedicated YouTube Live Stream player for Makkah & Madinah (Official YouTube &
 * Haramain Voice verified embed).
 *
 * Registers with MediaPlaybackCoordinator immediately on connect so background downloads
 * pause before buffering starts, confirms LIVE only when active playback advances,
 * distinguishes intentional pause from stalls, and fails over cleanly on errors.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppYouTubeLivePlayer(
    resolvedSource: ResolvedLiveStreamSource,
    language: AppLanguage,
    onLivePlaybackConfirmed: () -> Unit,
    onReconnecting: () -> Unit,
    onPlaybackFailed: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val fullscreenController = LocalFullscreenVideoController.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val latestOnConfirmed by rememberUpdatedState(onLivePlaybackConfirmed)
    val latestOnReconnecting by rememberUpdatedState(onReconnecting)
    val latestOnFailed by rememberUpdatedState(onPlaybackFailed)

    var confirmedLive by remember(resolvedSource) { mutableStateOf(false) }
    var failed by remember(resolvedSource) { mutableStateOf(false) }
    var activeWebView by remember(resolvedSource) { mutableStateOf<WebView?>(null) }
    var activeDisposedFlag by remember(resolvedSource) { mutableStateOf<AtomicBoolean?>(null) }

    val softwareMode = remember {
        YouTubeIFramePlayerConfig.shouldUseSoftwareLayer(localFallback = false)
    }

    val embedUrl = remember(resolvedSource, softwareMode) {
        val autoplay = YouTubeIFramePlayerConfig.effectiveAutoplay(
            requestedAutoplay = true,
            softwareLayerActive = softwareMode
        )
        when (resolvedSource.transport) {
            LivePlayerTransport.YOUTUBE_VIDEO_EMBED -> {
                val vid = resolvedSource.youtubeVideoId.orEmpty()
                YouTubeIFramePlayerConfig.buildDirectEmbedUrl(
                    videoId = vid,
                    autoplay = autoplay,
                    useNoCookie = false
                )
            }
            LivePlayerTransport.YOUTUBE_CHANNEL_LIVE_EMBED -> {
                val cid = resolvedSource.youtubeChannelId ?: resolvedSource.config.officialChannelId
                YouTubeIFramePlayerConfig.buildChannelLiveEmbedUrl(
                    channelId = cid,
                    autoplay = autoplay,
                    useNoCookie = false
                )
            }
            LivePlayerTransport.HLS_NATIVE -> ""
        }
    }

    val latestWebView by rememberUpdatedState(activeWebView)
    val latestDisposedFlag by rememberUpdatedState(activeDisposedFlag)

    fun pauseLiveWebViewMedia() {
        val wv = latestWebView
        val disposed = latestDisposedFlag?.get() == true
        if (wv != null && !disposed) {
            runCatching {
                if (wv.isAttachedToWindow) {
                    wv.evaluateJavascript(YouTubeIFramePlayerConfig.PAUSE_MEDIA_JS, null)
                }
            }
        }
    }

    fun markLiveSessionActive(state: MediaPlaybackCoordinator.PlaybackState) {
        val pauseSelf = {
            mainHandler.post { pauseLiveWebViewMedia() }
            Unit
        }
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "live_video",
            category = MediaPlaybackCoordinator.MediaCategory.VIDEO,
            state = state,
            exclusive = true,
            pauseSelf = pauseSelf
        )
        AudioFocusCoordinator.onPlaybackStarting(
            context = context,
            ownerKey = "live_video",
            manageSystemFocus = false,
            pauseSelf = pauseSelf
        )
    }

    fun markLiveSessionStopped(reason: String) {
        MediaPlaybackCoordinator.onForegroundSessionStopped("live_video", reason)
        AudioFocusCoordinator.onPlaybackStopped("live_video")
        PlaybackDiagnostics.logPlaybackStop("InAppYouTubeLivePlayer", "live_video", reason)
    }

    // Strict connection timeout -> triggers automatic fallback if live playback never starts
    LaunchedEffect(resolvedSource, confirmedLive, failed) {
        if (!confirmedLive && !failed) {
            markLiveSessionActive(MediaPlaybackCoordinator.PlaybackState.CONNECTING)
            delay(HarameynLivePlayerConfig.YOUTUBE_LIVE_START_TIMEOUT_MS)
            if (!confirmedLive && !failed) {
                failed = true
                PlaybackDiagnostics.logNetworkError("InAppYouTubeLivePlayer", "live_video", "TIMEOUT", detail = "youtube_live_start_timeout")
                markLiveSessionStopped("start_timeout")
                latestOnFailed("YouTube live broadcast timed out before playback started.")
            }
        }
    }

    DisposableEffect(lifecycleOwner, resolvedSource) {
        val observer = LifecycleEventObserver { _, event ->
            val wv = latestWebView
            val disposed = latestDisposedFlag?.get() == true
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    markLiveSessionStopped("lifecycle_pause")
                    if (wv != null && !disposed) {
                        runCatching {
                            if (wv.isAttachedToWindow) {
                                wv.evaluateJavascript(YouTubeIFramePlayerConfig.PAUSE_MEDIA_JS, null)
                            }
                            wv.onPause()
                        }
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (wv != null && !disposed) {
                        runCatching { wv.onResume() }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mainHandler.removeCallbacksAndMessages(null)
            markLiveSessionStopped("disposed")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (!failed && embedUrl.isNotBlank()) {
            val isDisposed = remember(resolvedSource) { AtomicBoolean(false) }

            AndroidView(
                factory = { ctx ->
                    PlaybackDiagnostics.logPlayerInit(
                        component = "InAppYouTubeLivePlayer",
                        mediaType = "live_video",
                        reused = false,
                        detail = resolvedSource.config.id.name
                    )
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                        keepScreenOn = true

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                        }

                        val webViewInstance = this
                        val effectiveAutoplay = YouTubeIFramePlayerConfig.effectiveAutoplay(
                            requestedAutoplay = true,
                            softwareLayerActive = softwareMode
                        )
                        setLayerType(
                            if (softwareMode) View.LAYER_TYPE_SOFTWARE else View.LAYER_TYPE_NONE,
                            null
                        )

                        runCatching {
                            CookieManager.getInstance().apply {
                                setAcceptCookie(true)
                                setAcceptThirdPartyCookies(webViewInstance, true)
                            }
                        }

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadsImagesAutomatically = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            mediaPlaybackRequiresUserGesture = !effectiveAutoplay
                            cacheMode = WebSettings.LOAD_DEFAULT
                            allowContentAccess = false
                            allowFileAccess = false
                            setSupportMultipleWindows(false)
                            javaScriptCanOpenWindowsAutomatically = false
                            setSupportZoom(false)
                            builtInZoomControls = false
                            displayZoomControls = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            offscreenPreRaster = false
                        }

                        addJavascriptInterface(
                            LiveYouTubeJsBridge(
                                onConfirmed = {
                                    mainHandler.post {
                                        if (!isDisposed.get() && !failed) {
                                            val firstConfirm = !confirmedLive
                                            confirmedLive = true
                                            markLiveSessionActive(MediaPlaybackCoordinator.PlaybackState.PLAYING)
                                            if (firstConfirm) {
                                                PlaybackDiagnostics.logPlaybackStart(
                                                    component = "InAppYouTubeLivePlayer",
                                                    mediaType = "live_video",
                                                    sourceKind = resolvedSource.config.id.name
                                                )
                                            } else {
                                                PlaybackDiagnostics.logBufferingEnd("InAppYouTubeLivePlayer", "live_video")
                                            }
                                            latestOnConfirmed()
                                        }
                                    }
                                },
                                onPaused = {
                                    mainHandler.post {
                                        if (!isDisposed.get() && !failed) {
                                            MediaPlaybackCoordinator.onForegroundSessionStopped("live_video", "user_paused")
                                            AudioFocusCoordinator.onPlaybackStopped("live_video")
                                        }
                                    }
                                },
                                onBuffering = {
                                    mainHandler.post {
                                        if (!isDisposed.get() && !failed && confirmedLive) {
                                            PlaybackDiagnostics.logBufferingStart("InAppYouTubeLivePlayer", "live_video", "yt_live_buffering")
                                            markLiveSessionActive(MediaPlaybackCoordinator.PlaybackState.BUFFERING)
                                            latestOnReconnecting()
                                        }
                                    }
                                },
                                onError = { code, reason ->
                                    mainHandler.post {
                                        if (!isDisposed.get() && !failed) {
                                            failed = true
                                            PlaybackDiagnostics.logNetworkError(
                                                component = "InAppYouTubeLivePlayer",
                                                mediaType = "live_video",
                                                errorCode = code.toString(),
                                                detail = reason
                                            )
                                            markLiveSessionStopped("yt_live_error_$code")
                                            latestOnFailed("$reason (code $code)")
                                        }
                                    }
                                }
                            ),
                            HarameynLivePlayerConfig.LIVE_JS_BRIDGE_NAME
                        )

                        webChromeClient = object : WebChromeClient() {
                            override fun getDefaultVideoPoster(): Bitmap =
                                YouTubeIFramePlayerConfig.cachedTransparentPoster

                            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                if (!isDisposed.get() && view != null && fullscreenController != null) {
                                    fullscreenController.enterFullscreen(view, callback, activity)
                                } else {
                                    super.onShowCustomView(view, callback)
                                }
                            }

                            override fun onHideCustomView() {
                                if (fullscreenController != null) {
                                    fullscreenController.onWebChromeHideCustomView()
                                } else {
                                    super.onHideCustomView()
                                }
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val targetUri = request?.url ?: return true
                                val scheme = targetUri.scheme?.lowercase()
                                if (scheme != "https") return true
                                val host = targetUri.host?.lowercase().orEmpty()
                                val urlStr = targetUri.toString()
                                if (host == "accounts.google.com" || urlStr.contains("ServiceLogin")) {
                                    mainHandler.post {
                                        if (!isDisposed.get() && !failed) {
                                            failed = true
                                            markLiveSessionStopped("signin_wall")
                                            latestOnFailed("YouTube sign-in wall blocked embedded live stream.")
                                        }
                                    }
                                    return true
                                }
                                val isTrustedHost = host == "youtube.com" ||
                                    host.endsWith(".youtube.com") ||
                                    host == "youtube-nocookie.com" ||
                                    host.endsWith(".youtube-nocookie.com") ||
                                    host == "youtu.be" ||
                                    host == "googlevideo.com" ||
                                    host.endsWith(".googlevideo.com") ||
                                    host == "ytimg.com" ||
                                    host.endsWith(".ytimg.com") ||
                                    host == "google.com" ||
                                    host.endsWith(".google.com") ||
                                    host == "gstatic.com" ||
                                    host.endsWith(".gstatic.com")
                                if (isTrustedHost && (urlStr.contains("/watch") || host == "youtu.be")) {
                                    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, targetUri)) }
                                    return true
                                }
                                return !isTrustedHost
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                super.onReceivedError(view, request, error)
                                if (!isDisposed.get() && request?.isForMainFrame == true) {
                                    val code = error?.errorCode ?: -1
                                    mainHandler.post {
                                        if (!isDisposed.get() && !failed) {
                                            failed = true
                                            PlaybackDiagnostics.logNetworkError(
                                                component = "InAppYouTubeLivePlayer",
                                                mediaType = "live_video",
                                                errorCode = code.toString(),
                                                detail = "main_frame_error"
                                            )
                                            markLiveSessionStopped("webview_error_$code")
                                            latestOnFailed("Network error loading YouTube live player ($code)")
                                        }
                                    }
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                if (!isDisposed.get()) {
                                    mainHandler.post {
                                        if (!isDisposed.get() && !failed) {
                                            runCatching {
                                                view?.evaluateJavascript(
                                                    HarameynLivePlayerConfig.LIVE_PLAYBACK_MONITOR_JS,
                                                    null
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                markLiveSessionStopped("renderer_gone")
                                if (activeWebView === view) {
                                    activeWebView = null
                                    activeDisposedFlag = null
                                }
                                runCatching { view?.removeJavascriptInterface(HarameynLivePlayerConfig.LIVE_JS_BRIDGE_NAME) }
                                YouTubeIFramePlayerConfig.disposeWebViewSafely(
                                    webView = view,
                                    disposedFlag = isDisposed,
                                    rendererAlreadyGone = true
                                )
                                val didCrash = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    detail?.didCrash() == true
                                } else {
                                    true
                                }
                                PlaybackDiagnostics.logRendererCrash(
                                    component = "InAppYouTubeLivePlayer",
                                    mediaType = "live_video",
                                    didCrash = didCrash,
                                    attempt = 1
                                )
                                mainHandler.post {
                                    if (didCrash) {
                                        YouTubeIFramePlayerConfig.markSessionSoftwareFallback()
                                    }
                                    if (fullscreenController?.isFullscreen == true) {
                                        fullscreenController.exitFullscreen()
                                    }
                                    if (!failed) {
                                        failed = true
                                        latestOnFailed("WebView renderer terminated — switching to native HLS fallback.")
                                    }
                                }
                                return true
                            }
                        }

                        activeWebView = this
                        activeDisposedFlag = isDisposed
                        val refererHeaders = YouTubeIFramePlayerConfig.buildRefererHeaders(ctx.packageName)
                        val loadInitiated = AtomicBoolean(false)
                        val startNav = {
                            if (!isDisposed.get() && loadInitiated.compareAndSet(false, true)) {
                                runCatching { loadUrl(embedUrl, refererHeaders) }
                            }
                        }
                        addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                            override fun onViewAttachedToWindow(v: View) {
                                v.removeOnAttachStateChangeListener(this)
                                v.post { startNav() }
                            }
                            override fun onViewDetachedFromWindow(v: View) = Unit
                        })
                        post {
                            if (isAttachedToWindow) startNav()
                        }
                    }
                },
                onRelease = { wv ->
                    if (activeWebView === wv) {
                        activeWebView = null
                        activeDisposedFlag = null
                    }
                    if (fullscreenController?.isFullscreen == true) {
                        fullscreenController.exitFullscreen()
                    }
                    runCatching { wv.removeJavascriptInterface(HarameynLivePlayerConfig.LIVE_JS_BRIDGE_NAME) }
                    YouTubeIFramePlayerConfig.disposeWebViewSafely(
                        webView = wv,
                        disposedFlag = isDisposed,
                        rendererAlreadyGone = false
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (!confirmedLive && !failed) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .testTag("live_player_connecting_overlay")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = AppLocalization.get("live_phase_connecting", language),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}

/**
 * Native AndroidX Media3 ExoPlayer HLS Live Player for Makkah & Madinah broadcasts.
 *
 * - Adaptive bitrate based on actual measured network throughput (conservative 1 Mbps initial
 *   estimate, no forced 1080p lock, ramps up smoothly on strong connections and drops to lower
 *   resolutions smoothly on weak mobile internet).
 * - Device-aware max resolution ceiling on constrained 4 GB RAM devices with hardware decoding
 *   preferred and decoder fallback enabled.
 * - Immediately pauses background downloads via MediaPlaybackCoordinator from connect onward.
 * - Smart error handling (BEHIND_LIVE_WINDOW immediate catch-up, fatal HTTP 403/404/410 immediate
 *   failover, bounded exponential backoff on transient drops, rebuffer stall watchdog).
 */
@OptIn(UnstableApi::class)
@Composable
fun InAppHlsLivePlayer(
    hlsUrl: String,
    language: AppLanguage,
    onLivePlaybackConfirmed: () -> Unit,
    onReconnecting: () -> Unit,
    onPlaybackFailed: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val fullscreenController = LocalFullscreenVideoController.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val latestOnConfirmed by rememberUpdatedState(onLivePlaybackConfirmed)
    val latestOnReconnecting by rememberUpdatedState(onReconnecting)
    val latestOnFailed by rememberUpdatedState(onPlaybackFailed)

    var confirmedLive by remember(hlsUrl) { mutableStateOf(false) }
    var failed by remember(hlsUrl) { mutableStateOf(false) }
    var isBuffering by remember(hlsUrl) { mutableStateOf(true) }
    var retryCount by remember(hlsUrl) { mutableIntStateOf(0) }
    var pendingRetryTrigger by remember(hlsUrl) { mutableIntStateOf(0) }

    val exoPlayer = remember(hlsUrl) {
        val isConstrainedRam = MediaImageLoaderConfig.isConstrainedMemoryDevice(context)
        val bandwidthMeter = DefaultBandwidthMeter.Builder(context)
            .setInitialBitrateEstimate(HarameynLivePlayerConfig.HLS_INITIAL_BITRATE_ESTIMATE_BPS)
            .setResetOnNetworkTypeChange(true)
            .build()

        // Adaptive ABR factory tuned for mobile networks: fast down-switch on congestion,
        // steady up-switch once buffer is healthy (12s min duration for quality increase).
        val adaptiveFactory = AdaptiveTrackSelection.Factory(
            /* minDurationForQualityIncreaseMs = */ 12_000,
            /* maxDurationForQualityDecreaseMs = */ 8_000,
            /* minDurationToRetainAfterDiscardMs = */ 20_000,
            /* bandwidthFraction = */ 0.70f
        )

        val maxW = if (isConstrainedRam) 1280 else 1920
        val maxH = if (isConstrainedRam) 720 else 1080
        val trackSelector = DefaultTrackSelector(context, adaptiveFactory).apply {
            setParameters(
                buildUponParameters()
                    .setMaxVideoSize(maxW, maxH)
                    .setPreferredVideoMimeType(MimeTypes.VIDEO_H264)
                    .setAllowVideoMixedMimeTypeAdaptiveness(true)
                    .setAllowVideoNonSeamlessAdaptiveness(true)
                    .setExceedVideoConstraintsIfNecessary(true)
                    .setExceedRendererCapabilitiesIfNecessary(false)
            )
        }

        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(20_000)
            .setAllowCrossProtocolRedirects(true)
            .setTransferListener(bandwidthMeter)
            .setUserAgent("NoorEHidayatAndroid/1.0 (ExoPlayer)")

        val mediaItem = MediaItem.Builder()
            .setUri(Uri.parse(hlsUrl))
            .setMimeType(MimeTypes.APPLICATION_M3U8)
            .setLiveConfiguration(
                MediaItem.LiveConfiguration.Builder()
                    .setTargetOffsetMs(15_000L)
                    .setMinOffsetMs(8_000L)
                    .setMaxOffsetMs(35_000L)
                    .setMinPlaybackSpeed(0.97f)
                    .setMaxPlaybackSpeed(1.03f)
                    .build()
            )
            .build()

        val hlsSource = HlsMediaSource.Factory(dataSourceFactory)
            .setAllowChunklessPreparation(true)
            .setLoadErrorHandlingPolicy(DefaultLoadErrorHandlingPolicy(4))
            .createMediaSource(mediaItem)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 15_000,
                /* maxBufferMs = */ 45_000,
                /* bufferForPlaybackMs = */ 2_000,
                /* bufferForPlaybackAfterRebufferMs = */ 4_500
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val renderersFactory = DefaultRenderersFactory(context)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF)
            .setEnableDecoderFallback(true)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        PlaybackDiagnostics.logPlayerInit(
            component = "InAppHlsLivePlayer",
            mediaType = "live_video",
            reused = false,
            detail = "hls_abr_max_${maxW}x${maxH}"
        )

        ExoPlayer.Builder(context, renderersFactory)
            .setTrackSelector(trackSelector)
            .setBandwidthMeter(bandwidthMeter)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
            .apply {
                setMediaSource(hlsSource)
                playWhenReady = true
                prepare()
            }
    }

    fun markHlsSessionActive(state: MediaPlaybackCoordinator.PlaybackState) {
        val pauseSelf = {
            runCatching { exoPlayer.pause() }
            Unit
        }
        MediaPlaybackCoordinator.onForegroundSessionActive(
            sessionId = "live_video",
            category = MediaPlaybackCoordinator.MediaCategory.VIDEO,
            state = state,
            exclusive = true,
            pauseSelf = pauseSelf
        )
        AudioFocusCoordinator.onPlaybackStarting(
            context = context,
            ownerKey = "live_video",
            manageSystemFocus = false,
            pauseSelf = pauseSelf
        )
    }

    fun markHlsSessionStopped(reason: String) {
        MediaPlaybackCoordinator.onForegroundSessionStopped("live_video", reason)
        AudioFocusCoordinator.onPlaybackStopped("live_video")
        PlaybackDiagnostics.logPlaybackStop("InAppHlsLivePlayer", "live_video", reason)
    }

    // Bounded exponential backoff reconnect when a transient HLS error occurs
    LaunchedEffect(hlsUrl, pendingRetryTrigger) {
        if (pendingRetryTrigger > 0 && !failed) {
            val backoffIndex = (retryCount - 1).coerceIn(0, HarameynLivePlayerConfig.HLS_RETRY_BACKOFF_MS.lastIndex)
            val delayMs = HarameynLivePlayerConfig.HLS_RETRY_BACKOFF_MS[backoffIndex]
            markHlsSessionActive(MediaPlaybackCoordinator.PlaybackState.RECONNECTING)
            delay(delayMs)
            if (!failed) {
                runCatching {
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                    exoPlayer.playWhenReady = true
                }
            }
        }
    }

    // Strict startup timeout so a hung HLS connection fails over cleanly
    LaunchedEffect(hlsUrl, confirmedLive, failed) {
        if (!confirmedLive && !failed) {
            markHlsSessionActive(MediaPlaybackCoordinator.PlaybackState.CONNECTING)
            delay(HarameynLivePlayerConfig.HLS_LIVE_START_TIMEOUT_MS)
            if (!confirmedLive && !failed) {
                failed = true
                PlaybackDiagnostics.logNetworkError("InAppHlsLivePlayer", "live_video", "START_TIMEOUT", detail = "hls_start_timeout")
                markHlsSessionStopped("start_timeout")
                runCatching { exoPlayer.stop() }
                latestOnFailed("HLS live broadcast timed out before playback started.")
            }
        }
    }

    // Rebuffer stall watchdog: if buffering persists too long during live playback, recover or fail over
    LaunchedEffect(hlsUrl, isBuffering, confirmedLive, failed) {
        if (isBuffering && confirmedLive && !failed) {
            delay(HarameynLivePlayerConfig.HLS_REBUFFER_STALL_TIMEOUT_MS)
            if (isBuffering && confirmedLive && !failed) {
                PlaybackDiagnostics.logPlaybackStall(
                    component = "InAppHlsLivePlayer",
                    mediaType = "live_video",
                    stalledMs = HarameynLivePlayerConfig.HLS_REBUFFER_STALL_TIMEOUT_MS
                )
                if (retryCount < HarameynLivePlayerConfig.MAX_HLS_AUTO_RETRIES) {
                    retryCount++
                    PlaybackDiagnostics.logRecoveryAttempt(
                        component = "InAppHlsLivePlayer",
                        mediaType = "live_video",
                        attempt = retryCount,
                        maxAttempts = HarameynLivePlayerConfig.MAX_HLS_AUTO_RETRIES,
                        strategy = "rebuffer_watchdog_seek_live_edge"
                    )
                    latestOnReconnecting()
                    pendingRetryTrigger++
                } else {
                    failed = true
                    markHlsSessionStopped("rebuffer_stall_exhausted")
                    runCatching { exoPlayer.stop() }
                    latestOnFailed("HLS live stream stalled while rebuffering.")
                }
            }
        }
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (failed) return
                when (playbackState) {
                    Player.STATE_READY -> {
                        if (isBuffering) {
                            isBuffering = false
                            PlaybackDiagnostics.logBufferingEnd("InAppHlsLivePlayer", "live_video")
                        }
                        if (exoPlayer.isPlaying) {
                            if (exoPlayer.isCurrentMediaItemLive) {
                                val wasConfirmed = confirmedLive
                                confirmedLive = true
                                retryCount = 0
                                markHlsSessionActive(MediaPlaybackCoordinator.PlaybackState.PLAYING)
                                if (!wasConfirmed) {
                                    PlaybackDiagnostics.logPlaybackStart("InAppHlsLivePlayer", "live_video", "hls_native")
                                }
                                latestOnConfirmed()
                            } else {
                                failed = true
                                markHlsSessionStopped("not_live")
                                latestOnFailed("Stream is not an active live broadcast.")
                            }
                        }
                    }
                    Player.STATE_BUFFERING -> {
                        if (!isBuffering) {
                            isBuffering = true
                            PlaybackDiagnostics.logBufferingStart("InAppHlsLivePlayer", "live_video", "hls_buffering")
                        }
                        if (exoPlayer.playWhenReady) {
                            markHlsSessionActive(MediaPlaybackCoordinator.PlaybackState.BUFFERING)
                        }
                        if (confirmedLive) {
                            latestOnReconnecting()
                        }
                    }
                    Player.STATE_ENDED -> {
                        if (retryCount < HarameynLivePlayerConfig.MAX_HLS_AUTO_RETRIES) {
                            retryCount++
                            PlaybackDiagnostics.logRecoveryAttempt(
                                component = "InAppHlsLivePlayer",
                                mediaType = "live_video",
                                attempt = retryCount,
                                maxAttempts = HarameynLivePlayerConfig.MAX_HLS_AUTO_RETRIES,
                                strategy = "ended_seek_live_edge"
                            )
                            latestOnReconnecting()
                            pendingRetryTrigger++
                        } else {
                            failed = true
                            markHlsSessionStopped("hls_ended")
                            latestOnFailed("HLS live stream ended unexpectedly.")
                        }
                    }
                    else -> Unit
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (failed) return
                if (isPlaying && exoPlayer.playbackState == Player.STATE_READY) {
                    if (exoPlayer.isCurrentMediaItemLive) {
                        val wasConfirmed = confirmedLive
                        confirmedLive = true
                        isBuffering = false
                        retryCount = 0
                        markHlsSessionActive(MediaPlaybackCoordinator.PlaybackState.PLAYING)
                        if (!wasConfirmed) {
                            PlaybackDiagnostics.logPlaybackStart("InAppHlsLivePlayer", "live_video", "hls_native")
                        }
                        latestOnConfirmed()
                    } else {
                        failed = true
                        markHlsSessionStopped("recorded_vod")
                        latestOnFailed("HLS stream is a recorded file, not a live broadcast.")
                    }
                } else if (!isPlaying && !exoPlayer.playWhenReady && confirmedLive) {
                    // User manually paused live stream -> allow background downloads to resume
                    MediaPlaybackCoordinator.onForegroundSessionStopped("live_video", "user_paused")
                    AudioFocusCoordinator.onPlaybackStopped("live_video")
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (failed) return
                val httpStatus = (error.cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode
                if (HarameynLivePlayerConfig.isDecoderPlaybackError(error.errorCode)) {
                    PlaybackDiagnostics.logDecoderError(
                        component = "InAppHlsLivePlayer",
                        mediaType = "live_video",
                        errorCode = error.errorCodeName,
                        detail = error.message.orEmpty()
                    )
                } else {
                    PlaybackDiagnostics.logNetworkError(
                        component = "InAppHlsLivePlayer",
                        mediaType = "live_video",
                        errorCode = error.errorCodeName,
                        httpStatus = httpStatus,
                        detail = error.message.orEmpty()
                    )
                }

                // Fatal HTTP errors fail over immediately to next verified source instead of burning retries
                if (httpStatus != null && HarameynLivePlayerConfig.isFatalHttpStatus(httpStatus)) {
                    failed = true
                    markHlsSessionStopped("fatal_http_$httpStatus")
                    latestOnFailed("HLS source returned HTTP $httpStatus")
                    return
                }

                // Behind live window -> jump straight to live edge without delay
                if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW &&
                    retryCount < HarameynLivePlayerConfig.MAX_HLS_AUTO_RETRIES
                ) {
                    retryCount++
                    PlaybackDiagnostics.logRecoveryAttempt(
                        component = "InAppHlsLivePlayer",
                        mediaType = "live_video",
                        attempt = retryCount,
                        maxAttempts = HarameynLivePlayerConfig.MAX_HLS_AUTO_RETRIES,
                        strategy = "behind_live_window_seek_default"
                    )
                    latestOnReconnecting()
                    markHlsSessionActive(MediaPlaybackCoordinator.PlaybackState.RECONNECTING)
                    runCatching {
                        exoPlayer.seekToDefaultPosition()
                        exoPlayer.prepare()
                        exoPlayer.playWhenReady = true
                    }
                    return
                }

                if (retryCount < HarameynLivePlayerConfig.MAX_HLS_AUTO_RETRIES) {
                    retryCount++
                    PlaybackDiagnostics.logRecoveryAttempt(
                        component = "InAppHlsLivePlayer",
                        mediaType = "live_video",
                        attempt = retryCount,
                        maxAttempts = HarameynLivePlayerConfig.MAX_HLS_AUTO_RETRIES,
                        strategy = "hls_backoff_reconnect"
                    )
                    latestOnReconnecting()
                    pendingRetryTrigger++
                } else {
                    failed = true
                    markHlsSessionStopped("hls_error_exhausted")
                    latestOnFailed("HLS playback error: ${error.errorCodeName}")
                }
            }
        }

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> {
                    markHlsSessionStopped("lifecycle_pause")
                    runCatching { exoPlayer.pause() }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (!failed) {
                        markHlsSessionActive(MediaPlaybackCoordinator.PlaybackState.RECONNECTING)
                        runCatching {
                            if (exoPlayer.playbackState == Player.STATE_IDLE) {
                                exoPlayer.prepare()
                            }
                            exoPlayer.seekToDefaultPosition()
                            exoPlayer.playWhenReady = true
                        }
                    }
                }
                else -> Unit
            }
        }

        exoPlayer.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.removeListener(listener)
            markHlsSessionStopped("disposed")
            if (fullscreenController?.isFullscreen == true) {
                fullscreenController.exitFullscreen()
            }
            runCatching { exoPlayer.release() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    player = exoPlayer
                    useController = true
                    keepScreenOn = true
                    setKeepContentOnPlayerReset(true)
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                    setFullscreenButtonClickListener { enterFs ->
                        val fs = fullscreenController ?: return@setFullscreenButtonClickListener
                        if (enterFs && !fs.isFullscreen) {
                            val fsPlayerView = PlayerView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                player = exoPlayer
                                useController = true
                                keepScreenOn = true
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                setFullscreenButtonClickListener {
                                    fs.exitFullscreen()
                                }
                            }
                            player = null
                            fs.enterFullscreen(
                                fsPlayerView,
                                WebChromeClient.CustomViewCallback {
                                    fsPlayerView.player = null
                                    player = exoPlayer
                                },
                                activity
                            )
                        } else if (!enterFs && fs.isFullscreen) {
                            fs.exitFullscreen()
                        }
                    }
                }
            },
            update = { view ->
                if (fullscreenController?.isFullscreen != true && view.player !== exoPlayer) {
                    view.player = exoPlayer
                }
            },
            onRelease = { view ->
                view.player = null
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("hls_live_player_view")
        )

        if (!confirmedLive && !failed) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .testTag("live_player_connecting_overlay")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = AppLocalization.get("live_phase_connecting", language),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}
