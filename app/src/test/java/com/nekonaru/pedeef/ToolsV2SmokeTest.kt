package com.nekonaru.pedeef

import com.nekonaru.pedeef.engine.Named
import com.nekonaru.pedeef.engine.batesNumber
import com.nekonaru.pedeef.engine.borderPages
import com.nekonaru.pedeef.engine.checksumManifest
import com.nekonaru.pedeef.engine.duplicatePages
import com.nekonaru.pedeef.engine.extractComments
import com.nekonaru.pedeef.engine.extractTextByPage
import com.nekonaru.pedeef.engine.insertBlankPages
import com.nekonaru.pedeef.engine.integrityCheck
import com.nekonaru.pedeef.engine.removeEmbeddedFiles
import com.nekonaru.pedeef.engine.removeJavaScript
import com.nekonaru.pedeef.engine.replacePages
import com.nekonaru.pedeef.engine.sanitizeAll
import com.nekonaru.pedeef.engine.stampText
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.text.PDFTextStripper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

private fun threePages(): ByteArray {
  PDDocument().use { doc ->
    repeat(3) { doc.addPage(PDPage(PDRectangle(300f, 400f))) }
    return ByteArrayOutputStream().use { doc.save(it); it.toByteArray() }
  }
}

class ToolsV2SmokeTest {
  @Test
  fun insertBlankAddsPages() {
    PDDocument.load(insertBlankPages(threePages(), 1, 2)).use { assertEquals(5, it.numberOfPages) }
  }

  @Test
  fun duplicatePagesRepeatsSelection() {
    PDDocument.load(duplicatePages(threePages(), "2")).use { assertEquals(4, it.numberOfPages) }
  }

  @Test
  fun replacePagesUsesSecondDocument() {
    PDDocument.load(replacePages(threePages(), threePages(), "2")).use { assertEquals(3, it.numberOfPages) }
  }

  @Test
  fun replacePagesConsumesReplacementInOrder() {
    val replacement = PDDocument().use { doc ->
      doc.addPage(PDPage(PDRectangle(111f, 222f)))
      doc.addPage(PDPage(PDRectangle(333f, 444f)))
      ByteArrayOutputStream().use { doc.save(it); it.toByteArray() }
    }
    // Page 2 is the first selected page, so it must get replacement page 1 (111x222),
    // not page index 1 modulo 2.
    PDDocument.load(replacePages(threePages(), replacement, "2")).use { doc ->
      assertEquals(3, doc.numberOfPages)
      assertEquals(111f, doc.getPage(1).cropBox.width)
      assertEquals(300f, doc.getPage(0).cropBox.width)
    }
  }

  @Test
  fun splitByOrientationUsesDisplayedSize() {
    val mixed = PDDocument().use { doc ->
      doc.addPage(PDPage(PDRectangle(300f, 500f)))
      // Stored portrait, but /Rotate 90 shows it as landscape.
      doc.addPage(PDPage(PDRectangle(300f, 500f)).apply { rotation = 90 })
      ByteArrayOutputStream().use { doc.save(it); it.toByteArray() }
    }
    val parts = com.nekonaru.pedeef.engine.splitByOrientation(mixed)
    val portrait = parts.first { it.name == "portrait" }
    val landscape = parts.first { it.name == "landscape" }
    // The rotated page is shown landscape, so it must not be counted as portrait.
    PDDocument.load(portrait.bytes).use { assertEquals(1, it.numberOfPages) }
    PDDocument.load(landscape.bytes).use { assertEquals(1, it.numberOfPages) }
  }

  @Test
  fun textToPdfSkipsUnsupportedCharacters() {
    val out = com.nekonaru.pedeef.engine.textToPdf("Halo \u4e16\u754c dunai", "A4", 12)
    PDDocument.load(out).use { doc ->
      val text = PDFTextStripper().getText(doc)
      assertTrue(text.contains("Halo"))
      assertTrue(text.contains("dunai"))
    }
  }

  @Test
  fun stampsAndBordersKeepPageCount() {
    PDDocument.load(borderPages(threePages(), 2f)).use { assertEquals(3, it.numberOfPages) }
    PDDocument.load(batesNumber(threePages(), "DOC-", 10)).use { assertEquals(3, it.numberOfPages) }
    PDDocument.load(stampText(threePages(), "OK", 50f, 90f)).use { assertEquals(3, it.numberOfPages) }
  }

  @Test
  fun cleanupToolsKeepPages() {
    PDDocument.load(removeEmbeddedFiles(threePages())).use { assertEquals(3, it.numberOfPages) }
    PDDocument.load(removeJavaScript(threePages())).use { assertEquals(3, it.numberOfPages) }
    PDDocument.load(sanitizeAll(threePages())).use { assertEquals(3, it.numberOfPages) }
  }

  @Test
  fun reportsAreProduced() {
    assertTrue(String(extractComments(threePages()), Charsets.UTF_8).contains("comments"))
    assertTrue(String(extractTextByPage(threePages()), Charsets.UTF_8).contains("Page 1"))
    assertTrue(String(integrityCheck(threePages()), Charsets.UTF_8).contains("All pages readable"))
    val lines = String(checksumManifest(listOf(Named("a.pdf", threePages()))), Charsets.UTF_8).lines()
    assertTrue(lines.any { it.matches(Regex("[0-9a-f]{64}  a.pdf")) })
  }
}
