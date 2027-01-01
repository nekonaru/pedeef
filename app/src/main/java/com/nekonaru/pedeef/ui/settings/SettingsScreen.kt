package com.nekonaru.pedeef.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.data.AppLock
import com.nekonaru.pedeef.data.FilesStore
import com.nekonaru.pedeef.data.PublicFiles
import com.nekonaru.pedeef.data.SettingsState
import com.nekonaru.pedeef.data.UpdateCheck
import com.nekonaru.pedeef.data.UpdateResult
import com.nekonaru.pedeef.i18n.Id
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.kit.LocalSnackbar
import com.nekonaru.pedeef.ui.kit.ConfirmDialog
import com.nekonaru.pedeef.ui.kit.Group
import com.nekonaru.pedeef.ui.kit.GroupLabel
import com.nekonaru.pedeef.ui.kit.ListRow
import com.nekonaru.pedeef.ui.kit.PedeefChip
import com.nekonaru.pedeef.ui.kit.PedeefTopBar
import com.nekonaru.pedeef.ui.kit.pressScale
import com.nekonaru.pedeef.ui.kit.rememberPressSource
import com.nekonaru.pedeef.ui.kit.fmtSize
import com.nekonaru.pedeef.ui.theme.BrandStyle
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.ui.theme.LocalMotionSpec
import com.nekonaru.pedeef.ui.theme.Motion
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.io.File

/** Single source of truth for the displayed version (build.gradle.kts versionName). */
val PEDEEF_VERSION: String = com.nekonaru.pedeef.BuildConfig.VERSION_NAME

/** Backup files from other versions may carry fields this build does not know. */
private val backupJsonReader = Json { ignoreUnknownKeys = true }

private const val PRIVACY_EN = """Pedeef is built to be private:

1. Every tool, the scanner and OCR run on your phone. No file ever leaves the device unless you share it yourself or save a copy through the system file picker.
2. The only network use is the "Check for updates" request, which fetches the latest release tag from GitHub when you tap it. No personal data is sent, nothing is tracked.
3. Files you create are stored in Download/Pedeef (or inside the app if you deny storage access). You can delete them anytime from Settings or with any file manager.
4. The optional document scanner uses the Google Play services document scanner. Images it captures stay on your phone and are processed into PDFs by Pedeef.
5. You can ask for your data deletion by deleting the app and its files. Pedeef stores nothing anywhere else.

Last updated: November 2026. Contact: nekonaru on GitHub."""

private const val PRIVACY_ID = """Pedeef dibuat untuk menjaga privasi:

1. Semua alat, pemindai, dan OCR berjalan di ponselmu. File tidak pernah keluar dari perangkat kecuali kamu sendiri yang membagikannya atau menyalinnya lewat file picker sistem.
2. Satu-satunya penggunaan jaringan adalah "Periksa pembaruan", yang mengambil tag rilis terbaru dari GitHub saat kamu mengetuknya. Tidak ada data pribadi yang dikirim, tidak ada pelacakan.
3. File yang kamu buat disimpan di Download/Pedeef (atau di dalam aplikasi jika akses penyimpanan ditolak). Kamu bisa menghapusnya kapan pun dari Pengaturan atau file manager apa pun.
4. Pemindai dokumen opsional memakai pemindai dokumen Google Play services. Gambar yang diambil tetap di ponselmu dan diproses menjadi PDF oleh Pedeef.
5. Kamu bisa meminta penghapusan data dengan menghapus aplikasi dan file-nya. Pedeef tidak menyimpan apa pun di tempat lain.

Terakhir diperbarui: November 2026. Kontak: nekonaru di GitHub."""

private const val LICENSES_EN = """Pedeef is MIT licensed. It stands on these open source projects:

- Apache PDFBox (via PdfBox-Android, Tom Roush) - Apache 2.0
- Jetpack Compose, Material 3, Activity, Navigation, Lifecycle - Apache 2.0
- kotlinx.coroutines, kotlinx.serialization - Apache 2.0
- ML Kit Text Recognition - Google ML Kit terms
- ML Kit Document Scanner (Google Play services) - Google Play services terms
- Poppins font (Indian Type Foundry) - SIL Open Font License 1.1

See THIRD_PARTY_NOTICES.md in the repository for full notices."""

private const val LICENSES_ID = """Pedeef berlisensi MIT. Pedeef berdiri di atas proyek open source berikut:

- Apache PDFBox (via PdfBox-Android, Tom Roush) - Apache 2.0
- Jetpack Compose, Material 3, Activity, Navigation, Lifecycle - Apache 2.0
- kotlinx.coroutines, kotlinx.serialization - Apache 2.0
- ML Kit Text Recognition - Google ML Kit terms
- ML Kit Document Scanner (Google Play services) - Google Play services terms
- Font Poppins (Indian Type Foundry) - SIL Open Font License 1.1

Lihat THIRD_PARTY_NOTICES.md di repositori untuk pemberitahuan lengkap."""

private val SPONSORS = listOf(
  Triple("GitHub Sponsors", "github.com/sponsors/nekonaru", "https://github.com/sponsors/nekonaru"),
  Triple("Saweria", "saweria.co/nekonaruu", "https://saweria.co/nekonaruu"),
  Triple("SociaBuzz", "sociabuzz.com/nekonaru/donate", "https://sociabuzz.com/nekonaru/donate"),
  Triple("BagiBagi", "bagibagi.co/Nekonaru", "https://bagibagi.co/Nekonaru"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(settings: SettingsState, update: ((SettingsState) -> SettingsState) -> Unit) {
  val s = LocalPedeefStrings.current
  val indonesian = s === Id
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var storageRoot by remember { mutableStateOf(PublicFiles.root(context)) }
  val privateFallback = remember { FilesStore.root(context) }
  val infoRoot = storageRoot ?: privateFallback
  var refresh by remember { mutableStateOf(0) }
  // The user may grant access in the system screen and come back: recompute on resume.
  androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
    storageRoot = PublicFiles.root(context)
    refresh++
  }
  var showClear by remember { mutableStateOf(false) }
  var showPrivacy by remember { mutableStateOf(false) }
  var showLicenses by remember { mutableStateOf(false) }
  var showSponsor by remember { mutableStateOf(false) }
  var updateStatus by remember { mutableStateOf<UpdateResult?>(null) }
  var checking by remember { mutableStateOf(false) }
  var backupJson by remember { mutableStateOf("") }
  var showPin by remember { mutableStateOf(false) }
  // "set" asks for a new PIN, "disable" requires the current one before turning the lock off.
  var pinMode by remember { mutableStateOf("set") }
  var pinConfirm by remember { mutableStateOf("") }
  var pinInput by remember { mutableStateOf("") }
  var pinError by remember { mutableStateOf("") }
  val showMessage = LocalSnackbar.current ?: { _: String -> Unit }
  val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
    if (uri != null) scope.launch(Dispatchers.IO) {
      val ok = runCatching {
        val out = context.contentResolver.openOutputStream(uri) ?: return@runCatching false
        out.use { it.write(backupJson.toByteArray()) }
        true
      }.getOrDefault(false)
      withContext(Dispatchers.Main) { showMessage(if (ok) s.done else s.genericError) }
    }
  }
  val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
    if (uri != null) scope.launch(Dispatchers.IO) {
      val cap = 4 * 1024 * 1024
      var tooLarge = false
      val raw = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
          val buffer = ByteArray(cap + 1)
          var total = 0
          while (total < buffer.size) {
            val read = input.read(buffer, total, buffer.size - total)
            if (read < 0) break
            total += read
          }
          if (total > cap) { tooLarge = true; null } else String(buffer, 0, total, Charsets.UTF_8)
        }
      }.getOrNull()
      val parsed = raw?.takeIf { it.isNotBlank() }?.let { runCatching { Json.parseToJsonElement(it) as? JsonObject }.getOrNull() }
      var restored: SettingsState? = null
      if (parsed != null) {
        com.nekonaru.pedeef.data.Workflows.importJson(context, raw!!)
        restored = runCatching { parsed["settings"]?.let { backupJsonReader.decodeFromString<SettingsState>(it.toString()) } }.getOrNull()
        runCatching {
          parsed["presets"]?.let { element ->
            val incoming = Json.decodeFromString<List<com.nekonaru.pedeef.data.Preset>>(element.toString())
            incoming.forEach { com.nekonaru.pedeef.data.Presets.save(context, it) }
          }
        }
      }
      withContext(Dispatchers.Main) {
        if (parsed == null) {
          showMessage(if (tooLarge) s.fileTooLarge else s.genericError)
        } else {
          val state = restored
          // A hand-edited backup must not be able to set a negative timeout or cleanup window.
          if (state != null) update {
            state.copy(
              autoCleanupDays = state.autoCleanupDays.coerceIn(0, 3650),
              appLockTimeoutMin = state.appLockTimeoutMin.coerceIn(0, 1440),
            )
          }
          showMessage(s.done)
        }
      }
    }
  }

  // Size/count walks run on a background thread so opening Settings never stalls the UI.
  val totalSize by androidx.compose.runtime.produceState(initialValue = 0L, refresh) {
    value = withContext(Dispatchers.IO) { FilesStore.totalSize(infoRoot) }
  }
  val fileCount by androidx.compose.runtime.produceState(initialValue = 0, refresh) {
    value = withContext(Dispatchers.IO) { FilesStore.countIn(infoRoot) }
  }
  val cacheSize by androidx.compose.runtime.produceState(initialValue = 0L, refresh) {
    value = withContext(Dispatchers.IO) { context.cacheDir.walkTopDown().filter { it.isFile }.take(2_000).sumOf { it.length() } }
  }
  val granted = storageRoot != null

  fun checkUpdate() {
    scope.launch {
      checking = true
      updateStatus = null
      updateStatus = UpdateCheck.check(PEDEEF_VERSION)
      checking = false
    }
  }

  fun openUrl(url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
  }

  val scroll = rememberScrollState()
  var settingsQuery by remember { mutableStateOf("") }
  val sectionPositions = remember { androidx.compose.runtime.mutableStateMapOf<String, Float>() }
  val sectionKeywords = remember {
    mapOf(
      "appearance" to "theme color scheme dark light font size motion animation accent grid sections night schedule reading background",
      "backupRestore" to "backup restore export import",
      "language" to "language english indonesia",
      "filesTitle" to "files storage cache index search permission",
      "about" to "about version update sponsor developer github privacy license",
      "appLock" to "lock pin password security timeout accent reading hide preview",
      "activityLog" to "activity log history",
      "more" to "privacy license open source",
    )
  }
  LaunchedEffect(settingsQuery) {
    val q = settingsQuery.trim()
    if (q.isEmpty()) return@LaunchedEffect
    kotlinx.coroutines.delay(200)
    val labels = mapOf(
      "appearance" to "Appearance Tampilan",
      "backupRestore" to "Backup and restore Cadangan",
      "language" to "Language Bahasa",
      "filesTitle" to "Files File",
      "about" to "About Tentang",
      "appLock" to "App lock Kunci",
      "activityLog" to "Activity log Aktivitas",
      "more" to "More Lainnya",
    )
    val key = sectionPositions.entries
      .filter { (k, _) -> k.contains(q, true) || sectionKeywords[k]?.contains(q, true) == true || labels[k]?.contains(q, true) == true }
      .minByOrNull { it.value }?.key ?: return@LaunchedEffect
    scroll.animateScrollTo((sectionPositions[key] ?: 0f).toInt())
  }
  Scaffold(topBar = { PedeefTopBar(title = s.settingsTitle) }) { padding ->
    Column(Modifier.padding(padding)) {
      // Pinned above the scrolling content, so it stays visible while searching.
      OutlinedTextField(
        value = settingsQuery,
        onValueChange = { settingsQuery = it },
        placeholder = { Text(s.searchSettings) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(percent = 50),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.Lg).padding(bottom = Dimens.Sm),
      )
      Column(
        Modifier
          .weight(1f)
          .verticalScroll(scroll)
          .padding(start = Dimens.Lg, end = Dimens.Lg, bottom = Dimens.Xl),
        verticalArrangement = Arrangement.spacedBy(Dimens.Xs),
      ) {
      // Header card: app identity
      ElevatedCard(
        shape = RoundedCornerShape(Dimens.CardRadius),
        modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm, bottom = Dimens.Lg),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(Dimens.Lg),
        ) {
          Image(
            painter = androidx.compose.ui.res.painterResource(com.nekonaru.pedeef.R.drawable.ic_launcher_foreground),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)),
          )
          Column(Modifier.padding(start = Dimens.Md).weight(1f)) {
            Text("Pedeef", style = BrandStyle, color = MaterialTheme.colorScheme.onSurface)
            Text(
              s.homeTagline,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
          ) {
            Text(
              "v$PEDEEF_VERSION",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = Dimens.Sm, vertical = Dimens.Xs),
            )
          }
        }
      }

      SearchableLabel("appearance", s.appearance) { key, y -> sectionPositions[key] = y }
      Group {
        Column(Modifier.padding(Dimens.Lg), verticalArrangement = Arrangement.spacedBy(Dimens.Lg)) {
          Column {
            Text(if (indonesian) "Mode" else "Mode", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm)) {
              listOf("system" to s.themeSystem, "light" to s.themeLight, "dark" to s.themeDark).forEachIndexed { i, (modeKey, label) ->
                SegmentedButton(
                  selected = settings.themeMode == modeKey,
                  onClick = { update { it.copy(themeMode = modeKey) } },
                  shape = SegmentedButtonDefaults.itemShape(i, 3),
                  modifier = Modifier.weight(1f),
                ) { Text(label) }
              }
            }
          }
          Column {
            Text(s.scheme, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(
              horizontalArrangement = Arrangement.spacedBy(20.dp),
              modifier = Modifier.fillMaxWidth().padding(top = Dimens.Md),
            ) {
              SchemeCard(0xFF4338CA.toInt(), s.schemeEmber, settings.scheme == "ember", Modifier.weight(1f)) { update { it.copy(scheme = "ember") } }
              SchemeCard(0xFF9D174D.toInt(), s.schemeCherry, settings.scheme == "cherry", Modifier.weight(1f)) { update { it.copy(scheme = "cherry") } }
              SchemeCard(0xFF0369A1.toInt(), s.schemeArctic, settings.scheme == "arctic", Modifier.weight(1f)) { update { it.copy(scheme = "arctic") } }
            }
          }
          if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Column(Modifier.weight(1f)) {
                Text(s.dynamicColor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(s.dynamicColorHint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(checked = settings.dynamicColor, onCheckedChange = { v -> update { it.copy(dynamicColor = v) } })
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
              Text(s.nightMode, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
              Text(s.nightModeHint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = settings.nightMode, onCheckedChange = { v -> update { it.copy(nightMode = v) } })
          }
          Column {
            Text(s.motionSetting, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            // Chips instead of a segmented row: "Follow system" is too long for one third of a phone.
            androidx.compose.foundation.layout.FlowRow(
              modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm),
              horizontalArrangement = Arrangement.spacedBy(Dimens.Sm),
              verticalArrangement = Arrangement.spacedBy(Dimens.Sm),
            ) {
              listOf("system" to s.motionSystem, "reduced" to s.motionReduced, "full" to s.motionFull).forEach { (key, label) ->
                PedeefChip(
                  selected = settings.motion == key,
                  onClick = { update { it.copy(motion = key) } },
                  label = label,
                )
              }
            }
          }
          Column {
            Text(s.fontScale, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm)) {
              listOf("small" to s.fontSmall, "normal" to s.fontNormal, "large" to s.fontLarge).forEachIndexed { i, (key, label) ->
                SegmentedButton(
                  selected = settings.fontScale == key,
                  onClick = { update { it.copy(fontScale = key) } },
                  shape = SegmentedButtonDefaults.itemShape(i, 3),
                  modifier = Modifier.weight(1f),
                ) { Text(label) }
              }
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
              Text(s.gesturesSetting, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            }
            Switch(checked = settings.gestures, onCheckedChange = { v -> update { it.copy(gestures = v) } })
          }
          Column {
            Text(s.toolView, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm)) {
              listOf("grid" to s.viewGrid, "list" to s.viewList).forEachIndexed { i, (key, label) ->
                SegmentedButton(
                  selected = settings.toolView == key,
                  onClick = { update { it.copy(toolView = key) } },
                  shape = SegmentedButtonDefaults.itemShape(i, 2),
                  modifier = Modifier.weight(1f),
                ) { Text(label) }
              }
            }
          }
          Column {
            Text(s.gridColumns, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm)) {
              listOf(2 to "2", 3 to "3").forEachIndexed { i, (value, label) ->
                SegmentedButton(
                  selected = settings.gridColumns == value,
                  onClick = { update { it.copy(gridColumns = value) } },
                  shape = SegmentedButtonDefaults.itemShape(i, 2),
                  modifier = Modifier.weight(1f),
                ) { Text(label) }
              }
            }
          }
          Column {
            Text(s.hiddenSections, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            val hidden = settings.hiddenSections.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = Dimens.Sm), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              com.nekonaru.pedeef.tools.SECTIONS.forEachIndexed { i, sec ->
                PedeefChip(
                  selected = i !in hidden,
                  onClick = {
                    val next = if (i in hidden) hidden - i else hidden + i
                    update { it.copy(hiddenSections = next.sorted().joinToString(",")) }
                  },
                  label = if (indonesian) sec.second.second else sec.second.first,
                )
              }
            }
          }
          Column {
            Text(s.readerTheme, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm)) {
              listOf("white" to s.themeWhite, "paper" to s.themePaper, "dark" to s.themeDark).forEachIndexed { i, (key, label) ->
                SegmentedButton(
                  selected = settings.readerTheme == key,
                  onClick = { update { it.copy(readerTheme = key) } },
                  shape = SegmentedButtonDefaults.itemShape(i, 3),
                  modifier = Modifier.weight(1f),
                ) { Text(label) }
              }
            }
          }
          Column {
            Text(s.nightSchedule, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = Dimens.Sm)) {
              Switch(checked = settings.nightScheduleEnabled, onCheckedChange = { v -> update { it.copy(nightScheduleEnabled = v) } })
              Text("${settings.nightStart}:00 - ${settings.nightEnd}:00", modifier = Modifier.padding(start = Dimens.Md))
            }
          }
        }
      }

      SearchableLabel("backupRestore", s.backupRestore) { k, y -> sectionPositions[k] = y }
      Group {
        ListRow(Icons.Default.SaveAlt, s.exportBackup, null, onClick = {
          scope.launch(Dispatchers.IO) {
            val json = """
              {"settings":${kotlinx.serialization.json.Json.encodeToString(settings)},
               "presets":${Json.encodeToString(com.nekonaru.pedeef.data.Presets.load(context))},
               "workflows":${com.nekonaru.pedeef.data.Workflows.exportJson(context)}}
            """.trimIndent()
            withContext(Dispatchers.Main) { backupJson = json; exportLauncher.launch("pedeef-backup.json") }
          }
        })
        ListRow(Icons.Default.FolderOpen, s.importBackup, null, onClick = { importLauncher.launch("application/json") })
        ListRow(Icons.Default.Delete, s.clearHistoryAll, null, onClick = {
          scope.launch(Dispatchers.IO) {
            com.nekonaru.pedeef.data.OperationHistory.clear(context)
            withContext(Dispatchers.Main) { showMessage(s.done) }
          }
        })
      }

      SearchableLabel("language", s.language) { k, y -> sectionPositions[k] = y }
      Group {
        Column(Modifier.padding(Dimens.Lg)) {
          Text(s.language, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm)) {
            listOf("system" to s.themeSystem, "en" to "English", "id" to "Indonesia").forEachIndexed { i, (langKey, label) ->
              SegmentedButton(
                selected = settings.language == langKey,
                onClick = { update { it.copy(language = langKey) } },
                shape = SegmentedButtonDefaults.itemShape(i, 3),
                modifier = Modifier.weight(1f),
              ) { Text(label) }
            }
          }
        }
      }

      SearchableLabel("filesTitle", s.filesTitle) { k, y -> sectionPositions[k] = y }
      Group {
        ListRow(
          Icons.Default.FolderOpen,
          if (granted) "Download/Pedeef" else s.savedToApp,
          "$fileCount " + (if (indonesian) "file" else "files") + "  •  " + fmtSize(totalSize),
        )
        if (!granted) {
          ListRow(Icons.Default.FolderOpen, s.storageAccessButton, s.storageAccessBody, onClick = { PublicFiles.requestManageAllFilesAccess(context) })
        }
        ListRow(Icons.Default.FolderOpen, s.clearCache, fmtSize(cacheSize), onClick = {
          scope.launch(Dispatchers.IO) {
            context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            withContext(Dispatchers.Main) { refresh++ }
          }
        })
        ListRow(Icons.Default.Search, s.rebuildIndex, null, onClick = {
          scope.launch(Dispatchers.IO) {
            val candidates = infoRoot.walkTopDown().filter { it.isFile && it.name.endsWith(".pdf", true) }.take(50).toList()
            runCatching { com.nekonaru.pedeef.data.SearchIndex.indexAll(context, candidates) }
            withContext(Dispatchers.Main) { showMessage(s.done) }
          }
        })
        ListRow(Icons.Default.Delete, s.clearIndex, null, onClick = {
          scope.launch(Dispatchers.IO) { com.nekonaru.pedeef.data.SearchIndex.clear(context) }
          showMessage(s.done)
        })
        ListRow(Icons.Default.Delete, s.clearAppData, null, onClick = { showClear = true }, danger = true)
      }

      SearchableLabel("about", s.about) { k, y -> sectionPositions[k] = y }
      Group {
        ListRow(
          Icons.Default.Info,
          s.versionRow,
          if (checking) s.checkingUpdates else when (val r = updateStatus) {
            null -> "v$PEDEEF_VERSION"
            is UpdateResult.UpToDate -> s.upToDate
            is UpdateResult.UpdateAvailable -> s.updateAvailable.format(r.tag)
            is UpdateResult.Failed -> s.checkFailed
          },
          onClick = { if (!checking) checkUpdate() },
          trailing = { if (checking) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp) },
        )
        ListRow(
          Icons.Default.AccountCircle,
          "Nicolas Dwi Dharma",
          "github.com/nekonaru",
          onClick = { openUrl("https://github.com/nekonaru") },
          trailing = { Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp)) },
        )
        ListRow(
          Icons.Default.Favorite,
          s.sponsor,
          if (indonesian) "Dukung pengembang Pedeef" else "Support the developer",
          onClick = { showSponsor = true },
        )
      }

      SearchableLabel("appLock", s.appLock) { k, y -> sectionPositions[k] = y }
      Group {
        Column(Modifier.padding(Dimens.Lg)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
              Text(s.appLock, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
              Text(s.autoLock, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = settings.appLockEnabled, onCheckedChange = { enabled ->
              pinInput = ""
              pinError = ""
              pinMode = if (enabled) "set" else "disable"
              // Turning the lock off needs the current PIN, not just a tap.
              showPin = true
            })
          }
          Text(s.customAccentText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = Dimens.Md))
          OutlinedTextField(
            value = settings.customAccent,
            onValueChange = { raw -> update { it.copy(customAccent = raw.filter { c -> c.isDigit() || c.lowercaseChar() in 'a'..'f' }.take(6)) } },
            singleLine = true,
            placeholder = { Text("B8471F") },
            modifier = Modifier.fillMaxWidth().padding(top = Dimens.Xs),
          )
          Text(s.autoLockMinutes, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = Dimens.Md))
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm)) {
            listOf(1, 5, 15).forEachIndexed { i, minutes ->
              SegmentedButton(
                selected = settings.appLockTimeoutMin == minutes,
                onClick = { update { it.copy(appLockTimeoutMin = minutes) } },
                shape = SegmentedButtonDefaults.itemShape(i, 3),
                modifier = Modifier.weight(1f),
              ) { Text("$minutes") }
            }
          }
          Text(s.readingMode, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = Dimens.Md))
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Sm)) {
            listOf("continuous" to s.continuousPages, "single" to s.singlePage).forEachIndexed { i, (key, label) ->
              SegmentedButton(
                selected = settings.readingMode == key,
                onClick = { update { it.copy(readingMode = key) } },
                shape = SegmentedButtonDefaults.itemShape(i, 2),
                modifier = Modifier.weight(1f),
              ) { Text(label) }
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = Dimens.Md)) {
            Column(Modifier.weight(1f)) {
              Text(s.hidePreviews, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            }
            Switch(checked = settings.hidePreview, onCheckedChange = { v -> update { it.copy(hidePreview = v) } })
          }
        }
      }

      SearchableLabel("activityLog", s.activityLog) { k, y -> sectionPositions[k] = y }
      Group {
        ListRow(Icons.Default.Delete, s.clearActivity, null, onClick = {
          scope.launch(Dispatchers.IO) {
            com.nekonaru.pedeef.data.ActivityLog.clear(context)
            withContext(Dispatchers.Main) { showMessage(s.done) }
          }
        })
      }

      SearchableLabel("more", if (indonesian) "Lainnya" else "More") { k, y -> sectionPositions[k] = y }
      Group {
        ListRow(Icons.Default.PrivacyTip, s.privacyPolicy, null, onClick = { showPrivacy = true })
        ListRow(Icons.Default.Description, s.openSource, null, onClick = { showLicenses = true })
      }
      Box(Modifier.padding(bottom = Dimens.Xl))
      }
    }
  }

  if (showPin) {
    AlertDialog(
      onDismissRequest = { showPin = false; pinInput = ""; pinError = "" },
      title = { Text(if (pinMode == "disable") s.enterPin else s.setPin) },
      text = {
        Column {
          OutlinedTextField(
            value = pinInput,
            onValueChange = { raw -> pinInput = raw.filter { it.isDigit() }.take(8); pinError = "" },
            singleLine = true,
            placeholder = { Text(s.pinDigits) },
            isError = pinError.isNotEmpty(),
          )
          // A typo in a new PIN would lock the user out: ask twice.
          if (pinMode == "set") {
            OutlinedTextField(
              value = pinConfirm,
              onValueChange = { raw -> pinConfirm = raw.filter { it.isDigit() }.take(8); pinError = "" },
              singleLine = true,
              placeholder = { Text(s.pinDigits) },
              modifier = Modifier.padding(top = Dimens.Sm),
            )
          }
          if (pinError.isNotEmpty()) Text(pinError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      },
      confirmButton = {
        TextButton(onClick = {
          if (pinMode == "disable") {
            scope.launch {
              val ok = withContext(Dispatchers.Default) { AppLock.verify(context, pinInput) }
              withContext(Dispatchers.Main) {
                if (!ok) {
                  pinError = if (AppLock.lockedOut(context)) s.pinLocked else s.pinWrong
                } else {
                  update { it.copy(appLockEnabled = false) }
                  showPin = false
                  pinInput = ""
                  scope.launch(Dispatchers.IO) { AppLock.clear(context) }
                  showMessage(s.done)
                }
              }
            }
            return@TextButton
          }
          if (pinMode == "set" && pinInput != pinConfirm) {
            pinError = s.pinMismatch
            return@TextButton
          }
          scope.launch {
            var ok = withContext(Dispatchers.Default) { AppLock.configure(context, pinInput) }
            // A concurrent "turn lock off" clear could have deleted the PIN right after it was
            // written; re-check and write it again instead of starting with no PIN.
            if (ok) ok = withContext(Dispatchers.Default) {
              AppLock.isConfigured(context) || AppLock.configure(context, pinInput)
            }
            withContext(Dispatchers.Main) {
              if (!ok) pinError = s.pinDigits
              else {
                update { it.copy(appLockEnabled = true) }
                showPin = false
                pinInput = ""
                pinConfirm = ""
                showMessage(s.done)
              }
            }
          }
        }) { Text(s.ok) }
      },
      dismissButton = { TextButton(onClick = { showPin = false; pinInput = "" }) { Text(s.cancel) } },
    )
  }

  if (showClear) {
    ConfirmDialog(
      title = s.clearAppData,
      body = s.clearAppDataConfirm,
      confirm = s.delete,
      dismiss = s.cancel,
      danger = true,
      onConfirm = {
        showClear = false
        scope.launch(Dispatchers.IO) {
          infoRoot.walkTopDown().filter { it.isFile }.forEach { runCatching { it.delete() } }
          infoRoot.walkTopDown().filter { it.isDirectory && it != infoRoot }.sortedByDescending { it.depth }.forEach { runCatching { it.delete() } }
          withContext(Dispatchers.Main) { refresh++ }
        }
      },
      onDismiss = { showClear = false },
    )
  }
  if (showPrivacy) {
    ModalBottomSheet(onDismissRequest = { showPrivacy = false }) {
      Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Dimens.Xl, vertical = Dimens.Md)) {
        Text(s.privacyPolicy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(if (indonesian) PRIVACY_ID else PRIVACY_EN, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = Dimens.Md))
      }
    }
  }
  if (showLicenses) {
    ModalBottomSheet(onDismissRequest = { showLicenses = false }) {
      Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Dimens.Xl, vertical = Dimens.Md)) {
        Text(s.openSource, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(if (indonesian) LICENSES_ID else LICENSES_EN, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = Dimens.Md))
      }
    }
  }

  if (showSponsor) {
    AlertDialog(
      onDismissRequest = { showSponsor = false },
      title = { Text(s.sponsor, fontWeight = FontWeight.SemiBold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.Xs)) {
          Text(s.sponsorBody)
          Box(Modifier.size(Dimens.Xs))
          for ((name, short, url) in SPONSORS) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Dimens.ControlRadius)).clickable { openUrl(url) }.padding(Dimens.Md),
            ) {
              Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
              }
              Column(Modifier.padding(start = Dimens.Md).weight(1f)) {
                Text(name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(short, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { showSponsor = false }) { Text(s.ok, fontWeight = FontWeight.SemiBold) } },
    )
  }
}

private val File.depth: Int get() = absolutePath.count { it == '/' || it == '\\' }

@Composable
private fun SearchableLabel(key: String, text: String, onPosition: (String, Float) -> Unit) {
  Box(Modifier.onGloballyPositioned { onPosition(key, it.positionInParent().y) }) { GroupLabel(text) }
}

@Composable
private fun SchemeCard(color: Int, name: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
  // A small preview of the app in that scheme, better than a bare dot.
  val accent = androidx.compose.ui.graphics.Color(color)
  val container = accent.copy(alpha = 0.18f)
  val source = rememberPressSource()
  // Selection is answered by ink: the outline darkens, the card lifts and the check pops in.
  val motion = LocalMotionSpec.current
  val border by animateColorAsState(
    if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
    animationSpec = motion.motion(Motion.select()),
    label = "schemeBorder",
  )
  val mark by animateFloatAsState(if (selected) 1f else 0f, motion.motion(Motion.select()), label = "schemeMark")
  val lift by animateFloatAsState(if (selected) 1.03f else 1f, motion.motion(Motion.select()), label = "schemeLift")
  Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
    Surface(
      onClick = onClick,
      shape = RoundedCornerShape(18.dp),
      tonalElevation = 1.dp,
      border = BorderStroke(if (selected) 2.dp else 1.dp, border),
      interactionSource = source,
      modifier = Modifier.fillMaxWidth().height(64.dp).pressScale(source, 0.97f).graphicsLayer { scaleX = lift; scaleY = lift },
    ) {
      Box {
        Column(Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp))) {
          Box(Modifier.fillMaxWidth().height(14.dp).background(accent))
          Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.fillMaxWidth(0.8f).height(5.dp).background(container, RoundedCornerShape(3.dp)))
            Box(Modifier.fillMaxWidth(0.55f).height(5.dp).background(container, RoundedCornerShape(3.dp)))
            Box(Modifier.fillMaxWidth(0.7f).height(5.dp).background(accent.copy(alpha = 0.4f), RoundedCornerShape(3.dp)))
          }
        }
        if (mark > 0.01f) {
          Box(
            Modifier
              .align(Alignment.TopEnd)
              .padding(4.dp)
              .size(15.dp)
              .graphicsLayer { scaleX = mark; scaleY = mark }
              .background(accent, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Default.Check, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(10.dp))
          }
        }
      }
    }
    Text(name, style = MaterialTheme.typography.labelMedium, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, modifier = Modifier.padding(top = Dimens.Xs))
  }
}
