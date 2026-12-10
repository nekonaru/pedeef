package com.nekonaru.pedeef.engine

import android.graphics.Bitmap
import android.graphics.Color
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

private fun metaMap(bytes: ByteArray): LinkedHashMap<String, String> = loadPdf(bytes).use { doc ->
  val info = doc.documentInformation
  linkedMapOf(
    "title" to info.title.orEmpty(),
    "author" to info.author.orEmpty(),
    "subject" to info.subject.orEmpty(),
    "keywords" to info.keywords.orEmpty(),
    "creator" to info.creator.orEmpty(),
    "producer" to info.producer.orEmpty(),
    "created" to (info.creationDate?.timeInMillis?.toString() ?: ""),
    "modified" to (info.modificationDate?.timeInMillis?.toString() ?: ""),
  )
}

private fun jsonEscape(value: String): String {
  val out = StringBuilder()
  for (ch in value) when {
    ch == '\\' -> out.append("\\\\")
    ch == '"' -> out.append("\\\"")
    ch == '\n' -> out.append("\\n")
    ch == '\r' -> out.append("\\r")
    ch == '\t' -> out.append("\\t")
    ch.code < 0x20 -> out.append("\\u%04x".format(ch.code))
    else -> out.append(ch)
  }
  return out.toString()
}

fun metadataReportJson(bytes: ByteArray): ByteArray {
  val rows = metaMap(bytes).entries.joinToString(",") { "\"${it.key}\":\"${jsonEscape(it.value)}\"" }
  return "{$rows}".toByteArray(Charsets.UTF_8)
}

fun metadataFromJson(bytes: ByteArray, raw: String): ByteArray {
  val values = runCatching { Json.parseToJsonElement(raw) as JsonObject }.getOrNull() ?: fail("Use a JSON object of metadata keys and values.")
  if (values.isEmpty()) fail("The JSON object is empty.")
  return loadPdf(bytes).use { doc ->
    val info = doc.documentInformation
    for ((key, element) in values) {
      val value = ((element as? JsonPrimitive)?.contentOrNull ?: continue).take(512)
      when (key.lowercase()) {
        "title" -> info.title = value
        "author" -> info.author = value
        "subject" -> info.subject = value
        "keywords" -> info.keywords = value
        "creator" -> info.creator = value
        "producer" -> info.producer = value
      }
    }
    doc.bytes()
  }
}

fun setTitleFromFilename(bytes: ByteArray, filename: String): ByteArray = loadPdf(bytes).use { doc ->
  val title = filename.substringBeforeLast('.').ifBlank { "Document" }
  doc.documentInformation.title = title.take(200)
  doc.bytes()
}

fun compareMetadata(aName: String, aBytes: ByteArray, bName: String, bBytes: ByteArray): ByteArray {
  val left = metaMap(aBytes)
  val right = metaMap(bBytes)
  val rows = (left.keys + right.keys).distinct().mapNotNull { key ->
    val l = left[key].orEmpty()
    val r = right[key].orEmpty()
    if (l == r) null else "$key\n  $aName: $l\n  $bName: $r"
  }
  return textToPdf(if (rows.isEmpty()) "Metadata is identical." else rows.joinToString("\n\n"), "A4", 10)
}

fun setDocumentDate(bytes: ByteArray, date: String): ByteArray = loadPdf(bytes).use { doc ->
  val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { isLenient = false }
  val parsed = runCatching {
    require(date.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
    format.parse(date)
  }.getOrNull() ?: fail("Use a date like 2026-12-31.")
  val cal = java.util.Calendar.getInstance().apply { time = parsed }
  doc.documentInformation.creationDate = cal
  doc.documentInformation.modificationDate = cal
  doc.bytes()
}

private fun imagesGrid(images: List<Named>, columns: Int): ByteArray {
  if (images.isEmpty()) fail("Pick at least one image.")
  val cols = columns.coerceIn(1, 6)
  val rows = (images.size + cols - 1) / cols
  // A PDF page is limited to 14400 pt per side: reject an oversized grid instead of producing an invalid page.
  if (rows > 6) fail("Too many images for one page. Use fewer images or more columns.")
  val cellW = 240
  val cellH = 240
  val W = (cols * cellW).toFloat()
  val H = (rows * cellH).toFloat()
  return PDDocument().use { doc ->
    val page = PDPage(PDRectangle(W, H)).also { doc.addPage(it) }
    PDPageContentStream(doc, page).use { cs ->
      // Decode, draw and recycle one image at a time, never all at once.
      images.forEachIndexed { i, image ->
        val bmp = runCatching { decodeScaled(image.bytes) }.getOrNull() ?: return@forEachIndexed
        try {
          val img = LosslessFactory.createFromImage(doc, bmp)
          val scale = minOf(cellW.toFloat() / bmp.width, cellH.toFloat() / bmp.height) * 0.9f
          val w = bmp.width * scale
          val h = bmp.height * scale
          val col = i % cols
          val row = i / cols
          cs.drawImage(img, col * cellW + (cellW - w) / 2, H - (row + 1) * cellH + (cellH - h) / 2, w, h)
        } finally {
          bmp.recycle()
        }
      }
    }
    doc.bytes()
  }
}

fun imageGridPdf(images: List<Named>, columns: Int): ByteArray = imagesGrid(images, columns)

fun imagesToSinglePagePdf(images: List<Named>): ByteArray {
  val side = kotlin.math.ceil(kotlin.math.sqrt(images.size.coerceAtLeast(1).toDouble())).toInt()
  return imagesGrid(images, side)
}

fun combineImagesHorizontally(images: List<Named>): ByteArray {
  if (images.isEmpty()) fail("Pick at least one image.")
  // A single row, with no column cap: this tool promises one horizontal line.
  val bitmaps = ArrayList<Bitmap>()
  try {
    var totalW = 0
    var maxH = 0
    for (f in images) {
      val b = runCatching { decodeScaled(f.bytes) }.getOrNull() ?: continue
      bitmaps.add(b)
      totalW += b.width
      maxH = maxOf(maxH, b.height)
      if (totalW > 14000 || maxH > 14000) fail("Images are too large to place side by side.")
    }
    if (bitmaps.isEmpty()) fail("No readable images found.")
    return PDDocument().use { doc ->
      val page = PDPage(PDRectangle(totalW.toFloat(), maxH.toFloat())).also { doc.addPage(it) }
      PDPageContentStream(doc, page).use { cs ->
        var x = 0f
        bitmaps.forEach { b ->
          cs.drawImage(LosslessFactory.createFromImage(doc, b), x, (maxH - b.height) / 2f, b.width.toFloat(), b.height.toFloat())
          x += b.width
        }
      }
      doc.bytes()
    }
  } finally {
    bitmaps.forEach { it.recycle() }
  }
}

fun imageToA4(files: List<Named>, size: String): ByteArray {
  val image = files.firstOrNull { !it.name.endsWith(".pdf", true) } ?: fail("Pick an image.")
  val bmp = decodeScaled(image.bytes)
  val (pw, ph) = SIZES[size] ?: SIZES.getValue("A4")
  return PDDocument().use { doc ->
    val page = PDPage(PDRectangle(pw, ph)).also { doc.addPage(it) }
    PDPageContentStream(doc, page).use { cs ->
      val scale = minOf((pw - 24f) / bmp.width, (ph - 24f) / bmp.height)
      val w = bmp.width * scale
      val h = bmp.height * scale
      cs.drawImage(LosslessFactory.createFromImage(doc, bmp), (pw - w) / 2, (ph - h) / 2, w, h)
    }
    bmp.recycle()
    doc.bytes()
  }
}

/** ZIP of images: every folder becomes a chapter with a bookmark. */
fun zipImagesToChapters(zipBytes: ByteArray): ByteArray {
  val entries = ArrayList<Pair<String, ByteArray>>() // folder to image bytes
  ZipInputStream(ByteArrayInputStream(zipBytes)).use { zip ->
    var entry = zip.nextEntry
    var held = 0L
    while (entry != null && held < 128L * 1024 * 1024) {
      if (!entry.isDirectory && Regex("\\.(jpg|jpeg|png)$", RegexOption.IGNORE_CASE).containsMatchIn(entry.name)) {
        val data = zip.readCapped(20L * 1024 * 1024)
        if (data != null) {
          held += data.size
          val folder = entry.name.substringBeforeLast('/', "").ifEmpty { "Root" }
          entries.add(folder to data)
        }
      }
      entry = zip.nextEntry
    }
  }
  if (entries.isEmpty()) fail("No images were found in that ZIP.")
  val grouped = entries.groupBy({ it.first }, { it.second })
  val chapterStart = LinkedHashMap<String, Int>()
  // Decode, embed and recycle one page at a time: decoded bitmaps never pile up.
  val pdf = PDDocument().use { out ->
    var pageIndex = 0
    for ((folder, list) in grouped) {
      if (pageIndex >= 200) break
      chapterStart[folder] = pageIndex + 1
      for (data in list) {
        if (pageIndex >= 200) break
        val bmp = runCatching { decodeScaled(data) }.getOrNull() ?: continue
        try {
          val img = LosslessFactory.createFromImage(out, bmp)
          val page = PDPage(PDRectangle(bmp.width.toFloat(), bmp.height.toFloat()))
          out.addPage(page)
          PDPageContentStream(out, page).use { cs -> cs.drawImage(img, 0f, 0f, bmp.width.toFloat(), bmp.height.toFloat()) }
          pageIndex++
        } finally {
          bmp.recycle()
        }
      }
    }
    if (pageIndex == 0) fail("No readable images were found.")
    out.bytes()
  }
  val spec = chapterStart.entries.joinToString("\n") { "${it.value}=${sanitizeBookmarkTitle(it.key)}" }
  return runCatching { addBookmarks(pdf, spec) }.getOrDefault(pdf)
}


fun printPreparation(bytes: ByteArray, perSheet: String, bleed: Int): ByteArray {
  val imposed = nUp(bytes, perSheet, true)
  return addBleedMarks(imposed, bleed)
}

fun addRegistrationMarks(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  for (page in doc.pages) {
    val box = page.mediaBox
    val pad = 18f
    val grown = PDRectangle(box.lowerLeftX - pad, box.lowerLeftY - pad, box.width + 2 * pad, box.height + 2 * pad)
    // Both boxes: a viewer clips to CropBox, so growing MediaBox alone hides the marks.
    page.mediaBox = grown
    page.cropBox = grown
    PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
      cs.setStrokingColor(0f, 0f, 0f)
      cs.setLineWidth(0.4f)
      val centers = listOf(
        box.lowerLeftX - pad / 2 to box.lowerLeftY - pad / 2,
        box.upperRightX + pad / 2 to box.upperRightY + pad / 2,
      )
      for ((cx, cy) in centers) {
        val r = 4f
        cs.moveTo(cx, cy - r); cs.lineTo(cx, cy + r)
        cs.moveTo(cx - r, cy); cs.lineTo(cx + r, cy)
        cs.addRect(cx - r / 2, cy - r / 2, r, r)
      }
      cs.stroke()
    }
  }
  doc.bytes()
}

fun setTrimBox(bytes: ByteArray, width: Int, height: Int): ByteArray = loadPdf(bytes).use { doc ->
  if (width !in 50..20_000 || height !in 50..20_000) fail("Use a size between 50 and 20000 points.")
  val rect = PDRectangle(width.toFloat(), height.toFloat())
  for (page in doc.pages) {
    page.trimBox = rect
    page.artBox = rect
  }
  doc.bytes()
}

/** Repeats every page on a sheet as a grid, for cards or labels. */
fun cardImposition(bytes: ByteArray, columns: Int, rows: Int): ByteArray = loadPdf(bytes).use { src ->
  if (columns !in 1..6 || rows !in 1..6) fail("Choose 1 to 6 columns and rows.")
  PDDocument().use { out ->
    for (pi in 0 until minOf(src.numberOfPages, 50)) {
      val p = src.getPage(pi)
      // drawShown places the displayed page, so the grid uses the displayed size.
      val shown = out.embedShown(p)
      val cellW = shown.shownW
      val cellH = shown.shownH
      val gap = 18f
      val sheetW = cellW * columns + gap * 2
      val sheetH = cellH * rows + gap * 2
      val sheet = PDPage(PDRectangle(sheetW, sheetH)).also { out.addPage(it) }
      out.draw(sheet) {
        for (r in 0 until rows) for (c in 0 until columns) {
          drawShown(shown, gap + c * cellW, gap + r * cellH, 1f)
        }
      }
    }
    out.bytes()
  }
}

fun imageWatermark(files: List<Named>, opacity: Float): ByteArray {
  val pdf = files.firstOrNull { it.name.endsWith(".pdf", true) } ?: fail("Pick one PDF and one image.")
  val img = files.firstOrNull { !it.name.endsWith(".pdf", true) } ?: fail("Pick one PDF and one image.")
  val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
  runCatching { android.graphics.BitmapFactory.decodeByteArray(img.bytes, 0, img.bytes.size, bounds) }
  var sample = 1
  val longest = maxOf(bounds.outWidth, bounds.outHeight)
  while (longest / (sample * 2) >= 1200) sample *= 2
  val bitmap = runCatching {
    android.graphics.BitmapFactory.decodeByteArray(img.bytes, 0, img.bytes.size, android.graphics.BitmapFactory.Options().apply { inSampleSize = sample })
  }.getOrNull() ?: fail("Could not decode the image.")
  return loadPdf(pdf.bytes).use { doc ->
    val image = LosslessFactory.createFromImage(doc, bitmap)
    val ratio = bitmap.height.toFloat() / bitmap.width
    bitmap.recycle()
    for (page in doc.pages) {
      val cb = page.cropBox
      val rot = ((page.rotation % 360) + 360) % 360
      val dw = if (rot % 180 != 0) cb.height else cb.width
      val dh = if (rot % 180 != 0) cb.width else cb.height
      val w = dw * 0.6f
      val h = (w * ratio).coerceAtMost(dh * 0.6f)
      doc.draw(page) {
        alpha(opacity.coerceIn(0.05f, 1f))
        saveGraphicsState()
        displayedFrame(rot, cb)
        drawImage(image, (dw - w) / 2, (dh - h) / 2, w, h)
        restoreGraphicsState()
      }
    }
    doc.bytes()
  }
}
