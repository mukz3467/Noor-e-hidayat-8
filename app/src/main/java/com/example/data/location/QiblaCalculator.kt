package com.example.data.location

import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure local spherical great-circle Qibla calculator using verified Kaaba coordinates.
 * Requires zero sensors, zero network calls, and zero paid APIs.
 */
object QiblaCalculator {

    const val KAABA_LATITUDE = 21.422487
    const val KAABA_LONGITUDE = 39.826206
    const val POOR_ACCURACY_THRESHOLD_METERS = 100f
    private const val EARTH_RADIUS_KM = 6371.0
    private const val AT_KAABA_THRESHOLD_KM = 0.02 // 20 meters

    data class QiblaCalculation(
        val bearingDegrees: Double,
        val distanceKm: Double,
        val cardinalSector: String,
        val isAtKaaba: Boolean
    ) {
        fun formattedBearing(): String = formatBearingDegrees(bearingDegrees)
    }

    fun isValidCoordinates(latitude: Double, longitude: Double): Boolean {
        return latitude.isFinite() &&
            longitude.isFinite() &&
            latitude in -90.0..90.0 &&
            longitude in -180.0..180.0
    }

    fun isPoorAccuracy(accuracyMeters: Float?): Boolean {
        return accuracyMeters != null && accuracyMeters.isFinite() && accuracyMeters > POOR_ACCURACY_THRESHOLD_METERS
    }

    /**
     * Calculates the initial great-circle bearing from (userLat, userLon) to the Holy Kaaba
     * using the spherical bearing formula in radians:
     *
     *   Δλ = λ₂ − λ₁
     *   y = sin(Δλ) × cos(φ₂)
     *   x = cos(φ₁) × sin(φ₂) − sin(φ₁) × cos(φ₂) × cos(Δλ)
     *   Bearing = (atan2(y, x) × 180 / π + 360) % 360
     *
     * Returns null if coordinates are invalid. Normalizes valid output strictly into [0.0, 360.0).
     */
    fun calculateQiblaBearing(userLat: Double, userLon: Double): Double? {
        if (!isValidCoordinates(userLat, userLon)) return null

        // Exact Kaaba coordinates
        if (abs(userLat - KAABA_LATITUDE) < 1e-7 && abs(userLon - KAABA_LONGITUDE) < 1e-7) {
            return 0.0
        }

        // Geographic poles
        if (userLat >= 89.999999) return 180.0
        if (userLat <= -89.999999) return 0.0

        val phi1 = Math.toRadians(userLat)
        val phi2 = Math.toRadians(KAABA_LATITUDE)
        val deltaLambda = Math.toRadians(KAABA_LONGITUDE - userLon)

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)

        if (abs(x) < 1e-15 && abs(y) < 1e-15) return 0.0

        val bearing = (atan2(y, x) * 180.0 / PI + 360.0) % 360.0
        val normalized = if (!bearing.isFinite() || bearing >= 360.0 || bearing == -0.0) 0.0 else bearing
        // Ensure displayed 2-decimal precision never rounds up to 360.00
        return if (normalized >= 359.995) 0.0 else normalized
    }

    /**
     * Calculates the Haversine great-circle distance (in km) from the user's coordinates to the Kaaba.
     */
    fun calculateDistanceToKaabaKm(userLat: Double, userLon: Double): Double? {
        if (!isValidCoordinates(userLat, userLon)) return null
        val dLat = Math.toRadians(KAABA_LATITUDE - userLat)
        val dLon = Math.toRadians(KAABA_LONGITUDE - userLon)
        val lat1 = Math.toRadians(userLat)
        val lat2 = Math.toRadians(KAABA_LATITUDE)
        val a = (sin(dLat / 2.0).pow(2) + sin(dLon / 2.0).pow(2) * cos(lat1) * cos(lat2))
            .coerceIn(0.0, 1.0)
        val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return EARTH_RADIUS_KM * c
    }

    fun calculate(userLat: Double, userLon: Double): QiblaCalculation? {
        val bearing = calculateQiblaBearing(userLat, userLon) ?: return null
        val distanceKm = calculateDistanceToKaabaKm(userLat, userLon) ?: return null
        return QiblaCalculation(
            bearingDegrees = bearing,
            distanceKm = distanceKm,
            cardinalSector = cardinalSector(bearing),
            isAtKaaba = distanceKm <= AT_KAABA_THRESHOLD_KM
        )
    }

    /**
     * Maps any normalized bearing in [0, 360) to an 8-point cardinal sector (N, NE, E, SE, S, SW, W, NW).
     */
    fun cardinalSector(bearingDegrees: Double): String {
        if (!bearingDegrees.isFinite()) return "N"
        val normalized = ((bearingDegrees % 360.0) + 360.0) % 360.0
        val sectors = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val idx = (((normalized + 22.5) % 360.0) / 45.0).toInt().coerceIn(0, 7)
        return sectors[idx]
    }

    /**
     * Formats bearing strictly into 0.00°–359.99° (never 360.00°).
     */
    fun formatBearingDegrees(bearingDegrees: Double): String {
        if (!bearingDegrees.isFinite()) return "0.00°"
        val normalized = ((bearingDegrees % 360.0) + 360.0) % 360.0
        val hundredths = (normalized * 100.0).roundToLong() % 36000L
        val safeVal = hundredths / 100.0
        return String.format(Locale.US, "%.2f°", safeVal)
    }
}
