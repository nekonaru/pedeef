package com.nekonaru.pedeef.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nekonaru.pedeef.i18n.Id
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.kit.Btn
import com.nekonaru.pedeef.ui.theme.Caveat
import kotlinx.coroutines.launch

/** Three short steps: what this is, what it does, and what it does with your files. */
@Composable
fun OnboardingScreen(onDone: () -> Unit, onLanguage: (String) -> Unit, language: String, onTrySample: () -> Unit = {}) {
  val s = LocalPedeefStrings.current
  val indonesian = s === Id
  val pager = rememberPagerState(pageCount = { 3 })
  val pagerScope = androidx.compose.runtime.rememberCoroutineScope()
  // System back goes one page back instead of leaving the app.
  androidx.activity.compose.BackHandler(enabled = pager.currentPage > 0) {
    pagerScope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
  }

  Column(
    Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .padding(28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
      Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        when (page) {
          0 -> {
            Text("Pedeef", fontFamily = Caveat, fontSize = 88.sp, color = MaterialTheme.colorScheme.primary)
            Text(s.onboardingTitle, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Text(
              s.onboardingBody,
              style = MaterialTheme.typography.bodyLarge,
              textAlign = TextAlign.Center,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 8.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 20.dp)) {
              LanguageChip("English", selected = language != "id") { onLanguage("en") }
              LanguageChip("Bahasa Indonesia", selected = language == "id") { onLanguage("id") }
            }
          }
          1 -> {
            StepTitle("1", if (indonesian) "Semua alat di satu tempat" else "Every tool in one place")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 16.dp)) {
              BulletRow(Icons.Default.Description, if (indonesian) "Gabung, pisah, kompres, tandai, lindungi: 217 alat PDF." else "Merge, split, compress, mark up, protect: 217 PDF tools.")
              BulletRow(Icons.Default.Folder, if (indonesian) "File tersimpan rapi di Download/Pedeef." else "Saved files live in Download/Pedeef.")
              BulletRow(Icons.Default.Lock, if (indonesian) "Kunci aplikasi opsional dengan PIN." else "Optional app lock with a PIN.")
            }
            OutlinedButton(onClick = onTrySample, modifier = Modifier.padding(top = 20.dp)) {
              Text(s.onboardingTrySample)
            }
          }
          else -> {
            StepTitle("2", if (indonesian) "Privat sejak awal" else "Private by design")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 16.dp)) {
              BulletRow(Icons.Default.Wifi, if (indonesian) "Tanpa akun dan tanpa pelacakan. Semua berjalan di ponselmu." else "No account, no tracking. Everything runs on your phone.")
              BulletRow(Icons.Default.Lock, if (indonesian) "Filemu tetap di ponselmu. Titik." else "Your files stay on your phone. Period.")
            }
          }
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 12.dp)) {
      repeat(3) { i ->
        Box(
          Modifier
            .size(if (i == pager.currentPage) 22.dp else 8.dp, 8.dp)
            .background(
              if (i == pager.currentPage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
              CircleShape,
            ),
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
      if (pager.currentPage > 0) {
        OutlinedButton(
          onClick = {
            if (!pager.isScrollInProgress) pagerScope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
          },
          modifier = Modifier.weight(1f).height(52.dp),
        ) { Text(s.back) }
      }
      Btn(
        text = if (pager.currentPage == 2) s.onboardingStart else s.onboardingNext,
        onClick = {
          // A tap during the animation would target the same page twice.
          if (pager.isScrollInProgress) return@Btn
          if (pager.currentPage == 2) onDone() else pagerScope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
        },
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun StepTitle(step: String, text: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      Modifier.size(32.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Text(step, color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleMedium)
    }
    Text(text, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(start = 12.dp))
  }
}

@Composable
private fun BulletRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape), contentAlignment = Alignment.Center) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
    }
    Text(text, modifier = Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
  }
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
      if (selected) Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
      Text(label, modifier = Modifier.padding(start = if (selected) 6.dp else 0.dp), color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
