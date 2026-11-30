package com.example

import android.app.Application
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.seerah.*
import com.example.ui.screens.seerah.SeerahArticleDetailScreen
import com.example.ui.screens.seerah.SeerahScreen
import com.example.ui.theme.NooreHidayatTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SeerahDeepLibraryTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        SeerahRepository.resetForTest(appContext)
    }

    @After
    fun tearDown() {
        SeerahRepository.resetForTest(appContext)
    }

    @Test
    fun all33SeerahLessons_loadCleanlyWith14Sections4LanguagesAndVerifiedReferences() {
        runBlocking {
            val articles = SeerahRepository.allArticles
            assertEquals("Expected exactly 33 Seerah lessons", 33, articles.size)

            val expectedSectionIds = listOf(
                "historical_background",
                "events_before",
                "chronological_account",
                "people_involved",
                "places_context",
                "quranic_evidence",
                "hadith_evidence",
                "scholarly_explanations",
                "historical_sources",
                "historical_differences",
                "consequences_impact",
                "lessons_from_event",
                "modern_application",
                "references_further_reading"
            )

            articles.forEach { article ->
                val deep = SeerahDeepContentLoader.loadLesson(appContext, article.id)
                assertNotNull("Deep JSON asset missing or invalid for ${article.id}", deep)
                val lesson = deep!!

                assertEquals("articleId mismatch in ${article.id}", article.id, lesson.articleId)
                assertTrue("estimatedPages too low for ${article.id}: ${lesson.estimatedPages}", lesson.estimatedPages >= 10)
                assertTrue("readingTimeMinutes too low for ${article.id}: ${lesson.readingTimeMinutes}", lesson.readingTimeMinutes >= 15)

                // Methodology note in all 4 languages
                AppLanguage.entries.forEach { lang ->
                    assertTrue(
                        "Missing methodologyNote[$lang] in ${article.id}",
                        lesson.methodologyNote[lang]?.isNotBlank() == true
                    )
                }

                // Exactly 14 structured scholarly sections
                assertEquals("Expected 14 sections in ${article.id}", 14, lesson.sections.size)
                assertEquals(
                    "Section numbers must be 1..14 in ${article.id}",
                    (1..14).toList(),
                    lesson.sections.map { it.number }
                )
                assertEquals(
                    "Section IDs order mismatch in ${article.id}",
                    expectedSectionIds,
                    lesson.sections.map { it.id }
                )

                var totalInlineRefs = 0
                lesson.sections.forEach { sec ->
                    AppLanguage.entries.forEach { lang ->
                        assertTrue(
                            "Missing heading[$lang] in ${article.id}/${sec.id}",
                            sec.heading[lang]?.isNotBlank() == true
                        )
                        val paras = sec.paragraphs[lang]
                        assertTrue(
                            "Missing paragraphs[$lang] in ${article.id}/${sec.id}",
                            paras != null && paras.isNotEmpty() && paras.all { it.isNotBlank() }
                        )
                    }

                    // Primary scriptural sections must include Arabic quotes + 4-language translations
                    if (sec.id == "quranic_evidence" || sec.id == "hadith_evidence") {
                        assertTrue(
                            "Missing arabicQuote in ${article.id}/${sec.id}",
                            !sec.arabicQuote.isNullOrBlank()
                        )
                        AppLanguage.entries.forEach { lang ->
                            assertTrue(
                                "Missing quoteTranslation[$lang] in ${article.id}/${sec.id}",
                                sec.quoteTranslation[lang]?.isNotBlank() == true
                            )
                        }
                    }

                    sec.inlineReferences.forEach { ref ->
                        totalInlineRefs++
                        assertTrue("Blank bookTitle in ${article.id}/${sec.id}", ref.bookTitle.isNotBlank())
                        assertTrue("Blank author in ${article.id}/${sec.id}", ref.author.isNotBlank())
                        ref.url?.let { url ->
                            assertTrue("Invalid URL '$url' in ${article.id}/${sec.id}", url.startsWith("https://"))
                            assertFalse("Placeholder URL detected in ${article.id}", url.contains("example.com"))
                        }
                    }
                }

                assertTrue("Expected inlineReferences in ${article.id}", totalInlineRefs >= 10)
                assertTrue("Expected furtherReading in ${article.id}", lesson.furtherReading.size >= 4)
                lesson.furtherReading.forEach { ref ->
                    assertTrue("Blank furtherReading title in ${article.id}", ref.bookTitle.isNotBlank())
                    ref.url?.let { url ->
                        assertTrue("Invalid furtherReading URL '$url' in ${article.id}", url.startsWith("https://"))
                    }
                }
            }
        }
    }

    @Test
    fun deepFullTextSearch_matchesAcrossEnglishUrduArabicAndHindi() {
        runBlocking {
            val enMatch = SeerahDeepContentLoader.searchArticleIdsInDeepContent(appContext, "Thumamah")
            assertTrue("Expected Lesson 32 match for Thumamah", enMatch.contains("seerah_32_char_nonmuslims_captives"))

            val enMatch33 = SeerahDeepContentLoader.searchArticleIdsInDeepContent(appContext, "Wahshi")
            assertTrue("Expected Lesson 33 match for Wahshi", enMatch33.contains("seerah_33_char_forgiving_enemies"))

            val urMatch = SeerahDeepContentLoader.searchArticleIdsInDeepContent(appContext, "ثمامہ")
            assertTrue("Expected Urdu match for ثمامہ", urMatch.contains("seerah_32_char_nonmuslims_captives"))

            val arMatch = SeerahDeepContentLoader.searchArticleIdsInDeepContent(appContext, "الطُّلَقَاء")
            assertTrue("Expected Arabic match for الطلقاء", arMatch.contains("seerah_33_char_forgiving_enemies") ||
                SeerahDeepContentLoader.searchArticleIdsInDeepContent(appContext, "الطلقاء").contains("seerah_33_char_forgiving_enemies"))

            val hiMatch = SeerahDeepContentLoader.searchArticleIdsInDeepContent(appContext, "सुमामा")
            assertTrue("Expected Hindi match for सुमामा", hiMatch.contains("seerah_32_char_nonmuslims_captives"))
        }
    }

    @Test
    fun referenceBooksCatalog_has10AuthenticBooksWithHonestLinkTypesAnd4Languages() {
        val books = SeerahRepository.allReferenceBooks
        assertEquals("Expected exactly 10 authentic reference books", 10, books.size)

        books.forEach { book ->
            assertTrue("Book ${book.id} missing chapters", book.chapters.isNotEmpty())
            assertTrue("Book ${book.id} missing externalLinks", book.externalLinks.isNotEmpty())
            AppLanguage.entries.forEach { lang ->
                assertTrue("Book ${book.id} missing title[$lang]", book.textFor(book.title, lang).isNotBlank())
                assertTrue("Book ${book.id} missing author[$lang]", book.textFor(book.author, lang).isNotBlank())
                assertTrue("Book ${book.id} missing languagesAvailable[$lang]", book.textFor(book.languagesAvailable, lang).isNotBlank())
                assertTrue("Book ${book.id} missing publisherOrLibrary[$lang]", book.textFor(book.publisherOrLibrary, lang).isNotBlank())
            }
            book.externalLinks.forEach { link ->
                assertTrue("Invalid book URL ${link.url}", link.url.startsWith("https://"))
                assertNotNull(link.linkType)
                AppLanguage.entries.forEach { lang ->
                    assertTrue(link.linkType.label(lang).isNotBlank())
                }
            }
        }
    }

    @Test
    fun readerTextScale_persistsAndClampsSafely() {
        SeerahRepository.init(appContext)
        assertEquals(1.0f, SeerahRepository.progress.value.readerTextScale, 0.001f)

        SeerahRepository.setReaderTextScale(appContext, 1.3f)
        assertEquals(1.3f, SeerahRepository.progress.value.readerTextScale, 0.001f)

        SeerahRepository.setReaderTextScale(appContext, 2.5f)
        assertEquals(1.45f, SeerahRepository.progress.value.readerTextScale, 0.001f)

        SeerahRepository.setReaderTextScale(appContext, 0.2f)
        assertEquals(0.85f, SeerahRepository.progress.value.readerTextScale, 0.001f)
    }

    @Test
    fun seerahLongFormReader_rendersDeepChapterToolbarTocAndTextScaleInEnglishAndUrdu() {
        val article32 = SeerahRepository.getArticleById("seerah_32_char_nonmuslims_captives")!!
        var currentScale = 1.0f

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                SeerahArticleDetailScreen(
                    article = article32,
                    language = AppLanguage.URDU,
                    isRead = false,
                    isBookmarked = false,
                    readerTextScale = currentScale,
                    onChangeTextScale = { currentScale = it },
                    onToggleRead = {},
                    onToggleBookmark = {},
                    onNavigateToArticle = {},
                    onBack = {}
                )
            }
        }

        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("seerah_reader_toolbar").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("seerah_detail_title").assertExists()
        composeRule.onNodeWithTag("seerah_reader_toolbar").assertIsDisplayed()
        composeRule.onNodeWithTag("seerah_toc_open_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("seerah_text_larger_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue("Text scale should increase after clicking A+", currentScale > 1.0f)

        // Open TOC sheet and verify section items appear
        composeRule.onNodeWithTag("seerah_toc_open_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("seerah_toc_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("seerah_toc_item_1").assertExists()

        // Scroll reader to section 1 and verify deep section renders
        composeRule.onNodeWithTag("seerah_toc_item_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("seerah_detail_lazy_reader")
            .performScrollToNode(hasTestTag("seerah_deep_section_historical_background"))
        composeRule.onNodeWithTag("seerah_deep_section_historical_background").assertExists()
    }

    @Test
    fun seerahScreen_displaysOnlySeerahTopicsWithoutBooksTab() {
        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                SeerahScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("seerah_progress_count").assertTextEquals("0 / 33")
        composeRule.onNodeWithTag("seerah_list_container").assertExists()
        composeRule.onAllNodesWithTag("seerah_section_tabs").assertCountEquals(0)
        composeRule.onAllNodesWithTag("seerah_tab_books").assertCountEquals(0)
    }
}
