package com.nekonaru.pedeef.engine

import android.graphics.RectF
import com.tom_roush.pdfbox.text.TextPosition

/**
 * The visual box around a run of glyphs, as `left, top, right, bottom`.
 *
 * `yDirAdj` is the baseline measured from the top of the page, so a box built from it alone
 * sits entirely below the letters. The box has to reach up by roughly the font size and only
 * a little below the baseline, for descenders.
 */
internal fun textBoxEdges(positions: List<TextPosition>): FloatArray? {
  if (positions.isEmpty()) return null
  val left = positions.minOf { it.xDirAdj }
  val right = positions.maxOf { it.xDirAdj + it.widthDirAdj }
  val top = positions.minOf { it.yDirAdj - ascentOf(it) }
  val bottom = positions.maxOf { it.yDirAdj + descentOf(it) }
  return if (right > left && bottom > top) floatArrayOf(left, top, right, bottom) else null
}

/** Same box as an Android rect, for drawing and redaction. */
fun textBox(positions: List<TextPosition>): RectF? =
  textBoxEdges(positions)?.let { RectF(it[0], it[1], it[2], it[3]) }

/**
 * Height above the baseline. `heightDir` follows the CTM (a scaled page or text matrix) but
 * measures about 0.58 em, below the 0.72 em cap height, so it is scaled up; `fontSizeInPt`
 * is a full em but ignores the CTM. Taking the larger of the two is safe for redaction,
 * which must over-cover rather than leave ink visible.
 */
private fun ascentOf(position: TextPosition): Float =
  maxOf(position.fontSizeInPt, position.heightDir * 1.3f).coerceAtLeast(0f)

/** Room below the baseline for descenders, scaled with the ascent. */
private fun descentOf(position: TextPosition): Float = ascentOf(position) * 0.3f
