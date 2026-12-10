package com.nekonaru.pedeef.engine

import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem

/** PDF outline (bookmarks) as pairs of title and zero-based page index, sorted by page. */
fun readOutline(bytes: ByteArray): List<Pair<String, Int>> = loadPdf(bytes).use { src ->
  val marks = ArrayList<Pair<String, Int>>()
  var guard = 0
  // Nested outlines are the normal case: walk children, not only the top level.
  fun visit(first: PDOutlineItem?, depth: Int) {
    if (first == null || depth > 12) return
    var item: PDOutlineItem? = first
    while (item != null && guard++ < 10_000) {
      val page = runCatching { item!!.findDestinationPage(src) }.getOrNull()
      val i = page?.let { src.pages.indexOf(it) } ?: -1
      if (i >= 0) marks.add((item!!.title?.takeIf { it.isNotBlank() } ?: "Section") to i)
      visit(item!!.firstChild, depth + 1)
      item = item!!.nextSibling
    }
  }
  visit(src.documentCatalog.documentOutline?.firstChild, 0)
  marks.sortBy { it.second }
  marks
}
