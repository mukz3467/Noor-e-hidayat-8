package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.data.learning.LearningBookCompletionStatus
import com.example.data.learning.QuranLearningBookLoader
import com.example.data.learning.QuranLearningBookStorage
import com.example.data.model.AppLanguage
import com.example.data.repository.QuranData
import com.example.data.repository.QuranLearningRepository
import com.example.ui.screens.LearningScreen
import com.example.ui.theme.NooreHidayatTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class QuranLearningBookLibraryTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        appContext.getSharedPreferences("noor_learning_academy_prefs", Context.MODE_PRIVATE)
            .edit().clear().commit()
        QuranLearningBookStorage.clearAllForTest(appContext)
        QuranLearningBookLoader.clearCacheForTest()
        QuranData.init(appContext)
    }

    @Test
    fun manifest_matchesAll11StagesAnd47Lessons_withHonestStatusAnd5ModuleRoadmap() {
        val allCurriculumLessons = QuranLearningRepository.allStages.flatMap { it.lessons }
        assertEquals(11, QuranLearningRepository.allStages.size)
        assertEquals(47, allCurriculumLessons.size)

        val manifest = QuranLearningBookLoader.loadManifest(appContext)
        assertEquals(47, manifest.size)
        assertEquals(
            allCurriculumLessons.map { it.id }.toSet(),
            manifest.map { it.lessonId }.toSet()
        )

        val verified = manifest.filter { it.isCompleteVerified }
        val staged = manifest.filter { !it.isCompleteVerified }
        assertEquals(1, verified.size)
        assertEquals("s1_l1", verified.first().lessonId)
        assertEquals(20, verified.first().englishPageCount)
        assertEquals(20, verified.first().urduPageCount)
        assertEquals(20, verified.first().arabicPageCount)
        assertEquals(20, verified.first().hindiPageCount)
        assertTrue(verified.first().referencesVerified)

        assertEquals(46, staged.size)
        assertTrue(staged.all { it.completionStatus == LearningBookCompletionStatus.IN_PROGRESS_STAGED })
        assertTrue(staged.all { it.englishPageCount == 0 && it.urduPageCount == 0 && it.arabicPageCount == 0 && it.hindiPageCount == 0 })
        assertTrue(staged.all { it.mappedReferenceBooks.isNotEmpty() })

        val roadmap = QuranLearningBookLoader.loadSpecialExpansionRoadmap(appContext)
        assertEquals(5, roadmap.size)
        val combinedRoadmapText = roadmap.joinToString("\n") {
            "${it.moduleId} ${it.title} ${it.architectureNotes} ${it.honestyGuardrail}"
        }
        assertTrue(combinedRoadmapText.contains("Hafs 'an Asim", ignoreCase = true))
        assertTrue(combinedRoadmapText.contains("114", ignoreCase = true))
        assertTrue(combinedRoadmapText.contains("Sabaq", ignoreCase = true))
        assertTrue(combinedRoadmapText.contains("teacher", ignoreCase = true))
    }

    @Test
    fun bookS1L1_passesStrict20Page4LanguageValidation_verbatimQuranAndSearch() {
        val book = QuranLearningBookLoader.loadBook(appContext, "s1_l1")
        assertNotNull("s1_l1 book must load offline", book)
        book!!

        assertEquals(20, book.pages.size)
        assertEquals(20, book.totalPages)
        assertEquals(LearningBookCompletionStatus.COMPLETE_VERIFIED, book.completionStatus)
        assertTrue(book.referencesVerified)
        assertTrue(book.coreBooksUsed.size >= 4)

        val report = QuranLearningBookLoader.validateBookDocument(book)
        assertTrue("Validation failed: ${report.errors.joinToString("; ")}", report.isValid)
        assertTrue(report.errors.isEmpty())

        // Verify every single Quran citation across all 20 pages resolves verbatim Arabic + translations from QuranData
        var resolvedCount = 0
        book.pages.forEach { page ->
            val resolved = QuranLearningBookLoader.resolveQuranCitations(appContext, page.quranReferences)
            assertEquals(page.quranReferences.size, resolved.size)
            resolved.forEach { cit ->
                resolvedCount++
                assertTrue("Empty verbatim Arabic for ${cit.referenceLabel}", cit.arabicText.isNotBlank())
                assertTrue("Missing Arabic script for ${cit.referenceLabel}", cit.arabicText.any { it in '\u0600'..'\u06FF' })
                assertTrue("Empty EN translation for ${cit.referenceLabel}", cit.translationEn.isNotBlank())
                assertTrue("Empty UR translation for ${cit.referenceLabel}", cit.translationUr.isNotBlank())
                assertTrue("Empty HI translation for ${cit.referenceLabel}", cit.translationHi.isNotBlank())
            }
        }
        assertTrue("Expected at least 30 verified Quran citations across 20 pages", resolvedCount >= 30)

        // Verify 4-language in-book search works independently across EN, UR, AR, HI
        assertTrue(QuranLearningBookLoader.searchInBook(book, "Fitrah", AppLanguage.ENGLISH).isNotEmpty())
        assertTrue(QuranLearningBookLoader.searchInBook(book, "فطرت", AppLanguage.URDU).isNotEmpty())
        assertTrue(QuranLearningBookLoader.searchInBook(book, "الفطرة", AppLanguage.ARABIC).isNotEmpty())
        assertTrue(QuranLearningBookLoader.searchInBook(book, "फ़ितरत", AppLanguage.HINDI).isNotEmpty())

        // Verify staged lessons return null book document honestly
        assertNull(QuranLearningBookLoader.loadBook(appContext, "s1_l2"))
    }

    @Test
    fun bookStorage_persistsProgressBookmarksNotesAndFontScaleOffline_independentlyOfLegacyPrefs() {
        QuranLearningRepository.recordLessonOpened(appContext, 1, "s1_l1", "Stage 1 · Lesson 1")

        val p1 = QuranLearningBookStorage.recordPageRead(appContext, "s1_l1", pageNumber = 4, totalPages = 20)
        assertEquals(4, p1.lastReadPage)
        assertEquals(setOf(4), p1.pagesRead)

        val p2 = QuranLearningBookStorage.recordPageRead(appContext, "s1_l1", pageNumber = 12, totalPages = 20)
        assertEquals(12, p2.lastReadPage)
        assertEquals(setOf(4, 12), p2.pagesRead)
        assertEquals(12, QuranLearningBookStorage.getPageProgress(appContext, "s1_l1")?.lastReadPage)

        assertTrue(QuranLearningBookStorage.togglePageBookmark(appContext, "s1_l1", 12, "Page 12"))
        assertTrue(QuranLearningBookStorage.getAllPageBookmarks(appContext).containsKey("s1_l1:12"))
        assertFalse(QuranLearningBookStorage.togglePageBookmark(appContext, "s1_l1", 12, "Page 12"))
        assertFalse(QuranLearningBookStorage.getAllPageBookmarks(appContext).containsKey("s1_l1:12"))

        QuranLearningBookStorage.savePageNote(appContext, "s1_l1", 19, "My 7-day plan reflection")
        assertEquals("My 7-day plan reflection", QuranLearningBookStorage.getAllPageNotes(appContext)["s1_l1:19"]?.noteText)

        val scaled = QuranLearningBookStorage.adjustTextScale(appContext, 0.2f)
        assertEquals(1.2f, scaled, 0.01f)
        assertEquals(1.2f, QuranLearningBookStorage.getTextScale(appContext), 0.01f)

        // Legacy academy progress untouched
        assertEquals("s1_l1", QuranLearningRepository.getProgress(appContext).lastActiveLessonId)
    }

    @Test
    fun learningScreen_bookReaderE2E_navigationTocSearchNotesBookmarksOverviewAndHonestNotices() {
        var activeLanguage by mutableStateOf(AppLanguage.ENGLISH)

        composeRule.setContent {
            NooreHidayatTheme {
                LearningScreen(language = activeLanguage, onBack = {})
            }
        }
        composeRule.waitForIdle()

        // 1. No separate language selector in LearningScreen
        assertEquals(0, composeRule.onAllNodesWithTag("learning_language_btn").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("عربي").fetchSemanticsNodes().size)

        // 2. Roadmap displays honest 1 / 47 library status banner
        composeRule.onNodeWithTag("academy_roadmap_list")
            .performScrollToNode(hasTestTag("ql_book_library_banner"))
        composeRule.onNodeWithTag("ql_book_library_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("ql_book_library_summary_text").assertTextContains("1 / 47", substring = true)

        // 3. Open Stage 1 -> verified badge on s1_l1 only, not on s1_l2
        composeRule.onNodeWithTag("academy_roadmap_list")
            .performScrollToNode(hasTestTag("stage_card_1"))
        composeRule.onNodeWithTag("stage_card_1").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stage_detail_1")
            .performScrollToNode(hasTestTag("lesson_card_s1_l1"))
        composeRule.onNodeWithTag("lesson_verified_book_badge_s1_l1", useUnmergedTree = true).assertExists()
        assertEquals(0, composeRule.onAllNodesWithTag("lesson_verified_book_badge_s1_l2", useUnmergedTree = true).fetchSemanticsNodes().size)

        // 4. Open s1_l1 -> defaults to Book Mode at Page 1 of 20
        composeRule.onNodeWithTag("lesson_card_s1_l1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lesson_detail_s1_l1").assertIsDisplayed()
        composeRule.onNodeWithTag("ql_detail_mode_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("ql_book_page_indicator").assertTextContains("1", substring = true)
        composeRule.onNodeWithTag("ql_book_page_indicator").assertTextContains("20", substring = true)

        // 5. Toggle bookmark on Page 1 & verify offline storage
        composeRule.onNodeWithTag("ql_book_page_bookmark_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(QuranLearningBookStorage.getAllPageBookmarks(appContext).containsKey("s1_l1:1"))

        // 6. Navigate Next Page -> Page 2
        composeRule.onNodeWithTag("lesson_detail_s1_l1")
            .performScrollToNode(hasTestTag("ql_book_next_page_btn"))
        composeRule.onNodeWithTag("ql_book_next_page_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lesson_detail_s1_l1")
            .performScrollToNode(hasTestTag("ql_book_page_indicator"))
        composeRule.onNodeWithTag("ql_book_page_indicator").assertTextContains("2", substring = true)

        // 7. Open TOC and jump to Page 20 -> verify bibliography card exists
        composeRule.onNodeWithTag("ql_book_toc_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ql_book_toc_sheet")
            .performScrollToNode(hasTestTag("ql_book_toc_page_20"))
        composeRule.onNodeWithTag("ql_book_toc_page_20").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lesson_detail_s1_l1")
            .performScrollToNode(hasTestTag("ql_book_bibliography_card"))
        composeRule.onNodeWithTag("ql_book_bibliography_card").assertExists()

        // 8. Save a personal note on Page 20
        composeRule.onNodeWithTag("lesson_detail_s1_l1")
            .performScrollToNode(hasTestTag("ql_book_page_note_input"))
        composeRule.onNodeWithTag("ql_book_page_note_input").performTextInput("Finished Stage 1 Lesson 1")
        composeRule.onNodeWithTag("ql_book_page_note_save_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(
            "Finished Stage 1 Lesson 1",
            QuranLearningBookStorage.getAllPageNotes(appContext)["s1_l1:20"]?.noteText
        )

        // 9. Live global language switching inside Book Reader (URDU RTL, ARABIC RTL, HINDI LTR)
        composeRule.runOnUiThread { activeLanguage = AppLanguage.URDU }
        composeRule.waitForIdle()
        assertEquals(
            LayoutDirection.Rtl,
            composeRule.onNodeWithTag("academy_back_btn").fetchSemanticsNode().layoutInfo.layoutDirection
        )
        composeRule.onNodeWithTag("lesson_detail_s1_l1")
            .performScrollToNode(hasTestTag("ql_book_page_title"))
        composeRule.onNodeWithTag("ql_book_page_title").assertTextContains("صفحہ 20", substring = true)

        composeRule.runOnUiThread { activeLanguage = AppLanguage.ARABIC }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ql_book_page_title").assertTextContains("الصفحة ٢٠", substring = true)

        composeRule.runOnUiThread { activeLanguage = AppLanguage.HINDI }
        composeRule.waitForIdle()
        assertEquals(
            LayoutDirection.Ltr,
            composeRule.onNodeWithTag("academy_back_btn").fetchSemanticsNode().layoutInfo.layoutDirection
        )
        composeRule.onNodeWithTag("ql_book_page_title").assertTextContains("पृष्ठ 20", substring = true)

        // 10. Switch back to English, open Overview & Quiz tab, verify mark_lesson_complete_btn works
        composeRule.runOnUiThread { activeLanguage = AppLanguage.ENGLISH }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lesson_detail_s1_l1")
            .performScrollToNode(hasTestTag("ql_mode_tab_overview"))
        composeRule.onNodeWithTag("ql_mode_tab_overview").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lesson_detail_s1_l1")
            .performScrollToNode(hasTestTag("mark_lesson_complete_btn"))
        composeRule.onNodeWithTag("mark_lesson_complete_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(QuranLearningRepository.getProgress(appContext).completedLessonIds.contains("s1_l1"))

        // 11. Back to Stage 1 -> Open s1_l2 (staged) -> verify honest staged notice card appears
        composeRule.onNodeWithTag("academy_back_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stage_detail_1")
            .performScrollToNode(hasTestTag("lesson_card_s1_l2"))
        composeRule.onNodeWithTag("lesson_card_s1_l2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lesson_detail_s1_l2")
            .performScrollToNode(hasTestTag("ql_staged_book_notice_card"))
        composeRule.onNodeWithTag("ql_staged_book_notice_card").assertExists()

        // 12. Back to Roadmap -> Verify Stage 7 Hafs 'an Asim notice & Stage 9 Hifz honesty notice
        composeRule.onNodeWithTag("academy_back_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("academy_back_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("academy_roadmap_list")
            .performScrollToNode(hasTestTag("stage_card_7"))
        composeRule.onNodeWithTag("stage_card_7").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stage_detail_7")
            .performScrollToNode(hasTestTag("stage7_hafs_riwayah_notice"))
        composeRule.onNodeWithTag("stage7_hafs_riwayah_notice").assertExists()

        composeRule.onNodeWithTag("academy_back_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("academy_roadmap_list")
            .performScrollToNode(hasTestTag("stage_card_9"))
        composeRule.onNodeWithTag("stage_card_9").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stage_detail_9")
            .performScrollToNode(hasTestTag("stage9_hifz_honesty_notice"))
        composeRule.onNodeWithTag("stage9_hifz_honesty_notice").assertExists()
    }
}
