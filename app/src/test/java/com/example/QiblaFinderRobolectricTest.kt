package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.location.QiblaCalculator
import com.example.data.location.QiblaGoogleMapsHelper
import com.example.data.location.QiblaLocationErrorReason
import com.example.data.location.QiblaLocationFix
import com.example.data.location.QiblaLocationPrecision
import com.example.data.location.QiblaLocationProvider
import com.example.data.location.QiblaLocationState
import com.example.data.model.AppLanguage
import com.example.ui.screens.QiblaScreen
import com.example.ui.theme.NooreHidayatTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class QiblaFinderRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        QiblaLocationProvider.testFetcherOverride = null
        setNetworkConnected(true)
    }

    @After
    fun tearDown() {
        QiblaLocationProvider.testFetcherOverride = null
    }

    private fun setNetworkConnected(connected: Boolean) {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val shadowCm = Shadows.shadowOf(cm)
        if (connected) {
            val activeNetwork = cm.activeNetwork
            if (activeNetwork != null) {
                val caps = ShadowNetworkCapabilities.newInstance()
                Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                shadowCm.setNetworkCapabilities(activeNetwork, caps)
            }
        } else {
            shadowCm.setDefaultNetworkActive(false)
            cm.activeNetwork?.let { net ->
                val emptyCaps = ShadowNetworkCapabilities.newInstance()
                shadowCm.setNetworkCapabilities(net, emptyCaps)
            }
        }
    }

    private fun registerActivityForIntent(packageName: String, className: String, filter: IntentFilter) {
        val shadowPm = Shadows.shadowOf(appContext.packageManager)
        val resolveInfo = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                this.packageName = packageName
                this.name = className
            }
        }
        val component = android.content.ComponentName(packageName, className)
        shadowPm.addActivityIfNotPresent(component)
        shadowPm.addIntentFilterForActivity(component, filter)
        shadowPm.addResolveInfoForIntent(
            Intent(Intent.ACTION_VIEW, android.net.Uri.parse(QiblaGoogleMapsHelper.buildKaabaLocationUrl())).apply {
                if (packageName == QiblaGoogleMapsHelper.GOOGLE_MAPS_PACKAGE) {
                    setPackage(packageName)
                }
            },
            resolveInfo
        )
    }

    @Test
    fun permissionDenied_showsPermissionCardAndNeverShowsFakeBearing() {
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        Shadows.shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true)
        // Permissions are not granted by default in Robolectric

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_permission_card").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_allow_permission_btn").assertIsDisplayed()
        composeRule.onAllNodesWithTag("qibla_result_card").assertCountEquals(0)
        composeRule.onAllNodesWithTag("qibla_bearing_value").assertCountEquals(0)
    }

    @Test
    fun gpsDisabled_showsGpsErrorStateAndNeverShowsHardcodedCity() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        Shadows.shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, false)
        Shadows.shadowOf(lm).setProviderEnabled(LocationManager.NETWORK_PROVIDER, false)

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_gps_off_card").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_enable_gps_btn").assertIsDisplayed()
        composeRule.onAllNodesWithTag("qibla_result_card").assertCountEquals(0)
    }

    @Test
    fun preciseLocationGranted_displaysCalculatedBearingStaticDiagramAndGuidance() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val fix = QiblaLocationFix(
            latitude = 51.5074,
            longitude = -0.1278,
            accuracyMeters = 12f,
            precision = QiblaLocationPrecision.PRECISE,
            placeLabel = "London, United Kingdom"
        )
        val calc = QiblaCalculator.calculate(fix.latitude, fix.longitude)!!
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.Ready(fix, calc) }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_location_status_card").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_location_precision_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_coordinates_text").assertTextContains("51.50740°, -0.12780°")
        composeRule.onAllNodesWithTag("qibla_poor_accuracy_warning").assertCountEquals(0)

        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("118.99°")
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("SE")
        composeRule.onNodeWithTag("qibla_static_direction_diagram").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_cardinal_n").assertExists()
        composeRule.onNodeWithTag("qibla_cardinal_e").assertExists()
        composeRule.onNodeWithTag("qibla_cardinal_s").assertExists()
        composeRule.onNodeWithTag("qibla_cardinal_w").assertExists()
        composeRule.onNodeWithTag("qibla_explanation_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_static_north_guidance").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_open_google_maps_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_open_google_maps_route_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_road_route_disclaimer").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun approximateLocation_showsApproximateBadgeAndNotice() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)

        val fix = QiblaLocationFix(
            latitude = 40.7128,
            longitude = -74.0060,
            accuracyMeters = 80f,
            precision = QiblaLocationPrecision.APPROXIMATE,
            placeLabel = "New York, United States"
        )
        val calc = QiblaCalculator.calculate(fix.latitude, fix.longitude)!!
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.Ready(fix, calc) }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_approximate_notice").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("58.48°")
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("NE")
    }

    @Test
    fun poorLocationAccuracy_showsAccuracyWarningBanner() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val fix = QiblaLocationFix(
            latitude = 35.6762,
            longitude = 139.6503,
            accuracyMeters = 350f,
            precision = QiblaLocationPrecision.APPROXIMATE,
            placeLabel = "Tokyo, Japan"
        )
        val calc = QiblaCalculator.calculate(fix.latitude, fix.longitude)!!
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.Ready(fix, calc) }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_poor_accuracy_warning").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("293.02°")
    }

    @Test
    fun locationTimeout_showsErrorCardWithRetryAndNoFakeResult() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        QiblaLocationProvider.testFetcherOverride = {
            QiblaLocationState.Error(QiblaLocationErrorReason.TIMEOUT)
        }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_error_card").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_retry_btn").assertIsDisplayed()
        composeRule.onAllNodesWithTag("qibla_result_card").assertCountEquals(0)
    }

    @Test
    fun offlineMode_showsOfflineNoticeWhileLocalGpsBearingStillWorks() {
        setNetworkConnected(false)
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val fix = QiblaLocationFix(
            latitude = -33.8688,
            longitude = 151.2093,
            accuracyMeters = 20f,
            precision = QiblaLocationPrecision.PRECISE,
            placeLabel = null
        )
        val calc = QiblaCalculator.calculate(fix.latitude, fix.longitude)!!
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.Ready(fix, calc) }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_offline_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("277.50°")
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("W")
    }

    @Test
    fun refreshLocation_updatesBearingAcrossMultipleGeographicLocations() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val locations = listOf(
            QiblaLocationFix(40.7128, -74.0060, 15f, QiblaLocationPrecision.PRECISE, "New York"),
            QiblaLocationFix(35.6762, 139.6503, 18f, QiblaLocationPrecision.PRECISE, "Tokyo")
        )
        val callIndex = AtomicInteger(0)
        QiblaLocationProvider.testFetcherOverride = {
            val fix = locations[callIndex.getAndIncrement().coerceAtMost(locations.lastIndex)]
            QiblaLocationState.Ready(fix, QiblaCalculator.calculate(fix.latitude, fix.longitude)!!)
        }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("58.48°")
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("NE")

        // Tap Refresh Location -> switches to Tokyo -> bearing updates to 293.02° NW
        composeRule.onNodeWithTag("qibla_refresh_location_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("293.02°")
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("NW")
    }

    @Test
    fun googleMapsLaunch_prefersGoogleMapsAppWhenInstalled_andFallsBackToBrowserWhenMissing() {
        val httpsFilter = IntentFilter(Intent.ACTION_VIEW).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            addCategory(Intent.CATEGORY_BROWSABLE)
            addDataScheme("https")
        }

        // Case 1: Only a web browser is installed (Google Maps NOT installed)
        registerActivityForIntent("com.android.chrome", "com.google.android.apps.chrome.Main", httpsFilter)

        val browserResult = QiblaGoogleMapsHelper.openKaabaInGoogleMaps(appContext)
        assertEquals(QiblaGoogleMapsHelper.MapsLaunchResult.OPENED_IN_BROWSER, browserResult)
        val launchedBrowserIntent = Shadows.shadowOf(appContext).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, launchedBrowserIntent.action)
        assertEquals(QiblaGoogleMapsHelper.buildKaabaLocationUrl(), launchedBrowserIntent.dataString)
        assertNull("Fallback browser intent should not pin Google Maps package", launchedBrowserIntent.`package`)

        // Case 2: Google Maps IS installed -> preferred over browser
        registerActivityForIntent(
            QiblaGoogleMapsHelper.GOOGLE_MAPS_PACKAGE,
            "com.google.android.maps.MapsActivity",
            httpsFilter
        )

        val mapsResult = QiblaGoogleMapsHelper.openKaabaInGoogleMaps(appContext)
        assertEquals(QiblaGoogleMapsHelper.MapsLaunchResult.OPENED_IN_GOOGLE_MAPS, mapsResult)
        val launchedMapsIntent = Shadows.shadowOf(appContext).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, launchedMapsIntent.action)
        assertEquals(QiblaGoogleMapsHelper.GOOGLE_MAPS_PACKAGE, launchedMapsIntent.`package`)
        assertEquals(QiblaGoogleMapsHelper.buildKaabaLocationUrl(), launchedMapsIntent.dataString)
    }

    @Test
    fun qiblaLocationProvider_rejectsUninitializedZeroLocationStub() {
        val zeroStub = Location("gps").apply {
            latitude = 0.0
            longitude = 0.0
            time = 0L
        }
        assertEquals(false, QiblaLocationProvider.isUsableLocation(zeroStub))

        val validRealFix = Location("gps").apply {
            latitude = 31.5204
            longitude = 74.3587
            accuracy = 14f
            time = System.currentTimeMillis()
        }
        assertTrue(QiblaLocationProvider.isUsableLocation(validRealFix))
    }

    @Test
    fun urduLocalization_rendersLocalizedHeaderAndStaticGuidance() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val fix = QiblaLocationFix(24.8607, 67.0011, 16f, QiblaLocationPrecision.PRECISE)
        val calc = QiblaCalculator.calculate(fix.latitude, fix.longitude)!!
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.Ready(fix, calc) }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.URDU, onBack = {}, embeddedMode = true)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("قبلہ تلاش کریں").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("267.64°")
        composeRule.onNodeWithTag("qibla_open_google_maps_btn").performScrollTo().assertIsDisplayed()
    }
}
