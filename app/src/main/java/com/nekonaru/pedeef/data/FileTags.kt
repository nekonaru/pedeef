package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/** Simple string tags attached to file paths, stored locally as JSON. */
object FileTags {
  /** Bumped on every change so the Files list refreshes its tag dots. */
  private val versionState = androidx.compose.runtime.mutableIntStateOf(0)
  val version: Int get() = versionState.intValue

  private val json = Json { ignoreUnknownKeys = true }
  private fun fileOf(context: Context) = File(context.filesDir, "file-tags.json")

  fun load(context: Context): Map<String, List<String>> = runCatching {
    json.decodeFromString<Map<String, List<String>>>(fileOf(context).readText())
  }.getOrDefault(emptyMap())

  private fun save(context: Context, map: Map<String, List<String>>) {
    // Keep the newest 500 paths so the file cannot grow forever.
    val capped = if (map.size > 500) map.entries.toList().takeLast(500).associate { it.key to it.value } else map
    runCatching { writeAtomic(fileOf(context), json.encodeToString(capped)) }
  }

  fun tagsFor(context: Context, path: String): List<String> = load(context)[path].orEmpty()

  fun toggle(context: Context, path: String, tag: String): List<String> {
    val map = load(context).toMutableMap()
    val next = map[path].orEmpty().toMutableList()
    if (tag in next) next.remove(tag) else next.add(tag)
    map[path] = next.takeLast(8)
    save(context, map)
    synchronized(versionState) { versionState.intValue = versionState.intValue + 1 }
    return map[path]!!
  }

  /** Applies one tag to many paths with a single load and write. */
  fun addTo(context: Context, paths: Collection<String>, tag: String): Map<String, List<String>> {
    val clean = tag.trim().take(24)
    if (clean.isEmpty() || paths.isEmpty()) return load(context)
    val map = load(context).toMutableMap()
    paths.forEach { path ->
      val next = map[path].orEmpty().toMutableList()
      if (clean !in next) next.add(clean)
      map[path] = next.takeLast(8)
    }
    save(context, map)
    synchronized(versionState) { versionState.intValue = versionState.intValue + 1 }
    return map
  }

  fun allTags(context: Context): List<String> =
    load(context).values.flatten().distinct().sorted()

  fun prune(context: Context, existing: Set<String>) {
    save(context, load(context).filterKeys { it in existing })
  }
}
