package com.example.data.hajj

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class HajjAcademyProgressState(
    val studiedLessonIds: Set<String> = emptySet(),
    val bookmarkedLessonIds: Set<String> = emptySet(),
    val bookmarkedFiqhIds: Set<String> = emptySet(),
    val lastOpenedLessonId: String? = null,
    val textScale: Float = 1.0f
)

/**
 * Offline persistence for the 8-Stage Hajj & Umrah Guidance Academy curriculum progress,
 * bookmarks, and reading font scale. Uses a dedicated SharedPreferences namespace so the
 * existing HajjGuideRepository preferences (hajj_umrah_guide_state_v1) remain untouched.
 */
object HajjAcademyStorage {

    private const val PREFS_NAME = "noor_hajj_academy_prefs"
    private const val KEY_STATE = "hajj_academy_progress_v1"

    private val _state = MutableStateFlow(HajjAcademyProgressState())
    val state: StateFlow<HajjAcademyProgressState> = _state.asStateFlow()

    @Volatile
    private var initialized = false

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun init(context: Context) {
        val raw = prefs(context).getString(KEY_STATE, null)
        _state.value = if (raw.isNullOrBlank()) HajjAcademyProgressState() else parse(raw)
        initialized = true
    }

    fun clearAllForTest(context: Context) {
        prefs(context).edit().clear().commit()
        _state.value = HajjAcademyProgressState()
        initialized = false
    }

    private fun ensureLoaded(context: Context) {
        if (!initialized) init(context)
    }

    fun recordLessonOpened(context: Context, lessonId: String) {
        ensureLoaded(context)
        save(context, _state.value.copy(lastOpenedLessonId = lessonId))
    }

    fun toggleLessonStudied(context: Context, lessonId: String): Boolean {
        ensureLoaded(context)
        val set = _state.value.studiedLessonIds.toMutableSet()
        val nowStudied = if (set.contains(lessonId)) {
            set.remove(lessonId)
            false
        } else {
            set.add(lessonId)
            true
        }
        save(context, _state.value.copy(studiedLessonIds = set))
        return nowStudied
    }

    fun toggleLessonBookmark(context: Context, lessonId: String): Boolean {
        ensureLoaded(context)
        val set = _state.value.bookmarkedLessonIds.toMutableSet()
        val nowBookmarked = if (set.contains(lessonId)) {
            set.remove(lessonId)
            false
        } else {
            set.add(lessonId)
            true
        }
        save(context, _state.value.copy(bookmarkedLessonIds = set))
        return nowBookmarked
    }

    fun toggleFiqhBookmark(context: Context, issueId: String): Boolean {
        ensureLoaded(context)
        val set = _state.value.bookmarkedFiqhIds.toMutableSet()
        val nowBookmarked = if (set.contains(issueId)) {
            set.remove(issueId)
            false
        } else {
            set.add(issueId)
            true
        }
        save(context, _state.value.copy(bookmarkedFiqhIds = set))
        return nowBookmarked
    }

    fun adjustTextScale(context: Context, delta: Float): Float {
        ensureLoaded(context)
        val next = (_state.value.textScale + delta).coerceIn(0.85f, 1.45f)
        save(context, _state.value.copy(textScale = next))
        return next
    }

    private fun save(context: Context, next: HajjAcademyProgressState) {
        _state.value = next
        val obj = JSONObject().apply {
            put("studiedLessons", JSONArray(next.studiedLessonIds.sorted()))
            put("bookmarkedLessons", JSONArray(next.bookmarkedLessonIds.sorted()))
            put("bookmarkedFiqh", JSONArray(next.bookmarkedFiqhIds.sorted()))
            if (!next.lastOpenedLessonId.isNullOrBlank()) put("lastOpenedLessonId", next.lastOpenedLessonId)
            put("textScale", next.textScale.toDouble())
        }
        prefs(context).edit().putString(KEY_STATE, obj.toString()).apply()
    }

    private fun parse(raw: String): HajjAcademyProgressState {
        return try {
            val o = JSONObject(raw)
            HajjAcademyProgressState(
                studiedLessonIds = toStringSet(o.optJSONArray("studiedLessons")),
                bookmarkedLessonIds = toStringSet(o.optJSONArray("bookmarkedLessons")),
                bookmarkedFiqhIds = toStringSet(o.optJSONArray("bookmarkedFiqh")),
                lastOpenedLessonId = o.optString("lastOpenedLessonId").ifBlank { null },
                textScale = o.optDouble("textScale", 1.0).toFloat().coerceIn(0.85f, 1.45f)
            )
        } catch (_: Exception) {
            HajjAcademyProgressState()
        }
    }

    private fun toStringSet(arr: JSONArray?): Set<String> {
        if (arr == null) return emptySet()
        val out = LinkedHashSet<String>(arr.length())
        for (i in 0 until arr.length()) {
            arr.optString(i).takeIf { it.isNotBlank() }?.let { out.add(it) }
        }
        return out
    }
}
