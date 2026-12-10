package com.nekonaru.pedeef.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Remembers which page each document was last viewed on, so reopening it continues where the user left off.
 * Keyed by name + byte size; when a file is replaced by a different document with the same name it is best effort.
 * Capped at 200 entries; oldest entries are dropped. The JSON is parsed once and kept in memory.
 */
object ReadingPositions {
  private const val MAX = 200
  private val json = Json { ignoreUnknownKeys = true }
  private var cachedPath: String? = null
  private var cached: LinkedHashMap<String, Int>? = null

  /** Bumped on every save so Home can refresh the continue-reading card. */
  private val versionState = androidx.compose.runtime.mutableIntStateOf(0)
  private val versionLock = Any()
  val version: Int get() = versionState.intValue

  private fun fileOf(appContext: android.content.Context) = File(appContext.filesDir, "reading-positions.json")

  private fun loadAll(appContext: android.content.Context): LinkedHashMap<String, Int> =
    runCatching {
      val raw = json.decodeFromString<Map<String, Int>>(fileOf(appContext).readText())
      LinkedHashMap(raw)
    }.getOrDefault(LinkedHashMap())

  @Synchronized
  private fun mapOf(appContext: android.content.Context): LinkedHashMap<String, Int> {
    val path = appContext.filesDir.path
    val current = cached
    if (cachedPath == path && current != null) return current
    return loadAll(appContext).also {
      cached = it
      cachedPath = path
    }
  }

  /** Page number (1-based) the user was last on, or null when unknown. */
  @Synchronized
  fun pageFor(appContext: android.content.Context, key: String): Int? = mapOf(appContext)[key]

  /** The document read most recently, as its key and page. */
  @Synchronized
  fun latest(appContext: android.content.Context): Pair<String, Int>? =
    mapOf(appContext).entries.lastOrNull()?.let { it.key to it.value }

  // One background writer for saves that must outlive the screen, for example on viewer dispose.
  private val writer = java.util.concurrent.Executors.newSingleThreadExecutor()

  fun saveAsync(appContext: android.content.Context, key: String, page: Int) {
    if (page < 1) return
    val app = appContext.applicationContext
    runCatching { writer.execute { runCatching { save(app, key, page) } } }
  }

  @Synchronized
  fun save(appContext: android.content.Context, key: String, page: Int) {
    if (page < 1) return
    val map = mapOf(appContext)
    // Same page and already the newest entry: nothing to do. Otherwise re-insert to mark recency,
    // so reopening a document at the same page still counts as the latest read.
    if (map[key] == page && map.keys.lastOrNull() == key) return
    map.remove(key)
    map[key] = page
    while (map.size > MAX) map.remove(map.keys.first())
    // Atomic write: never leave a half-written JSON behind on a kill.
    runCatching { writeAtomic(fileOf(appContext), json.encodeToString(map)) }
    synchronized(versionLock) { versionState.intValue = versionState.intValue + 1 }
  }
}
