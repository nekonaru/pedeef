package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class SortProfile(val id: String, val name: String, val sort: String, val filter: String = "all")

object SortProfiles {
  private val json = Json { ignoreUnknownKeys = true }
  private fun fileOf(context: Context) = File(context.filesDir, "sort-profiles.json")

  fun load(context: Context): List<SortProfile> = runCatching {
    json.decodeFromString<List<SortProfile>>(fileOf(context).readText())
  }.getOrDefault(emptyList())

  fun add(context: Context, item: SortProfile): List<SortProfile> {
    val next = load(context).filterNot { it.id == item.id } + item
    runCatching { writeAtomic(fileOf(context), json.encodeToString(next)) }
    return next
  }
}
