package com.example.data.hajj

import com.example.data.model.AppLanguage

enum class HajjDuaCategory(val id: String) {
    QURANIC("QURANIC"),
    AUTHENTIC_PROPHETIC("AUTHENTIC_PROPHETIC"),
    AUTHENTIC_GENERAL_DHIKR("AUTHENTIC_GENERAL_DHIKR"),
    PERMISSIBLE_PERSONAL("PERMISSIBLE_PERSONAL"),
    UNESTABLISHED_POPULAR_CLARIFICATION("UNESTABLISHED_POPULAR_CLARIFICATION");

    companion object {
        fun fromId(id: String?): HajjDuaCategory =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AUTHENTIC_PROPHETIC
    }
}

data class HajjQuranRefSpec(
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int = startAyah,
    val relevanceNote: LocalizedText = LocalizedText("", "", "", "")
)

data class HajjResolvedQuranCitation(
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int,
    val referenceLabel: String,
    val arabicText: String,
    val translationEn: String,
    val translationUr: String,
    val translationHi: String,
    val relevanceNote: LocalizedText
) {
    fun translationFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> translationEn
        AppLanguage.URDU -> translationUr
        AppLanguage.HINDI -> translationHi
        AppLanguage.ARABIC -> ""
    }
}

data class HajjHadithRef(
    val collection: String,
    val number: String,
    val grade: String,
    val arabicText: String,
    val translation: LocalizedText,
    val relevance: LocalizedText,
    val sourceUrl: String = ""
)

data class HajjLessonMadhhabSummary(
    val topic: LocalizedText,
    val hanafi: LocalizedText,
    val maliki: LocalizedText,
    val shafii: LocalizedText,
    val hanbali: LocalizedText,
    val evidenceAndCause: LocalizedText,
    val reference: String
) {
    fun viewFor(school: FiqhSchool, language: AppLanguage): String = when (school) {
        FiqhSchool.HANAFI -> "Hanafi: ${hanafi.get(language)}"
        FiqhSchool.MALIKI -> "Maliki: ${maliki.get(language)}"
        FiqhSchool.SHAFII -> "Shafi'i: ${shafii.get(language)}"
        FiqhSchool.HANBALI -> "Hanbali: ${hanbali.get(language)}"
        FiqhSchool.COMPARATIVE -> buildString {
            appendLine("• Hanafi: ${hanafi.get(language)}")
            appendLine("• Maliki: ${maliki.get(language)}")
            appendLine("• Shafi'i: ${shafii.get(language)}")
            append("• Hanbali: ${hanbali.get(language)}")
        }
    }
}

data class HajjAcademyLesson(
    val id: String,
    val stageNumber: Int,
    val moduleId: String,
    val moduleTitle: LocalizedText,
    val lessonNumber: Int,
    val title: LocalizedText,
    val summary: LocalizedText,
    val detailedExplanation: LocalizedText,
    val practicalGuidance: LocalizedText,
    val commonMistakes: LocalizedText,
    val specialCircumstances: LocalizedText,
    val quranRefs: List<HajjQuranRefSpec>,
    val hadithRefs: List<HajjHadithRef>,
    val madhhabNotes: List<HajjLessonMadhhabSummary>,
    val bookReferences: List<String>,
    val requiresScholarConsultation: Boolean = false
)

data class HajjAcademyStageMeta(
    val stageNumber: Int,
    val id: String,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val lessons: List<HajjAcademyLesson>
)

data class HajjComparativeFiqhIssue(
    val id: String,
    val category: LocalizedText,
    val issue: LocalizedText,
    val hanafi: LocalizedText,
    val maliki: LocalizedText,
    val shafii: LocalizedText,
    val hanbali: LocalizedText,
    val evidenceSummary: LocalizedText,
    val causeOfDisagreement: LocalizedText,
    val reference: String,
    val practicalConsequence: LocalizedText,
    val consultScholarNote: LocalizedText
)

data class HajjAcademyDuaEntry(
    val id: String,
    val orderIndex: Int,
    val category: HajjDuaCategory,
    val occasion: LocalizedText,
    val arabic: String,
    val transliteration: String,
    val translationEn: String,
    val translationUr: String,
    val arabicExplanation: String,
    val translationHi: String,
    val source: String,
    val grading: String,
    val sourceUrl: String,
    val linkedDuaDataId: String? = null,
    val scholarlyClarityNote: LocalizedText = LocalizedText("", "", "", "")
) {
    fun meaningFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> translationEn
        AppLanguage.URDU -> translationUr
        AppLanguage.ARABIC -> arabicExplanation
        AppLanguage.HINDI -> translationHi
    }
}

data class HajjReferenceBook(
    val id: String,
    val category: String,
    val title: String,
    val author: String,
    val publisherOrInstitution: String,
    val editionAndAccessNote: LocalizedText,
    val scholarlyRole: LocalizedText,
    val url: String
)

data class OfficialGovernmentNotice(
    val id: String,
    val authority: LocalizedText,
    val title: LocalizedText,
    val summary: LocalizedText,
    val sourceUrl: String,
    val lastVerifiedDate: String,
    val applicableSeason: String,
    val scopeOrEligibilityNote: LocalizedText,
    val confirmationNotice: LocalizedText
)

data class HajjAcademySearchResult(
    val kind: String,
    val id: String,
    val stageNumber: Int,
    val title: String,
    val snippet: String
)

data class HajjAcademyQualityReport(
    val isValid: Boolean,
    val totalLessons: Int,
    val totalFiqhIssues: Int,
    val totalDuas: Int,
    val totalReferenceBooks: Int,
    val totalOfficialNotices: Int,
    val errors: List<String>
)
