package com.nekonaru.pedeef.engine

import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotation
import com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionURI
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale

private fun roman(value: Int): String {
  val pairs = listOf(1000 to "m", 900 to "cm", 500 to "d", 400 to "cd", 100 to "c", 90 to "xc", 50 to "l", 40 to "xl", 10 to "x", 9 to "ix", 5 to "v", 4 to "iv", 1 to "i")
  var n = value
  val out = StringBuilder()
  for ((v, s) in pairs) while (n >= v) { out.append(s); n -= v }
  return out.toString()
}

fun pageLabelSequence(bytes: ByteArray, style: String): ByteArray = loadPdf(bytes).use { doc ->
  val n = doc.numberOfPages
  if (n < 1) fail("This document has no pages.")
  val labels = (1..n).map { i ->
    when (style) {
      "roman" -> roman(i)
      "letters" -> ('a' + ((i - 1) % 26)).toString()
      else -> i.toString()
    }
  }
  textToPdf("Page label sequence\n\n" + labels.joinToString("\n"), "A4", 11)
}

fun attachmentSizeReport(bytes: ByteArray): ByteArray {
  val files = extractAttachments(bytes)
  if (files.isEmpty()) fail("This PDF has no attachments.")
  return textToPdf(files.joinToString("\n") { "${it.name}.${it.ext}  -  ${it.bytes.size} bytes" }, "A4", 11)
}

fun removeAnnotationsByAuthor(bytes: ByteArray, author: String): ByteArray = loadPdf(bytes).use { doc ->
  if (author.isBlank()) fail("Enter an author name first.")
  var removed = 0
  for (i in 0 until doc.numberOfPages) {
    val page = doc.getPage(i)
    val annotations = page.annotations?.toList().orEmpty()
    val kept = annotations.filter { a ->
      val match = runCatching { a.cosObject.getString(COSName.T) ?: "" }.getOrDefault("").contains(author, ignoreCase = true)
      if (match) removed++
      !match
    }
    if (kept.size != annotations.size) page.setAnnotations(kept)
  }
  if (removed == 0) fail("No annotation by that author was found.")
  doc.bytes()
}

fun changeAnnotationColor(bytes: ByteArray, hex: String): ByteArray = loadPdf(bytes).use { doc ->
  val rgb = runCatching {
    val clean = hex.trim().removePrefix("#")
    if (!clean.matches(Regex("[0-9a-fA-F]{6}"))) fail("Use six hex digits, for example FF0000.")
    intArrayOf(
      clean.substring(0, 2).toInt(16),
      clean.substring(2, 4).toInt(16),
      clean.substring(4, 6).toInt(16),
    )
  }.getOrElse { throw it }
  var changed = 0
  for (i in 0 until doc.numberOfPages) {
    val annotations = doc.getPage(i).annotations?.toList().orEmpty()
    annotations.forEach { a ->
      runCatching {
        a.color = com.tom_roush.pdfbox.pdmodel.graphics.color.PDColor(floatArrayOf(rgb[0] / 255f, rgb[1] / 255f, rgb[2] / 255f), null)
        changed++
      }
    }
  }
  if (changed == 0) fail("No annotation was found on any page.")
  doc.bytes()
}

fun removeLinksByDomain(bytes: ByteArray, domain: String): ByteArray = loadPdf(bytes).use { doc ->
  if (domain.isBlank()) fail("Enter a domain first.")
  var removed = 0
  for (i in 0 until doc.numberOfPages) {
    val page = doc.getPage(i)
    val annotations = page.annotations?.toList().orEmpty()
    val kept = annotations.filter { a ->
      val uri = runCatching { (a as? com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink)?.action }
        .getOrNull().let { (it as? PDActionURI)?.uri }.orEmpty()
      val match = uri.contains(domain, ignoreCase = true)
      if (match) removed++
      !match
    }
    if (kept.size != annotations.size) page.setAnnotations(kept)
  }
  if (removed == 0) fail("No link to that domain was found.")
  doc.bytes()
}

fun sanitizeLinks(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  var changed = 0
  for (i in 0 until doc.numberOfPages) {
    doc.getPage(i).annotations?.toList().orEmpty().forEach { a ->
      val action = runCatching { (a as? com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink)?.action }.getOrNull()
      if (action is PDActionURI) {
        val uri = action.uri.orEmpty()
        if (uri.startsWith("http://", ignoreCase = true)) {
          runCatching { action.setURI("https://" + uri.substring(7)); changed++ }
        }
      }
    }
  }
  if (changed == 0) fail("No insecure link was found.")
  doc.bytes()
}

fun addLinkPrefix(bytes: ByteArray, prefix: String): ByteArray = loadPdf(bytes).use { doc ->
  if (prefix.isBlank()) fail("Enter a prefix first.")
  var changed = 0
  for (i in 0 until doc.numberOfPages) {
    doc.getPage(i).annotations?.toList().orEmpty().forEach { a ->
      val action = runCatching { (a as? com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink)?.action }.getOrNull()
      if (action is PDActionURI) {
        val uri = action.uri.orEmpty()
        val isWeb = uri.startsWith("http://", ignoreCase = true) || uri.startsWith("https://", ignoreCase = true)
        if (isWeb) runCatching { action.setURI(prefix + uri); changed++ }
      }
    }
  }
  if (changed == 0) fail("No web link was found.")
  doc.bytes()
}

fun pdfToXml(name: String, bytes: ByteArray): ByteArray {
  val pages = extractTextByPage(bytes)
  val body = String(pages, Charsets.UTF_8).lines().joinToString("\n") { "  <line>${escapeXml(it)}</line>" }
  return ("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<document title=\"${escapeXml(name)}\">\n$body\n</document>").toByteArray(Charsets.UTF_8)
}

private fun escapeXml(text: String) = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

private fun jsonEscape(value: String): String {
  val out = StringBuilder()
  for (ch in value) {
    when {
      ch == '\\' -> out.append("\\\\")
      ch == '"' -> out.append("\\\"")
      ch == '\n' -> out.append("\\n")
      ch == '\r' -> out.append("\\r")
      ch == '\t' -> out.append("\\t")
      ch.code < 0x20 -> out.append("\\u%04x".format(ch.code))
      else -> out.append(ch)
    }
  }
  return out.toString()
}

fun pdfToJson(name: String, bytes: ByteArray): ByteArray {
  val text = extractText(bytes)
  val cleanName = jsonEscape(name)
  val lines = text.lines().map { jsonEscape(it) }
  val json = lines.joinToString(",\n", prefix = "[\n", postfix = "\n]") { "\"$it\"" }
  return ("{\"title\":\"$cleanName\",\"lines\":$json}").toByteArray(Charsets.UTF_8)
}

fun pdfToCsvLines(name: String, bytes: ByteArray): ByteArray {
  val rows = extractText(bytes).lines().filter { it.isNotBlank() }
    .map { csvCell(it) }.joinToString("\n")
  return ("line\n$rows").toByteArray(Charsets.UTF_8)
}

fun exportBookmarksCsv(bytes: ByteArray): ByteArray {
  val outline = readOutline(bytes)
  if (outline.isEmpty()) fail("This PDF has no bookmarks.")
  val csv = outline.joinToString("\n") { "${it.second + 1},${csvCell(it.first)}" }
  return ("page,title\n$csv").toByteArray(Charsets.UTF_8)
}

fun exportReadingPlan(bytes: ByteArray, days: Int): ByteArray {
  if (days < 1) fail("Choose at least one day.")
  val pages = loadPdf(bytes).use { doc -> doc.numberOfPages }
  val perDay = (pages + days - 1) / days
  val count = minOf(days, pages)
  val rows = (1..count).map { day ->
    "Day $day: pages ${(day - 1) * perDay + 1} to ${minOf(day * perDay, pages)}"
  }
  return textToPdf(rows.joinToString("\n"), "A4", 12)
}

fun textStatsByPage(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val stripper = PDFTextStripper()
  val rows = (1..doc.numberOfPages).map { page ->
    stripper.startPage = page
    stripper.endPage = page
    val text = runCatching { stripper.getText(doc) }.getOrDefault("")
    "$page,${text.split(Regex("\\s+")).count { it.isNotBlank() }},${text.length}"
  }
  textToPdf("page,words,characters\n" + rows.joinToString("\n"), "A4", 10)
}

fun trimWhitespaceText(name: String, bytes: ByteArray): ByteArray {
  val text = extractText(bytes).lines().map { it.trim() }.filter { it.isNotBlank() }.joinToString("\n")
  return textToPdf(text, "A4", 11)
}

fun replaceTextRegex(bytes: ByteArray, pattern: String, replacement: String): ByteArray {
  val regex = runCatching { Regex(pattern) }.getOrNull() ?: fail("That pattern is not valid.")
  val text = extractText(bytes)
  if (!regex.containsMatchIn(text)) fail("That pattern was not found.")
  return textToPdf(regex.replace(text, replacement), "A4", 11)
}

fun imageReport(bytes: ByteArray, cacheDir: File, mode: String): ByteArray = withTempPdf(bytes, cacheDir, "imagereport") { tmp ->
  val doc = PDDocument.load(tmp)
  doc.use {
    val rows = (0 until doc.numberOfPages).map { i ->
      val page = doc.getPage(i)
      val images = runCatching {
      page.resources?.xObjectNames?.mapNotNull { name -> page.resources?.getXObject(name) }
        ?.filterIsInstance<com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject>() ?: emptyList()
    }.getOrDefault(emptyList())
      val count = images.size
      val detail = if (mode == "dpi") {
        val box = page.cropBox
        "images=$count, page=${box.width.toInt()}x${box.height.toInt()}pt"
      } else {
        "images=$count"
      }
      "${i + 1},$detail"
    }
    textToPdf("page,$mode\n" + rows.joinToString("\n"), "A4", 10)
  }
}

fun pdfSizeReport(name: String, bytes: ByteArray): ByteArray {
  val text = extractText(bytes)
  return textToPdf(
    "Document: $name\nFile bytes: ${bytes.size}\nText characters: ${text.length}\nPages: ${loadPdf(bytes).use { it.numberOfPages }}",
    "A4", 12,
  )
}

fun contactSheetAsPdf(bytes: ByteArray, cacheDir: File): ByteArray {
  val jpeg = pageContactSheet(bytes, cacheDir)
  return imagesToPdf(listOf("contact-sheet" to decodeScaled(jpeg)))
}

fun pdfToSpeechText(name: String, bytes: ByteArray): ByteArray {
  val text = extractText(bytes)
  return textToPdf("Speech script for $name\n\n${text.take(20000)}", "A4", 11)
}

fun splitByFileNamePattern(files: List<Named>, pattern: String): List<Output> {
  if (pattern.isBlank()) fail("Enter a pattern first.")
  val regex = runCatching { Regex(pattern) }.getOrNull() ?: fail("That pattern is not valid.")
  return files.flatMap { f ->
    // Keep the source extension, normalized: it ends up in file paths downstream.
    val ext = f.name.substringAfterLast('.', "pdf").lowercase()
      .filter { it.isLetterOrDigit() }.take(8).ifEmpty { "bin" }
    val base = f.name.substringBeforeLast('.', f.name)
    if (regex.containsMatchIn(f.name)) listOf(Output(base, f.bytes, ext = ext)) else emptyList()
  }.ifEmpty { fail("No file name matched that pattern.") }
}

fun mergeFromCsvOrder(files: List<Named>, csv: String): ByteArray {
  val order = csv.lines().map { it.trim() }.filter { it.isNotBlank() }
  if (order.isEmpty()) fail("Enter file names, one per line.")
  val byName = files.associateBy { it.name }
  // Report names that do not match instead of merging a document with files missing.
  val missing = order.filter { it !in byName }
  if (missing.isNotEmpty()) fail("These names were not picked: ${missing.take(5).joinToString(", ")}")
  val picked = order.mapNotNull { byName[it] }
  if (picked.isEmpty()) fail("None of those names matched the picked files.")
  return merge(picked)
}

fun addBookmarksFromCsv(bytes: ByteArray, csv: String): ByteArray {
  val spec = csv.lines().map { it.trim() }.filter { it.isNotBlank() }
    .mapNotNull { line ->
      val parts = line.split(',', limit = 2)
      val page = parts.firstOrNull()?.toIntOrNull() ?: return@mapNotNull null
      "$page=${parts.getOrNull(1)?.trim().orEmpty()}"
    }.joinToString("\n")
  if (spec.isBlank()) fail("Use lines like: 1, Introduction")
  return addBookmarks(bytes, spec)
}

fun fontReport(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val fonts = LinkedHashSet<String>()
  for (i in 0 until doc.numberOfPages) {
    val resources = doc.getPage(i).resources ?: continue
    resources.fontNames?.forEach { name -> fonts.add(name.name) }
  }
  if (fonts.isEmpty()) fail("No font resource was found.")
  textToPdf("Fonts:\n" + fonts.sorted().joinToString("\n"), "A4", 11)
}

fun pdfVersionReport(bytes: ByteArray): ByteArray {
  val head = String(bytes.copyOfRange(0, minOf(bytes.size, 1024)), Charsets.ISO_8859_1)
  val version = Regex("%PDF-[0-9.]+").find(head)?.value ?: "unknown"
  val encrypted = mentionsEncrypt(bytes)
  return textToPdf("Version: $version\nEncrypted: $encrypted\nSize: ${bytes.size} bytes", "A4", 12)
}

fun pageRotationReport(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val rows = (0 until doc.numberOfPages).mapIndexed { i, _ -> "${i + 1},${doc.getPage(i).rotation}" }
    .filterNot { it.endsWith(",0") }
  textToPdf(if (rows.isEmpty()) "All pages have zero rotation." else "page,rotation\n" + rows.joinToString("\n"), "A4", 12)
}
