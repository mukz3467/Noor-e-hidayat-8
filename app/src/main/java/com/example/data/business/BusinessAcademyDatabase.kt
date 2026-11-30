package com.example.data.business

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BusinessProgressEntity::class,
        BusinessQuizResultEntity::class,
        BusinessBookmarkEntity::class,
        BusinessNoteEntity::class,
        BusinessStartupProjectEntity::class,
        BusinessPageProgressEntity::class,
        BusinessPageBookmarkEntity::class,
        BusinessPageNoteEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BusinessAcademyDatabase : RoomDatabase() {
    abstract fun businessDao(): BusinessDao

    companion object {
        @Volatile
        private var INSTANCE: BusinessAcademyDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `business_page_progress` (
                        `itemId` TEXT NOT NULL,
                        `itemType` TEXT NOT NULL,
                        `lastReadPage` INTEGER NOT NULL,
                        `highestPageReached` INTEGER NOT NULL,
                        `pagesReadCsv` TEXT NOT NULL,
                        `totalPages` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`itemId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `business_page_bookmarks` (
                        `bookmarkKey` TEXT NOT NULL,
                        `itemId` TEXT NOT NULL,
                        `itemType` TEXT NOT NULL,
                        `pageNumber` INTEGER NOT NULL,
                        `pageTitleSnapshot` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`bookmarkKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `business_page_notes` (
                        `noteKey` TEXT NOT NULL,
                        `itemId` TEXT NOT NULL,
                        `itemType` TEXT NOT NULL,
                        `pageNumber` INTEGER NOT NULL,
                        `noteText` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`noteKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): BusinessAcademyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BusinessAcademyDatabase::class.java,
                    "noor_business_academy.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
