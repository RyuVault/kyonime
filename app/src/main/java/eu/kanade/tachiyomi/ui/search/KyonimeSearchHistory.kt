package eu.kanade.tachiyomi.ui.search

import tachiyomi.core.common.preference.PreferenceStore
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/**
 * Persisted search history for the KYONIME search screen. Stored as a single unit-separated
 * preference so ordering survives restarts and backup/restore picks it up for free.
 */
object KyonimeSearchHistory {

    private const val KEY = "pref_kyonime_search_history"
    private const val SEPARATOR = "\u001F"
    private const val MAX_ENTRIES = 20

    private val preference get() = Injekt.get<PreferenceStore>().getString(KEY, "")

    fun load(): List<String> = preference.get()
        .split(SEPARATOR)
        .map { it.replace('\n', ' ').trim() }
        .filter { it.isNotEmpty() }
        .distinct()

    /** Inserts [query] at the top and returns the new list. */
    fun add(query: String): List<String> {
        val clean = query.replace(SEPARATOR, " ").replace('\n', ' ').trim()
        if (clean.isEmpty()) return load()
        val next = (listOf(clean) + load().filterNot { it.equals(clean, ignoreCase = true) })
            .take(MAX_ENTRIES)
        write(next)
        return next
    }

    fun remove(query: String): List<String> {
        val next = load().filterNot { it == query }
        write(next)
        return next
    }

    fun clear(): List<String> {
        write(emptyList())
        return emptyList()
    }

    private fun write(entries: List<String>) {
        preference.set(entries.joinToString(SEPARATOR))
    }
}
