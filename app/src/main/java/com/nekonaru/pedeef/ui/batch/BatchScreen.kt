package com.nekonaru.pedeef.ui.batch

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.data.FilesStore
import com.nekonaru.pedeef.data.Presets
import com.nekonaru.pedeef.data.PublicFiles
import com.nekonaru.pedeef.engine.Named
import com.nekonaru.pedeef.engine.fail
import com.nekonaru.pedeef.engine.readCapped
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.kit.Btn
import com.nekonaru.pedeef.ui.kit.LocalSnackbar
import com.nekonaru.pedeef.ui.kit.PaperCard
import com.nekonaru.pedeef.ui.kit.PedeefTopBar
import com.nekonaru.pedeef.tools.toolById
import com.nekonaru.pedeef.ui.theme.Dimens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchScreen(onBack: () -> Unit) {
  val s = LocalPedeefStrings.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val showMessage = LocalSnackbar.current ?: { _: String -> Unit }
  val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
  var presets by remember { mutableStateOf(emptyList<com.nekonaru.pedeef.data.Preset>()) }
  var selectedId by remember { mutableStateOf<String?>(null) }
  var expanded by remember { mutableStateOf(false) }
  var progress by remember { mutableStateOf("") }
  var running by remember { mutableStateOf(false) }
  var done by remember { mutableStateOf(false) }
  var recipes by remember { mutableStateOf(emptyList<com.nekonaru.pedeef.data.Recipe>()) }
  var selectedRecipe by remember { mutableStateOf<String?>(null) }
  var showSaveRecipe by remember { mutableStateOf(false) }
  var recipeName by remember { mutableStateOf("") }
  var pattern by remember { mutableStateOf("{name}-{date}") }
  var cancelled by remember { mutableStateOf(false) }
  var csvRows by remember { mutableStateOf<List<String>>(emptyList()) }
  var batchState by remember { mutableStateOf(com.nekonaru.pedeef.data.BatchStateData()) }
  var skipProcessed by remember { mutableStateOf(true) }
  var showUndo by remember { mutableStateOf(false) }
  var resumeRequested by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    // Disk reads happen off the main thread, then the state is published.
    val loaded = withContext(Dispatchers.IO) {
      Triple(Presets.load(context), com.nekonaru.pedeef.data.Recipes.load(context), com.nekonaru.pedeef.data.BatchState.load(context))
    }
    presets = loaded.first
    recipes = loaded.second
    batchState = loaded.third
  }
  val selected = presets.firstOrNull { it.id == selectedId }

  Scaffold(
    topBar = {
      PedeefTopBar(
        title = s.batchRun,
        onBack = onBack,
      )
    },
  ) { padding ->
    Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
      ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
          value = selected?.name ?: s.batchSelect,
          onValueChange = {},
          readOnly = true,
          modifier = Modifier.fillMaxWidth().menuAnchor(),
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
          presets.forEach { p -> DropdownMenuItem(text = { Text(p.name) }, onClick = { selectedId = p.id; expanded = false }) }
        }
      }
      OutlinedButton(onClick = { showSaveRecipe = true }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(s.saveRecipe) }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
        OutlinedButton(onClick = {
          scope.launch {
            batchState = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.BatchState.load(context) }
            resumeRequested = true
          }
        }, modifier = Modifier.weight(1f)) { Text(s.resumeBatch, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        OutlinedButton(onClick = {
          scope.launch {
            val ok = withContext(Dispatchers.IO) { undoLastBatch(context) }
            showUndo = ok
            // Only forget the resume point when the undo really happened.
            if (ok) { batchState = com.nekonaru.pedeef.data.BatchStateData(); showMessage(s.done) } else showMessage(s.genericError)
          }
        }, modifier = Modifier.weight(1f)) { Text(s.undoBatch, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
      }
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        androidx.compose.material3.Switch(checked = skipProcessed, onCheckedChange = { skipProcessed = it })
        Text(s.skipProcessed, modifier = Modifier.padding(start = 8.dp))
      }
      if (recipes.isNotEmpty()) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          recipes.forEach { recipe ->
            FilterChip(selected = selectedRecipe == recipe.id, onClick = {
              selectedRecipe = recipe.id
              selectedId = recipe.workflowId
              pattern = recipe.outputPattern
            }, label = { Text(recipe.name) })
          }
        }
      }
      Btn(
        text = s.batchRun,
        onClick = {
          val preset = selected ?: return@Btn
          if (running) return@Btn
          cancelled = false
          csvRows = emptyList()
          val start = if (resumeRequested && batchState.index > 1) batchState.index else 1
          resumeRequested = false
          scope.launch {
            done = false
            running = true
            progress = s.batchProgress
            try {
              val result = withContext(Dispatchers.IO) {
                runBatchV2(
                  context, preset.id, pattern, start, skipProcessed,
                  onFile = { name, status, index ->
                    withContext(Dispatchers.Main) {
                      csvRows = csvRows + "$name,$status"
                      progress = "$index  -  $name  -  $status"
                    }
                  },
                  onState = { folder, index ->
                    // Disk stays on IO; only the in-memory state is published on Main.
                    com.nekonaru.pedeef.data.BatchState.save(context, com.nekonaru.pedeef.data.BatchStateData(folder, index))
                    withContext(Dispatchers.Main) {
                      batchState = com.nekonaru.pedeef.data.BatchStateData(folder, index)
                    }
                  },
                  isCancelled = { cancelled },
                )
              }
              progress = result
              if (cancelled) {
                // Keep the resume point after a stop, so Resume can continue where it ended.
                done = false
              } else {
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                done = true
                withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.BatchState.clear(context) }
                batchState = com.nekonaru.pedeef.data.BatchStateData()
              }
            } catch (_: Throwable) {
              progress = s.genericError
              done = false
            } finally {
              running = false
            }
          }
        },
        modifier = Modifier.fillMaxWidth().padding(top = Dimens.Lg),
        enabled = selected != null,
        busy = running,
      )
      AnimatedVisibility(
        visible = running,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        PaperCard(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Md)) {
          Column(Modifier.padding(Dimens.Lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(s.batchProgress, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
              Text("${batchState.index}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = Dimens.Sm))
            if (progress.isNotEmpty()) {
              Text(
                progress,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = Dimens.Sm),
              )
            }
            Button(onClick = { cancelled = true }, modifier = Modifier.fillMaxWidth().padding(top = Dimens.Md)) { Text(s.stopBatch) }
          }
        }
      }
      if (!running && progress.isNotEmpty()) Text(progress, Modifier.padding(top = 12.dp))
      AnimatedVisibility(visible = done, enter = expandVertically() + fadeIn()) {
        PaperCard(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Md)) {
          Column(Modifier.padding(Dimens.Lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text(s.batchDone, Modifier.padding(start = Dimens.Sm), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
            }
            if (csvRows.isNotEmpty()) {
              Text(s.batchReportCsv, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = Dimens.Md))
              Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                csvRows.take(20).forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
              }
            }
          }
        }
      }
    }
  }

  if (showSaveRecipe) {
    AlertDialog(
      onDismissRequest = { showSaveRecipe = false },
      title = { Text(s.saveRecipe) },
      text = {
        Column {
          OutlinedTextField(value = recipeName, onValueChange = { recipeName = it }, singleLine = true, label = { Text(s.recipe) })
          OutlinedTextField(value = pattern, onValueChange = { pattern = it }, singleLine = true, label = { Text(s.outputPattern) }, modifier = Modifier.padding(top = 8.dp))
          Text(s.variables, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
        }
      },
      confirmButton = {
        TextButton(onClick = {
          val name = recipeName
          val presetId = selected?.id
          showSaveRecipe = false
          if (name.isNotBlank() && presetId != null) {
            scope.launch {
              recipes = withContext(Dispatchers.IO) {
                com.nekonaru.pedeef.data.Recipes.add(
                  context,
                  com.nekonaru.pedeef.data.Recipe(
                    id = "r-${System.currentTimeMillis()}",
                    name = name.trim(),
                    workflowId = presetId,
                    outputPattern = pattern,
                  ),
                )
              }
            }
          }
        }) { Text(s.ok) }
      },
      dismissButton = { TextButton(onClick = { showSaveRecipe = false }) { Text(s.cancel) } },
    )
  }
}

private fun escapeCsv(value: String): String {
  val safe = value.replace("\"", "\"\"").replace("\n", " ").replace("\r", " ")
  val guarded = if (safe.isNotEmpty() && safe.first() in listOf('=', '+', '-', '@', '\t')) "'$safe" else safe
  return "\"$guarded\""
}

private fun undoLastBatch(context: android.content.Context): Boolean {
  val state = com.nekonaru.pedeef.data.BatchState.load(context)
  if (state.folder.isBlank()) return false
  val root = PublicFiles.root(context) ?: FilesStore.root(context)
  val dir = File(root, "Batches/${state.folder}")
  if (!dir.exists()) return false
  val ok = com.nekonaru.pedeef.data.RecycleBin.trash(context, root, dir)
  if (ok) com.nekonaru.pedeef.data.BatchState.clear(context)
  return ok
}

private suspend fun runBatchV2(
  context: android.content.Context,
  presetId: String,
  pattern: String,
  startIndex: Int,
  skipProcessed: Boolean,
  onFile: suspend (String, String, Int) -> Unit,
  onState: suspend (String, Int) -> Unit,
  isCancelled: () -> Boolean,
): String {
  val preset = Presets.load(context).firstOrNull { it.id == presetId } ?: return "Preset missing"
  val tool = toolById(preset.toolId) ?: return "Tool missing"
  if (tool.min > 1 || tool.input == com.nekonaru.pedeef.tools.Input.Any || tool.input == com.nekonaru.pedeef.tools.Input.Images || tool.input == com.nekonaru.pedeef.tools.Input.None) {
    return "This preset needs manual file selection and cannot run in batch"
  }
  val root = PublicFiles.root(context) ?: FilesStore.root(context)
  val files = root.walkTopDown().filter {
    it.isFile && it.extension.equals("pdf", true) && !it.path.contains(File.separator + "Batches" + File.separator)
  }.take(100).toList()
  if (files.isEmpty()) return "No PDFs found"
  val state = com.nekonaru.pedeef.data.BatchState.load(context)
  val stamp = if (startIndex > 1 && state.folder.isNotBlank()) state.folder
  else java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(java.util.Date())
  val outDir = File(root, "Batches/$stamp").apply { mkdirs() }
  val processedFile = File(outDir, "processed.txt")
  val processedNames = runCatching { processedFile.readLines().toSet() }.getOrDefault(emptySet()).toMutableSet()
  var saved = 0
  var failed = 0
  var skipped = 0
  var index = 0
  var processed = 0
  val reportRows = ArrayList<String>()
  reportRows.add("file,status,output,bytes,reason")
  for (file in files) {
    if (isCancelled()) break
    index++
    if (index < startIndex) continue
    processed++
    if (skipProcessed && (file.absolutePath in processedNames || file.name in processedNames)) {
      skipped++
      reportRows.add("${escapeCsv(file.name)},SKIPPED,,0,already processed")
      onFile(file.name, "SKIPPED", index)
      onState(stamp, index + 1)
      continue
    }
    try {
      if (file.length() > 200L * 1024 * 1024) fail("This file is too large to process.")
      val raw = file.inputStream().use { it.readCapped(200L * 1024 * 1024) } ?: fail("This file is too large to process.")
      // Same opening rule as the tool picker: an owner-password PDF is unlocked, a user-password one is reported.
      val fileBytes = if (com.nekonaru.pedeef.engine.mentionsEncrypt(raw)) {
        com.nekonaru.pedeef.engine.unlockBytes(raw, "") ?: fail("This PDF needs a password.")
      } else raw
      val outs = tool.run(listOf(Named(file.name, fileBytes)), preset.opts)
      for (out in outs) {
        val base = com.nekonaru.pedeef.data.Recipes.expand(pattern, out.name.removeSuffix(".${out.ext}"), index)
        val written = FilesStore.saveBytes(root, outDir, base, out.ext, out.bytes)
        reportRows.add("${escapeCsv(file.name)},OK,${escapeCsv(written.name)},${out.bytes.size},")
        saved++
      }
      processedNames.add(file.absolutePath)
      runCatching { processedFile.writeText(processedNames.joinToString("\n")) }
      onFile(file.name, "OK", index)
    } catch (e: Throwable) {
      failed++
      reportRows.add("${escapeCsv(file.name)},FAILED,,0,${escapeCsv(e.message ?: "error")}")
      onFile(file.name, "FAILED", index)
    }
    onState(stamp, index + 1)
  }
  File(outDir, "report.csv").writeText(reportRows.joinToString("\n"))
  com.nekonaru.pedeef.data.ActivityLog.add(context, "batch", outDir.name)
  return if (isCancelled()) "Stopped at $index of ${files.size}, saved: $saved"
  else "Processed: $processed, saved: $saved, failed: $failed, skipped: $skipped"
}

