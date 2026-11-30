package com.example.data.business

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_progress")
data class BusinessProgressEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // "lesson", "contract", "sector", "specialized"
    val isCompleted: Boolean = false,
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(tableName = "business_quiz_results")
data class BusinessQuizResultEntity(
    @PrimaryKey val itemId: String,
    val itemType: String,
    val score: Int,
    val totalQuestions: Int,
    val bestScore: Int,
    val attemptedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "business_bookmarks")
data class BusinessBookmarkEntity(
    @PrimaryKey val itemId: String,
    val itemType: String,
    val titleSnapshot: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "business_notes")
data class BusinessNoteEntity(
    @PrimaryKey val itemId: String,
    val itemType: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Module 24 — Complete 13-Step Halal Business Startup Project persisted locally offline.
 */
@Entity(tableName = "business_startup_project")
data class BusinessStartupProjectEntity(
    @PrimaryKey val stepNumber: Int, // 1..13
    val answerText: String,
    val isCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Page-wise reading progress for 20-page books (persists resume page and reading percentage).
 */
@Entity(tableName = "business_page_progress")
data class BusinessPageProgressEntity(
    @PrimaryKey val itemId: String,
    val itemType: String,
    val lastReadPage: Int = 1,
    val highestPageReached: Int = 1,
    val pagesReadCsv: String = "1",
    val totalPages: Int = 20,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun pagesReadSet(): Set<Int> =
        pagesReadCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    fun progressPercent(): Int {
        if (totalPages <= 0) return 0
        val count = pagesReadSet().size.coerceIn(0, totalPages)
        return ((count * 100f) / totalPages).toInt().coerceIn(0, 100)
    }
}

/**
 * Individual page bookmarks inside any 20-page book (key = "$itemId:$pageNumber").
 */
@Entity(tableName = "business_page_bookmarks")
data class BusinessPageBookmarkEntity(
    @PrimaryKey val bookmarkKey: String,
    val itemId: String,
    val itemType: String,
    val pageNumber: Int,
    val pageTitleSnapshot: String,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Personal study notes attached to an individual page of any 20-page book (key = "$itemId:$pageNumber").
 */
@Entity(tableName = "business_page_notes")
data class BusinessPageNoteEntity(
    @PrimaryKey val noteKey: String,
    val itemId: String,
    val itemType: String,
    val pageNumber: Int,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)
