package com.example.data.learning

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Offline persistence for per-page reading progress, resume page, individual page bookmarks,
 * individual page reflection notes, and reader font scale across all 47 Learning Academy books.
 * Stored in a dedicated SharedPreferences namespace so existing QuranLearningRepository keys remain untouched.
 */
object QuranLearningBookStorage {

    private const val PREFS_NAME = "noor_learning_books_prefs"
    private const val KEY_PAGE_PROGRESS_PREFIX = "book_progress_"
    private const val KEY_PAGE_BOOKMARKS = "book_page_bookmarks_json"
    private const val KEY_PAGE_NOTES = "book_page_notes_json"
    private const val KEY_TEXT_SCALE = "book_reader_text_scale"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun clearAllForTest(context: Context) {
        prefs(context).edit().clear().commit()
    }

    fun getTextScale(context: Context): Float =
        prefs(context).getFloat(KEY_TEXT_SCALE, 1.0f).coerceIn(0.85f, 1.50f)

    fun adjustTextScale(context: Context, delta: Float): Float {
        val next = (getTextScale(context) + delta).coerceIn(0.85f, 1.50f)
        prefs(context).edit().putFloat(KEY_TEXT_SCALE, next).apply()
        return next
    }

    fun getPageProgress(context: Context, lessonId: String): LearningPageProgressRecord? {
        val raw = prefs(context).getString("$KEY_PAGE_PROGRESS_PREFIX$lessonId", null) ?: return null
        return try {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("pagesRead") ?: JSONArray()
            val set = mutableSetOf<Int>()
            for (i in 0 until arr.length()) {
                val p = arr.optInt(i, -1)
                if (p > 0) set.add(p)
            }
            LearningPageProgressRecord(
                lessonId = lessonId,
                lastReadPage = o.optInt("lastReadPage", 1).coerceAtLeast(1),
                pagesRead = set,
                totalPages = o.optInt("totalPages", 20).coerceAtLeast(1),
                updatedAt = o.optLong("updatedAt", 0L)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun recordPageRead(
        context: Context,
        lessonId: String,
        pageNumber: Int,
        totalPages: Int = 20
    ): LearningPageProgressRecord {
        val clampedTotal = totalPages.coerceAtLeast(1)
        val clampedPage = pageNumber.coerceIn(1, clampedTotal)
        val existing = getPageProgress(context, lessonId)
        val mergedPages = (existing?.pagesRead ?: emptySet()) + clampedPage
        val now = System.currentTimeMillis()
        val obj = JSONObject().apply {
            put("lessonId", lessonId)
            put("lastReadPage", clampedPage)
            put("totalPages", clampedTotal)
            put("updatedAt", now)
            put("pagesRead", JSONArray(mergedPages.sorted()))
        }
        prefs(context).edit().putString("$KEY_PAGE_PROGRESS_PREFIX$lessonId", obj.toString()).apply()
        return LearningPageProgressRecord(
            lessonId = lessonId,
            lastReadPage = clampedPage,
            pagesRead = mergedPages,
            totalPages = clampedTotal,
            updatedAt = now
        )
    }

    fun getAllPageBookmarks(context: Context): Map<String, LearningPageBookmarkRecord> {
        val raw = prefs(context).getString(KEY_PAGE_BOOKMARKS, null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val map = linkedMapOf<String, LearningPageBookmarkRecord>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val o = root.optJSONObject(key) ?: continue
                map[key] = LearningPageBookmarkRecord(
                    key = key,
                    lessonId = o.optString("lessonId", ""),
                    pageNumber = o.optInt("pageNumber", 1),
                    pageTitle = o.optString("pageTitle", ""),
                    savedAt = o.optLong("savedAt", 0L)
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun togglePageBookmark(
        context: Context,
        lessonId: String,
        pageNumber: Int,
        pageTitle: String
    ): Boolean {
        val key = "$lessonId:$pageNumber"
        val current = getAllPageBookmarks(context).toMutableMap()
        val isNowBookmarked = if (current.containsKey(key)) {
            current.remove(key)
            false
        } else {
            current[key] = LearningPageBookmarkRecord(
                key = key,
                lessonId = lessonId,
                pageNumber = pageNumber,
                pageTitle = pageTitle,
                savedAt = System.currentTimeMillis()
            )
            true
        }
        val root = JSONObject()
        current.forEach { (k, rec) ->
            root.put(
                k,
                JSONObject().apply {
                    put("lessonId", rec.lessonId)
                    put("pageNumber", rec.pageNumber)
                    put("pageTitle", rec.pageTitle)
                    put("savedAt", rec.savedAt)
                }
            )
        }
        prefs(context).edit().putString(KEY_PAGE_BOOKMARKS, root.toString()).apply()
        return isNowBookmarked
    }

    fun getAllPageNotes(context: Context): Map<String, LearningPageNoteRecord> {
        val raw = prefs(context).getString(KEY_PAGE_NOTES, null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val map = linkedMapOf<String, LearningPageNoteRecord>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val o = root.optJSONObject(key) ?: continue
                map[key] = LearningPageNoteRecord(
                    key = key,
                    lessonId = o.optString("lessonId", ""),
                    pageNumber = o.optInt("pageNumber", 1),
                    noteText = o.optString("noteText", ""),
                    updatedAt = o.optLong("updatedAt", 0L)
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun savePageNote(
        context: Context,
        lessonId: String,
        pageNumber: Int,
        noteText: String
    ) {
        val key = "$lessonId:$pageNumber"
        val current = getAllPageNotes(context).toMutableMap()
        val trimmed = noteText.trim()
        if (trimmed.isEmpty()) {
            current.remove(key)
        } else {
            current[key] = LearningPageNoteRecord(
                key = key,
                lessonId = lessonId,
                pageNumber = pageNumber,
                noteText = trimmed,
                updatedAt = System.currentTimeMillis()
            )
        }
        val root = JSONObject()
        current.forEach { (k, rec) ->
            root.put(
                k,
                JSONObject().apply {
                    put("lessonId", rec.lessonId)
                    put("pageNumber", rec.pageNumber)
                    put("noteText", rec.noteText)
                    put("updatedAt", rec.updatedAt)
                }
            )
        }
        prefs(context).edit().putString(KEY_PAGE_NOTES, root.toString()).apply()
    }
}
