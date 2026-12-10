package com.nekonaru.pedeef

import com.nekonaru.pedeef.engine.Named
import com.nekonaru.pedeef.engine.accessibilityCheck
import com.nekonaru.pedeef.engine.addBookmarks
import com.nekonaru.pedeef.engine.addHeaderFooter
import com.nekonaru.pedeef.engine.addPageText
import com.nekonaru.pedeef.engine.addRegistrationMarks
import com.nekonaru.pedeef.engine.blankPdf
import com.nekonaru.pedeef.engine.bookmarkDepthReport
import com.nekonaru.pedeef.engine.cardImposition
import com.nekonaru.pedeef.engine.compareMetadata
import com.nekonaru.pedeef.engine.exportBookmarksJson
import com.nekonaru.pedeef.engine.extractBookmarkSection
import com.nekonaru.pedeef.engine.flattenBookmarks
import com.nekonaru.pedeef.engine.importBookmarksJson
import com.nekonaru.pedeef.engine.importNotes
import com.nekonaru.pedeef.engine.mergeWithBookmarks
import com.nekonaru.pedeef.engine.metadataFromJson
import com.nekonaru.pedeef.engine.metadataReportJson
import com.nekonaru.pedeef.engine.printPreparation
import com.nekonaru.pedeef.engine.removeAllBookmarks
import com.nekonaru.pedeef.engine.rotateToPortrait
import com.nekonaru.pedeef.engine.searchBookmarks
import com.nekonaru.pedeef.engine.setAnnotationAuthor
import com.nekonaru.pedeef.engine.setDocumentDate
import com.nekonaru.pedeef.engine.setDocumentLanguage
import com.nekonaru.pedeef.engine.setMediaBox
import com.nekonaru.pedeef.engine.setTitleFromFilename
import com.nekonaru.pedeef.engine.setTrimBox
import com.nekonaru.pedeef.engine.textToPdf
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.pdmodel.PDDocument
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolsV12SmokeTest {
  private fun three(): ByteArray = blankPdf(3, "A4")

  @Test
  fun textAndMarksStayOnThePage() {
    PDDocument.load(addPageText(three(), 2, "Hello", 10, 10, 12)).use { assertEquals(3, it.numberOfPages) }
    PDDocument.load(addRegistrationMarks(three())).use { assertTrue(it.getPage(0).mediaBox.width > 595f) }
    PDDocument.load(setTrimBox(three(), 300, 400)).use { assertEquals(300f, it.getPage(0).trimBox.width) }
    PDDocument.load(cardImposition(three(), 3, 2)).use { assertEquals(3, it.numberOfPages) }
    PDDocument.load(printPreparation(three(), "4", 9)).use { assertTrue(it.numberOfPages >= 1) }
  }

  @Test
  fun annotationAuthorIsWritten() {
    val noted = importNotes(three(), "1, Review this")
    val authored = setAnnotationAuthor(noted, "Ada")
    PDDocument.load(authored).use { doc ->
      val t = doc.getPage(0).annotations.first().cosObject.getString(COSName.T)
      assertEquals("Ada", t)
    }
  }

  @Test
  fun portraitRotationTurnsLandscapePages() {
    val mixed = com.tom_roush.pdfbox.pdmodel.PDDocument().use { doc ->
      doc.addPage(com.tom_roush.pdfbox.pdmodel.PDPage(com.tom_roush.pdfbox.pdmodel.common.PDRectangle(500f, 300f)))
      java.io.ByteArrayOutputStream().use { doc.save(it); it.toByteArray() }
    }
    PDDocument.load(rotateToPortrait(mixed)).use {
      val page = it.getPage(0)
      val cb = page.cropBox
      val turned = page.rotation % 180 != 0
      val shownW = if (turned) cb.height else cb.width
      val shownH = if (turned) cb.width else cb.height
      assertTrue(shownH > shownW)
    }
  }

  @Test
  fun metadataRoundTrip() {
    val json = String(metadataReportJson(three()), Charsets.UTF_8)
    assertTrue(json.contains("\"title\""))
    val updated = metadataFromJson(three(), """{"title":"Report","author":"Ada"}""")
    val again = String(metadataReportJson(updated), Charsets.UTF_8)
    assertTrue(again.contains("Report"))
    assertTrue(again.contains("Ada"))
    PDDocument.load(setTitleFromFilename(three(), "annual.pdf")).use {
      assertEquals("annual", it.documentInformation.title)
    }
    PDDocument.load(setDocumentDate(three(), "2026-01-02")).use {
      assertTrue(it.documentInformation.creationDate.timeInMillis > 0)
    }
    val diff = PDDocument.load(compareMetadata("a", updated, "b", three())).use { com.tom_roush.pdfbox.text.PDFTextStripper().getText(it) }
    assertTrue(diff.contains("title"))
  }

  @Test
  fun languageTagIsWritten() {
    PDDocument.load(setDocumentLanguage(three(), "id")).use {
      assertEquals("id", it.documentCatalog.cosObject.getString(COSName.LANG))
    }
  }

  @Test
  fun bookmarkToolsWorkTogether() {
    val bookmarked = addBookmarks(three(), "1=Intro\n2=Body\n3=End")
    val merged = mergeWithBookmarks(listOf(Named("a.pdf", bookmarked), Named("b.pdf", three())))
    PDDocument.load(merged).use { assertEquals(6, it.numberOfPages) }
    val section = extractBookmarkSection(merged, "Body")
    PDDocument.load(section).use { assertEquals(1, it.numberOfPages) }
    val json = String(exportBookmarksJson(merged), Charsets.UTF_8)
    assertTrue(json.contains("Intro"))
    val depth = PDDocument.load(bookmarkDepthReport(merged)).use { com.tom_roush.pdfbox.text.PDFTextStripper().getText(it) }
    assertTrue(depth.contains("Level 1"))
    val hits = PDDocument.load(searchBookmarks(merged, "Intro")).use { com.tom_roush.pdfbox.text.PDFTextStripper().getText(it) }
    assertTrue(hits.contains("Intro"))
    PDDocument.load(flattenBookmarks(merged)).use { }
    PDDocument.load(removeAllBookmarks(merged)).use { }
    PDDocument.load(importBookmarksJson(three(), """[{"title":"X","page":1}]""")).use { }
  }

  @Test
  fun accessibilityReportRuns() {
    val text = PDDocument.load(accessibilityCheck(three())).use { com.tom_roush.pdfbox.text.PDFTextStripper().getText(it) }
    assertTrue(text.contains("Language"))
  }

  @Test
  fun headerRemovalFindsRepeatedLines() {
    // Repeated on every page, so the detector can see it is a header.
    val withHeader = addHeaderFooter(three(), "CONFIDENTIAL", "")
    val cleaned = com.nekonaru.pedeef.engine.stripHeadersFooters(withHeader)
    val text = PDDocument.load(cleaned).use { com.tom_roush.pdfbox.text.PDFTextStripper().getText(it) }
    assertTrue(!text.contains("CONFIDENTIAL"))
  }

  @Test
  fun mediaBoxChangeApplies() {
    PDDocument.load(setMediaBox(three(), 400, 500)).use {
      assertEquals(400f, it.getPage(2).mediaBox.width)
    }
  }
}
