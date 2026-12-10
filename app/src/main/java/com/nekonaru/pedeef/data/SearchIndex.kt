package com.nekonaru.pedeef.data

import android.content.Context
import com.nekonaru.pedeef.engine.readCapped
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class IndexedDocument(val path: String, val size: Long, val modified: Long, val pages: List<String>)

data class IndexHit(val path: String, val page: Int, val snippet: String)

/**
 * Local full-text index over the file tree. Text is extracted on IO, capped per page and per
 * document, and stored in app-private JSON, so searching never re-parses PDFs.
 */
object SearchIndex {
  private val json = Json { ignoreUnknownKeys = true }
  private const val MAX_DOCS = 200
  private const val MAX_PAGES = 60
  private const val MAX_CHARS_PER_PAGE = 1500

  private fun fileOf(context: Context) = File(context.filesDir, "search-index.json")

  fun load(context: Context): List<IndexedDocument> = runCatching {
    json.decodeFromString<List<IndexedDocument>>(fileOf(context).readText())
  }.getOrDefault(emptyList())

  fun save(context: Context, items: List<IndexedDocument>) {
    // Drop documents that no longer exist: extracted text must not outlive the file.
    val alive = items.filter { File(it.path).exists() }.takeLast(MAX_DOCS)
    runCatching { writeAtomic(fileOf(context), json.encodeToString(alive)) }
  }

  /** Removes index entries for deleted files. */
  fun remove(context: Context, paths: Set<String>) {
    if (paths.isEmpty()) return
    save(context, load(context).filterNot { it.path in paths })
  }

  fun clear(context: Context) {
    runCatching { fileOf(context).delete() }
  }

  /** Indexes one document if it is new or changed. Returns true when the index was updated. */
  fun index(context: Context, file: File): Boolean = indexAll(context, listOf(file)) > 0

  /**
   * Indexes many documents with a single load and a single save. Doing it per file
   * would re-read and re-write the whole index for every document.
   */
  fun indexAll(context: Context, files: List<File>): Int {
    var current = load(context)
    var changed = 0
    for (file in files) {
      if (!file.isFile || !file.name.endsWith(".pdf", true) || file.length() > 100L * 1024 * 1024) continue
      val existing = current.firstOrNull { it.path == file.absolutePath }
      if (existing != null && existing.size == file.length() && existing.modified == file.lastModified()) continue
      val pages = runCatching {
        val bytes = file.inputStream().use { it.readCapped(100L * 1024 * 1024) } ?: return@runCatching emptyList()
        com.tom_roush.pdfbox.pdmodel.PDDocument.load(bytes).use { doc ->
          val stripper = com.tom_roush.pdfbox.text.PDFTextStripper()
          (1..minOf(doc.numberOfPages, MAX_PAGES)).map { page ->
            stripper.startPage = page
            stripper.endPage = page
            runCatching { stripper.getText(doc) }.getOrDefault("").take(MAX_CHARS_PER_PAGE)
          }
        }
      }.getOrDefault(emptyList())
      if (pages.isEmpty()) continue
      current = current.filterNot { it.path == file.absolutePath } +
        IndexedDocument(file.absolutePath, file.length(), file.lastModified(), pages)
      changed++
    }
    if (changed > 0) save(context, current)
    return changed
  }

  fun search(context: Context, query: String, limit: Int = 40): List<IndexHit> {
    val needle = query.trim().lowercase()
    if (needle.length < 2) return emptyList()
    val hits = ArrayList<IndexHit>()
    for (doc in load(context)) {
      // Never show text from a file that no longer exists.
      if (!File(doc.path).exists()) continue
      doc.pages.forEachIndexed { page, text ->
        // Case-insensitive search on the original text: lowercasing can change string length
        // (for example the Turkish dotted I), which would make the offsets invalid.
        val at = text.indexOf(needle, ignoreCase = true)
        if (at >= 0) {
          val start = (at - 40).coerceIn(0, text.length)
          val end = (at + needle.length + 80).coerceIn(start, text.length)
          hits.add(IndexHit(doc.path, page + 1, text.substring(start, end).replace(Regex("\\s+"), " ").trim()))
          if (hits.size >= limit) return hits
        }
      }
    }
    return hits
  }
}
