package com.example.data.research

import android.content.Context
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Memory-conscious offline loader for deep researched educational chapters stored in
 * assets/research/research_*.json. Uses org.json (matching Sins/Business/Huqooq loaders)
 * and a bounded LruCache so low-RAM (4GB) Android devices keep only recently opened chapters in RAM.
 */
object ResearchChapterLoader {

    private val batchFiles = listOf(
        "research/research_quran_batch1.json",
        "research/research_business_batch1.json",
        "research/research_huqooq_batch1.json"
    )

    private val chapterCache = LruCache<String, ResearchChapter>(12)

    @Volatile
    private var lessonFileIndex: Map<String, String>? = null

    suspend fun getChapterForLesson(context: Context, lessonId: String): ResearchChapter? =
        withContext(Dispatchers.IO) {
            chapterCache.get(lessonId)?.let { return@withContext it }

            val index = ensureIndex(context)
            val assetPath = index[lessonId] ?: return@withContext null

            val batch = loadBatchFromAssets(context, assetPath) ?: return@withContext null
            var target: ResearchChapter? = null
            batch.chapters.forEach { chapter ->
                chapterCache.put(chapter.lessonId, chapter)
                if (chapter.lessonId == lessonId) {
                    target = chapter
                }
            }
            target
        }

    private fun ensureIndex(context: Context): Map<String, String> {
        lessonFileIndex?.let { return it }
        synchronized(this) {
            lessonFileIndex?.let { return it }
            val map = HashMap<String, String>(64)
            batchFiles.forEach { path ->
                val batch = loadBatchFromAssets(context, path)
                batch?.chapters?.forEach { ch ->
                    map[ch.lessonId] = path
                }
            }
            lessonFileIndex = map
            return map
        }
    }

    private fun loadBatchFromAssets(context: Context, assetPath: String): ResearchBatchFile? {
        return runCatching {
            val raw = context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseBatchJson(raw)
        }.getOrNull()
    }

    /**
     * JVM-accessible loader for local unit tests without needing Android Context.
     */
    fun loadAllBatchesFromDirectory(researchDir: File): List<ResearchBatchFile> {
        if (!researchDir.exists() || !researchDir.isDirectory) return emptyList()
        return researchDir.listFiles { f ->
            f.isFile && f.name.startsWith("research_") && f.name.endsWith(".json")
        }?.sortedBy { it.name }?.mapNotNull { file ->
            runCatching {
                parseBatchJson(file.readText(Charsets.UTF_8))
            }.getOrNull()
        } ?: emptyList()
    }

    private fun parseBatchJson(raw: String): ResearchBatchFile {
        val root = JSONObject(raw)
        val chaptersArr = root.optJSONArray("chapters") ?: JSONArray()
        val chapters = ArrayList<ResearchChapter>(chaptersArr.length())
        for (i in 0 until chaptersArr.length()) {
            chapters.add(parseChapter(chaptersArr.getJSONObject(i)))
        }
        return ResearchBatchFile(
            version = root.optInt("version", 1),
            section = root.optString("section", ""),
            batchId = root.optString("batchId", ""),
            chapters = chapters
        )
    }

    private fun parseChapter(o: JSONObject): ResearchChapter {
        val sectionsArr = o.optJSONArray("sections") ?: JSONArray()
        val sections = ArrayList<ResearchSectionBlock>(sectionsArr.length())
        for (i in 0 until sectionsArr.length()) {
            val s = sectionsArr.getJSONObject(i)
            sections.add(
                ResearchSectionBlock(
                    number = s.optInt("number", i + 1),
                    heading = parseLocalizedText(s.optJSONObject("heading")),
                    body = parseLocalizedText(s.optJSONObject("body")),
                    bullets = parseLocalizedList(s.optJSONObject("bullets")),
                    highlightBox = parseLocalizedText(s.optJSONObject("highlightBox"))
                )
            )
        }

        val qaArr = o.optJSONArray("assessmentQuestions") ?: JSONArray()
        val questions = ArrayList<ResearchAssessmentQuestion>(qaArr.length())
        for (i in 0 until qaArr.length()) {
            val q = qaArr.getJSONObject(i)
            questions.add(
                ResearchAssessmentQuestion(
                    question = parseLocalizedText(q.optJSONObject("question")),
                    modelAnswer = parseLocalizedText(q.optJSONObject("modelAnswer"))
                )
            )
        }

        val srcArr = o.optJSONArray("sources") ?: JSONArray()
        val sources = ArrayList<ResearchSourceLink>(srcArr.length())
        for (i in 0 until srcArr.length()) {
            val src = srcArr.getJSONObject(i)
            val url = src.optString("url", "")
            if (url.isNotBlank()) {
                sources.add(
                    ResearchSourceLink(
                        title = src.optString("title", url),
                        publisher = src.optString("publisher", ""),
                        url = url,
                        sourceType = src.optString("sourceType", "reference"),
                        note = src.optString("note", "")
                    )
                )
            }
        }

        return ResearchChapter(
            lessonId = o.getString("lessonId"),
            section = o.optString("section", ""),
            title = parseLocalizedText(o.optJSONObject("title")),
            subtitle = parseLocalizedText(o.optJSONObject("subtitle")),
            readingTimeMinutes = o.optInt("readingTimeMinutes", 8),
            urduWordCount = o.optInt("urduWordCount", 0),
            researchMethodologyNote = parseLocalizedText(o.optJSONObject("researchMethodologyNote")),
            sections = sections,
            assessmentQuestions = questions,
            sources = sources
        )
    }

    private fun parseLocalizedText(obj: JSONObject?): ResearchLocalizedText {
        if (obj == null) return ResearchLocalizedText()
        return ResearchLocalizedText(
            ur = obj.optString("ur", ""),
            en = obj.optString("en", ""),
            ar = obj.optString("ar", ""),
            hi = obj.optString("hi", "")
        )
    }

    private fun parseLocalizedList(obj: JSONObject?): ResearchLocalizedList {
        if (obj == null) return ResearchLocalizedList()
        return ResearchLocalizedList(
            ur = jsonArrayToStrings(obj.optJSONArray("ur")),
            en = jsonArrayToStrings(obj.optJSONArray("en")),
            ar = jsonArrayToStrings(obj.optJSONArray("ar")),
            hi = jsonArrayToStrings(obj.optJSONArray("hi"))
        )
    }

    private fun jsonArrayToStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val s = arr.optString(i, "")
            if (s.isNotBlank()) out.add(s)
        }
        return out
    }
}
