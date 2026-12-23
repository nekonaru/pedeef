package com.nekonaru.pedeef.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfRenderer
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.PDResources
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.pdmodel.graphics.state.RenderingMode
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.util.Matrix
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.max

import java.util.concurrent.atomic.AtomicInteger

// File- and render-based operations: need android.graphics or PdfRenderer.

private val tempCounter = AtomicInteger(0)

/** Runs `block` with the bytes written to a temp file (PdfRenderer needs a file descriptor). */
fun <T> withTempPdf(bytes: ByteArray, cacheDir: File, tag: String, block: (File) -> T): T {
  val tmp = File(cacheDir, "$tag-${System.currentTimeMillis()}-${tempCounter.incrementAndGet()}.pdf").apply { writeBytes(bytes) }
  try {
    return block(tmp)
  } finally {
    tmp.delete()
  }
}

/** True when the bytes are an encrypted PDF, decided by scanning for /Encrypt. Cheap, no full parse. */
fun mentionsEncrypt(bytes: ByteArray): Boolean {
  // Always scan the tail: the trailer holds /Encrypt, and for files under 64 KB the
  // tail starts at 0, so the whole file is covered.
  val head = bytes.copyOfRange(0, minOf(bytes.size, 16384))
  val tailStart = maxOf(0, bytes.size - 65536)
  val tail = bytes.copyOfRange(tailStart, bytes.size)
  return String(head, Charsets.ISO_8859_1).contains("/Encrypt") || String(tail, Charsets.ISO_8859_1).contains("/Encrypt")
}

/** A decrypted copy of a locked PDF, or null when the password is wrong or it was not encrypted. */
fun unlockBytes(bytes: ByteArray, password: String): ByteArray? {
  if (!mentionsEncrypt(bytes)) return bytes
  return try {
    PDDocument.load(bytes, password).use { doc ->
      doc.isAllSecurityToBeRemoved = true
      ByteArrayOutputStream().use { out -> doc.save(out); out.toByteArray() }
    }
  } catch (_: InvalidPasswordException) {
    null
  } catch (_: Exception) {
    null
  }
}

/** Page sizes in pixels at `renderWidth` (aspect only, the exact width is the render target). */
fun pagePixelSizes(path: String, renderWidth: Int = 1000): List<Pair<Int, Int>> {
  val pfd = android.os.ParcelFileDescriptor.open(File(path), android.os.ParcelFileDescriptor.MODE_READ_ONLY)
  pfd.use { fd ->
    PdfRenderer(fd).use { r ->
      return (0 until r.pageCount).map { i ->
        r.openPage(i).use { p ->
          val k = renderWidth.toFloat() / p.width
          renderWidth to maxOf(1, (p.height * k).toInt())
        }
      }
    }
  }
}

private fun renderBitmap(path: String, index: Int, maxWidth: Int): Bitmap {
  val pfd = android.os.ParcelFileDescriptor.open(File(path), android.os.ParcelFileDescriptor.MODE_READ_ONLY)
  pfd.use { fd ->
    PdfRenderer(fd).use { r ->
      r.openPage(index).use { p ->
        val k = minOf(maxWidth.toFloat() / p.width, 3f)
        // Cap the longest side too: a page with extreme geometry must not ask for a gigapixel bitmap.
        val w0 = maxOf(1, (p.width * k).toInt())
        val h0 = maxOf(1, (p.height * k).toInt())
        val shrink = minOf(1f, 3200f / max(w0, h0).toFloat())
        val bmp = Bitmap.createBitmap(maxOf(1, (w0 * shrink).toInt()), maxOf(1, (h0 * shrink).toInt()), Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.WHITE)
        p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        return bmp
      }
    }
  }
}

/** Renders one page to a JPEG, capped at `maxWidth` px. */
fun renderPageJpeg(path: String, index: Int, maxWidth: Int, quality: Int = 85): ByteArray {
  val bmp = renderBitmap(path, index, maxWidth)
  val out = ByteArrayOutputStream()
  bmp.compress(Bitmap.CompressFormat.JPEG, quality, out)
  bmp.recycle()
  return out.toByteArray()
}

/** Every page as a JPEG at 144 dpi (at most 2400 px wide). One page: a .jpg. More: a .zip of page-XXX.jpg. */
fun pdfToJpegs(bytes: ByteArray, cacheDir: File, maxWidth: Int = 2400, quality: Int = 90): List<Output> = withTempPdf(bytes, cacheDir, "export") { tmp ->
  val pfd = android.os.ParcelFileDescriptor.open(tmp, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
  pfd.use { fd ->
    PdfRenderer(fd).use { r ->
      val n = r.pageCount
      if (n == 0) fail("This document has no pages.")
      if (n == 1) {
        return@withTempPdf listOf(Output("page-1", renderPageJpeg(tmp.path, 0, maxWidth, quality), ext = "jpg"))
      }
      val out = ByteArrayOutputStream()
      var rendered = 0
      ZipOutputStream(BufferedOutputStream(out)).use { zip ->
        zip.setLevel(Deflater.NO_COMPRESSION) // JPEGs do not shrink any further
        // Cap the archive: a few hundred rendered pages would otherwise exhaust memory.
        var written = 0L
        for (i in 0 until minOf(n, 300)) {
          if (written > 200L * 1024 * 1024) break
          val jpeg = renderPageJpeg(tmp.path, i, maxWidth, quality)
          zip.putNextEntry(ZipEntry("page-%03d.jpg".format(i + 1)))
          zip.write(jpeg)
          zip.closeEntry()
          written += jpeg.size
          rendered++
        }
      }
      val results = arrayListOf(Output("pages", out.toByteArray(), ext = "zip"))
      // Never hand back a partial archive without saying so.
      if (rendered < n) results.add(Output("skipped-pages", "Only $rendered of $n pages were exported (size limit).".toByteArray(Charsets.UTF_8), ext = "txt"))
      results
    }
  }
}

/**
 * Every embedded image placed on a page via a Do operator. Icons smaller than 48px are skipped.
 * JPEG-backed images are re-encoded as JPEG, everything else as PNG. One image: a single file.
 * More: a .zip. Inline (BI/EI) images and images inside Form XObjects are not covered.
 */
fun extractImages(bytes: ByteArray): List<Output> {
  var count = 0
  var totalBytes = 0L
  val maxTotal = 256L * 1024 * 1024
  var skippedLarge = 0
  var first: Triple<String, String, ByteArray>? = null
  val out = ByteArrayOutputStream()
  var zip: ZipOutputStream? = null

  fun emit(base: String, ext: String, data: ByteArray) {
    count++
    totalBytes += data.size
    if (totalBytes > maxTotal) fail("Too much image data in this PDF. Split the document first.")
    if (count == 1) {
      first = Triple(base, ext, data)
      return
    }
    if (zip == null) {
      zip = ZipOutputStream(BufferedOutputStream(out))
      val (fBase, fExt, fData) = first!!
      zip!!.putNextEntry(ZipEntry("$fBase.$fExt"))
      zip!!.write(fData)
      zip!!.closeEntry()
      first = null
    }
    zip!!.putNextEntry(ZipEntry("$base.$ext"))
    zip!!.write(data)
    zip!!.closeEntry()
  }

  PDDocument.load(bytes).use { doc ->
    for ((i, page) in doc.pages.withIndex()) {
      val res = page.resources ?: continue
      for (name in res.xObjectNames) {
        val x = runCatching { res.getXObject(name) }.getOrNull() as? com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject ?: continue
        // Decoding a huge scan would allocate hundreds of MB before any cap trips; skip those.
        if (x.width.toLong() * x.height > 60_000_000L) { skippedLarge++; continue }
        val suffix = runCatching { x.suffix }.getOrNull()?.lowercase()
        val asJpeg = suffix == "jpg" || suffix == "jpeg"
        val bmp = runCatching { x.image }.getOrNull() ?: continue
        if (bmp.width < 48 || bmp.height < 48) { bmp.recycle(); continue }
        val tmp = ByteArrayOutputStream()
        if (asJpeg) bmp.compress(Bitmap.CompressFormat.JPEG, 95, tmp) else bmp.compress(Bitmap.CompressFormat.PNG, 100, tmp)
        bmp.recycle()
        val base = "page-%03d-%s".format(i + 1, name.name.replace(Regex("[^A-Za-z0-9_-]"), "_"))
        emit(base, if (asJpeg) "jpg" else "png", tmp.toByteArray())
      }
    }
  }

  if (count == 0) {
    if (skippedLarge > 0) fail("Images in this PDF are too large to extract safely (over 60 megapixels).")
    fail("This PDF has no extractable embedded images.")
  }
  val skipNote = if (skippedLarge > 0) listOf(
    Output("skipped-images", "$skippedLarge image(s) over 60 megapixels were skipped to keep the app responsive.".toByteArray(Charsets.UTF_8), ext = "txt")
  ) else emptyList()
  if (count == 1) {
    val (base, ext, data) = first!!
    return listOf(Output(base, data, ext = ext)) + skipNote
  }
  zip!!.close()
  return listOf(Output("images", out.toByteArray(), ext = "zip")) + skipNote
}

/**
 * Redaction that removes, not covers. Every page with boxes is rendered at ~216 dpi with the boxes painted black,
 * and that picture becomes the page's only content. Annotation, form and tag trees on those pages are dropped too,
 * since they can hold copies of the redacted text.
 */

/**
 * Drops resource entries that the page content does not use. importPage shares the resource
 * dictionary, so an XObject used only by a redacted page would otherwise stay reachable.
 */
private fun pruneUnusedResources(page: com.tom_roush.pdfbox.pdmodel.PDPage) {
  val resources = page.resources ?: return
  val usedXObjects = HashSet<String>()
  val usedFonts = HashSet<String>()
  runCatching {
    for (stream in page.contentStreams) {
      val parser = com.tom_roush.pdfbox.pdfparser.PDFStreamParser(stream)
      parser.parse()
      var lastNames = ArrayList<com.tom_roush.pdfbox.cos.COSName>()
      for (token in parser.tokens) {
        when (token) {
          is com.tom_roush.pdfbox.cos.COSName -> lastNames.add(token)
          is com.tom_roush.pdfbox.contentstream.operator.Operator -> {
            when (token.name) {
              "Do" -> lastNames.lastOrNull()?.let { usedXObjects.add(it.name) }
              "Tf" -> lastNames.firstOrNull()?.let { usedFonts.add(it.name) }
            }
            lastNames = ArrayList()
          }
          else -> lastNames = ArrayList()
        }
      }
    }
  }.onFailure { return } // unreadable content: keep everything rather than risk losing a resource
  resources.xObjectNames.toList().filterNot { it.name in usedXObjects }.forEach { resources.cosObject.removeItem(it) }
  resources.fontNames.toList().filterNot { it.name in usedFonts }.forEach { resources.cosObject.removeItem(it) }
}

fun redactPdf(bytes: ByteArray, boxes: Map<String, List<Box>>, cacheDir: File): ByteArray {
  if (boxes.isEmpty()) fail("Drag across at least one area to black it out.")
  return withTempPdf(bytes, cacheDir, "redact") { tmp ->
    PDDocument.load(tmp).use { src ->
      // A fresh document: nothing from the original catalog, page tree or inherited resources
      // can keep redacted content reachable in the saved file.
      PDDocument().use { out ->
        val pfd = android.os.ParcelFileDescriptor.open(tmp, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
        pfd.use { fd ->
          PdfRenderer(fd).use { r ->
            // Pages that will be replaced, known up front so kept pages can be prepared.
            val targets = boxes.mapNotNull { (key, list) ->
              val i = key.toIntOrNull() ?: return@mapNotNull null
              if (list.isEmpty() || i !in 0 until r.pageCount) null else i to list
            }.toMap().toSortedMap()
            val redacted = targets.keys


            for (i in 0 until src.numberOfPages) {
              val list = targets[i]
              if (list == null) {
                // Kept page: import it so inherited resources are materialized on the page.
                out.adopt(src.getPage(i))
                // importPage is a shallow copy: annotations keep back-pointers (/P, /Parent,
                // /Popup) that would drag the original page tree, and with it redacted content,
                // into the saved file. Strip them.
                val imported = out.getPage(out.numberOfPages - 1)
                for (key in listOf("B", "AF", "PieceInfo", "Metadata", "Thumb", "AA", "VP", "StructParents", "Tabs")) {
                  imported.cosObject.removeItem(COSName.getPDFName(key))
                }
                pruneUnusedResources(imported)
                imported.annotations?.toList().orEmpty().forEach { a ->
                  for (key in listOf("P", "Parent", "Popup", "IRT", "Dest", "B", "AF", "Metadata", "PieceInfo", "Thumb", "AA", "VP", "FS")) {
                    a.cosObject.removeItem(COSName.getPDFName(key))
                  }
                  // Script-bearing actions go with the annotations; URI and GoTo links stay.
                  val action = a.cosObject.getDictionaryObject(COSName.A) as? com.tom_roush.pdfbox.cos.COSDictionary
                  val kind = action?.getNameAsString(COSName.S)
                  if (kind in setOf("JavaScript", "Launch", "SubmitForm", "ImportData", "GoToR", "GoTo")) {
                    a.cosObject.removeItem(COSName.A)
                  }
                }
                continue
              }
              r.openPage(i).use { p ->
                val bw = minOf(p.width * 3, 3000) // ~216 dpi: enough to paint out text
                // Cap the longest side: extreme page geometry must not ask for a gigapixel bitmap.
                val bh = minOf((p.height * bw.toFloat() / p.width).toInt().coerceAtLeast(1), 3200)
                val bitmap = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                p.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                val canvas = Canvas(bitmap)
                val black = Paint().apply { color = Color.BLACK; style = Paint.Style.FILL }
                for (b in list) {
                  // A couple of points of padding: advance metrics can leave overhanging
                  // ink (italics, scripts) or antialiased edges outside the exact box.
                  val padX = 2f / maxOf(1f, p.width.toFloat()) * bw
                  val padY = 2f / maxOf(1f, p.height.toFloat()) * bh
                  val x = b[0] * bw - padX
                  val y = b[1] * bh - padY
                  canvas.drawRect(x, y, x + b[2] * bw + 2 * padX, y + b[3] * bh + 2 * padY, black)
                }
                bitmap.setHasAlpha(false) // no soft mask in the PDF
                // The image belongs to the new document, not the source.
                val img = JPEGFactory.createFromImage(out, bitmap, 0.9f)
                bitmap.recycle()
                val page = com.tom_roush.pdfbox.pdmodel.PDPage(
                  com.tom_roush.pdfbox.pdmodel.common.PDRectangle(p.width.toFloat(), p.height.toFloat()),
                ).also { out.addPage(it) }
                PDPageContentStream(out, page, PDPageContentStream.AppendMode.OVERWRITE, true).use {
                  it.drawImage(img, 0f, 0f, p.width.toFloat(), p.height.toFloat())
                }
              }
            }
          }
        }
        // No document information or XMP: both can repeat what was redacted.
        out.documentInformation = com.tom_roush.pdfbox.pdmodel.PDDocumentInformation()
        out.bytes()
      }
    }
  }
}

private fun realChars(s: String): Int = s.count { !it.isWhitespace() }

private fun hasScanImage(res: PDResources?, depth: Int = 0): Boolean {
  if (res == null || depth > 2) return false
  return res.xObjectNames.any { name ->
    when (val x = runCatching { res.getXObject(name) }.getOrNull()) {
      is com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject ->
        x.width >= 600 && x.height >= 600 && x.width.toLong() * x.height >= 300_000L
      is com.tom_roush.pdfbox.pdmodel.graphics.form.PDFormXObject -> depth < 2 && hasScanImage(x.resources, depth + 1)
      else -> false
    }
  }
}

/**
 * Makes a scanned PDF searchable: every page that has no real text is rendered, read by ML Kit, and given an
 * invisible text layer over the words. Fails with a message saying why when nothing was added.
 */
fun ocrPdf(bytes: ByteArray, cacheDir: File): ByteArray {
  return withTempPdf(bytes, cacheDir, "ocr") { tmp ->
    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    try {
      PDDocument.load(tmp).use { doc ->
        val stripper = PDFTextStripper()
        var added = 0
        var searchable = 0
        var count = 0
        val pfd = android.os.ParcelFileDescriptor.open(tmp, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
        pfd.use { fd ->
          PdfRenderer(fd).use { r ->
            count = minOf(doc.numberOfPages, r.pageCount)
            for (i in 0 until count) {              stripper.startPage = i + 1
              stripper.endPage = i + 1
              val chars = realChars(runCatching { stripper.getText(doc) }.getOrDefault(""))
              val scanned = hasScanImage(doc.getPage(i).resources, 0)
              if (chars >= (if (scanned) 300 else 50)) { searchable++; continue }
              val lines = r.openPage(i).use { p ->
                val bw = minOf(p.width * 3, 3000)
                val bh = minOf((p.height * bw.toFloat() / p.width).toInt().coerceAtLeast(1), 3200)
                val bitmap = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                p.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                try {
                  com.google.android.gms.tasks.Tasks.await(
                    recognizer.process(InputImage.fromBitmap(bitmap, 0)), 120, java.util.concurrent.TimeUnit.SECONDS,
                  ).textBlocks.flatMap { it.lines }.mapNotNull { line ->
                    val box = line.boundingBox ?: return@mapNotNull null
                    val text = winAnsi(line.text)
                    val width = try { PDType1Font.HELVETICA.getStringWidth(text) } catch (_: Exception) { 0f }
                    if (text.isEmpty() || width <= 0f || box.width() <= 0 || box.height() <= 0) null
                    else Triple(text, android.graphics.RectF(box.left / bw.toFloat(), box.top / bh.toFloat(), box.right / bw.toFloat(), box.bottom / bh.toFloat()), width)
                  }
                } catch (_: Exception) {
                  emptyList()
                } finally {
                  bitmap.recycle()
                }
              }
              if (lines.isEmpty()) continue
              val page = doc.getPage(i)
              val rot = ((page.rotation % 360) + 360) % 360
              val box = page.cropBox
              val pw = if (rot % 180 == 0) box.width else box.height  // the page as displayed
              val ph = if (rot % 180 == 0) box.height else box.width
              PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                cs.beginText()
                cs.setRenderingMode(RenderingMode.NEITHER) // there for search and selection only, never drawn
                for ((text, rect, width) in lines) {
                  val w = (rect.right - rect.left) * pw
                  val h = (rect.bottom - rect.top) * ph
                  val size = h.coerceAtLeast(1f)
                  // Same placement math as Fill & Sign: correct for pages stored with /Rotate.
                  val at = placeTurned(rect.left, rect.top, w, h, size * 0.21f, 0f, rot, box.width, box.height)
                  cs.setFont(PDType1Font.HELVETICA, size)
                  // Stretch the line to the width of the words underneath, so a selection lands on them.
                  cs.setHorizontalScaling(w / (width / 1000f * size) * 100f)
                  cs.setTextMatrix(Matrix.getRotateInstance(Math.toRadians(at.rotate.toDouble()), box.lowerLeftX + at.x, box.lowerLeftY + at.y))
                  cs.showText(text)
                  added++
                }
                cs.endText()
              }
            }
          }
        }
        if (added > 0) return@withTempPdf ByteArrayOutputStream().use { out -> doc.save(out); out.toByteArray() }
        if (count > 0 && searchable == count) fail("This PDF already has text on every page.")
        fail("No text could be read on the pages. They may be blank, handwritten, or too blurry or small to read.")
      }
    } finally {
      recognizer.close()
    }
  }
}

/** Re-encodes one JPEG at `quality`, its long side at most `maxSide` px (0 keeps it). Null if Android cannot decode it. */
fun recompressJpeg(bytes: ByteArray, quality: Int, maxSide: Int): ByteArray? {
  val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
  BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
  val long = maxOf(bounds.outWidth, bounds.outHeight)
  if (long <= 0) return null
  // Never decode more than 4096 px on the long side, whatever the caller asked for.
  val cap = if (maxSide > 0) minOf(maxSide, 4096) else 4096
  var sample = 1 // decode near the target size rather than whole: a 6000 px scan is ~140 MB as pixels
  while (long / (sample * 2) >= cap) sample *= 2
  val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
  val k = minOf(1f, cap.toFloat() / maxOf(decoded.width, decoded.height))
  val scaled = if (k < 1f) Bitmap.createScaledBitmap(decoded, maxOf(1, (decoded.width * k).toInt()), maxOf(1, (decoded.height * k).toInt()), true) else decoded
  val out = ByteArrayOutputStream()
  scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
  if (scaled !== decoded) decoded.recycle()
  scaled.recycle()
  return out.toByteArray()
}
