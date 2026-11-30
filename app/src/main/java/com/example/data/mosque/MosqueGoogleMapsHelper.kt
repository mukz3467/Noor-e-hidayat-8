package com.example.data.mosque

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale

/**
 * Free, zero-API-key Google Maps URL builder and strict in-app WebView URL validator
 * for Mosque Finder.
 *
 * Uses official Google Maps Web Search URLs loaded directly INSIDE the app's WebView:
 *   https://www.google.com/maps/search/?api=1&query=mosques%20near%20LATITUDE,LONGITUDE
 *
 * Safeguards:
 * - Zero API keys, zero paid APIs, zero hardcoded city fallbacks.
 * - Strict HTTPS Google host allowlist keeps navigation inside the app and blocks
 *   unsafe schemes (javascript:, file:, data:, intent:) or external app hijacking.
 */
object MosqueGoogleMapsHelper {

    /**
     * Optional test hook allowing deterministic offline/online checks in Robolectric tests.
     * Always null in production.
     */
    @Volatile
    internal var testInternetOverride: Boolean? = null

    private val MOSQUE_KEYWORDS = listOf(
        "mosque", "mosques", "masjid", "masajid", "musalla", "jami", "jamia",
        "eidgah", "imambargah", "مسجد", "جامع", "مस्जिद"
    )

    private val GENERIC_SINGLE_MOSQUE_WORDS = setOf(
        "mosque", "mosques", "masjid", "masajid", "مسجد", "مساجد", "مस्जिद", "मस्जिद"
    )

    fun isValidCoordinates(latitude: Double, longitude: Double): Boolean {
        return latitude.isFinite() &&
            longitude.isFinite() &&
            latitude in -90.0..90.0 &&
            longitude in -180.0..180.0
    }

    /**
     * Builds the official Google Maps search URL for nearby mosques around actual GPS coordinates.
     * Example:
     *   https://www.google.com/maps/search/?api=1&query=mosques%20near%2031.450400,73.135000
     */
    fun buildNearbyMosquesUrl(latitude: Double, longitude: Double): String? {
        if (!isValidCoordinates(latitude, longitude)) return null
        val latStr = String.format(Locale.US, "%.6f", latitude)
        val lonStr = String.format(Locale.US, "%.6f", longitude)
        val encodedQuery = encodeGoogleMapsQuery("mosques near $latStr,$lonStr")
        return "https://www.google.com/maps/search/?api=1&query=$encodedQuery"
    }

    /**
     * Builds an official Google Maps search URL for a specific mosque term near user coordinates
     * (e.g., "Jami Masjid near LAT,LON").
     */
    fun buildTermNearCoordinatesUrl(
        term: String,
        latitude: Double?,
        longitude: Double?
    ): String {
        val cleanTerm = sanitizeSearchInput(term).ifBlank { "mosques" }
        if (latitude != null && longitude != null && isValidCoordinates(latitude, longitude)) {
            val latStr = String.format(Locale.US, "%.6f", latitude)
            val lonStr = String.format(Locale.US, "%.6f", longitude)
            val encoded = encodeGoogleMapsQuery("$cleanTerm near $latStr,$lonStr")
            return "https://www.google.com/maps/search/?api=1&query=$encoded"
        }
        val encoded = encodeGoogleMapsQuery(cleanTerm)
        return "https://www.google.com/maps/search/?api=1&query=$encoded"
    }

    /**
     * Builds an official Google Maps search URL from the user's in-app search bar input.
     *
     * - Blank input -> nearby mosques around real GPS if available, else general mosques search.
     * - Generic word like "mosque" / "masjid" -> nearby mosques around real GPS if available.
     * - Specific mosque name (contains mosque/masjid/jami/etc.) -> exact query on Google Maps.
     * - Area/city/neighborhood (e.g., "Gulberg Lahore") -> "mosques near Gulberg Lahore".
     */
    fun buildSearchMosquesUrl(
        rawQuery: String,
        latitude: Double? = null,
        longitude: Double? = null
    ): String {
        val cleaned = sanitizeSearchInput(rawQuery)
        if (cleaned.isBlank()) {
            return if (latitude != null && longitude != null && isValidCoordinates(latitude, longitude)) {
                buildNearbyMosquesUrl(latitude, longitude) ?: buildGeneralMosquesUrl()
            } else {
                buildGeneralMosquesUrl()
            }
        }

        val lower = cleaned.lowercase(Locale.ROOT)
        if (lower in GENERIC_SINGLE_MOSQUE_WORDS) {
            return if (latitude != null && longitude != null && isValidCoordinates(latitude, longitude)) {
                buildNearbyMosquesUrl(latitude, longitude) ?: buildGeneralMosquesUrl()
            } else {
                buildGeneralMosquesUrl()
            }
        }

        val alreadyMentionsMosque = MOSQUE_KEYWORDS.any { keyword -> lower.contains(keyword) }
        val finalQuery = if (alreadyMentionsMosque) {
            cleaned
        } else {
            "mosques near $cleaned"
        }

        val encoded = encodeGoogleMapsQuery(finalQuery)
        return "https://www.google.com/maps/search/?api=1&query=$encoded"
    }

    /**
     * General mosques search URL with zero hardcoded cities.
     */
    fun buildGeneralMosquesUrl(): String {
        return "https://www.google.com/maps/search/?api=1&query=mosques"
    }

    internal fun sanitizeSearchInput(raw: String): String {
        return raw.replace(Regex("[\\r\\n\\t]+"), " ")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
            .take(120)
    }

    internal fun encodeGoogleMapsQuery(query: String): String {
        return URLEncoder.encode(query, Charsets.UTF_8.name())
            .replace("+", "%20")
            .replace("%2C", ",")
    }

    /**
     * Strict HTTPS allowlist for in-app Google Maps WebView navigation.
     * Prevents leaving Google Maps for untrusted origins or unsafe schemes.
     */
    fun isAllowedInAppGoogleMapsUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
        if (scheme != "https") return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        return isGoogleMapsRelatedHost(host)
    }

    internal fun isGoogleMapsRelatedHost(host: String): Boolean {
        if (host == "google.com" || host == "www.google.com" || host == "maps.google.com") return true
        if (host == "consent.google.com" || host == "accounts.google.com") return true
        if (host == "maps.app.goo.gl" || host == "goo.gl") return true
        // Regional Google domains that Google Maps redirects to (e.g. www.google.com.pk, www.google.co.uk)
        val regionalGoogle = Regex("^(www\\.|maps\\.|consent\\.)?google\\.(com?\\.[a-z]{2}|[a-z]{2,3})$")
        return regionalGoogle.matches(host)
    }

    /**
     * When Google Maps web attempts an `intent://...` redirect to open an external app,
     * extracts `S.browser_fallback_url` ONLY if it resolves to an allowlisted HTTPS Google Maps URL
     * so navigation remains strictly inside the in-app WebView.
     */
    fun extractSafeFallbackUrlFromIntentUri(intentUrl: String?): String? {
        if (intentUrl.isNullOrBlank()) return null
        if (!intentUrl.startsWith("intent://", ignoreCase = true)) return null
        val match = Regex("S\\.browser_fallback_url=([^;]+)").find(intentUrl) ?: return null
        val decoded = runCatching {
            URLDecoder.decode(match.groupValues[1], Charsets.UTF_8.name())
        }.getOrNull() ?: return null
        return decoded.takeIf { isAllowedInAppGoogleMapsUrl(it) }
    }

    fun isInternetAvailable(context: Context): Boolean {
        testInternetOverride?.let { return it }
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        return runCatching {
            val network = cm.activeNetwork ?: return@runCatching false
            val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }

    fun openLocationSettings(context: Context): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppSettings(context: Context): Boolean {
        return runCatching {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            ).apply {
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
