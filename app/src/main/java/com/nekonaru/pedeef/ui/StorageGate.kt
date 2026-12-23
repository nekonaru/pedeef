package com.nekonaru.pedeef.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.data.PublicFiles
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.theme.CaveatBrand

/**
 * Blocking storage gate drawn over the app. Pedeef needs file access to save and open
 * documents, so the app does not continue without it. Android 10 never reaches this screen
 * because it has no direct-storage grant and runs on private storage.
 */
@Composable
fun StorageGate(onGranted: () -> Unit) {
  val s = LocalPedeefStrings.current
  val context = androidx.compose.ui.platform.LocalContext.current
  var stillDenied by remember { mutableStateOf(false) }
  val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    if (granted || PublicFiles.hasAccess(context)) onGranted() else stillDenied = true
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      // Opaque: it covers the app below, so nothing behind it is visible or tappable.
      .background(MaterialTheme.colorScheme.surface)
      // Scrollable: with a large font on a short screen the buttons must stay reachable.
      .verticalScroll(rememberScrollState())
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      Modifier
        .size(width = 112.dp, height = 104.dp),
      contentAlignment = Alignment.Center,
    ) {
      val sheet = MaterialTheme.colorScheme.surfaceContainerHighest
      val front = MaterialTheme.colorScheme.primaryContainer
      val fold = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
      Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRoundRect(
          color = sheet,
          topLeft = Offset(w * 0.1f, h * 0.05f),
          size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.84f),
          cornerRadius = CornerRadius(18f, 18f),
        )
        drawRoundRect(
          color = front,
          topLeft = Offset(w * 0.2f, h * 0.12f),
          size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.84f),
          cornerRadius = CornerRadius(18f, 18f),
        )
        drawPath(
          Path().apply {
            moveTo(w * 0.88f - w * 0.16f, h * 0.12f)
            lineTo(w * 0.88f - w * 0.16f, h * 0.12f + w * 0.16f)
            lineTo(w * 0.88f, h * 0.12f + w * 0.16f)
            close()
          },
          fold,
        )
      }
      Icon(
        Icons.Default.Folder,
        contentDescription = null,
        modifier = Modifier.size(44.dp),
        tint = MaterialTheme.colorScheme.primary,
      )
    }
    Text("Pedeef", style = CaveatBrand, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp))
    Text(
      s.storageAccessTitle,
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.SemiBold,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(top = 8.dp),
    )
    Text(
      s.storageAccessBody,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(top = 8.dp),
    )
    Text(
      s.storageRequired,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.error,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(top = 12.dp),
    )
    if (stillDenied) {
      Text(
        s.storageAccessDenied,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 8.dp),
      )
    }
    Button(
      onClick = {
        stillDenied = false
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
          PublicFiles.requestManageAllFilesAccess(context)
        } else {
          permissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
      },
      modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
    ) { Text(s.storageAccessButton) }
    TextButton(
      onClick = {
        // Access may have been granted in the system screen already.
        if (PublicFiles.hasAccess(context)) onGranted() else stillDenied = true
      },
      modifier = Modifier.padding(top = 4.dp),
    ) { Text(s.tryAgain) }
    // Always available: after a permanent denial the system dialog no longer appears,
    // and app settings is the only way to grant access.
    TextButton(onClick = { PublicFiles.openAppSettings(context) }) { Text(s.openSettings) }
  }
}
