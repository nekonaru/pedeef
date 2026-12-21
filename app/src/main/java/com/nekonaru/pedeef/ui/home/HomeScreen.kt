package com.nekonaru.pedeef.ui.home

import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.BitmapFactory
import com.nekonaru.pedeef.data.Pins
import com.nekonaru.pedeef.i18n.Id
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.tools.SECTIONS
import com.nekonaru.pedeef.tools.TOOLS
import com.nekonaru.pedeef.tools.Tool
import com.nekonaru.pedeef.engine.readCapped
import com.nekonaru.pedeef.ui.theme.CaveatBrand
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.ui.theme.toolIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
) {
  val s = LocalPedeefStrings.current
  val indonesian = s === Id
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val showMessage = com.nekonaru.pedeef.ui.kit.LocalSnackbar.current ?: { _: String -> Unit }
  // One worker for reading-list writes, so two quick taps cannot persist out of order.
  val readingScope = remember { kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO.limitedParallelism(1)) }
  val pinnedIds by Pins.ids.collectAsState()
  var query by remember { mutableStateOf("") }
  var section by remember { mutableStateOf(-1) }
  var showPinOrder by remember { mutableStateOf(false) }
  var history by remember { mutableStateOf(emptyList<String>()) }
  LaunchedEffect(Unit) {
    history = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.SearchHistory.load(context) }
  }
  var recentLoading by remember { mutableStateOf(true) }
  // Keyed on the file store version so a saved result refreshes the strip without a manual reload.
  val recent by androidx.compose.runtime.produceState<List<com.nekonaru.pedeef.data.FileEntry>>(
    initialValue = emptyList(),
    com.nekonaru.pedeef.data.FilesStore.version,
  ) {
    try {
      value = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.RecentFiles.list(context) }
    } finally {
      recentLoading = false
    }
  }
  // Most used tools first, learned from the local operation history.
  val usage by androidx.compose.runtime.produceState<Map<String, Int>>(initialValue = emptyMap(), com.nekonaru.pedeef.data.OperationHistory.version) {
    value = withContext(Dispatchers.IO) {
      com.nekonaru.pedeef.data.OperationHistory.load(context).groupingBy { it.toolId }.eachCount()
    }
  }
  val quickPins = TOOLS.filter { it.id in pinnedIds }.sortedByDescending { usage[it.id] ?: 0 }.take(4)
  var recentFolders by remember { mutableStateOf(emptyList<String>()) }
  LaunchedEffect(com.nekonaru.pedeef.data.FilesStore.version) {
    recentFolders = withContext(Dispatchers.IO) {
      com.nekonaru.pedeef.data.RecentFolders.load(context).filter { java.io.File(it).isDirectory }
    }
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
    com.nekonaru.pedeef.data.FilesStore.version,
    com.nekonaru.pedeef.data.ReadingPositions.version,
  ) {
    value = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.ReadingPositions.latest(context) }
  }
  var readingList by remember { mutableStateOf(emptyList<com.nekonaru.pedeef.data.ReadingItem>()) }
  LaunchedEffect(Unit) {
    readingList = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.ReadingList.load(context) }
  }
  val recentOps by androidx.compose.runtime.produceState<List<com.nekonaru.pedeef.data.Operation>>(emptyList(), com.nekonaru.pedeef.data.OperationHistory.version) {
    value = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.OperationHistory.load(context).take(3) }
  }
  var showReadingList by remember { mutableStateOf(false) }
  var coachDone by remember(coachMarksDone) { mutableStateOf(coachMarksDone) }
  var showSections by remember { mutableStateOf(false) }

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

  LazyVerticalGrid(
    columns = GridCells.Fixed(if (toolView == "list") 1 else gridColumns.coerceIn(2, 3)),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    // Header: app identity + search
    item(span = { GridItemSpan(maxLineSpan) }) {
      Column(Modifier.padding(bottom = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(com.nekonaru.pedeef.R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)),
          )
          Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text("Pedeef", style = CaveatBrand, color = MaterialTheme.colorScheme.primary)
            Text(greeting, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          if (toolView != "list") {
            IconButton(onClick = onToggleColumns, modifier = Modifier.size(Dimens.TouchMin)) {
              Icon(Icons.Default.GridView, contentDescription = s.gridColumns, modifier = Modifier.size(Dimens.IconSm))
            }
          }
        }
        Box(Modifier.height(14.dp))
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text(s.searchHint) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          trailingIcon = {
            if (query.isNotEmpty()) IconButton(onClick = { query = "" }, modifier = Modifier.size(Dimens.TouchMin)) {
              Icon(Icons.Default.Close, contentDescription = s.clearSearch)
            }
          },
          keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = {
            scope.launch {
              history = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.SearchHistory.add(context, query) }
            }
          }),
          singleLine = true,
          shape = RoundedCornerShape(28.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.height(12.dp))
        // Scanner hero card
        Surface(
          onClick = onScan,
          shape = RoundedCornerShape(Dimens.CardRadiusLg),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              // A solid role color: hand-mixed RGB would break in dynamic color and dark themes.
              .background(MaterialTheme.colorScheme.primary)
              .padding(16.dp),
          ) {
            Box(
              Modifier.size(54.dp).background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Default.DocumentScanner, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
            }
            Column(Modifier.padding(start = 14.dp).weight(1f)) {
              Text(s.scan, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimary)
              Text(
                if (indonesian) "Pindai, rapikan, dan dapat dicari otomatis." else "Scan, clean up and make searchable.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary,
              )
              Text(
                s.offlineBadge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(top = 2.dp),
              )
            }
            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
          }
        }
        Box(Modifier.height(12.dp))
        // Quick actions: batch runner and the four most used pinned tools.
        Text(s.quickActions.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Dimens.Sm, bottom = Dimens.Xs))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Dimens.Sm)) {
          Button(onClick = onBatch, shape = RoundedCornerShape(Dimens.ControlRadius)) {
            Icon(Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(Dimens.IconSm))
            Text(s.batchRun, modifier = Modifier.padding(start = Dimens.Xs))
          }
          quickPins.forEach { tool ->
            Button(onClick = { onOpenTool(tool.id) }, shape = RoundedCornerShape(Dimens.ControlRadius)) {
              Icon(toolIcon(tool.id), contentDescription = null, modifier = Modifier.size(Dimens.IconSm))
              Text(tool.title(indonesian), modifier = Modifier.padding(start = Dimens.Xs))
            }
          }
        }
        if (query.isBlank() && history.isNotEmpty()) {
          Text(s.searchHistory.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
          Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            history.forEach { h ->
              androidx.compose.material3.AssistChip(onClick = { query = h }, label = { Text(h) })
            }
            androidx.compose.material3.AssistChip(onClick = {
              history = emptyList()
              scope.launch { withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.SearchHistory.clear(context) } }
            }, label = { Text(s.clearHistory) })
          }
        }
        Box(Modifier.height(12.dp))
        // Continue reading card: jumps straight back into the last document at its page.
        continueReading?.let { (key, page) ->
          val name = key.substringBeforeLast('#')
          Surface(
            onClick = {
              scope.launch {
                val size = key.substringAfterLast("#").toLongOrNull()
                // Resolve the file directly: it may not be among the five recent cards.
                val target = withContext(Dispatchers.IO) {
                  val roots = listOfNotNull(
                    com.nekonaru.pedeef.data.PublicFiles.root(context),
                    com.nekonaru.pedeef.data.FilesStore.root(context),
                  )
                  val all = roots.asSequence().flatMap { r -> r.walkTopDown().take(5_000) }.filter { it.isFile }
                  all.firstOrNull { it.name == name && (size == null || it.length() == size) }
                    ?: roots.asSequence().flatMap { r -> r.walkTopDown().take(5_000) }.firstOrNull { it.isFile && it.name == name }
                } ?: return@launch
                val bytes = withContext(Dispatchers.IO) { runCatching { target.inputStream().use { it.readCapped(200L * 1024 * 1024) } }.getOrNull() }
                if (bytes == null) { showMessage(s.fileTooLarge); return@launch }
                onOpenViewer(bytes, target.name)
              }
            },
            shape = RoundedCornerShape(Dimens.CardRadius),
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth().padding(bottom = Dimens.Md),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(Dimens.Lg)) {
              Icon(Icons.Default.Article, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Column(Modifier.padding(start = Dimens.Md).weight(1f)) {
                Text(s.continueReading, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              Text("${s.pageName} $page", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
          }
        }
        // Reading list card.
        if (readingList.isNotEmpty()) {
          Surface(
            onClick = { showReadingList = true },
            shape = RoundedCornerShape(Dimens.CardRadius),
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth().padding(bottom = Dimens.Md),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(Dimens.Lg)) {
              Icon(Icons.Default.Bookmarks, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Column(Modifier.padding(start = Dimens.Md).weight(1f)) {
                Text("${s.readingList} (${readingList.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                  java.io.File(readingList.first().path).name,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Icon(Icons.Default.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
          }
        }
        // Recent outputs from the local operation history.
        if (query.isBlank() && recentOps.isNotEmpty()) {
          Text(s.recentOutputs.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp))
          Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            recentOps.forEach { op ->
              androidx.compose.material3.AssistChip(
                onClick = { onOpenTool(op.toolId) },
                label = { Text(op.toolName, maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Article, contentDescription = null, modifier = Modifier.size(Dimens.IconSm)) },
              )
            }
          }
        }
        // One-time coach tip.
        if (!coachDone) {
          Surface(
            shape = RoundedCornerShape(Dimens.CardRadius),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.Sm),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = Dimens.Lg, vertical = Dimens.Md)) {
              Text(s.coachTip, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
              IconButton(onClick = {
                coachDone = true
                onCoachDone()
              }) { Icon(Icons.Default.Close, contentDescription = s.coachMarks) }
            }
          }
        }
        // Recent folders: the same list Files shows, one tap to continue there.
        if (query.isBlank() && recentFolders.isNotEmpty()) {
          Text(s.recentFolders.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Dimens.Sm, bottom = Dimens.Xs))
          Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Dimens.Sm)) {
            recentFolders.forEach { path ->
              androidx.compose.material3.AssistChip(
                onClick = { onOpenFolder(path) },
                label = { Text(java.io.File(path).name.ifEmpty { path }, maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(Dimens.IconSm)) },
              )
            }
            // The folder list is local history: one tap clears it.
            androidx.compose.material3.AssistChip(
              onClick = {
                recentFolders = emptyList()
                scope.launch(Dispatchers.IO) { com.nekonaru.pedeef.data.RecentFolders.clear(context) }
              },
              label = { Text(s.clearHistory) },
              leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(Dimens.IconSm)) },
            )
          }
        }
        // Recent files strip
        if (recentLoading && recent.isEmpty()) {
          Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Md), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = Dimens.Md)) {
            repeat(2) { RecentSkeleton() }
          }
        }
        if (recent.isNotEmpty()) {
          Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text(s.recentFiles.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
          FilterChip(selected = section == -1, onClick = { section = -1 }, label = { Text("${s.allTools} ${TOOLS.size}") })
          SECTIONS.forEachIndexed { i, sec ->
            if (i in hiddenSections) return@forEachIndexed
            val count = TOOLS.count { it.section == i }
            FilterChip(
              selected = section == i,
              onClick = { section = i },
              label = { Text("${if (indonesian) sec.second.second else sec.second.first} $count") },
              leadingIcon = {
                val icon = com.nekonaru.pedeef.ui.theme.SECTION_ICONS[sec.first]
                if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(Dimens.IconSm))
              },
            )
          }
        }
      }
    }

    if (pinned.isNotEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(s.pinned.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f).padding(top = 6.dp, bottom = 2.dp))
          IconButton(onClick = { showPinOrder = true }, modifier = Modifier.size(Dimens.TouchMin)) {
            Icon(Icons.Default.Reorder, contentDescription = s.pinnedOrder, modifier = Modifier.size(Dimens.IconSm))
          }
        }
      }
      items(pinned, key = { "pin-${it.id}" }) { tool ->
        ToolCard(tool, indonesian, pinnedIds, onOpenTool, modifier = Modifier, compact = gridColumns >= 3, listMode = toolView == "list", onTogglePin = { scope.launch { Pins.toggle(context, tool.id) } })
      }
      item(span = { GridItemSpan(maxLineSpan) }) {
        Text(s.allTools.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp))
      }
    }

    if (rest.isEmpty() && pinned.isEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        com.nekonaru.pedeef.ui.kit.EmptyState(Icons.Default.Search, s.noMatches, null, Modifier.fillMaxWidth())
      }
    } else {
      itemsIndexed(rest, key = { _, tool -> tool.id }) { index, tool ->
        ToolCard(tool, indonesian, pinnedIds, onOpenTool, modifier = Modifier.staggerAppear(index), compact = gridColumns >= 3, listMode = toolView == "list", onTogglePin = { scope.launch { Pins.toggle(context, tool.id) } })
      }
    }
  }

  if (showReadingList) {
    androidx.compose.material3.AlertDialog(
      onDismissRequest = { showReadingList = false },
      title = { Text(s.readingList) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          if (readingList.isEmpty()) Text(s.filesEmpty)
          readingList.forEach { item ->
            val file = remember(item.path) { java.io.File(item.path) }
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
                    val updated = com.nekonaru.pedeef.data.ReadingList.setStatus(context, item.path, next)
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
                  val updated = com.nekonaru.pedeef.data.ReadingList.remove(context, item.path)
                  withContext(Dispatchers.Main) { readingList = updated }
                }
              }) { Icon(Icons.Default.Close, contentDescription = s.delete) }
            }
          }
        }
      },
      confirmButton = { androidx.compose.material3.TextButton(onClick = { showReadingList = false }) { Text(s.ok) } },
    )
  }
  if (showPinOrder) {
    androidx.compose.material3.AlertDialog(
      onDismissRequest = { showPinOrder = false },
      title = { Text(s.pinnedOrder) },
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
      confirmButton = { androidx.compose.material3.TextButton(onClick = { showPinOrder = false }) { Text(s.ok) } },
    )
  }
}

/**
 * Fades and lifts the first few tool cards in, 20 ms apart (micro cascade).
 * Later items and reduced motion render immediately.
 */
@Composable
private fun Modifier.staggerAppear(index: Int): Modifier {
  val motion = com.nekonaru.pedeef.ui.theme.LocalMotionSpec.current
  if (index >= 6 || motion.short == 0) return this
  // Saveable: a lazy item is disposed off-screen, and the cascade must not replay.
  var shown by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    kotlinx.coroutines.delay(index * 20L)
    shown = true
  }
  val alpha by androidx.compose.animation.core.animateFloatAsState(if (shown) 1f else 0f, tween(motion.short), label = "staggerAlpha")
  val lift by androidx.compose.animation.core.animateDpAsState(if (shown) 0.dp else 12.dp, tween(motion.short), label = "staggerLift")
  return this.alpha(alpha).offset(y = lift)
}

@Composable
private fun ToolCard(tool: Tool, indonesian: Boolean, pinnedIds: List<String>, onOpen: (String) -> Unit, modifier: Modifier = Modifier, compact: Boolean = false, listMode: Boolean = false, onTogglePin: () -> Unit) {
  val pinned = tool.id in pinnedIds
  val icon = toolIcon(tool.id)
  val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
  val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val pressScale by androidx.compose.animation.core.animateFloatAsState(if (pressed) 0.97f else 1f, label = "pressScale")
  val pinTint by animateColorAsState(
    if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
    label = "pinTint",
  )
  if (listMode) {
    // One wide row per tool when the list layout is chosen.
    Surface(
      onClick = { onOpen(tool.id) },
      shape = RoundedCornerShape(Dimens.CardRadius),
      tonalElevation = 2.dp,
      interactionSource = interaction,
      modifier = modifier.fillMaxWidth().graphicsLayer { scaleX = pressScale; scaleY = pressScale },
    ) {
      Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape), contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
          Text(tool.title(indonesian), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text(tool.desc(indonesian), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = {
          haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
          onTogglePin()
        }) {
          Icon(
            if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
            contentDescription = if (pinned) (if (indonesian) "Lepas sematan" else "Unpin") else (if (indonesian) "Sematkan" else "Pin"),
            tint = pinTint,
          )
        }
      }
    }
    return
  }
  Surface(
    onClick = { onOpen(tool.id) },
    shape = RoundedCornerShape(Dimens.CardRadius),
    tonalElevation = 2.dp,
    interactionSource = interaction,
    modifier = modifier.fillMaxWidth().graphicsLayer { scaleX = pressScale; scaleY = pressScale },
  ) {
    Column(Modifier.padding(if (compact) 8.dp else 12.dp)) {
      // The pin overlays the header: a full 48 dp target without squeezing the icon box
      // in a narrow three-column cell.
      Box(Modifier.fillMaxWidth()) {
        Box(
          Modifier.align(Alignment.CenterStart).size(if (compact) 32.dp else 40.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(if (compact) 18.dp else 22.dp))
        }
        IconButton(onClick = {
          haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
          onTogglePin()
        }, modifier = Modifier.align(Alignment.TopEnd).size(Dimens.TouchMin)) {
          Icon(
            if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
            contentDescription = if (pinned) (if (indonesian) "Lepas sematan" else "Unpin") else (if (indonesian) "Sematkan" else "Pin"),
            tint = pinTint,
          )
        }
      }
      Text(tool.title(indonesian), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 10.dp))
      Text(tool.desc(indonesian), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
    }
  }
}

@Composable
private fun RecentCard(entry: com.nekonaru.pedeef.data.FileEntry, onClick: () -> Unit) {
  val date = remember(entry.modified) { java.text.SimpleDateFormat("d MMM", java.util.Locale.getDefault()).format(java.util.Date(entry.modified)) }
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(Dimens.CardRadiusSm),
    tonalElevation = 2.dp,
    modifier = Modifier.width(150.dp),
  ) {
    Column(Modifier.padding(12.dp)) {
      Box(
        Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Default.Article, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
      }
      Text(
        entry.name,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = 8.dp),
      )
      Text(
        "${date}  -  ${com.nekonaru.pedeef.ui.kit.fmtSize(entry.size)}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 2.dp),
      )
    }
  }
}

/** Placeholder shown while the recent files scan is still running. */
@Composable
private fun RecentSkeleton() {
  Surface(
    shape = RoundedCornerShape(Dimens.CardRadiusSm),
    tonalElevation = 2.dp,
    modifier = Modifier.width(150.dp),
  ) {
    Column(Modifier.padding(Dimens.Md)) {
      Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant))
      Box(Modifier.fillMaxWidth().padding(top = Dimens.Md).height(12.dp).clip(RoundedCornerShape(Dimens.Xs)).background(MaterialTheme.colorScheme.surfaceVariant))
      Box(Modifier.fillMaxWidth(0.6f).padding(top = Dimens.Sm).height(10.dp).clip(RoundedCornerShape(Dimens.Xs)).background(MaterialTheme.colorScheme.surfaceVariant))
    }
  }
}
