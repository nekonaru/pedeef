package com.nekonaru.pedeef.engine

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.graphics.form.PDFormXObject
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationText
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDCheckBox
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDNonTerminalField
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDComboBox
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDField
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDListBox
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDRadioButton
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDTextField
import com.tom_roush.pdfbox.util.Matrix
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private fun allFields(doc: PDDocument): List<PDField> = runCatching {
  doc.documentCatalog.acroForm?.fieldTree?.toList().orEmpty()
}.getOrDefault(emptyList())

fun formFieldReport(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val fields = allFields(doc)
  if (fields.isEmpty()) fail("This PDF has no form fields.")
  val rows = fields.map { field ->
    val value = runCatching { field.valueAsString }.getOrDefault("")
    "${field.fullyQualifiedName}\t${field.javaClass.simpleName}\t$value"
  }
  textToPdf("name\ttype\tvalue\n" + rows.joinToString("\n"), "A4", 10)
}

/**
 * Form fields as name and current value, for the viewer's fill sheet.
 * Bounded and filtered: a hostile PDF cannot flood the UI, hide a field name with
 * control characters, or expose a password field in clear text.
 */
fun formFieldsOf(bytes: ByteArray): List<Pair<String, String>> = loadPdf(bytes).use { doc ->
  val tree = doc.documentCatalog.acroForm?.fieldTree ?: return@use emptyList()
  val unique = LinkedHashMap<String, String>()
  // Parents are in the tree too, and children without /T inherit the parent name:
  // only terminal fields, first name wins.
  tree.take(400).forEach { field ->
    runCatching {
      if (field is PDNonTerminalField) return@runCatching
      if (field.isReadOnly) return@runCatching
      if ((field as? PDTextField)?.isPassword == true) return@runCatching
      val rawName = field.fullyQualifiedName ?: return@runCatching
      // Strip control and bidi characters that could spoof the label.
      val name = rawName.replace(Regex("[\u0000-\u001F\u200E\u200F\u202A-\u202E]"), " ").trim().take(120)
      if (name.isEmpty() || name in unique) return@runCatching
      unique[name] = runCatching { field.valueAsString }.getOrDefault("").take(500)
    }
  }
  unique.entries.take(200).map { it.key to it.value }
}

fun fillFormFromJson(bytes: ByteArray, raw: String): ByteArray = loadPdf(bytes).use { doc ->
  val acroForm = doc.documentCatalog.acroForm ?: fail("This PDF has no form fields.")
  val values = runCatching { Json.parseToJsonElement(raw) as JsonObject }.getOrNull() ?: fail("Use a JSON object of field names and values.")
  if (values.isEmpty()) fail("The JSON object is empty.")
  var applied = 0
  for ((key, element) in values) {
    val field = acroForm.getField(key) ?: continue
    val value = (element as? JsonPrimitive)?.contentOrNull ?: element.toString()
    runCatching {
      when (field) {
        is PDTextField -> field.value = value
        is PDCheckBox -> if (value.lowercase() in setOf("true", "1", "yes", "on", "checked")) field.check() else field.unCheck()
        is PDRadioButton -> field.setValue(value)
        is PDComboBox -> field.setValue(value)
        is PDListBox -> field.setValue(value)
        else -> return@runCatching
      }
      applied++
    }
  }
  if (applied == 0) fail("No field name matched.")
  // Some forms set /NeedAppearances, which skips generation on value change.
  runCatching { doc.documentCatalog.acroForm?.refreshAppearances() }
  doc.bytes()
}

fun flattenForms(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val acroForm = doc.documentCatalog.acroForm ?: fail("This PDF has no form fields.")
  // Forms with /NeedAppearances have no appearance streams yet: generate them first,
  // otherwise flattening would drop the values without drawing them.
  runCatching { acroForm.refreshAppearances() }
  acroForm.flatten()
  doc.bytes()
}

fun removeFormFields(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val acroForm = doc.documentCatalog.acroForm ?: fail("This PDF has no form fields.")
  val widgets = acroForm.fieldTree.flatMap { it.widgets.orEmpty() }.toSet()
  for (i in 0 until doc.numberOfPages) {
    val page = doc.getPage(i)
    val kept = page.annotations?.toList().orEmpty().filterNot { it in widgets }
    page.setAnnotations(kept)
  }
  doc.documentCatalog.acroForm = null
  doc.bytes()
}

/** One CSV cell: no line breaks, quoted, and never a spreadsheet formula. */
internal fun csvCell(value: String): String {
  val clean = value.replace("\r", " ").replace("\n", " ")
  val guarded = if (clean.isNotEmpty() && clean.first() in listOf('=', '+', '-', '@')) "'$clean" else clean
  return "\"" + guarded.replace("\"", "\"\"") + "\""
}

fun exportAnnotations(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val rows = ArrayList<String>()
  rows.add("page,type,author,contents")
  for (i in 0 until doc.numberOfPages) {
    doc.getPage(i).annotations?.toList().orEmpty().forEach { a ->
      val contents = a.contents ?: ""
      val author = runCatching { a.cosObject.getString(com.tom_roush.pdfbox.cos.COSName.T) }.getOrNull().orEmpty()
      // Every text field is escaped: a hostile PDF must not inject a formula or a new row.
      rows.add("${i + 1},${csvCell(a.subtype ?: "")},${csvCell(author)},${csvCell(contents)}")
    }
  }
  if (rows.size == 1) fail("This PDF has no annotations.")
  rows.joinToString("\n").toByteArray(Charsets.UTF_8)
}

fun importNotes(bytes: ByteArray, csv: String): ByteArray = loadPdf(bytes).use { doc ->
  var added = 0
  csv.lines().forEach { line ->
    val parts = line.split(',', limit = 2)
    val page = parts.firstOrNull()?.trim()?.toIntOrNull() ?: return@forEach
    val text = parts.getOrNull(1)?.trim()?.trim('"').orEmpty()
    if (page !in 1..doc.numberOfPages || text.isBlank()) return@forEach
    val target = doc.getPage(page - 1)
    val note = PDAnnotationText().apply {
      contents = text.take(1000)
      setRectangle(com.tom_roush.pdfbox.pdmodel.common.PDRectangle(20f, 20f, 44f, 44f))
    }
    target.setAnnotations((target.annotations?.toMutableList() ?: mutableListOf()).apply { add(note) })
    added++
  }
  if (added == 0) fail("Use lines like: 1, Note text")
  doc.bytes()
}

private fun isSignatureWidget(a: com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotation): Boolean {
  val cos = a.cosObject
  val ft = runCatching { cos.getDictionaryObject(com.tom_roush.pdfbox.cos.COSName.FT)?.toString().orEmpty() }.getOrDefault("")
  val parentFt = runCatching {
    (cos.getDictionaryObject(com.tom_roush.pdfbox.cos.COSName.PARENT) as? com.tom_roush.pdfbox.cos.COSDictionary)
      ?.getDictionaryObject(com.tom_roush.pdfbox.cos.COSName.FT)?.toString().orEmpty()
  }.getOrDefault("")
  return ft.contains("Sig") || parentFt.contains("Sig")
}

/** Draws matching annotation appearances into the page content and removes them. Returns pages baked. */
private fun bakeAnnotations(doc: PDDocument, keep: (com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotation) -> Boolean): Int {
  var baked = 0
  for (i in 0 until doc.numberOfPages) {
    val page = doc.getPage(i)
    val annotations = page.annotations?.toList().orEmpty().filter(keep)
    if (annotations.isEmpty()) continue
    // Only annotations whose appearance was really drawn may be removed.
    val drawn = ArrayList<com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotation>()
    PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
      for (a in annotations) {
        // The normal appearance stream is already a form XObject.
        val form = runCatching { a.normalAppearanceStream }.getOrNull() ?: continue
        val bbox = runCatching { form.getBBox() }.getOrNull() ?: continue
        if (bbox.getWidth() <= 0f || bbox.getHeight() <= 0f) continue
        val rect = runCatching { a.getRectangle() }.getOrNull() ?: continue
        val sx = rect.getWidth() / bbox.getWidth()
        val sy = rect.getHeight() / bbox.getHeight()
        val matrix = Matrix(sx, 0f, 0f, sy, rect.getLowerLeftX() - bbox.getLowerLeftX() * sx, rect.getLowerLeftY() - bbox.getLowerLeftY() * sy)
        runCatching {
          cs.saveGraphicsState()
          try {
            cs.transform(matrix)
            cs.drawForm(form)
          } finally {
            // A failed draw must not leave an unmatched q in the content stream.
            cs.restoreGraphicsState()
          }
          drawn.add(a)
          baked++
        }
      }
    }
    if (drawn.isNotEmpty()) {
      val kept = page.annotations?.toList().orEmpty().filterNot { it in drawn }
      page.setAnnotations(kept)
    }
  }
  return baked
}

/** Draws every annotation's appearance into the page content, then removes the annotations. */
fun flattenAnnotations(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val baked = bakeAnnotations(doc) { it.subtype != "Link" }
  if (baked == 0) fail("No annotation had a drawable appearance.")
  doc.bytes()
}

/** Bakes signature widgets into the page and drops their form fields. */
fun flattenSignatures(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val hasSig = (0 until doc.numberOfPages).any { i ->
    doc.getPage(i).annotations?.toList().orEmpty().any { isSignatureWidget(it) }
  }
  if (!hasSig) fail("This PDF has no signature fields.")
  val baked = bakeAnnotations(doc) { isSignatureWidget(it) }
  // Removing the field without drawing anything would silently lose the signature mark.
  if (baked == 0) fail("The signature has no drawable appearance.")
  doc.documentCatalog.acroForm?.let { form ->
    runCatching { form.fields = form.fields.orEmpty().filterNot { it is com.tom_roush.pdfbox.pdmodel.interactive.form.PDSignatureField } }
  }
  doc.bytes()
}

fun removeAnnotationsByType(bytes: ByteArray, kind: String): ByteArray = loadPdf(bytes).use { doc ->
  if (kind.isBlank()) fail("Choose an annotation type.")
  // Exact subtypes: "Text" must not also delete FreeText.
  val wanted = when (kind) {
    "Highlight" -> setOf("Highlight")
    "Link" -> setOf("Link")
    "Text" -> setOf("Text")
    else -> setOf(kind)
  }
  var removed = 0
  for (i in 0 until doc.numberOfPages) {
    val page = doc.getPage(i)
    val annotations = page.annotations?.toList().orEmpty()
    val kept = annotations.filterNot { (it.subtype ?: "") in wanted }
    removed += annotations.size - kept.size
    if (kept.size != annotations.size) page.setAnnotations(kept)
  }
  if (removed == 0) fail("No annotation of that type was found.")
  doc.bytes()
}

fun signatureInfo(bytes: ByteArray): ByteArray = loadPdf(bytes).use { doc ->
  val rows = ArrayList<String>()
  for (i in 0 until doc.numberOfPages) {
    doc.getPage(i).annotations?.toList().orEmpty().forEach { a ->
      val cos = a.cosObject
      val ft = runCatching { cos.getDictionaryObject(com.tom_roush.pdfbox.cos.COSName.FT)?.toString().orEmpty() }.getOrDefault("")
      val parentFt = runCatching {
        (cos.getDictionaryObject(com.tom_roush.pdfbox.cos.COSName.PARENT) as? com.tom_roush.pdfbox.cos.COSDictionary)
          ?.getDictionaryObject(com.tom_roush.pdfbox.cos.COSName.FT)?.toString().orEmpty()
      }.getOrDefault("")
      if (ft.contains("Sig") || parentFt.contains("Sig")) rows.add("Page ${i + 1}: signature widget")
    }
  }
  val signatures = doc.signatureDictionaries
  signatures.forEachIndexed { i, sig -> rows.add("Signature ${i + 1}: ${sig.name ?: "unnamed"}, reason: ${sig.reason ?: "-"}") }
  if (rows.isEmpty()) fail("This PDF has no signature fields.")
  textToPdf(rows.joinToString("\n"), "A4", 11)
}
