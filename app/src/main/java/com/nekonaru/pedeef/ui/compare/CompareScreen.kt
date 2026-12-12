package com.nekonaru.pedeef.ui.compare

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.tools.ToolContext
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
fun CompareScreen(onBack: () -> Unit) {
  val s = LocalPedeefStrings.current
  val density = LocalDensity.current.density
  val first = ComparePayload.firstBytes
  val second = ComparePayload.secondBytes

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(s.compareSideBySide, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = s.back) } },
      )
    },
  ) { padding ->
    if (first == null || second == null) {
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text(s.cannotOpenPdf) }
      return@Scaffold
    }
    val sessionA = rememberPdfSession(first, ToolContext.cacheDir, "compareA")
    val sessionB = rememberPdfSession(second, ToolContext.cacheDir, "compareB")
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
      LazyColumn {
        items((0 until pages).toList()) { i ->
          Row(Modifier.padding(vertical = 4.dp)) {
            if (i < sizesA.size) {
              PageItem(sessionA, i, sizesA[i], half, 1f, targetWidth, false)
            } else {
              Spacer(Modifier.width(half))
            }
            Spacer(Modifier.width(8.dp))
            if (i < sizesB.size) {
              PageItem(sessionB, i, sizesB[i], half, 1f, targetWidth, false)
            }
          }
        }
      }
    }
  }
}
