package com.nekonaru.pedeef.engine

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private fun requirePage(doc: PDDocument, pageNumber: Int) {
  if (pageNumber < 1 || pageNumber > doc.numberOfPages) fail("Page number is outside this document.")
}

/** Draws text at a position of one page, in displayed-page coordinates. */
fun addPageText(bytes: ByteArray, pageNumber: Int, body: String, x: Int, y: Int, fontPt: Int): ByteArray = loadPdf(bytes).use { doc ->
  requirePage(doc, pageNumber)
  if (body.isBlank()) fail("Write the text first.")
  val page = doc.getPage(pageNumber - 1)
  val cb = page.cropBox
  val rot = ((page.rotation % 360) + 360) % 360
  val dw = if (rot % 180 != 0) cb.height else cb.width
  val dh = if (rot % 180 != 0) cb.width else cb.height
  doc.draw(page) {
    saveGraphicsState()
    displayedFrame(rot, cb)
    setNonStrokingColor(0.1f, 0.1f, 0.1f)
    putText(
      com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA,
      fontPt.coerceIn(6, 48).toFloat(),
      winAnsi(body.take(400)),
      x.coerceIn(0, 100) / 100f * dw,
      dh * (1 - y.coerceIn(0, 100) / 100f),
      0f,
    )
    restoreGraphicsState()
  }
  doc.bytes()
}

fun addPageImageStamp(files: List<Named>, pageNumber: Int, x: Float, y: Float, size: Float): ByteArray {
  val pdf = files.firstOrNull { it.name.endsWith(".pdf", true) } ?: fail("Pick one PDF and one image.")
  val img = files.firstOrNull { !it.name.endsWith(".pdf", true) } ?: fail("Pick one PDF and one image.")
  val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
  runCatching { android.graphics.BitmapFactory.decodeByteArray(img.bytes, 0, img.bytes.size, bounds) }
  var sample = 1
  val longest = maxOf(bounds.outWidth, bounds.outHeight)
  while (longest / (sample * 2) >= 1600) sample *= 2
  val bitmap = runCatching {
    android.graphics.BitmapFactory.decodeByteArray(img.bytes, 0, img.bytes.size, android.graphics.BitmapFactory.Options().apply { inSampleSize = sample })
  }.getOrNull() ?: fail("Could not decode the image.")
  return loadPdf(pdf.bytes).use { doc ->
    requirePage(doc, pageNumber)
    val page = doc.getPage(pageNumber - 1)
    val cb = page.cropBox
    val rot = ((page.rotation % 360) + 360) % 360
    val dw = if (rot % 180 != 0) cb.height else cb.width
    val dh = if (rot % 180 != 0) cb.width else cb.height
    val ratio = bitmap.height.toFloat() / bitmap.width
    val wFrac = size.coerceIn(0.02f, 0.95f)
    val hFrac = (wFrac * dw * ratio / dh).coerceAtMost(0.95f)
    val image = com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory.createFromImage(doc, bitmap)
    bitmap.recycle()
    doc.draw(page) {
      saveGraphicsState()
      displayedFrame(rot, cb)
      drawImage(image, x.coerceIn(0f, 1f) * dw, dh * (1 - y.coerceIn(0f, 1f) - hFrac), wFrac * dw, hFrac * dh)
      restoreGraphicsState()
    }
    doc.bytes()
  }
}

fun setAnnotationAuthor(bytes: ByteArray, author: String): ByteArray = loadPdf(bytes).use { doc ->
  if (author.isBlank()) fail("Enter an author name.")
  var changed = 0
  for (i in 0 until doc.numberOfPages) {
    doc.getPage(i).annotations?.toList().orEmpty().forEach { a ->
      // On widgets /T is the form field name: renaming them would break the form.
      if (a is com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget) return@forEach
      runCatching {
        a.cosObject.setString(COSName.T, author.take(80))
        changed++
      }
    }
  }
  if (changed == 0) fail("This PDF has no annotations.")
  doc.bytes()
}

fun moveAnnotations(bytes: ByteArray, dx: Float, dy: Float): ByteArray = loadPdf(bytes).use { doc ->
  var changed = 0
  for (i in 0 until doc.numberOfPages) {
    val page = doc.getPage(i)
    val cb = page.cropBox
    page.annotations?.toList().orEmpty().forEach { a ->
      runCatching {
        val shiftX = dx * cb.width
        val shiftY = dy * cb.height
        val r = a.rectangle
        a.rectangle = PDRectangle(
          (r.lowerLeftX + shiftX).coerceIn(0f, cb.width),
          (r.lowerLeftY + shiftY).coerceIn(0f, cb.height),
          r.width,
          r.height,
        )
        // Markup annotations draw from /QuadPoints, not /Rect: shift them too.
        val quads = a.cosObject.getCOSArray(COSName.QUADPOINTS)
        if (quads != null) {
          for (k in 0 until quads.size()) {
            val item = quads.get(k)
            if (item is com.tom_roush.pdfbox.cos.COSNumber) {
              quads.set(k, com.tom_roush.pdfbox.cos.COSFloat(item.floatValue() + if (k % 2 == 0) shiftX else shiftY))
            }
          }
        }
        changed++
      }
    }
  }
  if (changed == 0) fail("This PDF has no annotations.")
  doc.bytes()
}

fun accessibilityCheck(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val catalog = doc.documentCatalog
  val lang = runCatching { catalog.cosObject.getString(COSName.LANG) }.getOrNull().orEmpty()
  val tagged = runCatching { catalog.structureTreeRoot != null }.getOrDefault(false)
  val title = doc.documentInformation.title.orEmpty()
  val images = (0 until doc.numberOfPages).sumOf { i ->
    runCatching {
      val res = doc.getPage(i).resources
      res?.xObjectNames?.count { name -> res.getXObject(name) is com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject } ?: 0
    }.getOrDefault(0)
  }
  // Count /Alt entries in the structure tree; /StructParents is a plain integer, not an array.
  val altTexts = runCatching {
    val visited = HashSet<com.tom_roush.pdfbox.cos.COSBase>()
    fun walk(node: com.tom_roush.pdfbox.cos.COSBase?, depth: Int): Int {
      if (node == null || depth > 10 || !visited.add(node)) return 0
      val dict = node as? com.tom_roush.pdfbox.cos.COSDictionary ?: return 0
      var total = if (dict.containsKey(COSName.getPDFName("Alt"))) 1 else 0
      for (key in dict.keySet()) {
        when (val value = dict.getDictionaryObject(key)) {
          is com.tom_roush.pdfbox.cos.COSDictionary -> total += walk(value, depth + 1)
          is com.tom_roush.pdfbox.cos.COSArray -> for (i in 0 until value.size()) total += walk(value.getObject(i), depth + 1)
        }
      }
      return total
    }
    walk(catalog.structureTreeRoot?.cosObject, 0)
  }.getOrDefault(0)
  val rows = listOf(
    "Language: " + (if (lang.isBlank()) "missing" else lang),
    "Tagged structure: " + (if (tagged) "yes" else "no"),
    "Document title: " + (if (title.isBlank()) "missing" else title),
    "Images: $images, structure entries with alt text hints: $altTexts",
    "Pages: ${doc.numberOfPages}",
  )
  textToPdf(rows.joinToString("\n"), "A4", 12)
}

fun pageToImage(bytes: ByteArray, pageNumber: Int, format: String, cacheDir: File): ByteArray = withTempPdf(bytes, cacheDir, "pageimg") { tmp ->
  val pfd = ParcelFileDescriptor.open(tmp, ParcelFileDescriptor.MODE_READ_ONLY)
  pfd.use { fd ->
    PdfRenderer(fd).use { r ->
      if (pageNumber < 1 || pageNumber > r.pageCount) fail("Page number is outside this document.")
      r.openPage(pageNumber - 1).use { page ->
        // Scale both sides by one factor: clamping only the height would squash the image.
        val scale = minOf(2f, 1600f / maxOf(1, page.width), 3200f / maxOf(1, page.height))
        val w = maxOf(1, (page.width * scale).toInt())
        val h = maxOf(1, (page.height * scale).toInt())
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.WHITE)
        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        ByteArrayOutputStream().use { out ->
          bmp.compress(if (format == "png") Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG, 92, out)
          bmp.recycle()
          out.toByteArray()
        }
      }
    }
  }
}

fun rotateToPortrait(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  var turned = 0
  for (page in doc.pages) {
    val cb = page.cropBox
    val rot = ((page.rotation % 360) + 360) % 360
    val shownW = if (rot % 180 != 0) cb.height else cb.width
    val shownH = if (rot % 180 != 0) cb.width else cb.height
    if (shownW > shownH) {
      page.rotation = (rot + 90) % 360
      turned++
    }
  }
  if (turned == 0) fail("Every page is already portrait.")
  doc.bytes()
}

/** Rebuilds a text PDF without lines that repeat at the top or bottom of most pages. */
fun stripHeadersFooters(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val stripper = PDFTextStripper().apply { sortByPosition = true }
  val pages = (1..doc.numberOfPages).map { i ->
    stripper.startPage = i
    stripper.endPage = i
    runCatching { stripper.getText(doc) }.getOrDefault("").lines()
  }
  if (pages.isEmpty()) fail("This document has no pages.")
  fun edgeCandidates(lines: List<String>, fromTop: Boolean): String? {
    val ordered = if (fromTop) lines else lines.reversed()
    return ordered.firstOrNull { it.isNotBlank() }?.trim()
  }
  val threshold = maxOf(2, pages.size / 2)
  val topRepeated = pages.mapNotNull { edgeCandidates(it, true) }.groupingBy { it }.eachCount().filter { it.value >= threshold }.keys
  val bottomRepeated = pages.mapNotNull { edgeCandidates(it, false) }.groupingBy { it }.eachCount().filter { it.value >= threshold }.keys
  if (topRepeated.isEmpty() && bottomRepeated.isEmpty()) fail("No repeated header or footer was found.")
  val cleaned = pages.map { lines ->
    lines.filterNot { line ->
      val t = line.trim()
      (t.isNotEmpty() && (t in topRepeated || t in bottomRepeated))
    }
  }
  val text = cleaned.mapIndexed { i, lines -> "--- Page ${i + 1} ---\n" + lines.joinToString("\n").trim() }.joinToString("\n\n")
  textToPdf(text, "A4", 11)
}

fun pageColorReport(bytes: ByteArray, cacheDir: File): ByteArray = withTempPdf(bytes, cacheDir, "colors") { tmp ->
  val rows = ArrayList<String>()
  val pfd = ParcelFileDescriptor.open(tmp, ParcelFileDescriptor.MODE_READ_ONLY)
  pfd.use { fd ->
    PdfRenderer(fd).use { r ->
      for (i in 0 until r.pageCount) {
        r.openPage(i).use { page ->
          val w = 160
          val h = maxOf(1, (page.height * (w.toFloat() / maxOf(1, page.width))).toInt().coerceAtMost(400))
          val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
          bmp.eraseColor(Color.WHITE)
          page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
          val px = IntArray(w * h)
          bmp.getPixels(px, 0, w, 0, 0, w, h)
          bmp.recycle()
          var colored = 0
          for (pixel in px) {
            val rr = (pixel shr 16) and 0xFF
            val gg = (pixel shr 8) and 0xFF
            val bb = pixel and 0xFF
            if (maxOf(rr, gg, bb) - minOf(rr, gg, bb) > 24) colored++
          }
          val pct = colored * 100 / maxOf(1, px.size)
          if (pct > 1) rows.add("Page ${i + 1}: $pct% colored pixels")
        }
      }
    }
  }
  textToPdf(if (rows.isEmpty()) "No colored pages found." else rows.joinToString("\n"), "A4", 11)
}

fun thumbnailZip(bytes: ByteArray, cacheDir: File): ByteArray = withTempPdf(bytes, cacheDir, "thumbs") { tmp ->
  val out = ByteArrayOutputStream()
  val pfd = ParcelFileDescriptor.open(tmp, ParcelFileDescriptor.MODE_READ_ONLY)
  pfd.use { fd ->
    PdfRenderer(fd).use { r ->
      ZipOutputStream(out).use { zip ->
        for (i in 0 until minOf(r.pageCount, 300)) {
          r.openPage(i).use { page ->
            val scale = minOf(200f / maxOf(1, page.width), 400f / maxOf(1, page.height))
            val w = maxOf(1, (page.width * scale).toInt())
            val h = maxOf(1, (page.height * scale).toInt())
            // PdfRenderer only accepts ARGB_8888; RGB_565 throws on most devices.
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            bmp.eraseColor(Color.WHITE)
            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            zip.putNextEntry(ZipEntry("page-%03d.png".format(i + 1)))
            bmp.compress(Bitmap.CompressFormat.PNG, 100, zip)
            zip.closeEntry()
            bmp.recycle()
          }
        }
      }
    }
  }
  out.toByteArray()
}

fun mergeWithBookmarks(files: List<Named>): ByteArray {
  if (files.isEmpty()) fail("Pick at least one PDF.")
  val merged = merge(files)
  val spec = ArrayList<String>()
  var offset = 0
  for (f in files) {
    val pages = loadPdf(f.bytes).use { it.numberOfPages }
    val outline = runCatching { readOutline(f.bytes) }.getOrDefault(emptyList())
    // Titles are user data and go into a page=title spec, so they are sanitized.
    if (outline.isEmpty()) {
      spec.add("${offset + 1}=${sanitizeBookmarkTitle(f.baseName)}")
    } else {
      outline.forEach { spec.add("${offset + it.second + 1}=${sanitizeBookmarkTitle(f.baseName + ": " + it.first)}") }
    }
    offset += pages
  }
  return runCatching { addBookmarks(merged, spec.joinToString("\n")) }.getOrDefault(merged)
}

fun extractBookmarkSection(bytes: ByteArray, query: String): ByteArray {
  if (query.isBlank()) fail("Enter a bookmark title.")
  // Document order first: two bookmarks may share a page, and the next entry is the real end.
  val ordered = readOutlineOrdered(bytes)
  if (ordered.isEmpty()) fail("This PDF has no bookmarks.")
  val match = ordered.indexOfFirst { it.first.contains(query, ignoreCase = true) }
  if (match < 0) fail("No bookmark contains that text.")
  val start = ordered[match].second
  val nextOrdered = ordered.getOrNull(match + 1)?.second
  val nextGreater = ordered.drop(match + 1).map { it.second }.filter { it > start }.minOrNull()
  val end = when {
    nextOrdered != null && nextOrdered > start -> nextOrdered
    nextGreater != null -> nextGreater
    else -> loadPdf(bytes).use { it.numberOfPages }
  }
  val keep = (start until end).toList()
  if (keep.isEmpty()) fail("That section is empty.")
  return organize(bytes, keep.map { PageOrder(it) })
}

fun bookmarkDepthReport(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val levels = HashMap<Int, Int>()
  var total = 0
  runCatching {
    fun walk(first: com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem?, depth: Int) {
      if (first == null || depth > 12) return
      var item: com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem? = first
      while (item != null && total < 10_000) {
        total++
        levels[depth] = (levels[depth] ?: 0) + 1
        walk(item.firstChild, depth + 1)
        item = item.nextSibling
      }
    }
    walk(doc.documentCatalog.documentOutline?.firstChild, 1)
  }
  if (total == 0) fail("This PDF has no bookmarks.")
  val rows = levels.entries.sortedBy { it.key }.map { "Level ${it.key}: ${it.value} items" }
  textToPdf("Total: $total\n" + rows.joinToString("\n"), "A4", 12)
}

fun flattenBookmarks(bytes: ByteArray): ByteArray {
  val outline = readOutline(bytes)
  if (outline.isEmpty()) fail("This PDF has no bookmarks.")
  return setBookmarks(bytes, outline.joinToString("\n") { "${it.second + 1}=${it.first.replace(Regex("[,;\\n\\r]"), " ")}" })
}

fun searchBookmarks(bytes: ByteArray, query: String): ByteArray {
  val outline = readOutline(bytes)
  if (outline.isEmpty()) fail("This PDF has no bookmarks.")
  val hits = outline.filter { it.first.contains(query, ignoreCase = true) }
  if (hits.isEmpty()) fail("No bookmark contains that text.")
  return textToPdf(hits.joinToString("\n") { "p${it.second + 1}  ${it.first}" }, "A4", 11)
}
