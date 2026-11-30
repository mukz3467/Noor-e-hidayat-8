package com.example.data.prophets

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

data class ProphetAcademyStorageState(
    val pagesReadByProphet: Map<String, Set<Int>> = emptyMap(),
    val lastPageByProphet: Map<String, Int> = emptyMap(),
    val bookmarkedPages: Set<String> = emptySet(),
    val pageNotes: Map<String, String> = emptyMap(),
    val academyQuizPassedIds: Set<String> = emptySet(),
    val textScale: Float = 1.0f
) {
    fun readPagesCount(prophetId: String): Int = pagesReadByProphet[prophetId]?.size ?: 0
    fun lastPageFor(prophetId: String): Int = (lastPageByProphet[prophetId] ?: 1).coerceIn(1, 20)
    fun isPageBookmarked(prophetId: String, pageNumber: Int): Boolean =
        bookmarkedPages.contains("$prophetId:$pageNumber")
    fun noteFor(prophetId: String, pageNumber: Int): String =
        pageNotes["$prophetId:$pageNumber"].orEmpty()
    fun totalPagesReadAcrossAcademy(): Int = pagesReadByProphet.values.sumOf { it.size }
}

/**
 * Isolated persistence for Qisas al-Anbiya 20-page book reading progress, bookmarks,
 * personal study notes, and font size — keeping existing ProphetRepository preferences untouched.
 */
object ProphetAcademyStorage {

    private const val PREFS_NAME = "qisas_anbiya_academy_prefs"
    private const val KEY_PAGES_READ_JSON = "pages_read_json"
    private const val KEY_LAST_PAGE_JSON = "last_page_json"
    private const val KEY_BOOKMARKED_PAGES = "bookmarked_pages"
    private const val KEY_PAGE_NOTES_JSON = "page_notes_json"
    private const val KEY_QUIZ_PASSED = "academy_quiz_passed"
    private const val KEY_TEXT_SCALE = "academy_text_scale"

    private val _state = MutableStateFlow(ProphetAcademyStorageState())
    val state: StateFlow<ProphetAcademyStorageState> = _state.asStateFlow()

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            initialized = true
            reload(context)
        }
    }

    fun reload(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val readMap = mutableMapOf<String, Set<Int>>()
        runCatching {
            val obj = JSONObject(prefs.getString(KEY_PAGES_READ_JSON, "{}") ?: "{}")
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val csv = obj.optString(k, "")
                val nums = csv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
                if (nums.isNotEmpty()) readMap[k] = nums
            }
        }
        val lastMap = mutableMapOf<String, Int>()
        runCatching {
            val obj = JSONObject(prefs.getString(KEY_LAST_PAGE_JSON, "{}") ?: "{}")
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                lastMap[k] = obj.optInt(k, 1).coerceIn(1, 20)
            }
        }
        val notesMap = mutableMapOf<String, String>()
        runCatching {
            val obj = JSONObject(prefs.getString(KEY_PAGE_NOTES_JSON, "{}") ?: "{}")
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k, "")
                if (v.isNotBlank()) notesMap[k] = v
            }
        }
        _state.value = ProphetAcademyStorageState(
            pagesReadByProphet = readMap,
            lastPageByProphet = lastMap,
            bookmarkedPages = prefs.getStringSet(KEY_BOOKMARKED_PAGES, emptySet())?.toSet() ?: emptySet(),
            pageNotes = notesMap,
            academyQuizPassedIds = prefs.getStringSet(KEY_QUIZ_PASSED, emptySet())?.toSet() ?: emptySet(),
            textScale = prefs.getFloat(KEY_TEXT_SCALE, 1.0f).coerceIn(0.85f, 1.45f)
        )
    }

    internal fun clearAllForTest(context: Context) {
        initialized = false
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        _state.value = ProphetAcademyStorageState()
    }

    fun recordPageRead(context: Context, prophetId: String, pageNumber: Int) {
        init(context)
        val clamped = pageNumber.coerceIn(1, 20)
        val cur = _state.value
        val existingSet = cur.pagesReadByProphet[prophetId].orEmpty()
        val updatedRead = cur.pagesReadByProphet + (prophetId to (existingSet + clamped))
        val updatedLast = cur.lastPageByProphet + (prophetId to clamped)
        val next = cur.copy(pagesReadByProphet = updatedRead, lastPageByProphet = updatedLast)
        _state.value = next
        persist(context, next)
    }

    fun togglePageBookmark(context: Context, prophetId: String, pageNumber: Int): Boolean {
        init(context)
        val key = "$prophetId:${pageNumber.coerceIn(1, 20)}"
        val cur = _state.value
        val added = !cur.bookmarkedPages.contains(key)
        val updated = if (added) cur.bookmarkedPages + key else cur.bookmarkedPages - key
        val next = cur.copy(bookmarkedPages = updated)
        _state.value = next
        persist(context, next)
        return added
    }

    fun savePageNote(context: Context, prophetId: String, pageNumber: Int, note: String) {
        init(context)
        val key = "$prophetId:${pageNumber.coerceIn(1, 20)}"
        val trimmed = note.trim()
        val cur = _state.value
        val updated = if (trimmed.isEmpty()) cur.pageNotes - key else cur.pageNotes + (key to trimmed)
        val next = cur.copy(pageNotes = updated)
        _state.value = next
        persist(context, next)
    }

    fun markAcademyQuizPassed(context: Context, prophetId: String) {
        init(context)
        val cur = _state.value
        val next = cur.copy(academyQuizPassedIds = cur.academyQuizPassedIds + prophetId)
        _state.value = next
        persist(context, next)
    }

    fun adjustTextScale(context: Context, delta: Float): Float {
        init(context)
        val cur = _state.value
        val updated = (cur.textScale + delta).coerceIn(0.85f, 1.45f)
        val next = cur.copy(textScale = updated)
        _state.value = next
        persist(context, next)
        return updated
    }

    private fun persist(context: Context, state: ProphetAcademyStorageState) {
        val readJson = JSONObject().apply {
            state.pagesReadByProphet.forEach { (k, v) ->
                put(k, v.sorted().joinToString(","))
            }
        }
        val lastJson = JSONObject().apply {
            state.lastPageByProphet.forEach { (k, v) -> put(k, v) }
        }
        val notesJson = JSONObject().apply {
            state.pageNotes.forEach { (k, v) -> put(k, v) }
        }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PAGES_READ_JSON, readJson.toString())
            .putString(KEY_LAST_PAGE_JSON, lastJson.toString())
            .putStringSet(KEY_BOOKMARKED_PAGES, state.bookmarkedPages)
            .putString(KEY_PAGE_NOTES_JSON, notesJson.toString())
            .putStringSet(KEY_QUIZ_PASSED, state.academyQuizPassedIds)
            .putFloat(KEY_TEXT_SCALE, state.textScale)
            .apply()
    }
}
