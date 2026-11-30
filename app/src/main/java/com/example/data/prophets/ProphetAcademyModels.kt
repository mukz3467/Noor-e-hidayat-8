package com.example.data.prophets

import com.example.data.model.AppLanguage

/**
 * Five-tier evidence classification required for scholarly Qisas al-Anbiya study,
 * clearly distinguishing revelation from classical reports, Isra'iliyyat, and unverified lore.
 */
enum class EvidenceCategory(val code: String) {
    CATEGORY_A_QURAN("A"),
    CATEGORY_B_SAHIH_HADITH("B"),
    CATEGORY_C_SCHOLAR_REPORT("C"),
    CATEGORY_D_ISRAILIYYAT("D"),
    CATEGORY_E_UNVERIFIED("E");

    fun badgeLabel(lang: AppLanguage): String = when (this) {
        CATEGORY_A_QURAN -> when (lang) {
            AppLanguage.URDU -> "درجہ A: صریح قرآنی نص"
            AppLanguage.ARABIC -> "الفئة A: نص قرآني صريح"
            AppLanguage.HINDI -> "श्रेणी A: स्पष्ट क़ुरआनी प्रमाण"
            AppLanguage.ENGLISH -> "Category A: Explicit Quranic Text"
        }
        CATEGORY_B_SAHIH_HADITH -> when (lang) {
            AppLanguage.URDU -> "درجہ B: صحیح و مستند حدیث"
            AppLanguage.ARABIC -> "الفئة B: حديث نبوي صحيح"
            AppLanguage.HINDI -> "श्रेणी B: प्रामाणिक सहीह हदीस"
            AppLanguage.ENGLISH -> "Category B: Authentic Prophetic Hadith"
        }
        CATEGORY_C_SCHOLAR_REPORT -> when (lang) {
            AppLanguage.URDU -> "درجہ C: آثارِ صحابہ و سلف"
            AppLanguage.ARABIC -> "الفئة C: أقوال الصحابة والتابعين"
            AppLanguage.HINDI -> "श्रेणी C: सहाबा व पूर्व विद्वानों के कथन"
            AppLanguage.ENGLISH -> "Category C: Companion & Early Scholar Reports"
        }
        CATEGORY_D_ISRAILIYYAT -> when (lang) {
            AppLanguage.URDU -> "درجہ D: اسرائیلیات (نقد و وضاحت)"
            AppLanguage.ARABIC -> "الفئة D: الإسرائيليات (بيان ونقد)"
            AppLanguage.HINDI -> "श्रेणी D: इस्राईलियात (समीक्षा सहित)"
            AppLanguage.ENGLISH -> "Category D: Isra'iliyyat (Critically Examined)"
        }
        CATEGORY_E_UNVERIFIED -> when (lang) {
            AppLanguage.URDU -> "درجہ E: غیر مصدقہ تاریخی تفصیل"
            AppLanguage.ARABIC -> "الفئة E: تفاصيل تاريخية غير قطعية"
            AppLanguage.HINDI -> "श्रेणी E: अपुष्ट ऐतिहासिक विवरण"
            AppLanguage.ENGLISH -> "Category E: Unverified Historical Material"
        }
    }

    companion object {
        fun fromCode(raw: String): EvidenceCategory = when (raw.trim().uppercase()) {
            "A", "CATEGORY_A", "CATEGORY_A_QURAN" -> CATEGORY_A_QURAN
            "B", "CATEGORY_B", "CATEGORY_B_SAHIH_HADITH" -> CATEGORY_B_SAHIH_HADITH
            "C", "CATEGORY_C", "CATEGORY_C_SCHOLAR_REPORT" -> CATEGORY_C_SCHOLAR_REPORT
            "D", "CATEGORY_D", "CATEGORY_D_ISRAILIYYAT" -> CATEGORY_D_ISRAILIYYAT
            else -> CATEGORY_E_UNVERIFIED
        }
    }
}

data class ProphetLocalizedText(
    val en: String,
    val ur: String,
    val ar: String,
    val hi: String
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.URDU -> ur
        AppLanguage.ARABIC -> ar
        AppLanguage.HINDI -> hi
    }.ifBlank { en }
}

data class ProphetLocalizedList(
    val en: List<String>,
    val ur: List<String>,
    val ar: List<String>,
    val hi: List<String>
) {
    fun get(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.URDU -> ur
        AppLanguage.ARABIC -> ar
        AppLanguage.HINDI -> hi
    }.ifEmpty { en }
}

data class ProphetBookQuranPassage(
    val surah: Int,
    val startAyah: Int,
    val endAyah: Int,
    val tafsirBook: String,
    val tafsirAuthor: String,
    val tafsirSection: String,
    val arabicExplanation: String,
    val relevance: ProphetLocalizedText
) {
    val referenceLabel: String
        get() = if (startAyah == endAyah) "$surah:$startAyah" else "$surah:$startAyah-$endAyah"
}

data class ProphetBookHadithEntry(
    val collection: String,
    val bookOrChapter: String,
    val number: String,
    val grading: String,
    val arabicText: String,
    val translation: ProphetLocalizedText,
    val relevance: ProphetLocalizedText,
    val url: String
)

data class ProphetBookDuaEntry(
    val title: ProphetLocalizedText,
    val arabic: String,
    val transliteration: String,
    val translation: ProphetLocalizedText,
    val reference: String,
    val explanation: ProphetLocalizedText
)

data class ProphetHistoricalSourceRef(
    val book: String,
    val author: String,
    val section: String,
    val evidenceCategory: EvidenceCategory,
    val independentlyEstablished: Boolean,
    val url: String = ""
)

data class ProphetQaItem(
    val question: ProphetLocalizedText,
    val answer: ProphetLocalizedText
)

data class ProphetBookQuizItem(
    val question: ProphetLocalizedText,
    val options: ProphetLocalizedList,
    val correctIndex: Int,
    val explanation: ProphetLocalizedText
)

data class ProphetBookPage(
    val prophetId: String,
    val pageNumber: Int,
    val curriculumSection: String,
    val title: ProphetLocalizedText,
    val evidenceCategory: EvidenceCategory,
    val evidenceNote: ProphetLocalizedText,
    val contentEn: String,
    val contentUr: String,
    val contentAr: String,
    val contentHi: String,
    val keyTakeaways: ProphetLocalizedList,
    val tafsirComparison: ProphetLocalizedText,
    val practicalReflection: ProphetLocalizedText,
    val quranPassages: List<ProphetBookQuranPassage>,
    val hadithEntries: List<ProphetBookHadithEntry>,
    val historicalSources: List<ProphetHistoricalSourceRef>,
    val duas: List<ProphetBookDuaEntry>,
    val qaItems: List<ProphetQaItem>
) {
    fun contentFor(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> contentEn
        AppLanguage.URDU -> contentUr
        AppLanguage.ARABIC -> contentAr
        AppLanguage.HINDI -> contentHi
    }
}

data class ProphetAcademyBook(
    val prophetId: String,
    val orderNumber: Int,
    val arabicName: String,
    val name: ProphetLocalizedText,
    val subtitle: ProphetLocalizedText,
    val totalPages: Int,
    val hasSeerahDeepLink: Boolean,
    val coreReferences: List<String>,
    val evidenceSummary: ProphetLocalizedText,
    val pages: List<ProphetBookPage>,
    val assessmentQuiz: List<ProphetBookQuizItem>
)

data class QisasReferenceBookMeta(
    val id: String,
    val title: String,
    val author: String,
    val role: ProphetLocalizedText,
    val scholarlyCaution: ProphetLocalizedText,
    val urls: List<String>
)

data class QisasEvidenceCategoryGuide(
    val category: EvidenceCategory,
    val description: ProphetLocalizedText,
    val rule: ProphetLocalizedText
)

data class QisasSourceMappingRow(
    val prophetId: String,
    val prophetName: ProphetLocalizedText,
    val primarySources: String,
    val tafsirSources: String,
    val historicalNote: ProphetLocalizedText
)

data class QisasAcademyMeta(
    val referenceBooks: List<QisasReferenceBookMeta>,
    val primaryDigitalSources: List<String>,
    val israiliyyatResearchUrls: List<String>,
    val unverifiedStandardDisclaimer: ProphetLocalizedText,
    val evidenceGuides: List<QisasEvidenceCategoryGuide>,
    val sourceMappings: List<QisasSourceMappingRow>
)

data class ProphetBookSearchHit(
    val pageNumber: Int,
    val pageTitle: String,
    val snippet: String
)

data class ProphetBookValidationReport(
    val prophetId: String,
    val isValid: Boolean,
    val errors: List<String>
)
