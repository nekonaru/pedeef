package com.nekonaru.pedeef.ui.tool

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.engine.PageOrder
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.tools.Opts
import com.nekonaru.pedeef.tools.put
import com.nekonaru.pedeef.tools.str
import com.nekonaru.pedeef.ui.kit.rememberPdfSession
import com.nekonaru.pedeef.ui.kit.rememberSessionPageCount
import com.nekonaru.pedeef.ui.kit.rememberSessionPageImage
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.ui.theme.LocalMotionSpec
import com.nekonaru.pedeef.ui.theme.Motion
import java.io.File
import kotlinx.serialization.json.decodeFromJsonElement

@Composable
fun OrganizeEditor(bytes: ByteArray?, opts: Opts, cacheDir: File, onChange: (Opts) -> Unit) {
  val s = LocalPedeefStrings.current
  if (bytes == null) {
    Text(s.pickFiles, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    return
  }
  val session = rememberPdfSession(bytes, cacheDir, "organize")
  val count = rememberSessionPageCount(session) ?: return
  var order by remember(bytes) {
    val saved = opts["order"]?.let { runCatching { kotlinx.serialization.json.Json.decodeFromJsonElement<List<PageOrder>>(it) }.getOrNull() }
    mutableStateOf(saved?.takeIf { it.size == count } ?: (0 until count).map { PageOrder(it) })
  }
  // One selected page at a time: the actions live in a bar, not in every tile.
  var selected by remember(bytes) { mutableStateOf<Int?>(null) }
  val motion = LocalMotionSpec.current
  fun apply(next: List<PageOrder>) {
    order = next
    onChange(opts.put("order", next))
  }
  // The tool requires "order" even when the user never touches the grid, so publish the
  // initial order once instead of failing with "Keep at least one page."
  LaunchedEffect(order, count) {
    // Also republish when the stored order belongs to a different document (wrong size),
    // otherwise the run would use a stale order and truncate or fail.
    val stored = opts["order"]?.let { runCatching { kotlinx.serialization.json.Json.decodeFromJsonElement<List<PageOrder>>(it) }.getOrNull() }
    if (stored?.size != count) onChange(opts.put("order", order))
  }

  val kept = order.count { !it.del }
  val current = selected?.takeIf { it in order.indices }
  Column(verticalArrangement = Arrangement.spacedBy(Dimens.Sm)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(Modifier.weight(1f)) {
        Text("$kept / ${order.size}", style = MaterialTheme.typography.titleMedium)
        Text(
          if (s === com.nekonaru.pedeef.i18n.Id) "Ketuk halaman untuk mengatur." else "Tap a page to arrange it.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      OutlinedButton(onClick = { apply(order.map { it.copy(rot = (it.rot + 90) % 360) }) }, shape = RoundedCornerShape(Dimens.ControlRadius)) { Text(s.rotateAll) }
    }
    // Contextual bar for the selected page: move, rotate, remove or restore.
    AnimatedVisibility(
      visible = current != null,
      enter = expandVertically(tween(motion.medium)) + fadeIn(),
      exit = shrinkVertically(tween(motion.short)) + fadeOut(),
    ) {
      val index = current ?: return@AnimatedVisibility
      val page = order[index]
      Surface(
        shape = RoundedCornerShape(Dimens.ControlRadius),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = Dimens.Md, end = Dimens.Xs)) {
          Text(
            "${s.pageName} ${page.i + 1}",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = { apply(order.swap(index, index - 1)); selected = index - 1 }, enabled = index > 0) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = s.moveUp, modifier = Modifier.size(18.dp))
          }
          IconButton(onClick = { apply(order.swap(index, index + 1)); selected = index + 1 }, enabled = index < order.lastIndex) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = s.moveDown, modifier = Modifier.size(18.dp))
          }
          IconButton(onClick = { apply(order.mapIndexed { i, p -> if (i == index) p.copy(rot = (p.rot + 90) % 360) else p }) }) {
            Icon(Icons.Default.Rotate90DegreesCw, contentDescription = s.rotateAll, modifier = Modifier.size(18.dp))
          }
          IconButton(onClick = { apply(order.mapIndexed { i, p -> if (i == index) p.copy(del = !p.del) else p }) }) {
            Icon(
              if (page.del) Icons.Default.Restore else Icons.Default.Close,
              contentDescription = if (page.del) s.restore else s.delete,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Sm)) {
      OutlinedButton(onClick = { apply((0 until count).map { PageOrder(it) }); selected = null }, shape = RoundedCornerShape(Dimens.ControlRadius)) { Text(s.reset) }
    }
    // The tool screen is a vertical scroll, so the grid needs a bounded height: a lazy grid
    // inside an infinite-height parent throws.
    val rows = (order.size + 2) / 3
    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      horizontalArrangement = Arrangement.spacedBy(Dimens.Sm),
      verticalArrangement = Arrangement.spacedBy(Dimens.Sm),
      modifier = Modifier
        .fillMaxWidth()
        .height((rows * 132).coerceIn(120, 560).dp)
        .padding(bottom = 4.dp),
    ) {
      itemsIndexed(order, key = { _, page -> page.i }) { index, page ->
        val isSelected = index == current
        val image = rememberSessionPageImage(session, page.i, 120)
        val container by animateColorAsState(
          if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
          label = "tileColor",
        )
        val tileAlpha by animateFloatAsState(if (page.del) 0.38f else 1f, label = "tileAlpha")
        Surface(
          onClick = { selected = if (isSelected) null else index },
          shape = RoundedCornerShape(Dimens.CardRadiusSm),
          color = container,
          border = BorderStroke(
            if (isSelected) 1.5.dp else 1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
          ),
          modifier = Modifier.animateItem(),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(Dimens.Sm).alpha(tileAlpha),
          ) {
            if (image != null) {
              Image(image, contentDescription = "${s.pageName} ${page.i + 1}", contentScale = ContentScale.Fit, modifier = Modifier.size(68.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
              Text(
                "${page.i + 1}",
                style = MaterialTheme.typography.labelLarge,
                textDecoration = if (page.del) TextDecoration.LineThrough else TextDecoration.None,
              )
              if (page.rot != 0) {
                Icon(
                  Icons.Default.Rotate90DegreesCw,
                  contentDescription = null,
                  modifier = Modifier.padding(start = 4.dp).size(12.dp),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun List<PageOrder>.swap(a: Int, b: Int): List<PageOrder> {
  if (a < 0 || b < 0 || a >= size || b >= size) return this
  return toMutableList().apply { val t = this[a]; this[a] = this[b]; this[b] = t }
}
