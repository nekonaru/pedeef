package com.nekonaru.pedeef.ui.tool

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.scale
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.data.FilesStore
import com.nekonaru.pedeef.engine.Output
import com.nekonaru.pedeef.engine.UserError
import com.nekonaru.pedeef.engine.readCapped
import com.nekonaru.pedeef.engine.mentionsEncrypt
import com.nekonaru.pedeef.engine.unlockBytes
import com.nekonaru.pedeef.i18n.Id
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.tools.Input
import com.nekonaru.pedeef.tools.Tool
import com.nekonaru.pedeef.tools.toolById
import com.nekonaru.pedeef.data.Operation
import com.nekonaru.pedeef.data.OperationHistory
import com.nekonaru.pedeef.data.ToolDefaults
import com.nekonaru.pedeef.data.Workflow
import com.nekonaru.pedeef.data.Workflows
import com.nekonaru.pedeef.engine.WorkflowStep
import com.nekonaru.pedeef.ui.kit.Btn
import com.nekonaru.pedeef.ui.kit.LocalSnackbar
import com.nekonaru.pedeef.ui.kit.PasswordDialog
import com.nekonaru.pedeef.ui.kit.Options
import com.nekonaru.pedeef.ui.kit.PedeefTopBar
import com.nekonaru.pedeef.ui.kit.Spinner
import com.nekonaru.pedeef.ui.kit.fmtSize
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.ui.theme.toolIcon
import com.nekonaru.pedeef.tools.SECTIONS
import com.nekonaru.pedeef.tools.defaults
import com.nekonaru.pedeef.tools.str
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.runtime.LaunchedEffect
import java.io.File

class PickedFile(val name: String, val bytes: ByteArray)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolScreen(
  toolId: String,
  onBack: () -> Unit,
  onOpenViewer: (ByteArray, String) -> Unit,
  sharedTransitionScope: androidx.compose.animation.SharedTransitionScope? = null,
  animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope? = null,
) {
  val s = LocalPedeefStrings.current
  val indonesian = s === Id
  val context = LocalContext.current
  val tool = toolById(toolId)
  if (tool == null) {
    LaunchedEffect(toolId) { onBack() }
    return
  }
  val scope = rememberCoroutineScope()
  val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

  var picked by remember { mutableStateOf<List<PickedFile>>(emptyList()) }
  var opts by remember { mutableStateOf(defaults(tool.opts)) }
  // Saved defaults are merged once, and only while the form is still untouched.
  LaunchedEffect(tool.id) {
    val pristine = defaults(tool.opts)
    if (opts != pristine) return@LaunchedEffect
    val saved = withContext(Dispatchers.IO) { ToolDefaults.load(context)[tool.id] }
    // Re-check after the load: a tap during the read must win over the saved defaults.
    if (!saved.isNullOrBlank() && opts == pristine) {
      runCatching { JsonObject(pristine + (Json.parseToJsonElement(saved) as JsonObject)) }.getOrNull()?.let { opts = it }
    }
  }
  var busy by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }
  var results by remember { mutableStateOf<List<Output>?>(null) }
  val showMessage = LocalSnackbar.current ?: { _: String -> Unit }
  var presets by remember { mutableStateOf(emptyList<com.nekonaru.pedeef.data.Preset>()) }
  LaunchedEffect(Unit) {
    val loaded = withContext(Dispatchers.IO) { com.nekonaru.pedeef.data.Presets.load(context) }
    // A preset saved before the load returns wins over the older file snapshot.
    if (presets.isEmpty()) presets = loaded
  }
  var presetMenu by remember { mutableStateOf(false) }
  var locked by remember { mutableStateOf<List<Pair<String, ByteArray>>?>(null) } // queued locked PDFs: name to bytes
  var unlockError by remember { mutableStateOf<String?>(null) }
  var history by remember { mutableStateOf(emptyList<Operation>()) }
  LaunchedEffect(Unit) {
    val loaded = withContext(Dispatchers.IO) { OperationHistory.load(context) }
    if (history.isEmpty()) history = loaded
  }
  var showHistory by remember { mutableStateOf(false) }
  var showInfo by remember { mutableStateOf(false) }
  var previewText by remember { mutableStateOf("") }

  // A document handed over from the viewer (for example "edit pages") is consumed once.
  LaunchedEffect(Unit) {
    val handed = com.nekonaru.pedeef.ui.ToolInput.consume() ?: return@LaunchedEffect
    if (picked.isEmpty()) picked = listOf(PickedFile(handed.first, handed.second))
  }

  val incomingVersion = com.nekonaru.pedeef.ui.IncomingImages.version
  LaunchedEffect(incomingVersion) {
    if (tool.input == Input.Images && com.nekonaru.pedeef.ui.IncomingImages.items.isNotEmpty()) {
      val incoming = com.nekonaru.pedeef.ui.IncomingImages.items.map { (name, bytes) -> PickedFile(name, bytes) }
      picked = if (picked.isEmpty()) incoming else picked + incoming
      com.nekonaru.pedeef.ui.IncomingImages.clear()
    }
  }

  LaunchedEffect(picked) {
    if (tool.id == "metadata") {
      val f = picked.firstOrNull() ?: return@LaunchedEffect
      val d = withContext(Dispatchers.Default) {
        if (listOf("title", "author", "subject", "keywords").all { opts.str(it).isBlank() }) {
          runCatching { com.nekonaru.pedeef.engine.readDetails(f.bytes) }.getOrNull()
        } else {
          null
        }
      }
      if (d != null) {
        opts = kotlinx.serialization.json.JsonObject(
          mapOf(
            "title" to kotlinx.serialization.json.JsonPrimitive(d["title"].orEmpty()),
            "author" to kotlinx.serialization.json.JsonPrimitive(d["author"].orEmpty()),
            "subject" to kotlinx.serialization.json.JsonPrimitive(d["subject"].orEmpty()),
            "keywords" to kotlinx.serialization.json.JsonPrimitive(d["keywords"].orEmpty()),
          ),
        )
      }
    }
  }

  fun reset() {
    picked = emptyList()
    opts = defaults(tool.opts)
    results = null
    error = null

  }

  fun addFiles(new: List<PickedFile>, merge: Boolean = false) {
    val append = tool.input == Input.Images || tool.input == Input.Pdfs || tool.input == Input.Any
    val combined = when {
      append || merge -> picked + new
      else -> new.take(1)
    }
    // A single-PDF tool only reads files[0] for a fresh pick, but an unlock queue must survive.
    val next = if (tool.input == Input.Pdf && !merge) combined.take(1) else combined
    // Reject here, before the bytes are held, not later in run().
    if (next.sumOf { it.bytes.size.toLong() } > 256L * 1024 * 1024) {
      error = s.fileTooLarge
      return
    }
    picked = next
    results = null
  }

  val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
    scope.launch {
      var failedReads = 0
      val out = withContext(Dispatchers.IO) {
        // Running total: stop reading once the aggregate cap is reached, so peak memory stays bounded.
        var total = 0L
        val acc = ArrayList<PickedFile>()
        for (uri in uris) {
          if (total >= 256L * 1024 * 1024) { failedReads++; break }
          val file = readUri(context, uri) ?: run { failedReads++; continue }
          total += file.bytes.size
          acc.add(file)
        }
        acc
      }
      error = if (failedReads > 0) s.fileTooLarge else null
      // Owner-password-only files open with the empty string; try that before prompting.
      val plain = ArrayList<PickedFile>()
      val secret = ArrayList<Pair<String, ByteArray>>()
      for (f in out) {
        if (!mentionsEncrypt(f.bytes)) { plain.add(f); continue }
        val unlocked = withContext(Dispatchers.Default) { unlockBytes(f.bytes, "") }
        if (unlocked != null) plain.add(PickedFile(f.name, unlocked)) else secret.add(f.name to f.bytes)
      }
      if (plain.isNotEmpty()) addFiles(plain)
      if (secret.isNotEmpty()) locked = (locked ?: emptyList()) + secret
    }
  }
  val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
    scope.launch {
      var failedReads = 0
      val out = withContext(Dispatchers.IO) {
        // Running total: stop reading once the aggregate cap is reached, so peak memory stays bounded.
        var total = 0L
        val acc = ArrayList<PickedFile>()
        for (uri in uris) {
          if (total >= 256L * 1024 * 1024) { failedReads++; break }
          val file = readUri(context, uri) ?: run { failedReads++; continue }
          total += file.bytes.size
          acc.add(file)
        }
        acc
      }
      error = if (failedReads > 0) s.fileTooLarge else null
      if (out.isNotEmpty()) addFiles(out)
    }
  }

  fun pick() = when (tool.input) {
    Input.Images -> imagePicker.launch("image/*")
    Input.Any -> imagePicker.launch("*/*")
    Input.None -> Unit
    else -> pdfPicker.launch("application/pdf")
  }

  fun unlockNext(password: String) {
    val q = locked ?: return
    if (q.isEmpty()) { locked = null; unlockError = null; return }
    val (name, bytes) = q.first()
    scope.launch {
      val unlocked = withContext(Dispatchers.Default) { unlockBytes(bytes, password) }
      if (unlocked == null) {
        unlockError = s.passwordWrong
        return@launch
      }
      unlockError = null
      addFiles(listOf(PickedFile(name.replace(Regex("\\.pdf$", RegexOption.IGNORE_CASE), "") + ".pdf", unlocked)), merge = true)
      locked = q.drop(1).ifEmpty { null }
    }
  }

  fun run() {
    if (picked.isEmpty() && tool.input != Input.None) { error = s.pickFiles; return }
    val total = picked.sumOf { it.bytes.size.toLong() }
    if (total > 256L * 1024 * 1024) { error = s.fileTooLarge; return }
    scope.launch {
      busy = true
      error = null
  
      try {
        val outs = withContext(Dispatchers.Default) {
          when (tool.input) {
            Input.Images, Input.Pdfs, Input.Any -> tool.run(picked.map { com.nekonaru.pedeef.engine.Named(it.name, it.bytes) }, opts)
            Input.Pdf -> picked.flatMap { f -> tool.run(listOf(com.nekonaru.pedeef.engine.Named(f.name, f.bytes)), opts) }
            Input.None -> tool.run(emptyList(), opts)
          }
        }
        if (outs.isEmpty()) {
          results = null
          error = s.genericError
        } else {
        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
        results = outs
        history = withContext(Dispatchers.IO) { OperationHistory.add(
          context,
          Operation(
            id = "${System.currentTimeMillis()}",
            toolId = tool.id,
            toolName = tool.title(indonesian),
            time = System.currentTimeMillis(),
            outputs = outs.map { it.name + "." + it.ext },
            opts = JsonObject(opts.filterKeys { it.lowercase() !in setOf("password", "owner", "open") }).toString(),
          ),
        ) }
        }
      } catch (e: kotlinx.coroutines.CancellationException) {
        // Leaving the screen cancels the run; that is not an error to show.
        throw e
      } catch (e: UserError) {
        error = e.message
      } catch (e: Exception) {
        error = s.genericError
      } catch (e: Throwable) {
        // e.g. OutOfMemoryError on a hostile file
        error = s.genericError
      } finally {
        busy = false
      }
    }
  }

  fun saveAll() {
    val outs = results ?: return
    scope.launch {
      val done = withContext(Dispatchers.IO) {
        runCatching {
          val public = com.nekonaru.pedeef.data.PublicFiles.root(context)
          val root = public ?: FilesStore.root(context)
          var saved = 0
          for (o in outs) {
            val base = FilesStore.sanitizeName(o.name.removeSuffix(".pdf").ifEmpty { "output" })
            FilesStore.saveBytes(root, null, base, o.ext, o.bytes)
            saved++
          }
          saved to (public != null)
        }.getOrNull()
      }
      if (done != null) haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
      showMessage(if (done == null) s.genericError else String.format(java.util.Locale.getDefault(), s.savedNFiles, done.first))
    }
  }

  fun share(o: Output) {
    scope.launch {
      val file = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        // The extension comes from a user file name, so it is normalized before the path join.
        val ext = o.ext.lowercase().filter { it.isLetterOrDigit() }.take(8).ifEmpty { "bin" }
        File(dir, FilesStore.sanitizeName(o.name) + "." + ext).apply { writeBytes(o.bytes) }
      }
      val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.files", file)
      val intent = Intent(Intent.ACTION_SEND).apply {
        type = FilesStore.mimeOf(file.name)
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      context.startActivity(Intent.createChooser(intent, null))
    }
  }

  // Inline validation: flag bad numbers and patterns before the run, not after.
  val issues = remember(opts, tool) {
    tool.opts.mapNotNull { def ->
      if (def !is com.nekonaru.pedeef.tools.OptDef.Text) return@mapNotNull null
      // Hidden options are never validated.
      if (def.visible?.invoke(opts) == false) return@mapNotNull null
      val v = opts.str(def.key)
      if (v.isBlank()) return@mapNotNull null
      when {
        def.key.equals("pattern", true) && runCatching { Regex(v) }.isFailure -> s.invalidPattern
        // Only a plain number field: page lists like "1-3, 5" are not numbers.
        def.strip?.pattern == "[^0-9.]" && v.toFloatOrNull()?.isFinite() != true -> s.invalidNumber
        else -> null
      }
    }.distinct()
  }

  // The icon travels from its Home card into this header; without the scopes it just sits there.
  val sharedIconModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
    with(sharedTransitionScope) {
      Modifier.sharedElement(
        sharedContentState = rememberSharedContentState(key = "tool-${tool.id}"),
        animatedVisibilityScope = animatedVisibilityScope,
      )
    }
  } else Modifier

  Scaffold(
    topBar = {
      PedeefTopBar(
        title = tool.title(indonesian),
        onBack = onBack,
        titleContent = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              Modifier
                .then(sharedIconModifier)
                .size(38.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(13.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(toolIcon(tool.id), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.padding(start = 10.dp)) {
              Text(tool.title(indonesian), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
              SECTIONS.getOrNull(tool.section)?.let { sec ->
                Text(
                  if (indonesian) sec.second.second else sec.second.first,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        },
      )
    },
    bottomBar = {
      // The primary action stays reachable while the options scroll, on a quiet paper bar.
      Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
          androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
          Btn(
            text = tool.cta(indonesian),
            onClick = { run() },
            enabled = (picked.size >= tool.min || tool.input == Input.None) && issues.isEmpty(),
            busy = busy,
            // Edge to edge: keep the bar above the navigation bar and the keyboard.
            modifier = Modifier.fillMaxWidth()
              .navigationBarsPadding()
              .imePadding()
              .padding(horizontal = 16.dp, vertical = 10.dp),
          )
        }
      }
    },
  ) { padding ->
    Column(
      Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (tool.id in setOf("organize", "redact", "fillSign", "crop")) {
        val step = if (picked.isEmpty() && tool.input != Input.None) 0 else if (results == null) 1 else 2
        // A paper trail: numbered stamps joined by a hairline that fills as the wizard advances.
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
          // Every tool with a wizard takes a single PDF.
          listOf(s.pickFiles, s.preview, s.resultReady).forEachIndexed { i, label ->
            val active = i <= step
            Row(verticalAlignment = Alignment.CenterVertically, modifier = if (i < 2) Modifier.weight(1f) else Modifier) {
              Box(
                Modifier.size(24.dp).background(
                  if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                  androidx.compose.foundation.shape.CircleShape,
                ),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  "${i + 1}",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp, end = 6.dp),
              )
              if (i < 2) {
                Box(
                  Modifier
                    .weight(1f)
                    .height(1.5.dp)
                    .background(
                      if (i < step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                      androidx.compose.foundation.shape.RoundedCornerShape(1.dp),
                    ),
                )
              }
            }
          }
        }
      }
      Text(tool.desc(indonesian), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

      // Step 1: pick files (not shown for tools that take no file)
      if (tool.input != Input.None) {
        when {
        picked.isEmpty() -> OutlinedButton(onClick = { pick() }, shape = RoundedCornerShape(percent = 50), modifier = Modifier.fillMaxWidth().height(52.dp)) {
          Icon(if (tool.input == Input.Images) Icons.Default.Image else Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
          Text(
            when (tool.input) {
              Input.Images -> s.pickImages
              Input.Pdfs, Input.Pdf -> s.pickFiles
              Input.Any -> s.pickFilesAny
              Input.None -> s.pickFiles
            },
            Modifier.padding(start = 8.dp),
          )
        }
        else -> {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              "${picked.size} " + if (tool.input == Input.Images) (if (indonesian) "gambar dipilih" else "images selected") else (if (indonesian) "PDF dipilih" else "PDFs selected"),
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.weight(1f),
            )
            TextButtonLike(onClick = { pick() }, label = if (tool.input == Input.Pdf) s.pickFiles else s.pickImages)
            IconButton(onClick = { reset() }) { Icon(Icons.Default.Close, contentDescription = s.cancel) }
          }
          picked.forEachIndexed { i, f ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
              if (picked.size > 1 && tool.input != Input.Pdf) {
                // Reorder controls for multi-file tools (merge, mix, zip, workflow).
                IconButton(onClick = { picked = picked.swap(i, i - 1) }, enabled = i > 0) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = s.moveUp) }
                IconButton(onClick = { picked = picked.swap(i, i + 1) }, enabled = i < picked.size - 1) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = s.moveDown) }
              }
              if (mentionsEncrypt(f.bytes)) Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
              Text(f.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 4.dp))
              Text(fmtSize(f.bytes.size.toLong()), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              IconButton(onClick = { picked = picked.filterIndexed { index, _ -> index != i }; results = null }) { Icon(Icons.Default.Close, contentDescription = s.delete) }
            }
          }
        }
      }
      }

      // Step 2: tool-specific editor or generic options
      when (tool.id) {
        "organize" -> OrganizeEditor(picked.firstOrNull()?.bytes, opts, com.nekonaru.pedeef.tools.ToolContext.cacheDir) { opts = it }
        "redact" -> RedactEditor(picked.firstOrNull()?.bytes, opts, com.nekonaru.pedeef.tools.ToolContext.cacheDir) { opts = it }
        "fillSign" -> FillSignEditor(picked.firstOrNull()?.bytes, opts, com.nekonaru.pedeef.tools.ToolContext.cacheDir) { opts = it }
        "crop" -> Column {
          Options(tool.opts, opts, indonesian, onChange = { opts = it }, positionHint = s.positionHint)
          if (opts.str("mode") != "resize") CropEditor(picked.firstOrNull()?.bytes, opts, com.nekonaru.pedeef.tools.ToolContext.cacheDir) { opts = it }
        }
        "workflow" -> WorkflowEditor(opts) { opts = it }
        else -> if (tool.opts.isNotEmpty()) Options(tool.opts, opts, indonesian, onChange = { opts = it }, positionHint = s.positionHint)
      }

      if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)

      // Presets
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = {
          val stamp = java.text.SimpleDateFormat("MMdd-HHmm", java.util.Locale.US).format(java.util.Date())
          val name = tool.title(indonesian) + " " + stamp
          scope.launch {
            presets = withContext(Dispatchers.IO) {
              com.nekonaru.pedeef.data.Presets.save(
                context,
                com.nekonaru.pedeef.data.Preset(
                  "${tool.id}-${System.currentTimeMillis()}", name, tool.id,
                  // Never store passwords in a preset: they are also exported in backups.
                  JsonObject(opts.filterKeys { it.lowercase() !in setOf("password", "owner", "open") }),
                ),
              )
            }
            showMessage(s.savedTo)
          }
        }, modifier = Modifier.weight(1f)) { Text(s.savePreset) }
        Box(modifier = Modifier.weight(1f)) {
          OutlinedButton(onClick = { presetMenu = true }, modifier = Modifier.fillMaxWidth()) { Text(s.loadPreset) }
          androidx.compose.material3.DropdownMenu(expanded = presetMenu, onDismissRequest = { presetMenu = false }) {
            val mine = presets.filter { it.toolId == tool.id }
            if (mine.isEmpty()) androidx.compose.material3.DropdownMenuItem(text = { Text(s.presets) }, onClick = { presetMenu = false })
            mine.forEach { p ->
              androidx.compose.material3.DropdownMenuItem(text = { Text(p.name) }, onClick = {
                opts = JsonObject(p.opts.filterKeys { it.lowercase() !in setOf("password", "owner", "open") })
                results = null
                presetMenu = false
              })
            }
          }
        }
      }

      // v3 defaults, workflow and history. FlowRow keeps long labels whole on narrow screens.
      androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Dimens.Sm),
        verticalArrangement = Arrangement.spacedBy(Dimens.Sm),
      ) {
        OutlinedButton(onClick = {
          scope.launch {
            withContext(Dispatchers.IO) {
              ToolDefaults.save(context, tool.id, JsonObject(opts.filterKeys { it.lowercase() !in setOf("password", "owner", "open") }).toString())
            }
            showMessage(s.savedTo)
          }
        }) { Text(s.saveAsDefault, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(onClick = {
          scope.launch {
            withContext(Dispatchers.IO) {
              Workflows.add(
                context,
                Workflow(
                  id = "wf-${System.currentTimeMillis()}",
                  name = tool.title(indonesian),
                  steps = listOf(WorkflowStep("step-1", tool.id, JsonObject(opts.filterKeys { it.lowercase() !in setOf("password", "owner", "open") }))),
                ),
              )
            }
            showMessage(s.savedTo)
          }
        }) { Text(s.saveWorkflow, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(onClick = { showHistory = true }) { Text(s.history, maxLines = 1, overflow = TextOverflow.Ellipsis) }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Sm)) {
        OutlinedButton(onClick = { showInfo = true }, modifier = Modifier.weight(1f)) { Text(s.toolInfo, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(onClick = {
          opts = defaults(tool.opts)
          showMessage(s.done)
        }, modifier = Modifier.weight(1f)) { Text(s.resetDefaults, maxLines = 1, overflow = TextOverflow.Ellipsis) }
      }
      LaunchedEffect(picked, opts) { previewText = "" }
      if (picked.isNotEmpty() && !tool.noPreview) {
        OutlinedButton(onClick = {
          scope.launch {
            val first = picked.first()
            // Bounded so a heavy tool cannot leave the preview spinning forever.
            val out = withTimeoutOrNull(20_000L) {
              // runInterruptible delivers cancellation to the blocking tool call; the result is
              // discarded on timeout instead of being shown late.
              runInterruptible(Dispatchers.Default) {
                runCatching { tool.run(listOf(com.nekonaru.pedeef.engine.Named(first.name, first.bytes)), opts).firstOrNull() }.getOrNull()
              }
            }
            previewText = if (out == null) s.genericError else {
              val text = String(out.bytes.copyOfRange(0, minOf(out.bytes.size, 400)), Charsets.UTF_8)
              if (text.contains("\u0000") || out.ext == "pdf") "${out.name}.${out.ext}  -  ${out.bytes.size} bytes" else text
            }
          }
        }, modifier = Modifier.fillMaxWidth()) { Text(s.livePreview) }
        if (previewText.isNotEmpty()) Text(previewText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      // Validation messages (the flags are computed once, above the Scaffold).
      issues.forEach {
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      }

      // Results
      AnimatedVisibility(
        visible = results != null,
        enter = expandVertically() + fadeIn(androidx.compose.animation.core.tween(220)),
        exit = shrinkVertically() + fadeOut(androidx.compose.animation.core.tween(120)),
      ) {
      results?.let { outs ->
        // A small pop on the check marks the finished run without a toast.
        var popped by remember(outs) { mutableStateOf(false) }
        // A second run replaces the list, so the check pops again.
        LaunchedEffect(outs) { popped = true }
        val reduced = com.nekonaru.pedeef.ui.theme.LocalMotionSpec.current.short == 0
        val checkScale by androidx.compose.animation.core.animateFloatAsState(
          targetValue = if (popped) 1f else 0.6f,
          animationSpec = if (reduced) androidx.compose.animation.core.snap() else androidx.compose.animation.core.spring(dampingRatio = 0.5f),
          label = "resultPop",
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.scale(checkScale),
          )
          Text(
            s.resultReady,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = Dimens.Sm),
          )
        }
        for (o in outs) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            Icon(if (o.ext == "pdf") Icons.Default.Article else if (o.ext == "jpg" || o.ext == "png") Icons.Default.Image else Icons.Default.Article, contentDescription = null, modifier = Modifier.size(18.dp))
            Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
              Text(o.name + "." + o.ext, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text(fmtSize(o.bytes.size.toLong()), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (o.ext == "pdf") {
              TextButtonLike(onClick = { onOpenViewer(o.bytes, o.name + ".pdf") }, label = s.openResult)
            }
            IconButton(onClick = { share(o) }) { Icon(Icons.Default.Share, contentDescription = s.share) }
          }
        }
        Btn(text = s.save + " (" + outs.size + ")", onClick = { saveAll() }, modifier = Modifier.fillMaxWidth())
      }
      }

      Box(Modifier.padding(bottom = 32.dp))
    }

    if (showInfo) {
      androidx.compose.material3.AlertDialog(
        onDismissRequest = { showInfo = false },
        title = { Text(tool.title(indonesian)) },
        text = {
          Column {
            Text(tool.desc(indonesian))
            val accepted = when (tool.input) {
              Input.Pdf -> "PDF"
              Input.Pdfs -> "PDF (1+)"
              Input.Images -> if (indonesian) "Gambar" else "Images"
              Input.Any -> "PDF / Images"
              Input.None -> "-"
            }
            Text("${s.acceptsFiles}: $accepted", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = Dimens.Sm))
            if (tool.input != Input.None) {
              Text("${s.minimumFiles}: ${tool.min}", style = MaterialTheme.typography.labelMedium)
            }
          }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { showInfo = false }) { Text(s.ok) } },
      )
    }

    if (showHistory) {
      androidx.compose.material3.AlertDialog(
        onDismissRequest = { showHistory = false },
        title = { Text(s.history) },
        text = {
          Column(Modifier.verticalScroll(rememberScrollState())) {
            val mine = history.filter { it.toolId == tool.id }
            if (mine.isEmpty()) Text(s.filesEmpty)
            mine.forEach { op ->
              androidx.compose.material3.TextButton(onClick = {
                opts = runCatching { Json.parseToJsonElement(op.opts) as? JsonObject ?: opts }.getOrDefault(opts)
                showHistory = false
                showMessage(s.repeatRun)
              }) {
                Text("${s.repeatRun}  -  ${java.text.SimpleDateFormat("d MMM HH:mm", java.util.Locale.ROOT).format(java.util.Date(op.time))}")
              }
            }
          }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { showHistory = false }) { Text(s.ok) } },
      )
    }

    // Password prompt for locked PDFs
    locked?.firstOrNull()?.let { (name, _) ->
      PasswordDialog(
        title = s.passwordPrompt + " " + name,
        error = unlockError,
        onSubmit = { unlockNext(it) },
        onDismiss = { locked = null; unlockError = null },
      )
    }
  }
}

@Composable
private fun TextButtonLike(onClick: () -> Unit, label: String) {
  OutlinedButton(onClick = onClick, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), shape = RoundedCornerShape(percent = 50)) { Text(label) }
}



private fun List<PickedFile>.swap(a: Int, b: Int): List<PickedFile> {
  if (a < 0 || b < 0 || a >= size || b >= size) return this
  return toMutableList().apply { val t = this[a]; this[a] = this[b]; this[b] = t }
}

private fun readUri(context: android.content.Context, uri: Uri): PickedFile? {
  return try {
    val name = context.contentResolver.query(uri, null, null, null, null)?.use { c ->
      val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
      if (c.moveToFirst() && idx >= 0) c.getString(idx) else null
    } ?: uri.lastPathSegment ?: "file"
    // Capped read: a hostile provider must not be able to hand us a giant file.
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readCapped(256L * 1024 * 1024) } ?: return null
    PickedFile(name, bytes)
  } catch (_: Exception) {
    null
  }
}
