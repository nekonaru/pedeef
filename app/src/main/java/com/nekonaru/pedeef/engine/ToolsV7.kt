package com.nekonaru.pedeef.engine

import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.pdmodel.PageLayout
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionGoTo
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageFitWidthDestination
import com.tom_roush.pdfbox.pdmodel.interactive.viewerpreferences.PDViewerPreferences
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.security.MessageDigest

fun setDocumentLanguage(bytes: ByteArray, language: String): ByteArray = loadPdf(bytes).use { doc ->
  if (language.isBlank()) fail("Enter a language tag, for example en or id.")
  doc.documentCatalog.cosObject.setString(COSName.LANG, language.trim())
  doc.bytes()
}

fun setViewerPreferences(bytes: ByteArray, layout: String): ByteArray = loadPdf(bytes).use { doc ->
  val catalog = doc.documentCatalog
  // Never point /ViewerPreferences at the catalog itself: start from the existing dict or a new one.
  val existing = catalog.viewerPreferences?.cosObject ?: com.tom_roush.pdfbox.cos.COSDictionary()
  catalog.viewerPreferences = PDViewerPreferences(existing).apply {
    setDisplayDocTitle(true)
    setReadingDirection(PDViewerPreferences.READING_DIRECTION_L2R)
  }
  catalog.pageLayout = when (layout) {
    "two" -> PageLayout.TWO_PAGE_LEFT
    "twoRight" -> PageLayout.TWO_PAGE_RIGHT
    "oneColumn" -> PageLayout.ONE_COLUMN
    else -> PageLayout.SINGLE_PAGE
  }
  doc.bytes()
}

fun setInitialView(bytes: ByteArray, pageNumber: Int): ByteArray = loadPdf(bytes).use { doc ->
  if (pageNumber < 1 || pageNumber > doc.numberOfPages) fail("Page number is outside this document.")
  val dest = PDPageFitWidthDestination().apply { setPage(doc.getPage(pageNumber - 1)) }
  doc.documentCatalog.openAction = PDActionGoTo().apply { setDestination(dest) }
  doc.bytes()
}

fun setPdfVersion(bytes: ByteArray, version: String): ByteArray = loadPdf(bytes).use { doc ->
  val v = version.toFloatOrNull() ?: fail("Pick a supported version.")
  if (v < 1.0f || v > 2.0f) fail("Pick a version between 1.0 and 2.0.")
  doc.version = v
  doc.bytes()
}

fun removeThumbnails(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  var removed = 0
  for (page in doc.pages) {
    if (page.cosObject.containsKey(COSName.THUMB)) { page.cosObject.removeItem(COSName.THUMB); removed++ }
  }
  if (removed == 0) fail("This PDF has no stored thumbnails.")
  doc.bytes()
}

fun optimizeForWeb(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  for (page in doc.pages) page.cosObject.removeItem(COSName.THUMB)
  doc.documentCatalog.metadata = null
  java.io.ByteArrayOutputStream().use { out ->
    // Object streams and cross-reference streams keep the file compact for sharing.
    doc.save(out)
    out.toByteArray()
  }
}

fun setMediaBox(bytes: ByteArray, width: Int, height: Int): ByteArray = loadPdf(bytes).use { doc ->
  if (width !in 50..20_000 || height !in 50..20_000) fail("Use a size between 50 and 20000 points.")
  val rect = PDRectangle(width.toFloat(), height.toFloat())
  for (page in doc.pages) {
    // Both boxes: an existing CropBox would otherwise keep the old visible size.
    page.mediaBox = rect
    page.cropBox = rect
  }
  doc.bytes()
}

fun setCropBox(bytes: ByteArray, width: Int, height: Int): ByteArray = loadPdf(bytes).use { doc ->
  if (width !in 50..20_000 || height !in 50..20_000) fail("Use a size between 50 and 20000 points.")
  val rect = PDRectangle(width.toFloat(), height.toFloat())
  for (page in doc.pages) {
    page.cropBox = rect
    // A crop larger than the media box is invalid, so the media box grows per axis only.
    val media = page.mediaBox
    if (media.width < width || media.height < height) {
      page.mediaBox = PDRectangle(maxOf(media.width, width.toFloat()), maxOf(media.height, height.toFloat()))
    }
  }
  doc.bytes()
}

fun addBleedMarks(bytes: ByteArray, bleedPt: Int): ByteArray = loadPdf(bytes).use { doc ->
  if (bleedPt !in 3..72) fail("Use a bleed between 3 and 72 points.")
  for (page in doc.pages) {
    val trim = page.cropBox
    val bleed = bleedPt.toFloat()
    val grown = PDRectangle(trim.lowerLeftX - bleed, trim.lowerLeftY - bleed, trim.width + 2 * bleed, trim.height + 2 * bleed)
    page.mediaBox = grown
    page.cropBox = grown
    PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
      cs.setStrokingColor(0f, 0f, 0f)
      cs.setLineWidth(0.4f)
      val length = bleed * 0.7f
      // Marks grow away from the trim, so the corner direction flips.
      val corners = listOf(Triple(trim.lowerLeftX, trim.lowerLeftY, -1f), Triple(trim.upperRightX, trim.upperRightY, 1f))
      for ((x, y, dir) in corners) {
        cs.moveTo(x, y + dir * bleed); cs.lineTo(x, y + dir * (bleed - length))
        cs.moveTo(x + dir * bleed, y); cs.lineTo(x + dir * (bleed - length), y)
      }
      cs.stroke()
    }
  }
  doc.bytes()
}

/** Widens each page on the binding edge, alternating left and right, without moving the content. */
fun mirrorMargins(bytes: ByteArray, marginPt: Int): ByteArray = loadPdf(bytes).use { doc ->
  if (marginPt !in 1..144) fail("Use a margin between 1 and 144 points.")
  val margin = marginPt.toFloat()
  doc.pages.forEachIndexed { index, page ->
    val box = page.mediaBox
    val left = if (index % 2 == 0) margin else 0f
    val right = if (index % 2 == 0) 0f else margin
    val widened = PDRectangle(box.lowerLeftX - left, box.lowerLeftY, box.width + left + right, box.height)
    page.mediaBox = widened
    page.cropBox = widened
  }
  doc.bytes()
}

fun pageRatioReport(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val rows = (0 until doc.numberOfPages).map { i ->
    val box = doc.getPage(i).cropBox
    val ratio = if (box.height > 0) box.width / box.height else 0f
    val odd = ratio < 0.55f || ratio > 1.9f
    "${i + 1}: ${box.width.toInt()}x${box.height.toInt()} ratio=%.2f%s".format(ratio, if (odd) "  unusual" else "")
  }
  textToPdf(rows.joinToString("\n"), "A4", 10)
}

fun addBookmarksFromSearch(bytes: ByteArray, phrase: String, cacheDir: java.io.File): ByteArray {
  if (phrase.isBlank()) fail("Enter a phrase first.")
  val found = searchPdf(bytes, phrase, cacheDir)
  if (found.pages.isEmpty()) fail("That phrase was not found.")
  val clean = phrase.replace(Regex("[,;\\n\\r]"), " ").take(60)
  val spec = found.pages.joinToString("\n") { page -> "${page + 1}=$clean (p${page + 1})" }
  return addBookmarks(bytes, spec)
}

fun removeAllBookmarks(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  if (doc.documentCatalog.documentOutline == null) fail("This PDF has no bookmarks.")
  doc.documentCatalog.documentOutline = null
  doc.bytes()
}

fun exportBookmarksJson(bytes: ByteArray): ByteArray {
  val outline = readOutline(bytes)
  if (outline.isEmpty()) fail("This PDF has no bookmarks.")
  val items = outline.joinToString(",", prefix = "[", postfix = "]") { (title, page) ->
    "{\"title\":${jsonString(title)},\"page\":${page + 1}}"
  }
  return items.toByteArray(Charsets.UTF_8)
}

private fun jsonString(value: String): String {
  val out = StringBuilder("\"")
  for (ch in value) when {
    ch == '\\' -> out.append("\\\\")
    ch == '"' -> out.append("\\\"")
    ch == '\n' -> out.append("\\n")
    ch.code < 0x20 -> out.append("\\u%04x".format(ch.code))
    else -> out.append(ch)
  }
  return out.append('"').toString()
}

fun importBookmarksJson(bytes: ByteArray, raw: String): ByteArray {
  val array = runCatching { Json.parseToJsonElement(raw) as JsonArray }.getOrNull() ?: fail("Use a JSON array of title and page.")
  val spec = array.mapNotNull { element ->
    // One guard for the whole element: a non-primitive title or page must not throw.
    runCatching {
      val obj = element.jsonObject
      val title = obj["title"]?.jsonPrimitive?.contentOrNull ?: return@runCatching null
      val page = obj["page"]?.jsonPrimitive?.intOrNull ?: return@runCatching null
      "$page=${title.replace(Regex("[,;\\n\\r]"), " ")}"
    }.getOrNull()
  }.joinToString("\n")
  if (spec.isBlank()) fail("No valid bookmark rows were found.")
  return setBookmarks(bytes, spec)
}

fun csvToTablePdf(csv: String, size: String): ByteArray {
  val rows = csv.lines().filter { it.isNotBlank() }.map { it.split(',') }
  if (rows.isEmpty()) fail("Paste CSV first.")
  val columns = rows.maxOf { it.size }
  val widths = (0 until columns).map { col -> rows.maxOf { it.getOrNull(col)?.length ?: 0 }.coerceAtMost(40) }
  val (pageW, pageH) = SIZES[size] ?: SIZES.getValue("A4")
  val font = com.tom_roush.pdfbox.pdmodel.font.PDType1Font.COURIER
  val fontPt = 8f
  val lineHeight = 11f
  val margin = 36f
  PDDocument().use { doc ->
    var page: com.tom_roush.pdfbox.pdmodel.PDPage? = null
    var cs: PDPageContentStream? = null
    var y = 0f
    var first = true
    fun startPage() {
      cs?.close()
      page = com.tom_roush.pdfbox.pdmodel.PDPage(PDRectangle(pageW, pageH)).also { doc.addPage(it) }
      cs = PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).also {
        it.beginText(); it.setFont(font, fontPt)
      }
      y = pageH - margin
      first = true
    }
    for (row in rows) {
      if (page == null || y < margin) startPage()
      val line = (0 until columns).joinToString("  ") { col -> (row.getOrNull(col) ?: "").take(widths[col]).padEnd(widths[col]) }
      // Monospaced font and preserved spacing keep the columns aligned.
      if (first) { cs!!.newLineAtOffset(margin, y); first = false } else cs!!.newLineAtOffset(0f, -lineHeight)
      cs!!.showText(winAnsi(line))
      y -= lineHeight
    }
    cs?.close()
    return java.io.ByteArrayOutputStream().use { doc.save(it); it.toByteArray() }
  }
}

fun jsonToPdf(raw: String, size: String): ByteArray {
  val element = runCatching { Json.parseToJsonElement(raw) }.getOrNull() ?: fail("That is not valid JSON.")
  val pretty = Json { prettyPrint = true }
  return textToPdf(pretty.encodeToString(kotlinx.serialization.json.JsonElement.serializer(), element), size, 10)
}

fun markdownToPdf(markdown: String, size: String): ByteArray {
  if (markdown.isBlank()) fail("Paste Markdown first.")
  val text = markdown.lines().joinToString("\n") { line ->
    when {
      line.startsWith("### ") -> line.removePrefix("### ").uppercase()
      line.startsWith("## ") -> line.removePrefix("## ").uppercase()
      line.startsWith("# ") -> line.removePrefix("# ").uppercase() + "\n"
      else -> line.replace("**", "").replace("`", "")
    }
  }
  return textToPdf(text, size, 11)
}

fun wordFrequencyReport(bytes: ByteArray): ByteArray {
  val words = extractText(bytes).lowercase().split(Regex("[^a-z0-9]+")).filter { it.length > 2 }
  if (words.isEmpty()) fail("No readable words were found.")
  val counts = words.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(50)
  return textToPdf(counts.joinToString("\n") { "${it.value}\t${it.key}" }, "A4", 11)
}

fun pageChecksumReport(bytes: ByteArray): ByteArray {
  val digest = MessageDigest.getInstance("SHA-256")
  val rows = loadPdf(bytes).use { doc ->
    val stripper = com.tom_roush.pdfbox.text.PDFTextStripper()
    (1..doc.numberOfPages).map { page ->
      stripper.startPage = page
      stripper.endPage = page
      val text = runCatching { stripper.getText(doc) }.getOrDefault("")
      val hash = digest.digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
      "$page  $hash"
    }
  }
  return textToPdf(rows.joinToString("\n"), "A4", 8)
}

fun fontEmbedReport(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val rows = LinkedHashSet<String>()
  for (page in doc.pages) {
    val resources = page.resources ?: continue
    for (name in resources.fontNames) {
      runCatching {
        val font = resources.getFont(name)
        val embedded = runCatching { font.isEmbedded }.getOrDefault(false)
        rows.add("${name.name}\t${font.name}\t${if (embedded) "embedded" else "not embedded"}")
      }
    }
  }
  if (rows.isEmpty()) fail("No font resource was found.")
  textToPdf("resource\tfont\tstate\n" + rows.joinToString("\n"), "A4", 10)
}
