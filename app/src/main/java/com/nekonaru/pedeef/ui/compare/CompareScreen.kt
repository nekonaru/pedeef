package com.nekonaru.pedeef.ui.compare

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.tools.ToolContext
import com.nekonaru.pedeef.ui.kit.PedeefTopBar
import com.nekonaru.pedeef.ui.kit.RenderMath
import com.nekonaru.pedeef.ui.kit.rememberPdfSession
import com.nekonaru.pedeef.ui.kit.rememberSessionPageSizes
import com.nekonaru.pedeef.ui.viewer.PageItem

/**
 * Two documents side by side, page by page in one scrolling list. Because each row holds
 * page N of both files, the columns stay in sync by construction.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(onBack: () -> Unit, nightMode: Boolean = false) {
  val s = LocalPedeefStrings.current
  val density = LocalDensity.current.density
  val first = ComparePayload.firstBytes
  val second = ComparePayload.secondBytes
  val firstName = ComparePayload.firstName
  val secondName = ComparePayload.secondName

  Scaffold(
    topBar = {
      PedeefTopBar(
        title = s.compareSideBySide,
        onBack = onBack,
      )
    },
  ) { padding ->
    if (first == null || second == null) {
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text(s.cannotOpenPdf) }
      return@Scaffold
    }
    var failed by remember { mutableStateOf(false) }
    // Leaving the screen must not keep two documents in memory.
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { ComparePayload.clear() } }
    // Two sessions at once: give each half the usual bitmap budget.
    val context = androidx.compose.ui.platform.LocalContext.current
    val halfCache = remember {
      val am = context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
      com.nekonaru.pedeef.ui.kit.cacheBytesFor(am?.memoryClass ?: 128) / 2
    }
    val sessionA = rememberPdfSession(first, ToolContext.cacheDir, "compareA", onFailure = { failed = true }, cacheBytes = halfCache)
    val sessionB = rememberPdfSession(second, ToolContext.cacheDir, "compareB", onFailure = { failed = true }, cacheBytes = halfCache)
    if (failed) {
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(s.cannotOpenPdf)
          androidx.compose.material3.TextButton(onClick = onBack) { Text(s.back) }
        }
      }
      return@Scaffold
    }
    val sizesA = rememberSessionPageSizes(sessionA)
    val sizesB = rememberSessionPageSizes(sessionB)
    if (sizesA == null || sizesB == null) {
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
      return@Scaffold
    }
    BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
      val half = (maxWidth - 8.dp) / 2
      val targetWidth = RenderMath.targetPageWidth(half.value, 1f, density)
      val pages = maxOf(sizesA.size, sizesB.size)
      Column {
        // Labels first: a side by side view is unreadable without knowing which is which.
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
          Text(firstName, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
          Spacer(Modifier.width(8.dp))
          Text(secondName, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        }
        LazyColumn(Modifier.weight(1f)) {
          items((0 until pages).toList()) { i ->
            Row(Modifier.padding(vertical = 4.dp)) {
              if (i < sizesA.size) {
                PageItem(sessionA, i, sizesA[i], half, 1f, targetWidth, false, nightMode = nightMode)
              } else {
                Spacer(Modifier.width(half))
              }
              Spacer(Modifier.width(8.dp))
              if (i < sizesB.size) {
                PageItem(sessionB, i, sizesB[i], half, 1f, targetWidth, false, nightMode = nightMode)
              }
            }
          }
        }
      }
    }
  }
}
