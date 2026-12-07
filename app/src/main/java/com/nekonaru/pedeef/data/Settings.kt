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
)

object Settings {
  private val json = Json { ignoreUnknownKeys = true }

  private fun fileOf(appContext: android.content.Context) = File(appContext.filesDir, "settings.json")

  fun load(appContext: android.content.Context): SettingsState =
    runCatching { json.decodeFromString<SettingsState>(fileOf(appContext).readText()) }.getOrDefault(SettingsState())

  fun save(appContext: android.content.Context, state: SettingsState) {
    // Atomic write: a kill mid-write must not reset the app lock flag to its default.
    runCatching {
      val file = fileOf(appContext)
      val tmp = File(file.parentFile, file.name + ".tmp")
      tmp.writeText(json.encodeToString(state))
      if (!tmp.renameTo(file)) {
        file.delete()
        check(tmp.renameTo(file)) { "Could not save settings." }
      }
    }
  }
}
