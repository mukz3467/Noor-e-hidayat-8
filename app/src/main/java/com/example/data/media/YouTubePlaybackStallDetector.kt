package com.example.data.media

import kotlin.math.floor

/**
 * Pure-Kotlin playback health and stall detector for YouTube WebView video players.
 *
 * Monitors actual video `currentTime` advancement rather than only page-load completion,
 * distinguishes user pause and network disconnection from genuine buffering stalls,
 * preserves last playback position, and enforces bounded recovery without infinite reload loops.
 */
class YouTubePlaybackStallDetector(
    private val bufferGraceMs: Long = DEFAULT_BUFFER_GRACE_MS,
    private val stallThresholdMs: Long = DEFAULT_STALL_THRESHOLD_MS,
    private val maxRecoveryAttempts: Int = DEFAULT_MAX_RECOVERY_ATTEMPTS
) {

    enum class HealthState {
        LOADING,
        PLAYING,
        PAUSED,
        BUFFERING,
        STALLED,
        OFFLINE,
        FAILED
    }

    enum class RecoveryAction {
        NONE,
        IN_PLACE_NUDGE,
        RELOAD_PRESERVING_POSITION,
        EXHAUSTED_FAIL
    }

    data class Evaluation(
        val state: HealthState,
        val action: RecoveryAction,
        val stalledDurationMs: Long,
        val resumePositionSec: Int,
        val recoveryAttempt: Int,
        val maxRecoveryAttempts: Int
    )

    var currentState: HealthState = HealthState.LOADING
        private set
    var lastPositionSec: Double = 0.0
        private set
    var recoveryAttempts: Int = 0
        private set
    var wasOffline: Boolean = false
        private set

    private var lastAdvanceWallMs: Long = -1L
    private var continuousPlayStartMs: Long = -1L
    private var hasEverPlayed: Boolean = false

    fun reset(initialPositionSec: Double = 0.0) {
        currentState = HealthState.LOADING
        lastPositionSec = initialPositionSec.coerceAtLeast(0.0)
        recoveryAttempts = 0
        wasOffline = false
        lastAdvanceWallMs = -1L
        continuousPlayStartMs = -1L
        hasEverPlayed = false
    }

    /**
     * Evaluates a new playback sample from the embedded HTML5 `<video>` element.
     */
    fun onSample(
        currentTimeSec: Double,
        isPaused: Boolean,
        isEnded: Boolean,
        readyState: Int,
        isOnline: Boolean,
        nowMs: Long
    ): Evaluation {
        val safeTime = if (currentTimeSec.isFinite() && currentTimeSec >= 0.0) currentTimeSec else lastPositionSec
        if (safeTime > lastPositionSec) {
            lastPositionSec = safeTime
        }
        val resumeSec = floor(lastPositionSec).toInt().coerceAtLeast(0)

        // 1. Offline detection — never burn recovery retries while disconnected
        if (!isOnline) {
            wasOffline = true
            currentState = HealthState.OFFLINE
            continuousPlayStartMs = -1L
            return Evaluation(
                state = HealthState.OFFLINE,
                action = RecoveryAction.NONE,
                stalledDurationMs = 0L,
                resumePositionSec = resumeSec,
                recoveryAttempt = recoveryAttempts,
                maxRecoveryAttempts = maxRecoveryAttempts
            )
        }

        // 2. Ended or intentionally paused by user — NEVER classify as a stall
        if (isEnded || isPaused) {
            currentState = HealthState.PAUSED
            lastAdvanceWallMs = nowMs
            continuousPlayStartMs = -1L
            return Evaluation(
                state = HealthState.PAUSED,
                action = RecoveryAction.NONE,
                stalledDurationMs = 0L,
                resumePositionSec = resumeSec,
                recoveryAttempt = recoveryAttempts,
                maxRecoveryAttempts = maxRecoveryAttempts
            )
        }

        // 3. First active sample initializes reference timestamp
        if (lastAdvanceWallMs < 0L) {
            lastAdvanceWallMs = nowMs
        }

        val timeAdvanced = safeTime > (lastPositionSec - 0.001) && (
            (!hasEverPlayed && safeTime > 0.05) ||
                (hasEverPlayed && safeTime > lastObservedAdvancingSec + 0.05)
            )

        if (timeAdvanced) {
            hasEverPlayed = true
            lastObservedAdvancingSec = safeTime
            lastPositionSec = safeTime
            lastAdvanceWallMs = nowMs
            if (continuousPlayStartMs < 0L) {
                continuousPlayStartMs = nowMs
            } else if (nowMs - continuousPlayStartMs >= SUSTAINED_PLAYBACK_RESET_MS) {
                // Playback recovered cleanly and sustained progress -> reset recovery budget
                recoveryAttempts = 0
            }
            wasOffline = false
            currentState = HealthState.PLAYING
            return Evaluation(
                state = HealthState.PLAYING,
                action = RecoveryAction.NONE,
                stalledDurationMs = 0L,
                resumePositionSec = floor(safeTime).toInt().coerceAtLeast(0),
                recoveryAttempt = recoveryAttempts,
                maxRecoveryAttempts = maxRecoveryAttempts
            )
        }

        // 4. Playback is expected (!isPaused && !isEnded && isOnline), but currentTime is not advancing
        continuousPlayStartMs = -1L
        val stalledMs = (nowMs - lastAdvanceWallMs).coerceAtLeast(0L)

        if (stalledMs < bufferGraceMs && readyState >= 2 && hasEverPlayed) {
            currentState = HealthState.PLAYING
            return Evaluation(
                state = HealthState.PLAYING,
                action = RecoveryAction.NONE,
                stalledDurationMs = stalledMs,
                resumePositionSec = resumeSec,
                recoveryAttempt = recoveryAttempts,
                maxRecoveryAttempts = maxRecoveryAttempts
            )
        }

        if (stalledMs < stallThresholdMs) {
            currentState = HealthState.BUFFERING
            return Evaluation(
                state = HealthState.BUFFERING,
                action = RecoveryAction.NONE,
                stalledDurationMs = stalledMs,
                resumePositionSec = resumeSec,
                recoveryAttempt = recoveryAttempts,
                maxRecoveryAttempts = maxRecoveryAttempts
            )
        }

        // 5. Genuine playback stall exceeded threshold -> controlled bounded recovery
        if (recoveryAttempts < maxRecoveryAttempts) {
            recoveryAttempts++
            lastAdvanceWallMs = nowMs
            currentState = HealthState.STALLED
            val action = if (recoveryAttempts == 1) {
                RecoveryAction.IN_PLACE_NUDGE
            } else {
                RecoveryAction.RELOAD_PRESERVING_POSITION
            }
            return Evaluation(
                state = HealthState.STALLED,
                action = action,
                stalledDurationMs = stalledMs,
                resumePositionSec = resumeSec,
                recoveryAttempt = recoveryAttempts,
                maxRecoveryAttempts = maxRecoveryAttempts
            )
        }

        currentState = HealthState.FAILED
        return Evaluation(
            state = HealthState.FAILED,
            action = RecoveryAction.EXHAUSTED_FAIL,
            stalledDurationMs = stalledMs,
            resumePositionSec = resumeSec,
            recoveryAttempt = recoveryAttempts,
            maxRecoveryAttempts = maxRecoveryAttempts
        )
    }

    /**
     * Called when connectivity transitions from offline -> online.
     * Returns a position-preserving recovery evaluation if playback was interrupted by offline state.
     */
    fun onNetworkRestored(nowMs: Long): Evaluation? {
        if (!wasOffline) return null
        wasOffline = false
        lastAdvanceWallMs = nowMs
        currentState = HealthState.BUFFERING
        return Evaluation(
            state = HealthState.BUFFERING,
            action = RecoveryAction.RELOAD_PRESERVING_POSITION,
            stalledDurationMs = 0L,
            resumePositionSec = floor(lastPositionSec).toInt().coerceAtLeast(0),
            recoveryAttempt = recoveryAttempts,
            maxRecoveryAttempts = maxRecoveryAttempts
        )
    }

    private var lastObservedAdvancingSec: Double = 0.0

    companion object {
        const val DEFAULT_BUFFER_GRACE_MS = 3_500L
        const val DEFAULT_STALL_THRESHOLD_MS = 10_000L
        const val DEFAULT_MAX_RECOVERY_ATTEMPTS = 2
        private const val SUSTAINED_PLAYBACK_RESET_MS = 8_000L
    }
}
