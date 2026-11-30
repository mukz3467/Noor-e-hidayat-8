package com.example.data.sins

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

/**
 * Lightweight offline SharedPreferences persistence for bookmarked sins and recently viewed history.
 */
object SinsPreferencesStore {

    private const val PREFS_NAME = "noor_sins_encyclopedia_prefs"
    private const val KEY_BOOKMARKS = "bookmarked_sin_ids"
    private const val KEY_RECENT = "recent_sin_ids"
    private const val MAX_RECENT = 20

    private val _bookmarkedIds = MutableStateFlow<Set<String>>(emptySet())
    val bookmarkedIds: StateFlow<Set<String>> = _bookmarkedIds.asStateFlow()

    private val _recentIds = MutableStateFlow<List<String>>(emptyList())
    val recentIds: StateFlow<List<String>> = _recentIds.asStateFlow()

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            _bookmarkedIds.value = readStringList(prefs.getString(KEY_BOOKMARKS, null)).toSet()
            _recentIds.value = readStringList(prefs.getString(KEY_RECENT, null))
            initialized = true
        }
    }

    fun toggleBookmark(context: Context?, sinId: String) {
        val current = _bookmarkedIds.value.toMutableSet()
        if (!current.add(sinId)) {
            current.remove(sinId)
        }
        _bookmarkedIds.value = current
        if (context != null) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_BOOKMARKS, writeStringList(current.toList())).apply()
        }
    }

    fun recordRecentlyViewed(context: Context?, sinId: String) {
        val updated = buildList {
            add(sinId)
            _recentIds.value.forEach { id ->
                if (id != sinId && size < MAX_RECENT) add(id)
            }
        }
        _recentIds.value = updated
        if (context != null) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_RECENT, writeStringList(updated)).apply()
        }
    }

    fun clearForTesting(context: Context? = null) {
        _bookmarkedIds.value = emptySet()
        _recentIds.value = emptyList()
        initialized = false
        if (context != null) {
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().clear().commit()
        }
    }

    private fun readStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> arr.optString(idx, "") }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    private fun writeStringList(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }
}
