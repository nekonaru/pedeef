package com.nekonaru.pedeef.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nekonaru.pedeef.i18n.Id
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.kit.Btn
import com.nekonaru.pedeef.ui.theme.BrandStyle
import com.nekonaru.pedeef.ui.theme.Dimens
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/** Three short steps: what this is, what it does, and what it does with your files. */
@Composable
fun OnboardingScreen(onDone: () -> Unit, onLanguage: (String) -> Unit, language: String, onTrySample: () -> Unit = {}) {
  val s = LocalPedeefStrings.current
  val indonesian = s === Id
  val pager = rememberPagerState(pageCount = { 3 })
  val pagerScope = rememberCoroutineScope()
  // System back goes one page back instead of leaving the app.
  androidx.activity.compose.BackHandler(enabled = pager.currentPage > 0) {
    pagerScope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
  }
  val fold = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)

  Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // A giant folded page corner in the top-right: the brand motif at full bleed.
    Canvas(Modifier.fillMaxWidth().height(260.dp)) {
      val w = size.width
      val corner = w * 0.55f
      drawPath(
        Path().apply {
          moveTo(w, 0f)
          lineTo(w, corner)
          lineTo(w - corner, 0f)
          close()
        },
        fold.copy(alpha = 0.4f),
      )
      drawCircle(fold.copy(alpha = 0.35f), radius = w * 0.16f, center = Offset(w * 0.14f, size.height * 0.18f))
    }
    Column(Modifier.fillMaxSize().padding(horizontal = Dimens.Xl)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = Dimens.Xl),
      ) {
        Box(
          Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
          contentAlignment = Alignment.Center,
        ) {
          androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(com.nekonaru.pedeef.R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(36.dp),
          )
        }
        Text(
          "Pedeef",
          style = BrandStyle,
          fontSize = 34.sp,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(start = Dimens.Md),
        )
      }

      HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
        Column(
          Modifier
            .fillMaxSize()
            // Parallax read in the draw phase: no recomposition while the finger moves.
            .graphicsLayer {
              val offset = (pager.currentPage - page) + pager.currentPageOffsetFraction
              alpha = 1f - offset.absoluteValue.coerceIn(0f, 1f) * 0.7f
              translationX = offset * size.width * 0.18f
            }
            .verticalScroll(rememberScrollState()),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          when (page) {
            0 -> {
              WelcomeMark()
              Text(
                s.onboardingTitle,
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
              )
              Text(
                s.onboardingBody,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Dimens.Sm),
              )
              Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Sm), modifier = Modifier.padding(top = Dimens.Xl)) {
                LanguageChip("English", selected = language != "id") { onLanguage("en") }
                LanguageChip("Bahasa Indonesia", selected = language == "id") { onLanguage("id") }
              }
            }
            1 -> {
              StepTitle("01", if (indonesian) "Semua alat di satu tempat" else "Every tool in one place")
              Column(verticalArrangement = Arrangement.spacedBy(Dimens.Md), modifier = Modifier.padding(top = Dimens.Xl)) {
                BulletRow(Icons.Default.Description, if (indonesian) "Gabung, pisah, kompres, tandai, lindungi: 217 alat PDF." else "Merge, split, compress, mark up, protect: 217 PDF tools.")
                BulletRow(Icons.Default.Folder, if (indonesian) "File tersimpan rapi di Download/Pedeef." else "Saved files live in Download/Pedeef.")
                BulletRow(Icons.Default.Lock, if (indonesian) "Kunci aplikasi opsional dengan PIN." else "Optional app lock with a PIN.")
              }
              OutlinedButton(
                onClick = onTrySample,
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.padding(top = Dimens.Xl),
              ) {
                Text(s.onboardingTrySample)
              }
            }
            else -> {
              StepTitle("02", if (indonesian) "Privat sejak awal" else "Private by design")
              Column(verticalArrangement = Arrangement.spacedBy(Dimens.Md), modifier = Modifier.padding(top = Dimens.Xl)) {
                BulletRow(Icons.Default.Wifi, if (indonesian) "Tanpa akun dan tanpa pelacakan. Semua berjalan di ponselmu." else "No account, no tracking. Everything runs on your phone.")
                BulletRow(Icons.Default.Lock, if (indonesian) "Filemu tetap di ponselmu. Titik." else "Your files stay on your phone. Period.")
              }
            }
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Sm), modifier = Modifier.padding(vertical = Dimens.Lg)) {
        repeat(3) { i ->
          val active = i == pager.currentPage
          val width by animateDpAsState(if (active) 26.dp else 8.dp, tween(220), label = "dotWidth")
          val color by animateColorAsState(
            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
            label = "dotColor",
          )
          Box(Modifier.size(width = width, height = 8.dp).background(color, CircleShape))
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Sm), modifier = Modifier.fillMaxWidth().padding(bottom = Dimens.Xl)) {
        if (pager.currentPage > 0) {
          OutlinedButton(
            onClick = {
              if (!pager.isScrollInProgress) pagerScope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
            },
            shape = RoundedCornerShape(percent = 50),
            modifier = Modifier.weight(1f).height(56.dp),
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
}

/** Hero emblem for the welcome page: the document mark layered with privacy and tools. */
@Composable
private fun WelcomeMark() {
  Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
    Box(
      Modifier
        .size(172.dp)
        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), CircleShape),
    )
    Box(
      Modifier
        .size(132.dp)
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
          shape = RoundedCornerShape(38.dp),
        )
        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(38.dp)),
      contentAlignment = Alignment.Center,
    ) {
      androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(com.nekonaru.pedeef.R.drawable.ic_launcher_foreground),
        contentDescription = null,
        modifier = Modifier.size(98.dp),
      )
    }
    Box(
      Modifier
        .align(Alignment.BottomEnd)
        .size(54.dp)
        .background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(26.dp))
    }
    Box(
      Modifier
        .align(Alignment.TopStart)
        .size(48.dp)
        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(24.dp))
    }
  }
}

@Composable
private fun StepTitle(step: String, text: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      Modifier.size(44.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(15.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Text(step, color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
    Text(text, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(start = Dimens.Md).weight(1f))
  }
}

@Composable
private fun BulletRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      Modifier.size(42.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(14.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
    }
    Text(text, modifier = Modifier.padding(start = Dimens.Md).weight(1f), style = MaterialTheme.typography.bodyMedium)
  }
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(percent = 50),
    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
    border = androidx.compose.foundation.BorderStroke(
      1.dp,
      if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = Dimens.Lg, vertical = 10.dp)) {
      if (selected) {
        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
      }
      Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = if (selected) 6.dp else 0.dp),
        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
