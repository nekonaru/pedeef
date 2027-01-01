package com.nekonaru.pedeef.ui.files

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.data.FilesStore
import com.nekonaru.pedeef.data.FileEntry
import com.nekonaru.pedeef.data.PublicFiles
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.kit.EmptyState
import com.nekonaru.pedeef.ui.kit.Btn
import com.nekonaru.pedeef.ui.kit.LocalSnackbar
import com.nekonaru.pedeef.ui.kit.LocalSnackbarAction
import com.nekonaru.pedeef.ui.kit.PaperCard
import com.nekonaru.pedeef.ui.kit.PedeefChip
import com.nekonaru.pedeef.ui.kit.PedeefTopBar
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.tools.ToolContext
import com.nekonaru.pedeef.engine.readCapped
import com.nekonaru.pedeef.ui.kit.rememberPageImage
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Button
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private fun fileName(path: String): String = path.substringAfterLast('/').substringAfterLast('\\')

private fun relPath(root: File, dir: File): String {
  val r = root.canonicalFile.path
  val d = dir.canonicalFile.path
  if (d == r) return ""
  return d.removePrefix(r + File.separator).replace(File.separatorChar, '/')
}

private fun iconFor(entry: FileEntry) = when {
  entry.isDir -> Icons.Default.Folder
  entry.name.endsWith(".pdf", true) -> Icons.Default.Article
  Regex("\\.(jpg|jpeg|png)$", RegexOption.IGNORE_CASE).matches(entry.name) -> Icons.Default.Image
  else -> Icons.Default.InsertDriveFile
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesScreen(
  onOpenViewer: (ByteArray, String) -> Unit,
  hidePreview: Boolean = false,
  onCompare: (ByteArray, String, ByteArray, String) -> Unit = { _, _, _, _ -> },
  initialDir: String? = null,
  onInitialDirUsed: () -> Unit = {},
) {
  val s = LocalPedeefStrings.current
  // (language is handled by the localizer; no other per-locale branches here)
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
  val showMessage = LocalSnackbar.current ?: { _: String -> Unit }
  val showAction = LocalSnackbarAction.current
  val privateRoot = remember { FilesStore.root(context) }
  var granted by remember { mutableStateOf(PublicFiles.hasAccess(context)) }
  // The app-wide storage gate guarantees access, except on Android 10 which has no grant.
  val root = remember(granted) {
    if (granted) PublicFiles.root(context) ?: privateRoot else privateRoot
  }
  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    granted = PublicFiles.hasAccess(context)
    if (granted) scope.launch(Dispatchers.IO) { PublicFiles.migrateOnceSuspended(context) }
  }

  var currentDir by remember(root) { mutableStateOf(root) }
  // A folder picked on Home opens here, once.
  LaunchedEffect(initialDir, root) {
    val requested = initialDir ?: return@LaunchedEffect
    val opened = withContext(Dispatchers.IO) {
      val dir = java.io.File(requested)
      val target = runCatching { dir.canonicalPath }.getOrNull()
      val base = runCatching { root.canonicalPath }.getOrNull()
      // Separator-aware: a sibling like PedeefBackup is not inside Pedeef.
      val inside = target != null && base != null && (target == base || target.startsWith(base + java.io.File.separator))
      if (dir.isDirectory && inside) {
        withContext(Dispatchers.Main) { currentDir = dir }
        true
      } else false
    }
    if (!opened) {
      // A stale chip is dropped instead of silently opening the root.
      withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.RecentFolders.remove(context, requested) }
      showMessage(s.genericError)
    }
    onInitialDirUsed()
  }
  var queryInput by remember { mutableStateOf("") }
  var query by remember { mutableStateOf("") }
  // Debounce: a tree walk per keystroke is wasted work on large folders.
  LaunchedEffect(queryInput) {
    kotlinx.coroutines.delay(250)
    query = queryInput
  }
  var refreshTick by remember { mutableStateOf(0) }
  var sort by remember { mutableStateOf("name") } // name | recent | size | extension
  var smart by remember { mutableStateOf("all") } // all | recent | starred | large | pdf | images
  var showBin by remember { mutableStateOf(false) }
  var showRename by remember { mutableStateOf(false) }
  var renamePattern by remember { mutableStateOf("document-{n}") }
  var showTags by remember { mutableStateOf(false) }
  var tagInput by remember { mutableStateOf("") }
  var showSaveSearch by remember { mutableStateOf(false) }
  var searchName by remember { mutableStateOf("") }
  var showStorage by remember { mutableStateOf(false) }
  var storageGroups by remember { mutableStateOf<Map<String, List<java.io.File>>>(emptyMap()) }
  var showDuplicates by remember { mutableStateOf(false) }
  var tagFilter by remember { mutableStateOf("") }
  var savedSearches by remember { mutableStateOf(emptyList<com.nekonaru.pedeef.data.SavedSearch>()) }
  LaunchedEffect(Unit) {
    val loaded = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.SavedSearches.load(context) }
    if (savedSearches.isEmpty()) savedSearches = loaded
  }
  var sortProfiles by remember { mutableStateOf(emptyList<com.nekonaru.pedeef.data.SortProfile>()) }
  LaunchedEffect(Unit) {
    val loaded = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.SortProfiles.load(context) }
    if (sortProfiles.isEmpty()) sortProfiles = loaded
  }
  var showSortProfile by remember { mutableStateOf(false) }
  var profileName by remember { mutableStateOf("") }
  var showActivity by remember { mutableStateOf(false) }
  var showDeepSearch by remember { mutableStateOf(false) }
  var deepQuery by remember { mutableStateOf("") }
  var deepHits by remember { mutableStateOf<List<com.nekonaru.pedeef.data.IndexHit>>(emptyList()) }
  var deepBusy by remember { mutableStateOf(false) }
  var copyTarget by remember { mutableStateOf<java.io.File?>(null) }
  var previewTarget by remember { mutableStateOf<FileEntry?>(null) }
  var previewBytes by remember { mutableStateOf<ByteArray?>(null) }
  var previewFailed by remember { mutableStateOf(false) }
  var copyFolders by remember { mutableStateOf<List<java.io.File>>(emptyList()) }
  LaunchedEffect(copyTarget) {
    if (copyTarget == null) return@LaunchedEffect
    copyFolders = withContext(Dispatchers.IO) {
      root.walkTopDown().filter { it.isDirectory }.take(100).toList()
    }
  }
  var duplicateGroups by remember { mutableStateOf<List<List<FileEntry>>>(emptyList()) }
  val tagMap by androidx.compose.runtime.produceState<Map<String, List<String>>>(emptyMap(), com.nekonaru.pedeef.data.FileTags.version) {
    value = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.FileTags.load(context) }
  }
  val tagColors by androidx.compose.runtime.produceState<Map<String, String>>(emptyMap(), com.nekonaru.pedeef.data.TagColors.version) {
    value = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.TagColors.load(context) }
  }
  var selectionMode by remember { mutableStateOf(false) }
  var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
  var starred by remember { mutableStateOf(emptySet<String>()) }
  var starredTouched by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    val loaded = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.Starred.load(context).toSet() }
    // A toggle during the read wins over the older disk snapshot.
    if (!starredTouched) starred = loaded
  }
  var showNewFolder by remember { mutableStateOf(false) }
  var renameTarget by remember { mutableStateOf<FileEntry?>(null) }
  var renameText by remember { mutableStateOf("") }
  var renameError by remember { mutableStateOf<String?>(null) }
  var deleteTarget by remember { mutableStateOf<FileEntry?>(null) }
  var moveTarget by remember { mutableStateOf<FileEntry?>(null) }
  var moveError by remember { mutableStateOf<String?>(null) }
  var busy by remember { mutableStateOf(false) }
  var comparing by remember { mutableStateOf(false) }
  var refreshing by remember { mutableStateOf(false) }

  val items by produceState<List<FileEntry>?>(initialValue = null, currentDir, query, refreshTick, sort, com.nekonaru.pedeef.data.FilesStore.version) {
    try {
      value = withContext(Dispatchers.IO) {
        val raw = if (query.isBlank()) FilesStore.list(currentDir) else FilesStore.search(root, query)
        when (sort) {
          "recent" -> raw.sortedWith(compareByDescending<FileEntry> { it.isDir }.thenByDescending { it.modified })
          "size" -> raw.sortedWith(compareByDescending<FileEntry> { it.isDir }.thenByDescending { it.size })
          "extension" -> raw.sortedWith(compareByDescending<FileEntry> { it.isDir }.thenBy { it.name.lowercase(java.util.Locale.getDefault()).substringAfterLast('.', "") }.thenBy { it.name.lowercase(java.util.Locale.getDefault()) })
          else -> raw.sortedWith(compareByDescending<FileEntry> { it.isDir }.thenBy { it.name.lowercase(java.util.Locale.getDefault()) })
        }
      }
    } finally {
      // Ends the refresh indicator whether the reload succeeded, was empty or threw.
      refreshing = false
    }
  }

  LaunchedEffect(showStorage) {
    if (!showStorage) return@LaunchedEffect
    storageGroups = withContext(Dispatchers.IO) {
      root.walkTopDown().filter { it.isFile }.take(10_000).toList()
        .groupBy { it.name.substringAfterLast('.', "other").lowercase() }
    }
  }
  LaunchedEffect(showDuplicates, items) {
    if (!showDuplicates) return@LaunchedEffect
    val list = items ?: emptyList()
    duplicateGroups = withContext(Dispatchers.IO) {
      list.filter { !it.isDir }.take(200)
        .groupBy { runCatching { com.nekonaru.pedeef.engine.sha256OfFile(it.file) }.getOrDefault(it.file.absolutePath) }
        .values.filter { it.size > 1 }
    }
  }

  val folders by produceState<List<java.io.File>>(initialValue = emptyList(), moveTarget, refreshTick) {
    value = withContext(Dispatchers.IO) {
      if (moveTarget == null) emptyList()
      else runCatching { root.walkTopDown().filter { it.isDirectory }.take(500).toList() }.getOrDefault(emptyList())
    }
  }

  // What is actually on screen, used by both the list and Select all.
  val visibleList: List<FileEntry>? = items?.let { list ->
    val shown = when (smart) {
      "starred" -> list.filter { it.file.absolutePath in starred }
      "large" -> list.filter { it.size > 10L * 1024 * 1024 }
      "pdf" -> list.filter { it.name.endsWith(".pdf", true) }
      "images" -> list.filter { Regex("\\.(jpg|jpeg|png)$", RegexOption.IGNORE_CASE).matches(it.name) }
      "recent" -> list.sortedByDescending { it.modified }.take(30)
      else -> list
    }
    if (tagFilter.isBlank()) shown else shown.filter { tagFilter in tagMap[it.file.absolutePath].orEmpty() }
  }

  fun shareFile(entry: FileEntry) {
    if (entry.isDir) return // folders do not get shared; sharing a folder would grant read access to its files
    val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.files", entry.file)
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = FilesStore.mimeOf(entry.name)
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, null))
  }

  fun exportCopy(entry: FileEntry, target: Uri) {
    scope.launch {
      busy = true
      try {
        val ok = withContext(Dispatchers.IO) {
          runCatching {
            val out = context.contentResolver.openOutputStream(target) ?: return@runCatching false
            // Stream instead of holding the whole file in memory.
            out.use { stream -> entry.file.inputStream().use { input -> input.copyTo(stream) } }
            true
          }.getOrDefault(false)
        }
        showMessage(if (ok) s.done else s.genericError)
      } finally {
        busy = false
      }
    }
  }

  var exportTargetHolder by remember { mutableStateOf<FileEntry?>(null) }
  val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
    androidx.activity.result.contract.ActivityResultContracts.CreateDocument("*/*"),
  ) { uri -> uri?.let { u -> exportTargetHolder?.let { entry -> exportCopy(entry, u) } } }

  fun openEntry(entry: FileEntry) {
    if (entry.isDir) {
      currentDir = entry.file
      query = ""
      queryInput = ""
      scope.launch(Dispatchers.IO) { com.nekonaru.pedeef.data.RecentFolders.add(context, entry.file.absolutePath) }
      return
    }
    if (entry.name.endsWith(".pdf", true)) {
      busy = true
      scope.launch {
        val bytes = withContext(Dispatchers.IO) { runCatching { entry.file.inputStream().use { it.readCapped(200L * 1024 * 1024) } }.getOrNull() }
        busy = false
        if (bytes != null) onOpenViewer(bytes, entry.name) else showMessage(s.fileTooLarge)
      }
      return
    }
    shareFile(entry)
  }

  Scaffold(
    topBar = {
      Column {
        PedeefTopBar(
          title = if (selectionMode) "${selected.size} ${s.selected}" else s.filesTitle,
          subtitle = if (!selectionMode && currentDir != root) relPath(root, currentDir) else null,
          navigationIcon = when {
            selectionMode -> ({ IconButton(onClick = { selectionMode = false; selected = emptySet() }) { Icon(Icons.Default.Close, contentDescription = s.cancel) } })
            currentDir != root -> ({ IconButton(onClick = { currentDir = currentDir.parentFile ?: root }) { Icon(Icons.Default.ArrowBack, contentDescription = s.back) } })
            else -> null
          },
          actions = {
            if (selectionMode) {
              IconButton(onClick = {
                // Select what is visible, not files hidden by a filter.
                val visible = visibleList.orEmpty().map { it.file.absolutePath }.toSet()
                selected = if (selected.containsAll(visible) && visible.isNotEmpty()) emptySet() else visible
              }) { Icon(Icons.Default.SelectAll, contentDescription = s.selectAll) }
              IconButton(onClick = {
                val chosen = selected
                scope.launch(Dispatchers.IO) {
                  val removed = HashSet<String>()
                  // Remember where each file came from, so Undo restores it to the same folder.
                  val trashed = ArrayList<Pair<java.io.File, java.io.File>>()
                  for (path in chosen) {
                    val source = runCatching { java.io.File(path) }.getOrNull() ?: continue
                    val parent = source.parentFile ?: continue
                    // Collect the contents before trashing; the walk afterwards would be empty.
                    val contained = if (source.isDirectory) {
                      source.walkTopDown().filter { it.isFile }.map { it.absolutePath }.toSet()
                    } else setOf(path)
                    val copy = com.nekonaru.pedeef.data.RecycleBin.trashTo(context, root, source)
                    if (copy != null) {
                      trashed.add(copy to parent)
                      removed.addAll(contained)
                    }
                  }
                  val next = com.nekonaru.pedeef.data.Starred.remove(context, removed)
                  runCatching { com.nekonaru.pedeef.data.SearchIndex.remove(context, removed) }
                  withContext(Dispatchers.Main) {
                    starred = next.toSet(); selectionMode = false; selected = emptySet(); refreshTick++
                    if (trashed.isNotEmpty()) {
                      showAction?.invoke(s.recycleBin, s.restore) {
                        // App scope: the action must work even after leaving this screen.
                        com.nekonaru.pedeef.ui.kit.AppScope.launch {
                          trashed.forEach { (copy, parent) -> com.nekonaru.pedeef.data.RecycleBin.restore(context, parent, copy) }
                        }
                      }
                    }
                  }
                }
              }) { Icon(Icons.Default.Delete, contentDescription = s.delete) }
            }
            var sortMenu by remember { mutableStateOf(false) }
            Box {
              IconButton(onClick = { sortMenu = true }) { Icon(Icons.Default.Sort, contentDescription = s.sortName) }
              DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                listOf("name" to s.sortName, "recent" to s.sortDate, "size" to s.sortSize, "extension" to s.sortExt).forEach { (key, label) ->
                  DropdownMenuItem(text = { Text(label) }, onClick = { sort = key; sortMenu = false })
                }
              }
            }
            if (!selectionMode) IconButton(onClick = { selectionMode = true }) { Icon(Icons.Default.Checklist, contentDescription = s.selectAll) }
            if (selectionMode && selected.isNotEmpty()) {
              IconButton(onClick = {
                scope.launch(Dispatchers.IO) {
                  val files = selected.mapNotNull { path -> runCatching { java.io.File(path) }.getOrNull() }.filter { it.isFile }
                  if (files.sumOf { it.length() } > 256L * 1024 * 1024) {
                    withContext(Dispatchers.Main) { showMessage(s.fileTooLarge) }
                    return@launch
                  }
                  val zipped = runCatching {
                    com.nekonaru.pedeef.engine.zipFiles(files.map { com.nekonaru.pedeef.engine.Named(it.name, it.readBytes()) })
                  }.getOrNull()
                  if (zipped != null) com.nekonaru.pedeef.data.FilesStore.saveBytes(root, null, "selection", "zip", zipped)
                  withContext(Dispatchers.Main) { showMessage(if (zipped == null) s.genericError else s.exportZip) }
                }
              }) { Icon(Icons.Default.SaveAlt, contentDescription = s.exportZip) }
              IconButton(onClick = { showRename = true }) { Icon(Icons.Default.Edit, contentDescription = s.batchRename) }
              IconButton(onClick = { copyTarget = root }) { Icon(Icons.Default.ContentCopy, contentDescription = s.copyToFolder) }
              IconButton(onClick = {
                scope.launch(Dispatchers.IO) {
                  selected.forEach { path ->
                    runCatching {
                      val file = java.io.File(path)
                      if (file.name.endsWith(".pdf", true)) {
                        com.nekonaru.pedeef.engine.printPdf(context, file.readBytes(), file.name)
                      }
                    }
                  }
                  withContext(Dispatchers.Main) { showMessage(s.done) }
                }
              }) { Icon(Icons.Default.Print, contentDescription = s.printSelected) }
              if (selected.size == 2) {
                val pair = selected.sorted().map { java.io.File(it) }
                val bothPdfs = pair.all { it.isFile && it.name.endsWith(".pdf", true) }
                IconButton(
                  enabled = bothPdfs && !comparing,
                  onClick = {
                    comparing = true
                    scope.launch {
                      // Both documents are held in memory at once, so the cap covers the pair.
                      val cap = 64L * 1024 * 1024
                      val first = withContext(Dispatchers.IO) {
                        runCatching { pair[0].inputStream().use { it.readCapped(cap) } }.getOrNull()
                      }
                      val second = withContext(Dispatchers.IO) {
                        val left = cap - (first?.size ?: 0)
                        if (left <= 0) null else runCatching { pair[1].inputStream().use { it.readCapped(left) } }.getOrNull()
                      }
                      comparing = false
                      if (first == null || second == null) {
                        showMessage(s.fileTooLarge)
                      } else {
                        onCompare(first, pair[0].name, second, pair[1].name)
                      }
                    }
                  },
                ) { Icon(Icons.Default.Compare, contentDescription = s.compareSideBySide) }
              }
            }
            var moreMenu by remember { mutableStateOf(false) }
            Box {
              IconButton(onClick = { moreMenu = true }) { Icon(Icons.Default.MoreVert, contentDescription = s.more) }
              DropdownMenu(expanded = moreMenu, onDismissRequest = { moreMenu = false }) {
                DropdownMenuItem(
                  text = { Text(s.tags) },
                  leadingIcon = { Icon(Icons.Default.Label, contentDescription = null) },
                  onClick = { moreMenu = false; showTags = true },
                )
                if (!selectionMode) {
                  DropdownMenuItem(
                    text = { Text(s.searchInside) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    onClick = { moreMenu = false; showDeepSearch = true },
                  )
                  DropdownMenuItem(
                    text = { Text(s.fileActivity) },
                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
                    onClick = { moreMenu = false; showActivity = true },
                  )
                  DropdownMenuItem(
                    text = { Text(s.saveProfile) },
                    leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) },
                    onClick = { moreMenu = false; showSortProfile = true },
                  )
                  DropdownMenuItem(
                    text = { Text(s.storageBreakdown) },
                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                    onClick = { moreMenu = false; showStorage = true },
                  )
                  DropdownMenuItem(
                    text = { Text(s.duplicateResolver) },
                    leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                    onClick = { moreMenu = false; showDuplicates = true },
                  )
                  DropdownMenuItem(
                    text = { Text(s.recycleBin) },
                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                    onClick = { moreMenu = false; showBin = true },
                  )
                }
                DropdownMenuItem(
                  text = { Text(s.newFolder) },
                  leadingIcon = { Icon(Icons.Default.CreateNewFolder, contentDescription = null) },
                  onClick = { moreMenu = false; showNewFolder = true },
                )
              }
            }
          },
        )
        OutlinedTextField(
          value = queryInput,
          onValueChange = { queryInput = it },
          placeholder = { Text(s.searchInFolder) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          singleLine = true,
          shape = androidx.compose.foundation.shape.RoundedCornerShape(percent = 50),
          colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        )
        TextButton(onClick = { showSaveSearch = true }, modifier = Modifier.padding(horizontal = 12.dp)) { Text(s.saveSearch) }
        Row(
          Modifier.fillMaxWidth().padding(horizontal = 16.dp).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
            "all" to s.filesTitle,
            "recent" to s.smartRecent,
            "starred" to s.smartStarred,
            "large" to s.smartLarge,
            "pdf" to s.smartPdf,
            "images" to s.smartImages,
          ).forEach { (key, label) ->
            PedeefChip(selected = smart == key, onClick = { smart = key }, label = label)
          }
          // A tag filter is only set from the Tags dialog, so it needs a visible way out.
          if (tagFilter.isNotEmpty()) {
            PedeefChip(
              selected = true,
              onClick = { tagFilter = "" },
              label = tagFilter,
              trailingIcon = Icons.Default.Close,
              trailingIconDescription = s.cancel,
            )
          }
        }
        if (savedSearches.isNotEmpty()) {
          Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            savedSearches.forEach { saved ->
              PedeefChip(selected = query == saved.query && smart == saved.filter, onClick = { query = saved.query; queryInput = saved.query; smart = saved.filter }, label = saved.name)
            }
          }
        }
        if (sortProfiles.isNotEmpty()) {
          Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            sortProfiles.forEach { profile ->
              PedeefChip(selected = sort == profile.sort && smart == profile.filter, onClick = { sort = profile.sort; smart = profile.filter }, label = profile.name)
            }
          }
        }
      }
    },
  ) { padding ->
    Box(Modifier.fillMaxSize().padding(padding)) {
      if (busy) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return@Box
      }
      val tagged = visibleList
      if (tagged == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return@Box
      }
      androidx.compose.material3.pulltorefresh.PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = { refreshing = true; refreshTick++ },
      ) {
      if (tagged.isEmpty()) {
        // Inside the refresh box, so an empty folder can be refreshed too.
        EmptyState(Icons.Default.Folder, s.filesEmpty, s.noResultsBody, Modifier.fillMaxSize())
      } else
      LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items(tagged, key = { entry -> entry.file.absolutePath }) { entry ->
          // Swipe like a native list: right to star, left to delete (with Undo).
          val swipeState = androidx.compose.material3.rememberSwipeToDismissBoxState()
          val entryRef = androidx.compose.runtime.rememberUpdatedState(entry)
          val selectionRef = androidx.compose.runtime.rememberUpdatedState(selectionMode)
          // The action runs once per settled swipe, never inside the drag predicate:
          // confirmValueChange is called on every pointer move past the threshold.
          LaunchedEffect(swipeState.currentValue, swipeState.targetValue) {
            val settled = swipeState.currentValue
            if (settled != swipeState.targetValue || settled == androidx.compose.material3.SwipeToDismissBoxValue.Settled) return@LaunchedEffect
            val current = entryRef.value
            when (settled) {
              androidx.compose.material3.SwipeToDismissBoxValue.StartToEnd -> {
                if (!selectionRef.value && !current.isDir) {
                  haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                  starredTouched = true
                  scope.launch(Dispatchers.IO) {
                    val next = com.nekonaru.pedeef.data.Starred.toggle(context, current.file.absolutePath).toSet()
                    withContext(Dispatchers.Main) { starred = next }
                  }
                }
              }
              androidx.compose.material3.SwipeToDismissBoxValue.EndToStart -> {
                if (!selectionRef.value) {
                  haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                  deleteTarget = current
                }
              }
              else -> Unit
            }
            // Put the row back: the action itself never removes it.
            swipeState.reset()
          }
          androidx.compose.material3.SwipeToDismissBox(
            state = swipeState,
            modifier = Modifier.animateItem(),
            backgroundContent = {
              val direction = swipeState.dismissDirection
              val fromStart = direction == androidx.compose.material3.SwipeToDismissBoxValue.StartToEnd
              val active = direction != androidx.compose.material3.SwipeToDismissBoxValue.Settled
              val starredNow = entry.file.absolutePath in starred
              Row(
                Modifier
                  .fillMaxSize()
                  .background(
                    when {
                      !active -> androidx.compose.ui.graphics.Color.Transparent
                      fromStart -> MaterialTheme.colorScheme.secondaryContainer
                      else -> MaterialTheme.colorScheme.errorContainer
                    },
                  )
                  .padding(horizontal = 20.dp),
                horizontalArrangement = if (fromStart) Arrangement.Start else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (active) {
                  Icon(
                    if (fromStart) (if (starredNow) Icons.Default.StarBorder else Icons.Default.Star) else Icons.Default.Delete,
                    contentDescription = if (fromStart) (if (starredNow) s.unstar else s.star) else s.delete,
                    tint = if (fromStart) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
              }
            },
            enableDismissFromStartToEnd = !selectionMode && !entry.isDir,
            enableDismissFromEndToStart = !selectionMode,
          ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            // Opaque, or the swipe background icons show through the row.
            modifier = Modifier.fillMaxWidth()
              .background(MaterialTheme.colorScheme.surface)
              .clip(RoundedCornerShape(14.dp)).combinedClickable(
              onClick = {
                if (selectionMode) {
                  val path = entry.file.absolutePath
                  selected = if (path in selected) selected - path else selected + path
                } else {
                  openEntry(entry)
                }
              },
              // Native habit: long press starts a multi selection.
              onLongClick = {
                selectionMode = true
                selected = selected + entry.file.absolutePath
              },
            ).padding(horizontal = 10.dp, vertical = 10.dp),
          ) {
            if (!hidePreview) {
              Box(
                Modifier.size(40.dp).background(
                  if (entry.isDir) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                  RoundedCornerShape(12.dp),
                ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  iconFor(entry),
                  contentDescription = null,
                  tint = if (entry.isDir) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
              Text(entry.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
              Row(verticalAlignment = Alignment.CenterVertically) {
                val tags = tagMap[entry.file.absolutePath].orEmpty()
                tags.take(3).forEach { tag ->
                  val hex = tagColors[tag]
                  val dot = runCatching { if (hex != null) androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor("#$hex")) else null }.getOrNull()
                  if (dot != null) Box(Modifier.padding(end = 3.dp).size(7.dp).background(dot, androidx.compose.foundation.shape.CircleShape))
                }
                Text(
                  (if (entry.isDir) ((if (entry.count >= 10_000) "10,000+ " else "${entry.count} ") + (if (entry.count == 1) s.fileOne else s.fileMany)) else com.nekonaru.pedeef.ui.kit.fmtSize(entry.size)),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            if (!entry.isDir) {
              IconButton(onClick = {
                starredTouched = true
                scope.launch(Dispatchers.IO) {
                  val next = com.nekonaru.pedeef.data.Starred.toggle(context, entry.file.absolutePath).toSet()
                  withContext(Dispatchers.Main) { starred = next }
                }
              }) {
                Icon(if (entry.file.absolutePath in starred) Icons.Default.Star else Icons.Default.StarBorder, contentDescription = if (entry.file.absolutePath in starred) s.unstar else s.star)
              }
            } else {
              Box(Modifier.size(48.dp))
            }
            var menu by remember(entry.file.path) { mutableStateOf(false) }
            Box {
              IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, contentDescription = s.more) }
              DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(s.rename) }, leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }, onClick = { menu = false; renameError = null; renameTarget = entry; renameText = entry.name })
                DropdownMenuItem(text = { Text(s.moveTo) }, leadingIcon = { Icon(Icons.Default.DriveFileMove, contentDescription = null) }, onClick = { menu = false; moveError = null; moveTarget = entry })
                if (!entry.isDir) {
                  DropdownMenuItem(text = { Text(s.share) }, leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) }, onClick = { menu = false; shareFile(entry) })
                  // "Hide previews" must hide the real preview, not only the icon.
                  if (entry.name.endsWith(".pdf", true) && !hidePreview) {
                    DropdownMenuItem(text = { Text(s.preview) }, leadingIcon = { Icon(Icons.Default.Article, contentDescription = null) }, onClick = {
                      menu = false
                      previewTarget = entry
                      previewBytes = null
                      previewFailed = false
                      scope.launch {
                        val bytes = withContext(Dispatchers.IO) { runCatching { entry.file.inputStream().use { it.readCapped(200L * 1024 * 1024) } }.getOrNull() }
                        // Ignore a late read when another file is being previewed now.
                        if (previewTarget == entry) {
                          if (bytes == null) previewFailed = true else previewBytes = bytes
                        }
                      }
                    })
                  }
                  DropdownMenuItem(text = { Text(s.exportTo) }, leadingIcon = { Icon(Icons.Default.SaveAlt, contentDescription = null) }, onClick = { menu = false; exportTargetHolder = entry; exportLauncher.launch(entry.name) })
                  DropdownMenuItem(text = { Text(s.readingList) }, leadingIcon = { Icon(Icons.Default.Bookmarks, contentDescription = null) }, onClick = {
                    menu = false
                    scope.launch(Dispatchers.IO) {
                      com.nekonaru.pedeef.data.ReadingList.add(context, entry.file.absolutePath)
                      withContext(Dispatchers.Main) { showMessage(s.done) }
                    }
                  })
                }
                DropdownMenuItem(text = { Text(s.delete) }, leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) }, onClick = { menu = false; deleteTarget = entry })
              }
            }
          }
          }
        }
      }
      }
    }
  }

  // New folder dialog
  if (showNewFolder) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showNewFolder = false },
      title = { Text(s.newFolder) },
      text = { OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text(s.folderName) }, singleLine = true) },
      confirmButton = {
        TextButton(onClick = {
          val folderName = name
          showNewFolder = false
          scope.launch(Dispatchers.IO) {
            runCatching { FilesStore.createFolder(root, currentDir, folderName) }
            withContext(Dispatchers.Main) { refreshTick++ }
          }
        }) { Text(s.ok) }
      },
      dismissButton = { TextButton(onClick = { showNewFolder = false }) { Text(s.cancel) } },
    )
  }

  // Copy to folder
  copyTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { copyTarget = null },
      title = { Text(s.copyToFolder) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          copyFolders.forEach { dir ->
            // The root is the source location, so it cannot be the destination.
            TextButton(onClick = { copyTarget = dir }, enabled = dir != root) { Text(dir.absolutePath.removePrefix(root.absolutePath)) }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          scope.launch(Dispatchers.IO) {
            selected.forEach { path ->
              runCatching {
                val source = java.io.File(path)
                val chosen = copyTarget ?: return@forEach
                if (chosen.absolutePath == root.absolutePath) return@forEach
                // Copying a folder into its own subtree would walk forever as it writes.
                val srcPath = source.canonicalPath
                val dstPath = chosen.canonicalPath
                if (dstPath == srcPath || dstPath.startsWith(srcPath + java.io.File.separator)) return@forEach
                val dest = java.io.File(chosen, source.name)
                if (!dest.exists()) source.copyTo(dest)
              }
            }
            com.nekonaru.pedeef.data.ActivityLog.add(context, "copy", target.name)
            withContext(Dispatchers.Main) { copyTarget = null; selectionMode = false; selected = emptySet(); refreshTick++ }
          }
        }) { Text(s.copyToFolder) }
      },
      dismissButton = { TextButton(onClick = { copyTarget = null }) { Text(s.cancel) } },
    )
  }

  // Search inside documents, using the local text index.
  if (showDeepSearch) {
    AlertDialog(
      onDismissRequest = { showDeepSearch = false },
      title = { Text(s.searchInside) },
      text = {
        Column {
          OutlinedTextField(
            value = deepQuery,
            onValueChange = { deepQuery = it },
            singleLine = true,
            placeholder = { Text(s.searchHint) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          )
          Button(
            onClick = {
              scope.launch {
                deepBusy = true
                val q = deepQuery
                deepHits = withContext(Dispatchers.IO) {
                  // Index a bounded number of documents, then search the stored text.
                  val candidates = root.walkTopDown().filter { it.isFile && it.name.endsWith(".pdf", true) }.take(50).toList()
                  runCatching { com.nekonaru.pedeef.data.SearchIndex.indexAll(context, candidates) }
                  com.nekonaru.pedeef.data.SearchIndex.search(context, q)
                }
                deepBusy = false
              }
            },
            enabled = deepQuery.trim().length >= 2 && !deepBusy,
            modifier = Modifier.padding(top = 8.dp),
          ) { Text(s.search) }
          if (deepBusy) CircularProgressIndicator(Modifier.padding(top = 8.dp).size(20.dp), strokeWidth = 2.dp)
          Column(Modifier.verticalScroll(rememberScrollState())) {
            deepHits.forEach { hit ->
              TextButton(onClick = {
                scope.launch {
                  val file = java.io.File(hit.path)
                  val bytes = withContext(Dispatchers.IO) { runCatching { file.inputStream().use { it.readCapped(200L * 1024 * 1024) } }.getOrNull() } ?: return@launch
                  com.nekonaru.pedeef.ui.ViewerPayload.startPage = hit.page
                  showDeepSearch = false
                  onOpenViewer(bytes, file.name)
                }
              }) {
                Column(Modifier.fillMaxWidth()) {
                  Text(fileName(hit.path), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text("${s.pageName} ${hit.page}: ${hit.snippet}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
              }
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { showDeepSearch = false }) { Text(s.ok) } },
    )
  }

  // Activity
  if (showActivity) {
    // Disk stays off the composition: loaded once when the dialog opens.
    val entries by androidx.compose.runtime.produceState(emptyList<com.nekonaru.pedeef.data.ActivityEntry>(), showActivity) {
      if (showActivity) value = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.ActivityLog.load(context) }
    }
    AlertDialog(
      onDismissRequest = { showActivity = false },
      title = { Text(s.fileActivity) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          if (entries.isEmpty()) Text(s.filesEmpty)
          entries.take(50).forEach { entry ->
            Text("${entry.action}  -  ${entry.target}", style = MaterialTheme.typography.bodySmall)
          }
        }
      },
      confirmButton = { TextButton(onClick = { showActivity = false }) { Text(s.ok) } },
    )
  }

  // Sort profile
  if (showSortProfile) {
    AlertDialog(
      onDismissRequest = { showSortProfile = false },
      title = { Text(s.saveProfile) },
      text = { OutlinedTextField(value = profileName, onValueChange = { profileName = it }, singleLine = true, label = { Text(s.profileName) }) },
      confirmButton = {
        TextButton(onClick = {
          if (profileName.isNotBlank()) {
            val name = profileName.trim()
            val currentSort = sort
            val currentFilter = smart
            scope.launch(Dispatchers.IO) {
              val next = com.nekonaru.pedeef.data.SortProfiles.add(
                context,
                com.nekonaru.pedeef.data.SortProfile("p-${System.currentTimeMillis()}", name, currentSort, currentFilter),
              )
              withContext(Dispatchers.Main) { sortProfiles = next }
            }
          }
          profileName = ""
          showSortProfile = false
        }) { Text(s.ok) }
      },
      dismissButton = { TextButton(onClick = { showSortProfile = false }) { Text(s.cancel) } },
    )
  }

  // Quick preview: first page rendered from the same session machinery as the viewer.
  previewTarget?.let { entry ->
    ModalBottomSheet(onDismissRequest = { previewTarget = null; previewBytes = null }) {
      // Scrollable: a landscape page plus the title must still fit a short screen.
      Column(
        Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = Dimens.Lg)
          .padding(bottom = Dimens.Xl),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(iconFor(entry), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
          }
          Column(Modifier.padding(start = Dimens.Md).weight(1f)) {
            Text(entry.name, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
              "${com.nekonaru.pedeef.ui.kit.fmtSize(entry.size)}  -  ${s.pageName} 1",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        val bytes = previewBytes
        if (bytes == null) {
          Box(Modifier.fillMaxWidth().padding(top = 16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
          val image = rememberPageImage(bytes, 0, 900, ToolContext.cacheDir) { previewFailed = true }
          if (image != null) {
            PaperCard(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Md)) {
              androidx.compose.foundation.Image(
                image,
                contentDescription = entry.name,
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).padding(Dimens.Sm),
              )
            }
          } else if (previewFailed) {
            Text(s.cannotOpenPdf, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
          } else {
            Box(Modifier.fillMaxWidth().padding(top = 16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
          }
          Btn(
            text = s.open,
            onClick = { previewTarget = null; previewBytes = null; onOpenViewer(bytes, entry.name) },
            modifier = Modifier.fillMaxWidth().padding(top = Dimens.Md),
          )
        }
      }
    }
  }

  // Tags
  if (showTags) {
    AlertDialog(
      onDismissRequest = { showTags = false; tagInput = "" },
      title = { Text(s.tags) },
      text = {
        Column {
          OutlinedTextField(value = tagInput, onValueChange = { tagInput = it.take(24) }, singleLine = true, label = { Text(s.addTag) })
          Text(s.tagColors, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          val allTags by androidx.compose.runtime.produceState(emptyList<String>(), showTags, com.nekonaru.pedeef.data.FileTags.version) {
            value = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.FileTags.allTags(context) }
          }
          allTags.forEach { tag ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              val hex = tagColors[tag]
              val dot = runCatching { if (hex != null && hex.matches(Regex("[0-9a-fA-F]{6}"))) androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor("#$hex")) else null }.getOrNull()
              if (dot != null) Box(Modifier.size(10.dp).background(dot, androidx.compose.foundation.shape.CircleShape))
              TextButton(onClick = { tagFilter = tag; showTags = false }, modifier = Modifier.weight(1f)) { Text(tag) }
              listOf("B8471F" to androidx.compose.ui.graphics.Color(0xFFB8471F), "17567E" to androidx.compose.ui.graphics.Color(0xFF17567E), "5C5E2A" to androidx.compose.ui.graphics.Color(0xFF5C5E2A)).forEach { (hex, color) ->
                IconButton(onClick = {
                  scope.launch(Dispatchers.IO) { com.nekonaru.pedeef.data.TagColors.set(context, tag, hex) }
                }) {
                  Box(Modifier.size(16.dp).background(color, androidx.compose.foundation.shape.CircleShape))
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          val tag = tagInput
          val paths = selected
          showTags = false
          tagInput = ""
          scope.launch(Dispatchers.IO) {
            // One load and one write for the whole selection.
            com.nekonaru.pedeef.data.FileTags.addTo(context, paths, tag)
            withContext(Dispatchers.Main) { showMessage(s.done) }
          }
        }, enabled = selected.isNotEmpty() && tagInput.isNotBlank()) { Text(s.addTag) }
      },
      dismissButton = { TextButton(onClick = { showTags = false }) { Text(s.cancel) } },
    )
  }

  // Save search
  if (showSaveSearch) {
    AlertDialog(
      onDismissRequest = { showSaveSearch = false },
      title = { Text(s.saveSearch) },
      text = { OutlinedTextField(value = searchName, onValueChange = { searchName = it }, singleLine = true, label = { Text(s.searchName) }) },
      confirmButton = {
        TextButton(onClick = {
          val name = searchName.trim()
          val currentQuery = queryInput
          val currentFilter = smart
          searchName = ""
          showSaveSearch = false
          if (name.isNotBlank()) {
            scope.launch(Dispatchers.IO) {
              val next = com.nekonaru.pedeef.data.SavedSearches.add(
                context,
                com.nekonaru.pedeef.data.SavedSearch("q-${System.currentTimeMillis()}", name, currentQuery, currentFilter),
              )
              withContext(Dispatchers.Main) { savedSearches = next }
            }
          }
        }) { Text(s.ok) }
      },
      dismissButton = { TextButton(onClick = { showSaveSearch = false }) { Text(s.cancel) } },
    )
  }

  // Storage breakdown
  if (showStorage) {
    AlertDialog(
      onDismissRequest = { showStorage = false },
      title = { Text(s.storageBreakdown) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          storageGroups.forEach { (ext, files) ->
            Text("$ext: ${files.size}  -  ${com.nekonaru.pedeef.ui.kit.fmtSize(files.sumOf { it.length() })}")
          }
        }
      },
      confirmButton = { TextButton(onClick = { showStorage = false }) { Text(s.ok) } },
    )
  }

  // Duplicate resolver
  if (showDuplicates) {
    AlertDialog(
      onDismissRequest = { showDuplicates = false },
      title = { Text(s.duplicateResolver) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          if (duplicateGroups.isEmpty()) Text(s.noDuplicates)
          duplicateGroups.forEach { group ->
            Text(group.first().name, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            group.drop(1).forEach { dup ->
              TextButton(onClick = {
                scope.launch(Dispatchers.IO) {
                  com.nekonaru.pedeef.data.RecycleBin.trash(context, root, dup.file)
                  withContext(Dispatchers.Main) { refreshTick++ }
                }
              }) { Text("${dup.name}  -  ${s.delete}") }
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { showDuplicates = false }) { Text(s.ok) } },
    )
  }

  // Recycle bin
  if (showBin) {
    val binned by androidx.compose.runtime.produceState(emptyList<java.io.File>(), showBin, refreshTick) {
      value = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.RecycleBin.list(context) }
    }
    AlertDialog(
      onDismissRequest = { showBin = false },
      title = { Text(s.recycleBin) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          if (binned.isEmpty()) Text(s.filesEmpty)
          binned.forEach { file ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
              Text(file.name, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
              TextButton(onClick = {
                scope.launch(Dispatchers.IO) {
                  com.nekonaru.pedeef.data.RecycleBin.restore(context, root, file)
                  withContext(Dispatchers.Main) { refreshTick++ }
                }
              }) { Text(s.restore) }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          scope.launch(Dispatchers.IO) {
            val results = com.nekonaru.pedeef.data.RecycleBin.list(context).map { file ->
              runCatching { com.nekonaru.pedeef.data.RecycleBin.restore(context, root, file) }.getOrDefault(false)
            }
            withContext(Dispatchers.Main) {
              if (results.isNotEmpty() && results.all { it }) showMessage(s.done)
              showBin = false
              refreshTick++
            }
          }
        }) { Text(s.restoreAll) }
      },
      dismissButton = {
        TextButton(onClick = {
          scope.launch(Dispatchers.IO) {
            com.nekonaru.pedeef.data.RecycleBin.empty(context)
            withContext(Dispatchers.Main) { showBin = false; refreshTick++ }
          }
        }) { Text(s.emptyBin) }
      },
    )
  }

  // Batch rename
  if (showRename) {
    AlertDialog(
      onDismissRequest = { showRename = false },
      title = { Text(s.batchRename) },
      text = {
        Column {
          Text(s.renamePattern, style = MaterialTheme.typography.bodyMedium)
          OutlinedTextField(value = renamePattern, onValueChange = { renamePattern = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
          Text(s.renamePreview, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          // The preview is the real result for the first rows, extension included.
          (items ?: emptyList()).filter { it.file.absolutePath in selected }.take(3).forEachIndexed { i, e ->
            val ext = if (e.isDir) "" else e.name.substringAfterLast('.', "").let { if (it.isEmpty()) "" else ".$it" }
            Text("${e.name} -> ${renamePattern.replace("{n}", "${i + 1}")}$ext", style = MaterialTheme.typography.bodySmall)
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          // Visible order, extension kept, off the main thread, failures reported.
          val targets = (items ?: emptyList()).map { it.file.absolutePath }.filter { it in selected }
          val pattern = renamePattern
          showRename = false
          scope.launch(Dispatchers.IO) {
            var failed = 0
            targets.forEachIndexed { index, path ->
              val file = runCatching { java.io.File(path) }.getOrNull() ?: return@forEachIndexed
              val ext = if (file.isDirectory) "" else file.name.substringAfterLast('.', "").let { if (it.isEmpty()) "" else ".$it" }
              val name = pattern.replace("{n}", "${index + 1}") + ext
              val entry = FileEntry(file.name, file, file.isDirectory, if (file.isDirectory) 0L else file.length(), file.lastModified())
              if (runCatching { FilesStore.rename(root, entry, name) }.isFailure) failed++
            }
            withContext(Dispatchers.Main) {
              selectionMode = false
              selected = emptySet()
              refreshTick++
              showMessage(if (failed == 0) s.done else s.genericError)
            }
          }
        }) { Text(s.apply) }
      },
      dismissButton = { TextButton(onClick = { showRename = false }) { Text(s.cancel) } },
    )
  }

  // Rename dialog
  renameTarget?.let { entry ->
    AlertDialog(
      onDismissRequest = { renameTarget = null },
      title = { Text(s.rename) },
      text = {
        Column {
          OutlinedTextField(value = renameText, onValueChange = { renameText = it }, singleLine = true)
          renameError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          val newName = renameText
          scope.launch(Dispatchers.IO) {
            val err = runCatching { FilesStore.rename(root, entry, newName) }.exceptionOrNull()
            if (err == null) com.nekonaru.pedeef.data.ActivityLog.add(context, "rename", newName)
            withContext(Dispatchers.Main) {
              if (err != null) renameError = s.genericError else { renameTarget = null; renameError = null; refreshTick++ }
            }
          }
        }) { Text(s.ok) }
      },
      dismissButton = { TextButton(onClick = { renameTarget = null; renameError = null }) { Text(s.cancel) } },
    )
  }

  // Delete confirmation
  deleteTarget?.let { entry ->
    com.nekonaru.pedeef.ui.kit.ConfirmDialog(
      title = s.delete,
      body = entry.name,
      confirm = s.delete,
      dismiss = s.cancel,
      danger = true,
      onConfirm = {
        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
        scope.launch(Dispatchers.IO) {
          val removed = if (entry.isDir) {
            entry.file.walkTopDown().filter { it.isFile }.map { it.absolutePath }.toSet()
          } else {
            setOf(entry.file.absolutePath)
          }
          val trashed = com.nekonaru.pedeef.data.RecycleBin.trashTo(context, root, entry.file)
          // Only drop the star and index entries when the file really left the tree.
          val next = if (trashed != null) {
            com.nekonaru.pedeef.data.ActivityLog.add(context, "trash", entry.name)
            runCatching { com.nekonaru.pedeef.data.SearchIndex.remove(context, removed) }
            com.nekonaru.pedeef.data.Starred.remove(context, removed)
          } else {
            withContext(Dispatchers.Main) { showMessage(s.genericError) }
            com.nekonaru.pedeef.data.Starred.load(context)
          }
          withContext(Dispatchers.Main) {
            starred = next.toSet(); deleteTarget = null; refreshTick++
            if (trashed != null) {
              val parent = entry.file.parentFile ?: root
              showAction?.invoke(s.recycleBin, s.restore) {
                com.nekonaru.pedeef.ui.kit.AppScope.launch {
                  com.nekonaru.pedeef.data.RecycleBin.restore(context, parent, trashed)
                }
              }
            }
          }
        }
      },
      onDismiss = { deleteTarget = null },
    )
  }

  // Move to... dialog: pick a target folder
  moveTarget?.let { entry ->
    AlertDialog(
      onDismissRequest = { moveTarget = null },
      title = { Text(s.moveTo) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          folders.forEach { f ->
            val rel = if (f == root) s.filesTitle else relPath(root, f).ifEmpty { s.filesTitle }
            Text(rel, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable {
              scope.launch(Dispatchers.IO) {
                val err = runCatching { FilesStore.moveTo(root, entry, f) }.exceptionOrNull()
                withContext(Dispatchers.Main) {
                  if (err != null) moveError = s.genericError else { moveTarget = null; refreshTick++ }
                }
              }
            }.padding(10.dp))
          }
          moveError?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) }
        }
      },
      confirmButton = { TextButton(onClick = { moveTarget = null }) { Text(s.cancel) } },
    )
  }
}
