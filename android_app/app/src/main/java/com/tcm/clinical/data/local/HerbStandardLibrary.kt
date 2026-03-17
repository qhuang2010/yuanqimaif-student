package com.tcm.clinical.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.InputStreamReader
import java.util.Locale

data class HerbLibraryPayload(
    @SerializedName("standard_count")
    val standardCount: Int = 0,
    @SerializedName("alias_count")
    val aliasCount: Int = 0,
    @SerializedName("search_term_count")
    val searchTermCount: Int = 0,
    val entries: List<HerbStandardEntry> = emptyList()
)

data class HerbStandardEntry(
    @SerializedName("standard_name")
    val standardName: String = "",
    val pinyin: String = "",
    val initials: String = "",
    @SerializedName("alt_initials")
    val altInitials: List<String> = emptyList(),
    val aliases: List<String> = emptyList(),
    @SerializedName("alias_initials")
    val aliasInitials: List<String> = emptyList(),
    @SerializedName("alias_alt_initials")
    val aliasAltInitials: List<String> = emptyList()
)

data class HerbSearchEntry(
    val displayName: String,
    val standardName: String,
    val pinyin: String,
    val initials: String,
    val extraInitials: List<String> = emptyList(),
    val isAlias: Boolean = false
)

class HerbStandardLibrary private constructor(
    private val entries: List<HerbSearchEntry>
) {
    fun search(query: String, limit: Int = 8): List<HerbSearchEntry> {
        val keyword = query.trim().lowercase(Locale.ROOT).replace(" ", "")
        if (keyword.isBlank()) return emptyList()

        return entries
            .mapNotNull { entry ->
                val score = matchScore(entry, keyword)
                if (score == null) null else score to entry
            }
            .sortedWith(
                compareByDescending<Pair<Int, HerbSearchEntry>> { it.first }
                    .thenByDescending { it.second.isAlias }
                    .thenBy { it.second.displayName.length }
                    .thenBy { it.second.displayName }
            )
            .map { it.second }
            .distinctBy { it.displayName }
            .take(limit)
    }

    private fun matchScore(entry: HerbSearchEntry, keyword: String): Int? {
        val name = entry.displayName.lowercase(Locale.ROOT)
        val pinyin = entry.pinyin.lowercase(Locale.ROOT)
        val initials = entry.initials.lowercase(Locale.ROOT)
        val extraInitialExactMatch = entry.extraInitials.firstOrNull { it.lowercase(Locale.ROOT) == keyword }
        val extraInitialMatch = entry.extraInitials.firstOrNull { it.lowercase(Locale.ROOT).startsWith(keyword) }

        return when {
            name == keyword -> 120
            name.startsWith(keyword) -> 100
            pinyin == keyword -> 95
            initials == keyword -> 92
            extraInitialExactMatch != null -> 91
            extraInitialMatch != null -> 90
            pinyin.startsWith(keyword) -> 85
            initials.startsWith(keyword) -> 82
            name.contains(keyword) -> 78
            pinyin.contains(keyword) -> 70
            else -> null
        }
    }

    companion object {
        @Volatile
        private var cached: HerbStandardLibrary? = null

        fun get(context: Context): HerbStandardLibrary {
            return cached ?: synchronized(this) {
                cached ?: load(context.applicationContext).also { cached = it }
            }
        }

        private fun load(context: Context): HerbStandardLibrary {
            context.assets.open("herb_standard_library.json").use { input ->
                InputStreamReader(input, Charsets.UTF_8).use { reader ->
                    val payload = Gson().fromJson(reader, HerbLibraryPayload::class.java)
                    val searchEntries = payload.entries.flatMap { entry ->
                        buildList {
                            add(
                                HerbSearchEntry(
                                    displayName = entry.standardName,
                                    standardName = entry.standardName,
                                    pinyin = entry.pinyin,
                                    initials = entry.initials,
                                    extraInitials = entry.altInitials
                                )
                            )
                            entry.aliases.forEachIndexed { index, alias ->
                                add(
                                    HerbSearchEntry(
                                        displayName = alias,
                                        standardName = entry.standardName,
                                        pinyin = alias,
                                        initials = entry.aliasInitials.getOrNull(index) ?: "",
                                        extraInitials = entry.aliasAltInitials.filter { it.startsWith(entry.aliasInitials.getOrNull(index) ?: "") } + entry.aliasAltInitials,
                                        isAlias = true
                                    )
                                )
                            }
                        }
                    }
                    return HerbStandardLibrary(searchEntries)
                }
            }
        }
    }
}
