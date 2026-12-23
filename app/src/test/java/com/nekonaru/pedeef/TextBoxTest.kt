package com.nekonaru.pedeef

import com.nekonaru.pedeef.engine.textBoxEdges
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import org.junit.Assert.assertTrue
import org.junit.Test

/** The redaction and highlight boxes must cover the glyphs, not the space below the baseline. */
class TextBoxTest {
  private class Collect : PDFTextStripper() {
    val positions = ArrayList<TextPosition>()
    init { sortByPosition = true }
    override fun writeString(text: String?, textPositions: MutableList<TextPosition>?) {
      positions.addAll(textPositions.orEmpty())
    }
  }

  @Test
  fun boxCoversTheGlyphsAroundTheBaseline() {
    PDDocument().use { doc ->
      val page = PDPage(PDRectangle(612f, 792f))
      doc.addPage(page)
      val baseline = 700f
      PDPageContentStream(doc, page).use { cs ->
        cs.beginText()
        cs.setFont(PDType1Font.HELVETICA, 24f)
        cs.newLineAtOffset(100f, baseline)
        cs.showText("Hello")
        cs.endText()
      }
      val collect = Collect()
      collect.getText(doc)
      assertTrue(collect.positions.isNotEmpty())
      // Pure floats: android.graphics.RectF is a stub in JVM tests.
      val edges = textBoxEdges(collect.positions)!!
      val left = edges[0]
      val top = edges[1]
      val right = edges[2]
      val bottom = edges[3]
      val baselineFromTop = 792f - baseline
      // With top = yDirAdj the box started at the baseline and most of each letter showed.
      // Pins nearly the whole font size, not just half of it.
      assertTrue("top $top must be above the baseline $baselineFromTop", top <= baselineFromTop - 20f)
      assertTrue("bottom $bottom must be below the baseline $baselineFromTop", bottom > baselineFromTop)
      assertTrue("width ${right - left} should cover the run", right - left > 10f)
      assertTrue("left $left should start at the text", left >= 99f && left <= 101f)
    }
  }

  @Test
  fun boxFollowsTheContentTransform() {
    PDDocument().use { doc ->
      val page = PDPage(PDRectangle(612f, 792f))
      doc.addPage(page)
      val baseline = 300f
      val scale = 2f
      PDPageContentStream(doc, page).use { cs ->
        // A 12 pt font drawn at double scale is 24 units tall on the page.
        cs.saveGraphicsState()
        cs.transform(com.tom_roush.pdfbox.util.Matrix.getScaleInstance(scale, scale))
        cs.beginText()
        cs.setFont(PDType1Font.HELVETICA, 12f)
        cs.newLineAtOffset(100f, baseline)
        cs.showText("Hello")
        cs.endText()
        cs.restoreGraphicsState()
      }
      val collect = Collect()
      collect.getText(doc)
      val edges = textBoxEdges(collect.positions)!!
      val top = edges[1]
      val baselineFromTop = 792f - baseline * scale
      // font size alone would only reach 12 above the baseline; the transform needs ~24.
      assertTrue("top $top must be at least 17 above the baseline $baselineFromTop", top <= baselineFromTop - 17f)
    }
  }
}
