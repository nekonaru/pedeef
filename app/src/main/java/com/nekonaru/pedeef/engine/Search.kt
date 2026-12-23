package com.nekonaru.pedeef.engine

import android.graphics.RectF
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import java.io.File

/** Page indices containing the query plus highlight boxes for each, as fractions of the page. */
data class SearchResult(val pages: List<Int>, val boxes: Map<Int, List<RectF>>)

private class LineHighlight(val needle: String) : PDFTextStripper() {
  val boxes = ArrayList<RectF>()
  private val lineText = StringBuilder()
  private val linePositions = ArrayList<TextPosition>()
  init { sortByPosition = true }

  private fun norm(s: String) = s.lowercase().replace(Regex("\\s+"), "")

  private fun flush() {
    if (linePositions.isNotEmpty() && lineText.isNotEmpty() && norm(lineText.toString()).contains(norm(needle))) {
      textBox(linePositions)?.let { boxes.add(it) }
    }
    lineText.setLength(0)
    linePositions.clear()
  }

  override fun writeString(text: String?, textPositions: MutableList<TextPosition>?) {
    if (text == null || textPositions.isNullOrEmpty()) return
    // writeString is called per word, so a phrase can span calls: buffer the whole line.
    val y = textPositions[0].yDirAdj
    if (linePositions.isNotEmpty() && kotlin.math.abs(linePositions.last().yDirAdj - y) > 1f) flush()
    lineText.append(text)
    linePositions.addAll(textPositions)
  }

  override fun writeLineSeparator() {
    flush()
    super.writeLineSeparator()
  }

  override fun endPage(page: com.tom_roush.pdfbox.pdmodel.PDPage?) {
    flush()
    super.endPage(page)
  }
}

/** Searches every page for the needle and returns page indices plus line highlight boxes. */
fun searchPdf(bytes: ByteArray, query: String, cacheDir: File): SearchResult = withTempPdf(bytes, cacheDir, "searchhl") { tmp ->
  searchPdfFile(tmp, query)
}

/** Same search on a PDF that already exists as a file, for example a viewer render session. */
fun searchPdfFile(tmp: File, query: String): SearchResult {
  val needle = norm(query)
  if (needle.isEmpty()) return SearchResult(emptyList(), emptyMap())
  return PDDocument.load(tmp).use { doc ->
    val pages = ArrayList<Int>()
    val boxes = HashMap<Int, List<RectF>>()
    val stripper = PDFTextStripper()
    for (i in 0 until doc.numberOfPages) {
      stripper.startPage = i + 1
      stripper.endPage = i + 1
      val found = runCatching { norm(stripper.getText(doc)).contains(needle) }.getOrDefault(false)
      if (!found) continue
      pages.add(i)
      val page = doc.getPage(i)
      val rot = ((page.rotation % 360) + 360) % 360
      if (rot == 0) {
        val cb = page.cropBox
        val collector = LineHighlight(query)
        collector.startPage = i + 1
        collector.endPage = i + 1
        runCatching { collector.getText(doc) }
        boxes[i] = collector.boxes.map {
          RectF(it.left / cb.width, it.top / cb.height, it.right / cb.width, it.bottom / cb.height)
        }
      } else {
        // Highlight boxes from PDFBox are stored-space, y measured from page top. Flip y before mapping
        // back to the displayed page, or rotated pages get mirrored boxes.
        val cb = page.cropBox
        val collector = LineHighlight(query)
        collector.startPage = i + 1
        collector.endPage = i + 1
        runCatching { collector.getText(doc) }
        boxes[i] = collector.boxes.map { b ->
          val f = listOf(b.left / cb.width, b.top / cb.height, (b.right - b.left) / cb.width, (b.bottom - b.top) / cb.height)
          val f2 = listOf(f[0], 1 - f[1] - f[3], f[2], f[3])
          val u = unrotate(f2, rot)
          RectF(u[0], u[1], u[0] + u[2], u[1] + u[3])
        }
      }
    }
    SearchResult(pages, boxes)
  }
}

private fun norm(s: String) = s.lowercase().replace(Regex("\\s+"), "")
