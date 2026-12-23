package com.nekonaru.pedeef

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.cancel
import com.nekonaru.pedeef.data.FilesStore
import com.nekonaru.pedeef.data.Pins
import com.nekonaru.pedeef.data.Settings
import com.nekonaru.pedeef.engine.readCapped
import com.nekonaru.pedeef.tools.ToolContext
import com.nekonaru.pedeef.ui.App
import com.nekonaru.pedeef.ui.ViewerPayload
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class MainActivity : ComponentActivity() {
  private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO)

  companion object {
    private var cacheSwept = false
  }

  override fun onDestroy() {
    scope.cancel()
    super.onDestroy()
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    PDFBoxResourceLoader.init(applicationContext)
    ToolContext.cacheDir = cacheDir
    ToolContext.filesDir = filesDir
    // Clear temp files left by a kill and files older than the auto cleanup window.
    // Once per process: a rotation must not delete a render session or a share in progress.
    if (!cacheSwept) {
      cacheSwept = true
      // App scope: a rotation must not cancel the sweep halfway.
      com.nekonaru.pedeef.ui.kit.AppScope.launch {
      val cutoff = System.currentTimeMillis() - Settings.load(applicationContext).autoCleanupDays * 86_400_000L
      cacheDir.listFiles()?.filter { it.isFile && it.lastModified() < cutoff }?.forEach { runCatching { it.delete() } }
      cacheDir.listFiles()?.forEach { f ->
        // Every render session temp file ends in .pdf. Clean all of them so a new tag cannot
        // leave a plaintext copy behind after a kill.
        if (f.isFile && (f.name.endsWith(".pdf", true) || listOf("ocr-", "redact-", "export-", "viewer-", "page-", "pagetext-", "search-", "searchhl-", "sizes-", "thread", "share-", "incoming-", "print-", "blank-", "dup-", "filter-", "trim-", "lint-", "report-", "compare-").any { f.name.startsWith(it) })) f.delete()
        if (f.isDirectory && f.name == "share") f.deleteRecursively()
      }
      }
    }
    FilesStore.root(applicationContext) // make sure the tree exists before any screen reads it
    Pins.load(applicationContext)
    // Walks the tree and talks to the shortcut service; never on the main thread.
    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
      com.nekonaru.pedeef.data.RecentShortcuts.refresh(applicationContext)
      // Keep the home screen widget in step with the file tree.
      com.nekonaru.pedeef.data.RecentFilesWidget.refresh(applicationContext)
    }
    // A recreated activity must not reprocess the original intent (reopening a closed PDF,
    // asking for the password again after rotation).
    if (savedInstanceState == null) consumeLaunchIntent(intent)
    // The window background shows before the first frame: match the chosen theme instead of white.
    runCatching {
      val saved = Settings.load(applicationContext)
      val dark = when (saved.themeMode) {
        "dark" -> true
        "light" -> false
        else -> (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
          android.content.res.Configuration.UI_MODE_NIGHT_YES
      }
      window.setBackgroundDrawable(
        android.graphics.drawable.ColorDrawable(if (dark) 0xFF14100D.toInt() else 0xFFFAF6F3.toInt()),
      )
    }
    enableEdgeToEdge()
    setContent { App() }
  }

  override fun onStop() {
    super.onStop()
    // Leaving the app is the natural moment to bring the widget up to date.
    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
      com.nekonaru.pedeef.data.RecentFilesWidget.refresh(applicationContext)
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    scope.launch(kotlinx.coroutines.Dispatchers.IO) { com.nekonaru.pedeef.data.RecentShortcuts.refresh(applicationContext) }
    consumeLaunchIntent(intent)
  }

  /** Routes a launcher shortcut picked by the user to the matching screen. */
  private fun consumeShortcut(intent: Intent?) {
    val action = intent?.action ?: return
    if (action == com.nekonaru.pedeef.data.RecentShortcuts.ACTION_OPEN_RECENT) {
      val file = com.nekonaru.pedeef.data.RecentShortcuts.openable(this, intent.getStringExtra(com.nekonaru.pedeef.data.RecentShortcuts.EXTRA_PATH)) ?: return
      scope.launch {
        val bytes = runCatching { file.inputStream().use { it.readCapped(200L * 1024 * 1024) } }.getOrNull() ?: return@launch
        withContext(kotlinx.coroutines.Dispatchers.Main) {
          ViewerPayload.set(bytes, file.name, persisted = true)
        }
      }
      return
    }
    val route = when (intent?.action) {
      "com.nekonaru.pedeef.action.SCAN" -> "scan"
      "com.nekonaru.pedeef.action.MERGE" -> "tool/merge"
      "com.nekonaru.pedeef.action.SIGN" -> "tool/fillSign"
      "com.nekonaru.pedeef.action.ORGANIZE" -> "tool/organize"
      else -> return
    }
    com.nekonaru.pedeef.ui.ShortcutRoute.open(route)
  }

  /** Opens a PDF handed to us by another app in the viewer; consent is asked before saving it to the file tree. */
  private fun consumeLaunchIntent(intent: Intent?) {
    val action = intent?.action ?: return
    consumeShortcut(intent)
    // A malformed extra from another app must not crash us with a class cast.
    val rawUris = runCatching {
      when (action) {
        Intent.ACTION_VIEW -> listOfNotNull(intent.data)
        Intent.ACTION_SEND -> listOfNotNull(@Suppress("DEPRECATION") intent.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM))
        Intent.ACTION_SEND_MULTIPLE -> intent.getParcelableArrayListExtra<android.net.Uri>(Intent.EXTRA_STREAM).orEmpty().toList()
        else -> emptyList()
      }
    }.getOrDefault(emptyList())
    // Only content: other apps cannot legitimately hand us a raw file path, and file:// would
    // let any app pull arbitrary files this app can read into the viewer.
    val uris = rawUris.filter { it.scheme == "content" }.take(20)
    if (uris.isEmpty()) return
    val declared = intent.type.orEmpty()
    val imageShare = action != Intent.ACTION_VIEW && (declared.startsWith("image/") ||
      uris.all { it.lastPathSegment.orEmpty().let { name -> name.contains('.') && Regex("\\.(jpg|jpeg|png|webp)$", RegexOption.IGNORE_CASE).containsMatchIn(name) } })
    if (imageShare) {
      scope.launch {
        // Cap the whole share, not just each URI, so many files cannot exhaust memory.
        val files = ArrayList<Pair<String, ByteArray>>()
        var total = 0L
        for (uri in uris) {
          if (total >= 200L * 1024 * 1024) break
          val bytes = readCapped(uri) ?: continue
          // Check after the read too: one more full file would double the live memory.
          if (total + bytes.size > 200L * 1024 * 1024) break
          total += bytes.size
          val name = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "image.jpg"
          files.add(name to bytes)
        }
        if (files.isEmpty()) return@launch
        withContext(kotlinx.coroutines.Dispatchers.Main) {
          com.nekonaru.pedeef.ui.IncomingImages.set(files)
          com.nekonaru.pedeef.ui.ShortcutRoute.open("tool/imagesToPdf")
        }
      }
      return
    }
    val uri = uris.first()
    scope.launch {
      val bytes = readCapped(uri) ?: run {
        // Do not fail silently: say why nothing opened.
        val strings = com.nekonaru.pedeef.i18n.stringsFor(
          com.nekonaru.pedeef.data.Settings.load(applicationContext).language,
          java.util.Locale.getDefault().language,
        )
        val size = runCatching {
          contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getLong(0) else 0L
          } ?: 0L
        }.getOrDefault(0L)
        com.nekonaru.pedeef.ui.LaunchMessage.post(if (size > 200L * 1024 * 1024) strings.fileTooLarge else strings.genericError)
        return@launch
      }
      // The provider's display name, not the last path segment (often just a number).
      val name = runCatching {
        contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
          val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
          if (c.moveToFirst() && idx >= 0) c.getString(idx) else null
        }
      }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "document.pdf"
      withContext(kotlinx.coroutines.Dispatchers.Main) {
        ViewerPayload.set(bytes, com.nekonaru.pedeef.data.FilesStore.sanitizeName(name.removeSuffix(".pdf")).let { if (it.isEmpty()) "document" else "$it.pdf" }, persisted = false)
      }
    }
  }

  private fun readCapped(uri: android.net.Uri): ByteArray? = runCatching {
    contentResolver.openInputStream(uri)?.use { input ->
      val buffer = java.io.ByteArrayOutputStream()
      val chunk = ByteArray(64 * 1024)
      var total = 0
      val cap = 200L * 1024 * 1024
      while (total < cap) {
        val read = input.read(chunk)
        if (read < 0) break
        buffer.write(chunk, 0, read)
        total += read
      }
      if (total >= cap && input.read() != -1) null else buffer.toByteArray()
    }
  }.getOrNull()
}
