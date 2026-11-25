package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettingsState
import com.example.data.model.AppTheme
import com.example.data.repository.UserPreferencesRepository
import com.example.ui.components.AppDirectionProvider
import com.example.ui.components.MutedHeaderVideoConfig
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.NooreHidayatTheme
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeScreenRedesignTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        appContext.getSharedPreferences(UserPreferencesRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun homeScreen_preservesHeaderWithoutSettingsButton_preservesPrayerCard_andRendersExact8BoxesInOrder() {
        val clicked = mutableListOf<String>()

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                AppDirectionProvider(language = AppLanguage.ENGLISH) {
                    HomeScreen(
                        language = AppLanguage.ENGLISH,
                        onNavigateToQuran = { clicked.add("quran") },
                        onNavigateToLive = { clicked.add("live") },
                        onNavigateToLectures = { clicked.add("lectures") },
                        onNavigateToLearning = { clicked.add("learning") },
                        onNavigateToMoreHub = { clicked.add("more") },
                        onNavigateToPrayerTimes = { clicked.add("prayer_times") },
                        onNavigateToSettings = { clicked.add("settings") },
                        onNavigateToHuqooqAcademy = { clicked.add("huqooq_academy") },
                        onNavigateToBusinessAcademy = { clicked.add("business_course") }
                    )
                }
            }
        }

        // 1. Header displays edited looping Harameyn video with Kaaba fallback poster & Settings shortcut removed
        composeRule.onNodeWithTag("home_header").assertIsDisplayed()
        composeRule.onNodeWithTag("home_header_image").assertIsDisplayed()
        composeRule.onNodeWithTag("home_header_video").assertIsDisplayed()
        composeRule.onAllNodesWithTag("home_settings_button").assertCountEquals(0)

        // 2. Prayer Times card preserved and positioned between Header and 8-box Grid
        composeRule.onNodeWithTag("home_prayer_card").assertIsDisplayed()
        val headerBounds = composeRule.onNodeWithTag("home_header").getUnclippedBoundsInRoot()
        val prayerBounds = composeRule.onNodeWithTag("home_prayer_card").getUnclippedBoundsInRoot()
        val quranBounds = composeRule.onNodeWithTag("main_option_quran").getUnclippedBoundsInRoot()
        assertTrue(prayerBounds.top >= headerBounds.bottom)
        assertTrue(quranBounds.top > prayerBounds.bottom)

        composeRule.onNodeWithTag("home_prayer_card").performClick()
        assertEquals(listOf("prayer_times"), clicked)

        // 3. Exact 8 boxes in 2-column x 4-row grid
        val expectedOrder = listOf(
            "main_option_quran" to "quran",
            "main_option_live" to "live",
            "main_option_lectures" to "lectures",
            "main_option_learning" to "learning",
            "main_option_business_course" to "business_course",
            "main_option_huqooq_academy" to "huqooq_academy",
            "more_options_card" to "more",
            "main_option_settings" to "settings"
        )

        expectedOrder.forEach { (tag, dest) ->
            composeRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()
            assertEquals(dest, clicked.last())
        }

        // Verify 2-column row geometry in LTR
        val r1Left = composeRule.onNodeWithTag("main_option_quran").getUnclippedBoundsInRoot()
        val r1Right = composeRule.onNodeWithTag("main_option_live").getUnclippedBoundsInRoot()
        val r2Left = composeRule.onNodeWithTag("main_option_lectures").getUnclippedBoundsInRoot()
        val r2Right = composeRule.onNodeWithTag("main_option_learning").getUnclippedBoundsInRoot()
        val r3Left = composeRule.onNodeWithTag("main_option_business_course").getUnclippedBoundsInRoot()
        val r3Right = composeRule.onNodeWithTag("main_option_huqooq_academy").getUnclippedBoundsInRoot()
        val r4Left = composeRule.onNodeWithTag("more_options_card").getUnclippedBoundsInRoot()
        val r4Right = composeRule.onNodeWithTag("main_option_settings").getUnclippedBoundsInRoot()

        assertTrue(r1Left.left < r1Right.left)
        assertTrue(r2Left.left < r2Right.left)
        assertTrue(r3Left.left < r3Right.left)
        assertTrue(r4Left.left < r4Right.left)
        assertTrue(r1Left.bottom <= r2Left.top)
        assertTrue(r2Left.bottom <= r3Left.top)
        assertTrue(r3Left.bottom <= r4Left.top)
    }

    @Test
    fun homeScreen_respectsShowHomePrayerCardToggle() {
        var showPrayer by mutableStateOf(true)

        composeRule.setContent {
            NooreHidayatTheme(settings = AppSettingsState(showHomePrayerCard = showPrayer)) {
                HomeScreen(
                    language = AppLanguage.ENGLISH,
                    onNavigateToQuran = {},
                    onNavigateToLive = {},
                    onNavigateToLectures = {},
                    onNavigateToLearning = {},
                    onNavigateToMoreHub = {},
                    onNavigateToPrayerTimes = {},
                    onNavigateToSettings = {}
                )
            }
        }

        composeRule.onAllNodesWithTag("home_prayer_card").assertCountEquals(1)
        showPrayer = false
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("home_prayer_card").assertCountEquals(0)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h560dp")
    fun homeScreen_supportsUrduArabicHindiEnglishAndRtlLayoutOnSmallScreens() {
        var activeLanguage by mutableStateOf(AppLanguage.URDU)

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                AppDirectionProvider(language = activeLanguage) {
                    HomeScreen(
                        language = activeLanguage,
                        onNavigateToQuran = {},
                        onNavigateToLive = {},
                        onNavigateToLectures = {},
                        onNavigateToLearning = {},
                        onNavigateToMoreHub = {},
                        onNavigateToPrayerTimes = {},
                        onNavigateToSettings = {}
                    )
                }
            }
        }

        // Urdu (RTL): first column box is placed to the RIGHT of second column box
        composeRule.onNodeWithTag("main_option_quran").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("اسلامی کاروبار").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("مزید").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ترتیبات").performScrollTo().assertIsDisplayed()

        val urFirst = composeRule.onNodeWithTag("main_option_quran").getUnclippedBoundsInRoot()
        val urSecond = composeRule.onNodeWithTag("main_option_live").getUnclippedBoundsInRoot()
        assertTrue("Expected RTL ordering in Urdu", urFirst.left > urSecond.left)

        // Arabic (RTL)
        activeLanguage = AppLanguage.ARABIC
        composeRule.waitForIdle()
        composeRule.onNodeWithText("التجارة الإسلامية").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("المزيد").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("الإعدادات").performScrollTo().assertIsDisplayed()
        val arFirst = composeRule.onNodeWithTag("main_option_quran").getUnclippedBoundsInRoot()
        val arSecond = composeRule.onNodeWithTag("main_option_live").getUnclippedBoundsInRoot()
        assertTrue("Expected RTL ordering in Arabic", arFirst.left > arSecond.left)

        // Hindi (LTR)
        activeLanguage = AppLanguage.HINDI
        composeRule.waitForIdle()
        composeRule.onNodeWithText("इस्लामी व्यापार").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("अधिक").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("सेटिंग्स").performScrollTo().assertIsDisplayed()
        val hiFirst = composeRule.onNodeWithTag("main_option_quran").getUnclippedBoundsInRoot()
        val hiSecond = composeRule.onNodeWithTag("main_option_live").getUnclippedBoundsInRoot()
        assertTrue("Expected LTR ordering in Hindi", hiFirst.left < hiSecond.left)

        // English (LTR)
        activeLanguage = AppLanguage.ENGLISH
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Islami Business Course").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("More").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Settings").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun moreHub_preservesAllExistingFeatures() {
        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MoreHubScreen(
                    language = AppLanguage.ENGLISH,
                    onBack = {},
                    onNavigate = {}
                )
            }
        }

        val expectedTags = listOf(
            "hub_item_hadith",
            "hub_item_duas",
            "hub_item_tasbeeh",
            "hub_item_prayer",
            "hub_item_qibla",
            "hub_item_zakat",
            "hub_item_calendar",
            "hub_item_podcasts",
            "hub_item_bookmarks",
            "hub_item_ramadan",
            "hub_item_asma",
            "hub_item_hajj_umrah",
            "hub_item_mosque_finder",
            "hub_item_seerah",
            "hub_item_missed_salah",
            "hub_item_stories_prophets",
            "hub_item_shifa_ruqyah"
        )
        expectedTags.forEach { tag ->
            composeRule.onNodeWithTag("more_hub_grid").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertIsDisplayed()
        }
        composeRule.onAllNodesWithTag("hub_item_business_academy").assertCountEquals(0)
    }

    @Test
    fun homeHeaderCinemaReelHasAllScenesAndContinuousSeamlessLoopMath() {
        val scenes = MutedHeaderVideoConfig.SCENES
        assertEquals("Expected 8 alternating Makkah & Madinah cinema scenes", 8, scenes.size)
        assertTrue(
            "Total loop duration should be at least 50 seconds",
            MutedHeaderVideoConfig.TOTAL_LOOP_DURATION_MS >= 50_000L
        )
        // Verify every scene drawable resource exists and loads cleanly
        scenes.forEach { scene ->
            assertNotNull(
                "Scene drawable must resolve",
                appContext.resources.getDrawable(scene.drawableRes, appContext.theme)
            )
            assertTrue("Scene scale must cover bounds", scene.startScale >= 1.05f && scene.endScale >= 1.05f)
        }

        // Mid-scene: no crossfade yet
        val mid = MutedHeaderVideoConfig.sampleTimeline(elapsedMs = 3_000L)
        assertEquals(0, mid.currentIndex)
        assertEquals(1, mid.nextIndex)
        assertEquals(0f, mid.crossfadeAlpha, 0.0001f)

        // During last 2s of scene 0 (t = 7000ms -> midpoint of crossfade)
        val fadeMid = MutedHeaderVideoConfig.sampleTimeline(elapsedMs = 7_000L)
        assertEquals(0, fadeMid.currentIndex)
        assertEquals(1, fadeMid.nextIndex)
        assertEquals(0.5f, fadeMid.crossfadeAlpha, 0.001f)

        // Seamless wrap-around from final scene back to scene 0
        val wrap = MutedHeaderVideoConfig.sampleTimeline(
            elapsedMs = MutedHeaderVideoConfig.TOTAL_LOOP_DURATION_MS - 500L
        )
        assertEquals(scenes.lastIndex, wrap.currentIndex)
        assertEquals(0, wrap.nextIndex)
        assertTrue("Final scene must crossfade smoothly back to scene 0", wrap.crossfadeAlpha > 0.7f)

        // Exact loop wrap resumes cleanly at scene 0
        val looped = MutedHeaderVideoConfig.sampleTimeline(
            elapsedMs = MutedHeaderVideoConfig.TOTAL_LOOP_DURATION_MS + 1_000L
        )
        assertEquals(0, looped.currentIndex)

        // Safe pan translation never exceeds overscan margin ((scale - 1) * 0.5 * dim)
        val maxAllowed = (1.20f - 1f) * 0.5f * 1080f
        val computed = MutedHeaderVideoConfig.computeSafeTranslationPx(
            dimensionPx = 1080f,
            scale = 1.20f,
            panFraction = 1.0f
        )
        assertTrue("Pan translation must stay inside overscan margin", computed > 0f && computed < maxAllowed)
    }

    @Test
    fun visualCardShareEngineRendersFullCardPngAndBuildsImageOnlyShareIntent() {
        val spec = com.example.ui.components.ShareCardSpec(
            artworkRes = R.drawable.img_quran_theme_nur_light_3d,
            badgeText = "Surah 1:1",
            title = "Divine Light & Guidance",
            arabicText = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ۝1",
            sections = listOf(
                com.example.ui.components.ShareCardSection(
                    label = "Translation",
                    body = "In the name of Allah, the Entirely Merciful, the Especially Merciful."
                )
            ),
            referenceText = "Surah Al-Fatihah 1:1",
            footerAppName = "Noor-e-Hidayat",
            language = AppLanguage.ENGLISH
        )

        val pngFile = com.example.ui.components.VisualCardShareEngine.renderCardToPngFile(appContext, spec)
        assertTrue("Rendered card PNG must exist", pngFile.exists())
        assertTrue("Rendered card PNG must be non-empty", pngFile.length() > 1024L)

        val shareIntent = com.example.ui.components.VisualCardShareEngine.createShareImageIntent(
            context = appContext,
            spec = spec,
            chooserTitle = "Share"
        )
        assertEquals(android.content.Intent.ACTION_SEND, shareIntent.action)
        assertEquals("image/png", shareIntent.type)
        assertNotNull("Share intent must attach rendered card URI in EXTRA_STREAM", shareIntent.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM))
        assertNull("Share intent must share full card image, not plain text", shareIntent.getStringExtra(android.content.Intent.EXTRA_TEXT))
        assertTrue(
            "Share intent must grant read URI permission",
            (shareIntent.flags and android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0
        )
    }
}
