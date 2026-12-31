package com.nekonaru.pedeef.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nekonaru.pedeef.data.FileEntry
import com.nekonaru.pedeef.data.FilesStore
import com.nekonaru.pedeef.data.Operation
import com.nekonaru.pedeef.data.OperationHistory
import com.nekonaru.pedeef.data.Pins
import com.nekonaru.pedeef.data.ReadingItem
import com.nekonaru.pedeef.data.ReadingList
import com.nekonaru.pedeef.data.ReadingPositions
import com.nekonaru.pedeef.data.RecentFiles
import com.nekonaru.pedeef.data.RecentFolders
import com.nekonaru.pedeef.data.SearchHistory
import com.nekonaru.pedeef.engine.readCapped
import com.nekonaru.pedeef.i18n.Id
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.tools.SECTIONS
import com.nekonaru.pedeef.tools.TOOLS
import com.nekonaru.pedeef.tools.Tool
import com.nekonaru.pedeef.ui.kit.EmptyState
import com.nekonaru.pedeef.ui.kit.LocalSnackbar
import com.nekonaru.pedeef.ui.kit.PaperCard
import com.nekonaru.pedeef.ui.kit.fmtSize
import com.nekonaru.pedeef.ui.kit.pressScale
import com.nekonaru.pedeef.ui.kit.rememberPressSource
import com.nekonaru.pedeef.ui.theme.BrandStyle
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.ui.theme.LocalMotionSpec
import com.nekonaru.pedeef.ui.theme.Motion
import com.nekonaru.pedeef.ui.theme.SECTION_ICONS
import com.nekonaru.pedeef.ui.theme.toolIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun HomeScreen(
  onOpenTool: (String) -> Unit,
  onScan: () -> Unit,
  onBatch: () -> Unit,
  onOpenViewer: (ByteArray, String) -> Unit,
  gridColumns: Int = 2,
  hiddenSections: Set<Int> = emptySet(),
  coachMarksDone: Boolean = false,
  onCoachDone: () -> Unit = {},
  onToggleColumns: () -> Unit = {},
  onOpenFolder: (String) -> Unit = {},
  toolView: String = "grid",
  sharedTransitionScope: SharedTransitionScope? = null,
  animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
  val s = LocalPedeefStrings.current
  val indonesian = s === Id
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val showMessage = LocalSnackbar.current ?: { _: String -> Unit }
  // One worker for reading-list writes, so two quick taps cannot persist out of order.
  val readingScope = remember { kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO.limitedParallelism(1)) }
  val pinnedIds by Pins.ids.collectAsState()
  var query by remember { mutableStateOf("") }
  var section by remember { mutableStateOf(-1) }
  var showPinOrder by remember { mutableStateOf(false) }
  var history by remember { mutableStateOf(emptyList<String>()) }
  LaunchedEffect(Unit) {
    history = withContext(Dispatchers.IO) { SearchHistory.load(context) }
  }
  var recentLoading by remember { mutableStateOf(true) }
  // Keyed on the file store version so a saved result refreshes the strip without a manual reload.
  val recent by androidx.compose.runtime.produceState<List<FileEntry>>(
    initialValue = emptyList(),
    FilesStore.version,
  ) {
    try {
      value = withContext(Dispatchers.IO) { RecentFiles.list(context) }
    } finally {
      recentLoading = false
    }
  }
  // Most used tools first, learned from the local operation history.
  val usage by androidx.compose.runtime.produceState<Map<String, Int>>(initialValue = emptyMap(), OperationHistory.version) {
    value = withContext(Dispatchers.IO) { OperationHistory.load(context).groupingBy { it.toolId }.eachCount() }
  }
  val quickPins = TOOLS.filter { it.id in pinnedIds }.sortedByDescending { usage[it.id] ?: 0 }.take(4)
  var recentFolders by remember { mutableStateOf(emptyList<String>()) }
  LaunchedEffect(FilesStore.version) {
    recentFolders = withContext(Dispatchers.IO) { RecentFolders.load(context).filter { File(it).isDirectory } }
  }
  // A greeting that fits the time of day.
  val greeting = when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
    in 5..11 -> s.goodMorning
    in 12..17 -> s.goodAfternoon
    else -> s.goodEvening
  }
  // The last document read, so Home can offer "continue reading" with one tap.
  val continueReading by androidx.compose.runtime.produceState<Pair<String, Int>?>(
    initialValue = null,
    FilesStore.version,
    ReadingPositions.version,
  ) {
    value = withContext(Dispatchers.IO) { ReadingPositions.latest(context) }
  }
  var readingList by remember { mutableStateOf(emptyList<ReadingItem>()) }
  LaunchedEffect(Unit) {
    readingList = withContext(Dispatchers.IO) { ReadingList.load(context) }
  }
  val recentOps by androidx.compose.runtime.produceState<List<Operation>>(emptyList(), OperationHistory.version) {
    value = withContext(Dispatchers.IO) { OperationHistory.load(context).take(3) }
  }
  var showReadingList by remember { mutableStateOf(false) }
  var coachDone by remember(coachMarksDone) { mutableStateOf(coachMarksDone) }
  val haptic = LocalHapticFeedback.current

  val q = query.trim().lowercase()
  fun matches(t: Tool): Boolean {
    if (section != -1 && t.section != section) return false
    if (q.isEmpty()) return true
    return "${t.titleEn} ${t.titleId} ${t.descEn} ${t.descId}".lowercase().contains(q)
  }
  val filtered = TOOLS.filter(::matches)
  val pinned = filtered.filter { it.id in pinnedIds }.sortedBy { pinnedIds.indexOf(it.id) }
  val pinnedSet = pinned.map { it.id }.toSet()
  val rest = filtered.filterNot { it.id in pinnedSet }

  androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
  // Phones follow the user's column setting; a tablet fits more cards instead of stretching three.
  val columns = when {
    toolView == "list" -> 1
    maxWidth >= 600.dp -> (maxWidth / 200.dp).toInt().coerceIn(gridColumns, 5)
    else -> gridColumns.coerceIn(2, 3)
  }
  LazyVerticalGrid(
    columns = GridCells.Fixed(columns),
    contentPadding = PaddingValues(horizontal = Dimens.ScreenGutter, vertical = Dimens.Lg),
    horizontalArrangement = Arrangement.spacedBy(Dimens.Md),
    verticalArrangement = Arrangement.spacedBy(Dimens.Md),
    modifier = Modifier.fillMaxWidth(),
  ) {
    // Masthead, search and the desk's shortcuts.
    item(span = { GridItemSpan(maxLineSpan) }) {
      Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            androidx.compose.foundation.Image(
              painter = androidx.compose.ui.res.painterResource(com.nekonaru.pedeef.R.drawable.ic_launcher_foreground),
              contentDescription = null,
              modifier = Modifier.size(40.dp),
            )
          }
          Column(Modifier.padding(start = Dimens.Md).weight(1f)) {
            Text("Pedeef", style = BrandStyle, fontSize = 28.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(greeting, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          if (toolView != "list") {
            IconButton(onClick = onToggleColumns, modifier = Modifier.size(Dimens.TouchMin)) {
              Icon(
                Icons.Default.GridView,
                contentDescription = s.gridColumns,
                modifier = Modifier.size(Dimens.IconMd),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Box(Modifier.height(Dimens.Lg))
        SearchField(
          query = query,
          onQueryChange = { query = it },
          onClear = { query = "" },
          onSearch = {
            scope.launch {
              history = withContext(Dispatchers.IO) { SearchHistory.add(context, query) }
            }
          },
          placeholder = s.searchHint,
          clearLabel = s.clearSearch,
        )
        Box(Modifier.height(Dimens.Md))
        ScanHero(onScan = onScan, title = s.scan, body = if (indonesian) "Pindai, rapikan, dan dapat dicari otomatis." else "Scan, clean up and make searchable.", badge = s.offlineBadge)
        Box(Modifier.height(Dimens.Lg))
        QuickActionRow(onBatch = onBatch, batchLabel = s.batchRun, pins = quickPins, indonesian = indonesian, onOpenTool = onOpenTool)
        if (query.isBlank() && history.isNotEmpty()) {
          SectionLabel(s.searchHistory)
          Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Dimens.Sm)) {
            history.forEach { h ->
              AssistChip(
                onClick = { query = h },
                label = { Text(h, maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                shape = RoundedCornerShape(Dimens.ControlRadius),
                colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = MaterialTheme.colorScheme.outlineVariant),
              )
            }
            AssistChip(
              onClick = {
                history = emptyList()
                scope.launch { withContext(Dispatchers.IO) { SearchHistory.clear(context) } }
              },
              label = { Text(s.clearHistory) },
              shape = RoundedCornerShape(Dimens.ControlRadius),
              colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
              border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = MaterialTheme.colorScheme.outlineVariant),
            )
          }
        }
        // Continue reading: jumps straight back into the last document at its page.
        continueReading?.let { (key, page) ->
          val name = key.substringBeforeLast('#')
          ContinueCard(
            name = name,
            page = page,
            title = s.continueReading,
            pageLabel = "${s.pageName} $page",
            onClick = {
              scope.launch {
                val size = key.substringAfterLast("#").toLongOrNull()
                // Resolve the file directly: it may not be among the five recent cards.
                val target = withContext(Dispatchers.IO) {
                  val roots = listOfNotNull(com.nekonaru.pedeef.data.PublicFiles.root(context), FilesStore.root(context))
                  val all = roots.asSequence().flatMap { r -> r.walkTopDown().take(5_000) }.filter { it.isFile }
                  all.firstOrNull { it.name == name && (size == null || it.length() == size) }
                    ?: roots.asSequence().flatMap { r -> r.walkTopDown().take(5_000) }.firstOrNull { it.isFile && it.name == name }
                } ?: return@launch
                val bytes = withContext(Dispatchers.IO) { runCatching { target.inputStream().use { it.readCapped(200L * 1024 * 1024) } }.getOrNull() }
                if (bytes == null) { showMessage(s.fileTooLarge); return@launch }
                onOpenViewer(bytes, target.name)
              }
            },
          )
        }
        if (readingList.isNotEmpty()) {
          ReadingListCard(count = readingList.size, first = File(readingList.first().path).name, title = s.readingList, onClick = { showReadingList = true })
        }
        if (query.isBlank() && recentOps.isNotEmpty()) {
          SectionLabel(s.recentOutputs)
          Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Dimens.Sm)) {
            recentOps.forEach { op ->
              AssistChip(
                onClick = { onOpenTool(op.toolId) },
                label = { Text(op.toolName, maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Article, contentDescription = null, modifier = Modifier.size(16.dp)) },
                shape = RoundedCornerShape(Dimens.ControlRadius),
                colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = MaterialTheme.colorScheme.outlineVariant),
              )
            }
          }
        }
        if (!coachDone) {
          CoachNote(
            text = s.coachTip,
            closeLabel = s.coachMarks,
            onClose = {
              coachDone = true
              onCoachDone()
            },
          )
        }
        // Recent folders: the same list Files shows, one tap to continue there.
        if (query.isBlank() && recentFolders.isNotEmpty()) {
          SectionLabel(s.recentFolders)
          Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Dimens.Sm)) {
            recentFolders.forEach { path ->
              AssistChip(
                onClick = { onOpenFolder(path) },
                label = { Text(File(path).name.ifEmpty { path }, maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp)) },
                shape = RoundedCornerShape(Dimens.ControlRadius),
                colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = MaterialTheme.colorScheme.outlineVariant),
              )
            }
            AssistChip(
              onClick = {
                recentFolders = emptyList()
                scope.launch(Dispatchers.IO) { RecentFolders.clear(context) }
              },
              label = { Text(s.clearHistory) },
              leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp)) },
              shape = RoundedCornerShape(Dimens.ControlRadius),
              colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
              border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = MaterialTheme.colorScheme.outlineVariant),
            )
          }
        }
        // Recent files strip.
        if (recentLoading && recent.isEmpty()) {
          Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Md), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = Dimens.Sm)) {
            repeat(2) { RecentSkeleton() }
          }
        }
        if (recent.isNotEmpty()) {
          SectionLabel(s.recentFiles)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(Dimens.Md)) {
            items(recent) { entry ->
              RecentCard(entry) {
                scope.launch {
                  val bytes = withContext(Dispatchers.IO) { runCatching { entry.file.inputStream().use { it.readCapped(200L * 1024 * 1024) } }.getOrNull() }
                  if (bytes != null) onOpenViewer(bytes, entry.name) else showMessage(s.fileTooLarge)
                }
              }
            }
          }
        }
        Box(Modifier.height(Dimens.Md))
        Row(
          horizontalArrangement = Arrangement.spacedBy(Dimens.Sm),
          modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
          FilterChip(
            selected = section == -1,
            onClick = { section = -1 },
            label = { Text("${s.allTools} ${TOOLS.size}") },
            shape = RoundedCornerShape(percent = 50),
            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              containerColor = MaterialTheme.colorScheme.surface,
            ),
            border = chipBorder(section == -1),
          )
          SECTIONS.forEachIndexed { i, sec ->
            if (i in hiddenSections) return@forEachIndexed
            val count = TOOLS.count { it.section == i }
            FilterChip(
              selected = section == i,
              onClick = { section = i },
              label = { Text("${if (indonesian) sec.second.second else sec.second.first} $count") },
              leadingIcon = {
                val icon = SECTION_ICONS[sec.first]
                if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
              },
              shape = RoundedCornerShape(percent = 50),
              colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.surface,
              ),
              border = chipBorder(section == i),
            )
          }
        }
      }
    }

    if (pinned.isNotEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            s.pinned.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f).padding(start = Dimens.Xs),
          )
          IconButton(onClick = { showPinOrder = true }, modifier = Modifier.size(Dimens.TouchMin)) {
            Icon(Icons.Default.Reorder, contentDescription = s.pinnedOrder, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
      items(pinned, key = { "pin-${it.id}" }) { tool ->
        ToolCard(tool, indonesian, pinnedIds, onOpenTool, compact = columns >= 3, listMode = toolView == "list", onTogglePin = { scope.launch { Pins.toggle(context, tool.id) } }, sharedTransitionScope = sharedTransitionScope, animatedVisibilityScope = animatedVisibilityScope)
      }
      item(span = { GridItemSpan(maxLineSpan) }) {
        Text(
          s.allTools.uppercase(),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = 1.1.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = Dimens.Sm, start = Dimens.Xs),
        )
      }
    }

    if (rest.isEmpty() && pinned.isEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        EmptyState(Icons.Default.Search, s.noMatches, null, Modifier.fillMaxWidth())
      }
    } else {
      itemsIndexed(rest, key = { _, tool -> tool.id }) { index, tool ->
        ToolCard(tool, indonesian, pinnedIds, onOpenTool, modifier = Modifier.staggerAppear(index), compact = columns >= 3, listMode = toolView == "list", onTogglePin = { scope.launch { Pins.toggle(context, tool.id) } }, sharedTransitionScope = sharedTransitionScope, animatedVisibilityScope = animatedVisibilityScope)
      }
    }
  }
  }

  if (showReadingList) {
    AlertDialog(
      onDismissRequest = { showReadingList = false },
      shape = MaterialTheme.shapes.extraLarge,
      title = { Text(s.readingList, style = MaterialTheme.typography.headlineSmall) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          if (readingList.isEmpty()) Text(s.filesEmpty)
          readingList.forEach { item ->
            val file = remember(item.path) { File(item.path) }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Column(Modifier.weight(1f)) {
                Text(file.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = {
                  readingScope.launch {
                    val next = when (item.status) {
                      "todo" -> "reading"
                      "reading" -> "done"
                      else -> "todo"
                    }
                    val updated = ReadingList.setStatus(context, item.path, next)
                    withContext(Dispatchers.Main) { readingList = updated }
                  }
                }) { Text(item.status, style = MaterialTheme.typography.labelSmall) }
              }
              TextButton(onClick = {
                scope.launch {
                  val bytes = withContext(Dispatchers.IO) { runCatching { file.inputStream().use { it.readCapped(200L * 1024 * 1024) } }.getOrNull() }
                  if (bytes == null) { showMessage(s.fileTooLarge); return@launch }
                  showReadingList = false
                  onOpenViewer(bytes, file.name)
                }
              }) { Text(s.open) }
              IconButton(onClick = {
                readingScope.launch {
                  val updated = ReadingList.remove(context, item.path)
                  withContext(Dispatchers.Main) { readingList = updated }
                }
              }) { Icon(Icons.Default.Close, contentDescription = s.delete) }
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { showReadingList = false }) { Text(s.ok) } },
    )
  }
  if (showPinOrder) {
    AlertDialog(
      onDismissRequest = { showPinOrder = false },
      shape = MaterialTheme.shapes.extraLarge,
      title = { Text(s.pinnedOrder, style = MaterialTheme.typography.headlineSmall) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          pinnedIds.forEachIndexed { i, id ->
            val pinnedTool = TOOLS.firstOrNull { it.id == id } ?: return@forEachIndexed
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(pinnedTool.title(indonesian), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
              IconButton(onClick = { Pins.move(context, id, -1) }, enabled = i > 0) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = s.moveUp)
              }
              IconButton(onClick = { Pins.move(context, id, 1) }, enabled = i < pinnedIds.lastIndex) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = s.moveDown)
              }
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { showPinOrder = false }) { Text(s.ok) } },
    )
  }
}

@Composable
private fun chipBorder(selected: Boolean): androidx.compose.foundation.BorderStroke =
  androidx.compose.foundation.BorderStroke(
    1.dp,
    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
  )

/** Rounded search field with a hairline that turns into the accent while focused. */
@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, onClear: () -> Unit, onSearch: () -> Unit, placeholder: String, clearLabel: String) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
    trailingIcon = {
      AnimatedVisibility(query.isNotEmpty(), enter = fadeIn() + scaleIn(initialScale = 0.8f), exit = fadeOut() + scaleOut(targetScale = 0.8f)) {
        IconButton(onClick = onClear, modifier = Modifier.size(Dimens.TouchMin)) {
          Icon(Icons.Default.Close, contentDescription = clearLabel, modifier = Modifier.size(18.dp))
        }
      }
    },
    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
    singleLine = true,
    shape = RoundedCornerShape(percent = 50),
    colors = OutlinedTextFieldDefaults.colors(
      focusedContainerColor = MaterialTheme.colorScheme.surface,
      unfocusedContainerColor = MaterialTheme.colorScheme.surface,
      focusedBorderColor = MaterialTheme.colorScheme.primary,
      unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    ),
    modifier = Modifier.fillMaxWidth(),
  )
}

/** The one focal card on Home: scan. Signal indigo, deliberately asymmetric corners. */
@Composable
private fun ScanHero(onScan: () -> Unit, title: String, body: String, badge: String) {
  val source = rememberPressSource()
  val pressed by source.collectIsPressedAsState()
  val motion = LocalMotionSpec.current
  val shift by animateDpAsState(if (pressed) 5.dp else 0.dp, motion.motion(Motion.press()), label = "heroArrow")
  val fold = MaterialTheme.colorScheme.onPrimary
  Surface(
    onClick = onScan,
    shape = RoundedCornerShape(topStart = 12.dp, topEnd = Dimens.CardRadiusLg, bottomStart = Dimens.CardRadiusLg, bottomEnd = 12.dp),
    color = MaterialTheme.colorScheme.primary,
    interactionSource = source,
    modifier = Modifier.fillMaxWidth().pressScale(source, 0.985f),
  ) {
    Box {
      // The folded page corner, clipped by the card: the document motif, kept subtle.
      Canvas(Modifier.matchParentSize()) {
        val w = size.width
        val corner = 92f
        drawPath(
          Path().apply {
            moveTo(w, 0f)
            lineTo(w, corner)
            lineTo(w - corner, 0f)
            close()
          },
          fold.copy(alpha = 0.14f),
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(Dimens.Lg)) {
        Box(
          Modifier.size(56.dp).background(fold.copy(alpha = 0.2f), RoundedCornerShape(18.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Default.DocumentScanner, contentDescription = null, tint = fold, modifier = Modifier.size(28.dp))
        }
        Column(Modifier.padding(start = Dimens.Lg).weight(1f)) {
          Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = fold)
          Text(body, style = MaterialTheme.typography.bodyMedium, color = fold.copy(alpha = 0.92f))
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = Dimens.Xs)) {
            Box(Modifier.size(6.dp).background(fold.copy(alpha = 0.85f), CircleShape))
            Text(badge, style = MaterialTheme.typography.labelSmall, color = fold.copy(alpha = 0.92f), modifier = Modifier.padding(start = 6.dp))
          }
        }
        Box(
          Modifier.size(44.dp).background(fold.copy(alpha = 0.18f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Default.ArrowForward, contentDescription = null, tint = fold, modifier = Modifier.graphicsLayer { translationX = shift.toPx() })
        }
      }
    }
  }
}

@Composable
private fun QuickActionRow(onBatch: () -> Unit, batchLabel: String, pins: List<Tool>, indonesian: Boolean, onOpenTool: (String) -> Unit) {
  Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Dimens.Sm)) {
    QuickPill(Icons.Default.AccountTree, batchLabel, primary = true, onClick = onBatch)
    pins.forEach { tool ->
      QuickPill(toolIcon(tool.id), tool.title(indonesian), primary = false, onClick = { onOpenTool(tool.id) })
    }
  }
}

@Composable
private fun QuickPill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, primary: Boolean, onClick: () -> Unit) {
  val source = rememberPressSource()
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(percent = 50),
    color = if (primary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
    border = if (primary) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    interactionSource = source,
    modifier = Modifier.pressScale(source, 0.96f),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = Dimens.Md, vertical = 9.dp),
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp), tint = if (primary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
      Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        color = if (primary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 6.dp),
      )
    }
  }
}

@Composable
private fun SectionLabel(text: String) {
  Text(
    text.uppercase(),
    style = MaterialTheme.typography.labelMedium,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = 1.1.sp,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.padding(top = Dimens.Lg, bottom = Dimens.Sm, start = Dimens.Xs),
  )
}

@Composable
private fun ContinueCard(name: String, page: Int, title: String, pageLabel: String, onClick: () -> Unit) {
  PaperCard(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(top = Dimens.Md)) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(Dimens.Md)) {
      MiniPage(width = 38.dp, height = 48.dp, accent = MaterialTheme.colorScheme.primary)
      Column(Modifier.padding(start = Dimens.Md).weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      Surface(shape = RoundedCornerShape(percent = 50), color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
          pageLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun ReadingListCard(count: Int, first: String, title: String, onClick: () -> Unit) {
  PaperCard(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(top = Dimens.Md)) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(Dimens.Md)) {
      Box(
        Modifier.size(40.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Default.Bookmarks, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(20.dp))
      }
      Column(Modifier.padding(start = Dimens.Md).weight(1f)) {
        Text("$title ($count)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(first, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      Icon(Icons.Default.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
    }
  }
}

/** A one-time tip, on a dashed note card: the stationery motif, used once. */
@Composable
private fun CoachNote(text: String, closeLabel: String, onClose: () -> Unit) {
  val color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = Dimens.Md)
      .clip(RoundedCornerShape(Dimens.CardRadius))
      .background(MaterialTheme.colorScheme.surfaceContainerLow)
      .dashBorder(color)
      .padding(start = Dimens.Lg, top = Dimens.Sm, bottom = Dimens.Sm, end = Dimens.Sm),
  ) {
    Text(text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
    IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = closeLabel, modifier = Modifier.size(18.dp)) }
  }
}

/** Dashed hairline border: paper stationery, used only on the one-time note. */
private fun Modifier.dashBorder(color: Color): Modifier = drawBehind {
  val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
    width = 1.dp.toPx(),
    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
  )
  drawRoundRect(
    color = color,
    cornerRadius = CornerRadius(Dimens.CardRadius.toPx()),
    style = stroke,
  )
}

/**
 * Fades and lifts the first few tool cards in, 22 ms apart (micro cascade).
 * Later items and reduced motion render immediately.
 */
@Composable
private fun Modifier.staggerAppear(index: Int): Modifier {
  val motion = LocalMotionSpec.current
  if (index >= 10 || motion.short == 0) return this
  // Saveable: a lazy item is disposed off-screen, and the cascade must not replay.
  var shown by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    kotlinx.coroutines.delay(index * Motion.Stagger.toLong())
    shown = true
  }
  val alpha by animateFloatAsState(if (shown) 1f else 0f, motion.motion(Motion.settle()), label = "staggerAlpha")
  val lift by animateFloatAsState(if (shown) 0f else 24f, motion.motion(Motion.settle()), label = "staggerLift")
  return this.alpha(alpha).graphicsLayer { translationY = lift }
}

@Composable
private fun ToolCard(tool: Tool, indonesian: Boolean, pinnedIds: List<String>, onOpen: (String) -> Unit, modifier: Modifier = Modifier, compact: Boolean = false, listMode: Boolean = false, onTogglePin: () -> Unit, sharedTransitionScope: SharedTransitionScope? = null, animatedVisibilityScope: AnimatedVisibilityScope? = null) {
  val pinned = tool.id in pinnedIds
  val icon = toolIcon(tool.id)
  val sharedIcon = sharedToolElement(tool.id, sharedTransitionScope, animatedVisibilityScope)
  val haptic = LocalHapticFeedback.current
  val source = rememberPressSource()
  val pinMotion = LocalMotionSpec.current
  val pinTint by animateColorAsState(
    if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
    animationSpec = pinMotion.motion(Motion.select()),
    label = "pinTint",
  )
  val pinScale by animateFloatAsState(
    if (pinned) 1.15f else 1f,
    animationSpec = pinMotion.motion(Motion.select()),
    label = "pinScale",
  )
  val (tile, onTile) = sectionTint(tool.section)
  val pinLabel = if (pinned) {
    if (indonesian) "Lepas sematan" else "Unpin"
  } else {
    if (indonesian) "Sematkan" else "Pin"
  }
  val pinButton: @Composable () -> Unit = {
    IconButton(
      onClick = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onTogglePin()
      },
      modifier = Modifier.size(Dimens.TouchMin),
    ) {
      Icon(
        if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
        contentDescription = pinLabel,
        tint = pinTint,
        modifier = Modifier.size(18.dp).graphicsLayer { scaleX = pinScale; scaleY = pinScale },
      )
    }
  }
  if (listMode) {
    // One wide row per tool when the list layout is chosen.
    PaperCard(onClick = { onOpen(tool.id) }, modifier = modifier.fillMaxWidth()) {
      Row(Modifier.padding(start = Dimens.Md, top = Dimens.Sm, bottom = Dimens.Sm, end = Dimens.Xs), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.then(sharedIcon).size(42.dp).background(tile, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, tint = onTile, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = Dimens.Md)) {
          Text(tool.title(indonesian), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text(tool.desc(indonesian), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        pinButton()
      }
    }
    return
  }
  PaperCard(onClick = { onOpen(tool.id) }, modifier = modifier.fillMaxWidth()) {
    Column(Modifier.padding(if (compact) Dimens.Sm else Dimens.Md)) {
      // The pin overlays the header: a full 48 dp target without squeezing the icon tile
      // in a narrow three-column cell.
      Box(Modifier.fillMaxWidth()) {
        Box(
          Modifier
            .then(sharedIcon)
            .align(Alignment.CenterStart)
            .size(if (compact) 36.dp else 44.dp)
            .background(tile, RoundedCornerShape(if (compact) 12.dp else 16.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(icon, contentDescription = null, tint = onTile, modifier = Modifier.size(if (compact) 19.dp else 22.dp))
        }
        Box(Modifier.align(Alignment.TopEnd)) { pinButton() }
      }
      Text(
        tool.title(indonesian),
        style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = if (compact) Dimens.Xs else 6.dp),
      )
      Text(
        tool.desc(indonesian),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = 2.dp),
      )
    }
  }
}

/** One container pair per section, cycling the theme's three container roles. */
@Composable
private fun sectionTint(section: Int): Pair<Color, Color> = when (((section % 3) + 3) % 3) {
  0 -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
  1 -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
  else -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
}

/**
 * The hero modifier: the tool icon travels between the Home card and the tool screen.
 * Only applied when both scopes exist, so the screen still works on its own.
 */
@Composable
private fun sharedToolElement(id: String, scope: SharedTransitionScope?, avs: AnimatedVisibilityScope?): Modifier {
  if (scope == null || avs == null) return Modifier
  return with(scope) {
    Modifier.sharedElement(
      sharedContentState = rememberSharedContentState(key = "tool-$id"),
      animatedVisibilityScope = avs,
    )
  }
}

/** A small drawn page with a folded corner. The identity motif, at thumbnail size. */
@Composable
private fun MiniPage(width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp, accent: Color) {
  val sheet = MaterialTheme.colorScheme.surface
  val fold = MaterialTheme.colorScheme.surfaceContainerHighest
  val rule = accent.copy(alpha = 0.35f)
  Canvas(Modifier.size(width, height)) {
    val w = size.width
    val h = size.height
    val foldSize = w * 0.3f
    drawRoundRect(color = sheet, cornerRadius = CornerRadius(8f, 8f))
    drawPath(
      Path().apply {
        moveTo(w - foldSize, 0f)
        lineTo(w - foldSize, foldSize)
        lineTo(w, foldSize)
        close()
      },
      fold,
    )
    drawRoundRect(color = rule, topLeft = Offset(w * 0.2f, h * 0.42f), size = Size(w * 0.6f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(color = rule, topLeft = Offset(w * 0.2f, h * 0.55f), size = Size(w * 0.45f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(color = accent, topLeft = Offset(w * 0.2f, h * 0.7f), size = Size(w * 0.5f, 5f), cornerRadius = CornerRadius(2.5f, 2.5f))
  }
}

@Composable
private fun RecentCard(entry: FileEntry, onClick: () -> Unit) {
  val date = remember(entry.modified) { java.text.SimpleDateFormat("d MMM", java.util.Locale.getDefault()).format(java.util.Date(entry.modified)) }
  PaperCard(
    onClick = onClick,
    shape = RoundedCornerShape(Dimens.CardRadiusSm),
    modifier = Modifier.width(190.dp),
  ) {
    Row(Modifier.padding(Dimens.Md), verticalAlignment = Alignment.CenterVertically) {
      MiniPage(width = 34.dp, height = 44.dp, accent = MaterialTheme.colorScheme.primary)
      Column(Modifier.padding(start = Dimens.Md)) {
        Text(
          entry.name,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          "$date  -  ${fmtSize(entry.size)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 2.dp),
        )
      }
    }
  }
}

/** Placeholder shown while the recent files scan is still running. */
@Composable
private fun RecentSkeleton() {
  val motion = LocalMotionSpec.current
  val infinite = rememberInfiniteTransition(label = "skeleton")
  val animated by infinite.animateFloat(
    initialValue = 0.35f,
    targetValue = 0.7f,
    animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
    label = "skeletonAlpha",
  )
  val pulse = if (motion.reduced) 0.6f else animated
  PaperCard(shape = RoundedCornerShape(Dimens.CardRadiusSm), modifier = Modifier.width(190.dp)) {
    Row(Modifier.padding(Dimens.Md), verticalAlignment = Alignment.CenterVertically) {
      Box(Modifier.size(width = 34.dp, height = 44.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = pulse)))
      Column(Modifier.padding(start = Dimens.Md).weight(1f)) {
        Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(Dimens.Xs)).background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = pulse)))
        Box(Modifier.fillMaxWidth(0.6f).padding(top = Dimens.Sm).height(10.dp).clip(RoundedCornerShape(Dimens.Xs)).background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = pulse)))
      }
    }
  }
}
