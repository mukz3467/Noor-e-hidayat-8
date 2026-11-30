package com.example.data.huqooq

import com.example.data.model.AppLanguage

enum class HuqooqBookReviewStatus(val id: String) {
    COMPLETE_VERIFIED("COMPLETE_VERIFIED"),
    IN_PROGRESS_STAGED("IN_PROGRESS_STAGED"),
    DRAFT("DRAFT");

    companion object {
        fun fromId(id: String?): HuqooqBookReviewStatus =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: IN_PROGRESS_STAGED
    }
}

data class HuqooqAcademicReference(
    val bookId: String,
    val title: String,
    val author: String,
    val publisherOrInstitution: String,
    val chapterOrSection: String,
    val url: String = "",
    val accessNote: String = ""
)

data class HuqooqBookPage(
    val topicId: String,
    val department: HuqooqDepartment,
    val pageNumber: Int,
    val title: HuqooqLocalized4,
    val contentUr: String,
    val contentEn: String,
    val contentAr: String,
    val contentHi: String,
    val keyLessons: HuqooqLocalizedList4,
    val dutiesAndBoundaries: HuqooqLocalized4,
    val practicalExample: HuqooqLocalized4,
    val quranReferences: List<HuqooqQuranRefSpec>,
    val hadithReferences: List<String>,
    val academicReferences: List<HuqooqAcademicReference>,
    val sourceLinks: List<HuqooqSourceLink>,
    val relatedTopicIds: List<String>,
    val reviewStatus: HuqooqBookReviewStatus = HuqooqBookReviewStatus.COMPLETE_VERIFIED
) {
    fun contentFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> contentEn
        AppLanguage.URDU -> contentUr.ifBlank { contentEn }
        AppLanguage.ARABIC -> contentAr.ifBlank { contentEn }
        AppLanguage.HINDI -> contentHi.ifBlank { contentEn }
    }
}

data class HuqooqBookDocument(
    val topicId: String,
    val department: HuqooqDepartment,
    val title: HuqooqLocalized4,
    val subtitle: HuqooqLocalized4,
    val totalPages: Int,
    val completionStatus: HuqooqBookReviewStatus,
    val referenceVerificationStatus: String,
    val pages: List<HuqooqBookPage>,
    val coreBooksUsed: List<HuqooqAcademicReference>,
    val relatedTopicIds: List<String>,
    val scholarlyDisclaimer: HuqooqLocalized4
)

data class HuqooqBookManifestEntry(
    val topicId: String,
    val department: HuqooqDepartment,
    val order: Int,
    val title: HuqooqLocalized4,
    val urduPageCount: Int,
    val englishPageCount: Int,
    val arabicPageCount: Int,
    val hindiPageCount: Int,
    val referenceVerificationStatus: String,
    val mappedReferenceBooks: List<String>,
    val completionStatus: HuqooqBookReviewStatus,
    val bookAssetPath: String?
) {
    val isCompleteVerified: Boolean
        get() = completionStatus == HuqooqBookReviewStatus.COMPLETE_VERIFIED &&
            urduPageCount >= 20 &&
            englishPageCount >= 20 &&
            arabicPageCount >= 20 &&
            hindiPageCount >= 20 &&
            !bookAssetPath.isNullOrBlank()
}

data class HuqooqBookSearchHit(
    val pageNumber: Int,
    val pageTitle: String,
    val snippet: String
)

data class HuqooqBookQualityReport(
    val isValid: Boolean,
    val errors: List<String>
)
