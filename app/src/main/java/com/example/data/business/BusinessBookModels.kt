package com.example.data.business

import com.example.data.model.AppLanguage

enum class BusinessBookCategory(val id: String, val itemType: String) {
    LESSON("lesson", "lesson"),
    CONTRACT("contract", "contract"),
    SECTOR("sector", "sector"),
    SPECIALIZED("specialized", "specialized");

    companion object {
        fun fromId(id: String?): BusinessBookCategory =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: LESSON
    }
}

enum class BusinessBookReviewStatus(val id: String) {
    COMPLETE_VERIFIED("COMPLETE_VERIFIED"),
    IN_PROGRESS_STAGED("IN_PROGRESS_STAGED");

    companion object {
        fun fromId(id: String?): BusinessBookReviewStatus =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: IN_PROGRESS_STAGED
    }
}

data class BusinessAcademicSource(
    val bookId: String,
    val title: String,
    val author: String,
    val publisherOrInstitution: String,
    val chapterOrStandard: String,
    val url: String
)

/**
 * Structured single page inside a 20-page Global Islamic Business Academy educational book.
 */
data class BusinessBookPage(
    val itemId: String,
    val category: BusinessBookCategory,
    val pageNumber: Int,
    val title: LocalizedText4,
    val contentUr: String,
    val contentEn: String,
    val contentAr: String,
    val contentHi: String,
    val keyConcepts: LocalizedList4,
    val practicalExample: LocalizedText4,
    val references: List<BusinessSourceRef>,
    val quranReferences: List<BusinessQuranRefSpec>,
    val hadithReferences: List<String>,
    val academicSources: List<BusinessAcademicSource>,
    val relatedTopics: List<String>,
    val reviewStatus: BusinessBookReviewStatus
) {
    fun contentFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> contentEn
        AppLanguage.URDU -> contentUr
        AppLanguage.ARABIC -> contentAr
        AppLanguage.HINDI -> contentHi
    }
}

/**
 * Full book document for a single academy item (20 sequential pages when COMPLETE_VERIFIED).
 */
data class BusinessBookDocument(
    val itemId: String,
    val category: BusinessBookCategory,
    val title: LocalizedText4,
    val subtitle: LocalizedText4,
    val totalPages: Int,
    val completionStatus: BusinessBookReviewStatus,
    val referenceVerificationStatus: String,
    val pages: List<BusinessBookPage>,
    val coreBooksUsed: List<BusinessAcademicSource>,
    val relatedItemIds: List<String>
) {
    val isComplete20PageBook: Boolean
        get() = completionStatus == BusinessBookReviewStatus.COMPLETE_VERIFIED && pages.size >= 20
}

/**
 * Completion manifest entry tracking every one of the 91 existing Business Academy items honestly.
 */
data class BusinessBookManifestEntry(
    val itemId: String,
    val category: BusinessBookCategory,
    val title: LocalizedText4,
    val urduPageCount: Int,
    val englishPageCount: Int,
    val arabicPageCount: Int,
    val hindiPageCount: Int,
    val referenceVerificationStatus: String,
    val completionStatus: BusinessBookReviewStatus,
    val bookAssetPath: String?
) {
    val isCompletedBook: Boolean
        get() = completionStatus == BusinessBookReviewStatus.COMPLETE_VERIFIED &&
            urduPageCount >= 20 &&
            englishPageCount >= 20 &&
            arabicPageCount >= 20 &&
            hindiPageCount >= 20
}

data class BusinessBookSearchHit(
    val pageNumber: Int,
    val pageTitle: String,
    val snippet: String
)

data class BusinessBookQualityReport(
    val isValid: Boolean,
    val errors: List<String>
)
