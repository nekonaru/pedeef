package com.nekonaru.pedeef

import com.nekonaru.pedeef.data.ActivityEntry
import com.nekonaru.pedeef.data.SavedSearch
import com.nekonaru.pedeef.data.SettingsState
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V4DataTest {
  private val json = Json { ignoreUnknownKeys = true }

  @Test
  fun oldSettingsStillLoadWithNewFields() {
    val old = """{"themeMode":"light","scheme":"ember","onboardingDone":true,"autoCleanupDays":7}"""
    val settings = json.decodeFromString<SettingsState>(old)
    assertEquals(false, settings.appLockEnabled)
    assertEquals(5, settings.appLockTimeoutMin)
    assertEquals("continuous", settings.readingMode)
    assertEquals(7, settings.autoCleanupDays)
  }

  @Test
  fun savedSearchRoundTrip() {
    val item = SavedSearch("s1", "Large PDFs", "report", "large")
    val decoded = json.decodeFromString<SavedSearch>(json.encodeToString(item))
    assertEquals("s1", decoded.id)
    assertEquals("large", decoded.filter)
  }

  @Test
  fun activityEntryRoundTrip() {
    val entry = ActivityEntry("a1", "move", "report.pdf", 100L)
    val decoded = json.decodeFromString<ActivityEntry>(json.encodeToString(entry))
    assertEquals("move", decoded.action)
    assertTrue(decoded.target.contains("report"))
  }
}
