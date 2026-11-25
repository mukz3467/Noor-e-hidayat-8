package com.example.ui.components

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class HarameynCinemaScene(
    @DrawableRes val drawableRes: Int,
    val startScale: Float,
    val endScale: Float,
    val startPanXFraction: Float,
    val endPanXFraction: Float,
    val startPanYFraction: Float,
    val endPanYFraction: Float,
    val warmShimmer: Boolean
)

data class CinemaTimelineSample(
    val currentIndex: Int,
    val nextIndex: Int,
    val currentProgress: Float,
    val nextProgress: Float,
    val crossfadeAlpha: Float
)

object MutedHeaderVideoConfig {
    /** Duration of each Harameyn cinema shot in milliseconds (8s x 8 scenes = 64s seamless loop). */
    const val SCENE_DURATION_MS: Long = 8_000L

    /** Smooth cross-dissolve duration between adjacent scenes in milliseconds. */
    const val CROSSFADE_DURATION_MS: Long = 2_000L

    /** 8 alternating Makkah & Madinah 16:9 high-resolution scenes (~64s continuous loop). */
    val SCENES: List<HarameynCinemaScene> = listOf(
        // 1. Holy Kaaba & Masjid al-Haram at Golden Sunset — majestic slow zoom-in
        HarameynCinemaScene(
            drawableRes = R.drawable.img_hdr_makkah_kaaba_golden,
            startScale = 1.08f,
            endScale = 1.24f,
            startPanXFraction = -0.35f,
            endPanXFraction = 0.25f,
            startPanYFraction = 0.25f,
            endPanYFraction = -0.20f,
            warmShimmer = true
        ),
        // 2. Masjid an-Nabawi Green Dome at Dawn — smooth aerial glide across minarets
        HarameynCinemaScene(
            drawableRes = R.drawable.img_hdr_madinah_green_dome_dawn,
            startScale = 1.22f,
            endScale = 1.10f,
            startPanXFraction = 0.55f,
            endPanXFraction = -0.55f,
            startPanYFraction = -0.15f,
            endPanYFraction = 0.15f,
            warmShimmer = true
        ),
        // 3. Masjid al-Haram & Kaaba Illuminated at Night — luminous drone pull-back
        HarameynCinemaScene(
            drawableRes = R.drawable.img_hdr_makkah_haram_night,
            startScale = 1.25f,
            endScale = 1.09f,
            startPanXFraction = -0.25f,
            endPanXFraction = 0.35f,
            startPanYFraction = -0.35f,
            endPanYFraction = 0.25f,
            warmShimmer = false
        ),
        // 4. Masjid an-Nabawi Courtyard Shading Umbrellas — forward glide toward Green Dome
        HarameynCinemaScene(
            drawableRes = R.drawable.img_hdr_madinah_umbrellas,
            startScale = 1.08f,
            endScale = 1.25f,
            startPanXFraction = -0.30f,
            endPanXFraction = 0.20f,
            startPanYFraction = 0.15f,
            endPanYFraction = -0.15f,
            warmShimmer = true
        ),
        // 5. Makkah Royal Clock Tower & Haram Dusk — dramatic twilight reveal
        HarameynCinemaScene(
            drawableRes = R.drawable.img_hdr_makkah_clock_dusk,
            startScale = 1.24f,
            endScale = 1.08f,
            startPanXFraction = 0.30f,
            endPanXFraction = -0.30f,
            startPanYFraction = 0.40f,
            endPanYFraction = -0.30f,
            warmShimmer = false
        ),
        // 6. Masjid an-Nabawi Arched Colonnades & Golden Lanterns — serene forward drift
        HarameynCinemaScene(
            drawableRes = R.drawable.img_hdr_madinah_colonnade,
            startScale = 1.08f,
            endScale = 1.24f,
            startPanXFraction = 0.25f,
            endPanXFraction = -0.25f,
            startPanYFraction = -0.10f,
            endPanYFraction = 0.15f,
            warmShimmer = true
        ),
        // 7. Holy Kaaba Courtyard Wide Sunset Panorama — graceful horizontal pan
        HarameynCinemaScene(
            drawableRes = R.drawable.img_kaaba_header,
            startScale = 1.22f,
            endScale = 1.10f,
            startPanXFraction = -0.55f,
            endPanXFraction = 0.55f,
            startPanYFraction = 0.10f,
            endPanYFraction = -0.15f,
            warmShimmer = true
        ),
        // 8. Masjid an-Nabawi Starry Night Panorama — sweeping aerial push-in
        HarameynCinemaScene(
            drawableRes = R.drawable.img_hdr_madinah_night_panorama,
            startScale = 1.09f,
            endScale = 1.24f,
            startPanXFraction = 0.35f,
            endPanXFraction = -0.35f,
            startPanYFraction = -0.25f,
            endPanYFraction = 0.25f,
            warmShimmer = false
        )
    )

    val TOTAL_LOOP_DURATION_MS: Long
        get() = SCENE_DURATION_MS * SCENES.size

    fun smoothStep(t: Float): Float {
        val c = t.coerceIn(0f, 1f)
        return c * c * (3f - 2f * c)
    }

    fun lerp(start: Float, end: Float, fraction: Float): Float {
        return start + (end - start) * fraction
    }

    /**
     * Computes the active scene, upcoming crossfade scene, and normalized progress values
     * for any timestamp along the infinite loop.
     */
    fun sampleTimeline(
        elapsedMs: Long,
        sceneCount: Int = SCENES.size,
        sceneDurationMs: Long = SCENE_DURATION_MS,
        crossfadeDurationMs: Long = CROSSFADE_DURATION_MS
    ): CinemaTimelineSample {
        if (sceneCount <= 0 || sceneDurationMs <= 0L) {
            return CinemaTimelineSample(0, 0, 0f, 0f, 0f)
        }
        val totalMs = sceneDurationMs * sceneCount
        val loopMs = ((elapsedMs % totalMs) + totalMs) % totalMs
        val currentIdx = (loopMs / sceneDurationMs).toInt().coerceIn(0, sceneCount - 1)
        val nextIdx = (currentIdx + 1) % sceneCount
        val timeInScene = loopMs % sceneDurationMs
        val currentProgress = (timeInScene.toFloat() / sceneDurationMs.toFloat()).coerceIn(0f, 1f)

        val crossfadeStart = (sceneDurationMs - crossfadeDurationMs).coerceAtLeast(0L)
        return if (crossfadeDurationMs > 0L && timeInScene >= crossfadeStart) {
            val rawFade = (timeInScene - crossfadeStart).toFloat() / crossfadeDurationMs.toFloat()
            val nextProgress = (rawFade * (crossfadeDurationMs.toFloat() / sceneDurationMs.toFloat()))
                .coerceIn(0f, 1f)
            CinemaTimelineSample(
                currentIndex = currentIdx,
                nextIndex = nextIdx,
                currentProgress = currentProgress,
                nextProgress = nextProgress,
                crossfadeAlpha = smoothStep(rawFade)
            )
        } else {
            CinemaTimelineSample(
                currentIndex = currentIdx,
                nextIndex = nextIdx,
                currentProgress = currentProgress,
                nextProgress = 0f,
                crossfadeAlpha = 0f
            )
        }
    }

    /**
     * Ensures translation never reveals blank borders regardless of container aspect ratio.
     * At scale S >= 1, maximum safe shift from center is (S - 1) * 0.5 * dimension.
     */
    fun computeSafeTranslationPx(
        dimensionPx: Float,
        scale: Float,
        panFraction: Float
    ): Float {
        if (dimensionPx <= 0f || scale <= 1f) return 0f
        val maxShift = (scale - 1f) * 0.45f * dimensionPx
        return panFraction.coerceIn(-1f, 1f) * maxShift
    }

    fun isRobolectricEnvironment(): Boolean {
        return Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }
}

/**
 * Pure Jetpack Compose 60-FPS silent continuous Harameyn cinema reel for the Home header.
 *
 * Uses native Compose bitmap rendering + GPU graphicsLayer drone choreography + subtle live
 * atmospheric light shimmer so it is 100% immune to MediaCodec/TextureView black frames on
 * emulators and physical devices, uses zero audio/AudioFocus, and loops seamlessly forever.
 */
@Composable
fun MutedLoopingHeaderVideo(
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    @DrawableRes posterDrawableRes: Int? = null
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val isInspection = LocalInspectionMode.current
    val pauseForTests = isInspection || MutedHeaderVideoConfig.isRobolectricEnvironment()

    var isResumed by remember { mutableStateOf(true) }
    val activeVideoCount by com.example.data.media.MediaPlaybackCoordinator.activeVideoPlayerCount.collectAsStateWithLifecycle()
    val elapsedMsState = remember { mutableLongStateOf(0L) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isResumed = true
                Lifecycle.Event.ON_PAUSE -> isResumed = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Smooth GPU-driven clock (~30 FPS cap on ambient reel) that pauses automatically
    // when offscreen or while foreground video/live playback is running to save CPU/RAM on 4GB devices.
    LaunchedEffect(pauseForTests, isResumed, activeVideoCount) {
        if (pauseForTests || !isResumed || activeVideoCount > 0) return@LaunchedEffect
        var lastFrameNanos = withFrameNanos { it }
        var accumulatedMs = 0L
        while (true) {
            val nowNanos = withFrameNanos { it }
            val deltaMs = ((nowNanos - lastFrameNanos) / 1_000_000L).coerceIn(0L, 64L)
            lastFrameNanos = nowNanos
            accumulatedMs += deltaMs
            if (accumulatedMs >= 32L) {
                elapsedMsState.longValue =
                    (elapsedMsState.longValue + accumulatedMs) % MutedHeaderVideoConfig.TOTAL_LOOP_DURATION_MS
                accumulatedMs = 0L
            }
        }
    }

    val scenes = MutedHeaderVideoConfig.SCENES
    // Only recompose when the discrete scene index or crossfade visibility toggles (every ~6-8s), NOT every frame!
    val currentIndex by remember {
        androidx.compose.runtime.derivedStateOf {
            MutedHeaderVideoConfig.sampleTimeline(elapsedMs = elapsedMsState.longValue).currentIndex
        }
    }
    val nextIndex by remember {
        androidx.compose.runtime.derivedStateOf {
            MutedHeaderVideoConfig.sampleTimeline(elapsedMs = elapsedMsState.longValue).nextIndex
        }
    }
    val isCrossfading by remember {
        androidx.compose.runtime.derivedStateOf {
            MutedHeaderVideoConfig.sampleTimeline(elapsedMs = elapsedMsState.longValue).crossfadeAlpha > 0.001f
        }
    }
    val currentScene = scenes[currentIndex]
    val nextScene = scenes[nextIndex]

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .semantics { contentDescription = contentDescriptionText }
            .testTag("home_header_video")
    ) {
        // Active moving Harameyn cinema frame (reads elapsedMs only inside graphicsLayer draw phase)
        CinemaSceneLayer(
            scene = currentScene,
            isIncomingCrossfade = false,
            elapsedMsProvider = { elapsedMsState.longValue }
        )

        // Incoming cross-dissolve cinema frame (rendered only during the 2s smooth dissolve)
        if (isCrossfading) {
            CinemaSceneLayer(
                scene = nextScene,
                isIncomingCrossfade = true,
                elapsedMsProvider = { elapsedMsState.longValue }
            )
        }

        // Subtle live atmospheric light sweep & gently rising golden light motes (Canvas draw-phase only)
        if (!pauseForTests) {
            HarameynAmbientShimmerOverlay(
                elapsedMsProvider = { elapsedMsState.longValue },
                warmTone = currentScene.warmShimmer
            )
        }
    }
}

@Composable
private fun CinemaSceneLayer(
    scene: HarameynCinemaScene,
    isIncomingCrossfade: Boolean,
    elapsedMsProvider: () -> Long
) {
    Image(
        painter = painterResource(id = scene.drawableRes),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val sample = MutedHeaderVideoConfig.sampleTimeline(elapsedMs = elapsedMsProvider())
                val progress = if (isIncomingCrossfade) sample.nextProgress else sample.currentProgress
                val eased = MutedHeaderVideoConfig.smoothStep(progress)
                val scale = MutedHeaderVideoConfig.lerp(scene.startScale, scene.endScale, eased)
                val panXFraction = MutedHeaderVideoConfig.lerp(scene.startPanXFraction, scene.endPanXFraction, eased)
                val panYFraction = MutedHeaderVideoConfig.lerp(scene.startPanYFraction, scene.endPanYFraction, eased)

                alpha = if (isIncomingCrossfade) sample.crossfadeAlpha else 1f
                scaleX = scale
                scaleY = scale
                translationX = MutedHeaderVideoConfig.computeSafeTranslationPx(
                    dimensionPx = size.width,
                    scale = scale,
                    panFraction = panXFraction
                )
                translationY = MutedHeaderVideoConfig.computeSafeTranslationPx(
                    dimensionPx = size.height,
                    scale = scale,
                    panFraction = panYFraction
                )
            }
    )
}

@Composable
private fun HarameynAmbientShimmerOverlay(
    elapsedMsProvider: () -> Long,
    warmTone: Boolean
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val seconds = elapsedMsProvider() / 1000f

        // Slow moving soft atmospheric light sheen across the sky
        val sweepPhase = (sin(seconds * 0.35f) + 1f) * 0.5f
        val beamCenterX = w * (0.20f + 0.60f * sweepPhase)
        val beamCenterY = h * 0.18f
        val beamColor = if (warmTone) {
            Color(0xFFFFE4A8).copy(alpha = 0.11f)
        } else {
            Color(0xFFC8F7DC).copy(alpha = 0.08f)
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(beamColor, Color.Transparent),
                center = Offset(beamCenterX, beamCenterY),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(beamCenterX, beamCenterY)
        )

        // Delicate rising golden light motes (12 particles, smooth wrap)
        val moteCount = 12
        for (i in 0 until moteCount) {
            val seed = (i + 1) * 1.6180339f
            val speed = 0.032f + (i % 4) * 0.011f
            val yProgress = (seconds * speed + (seed % 1f)) % 1f
            val y = h * (0.95f - yProgress * 0.90f)
            val baseX = ((i * 0.085f + 0.06f) % 0.92f) * w
            val swayX = sin((seconds * 0.7f + seed * 3f).toDouble()).toFloat() * (w * 0.018f)
            val twinkle = (0.5f + 0.5f * cos((seconds * 1.4f + seed * PI).toDouble()).toFloat())
            val edgeFade = sin((yProgress * PI).toDouble()).toFloat().coerceIn(0f, 1f)
            val particleAlpha = 0.24f * twinkle * edgeFade
            val radius = (1.6f + (i % 3) * 0.9f) * density

            drawCircle(
                color = if (warmTone) {
                    Color(0xFFFFE9B3).copy(alpha = particleAlpha)
                } else {
                    Color(0xFFE6FFF0).copy(alpha = particleAlpha)
                },
                radius = radius,
                center = Offset(baseX + swayX, y)
            )
        }
    }
}
