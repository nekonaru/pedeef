package com.nekonaru.pedeef.engine

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RectF
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotation
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipInputStream

private class RegexCollector(val regex: Regex) : PDFTextStripper() {
  val boxes = ArrayList<RectF>()
  init { sortByPosition = true }

  override fun writeString(text: String?, positions: MutableList<TextPosition>?) {
    if (text == null || positions.isNullOrEmpty() || !regex.containsMatchIn(text)) return
    // Map each regex match range in the full line onto the glyphs it covers. Testing single
    // glyphs would miss a match that spans them (for example a ligature), leaving text unredacted.
    val full = DeadlineCharSequence(positions.joinToString("") { it.unicode.toString() })
    val ranges = try {
      regex.findAll(full).map { it.range }.toList()
    } catch (_: java.util.concurrent.TimeoutException) {
      slowPattern()
    }
    if (ranges.isEmpty()) return
    val matches = ArrayList<TextPosition>()
    var offset = 0
    for (position in positions) {
      val length = position.unicode.toString().length
      val start = offset
      val end = offset + length
      if (ranges.any { it.first < end && it.last + 1 > start }) matches.add(position)
      offset = end
    }
    if (matches.isEmpty()) return
    textBox(matches)?.let { boxes.add(it) }
  }
}


/**
 * Text that aborts matching once the deadline passes. The regex engine reads characters
 * through this, so catastrophic backtracking stops instead of hanging the thread.
 */
internal class DeadlineCharSequence(private val text: String, private val budgetMs: Long = 8_000) : CharSequence {
  private val deadline = System.currentTimeMillis() + budgetMs
  override val length: Int get() = text.length
  override fun get(index: Int): Char {
    if (System.currentTimeMillis() > deadline) throw java.util.concurrent.TimeoutException("regex deadline")
    return text[index]
  }
  override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
    DeadlineCharSequence(text.substring(startIndex, endIndex), budgetMs)
}

private fun slowPattern(): Nothing = fail("That pattern is too slow to run safely.")

private fun normalized(text: String) = text.lowercase().replace(Regex("\\s+"), "")

private fun compilePattern(pattern: String, vararg options: RegexOption): Regex {
  if (pattern.length > 120 || Regex("(\\([^)]*[+*][^)]*\\))[+*{]").containsMatchIn(pattern)) {
    fail("That pattern is too complex or too long.")
  }
  return Regex(pattern, options.toSet())
}

/** Converts fractional boxes from SearchResult into the Box shape used by redactPdf. */
private fun rectsToBoxes(rects: List<RectF>): List<Box> = rects.map {
  listOf(it.left, it.top, it.right - it.left, it.bottom - it.top)
}

fun redactPhrase(bytes: ByteArray, phrase: String, cacheDir: File): ByteArray {
  if (phrase.isBlank()) fail("Enter a phrase first.")
  val found = searchPdf(bytes, phrase, cacheDir)
  if (found.pages.isEmpty()) fail("That phrase was not found.")
  // A matched page without a box would stay readable while the run reports success.
  val missing = found.pages.filter { found.boxes[it].isNullOrEmpty() }
  if (missing.isNotEmpty()) {
    fail("Could not mark page(s) ${missing.take(5).joinToString { (it + 1).toString() }}. Redact them by area instead.")
  }
  val boxes = found.boxes.filterValues { it.isNotEmpty() }.mapKeys { (k, _) -> k.toString() }.mapValues { (_, rects) -> rectsToBoxes(rects) }
  if (boxes.isEmpty()) fail("The phrase was found but its position could not be marked. Try selecting the area manually.")
  // Note: the redacted pages become images, so re-searching the text layer would only confirm
  // that they were rasterized. Verifying the pixels needs OCR on the device.
  return redactPdf(bytes, boxes, cacheDir)
}

fun redactRegex(bytes: ByteArray, pattern: String, cacheDir: File): ByteArray {
  val regex = runCatching { compilePattern(pattern, RegexOption.IGNORE_CASE) }.getOrNull() ?: fail("That pattern is not valid.")
  var total = 0
  val boxes = withTempPdf(bytes, cacheDir, "rxredact") { tmp ->
    PDDocument.load(tmp).use { doc ->
      val result = HashMap<String, List<Box>>()
      for (i in 0 until doc.numberOfPages) {
        val collector = RegexCollector(regex).apply { startPage = i + 1; endPage = i + 1 }
        runCatching { collector.getText(doc) }
        if (collector.boxes.isEmpty()) continue
        val page = doc.getPage(i)
        val box = page.cropBox
        val rot = ((page.rotation % 360) + 360) % 360
        // TextPosition is in stored page space, but redactPdf paints on the displayed (rotated)
        // page image. Mirror the mapping Search.kt uses, or the boxes miss on rotated pages.
        result["$i"] = collector.boxes.map { b ->
          val f = listOf(b.left / box.width, b.top / box.height, (b.right - b.left) / box.width, (b.bottom - b.top) / box.height)
          if (rot == 0) f
          else {
            val flipped = listOf(f[0], 1 - f[1] - f[3], f[2], f[3])
            val u = unrotate(flipped, rot)
            listOf(u[0], u[1], u[2], u[3])
          }
        }
        total += collector.boxes.size
      }
      result
    }
  }
  if (total == 0) fail("That pattern was not found.")
  return redactPdf(bytes, boxes, cacheDir)
}

fun replaceTextFlat(name: String, bytes: ByteArray, from: String, to: String): ByteArray {
  if (from.isBlank()) fail("Enter text to replace.")
  val text = extractText(bytes)
  if (!normalized(text).contains(normalized(from))) fail("That text was not found.")
  val replaced = text.replace(from, to, ignoreCase = true)
  if (replaced == text) fail("That text could not be replaced.")
  return textToPdf(replaced, "A4", 11)
}

fun highlightRegex(bytes: ByteArray, pattern: String): ByteArray {
  val regex = runCatching { compilePattern(pattern, RegexOption.IGNORE_CASE) }.getOrNull() ?: fail("That pattern is not valid.")
  val text = DeadlineCharSequence(extractText(bytes))
  val match = try {
    regex.find(text)
  } catch (_: java.util.concurrent.TimeoutException) {
    slowPattern()
  } ?: fail("That pattern was not found.")
  return highlightPhrase(bytes, match.value)
}

private fun drawPhraseLines(bytes: ByteArray, phrase: String, cacheDir: File, strike: Boolean): ByteArray {
  if (phrase.isBlank()) fail("Enter a phrase first.")
  val found = searchPdf(bytes, phrase, cacheDir)
  if (found.pages.isEmpty()) fail("That phrase was not found.")
  var drawn = 0
  val result = withTempPdf(bytes, cacheDir, "lines") { tmp ->
    PDDocument.load(tmp).use { doc ->
      for ((page, rects) in found.boxes) {
        if (page !in 0 until doc.numberOfPages || rects.isEmpty()) continue
        val p = doc.getPage(page)
        val cb = p.cropBox
        val rot = ((p.rotation % 360) + 360) % 360
        // Search boxes are in displayed space. Draw inside the displayed frame instead of
        // converting each box by hand, so every rotation is handled exactly.
        val dw = if (rot % 180 != 0) cb.height else cb.width
        val dh = if (rot % 180 != 0) cb.width else cb.height
        val stream = PDPageContentStream(doc, p, PDPageContentStream.AppendMode.APPEND, true)
        if (strike) stream.setStrokingColor(1f, 0f, 0f) else stream.setStrokingColor(0f, 0f, 1f)
        stream.setLineWidth(1.2f)
        stream.saveGraphicsState()
        stream.displayedFrame(rot, cb)
        for (r in rects) {
          val x1 = r.left * dw
          val x2 = r.right * dw
          val y = dh * (if (strike) 1 - (r.top + r.bottom) / 2 else 1 - r.bottom)
          stream.moveTo(x1, y)
          stream.lineTo(x2, y)
          drawn++
        }
        stream.stroke()
        stream.restoreGraphicsState()
        stream.close()
      }
      doc.bytes()
    }
  }
  // A phrase spread over several lines can match the page but yield no line box.
  if (drawn == 0) fail("The phrase was found but its position could not be marked.")
  return result
}

fun underlinePhrase(bytes: ByteArray, phrase: String, cacheDir: File): ByteArray = drawPhraseLines(bytes, phrase, cacheDir, false)
fun strikePhrase(bytes: ByteArray, phrase: String, cacheDir: File): ByteArray = drawPhraseLines(bytes, phrase, cacheDir, true)

fun attachmentReport(name: String, bytes: ByteArray): ByteArray {
  val files = extractAttachments(bytes)
  if (files.isEmpty()) fail("This PDF has no attachments.")
  val rows = files.map { "${it.name}.${it.ext}  -  ${fmtSizeForReport(it.bytes.size)}" }
  return textToPdf("$name\n\n" + rows.joinToString("\n"), "A4", 11)
}

private fun fmtSizeForReport(size: Int): String = when {
  size < 1024 -> "$size B"
  size < 1024 * 1024 -> "${size / 1024} KB"
  else -> "%.1f MB".format(size / (1024f * 1024f))
}

/** Web links in the document as 1-based page and URL. */
fun hyperlinksOf(bytes: ByteArray): List<Pair<Int, String>> = loadPdf(bytes).use { doc ->
  val out = ArrayList<Pair<Int, String>>()
  for (i in 0 until doc.numberOfPages) {
    val annotations = doc.getPage(i).annotations?.toList().orEmpty()
    annotations.forEach { a ->
      val action = runCatching { (a as? com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink)?.action }.getOrNull()
      val uri = runCatching { (action as? com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionURI)?.uri }.getOrNull()
      if (!uri.isNullOrBlank()) out.add((i + 1) to uri)
    }
  }
  out
}

private fun namedDestination(doc: PDDocument, name: String): com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDDestination? {
  // The destination name tree stores page destinations, possibly across kid nodes.
  fun find(node: com.tom_roush.pdfbox.pdmodel.common.PDNameTreeNode<com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination>?): com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination? {
    node ?: return null
    runCatching { node.names?.get(name) }.getOrNull()?.let { return it }
    node.kids.orEmpty().forEach { kid -> find(kid)?.let { return it } }
    return null
  }
  return runCatching { find(doc.documentCatalog.names?.dests) }.getOrNull()
}

/** Internal links as 1-based from page and 1-based target page. */
fun internalLinksOf(bytes: ByteArray): List<Pair<Int, Int>> = loadPdf(bytes).use { doc ->
  val out = ArrayList<Pair<Int, Int>>()
  for (i in 0 until doc.numberOfPages) {
    doc.getPage(i).annotations?.toList().orEmpty().forEach { a ->
      val link = a as? com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink
      val direct = runCatching { link?.destination }.getOrNull()
      val fromAction = runCatching {
        (link?.action as? com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionGoTo)?.destination
      }.getOrNull()
      val dest = direct ?: fromAction
      val target = runCatching {
        when (dest) {
          is com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination -> dest.retrievePageNumber()
          is com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDNamedDestination ->
            (namedDestination(doc, dest.namedDestination)
              as? com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination)?.retrievePageNumber()
          else -> null
        }
      }.getOrNull()
      if (target != null && target >= 0) out.add((i + 1) to (target + 1))
    }
  }
  out
}

fun extractHyperlinks(bytes: ByteArray): ByteArray {
  val links = hyperlinksOf(bytes)
  if (links.isEmpty()) fail("This PDF has no web links.")
  return textToPdf(links.joinToString("\n") { "${it.first}: ${it.second}" }, "A4", 11)
}

fun removeHyperlinks(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  var removed = 0
  for (i in 0 until doc.numberOfPages) {
    val page = doc.getPage(i)
    val annotations = page.annotations?.toList().orEmpty()
    val kept = annotations.filterNot { it is com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink }
    removed += annotations.size - kept.size
    if (kept.size != annotations.size) page.setAnnotations(kept)
  }
  if (removed == 0) fail("This PDF has no web links.")
  doc.bytes()
}

fun wordCountReport(name: String, bytes: ByteArray): ByteArray {
  val text = extractText(bytes)
  val words = text.split(Regex("\\s+")).count { it.isNotBlank() }
  return textToPdf("Document: $name\nWords: $words\nCharacters: ${text.length}\nPages: ${loadPdf(bytes).use { it.numberOfPages }}", "A4", 12)
}

fun readingTimeReport(bytes: ByteArray): ByteArray {
  val words = extractText(bytes).split(Regex("\\s+")).count { it.isNotBlank() }
  val minutes = maxOf(1, (words + 199) / 200)
  return textToPdf("Estimated reading time: $minutes minute(s)", "A4", 14)
}

private fun regexReport(bytes: ByteArray, regex: Regex, title: String): ByteArray {
  val found = regex.findAll(extractText(bytes)).map { it.value }.distinct().toList()
  if (found.isEmpty()) fail("No $title were found.")
  return textToPdf(found.joinToString("\n"), "A4", 11)
}

fun extractEmails(bytes: ByteArray): ByteArray = regexReport(bytes, Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"), "email addresses")
fun extractPhones(bytes: ByteArray): ByteArray = regexReport(bytes, Regex("\\+?[0-9][0-9\\s().-]{7,}[0-9]"), "phone numbers")
fun redactEmails(bytes: ByteArray, cacheDir: File): ByteArray = redactRegex(bytes, "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", cacheDir)
fun redactPhones(bytes: ByteArray, cacheDir: File): ByteArray = redactRegex(bytes, "\\+?[0-9][0-9\\s().-]{7,}[0-9]", cacheDir)

fun compareTextPdfs(a: ByteArray, b: ByteArray): ByteArray {
  val left = extractText(a).lines().toSet()
  val right = extractText(b).lines().toSet()
  val rows = listOf("Only in first:") + (left - right).take(80) + listOf("", "Only in second:") + (right - left).take(80)
  return textToPdf(rows.joinToString("\n"), "A4", 10)
}

fun splitByTextRegex(name: String, bytes: ByteArray, pattern: String): List<Output> {
  val regex = runCatching { compilePattern(pattern, RegexOption.MULTILINE) }.getOrNull() ?: fail("That pattern is not valid.")
  val text = extractText(bytes)
  val parts = regex.split(text).filter { it.isNotBlank() }
  if (parts.size < 2) fail("That pattern did not split the document.")
  // The whole part goes in: textToPdf already paginates, so nothing is silently dropped.
  return parts.mapIndexed { i, part -> Output("$name-part-${i + 1}", textToPdf(part, "A4", 11)) }
}

fun removePagesByPhrase(bytes: ByteArray, phrase: String, cacheDir: File): ByteArray {
  if (phrase.isBlank()) fail("Enter a phrase first.")
  val found = searchPdf(bytes, phrase, cacheDir)
  if (found.pages.isEmpty()) fail("That phrase was not found.")
  val keep = (0 until loadPdf(bytes).use { it.numberOfPages }).filterNot { it in found.pages }
  if (keep.isEmpty()) fail("Every page matched that phrase.")
  return organize(bytes, keep.map { PageOrder(it) })
}

fun keepPagesByPhrase(bytes: ByteArray, phrase: String, cacheDir: File): ByteArray {
  val found = searchPdf(bytes, phrase, cacheDir)
  if (found.pages.isEmpty()) fail("That phrase was not found.")
  return organize(bytes, found.pages.map { PageOrder(it) })
}

fun removeEmptyAnnotations(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  var removed = 0
  for (i in 0 until doc.numberOfPages) {
    val page = doc.getPage(i)
    val annotations = page.annotations?.toList().orEmpty()
    val kept = annotations.filter { a ->
      val subtype = a.subtype ?: ""
      val isNote = listOf("Text", "FreeText", "Highlight", "Underline", "StrikeOut").any { subtype.contains(it, ignoreCase = true) }
      val keep = !isNote || (a.contents ?: "").isNotBlank()
      if (!keep) removed++
      keep
    }
    if (kept.size != annotations.size) page.setAnnotations(kept)
  }
  if (removed == 0) fail("No empty annotations were found.")
  doc.bytes()
}

fun zipToPdf(zipBytes: ByteArray): ByteArray {
  val images = ArrayList<Pair<String, android.graphics.Bitmap>>()
  var heldBytes = 0L
  ZipInputStream(ByteArrayInputStream(zipBytes)).use { zip ->
    var entry = zip.nextEntry
    while (entry != null) {
      if (!entry.isDirectory && Regex("\\.(jpg|jpeg|png)$", RegexOption.IGNORE_CASE).containsMatchIn(entry.name)) {
        // ZipEntry.size can be -1 or lie, so the read itself is capped.
        val buffer = java.io.ByteArrayOutputStream()
        val chunk = ByteArray(64 * 1024)
        var total = 0
        var tooLarge = false
        while (true) {
          val read = zip.read(chunk)
          if (read < 0) break
          total += read
          if (total > 20 * 1024 * 1024) { tooLarge = true; break }
          buffer.write(chunk, 0, read)
        }
        if (!tooLarge) runCatching { decodeScaled(buffer.toByteArray()) }.getOrNull()?.let { bitmap ->
          // Cap by real memory, not entry count: each decoded bitmap can be many MB.
          if (heldBytes + bitmap.byteCount > 128L * 1024 * 1024) { bitmap.recycle(); return@let }
          heldBytes += bitmap.byteCount
          images.add(entry.name to bitmap)
        }
      }
      entry = zip.nextEntry
      if (images.size >= 50 || heldBytes >= 128L * 1024 * 1024) break
    }
  }
  if (images.isEmpty()) fail("No images were found in that ZIP.")
  try {
    return imagesToPdf(images)
  } finally {
    // The PDF owns its own copies, so the decoded bitmaps can go immediately.
    images.forEach { it.second.recycle() }
  }
}

fun exportAttachmentsZip(name: String, bytes: ByteArray): ByteArray {
  val files = extractAttachments(bytes)
  if (files.isEmpty()) fail("This PDF has no attachments.")
  return zipFiles(files.map { Named("$name-${it.name}.${it.ext}", it.bytes) })
}

fun pageLabelReport(name: String, bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val rows = (0 until doc.numberOfPages).map { i -> "${i + 1}\t${doc.getPage(i).cropBox.width.toInt()}x${doc.getPage(i).cropBox.height.toInt()}" }
  textToPdf("Page labels for $name\n\n" + rows.joinToString("\n"), "A4", 10)
}

fun textLayerCheck(name: String, bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val stripper = PDFTextStripper()
  val missing = ArrayList<Int>()
  for (i in 1..doc.numberOfPages) {
    stripper.startPage = i
    stripper.endPage = i
    val len = runCatching { stripper.getText(doc).trim().length }.getOrDefault(0)
    if (len < 3) missing.add(i)
  }
  val text = if (missing.isEmpty()) "Every page has a readable text layer." else "Pages without readable text: ${missing.joinToString(", ")}"
  textToPdf("$name\n$text", "A4", 12)
}

fun addLinksFromCsv(bytes: ByteArray, csv: String, cacheDir: File): ByteArray {
  var result = bytes
  var added = 0
  csv.lines().forEach { line ->
    val parts = line.split(',').map { it.trim() }
    if (parts.size == 2) {
      val page = parts[0].toIntOrNull() ?: return@forEach
      runCatching {
        result = addLink(result, page, parts[1])
        added++
      }
    }
  }
  if (added == 0) fail("Use lines like: 1, https://example.com")
  @Suppress("UNUSED_PARAMETER") val ignored = cacheDir
  return result
}

fun blankFromPageSizes(bytes: ByteArray, size: String): ByteArray = loadPdf(bytes).use { doc ->
  val count = doc.numberOfPages
  if (count < 1) fail("This document has no pages.")
  blankPdf(count, size)
}

fun pageSizesCsv(name: String, bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val rows = (0 until doc.numberOfPages).map { i ->
    val b = doc.getPage(i).cropBox
    "${i + 1},${b.width.toInt()},${b.height.toInt()}"
  }
  ("page,width,height\n" + rows.joinToString("\n")).toByteArray(Charsets.UTF_8)
}

fun textUpperCase(name: String, bytes: ByteArray): ByteArray =
  textToPdf(extractText(bytes).uppercase(), "A4", 11).also { @Suppress("UNUSED_PARAMETER") val ignored = name }

fun textLowerCase(name: String, bytes: ByteArray): ByteArray =
  textToPdf(extractText(bytes).lowercase(), "A4", 11).also { @Suppress("UNUSED_PARAMETER") val ignored = name }

fun pageContactSheet(bytes: ByteArray, cacheDir: File, columns: Int = 4): ByteArray {
  val pages = withTempPdf(bytes, cacheDir, "sheet") { tmp ->
    val fd = ParcelFileDescriptor.open(tmp, ParcelFileDescriptor.MODE_READ_ONLY)
    fd.use {
      PdfRenderer(it).use { r ->
        (0 until minOf(r.pageCount, 60)).map { i ->
          r.openPage(i).use { p ->
            val w = 220
            // Cap the height for extreme page ratios, this is only a contact sheet.
            val h = minOf(maxOf(1, (w * p.height.toFloat() / p.width).toInt()), 1600)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
            bmp.eraseColor(Color.WHITE)
            p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bmp
          }
        }
      }
    }
  }
  try {
    val cellW = 230
    val cellH = 300
    val rows = (pages.size + columns - 1) / columns
    val sheet = Bitmap.createBitmap(cellW * columns, cellH * rows, Bitmap.Config.RGB_565)
    sheet.eraseColor(Color.WHITE)
    val canvas = android.graphics.Canvas(sheet)
    pages.forEachIndexed { i, bmp ->
      val x = (i % columns) * cellW + 5
      val y = (i / columns) * cellH + 5
      canvas.drawBitmap(bmp, x.toFloat(), y.toFloat(), null)
    }
    val out = ByteArrayOutputStream()
    sheet.compress(Bitmap.CompressFormat.JPEG, 85, out)
    return out.toByteArray()
  } finally {
    pages.forEach { it.recycle() }
  }
}
