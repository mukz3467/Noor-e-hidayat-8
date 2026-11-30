package com.example.data.huqooq

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "huqooq_progress")
data class HuqooqProgressEntity(
    @PrimaryKey val itemId: String,
    val departmentId: String,
    val isCompleted: Boolean = false,
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(tableName = "huqooq_bookmarks")
data class HuqooqBookmarkEntity(
    @PrimaryKey val itemId: String,
    val departmentId: String,
    val titleSnapshot: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "huqooq_quiz_results")
data class HuqooqQuizResultEntity(
    @PrimaryKey val itemId: String,
    val departmentId: String,
    val score: Int,
    val totalQuestions: Int,
    val bestScore: Int,
    val attemptedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "huqooq_academy_meta")
data class HuqooqAcademyMetaEntity(
    @PrimaryKey val id: String = "singleton",
    val lastViewedLessonId: String? = null,
    val lastViewedDepartmentId: String? = null,
    val lastViewedTitle: String? = null,
    val lessonTextScale: Float = 1.0f,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Tracks page-level reading progress & resume state for every 20-page Huqooq-ul-Ibad educational book.
 */
@Entity(tableName = "huqooq_page_progress")
data class HuqooqPageProgressEntity(
    @PrimaryKey val topicId: String,
    val departmentId: String,
    val lastReadPage: Int = 1,
    val totalPages: Int = 20,
    val pagesReadCsv: String = "1",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun pagesReadSet(): Set<Int> =
        pagesReadCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    fun completionPercent(): Int {
        if (totalPages <= 0) return 0
        return ((pagesReadSet().size.coerceAtMost(totalPages) * 100f) / totalPages).toInt()
    }
}

/**
 * Individual page-level bookmarks inside a 20-page Huqooq-ul-Ibad book (bookmarkKey = "$topicId:$pageNumber").
 */
@Entity(tableName = "huqooq_page_bookmarks")
data class HuqooqPageBookmarkEntity(
    @PrimaryKey val bookmarkKey: String,
    val topicId: String,
    val pageNumber: Int,
    val pageTitleSnapshot: String,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Individual page-level personal reflection notes inside a 20-page book (noteKey = "$topicId:$pageNumber").
 */
@Entity(tableName = "huqooq_page_notes")
data class HuqooqPageNoteEntity(
    @PrimaryKey val noteKey: String,
    val topicId: String,
    val pageNumber: Int,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface HuqooqDao {
    @Query("SELECT * FROM huqooq_progress ORDER BY lastOpenedAt DESC")
    fun observeAllProgress(): Flow<List<HuqooqProgressEntity>>

    @Query("SELECT * FROM huqooq_progress WHERE itemId = :itemId LIMIT 1")
    suspend fun getProgressById(itemId: String): HuqooqProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entry: HuqooqProgressEntity)

    @Query("SELECT * FROM huqooq_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<HuqooqBookmarkEntity>>

    @Query("SELECT * FROM huqooq_bookmarks WHERE itemId = :itemId LIMIT 1")
    suspend fun getBookmarkById(itemId: String): HuqooqBookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: HuqooqBookmarkEntity)

    @Query("DELETE FROM huqooq_bookmarks WHERE itemId = :itemId")
    suspend fun deleteBookmarkById(itemId: String)

    @Query("SELECT * FROM huqooq_quiz_results ORDER BY attemptedAt DESC")
    fun observeQuizResults(): Flow<List<HuqooqQuizResultEntity>>

    @Query("SELECT * FROM huqooq_quiz_results WHERE itemId = :itemId LIMIT 1")
    suspend fun getQuizResultById(itemId: String): HuqooqQuizResultEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuizResult(result: HuqooqQuizResultEntity)

    @Query("SELECT * FROM huqooq_academy_meta WHERE id = 'singleton' LIMIT 1")
    fun observeMeta(): Flow<HuqooqAcademyMetaEntity?>

    @Query("SELECT * FROM huqooq_academy_meta WHERE id = 'singleton' LIMIT 1")
    suspend fun getMeta(): HuqooqAcademyMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(meta: HuqooqAcademyMetaEntity)

    // --- Version 2: 20-Page Book Reader Persistence ---

    @Query("SELECT * FROM huqooq_page_progress ORDER BY updatedAt DESC")
    fun observeAllPageProgress(): Flow<List<HuqooqPageProgressEntity>>

    @Query("SELECT * FROM huqooq_page_progress WHERE topicId = :topicId LIMIT 1")
    suspend fun getPageProgressByTopicId(topicId: String): HuqooqPageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPageProgress(entry: HuqooqPageProgressEntity)

    @Query("SELECT * FROM huqooq_page_bookmarks ORDER BY createdAt DESC")
    fun observeAllPageBookmarks(): Flow<List<HuqooqPageBookmarkEntity>>

    @Query("SELECT * FROM huqooq_page_bookmarks WHERE bookmarkKey = :bookmarkKey LIMIT 1")
    suspend fun getPageBookmarkByKey(bookmarkKey: String): HuqooqPageBookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPageBookmark(bookmark: HuqooqPageBookmarkEntity)

    @Query("DELETE FROM huqooq_page_bookmarks WHERE bookmarkKey = :bookmarkKey")
    suspend fun deletePageBookmarkByKey(bookmarkKey: String)

    @Query("SELECT * FROM huqooq_page_notes ORDER BY updatedAt DESC")
    fun observeAllPageNotes(): Flow<List<HuqooqPageNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPageNote(note: HuqooqPageNoteEntity)

    @Query("DELETE FROM huqooq_page_notes WHERE noteKey = :noteKey")
    suspend fun deletePageNoteByKey(noteKey: String)
}

@Database(
    entities = [
        HuqooqProgressEntity::class,
        HuqooqBookmarkEntity::class,
        HuqooqQuizResultEntity::class,
        HuqooqAcademyMetaEntity::class,
        HuqooqPageProgressEntity::class,
        HuqooqPageBookmarkEntity::class,
        HuqooqPageNoteEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class HuqooqAcademyDatabase : RoomDatabase() {
    abstract fun huqooqDao(): HuqooqDao

    companion object {
        @Volatile
        private var INSTANCE: HuqooqAcademyDatabase? = null

        /**
         * Non-destructive migration from v1 to v2 preserving all existing user progress,
         * bookmarks, quiz scores, and font-size preferences while adding 20-page book tracking.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `huqooq_page_progress` (
                        `topicId` TEXT NOT NULL,
                        `departmentId` TEXT NOT NULL,
                        `lastReadPage` INTEGER NOT NULL,
                        `totalPages` INTEGER NOT NULL,
                        `pagesReadCsv` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`topicId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `huqooq_page_bookmarks` (
                        `bookmarkKey` TEXT NOT NULL,
                        `topicId` TEXT NOT NULL,
                        `pageNumber` INTEGER NOT NULL,
                        `pageTitleSnapshot` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`bookmarkKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `huqooq_page_notes` (
                        `noteKey` TEXT NOT NULL,
                        `topicId` TEXT NOT NULL,
                        `pageNumber` INTEGER NOT NULL,
                        `noteText` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`noteKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): HuqooqAcademyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HuqooqAcademyDatabase::class.java,
                    "noor_huqooq_academy.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
