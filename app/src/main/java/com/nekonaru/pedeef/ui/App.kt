package com.nekonaru.pedeef.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.collectAsState
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.navigation.navArgument
import com.nekonaru.pedeef.data.Settings
import com.nekonaru.pedeef.data.SettingsState
import com.nekonaru.pedeef.i18n.En
import com.nekonaru.pedeef.i18n.Id
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.i18n.Strings
import com.nekonaru.pedeef.ui.files.FilesScreen
import com.nekonaru.pedeef.ui.home.HomeScreen
import com.nekonaru.pedeef.ui.kit.LocalSnackbar
import com.nekonaru.pedeef.ui.kit.LocalSnackbarAction
import com.nekonaru.pedeef.ui.scan.ScannerScreen
import com.nekonaru.pedeef.ui.settings.SettingsScreen
import com.nekonaru.pedeef.ui.tool.ToolScreen
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.ui.theme.LocalMotionSpec
import com.nekonaru.pedeef.ui.theme.Motion
import com.nekonaru.pedeef.ui.theme.PedeefTheme
import com.nekonaru.pedeef.ui.viewer.ViewerScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Bytes handed to the viewer between navigation calls (too big for route arguments). */
object ViewerPayload {
  var bytes: ByteArray? = null
  var name: String = "document.pdf"

  /** 1-based page to open at, consumed once by the viewer. 0 means continue where the user left. */
  var startPage: Int = 0

  /** True when the payload is already stored in the file tree (Files tab, tools); false for incoming VIEW/SEND copies. */
  var persisted: Boolean = true

  /** Size of the file as opened, kept when a password unlock replaces the bytes. */
  var originalSize: Int = 0

  /** Bumped on every set or clear; observe with LaunchedEffect(ViewerPayload.version). */
  var version by androidx.compose.runtime.mutableIntStateOf(0)
    private set

  fun set(bytes: ByteArray?, name: String, persisted: Boolean, keepSize: Boolean = false) {
    this.bytes = bytes
    this.name = name
    this.persisted = persisted
    if (!keepSize || originalSize <= 0) originalSize = bytes?.size ?: 0
    this.version = version + 1
  }

  fun clear() {
    bytes = null
    persisted = true
    startPage = 0
    originalSize = 0
    this.version = version + 1
  }
}

/** A message from the entry point (for example a file that could not be read), shown once. */
object LaunchMessage {
  private val queue = ArrayDeque<String>()
  var version by androidx.compose.runtime.mutableIntStateOf(0)
    private set

  @Synchronized
  fun post(message: String) {
    queue.addLast(message)
    version++
  }

  @Synchronized
  fun consume(): String? = if (queue.isEmpty()) null else queue.removeFirst()
}

/** A document handed from the viewer to a tool, consumed once by the tool screen. */
object ToolInput {
  var bytes: ByteArray? = null
  var name: String = "document.pdf"

  fun set(data: ByteArray, fileName: String) {
    bytes = data
    name = fileName
  }

  fun consume(): Pair<String, ByteArray>? {
    val data = bytes ?: return null
    val fileName = name
    bytes = null
    return fileName to data
  }
}

/** Images handed to the app by another app's share sheet, consumed once by an image tool. */
object IncomingImages {
  var items: List<Pair<String, ByteArray>> = emptyList()
    private set
  var version by androidx.compose.runtime.mutableIntStateOf(0)
    private set

  fun set(files: List<Pair<String, ByteArray>>) {
    items = files
    version++
  }

  fun clear() {
    items = emptyList()
    version++
  }
}

/** Launcher shortcut picked by the user; consumed once by AppShell. */
object ShortcutRoute {
  var target: String? = null
    private set
  var version by androidx.compose.runtime.mutableIntStateOf(0)
    private set

  /** route like "scan" or "tool/merge". */
  fun open(route: String) {
    target = route
    version = version + 1
  }

  fun consume() {
    target = null
  }
}

@Composable
fun App() {
  val context = LocalContext.current
  // The tab budget follows the device heap, like the render cache.
  LaunchedEffect(Unit) {
    val memoryClass = ((context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager)?.memoryClass ?: 128)
    com.nekonaru.pedeef.ui.viewer.DocumentTabs.maxTotalBytes = (memoryClass * 1024L * 1024 / 2).coerceAtMost(256L * 1024 * 1024)
  }
  var settings by remember { mutableStateOf(Settings.load(context)) }
  val systemLocales = LocalConfiguration.current.locales.toLanguageTags()
  // One resolution rule, shared with the widget.
  val strings = com.nekonaru.pedeef.i18n.stringsFor(settings.language, systemLocales)
  // One writer: overlapping saves to the same AtomicFile could interleave and leave invalid JSON.
  val saveScope = remember { kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO.limitedParallelism(1)) }
  fun update(transform: (SettingsState) -> SettingsState) {
    settings = transform(settings)
    // The UI state changes immediately; the small JSON write stays off the main thread.
    val snapshot = settings
    saveScope.launch { Settings.save(context, snapshot) }
  }
  // Storage access is required to use the app. Android 10 has no direct grant, so it is the
  // only version that runs on private storage.
  var storageGranted by remember { mutableStateOf(com.nekonaru.pedeef.data.PublicFiles.hasAccess(context)) }
  val storageRequired = android.os.Build.VERSION.SDK_INT != android.os.Build.VERSION_CODES.Q
  androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
    // Recheck after the user returns from the system permission screen.
    storageGranted = com.nekonaru.pedeef.data.PublicFiles.hasAccess(context)
  }
  val lockState: LockState = androidx.lifecycle.viewmodel.compose.viewModel()
  // While the lock is on, keep the last page out of the recents thumbnail and screenshots.
  val activity = context as? android.app.Activity
  LaunchedEffect(settings.appLockEnabled) {
    val window = activity?.window ?: return@LaunchedEffect
    if (settings.appLockEnabled) {
      window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
    } else {
      window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
    }
  }
  LaunchedEffect(lockState.unlocked) {
    // Tab bytes are plaintext documents: drop them when the app locks.
    if (!lockState.unlocked) com.nekonaru.pedeef.ui.viewer.DocumentTabs.clear()
  }
  LaunchedEffect(settings.appLockEnabled) {
    // No PIN on this device (for example a backup restored the flag but not the PIN): never lock out.
    if (settings.appLockEnabled && !com.nekonaru.pedeef.data.AppLock.isConfigured(context)) {
      lockState.unlocked = true
      update { it.copy(appLockEnabled = false) }
    }
    if (!settings.appLockEnabled) lockState.unlocked = true
  }
  androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_STOP) {
    if (settings.appLockEnabled) lockState.lastStop = android.os.SystemClock.elapsedRealtime()
  }
  androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_START) {
    if (settings.appLockEnabled && lockState.lastStop > 0 && android.os.SystemClock.elapsedRealtime() - lockState.lastStop >= settings.appLockTimeoutMin * 60_000L) {
      lockState.unlocked = false
    }
    lockState.lastStop = 0L
  }
  PedeefTheme(settings) {
    androidx.compose.runtime.CompositionLocalProvider(LocalPedeefStrings provides strings) {
      if (settings.appLockEnabled && !lockState.unlocked) {
        LockScreen(onUnlocked = { lockState.unlocked = true })
      } else {
        androidx.compose.foundation.layout.Box {
          val nav = rememberNavController()
          AppShell(nav, strings, settings, ::update)
          // Drawn over the app instead of replacing it, so navigation state survives a
          // revoke and regrant.
          if (settings.onboardingDone && storageRequired && !storageGranted) {
            StorageGate(onGranted = { storageGranted = true })
          }
        }
      }
    }
  }
}

private enum class Tab { Tools, Files, Settings }

@Composable
private fun AppShell(nav: NavHostController, strings: Strings, settings: SettingsState, update: ((SettingsState) -> SettingsState) -> Unit) {
  var tab by rememberSaveable { mutableStateOf(Tab.Tools) }
  var filesInitialDir by rememberSaveable { mutableStateOf<String?>(null) }
  val onTab: (Tab) -> Unit = { tab = it }
  val backStack by nav.currentBackStackEntryAsState()
  // visibleEntries still contains the shell while it fades out, so the bar does not
  // disappear (and reflow the content) at the start of a push.
  val visibleEntries by nav.visibleEntries.collectAsState()
  val showBar = visibleEntries.any { it.destination.route == "shell" }
  val motion = LocalMotionSpec.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val showMessage: (String) -> Unit = { message ->
    scope.launch { snackbarHostState.currentSnackbarData?.dismiss(); snackbarHostState.showSnackbar(message) }
  }
  // A message from the entry point (for example an unreadable shared file) is shown once.
  LaunchedEffect(com.nekonaru.pedeef.ui.LaunchMessage.version) {
    com.nekonaru.pedeef.ui.LaunchMessage.consume()?.let { showMessage(it) }
  }
  val showAction: (String, String, () -> Unit) -> Unit = { message, label, action ->
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result = snackbarHostState.showSnackbar(message, actionLabel = label, duration = androidx.compose.material3.SnackbarDuration.Short)
      if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) action()
    }
  }
  fun openViewer(bytes: ByteArray, name: String, persisted: Boolean = true) {
    // Register the document as a tab before showing it.
    com.nekonaru.pedeef.ui.viewer.DocumentTabs.open(name, bytes, persisted)
    ViewerPayload.set(bytes, name, persisted)
    nav.navigate("viewer")
  }
  LaunchedEffect(ViewerPayload.version, backStack?.destination?.route, settings.onboardingDone) {
    // If an incoming PDF was saved by the launcher (or reopened from a tool), jump straight into the viewer.
    if (com.nekonaru.pedeef.ui.ViewerPayload.bytes != null && nav.currentDestination?.route == "shell" && settings.onboardingDone) {
      openViewer(ViewerPayload.bytes!!, ViewerPayload.name, ViewerPayload.persisted)
    }
  }
  LaunchedEffect(ShortcutRoute.version, backStack?.destination?.route, settings.onboardingDone) {
    // Launcher shortcut picked: go straight to the target screen, even if it was tapped while another
    // screen was open or while onboarding was still showing.
    val target = ShortcutRoute.target ?: return@LaunchedEffect
    if (settings.onboardingDone) {
      ShortcutRoute.consume()
      if (nav.currentDestination?.route != "shell") {
        // The viewer may be further back in the stack, so always drop its payload and
        // plaintext tabs before returning to the shell.
        ViewerPayload.clear()
        com.nekonaru.pedeef.ui.viewer.DocumentTabs.clear()
        nav.popBackStack("shell", false)
      }
      nav.navigate(target)
    }
  }
  CompositionLocalProvider(LocalSnackbar provides showMessage, LocalSnackbarAction provides showAction) {
  androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
    // Window width before insets: a display cutout must not flip the layout.
    val wide = maxWidth >= 600.dp
    val destinations = listOf(
      Triple(Tab.Tools, Icons.Default.Home, strings.homeTab),
      Triple(Tab.Files, Icons.Default.Folder, strings.files),
      Triple(Tab.Settings, Icons.Default.Settings, strings.settings),
    )
    // One Scaffold and one content call site: a width change must not dispose the
    // NavHost subtree and cancel running work such as a batch.
    androidx.compose.material3.Scaffold(
      modifier = Modifier.safeDrawingPadding(),
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        // Bars belong to the shell, and not to onboarding.
        if (!wide && showBar && settings.onboardingDone) {
          PedeefDock(
            destinations = destinations,
            current = tab,
            onSelect = onTab,
          )
        }
      },
    ) { padding ->
      androidx.compose.foundation.layout.Row(Modifier.padding(padding).fillMaxSize()) {
        if (wide && showBar && settings.onboardingDone) androidx.compose.material3.NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
          header = {
            Box(
              Modifier.padding(top = Dimens.Sm, bottom = Dimens.Lg).size(48.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(com.nekonaru.pedeef.R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
              )
            }
          },
        ) {
          destinations.forEach { (target, icon, label) ->
            androidx.compose.material3.NavigationRailItem(
              selected = tab == target,
              onClick = { onTab(target) },
              icon = { Icon(icon, contentDescription = null) },
              label = { Text(label) },
              colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
              ),
            )
          }
        }
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
      if (!settings.onboardingDone) {
        OnboardingScreen(
          onDone = { update { it.copy(onboardingDone = true) } },
          onLanguage = { lang -> update { it.copy(language = lang) } },
          // The resolved language, so "system" on an Indonesian phone checks the Indonesian chip.
          language = if (strings === Id) "id" else "en",
          onTrySample = {
            // Generate off the main thread, then hand the sample to the viewer.
            scope.launch {
              val sample = withContext(kotlinx.coroutines.Dispatchers.Default) {
                com.nekonaru.pedeef.engine.textToPdf(
                  if (strings === Id) {
                    """Selamat datang di Pedeef!

File ini adalah contoh yang dibuat di perangkatmu.

Coba:
- buka menu titik tiga di viewer untuk info dokumen
- geser antar halaman
- pilih teks dari menu

Semua alat berjalan tanpa jaringan."""
                  } else {
                    """Welcome to Pedeef!

This file is a sample generated on your device.

Try:
- the overflow menu in the viewer for document info
- swiping between pages
- selecting text from the menu

Every tool runs without a network."""
                  },
                  "A4",
                  14,
                )
              }
              com.nekonaru.pedeef.ui.ViewerPayload.set(sample, "Pedeef sample.pdf", persisted = false)
              update { it.copy(onboardingDone = true) }
            }
          },
        )
        return@Box
      }
      // One motion language for every route change: decelerate in, accelerate out,
      // scaled by the system animation setting through MotionSpec.
      // One shared transition scope for the whole nav graph: a tool icon can travel
      // from its card on Home into the tool screen's header.
      SharedTransitionLayout {
      NavHost(
        navController = nav,
        startDestination = "shell",
        enterTransition = {
          fadeIn(tween(motion.medium, easing = com.nekonaru.pedeef.ui.theme.Motion.Decelerate)) +
            slideIntoContainer(
              androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.End,
              initialOffset = { it / 8 },
              animationSpec = tween(motion.medium, easing = com.nekonaru.pedeef.ui.theme.Motion.Decelerate),
            )
        },
        exitTransition = {
          fadeOut(tween(motion.short, easing = com.nekonaru.pedeef.ui.theme.Motion.Accelerate))
        },
        popEnterTransition = {
          fadeIn(tween(motion.medium, easing = com.nekonaru.pedeef.ui.theme.Motion.Decelerate))
        },
        popExitTransition = {
          fadeOut(tween(motion.medium, easing = com.nekonaru.pedeef.ui.theme.Motion.Accelerate)) +
            slideOutOfContainer(
              androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.End,
              targetOffset = { it / 8 },
              animationSpec = tween(motion.medium, easing = com.nekonaru.pedeef.ui.theme.Motion.Accelerate),
            )
        },
      ) {
        composable("shell") {
          // The nav destination's visibility scope, captured before the tab AnimatedContent shadows it.
          val animationScope = this
          AnimatedContent(
            targetState = tab,
            transitionSpec = {
              // Tabs are peers, not a stack: the content settles in place instead of sliding sideways.
              (
                fadeIn(tween(motion.medium, easing = com.nekonaru.pedeef.ui.theme.Motion.Decelerate)) +
                  scaleIn(initialScale = 0.985f, animationSpec = tween(motion.medium, easing = com.nekonaru.pedeef.ui.theme.Motion.Decelerate))
                ) togetherWith (
                fadeOut(tween(motion.short, easing = com.nekonaru.pedeef.ui.theme.Motion.Accelerate)) +
                  scaleOut(targetScale = 0.995f, animationSpec = tween(motion.short))
                )
            },
            label = "tab",
          ) { current ->
            when (current) {
              Tab.Tools -> HomeScreen(
                onOpenTool = { nav.navigate("tool/$it") },
                onScan = { nav.navigate("scan") },
              onBatch = { nav.navigate("batch") },
                onOpenViewer = { bytes, name -> openViewer(bytes, name) },
                gridColumns = settings.gridColumns,
                hiddenSections = settings.hiddenSections.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet(),
                coachMarksDone = settings.coachMarksDone,
                onCoachDone = { update { it.copy(coachMarksDone = true) } },
                onToggleColumns = { update { it.copy(gridColumns = if (it.gridColumns == 2) 3 else 2) } },
                onOpenFolder = { path -> filesInitialDir = path; tab = Tab.Files },
                toolView = settings.toolView,
                sharedTransitionScope = this@SharedTransitionLayout,
                animatedVisibilityScope = animationScope,
              )
              Tab.Files -> FilesScreen(
                onOpenViewer = { bytes, name -> openViewer(bytes, name) },
                hidePreview = settings.hidePreview,
                onCompare = { a, an, b, bn ->
                  com.nekonaru.pedeef.ui.compare.ComparePayload.set(an, a, bn, b)
                  nav.navigate("compare")
                },
                initialDir = filesInitialDir,
                onInitialDirUsed = { filesInitialDir = null },
              )
              Tab.Settings -> SettingsScreen(settings = settings, update = update)
            }
          }
        }
        composable("batch") { com.nekonaru.pedeef.ui.batch.BatchScreen(onBack = { nav.popBackStack() }) }
        composable("tool/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
          val id = entry.arguments?.getString("id").orEmpty()
          ToolScreen(
            toolId = id,
            onBack = { nav.popBackStack() },
            // A tool result is not saved yet: the viewer must offer Save to files.
            onOpenViewer = { bytes, name -> openViewer(bytes, name, persisted = false) },
            sharedTransitionScope = this@SharedTransitionLayout,
            animatedVisibilityScope = this,
          )
        }
        composable("compare") { com.nekonaru.pedeef.ui.compare.CompareScreen(onBack = { nav.popBackStack() }, nightMode = settings.nightMode) }
        composable("scan") { ScannerScreen(onBack = { nav.popBackStack() }, onOpenViewer = { bytes, name -> openViewer(bytes, name) }) }
        composable("viewer") {
          ViewerScreen(
            onBack = { ViewerPayload.clear(); nav.popBackStack() },
            nightMode = settings.nightMode,
            onToggleNightMode = { update { s -> s.copy(nightMode = !s.nightMode) } },
            gesturesEnabled = settings.gestures,
            readingMode = settings.readingMode,
            nightScheduleEnabled = settings.nightScheduleEnabled,
            nightStart = settings.nightStart,
            nightEnd = settings.nightEnd,
            readerTheme = settings.readerTheme,
            onEditPages = { nav.navigate("tool/organize") },
          )
        }
      }
      }
    }
  }
  }
}
}
}

/**
 * Floating ink dock: three destinations on one dark pill surface. The active
 * destination sits on a solid primary pill; inactive ones stay quiet in inverse ink.
 * Kept as one Surface so the bar reads as a single object, not three buttons.
 */
@Composable
private fun PedeefDock(
  destinations: List<Triple<Tab, ImageVector, String>>,
  current: Tab,
  onSelect: (Tab) -> Unit,
) {
  val motion = LocalMotionSpec.current
  val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
  Box(
    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    Surface(
      shape = RoundedCornerShape(percent = 50),
      color = MaterialTheme.colorScheme.inverseSurface,
      shadowElevation = 8.dp,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        destinations.forEach { (target, icon, label) ->
          val selected = current == target
          val tint by animateColorAsState(
            if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.75f),
            animationSpec = motion.motion(Motion.select()),
            label = "dockTint",
          )
          val pill by animateColorAsState(
            if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            animationSpec = motion.motion(Motion.select()),
            label = "dockPill",
          )
          val scale by animateFloatAsState(
            if (selected) 1f else 0.92f,
            animationSpec = motion.motion(Motion.select()),
            label = "dockScale",
          )
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = {
                  if (!selected) haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                  onSelect(target)
                },
              )
              .width(84.dp)
              .padding(vertical = 4.dp),
          ) {
            Box(
              Modifier
                .size(width = 52.dp, height = 30.dp)
                .background(pill, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }.size(21.dp),
              )
            }
            Text(
              label,
              style = MaterialTheme.typography.labelSmall,
              color = tint,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
