package com.nekonaru.pedeef.engine

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem

// An entry starts at a newline, semicolon or comma only when a page and "=" follow,
// so a title like "Chapter 1, Part 2" is not cut in half.
private val BOOKMARK_SEPARATOR = Regex("[,;\\n]\\s*(?=\\d+\\s*=)")

/** Titles go into a page=title spec, so separators and a leading page number are removed. */
internal fun sanitizeBookmarkTitle(title: String): String =
  title.replace(Regex("[,;\\n\\r]"), " ").trim().replace(Regex("^\\d+\\s*=\\s*"), "").take(80)

private fun writeBookmarks(bytes: ByteArray, spec: String, append: Boolean): ByteArray = loadPdf(bytes).use { doc ->
  val outline = if (append) doc.documentCatalog.documentOutline ?: PDDocumentOutline() else PDDocumentOutline()
  var added = 0
  for (raw in spec.split(BOOKMARK_SEPARATOR)) {
    val line = raw.trim()
    if (line.isEmpty()) continue
    val eq = line.indexOf('=')
    if (eq < 1) continue
    val page = line.substring(0, eq).trim().toIntOrNull() ?: continue
    val title = line.substring(eq + 1).trim()
    if (title.isEmpty() || page < 1 || page > doc.numberOfPages) continue
    val item = PDOutlineItem().apply {
      setTitle(title)
      setDestination(doc.getPage(page - 1))
    }
    outline.addLast(item)
    added++
  }
  if (added == 0) fail("No valid bookmarks. Use lines like: 1=Introduction, 5=Chapter One")
  doc.documentCatalog.setDocumentOutline(outline)
  doc.bytes()
}

/**
 * Replaces the document outline with entries from lines like "1=Introduction, 5=Chapter One".
 * Page numbers are 1-based; invalid or out-of-range lines are skipped.
 */
fun setBookmarks(bytes: ByteArray, spec: String): ByteArray = writeBookmarks(bytes, spec, append = false)

/** Adds entries to the existing outline instead of replacing it. */
fun addBookmarks(bytes: ByteArray, spec: String): ByteArray = writeBookmarks(bytes, spec, append = true)
