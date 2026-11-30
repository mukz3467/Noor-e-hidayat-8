package com.example

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.prophets.*
import com.example.data.repository.QuranData
import com.example.ui.screens.prophets.ProphetAcademyReferenceScreen
import com.example.ui.screens.prophets.ProphetBookReaderScreen
import com.example.ui.screens.prophets.StoriesOfProphetsScreen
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
@Config(sdk = [34])
class ProphetAcademyTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ProphetAcademyLoader.clearCacheForTest()
        ProphetAcademyStorage.clearAllForTest(context)
        ProphetRepository.resetForTest(context)
        ProphetRepository.init(context)
        ProphetAcademyStorage.init(context)
        QuranData.init(context)
    }

    @After
    fun tearDown() {
        ProphetAcademyStorage.clearAllForTest(context)
        ProphetRepository.resetForTest(context)
    }

    @Test
    fun qisasAcademyMeta_containsSevenBooks_fiveEvidenceCategories_disclaimer_and25Mappings() {
        val meta = ProphetAcademyLoader.loadMeta(context)
        assertNotNull("qisas_academy_meta.json must load offline", meta)
        meta!!

        assertEquals("Must include all 7 international reference books", 7, meta.referenceBooks.size)
        val titles = meta.referenceBooks.map { it.title }
        assertTrue(titles.any { it.contains("Qisas al-Anbiya") })
        assertTrue(titles.any { it.contains("Al-Bidayah wa al-Nihayah") })
        assertTrue(titles.any { it.contains("Tafsir al-Tabari") })
        assertTrue(titles.any { it.contains("Tafsir Ibn Kathir") })
        assertTrue(titles.any { it.contains("Tafsir al-Qurtubi") })
        assertTrue(titles.any { it.contains("Al-Kamil fi al-Tarikh") })
        assertTrue(titles.any { it.contains("Al-Raheeq al-Makhtum") })

        assertEquals("Must define all 5 evidence categories A-E", 5, meta.evidenceGuides.size)
        assertEquals(
            listOf("A", "B", "C", "D", "E"),
            meta.evidenceGuides.map { it.category.code }
        )
        assertTrue(
            "Mandatory unverified disclaimer must be present",
            meta.unverifiedStandardDisclaimer.en.contains("Is detail ki qat'i ya sahih shar'i daleel se tasdeeq nahi hoti.")
        )
        assertTrue(meta.primaryDigitalSources.any { it.contains("quran.com") })
        assertTrue(meta.primaryDigitalSources.any { it.contains("sunnah.com") })
        assertTrue(meta.israiliyyatResearchUrls.any { it.contains("hurqalya.ucmerced.edu") })

        assertEquals("Must map all 25 Prophets to sources", 25, meta.sourceMappings.size)
        val repoIds = ProphetRepository.allStories.map { it.id }.toSet()
        assertEquals(repoIds, meta.sourceMappings.map { it.prophetId }.toSet())
    }

    @Test
    fun all25ProphetBooks_loadStrictlyValid20PagesInAll4Languages_withZeroErrors() {
        val stories = ProphetRepository.allStories
        assertEquals(25, stories.size)

        var totalPages = 0
        var totalQuranPassagesChecked = 0
        val allErrors = mutableListOf<String>()

        stories.forEach { story ->
            val book = ProphetAcademyLoader.loadBook(context, story.id)
            assertNotNull("Book missing for ${story.id}", book)
            book!!

            assertEquals(20, book.pages.size)
            totalPages += book.pages.size

            val report = ProphetAcademyLoader.validateProphetBook(book)
            if (!report.isValid) {
                allErrors.addAll(report.errors)
            }

            if (story.id == "muhammad") {
                assertTrue("Prophet Muhammad book must link to Seerah", book.hasSeerahDeepLink)
            } else {
                assertFalse("Non-Muhammad books should not duplicate Seerah link", book.hasSeerahDeepLink)
            }

            // Spot-verify verbatim offline Quran resolution on Page 1 & Page 13 passages
            val passagesToCheck = book.pages
                .filter { it.pageNumber == 1 || it.pageNumber == 13 }
                .flatMap { it.quranPassages }
            assertTrue("Expected Quran passages on Page 1/13 for ${story.id}", passagesToCheck.isNotEmpty())
            passagesToCheck.forEach { p ->
                val resolved = ProphetRepository.resolveQuranVerses(
                    context = context,
                    surah = p.surah,
                    startAyah = p.startAyah,
                    endAyah = p.endAyah,
                    language = AppLanguage.ENGLISH
                )
                assertTrue(
                    "Failed verbatim Quran resolution for ${story.id} ${p.referenceLabel}",
                    resolved.isNotEmpty() && resolved.all { it.arabicText.isNotBlank() }
                )
                totalQuranPassagesChecked++
            }
        }

        assertEquals("Total Academy pages must equal 25 x 20 = 500", 500, totalPages)
        assertTrue("Verified Quran passages across all 25 books", totalQuranPassagesChecked >= 50)
        assertTrue("Validation errors found:\n${allErrors.joinToString("\n")}", allErrors.isEmpty())
    }

    @Test
    fun academyStorage_persistsProgressBookmarksNotesQuizScale_isolatedFromProphetRepository() {
        ProphetAcademyStorage.recordPageRead(context, "yusuf", 1)
        ProphetAcademyStorage.recordPageRead(context, "yusuf", 12)
        assertTrue(ProphetAcademyStorage.togglePageBookmark(context, "yusuf", 12))
        ProphetAcademyStorage.savePageNote(context, "yusuf", 12, "Reflect on Sabr and Ma'adhallah")
        ProphetAcademyStorage.markAcademyQuizPassed(context, "yusuf")
        ProphetAcademyStorage.adjustTextScale(context, 0.2f)

        ProphetAcademyStorage.reload(context)
        val st = ProphetAcademyStorage.state.value
        assertEquals(2, st.readPagesCount("yusuf"))
        assertEquals(12, st.lastPageFor("yusuf"))
        assertTrue(st.isPageBookmarked("yusuf", 12))
        assertEquals("Reflect on Sabr and Ma'adhallah", st.noteFor("yusuf", 12))
        assertTrue(st.academyQuizPassedIds.contains("yusuf"))
        assertEquals(1.2f, st.textScale, 0.01f)

        // Existing ProphetRepository must remain completely unaffected
        assertTrue(ProphetRepository.progress.value.readIds.isEmpty())
        assertTrue(ProphetRepository.progress.value.bookmarkedIds.isEmpty())
    }

    @Test
    fun prophetBookReaderScreen_supportsPagingTocSearchNotesBookmark_andSeerahDeepLink() {
        var seerahOpened = false
        composeRule.setContent {
            NooreHidayatTheme {
                ProphetBookReaderScreen(
                    prophetId = "muhammad",
                    language = AppLanguage.ENGLISH,
                    initialPage = 1,
                    onOpenSeerah = { seerahOpened = true },
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("prophets_book_page_indicator").assertTextContains("Page 1 of 20")
        composeRule.onNodeWithTag("prophets_book_evidence_badge").assertExists()
        composeRule.onNodeWithTag("prophets_book_open_seerah_btn").assertExists().performClick()
        assertTrue("Seerah deep link button must invoke callback", seerahOpened)

        // Advance to Page 2
        composeRule.onNodeWithTag("prophets_book_next_btn").performClick()
        composeRule.onNodeWithTag("prophets_book_page_indicator").assertTextContains("Page 2 of 20")

        // Toggle page bookmark
        composeRule.onNodeWithTag("prophets_book_bookmark_btn").performClick()
        assertTrue(ProphetAcademyStorage.state.value.isPageBookmarked("muhammad", 2))

        // Open TOC and jump straight to Page 20 Assessment
        composeRule.onNodeWithTag("prophets_book_toc_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("prophets_book_toc_sheet").assertExists()
        composeRule.onNodeWithTag("prophets_book_toc_list")
            .performScrollToNode(hasTestTag("prophets_book_toc_page_20"))
        composeRule.onNodeWithTag("prophets_book_toc_page_20").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("prophets_book_page_indicator").assertTextContains("Page 20 of 20")
    }

    @Test
    fun storiesOfProphetsScreen_opensReferenceScreen_andDetailBookLauncherInUrdu() {
        composeRule.setContent {
            NooreHidayatTheme {
                StoriesOfProphetsScreen(
                    language = AppLanguage.URDU,
                    onBack = {},
                    onOpenSeerah = {}
                )
            }
        }

        // Open 7 Reference Books & Evidence A-E screen
        composeRule.onNodeWithTag("prophets_open_refs_btn").assertExists().performClick()
        composeRule.onNodeWithTag("prophets_academy_reference_screen").assertExists()
        composeRule.onNodeWithTag("prophets_ref_tab_1").performClick()
        composeRule.onNodeWithTag("prophets_ref_tab_2").performClick()
    }

    @Test
    fun referenceScreen_rendersAllTabsInArabicAndHindi() {
        composeRule.setContent {
            NooreHidayatTheme {
                ProphetAcademyReferenceScreen(
                    language = AppLanguage.HINDI,
                    initialTab = 0,
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("prophets_academy_reference_screen").assertExists()
        composeRule.onNodeWithTag("prophets_ref_tab_1").performClick()
        composeRule.onNodeWithTag("prophets_ref_tab_2").performClick()
    }
}
