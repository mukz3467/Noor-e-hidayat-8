package com.example.data.seerah

import android.content.Context
import android.util.LruCache
import com.example.data.model.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale

object SeerahDeepContentLoader {

    private const val CHAPTERS_ASSET_DIR = "seerah/chapters"
    private val lessonCache = LruCache<String, SeerahDeepLesson>(6)

    @Volatile
    private var searchCorpusCache: Map<String, String>? = null

    suspend fun loadLesson(context: Context, articleId: String): SeerahDeepLesson? {
        lessonCache.get(articleId)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val raw = context.assets
                    .open("$CHAPTERS_ASSET_DIR/$articleId.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                parseDeepLessonJson(raw).also { parsed ->
                    lessonCache.put(articleId, parsed)
                }
            }.getOrNull()
        }
    }

    suspend fun searchArticleIdsInDeepContent(context: Context, query: String): Set<String> =
        searchDeepArticleIds(context, query)

    suspend fun searchDeepArticleIds(context: Context, query: String): Set<String> {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.length < 2) return emptySet()
        val corpus = ensureSearchCorpus(context)
        return corpus.entries
            .asSequence()
            .filter { (_, text) -> text.contains(q) }
            .map { (id, _) -> id }
            .toSet()
    }

    private suspend fun ensureSearchCorpus(context: Context): Map<String, String> {
        searchCorpusCache?.let { return it }
        return withContext(Dispatchers.IO) {
            searchCorpusCache?.let { return@withContext it }
            val built = mutableMapOf<String, String>()
            val assetFiles = runCatching {
                context.assets.list(CHAPTERS_ASSET_DIR).orEmpty()
            }.getOrDefault(emptyArray())

            assetFiles
                .filter { it.endsWith(".json") }
                .forEach { fileName ->
                    val articleId = fileName.removeSuffix(".json")
                    runCatching {
                        val raw = context.assets
                            .open("$CHAPTERS_ASSET_DIR/$fileName")
                            .bufferedReader(Charsets.UTF_8)
                            .use { it.readText() }
                        val lesson = parseDeepLessonJson(raw)
                        built[articleId] = buildSearchableText(lesson)
                    }
                }
            searchCorpusCache = built
            built
        }
    }

    private fun buildSearchableText(lesson: SeerahDeepLesson): String {
        val sb = StringBuilder(4096)
        lesson.methodologyNote.values.forEach { sb.append(it).append(' ') }
        lesson.sections.forEach { sec ->
            sec.heading.values.forEach { sb.append(it).append(' ') }
            sec.paragraphs.values.forEach { list ->
                list.forEach { sb.append(it).append(' ') }
            }
            sec.arabicQuote?.let { sb.append(it).append(' ') }
            sec.quoteTranslation.values.forEach { sb.append(it).append(' ') }
            sec.inlineReferences.forEach { ref ->
                sb.append(ref.bookTitle).append(' ')
                    .append(ref.author).append(' ')
                    .append(ref.referenceDetail).append(' ')
            }
        }
        lesson.furtherReading.forEach { ref ->
            sb.append(ref.bookTitle).append(' ')
                .append(ref.author).append(' ')
                .append(ref.referenceDetail).append(' ')
        }
        return sb.toString().lowercase(Locale.ROOT)
    }

    fun parseDeepLessonJson(rawJson: String): SeerahDeepLesson {
        val root = JSONObject(rawJson)
        val articleId = root.getString("articleId")
        val estimatedPages = root.optInt("estimatedPages", 12)
        val readingTimeMinutes = root.optInt("readingTimeMinutes", 20)
        val methodologyNote = parseLocalizedStringMap(root.optJSONObject("methodologyNote"))

        val sectionsArr = root.optJSONArray("sections") ?: JSONArray()
        val sections = buildList(sectionsArr.length()) {
            for (i in 0 until sectionsArr.length()) {
                val obj = sectionsArr.getJSONObject(i)
                add(
                    SeerahDeepSection(
                        id = obj.getString("id"),
                        number = obj.optInt("number", i + 1),
                        heading = parseLocalizedStringMap(obj.optJSONObject("heading")),
                        paragraphs = parseLocalizedParagraphMap(obj.optJSONObject("paragraphs")),
                        arabicQuote = obj.optString("arabicQuote", "").takeIf { it.isNotBlank() },
                        quoteTranslation = parseLocalizedStringMap(obj.optJSONObject("quoteTranslation")),
                        inlineReferences = parseReferencesArray(obj.optJSONArray("inlineReferences"))
                    )
                )
            }
        }

        val furtherReading = parseReferencesArray(root.optJSONArray("furtherReading"))

        return SeerahDeepLesson(
            articleId = articleId,
            estimatedPages = estimatedPages,
            readingTimeMinutes = readingTimeMinutes,
            methodologyNote = methodologyNote,
            sections = sections,
            furtherReading = furtherReading
        )
    }

    fun loadAllLessonsFromDirectory(dir: File): Map<String, SeerahDeepLesson> {
        if (!dir.exists() || !dir.isDirectory) return emptyMap()
        val result = linkedMapOf<String, SeerahDeepLesson>()
        dir.listFiles { file -> file.isFile && file.name.endsWith(".json") }
            ?.sortedBy { it.name }
            ?.forEach { file ->
                val lesson = parseDeepLessonJson(file.readText(Charsets.UTF_8))
                result[lesson.articleId] = lesson
            }
        return result
    }

    private fun parseLocalizedStringMap(obj: JSONObject?): Map<AppLanguage, String> {
        if (obj == null) return emptyMap()
        val out = linkedMapOf<AppLanguage, String>()
        obj.optString("en", "").takeIf { it.isNotBlank() }?.let { out[AppLanguage.ENGLISH] = it }
        obj.optString("ur", "").takeIf { it.isNotBlank() }?.let { out[AppLanguage.URDU] = it }
        obj.optString("ar", "").takeIf { it.isNotBlank() }?.let { out[AppLanguage.ARABIC] = it }
        obj.optString("hi", "").takeIf { it.isNotBlank() }?.let { out[AppLanguage.HINDI] = it }
        return out
    }

    private fun parseLocalizedParagraphMap(obj: JSONObject?): Map<AppLanguage, List<String>> {
        if (obj == null) return emptyMap()
        val out = linkedMapOf<AppLanguage, List<String>>()
        parseStringList(obj.optJSONArray("en")).takeIf { it.isNotEmpty() }?.let { out[AppLanguage.ENGLISH] = it }
        parseStringList(obj.optJSONArray("ur")).takeIf { it.isNotEmpty() }?.let { out[AppLanguage.URDU] = it }
        parseStringList(obj.optJSONArray("ar")).takeIf { it.isNotEmpty() }?.let { out[AppLanguage.ARABIC] = it }
        parseStringList(obj.optJSONArray("hi")).takeIf { it.isNotEmpty() }?.let { out[AppLanguage.HINDI] = it }
        return out
    }

    private fun parseStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val value = arr.optString(i, "").trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }

    private fun parseReferencesArray(arr: JSONArray?): List<SeerahInlineReference> {
        if (arr == null) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    SeerahInlineReference(
                        bookTitle = obj.optString("bookTitle", ""),
                        author = obj.optString("author", ""),
                        referenceDetail = obj.optString("referenceDetail", ""),
                        linkType = SeerahLinkType.fromId(obj.optString("linkType", "")),
                        url = obj.optString("url", "").takeIf { it.isNotBlank() }
                    )
                )
            }
        }
    }
}
