package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class SavedSearch(val id: String, val name: String, val query: String, val filter: String = "all")

object SavedSearches {
  private val json = Json { ignoreUnknownKeys = true }
  private const val MAX = 30
  private fun fileOf(context: Context) = File(context.filesDir, "saved-searches.json")

  fun load(context: Context): List<SavedSearch> = runCatching {
    json.decodeFromString<List<SavedSearch>>(fileOf(context).readText()).take(MAX)
  }.getOrDefault(emptyList())

  fun add(context: Context, item: SavedSearch): List<SavedSearch> {
    val next = (load(context).filterNot { it.id == item.id } + item).takeLast(MAX)
    runCatching { writeAtomic(fileOf(context), json.encodeToString(next)) }
    return next
  }

  fun remove(context: Context, id: String): List<SavedSearch> {
    val next = load(context).filterNot { it.id == id }
    runCatching { writeAtomic(fileOf(context), json.encodeToString(next)) }
    return next
  }
}
