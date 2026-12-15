package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/** Folders opened in Files lately, so Home can jump straight back to them. */
object RecentFolders {
  private const val MAX = 5
  private val json = Json { ignoreUnknownKeys = true }
  private fun fileOf(context: Context) = File(context.filesDir, "recent-folders.json")

  fun load(context: Context): List<String> = runCatching {
    json.decodeFromString<List<String>>(fileOf(context).readText()).take(MAX)
  }.getOrDefault(emptyList())

  // Read-modify-write on one file: serialize it, or two opens can lose an entry.
  private val lock = Any()

  fun add(context: Context, path: String): List<String> = synchronized(lock) {
    val next = (listOf(path) + load(context).filterNot { it == path }).take(MAX)
    runCatching { writeAtomic(fileOf(context), json.encodeToString(next)) }
    next
  }

  fun remove(context: Context, path: String): List<String> = synchronized(lock) {
    val next = load(context).filterNot { it == path }
    runCatching { writeAtomic(fileOf(context), json.encodeToString(next)) }
    next
  }

  fun clear(context: Context) = synchronized(lock) {
    runCatching { writeAtomic(fileOf(context), json.encodeToString(emptyList<String>())) }
    Unit
  }
}
