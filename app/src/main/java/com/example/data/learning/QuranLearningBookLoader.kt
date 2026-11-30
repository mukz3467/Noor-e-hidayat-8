package com.example.data.learning

import android.content.Context
import com.example.data.model.AppLanguage
import com.example.data.repository.QuranData
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads the 47-lesson Quran Learning Academy completion manifest, special expansion roadmap,
 * and individual 20-page 4-language educational book JSON documents offline.
 * Resolves Quranic verses verbatim from bundled QuranData without altering Arabic text,
 * and enforces strict academic & linguistic quality validation.
 */
object QuranLearningBookLoader {

    private const val MANIFEST_ASSET_PATH = "learning/books/book_manifest.json"

    @Volatile
    private var cachedManifest: List<LearningBookManifestEntry>? = null

    @Volatile
    private var cachedRoadmap: List<SpecialExpansionRoadmapItem>? = null

    private val bookCache = ConcurrentHashMap<String, LearningBookDocument>()
    private val quranCitationCache = ConcurrentHashMap<String, LearningResolvedQuranCitation>()

    fun clearCacheForTest() {
        cachedManifest = null
        cachedRoadmap = null
        bookCache.clear()
        quranCitationCache.clear()
    }

    fun loadManifest(context: Context?): List<LearningBookManifestEntry> {
        cachedManifest?.let { return it }
        synchronized(this) {
            cachedManifest?.let { return it }
            val text = readAssetTextOrNull(context, MANIFEST_ASSET_PATH) ?: return emptyList()
            val root = JSONObject(text)
            val arr = root.optJSONArray("lessons") ?: JSONArray()
            val list = ArrayList<LearningBookManifestEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    LearningBookManifestEntry(
                        stageId = o.getString("stageId"),
                        stageNumber = o.optInt("stageNumber", 1),
                        lessonId = o.getString("lessonId"),
                        lessonNumber = o.optInt("lessonNumber", 1),
                        title = parseLocalized4(o.optJSONObject("title")),
                        urduPageCount = o.optInt("urduPageCount", 0),
                        englishPageCount = o.optInt("englishPageCount", 0),
                        arabicPageCount = o.optInt("arabicPageCount", 0),
                        hindiPageCount = o.optInt("hindiPageCount", 0),
                        referencesVerified = o.optBoolean("referencesVerified", false),
                        audioAvailability = o.optString("audioAvailability", "TTS_AND_BUNDLED_QURAN"),
                        reviewStatus = o.optString("reviewStatus", "PENDING_STAGE_EXPANSION"),
                        completionStatus = LearningBookCompletionStatus.fromId(o.optString("completionStatus")),
                        mappedReferenceBooks = jsonArrayToStrings(o.optJSONArray("mappedReferenceBooks")),
                        bookAssetPath = o.optString("bookAssetPath", "").takeIf { it.isNotBlank() }
                    )
                )
            }
            cachedManifest = list
            return list
        }
    }

    fun loadManifestMap(context: Context?): Map<String, LearningBookManifestEntry> =
        loadManifest(context).associateBy { it.lessonId }

    fun loadSpecialExpansionRoadmap(context: Context?): List<SpecialExpansionRoadmapItem> {
        cachedRoadmap?.let { return it }
        synchronized(this) {
            cachedRoadmap?.let { return it }
            val text = readAssetTextOrNull(context, MANIFEST_ASSET_PATH) ?: return emptyList()
            val root = JSONObject(text)
            val arr = root.optJSONArray("specialExpansionRoadmap") ?: JSONArray()
            val list = ArrayList<SpecialExpansionRoadmapItem>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    SpecialExpansionRoadmapItem(
                        moduleId = o.optString("moduleId", ""),
                        title = o.optString("title", ""),
                        currentScope = o.optString("currentScope", ""),
                        targetScope = o.optString("targetScope", ""),
                        architectureNotes = o.optString("architectureNotes", ""),
                        honestyGuardrail = o.optString("honestyGuardrail", "")
                    )
                )
            }
            cachedRoadmap = list
            return list
        }
    }

    /**
     * Lazily loads a complete 20-page 4-language book document for [lessonId] if bundled & verified.
     */
    fun loadBook(context: Context?, lessonId: String): LearningBookDocument? {
        bookCache[lessonId]?.let { return it }
        val manifestEntry = loadManifestMap(context)[lessonId]
        val assetPath = manifestEntry?.bookAssetPath ?: "learning/books/$lessonId.json"
        val raw = readAssetTextOrNull(context, assetPath) ?: return null
        val parsed = parseBookDocument(JSONObject(raw))
        bookCache[lessonId] = parsed
        return parsed
    }

    /**
     * Resolves verbatim Quranic Arabic text and bundled translations directly from assets/quran/surah_*.json.
     * Never alters or machine-translates Arabic Quranic text.
     */
    fun resolveQuranCitations(
        context: Context?,
        specs: List<LearningQuranRefSpec>
    ): List<LearningResolvedQuranCitation> {
        if (specs.isEmpty()) return emptyList()
        return specs.map { spec ->
            val cacheKey = "${spec.surahNumber}:${spec.startAyah}-${spec.endAyah}"
            quranCitationCache[cacheKey]?.copy(contextExplanation = spec.contextExplanation)?.also {
                return@map it
            }

            val ayahs = QuranData.getAyahsForSurah(context, spec.surahNumber)
                .filter { it.ayahNumber in spec.startAyah..spec.endAyah }

            val arabicText = ayahs.joinToString(" ") { "(${it.ayahNumber}) ${it.textArabic}" }.trim()
            val urText = ayahs.joinToString(" ") { ayah ->
                val tr = ayah.translations.firstOrNull { it.language == AppLanguage.URDU }?.translationText.orEmpty()
                if (tr.isNotBlank()) "(${ayah.ayahNumber}) $tr" else ""
            }.trim()
            val enText = ayahs.joinToString(" ") { ayah ->
                val tr = ayah.translations.firstOrNull { it.language == AppLanguage.ENGLISH }?.translationText.orEmpty()
                if (tr.isNotBlank()) "(${ayah.ayahNumber}) $tr" else ""
            }.trim()
            val hiText = ayahs.joinToString(" ") { ayah ->
                val tr = ayah.translations.firstOrNull { it.language == AppLanguage.HINDI }?.translationText.orEmpty()
                if (tr.isNotBlank()) "(${ayah.ayahNumber}) $tr" else ""
            }.trim()

            val surahObj = QuranData.surahs.firstOrNull { it.number == spec.surahNumber }
            val surahLabel = surahObj?.nameEnglish ?: "Surah ${spec.surahNumber}"
            val rangeSuffix = if (spec.endAyah > spec.startAyah) {
                "${spec.startAyah}-${spec.endAyah}"
            } else {
                "${spec.startAyah}"
            }
            val citation = LearningResolvedQuranCitation(
                surahNumber = spec.surahNumber,
                startAyah = spec.startAyah,
                endAyah = spec.endAyah,
                referenceLabel = "Surah $surahLabel (${spec.surahNumber}:$rangeSuffix)",
                arabicText = arabicText,
                translationUr = urText,
                translationEn = enText,
                translationHi = hiText,
                contextExplanation = spec.contextExplanation
            )
            if (arabicText.isNotBlank()) {
                quranCitationCache[cacheKey] = citation
            }
            citation
        }
    }

    /**
     * Searches across all 20 pages of the currently opened book in the active language.
     */
    fun searchInBook(
        book: LearningBookDocument,
        query: String,
        language: AppLanguage
    ): List<LearningBookSearchHit> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val hits = mutableListOf<LearningBookSearchHit>()
        book.pages.forEach { page ->
            val title = page.title.get(language)
            val body = page.contentFor(language)
            val lessons = page.keyLessons.get(language).joinToString(" • ")
            val exercise = page.practicalExercise.get(language)
            val reflection = page.reflectionPrompt.get(language)
            val combined = "$title\n$body\n$lessons\n$exercise\n$reflection"
            val idx = combined.lowercase().indexOf(needle)
            if (idx >= 0) {
                val start = (idx - 45).coerceAtLeast(0)
                val end = (idx + needle.length + 75).coerceAtMost(combined.length)
                val rawSnippet = combined.substring(start, end).replace('\n', ' ').trim()
                val snippet = buildString {
                    if (start > 0) append("…")
                    append(rawSnippet)
                    if (end < combined.length) append("…")
                }
                hits.add(
                    LearningBookSearchHit(
                        pageNumber = page.pageNumber,
                        pageTitle = title,
                        snippet = snippet
                    )
                )
            }
        }
        return hits
    }

    /**
     * Strictly validates 20-page depth, 4-language script integrity (no Roman Urdu or English copying),
     * anti-duplication, sequential numbering, and reference integrity.
     */
    fun validateBookDocument(book: LearningBookDocument): LearningBookQualityReport {
        val errors = mutableListOf<String>()
        if (book.pages.size < 20) {
            errors.add("${book.lessonId}: expected at least 20 pages, found ${book.pages.size}")
        }
        val expectedSeq = (1..book.pages.size).toList()
        if (book.pages.map { it.pageNumber } != expectedSeq) {
            errors.add("${book.lessonId}: page numbers are not sequential 1..${book.pages.size}")
        }
        if (book.coreBooksUsed.isEmpty()) {
            errors.add("${book.lessonId}: missing coreBooksUsed bibliography")
        }

        val seenEnBodies = mutableSetOf<String>()
        val seenUrBodies = mutableSetOf<String>()
        val seenArBodies = mutableSetOf<String>()
        val seenHiBodies = mutableSetOf<String>()
        val seenParagraphsEn = mutableSetOf<String>()

        book.pages.forEach { page ->
            if (page.lessonId != book.lessonId) {
                errors.add("${book.lessonId} p.${page.pageNumber}: lessonId mismatch (${page.lessonId})")
            }
            if (page.contentEn.isBlank() || page.contentUr.isBlank() || page.contentAr.isBlank() || page.contentHi.isBlank()) {
                errors.add("${book.lessonId} p.${page.pageNumber}: blank language content")
            }
            if (page.contentUr.trim() == page.contentEn.trim()) {
                errors.add("${book.lessonId} p.${page.pageNumber}: Urdu content copied from English")
            }
            if (page.contentAr.trim() == page.contentEn.trim()) {
                errors.add("${book.lessonId} p.${page.pageNumber}: Arabic content copied from English")
            }
            if (page.contentHi.trim() == page.contentEn.trim()) {
                errors.add("${book.lessonId} p.${page.pageNumber}: Hindi content copied from English")
            }
            if (!containsArabicOrUrduScript(page.contentUr)) {
                errors.add("${book.lessonId} p.${page.pageNumber}: Urdu content missing Urdu script")
            }
            if (!containsArabicOrUrduScript(page.contentAr)) {
                errors.add("${book.lessonId} p.${page.pageNumber}: Arabic content missing Arabic script")
            }
            if (!containsDevanagariScript(page.contentHi)) {
                errors.add("${book.lessonId} p.${page.pageNumber}: Hindi content missing Devanagari script")
            }

            val enWords = wordCount(page.contentEn)
            val urWords = wordCount(page.contentUr)
            val arWords = wordCount(page.contentAr)
            val hiWords = wordCount(page.contentHi)
            if (enWords < 180) {
                errors.add("${book.lessonId} p.${page.pageNumber}: English page too short ($enWords words)")
            }
            if (urWords < 140) {
                errors.add("${book.lessonId} p.${page.pageNumber}: Urdu page too short ($urWords words)")
            }
            if (arWords < 120) {
                errors.add("${book.lessonId} p.${page.pageNumber}: Arabic page too short ($arWords words)")
            }
            if (hiWords < 140) {
                errors.add("${book.lessonId} p.${page.pageNumber}: Hindi page too short ($hiWords words)")
            }

            val normEn = normalizeForDupCheck(page.contentEn)
            val normUr = normalizeForDupCheck(page.contentUr)
            val normAr = normalizeForDupCheck(page.contentAr)
            val normHi = normalizeForDupCheck(page.contentHi)
            if (!seenEnBodies.add(normEn)) errors.add("${book.lessonId} p.${page.pageNumber}: duplicate English page")
            if (!seenUrBodies.add(normUr)) errors.add("${book.lessonId} p.${page.pageNumber}: duplicate Urdu page")
            if (!seenArBodies.add(normAr)) errors.add("${book.lessonId} p.${page.pageNumber}: duplicate Arabic page")
            if (!seenHiBodies.add(normHi)) errors.add("${book.lessonId} p.${page.pageNumber}: duplicate Hindi page")

            page.contentEn.split("\n\n").map { normalizeForDupCheck(it) }.filter { it.length > 90 }.forEach { para ->
                if (!seenParagraphsEn.add(para)) {
                    errors.add("${book.lessonId} p.${page.pageNumber}: repeated paragraph detected")
                }
            }

            if (page.academicReferences.isEmpty() && page.sourceLinks.isEmpty()) {
                errors.add("${book.lessonId} p.${page.pageNumber}: missing academic or primary source references")
            }
        }
        return LearningBookQualityReport(isValid = errors.isEmpty(), errors = errors)
    }

    private fun wordCount(text: String): Int =
        text.trim().split(Regex("\\s+")).count { it.isNotBlank() }

    private fun normalizeForDupCheck(text: String): String =
        text.trim().lowercase().replace(Regex("\\s+"), " ")

    private fun containsArabicOrUrduScript(text: String): Boolean =
        text.any { ch -> ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' }

    private fun containsDevanagariScript(text: String): Boolean =
        text.any { ch -> ch in '\u0900'..'\u097F' }

    private fun readAssetTextOrNull(context: Context?, assetPath: String): String? {
        if (context != null) {
            try {
                context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use {
                    return it.readText()
                }
            } catch (_: Exception) {
                // Fall through to local file lookup for JVM/Robolectric tests
            }
        }
        val candidates = listOf(
            File("app/src/main/assets/$assetPath"),
            File("src/main/assets/$assetPath")
        )
        for (file in candidates) {
            if (file.exists()) {
                return file.readText(Charsets.UTF_8)
            }
        }
        return null
    }

    private fun parseBookDocument(root: JSONObject): LearningBookDocument {
        val pagesArr = root.optJSONArray("pages") ?: JSONArray()
        val pages = ArrayList<LearningBookPage>(pagesArr.length())
        for (i in 0 until pagesArr.length()) {
            pages.add(parseBookPage(pagesArr.getJSONObject(i)))
        }
        pages.sortBy { it.pageNumber }
        return LearningBookDocument(
            lessonId = root.getString("lessonId"),
            stageId = root.optString("stageId", "stage_1"),
            stageNumber = root.optInt("stageNumber", 1),
            title = parseLocalized4(root.optJSONObject("title")),
            subtitle = parseLocalized4(root.optJSONObject("subtitle")),
            totalPages = root.optInt("totalPages", pages.size),
            completionStatus = LearningBookCompletionStatus.fromId(root.optString("completionStatus")),
            referencesVerified = root.optBoolean("referencesVerified", false),
            audioAvailability = root.optString("audioAvailability", "TTS_AND_BUNDLED_QURAN"),
            riwayahNote = root.optString("riwayahNote", ""),
            pages = pages,
            coreBooksUsed = parseAcademicReferences(root.optJSONArray("coreBooksUsed")),
            relatedLessonIds = jsonArrayToStrings(root.optJSONArray("relatedLessonIds")),
            scholarlyDisclaimer = parseLocalized4(root.optJSONObject("scholarlyDisclaimer"))
        )
    }

    private fun parseBookPage(o: JSONObject): LearningBookPage =
        LearningBookPage(
            lessonId = o.getString("lessonId"),
            stageId = o.optString("stageId", "stage_1"),
            stageNumber = o.optInt("stageNumber", 1),
            pageNumber = o.getInt("pageNumber"),
            title = parseLocalized4(o.optJSONObject("title")),
            contentUr = o.optString("contentUr", ""),
            contentEn = o.optString("contentEn", ""),
            contentAr = o.optString("contentAr", ""),
            contentHi = o.optString("contentHi", ""),
            keyLessons = parseLocalizedList4(o.optJSONObject("keyLessons")),
            practicalExercise = parseLocalized4(o.optJSONObject("practicalExercise")),
            reflectionPrompt = parseLocalized4(o.optJSONObject("reflectionPrompt")),
            quranReferences = parseQuranRefSpecs(o.optJSONArray("quranReferences")),
            hadithReferences = parseHadithCitations(o.optJSONArray("hadithReferences")),
            academicReferences = parseAcademicReferences(o.optJSONArray("academicReferences")),
            sourceLinks = parseSourceLinks(o.optJSONArray("sourceLinks")),
            relatedLessonIds = jsonArrayToStrings(o.optJSONArray("relatedLessonIds")),
            reviewStatus = LearningBookCompletionStatus.fromId(o.optString("reviewStatus"))
        )

    private fun parseAcademicReferences(arr: JSONArray?): List<LearningAcademicReference> {
        if (arr == null) return emptyList()
        val list = ArrayList<LearningAcademicReference>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                LearningAcademicReference(
                    bookId = o.optString("bookId", ""),
                    title = o.optString("title", ""),
                    author = o.optString("author", ""),
                    publisherOrInstitution = o.optString("publisherOrInstitution", ""),
                    chapterOrSection = o.optString("chapterOrSection", ""),
                    url = o.optString("url", ""),
                    accessNote = o.optString("accessNote", "")
                )
            )
        }
        return list
    }

    private fun parseSourceLinks(arr: JSONArray?): List<LearningSourceLink> {
        if (arr == null) return emptyList()
        val list = ArrayList<LearningSourceLink>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                LearningSourceLink(
                    title = o.optString("title", ""),
                    attribution = o.optString("attribution", ""),
                    url = o.optString("url", "")
                )
            )
        }
        return list
    }

    private fun parseQuranRefSpecs(arr: JSONArray?): List<LearningQuranRefSpec> {
        if (arr == null) return emptyList()
        val list = ArrayList<LearningQuranRefSpec>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                LearningQuranRefSpec(
                    surahNumber = o.getInt("surahNumber"),
                    startAyah = o.getInt("startAyah"),
                    endAyah = o.optInt("endAyah", o.getInt("startAyah")),
                    contextExplanation = parseLocalized4(o.optJSONObject("contextExplanation"))
                )
            )
        }
        return list
    }

    private fun parseHadithCitations(arr: JSONArray?): List<LearningHadithCitation> {
        if (arr == null) return emptyList()
        val list = ArrayList<LearningHadithCitation>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                LearningHadithCitation(
                    collection = o.optString("collection", ""),
                    reference = o.optString("reference", ""),
                    narrator = o.optString("narrator", ""),
                    grade = o.optString("grade", ""),
                    text = parseLocalized4(o.optJSONObject("text"))
                )
            )
        }
        return list
    }

    private fun parseLocalized4(obj: JSONObject?): LearningLocalized4 {
        if (obj == null) return LearningLocalized4("", "")
        return LearningLocalized4(
            en = obj.optString("en", ""),
            ur = obj.optString("ur", ""),
            ar = obj.optString("ar", ""),
            hi = obj.optString("hi", "")
        )
    }

    private fun parseLocalizedList4(obj: JSONObject?): LearningLocalizedList4 {
        if (obj == null) return LearningLocalizedList4(emptyList(), emptyList())
        return LearningLocalizedList4(
            en = jsonArrayToStrings(obj.optJSONArray("en")),
            ur = jsonArrayToStrings(obj.optJSONArray("ur")),
            ar = jsonArrayToStrings(obj.optJSONArray("ar")),
            hi = jsonArrayToStrings(obj.optJSONArray("hi"))
        )
    }

    private fun jsonArrayToStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val v = arr.optString(i, "")
            if (v.isNotBlank()) list.add(v)
        }
        return list
    }
}
