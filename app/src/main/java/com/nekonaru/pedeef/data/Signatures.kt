package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class SavedSignature(val id: String, val name: String, val file: String, val created: Long = System.currentTimeMillis())

/** Named signatures, stored as PNG files with a JSON index. */
object Signatures {
  private val json = Json { ignoreUnknownKeys = true }
  private const val MAX = 20

  fun dir(context: Context): File = File(context.filesDir, "sign-images").apply { mkdirs() }
  private fun fileOf(context: Context) = File(context.filesDir, "signatures.json")

  fun load(context: Context): List<SavedSignature> = runCatching {
    json.decodeFromString<List<SavedSignature>>(fileOf(context).readText()).take(MAX)
  }.getOrDefault(emptyList())

  fun add(context: Context, name: String, png: ByteArray): List<SavedSignature> {
    if (name.isBlank()) return load(context)
    // A UUID: two saves in the same millisecond must not overwrite each other's PNG.
    val id = "sig-${java.util.UUID.randomUUID()}"
    val file = File(dir(context), "$id.png")
    runCatching { file.writeBytes(png) }
    val all = load(context) + SavedSignature(id, name.trim().take(30), file.absolutePath)
    val next = all.takeLast(MAX)
    // Write the index first: deleting PNGs before a failed write would leave dangling entries.
    if (runCatching { writeAtomic(fileOf(context), json.encodeToString(next)) }.isSuccess) {
      all.dropLast(MAX).forEach { runCatching { File(it.file).delete() } }
    }
    return next
  }

  fun remove(context: Context, id: String): List<SavedSignature> {
    val current = load(context)
    current.firstOrNull { it.id == id }?.let { runCatching { File(it.file).delete() } }
    val next = current.filterNot { it.id == id }
    runCatching { writeAtomic(fileOf(context), json.encodeToString(next)) }
    return next
  }
}
