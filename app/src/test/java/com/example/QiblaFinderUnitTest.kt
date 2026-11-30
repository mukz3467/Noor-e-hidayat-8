package com.example

import com.example.data.location.QiblaCalculator
import com.example.data.location.QiblaGoogleMapsHelper
import com.example.data.model.AppLanguage
import com.example.data.repository.PrayerCalculator
import com.example.ui.screens.QiblaStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class QiblaFinderUnitTest {

    @Test
    fun kaabaCoordinates_matchVerifiedValuesAcrossApp() {
        assertEquals(21.422487, QiblaCalculator.KAABA_LATITUDE, 1e-9)
        assertEquals(39.826206, QiblaCalculator.KAABA_LONGITUDE, 1e-9)
        assertEquals(21.422487, PrayerCalculator.KAABA_LAT, 1e-9)
        assertEquals(39.826206, PrayerCalculator.KAABA_LON, 1e-9)
    }

    @Test
    fun sphericalGreatCircleBearing_allFourQuadrantsAndKnownCities_independentlyVerified() {
        // Quadrant 1 (NE): New York (40.7128, -74.0060) -> ~58.48°
        val newYork = QiblaCalculator.calculate(40.7128, -74.0060)!!
        assertEquals(58.48, newYork.bearingDegrees, 0.15)
        assertEquals("NE", newYork.cardinalSector)

        // Quadrant 1 (N/NE): Cape Town (-33.9249, 18.4241) -> ~23.16°
        val capeTown = QiblaCalculator.calculate(-33.9249, 18.4241)!!
        assertEquals(23.16, capeTown.bearingDegrees, 0.15)
        assertEquals("NE", capeTown.cardinalSector)

        // Quadrant 1/2 (E): Buenos Aires (-34.6037, -58.3816) -> ~76.19°
        val buenosAires = QiblaCalculator.calculate(-34.6037, -58.3816)!!
        assertEquals(76.19, buenosAires.bearingDegrees, 0.15)
        assertEquals("E", buenosAires.cardinalSector)

        // Quadrant 2 (SE): London (51.5074, -0.1278) -> ~118.99°
        val london = QiblaCalculator.calculate(51.5074, -0.1278)!!
        assertEquals(118.99, london.bearingDegrees, 0.15)
        assertEquals("SE", london.cardinalSector)

        // Quadrant 3 (SW/W): Islamabad (33.6844, 73.0479) -> ~255.87°
        val islamabad = QiblaCalculator.calculate(33.6844, 73.0479)!!
        assertEquals(255.87, islamabad.bearingDegrees, 0.15)
        assertEquals("W", islamabad.cardinalSector)

        // Quadrant 3 (W): Karachi (24.8607, 67.0011) -> ~267.64°
        val karachi = QiblaCalculator.calculate(24.8607, 67.0011)!!
        assertEquals(267.64, karachi.bearingDegrees, 0.15)
        assertEquals("W", karachi.cardinalSector)

        // Quadrant 4 (W/NW): Sydney (-33.8688, 151.2093) -> ~277.50°
        val sydney = QiblaCalculator.calculate(-33.8688, 151.2093)!!
        assertEquals(277.50, sydney.bearingDegrees, 0.15)
        assertEquals("W", sydney.cardinalSector)

        // Quadrant 4 (NW): Tokyo (35.6762, 139.6503) -> ~293.02°
        val tokyo = QiblaCalculator.calculate(35.6762, 139.6503)!!
        assertEquals(293.02, tokyo.bearingDegrees, 0.15)
        assertEquals("NW", tokyo.cardinalSector)

        // Due North of Kaaba -> Bearing Due South (180.0°)
        val dueNorth = QiblaCalculator.calculate(31.422487, QiblaCalculator.KAABA_LONGITUDE)!!
        assertEquals(180.0, dueNorth.bearingDegrees, 0.01)
        assertEquals("S", dueNorth.cardinalSector)

        // Due South of Kaaba -> Bearing Due North (0.0°)
        val dueSouth = QiblaCalculator.calculate(11.422487, QiblaCalculator.KAABA_LONGITUDE)!!
        assertEquals(0.0, dueSouth.bearingDegrees, 0.01)
        assertEquals("N", dueSouth.cardinalSector)

        // All bearings strictly normalized into [0.0, 360.0)
        listOf(newYork, capeTown, buenosAires, london, islamabad, karachi, sydney, tokyo, dueNorth, dueSouth)
            .forEach { calc ->
                assertTrue("Bearing ${calc.bearingDegrees} must be >= 0.0", calc.bearingDegrees >= 0.0)
                assertTrue("Bearing ${calc.bearingDegrees} must be < 360.0", calc.bearingDegrees < 360.0)
                assertNotEquals("360.00°", calc.formattedBearing())
            }
    }

    @Test
    fun bearingChangesCorrectlyWhenLocationChanges() {
        val b1 = QiblaCalculator.calculateQiblaBearing(40.7128, -74.0060)!! // New York ~58.48°
        val b2 = QiblaCalculator.calculateQiblaBearing(51.5074, -0.1278)!!  // London ~118.99°
        val b3 = QiblaCalculator.calculateQiblaBearing(35.6762, 139.6503)!! // Tokyo ~293.02°
        val b4 = QiblaCalculator.calculateQiblaBearing(-33.8688, 151.2093)!! // Sydney ~277.50°

        assertTrue(abs(b1 - b2) > 50.0)
        assertTrue(abs(b2 - b3) > 150.0)
        assertTrue(abs(b3 - b4) > 10.0)
    }

    @Test
    fun invalidAndBoundaryCoordinates_handledSafelyWithoutFabrication() {
        assertNull(QiblaCalculator.calculateQiblaBearing(Double.NaN, 39.8))
        assertNull(QiblaCalculator.calculateQiblaBearing(21.4, Double.POSITIVE_INFINITY))
        assertNull(QiblaCalculator.calculateQiblaBearing(91.0, 0.0))
        assertNull(QiblaCalculator.calculateQiblaBearing(-90.5, 0.0))
        assertNull(QiblaCalculator.calculateQiblaBearing(0.0, 180.5))
        assertNull(QiblaCalculator.calculateQiblaBearing(0.0, -180.5))
        assertNull(QiblaCalculator.calculate(Double.NaN, Double.NaN))

        // Poles
        assertEquals(180.0, QiblaCalculator.calculateQiblaBearing(90.0, 0.0)!!, 0.001)
        assertEquals(0.0, QiblaCalculator.calculateQiblaBearing(-90.0, 0.0)!!, 0.001)

        // Exact Kaaba
        val atKaaba = QiblaCalculator.calculate(QiblaCalculator.KAABA_LATITUDE, QiblaCalculator.KAABA_LONGITUDE)!!
        assertEquals(0.0, atKaaba.bearingDegrees, 0.001)
        assertTrue(atKaaba.isAtKaaba)

        // Antimeridian continuity: 179.9°E and 179.9°W are 0.2° apart
        val eastSide = QiblaCalculator.calculateQiblaBearing(10.0, 179.9)!!
        val westSide = QiblaCalculator.calculateQiblaBearing(10.0, -179.9)!!
        val diff = abs(eastSide - westSide).let { if (it > 180.0) 360.0 - it else it }
        assertTrue("Antimeridian bearing jump too large: $diff", diff < 1.0)

        // Formatting wraps 359.999 to 0.00° cleanly (never 360.00°)
        assertEquals("0.00°", QiblaCalculator.formatBearingDegrees(359.999))
        assertEquals("359.99°", QiblaCalculator.formatBearingDegrees(359.99))
        assertEquals("0.00°", QiblaCalculator.formatBearingDegrees(360.0))
    }

    @Test
    fun distanceToKaaba_andAccuracyClassification_areAccurate() {
        assertEquals(0.0, QiblaCalculator.calculateDistanceToKaabaKm(21.422487, 39.826206)!!, 0.01)
        assertEquals(4785.0, QiblaCalculator.calculateDistanceToKaabaKm(51.5074, -0.1278)!!, 40.0)
        assertEquals(10315.0, QiblaCalculator.calculateDistanceToKaabaKm(40.7128, -74.0060)!!, 50.0)

        assertFalse(QiblaCalculator.isPoorAccuracy(null))
        assertFalse(QiblaCalculator.isPoorAccuracy(15f))
        assertFalse(QiblaCalculator.isPoorAccuracy(100f))
        assertTrue(QiblaCalculator.isPoorAccuracy(101f))
        assertTrue(QiblaCalculator.isPoorAccuracy(500f))
    }

    @Test
    fun officialGoogleMapsUrls_containVerifiedKaabaCoordsAndNoApiKeys() {
        val kaabaUrl = QiblaGoogleMapsHelper.buildKaabaLocationUrl()
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=21.422487,39.826206",
            kaabaUrl
        )
        assertFalse(kaabaUrl.contains("key="))

        val dirUrl = QiblaGoogleMapsHelper.buildRoadDirectionsToKaabaUrl(51.5074, -0.1278)
        assertNotNull(dirUrl)
        assertEquals(
            "https://www.google.com/maps/dir/?api=1&origin=51.507400,-0.127800&destination=21.422487,39.826206",
            dirUrl
        )
        assertNull(QiblaGoogleMapsHelper.buildRoadDirectionsToKaabaUrl(999.0, 0.0))
    }

    @Test
    fun qiblaLocalization_supportsEnglishUrduArabicAndHindi() {
        AppLanguage.entries.forEach { lang ->
            assertTrue(QiblaStrings.headerTitle(lang).isNotBlank())
            assertTrue(QiblaStrings.calculationExplanation(lang).isNotBlank())
            assertTrue(QiblaStrings.staticNorthGuidance(lang).isNotBlank())
            assertTrue(QiblaStrings.viewKaabaOnGoogleMaps(lang).isNotBlank())
            assertTrue(QiblaStrings.roadRouteDisclaimer(lang).isNotBlank())
        }
        assertEquals("Qibla Finder", QiblaStrings.headerTitle(AppLanguage.ENGLISH))
        assertEquals("قبلہ تلاش کریں", QiblaStrings.headerTitle(AppLanguage.URDU))
        assertEquals("تحديد القبلة", QiblaStrings.headerTitle(AppLanguage.ARABIC))
    }
}
