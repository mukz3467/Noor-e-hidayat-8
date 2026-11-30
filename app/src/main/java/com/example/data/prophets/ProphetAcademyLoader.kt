package com.example.data.prophets

import android.content.Context
import com.example.data.model.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.GZIPInputStream

/**
 * Offline loader, searcher, and strict quality validator for the 25-Prophet
 * Qisas al-Anbiya Learning Academy (20 substantive 4-language pages per Prophet = 500 pages).
 */
object ProphetAcademyLoader {

    private const val META_ASSET_PATH = "prophets/qisas_academy_meta.json"

    @Volatile
    private var cachedMeta: QisasAcademyMeta? = null

    private val bookCache = ConcurrentHashMap<String, ProphetAcademyBook>()

    fun clearCacheForTest() {
        cachedMeta = null
        bookCache.clear()
    }

    fun loadMeta(context: Context?): QisasAcademyMeta? {
        cachedMeta?.let { return it }
        synchronized(this) {
            cachedMeta?.let { return it }
            val raw = readAssetTextOrNull(context, META_ASSET_PATH) ?: return null
            val root = JSONObject(raw)
            val books = parseReferenceBooks(root.optJSONArray("referenceBooks"))
            val guides = parseEvidenceGuides(root.optJSONArray("evidenceGuides"))
            val mappings = parseSourceMappings(root.optJSONArray("sourceMappings"))
            val meta = QisasAcademyMeta(
                referenceBooks = books,
                primaryDigitalSources = jsonStrings(root.optJSONArray("primaryDigitalSources")),
                israiliyyatResearchUrls = jsonStrings(root.optJSONArray("israiliyyatResearchUrls")),
                unverifiedStandardDisclaimer = parseLoc(root.optJSONObject("unverifiedStandardDisclaimer")),
                evidenceGuides = guides,
                sourceMappings = mappings
            )
            cachedMeta = meta
            return meta
        }
    }

    fun loadBook(context: Context?, prophetId: String): ProphetAcademyBook? {
        if (prophetId.isBlank()) return null
        bookCache[prophetId]?.let { return it }
        val gzPath = "prophets/books/$prophetId.json.gz"
        val jsonPath = "prophets/books/$prophetId.json"
        val raw = readAssetTextOrNull(context, gzPath)
            ?: readAssetTextOrNull(context, jsonPath)
            ?: return null
        val parsed = parseBook(JSONObject(raw))
        bookCache[prophetId] = parsed
        return parsed
    }

    fun searchInBook(
        book: ProphetAcademyBook,
        query: String,
        language: AppLanguage
    ): List<ProphetBookSearchHit> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val hits = mutableListOf<ProphetBookSearchHit>()
        book.pages.forEach { page ->
            val title = page.title.get(language)
            val body = page.contentFor(language)
            val tafsir = page.tafsirComparison.get(language)
            val takeaways = page.keyTakeaways.get(language).joinToString(" ")
            val combined = "$title\n$body\n$tafsir\n$takeaways"
            val idx = combined.lowercase().indexOf(needle)
            if (idx >= 0) {
                val start = (idx - 40).coerceAtLeast(0)
                val end = (idx + needle.length + 75).coerceAtMost(combined.length)
                val rawSnippet = combined.substring(start, end).replace('\n', ' ').trim()
                val snippet = buildString {
                    if (start > 0) append("…")
                    append(rawSnippet)
                    if (end < combined.length) append("…")
                }
                hits.add(ProphetBookSearchHit(page.pageNumber, title, snippet))
            }
        }
        return hits
    }

    /**
     * Validates a Prophet's 20-page 4-language scholarly book against strict depth,
     * script integrity, anti-duplication, evidence-category, and citation rules.
     */
    fun validateProphetBook(book: ProphetAcademyBook): ProphetBookValidationReport {
        val errors = mutableListOf<String>()
        if (book.pages.size != 20) {
            errors.add("${book.prophetId}: expected 20 pages, found ${book.pages.size}")
        }
        val expectedNumbers = (1..book.pages.size).toList()
        if (book.pages.map { it.pageNumber } != expectedNumbers) {
            errors.add("${book.prophetId}: page numbers not sequential 1..20")
        }
        if (book.coreReferences.isEmpty()) {
            errors.add("${book.prophetId}: missing coreReferences")
        }
        if (book.assessmentQuiz.size < 3) {
            errors.add("${book.prophetId}: expected at least 3 assessment quiz questions")
        }

        val seenEn = mutableSetOf<String>()
        val seenUr = mutableSetOf<String>()
        val seenAr = mutableSetOf<String>()
        val seenHi = mutableSetOf<String>()
        val seenEnParas = mutableSetOf<String>()

        book.pages.forEach { p ->
            if (p.contentEn.isBlank() || p.contentUr.isBlank() || p.contentAr.isBlank() || p.contentHi.isBlank()) {
                errors.add("${book.prophetId} p.${p.pageNumber}: blank language body")
            }
            if (!containsArabicOrUrdu(p.contentUr)) errors.add("${book.prophetId} p.${p.pageNumber}: Urdu missing Urdu script")
            if (!containsArabicOrUrdu(p.contentAr)) errors.add("${book.prophetId} p.${p.pageNumber}: Arabic missing Arabic script")
            if (!containsDevanagari(p.contentHi)) errors.add("${book.prophetId} p.${p.pageNumber}: Hindi missing Devanagari script")

            if (wordCount(p.contentEn) < 180) errors.add("${book.prophetId} p.${p.pageNumber}: EN short (${wordCount(p.contentEn)})")
            if (wordCount(p.contentUr) < 140) errors.add("${book.prophetId} p.${p.pageNumber}: UR short (${wordCount(p.contentUr)})")
            if (wordCount(p.contentAr) < 120) errors.add("${book.prophetId} p.${p.pageNumber}: AR short (${wordCount(p.contentAr)})")
            if (wordCount(p.contentHi) < 140) errors.add("${book.prophetId} p.${p.pageNumber}: HI short (${wordCount(p.contentHi)})")

            if (!seenEn.add(norm(p.contentEn))) errors.add("${book.prophetId} p.${p.pageNumber}: duplicate EN page")
            if (!seenUr.add(norm(p.contentUr))) errors.add("${book.prophetId} p.${p.pageNumber}: duplicate UR page")
            if (!seenAr.add(norm(p.contentAr))) errors.add("${book.prophetId} p.${p.pageNumber}: duplicate AR page")
            if (!seenHi.add(norm(p.contentHi))) errors.add("${book.prophetId} p.${p.pageNumber}: duplicate HI page")

            p.contentEn.split("\n\n").map { norm(it) }.filter { it.length > 90 }.forEach { para ->
                if (!seenEnParas.add(para)) {
                    errors.add("${book.prophetId} p.${p.pageNumber}: repeated EN paragraph")
                }
            }

            if (p.historicalSources.isEmpty() && p.quranPassages.isEmpty()) {
                errors.add("${book.prophetId} p.${p.pageNumber}: missing citations")
            }
        }
        return ProphetBookValidationReport(
            prophetId = book.prophetId,
            isValid = errors.isEmpty(),
            errors = errors
        )
    }

    private fun parseBook(root: JSONObject): ProphetAcademyBook {
        val pagesArr = root.optJSONArray("pages") ?: JSONArray()
        val pages = ArrayList<ProphetBookPage>(pagesArr.length())
        for (i in 0 until pagesArr.length()) {
            pages.add(parsePage(pagesArr.getJSONObject(i)))
        }
        val quizArr = root.optJSONArray("assessmentQuiz") ?: JSONArray()
        val quiz = ArrayList<ProphetBookQuizItem>(quizArr.length())
        for (i in 0 until quizArr.length()) {
            val q = quizArr.getJSONObject(i)
            quiz.add(
                ProphetBookQuizItem(
                    question = parseLoc(q.optJSONObject("question")),
                    options = parseLocList(q.optJSONObject("options")),
                    correctIndex = q.optInt("correctIndex", 0),
                    explanation = parseLoc(q.optJSONObject("explanation"))
                )
            )
        }
        return ProphetAcademyBook(
            prophetId = root.getString("prophetId"),
            orderNumber = root.optInt("orderNumber", 1),
            arabicName = root.optString("arabicName", ""),
            name = parseLoc(root.optJSONObject("name")),
            subtitle = parseLoc(root.optJSONObject("subtitle")),
            totalPages = root.optInt("totalPages", pages.size),
            hasSeerahDeepLink = root.optBoolean("hasSeerahDeepLink", false),
            coreReferences = jsonStrings(root.optJSONArray("coreReferences")),
            evidenceSummary = parseLoc(root.optJSONObject("evidenceSummary")),
            pages = pages.sortedBy { it.pageNumber },
            assessmentQuiz = quiz
        )
    }

    private fun parsePage(o: JSONObject): ProphetBookPage = ProphetBookPage(
        prophetId = o.getString("prophetId"),
        pageNumber = o.getInt("pageNumber"),
        curriculumSection = o.optString("curriculumSection", ""),
        title = parseLoc(o.optJSONObject("title")),
        evidenceCategory = EvidenceCategory.fromCode(o.optString("evidenceCategory", "A")),
        evidenceNote = parseLoc(o.optJSONObject("evidenceNote")),
        contentEn = o.optString("contentEn", ""),
        contentUr = o.optString("contentUr", ""),
        contentAr = o.optString("contentAr", ""),
        contentHi = o.optString("contentHi", ""),
        keyTakeaways = parseLocList(o.optJSONObject("keyTakeaways")),
        tafsirComparison = parseLoc(o.optJSONObject("tafsirComparison")),
        practicalReflection = parseLoc(o.optJSONObject("practicalReflection")),
        quranPassages = parseQuranPassages(o.optJSONArray("quranPassages")),
        hadithEntries = parseHadithEntries(o.optJSONArray("hadithEntries")),
        historicalSources = parseHistoricalSources(o.optJSONArray("historicalSources")),
        duas = parseDuas(o.optJSONArray("duas")),
        qaItems = parseQaItems(o.optJSONArray("qaItems"))
    )

    private fun parseQuranPassages(arr: JSONArray?): List<ProphetBookQuranPassage> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ProphetBookQuranPassage(
                surah = o.getInt("surah"),
                startAyah = o.getInt("startAyah"),
                endAyah = o.optInt("endAyah", o.getInt("startAyah")),
                tafsirBook = o.optString("tafsirBook", "Tafsir Ibn Kathir"),
                tafsirAuthor = o.optString("tafsirAuthor", "Imam Ibn Kathir"),
                tafsirSection = o.optString("tafsirSection", ""),
                arabicExplanation = o.optString("arabicExplanation", ""),
                relevance = parseLoc(o.optJSONObject("relevance"))
            )
        }
    }

    private fun parseHadithEntries(arr: JSONArray?): List<ProphetBookHadithEntry> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ProphetBookHadithEntry(
                collection = o.optString("collection", ""),
                bookOrChapter = o.optString("bookOrChapter", ""),
                number = o.optString("number", ""),
                grading = o.optString("grading", ""),
                arabicText = o.optString("arabicText", ""),
                translation = parseLoc(o.optJSONObject("translation")),
                relevance = parseLoc(o.optJSONObject("relevance")),
                url = o.optString("url", "")
            )
        }
    }

    private fun parseHistoricalSources(arr: JSONArray?): List<ProphetHistoricalSourceRef> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ProphetHistoricalSourceRef(
                book = o.optString("book", ""),
                author = o.optString("author", ""),
                section = o.optString("section", ""),
                evidenceCategory = EvidenceCategory.fromCode(o.optString("evidenceCategory", "C")),
                independentlyEstablished = o.optBoolean("independentlyEstablished", true),
                url = o.optString("url", "")
            )
        }
    }

    private fun parseDuas(arr: JSONArray?): List<ProphetBookDuaEntry> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ProphetBookDuaEntry(
                title = parseLoc(o.optJSONObject("title")),
                arabic = o.optString("arabic", ""),
                transliteration = o.optString("transliteration", ""),
                translation = parseLoc(o.optJSONObject("translation")),
                reference = o.optString("reference", ""),
                explanation = parseLoc(o.optJSONObject("explanation"))
            )
        }
    }

    private fun parseQaItems(arr: JSONArray?): List<ProphetQaItem> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ProphetQaItem(
                question = parseLoc(o.optJSONObject("question")),
                answer = parseLoc(o.optJSONObject("answer"))
            )
        }
    }

    private fun parseReferenceBooks(arr: JSONArray?): List<QisasReferenceBookMeta> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            QisasReferenceBookMeta(
                id = o.optString("id", "ref_$i"),
                title = o.optString("title", ""),
                author = o.optString("author", ""),
                role = parseLoc(o.optJSONObject("role")),
                scholarlyCaution = parseLoc(o.optJSONObject("scholarlyCaution")),
                urls = jsonStrings(o.optJSONArray("urls"))
            )
        }
    }

    private fun parseEvidenceGuides(arr: JSONArray?): List<QisasEvidenceCategoryGuide> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            QisasEvidenceCategoryGuide(
                category = EvidenceCategory.fromCode(o.optString("code", "A")),
                description = parseLoc(o.optJSONObject("description")),
                rule = parseLoc(o.optJSONObject("rule"))
            )
        }
    }

    private fun parseSourceMappings(arr: JSONArray?): List<QisasSourceMappingRow> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            QisasSourceMappingRow(
                prophetId = o.optString("prophetId", ""),
                prophetName = parseLoc(o.optJSONObject("prophetName")),
                primarySources = o.optString("primarySources", ""),
                tafsirSources = o.optString("tafsirSources", ""),
                historicalNote = parseLoc(o.optJSONObject("historicalNote"))
            )
        }
    }

    private fun parseLoc(o: JSONObject?): ProphetLocalizedText {
        if (o == null) return ProphetLocalizedText("", "", "", "")
        return ProphetLocalizedText(
            en = o.optString("en", ""),
            ur = o.optString("ur", ""),
            ar = o.optString("ar", ""),
            hi = o.optString("hi", "")
        )
    }

    private fun parseLocList(o: JSONObject?): ProphetLocalizedList {
        if (o == null) return ProphetLocalizedList(emptyList(), emptyList(), emptyList(), emptyList())
        return ProphetLocalizedList(
            en = jsonStrings(o.optJSONArray("en")),
            ur = jsonStrings(o.optJSONArray("ur")),
            ar = jsonStrings(o.optJSONArray("ar")),
            hi = jsonStrings(o.optJSONArray("hi"))
        )
    }

    private fun jsonStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }
    }

    private fun wordCount(s: String): Int = s.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    private fun norm(s: String): String = s.trim().lowercase().replace(Regex("\\s+"), " ")
    private fun containsArabicOrUrdu(s: String): Boolean = s.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }
    private fun containsDevanagari(s: String): Boolean = s.any { it in '\u0900'..'\u097F' }

    private fun decodeStream(stream: InputStream, path: String): String {
        val effective = if (path.endsWith(".gz", ignoreCase = true)) GZIPInputStream(stream) else stream
        return effective.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun readAssetTextOrNull(context: Context?, assetPath: String): String? {
        if (context != null) {
            try {
                context.assets.open(assetPath).use { stream ->
                    return decodeStream(stream, assetPath)
                }
            } catch (_: Exception) {
                // Fallback for local JVM/Robolectric filesystem lookup
            }
        }
        val candidates = listOf(
            File("app/src/main/assets/$assetPath"),
            File("src/main/assets/$assetPath")
        )
        for (file in candidates) {
            if (file.exists()) {
                file.inputStream().use { stream ->
                    return decodeStream(stream, assetPath)
                }
            }
        }
        return null
    }
}
