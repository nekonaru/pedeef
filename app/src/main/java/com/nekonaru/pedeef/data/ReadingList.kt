package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class ReadingItem(val path: String, val status: String = "todo", val added: Long = System.currentTimeMillis())

/** A simple queue of documents to read, stored locally. */
object ReadingList {
  private val json = Json { ignoreUnknownKeys = true }
  private const val MAX = 100
  private fun fileOf(context: Context) = File(context.filesDir, "reading-list.json")

  fun load(context: Context): List<ReadingItem> = runCatching {
    json.decodeFromString<List<ReadingItem>>(fileOf(context).readText()).take(MAX)
  }.getOrDefault(emptyList())

  fun save(context: Context, items: List<ReadingItem>) {
    // Keep the newest entries: add() appends, so the first 100 would drop the new item.
    runCatching { writeAtomic(fileOf(context), json.encodeToString(items.takeLast(MAX))) }
  }

  fun add(context: Context, path: String): List<ReadingItem> {
    val next = load(context).filterNot { it.path == path } + ReadingItem(path)
    save(context, next)
    return next
  }

  fun setStatus(context: Context, path: String, status: String): List<ReadingItem> {
    val next = load(context).map { if (it.path == path) it.copy(status = status) else it }
    save(context, next)
    return next
  }

  fun remove(context: Context, path: String): List<ReadingItem> {
    val next = load(context).filterNot { it.path == path }
    save(context, next)
    return next
  }
}
