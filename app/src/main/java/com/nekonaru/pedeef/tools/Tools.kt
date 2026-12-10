package com.nekonaru.pedeef.tools

import com.nekonaru.pedeef.engine.*
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import java.io.File

// Tool catalog: what each screen asks for and which engine op it runs. Bilingual (EN, ID).

typealias Opts = JsonObject

val NoOpts = JsonObject(emptyMap())
fun Opts.str(k: String): String = (this[k] as? JsonPrimitive)?.contentOrNull ?: ""
fun Opts.bool(k: String): Boolean = (this[k] as? JsonPrimitive)?.booleanOrNull ?: false
fun Opts.with(k: String, v: String): Opts = JsonObject(this + (k to JsonPrimitive(v)))
fun Opts.with(k: String, v: Boolean): Opts = JsonObject(this + (k to JsonPrimitive(v)))

/** Stores any serializable value as JSON under `key`. */
inline fun <reified T> Opts.put(k: String, v: T): Opts =
  JsonObject(this + (k to Json.encodeToJsonElement(v)))

sealed class OptDef(val key: String, val en: String, val id: String, val visible: ((Opts) -> Boolean)?) {
  class Seg(key: String, en: String, id: String, val choices: List<Triple<String, String, String>>, val def: String, visible: ((Opts) -> Boolean)? = null) :
    OptDef(key, en, id, visible)
  class Text(key: String, en: String, id: String, val def: String, val placeholder: String = "", val keyboard: Int = 0, val strip: Regex? = null, val placeholderId: String = "", visible: ((Opts) -> Boolean)? = null) :
    OptDef(key, en, id, visible) {
  /** keyboard == 1 renders as a password field (masked). */
  val isPassword get() = keyboard == 1
}
  class Toggle(key: String, en: String, id: String, val def: Boolean, visible: ((Opts) -> Boolean)? = null) :
    OptDef(key, en, id, visible)
}

fun defaults(defs: List<OptDef>): Opts = JsonObject(defs.associate {
  it.key to when (it) {
    is OptDef.Seg -> JsonPrimitive(it.def)
    is OptDef.Text -> JsonPrimitive(it.def)
    is OptDef.Toggle -> JsonPrimitive(it.def)
  }
})

enum class Input { Pdf, Pdfs, Images, None, Any }

class Tool(
  val id: String,
  val section: Int,
  val titleEn: String, val titleId: String,
  val descEn: String, val descId: String,
  val ctaEn: String, val ctaId: String,
  val doingEn: String, val doingId: String,
  val input: Input,
  val min: Int = 1,
  val noPreview: Boolean = false,
  val opts: List<OptDef> = emptyList(),
  val run: (List<Named>, Opts) -> List<Output>,
) {
  fun title(indonesian: Boolean) = if (indonesian) titleId else titleEn
  fun desc(indonesian: Boolean) = if (indonesian) descId else descEn
  fun cta(indonesian: Boolean) = if (indonesian) ctaId else ctaEn
  fun doing(indonesian: Boolean) = if (indonesian) doingId else doingEn
}

/** Sections, in the order the jobs usually come: get pages in, put them in order, put something on them, finish. */
val SECTIONS = listOf(
  "secCapture" to ("Capture" to "Tangkap"),
  "secCombineSplit" to ("Combine & split" to "Gabung & pisah"),
  "secArrange" to ("Arrange pages" to "Atur halaman"),
  "secFillMarkup" to ("Fill & mark up" to "Isi & tandai"),
  "secProtectShrink" to ("Protect & shrink" to "Lindungi & perkecil"),
  "secAutomate" to ("Automate" to "Otomatisasi"),
  "secNew" to ("New" to "Baru"),
)
const val SECTION_CAPTURE = 0
const val SECTION_COMBINE = 1
const val SECTION_ARRANGE = 2
const val SECTION_FILL = 3
const val SECTION_PROTECT = 4
const val SECTION_AUTOMATE = 5
const val SECTION_NEW = 6

private fun seg(key: String, en: String, id: String, choices: List<Triple<String, String, String>>, def: String, visible: ((Opts) -> Boolean)? = null) =
  OptDef.Seg(key, en, id, choices, def, visible)

private fun text(key: String, en: String, id: String, def: String, placeholder: String = "", strip: Regex? = null, visible: ((Opts) -> Boolean)? = null, placeholderId: String = "") =
  OptDef.Text(key, en, id, def, placeholder, 0, strip, placeholderId, visible)

private fun num(key: String, en: String, id: String, def: String, placeholder: String) =
  text(key, en, id, def, placeholder, Regex("[^0-9.]"))

private fun pageList(key: String, en: String, id: String, placeholder: String, visible: ((Opts) -> Boolean)? = null) =
  text(key, en, id, "", placeholder, Regex("[^0-9,\\-\\s]"), visible)

private fun toggle(key: String, en: String, id: String, def: Boolean, visible: ((Opts) -> Boolean)? = null) =
  OptDef.Toggle(key, en, id, def, visible)

private object O {
  val squeeze = seg("mode", "Compress by", "Kompres berdasarkan",
    listOf(Triple("level", "Level", "Level"), Triple("size", "Fit under a size", "Sesuai uk")), "level")
  val quality = seg("quality", "Compression level", "Tingkat kompresi",
    listOf(Triple("80", "Light", "Ringan"), Triple("60", "Balanced", "Seimbang"), Triple("35", "Strong", "Kuat")), "60") { it.str("mode") != "size" }
  val target = num("targetMB", "Fit under (MB)", "Sesuai ukuran (MB)", "2", "2").let { def ->
    OptDef.Text(def.key, def.en, def.id, def.def, def.placeholder, 0, def.strip) { it.str("mode") == "size" }
  }
  val wmText = text("text", "Watermark text", "Teks watermark", "CONFIDENTIAL", "CONFIDENTIAL")
  val wmScale = seg("scale", "Size", "Ukuran",
    listOf(Triple("0.6", "Small", "Kecil"), Triple("1", "Medium", "Sedang"), Triple("1.4", "Large", "Besar")), "1")
  val opacity = seg("opacity", "Opacity", "Opasitas",
    listOf(Triple("0.1", "10%", "10%"), Triple("0.2", "20%", "20%"), Triple("0.35", "35%", "35%")), "0.2")
  val numPos = seg("position", "Position", "Posisi",
    listOf(Triple("left", "Left", "Kiri"), Triple("center", "Center", "Tengah"), Triple("right", "Right", "Kanan")), "center")
  val numFmt = seg("format", "Format", "Format",
    listOf(Triple("n", "1, 2, 3", "1, 2, 3"), Triple("of", "Page 1 of N", "Hal 1 dari N")), "n")
  val angle = seg("angle", "Rotate clockwise by", "Putar searah jarum jam",
    listOf(Triple("90", "90\u00B0", "90\u00B0"), Triple("180", "180\u00B0", "180\u00B0"), Triple("270", "270\u00B0", "270\u00B0")), "90")
  val axis = seg("axis", "Mirror", "Cerminkan",
    listOf(Triple("h", "Horizontal", "Horizontal"), Triple("v", "Vertical", "Vertikal"), Triple("both", "Both", "Keduanya")), "h")
  val perSheet = seg("perSheet", "Pages per sheet", "Halaman per lembar",
    listOf(Triple("2", "2", "2"), Triple("4", "4", "4"), Triple("6", "6", "6"), Triple("9", "9", "9"), Triple("16", "16", "16")), "4")
}

private fun one(suffix: String, fn: (ByteArray, Opts) -> ByteArray) = { files: List<Named>, o: Opts -> listOf(Output("${files[0].baseName}-$suffix", fn(files[0].bytes, o))) }
private fun many(fn: (ByteArray, Opts) -> List<Named>) = { files: List<Named>, o: Opts -> fn(files[0].bytes, o).map { Output(it.name, it.bytes) } }

/** Workflow steps are the tools themselves. Excluded: scanner, custom editors, non-PDF output, and password tools. */
private val NOT_STEPS = setOf("scan", "workflow", "organize", "redact", "fillSign", "zip", "password", "unlock", "metadata", "pdfToImages", "extractText", "extractImages", "comparePdf", "reportPdf", "blankPdf", "lintPdf", "cariDuplikat", "hapusKosong", "bookmarks", "textToPdf", "grayscalePdf", "invertPdf", "extractAttachments", "multiSearch", "pageSizeReport", "blankPageReport", "extractComments", "checksumManifest", "integrityCheck", "extractTextPages", "protectDetailed", "unlockPassword", "pdfToTextZip", "pdfToTextFile", "pdfToHtml", "pdfToMarkdown", "appendImages", "imagesToPdfFit", "mergePageRanges", "splitByOrientation", "pagesToZip", "tableOfContents", "exportOutline", "verifySignature", "verifyChecksum", "duplicateFilesReport", "permissionPreset", "pageToImage", "thumbnailZip", "metadataReportJson", "exportAnnotations", "exportBookmarksJson", "imagesToPdf", "imageStamp", "redactPhrase", "redactRegex", "replaceTextFlat", "highlightRegex", "underlinePhrase", "strikePhrase", "attachmentReport", "extractHyperlinks", "removeHyperlinks", "wordCountReport", "readingTimeReport", "extractEmails", "extractPhones", "redactEmails", "redactPhones", "compareTextPdfs", "splitByTextRegex", "removePagesByPhrase", "keepPagesByPhrase", "removeEmptyAnnotations", "zipToPdf", "exportAttachmentsZip", "pageLabelReport", "textLayerCheck", "addLinksFromCsv", "blankFromPageSizes", "pageContactSheet", "pageSizesCsv", "textUpperCase", "textLowerCase", "pageLabelSequence", "pdfVersionReport", "pageRotationReport", "attachmentSizeReport", "removeAnnotationsByAuthor", "changeAnnotationColor", "removeLinksByDomain", "sanitizeLinks", "addLinkPrefix", "pdfToXml", "pdfToJson", "pdfToCsvLines", "exportBookmarksCsv", "exportReadingPlan", "textStatsByPage", "trimWhitespaceText", "replaceTextRegex", "imageDpiReport", "imageSizeReport", "pdfSizeReport", "contactSheetAsPdf", "pdfToSpeechText", "splitByFileNamePattern", "mergeFromCsvOrder", "addBookmarksFromCsv", "fontReport", "addFooterDate")
fun stepTools() = TOOLS.filter { it.id !in NOT_STEPS }

private fun runWorkflow(files: List<Named>, steps: List<WorkflowStep>): List<Output> {
  if (steps.isEmpty()) fail("Add at least one step.")
  var cur = files.map { Named(it.baseName, it.bytes) }
  for (step in steps) {
    val t = toolById(step.op) ?: fail("A step in this workflow is no longer available. Remove it and try again.")
    val base = cur.firstOrNull()?.baseName ?: files.firstOrNull()?.baseName ?: "document"
    val opts = JsonObject(step.opts.mapValues { (_, value) ->
      val text = (value as? JsonPrimitive)?.contentOrNull
      if (text != null) JsonPrimitive(com.nekonaru.pedeef.data.Recipes.expand(text, base, 0)) else value
    })
    val limit = opts.str("conditionValue").toLongOrNull() ?: 0L
    val skip = when (step.condition) {
      "if-empty" -> cur.isEmpty()
      "if-size-below" -> limit <= 0 || cur.any { it.bytes.size.toLong() >= limit * 1024 * 1024 }
      "if-page-count-above" -> {
        val pages = cur.sumOf { f -> runCatching { loadPdf(f.bytes).use { it.numberOfPages } }.getOrDefault(0) }
        pages.toLong() <= limit
      }
      else -> false
    }
    if (skip) continue
    repeat(step.repeat.coerceIn(1, 10)) {
      if (cur.isEmpty()) return@repeat
      if (cur.sumOf { it.bytes.size.toLong() } > 512L * 1024 * 1024) fail("Workflow output grew beyond 512 MB.")
      if (t.input == Input.Pdfs) {
        val root = cur[0].name
        cur = t.run(cur, opts).map { Named("$root-${it.name}", it.bytes) }
      } else {
        cur = cur.flatMap { f -> // one file at a time keeps memory flat
          val outs = t.run(listOf(f), opts)
          outs.map { Named(if (outs.size > 1) "${f.name}-${it.name}" else f.name, it.bytes) }
        }
      }
    }
  }
  return if (cur.size == 1) listOf(Output("processed", cur[0].bytes)) else cur.map { Output("${it.name}-processed", it.bytes, full = true) }
}

private fun imagesIn(files: List<Named>) = files.map { it.name to decodeScaled(it.bytes) }

val TOOLS: List<Tool> = listOf(
  Tool(
    "workflow", SECTION_AUTOMATE,
    "PDF Workflow Builder", "Pembuat Workflow PDF",
    "Chain tools in order on one or many PDFs, for example merge, watermark, compress.", "Rangkai alat berurutan pada satu atau banyak PDF.",
    "Run workflow", "Jalankan workflow", "Running steps", "Menjalankan langkah",
    Input.Pdfs, min = 1,
  ) { files, o -> runWorkflow(files, o["steps"]?.let { Json.decodeFromJsonElement<List<WorkflowStep>>(it) } ?: emptyList()) },
  Tool(
    "merge", SECTION_COMBINE,
    "Merge PDFs", "Gabung PDF",
    "Combine multiple PDFs into one document.", "Gabungkan beberapa PDF menjadi satu dokumen.",
    "Merge PDFs", "Gabung PDF", "Merging", "Menggabungkan", Input.Pdfs,
  ) { files, _ -> listOf(Output("merged", merge(files))) },
  Tool(
    "alternate", SECTION_COMBINE,
    "Alternate & Mix PDF", "Selang-seling & Campur PDF",
    "Interleave the pages of two or more PDFs, one page from each in turn.", "Selingi halaman dua PDF atau lebih, satu halaman bergiliran.",
    "Mix pages", "Campur halaman", "Interleaving pages", "Menyisipkan halaman", Input.Pdfs,
    opts = listOf(toggle("reverse", "Reverse later files (back sides of a duplex scan)", "Balik file berikutnya (sisi belakang hasil pindai dupleks)", false)),
  ) { files, o -> listOf(Output("mixed", alternate(files, o.bool("reverse")))) },
  Tool(
    "compress", SECTION_PROTECT,
    "Compress PDF", "Kompres PDF",
    "Shrink the photos and scans inside a PDF. Text stays sharp.", "Perkecil foto dan hasil pindai di dalam PDF. Teks tetap tajam.",
    "Compress PDF", "Kompres PDF", "Recompressing images", "Mengompres ulang gambar", Input.Pdf,
    opts = listOf(O.squeeze, O.quality, O.target),
  ) { files, o ->
    val b = files[0].bytes
    if (o.str("mode") != "size") {
      listOf(Output("compressed", compress(b, o.str("quality").toIntOrNull() ?: 60)))
    } else {
      val out = compressToSize(b, o.str("targetMB"))
      val target = ((o.str("targetMB").toFloatOrNull() ?: 2f) * 1024 * 1024).toLong()
      // Never claim the requested size was reached when it was not.
      val name = if (out.size > target) "compressed-best-effort" else "compressed"
      listOf(Output(name, out))
    }
  },
  Tool(
    "split", SECTION_COMBINE,
    "Split PDF", "Pisah PDF",
    "Every page as a file, or extract custom ranges.", "Setiap halaman menjadi file, atau rentang kustom.",
    "Split PDF", "Pisah PDF", "Splitting", "Memisahkan", Input.Pdf,
    opts = listOf(
      seg("mode", "Split into", "Pisahkan menjadi",
        listOf(Triple("every", "Every page", "Setiap halaman"), Triple("ranges", "Custom ranges", "Rentang kustom")), "every"),
      pageList("ranges", "Page ranges (one file per range)", "Rentang halaman (satu file per rentang)", "1-3, 4-6, 7-") { it.str("mode") == "ranges" },
    ),
    run = many { b, o -> split(b, o.str("mode"), o.str("ranges")) },
  ),
  Tool(
    "splitText", SECTION_COMBINE,
    "Split PDF by Text", "Pisah PDF berdasarkan Teks",
    "Start a new file at every page containing a phrase you choose.", "Mulai file baru pada setiap halaman yang memuat frasa pilihanmu.",
    "Split by text", "Pisah berdasarkan teks", "Reading pages", "Membaca halaman", Input.Pdf,
    opts = listOf(text("phrase", "Split at pages containing", "Pisahkan pada halaman yang memuat", "", "e.g. Invoice No.")),
    run = many { b, o -> splitByText(b, o.str("phrase")) },
  ),
  Tool(
    "splitBookmarks", SECTION_COMBINE,
    "Split PDF by Bookmarks", "Pisah PDF berdasarkan Bookmark",
    "Turn each bookmarked section into its own PDF.", "Ubah setiap bagian bookmark menjadi PDF tersendiri.",
    "Split by bookmarks", "Pisah berdasarkan bookmark", "Reading bookmarks", "Membaca bookmark", Input.Pdf,
    run = many { b, _ -> splitByBookmarks(b) },
  ),
  Tool(
    "splitHalf", SECTION_COMBINE,
    "Split PDF in Half", "Pisah PDF Jadi Dua",
    "Cut into two files, or slice every page down the middle.", "Bagi menjadi dua file, atau iris setiap halaman di tengah.",
    "Split in half", "Pisah jadi dua", "Cutting pages", "Memotong halaman", Input.Pdf,
    opts = listOf(seg("mode", "How to split", "Cara memisah",
      listOf(Triple("file", "Two files", "Dua file"), Triple("vertical", "Left | Right", "Kiri | Kanan"), Triple("horizontal", "Top / Bottom", "Atas / Bawah")), "file")),
    run = many { b, o -> splitHalf(b, o.str("mode")) },
  ),
  Tool(
    "splitSize", SECTION_COMBINE,
    "Split PDF by Size", "Pisah PDF berdasarkan Ukuran",
    "Break a large PDF into parts under a size limit.", "Bagi PDF besar menjadi bagian di bawah batas ukuran.",
    "Split by size", "Pisah berdasarkan ukuran", "Measuring parts", "Mengukur bagian", Input.Pdf,
    opts = listOf(num("maxMB", "Max size per part (MB)", "Ukuran maksimum per bagian (MB)", "5", "5")),
    run = many { b, o -> splitBySize(b, o.str("maxMB")) },
  ),
  Tool(
    "zip", SECTION_COMBINE,
    "PDF to ZIP", "PDF ke ZIP",
    "Bundle multiple PDFs into a single ZIP archive.", "Gabungkan beberapa PDF ke satu arsip ZIP.",
    "Create ZIP", "Buat ZIP", "Zipping", "Membuat ZIP", Input.Pdfs, min = 1, noPreview = true,
  ) { files, _ -> listOf(Output("bundle", zipFiles(files), ext = "zip")) },
  Tool(
    "organize", SECTION_ARRANGE,
    "Organize Pages", "Atur Halaman",
    "Rotate, delete, reorder or rearrange PDF pages.", "Putar, hapus, atau urutkan ulang halaman PDF.",
    "Save pages", "Simpan halaman", "Saving page order", "Menyimpan urutan halaman", Input.Pdf, noPreview = true,
  ) { files, o ->
    val order = o["order"]?.let { Json.decodeFromJsonElement<List<PageOrder>>(it) } ?: emptyList()
    listOf(Output("organized", organize(files[0].bytes, order)))
  },
  Tool(
    "rotate", SECTION_ARRANGE,
    "Rotate PDF", "Putar PDF",
    "Rotate pages 90, 180 or 270 degrees.", "Putar halaman 90, 180 atau 270 derajat.",
    "Rotate PDF", "Putar PDF", "Rotating", "Memutar", Input.Pdf,
    opts = listOf(O.angle, pageList("pages", "Pages (blank for all)", "Halaman (kosongkan untuk semua)", "e.g. 1, 3-5")),
    run = one("rotated") { b, o -> rotate(b, o.str("angle").toIntOrNull() ?: 90, o.str("pages")) },
  ),
  Tool(
    "flip", SECTION_ARRANGE,
    "Flip PDF", "Balik PDF",
    "Mirror every page horizontally, vertically or both.", "Cerminkan setiap halaman secara horizontal, vertikal, atau keduanya.",
    "Flip PDF", "Balik PDF", "Mirroring pages", "Mencerminkan halaman", Input.Pdf,
    opts = listOf(O.axis),
    run = one("flipped") { b, o -> flip(b, o.str("axis")) },
  ),
  Tool(
    "nup", SECTION_ARRANGE,
    "Multiple Pages Per Sheet", "Beberapa Halaman per Lembar",
    "Place 2, 4, 6, 9 or 16 PDF pages on a single sheet.", "Tempatkan 2, 4, 6, 9 atau 16 halaman PDF pada satu lembar.",
    "Arrange on sheets", "Atur di lembar", "Laying out sheets", "Menyusun lembar", Input.Pdf,
    opts = listOf(O.perSheet, toggle("lines", "Thin lines between pages", "Garis tipis antarhalaman", false)),
    run = one("n-up") { b, o -> nUp(b, o.str("perSheet"), o.bool("lines")) },
  ),
  Tool(
    "crop", SECTION_ARRANGE,
    "Crop & Resize", "Pangkas & Ubah Ukuran",
    "Crop margins or resize every page to A4, Letter or Legal.", "Pangkas margin atau ubah ukuran setiap halaman ke A4, Letter atau Legal.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(
      seg("mode", "Mode", "Mode", listOf(Triple("crop", "Crop pages", "Pangkas halaman"), Triple("resize", "Resize pages", "Ubah ukuran halaman")), "crop"),
      seg("size", "Page size", "Ukuran halaman", SIZES.keys.map { Triple(it, it, it) }, "A4") { it.str("mode") == "resize" },
    ),
    run = one("resized") { b, o ->
      val boxes = o["boxes"]?.let { Json.decodeFromJsonElement<Map<String, Box>>(it) } ?: emptyMap()
      cropResize(b, o.str("mode").ifEmpty { "crop" }, o.str("size").ifEmpty { "A4" }, boxes)
    },
  ),
  Tool(
    "fillSign", SECTION_FILL,
    "Fill & Sign", "Isi & Tanda Tangan",
    "Type onto a form and drop in a picture of your signature.", "Ketik pada formulir dan letakkan gambar tanda tanganmu.",
    "Apply", "Terapkan", "Writing on pages", "Menulis pada halaman", Input.Pdf, noPreview = true,
  ) { files, o ->
    val items = o["items"]?.let { Json.decodeFromJsonElement<List<SignItem>>(it) } ?: emptyList()
    if (items.isEmpty()) fail("Add some text or a picture to a page first.")
    val images = HashMap<String, ByteArray>()
    for (item in items) {
      if (item.kind != "image" || item.uri in images) continue
      val f = File(item.uri)
      val signDirs = listOf(
        File(ToolContext.filesDir, "sign-images").canonicalFile.path, // current save location
        File(ToolContext.cacheDir, "sign-images").canonicalFile.path, // legacy cache location
      )
      val exactOk = f.canonicalFile.path == File(ToolContext.filesDir, "signature.png").canonicalFile.path
      val dirOk = signDirs.any { f.canonicalFile.path.startsWith(it + File.separator) }
      if (!exactOk && !dirOk) fail("A picture added on page ${item.page + 1} is not a signature image created by this app.")
      if (!f.exists()) fail("A picture added on page ${item.page + 1} is no longer available. Remove it and add it again.")
      images[item.uri] = f.readBytes()
    }
    listOf(Output("signed", fillSign(files[0].bytes, items, images)))
  },
  Tool(
    "watermark", SECTION_FILL,
    "Add Watermark", "Tambah Watermark",
    "Stamp diagonal text like CONFIDENTIAL across every page.", "Beri teks diagonal seperti CONFIDENTIAL pada setiap halaman.",
    "Add watermark", "Tambah watermark", "Stamping pages", "Memberi watermark", Input.Pdf,
    opts = listOf(O.wmText, O.wmScale, O.opacity),
    run = one("watermarked") { b, o -> watermark(b, o.str("text"), o.str("opacity").toFloatOrNull() ?: 0.2f, o.str("scale").toFloatOrNull() ?: 1f) },
  ),
  Tool(
    "pageNumbers", SECTION_FILL,
    "Add Page Numbers", "Tambah Nomor Halaman",
    "Number every page at the bottom, left, center or right.", "Beri nomor setiap halaman di bawah: kiri, tengah atau kanan.",
    "Add page numbers", "Tambah nomor halaman", "Numbering pages", "Memberi nomor halaman", Input.Pdf,
    opts = listOf(O.numPos, O.numFmt),
    run = one("numbered") { b, o -> pageNumbers(b, o.str("position"), o.str("format")) },
  ),
  Tool(
    "redact", SECTION_FILL,
    "Redact PDF", "Redaksi PDF",
    "Black out anything private for good, removed from the file.", "Hitamkan informasi pribadi secara permanen, terhapus dari file.",
    "Redact PDF", "Redaksi PDF", "Blacking out", "Menghitamkan", Input.Pdf, noPreview = true,
  ) { files, o ->
    val boxes = o["boxes"]?.let { Json.decodeFromJsonElement<Map<String, List<Box>>>(it) } ?: emptyMap()
    if (boxes.isEmpty()) fail("Drag across at least one area to black it out.")
    listOf(Output("redacted", redactPdf(files[0].bytes, boxes, ToolContext.cacheDir)))
  },
  Tool(
    "metadata", SECTION_FILL,
    "Edit PDF Details", "Edit Detail PDF",
    "Change the title, author, subject and keywords.", "Ubah judul, penulis, subjek dan kata kunci.",
    "Save details", "Simpan detail", "Saving details", "Menyimpan detail", Input.Pdf, noPreview = true,
    opts = listOf(
      text("title", "Title", "Judul", ""),
      text("author", "Author", "Penulis", ""),
      text("subject", "Subject", "Subjek", ""),
      text("keywords", "Keywords", "Kata kunci", ""),
    ),
  ) { files, o -> listOf(Output("details", writeDetails(files[0].bytes, o.str("title"), o.str("author"), o.str("subject"), o.str("keywords")))) },
  Tool(
    "ocr", SECTION_PROTECT,
    "OCR Scanned PDF", "OCR PDF Pindai",
    "Read the text in a scanned PDF and lay it invisibly over the pages.", "Baca teks pada PDF pindai dan lapiskan secara tak kasat mata pada halaman.",
    "Make searchable", "Jadikan dapat dicari", "Reading pages", "Membaca halaman", Input.Pdf,
  ) { files, _ -> listOf(Output("searchable", ocrPdf(files[0].bytes, ToolContext.cacheDir))) },
  Tool(
    "unlock", SECTION_PROTECT,
    "Remove Password", "Hapus Kata Sandi",
    "Save a copy that opens without a password and no restrictions.", "Simpan salinan yang terbuka tanpa kata sandi dan batasan.",
    "Remove password", "Hapus kata sandi", "Unlocking", "Membuka kunci", Input.Pdf, noPreview = true,
  ) { files, _ -> listOf(Output("unlocked", removePassword(files[0].bytes))) },
  Tool(
    "stripMetadata", SECTION_PROTECT,
    "Remove Metadata", "Hapus Metadata",
    "Strip everything the file says about itself: title, author, subject, keywords, creator, producer and XMP.", "Hapus semua yang dikatakan file tentang dirinya: judul, penulis, subjek, kata kunci, creator, producer, dan XMP.",
    "Remove metadata", "Hapus metadata", "Cleaning document", "Membersihkan dokumen", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("clean", stripMetadata(files[0].bytes), ext = "pdf")) },
  ),
  Tool(
    "password", SECTION_PROTECT,
    "Set Password", "Setel Kata Sandi",
    "Lock a PDF so it asks for a password before it opens.", "Kunci PDF agar meminta kata sandi saat dibuka.",
    "Set password", "Setel kata sandi", "Encrypting", "Mengenkripsi", Input.Pdf, noPreview = true,
    opts = listOf(
      OptDef.Text("password", "Password", "Kata sandi", "", "Type a password", 1),
      OptDef.Text("owner", "Owner password (optional)", "Kata sandi pemilik (opsional)", "", "For full access, defaults to the password", 1, placeholderId = "Untuk akses penuh, kosongkan untuk menyamakan kata sandi"),
    ),
  ) { files, o ->
    val pw = o.str("password")
    if (pw.isEmpty()) fail("Enter a password.")
    listOf(Output("protected", setPdfPassword(files[0].bytes, pw, o.str("owner").ifEmpty { pw }) ?: fail("This PDF already has a password.")))
  },
  // New in Pedeef
  Tool(
    "imagesToPdf", SECTION_NEW,
    "Images to PDF", "Gambar ke PDF",
    "Turn JPG and PNG images into one PDF, one page per image.", "Ubah gambar JPG dan PNG menjadi satu PDF, satu halaman per gambar.",
    "Create PDF", "Buat PDF", "Building PDF", "Membuat PDF", Input.Images, noPreview = true,
  ) { files, _ -> listOf(Output("images", imagesToPdf(imagesIn(files)))) },
  Tool(
    "pdfToImages", SECTION_NEW,
    "PDF to Images", "PDF ke Gambar",
    "Export every page as a JPEG image, or a ZIP for many pages.", "Ekspor setiap halaman sebagai JPEG, atau ZIP untuk banyak halaman.",
    "Export images", "Ekspor gambar", "Rendering pages", "Merender halaman", Input.Pdf, noPreview = true,
    opts = listOf(
      seg("res", "Image size", "Ukuran gambar", listOf(Triple("1600", "Standard 1600px", "Standar 1600px"), Triple("2400", "High 2400px", "Tinggi 2400px")), "1600"),
      seg("quality", "JPEG quality", "Kualitas JPEG", listOf(Triple("75", "Standard", "Standar"), Triple("90", "High", "Tinggi"), Triple("100", "Maximum", "Maksimum")), "90"),
    ),
    run = { files, o -> pdfToJpegs(files[0].bytes, ToolContext.cacheDir, o.str("res").toIntOrNull() ?: 1600, o.str("quality").toIntOrNull() ?: 90) },
  ),
  Tool(
    "extractText", SECTION_NEW,
    "Extract Text", "Ekstrak Teks",
    "Copy all text from a PDF into a .txt file.", "Salin semua teks dari PDF ke file .txt.",
    "Extract text", "Ekstrak teks", "Reading pages", "Membaca halaman", Input.Pdf, noPreview = true,
    run = { files, _ ->
      val text = extractText(files[0].bytes)
      if (text.isBlank()) fail("This PDF has no extractable text. If it is a scan, run OCR Scanned PDF first.")
      listOf(Output("text", text.toByteArray(Charsets.UTF_8), ext = "txt"))
    },
  ),
  Tool(
    "extractImages", SECTION_NEW,
    "Extract Images", "Ekstrak Gambar",
    "Save every embedded image in a PDF as a PNG, zipped when there are several.", "Simpan setiap gambar yang tertanam di PDF sebagai PNG, digabung ZIP jika banyak.",
    "Extract images", "Ekstrak gambar", "Reading pages", "Membaca halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> extractImages(files[0].bytes) },
  ),
  Tool(
    "reportPdf", SECTION_NEW,
    "Document report", "Laporan Dokumen",
    "A plain-text report of the file: pages, size, metadata, form fields and embedded images.", "Laporan teks biasa tentang file: halaman, ukuran, metadata, kolom formulir, dan gambar tertanam.",
    "Generate report", "Buat laporan", "Reading document", "Membaca dokumen", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("report", reportPdf(files[0].name, files[0].bytes), ext = "txt")) },
  ),
  Tool(
    "comparePdf", SECTION_NEW,
    "Compare PDFs", "Bandingkan PDF",
    "See what changed between two PDFs: identical pages, changed pages and the exact lines that differ. Outputs a plain .txt report.", "Lihat apa yang berubah antara dua PDF: halaman identik, halaman berubah, dan baris yang berbeda. Menghasilkan laporan .txt biasa.",
    "Compare", "Bandingkan", "Comparing pages", "Membandingkan halaman", Input.Pdfs, min = 2, noPreview = true,
    run = { files, _ ->
      if (files.size != 2) fail("Pick exactly two PDFs: a before and an after.")
      listOf(Output("comparison", comparePdfs(files[0].name, files[0].bytes, files[1].name, files[1].bytes), ext = "txt"))
    },
  ),
  Tool(
    "bookmarks", SECTION_ARRANGE,
    "Build Bookmarks", "Buat Bookmark",
    "Add bookmarks to a PDF from lines like 1=Introduction, 5=Chapter One. Page numbers are 1-based.",
    "Tambahkan bookmark ke PDF dari baris seperti 1=Pendahuluan, 5=Bab Satu. Nomor halaman mulai dari 1.",
    "Add bookmarks", "Tambah bookmark", "Writing bookmarks", "Menulis bookmark", Input.Pdf, noPreview = true,
    opts = listOf(text("outline", "Bookmarks (page=title)", "Bookmark (halaman=judul)", "1=Introduction", "1=Introduction, 5=Chapter One")),
    run = { files, o -> listOf(Output("bookmarked", setBookmarks(files[0].bytes, o.str("outline")))) },
  ),
  Tool(
    "reversePages", SECTION_ARRANGE,
    "Reverse Pages", "Balik Halaman",
    "Reverse the page order of a PDF, e.g. after scanning a document back to front. Pages can be reordered again in Organize Pages.",
    "Balik urutan halaman PDF, misal setelah memindai dokumen dari belakang ke depan. Halaman bisa diatur ulang lagi di Atur Halaman.",
    "Reverse pages", "Balik halaman", "Reversing pages", "Membalik halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("reversed", reversePages(files[0].bytes))) },
  ),
  Tool(
    "hapusKosong", SECTION_ARRANGE,
    "Remove Blank Pages", "Hapus Halaman Kosong",
    "Remove fully blank pages from a PDF and write a text report of the removed page numbers.",
    "Hapus halaman yang benar-benar kosong dari PDF dan tulis laporan nomor halaman yang dihapus.",
    "Remove blanks", "Hapus kosong", "Scanning pages", "Memindai halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> removeBlankPages(files[0].bytes, ToolContext.cacheDir) },
  ),
  Tool(
    "splitBlanks", SECTION_COMBINE,
    "Split at Blank Pages", "Pisah di Halaman Kosong",
    "Split a scanned PDF into parts at fully blank pages and drop the separators.",
    "Pisah PDF hasil pindai menjadi bagian-bagian pada halaman kosong dan buang pemisahnya.",
    "Split", "Pisah", "Scanning pages", "Memindai halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> splitAtBlanks(files[0].bytes, ToolContext.cacheDir).map { Output(it.name, it.bytes) } },
  ),
  Tool(
    "keepOddEven", SECTION_ARRANGE,
    "Keep Odd or Even Pages", "Ambil Halaman Ganjil/Genap",
    "Keep only odd-numbered or even-numbered pages, e.g. the front or back of duplex scans.",
    "Ambil hanya halaman ganjil atau genap, misal depan atau belakang hasil pindai duplex.",
    "Keep pages", "Ambil halaman", "Filtering pages", "Memfilter halaman", Input.Pdf, noPreview = true,
    opts = listOf(seg("which", "Keep", "Ambil", listOf(Triple("odd", "Odd (1, 3, 5)", "Ganjil (1, 3, 5)"), Triple("even", "Even (2, 4, 6)", "Genap (2, 4, 6)")), "odd")),
    run = { files, o -> listOf(Output("pages", keepOddEven(files[0].bytes, o.str("which")))) },
  ),
  Tool(
    "archiveCopy", SECTION_PROTECT,
    "Archive Copy", "Salinan Arsip",
    "Write a PDF/A-2b identification marker and set version 1.7. Full conformance is not guaranteed (no font check or validation).",
    "Tulis penanda identifikasi PDF/A-2b dan tetapkan versi 1.7. Konformitas penuh tidak dijamin (tanpa cek font atau validasi).",
    "Mark for archive", "Tandai arsip", "Writing marker", "Menulis penanda", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("archive", markForArchiving(files[0].bytes))) },
  ),
  Tool(
    "pageSizeReport", SECTION_NEW,
    "Page Size Report", "Laporan Ukuran Halaman",
    "Report every distinct page size in points, millimetres and inches.",
    "Laporkan setiap ukuran halaman yang berbeda dalam point, milimeter, dan inci.",
    "Generate report", "Buat laporan", "Measuring pages", "Mengukur halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("page-sizes", pageSizeReport(files[0].name, files[0].bytes), ext = "txt")) },
  ),
  Tool(
    "splitCount", SECTION_COMBINE,
    "Split Every N Pages", "Pisah Tiap N Halaman",
    "Split a PDF into consecutive parts with a fixed number of pages each.",
    "Pisah PDF menjadi beberapa bagian berurutan dengan jumlah halaman tetap per bagian.",
    "Split", "Pisah", "Splitting", "Memisahkan", Input.Pdf, noPreview = true,
    opts = listOf(num("pages", "Pages per part", "Halaman per bagian", "10", "10")),
    run = { files, o -> splitEveryN(files[0].bytes, o.str("pages").toIntOrNull() ?: 10).map { Output(it.name, it.bytes) } },
  ),
  Tool(
    "autoTrim", SECTION_ARRANGE,
    "Trim Margins", "Pangkas Margin",
    "Automatically crop uniform white margins around the visible content of each scanned page.",
    "Pangkas otomatis margin putih di sekeliling isi halaman hasil pindai.",
    "Trim margins", "Pangkas margin", "Analyzing pages", "Menganalisis halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("trimmed", autoTrim(files[0].bytes, ToolContext.cacheDir))) },
  ),
  Tool(
    "multiSearch", SECTION_AUTOMATE,
    "Search in PDFs", "Cari di PDF",
    "Search one or more PDFs for a phrase and get a text report of matching page numbers.",
    "Cari satu atau beberapa PDF untuk sebuah frasa dan dapatkan laporan nomor halaman yang cocok.",
    "Search files", "Cari file", "Searching files", "Mencari file", Input.Pdfs, min = 1, noPreview = true,
    opts = listOf(OptDef.Text("query", "Find text", "Cari teks", "", "Word or phrase", 0)),
    run = { files, o -> listOf(Output("search", searchAcrossFiles(files, o.str("query")), ext = "txt")) },
  ),
  Tool(
    "headerFooter", SECTION_FILL,
    "Header & Footer", "Header & Footer",
    "Stamp a short header and/or footer on every page of a PDF.",
    "Tambahkan header dan/atau footer pendek di setiap halaman PDF.",
    "Apply", "Terapkan", "Stamping pages", "Memberi cap halaman", Input.Pdf, noPreview = true,
    opts = listOf(
      text("header", "Header text", "Teks header", "", "Top of every page"),
      text("footer", "Footer text", "Teks footer", "", "Bottom of every page"),
    ),
    run = { files, o -> listOf(Output("stamped", addHeaderFooter(files[0].bytes, o.str("header"), o.str("footer")))) },
  ),
  Tool(
    "flattenPdf", SECTION_PROTECT,
    "Flatten Pages", "Ratakan Halaman",
    "Freeze the visual appearance of every page into an image, removing editable text, links, forms and annotations. Text is no longer selectable.",
    "Bekukan tampilan tiap halaman menjadi gambar, menghapus teks yang bisa diedit, tautan, formulir dan anotasi. Teks tidak lagi bisa dipilih.",
    "Flatten", "Ratakan", "Rendering pages", "Merender halaman", Input.Pdf, noPreview = true,
    opts = listOf(seg("res", "Resolution", "Resolusi", listOf(Triple("1200", "Standard", "Standar"), Triple("1800", "High", "Tinggi")), "1200")),
    run = { files, o -> listOf(Output("flattened", filterPages(files[0].bytes, ToolContext.cacheDir, PageFilter.FLATTEN, o.str("res").toIntOrNull() ?: 1200))) },
  ),
  Tool(
    "removeAnnotations", SECTION_PROTECT,
    "Remove Annotations", "Hapus Anotasi",
    "Strip all comments, highlights, links and form fields from a PDF before sharing it.",
    "Hapus semua komentar, sorotan, tautan, dan kolom formulir dari PDF sebelum dibagikan.",
    "Remove annotations", "Hapus anotasi", "Cleaning pages", "Membersihkan halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("clean", removeAnnotations(files[0].bytes))) },
  ),
  Tool(
    "extractAttachments", SECTION_PROTECT,
    "Extract Attachments", "Ekstrak Lampiran",
    "Save every file attached inside a PDF to the app's file tree.",
    "Simpan setiap file yang terlampir di dalam PDF ke penyimpanan aplikasi.",
    "Extract files", "Ekstrak file", "Reading attachments", "Membaca lampiran", Input.Pdf, noPreview = true,
    run = { files, _ ->
      val found = extractAttachments(files[0].bytes)
      if (found.isEmpty()) fail("This PDF has no embedded attachments.")
      found
    },
  ),
  Tool(
    "grayscalePdf", SECTION_FILL,
    "Grayscale PDF", "PDF Abu-abu",
    "Render every page in grayscale, ideal for e-ink readers or print. Text becomes part of the page image.",
    "Render setiap halaman dalam warna abu-abu, cocok untuk pembaca e-ink atau cetak. Teks menjadi bagian dari gambar halaman.",
    "Convert", "Ubah", "Rendering pages", "Merender halaman", Input.Pdf, noPreview = true,
    opts = listOf(seg("res", "Resolution", "Resolusi", listOf(Triple("1200", "Standard", "Standar"), Triple("1800", "High", "Tinggi")), "1200")),
    run = { files, o -> listOf(Output("grayscale", filterPages(files[0].bytes, ToolContext.cacheDir, PageFilter.GRAYSCALE, o.str("res").toIntOrNull() ?: 1200))) },
  ),
  Tool(
    "invertPdf", SECTION_FILL,
    "Invert Pages", "Balik Warna Halaman",
    "Invert page colors for dark-background reading or printing negatives. Text becomes part of the page image.",
    "Balik warna halaman untuk membaca dengan latar gelap atau mencetak negatif. Teks menjadi bagian dari gambar halaman.",
    "Invert", "Balik", "Rendering pages", "Merender halaman", Input.Pdf, noPreview = true,
    opts = listOf(seg("res", "Resolution", "Resolusi", listOf(Triple("1200", "Standard", "Standar"), Triple("1800", "High", "Tinggi")), "1200")),
    run = { files, o -> listOf(Output("inverted", filterPages(files[0].bytes, ToolContext.cacheDir, PageFilter.INVERT, o.str("res").toIntOrNull() ?: 1200))) },
  ),
  Tool(
    "textToPdf", SECTION_NEW,
    "Text to PDF", "Teks ke PDF",
    "Write plain text into a new PDF with automatic line wrapping and page breaks; choose page size and font size.",
    "Tulis teks biasa ke PDF baru dengan pembungkusan baris dan halaman otomatis; pilih ukuran halaman dan huruf.",
    "Create PDF", "Buat PDF", "Building PDF", "Membuat PDF", Input.None, noPreview = true,
    opts = listOf(
      seg("size", "Page size", "Ukuran halaman", listOf(Triple("A4", "A4", "A4"), Triple("A5", "A5", "A5"), Triple("Letter", "Letter", "Letter"), Triple("Legal", "Legal", "Legal")), "A4"),
      seg("font", "Font size", "Ukuran huruf", listOf(Triple("10", "Small", "Kecil"), Triple("12", "Normal", "Normal"), Triple("16", "Large", "Besar")), "12"),
      OptDef.Text("text", "Text", "Teks", "", "Type or paste text", 0, placeholderId = "Ketik atau tempel teks"),
    ),
    run = { _, o -> listOf(Output("text-document", textToPdf(winAnsi(o.str("text")), o.str("size"), o.str("font").toIntOrNull() ?: 12))) },
  ),
  Tool(
    "resizePdf", SECTION_ARRANGE,
    "Resize Pages", "Ukur Ulang Halaman",
    "Fit every page onto A4, A5, Letter or Legal while keeping the aspect ratio and page orientation.",
    "Sesuaikan setiap halaman ke A4, A5, Letter atau Legal dengan menjaga rasio dan orientasi halaman.",
    "Resize pages", "Ukur ulang", "Resizing pages", "Mengukur ulang halaman", Input.Pdf, noPreview = true,
    opts = listOf(seg("size", "Page size", "Ukuran halaman", listOf(Triple("A4", "A4", "A4"), Triple("A5", "A5", "A5"), Triple("Letter", "Letter", "Letter"), Triple("Legal", "Legal", "Legal")), "A4")),
    run = { files, o -> listOf(Output("resized", resizePages(files[0].bytes, o.str("size")))) },
  ),
  Tool(
    "cariDuplikat", SECTION_NEW,
    "Find Duplicates", "Cari Duplikat",
    "Report pages that are visually identical in a PDF (e.g. after scanning or merging).", "Laporkan halaman yang secara visual identik dalam PDF (misal setelah scan atau merge).",
    "Find duplicates", "Cari duplikat", "Reading pages", "Membaca halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("duplicates", findDuplicatePages(files[0].name, files[0].bytes, ToolContext.cacheDir), ext = "txt")) },
  ),
  Tool(
    "lintPdf", SECTION_PROTECT,
    "PDF Lint", "Pemeriksa PDF",
    "A plain-text report of a PDF's internals: version, fonts, encryption, producer and issues found.",
    "Laporan isi PDF: versi, font, enkripsi, producer dan masalah yang ditemukan.",
    "Lint PDF", "Lint PDF", "Linting", "Memeriksa", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("lint", lintPdf(files[0].name, files[0].bytes), ext = "txt")) },
  ),
  Tool(
    "blankPdf", SECTION_NEW,
    "Blank PDF", "PDF Kosong",
    "Create a blank PDF with up to 200 empty pages at a page size you choose.", "Buat PDF kosong dengan sampai 200 halaman kosong pada ukuran halaman pilihanmu.",
    "Create PDF", "Buat PDF", "Building PDF", "Membuat PDF", Input.None, noPreview = true,
    opts = listOf(
      seg("size", "Page size", "Ukuran halaman", listOf(Triple("A4", "A4", "A4"), Triple("A5", "A5", "A5"), Triple("Letter", "Letter", "Letter"), Triple("Legal", "Legal", "Legal")), "A4"),
      num("pages", "Pages", "Halaman", "1", "1"),
    ),
    run = { _, o -> listOf(Output("blank", blankPdf(o.str("pages").toIntOrNull() ?: 1, o.str("size")))) },
  ),
  Tool(
    "imageStamp", SECTION_FILL,
    "Stamp Image", "Cap Gambar",
    "Place an image or logo on every page. Pick one PDF and one image together.",
    "Tempel gambar atau logo di setiap halaman. Pilih satu PDF dan satu gambar sekaligus.",
    "Stamp image", "Cap gambar", "Stamping image", "Memasang gambar", Input.Any, noPreview = true,
    opts = listOf(
      num("x", "Horizontal position %", "Posisi horizontal %", "50", "50"),
      num("y", "Vertical position %", "Posisi vertikal %", "50", "50"),
      num("size", "Width %", "Lebar %", "20", "20"),
      num("opacity", "Opacity %", "Opasitas %", "60", "60"),
    ),
    run = { files, o ->
      listOf(Output("stamped", stampImage(files, (o.str("x").toFloatOrNull() ?: 50f).coerceIn(0f, 100f) / 100f, (o.str("y").toFloatOrNull() ?: 50f).coerceIn(0f, 100f) / 100f, (o.str("size").toFloatOrNull() ?: 20f).coerceIn(1f, 100f) / 100f, (o.str("opacity").toFloatOrNull() ?: 60f).coerceIn(0f, 100f) / 100f)))
    },
  ),
  Tool(
    "highlightPhrase", SECTION_FILL,
    "Highlight Phrase", "Sorot Frasa",
    "Draw a translucent highlight over every occurrence of a phrase, then save the marked PDF.",
    "Gambar sorotan translusen di setiap kemunculan frasa, lalu simpan PDF hasilnya.",
    "Highlight", "Sorot", "Highlighting", "Menyorot", Input.Pdf, noPreview = true,
    opts = listOf(text("phrase", "Phrase", "Frasa", "", "Word or phrase")),
    run = { files, o -> listOf(Output("highlighted", highlightPhrase(files[0].bytes, o.str("phrase")))) },
  ),
  Tool(
    "replacePages", SECTION_COMBINE,
    "Replace Pages", "Ganti Halaman",
    "Replace selected pages of the first PDF with pages from the second PDF.",
    "Ganti halaman tertentu pada PDF pertama dengan halaman dari PDF kedua.",
    "Replace pages", "Ganti halaman", "Replacing", "Mengganti", Input.Pdfs, min = 2, noPreview = true,
    opts = listOf(pageList("pages", "Pages to replace", "Halaman yang diganti", "1, 3-5")),
    run = { files, o -> listOf(Output("replaced", replacePages(files[0].bytes, files[1].bytes, o.str("pages")))) },
  ),
  Tool(
    "overlayPdf", SECTION_COMBINE,
    "Overlay PDFs", "Timpa PDF",
    "Overlay the second PDF on the first, for forms, letterheads or stamps.",
    "Timpa PDF kedua di atas PDF pertama, untuk formulir, kop surat, atau cap.",
    "Overlay", "Timpa", "Overlaying", "Menimpa", Input.Pdfs, min = 2, noPreview = true,
    run = { files, _ -> listOf(Output("overlaid", overlayPdfs(files[0].bytes, files[1].bytes))) },
  ),
  Tool(
    "booklet", SECTION_ARRANGE,
    "Booklet", "Booklet",
    "Put two pages side by side on each sheet for folding or printing.",
    "Letakkan dua halaman berdampingan per lembar untuk dilipat atau dicetak.",
    "Make booklet", "Buat booklet", "Imposing", "Menata booklet", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("booklet", makeBooklet(files[0].bytes))) },
  ),
  Tool(
    "poster", SECTION_ARRANGE,
    "Poster Tiles", "Ubah ke Poster",
    "Split each page into a grid of printable tiles with a small overlap.",
    "Pecah tiap halaman menjadi petak cetak dengan sedikit tumpang tindih.",
    "Tile pages", "Petak halaman", "Tiling", "Memetak", Input.Pdf, noPreview = true,
    opts = listOf(
      seg("cols", "Columns", "Kolom", listOf(Triple("2", "2", "2"), Triple("3", "3", "3"), Triple("4", "4", "4")), "2"),
      seg("rows", "Rows", "Baris", listOf(Triple("2", "2", "2"), Triple("3", "3", "3"), Triple("4", "4", "4")), "2"),
    ),
    run = { files, o -> listOf(Output("poster", makePoster(files[0].bytes, o.str("cols").toIntOrNull() ?: 2, o.str("rows").toIntOrNull() ?: 2))) },
  ),
  Tool(
    "insertBlank", SECTION_ARRANGE,
    "Insert Blank Pages", "Sisip Halaman Kosong",
    "Insert blank pages after the chosen page.",
    "Sisipkan halaman kosong setelah halaman yang dipilih.",
    "Insert", "Sisip", "Inserting", "Menyisip", Input.Pdf, noPreview = true,
    opts = listOf(
      num("after", "After page", "Setelah halaman", "0", "0"),
      num("count", "How many", "Berapa banyak", "1", "1"),
    ),
    run = { files, o -> listOf(Output("pages", insertBlankPages(files[0].bytes, o.str("after").toIntOrNull() ?: 0, o.str("count").toIntOrNull() ?: 1))) },
  ),
  Tool(
    "duplicatePages", SECTION_ARRANGE,
    "Duplicate Pages", "Duplikat Halaman",
    "Repeat chosen pages once or several times.",
    "Ulangi halaman pilihan satu kali atau beberapa kali.",
    "Duplicate", "Duplikat", "Duplicating", "Menduplikat", Input.Pdf, noPreview = true,
    opts = listOf(pageList("pages", "Pages", "Halaman", "1, 3")),
    run = { files, o -> listOf(Output("pages", duplicatePages(files[0].bytes, o.str("pages")))) },
  ),
  Tool(
    "borderPages", SECTION_FILL,
    "Page Border", "Bingkai Halaman",
    "Draw a simple colored frame on every page.",
    "Gambar bingkai berwarna sederhana di setiap halaman.",
    "Add border", "Tambah bingkai", "Drawing border", "Menggambar bingkai", Input.Pdf, noPreview = true,
    opts = listOf(num("width", "Line width pt", "Ketebalan pt", "2", "2")),
    run = { files, o -> listOf(Output("bordered", borderPages(files[0].bytes, o.str("width").toFloatOrNull() ?: 2f))) },
  ),
  Tool(
    "batesNumber", SECTION_FILL,
    "Bates Numbering", "Nomor Bates",
    "Stamp a prefix and sequential number on every page.",
    "Cap prefiks dan nomor urut di setiap halaman.",
    "Number pages", "Nomori halaman", "Numbering", "Menomori", Input.Pdf, noPreview = true,
    opts = listOf(
      text("prefix", "Prefix", "Prefiks", "DOC-", "DOC-"),
      num("start", "Start at", "Mulai dari", "1", "1"),
    ),
    run = { files, o -> listOf(Output("numbered", batesNumber(files[0].bytes, o.str("prefix"), o.str("start").toIntOrNull() ?: 1))) },
  ),
  Tool(
    "textStamp", SECTION_FILL,
    "Text Stamp", "Cap Teks",
    "Stamp the same short text at one position on every page.",
    "Cap teks pendek yang sama di satu posisi di setiap halaman.",
    "Stamp text", "Cap teks", "Stamping", "Memasang", Input.Pdf, noPreview = true,
    opts = listOf(
      text("text", "Text", "Teks", "", "Approved"),
      num("x", "Horizontal %", "Horizontal %", "50", "50"),
      num("y", "Vertical %", "Vertikal %", "90", "90"),
    ),
    run = { files, o -> listOf(Output("stamped", stampText(files[0].bytes, o.str("text"), (o.str("x").toFloatOrNull() ?: 50f).coerceIn(0f, 100f) / 100f, (o.str("y").toFloatOrNull() ?: 90f).coerceIn(0f, 100f) / 100f))) },
  ),
  Tool(
    "blackWhite", SECTION_FILL,
    "Black and White", "Hitam Putih",
    "Rasterize every page into pure black and white at a chosen threshold.",
    "Rasterisasi tiap halaman menjadi hitam putih murni dengan ambang tertentu.",
    "Convert", "Ubah", "Converting", "Mengubah", Input.Pdf, noPreview = true,
    opts = listOf(num("threshold", "Threshold", "Ambang", "160", "160"), seg("res", "Resolution", "Resolusi", listOf(Triple("1000", "Standard", "Standar"), Triple("1500", "High", "Tinggi")), "1000")),
    run = { files, o -> listOf(Output("black-white", blackWhitePages(files[0].bytes, ToolContext.cacheDir, o.str("threshold").toIntOrNull() ?: 160, o.str("res").toIntOrNull() ?: 1000))) },
  ),
  Tool(
    "blankPageReport", SECTION_NEW,
    "Find Blank Pages", "Cari Halaman Kosong",
    "Get a text report of fully blank pages without changing the PDF.",
    "Dapatkan laporan halaman yang benar-benar kosong tanpa mengubah PDF.",
    "Find blanks", "Cari kosong", "Scanning pages", "Memindai halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("blank-report", blankPageReport(files[0].bytes, ToolContext.cacheDir), ext = "txt")) },
  ),
  Tool(
    "extractComments", SECTION_NEW,
    "Extract Comments", "Ekstrak Komentar",
    "Collect all annotation and comment text into a .txt report.",
    "Kumpulkan semua teks anotasi dan komentar ke laporan .txt.",
    "Extract", "Ekstrak", "Reading comments", "Membaca komentar", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("comments", extractComments(files[0].bytes), ext = "txt")) },
  ),
  Tool(
    "removeEmbedded", SECTION_PROTECT,
    "Remove Attachments", "Hapus Lampiran",
    "Remove the embedded file attachment tree from a PDF.",
    "Hapus pohon lampiran berkas tertanam dari PDF.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("clean", removeEmbeddedFiles(files[0].bytes))) },
  ),
  Tool(
    "removeJavaScript", SECTION_PROTECT,
    "Remove JavaScript", "Hapus JavaScript",
    "Strip JavaScript, launch actions and annotation actions from a PDF.",
    "Buang JavaScript, aksi peluncuran, dan aksi anotasi dari PDF.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("clean", removeJavaScript(files[0].bytes))) },
  ),
  Tool(
    "protectDetailed", SECTION_PROTECT,
    "Protect With Permissions", "Lindungi Dengan Izin",
    "Encrypt a PDF with separate open and owner passwords and granular permissions.",
    "Enkripsi PDF dengan kata sandi buka dan pemilik terpisah serta izin terperinci.",
    "Protect", "Lindungi", "Encrypting", "Mengenkripsi", Input.Pdf, noPreview = true,
    opts = listOf(
      OptDef.Text("open", "Open password", "Kata sandi buka", "", "Required", 1),
      OptDef.Text("owner", "Owner password", "Kata sandi pemilik", "", "Defaults to open password", 1),
      toggle("print", "Allow printing", "Izinkan cetak", true),
      toggle("copy", "Allow copying", "Izinkan salin", true),
      toggle("modify", "Allow modifying", "Izinkan ubah", true),
      toggle("annotate", "Allow annotations", "Izinkan anotasi", true),
      toggle("fill", "Allow form filling", "Izinkan isi formulir", true),
      toggle("assemble", "Allow assembly", "Izinkan susun", true),
    ),
    run = { files, o ->
      listOf(Output("protected", protectWithPermissions(files[0].bytes, o.str("open"), o.str("owner"), o.bool("print"), o.bool("copy"), o.bool("modify"), o.bool("annotate"), o.bool("fill"), o.bool("assemble")) ?: fail("This PDF already has a password.")))
    },
  ),
  Tool(
    "unlockPassword", SECTION_PROTECT,
    "Unlock With Password", "Buka Dengan Kata Sandi",
    "Save a decrypted copy using the PDF's user or owner password.",
    "Simpan salinan tanpa enkripsi memakai kata sandi pengguna atau pemilik PDF.",
    "Unlock", "Buka", "Unlocking", "Membuka", Input.Pdf, noPreview = true,
    opts = listOf(OptDef.Text("password", "Password", "Kata sandi", "", "PDF password", 1)),
    run = { files, o -> listOf(Output("unlocked", unlockWithPassword(files[0].bytes, o.str("password")) ?: fail("Wrong password or unreadable PDF."))) },
  ),
  Tool(
    "pdfToLongImage", SECTION_NEW,
    "PDF to Long Image", "PDF ke Gambar Panjang",
    "Render all pages into one tall PNG.",
    "Render semua halaman menjadi satu PNG panjang.",
    "Create image", "Buat gambar", "Rendering", "Merender", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("long", pdfToLongImage(files[0].bytes, ToolContext.cacheDir), ext = "png")) },
  ),
  Tool(
    "imagesToLongImage", SECTION_NEW,
    "Images to Long Image", "Gambar ke Gambar Panjang",
    "Stack several JPG or PNG images into one tall PNG.",
    "Tumpuk beberapa gambar JPG atau PNG jadi satu PNG panjang.",
    "Create image", "Buat gambar", "Combining", "Menggabung", Input.Images, noPreview = true,
    run = { files, _ -> listOf(Output("long", imagesToLongImage(files), ext = "png")) },
  ),
  Tool(
    "extractTextPages", SECTION_NEW,
    "Text With Page Markers", "Teks Bermarker Halaman",
    "Extract text as one file with clear page markers.",
    "Ekstrak teks jadi satu file dengan penanda halaman yang jelas.",
    "Extract", "Ekstrak", "Reading pages", "Membaca halaman", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("text-pages", extractTextByPage(files[0].bytes), ext = "txt")) },
  ),
  Tool(
    "checksumManifest", SECTION_AUTOMATE,
    "Checksum Manifest", "Manifest Checksum",
    "Generate a SHA-256 list for the selected files.",
    "Buat daftar SHA-256 untuk file yang dipilih.",
    "Generate", "Buat", "Hashing", "Menghitung", Input.Pdfs, min = 1, noPreview = true,
    run = { files, _ -> listOf(Output("sha256", checksumManifest(files), ext = "txt")) },
  ),
  Tool(
    "integrityCheck", SECTION_PROTECT,
    "Check Integrity", "Cek Integritas",
    "Read every page and report any unreadable content.",
    "Baca setiap halaman dan laporkan bagian yang tidak bisa dibaca.",
    "Check", "Cek", "Checking", "Memeriksa", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("integrity", integrityCheck(files[0].bytes), ext = "txt")) },
  ),
  Tool(
    "sanitizeAll", SECTION_PROTECT,
    "Sanitize Everything", "Bersihkan Semua",
    "One tap: strip metadata, annotations, attachments, JavaScript and XMP.",
    "Satu ketukan: hapus metadata, anotasi, lampiran, JavaScript, dan XMP.",
    "Sanitize", "Bersihkan", "Sanitizing", "Membersihkan", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("sanitized", sanitizeAll(files[0].bytes))) },
  ),

  // v3.0.0 expansion. Every tool below is on-device and uses the shared engine helpers.
  Tool(
    "pdfToTextZip", SECTION_NEW,
    "PDF to Text ZIP", "PDF ke ZIP Teks",
    "Extract page by page text into a ZIP file.", "Ekstrak teks per halaman ke dalam file ZIP.",
    "Export ZIP", "Ekspor ZIP", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("pages-text", pdfToTextZip(files[0].baseName, files[0].bytes), ext = "zip")) },
  ),
  Tool(
    "pdfToTextFile", SECTION_NEW,
    "PDF to Text", "PDF ke Teks",
    "Extract all readable text into one plain text file.", "Ekstrak semua teks yang bisa dibaca ke satu file teks.",
    "Export text", "Ekspor teks", "Extracting", "Mengekstrak", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("document", extractText(files[0].bytes).toByteArray(Charsets.UTF_8), ext = "txt")) },
  ),
  Tool(
    "pdfToHtml", SECTION_NEW,
    "PDF to HTML", "PDF ke HTML",
    "Export readable text as a simple HTML page.", "Ekspor teks yang bisa dibaca sebagai halaman HTML sederhana.",
    "Export HTML", "Ekspor HTML", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("document", pdfToHtml(files[0].baseName, files[0].bytes), ext = "html")) },
  ),
  Tool(
    "pdfToMarkdown", SECTION_NEW,
    "PDF to Markdown", "PDF ke Markdown",
    "Export readable text as a Markdown document.", "Ekspor teks yang bisa dibaca sebagai dokumen Markdown.",
    "Export Markdown", "Ekspor Markdown", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("document", pdfToMarkdown(files[0].baseName, files[0].bytes), ext = "md")) },
  ),
  Tool(
    "appendImages", SECTION_NEW,
    "Append Images", "Tambah Gambar",
    "Add images as new pages at the end of a PDF.", "Tambahkan gambar sebagai halaman baru di akhir PDF.",
    "Append", "Tambah", "Appending", "Menambah", Input.Any, min = 2,
    run = { files, _ ->
      val pdf = files.firstOrNull { it.name.endsWith(".pdf", true) } ?: fail("Pick a base PDF.")
      val images = files.filterNot { it.name == pdf.name }
      if (images.isEmpty()) fail("Add at least one image.")
      listOf(Output("appended", appendImages(pdf.bytes, images)))
    },
  ),
  Tool(
    "imagesToPdfFit", SECTION_NEW,
    "Images to PDF Fit", "Gambar ke PDF Pas",
    "Place images on pages while keeping their aspect ratio.", "Letakkan gambar di halaman dengan rasio tetap.",
    "Build PDF", "Buat PDF", "Building", "Membuat", Input.Images,
    run = { files, _ -> listOf(Output("images", imagesToPdf(imagesIn(files)))) },
  ),
  Tool(
    "mergePageRanges", SECTION_NEW,
    "Merge Page Ranges", "Gabung Rentang Halaman",
    "Keep chosen page ranges from PDFs and merge them.", "Ambil rentang halaman tertentu dari PDF lalu gabungkan.",
    "Merge ranges", "Gabung rentang", "Merging", "Menggabungkan", Input.Pdfs, min = 2,
    opts = listOf(pageList("ranges", "Pages to keep", "Halaman yang diambil", "1-3,7")),
    run = { files, o -> listOf(Output("ranges", mergePageRanges(files, o.str("ranges")))) },
  ),
  Tool(
    "sortPages", SECTION_NEW,
    "Sort Pages", "Urutkan Halaman",
    "Order pages by width and height.", "Urutkan halaman berdasarkan lebar dan tinggi.",
    "Sort pages", "Urutkan", "Sorting", "Mengurutkan", Input.Pdf,
    run = { files, _ -> listOf(Output("sorted", sortPages(files[0].bytes))) },
  ),
  Tool(
    "rotateRange", SECTION_NEW,
    "Rotate Page Range", "Putar Rentang Halaman",
    "Rotate only the pages you choose.", "Putar hanya halaman yang kamu pilih.",
    "Rotate", "Putar", "Rotating", "Memutar", Input.Pdf,
    opts = listOf(O.angle, pageList("pages", "Pages", "Halaman", "1,3-5")),
    run = { files, o -> listOf(Output("rotated", rotate(files[0].bytes, o.str("angle").toIntOrNull() ?: 90, o.str("pages")))) },
  ),
  Tool(
    "swapPages", SECTION_NEW,
    "Swap Pages", "Tukar Halaman",
    "Exchange the position of two pages.", "Tukar posisi dua halaman.",
    "Swap", "Tukar", "Swapping", "Menukar", Input.Pdf,
    opts = listOf(num("a", "First page", "Halaman pertama", "1", "1"), num("b", "Second page", "Halaman kedua", "2", "2")),
    run = { files, o -> listOf(Output("swapped", swapPages(files[0].bytes, o.str("a").toIntOrNull() ?: 1, o.str("b").toIntOrNull() ?: 2))) },
  ),
  Tool(
    "splitByOrientation", SECTION_NEW,
    "Split by Orientation", "Pisah Berdasarkan Orientasi",
    "Separate portrait and landscape pages into two PDFs.", "Pisahkan halaman portrait dan landscape menjadi dua PDF.",
    "Split", "Pisah", "Splitting", "Memisah", Input.Pdf,
    run = { files, _ -> splitByOrientation(files[0].bytes).map { Output(it.name, it.bytes) } },
  ),
  Tool(
    "pagesToZip", SECTION_NEW,
    "Pages to ZIP", "Halaman ke ZIP",
    "Export every page as a JPEG inside one ZIP.", "Ekspor setiap halaman sebagai JPEG dalam satu ZIP.",
    "Export ZIP", "Ekspor ZIP", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("pages", pagesToZip(files[0].baseName, files[0].bytes, ToolContext.cacheDir), ext = "zip")) },
  ),
  Tool(
    "tableOfContents", SECTION_NEW,
    "Table of Contents", "Daftar Isi",
    "Turn existing bookmarks into a printable contents page.", "Ubah bookmark yang ada menjadi halaman daftar isi.",
    "Build contents", "Buat daftar isi", "Building", "Membuat", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("contents", exportOutline(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "exportOutline", SECTION_NEW,
    "Export Bookmarks", "Ekspor Bookmark",
    "Export the outline as a small PDF list.", "Ekspor daftar bookmark sebagai PDF kecil.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("outline", exportOutline(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "outlineFromText", SECTION_NEW,
    "Bookmarks from Headings", "Bookmark dari Judul",
    "Create bookmarks from numbered headings in the text layer.", "Buat bookmark dari judul bernomor di lapisan teks.",
    "Create", "Buat", "Creating", "Membuat", Input.Pdf,
    run = { files, _ -> listOf(Output("outlined", outlineFromText(files[0].bytes))) },
  ),
  Tool(
    "addLink", SECTION_NEW,
    "Add Link", "Tambah Tautan",
    "Place a clickable web link on a page.", "Pasang tautan web yang bisa diketuk di halaman.",
    "Add link", "Tambah tautan", "Adding", "Menambah", Input.Pdf,
    opts = listOf(num("page", "Page", "Halaman", "1", "1"), text("url", "Link URL", "URL tautan", "https://", "https://")),
    run = { files, o -> listOf(Output("linked", addLink(files[0].bytes, o.str("page").toIntOrNull() ?: 1, o.str("url")))) },
  ),
  Tool(
    "stickyNote", SECTION_NEW,
    "Sticky Note", "Catatan Tempel",
    "Attach a short note annotation to a page.", "Tempelkan anotasi catatan singkat pada halaman.",
    "Add note", "Tambah catatan", "Adding", "Menambah", Input.Pdf,
    opts = listOf(num("page", "Page", "Halaman", "1", "1"), text("text", "Note", "Catatan", "", "Write a note")),
    run = { files, o -> listOf(Output("noted", stickyNote(files[0].bytes, o.str("page").toIntOrNull() ?: 1, o.str("text")))) },
  ),
  Tool(
    "dateStamp", SECTION_NEW,
    "Date Stamp", "Cap Tanggal",
    "Stamp the current date and time on every page.", "Cap tanggal dan jam saat ini di setiap halaman.",
    "Stamp date", "Cap tanggal", "Stamping", "Mencap", Input.Pdf,
    opts = listOf(text("prefix", "Prefix", "Awalan", "Scanned", ""), num("x", "Horizontal %", "Persen horizontal", "50", "0-100"), num("y", "Vertical %", "Persen vertikal", "90", "0-100")),
    run = { files, o -> listOf(Output("dated", dateStamp(files[0].bytes, o.str("prefix"), (o.str("x").toFloatOrNull() ?: 50f).coerceIn(0f, 100f) / 100f, (o.str("y").toFloatOrNull() ?: 90f).coerceIn(0f, 100f) / 100f))) },
  ),
  Tool(
    "coverPage", SECTION_NEW,
    "Add Cover Page", "Tambah Sampul",
    "Add a simple title page in front of the document.", "Tambah halaman judul sederhana di depan dokumen.",
    "Add cover", "Tambah sampul", "Adding", "Menambah", Input.Pdf,
    opts = listOf(text("title", "Title", "Judul", "Document", "Document title")),
    run = { files, o -> listOf(Output("with-cover", coverPage(files[0].bytes, o.str("title")))) },
  ),
  Tool(
    "verifySignature", SECTION_NEW,
    "Check Signature", "Cek Tanda Tangan",
    "Report whether the PDF contains a signature field.", "Laporkan apakah PDF memiliki kolom tanda tangan.",
    "Check", "Cek", "Checking", "Memeriksa", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("signature", verifySignature(files[0].bytes))) },
  ),
  Tool(
    "removeSignatures", SECTION_NEW,
    "Remove Signatures", "Hapus Tanda Tangan",
    "Remove signature annotations from all pages.", "Hapus anotasi tanda tangan dari semua halaman.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf,
    run = { files, _ -> listOf(Output("unsigned", removeSignatures(files[0].bytes))) },
  ),
  Tool(
    "permissionPreset", SECTION_NEW,
    "Quick Protection", "Proteksi Cepat",
    "Protect a PDF with a read only or print only preset.", "Lindungi PDF dengan preset hanya baca atau hanya cetak.",
    "Protect", "Lindungi", "Protecting", "Melindungi", Input.Pdf,
    opts = listOf(
      seg("preset", "Preset", "Preset", listOf(Triple("read", "Read only", "Hanya baca"), Triple("print", "Print only", "Hanya cetak")), "read"),
      OptDef.Text("password", "Password", "Kata sandi", "", "", 1, null, ""),
    ),
    run = { files, o -> listOf(Output("protected", permissionPreset(files[0].bytes, o.str("password"), o.str("preset")) ?: fail("Could not protect this PDF."))) },
  ),
  Tool(
    "verifyChecksum", SECTION_NEW,
    "Verify Checksum", "Verifikasi Checksum",
    "Pick a checksum manifest first, then the files to verify.", "Pilih dulu manifest checksum, lalu file yang akan diverifikasi.",
    "Verify", "Verifikasi", "Verifying", "Memverifikasi", Input.Any, min = 2, noPreview = true,
    run = { files, o -> listOf(Output("checksum", verifyChecksum(files.drop(1), files[0].bytes))) },
  ),
  Tool(
    "duplicateFilesReport", SECTION_NEW,
    "Find Duplicate Files", "Cari File Duplikat",
    "Group files that have the same content hash.", "Kelompokkan file yang punya hash konten sama.",
    "Find", "Cari", "Finding", "Mencari", Input.Any, min = 2, noPreview = true,
    run = { files, o -> listOf(Output("duplicates", duplicateFilesReport(files))) },
  ),

  // v4.0.0 expansion. All tools below stay on the device and reuse the shared engine.
  Tool(
    "redactPhrase", SECTION_NEW,
    "Redact Phrase", "Redaksi Frasa",
    "Black out every occurrence of a phrase.", "Hitamkan setiap kemunculan sebuah frasa.",
    "Redact", "Redaksi", "Redacting", "Meredaksi", Input.Pdf, noPreview = true,
    opts = listOf(text("phrase", "Phrase", "Frasa", "", "Text to find")),
    run = { files, o -> listOf(Output("redacted", redactPhrase(files[0].bytes, o.str("phrase"), ToolContext.cacheDir))) },
  ),
  Tool(
    "redactRegex", SECTION_NEW,
    "Redact Pattern", "Redaksi Pola",
    "Black out text matching a regular expression.", "Hitamkan teks yang cocok dengan pola reguler.",
    "Redact", "Redaksi", "Redacting", "Meredaksi", Input.Pdf, noPreview = true,
    opts = listOf(text("pattern", "Pattern", "Pola", "", "[0-9]{4}")),
    run = { files, o -> listOf(Output("redacted", redactRegex(files[0].bytes, o.str("pattern"), ToolContext.cacheDir))) },
  ),
  Tool(
    "replaceTextFlat", SECTION_NEW,
    "Replace Text", "Ganti Teks",
    "Replace a phrase everywhere and export a clean text PDF.", "Ganti frasa di seluruh dokumen dan ekspor PDF teks bersih.",
    "Replace", "Ganti", "Replacing", "Mengganti", Input.Pdf, noPreview = true,
    opts = listOf(text("from", "Find", "Cari", "", "Old text"), text("to", "Replace with", "Dengan", "", "New text")),
    run = { files, o -> listOf(Output("replaced", replaceTextFlat(files[0].baseName, files[0].bytes, o.str("from"), o.str("to")))) },
  ),
  Tool(
    "highlightRegex", SECTION_NEW,
    "Highlight Pattern", "Sorot Pola",
    "Highlight the first text matching a pattern.", "Sorot teks pertama yang cocok dengan pola.",
    "Highlight", "Sorot", "Highlighting", "Menyorot", Input.Pdf, noPreview = true,
    opts = listOf(text("pattern", "Pattern", "Pola", "", "INVOICE-[0-9]+")),
    run = { files, o -> listOf(Output("highlighted", highlightRegex(files[0].bytes, o.str("pattern")))) },
  ),
  Tool(
    "underlinePhrase", SECTION_NEW,
    "Underline Phrase", "Garis Bawah Frasa",
    "Draw an underline under every occurrence of a phrase.", "Garis bawahi setiap kemunculan frasa.",
    "Underline", "Garis bawahi", "Drawing", "Menggambar", Input.Pdf, noPreview = true,
    opts = listOf(text("phrase", "Phrase", "Frasa", "", "Text to find")),
    run = { files, o -> listOf(Output("underlined", underlinePhrase(files[0].bytes, o.str("phrase"), ToolContext.cacheDir))) },
  ),
  Tool(
    "strikePhrase", SECTION_NEW,
    "Strike Phrase", "Coret Frasa",
    "Strike through every occurrence of a phrase.", "Coret setiap kemunculan frasa.",
    "Strike", "Coret", "Drawing", "Menggambar", Input.Pdf, noPreview = true,
    opts = listOf(text("phrase", "Phrase", "Frasa", "", "Text to find")),
    run = { files, o -> listOf(Output("struck", strikePhrase(files[0].bytes, o.str("phrase"), ToolContext.cacheDir))) },
  ),
  Tool(
    "attachmentReport", SECTION_NEW,
    "Attachment Report", "Laporan Lampiran",
    "List every embedded attachment with its size.", "Cantumkan semua lampiran beserta ukurannya.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("attachments", attachmentReport(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "extractHyperlinks", SECTION_NEW,
    "Extract Web Links", "Ekstrak Tautan Web",
    "List all web links in the document with their pages.", "Cantumkan semua tautan web beserta halamannya.",
    "Extract", "Ekstrak", "Extracting", "Mengekstrak", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("links", extractHyperlinks(files[0].bytes))) },
  ),
  Tool(
    "removeHyperlinks", SECTION_NEW,
    "Remove Web Links", "Hapus Tautan Web",
    "Remove link annotations from every page.", "Hapus anotasi tautan dari semua halaman.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf,
    run = { files, _ -> listOf(Output("unlinked", removeHyperlinks(files[0].bytes))) },
  ),
  Tool(
    "wordCountReport", SECTION_NEW,
    "Word Count", "Hitung Kata",
    "Report words, characters and pages.", "Laporkan jumlah kata, karakter, dan halaman.",
    "Count", "Hitung", "Counting", "Menghitung", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("word-count", wordCountReport(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "readingTimeReport", SECTION_NEW,
    "Reading Time", "Waktu Baca",
    "Estimate how long the document takes to read.", "Perkirakan berapa lama dokumen dibaca.",
    "Estimate", "Perkirakan", "Estimating", "Memperkirakan", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("reading-time", readingTimeReport(files[0].bytes))) },
  ),
  Tool(
    "extractEmails", SECTION_NEW,
    "Extract Emails", "Ekstrak Email",
    "Collect every email address into a list.", "Kumpulkan semua alamat email ke dalam daftar.",
    "Extract", "Ekstrak", "Extracting", "Mengekstrak", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("emails", extractEmails(files[0].bytes))) },
  ),
  Tool(
    "extractPhones", SECTION_NEW,
    "Extract Phone Numbers", "Ekstrak Nomor Telepon",
    "Collect phone numbers into a list.", "Kumpulkan nomor telepon ke dalam daftar.",
    "Extract", "Ekstrak", "Extracting", "Mengekstrak", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("phones", extractPhones(files[0].bytes))) },
  ),
  Tool(
    "redactEmails", SECTION_NEW,
    "Redact Emails", "Redaksi Email",
    "Black out every email address.", "Hitamkan semua alamat email.",
    "Redact", "Redaksi", "Redacting", "Meredaksi", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("redacted", redactEmails(files[0].bytes, ToolContext.cacheDir))) },
  ),
  Tool(
    "redactPhones", SECTION_NEW,
    "Redact Phone Numbers", "Redaksi Nomor Telepon",
    "Black out every phone number.", "Hitamkan semua nomor telepon.",
    "Redact", "Redaksi", "Redacting", "Meredaksi", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("redacted", redactPhones(files[0].bytes, ToolContext.cacheDir))) },
  ),
  Tool(
    "compareTextPdfs", SECTION_NEW,
    "Compare Text", "Bandingkan Teks",
    "Show lines that differ between two PDFs.", "Tampilkan baris yang berbeda antara dua PDF.",
    "Compare", "Bandingkan", "Comparing", "Membandingkan", Input.Pdfs, min = 2, noPreview = true,
    run = { files, _ -> listOf(Output("text-diff", compareTextPdfs(files[0].bytes, files[1].bytes))) },
  ),
  Tool(
    "splitByTextRegex", SECTION_NEW,
    "Split by Pattern", "Pisah Berdasarkan Pola",
    "Split the text layer at a regular expression.", "Pisahkan lapisan teks pada pola reguler.",
    "Split", "Pisah", "Splitting", "Memisah", Input.Pdf,
    opts = listOf(text("pattern", "Pattern", "Pola", "^CHAPTER", "\u005ECHAPTER")),
    run = { files, o -> splitByTextRegex(files[0].baseName, files[0].bytes, o.str("pattern")) },
  ),
  Tool(
    "removePagesByPhrase", SECTION_NEW,
    "Remove Matching Pages", "Hapus Halaman Cocok",
    "Drop pages that contain a phrase.", "Buang halaman yang mengandung frasa tertentu.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf,
    opts = listOf(text("phrase", "Phrase", "Frasa", "", "Text to find")),
    run = { files, o -> listOf(Output("filtered", removePagesByPhrase(files[0].bytes, o.str("phrase"), ToolContext.cacheDir))) },
  ),
  Tool(
    "keepPagesByPhrase", SECTION_NEW,
    "Keep Matching Pages", "Simpan Halaman Cocok",
    "Keep only pages that contain a phrase.", "Simpan hanya halaman yang mengandung frasa tertentu.",
    "Keep", "Simpan", "Filtering", "Memfilter", Input.Pdf,
    opts = listOf(text("phrase", "Phrase", "Frasa", "", "Text to find")),
    run = { files, o -> listOf(Output("filtered", keepPagesByPhrase(files[0].bytes, o.str("phrase"), ToolContext.cacheDir))) },
  ),
  Tool(
    "removeEmptyAnnotations", SECTION_NEW,
    "Remove Empty Notes", "Hapus Catatan Kosong",
    "Remove annotations that have no text.", "Hapus anotasi yang tidak berisi teks.",
    "Clean", "Bersihkan", "Cleaning", "Membersihkan", Input.Pdf,
    run = { files, _ -> listOf(Output("cleaned", removeEmptyAnnotations(files[0].bytes))) },
  ),
  Tool(
    "zipToPdf", SECTION_NEW,
    "ZIP to PDF", "ZIP ke PDF",
    "Turn images inside a ZIP into one PDF.", "Ubah gambar di dalam ZIP menjadi satu PDF.",
    "Build PDF", "Buat PDF", "Building", "Membuat", Input.Any, noPreview = true,
    run = { files, _ ->
      val archive = files.firstOrNull { it.name.endsWith(".zip", true) } ?: fail("Pick a ZIP file.")
      listOf(Output("images", zipToPdf(archive.bytes)))
    },
  ),
  Tool(
    "exportAttachmentsZip", SECTION_NEW,
    "Export Attachments as ZIP", "Ekspor Lampiran ke ZIP",
    "Pack every embedded attachment into one ZIP.", "Kemas semua lampiran menjadi satu ZIP.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("attachments", exportAttachmentsZip(files[0].baseName, files[0].bytes), ext = "zip")) },
  ),
  Tool(
    "pageLabelReport", SECTION_NEW,
    "Page Size List", "Daftar Ukuran Halaman",
    "List every page with its dimensions.", "Cantumkan setiap halaman beserta ukurannya.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("pages", pageLabelReport(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "textLayerCheck", SECTION_NEW,
    "Check Text Layer", "Cek Lapisan Teks",
    "Find pages without searchable text.", "Temukan halaman tanpa teks yang bisa dicari.",
    "Check", "Cek", "Checking", "Memeriksa", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("text-layer", textLayerCheck(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "addLinksFromCsv", SECTION_NEW,
    "Add Links From List", "Tambah Tautan dari Daftar",
    "Add many links from comma separated page and URL lines.", "Tambah banyak tautan dari baris halaman dan URL.",
    "Add links", "Tambah tautan", "Adding", "Menambah", Input.Pdf,
    opts = listOf(text("list", "Links", "Tautan", "1, https://example.com", "1, https://example.com")),
    run = { files, o -> listOf(Output("linked", addLinksFromCsv(files[0].bytes, o.str("list"), ToolContext.cacheDir))) },
  ),
  Tool(
    "blankFromPageSizes", SECTION_NEW,
    "Blank Pages Like Source", "Halaman Kosong Sama Sumber",
    "Create blank pages using a page size preset.", "Buat halaman kosong dengan ukuran yang dipilih.",
    "Create", "Buat", "Creating", "Membuat", Input.Pdf,
    opts = listOf(seg("size", "Page size", "Ukuran halaman", listOf(Triple("A4", "A4", "A4"), Triple("A5", "A5", "A5"), Triple("Letter", "Letter", "Letter")), "A4")),
    run = { files, o -> listOf(Output("blank", blankFromPageSizes(files[0].bytes, o.str("size")))) },
  ),
  Tool(
    "pageContactSheet", SECTION_NEW,
    "Contact Sheet", "Lembar Kontak",
    "Build one image with thumbnails of up to 60 pages.", "Buat satu gambar berisi thumbnail hingga 60 halaman.",
    "Build", "Buat", "Building", "Membuat", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("contact-sheet", pageContactSheet(files[0].bytes, ToolContext.cacheDir), ext = "jpg")) },
  ),
  Tool(
    "pageSizesCsv", SECTION_NEW,
    "Page Sizes CSV", "Ukuran Halaman CSV",
    "Export page dimensions as CSV.", "Ekspor ukuran halaman sebagai CSV.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("pages", pageSizesCsv(files[0].baseName, files[0].bytes), ext = "csv")) },
  ),
  Tool(
    "textUpperCase", SECTION_NEW,
    "Text to Uppercase", "Teks Huruf Besar",
    "Export the text layer entirely in uppercase.", "Ekspor lapisan teks seluruhnya huruf besar.",
    "Convert", "Konversi", "Converting", "Mengonversi", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("upper", textUpperCase(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "textLowerCase", SECTION_NEW,
    "Text to Lowercase", "Teks Huruf Kecil",
    "Export the text layer entirely in lowercase.", "Ekspor lapisan teks seluruhnya huruf kecil.",
    "Convert", "Konversi", "Converting", "Mengonversi", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("lower", textLowerCase(files[0].baseName, files[0].bytes))) },
  ),

  // v10.0.0 expansion. Forms, annotations and signatures.
  Tool(
    "formFieldReport", SECTION_FILL,
    "Form Field Report", "Laporan Field Form",
    "List every form field with its type and value.", "Cantumkan setiap field form beserta jenis dan nilainya.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("form-fields", formFieldReport(files[0].bytes))) },
  ),
  Tool(
    "fillFormFromJson", SECTION_FILL,
    "Fill Form from JSON", "Isi Form dari JSON",
    "Fill form fields from a JSON object of names and values.", "Isi field form dari objek JSON nama dan nilai.",
    "Fill", "Isi", "Filling", "Mengisi", Input.Pdf,
    opts = listOf(text("values", "JSON values", "Nilai JSON", "{\"name\":\"Ada\"}", "{\"field\":\"value\"}")),
    run = { files, o -> listOf(Output("filled", fillFormFromJson(files[0].bytes, o.str("values")))) },
  ),
  Tool(
    "flattenForms", SECTION_FILL,
    "Flatten Form Fields", "Ratakan Field Form",
    "Turn filled form fields into page content.", "Jadikan isian form bagian dari konten halaman.",
    "Flatten", "Ratakan", "Flattening", "Meratakan", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("flattened", flattenForms(files[0].bytes))) },
  ),
  Tool(
    "removeFormFields", SECTION_FILL,
    "Remove Form Fields", "Hapus Field Form",
    "Remove every form field and its widget.", "Hapus semua field form beserta widget-nya.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("no-forms", removeFormFields(files[0].bytes))) },
  ),
  Tool(
    "exportAnnotations", SECTION_FILL,
    "Export Annotations", "Ekspor Anotasi",
    "Every annotation as a CSV row with page, type, author and text.", "Semua anotasi sebagai baris CSV berisi halaman, jenis, penulis, dan teks.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("annotations", exportAnnotations(files[0].bytes), ext = "csv")) },
  ),
  Tool(
    "importNotes", SECTION_FILL,
    "Import Notes", "Impor Catatan",
    "Add sticky notes from page and text lines.", "Tambah catatan dari baris halaman dan teks.",
    "Import", "Impor", "Importing", "Mengimpor", Input.Pdf,
    opts = listOf(text("notes", "Notes", "Catatan", "1, Check this page", "1, Note text")),
    run = { files, o -> listOf(Output("noted", importNotes(files[0].bytes, o.str("notes")))) },
  ),
  Tool(
    "flattenAnnotations", SECTION_FILL,
    "Flatten Annotations", "Ratakan Anotasi",
    "Bake annotations into the page content.", "Jadikan anotasi bagian dari konten halaman.",
    "Flatten", "Ratakan", "Flattening", "Meratakan", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("flattened", flattenAnnotations(files[0].bytes))) },
  ),
  Tool(
    "removeAnnotationsByType", SECTION_FILL,
    "Remove Annotations by Type", "Hapus Anotasi per Jenis",
    "Remove only highlight, link or note annotations.", "Hapus hanya anotasi sorotan, tautan, atau catatan.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf,
    opts = listOf(seg("kind", "Type", "Jenis", listOf(Triple("Highlight", "Highlight", "Sorotan"), Triple("Link", "Link", "Tautan"), Triple("Text", "Note", "Catatan")), "Highlight")),
    run = { files, o -> listOf(Output("cleaned", removeAnnotationsByType(files[0].bytes, o.str("kind")))) },
  ),
  Tool(
    "signatureInfo", SECTION_PROTECT,
    "Signature Info", "Info Tanda Tangan",
    "Detail signature fields and their metadata.", "Detail kolom tanda tangan dan metadatanya.",
    "Inspect", "Periksa", "Inspecting", "Memeriksa", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("signature-info", signatureInfo(files[0].bytes))) },
  ),
  Tool(
    "flattenSignatures", SECTION_PROTECT,
    "Flatten Signatures", "Ratakan Tanda Tangan",
    "Bake signed signature widgets into the page.", "Jadikan widget tanda tangan yang sudah ditandatangani bagian dari halaman.",
    "Flatten", "Ratakan", "Flattening", "Meratakan", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("flattened", flattenSignatures(files[0].bytes))) },
  ),
  Tool(
    "setDocumentLanguage", SECTION_PROTECT,
    "Set Document Language", "Set Bahasa Dokumen",
    "Tag the document language for screen readers.", "Tandai bahasa dokumen untuk pembaca layar.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(text("language", "Language tag", "Tag bahasa", "en", "en, id, ...")),
    run = { files, o -> listOf(Output("language", setDocumentLanguage(files[0].bytes, o.str("language")))) },
  ),
  Tool(
    "setViewerPreferences", SECTION_PROTECT,
    "Set Viewer Preferences", "Set Preferensi Viewer",
    "Choose the initial page layout and show the title.", "Pilih tata letak awal dan tampilkan judul.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(seg("layout", "Page layout", "Tata letak", listOf(Triple("single", "Single page", "Satu halaman"), Triple("two", "Two pages", "Dua halaman"), Triple("twoRight", "Two pages, right first", "Dua halaman, kanan dulu"), Triple("oneColumn", "Continuous", "Bersambung")), "single")),
    run = { files, o -> listOf(Output("viewer-prefs", setViewerPreferences(files[0].bytes, o.str("layout")))) },
  ),
  Tool(
    "setInitialView", SECTION_PROTECT,
    "Set Initial View", "Set Tampilan Awal",
    "Open the document at a chosen page, fit to width.", "Buka dokumen di halaman tertentu, pas lebar.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(num("page", "Page", "Halaman", "1", "1")),
    run = { files, o -> listOf(Output("initial-view", setInitialView(files[0].bytes, o.str("page").toIntOrNull() ?: 1))) },
  ),
  Tool(
    "setPdfVersion", SECTION_PROTECT,
    "Set PDF Version", "Set Versi PDF",
    "Write a specific PDF version into the file.", "Tulis versi PDF tertentu ke file.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(seg("version", "Version", "Versi", listOf(Triple("1.4", "1.4", "1.4"), Triple("1.6", "1.6", "1.6"), Triple("1.7", "1.7", "1.7"), Triple("2.0", "2.0", "2.0")), "1.7")),
    run = { files, o -> listOf(Output("versioned", setPdfVersion(files[0].bytes, o.str("version")))) },
  ),
  Tool(
    "removeThumbnails", SECTION_PROTECT,
    "Remove Thumbnails", "Hapus Thumbnail",
    "Drop stored page thumbnails to shrink the file.", "Buang thumbnail halaman tersimpan untuk memperkecil file.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("no-thumbs", removeThumbnails(files[0].bytes))) },
  ),
  Tool(
    "optimizeForWeb", SECTION_PROTECT,
    "Optimize for Sharing", "Optimalkan untuk Dibagikan",
    "Remove thumbnails and metadata for a smaller file.", "Hapus thumbnail dan metadata agar file lebih kecil.",
    "Optimize", "Optimalkan", "Optimizing", "Mengoptimalkan", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("optimized", optimizeForWeb(files[0].bytes))) },
  ),
  Tool(
    "setMediaBox", SECTION_ARRANGE,
    "Set Media Box", "Set Media Box",
    "Set the physical page size of every page.", "Set ukuran fisik setiap halaman.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(num("width", "Width (pt)", "Lebar (pt)", "595", "595"), num("height", "Height (pt)", "Tinggi (pt)", "842", "842")),
    run = { files, o -> listOf(Output("media-box", setMediaBox(files[0].bytes, o.str("width").toIntOrNull() ?: 595, o.str("height").toIntOrNull() ?: 842))) },
  ),
  Tool(
    "setCropBox", SECTION_ARRANGE,
    "Set Crop Box", "Set Crop Box",
    "Set the visible area without scaling content.", "Set area terlihat tanpa mengubah skala konten.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(num("width", "Width (pt)", "Lebar (pt)", "595", "595"), num("height", "Height (pt)", "Tinggi (pt)", "842", "842")),
    run = { files, o -> listOf(Output("crop-box", setCropBox(files[0].bytes, o.str("width").toIntOrNull() ?: 595, o.str("height").toIntOrNull() ?: 842))) },
  ),
  Tool(
    "addBleedMarks", SECTION_ARRANGE,
    "Add Bleed and Marks", "Tambah Bleed dan Tanda",
    "Grow the page by a bleed and draw corner marks.", "Perbesar halaman dengan bleed dan gambar tanda sudut.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(num("bleed", "Bleed (pt)", "Bleed (pt)", "9", "9")),
    run = { files, o -> listOf(Output("bleed", addBleedMarks(files[0].bytes, o.str("bleed").toIntOrNull() ?: 9))) },
  ),
  Tool(
    "mirrorMargins", SECTION_ARRANGE,
    "Mirror Margins", "Margin Cermin",
    "Add a binding margin that alternates left and right.", "Tambah margin jilid bergantian kiri dan kanan.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(num("margin", "Margin (pt)", "Margin (pt)", "18", "18")),
    run = { files, o -> listOf(Output("mirrored", mirrorMargins(files[0].bytes, o.str("margin").toIntOrNull() ?: 18))) },
  ),
  Tool(
    "pageRatioReport", SECTION_ARRANGE,
    "Page Ratio Report", "Laporan Rasio Halaman",
    "List page dimensions and flag unusual ratios.", "Cantumkan ukuran halaman dan tandai rasio tidak lazim.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("ratios", pageRatioReport(files[0].bytes))) },
  ),
  Tool(
    "addBookmarksFromSearch", SECTION_COMBINE,
    "Bookmarks from Search", "Bookmark dari Pencarian",
    "Bookmark every page that contains a phrase.", "Bookmark setiap halaman yang mengandung frasa.",
    "Create", "Buat", "Creating", "Membuat", Input.Pdf,
    opts = listOf(text("phrase", "Phrase", "Frasa", "", "Text to find")),
    run = { files, o -> listOf(Output("bookmarked", addBookmarksFromSearch(files[0].bytes, o.str("phrase"), ToolContext.cacheDir))) },
  ),
  Tool(
    "removeAllBookmarks", SECTION_COMBINE,
    "Remove All Bookmarks", "Hapus Semua Bookmark",
    "Delete the whole outline.", "Hapus seluruh outline.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("no-bookmarks", removeAllBookmarks(files[0].bytes))) },
  ),
  Tool(
    "exportBookmarksJson", SECTION_COMBINE,
    "Bookmarks to JSON", "Bookmark ke JSON",
    "Export the outline as JSON.", "Ekspor outline sebagai JSON.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("bookmarks", exportBookmarksJson(files[0].bytes), ext = "json")) },
  ),
  Tool(
    "importBookmarksJson", SECTION_COMBINE,
    "Bookmarks from JSON", "Bookmark dari JSON",
    "Set the outline from a JSON array.", "Pasang outline dari array JSON.",
    "Import", "Impor", "Importing", "Mengimpor", Input.Pdf,
    opts = listOf(text("json", "JSON", "JSON", "[{\"title\":\"Intro\",\"page\":1}]", "[]")),
    run = { files, o -> listOf(Output("bookmarked", importBookmarksJson(files[0].bytes, o.str("json")))) },
  ),
  Tool(
    "csvToTablePdf", SECTION_NEW,
    "CSV to Table PDF", "CSV ke Tabel PDF",
    "Render CSV rows as an aligned text table.", "Render baris CSV sebagai tabel teks sejajar.",
    "Build", "Buat", "Building", "Membuat", Input.None,
    opts = listOf(text("csv", "CSV", "CSV", "a,b\n1,2", "a,b"), seg("size", "Page size", "Ukuran halaman", listOf(Triple("A4", "A4", "A4"), Triple("Letter", "Letter", "Letter")), "A4")),
    run = { _, o -> listOf(Output("table", csvToTablePdf(o.str("csv"), o.str("size")))) },
  ),
  Tool(
    "jsonToPdf", SECTION_NEW,
    "JSON to PDF", "JSON ke PDF",
    "Pretty print JSON into a PDF.", "Cetak JSON rapi ke PDF.",
    "Build", "Buat", "Building", "Membuat", Input.None,
    opts = listOf(text("json", "JSON", "JSON", "{\"a\":1}", "{}"), seg("size", "Page size", "Ukuran halaman", listOf(Triple("A4", "A4", "A4"), Triple("Letter", "Letter", "Letter")), "A4")),
    run = { _, o -> listOf(Output("json", jsonToPdf(o.str("json"), o.str("size")))) },
  ),
  Tool(
    "markdownToPdf", SECTION_NEW,
    "Markdown to PDF", "Markdown ke PDF",
    "Turn simple Markdown into a clean PDF.", "Ubah Markdown sederhana menjadi PDF rapi.",
    "Build", "Buat", "Building", "Membuat", Input.None,
    opts = listOf(text("markdown", "Markdown", "Markdown", "# Title", "# Title"), seg("size", "Page size", "Ukuran halaman", listOf(Triple("A4", "A4", "A4"), Triple("Letter", "Letter", "Letter")), "A4")),
    run = { _, o -> listOf(Output("markdown", markdownToPdf(o.str("markdown"), o.str("size")))) },
  ),
  Tool(
    "wordFrequencyReport", SECTION_NEW,
    "Word Frequency", "Frekuensi Kata",
    "The 50 most common words in the text.", "50 kata paling sering di teks.",
    "Count", "Hitung", "Counting", "Menghitung", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("word-frequency", wordFrequencyReport(files[0].bytes))) },
  ),
  Tool(
    "pageChecksumReport", SECTION_NEW,
    "Page Checksums", "Checksum Halaman",
    "SHA-256 of each page's text layer.", "SHA-256 lapisan teks tiap halaman.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("page-checksums", pageChecksumReport(files[0].bytes))) },
  ),
  Tool(
    "fontEmbedReport", SECTION_NEW,
    "Font Embed Report", "Laporan Font Tertanam",
    "Which fonts are embedded and which are not.", "Font mana yang tertanam dan mana yang tidak.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("fonts", fontEmbedReport(files[0].bytes))) },
  ),

  // v5.0.0 expansion. All tools below are on-device and reuse the shared engine.
  Tool(
    "pageLabelSequence", SECTION_NEW,
    "Page Label Sequence", "Urutan Label Halaman",
    "List the page labels for a numbering style.", "Cantumkan urutan label halaman untuk suatu gaya penomoran.",
    "Build", "Buat", "Building", "Membuat", Input.Pdf, noPreview = true,
    opts = listOf(seg("style", "Style", "Gaya", listOf(Triple("decimal", "1, 2, 3", "1, 2, 3"), Triple("roman", "i, ii, iii", "i, ii, iii"), Triple("letters", "a, b, c", "a, b, c")), "decimal")),
    run = { files, o -> listOf(Output("labels", pageLabelSequence(files[0].bytes, o.str("style")))) },
  ),
  Tool(
    "pdfVersionReport", SECTION_NEW,
    "PDF Version Report", "Laporan Versi PDF",
    "Report PDF version, encryption and file size.", "Laporkan versi PDF, enkripsi, dan ukuran file.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("version", pdfVersionReport(files[0].bytes))) },
  ),
  Tool(
    "pageRotationReport", SECTION_NEW,
    "Page Rotation Report", "Laporan Rotasi Halaman",
    "List pages whose rotation is not zero.", "Cantumkan halaman dengan rotasi bukan nol.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("rotation", pageRotationReport(files[0].bytes))) },
  ),
  Tool(
    "attachmentSizeReport", SECTION_NEW,
    "Attachment Sizes", "Ukuran Lampiran",
    "List embedded attachments with exact byte counts.", "Cantumkan lampiran beserta jumlah byte pastinya.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("attachment-sizes", attachmentSizeReport(files[0].bytes))) },
  ),
  Tool(
    "removeAnnotationsByAuthor", SECTION_NEW,
    "Remove Notes by Author", "Hapus Catatan per Penulis",
    "Remove annotations written by a chosen author.", "Hapus anotasi dari penulis tertentu.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf,
    opts = listOf(text("author", "Author", "Penulis", "", "Author name")),
    run = { files, o -> listOf(Output("cleaned", removeAnnotationsByAuthor(files[0].bytes, o.str("author")))) },
  ),
  Tool(
    "changeAnnotationColor", SECTION_NEW,
    "Change Note Color", "Ubah Warna Catatan",
    "Recolor all annotations with a hex color.", "Ubah warna semua anotasi dengan warna heksadesimal.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(text("color", "Hex color", "Warna heksa", "FF0000", "RRGGBB")),
    run = { files, o -> listOf(Output("recolored", changeAnnotationColor(files[0].bytes, o.str("color")))) },
  ),
  Tool(
    "removeLinksByDomain", SECTION_NEW,
    "Remove Links by Domain", "Hapus Tautan per Domain",
    "Remove links pointing at a chosen domain.", "Hapus tautan yang mengarah ke domain tertentu.",
    "Remove", "Hapus", "Removing", "Menghapus", Input.Pdf,
    opts = listOf(text("domain", "Domain", "Domain", "", "example.com")),
    run = { files, o -> listOf(Output("unlinked", removeLinksByDomain(files[0].bytes, o.str("domain")))) },
  ),
  Tool(
    "sanitizeLinks", SECTION_NEW,
    "Upgrade Links to HTTPS", "Tautan ke HTTPS",
    "Change insecure http links to https.", "Ubah tautan http yang tidak aman menjadi https.",
    "Upgrade", "Perbarui", "Upgrading", "Memperbarui", Input.Pdf,
    run = { files, _ -> listOf(Output("secure", sanitizeLinks(files[0].bytes))) },
  ),
  Tool(
    "addLinkPrefix", SECTION_NEW,
    "Add Link Prefix", "Tambah Awalan Tautan",
    "Prepend a prefix to every web link.", "Tambahkan awalan ke setiap tautan web.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(text("prefix", "Prefix", "Awalan", "", "https://redirect?to=")),
    run = { files, o -> listOf(Output("prefixed", addLinkPrefix(files[0].bytes, o.str("prefix")))) },
  ),
  Tool(
    "pdfToXml", SECTION_NEW,
    "PDF to XML", "PDF ke XML",
    "Export text as a simple XML document.", "Ekspor teks sebagai dokumen XML sederhana.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("document", pdfToXml(files[0].baseName, files[0].bytes), ext = "xml")) },
  ),
  Tool(
    "pdfToJson", SECTION_NEW,
    "PDF to JSON", "PDF ke JSON",
    "Export text lines and title as JSON.", "Ekspor baris teks dan judul sebagai JSON.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("document", pdfToJson(files[0].baseName, files[0].bytes), ext = "json")) },
  ),
  Tool(
    "pdfToCsvLines", SECTION_NEW,
    "PDF to CSV Lines", "PDF ke Baris CSV",
    "Put every non-empty text line in a CSV row.", "Masukkan setiap baris teks ke satu baris CSV.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("lines", pdfToCsvLines(files[0].baseName, files[0].bytes), ext = "csv")) },
  ),
  Tool(
    "exportBookmarksCsv", SECTION_NEW,
    "Bookmarks to CSV", "Bookmark ke CSV",
    "Export the outline as a CSV file.", "Ekspor daftar bookmark sebagai CSV.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("bookmarks", exportBookmarksCsv(files[0].bytes), ext = "csv")) },
  ),
  Tool(
    "exportReadingPlan", SECTION_NEW,
    "Reading Plan", "Rencana Baca",
    "Split pages into a daily reading plan.", "Bagi halaman menjadi rencana baca harian.",
    "Build", "Buat", "Building", "Membuat", Input.Pdf, noPreview = true,
    opts = listOf(num("days", "Days", "Hari", "7", "7")),
    run = { files, o -> listOf(Output("reading-plan", exportReadingPlan(files[0].bytes, o.str("days").toIntOrNull() ?: 7))) },
  ),
  Tool(
    "textStatsByPage", SECTION_NEW,
    "Text Stats Per Page", "Statistik Teks per Halaman",
    "Report word and character counts for each page.", "Laporkan jumlah kata dan karakter tiap halaman.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("text-stats", textStatsByPage(files[0].bytes))) },
  ),
  Tool(
    "trimWhitespaceText", SECTION_NEW,
    "Trim Text", "Rapikan Teks",
    "Remove leading spaces and blank lines.", "Hapus spasi awal dan baris kosong.",
    "Trim", "Rapikan", "Trimming", "Merapikan", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("trimmed", trimWhitespaceText(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "replaceTextRegex", SECTION_NEW,
    "Replace Pattern", "Ganti Pola",
    "Replace text using a regular expression.", "Ganti teks memakai ekspresi reguler.",
    "Replace", "Ganti", "Replacing", "Mengganti", Input.Pdf, noPreview = true,
    opts = listOf(text("pattern", "Pattern", "Pola", "", "INV-[0-9]+"), text("replacement", "Replacement", "Pengganti", "", "INV-XXX")),
    run = { files, o -> listOf(Output("replaced", replaceTextRegex(files[0].bytes, o.str("pattern"), o.str("replacement")))) },
  ),
  Tool(
    "imageDpiReport", SECTION_NEW,
    "Image DPI Report", "Laporan DPI Gambar",
    "Report image resources and page dimensions.", "Laporkan sumber gambar dan ukuran halaman.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("dpi", imageReport(files[0].bytes, ToolContext.cacheDir, "dpi"))) },
  ),
  Tool(
    "imageSizeReport", SECTION_NEW,
    "Image Count Report", "Laporan Jumlah Gambar",
    "Count image resources on every page.", "Hitung sumber gambar di setiap halaman.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("images", imageReport(files[0].bytes, ToolContext.cacheDir, "count"))) },
  ),
  Tool(
    "pdfSizeReport", SECTION_NEW,
    "File Size Report", "Laporan Ukuran File",
    "Report file size, text size and page count.", "Laporkan ukuran file, ukuran teks, dan jumlah halaman.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("size", pdfSizeReport(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "contactSheetAsPdf", SECTION_NEW,
    "Contact Sheet PDF", "PDF Lembar Kontak",
    "Build a thumbnail contact sheet as a PDF page.", "Buat lembar kontak thumbnail sebagai halaman PDF.",
    "Build", "Buat", "Building", "Membuat", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("contact-sheet", contactSheetAsPdf(files[0].bytes, ToolContext.cacheDir))) },
  ),
  Tool(
    "pdfToSpeechText", SECTION_NEW,
    "Speech Script", "Naskah Bacaan",
    "Prepare the text layer as a read aloud script.", "Siapkan lapisan teks sebagai naskah bacaan.",
    "Build", "Buat", "Building", "Membuat", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("speech", pdfToSpeechText(files[0].baseName, files[0].bytes))) },
  ),
  Tool(
    "splitByFileNamePattern", SECTION_NEW,
    "Filter Files by Name", "Filter File berdasarkan Nama",
    "Keep files whose names match a pattern.", "Simpan file yang namanya cocok dengan pola.",
    "Filter", "Filter", "Filtering", "Memfilter", Input.Any, min = 2, noPreview = true,
    opts = listOf(text("pattern", "Pattern", "Pola", "^scan", "^scan")),
    run = { files, o -> splitByFileNamePattern(files, o.str("pattern")) },
  ),
  Tool(
    "mergeFromCsvOrder", SECTION_NEW,
    "Merge in CSV Order", "Gabung sesuai CSV",
    "Merge picked PDFs in the order listed in a CSV.", "Gabung PDF sesuai urutan dalam CSV.",
    "Merge", "Gabung", "Merging", "Menggabungkan", Input.Pdfs, min = 2,
    opts = listOf(text("order", "File names", "Nama file", "a.pdf\nb.pdf", "One name per line")),
    run = { files, o -> listOf(Output("ordered", mergeFromCsvOrder(files, o.str("order")))) },
  ),
  Tool(
    "addBookmarksFromCsv", SECTION_NEW,
    "Bookmarks from CSV", "Bookmark dari CSV",
    "Add bookmarks from page and title lines.", "Tambah bookmark dari baris halaman dan judul.",
    "Add", "Tambah", "Adding", "Menambah", Input.Pdf,
    opts = listOf(text("list", "Bookmarks", "Bookmark", "1, Introduction", "1, Introduction")),
    run = { files, o -> listOf(Output("bookmarked", addBookmarksFromCsv(files[0].bytes, o.str("list")))) },
  ),
  Tool(
    "fontReport", SECTION_NEW,
    "Font Report", "Laporan Font",
    "List font resources used in the document.", "Cantumkan sumber font yang dipakai dokumen.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("fonts", fontReport(files[0].bytes))) },
  ),
  Tool(
    "addFooterDate", SECTION_NEW,
    "Date Footer", "Footer Tanggal",
    "Add today's date to the footer of every page.", "Tambahkan tanggal hari ini di footer setiap halaman.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    run = { files, _ ->
      val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
      listOf(Output("dated", com.nekonaru.pedeef.engine.addHeaderFooter(files[0].bytes, "", date)))
    },
  ),

  // v12.0.0 expansion. Annotations, pages, bookmarks, metadata, images and print.
  Tool(
    "addPageText", SECTION_FILL,
    "Add Text to Page", "Tambah Teks di Halaman",
    "Write text at a position on one page.", "Tulis teks di posisi tertentu pada satu halaman",
    "Add", "Tambah", "Adding", "Menambah", Input.Pdf,
    opts = listOf(num("page", "Page", "Halaman", "1", "1"), text("body", "Text", "Teks", "", "Note text"), num("x", "Horizontal %", "Persen horizontal", "10", "0-100"), num("y", "Vertical %", "Persen vertikal", "10", "0-100"), num("size", "Font size", "Ukuran font", "12", "12")),
    run = { files, o -> listOf(Output("text-box", addPageText(files[0].bytes, o.str("page").toIntOrNull() ?: 1, o.str("body"), o.str("x").toIntOrNull() ?: 10, o.str("y").toIntOrNull() ?: 10, o.str("size").toIntOrNull() ?: 12))) },
  ),
  Tool(
    "addPageImageStamp", SECTION_FILL,
    "Stamp Image on Page", "Cap Gambar di Halaman",
    "Place one image on one chosen page.", "Letakkan satu gambar di satu halaman pilihan.",
    "Stamp", "Cap", "Stamping", "Mencap", Input.Any, min = 2,
    opts = listOf(num("page", "Page", "Halaman", "1", "1"), num("x", "Horizontal %", "Persen horizontal", "10", "0-100"), num("y", "Vertical %", "Persen vertikal", "10", "0-100"), num("size", "Width %", "Lebar %", "30", "30")),
    run = { files, o -> listOf(Output("stamped", addPageImageStamp(files, o.str("page").toIntOrNull() ?: 1, (o.str("x").toFloatOrNull() ?: 10f) / 100f, (o.str("y").toFloatOrNull() ?: 10f) / 100f, (o.str("size").toFloatOrNull() ?: 30f) / 100f))) },
  ),
  Tool(
    "setAnnotationAuthor", SECTION_FILL,
    "Set Annotation Author", "Set Penulis Anotasi",
    "Write one author name into every annotation.", "Tulis satu nama penulis ke semua anotasi.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(text("author", "Author", "Penulis", "", "Your name")),
    run = { files, o -> listOf(Output("authored", setAnnotationAuthor(files[0].bytes, o.str("author")))) },
  ),
  Tool(
    "moveAnnotations", SECTION_FILL,
    "Move Annotations", "Geser Anotasi",
    "Shift every annotation by a fraction of the page.", "Geser semua anotasi sebesar pecahan halaman.",
    "Move", "Geser", "Moving", "Menggeser", Input.Pdf,
    opts = listOf(num("dx", "Horizontal %", "Persen horizontal", "0", "0"), num("dy", "Vertical %", "Persen vertikal", "0", "0")),
    run = { files, o -> listOf(Output("moved", moveAnnotations(files[0].bytes, (o.str("dx").toFloatOrNull() ?: 0f) / 100f, (o.str("dy").toFloatOrNull() ?: 0f) / 100f))) },
  ),
  Tool(
    "accessibilityCheck", SECTION_PROTECT,
    "Accessibility Check", "Cek Aksesibilitas",
    "Report language, tagging, title and image hints.", "Laporkan bahasa, tagging, judul, dan petunjuk gambar.",
    "Check", "Cek", "Checking", "Memeriksa", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("accessibility", accessibilityCheck(files[0].bytes))) },
  ),
  Tool(
    "pageToImage", SECTION_NEW,
    "Page to Image", "Halaman ke Gambar",
    "Render one page as a PNG or JPEG.", "Render satu halaman sebagai PNG atau JPEG.",
    "Render", "Render", "Rendering", "Merender", Input.Pdf, noPreview = true,
    opts = listOf(num("page", "Page", "Halaman", "1", "1"), seg("format", "Format", "Format", listOf(Triple("png", "PNG", "PNG"), Triple("jpg", "JPEG", "JPEG")), "png")),
    run = { files, o ->
      val fmt = o.str("format")
      listOf(Output("page-${o.str("page")}", pageToImage(files[0].bytes, o.str("page").toIntOrNull() ?: 1, fmt, ToolContext.cacheDir), ext = fmt))
    },
  ),
  Tool(
    "rotateToPortrait", SECTION_ARRANGE,
    "Rotate to Portrait", "Putar ke Portrait",
    "Turn landscape pages upright.", "Putar halaman landscape menjadi tegak.",
    "Rotate", "Putar", "Rotating", "Memutar", Input.Pdf,
    run = { files, _ -> listOf(Output("portrait", rotateToPortrait(files[0].bytes))) },
  ),
  Tool(
    "stripHeadersFooters", SECTION_ARRANGE,
    "Remove Headers and Footers", "Hapus Header dan Footer",
    "Detect repeated edge lines and remove them.", "Deteksi baris tepi yang berulang lalu hapus.",
    "Clean", "Bersihkan", "Cleaning", "Membersihkan", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("cleaned", stripHeadersFooters(files[0].bytes))) },
  ),
  Tool(
    "pageColorReport", SECTION_NEW,
    "Colored Pages Report", "Laporan Halaman Berwarna",
    "Find pages that contain color.", "Temukan halaman yang mengandung warna.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("colors", pageColorReport(files[0].bytes, ToolContext.cacheDir))) },
  ),
  Tool(
    "thumbnailZip", SECTION_NEW,
    "Thumbnails ZIP", "ZIP Thumbnail",
    "Every page as a small PNG in one ZIP.", "Setiap halaman sebagai PNG kecil dalam satu ZIP.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("thumbnails", thumbnailZip(files[0].bytes, ToolContext.cacheDir), ext = "zip")) },
  ),
  Tool(
    "mergeWithBookmarks", SECTION_COMBINE,
    "Merge with Bookmarks", "Gabung dengan Bookmark",
    "Merge PDFs and keep each file's outline.", "Gabung PDF dan pertahankan outline tiap file.",
    "Merge", "Gabung", "Merging", "Menggabungkan", Input.Pdfs, min = 1,
    run = { files, _ -> listOf(Output("merged", mergeWithBookmarks(files))) },
  ),
  Tool(
    "extractBookmarkSection", SECTION_COMBINE,
    "Extract Bookmark Section", "Ekstrak Bagian Bookmark",
    "Keep the pages under one bookmark.", "Simpan halaman di bawah satu bookmark.",
    "Extract", "Ekstrak", "Extracting", "Mengekstrak", Input.Pdf,
    opts = listOf(text("title", "Bookmark title", "Judul bookmark", "", "Chapter")),
    run = { files, o -> listOf(Output("section", extractBookmarkSection(files[0].bytes, o.str("title")))) },
  ),
  Tool(
    "bookmarkDepthReport", SECTION_COMBINE,
    "Bookmark Depth Report", "Laporan Kedalaman Bookmark",
    "Count outline items per level.", "Hitung item outline per level.",
    "Report", "Laporan", "Reading", "Membaca", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("depth", bookmarkDepthReport(files[0].bytes))) },
  ),
  Tool(
    "flattenBookmarks", SECTION_COMBINE,
    "Flatten Bookmarks", "Ratakan Bookmark",
    "Turn a nested outline into one level.", "Ubah outline bertingkat menjadi satu level.",
    "Flatten", "Ratakan", "Flattening", "Meratakan", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("flat", flattenBookmarks(files[0].bytes))) },
  ),
  Tool(
    "searchBookmarks", SECTION_COMBINE,
    "Search Bookmarks", "Cari Bookmark",
    "Find outline entries by title.", "Temukan entri outline berdasarkan judul.",
    "Search", "Cari", "Searching", "Mencari", Input.Pdf, noPreview = true,
    opts = listOf(text("query", "Title contains", "Judul mengandung", "", "Chapter")),
    run = { files, o -> listOf(Output("bookmark-hits", searchBookmarks(files[0].bytes, o.str("query")))) },
  ),
  Tool(
    "metadataReportJson", SECTION_PROTECT,
    "Metadata to JSON", "Metadata ke JSON",
    "Export all metadata as JSON.", "Ekspor semua metadata sebagai JSON.",
    "Export", "Ekspor", "Exporting", "Mengekspor", Input.Pdf, noPreview = true,
    run = { files, _ -> listOf(Output("metadata", metadataReportJson(files[0].bytes), ext = "json")) },
  ),
  Tool(
    "metadataFromJson", SECTION_PROTECT,
    "Metadata from JSON", "Metadata dari JSON",
    "Set metadata from a JSON object.", "Set metadata dari objek JSON.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(text("json", "JSON", "JSON", "{\"title\":\"Report\"}", "{}")),
    run = { files, o -> listOf(Output("metadata", metadataFromJson(files[0].bytes, o.str("json")))) },
  ),
  Tool(
    "setTitleFromFilename", SECTION_PROTECT,
    "Title from File Name", "Judul dari Nama File",
    "Use the picked file name as the document title.", "Pakai nama file yang dipilih sebagai judul dokumen.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    run = { files, _ -> listOf(Output("titled", setTitleFromFilename(files[0].bytes, files[0].name))) },
  ),
  Tool(
    "compareMetadata", SECTION_PROTECT,
    "Compare Metadata", "Bandingkan Metadata",
    "Show metadata differences between two PDFs.", "Tampilkan perbedaan metadata dua PDF.",
    "Compare", "Bandingkan", "Comparing", "Membandingkan", Input.Pdfs, min = 2, noPreview = true,
    run = { files, _ -> listOf(Output("metadata-diff", compareMetadata(files[0].name, files[0].bytes, files[1].name, files[1].bytes))) },
  ),
  Tool(
    "setDocumentDate", SECTION_PROTECT,
    "Set Document Date", "Set Tanggal Dokumen",
    "Set the created and modified date.", "Set tanggal dibuat dan diubah.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(text("date", "Date", "Tanggal", "2026-01-01", "yyyy-MM-dd")),
    run = { files, o -> listOf(Output("dated", setDocumentDate(files[0].bytes, o.str("date")))) },
  ),
  Tool(
    "imageGridPdf", SECTION_NEW,
    "Image Grid PDF", "PDF Grid Gambar",
    "Arrange images in a grid on one page.", "Susun gambar dalam grid di satu halaman.",
    "Build", "Buat", "Building", "Membuat", Input.Images,
    opts = listOf(num("columns", "Columns", "Kolom", "3", "3")),
    run = { files, o -> listOf(Output("grid", imageGridPdf(files, o.str("columns").toIntOrNull() ?: 3))) },
  ),
  Tool(
    "imagesToSinglePagePdf", SECTION_NEW,
    "Images on One Page", "Gambar Satu Halaman",
    "Fit many images on a single page.", "Muat banyak gambar dalam satu halaman.",
    "Build", "Buat", "Building", "Membuat", Input.Images,
    run = { files, _ -> listOf(Output("single-page", imagesToSinglePagePdf(files))) },
  ),
  Tool(
    "combineImagesHorizontally", SECTION_NEW,
    "Images Side by Side", "Gambar Berdampingan",
    "Place images in one horizontal row.", "Letakkan gambar dalam satu baris horizontal.",
    "Build", "Buat", "Building", "Membuat", Input.Images,
    run = { files, _ -> listOf(Output("row", combineImagesHorizontally(files))) },
  ),
  Tool(
    "imageToA4", SECTION_NEW,
    "Image to Page", "Gambar ke Halaman",
    "Center one image on an A4 or Letter page.", "Letakkan satu gambar di tengah halaman A4 atau Letter.",
    "Build", "Buat", "Building", "Membuat", Input.Any,
    opts = listOf(seg("size", "Page size", "Ukuran halaman", listOf(Triple("A4", "A4", "A4"), Triple("Letter", "Letter", "Letter")), "A4")),
    run = { files, o -> listOf(Output("page", imageToA4(files, o.str("size")))) },
  ),
  Tool(
    "zipImagesToChapters", SECTION_NEW,
    "ZIP Images to Chapters", "ZIP Gambar ke Bab",
    "Build a PDF from a ZIP and bookmark each folder.", "Buat PDF dari ZIP dan bookmark tiap folder.",
    "Build", "Buat", "Building", "Membuat", Input.Any, noPreview = true,
    run = { files, _ ->
      val archive = files.firstOrNull { it.name.endsWith(".zip", true) } ?: fail("Pick a ZIP file.")
      listOf(Output("chapters", zipImagesToChapters(archive.bytes)))
    },
  ),
  Tool(
    "printPreparation", SECTION_ARRANGE,
    "Print Preparation", "Persiapan Cetak",
    "Impose pages per sheet and add a bleed with marks.", "Susun halaman per lembar dan tambah bleed dengan tanda.",
    "Prepare", "Siapkan", "Preparing", "Menyiapkan", Input.Pdf,
    opts = listOf(seg("perSheet", "Pages per sheet", "Halaman per lembar", listOf(Triple("2", "2", "2"), Triple("4", "4", "4"), Triple("6", "6", "6"), Triple("9", "9", "9")), "4"), num("bleed", "Bleed (pt)", "Bleed (pt)", "9", "9")),
    run = { files, o -> listOf(Output("print-ready", printPreparation(files[0].bytes, o.str("perSheet"), o.str("bleed").toIntOrNull() ?: 9))) },
  ),
  Tool(
    "addRegistrationMarks", SECTION_ARRANGE,
    "Add Registration Marks", "Tambah Tanda Registrasi",
    "Draw corner registration targets for print.", "Gambar target registrasi sudut untuk cetak.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    run = { files, _ -> listOf(Output("marks", addRegistrationMarks(files[0].bytes))) },
  ),
  Tool(
    "setTrimBox", SECTION_ARRANGE,
    "Set Trim Box", "Set Trim Box",
    "Set the trim and art box of every page.", "Set kotak trim dan art setiap halaman.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Pdf,
    opts = listOf(num("width", "Width (pt)", "Lebar (pt)", "595", "595"), num("height", "Height (pt)", "Tinggi (pt)", "842", "842")),
    run = { files, o -> listOf(Output("trim", setTrimBox(files[0].bytes, o.str("width").toIntOrNull() ?: 595, o.str("height").toIntOrNull() ?: 842))) },
  ),
  Tool(
    "cardImposition", SECTION_ARRANGE,
    "Card Imposition", "Imposisi Kartu",
    "Repeat each page as a grid on one sheet.", "Ulangi tiap halaman sebagai grid di satu lembar.",
    "Impose", "Susun", "Imposing", "Menyusun", Input.Pdf,
    opts = listOf(num("columns", "Columns", "Kolom", "3", "3"), num("rows", "Rows", "Baris", "3", "3")),
    run = { files, o -> listOf(Output("cards", cardImposition(files[0].bytes, o.str("columns").toIntOrNull() ?: 3, o.str("rows").toIntOrNull() ?: 3))) },
  ),
  Tool(
    "imageWatermark", SECTION_FILL,
    "Image Watermark", "Watermark Gambar",
    "Faintly place an image on every page.", "Letakkan gambar samar di setiap halaman.",
    "Apply", "Terapkan", "Applying", "Menerapkan", Input.Any, min = 2,
    opts = listOf(num("opacity", "Opacity %", "Opasitas %", "20", "20")),
    run = { files, o -> listOf(Output("watermarked", imageWatermark(files, (o.str("opacity").toFloatOrNull() ?: 20f) / 100f))) },
  ),
)

fun toolById(id: String?) = TOOLS.find { it.id == id }

/** Directories shared with the catalog (set once at app start). */
object ToolContext {
  lateinit var cacheDir: File
  lateinit var filesDir: File
}
