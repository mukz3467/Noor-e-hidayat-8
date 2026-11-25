package com.example.data.media

import android.util.Log
import java.util.ArrayDeque

/**
 * Privacy-safe structured diagnostics for all audio and video players in Noor-e-Hidayat.
 * Never logs user PII, location, credentials, or sensitive query parameters.
 */
object PlaybackDiagnostics {

    private const val TAG = "PlaybackDiag"
    private const val MAX_RING_BUFFER_SIZE = 200

    enum class EventType {
        PLAYER_INIT,
        PLAYBACK_START,
        PLAYBACK_STOP,
        BUFFERING_START,
        BUFFERING_END,
        NETWORK_ERROR,
        DECODER_ERROR,
        RENDERER_CRASH,
        PLAYBACK_STALL_DETECTED,
        RECOVERY_ATTEMPT,
        SOURCE_FAILOVER,
        ACTIVE_PLAYERS_CHANGED,
        BG_DOWNLOADS_PAUSED,
        BG_DOWNLOADS_RESUMED
    }

    data class DiagnosticEvent(
        val timestampMs: Long,
        val type: EventType,
        val component: String,
        val mediaType: String,
        val detail: String,
        val metadata: Map<String, String> = emptyMap()
    )

    private val lock = Any()
    private val ringBuffer = ArrayDeque<DiagnosticEvent>(MAX_RING_BUFFER_SIZE)
    private val bufferingStartTimestamps = HashMap<String, Long>()

    fun logPlayerInit(component: String, mediaType: String, reused: Boolean = false, detail: String = "") {
        record(
            type = EventType.PLAYER_INIT,
            component = component,
            mediaType = mediaType,
            detail = detail.ifBlank { if (reused) "reused_player" else "created_player" },
            metadata = mapOf("reused" to reused.toString())
        )
    }

    fun logPlaybackStart(component: String, mediaType: String, sourceKind: String = "", positionMs: Long = 0L) {
        val meta = linkedMapOf<String, String>()
        if (sourceKind.isNotBlank()) meta["source"] = sanitizeToken(sourceKind)
        if (positionMs > 0L) meta["position_ms"] = positionMs.toString()
        record(
            type = EventType.PLAYBACK_START,
            component = component,
            mediaType = mediaType,
            detail = "started",
            metadata = meta
        )
    }

    fun logPlaybackStop(component: String, mediaType: String, reason: String = "stopped") {
        synchronized(lock) {
            bufferingStartTimestamps.remove("$component:$mediaType")
        }
        record(
            type = EventType.PLAYBACK_STOP,
            component = component,
            mediaType = mediaType,
            detail = sanitizeToken(reason)
        )
    }

    fun logBufferingStart(component: String, mediaType: String, reason: String = "buffering") {
        val now = System.currentTimeMillis()
        synchronized(lock) {
            bufferingStartTimestamps.putIfAbsent("$component:$mediaType", now)
        }
        record(
            type = EventType.BUFFERING_START,
            component = component,
            mediaType = mediaType,
            detail = sanitizeToken(reason)
        )
    }

    fun logBufferingEnd(component: String, mediaType: String, detail: String = "ready"): Long {
        val now = System.currentTimeMillis()
        val startedAt = synchronized(lock) {
            bufferingStartTimestamps.remove("$component:$mediaType")
        }
        val durationMs = if (startedAt != null && now >= startedAt) now - startedAt else 0L
        record(
            type = EventType.BUFFERING_END,
            component = component,
            mediaType = mediaType,
            detail = sanitizeToken(detail),
            metadata = mapOf("rebuffer_duration_ms" to durationMs.toString())
        )
        return durationMs
    }

    fun logNetworkError(
        component: String,
        mediaType: String,
        errorCode: String,
        httpStatus: Int? = null,
        detail: String = ""
    ) {
        val meta = linkedMapOf("error_code" to sanitizeToken(errorCode))
        if (httpStatus != null) meta["http_status"] = httpStatus.toString()
        record(
            type = EventType.NETWORK_ERROR,
            component = component,
            mediaType = mediaType,
            detail = sanitizeToken(detail.ifBlank { errorCode }),
            metadata = meta,
            isWarning = true
        )
    }

    fun logDecoderError(component: String, mediaType: String, errorCode: String, detail: String = "") {
        record(
            type = EventType.DECODER_ERROR,
            component = component,
            mediaType = mediaType,
            detail = sanitizeToken(detail.ifBlank { errorCode }),
            metadata = mapOf("error_code" to sanitizeToken(errorCode)),
            isWarning = true
        )
    }

    fun logRendererCrash(component: String, mediaType: String, didCrash: Boolean, attempt: Int) {
        record(
            type = EventType.RENDERER_CRASH,
            component = component,
            mediaType = mediaType,
            detail = if (didCrash) "renderer_crashed" else "renderer_evicted",
            metadata = mapOf(
                "did_crash" to didCrash.toString(),
                "attempt" to attempt.toString()
            ),
            isWarning = true
        )
    }

    fun logPlaybackStall(
        component: String,
        mediaType: String,
        stalledMs: Long,
        positionSec: Long = -1L
    ) {
        val meta = linkedMapOf("stalled_ms" to stalledMs.toString())
        if (positionSec >= 0L) meta["position_sec"] = positionSec.toString()
        record(
            type = EventType.PLAYBACK_STALL_DETECTED,
            component = component,
            mediaType = mediaType,
            detail = "stall_detected",
            metadata = meta,
            isWarning = true
        )
    }

    fun logRecoveryAttempt(
        component: String,
        mediaType: String,
        attempt: Int,
        maxAttempts: Int,
        strategy: String,
        positionMs: Long = 0L
    ) {
        val meta = linkedMapOf(
            "attempt" to attempt.toString(),
            "max_attempts" to maxAttempts.toString(),
            "strategy" to sanitizeToken(strategy)
        )
        if (positionMs > 0L) meta["position_ms"] = positionMs.toString()
        record(
            type = EventType.RECOVERY_ATTEMPT,
            component = component,
            mediaType = mediaType,
            detail = sanitizeToken(strategy),
            metadata = meta,
            isWarning = true
        )
    }

    fun logSourceFailover(component: String, mediaType: String, fromIndex: Int, toIndex: Int, reason: String) {
        record(
            type = EventType.SOURCE_FAILOVER,
            component = component,
            mediaType = mediaType,
            detail = sanitizeToken(reason),
            metadata = mapOf(
                "from_index" to fromIndex.toString(),
                "to_index" to toIndex.toString()
            ),
            isWarning = true
        )
    }

    fun logActivePlayersChanged(audioCount: Int, videoCount: Int, sessionId: String) {
        record(
            type = EventType.ACTIVE_PLAYERS_CHANGED,
            component = "MediaPlaybackCoordinator",
            mediaType = "coordinator",
            detail = sanitizeToken(sessionId),
            metadata = mapOf(
                "active_audio_players" to audioCount.toString(),
                "active_video_players" to videoCount.toString()
            )
        )
    }

    fun logBackgroundDownloadsPaused(triggerSession: String, activeAudio: Int, activeVideo: Int) {
        record(
            type = EventType.BG_DOWNLOADS_PAUSED,
            component = "MediaPlaybackCoordinator",
            mediaType = "background_network",
            detail = "paused_for_${sanitizeToken(triggerSession)}",
            metadata = mapOf(
                "active_audio_players" to activeAudio.toString(),
                "active_video_players" to activeVideo.toString()
            )
        )
    }

    fun logBackgroundDownloadsResumed(reason: String = "all_foreground_media_stopped") {
        record(
            type = EventType.BG_DOWNLOADS_RESUMED,
            component = "MediaPlaybackCoordinator",
            mediaType = "background_network",
            detail = sanitizeToken(reason),
            metadata = mapOf(
                "active_audio_players" to "0",
                "active_video_players" to "0"
            )
        )
    }

    fun recentEvents(): List<DiagnosticEvent> = synchronized(lock) {
        ringBuffer.toList()
    }

    fun clearForTest() {
        synchronized(lock) {
            ringBuffer.clear()
            bufferingStartTimestamps.clear()
        }
    }

    private fun record(
        type: EventType,
        component: String,
        mediaType: String,
        detail: String,
        metadata: Map<String, String> = emptyMap(),
        isWarning: Boolean = false
    ) {
        val event = DiagnosticEvent(
            timestampMs = System.currentTimeMillis(),
            type = type,
            component = sanitizeToken(component),
            mediaType = sanitizeToken(mediaType),
            detail = sanitizeToken(detail),
            metadata = metadata
        )
        synchronized(lock) {
            if (ringBuffer.size >= MAX_RING_BUFFER_SIZE) {
                ringBuffer.removeFirst()
            }
            ringBuffer.addLast(event)
        }
        val metaStr = if (metadata.isEmpty()) "" else {
            metadata.entries.joinToString(prefix = " ", separator = " ") { "${it.key}=${it.value}" }
        }
        val line = "event=${event.type.name} component=${event.component} media=${event.mediaType} detail=${event.detail}$metaStr"
        runCatching {
            if (isWarning) Log.w(TAG, line) else Log.i(TAG, line)
        }
    }

    private fun sanitizeToken(raw: String): String {
        if (raw.isBlank()) return "none"
        // Strip query strings/tokens and cap length to avoid leaking sensitive payloads
        val noQuery = raw.substringBefore('?').substringBefore('#')
        return noQuery
            .replace(Regex("[\\r\\n\\t]+"), "_")
            .trim()
            .take(80)
            .ifBlank { "none" }
    }
}
