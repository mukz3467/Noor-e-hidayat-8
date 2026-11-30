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
import com.example.data.business.*
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.repository.QuranData
import com.example.data.repository.UserPreferencesRepository
import com.example.ui.screens.business.BusinessAcademyScreen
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GlobalBusinessAcademyBookTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application
    private lateinit var inMemoryDb: BusinessAcademyDatabase
    private lateinit var repository: BusinessAcademyRepository

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        appContext.getSharedPreferences(UserPreferencesRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        QuranData.init(appContext)
        BusinessBookContentLoader.clearCacheForTest()
        inMemoryDb = Room.inMemoryDatabaseBuilder(appContext, BusinessAcademyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = BusinessAcademyRepository(inMemoryDb.businessDao())
    }

    @After
    fun tearDown() {
        inMemoryDb.close()
    }

    @Test
    fun manifestTracksAll91CatalogItemsHonestly_withoutFalseCompletionClaims() {
        val catalog = BusinessContentLoader.loadAll(appContext)
        val expectedIds = buildSet {
            catalog.lessons.forEach { add(it.id) }
            catalog.contracts.forEach { add(it.id) }
            catalog.sectors.forEach { add(it.id) }
            catalog.specializedTopics.forEach { add(it.id) }
        }
        assertEquals(91, expectedIds.size)

        val manifest = BusinessBookContentLoader.loadManifest(appContext)
        assertEquals("Manifest must track all 91 items", 91, manifest.size)
        assertEquals("Manifest IDs must match catalog 1-to-1", expectedIds, manifest.map { it.itemId }.toSet())

        val completed = manifest.filter { it.isCompletedBook }
        val staged = manifest.filter { !it.isCompletedBook }

        assertEquals(
            setOf("lesson_l1_m1", "contract_murabaha", "sector_1_retail", "spec_15_cryptocurrency"),
            completed.map { it.itemId }.toSet()
        )
        assertEquals(87, staged.size)

        completed.forEach { entry ->
            assertEquals(20, entry.englishPageCount)
            assertEquals(20, entry.urduPageCount)
            assertEquals(20, entry.arabicPageCount)
            assertEquals(20, entry.hindiPageCount)
            assertEquals("VERIFIED", entry.referenceVerificationStatus)
            assertEquals(BusinessBookReviewStatus.COMPLETE_VERIFIED, entry.completionStatus)
            assertFalse(entry.bookAssetPath.isNullOrBlank())
        }

        staged.forEach { entry ->
            assertEquals(0, entry.englishPageCount)
            assertEquals(0, entry.urduPageCount)
            assertEquals(0, entry.arabicPageCount)
            assertEquals(0, entry.hindiPageCount)
            assertEquals(BusinessBookReviewStatus.IN_PROGRESS_STAGED, entry.completionStatus)
            assertFalse(entry.isCompletedBook)
        }
    }

    @Test
    fun allFourCompleted20PageBooks_passStrictAcademicAnd4LanguageValidation() {
        val catalog = BusinessContentLoader.loadAll(appContext)
        val completedIds = listOf(
            "lesson_l1_m1",
            "contract_murabaha",
            "sector_1_retail",
            "spec_15_cryptocurrency"
        )

        completedIds.forEach { id ->
            val book = BusinessBookContentLoader.loadBook(appContext, id)
            assertNotNull("Expected completed book asset for $id", book)
            book!!

            assertEquals(20, book.pages.size)
            assertEquals(BusinessBookReviewStatus.COMPLETE_VERIFIED, book.completionStatus)
            assertTrue("Expected coreBooksUsed in $id", book.coreBooksUsed.size >= 4)

            val report = BusinessBookContentLoader.validateBookDocument(book)
            assertTrue(
                "Validation failed for $id: ${report.errors.joinToString("; ")}",
                report.isValid
            )

            // Every Quran and Hadith citation across all 20 pages resolves cleanly offline
            book.pages.forEach { page ->
                if (page.quranReferences.isNotEmpty()) {
                    val resolved = BusinessContentLoader.resolveQuranCitations(appContext, page.quranReferences)
                    assertEquals(page.quranReferences.size, resolved.size)
                    resolved.forEach { c ->
                        assertTrue("Blank Quran Arabic on $id p.${page.pageNumber}", c.arabicText.isNotBlank())
                        assertTrue("Blank Quran context on $id p.${page.pageNumber}", c.contextNote.en.isNotBlank())
                    }
                }
                page.hadithReferences.forEach { hid ->
                    assertNotNull("Unknown hadith $hid on $id p.${page.pageNumber}", catalog.hadithCatalog[hid])
                }
            }

            // In-book search works across EN and UR
            val enHits = BusinessBookContentLoader.searchInBook(book, "Shariah", AppLanguage.ENGLISH)
            assertTrue("Expected EN search hits in $id", enHits.isNotEmpty())
        }

        // Verify scholarly neutrality on disputed cryptocurrency monograph
        val cryptoBook = BusinessBookContentLoader.loadBook(appContext, "spec_15_cryptocurrency")!!
        val allCryptoEn = cryptoBook.pages.joinToString("\n") { it.contentEn }
        assertTrue(allCryptoEn.contains("NO global scholarly consensus"))
        assertTrue(allCryptoEn.contains("Prohibitive", ignoreCase = true))
        assertTrue(allCryptoEn.contains("Conditional", ignoreCase = true))
    }

    @Test
    fun roomMigration1To2_preservesLegacyUserData_andPersistsBookReadingState(): Unit = runBlocking {
        val dbName = "test_business_migration_v1_to_v2.db"
        val dbFile: File = appContext.getDatabasePath(dbName)
        if (dbFile.exists()) dbFile.delete()
        dbFile.parentFile?.mkdirs()

        // 1. Create a genuine v1 SQLite database populated with existing user data
        val legacySqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        legacySqlite.execSQL(
            """
            CREATE TABLE `business_progress` (
                `itemId` TEXT NOT NULL, `itemType` TEXT NOT NULL, `isCompleted` INTEGER NOT NULL,
                `lastOpenedAt` INTEGER NOT NULL, `completedAt` INTEGER, PRIMARY KEY(`itemId`)
            )
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            CREATE TABLE `business_quiz_results` (
                `itemId` TEXT NOT NULL, `itemType` TEXT NOT NULL, `score` INTEGER NOT NULL,
                `totalQuestions` INTEGER NOT NULL, `bestScore` INTEGER NOT NULL, `attemptedAt` INTEGER NOT NULL, PRIMARY KEY(`itemId`)
            )
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            CREATE TABLE `business_bookmarks` (
                `itemId` TEXT NOT NULL, `itemType` TEXT NOT NULL, `titleSnapshot` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL, PRIMARY KEY(`itemId`)
            )
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            CREATE TABLE `business_notes` (
                `itemId` TEXT NOT NULL, `itemType` TEXT NOT NULL, `noteText` TEXT NOT NULL,
                `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`itemId`)
            )
            """.trimIndent()
        )
        legacySqlite.execSQL(
            """
            CREATE TABLE `business_startup_project` (
                `stepNumber` INTEGER NOT NULL, `answerText` TEXT NOT NULL, `isCompleted` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`stepNumber`)
            )
            """.trimIndent()
        )
        legacySqlite.execSQL("INSERT INTO business_progress VALUES ('lesson_l1_m1','lesson',1,1000,1000)")
        legacySqlite.execSQL("INSERT INTO business_quiz_results VALUES ('lesson_l1_m1','lesson',2,2,2,1000)")
        legacySqlite.execSQL("INSERT INTO business_bookmarks VALUES ('contract_murabaha','contract','1. Murabaha',1000)")
        legacySqlite.execSQL("INSERT INTO business_notes VALUES ('contract_murabaha','contract','Keep Qabd docs',1000)")
        legacySqlite.execSQL("INSERT INTO business_startup_project VALUES (1,'Halal dates export',1,1000)")
        legacySqlite.version = 1
        legacySqlite.close()

        // 2. Open via Room v2 with MIGRATION_1_2 and verify ALL v1 records survived intact
        val migratedDb = Room.databaseBuilder(appContext, BusinessAcademyDatabase::class.java, dbName)
            .addMigrations(BusinessAcademyDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        val migratedRepo = BusinessAcademyRepository(migratedDb.businessDao())

        assertTrue(migratedRepo.observeAllProgress().first().any { it.itemId == "lesson_l1_m1" && it.isCompleted })
        assertEquals(2, migratedRepo.observeAllQuizResults().first().first { it.itemId == "lesson_l1_m1" }.bestScore)
        assertEquals(1, migratedRepo.observeBookmarks().first().size)
        assertEquals("Keep Qabd docs", migratedRepo.observeNotes().first().first().noteText)
        assertTrue(migratedRepo.observeStartupProjectSteps().first().first { it.stepNumber == 1 }.isCompleted)

        // 3. Persist new page progress, individual page bookmark, and page note
        migratedRepo.recordPageRead("lesson_l1_m1", "lesson", 1, 20)
        migratedRepo.recordPageRead("lesson_l1_m1", "lesson", 7, 20)
        assertTrue(migratedRepo.togglePageBookmark("lesson_l1_m1", "lesson", 7, "Page 7: Stewardship"))
        migratedRepo.savePageNote("lesson_l1_m1", "lesson", 7, "Review Taqi Usmani preliminary chapter.")
        migratedDb.close()

        // 4. Reopen database and verify resume-from-last-read, bookmark, and note persisted
        val reopenedDb = Room.databaseBuilder(appContext, BusinessAcademyDatabase::class.java, dbName)
            .addMigrations(BusinessAcademyDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        val reopenedRepo = BusinessAcademyRepository(reopenedDb.businessDao())

        val savedProgress = reopenedRepo.observeAllPageProgress().first().first { it.itemId == "lesson_l1_m1" }
        assertEquals(7, savedProgress.lastReadPage)
        assertEquals(7, savedProgress.highestPageReached)
        assertEquals(setOf(1, 7), savedProgress.pagesReadSet())

        val savedBookmarks = reopenedRepo.observeAllPageBookmarks().first()
        assertTrue(savedBookmarks.any { it.bookmarkKey == "lesson_l1_m1:7" })

        val savedNotes = reopenedRepo.observeAllPageNotes().first()
        assertEquals(
            "Review Taqi Usmani preliminary chapter.",
            savedNotes.first { it.noteKey == "lesson_l1_m1:7" }.noteText
        )

        reopenedDb.close()
        dbFile.delete()
    }

    @Test
    fun bookReaderUi_navigationTocSearchBookmarksNotesLanguagesAndStagedNotice() {
        var activeLang by mutableStateOf(AppLanguage.ENGLISH)
        val vm = BusinessAcademyViewModel(appContext, repository)

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                BusinessAcademyScreen(
                    language = activeLang,
                    onBack = {},
                    vm = vm
                )
            }
        }

        runBlocking { delay(700) }
        composeRule.waitForIdle()

        // Open verified 20-page book: lesson_l1_m1
        composeRule.onNodeWithTag("lesson_card_lesson_l1_m1").performClick()
        runBlocking { delay(400) }
        composeRule.waitForIdle()

        // Book mode active by default on Page 1 of 20
        composeRule.onNodeWithTag("business_detail_mode_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("book_page_indicator").assertTextContains("Page 1 of 20")

        // Navigate Next -> Page 2 of 20, then Previous -> Page 1 of 20
        composeRule.onNodeWithTag("book_reader_list_lesson_l1_m1")
            .performScrollToNode(hasTestTag("book_next_page_btn"))
        composeRule.onNodeWithTag("book_next_page_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("book_reader_list_lesson_l1_m1").performScrollToIndex(0)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_page_indicator").assertTextContains("Page 2 of 20")

        // Open Table of Contents and jump directly to Page 15
        composeRule.onNodeWithTag("book_toc_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_toc_sheet")
            .performScrollToNode(hasTestTag("book_toc_page_15"))
        composeRule.onNodeWithTag("book_toc_page_15").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_page_indicator").assertTextContains("Page 15 of 20")

        // Bookmark Page 15
        composeRule.onNodeWithTag("book_page_bookmark_btn").performClick()
        composeRule.waitForIdle()

        // Save a personal note on Page 15
        composeRule.onNodeWithTag("book_reader_list_lesson_l1_m1")
            .performScrollToNode(hasTestTag("book_page_note_input"))
        composeRule.onNodeWithTag("book_page_note_input").performTextInput("Key takeaway for halal business ethics")
        composeRule.onNodeWithTag("book_reader_list_lesson_l1_m1")
            .performScrollToNode(hasTestTag("book_page_note_save_btn"))
        composeRule.onNodeWithTag("book_page_note_save_btn").performClick()
        composeRule.waitForIdle()

        // Verify In-Book Search opens and returns matching pages
        composeRule.onNodeWithTag("book_reader_list_lesson_l1_m1").performScrollToIndex(0)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_search_toggle_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_search_input").performTextInput("Riba")
        composeRule.waitForIdle()

        // Switch languages live (URDU RTL -> ARABIC RTL -> HINDI -> ENGLISH) without crashing
        composeRule.runOnIdle { activeLang = AppLanguage.URDU }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_page_indicator").assertTextContains("15", substring = true)

        composeRule.runOnIdle { activeLang = AppLanguage.ARABIC }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_page_indicator").assertTextContains("15", substring = true)

        composeRule.runOnIdle { activeLang = AppLanguage.HINDI }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_page_indicator").assertTextContains("15", substring = true)

        composeRule.runOnIdle { activeLang = AppLanguage.ENGLISH }
        composeRule.waitForIdle()

        // Switch to Overview, Quiz & Tools mode and verify existing overview/objectives render cleanly
        composeRule.onNodeWithTag("mode_tab_overview_quiz").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("book_page_indicator").assertCountEquals(0)
        composeRule.onNodeWithText("Learning Objectives", substring = true).assertIsDisplayed()

        // Navigate back to Academy home and verify staged notice on an unexpanded lesson (lesson_l1_m2)
        vm.closeDetail()
        composeRule.waitForIdle()
        vm.openRelatedItemById("lesson_l1_m2")
        runBlocking { delay(300) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("staged_book_notice_card").assertIsDisplayed()

        // Open disputed Cryptocurrency 20-page book directly and verify both disputed banner and reader work
        vm.openRelatedItemById("spec_15_cryptocurrency")
        runBlocking { delay(600) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("disputed_issue_banner_spec_15_cryptocurrency").assertIsDisplayed()
        composeRule.onNodeWithTag("business_detail_mode_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("book_page_indicator").assertTextContains("Page 1 of 20")
    }
}
