package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class ActivityEntry(val id: String, val action: String, val target: String, val time: Long)

object ActivityLog {
  private val json = Json { ignoreUnknownKeys = true }
  private const val MAX = 100
  private fun fileOf(context: Context) = File(context.filesDir, "activity.json")

  fun load(context: Context): List<ActivityEntry> = runCatching {
    json.decodeFromString<List<ActivityEntry>>(fileOf(context).readText()).take(MAX)
  }.getOrDefault(emptyList())

  fun add(context: Context, action: String, target: String) {
    val entry = ActivityEntry("${System.currentTimeMillis()}", action, target.take(160), System.currentTimeMillis())
    val next = (listOf(entry) + load(context)).take(MAX)
    runCatching { writeAtomic(fileOf(context), json.encodeToString(next)) }
  }

  fun clear(context: Context) {
    runCatching { writeAtomic(fileOf(context), "[]") }
  }
}
