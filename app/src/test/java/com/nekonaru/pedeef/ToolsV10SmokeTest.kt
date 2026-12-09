package com.nekonaru.pedeef

import com.nekonaru.pedeef.engine.addBleedMarks
import com.nekonaru.pedeef.engine.addBookmarksFromSearch
import com.nekonaru.pedeef.engine.blankPdf
import com.nekonaru.pedeef.engine.csvToTablePdf
import com.nekonaru.pedeef.engine.exportAnnotations
import com.nekonaru.pedeef.engine.exportBookmarksJson
import com.nekonaru.pedeef.engine.fillFormFromJson
import com.nekonaru.pedeef.engine.formFieldReport
import com.nekonaru.pedeef.engine.importBookmarksJson
import com.nekonaru.pedeef.engine.importNotes
import com.nekonaru.pedeef.engine.jsonToPdf
import com.nekonaru.pedeef.engine.markdownToPdf
import com.nekonaru.pedeef.engine.mirrorMargins
import com.nekonaru.pedeef.engine.pageChecksumReport
import com.nekonaru.pedeef.engine.removeAllBookmarks
import com.nekonaru.pedeef.engine.setDocumentLanguage
import com.nekonaru.pedeef.engine.setMediaBox
import com.nekonaru.pedeef.engine.setPdfVersion
import com.nekonaru.pedeef.engine.textToPdf
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDAcroForm
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDTextField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File

/** The v10 tools that can run on the JVM without a renderer. */
class ToolsV10SmokeTest {
  private fun threePages(): ByteArray = blankPdf(3, "A4")

  private fun withTextField(): ByteArray {
    PDDocument().use { doc ->
      val page = com.tom_roush.pdfbox.pdmodel.PDPage(com.tom_roush.pdfbox.pdmodel.common.PDRectangle(300f, 400f))
      doc.addPage(page)
      val acroForm = PDAcroForm(doc).also { doc.documentCatalog.acroForm = it }
      val field = PDTextField(acroForm).apply { partialName = "name" }
      val widget = com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget().apply {
        setPage(page)
        setRectangle(com.tom_roush.pdfbox.pdmodel.common.PDRectangle(50f, 50f, 120f, 20f))
      }
      field.widgets.add(widget)
      page.setAnnotations(listOf(widget))
      acroForm.fields.add(field)
      return ByteArrayOutputStream().use { doc.save(it); it.toByteArray() }
    }
  }

  @Test
  fun formFieldsCanBeListedAndFilled() {
    val source = withTextField()
    val report = PDDocument.load(formFieldReport(source)).use { com.tom_roush.pdfbox.text.PDFTextStripper().getText(it) }
    assertTrue(report.contains("name"))
    val filled = fillFormFromJson(source, """{"name":"Ada"}""")
    PDDocument.load(filled).use { doc ->
      assertEquals("Ada", doc.documentCatalog.acroForm?.getField("name")?.valueAsString)
    }
  }

  @Test
  fun annotationsRoundTrip() {
    val noted = importNotes(threePages(), "2, Check this page")
    val csv = String(exportAnnotations(noted), Charsets.UTF_8)
    assertTrue(csv.contains("Check this page"))
    PDDocument.load(noted).use { assertEquals(3, it.numberOfPages) }
  }

  @Test
  fun bookmarksRoundTripThroughJson() {
    val bookmarked = importBookmarksJson(threePages(), """[{"title":"Intro","page":1},{"title":"Body","page":2}]""")
    val json = String(exportBookmarksJson(bookmarked), Charsets.UTF_8)
    assertTrue(json.contains("Intro"))
    assertTrue(json.contains("\"page\":2"))
    PDDocument.load(removeAllBookmarks(bookmarked)).use { }
  }

  @Test
  fun bookmarksFromSearchFindsText() {
    val doc = textToPdf("alpha\nbeta\nalpha again", "A4", 12)
    PDDocument.load(addBookmarksFromSearch(doc, "alpha", File(System.getProperty("java.io.tmpdir")))).use {
      assertTrue(it.numberOfPages >= 1)
    }
  }

  @Test
  fun conversionsProduceReadablePdfs() {
    listOf(
      csvToTablePdf("a,b\n1,2", "A4"),
      jsonToPdf("""{"a":1}""", "A4"),
      markdownToPdf("# Title\n\nBody", "A4"),
    ).forEach { out ->
      PDDocument.load(out).use { assertTrue(it.numberOfPages >= 1) }
    }
  }

  @Test
  fun structureToolsChangeTheDocument() {
    val source = threePages()
    PDDocument.load(setDocumentLanguage(source, "id")).use {
      assertEquals("id", it.documentCatalog.cosObject.getString(COSName.LANG))
    }
    PDDocument.load(setMediaBox(source, 400, 500)).use {
      assertEquals(400f, it.getPage(0).mediaBox.width)
    }
    PDDocument.load(mirrorMargins(source, 20)).use {
      assertEquals(3, it.numberOfPages)
      // Both pages grow by the margin, but the extra space alternates sides.
      assertTrue(it.getPage(0).mediaBox.width > 595f)
      assertTrue(it.getPage(0).mediaBox.lowerLeftX < it.getPage(1).mediaBox.lowerLeftX)
    }
    PDDocument.load(addBleedMarks(source, 9)).use {
      assertTrue(it.getPage(0).mediaBox.width > 595f)
    }
    val version = String(setPdfVersion(source, "1.4").copyOfRange(0, 8), Charsets.ISO_8859_1)
    assertTrue(version.startsWith("%PDF-1.4"))
  }

  @Test
  fun pageChecksumListsEveryPage() {
    val report = String(pageChecksumReport(threePages()), Charsets.UTF_8)
    assertTrue(report.lines().count { it.trim().isNotEmpty() } >= 3)
  }
}
