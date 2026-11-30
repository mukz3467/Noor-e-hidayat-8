package com.example.data.location

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import java.util.Locale

/**
 * Official Google Maps URL builder and intent launcher for Qibla Finder.
 * Requires no API key, no Google Maps SDK, and no paid billing account.
 */
object QiblaGoogleMapsHelper {

    const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps"

    enum class MapsLaunchResult {
        OPENED_IN_GOOGLE_MAPS,
        OPENED_IN_BROWSER,
        NO_HANDLER_AVAILABLE
    }

    /**
     * Official Google Maps search URL centered directly on the Holy Kaaba / Masjid al-Haram.
     */
    fun buildKaabaLocationUrl(): String {
        return "https://www.google.com/maps/search/?api=1&query=${QiblaCalculator.KAABA_LATITUDE},${QiblaCalculator.KAABA_LONGITUDE}"
    }

    /**
     * Official Google Maps directions URL from the user's current coordinates to the Kaaba.
     * NOTE: For travel/road/walking routes only — NOT the great-circle Qibla bearing.
     */
    fun buildRoadDirectionsToKaabaUrl(originLat: Double, originLon: Double): String? {
        if (!QiblaCalculator.isValidCoordinates(originLat, originLon)) return null
        val origin = String.format(Locale.US, "%.6f,%.6f", originLat, originLon)
        return "https://www.google.com/maps/dir/?api=1&origin=$origin&destination=${QiblaCalculator.KAABA_LATITUDE},${QiblaCalculator.KAABA_LONGITUDE}"
    }

    fun buildGoogleMapsAppIntent(url: String): Intent {
        return Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            setPackage(GOOGLE_MAPS_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildBrowserFallbackIntent(url: String): Intent {
        return Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    /**
     * Opens an official Google Maps URL preferring the Google Maps app when installed,
     * and gracefully falling back to a supported web browser if Google Maps is not installed.
     */
    fun openUrlPreferringGoogleMaps(context: Context, url: String): MapsLaunchResult {
        val pm = context.packageManager
        val mapsIntent = buildGoogleMapsAppIntent(url)
        if (mapsIntent.resolveActivity(pm) != null) {
            return runCatching {
                context.startActivity(mapsIntent)
                MapsLaunchResult.OPENED_IN_GOOGLE_MAPS
            }.getOrElse {
                launchBrowserFallback(context, url)
            }
        }
        return launchBrowserFallback(context, url)
    }

    private fun launchBrowserFallback(context: Context, url: String): MapsLaunchResult {
        val browserIntent = buildBrowserFallbackIntent(url)
        if (browserIntent.resolveActivity(context.packageManager) != null) {
            return runCatching {
                context.startActivity(browserIntent)
                MapsLaunchResult.OPENED_IN_BROWSER
            }.getOrDefault(MapsLaunchResult.NO_HANDLER_AVAILABLE)
        }
        return MapsLaunchResult.NO_HANDLER_AVAILABLE
    }

    fun openKaabaInGoogleMaps(context: Context): MapsLaunchResult {
        return openUrlPreferringGoogleMaps(context, buildKaabaLocationUrl())
    }

    fun openRoadDirectionsToKaaba(
        context: Context,
        originLat: Double,
        originLon: Double
    ): MapsLaunchResult {
        val url = buildRoadDirectionsToKaabaUrl(originLat, originLon)
            ?: return MapsLaunchResult.NO_HANDLER_AVAILABLE
        return openUrlPreferringGoogleMaps(context, url)
    }

    fun isInternetAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        return runCatching {
            val activeNetwork = cm.activeNetwork ?: return false
            val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }
}
