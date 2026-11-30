package com.example.data.huqooq

import android.content.Context
import com.example.data.model.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.GZIPInputStream

/**
 * Loads the 146-topic Huqooq-ul-Ibad Educational Library completion manifest and individual
 * 20-page 4-language educational book JSON documents offline, with strict academic validation.
 */
object HuqooqBookContentLoader {

    private const val MANIFEST_ASSET_PATH = "huqooq/books/book_manifest.json"

    @Volatile
    private var cachedManifest: List<HuqooqBookManifestEntry>? = null

    private val bookCache = ConcurrentHashMap<String, HuqooqBookDocument>()

    fun clearCacheForTest() {
        cachedManifest = null
        bookCache.clear()
    }

    fun loadManifest(context: Context?): List<HuqooqBookManifestEntry> {
        cachedManifest?.let { return it }
        synchronized(this) {
            cachedManifest?.let { return it }
            val text = readAssetTextOrNull(context, MANIFEST_ASSET_PATH) ?: return emptyList()
            val root = JSONObject(text)
            val arr = root.optJSONArray("topics") ?: JSONArray()
            val list = ArrayList<HuqooqBookManifestEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    HuqooqBookManifestEntry(
                        topicId = o.getString("topicId"),
                        department = HuqooqDepartment.fromId(o.optString("departmentId")),
                        order = o.optInt("order", i + 1),
                        title = parseLocalizedText(o.optJSONObject("title")),
                        urduPageCount = o.optInt("urduPageCount", 0),
                        englishPageCount = o.optInt("englishPageCount", 0),
                        arabicPageCount = o.optInt("arabicPageCount", 0),
                        hindiPageCount = o.optInt("hindiPageCount", 0),
                        referenceVerificationStatus = o.optString("referenceVerificationStatus", "PENDING"),
                        mappedReferenceBooks = jsonArrayToStrings(o.optJSONArray("mappedReferenceBooks")),
                        completionStatus = HuqooqBookReviewStatus.fromId(o.optString("completionStatus")),
                        bookAssetPath = o.optString("bookAssetPath", "").takeIf { it.isNotBlank() }
                    )
                )
            }
            cachedManifest = list
            return list
        }
    }

    fun loadManifestMap(context: Context?): Map<String, HuqooqBookManifestEntry> =
        loadManifest(context).associateBy { it.topicId }

    /**
     * Lazily loads a complete 20-page book document for [topicId] if bundled and verified.
     */
    fun loadBook(context: Context?, topicId: String): HuqooqBookDocument? {
        bookCache[topicId]?.let { return it }
        val manifestEntry = loadManifestMap(context)[topicId]
        val primaryPath = manifestEntry?.bookAssetPath ?: "huqooq/books/$topicId.json"
        val raw = readAssetTextOrNull(context, primaryPath)
            ?: if (!primaryPath.endsWith(".gz")) readAssetTextOrNull(context, "$primaryPath.gz") else null
            ?: return null
        val parsed = parseBookDocument(JSONObject(raw))
        bookCache[topicId] = parsed
        return parsed
    }

    /**
     * Searches across all pages of the currently opened book in the user's active language.
     */
    fun searchInBook(
        book: HuqooqBookDocument,
        query: String,
        language: AppLanguage
    ): List<HuqooqBookSearchHit> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val hits = mutableListOf<HuqooqBookSearchHit>()
        book.pages.forEach { page ->
            val title = page.title.get(language)
            val body = page.contentFor(language)
            val lessons = page.keyLessons.get(language).joinToString(" • ")
            val boundaries = page.dutiesAndBoundaries.get(language)
            val example = page.practicalExample.get(language)
            val combined = "$title\n$body\n$lessons\n$boundaries\n$example"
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
                    HuqooqBookSearchHit(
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
     * Strictly validates 20-page depth, 4-language script integrity, anti-duplication,
     * sequential numbering, and reference integrity for a Huqooq-ul-Ibad educational book.
     */
    fun validateBookDocument(book: HuqooqBookDocument): HuqooqBookQualityReport {
        val errors = mutableListOf<String>()
        if (book.pages.size < 20) {
            errors.add("${book.topicId}: expected at least 20 pages, found ${book.pages.size}")
        }
        val expectedSeq = (1..book.pages.size).toList()
        if (book.pages.map { it.pageNumber } != expectedSeq) {
            errors.add("${book.topicId}: page numbers are not sequential 1..${book.pages.size}")
        }
        if (book.coreBooksUsed.isEmpty()) {
            errors.add("${book.topicId}: missing coreBooksUsed bibliography")
        }

        val seenEnBodies = mutableSetOf<String>()
        val seenUrBodies = mutableSetOf<String>()
        val seenArBodies = mutableSetOf<String>()
        val seenHiBodies = mutableSetOf<String>()
        val seenParagraphsEn = mutableSetOf<String>()

        book.pages.forEach { page ->
            if (page.topicId != book.topicId) {
                errors.add("${book.topicId} p.${page.pageNumber}: topicId mismatch (${page.topicId})")
            }
            if (page.contentEn.isBlank() || page.contentUr.isBlank() || page.contentAr.isBlank() || page.contentHi.isBlank()) {
                errors.add("${book.topicId} p.${page.pageNumber}: blank language content")
            }
            if (page.contentUr.trim() == page.contentEn.trim()) {
                errors.add("${book.topicId} p.${page.pageNumber}: Urdu content copied from English")
            }
            if (page.contentAr.trim() == page.contentEn.trim()) {
                errors.add("${book.topicId} p.${page.pageNumber}: Arabic content copied from English")
            }
            if (page.contentHi.trim() == page.contentEn.trim()) {
                errors.add("${book.topicId} p.${page.pageNumber}: Hindi content copied from English")
            }
            if (!containsArabicOrUrduScript(page.contentUr)) {
                errors.add("${book.topicId} p.${page.pageNumber}: Urdu content missing Urdu script")
            }
            if (!containsArabicOrUrduScript(page.contentAr)) {
                errors.add("${book.topicId} p.${page.pageNumber}: Arabic content missing Arabic script")
            }
            if (!containsDevanagariScript(page.contentHi)) {
                errors.add("${book.topicId} p.${page.pageNumber}: Hindi content missing Devanagari script")
            }

            val enWords = wordCount(page.contentEn)
            val urWords = wordCount(page.contentUr)
            val arWords = wordCount(page.contentAr)
            val hiWords = wordCount(page.contentHi)
            if (enWords < 180) {
                errors.add("${book.topicId} p.${page.pageNumber}: English page too short ($enWords words)")
            }
            if (urWords < 140) {
                errors.add("${book.topicId} p.${page.pageNumber}: Urdu page too short ($urWords words)")
            }
            if (arWords < 120) {
                errors.add("${book.topicId} p.${page.pageNumber}: Arabic page too short ($arWords words)")
            }
            if (hiWords < 140) {
                errors.add("${book.topicId} p.${page.pageNumber}: Hindi page too short ($hiWords words)")
            }

            val normEn = normalizeForDupCheck(page.contentEn)
            val normUr = normalizeForDupCheck(page.contentUr)
            val normAr = normalizeForDupCheck(page.contentAr)
            val normHi = normalizeForDupCheck(page.contentHi)
            if (!seenEnBodies.add(normEn)) errors.add("${book.topicId} p.${page.pageNumber}: duplicate English page")
            if (!seenUrBodies.add(normUr)) errors.add("${book.topicId} p.${page.pageNumber}: duplicate Urdu page")
            if (!seenArBodies.add(normAr)) errors.add("${book.topicId} p.${page.pageNumber}: duplicate Arabic page")
            if (!seenHiBodies.add(normHi)) errors.add("${book.topicId} p.${page.pageNumber}: duplicate Hindi page")

            page.contentEn.split("\n\n").map { normalizeForDupCheck(it) }.filter { it.length > 90 }.forEach { para ->
                if (!seenParagraphsEn.add(para)) {
                    errors.add("${book.topicId} p.${page.pageNumber}: repeated paragraph detected")
                }
            }

            if (page.academicReferences.isEmpty() && page.sourceLinks.isEmpty()) {
                errors.add("${book.topicId} p.${page.pageNumber}: missing academic or primary source references")
            }
        }
        return HuqooqBookQualityReport(isValid = errors.isEmpty(), errors = errors)
    }

    private fun wordCount(text: String): Int =
        text.trim().split(Regex("\\s+")).count { it.isNotBlank() }

    private fun normalizeForDupCheck(text: String): String =
        text.trim().lowercase().replace(Regex("\\s+"), " ")

    private fun containsArabicOrUrduScript(text: String): Boolean =
        text.any { ch -> ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' }

    private fun containsDevanagariScript(text: String): Boolean =
        text.any { ch -> ch in '\u0900'..'\u097F' }

    private fun decodeStream(stream: InputStream, assetPath: String): String {
        val effective = if (assetPath.endsWith(".gz", ignoreCase = true)) GZIPInputStream(stream) else stream
        return effective.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun readAssetTextOrNull(context: Context?, assetPath: String): String? {
        if (context != null) {
            try {
                context.assets.open(assetPath).use { stream ->
                    return decodeStream(stream, assetPath)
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
                file.inputStream().use { stream ->
                    return decodeStream(stream, assetPath)
                }
            }
        }
        return null
    }

    private fun parseBookDocument(root: JSONObject): HuqooqBookDocument {
        val pagesArr = root.optJSONArray("pages") ?: JSONArray()
        val pages = ArrayList<HuqooqBookPage>(pagesArr.length())
        for (i in 0 until pagesArr.length()) {
            pages.add(parseBookPage(pagesArr.getJSONObject(i)))
        }
        pages.sortBy { it.pageNumber }
        return HuqooqBookDocument(
            topicId = root.getString("topicId"),
            department = HuqooqDepartment.fromId(root.optString("departmentId")),
            title = parseLocalizedText(root.optJSONObject("title")),
            subtitle = parseLocalizedText(root.optJSONObject("subtitle")),
            totalPages = root.optInt("totalPages", pages.size),
            completionStatus = HuqooqBookReviewStatus.fromId(root.optString("completionStatus")),
            referenceVerificationStatus = root.optString("referenceVerificationStatus", "VERIFIED"),
            pages = pages,
            coreBooksUsed = parseAcademicReferences(root.optJSONArray("coreBooksUsed")),
            relatedTopicIds = jsonArrayToStrings(root.optJSONArray("relatedTopicIds")),
            scholarlyDisclaimer = parseLocalizedText(root.optJSONObject("scholarlyDisclaimer"))
        )
    }

    private fun parseBookPage(o: JSONObject): HuqooqBookPage {
        return HuqooqBookPage(
            topicId = o.getString("topicId"),
            department = HuqooqDepartment.fromId(o.optString("departmentId")),
            pageNumber = o.getInt("pageNumber"),
            title = parseLocalizedText(o.optJSONObject("title")),
            contentUr = o.optString("contentUr", ""),
            contentEn = o.optString("contentEn", ""),
            contentAr = o.optString("contentAr", ""),
            contentHi = o.optString("contentHi", ""),
            keyLessons = parseLocalizedList(o.optJSONObject("keyLessons")),
            dutiesAndBoundaries = parseLocalizedText(o.optJSONObject("dutiesAndBoundaries")),
            practicalExample = parseLocalizedText(o.optJSONObject("practicalExample")),
            quranReferences = parseQuranRefSpecs(o.optJSONArray("quranReferences")),
            hadithReferences = jsonArrayToStrings(o.optJSONArray("hadithReferences")),
            academicReferences = parseAcademicReferences(o.optJSONArray("academicReferences")),
            sourceLinks = parseSourceLinks(o.optJSONArray("sourceLinks")),
            relatedTopicIds = jsonArrayToStrings(o.optJSONArray("relatedTopicIds")),
            reviewStatus = HuqooqBookReviewStatus.fromId(o.optString("reviewStatus"))
        )
    }

    private fun parseAcademicReferences(arr: JSONArray?): List<HuqooqAcademicReference> {
        if (arr == null) return emptyList()
        val list = ArrayList<HuqooqAcademicReference>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                HuqooqAcademicReference(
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

    private fun parseSourceLinks(arr: JSONArray?): List<HuqooqSourceLink> {
        if (arr == null) return emptyList()
        val list = ArrayList<HuqooqSourceLink>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                HuqooqSourceLink(
                    title = o.optString("title", ""),
                    attribution = o.optString("attribution", ""),
                    url = o.optString("url", "")
                )
            )
        }
        return list
    }

    private fun parseLocalizedText(obj: JSONObject?): HuqooqLocalized4 {
        if (obj == null) return HuqooqLocalized4("", "")
        val en = obj.optString("en", "")
        val ur = obj.optString("ur", "")
        val ar = obj.optString("ar", "")
        val hi = obj.optString("hi", "")
        return HuqooqLocalized4(en = en, ur = ur, ar = ar, hi = hi)
    }

    private fun parseLocalizedList(obj: JSONObject?): HuqooqLocalizedList4 {
        if (obj == null) return HuqooqLocalizedList4(emptyList(), emptyList())
        return HuqooqLocalizedList4(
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

    private fun parseLocalizedField(parent: JSONObject, key: String): HuqooqLocalized4 {
        val obj = parent.optJSONObject(key)
        if (obj != null) return parseLocalizedText(obj)
        val raw = parent.optString(key, "")
        return if (raw.isNotBlank()) HuqooqLocalized4(en = raw, ur = raw, ar = raw, hi = raw) else HuqooqLocalized4("", "")
    }

    private fun parseQuranRefSpecs(arr: JSONArray?): List<HuqooqQuranRefSpec> {
        if (arr == null) return emptyList()
        val list = ArrayList<HuqooqQuranRefSpec>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                HuqooqQuranRefSpec(
                    surahNumber = o.getInt("surahNumber"),
                    startAyah = o.getInt("startAyah"),
                    endAyah = o.optInt("endAyah", o.getInt("startAyah")),
                    contextExplanation = parseLocalizedField(o, "contextExplanation")
                )
            )
        }
        return list
    }
}
