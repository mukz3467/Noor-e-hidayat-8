package com.example.data.learning

import com.example.data.model.AppLanguage

enum class LearningBookCompletionStatus(val id: String) {
    COMPLETE_VERIFIED("COMPLETE_VERIFIED"),
    IN_PROGRESS_STAGED("IN_PROGRESS_STAGED"),
    DRAFT("DRAFT");

    companion object {
        fun fromId(id: String?): LearningBookCompletionStatus =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: IN_PROGRESS_STAGED
    }
}

data class LearningLocalized4(
    val en: String,
    val ur: String,
    val ar: String = "",
    val hi: String = ""
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.URDU -> ur.ifBlank { en }
        AppLanguage.ARABIC -> ar.ifBlank { en }
        AppLanguage.HINDI -> hi.ifBlank { en }
    }
}

data class LearningLocalizedList4(
    val en: List<String>,
    val ur: List<String>,
    val ar: List<String> = emptyList(),
    val hi: List<String> = emptyList()
) {
    fun get(language: AppLanguage): List<String> = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.URDU -> ur.ifEmpty { en }
        AppLanguage.ARABIC -> ar.ifEmpty { en }
        AppLanguage.HINDI -> hi.ifEmpty { en }
    }
}

data class LearningAcademicReference(
    val bookId: String,
    val title: String,
    val author: String,
    val publisherOrInstitution: String,
    val chapterOrSection: String,
    val url: String = "",
    val accessNote: String = ""
)

data class LearningSourceLink(
    val title: String,
    val attribution: String,
    val url: String
)

data class LearningQuranRefSpec(
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int = startAyah,
    val contextExplanation: LearningLocalized4 = LearningLocalized4("", "")
)

data class LearningResolvedQuranCitation(
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int,
    val referenceLabel: String,
    val arabicText: String,
    val translationUr: String,
    val translationEn: String,
    val translationHi: String,
    val contextExplanation: LearningLocalized4
) {
    fun translationFor(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> translationUr
        AppLanguage.ENGLISH -> translationEn
        AppLanguage.HINDI -> translationHi
        AppLanguage.ARABIC -> ""
    }
}

data class LearningHadithCitation(
    val collection: String,
    val reference: String,
    val narrator: String,
    val grade: String,
    val text: LearningLocalized4
)

data class LearningBookPage(
    val lessonId: String,
    val stageId: String,
    val stageNumber: Int,
    val pageNumber: Int,
    val title: LearningLocalized4,
    val contentUr: String,
    val contentEn: String,
    val contentAr: String,
    val contentHi: String,
    val keyLessons: LearningLocalizedList4,
    val practicalExercise: LearningLocalized4,
    val reflectionPrompt: LearningLocalized4,
    val quranReferences: List<LearningQuranRefSpec>,
    val hadithReferences: List<LearningHadithCitation>,
    val academicReferences: List<LearningAcademicReference>,
    val sourceLinks: List<LearningSourceLink>,
    val relatedLessonIds: List<String>,
    val reviewStatus: LearningBookCompletionStatus = LearningBookCompletionStatus.COMPLETE_VERIFIED
) {
    fun contentFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> contentEn
        AppLanguage.URDU -> contentUr.ifBlank { contentEn }
        AppLanguage.ARABIC -> contentAr.ifBlank { contentEn }
        AppLanguage.HINDI -> contentHi.ifBlank { contentEn }
    }
}

data class LearningBookDocument(
    val lessonId: String,
    val stageId: String,
    val stageNumber: Int,
    val title: LearningLocalized4,
    val subtitle: LearningLocalized4,
    val totalPages: Int,
    val completionStatus: LearningBookCompletionStatus,
    val referencesVerified: Boolean,
    val audioAvailability: String,
    val riwayahNote: String,
    val pages: List<LearningBookPage>,
    val coreBooksUsed: List<LearningAcademicReference>,
    val relatedLessonIds: List<String>,
    val scholarlyDisclaimer: LearningLocalized4
)

data class LearningBookManifestEntry(
    val stageId: String,
    val stageNumber: Int,
    val lessonId: String,
    val lessonNumber: Int,
    val title: LearningLocalized4,
    val urduPageCount: Int,
    val englishPageCount: Int,
    val arabicPageCount: Int,
    val hindiPageCount: Int,
    val referencesVerified: Boolean,
    val audioAvailability: String,
    val reviewStatus: String,
    val completionStatus: LearningBookCompletionStatus,
    val mappedReferenceBooks: List<String>,
    val bookAssetPath: String?
) {
    val isCompleteVerified: Boolean
        get() = completionStatus == LearningBookCompletionStatus.COMPLETE_VERIFIED &&
            urduPageCount >= 20 &&
            englishPageCount >= 20 &&
            arabicPageCount >= 20 &&
            hindiPageCount >= 20 &&
            referencesVerified &&
            !bookAssetPath.isNullOrBlank()
}

data class SpecialExpansionRoadmapItem(
    val moduleId: String,
    val title: String,
    val currentScope: String,
    val targetScope: String,
    val architectureNotes: String,
    val honestyGuardrail: String
)

data class LearningBookSearchHit(
    val pageNumber: Int,
    val pageTitle: String,
    val snippet: String
)

data class LearningBookQualityReport(
    val isValid: Boolean,
    val errors: List<String>
)

data class LearningPageProgressRecord(
    val lessonId: String,
    val lastReadPage: Int,
    val pagesRead: Set<Int>,
    val totalPages: Int,
    val updatedAt: Long
)

data class LearningPageBookmarkRecord(
    val key: String,
    val lessonId: String,
    val pageNumber: Int,
    val pageTitle: String,
    val savedAt: Long
)

data class LearningPageNoteRecord(
    val key: String,
    val lessonId: String,
    val pageNumber: Int,
    val noteText: String,
    val updatedAt: Long
)
