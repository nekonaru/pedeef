package com.nekonaru.pedeef.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.data.PublicFiles
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.theme.CaveatBrand

/**
 * Blocking storage gate. Pedeef needs file access to save and open documents, so the app
 * does not continue without it. Android 10 never reaches this screen because it has no
 * direct-storage grant and runs on private storage.
 */
@Composable
fun StorageGate(onGranted: () -> Unit) {
  val s = LocalPedeefStrings.current
  val context = androidx.compose.ui.platform.LocalContext.current
  val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    if (granted || PublicFiles.hasAccess(context)) onGranted()
  }

  Column(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      Modifier
        .size(96.dp)
        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        Icons.Default.Folder,
        contentDescription = null,
        modifier = Modifier.size(48.dp),
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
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
    Button(
      onClick = {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
          PublicFiles.requestManageAllFilesAccess(context)
        } else {
          permissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
      },
      modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
    ) { Text(s.storageAccessButton) }
    TextButton(
      onClick = { if (PublicFiles.hasAccess(context)) onGranted() },
      modifier = Modifier.padding(top = 4.dp),
    ) { Text(s.tryAgain) }
  }
}
