package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class Recipe(
  val id: String,
  val name: String,
  val workflowId: String,
  val outputPattern: String = "{name}-{date}",
  val sourceFolder: String = "",
  val maxFiles: Int = 100,
  val created: Long = System.currentTimeMillis(),
)

/** Saved batch recipes. Everything is local JSON in app storage. */
object Recipes {
  private val json = Json { ignoreUnknownKeys = true }
  private const val MAX = 50
  private fun fileOf(context: Context) = File(context.filesDir, "recipes.json")

  fun load(context: Context): List<Recipe> = runCatching {
    json.decodeFromString<List<Recipe>>(fileOf(context).readText()).take(MAX)
  }.getOrDefault(emptyList())

  fun save(context: Context, items: List<Recipe>): List<Recipe> {
    val capped = items.takeLast(MAX)
    runCatching { writeAtomic(fileOf(context), json.encodeToString(capped)) }
    return capped
  }

  fun add(context: Context, item: Recipe): List<Recipe> =
    save(context, load(context).filterNot { it.id == item.id } + item)

  fun remove(context: Context, id: String): List<Recipe> =
    save(context, load(context).filterNot { it.id == id })

  /** Expands {name}, {date}, {time} and {n} without touching the file system. */
  fun expand(pattern: String, name: String, index: Int): String {
    val now = java.util.Date()
    return pattern
      .replace("{name}", name)
      .replace("{n}", index.toString())
      .replace("{date}", java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(now))
      .replace("{time}", java.text.SimpleDateFormat("HHmmss", java.util.Locale.US).format(now))
  }
}
