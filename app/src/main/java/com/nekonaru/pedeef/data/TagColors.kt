package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/** Optional color assigned to a tag name. Stored as hex strings. */
object TagColors {
  /** Bumped on every change so the Files list repaints its dots. */
  private val versionState = androidx.compose.runtime.mutableIntStateOf(0)
  val version: Int get() = versionState.intValue

  private val json = Json { ignoreUnknownKeys = true }
  private fun fileOf(context: Context) = File(context.filesDir, "tag-colors.json")

  fun load(context: Context): Map<String, String> = runCatching {
    json.decodeFromString<Map<String, String>>(fileOf(context).readText())
  }.getOrDefault(emptyMap())

  fun set(context: Context, tag: String, color: String): Map<String, String> {
    val next = load(context).toMutableMap()
    next[tag] = color
    runCatching { writeAtomic(fileOf(context), json.encodeToString(next)) }
    synchronized(versionState) { versionState.intValue = versionState.intValue + 1 }
    return next
  }
}
