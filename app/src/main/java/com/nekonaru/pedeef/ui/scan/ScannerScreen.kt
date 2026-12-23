package com.nekonaru.pedeef.ui.scan

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.nekonaru.pedeef.data.FilesStore
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.kit.Btn
import com.nekonaru.pedeef.ui.kit.PedeefTopBar
import com.nekonaru.pedeef.engine.imagesToPdf
import com.nekonaru.pedeef.engine.merge
import com.nekonaru.pedeef.engine.readCapped
import com.nekonaru.pedeef.engine.Named
import com.nekonaru.pedeef.engine.ocrPdf
import com.nekonaru.pedeef.tools.ToolContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(onBack: () -> Unit, onOpenViewer: (ByteArray, String) -> Unit) {
  val s = LocalPedeefStrings.current
  val indonesian = s === com.nekonaru.pedeef.i18n.Id
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val root = remember { FilesStore.root(context) }
  val showMessage = com.nekonaru.pedeef.ui.kit.LocalSnackbar.current ?: { _: String -> Unit }
  val memoryCap = remember {
    val am = context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
    com.nekonaru.pedeef.ui.kit.cacheBytesFor(am?.memoryClass ?: 128).toLong()
  }

  var busy by remember { mutableStateOf(false) }
  var busyLabel by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }
  var savedName by remember { mutableStateOf<String?>(null) }
  var savedBytes by remember { mutableStateOf<ByteArray?>(null) }
  var makeSearchable by remember { mutableStateOf(true) }
  var appendBase by remember { mutableStateOf<Pair<String, ByteArray>?>(null) }
  var saveWarning by remember { mutableStateOf<String?>(null) }
  // One name per session, then a counter, so pages of the same session sort together.
  val sessionBase = remember { "scan-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date()) }
  var sessionIndex by remember { mutableStateOf(0) }
  fun nextScanName(): String {
    sessionIndex++
    return "$sessionBase-$sessionIndex"
  }
  var pendingImages by remember { mutableStateOf<List<Pair<String, Bitmap>>>(emptyList()) }

  val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    scope.launch {
      val picked = withContext(Dispatchers.IO) {
        val data = context.contentResolver.openInputStream(uri)?.use { it.readCapped(200L * 1024 * 1024) } ?: return@withContext null
        val name = context.contentResolver.query(uri, null, null, null, null)?.use { c ->
          val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
          if (c.moveToFirst() && idx >= 0) c.getString(idx) else "document.pdf"
        } ?: "document.pdf"
        name to data
      }
      appendBase = picked
    }
  }

  suspend fun finish(bytes: ByteArray, baseName: String) {
    busy = true
    busyLabel = s.buildingPdf
    error = null
    try {
      var out = bytes
      var targetName = baseName
      val base = appendBase
      if (base != null) {
        out = withContext(Dispatchers.Default) { merge(listOf(Named(base.first, base.second), Named("scan", out))) }
        targetName = base.first.removeSuffix(".pdf") + "-appended"
        appendBase = null
      }
      if (makeSearchable) {
        busyLabel = s.ocrInProgress
        val recognized = withContext(Dispatchers.Default) { runCatching { ocrPdf(out, ToolContext.cacheDir) }.getOrNull() }
        // Never claim a searchable result when OCR did not run: say so on the saved screen.
        if (recognized == null) saveWarning = s.genericError else out = recognized
      }
      val public = com.nekonaru.pedeef.data.PublicFiles.root(context)
      val saved = withContext(Dispatchers.IO) {
        FilesStore.saveBytes(public ?: root, null, targetName.removeSuffix(".pdf"), "pdf", out)
      }
      savedName = saved.name
      savedBytes = out
    } catch (_: Throwable) {
      error = s.genericError
    } finally {
      busy = false
    }
  }

  val scannerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
    val scan = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
    if (result.resultCode != android.app.Activity.RESULT_OK || scan == null) {
      // User cancelled or the scanner is unavailable; nothing to do.
      return@rememberLauncherForActivityResult
    }
    val pdfUri = scan.pdf?.uri
    scope.launch {
      busy = true
      busyLabel = s.buildingPdf
      error = null
      try {
        val bytes = withContext(Dispatchers.IO) { pdfUri?.let { context.contentResolver.openInputStream(it)?.use { i -> i.readCapped(200L * 1024 * 1024) } } }
        if (bytes == null) {
          error = s.scanFailed
          busy = false
        } else {
          finish(bytes, nextScanName())
        }
      } catch (_: Exception) {
        error = s.scanFailed
        busy = false
      }
    }
  }

  val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
    if (uris.isEmpty()) return@rememberLauncherForActivityResult
    scope.launch {
      busy = true
      busyLabel = s.buildingPdf
      error = null
      try {
        var skipped = false
        val images = withContext(Dispatchers.IO) {
          val out = ArrayList<Pair<String, Bitmap>>()
          try {
            var held = 0L
            for (uri in uris.take(20)) {
              val pair = context.contentResolver.openInputStream(uri)?.use { i ->
                val b = i.readCapped(200L * 1024 * 1024) ?: return@use null
                val name = context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                  val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                  if (c.moveToFirst() && idx >= 0) c.getString(idx) else "image"
                } ?: "image"
                name to com.nekonaru.pedeef.engine.decodeScaled(b)
              }
              if (pair != null) {
                // Cap total decoded memory: 20 full photos would be hundreds of MB.
                if (held + pair.second.byteCount > memoryCap) { pair.second.recycle(); skipped = true; break }
                held += pair.second.byteCount
                out.add(pair)
              }
            }
            out
          } catch (t: Throwable) {
            // A failed decode must not leak the pages already decoded.
            out.forEach { it.second.recycle() }
            throw t
          }
        }
        if (images.isEmpty()) {
          error = s.scanFailed
        } else {
          // Replacing a previous import: free the bitmaps nobody shows any more.
          pendingImages.forEach { it.second.recycle() }
          pendingImages = images
        }
        if (skipped) showMessage(s.fileTooLarge)
        withContext(Dispatchers.Main) { busy = false }
      } catch (_: Exception) {
        error = s.scanFailed
        busy = false
      }
    }
  }

  fun startScanner() {
    error = null
    val options = GmsDocumentScannerOptions.Builder()
      .setGalleryImportAllowed(false) // gallery import has its own button with our settings
      .setPageLimit(50)
      .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_PDF)
      .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
      .build()
    try {
      val client = GmsDocumentScanning.getClient(options)
      client.getStartScanIntent(context as android.app.Activity)
        .addOnSuccessListener { sender -> scannerLauncher.launch(androidx.activity.result.IntentSenderRequest.Builder(sender).build()) }
        .addOnFailureListener { _ ->
          // The document scanner needs Play services; fall back to gallery import.
          error = s.playServicesMissing
        }
    } catch (_: Exception) {
      error = s.playServicesMissing
    }
  }

  Scaffold(
    topBar = { PedeefTopBar(title = s.scan, onBack = onBack) },
  ) { padding ->
    Box(Modifier.fillMaxSize().padding(padding)) {
      if (busy) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
          CircularProgressIndicator()
          Text(busyLabel, modifier = Modifier.padding(top = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(s.scanProcessing, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return@Box
      }
      if (savedName != null && savedBytes != null) {
        Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
          androidx.compose.material3.Surface(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(72.dp),
          ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(36.dp))
            }
          }
          Text(if (indonesian) "Pindai tersimpan" else "Scan saved", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp))
          Text(savedName!!, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
          saveWarning?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
          }
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 20.dp)) {
            Btn(
              text = s.open,
              onClick = { onOpenViewer(savedBytes!!, savedName!!) },
              modifier = Modifier.weight(1f),
            )
            androidx.compose.material3.TextButton(onClick = onBack) { Text(s.done) }
          }
        }
        return@Box
      }

      Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
          if (indonesian) "Pindai dokumen dengan kamera atau impor gambar dari galeri. Semuanya diproses di ponselmu." else "Scan a document with the camera, or import images from the gallery. Everything runs on your phone.",
          style = MaterialTheme.typography.bodyLarge,
        )
        Text(s.scanReady, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Button(onClick = { startScanner() }, modifier = Modifier.fillMaxWidth()) {
          Icon(Icons.Default.DocumentScanner, contentDescription = null, modifier = Modifier.size(20.dp))
          Text(if (indonesian) "  Mulai memindai" else "  Start scan")
        }
        androidx.compose.material3.OutlinedButton(onClick = { pdfPicker.launch("application/pdf") }, modifier = Modifier.fillMaxWidth()) {
          Text(if (appendBase == null) s.appendScan else "${s.appendScan}: ${appendBase!!.first}")
        }
        if (pendingImages.isNotEmpty()) {
          Text(s.galleryReorder, style = MaterialTheme.typography.labelMedium)
          pendingImages.forEachIndexed { i, item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(item.first, modifier = Modifier.weight(1f), maxLines = 1)
              IconButton(onClick = { pendingImages = pendingImages.swap(i, i - 1) }, enabled = i > 0) {
                Icon(androidx.compose.material.icons.Icons.Default.KeyboardArrowUp, contentDescription = null)
              }
              IconButton(onClick = { pendingImages = pendingImages.swap(i, i + 1) }, enabled = i < pendingImages.lastIndex) {
                Icon(androidx.compose.material.icons.Icons.Default.KeyboardArrowDown, contentDescription = null)
              }
            }
          }
          Button(onClick = {
            scope.launch {
              val images = pendingImages
              val built = withContext(Dispatchers.Default) { runCatching { imagesToPdf(images) }.getOrNull() }
              // The PDF owns its copies: free the decoded bitmaps right away.
              images.forEach { it.second.recycle() }
              pendingImages = emptyList()
              if (built == null) error = s.genericError
              else finish(built, nextScanName())
            }
          }, modifier = Modifier.fillMaxWidth()) { Text(s.scanSave) }
        }
        androidx.compose.material3.OutlinedButton(onClick = { galleryLauncher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
          Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(20.dp))
          Text(if (indonesian) "  Impor dari galeri" else "  Import from gallery")
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
          Text(s.makeSearchable, modifier = Modifier.weight(1f))
          Switch(checked = makeSearchable, onCheckedChange = { makeSearchable = it })
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
      }
    }
  }
}

private fun <T> List<T>.swap(a: Int, b: Int): List<T> {
  if (a < 0 || b < 0 || a >= size || b >= size) return this
  return toMutableList().apply { val t = this[a]; this[a] = this[b]; this[b] = t }
}
