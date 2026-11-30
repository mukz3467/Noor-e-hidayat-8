package com.example.data.sins

import android.content.Context
import com.example.data.repository.QuranData
import java.util.Locale

/**
 * Offline repository for searching, filtering, reading, and bookmarking verified Islamic Sins
 * Encyclopedia entries and the dedicated Repentance & Reformation Library.
 */
object SinsEncyclopediaRepository {

    fun init(context: Context) {
        SinsPreferencesStore.init(context)
    }

    fun getAllSummaries(context: Context?): List<SinSummary> =
        SinsContentLoader.loadSummaries(context)

    fun getCategoryCounts(context: Context?): Map<SinCategory, Int> {
        val counts = LinkedHashMap<SinCategory, Int>()
        SinCategory.entries.forEach { counts[it] = 0 }
        getAllSummaries(context).forEach { summary ->
            val cat = summary.category
            counts[cat] = (counts[cat] ?: 0) + 1
        }
        return counts
    }

    fun getEntryDetail(context: Context?, sinId: String): SinEntry? =
        SinsContentLoader.loadEntryById(context, sinId)

    fun getHadithCitations(context: Context?, hadithIds: List<String>): List<SinHadithCitation> {
        if (hadithIds.isEmpty()) return emptyList()
        val catalog = SinsContentLoader.loadHadithCatalog(context)
        return hadithIds.mapNotNull { catalog[it] }
    }

    fun getQuranCitations(context: Context?, specs: List<SinQuranRefSpec>): List<SinQuranCitation> =
        SinsContentLoader.resolveQuranCitations(context, specs)

    fun getRepentanceTopics(context: Context?): List<RepentanceTopic> =
        SinsContentLoader.loadRepentanceTopics(context)

    fun getRelatedSummaries(context: Context?, entry: SinEntry): List<SinSummary> {
        val allById = getAllSummaries(context).associateBy { it.id }
        val explicit = entry.relatedSinIds.mapNotNull { allById[it] }.filter { it.id != entry.id }
        if (explicit.isNotEmpty()) return explicit
        return getAllSummaries(context)
            .filter { it.categoryId == entry.categoryId && it.id != entry.id }
            .take(4)
    }

    /**
     * Full offline search across Urdu, Arabic, English, Hindi names, category names,
     * short definitions, Quran references (Surah:Ayah & Surah names), and Hadith numbers/collections.
     */
    fun searchAndFilter(
        context: Context?,
        query: String,
        categoryFilter: SinCategory? = null,
        classificationFilter: SinClassification? = null
    ): List<SinSummary> {
        val summaries = getAllSummaries(context)
        val q = query.trim().lowercase(Locale.ROOT)
        val hadithCatalog = if (q.isNotEmpty()) SinsContentLoader.loadHadithCatalog(context) else emptyMap()

        return summaries.filter { item ->
            val matchesCategory = categoryFilter == null || item.categoryId == categoryFilter.id
            if (!matchesCategory) return@filter false

            val matchesClass = classificationFilter == null || item.classification == classificationFilter
            if (!matchesClass) return@filter false

            if (q.isEmpty()) return@filter true

            val cat = item.category
            val quranMeta = item.quranRefTags.joinToString(" ") { ref ->
                val surahNum = ref.substringBefore(':').toIntOrNull()
                val surah = surahNum?.let { n -> QuranData.surahs.firstOrNull { it.number == n } }
                if (surah != null) {
                    "$ref ${surah.nameEnglish} ${surah.nameUrdu} ${surah.nameArabic} ${surah.nameHindi}"
                } else {
                    ref
                }
            }
            val hadithMeta = item.hadithIds.mapNotNull { hadithCatalog[it] }.joinToString(" ") { h ->
                "${h.id} ${h.collection} ${h.hadithNumber} ${h.bookName} ${h.narrator}"
            }

            val haystack = buildString {
                append(item.urduName).append(' ')
                append(item.arabicName).append(' ')
                append(item.englishName).append(' ')
                append(item.hindiName).append(' ')
                append(cat.urduName).append(' ')
                append(cat.englishName).append(' ')
                append(cat.arabicName).append(' ')
                append(cat.hindiName).append(' ')
                append(item.subcategoryLabel.ur).append(' ')
                append(item.subcategoryLabel.en).append(' ')
                append(item.subcategoryLabel.ar).append(' ')
                append(item.shortDefinition.ur).append(' ')
                append(item.shortDefinition.en).append(' ')
                append(item.shortDefinition.ar).append(' ')
                append(quranMeta).append(' ')
                append(hadithMeta)
            }.lowercase(Locale.ROOT)

            haystack.contains(q)
        }
    }
}
