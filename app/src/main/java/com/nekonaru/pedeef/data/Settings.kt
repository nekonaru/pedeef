package com.nekonaru.pedeef.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/** App settings, persisted as JSON in filesDir. */
@Serializable
data class SettingsState(
  val themeMode: String = "system", // system | light | dark
  val scheme: String = "ember", // ember | cherry | arctic
  val dynamicColor: Boolean = false,
  val language: String = "system", // system | en | id
  val onboardingDone: Boolean = false,
  val nightMode: Boolean = false, // invert page colors in the viewer for dark reading
  val motion: String = "system", // system | reduced | full
  val fontScale: String = "normal", // small | normal | large
  val autoCleanupDays: Int = 30,
  val gestures: Boolean = true,
  val customAccent: String = "", // optional hex color, empty means use the selected scheme
  val appLockEnabled: Boolean = false,
  val appLockTimeoutMin: Int = 5,
  val hidePreview: Boolean = false,
  val nightStart: Int = 19,
  val nightEnd: Int = 6,
  val readingMode: String = "continuous", // continuous | single
  val nightScheduleEnabled: Boolean = false,
  val coachMarksDone: Boolean = false,
  val lastRecipeId: String = "",
  val gridColumns: Int = 2,
  val hiddenSections: String = "", // comma separated section indices
  val readerTheme: String = "white", // white | paper | dark
  val toolView: String = "grid", // grid | list
)

object Settings {
  private val json = Json { ignoreUnknownKeys = true }

  private fun fileOf(appContext: android.content.Context) = File(appContext.filesDir, "settings.json")

  @Synchronized
  fun load(appContext: android.content.Context): SettingsState = runCatching {
    // AtomicFile finishes any interrupted write and falls back to its backup.
    val text = try {
      androidx.core.util.AtomicFile(fileOf(appContext)).readFully().toString(Charsets.UTF_8)
    } catch (_: Exception) {
      fileOf(appContext).readText()
    }
    json.decodeFromString<SettingsState>(text)
  }.getOrDefault(SettingsState())

  @Synchronized
  fun save(appContext: android.content.Context, state: SettingsState) {
    // AtomicFile keeps the previous file intact until the new one is fully written and renamed,
    // so a kill mid-write cannot reset the app lock flag to its default.
    runCatching {
      val file = androidx.core.util.AtomicFile(fileOf(appContext))
      val out = file.startWrite()
      try {
        out.write(json.encodeToString(state).toByteArray(Charsets.UTF_8))
        file.finishWrite(out)
      } catch (t: Throwable) {
        file.failWrite(out)
        throw t
      }
    }
  }
}
