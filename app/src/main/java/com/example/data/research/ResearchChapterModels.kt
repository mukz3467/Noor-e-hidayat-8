package com.example.data.research

import com.example.data.model.AppLanguage

data class ResearchLocalizedText(
    val ur: String = "",
    val en: String = "",
    val ar: String = "",
    val hi: String = ""
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> ur.ifBlank { en }
        AppLanguage.ENGLISH -> en.ifBlank { ur }
        AppLanguage.ARABIC -> ar.ifBlank { en.ifBlank { ur } }
        AppLanguage.HINDI -> hi.ifBlank { en.ifBlank { ur } }
    }
}

data class ResearchLocalizedList(
    val ur: List<String> = emptyList(),
    val en: List<String> = emptyList(),
    val ar: List<String> = emptyList(),
    val hi: List<String> = emptyList()
) {
    fun get(language: AppLanguage): List<String> = when (language) {
        AppLanguage.URDU -> ur.ifEmpty { en }
        AppLanguage.ENGLISH -> en.ifEmpty { ur }
        AppLanguage.ARABIC -> ar.ifEmpty { en.ifEmpty { ur } }
        AppLanguage.HINDI -> hi.ifEmpty { en.ifEmpty { ur } }
    }
}

data class ResearchSectionBlock(
    val number: Int,
    val heading: ResearchLocalizedText,
    val body: ResearchLocalizedText,
    val bullets: ResearchLocalizedList = ResearchLocalizedList(),
    val highlightBox: ResearchLocalizedText = ResearchLocalizedText()
)

data class ResearchAssessmentQuestion(
    val question: ResearchLocalizedText,
    val modelAnswer: ResearchLocalizedText
)

data class ResearchSourceLink(
    val title: String,
    val publisher: String,
    val url: String,
    val sourceType: String = "reference",
    val note: String = ""
)

data class ResearchChapter(
    val lessonId: String,
    val section: String,
    val title: ResearchLocalizedText,
    val subtitle: ResearchLocalizedText = ResearchLocalizedText(),
    val readingTimeMinutes: Int = 8,
    val urduWordCount: Int = 0,
    val researchMethodologyNote: ResearchLocalizedText = ResearchLocalizedText(),
    val sections: List<ResearchSectionBlock> = emptyList(),
    val assessmentQuestions: List<ResearchAssessmentQuestion> = emptyList(),
    val sources: List<ResearchSourceLink> = emptyList()
)

data class ResearchBatchFile(
    val version: Int = 1,
    val section: String = "",
    val batchId: String = "",
    val chapters: List<ResearchChapter> = emptyList()
)
