package com.example

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.huqooq.*
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.repository.QuranData
import com.example.data.repository.UserPreferencesRepository
import com.example.ui.screens.huqooq.HuqooqAcademyScreen
import com.example.ui.theme.NooreHidayatTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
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
class HuqooqBookLibraryTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application
    private lateinit var inMemoryDb: HuqooqAcademyDatabase
    private lateinit var repository: HuqooqAcademyRepository

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        appContext.getSharedPreferences(UserPreferencesRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        QuranData.init(appContext)
        HuqooqBookContentLoader.clearCacheForTest()
        inMemoryDb = Room.inMemoryDatabaseBuilder(appContext, HuqooqAcademyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HuqooqAcademyRepository(inMemoryDb.huqooqDao())
    }

    @After
    fun tearDown() {
        inMemoryDb.close()
    }

    @Test
    fun manifestMatchesAll146ExistingTopics_andTracksCompletionHonestly() {
        val ready = HuqooqContentLoader.loadAll(appContext)
        val manifest = HuqooqBookContentLoader.loadManifest(appContext)

        assertEquals(146, ready.lessons.size)
        assertEquals(146, manifest.size)

        val catalogIds = ready.lessons.map { it.id }.toSet()
        val manifestIds = manifest.map { it.topicId }.toSet()
        assertEquals(catalogIds, manifestIds)

        // Department counts preserved exactly: 30 + 26 + 65 + 25 = 146
        assertEquals(30, manifest.count { it.department == HuqooqDepartment.RIGHTS_RESPONSIBILITIES })
        assertEquals(26, manifest.count { it.department == HuqooqDepartment.ILM_UL_FARAID })
        assertEquals(65, manifest.count { it.department == HuqooqDepartment.ISLAH_MUASHRA })
        assertEquals(25, manifest.count { it.department == HuqooqDepartment.AKHLAQ_ADAAB })

        val verified = manifest.filter { it.isCompleteVerified }
        val staged = manifest.filterNot { it.isCompleteVerified }
        assertEquals(146, verified.size)
        assertEquals(0, staged.size)

        // Every one of the 146 topics has verified 20-page 4-language metadata
        verified.forEach { entry ->
            assertEquals(HuqooqBookReviewStatus.COMPLETE_VERIFIED, entry.completionStatus)
            assertEquals(20, entry.englishPageCount)
            assertEquals(20, entry.urduPageCount)
            assertEquals(20, entry.arabicPageCount)
            assertEquals(20, entry.hindiPageCount)
        }
    }

    @Test
    fun rights01ParentsBook_passesStrict20Page4LanguageQualityValidationAndCitations() {
        val ready = HuqooqContentLoader.loadAll(appContext)
        val book = HuqooqBookContentLoader.loadBook(appContext, "rights_01_parents")
        assertNotNull("Expected rights_01_parents 20-page book to load offline", book)
        book!!

        assertEquals(20, book.pages.size)
        val report = HuqooqBookContentLoader.validateBookDocument(book)
        assertTrue(
            "Book validation errors: ${report.errors.joinToString("; ")}",
            report.isValid
        )

        // Every Hadith referenced across all 20 pages must exist in hadithCatalog
        book.pages.forEach { page ->
            page.hadithReferences.forEach { hid ->
                assertNotNull("Missing hadith $hid on page ${page.pageNumber}", ready.hadithCatalog[hid])
            }
            if (page.quranReferences.isNotEmpty()) {
                val resolved = HuqooqContentLoader.resolveQuranCitations(appContext, page.quranReferences)
                assertEquals(page.quranReferences.size, resolved.size)
                resolved.forEach { cit ->
                    assertTrue("Blank Arabic for ${cit.surahNumber}:${cit.startAyah}", cit.arabicText.isNotBlank())
                    assertTrue("Blank English for ${cit.surahNumber}:${cit.startAyah}", cit.englishTranslation.isNotBlank())
                    assertTrue("Blank Urdu for ${cit.surahNumber}:${cit.startAyah}", cit.urduTranslation.isNotBlank())
                }
            }
        }

        // In-book search works across all 4 languages
        assertTrue(HuqooqBookContentLoader.searchInBook(book, "Nafaqah", AppLanguage.ENGLISH).isNotEmpty())
        assertTrue(HuqooqBookContentLoader.searchInBook(book, "والدین", AppLanguage.URDU).isNotEmpty())
        assertTrue(HuqooqBookContentLoader.searchInBook(book, "الوالدين", AppLanguage.ARABIC).isNotEmpty())
        assertTrue(HuqooqBookContentLoader.searchInBook(book, "माता-पिता", AppLanguage.HINDI).isNotEmpty())

        // Verify representative gzipped 20-page books across all 4 departments pass strict validation
        val sampleTopicIds = listOf("rights_02_children", "faraid_01", "islah_01", "akhlaq_01")
        sampleTopicIds.forEach { topicId ->
            val sampleBook = HuqooqBookContentLoader.loadBook(appContext, topicId)
            assertNotNull("Expected 20-page gzipped book $topicId to load offline", sampleBook)
            sampleBook!!
            assertEquals(20, sampleBook.pages.size)
            val sampleReport = HuqooqBookContentLoader.validateBookDocument(sampleBook)
            assertTrue(
                "Validation errors for $topicId: ${sampleReport.errors.joinToString("; ")}",
                sampleReport.isValid
            )
        }
    }

    @Test
    fun roomMigration1To2_preservesAllV1DataAndPersistsPageProgressBookmarksNotes(): Unit = runBlocking {
        val dbFile = appContext.getDatabasePath("test_huqooq_migration_1_2.db")
        if (dbFile.exists()) dbFile.delete()
        dbFile.parentFile?.mkdirs()

        // Create authentic v1 SQLite database with pre-existing user records
        val v1Db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        v1Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `huqooq_progress` (
                `itemId` TEXT NOT NULL,
                `departmentId` TEXT NOT NULL,
                `isCompleted` INTEGER NOT NULL,
                `lastOpenedAt` INTEGER NOT NULL,
                `completedAt` INTEGER,
                PRIMARY KEY(`itemId`)
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `huqooq_bookmarks` (
                `itemId` TEXT NOT NULL,
                `departmentId` TEXT NOT NULL,
                `titleSnapshot` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                PRIMARY KEY(`itemId`)
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `huqooq_quiz_results` (
                `itemId` TEXT NOT NULL,
                `departmentId` TEXT NOT NULL,
                `score` INTEGER NOT NULL,
                `totalQuestions` INTEGER NOT NULL,
                `bestScore` INTEGER NOT NULL,
                `attemptedAt` INTEGER NOT NULL,
                PRIMARY KEY(`itemId`)
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `huqooq_academy_meta` (
                `id` TEXT NOT NULL,
                `lastViewedLessonId` TEXT,
                `lastViewedDepartmentId` TEXT,
                `lastViewedTitle` TEXT,
                `lessonTextScale` REAL NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        v1Db.execSQL("INSERT INTO huqooq_progress VALUES ('islah_01', 'dept_islah', 1, 1000, 1000)")
        v1Db.execSQL("INSERT INTO huqooq_bookmarks VALUES ('faraid_01', 'dept_faraid', 'Ilm-ul-Faraid', 1000)")
        v1Db.execSQL("INSERT INTO huqooq_quiz_results VALUES ('islah_01', 'dept_islah', 2, 2, 2, 1000)")
        v1Db.execSQL("INSERT INTO huqooq_academy_meta VALUES ('singleton', 'islah_01', 'dept_islah', 'Dowry', 1.3, 1000)")
        v1Db.version = 1
        v1Db.close()

        // Open via Room v2 with MIGRATION_1_2
        val migratedDb = Room.databaseBuilder(appContext, HuqooqAcademyDatabase::class.java, dbFile.name)
            .addMigrations(HuqooqAcademyDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        val migratedRepo = HuqooqAcademyRepository(migratedDb.huqooqDao())

        // Verify ALL v1 records survived migration intact
        assertTrue(migratedRepo.observeAllProgress().first().any { it.itemId == "islah_01" && it.isCompleted })
        assertTrue(migratedRepo.observeBookmarks().first().any { it.itemId == "faraid_01" })
        assertEquals(2, migratedRepo.observeQuizResults().first().first { it.itemId == "islah_01" }.bestScore)
        val meta = migratedRepo.observeMeta().first()
        assertEquals("islah_01", meta?.lastViewedLessonId)
        assertEquals(1.3f, meta?.lessonTextScale ?: 0f, 0.01f)

        // Write v2 page progress, page bookmark, and page note
        migratedRepo.recordPageRead("rights_01_parents", "dept_rights", 1, 20)
        migratedRepo.recordPageRead("rights_01_parents", "dept_rights", 15, 20)
        assertTrue(migratedRepo.togglePageBookmark("rights_01_parents", 15, "Modern Context"))
        migratedRepo.savePageNote("rights_01_parents", 15, "Call parents daily after Maghrib")
        migratedDb.close()

        // Reopen DB and verify v2 persistence survived restart
        val reopenedDb = Room.databaseBuilder(appContext, HuqooqAcademyDatabase::class.java, dbFile.name)
            .addMigrations(HuqooqAcademyDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        val reopenedRepo = HuqooqAcademyRepository(reopenedDb.huqooqDao())

        val pageProg = reopenedRepo.observeAllPageProgress().first().firstOrNull { it.topicId == "rights_01_parents" }
        assertNotNull(pageProg)
        assertEquals(15, pageProg!!.lastReadPage)
        assertEquals(setOf(1, 15), pageProg.pagesReadSet())
        assertEquals(10, pageProg.completionPercent())

        val pageBm = reopenedRepo.observeAllPageBookmarks().first().firstOrNull { it.bookmarkKey == "rights_01_parents:15" }
        assertNotNull(pageBm)

        val pageNote = reopenedRepo.observeAllPageNotes().first().firstOrNull { it.noteKey == "rights_01_parents:15" }
        assertEquals("Call parents daily after Maghrib", pageNote?.noteText)

        reopenedDb.close()
        dbFile.delete()
    }

    @Test
    fun bookReaderUi_endToEndNavigationTocSearchNotesLanguagesAndStagedNotice() {
        var activeLang by mutableStateOf(AppLanguage.ENGLISH)
        val vm = HuqooqAcademyViewModel(appContext, repository)

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                HuqooqAcademyScreen(
                    language = activeLang,
                    onBack = {},
                    vm = vm
                )
            }
        }

        runBlocking { delay(700) }
        composeRule.waitForIdle()

        // Hub Home displays verified 20-page books count (146 / 146)
        composeRule.onNodeWithTag("hq_library_books_summary")
            .assertIsDisplayed()
            .assertTextContains("146 / 146", substring = true)

        // Open Dept 1 -> open rights_01_parents
        composeRule.onNodeWithTag("hq_home_list").performScrollToNode(hasTestTag("huqooq_dept_rights"))
        composeRule.onNodeWithTag("huqooq_dept_rights").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hq_lesson_card_rights_01_parents").performClick()
        runBlocking { delay(500) }
        composeRule.waitForIdle()

        // 20-page book reader opens by default at Page 1 of 20
        composeRule.onNodeWithTag("hq_detail_mode_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("hq_book_page_indicator").assertTextContains("Page 1 of 20", substring = true)

        // Font-size button works cleanly
        composeRule.onNodeWithTag("hq_font_increase").performClick()
        composeRule.waitForIdle()

        // Next page -> Page 2 of 20
        composeRule.onNodeWithTag("hq_book_reader_list_rights_01_parents")
            .performScrollToNode(hasTestTag("hq_book_next_page_btn"))
        composeRule.onNodeWithTag("hq_book_next_page_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_book_reader_list_rights_01_parents")
            .performScrollToNode(hasTestTag("hq_book_page_indicator"))
        composeRule.onNodeWithTag("hq_book_page_indicator").assertTextContains("Page 2 of 20", substring = true)

        // Open TOC & Jump to Page 15
        composeRule.onNodeWithTag("hq_book_toc_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_book_toc_sheet").performScrollToNode(hasTestTag("hq_book_toc_page_15"))
        composeRule.onNodeWithTag("hq_book_toc_page_15").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_book_page_indicator").assertTextContains("15", substring = true)

        // Bookmark Page 15 & save a personal note
        composeRule.onNodeWithTag("hq_book_page_bookmark_btn").performClick()
        composeRule.onNodeWithTag("hq_book_reader_list_rights_01_parents")
            .performScrollToNode(hasTestTag("hq_book_page_note_input"))
        composeRule.onNodeWithTag("hq_book_page_note_input").performTextInput("Arrange sibling schedule")
        composeRule.onNodeWithTag("hq_book_page_note_save_btn").performClick()
        composeRule.waitForIdle()

        // Live switch global language across Urdu, Arabic, Hindi on Page 15
        composeRule.runOnIdle { activeLang = AppLanguage.URDU }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_book_reader_list_rights_01_parents")
            .performScrollToNode(hasTestTag("hq_book_page_indicator"))
        composeRule.onNodeWithTag("hq_book_page_indicator").assertTextContains("15", substring = true)

        composeRule.runOnIdle { activeLang = AppLanguage.ARABIC }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_book_page_indicator").assertTextContains("15", substring = true)

        composeRule.runOnIdle { activeLang = AppLanguage.HINDI }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_book_page_indicator").assertTextContains("15", substring = true)

        // Toggle back to Overview & Quiz mode cleanly
        composeRule.runOnIdle { activeLang = AppLanguage.ENGLISH }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_mode_tab_overview_quiz").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_lesson_detail_rights_01_parents").assertIsDisplayed()

        // Navigate back to Dept 1 & open rights_02_children -> verify full 20-page book reader opens directly (NO staged notice!)
        composeRule.runOnIdle { vm.navigateBack() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_lesson_card_rights_02_children").performClick()
        runBlocking { delay(500) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hq_staged_book_notice_card").assertDoesNotExist()
        composeRule.onNodeWithTag("hq_detail_mode_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("hq_book_page_indicator").assertTextContains("Page 1 of 20", substring = true)
    }
}
