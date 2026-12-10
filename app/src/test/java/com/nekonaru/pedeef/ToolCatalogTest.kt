package com.nekonaru.pedeef

import com.nekonaru.pedeef.engine.UserError
import com.nekonaru.pedeef.tools.Input
import com.nekonaru.pedeef.tools.TOOLS
import com.nekonaru.pedeef.tools.bool
import com.nekonaru.pedeef.tools.defaults
import com.nekonaru.pedeef.tools.str
import com.nekonaru.pedeef.tools.stepTools
import com.nekonaru.pedeef.tools.toolById
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolCatalogTest {
  @Test
  fun idsAreUnique() {
    val ids = TOOLS.map { it.id }
    assertEquals(ids.size, ids.toSet().size)
  }

  @Test
  fun sectionsAreInRange() {
    for (t in TOOLS) assertTrue("${t.id} section ${t.section}", t.section in 0..6)
  }

  @Test
  fun everyToolIsRunnable() {
    for (t in TOOLS) assertNotNull(t.run)
  }

  @Test
  fun catalogCoversTheOriginalsPlusNew() {
    assertEquals(217, TOOLS.size)
    for (id in listOf("merge", "alternate", "compress", "split", "splitCount", "splitBlanks", "splitText", "splitBookmarks", "splitHalf", "splitSize", "zip", "organize", "rotate", "flip", "nup", "crop", "autoTrim", "fillSign", "watermark", "pageNumbers", "redact", "ocr", "unlock", "password", "metadata", "workflow", "imagesToPdf", "pdfToImages", "extractText", "extractImages", "comparePdf", "reportPdf", "stripMetadata", "lintPdf", "cariDuplikat", "hapusKosong", "reversePages", "keepOddEven", "bookmarks", "textToPdf", "resizePdf", "grayscalePdf", "invertPdf", "flattenPdf", "removeAnnotations", "extractAttachments", "multiSearch", "headerFooter", "archiveCopy", "pageSizeReport", "blankPdf", "imageStamp", "highlightPhrase", "replacePages", "overlayPdf", "booklet", "poster", "insertBlank", "duplicatePages", "borderPages", "batesNumber", "textStamp", "blackWhite", "blankPageReport", "extractComments", "removeEmbedded", "removeJavaScript", "protectDetailed", "unlockPassword", "pdfToLongImage", "imagesToLongImage", "extractTextPages", "checksumManifest", "integrityCheck", "sanitizeAll", "pdfToTextZip", "pdfToTextFile", "pdfToHtml", "pdfToMarkdown", "appendImages", "imagesToPdfFit", "mergePageRanges", "sortPages", "rotateRange", "swapPages", "splitByOrientation", "pagesToZip", "tableOfContents", "exportOutline", "outlineFromText", "addLink", "stickyNote", "dateStamp", "coverPage", "verifySignature", "removeSignatures", "permissionPreset", "verifyChecksum", "duplicateFilesReport", "redactPhrase", "redactRegex", "replaceTextFlat", "highlightRegex", "underlinePhrase", "strikePhrase", "attachmentReport", "extractHyperlinks", "removeHyperlinks", "wordCountReport", "readingTimeReport", "extractEmails", "extractPhones", "redactEmails", "redactPhones", "compareTextPdfs", "splitByTextRegex", "removePagesByPhrase", "keepPagesByPhrase", "removeEmptyAnnotations", "zipToPdf", "exportAttachmentsZip", "pageLabelReport", "textLayerCheck", "addLinksFromCsv", "blankFromPageSizes", "pageContactSheet", "pageSizesCsv", "textUpperCase", "textLowerCase", "pageLabelSequence", "pdfVersionReport", "pageRotationReport", "attachmentSizeReport", "removeAnnotationsByAuthor", "changeAnnotationColor", "removeLinksByDomain", "sanitizeLinks", "addLinkPrefix", "pdfToXml", "pdfToJson", "pdfToCsvLines", "exportBookmarksCsv", "exportReadingPlan", "textStatsByPage", "trimWhitespaceText", "replaceTextRegex", "imageDpiReport", "imageSizeReport", "pdfSizeReport", "contactSheetAsPdf", "pdfToSpeechText", "splitByFileNamePattern", "mergeFromCsvOrder", "addBookmarksFromCsv", "fontReport", "addFooterDate", "formFieldReport", "fillFormFromJson", "flattenForms", "removeFormFields", "exportAnnotations", "importNotes", "flattenAnnotations", "removeAnnotationsByType", "signatureInfo", "flattenSignatures", "setDocumentLanguage", "setViewerPreferences", "setInitialView", "setPdfVersion", "removeThumbnails", "optimizeForWeb", "setMediaBox", "setCropBox", "addBleedMarks", "mirrorMargins", "pageRatioReport", "addBookmarksFromSearch", "removeAllBookmarks", "exportBookmarksJson", "importBookmarksJson", "csvToTablePdf", "jsonToPdf", "markdownToPdf", "wordFrequencyReport", "pageChecksumReport", "fontEmbedReport", "addPageText", "addPageImageStamp", "setAnnotationAuthor", "moveAnnotations", "accessibilityCheck", "pageToImage", "rotateToPortrait", "stripHeadersFooters", "pageColorReport", "thumbnailZip", "mergeWithBookmarks", "extractBookmarkSection", "bookmarkDepthReport", "flattenBookmarks", "searchBookmarks", "metadataReportJson", "metadataFromJson", "setTitleFromFilename", "compareMetadata", "setDocumentDate", "imageGridPdf", "imagesToSinglePagePdf", "combineImagesHorizontally", "imageToA4", "zipImagesToChapters", "printPreparation", "addRegistrationMarks", "setTrimBox", "cardImposition", "imageWatermark", "scan")) {
      // scan is not a catalog tool; the rest must exist
      if (id == "scan") assertNull(toolById(id)) else assertNotNull(toolById(id))
    }
  }

  @Test
  fun stepToolsExcludesCustomEditorsAndNonPdfOutputs() {
    val stepIds = stepTools().map { it.id }.toSet()
    for (excluded in listOf("scan", "workflow", "organize", "redact", "fillSign", "zip", "password", "unlock", "metadata", "pdfToImages", "extractText", "extractImages", "comparePdf", "reportPdf", "lintPdf", "cariDuplikat", "hapusKosong", "textToPdf", "grayscalePdf", "invertPdf", "extractAttachments", "multiSearch", "pageSizeReport", "blankPageReport", "extractComments", "checksumManifest", "integrityCheck", "extractTextPages", "protectDetailed", "unlockPassword", "blankPdf")) {
      assertTrue(excluded, excluded !in stepIds)
    }
  }

  @Test
  fun defaultsProduceSegInitialValue() {
    val d = com.nekonaru.pedeef.tools.defaults(
      listOf(com.nekonaru.pedeef.tools.OptDef.Seg("mode", "Compress by", "Kompres berdasarkan", listOf(Triple("level", "Level", "Level"), Triple("size", "Fit under a size", "Sesuai uk")), "level")),
    )
    assertEquals("level", d.str("mode"))
  }

  @Test
  fun optHelpersReadDefaults() {
    val d = com.nekonaru.pedeef.tools.defaults(listOf(com.nekonaru.pedeef.tools.OptDef.Toggle("flag", "Flag", "Flag", true)))
    assertTrue(d.bool("flag"))
    assertEquals("", d.str("missing"))
    assertEquals(false, d.bool("missing"))
  }

  @Test
  fun userErrorIsShownAsIs() {
    val e = UserError("hello")
    assertEquals("hello", e.message)
  }
}
