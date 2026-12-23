package com.nekonaru.pedeef.ui.viewer

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ChromeReaderMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.engine.mentionsEncrypt
import com.nekonaru.pedeef.engine.readCapped
import com.nekonaru.pedeef.engine.unlockBytes
import com.nekonaru.pedeef.engine.withTempPdf
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.tools.ToolContext
import com.nekonaru.pedeef.ui.kit.LocalSnackbar
import com.nekonaru.pedeef.ui.kit.PasswordDialog
import com.nekonaru.pedeef.ui.kit.PdfRenderSession
import com.nekonaru.pedeef.ui.kit.rememberPdfSession
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.ui.theme.LocalMotionSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** RGB inversion for night mode page rendering. */
private val invertColors = androidx.compose.ui.graphics.ColorMatrix(
  floatArrayOf(
    -1f, 0f, 0f, 0f, 255f,
    0f, -1f, 0f, 0f, 255f,
    0f, 0f, -1f, 0f, 255f,
    0f, 0f, 0f, 1f, 0f,
  ),
)

private sealed interface AutoDecrypt {
  data object Working : AutoDecrypt
  data object Plain : AutoDecrypt
  data class Ok(val bytes: ByteArray) : AutoDecrypt
  data object NeedsPassword : AutoDecrypt
}

private sealed interface PageSizes {
  data class Ok(val list: List<Pair<Int, Int>>) : PageSizes
  data object Failed : PageSizes
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreen(
  onBack: () -> Unit,
  nightMode: Boolean = false,
  onToggleNightMode: () -> Unit = {},
  gesturesEnabled: Boolean = true,
  readingMode: String = "continuous",
  nightScheduleEnabled: Boolean = false,
  nightStart: Int = 19,
  nightEnd: Int = 6,
  readerTheme: String = "white",
  onEditPages: () -> Unit = {},
) {
  val s = LocalPedeefStrings.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val clipboard = LocalClipboardManager.current
  // Leaving the viewer for the shell drops the open tabs (their bytes are held in memory).
  fun leaveViewer() {
    com.nekonaru.pedeef.ui.viewer.DocumentTabs.clear()
    onBack()
  }
  // Opens another document as a new tab without leaving the viewer.
  val tabPicker = androidx.activity.compose.rememberLauncherForActivityResult(
    androidx.activity.result.contract.ActivityResultContracts.GetContent(),
  ) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    scope.launch {
      val data = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { it.readCapped(200L * 1024 * 1024) }
      } ?: return@launch
      val pickedName = context.contentResolver.query(uri, null, null, null, null)?.use { c ->
        val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (c.moveToFirst() && idx >= 0) c.getString(idx) else "document.pdf"
      } ?: "document.pdf"
      val safe = if (pickedName.endsWith(".pdf", true)) pickedName else "$pickedName.pdf"
      com.nekonaru.pedeef.ui.viewer.DocumentTabs.open(safe, data, false)
      com.nekonaru.pedeef.ui.ViewerPayload.set(data, safe, false)
    }
  }
  val initialBytes = com.nekonaru.pedeef.ui.ViewerPayload.bytes
  val payloadVersion = com.nekonaru.pedeef.ui.ViewerPayload.version
  var payload by remember(payloadVersion) { mutableStateOf(initialBytes) }
  val name = com.nekonaru.pedeef.ui.ViewerPayload.name
  var passwordError by remember(payloadVersion) { mutableStateOf<String?>(null) }
  var query by remember(payloadVersion) { mutableStateOf("") }
  var searching by remember(payloadVersion) { mutableStateOf(false) }
  var matches by remember(payloadVersion) { mutableStateOf<List<Int>?>(null) }
  var highlights by remember(payloadVersion) { mutableStateOf<Map<Int, List<android.graphics.RectF>>?>(null) }
  var matchIndex by remember(matches) { mutableStateOf(0) }
  var pageTextIndex by remember(payloadVersion) { mutableStateOf<Int?>(null) }
  var pageTextForIndex by remember(payloadVersion) { mutableStateOf(-1) }
  var pageText by remember(payloadVersion) { mutableStateOf<String?>(null) }
  var copyToken by remember { mutableStateOf(0) }
  var copyPage by remember { mutableStateOf(-1) }
  var speaking by remember { mutableStateOf(false) }
  var speakToken by remember { mutableStateOf(0) }
  var speakPage by remember { mutableStateOf(-1) }
  val speaker = remember { PageSpeaker(context, onDone = { speaking = false }) }
  androidx.compose.runtime.DisposableEffect(Unit) { onDispose { speaker.close() } }

  var showThumbs by remember { mutableStateOf(false) }
  var gridThumbs by remember { mutableStateOf(false) }
  var spread by remember { mutableStateOf(false) }
  var showBookmarks by remember { mutableStateOf(false) }
  var zoomLevel by remember { mutableStateOf(0) } // 0 = 100%, 1 = 125%, 2 = 150%
  val zoomFactor = when (zoomLevel) { 0 -> 1f; 1 -> 1.25f; else -> 1.5f }

  var persisted by remember(payloadVersion) { mutableStateOf(com.nekonaru.pedeef.ui.ViewerPayload.persisted) }
  val showMessage = LocalSnackbar.current ?: { _: String -> Unit }
  val motion = LocalMotionSpec.current
  var controlsVisible by remember { mutableStateOf(true) }
  var keepControls by remember { mutableStateOf(false) }
  var menuExpanded by remember { mutableStateOf(false) }
  var interaction by remember { mutableStateOf(0) }
  fun poke() { interaction++; controlsVisible = true }
  LaunchedEffect(interaction, menuExpanded, showBookmarks, showThumbs, keepControls) {
    if (!gesturesEnabled || menuExpanded || showBookmarks || showThumbs || keepControls) return@LaunchedEffect
    delay(3500L)
    controlsVisible = false
  }
  // A new document must start at its own position, not the previous document's scroll index.
  val listState = androidx.compose.runtime.key(payloadVersion) { rememberLazyListState() }
  fun scrollToPage(page: Int) {
    scope.launch { listState.animateScrollToItem(if (spread) page / 2 else page) }
  }

  var pagesSeen by remember(payloadVersion) { mutableStateOf(setOf<Int>()) }
  var rotations by remember(payloadVersion) { mutableStateOf(mapOf<Int, Int>()) }
  val firstVisible by remember(listState) { androidx.compose.runtime.derivedStateOf { listState.firstVisibleItemIndex } }

  val bytes = payload
  if (bytes == null) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
      Text(s.cannotOpenPdf)
      TextButton(onClick = onBack) { Text(s.back) }
    }
    return
  }

  // Decide encryption on a background thread; rendering the viewer off the main thread is non-negotiable.
  val autoDecrypt by produceState<AutoDecrypt>(initialValue = AutoDecrypt.Working, bytes) {
    value = withContext(Dispatchers.Default) {
      if (!mentionsEncrypt(bytes)) AutoDecrypt.Plain
      else unlockBytes(bytes, "")?.let { AutoDecrypt.Ok(it) } ?: AutoDecrypt.NeedsPassword
    }
  }
  // System back must also clear the in-memory payload. Register before any early return so it is
  // active during the decrypt spinner; the password dialog handles its own dismissal.
  androidx.activity.compose.BackHandler(enabled = autoDecrypt !is AutoDecrypt.NeedsPassword, onBack = { leaveViewer() })
  when (val a = autoDecrypt) {
    AutoDecrypt.Working -> {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
      return
    }
    AutoDecrypt.NeedsPassword -> {
      PasswordDialog(
        title = s.passwordPrompt,
        error = passwordError,
        onSubmit = { pw ->
          scope.launch(Dispatchers.Default) {
            val unlockedWithPw = unlockBytes(bytes, pw)
            withContext(Dispatchers.Main) {
              if (unlockedWithPw == null) passwordError = s.passwordWrong else { payload = unlockedWithPw; com.nekonaru.pedeef.ui.ViewerPayload.set(unlockedWithPw, name, com.nekonaru.pedeef.ui.ViewerPayload.persisted, keepSize = true) }
            }
          }
        },
        onDismiss = onBack,
      )
      return
    }
    else -> Unit
  }
  val working = when (val a = autoDecrypt) {
    is AutoDecrypt.Ok -> a.bytes
    else -> bytes
  }
  var hour by remember { mutableStateOf(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) }
  LaunchedEffect(Unit) {
    while (true) {
      kotlinx.coroutines.delay(60_000L)
      hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    }
  }
  val scheduledNight = nightScheduleEnabled && (if (nightStart <= nightEnd) hour in nightStart until nightEnd else hour >= nightStart || hour < nightEnd)
  var nightOverride by remember { mutableStateOf<Boolean?>(null) }
  // A manual override only applies to the schedule window that was active when it was set.
  LaunchedEffect(scheduledNight) { nightOverride = null }
  val effectiveNight = nightOverride ?: (nightMode || scheduledNight)

  var sessionFailed by remember(working) { mutableStateOf(false) }
  val session = rememberPdfSession(working, ToolContext.cacheDir, "viewer", onFailure = { sessionFailed = true })
  val density = LocalDensity.current.density
  val sizesState = produceState<PageSizes?>(initialValue = null, session) {
    value = null
    val s = session ?: return@produceState
    value = runCatching { PageSizes.Ok(s.pageSizes()) }.getOrDefault(PageSizes.Failed)
  }
  val sizes = (sizesState.value as? PageSizes.Ok)?.list
  val sizesFailed = sizesState.value == PageSizes.Failed

  // Resume reading: reopen at the page the user left off on, keyed by name and the on-disk size
  // (the original payload, not the decrypted copy, so password PDFs still match).
  // Size of the file as opened, kept across the unlock so password PDFs resume too.
  val resumeKey = remember(name, payloadVersion) {
    name + "#" + (com.nekonaru.pedeef.ui.ViewerPayload.originalSize.takeIf { it > 0 } ?: working.size)
  }
  var readerBookmarks by remember(resumeKey) { mutableStateOf(emptyList<Int>()) }
  LaunchedEffect(resumeKey) {
    readerBookmarks = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.UserBookmarks.pages(context, resumeKey) }
  }
  var showLinks by remember(payloadVersion) { mutableStateOf(false) }
  var webLinks by remember { mutableStateOf(emptyList<Pair<Int, String>>()) }
  var internalLinks by remember { mutableStateOf(emptyList<Pair<Int, Int>>()) }
  var showSelect by remember(payloadVersion) { mutableStateOf(false) }
  var selectText by remember(payloadVersion) { mutableStateOf("") }
  var snippet by remember { mutableStateOf("") }
  var showMatchList by remember { mutableStateOf(false) }
  var showDocInfo by remember { mutableStateOf(false) }
  var showForm by remember(payloadVersion) { mutableStateOf(false) }
  var formFields by remember(payloadVersion) { mutableStateOf(emptyList<Pair<String, String>>()) }
  var formEdits by remember(payloadVersion) { mutableStateOf(mapOf<String, String>()) }
  var formLoading by remember(payloadVersion) { mutableStateOf(false) }
  LaunchedEffect(showForm, working) {
    if (!showForm) return@LaunchedEffect
    formLoading = true
    formFields = withContext(Dispatchers.Default) {
      runCatching { com.nekonaru.pedeef.engine.formFieldsOf(working) }.getOrDefault(emptyList())
    }
    formEdits = formFields.toMap()
    formLoading = false
  }
  var showNote by remember(payloadVersion) { mutableStateOf(false) }
  var noteText by remember(payloadVersion) { mutableStateOf("") }
  val pageBackground = when (readerTheme) {
    "paper" -> androidx.compose.ui.graphics.Color(0xFFF6F0E4)
    "dark" -> androidx.compose.ui.graphics.Color(0xFF101010)
    else -> MaterialTheme.colorScheme.surfaceVariant
  }
  val docInfo by androidx.compose.runtime.produceState("", showDocInfo, working) {
    if (!showDocInfo) return@produceState
    value = withContext(Dispatchers.IO) {
      runCatching {
        com.tom_roush.pdfbox.pdmodel.PDDocument.load(working).use { d ->
          val info = d.documentInformation
          listOf(
            name,
            "${s.pageName}: ${d.numberOfPages}",
            "${s.infoSize}: ${com.nekonaru.pedeef.ui.kit.fmtSize(working.size.toLong())}",
            "${s.infoTitle}: ${info.title ?: "-"}",
            "${s.infoAuthor}: ${info.author ?: "-"}",
            "${s.infoProducer}: ${info.producer ?: "-"}",
            "${s.infoEncrypted}: ${mentionsEncrypt(working)}",
          ).joinToString("\n")
        }
      }.getOrDefault(name)
    }
  }
  var showText by remember(payloadVersion) { mutableStateOf(false) }
  var reflowText by remember(payloadVersion) { mutableStateOf("") }
  var showReaderBookmarks by remember { mutableStateOf(false) }
  var resumed by remember(working) { mutableStateOf(false) }
  LaunchedEffect(sizes != null) {
    if (resumed || sizes == null) return@LaunchedEffect
    // A page requested by search or the reading list wins over the saved position.
    val jump = com.nekonaru.pedeef.ui.ViewerPayload.startPage
    if (jump > 0) {
      com.nekonaru.pedeef.ui.ViewerPayload.startPage = 0
      if (jump <= sizes.size) listState.scrollToItem(if (spread) (jump - 1) / 2 else jump - 1)
      resumed = true
      return@LaunchedEffect
    }
    val pos = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.ReadingPositions.pageFor(context, resumeKey) }
    if (pos != null && pos in 2..sizes.size) listState.scrollToItem(if (spread) (pos - 1) / 2 else pos - 1)
    resumed = true
  }
  LaunchedEffect(firstVisible, resumed) {
    // Do not save page 1 over the stored position before the resume scroll has landed.
    // Only documents in the file tree are remembered: an unsaved tool result cannot be reopened.
    if (!resumed || !persisted) return@LaunchedEffect
    kotlinx.coroutines.delay(600)
    val page = if (spread) firstVisible * 2 + 1 else firstVisible + 1
    // Same single writer as the dispose save, so an older page can never win the last write.
    if (page >= 1) com.nekonaru.pedeef.data.ReadingPositions.saveAsync(context, resumeKey, page)
  }
  val spreadNow by androidx.compose.runtime.rememberUpdatedState(spread)
  val resumedNow by androidx.compose.runtime.rememberUpdatedState(resumed)
  val persistedNow by androidx.compose.runtime.rememberUpdatedState(persisted)
  val activeTabForDispose = com.nekonaru.pedeef.ui.viewer.DocumentTabs.activeId
  androidx.compose.runtime.DisposableEffect(resumeKey, activeTabForDispose) {
    // Captured now: by dispose time activeId may already point at the next tab.
    val tabId = activeTabForDispose
    onDispose {
      // Leaving quickly beats the 600 ms debounce, so the last page is saved here too,
      // off the main thread through a writer that survives this screen.
      if (resumedNow) {
        val page = if (spreadNow) listState.firstVisibleItemIndex * 2 + 1 else listState.firstVisibleItemIndex + 1
        // Remember the page for the tab, and for the file tree only for saved documents.
        if (tabId.isNotEmpty()) com.nekonaru.pedeef.ui.viewer.DocumentTabs.setPage(tabId, page)
        if (persistedNow) com.nekonaru.pedeef.data.ReadingPositions.saveAsync(context, resumeKey, page)
        // A pending jump must not leak into the next document.
        com.nekonaru.pedeef.ui.ViewerPayload.startPage = 0
      }
    }
  }

  LaunchedEffect(matches) {
    val m = matches ?: return@LaunchedEffect
    if (m.isNotEmpty()) scrollToPage(m[matchIndex.coerceIn(0, m.size - 1)])
  }
  LaunchedEffect(payloadVersion) { reflowText = "" }
  LaunchedEffect(showLinks, payloadVersion) {
    if (!showLinks) return@LaunchedEffect
    webLinks = emptyList()
    internalLinks = emptyList()
    // Compute on the background thread, publish on Main: the only state-write pattern used here.
    val computed = withContext(Dispatchers.Default) {
      runCatching { com.nekonaru.pedeef.engine.hyperlinksOf(working) }.getOrDefault(emptyList()) to
        runCatching { com.nekonaru.pedeef.engine.internalLinksOf(working) }.getOrDefault(emptyList())
    }
    webLinks = computed.first
    internalLinks = computed.second
  }
  // One extraction per page, reused by later queries: typing does not reload the PDF text.
  val pageTextCache = remember(session) { mutableMapOf<Int, String>() }
  LaunchedEffect(matches, matchIndex, session, query) {
    val m = matches ?: return@LaunchedEffect
    if (m.isEmpty()) { snippet = ""; return@LaunchedEffect }
    val page = m[matchIndex.coerceIn(0, m.lastIndex)]
    val text = pageTextCache[page] ?: withContext(Dispatchers.Default) {
      runCatching {
        val tmp = session?.tempFile ?: return@runCatching ""
        com.nekonaru.pedeef.engine.extractPageText(tmp, page)
      }.getOrDefault("")
    }.also { pageTextCache[page] = it }
    val flat = text.replace(Regex("\\s+"), " ").trim()
    val at = flat.lowercase().indexOf(query.trim().lowercase())
    snippet = if (at < 0) flat.take(140) else flat.substring((at - 40).coerceAtLeast(0), (at + 100).coerceAtMost(flat.length))
  }
  LaunchedEffect(showText) {
    if (!showText || reflowText.isNotEmpty()) return@LaunchedEffect
    reflowText = withContext(Dispatchers.Default) {
      runCatching { com.nekonaru.pedeef.engine.extractText(working) }.getOrDefault(s.cannotOpenPdf)
    }
  }
  LaunchedEffect(pageTextIndex, session) {
    val i = pageTextIndex ?: return@LaunchedEffect
    val extracted = withContext(Dispatchers.Default) {
      runCatching {
        // Reuse the render session's temp copy instead of writing the whole PDF again.
        val tmp = session?.tempFile
        if (tmp != null && tmp.exists()) com.nekonaru.pedeef.engine.extractPageText(tmp, i)
        else withTempPdf(working, ToolContext.cacheDir, "pagetext") { file ->
          com.nekonaru.pedeef.engine.extractPageText(file, i)
        }
      }.getOrNull()
    }
    pageText = extracted
    pageTextForIndex = i
    if (extracted == null) showMessage(s.genericError)
  }
  LaunchedEffect(pageText, pageTextForIndex, pageTextIndex, speakToken) {
    if (!speaking || speakToken == 0) return@LaunchedEffect
    if (pageTextForIndex != speakPage) return@LaunchedEffect // still extracting the requested page
    val text = pageText
    if (text == null) {
      speaking = false
      speakToken = 0
      return@LaunchedEffect
    }
    speakToken = 0
    speaker.speak(text)
  }
  LaunchedEffect(pageText, pageTextForIndex, copyPage, copyToken) {
    if (copyToken == 0) return@LaunchedEffect
    // Compare against this request's own page: a later speak request must not redirect the copy.
    if (pageTextForIndex != copyPage) return@LaunchedEffect
    val text = pageText ?: run { copyToken = 0; return@LaunchedEffect }
    clipboard.setText(AnnotatedString(text))
    showMessage(s.pageTextCopied)
    copyToken = 0
  }

  fun runSearch() {
    val q = query.trim()
    if (q.isEmpty()) return
    scope.launch {
      searching = true
      val result = withContext(Dispatchers.Default) {
        runCatching {
          val tmp = session?.tempFile
          if (tmp != null && tmp.exists()) com.nekonaru.pedeef.engine.searchPdfFile(tmp, q)
          else com.nekonaru.pedeef.engine.searchPdf(working, q, ToolContext.cacheDir)
        }.getOrNull()
      }
      if (result == null) {
        matches = null
        highlights = null
        showMessage(s.genericError)
      } else {
        matches = result.pages
        highlights = result.boxes
        matchIndex = 0
      }
      searching = false
    }
  }

  fun shareExternally() {
    scope.launch {
      val file = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        File(dir, com.nekonaru.pedeef.data.FilesStore.sanitizeName(name.removeSuffix(".pdf")) + ".pdf").apply { writeBytes(working) }
      }
      val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.files", file)
      val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      context.startActivity(Intent.createChooser(intent, null))
    }
  }

  fun saveToFiles() {
    // Capture now: a tab switch during the save must not mark another tab as saved.
    val savingTabId = com.nekonaru.pedeef.ui.viewer.DocumentTabs.activeId
    scope.launch {
      val saved = withContext(Dispatchers.IO) {
        runCatching {
          val public = com.nekonaru.pedeef.data.PublicFiles.root(context)
          val dir = public ?: com.nekonaru.pedeef.data.FilesStore.root(context)
          val base = com.nekonaru.pedeef.data.FilesStore.sanitizeName(name.removeSuffix(".pdf").ifEmpty { "document" })
          val file = com.nekonaru.pedeef.data.FilesStore.saveBytes(dir, null, base, "pdf", working)
          (if (public != null) s.savedToDownload else s.savedToApp) + ": " + file.name
        }.getOrNull()
      }
      if (saved == null) {
        showMessage(s.genericError)
        return@launch
      }
      persisted = true
      com.nekonaru.pedeef.ui.ViewerPayload.persisted = true
      com.nekonaru.pedeef.ui.viewer.DocumentTabs.markPersisted(savingTabId)
      showMessage(saved)
    }
  }

  fun printPdf() {
    scope.launch(Dispatchers.IO) { com.nekonaru.pedeef.engine.printPdf(context, working, name) }
  }

  val outline by produceState<List<Pair<String, Int>>>(initialValue = emptyList(), working) {
    value = withContext(Dispatchers.IO) {
      runCatching { com.nekonaru.pedeef.engine.readOutline(working) }.getOrDefault(emptyList())
    }
  }
  var outlineOrder by remember(working) { mutableStateOf(outline) }
  LaunchedEffect(outline) { outlineOrder = outline }

  val n = sizes?.size ?: 0
  val currentPage = if (n > 0) (if (spread) firstVisible * 2 + 1 else firstVisible + 1).coerceIn(1, n) else 0
  LaunchedEffect(firstVisible, spread, n) {
    if (n <= 0) return@LaunchedEffect
    // Both pages of a pair are on screen, but never past the last page.
    val first = firstVisible * (if (spread) 2 else 1) + 1
    val second = first + 1
    pagesSeen = pagesSeen + first + if (spread && second <= n) setOf(second) else emptySet()
  }
  LaunchedEffect(showSelect, currentPage) {
    if (!showSelect) return@LaunchedEffect
    selectText = ""
    selectText = withContext(Dispatchers.Default) {
      runCatching {
        val tmp = session?.tempFile
        if (tmp != null) com.nekonaru.pedeef.engine.extractPageText(tmp, currentPage - 1) else ""
      }.getOrDefault("")
    }
  }

  Scaffold(
    topBar = {
      AnimatedVisibility(
        visible = controlsVisible,
        enter = slideInVertically(initialOffsetY = { -it }, animationSpec = tween(motion.medium)) + androidx.compose.animation.fadeIn(tween(motion.medium)),
        exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = tween(motion.short)) + androidx.compose.animation.fadeOut(tween(motion.short)),
      ) {
      Column(Modifier.pointerInput(Unit) { detectTapGestures { poke() } }) {
        TopAppBar(
          title = { Text(name, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
          navigationIcon = { IconButton(onClick = { leaveViewer() }) { Icon(Icons.Default.ArrowBack, contentDescription = s.back) } },
          colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
          ),
          actions = {
            TextButton(onClick = { poke(); zoomLevel = (zoomLevel + 1) % 3 }) {
              Text("${(zoomFactor * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = {
              poke()
              // During a scheduled night the button is a session override; otherwise it is the saved setting.
              if (scheduledNight) nightOverride = !effectiveNight
              else { nightOverride = null; onToggleNightMode() }
            }) {
              Icon(
                if (effectiveNight) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = s.nightMode,
              )
            }
            Box {
              IconButton(onClick = { poke(); menuExpanded = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = s.more)
              }
              DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false; poke() }) {
                if (outline.isNotEmpty()) {
                  DropdownMenuItem(text = { Text(s.bookmarks) }, onClick = { menuExpanded = false; showBookmarks = true })
                }
                if (!persisted) {
                  DropdownMenuItem(text = { Text(s.saveToFiles) }, onClick = { menuExpanded = false; saveToFiles() })
                }
                DropdownMenuItem(text = { Text(s.pageThumbs) }, onClick = { menuExpanded = false; showThumbs = true; gridThumbs = false; poke() })
                DropdownMenuItem(text = { Text(s.thumbnails) }, onClick = { menuExpanded = false; showThumbs = true; gridThumbs = true; poke() })
                DropdownMenuItem(text = { Text(s.hideThumbs) }, enabled = showThumbs, onClick = { menuExpanded = false; showThumbs = false; poke() })
                DropdownMenuItem(text = { Text(s.spread) }, enabled = readingMode != "single", onClick = { menuExpanded = false; spread = !spread; poke() })
                DropdownMenuItem(
                  text = { Text(s.keepControls) },
                  trailingIcon = { Checkbox(checked = keepControls, onCheckedChange = { keepControls = it; poke() }) },
                  onClick = { keepControls = !keepControls; poke() },
                )
                DropdownMenuItem(
                  text = { Text(if (currentPage in readerBookmarks) s.removeBookmark else s.addBookmark) },
                  enabled = n > 0,
                  onClick = {
                    menuExpanded = false
                    scope.launch {
                      readerBookmarks = withContext(Dispatchers.IO) {
                        com.nekonaru.pedeef.data.UserBookmarks.toggle(context, resumeKey, currentPage)
                      }
                    }
                    showMessage(s.savedTo)
                    poke()
                  },
                )
                DropdownMenuItem(text = { Text(s.readerBookmarks) }, onClick = { menuExpanded = false; showReaderBookmarks = true; poke() })
                DropdownMenuItem(text = { Text(s.tapLinks) }, onClick = { menuExpanded = false; showLinks = true; poke() })
                DropdownMenuItem(text = { Text(s.selectText) }, enabled = n > 0, onClick = { menuExpanded = false; showSelect = true; poke() })
                DropdownMenuItem(text = { Text(s.textReflow) }, onClick = { menuExpanded = false; showText = true; poke() })
                listOf(100 to 0, 125 to 1, 150 to 2).forEach { (label, level) ->
                  DropdownMenuItem(text = { Text("$label%  -  ${s.zoomPreset}") }, onClick = { menuExpanded = false; zoomLevel = level; poke() })
                }
                DropdownMenuItem(text = { Text(s.rotatePage) }, enabled = n > 0, onClick = {
                  menuExpanded = false
                  val first = (currentPage - 1).coerceAtLeast(0)
                  // In spread mode both visible pages are rotated, since either one may be the target.
                  val targets = if (spread) listOf(first, first + 1).filter { it < n } else listOf(first)
                  var next = rotations
                  targets.forEach { i -> next = next + (i to (((next[i] ?: 0) + 90) % 360)) }
                  rotations = next
                  poke()
                })
                DropdownMenuItem(text = { Text(s.readingStats) }, enabled = n > 0, onClick = {
                  menuExpanded = false
                  showMessage("${s.pageName} $currentPage / $n  -  ${s.readingStats}: ${pagesSeen.size}")
                  poke()
                })
                DropdownMenuItem(text = { Text(s.documentInfo) }, onClick = { menuExpanded = false; showDocInfo = true; poke() })
                DropdownMenuItem(text = { Text(s.fillForm) }, enabled = n > 0, onClick = { menuExpanded = false; showForm = true; poke() })
                DropdownMenuItem(text = { Text(s.addNote) }, enabled = n > 0, onClick = { menuExpanded = false; showNote = true; poke() })
                DropdownMenuItem(text = { Text(s.print) }, onClick = { menuExpanded = false; printPdf() })
                DropdownMenuItem(text = { Text(s.copyPageText) }, enabled = n > 0, onClick = {
                  menuExpanded = false
                  copyPage = (currentPage - 1).coerceAtLeast(0)
                  speakToken = 0
                  if (!speaker.speaking) speaking = false
                  copyToken++
                  pageTextIndex = copyPage
                })
                DropdownMenuItem(text = { Text(if (speaking) s.stopSpeech else s.speakPage) }, enabled = n > 0, onClick = {
                  menuExpanded = false
                  if (speaking) { speaker.stop(); speaking = false }
                  else {
                    speaking = true
                    speakPage = (currentPage - 1).coerceAtLeast(0)
                    copyToken = 0
                    speakToken++
                    pageTextIndex = speakPage
                  }
                })
                DropdownMenuItem(text = { Text(s.openAnother) }, onClick = { menuExpanded = false; tabPicker.launch("application/pdf") })
                DropdownMenuItem(
                  text = { Text(com.nekonaru.pedeef.tools.toolById("organize")?.title(s === com.nekonaru.pedeef.i18n.Id) ?: s.more) },
                  enabled = n > 0,
                  onClick = {
                    menuExpanded = false
                    // The tool reads the handed document, so the viewer payload is not involved.
                    com.nekonaru.pedeef.ui.ToolInput.set(working, name)
                    onEditPages()
                  },
                )
                DropdownMenuItem(text = { Text(s.openElsewhere) }, onClick = { menuExpanded = false; shareExternally() })
              }
            }
          },
        )
        // Open document tabs: switch without leaving the viewer.
        val docTabs = com.nekonaru.pedeef.ui.viewer.DocumentTabs.tabs
        if (docTabs.size > 1) {
          Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            docTabs.forEachIndexed { i, tab ->
              androidx.compose.material3.FilterChip(
                selected = tab.id == com.nekonaru.pedeef.ui.viewer.DocumentTabs.activeId,
                onClick = {
                  if (tab.id != com.nekonaru.pedeef.ui.viewer.DocumentTabs.activeId) {
                    com.nekonaru.pedeef.ui.viewer.DocumentTabs.setPage(com.nekonaru.pedeef.ui.viewer.DocumentTabs.activeId, currentPage)
                    com.nekonaru.pedeef.ui.viewer.DocumentTabs.open(tab.name, tab.bytes, tab.persisted)
                    // Continue a tab where it was left, unless it was on the first page.
                    com.nekonaru.pedeef.ui.ViewerPayload.startPage = tab.lastPage.takeIf { it > 1 } ?: 0
                    com.nekonaru.pedeef.ui.ViewerPayload.set(tab.bytes, tab.name, tab.persisted)
                  }
                },
                label = { Text(tab.name, maxLines = 1) },
                trailingIcon = {
                  Icon(
                    Icons.Outlined.Close,
                    contentDescription = s.cancel,
                    modifier = Modifier.size(16.dp).clickable {
                      val wasActive = tab.id == com.nekonaru.pedeef.ui.viewer.DocumentTabs.activeId
                      val remains = com.nekonaru.pedeef.ui.viewer.DocumentTabs.close(i)
                      if (!remains) leaveViewer()
                      else if (wasActive) {
                        val next = com.nekonaru.pedeef.ui.viewer.DocumentTabs.tabs.last()
                        com.nekonaru.pedeef.ui.ViewerPayload.startPage = next.lastPage.takeIf { it > 1 } ?: 0
                        com.nekonaru.pedeef.ui.ViewerPayload.set(next.bytes, next.name, next.persisted)
                      }
                    },
                  )
                },
              )
            }
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
          OutlinedTextField(
            value = query,
            onValueChange = { query = it; poke() },
            placeholder = { Text(s.viewerSearchHint) },
            singleLine = true,
            shape = RoundedCornerShape(com.nekonaru.pedeef.ui.theme.Dimens.ControlRadius),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
            trailingIcon = { IconButton(onClick = { runSearch() }) { Icon(Icons.Default.Search, contentDescription = s.search) } },
            modifier = Modifier.weight(1f).padding(bottom = 6.dp),
          )
        }
        if (searching) {
          Row(Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) { CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp)) }
        }
        val m = matches
        if (m != null) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)) {
            Text(
              if (m.isEmpty()) s.textNotFound else "${s.searchResults} ${matchIndex + 1}/${m.size}",
              style = MaterialTheme.typography.bodyMedium,
              color = if (m.isEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
            )
            if (m.isNotEmpty()) {
              IconButton(onClick = { showMatchList = true }) { Icon(Icons.Default.List, contentDescription = s.searchResults) }
              IconButton(onClick = { matchIndex = (matchIndex - 1 + m.size) % m.size; scrollToPage(m[matchIndex]) }) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = s.prevMatch) }
              IconButton(onClick = { matchIndex = (matchIndex + 1) % m.size; scrollToPage(m[matchIndex]) }) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = s.nextMatch) }
              IconButton(onClick = { matches = null; highlights = null; query = "" }) { Icon(Icons.Outlined.Close, contentDescription = s.cancel) }
            }
          }
          if (snippet.isNotEmpty()) {
            Text(
              snippet,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
          }
        }
        if (autoDecrypt is AutoDecrypt.Ok) {
          Text(s.decryptNotice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp))
        }
      }
      }
    },
  ) { padding ->
    BoxWithConstraints(
      Modifier
        .fillMaxSize()
        .pointerInput(Unit) { detectTapGestures { poke() } }
        .padding(padding)
        .background(pageBackground),
    ) {
      val viewport = maxWidth
      // Two pages share the width in spread mode.
      // Two pages share the width in spread mode, minus the gap between them.
      val pageViewport = if (spread) (viewport - 8.dp) / 2 else viewport
      val pageWidthPx = com.nekonaru.pedeef.ui.kit.RenderMath.targetPageWidth(pageViewport.value, zoomFactor, density)
      // Warm the cache for the pages just outside the viewport so scrolling does not wait on a render.
      LaunchedEffect(firstVisible, session, pageWidthPx, spread, n, listState.isScrollInProgress) {
        val s = session ?: return@LaunchedEffect
        if (n <= 0) return@LaunchedEffect
        // Only warm the cache while the list is still, so prefetch never competes with visible pages.
        if (listState.isScrollInProgress) return@LaunchedEffect
        val around = if (spread) {
          listOf(firstVisible * 2 - 2, firstVisible * 2 - 1, firstVisible * 2 + 2, firstVisible * 2 + 3)
        } else {
          listOf(firstVisible - 1, firstVisible + 1, firstVisible + 2)
        }
        s.prefetch(around.filter { it in 0 until n }, pageWidthPx)
      }
      if (sizes == null) {
        if (sizesFailed || sessionFailed) {
          Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(s.cannotOpenPdf)
            TextButton(onClick = onBack) { Text(s.back) }
          }
        } else {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
        return@BoxWithConstraints
      }
      // Scroll the pages horizontally only when zoomed in; overlays stay pinned to the viewport.
      val pageScroll = rememberScrollState()
      Box(
        Modifier
          .fillMaxSize()
          .pointerInput(gesturesEnabled, zoomFactor, spread, n) {
            // Swipe only at fit zoom, where the page is not horizontally scrollable.
            if (!gesturesEnabled || zoomFactor > 1f || n <= 0) return@pointerInput
            var drag = 0f
            detectHorizontalDragGestures(
              onDragStart = { drag = 0f },
              onHorizontalDrag = { _, amount -> drag += amount },
              onDragEnd = {
                if (kotlin.math.abs(drag) > 80f) {
                  // Read the live scroll index: the captured page would be stale after a manual scroll.
                  val first = listState.firstVisibleItemIndex
                  val base = if (spread) first * 2 else first
                  val step = if (spread) 2 else 1
                  val target = (base + if (drag < 0) step else -step).coerceIn(0, n - 1)
                  scrollToPage(target)
                }
                drag = 0f
              },
              onDragCancel = { drag = 0f },
            )
          }
          .then(if (zoomFactor > 1f) Modifier.horizontalScroll(pageScroll) else Modifier),
      ) {
        LazyColumn(
          state = listState,
          contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          if (spread) {
            items((sizes.size + 1) / 2) { pair ->
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PageItem(session, pair * 2, sizes[pair * 2], pageViewport, zoomFactor, pageWidthPx, matches?.contains(pair * 2) == true, highlights?.get(pair * 2) ?: emptyList(), effectiveNight, rotations[pair * 2] ?: 0)
                if (pair * 2 + 1 < sizes.size) PageItem(session, pair * 2 + 1, sizes[pair * 2 + 1], pageViewport, zoomFactor, pageWidthPx, matches?.contains(pair * 2 + 1) == true, highlights?.get(pair * 2 + 1) ?: emptyList(), effectiveNight, rotations[pair * 2 + 1] ?: 0)
              }
            }
          } else {
            items(sizes.size, key = { it }) { i ->
              Box(Modifier.animateItem()) {
                PageItem(session, i, sizes[i], pageViewport, zoomFactor, pageWidthPx, matches?.contains(i) == true, highlights?.get(i) ?: emptyList(), effectiveNight, rotations[i] ?: 0)
              }
            }
          }
        }
      }
      // A quiet page counter that opens the thumbnails: visible progress without a toolbar.
      AnimatedVisibility(
        visible = controlsVisible,
        enter = androidx.compose.animation.fadeIn(tween(motion.medium)) + slideInVertically(initialOffsetY = { it / 2 }, animationSpec = tween(motion.medium)),
        exit = androidx.compose.animation.fadeOut(tween(motion.short)),
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = Dimens.Lg),
      ) {
        Surface(
          onClick = { poke(); showThumbs = true; gridThumbs = true },
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
          shadowElevation = 3.dp,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
              "$currentPage / $n",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Box(
              Modifier
                .padding(start = 10.dp)
                .width(56.dp)
                .height(4.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(2.dp)),
            ) {
              Box(
                Modifier
                  .fillMaxWidth(if (n <= 0) 0f else (currentPage.toFloat() / n).coerceIn(0f, 1f))
                  .height(4.dp)
                  .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp)),
              )
            }
          }
        }
      }
      // Bookmarks are presented as a draggable bottom sheet.
      if (showBookmarks) {
        ModalBottomSheet(onDismissRequest = { showBookmarks = false }) {
          Column {
            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp), modifier = Modifier.weight(1f, fill = false)) {
              itemsIndexed(outlineOrder) { index, item ->
                val (title, page) = item
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { scrollToPage(page); showBookmarks = false }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                  Icon(Icons.Default.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(title, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(start = 10.dp).weight(1f))
                  IconButton(onClick = { outlineOrder = outlineOrder.swap(index, index - 1) }, enabled = index > 0) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = null)
                  }
                  IconButton(onClick = { outlineOrder = outlineOrder.swap(index, index + 1) }, enabled = index < outlineOrder.lastIndex) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                  }
                }
              }
            }
            TextButton(onClick = {
              scope.launch {
                val spec = outlineOrder.joinToString("\n") { (title, page) ->
                  val clean = title.replace(Regex("[,;\\n\\r]"), " ").take(80)
                  "${page + 1}=$clean"
                }
                val result = withContext(Dispatchers.Default) {
                  runCatching { com.nekonaru.pedeef.engine.setBookmarks(working, spec) }.getOrNull()
                }
                if (result != null) {
                  val saved = withContext(Dispatchers.IO) {
                    runCatching {
                      val root = com.nekonaru.pedeef.data.PublicFiles.root(context) ?: com.nekonaru.pedeef.data.FilesStore.root(context)
                      com.nekonaru.pedeef.data.FilesStore.saveBytes(root, null, name.removeSuffix(".pdf") + "-bookmarked", "pdf", result)
                    }.getOrNull()
                  }
                  withContext(Dispatchers.Main) {
                    if (saved != null) { payload = result; showMessage(s.savedTo) } else showMessage(s.genericError)
                  }
                } else withContext(Dispatchers.Main) { showMessage(s.genericError) }
              }
            }, modifier = Modifier.padding(horizontal = 16.dp)) { Text(s.outlineReorder) }
          }
        }
      }
      if (showForm) {
        ModalBottomSheet(onDismissRequest = { showForm = false }) {
          Column(Modifier.fillMaxWidth().padding(horizontal = Dimens.Xl, vertical = Dimens.Md)) {
            Text(s.fillForm, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (formLoading) CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(top = Dimens.Md).size(20.dp))
            else if (formFields.isEmpty()) Text(s.noFormFields, modifier = Modifier.padding(top = Dimens.Md))
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
              items(formFields.size) { i ->
                val key = formFields[i].first
                OutlinedTextField(
                  value = formEdits[key].orEmpty(),
                  onValueChange = { v -> formEdits = formEdits + (key to v) },
                  label = { Text(key) },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm),
                )
              }
            }
            if (formFields.isNotEmpty()) {
              TextButton(onClick = {
                val original = formFields.toMap()
                val changed = formEdits.filter { (k, v) -> original[k] != v }
                if (changed.isEmpty()) { showForm = false; return@TextButton }
                val json = kotlinx.serialization.json.JsonObject(changed.mapValues { kotlinx.serialization.json.JsonPrimitive(it.value) }).toString()
                scope.launch {
                  val updated = withContext(Dispatchers.Default) {
                    runCatching { com.nekonaru.pedeef.engine.fillFormFromJson(working, json) }.getOrNull()
                  }
                  if (updated == null) {
                    showMessage(s.genericError)
                  } else {
                    // Keep the reader on the same page across the reload.
                    com.nekonaru.pedeef.ui.ViewerPayload.startPage = currentPage
                    payload = updated
                    com.nekonaru.pedeef.ui.ViewerPayload.set(updated, name, persisted = false, keepSize = true)
                    persisted = false
                    com.nekonaru.pedeef.ui.viewer.DocumentTabs.updateBytes(com.nekonaru.pedeef.ui.viewer.DocumentTabs.activeId, updated)
                    showForm = false
                    showMessage(s.editedInMemory)
                  }
                }
              }) { Text(s.apply) }
            }
          }
        }
      }
      if (showNote) {
        ModalBottomSheet(onDismissRequest = { showNote = false }) {
          Column(Modifier.fillMaxWidth().padding(horizontal = Dimens.Xl, vertical = Dimens.Md)) {
            Text(s.addNote, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
              value = noteText,
              onValueChange = { noteText = it },
              label = { Text(s.addNote) },
              modifier = Modifier.fillMaxWidth().padding(top = Dimens.Md),
            )
            TextButton(
              enabled = noteText.isNotBlank(),
              onClick = {
                val body = noteText
                scope.launch {
                  val updated = withContext(Dispatchers.Default) {
                    runCatching { com.nekonaru.pedeef.engine.stickyNote(working, currentPage, body) }.getOrNull()
                  }
                  if (updated == null) {
                    showMessage(s.genericError)
                  } else {
                    com.nekonaru.pedeef.ui.ViewerPayload.startPage = currentPage
                    payload = updated
                    com.nekonaru.pedeef.ui.ViewerPayload.set(updated, name, persisted = false, keepSize = true)
                    persisted = false
                    com.nekonaru.pedeef.ui.viewer.DocumentTabs.updateBytes(com.nekonaru.pedeef.ui.viewer.DocumentTabs.activeId, updated)
                    noteText = ""
                    showNote = false
                    showMessage(s.editedInMemory)
                  }
                }
              },
            ) { Text(s.apply) }
          }
        }
      }
      if (showDocInfo) {
        ModalBottomSheet(onDismissRequest = { showDocInfo = false }) {
          Column(Modifier.fillMaxWidth().padding(horizontal = Dimens.Xl, vertical = Dimens.Md).padding(bottom = Dimens.Xl)) {
            Text(s.documentInfo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(docInfo, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = Dimens.Md))
          }
        }
      }
      if (showMatchList) {
        val m = matches.orEmpty()
        ModalBottomSheet(onDismissRequest = { showMatchList = false }) {
          Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Dimens.Xl, vertical = Dimens.Md)) {
            Text(s.searchResults, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            m.forEachIndexed { i, page ->
              TextButton(onClick = {
                matchIndex = i
                scrollToPage(page)
                showMatchList = false
                poke()
              }) { Text("${s.pageName} ${page + 1}", color = if (i == matchIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) }
            }
          }
        }
      }
      if (showLinks) {
        ModalBottomSheet(onDismissRequest = { showLinks = false }) {
          Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Dimens.Xl, vertical = Dimens.Md)) {
            Text(s.tapLinks, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (webLinks.isEmpty() && internalLinks.isEmpty()) Text(s.textNotFound, modifier = Modifier.padding(top = Dimens.Md))
            internalLinks.forEach { (from, to) ->
              TextButton(onClick = { scrollToPage(to - 1); showLinks = false; poke() }) {
                Text("${s.pageName} $from  ->  ${s.pageName} $to")
              }
            }
            webLinks.forEach { (page, url) ->
              val isWeb = url.startsWith("http://", true) || url.startsWith("https://", true)
              TextButton(onClick = {
                // Only plain web links are opened. Other schemes are copied instead of being
                // handed to an arbitrary app.
                if (isWeb) {
                  runCatching {
                    context.startActivity(
                      Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                  }
                  showLinks = false
                } else {
                  clipboard.setText(AnnotatedString(url))
                  showMessage(s.pageTextCopied)
                }
              }) { Text("${s.pageName} $page  -  $url", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
          }
        }
      }
      if (showSelect) {
        ModalBottomSheet(onDismissRequest = { showSelect = false }) {
          Column(Modifier.fillMaxWidth().padding(horizontal = Dimens.Xl, vertical = Dimens.Md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("${s.selectText}  -  ${s.pageName} $currentPage", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
              IconButton(onClick = {
                scrollToPage((if (spread) currentPage - 3 else currentPage - 2).coerceAtLeast(0)); poke()
              }, enabled = currentPage > 1) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = s.prevMatch) }
              IconButton(onClick = {
                scrollToPage((if (spread) currentPage + 1 else currentPage).coerceAtMost(n - 1)); poke()
              }, enabled = if (spread) currentPage + 1 < n else currentPage < n) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = s.nextMatch) }
            }
            androidx.compose.foundation.text.selection.SelectionContainer {
              Text(
                selectText,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = Dimens.Md).heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
              )
            }
          }
        }
      }
      if (showReaderBookmarks) {
        ModalBottomSheet(onDismissRequest = { showReaderBookmarks = false }) {
          Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Dimens.Xl, vertical = Dimens.Md)) {
            Text(s.readerBookmarks, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (readerBookmarks.isEmpty()) Text(s.filesEmpty, modifier = Modifier.padding(top = Dimens.Md))
            readerBookmarks.forEach { page ->
              TextButton(onClick = { scrollToPage(page - 1); showReaderBookmarks = false; poke() }) {
                Text("${s.pageName} $page")
              }
            }
          }
        }
      }
      if (showText) {
        ModalBottomSheet(onDismissRequest = { showText = false }) {
          Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Dimens.Xl, vertical = Dimens.Md)) {
            Text(s.textReflow, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(reflowText, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = Dimens.Md))
          }
        }
      }
      // Bottom page indicator + optional thumbnail strip
      AnimatedVisibility(
        visible = controlsVisible,
        enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(motion.medium)) + androidx.compose.animation.fadeIn(tween(motion.medium)),
        exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(motion.short)) + androidx.compose.animation.fadeOut(tween(motion.short)),
      ) {
      Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)) {
        if (showThumbs && sizes != null) {
          androidx.compose.animation.AnimatedVisibility(
            visible = showThumbs,
            enter = androidx.compose.animation.expandVertically() + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(160)),
            exit = androidx.compose.animation.shrinkVertically() + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(110)),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.padding(bottom = 8.dp).width(340.dp).heightIn(max = 320.dp),
            ) {
              if (gridThumbs) {
                LazyVerticalGrid(
                  columns = GridCells.Adaptive(64.dp),
                  contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp),
                ) {
                  items(sizes.size, key = { it }) { i -> ThumbItem(session, i, i == currentPage - 1, effectiveNight) { scrollToPage(i) } }
                }
              } else {
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                  items(sizes.size, key = { it }) { i -> ThumbItem(session, i, i == currentPage - 1, effectiveNight) { scrollToPage(i) } }
                }
              }
            }
          }
        }
        Surface(
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          shape = RoundedCornerShape(18.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
            IconButton(onClick = { scrollToPage(if (spread) (currentPage - 3).coerceAtLeast(0) else (currentPage - 2).coerceAtLeast(0)) }, enabled = currentPage > 1) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = s.prevMatch) }
            AnimatedContent(
              targetState = if (spread && n > 1) String.format(java.util.Locale.ROOT, s.pagePair, currentPage, (currentPage + 1).coerceAtMost(n)) else String.format(java.util.Locale.ROOT, s.progressPage, currentPage, n),
              transitionSpec = { androidx.compose.animation.fadeIn(tween(motion.short)) togetherWith androidx.compose.animation.fadeOut(tween(motion.short)) },
              label = "pageIndicator",
            ) { label -> Text(label, style = MaterialTheme.typography.labelLarge) }
            IconButton(onClick = { scrollToPage(if (spread) (currentPage + 1).coerceAtMost(n - 1) else currentPage.coerceAtMost(n - 1)) }, enabled = if (spread) currentPage + 1 < n else currentPage < n) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = s.nextMatch) }
          }
        }
      }
      }
    }
  }
}

@Composable
internal fun PageItem(session: PdfRenderSession?, index: Int, size: Pair<Int, Int>, viewport: androidx.compose.ui.unit.Dp, zoomFactor: Float, targetWidthPx: Int, isMatch: Boolean, highlights: List<android.graphics.RectF> = emptyList(), nightMode: Boolean = false, rotation: Int = 0) {
  val s = LocalPedeefStrings.current
  var failed by remember(session, index, targetWidthPx) { mutableStateOf(false) }
  val image by produceState<android.graphics.Bitmap?>(initialValue = null, session, index, targetWidthPx, zoomFactor) {
    value = null
    failed = false
    val active = session ?: return@produceState
    value = active.render(index, targetWidthPx)
    // A real failure gets a message instead of a spinner that never ends.
    failed = value == null
  }
  val ratio = size.first.toFloat() / size.second.toFloat()
  val shownRatio = if (rotation % 180 == 90) 1f / ratio else ratio
  // Pages fade in as their bitmap arrives, which keeps fast scrolling from flashing white.
  val imageAlpha by androidx.compose.animation.core.animateFloatAsState(
    targetValue = if (image != null) 1f else 0f,
    animationSpec = tween(180),
    label = "pageFade",
  )
  // A soft pulse reads as "loading" better than a spinner on a full page.
  // It only exists while the page is missing, so a rendered page stops the frame clock.
  val pulse = if (image == null) loadingPulse() else 1f
  Box(Modifier.width(viewport * zoomFactor).aspectRatio(shownRatio)) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      // The slot already has the displayed ratio. The inner box keeps the page's own ratio so
      // the image fills it exactly before rotation instead of shrinking to fit both axes.
      val turned = rotation % 180 == 90
      val innerW = if (turned) maxHeight else maxWidth
      val innerH = if (turned) maxWidth else maxHeight
      Box(Modifier.size(innerW, innerH).graphicsLayer { rotationZ = rotation.toFloat() }) {
    Surface(
      shape = RoundedCornerShape(4.dp),
      color = androidx.compose.ui.graphics.Color.White,
      border = if (isMatch) {
        androidx.compose.foundation.BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
      } else {
        null
      },
      modifier = Modifier.fillMaxSize(),
    ) {
      val bmp = image
      if (bmp != null) {
        Image(bmp.asImageBitmap(), contentDescription = "${s.pageName} ${index + 1}", colorFilter = if (nightMode) androidx.compose.ui.graphics.ColorFilter.colorMatrix(invertColors) else null, modifier = Modifier.fillMaxSize().alpha(imageAlpha))
      } else if (failed) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(s.cannotOpenPdf, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
        }
      } else {
        Box(
          Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = pulse))
            .semantics { contentDescription = "${s.pageName} ${index + 1}: ${s.runBusy}" },
        )
      }
    }
    if (highlights.isNotEmpty()) {
      androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        for (h in highlights) {
          drawRect(
            color = androidx.compose.ui.graphics.Color(0xFFFFD54F).copy(alpha = 0.45f),
            topLeft = Offset(h.left * this.size.width, h.top * this.size.height),
            size = Size((h.right - h.left) * this.size.width, (h.bottom - h.top) * this.size.height),
          )
        }
      }
    }
      }
    }
  }
}

@Composable
private fun ThumbItem(session: PdfRenderSession?, index: Int, selected: Boolean, nightMode: Boolean = false, onClick: () -> Unit) {
  val s = LocalPedeefStrings.current
  val image by produceState<android.graphics.Bitmap?>(initialValue = null, session, index) {
    value = null
    val active = session ?: return@produceState
    value = active.render(index, com.nekonaru.pedeef.ui.kit.RenderMath.ThumbnailWidth)
  }
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clickable(onClick = onClick)
      .padding(2.dp),
  ) {
    Box(
      Modifier
        .size(52.dp)
        .border(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
        .clip(RoundedCornerShape(8.dp))
        .background(androidx.compose.ui.graphics.Color.White),
      contentAlignment = Alignment.Center,
    ) {
      val bmp = image
      if (bmp != null) {
        Image(bmp.asImageBitmap(), contentDescription = "${s.pageName} ${index + 1}", colorFilter = if (nightMode) androidx.compose.ui.graphics.ColorFilter.colorMatrix(invertColors) else null, contentScale = androidx.compose.ui.layout.ContentScale.Fit, modifier = Modifier.fillMaxSize())
      } else {
        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
      }
    }
    Text("${index + 1}", style = MaterialTheme.typography.labelSmall, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
  }
}

private fun <T> List<T>.swap(a: Int, b: Int): List<T> {
  if (a < 0 || b < 0 || a >= size || b >= size) return this
  return toMutableList().apply { val t = this[a]; this[a] = this[b]; this[b] = t }
}

/** Repeating alpha for a loading placeholder. Leaves composition with its caller. */
@Composable
private fun loadingPulse(): Float {
  val pulse by androidx.compose.animation.core.rememberInfiniteTransition(label = "pagePulse").animateFloat(
    initialValue = 0.3f,
    targetValue = 0.7f,
    animationSpec = androidx.compose.animation.core.infiniteRepeatable(
      animation = tween(900),
      repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
    ),
    label = "pagePulseAlpha",
  )
  return pulse
}
