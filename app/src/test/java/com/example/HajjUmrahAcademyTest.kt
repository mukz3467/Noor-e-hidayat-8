package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.hajj.*
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.repository.UserPreferencesRepository
import com.example.ui.screens.hajj.HajjAcademyCourseOverlay
import com.example.ui.screens.hajj.HajjAcademyRoute
import com.example.ui.screens.hajj.HajjAcademyStrings
import com.example.ui.screens.hajj.HajjUmrahScreen
import com.example.ui.theme.NooreHidayatTheme
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HajjUmrahAcademyTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        appContext.getSharedPreferences(UserPreferencesRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        HajjAcademyDataLoader.clearCacheForTest()
        HajjAcademyStorage.clearAllForTest(appContext)
        HajjGuideRepository.init(appContext)
    }

    @After
    fun tearDown() {
        HajjAcademyStorage.clearAllForTest(appContext)
        appContext.getSharedPreferences(UserPreferencesRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun catalogIntegrity_allEightStages_104Lessons_25Fiqh_23Duas_12Books_6OfficialNotices() {
        val report = HajjAcademyDataLoader.validateAcademyCatalog(appContext)
        assertTrue("Catalog validation errors: ${report.errors.joinToString("; ")}", report.isValid)
        assertTrue(report.errors.isEmpty())

        val stages = HajjAcademyDataLoader.loadAllStages(appContext)
        assertEquals(8, stages.size)
        assertEquals((1..8).toList(), stages.map { it.stageNumber })

        assertEquals(20, HajjAcademyDataLoader.getStageByNumber(appContext, 1)!!.lessons.size)
        assertEquals(26, HajjAcademyDataLoader.getStageByNumber(appContext, 2)!!.lessons.size)
        assertEquals(15, HajjAcademyDataLoader.getStageByNumber(appContext, 3)!!.lessons.size)
        val stage4Lessons = HajjAcademyDataLoader.getStageByNumber(appContext, 4)!!.lessons
        assertEquals(12, stage4Lessons.size)
        assertTrue(stage4Lessons.map { it.moduleId }.toSet().size >= 10)
        assertEquals(18, HajjAcademyDataLoader.getStageByNumber(appContext, 7)!!.lessons.size)
        assertEquals(13, HajjAcademyDataLoader.getStageByNumber(appContext, 8)!!.lessons.size)
        assertEquals(104, report.totalLessons)

        val fiqhIssues = HajjAcademyDataLoader.loadComparativeFiqhIssues(appContext)
        assertEquals(25, fiqhIssues.size)
        assertEquals(25, report.totalFiqhIssues)

        val duas = HajjAcademyDataLoader.loadAcademyDuas(appContext)
        assertEquals(23, duas.size)
        assertEquals(23, report.totalDuas)
        val categoriesPresent = duas.map { it.category }.toSet()
        HajjDuaCategory.entries.forEach { cat ->
            assertTrue("Missing Dua category $cat", categoriesPresent.contains(cat))
        }

        val books = HajjAcademyDataLoader.loadReferenceBooks(appContext)
        assertEquals(12, books.size)
        assertEquals(12, report.totalReferenceBooks)

        val notices = HajjAcademyDataLoader.loadOfficialNotices(appContext)
        assertEquals(6, notices.size)
        assertEquals(6, report.totalOfficialNotices)
        assertTrue(notices.any { it.sourceUrl.contains("haj.gov.sa") })
        assertTrue(notices.any { it.sourceUrl.contains("nusuk.sa") })

        // Verify all 104 lessons have deep multi-paragraph 4-language scholarly explanations
        val allLessons = HajjAcademyDataLoader.getAllLessons(appContext)
        allLessons.forEach { l ->
            assertTrue("${l.id} EN too short", l.detailedExplanation.en.split(" ").size >= 240)
            assertTrue("${l.id} UR too short", l.detailedExplanation.ur.split(" ").size >= 240)
            assertTrue("${l.id} AR too short", l.detailedExplanation.ar.split(" ").size >= 150)
            assertTrue("${l.id} HI too short", l.detailedExplanation.hi.split(" ").size >= 200)
        }
    }

    @Test
    fun quranCitations_resolveVerbatimFromBundledQuranData() {
        val specs = listOf(
            HajjQuranRefSpec(surahNumber = 2, startAyah = 196, endAyah = 196),
            HajjQuranRefSpec(surahNumber = 3, startAyah = 97, endAyah = 97),
            HajjQuranRefSpec(surahNumber = 22, startAyah = 27, endAyah = 27),
            HajjQuranRefSpec(surahNumber = 2, startAyah = 158, endAyah = 158)
        )
        val resolved = HajjAcademyDataLoader.resolveQuranCitations(appContext, specs)
        assertEquals(4, resolved.size)
        resolved.forEach { cite ->
            assertTrue("Missing Arabic for ${cite.referenceLabel}", cite.arabicText.isNotBlank())
            assertTrue("Missing EN translation for ${cite.referenceLabel}", cite.translationEn.isNotBlank())
            assertTrue("Missing UR translation for ${cite.referenceLabel}", cite.translationUr.isNotBlank())
            assertTrue("Missing HI translation for ${cite.referenceLabel}", cite.translationHi.isNotBlank())
        }
        assertTrue(resolved[0].referenceLabel.contains("2:196"))
        assertTrue(resolved[1].referenceLabel.contains("3:97"))
        assertTrue(resolved[2].referenceLabel.contains("22:27"))
        assertTrue(resolved[3].referenceLabel.contains("2:158"))
    }

    @Test
    fun storagePersistence_isolatedFromHajjGuideRepository() {
        val firstLessonId = HajjAcademyDataLoader.getStageByNumber(appContext, 1)!!.lessons.first().id
        val firstFiqhId = HajjAcademyDataLoader.loadComparativeFiqhIssues(appContext).first().id

        assertTrue(HajjAcademyStorage.toggleLessonStudied(appContext, firstLessonId))
        assertTrue(HajjAcademyStorage.toggleLessonBookmark(appContext, firstLessonId))
        assertTrue(HajjAcademyStorage.toggleFiqhBookmark(appContext, firstFiqhId))
        HajjAcademyStorage.recordLessonOpened(appContext, firstLessonId)
        val scaled = HajjAcademyStorage.adjustTextScale(appContext, 0.2f)
        assertEquals(1.2f, scaled, 0.01f)

        // Reload from SharedPreferences
        HajjAcademyStorage.init(appContext)
        val reloaded = HajjAcademyStorage.state.value
        assertTrue(reloaded.studiedLessonIds.contains(firstLessonId))
        assertTrue(reloaded.bookmarkedLessonIds.contains(firstLessonId))
        assertTrue(reloaded.bookmarkedFiqhIds.contains(firstFiqhId))
        assertEquals(firstLessonId, reloaded.lastOpenedLessonId)
        assertEquals(1.2f, reloaded.textScale, 0.01f)

        // Verify HajjGuideRepository state remains untouched and isolated
        assertTrue(HajjGuideRepository.state.value.completedStepIds.isEmpty())
        assertEquals(PilgrimageMode.UMRAH, HajjGuideRepository.state.value.selectedMode)
    }

    @Test
    fun searchAcademy_matchesAcrossFourLanguages() {
        val enHits = HajjAcademyDataLoader.searchAcademy(appContext, "Ihram", AppLanguage.ENGLISH)
        assertTrue("Expected EN hits for Ihram", enHits.isNotEmpty())
        assertTrue(enHits.any { it.kind == "LESSON" })

        val urHits = HajjAcademyDataLoader.searchAcademy(appContext, "احرام", AppLanguage.URDU)
        assertTrue("Expected UR hits for احرام", urHits.isNotEmpty())

        val arHits = HajjAcademyDataLoader.searchAcademy(appContext, "الإحرام", AppLanguage.ARABIC)
        assertTrue("Expected AR hits for الإحرام", arHits.isNotEmpty())

        val hiHits = HajjAcademyDataLoader.searchAcademy(appContext, "इहराम", AppLanguage.HINDI)
        assertTrue("Expected HI hits for इहराम", hiHits.isNotEmpty())

        val fiqhHits = HajjAcademyDataLoader.searchAcademy(appContext, "Muzdalifah", AppLanguage.ENGLISH)
        assertTrue("Expected FIQH hits for Muzdalifah", fiqhHits.any { it.kind == "FIQH" })

        val duaHits = HajjAcademyDataLoader.searchAcademy(appContext, "Talbiyah", AppLanguage.ENGLISH)
        assertTrue("Expected DUA hits for Talbiyah", duaHits.any { it.kind == "DUA" })
    }

    @Test
    fun uiFlow_openAcademy_browseStage_readLesson_fiqh_duas_officialNotices_andFourLanguages() {
        val firstStage1Lesson = HajjAcademyDataLoader.getStageByNumber(appContext, 1)!!.lessons.first()
        val firstFiqhIssue = HajjAcademyDataLoader.loadComparativeFiqhIssues(appContext).first()
        val firstClarificationDua = HajjAcademyDataLoader.loadAcademyDuas(appContext)
            .first { it.category == HajjDuaCategory.UNESTABLISHED_POPULAR_CLARIFICATION }

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                HajjUmrahScreen(
                    language = AppLanguage.ENGLISH,
                    onBack = {}
                )
            }
        }

        // Existing default Rituals tab & 0 / 6 progress count preserved
        composeRule.onNodeWithTag("hajj_progress_count").assertTextEquals("0 / 6")

        // Open 8-Stage Academy Hub
        composeRule.onNodeWithTag("hajj_open_academy_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hajj_academy_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("hajj_academy_progress_count", useUnmergedTree = true)
            .assertTextEquals("0 / 104")

        // Search inside Academy Hub
        composeRule.onNodeWithTag("hajj_academy_search_input").performTextInput("Arafat")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hajj_academy_search_input").performTextClearance()
        composeRule.waitForIdle()

        // Open Stage 1 -> Lesson 1 -> mark studied & bookmark
        composeRule.onNodeWithTag("hajj_academy_hub_list")
            .performScrollToNode(hasTestTag("hajj_academy_stage_1"))
        composeRule.onNodeWithTag("hajj_academy_stage_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hajj_stage_browser_1").assertIsDisplayed()
        composeRule.onNodeWithTag("hajj_stage_browser_1")
            .performScrollToNode(hasTestTag("hajj_lesson_card_${firstStage1Lesson.id}"))
        composeRule.onNodeWithTag("hajj_lesson_card_${firstStage1Lesson.id}").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hajj_lesson_reader_${firstStage1Lesson.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("hajj_lesson_studied_btn").performClick()
        composeRule.onNodeWithTag("hajj_lesson_bookmark_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(HajjAcademyStorage.state.value.studiedLessonIds.contains(firstStage1Lesson.id))
        assertTrue(HajjAcademyStorage.state.value.bookmarkedLessonIds.contains(firstStage1Lesson.id))

        // Verify Duas tab Stage 6 filter & Practical tab separated Official Saudi notices on main screen
        // Close via top back button twice (Lesson -> Stage -> Hub -> Screen)
        repeat(3) {
            composeRule.onNodeWithTag("top_bar_back_button").performClick()
            composeRule.waitForIdle()
        }

        // Duas tab -> Stage 6 filter for Unestablished Popular Clarification
        composeRule.onNodeWithTag("hajj_tab_duas").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hajj_duas_list")
            .performScrollToNode(hasTestTag("hajj_duas_stage6_header"))
        composeRule.onNodeWithTag("hajj_dua_cat_filter_row")
            .performScrollToNode(hasTestTag("hajj_dua_filter_unestablished_popular_clarification"))
        composeRule.onNodeWithTag("hajj_dua_filter_unestablished_popular_clarification").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hajj_duas_list")
            .performScrollToNode(hasTestTag("hajj_academy_dua_${firstClarificationDua.id}"))
        composeRule.onNodeWithTag("hajj_academy_dua_${firstClarificationDua.id}").assertExists()

        // Practical tab -> separated Official Saudi Government Notices banner
        composeRule.onNodeWithTag("hajj_tab_practical").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hajj_practical_list")
            .performScrollToNode(hasTestTag("hajj_practical_official_banner"))
        composeRule.onNodeWithTag("hajj_practical_official_banner").assertExists()

        // Re-open Stage 5 Fiqh directly via Intro tab shortcut or Hub
        composeRule.onNodeWithTag("hajj_open_academy_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hajj_academy_hub_list")
            .performScrollToNode(hasTestTag("hajj_academy_stage_5"))
        composeRule.onNodeWithTag("hajj_academy_stage_5").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hajj_stage5_fiqh_list")
            .performScrollToNode(hasTestTag("hajj_fiqh_issue_${firstFiqhIssue.id}"))
        composeRule.onNodeWithTag("hajj_fiqh_save_${firstFiqhIssue.id}").performClick()
        composeRule.waitForIdle()
        assertTrue(HajjAcademyStorage.state.value.bookmarkedFiqhIds.contains(firstFiqhIssue.id))
    }

    @Test
    fun allFourLanguages_renderAcademyOverlayCleanly() {
        var lang by mutableStateOf(AppLanguage.ENGLISH)
        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                HajjAcademyCourseOverlay(
                    language = lang,
                    selectedSchool = FiqhSchool.COMPARATIVE,
                    initialRoute = HajjAcademyRoute.Hub,
                    onSelectSchool = {},
                    onClose = {}
                )
            }
        }

        AppLanguage.entries.forEach { currentLang ->
            composeRule.runOnIdle { lang = currentLang }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("hajj_academy_overlay").assertIsDisplayed()
            composeRule.onAllNodesWithText(HajjAcademyStrings.academyTitle(currentLang), substring = true)
                .onFirst()
                .assertExists()
        }
    }
}
