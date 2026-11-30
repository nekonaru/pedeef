package com.nekonaru.pedeef

import com.nekonaru.pedeef.data.Recipe
import com.nekonaru.pedeef.data.Recipes
import com.nekonaru.pedeef.data.SettingsState
import com.nekonaru.pedeef.data.SortProfile
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V5DataTest {
  private val json = Json { ignoreUnknownKeys = true }

  @Test
  fun oldSettingsLoadWithNewFields() {
    val old = """{"themeMode":"dark","language":"id","appLockEnabled":true}"""
    val settings = json.decodeFromString<SettingsState>(old)
    assertEquals(false, settings.nightScheduleEnabled)
    assertEquals(false, settings.coachMarksDone)
    assertEquals("", settings.lastRecipeId)
  }

  @Test
  fun recipeRoundTrip() {
    val recipe = Recipe("r1", "Daily compress", "w1", "{name}-{date}", "", 50)
    val decoded = json.decodeFromString<Recipe>(json.encodeToString(recipe))
    assertEquals("r1", decoded.id)
    assertEquals("{name}-{date}", decoded.outputPattern)
  }

  @Test
  fun variablesExpand() {
    val out = Recipes.expand("{name}-{n}-{date}-{time}", "scan", 3)
    assertTrue(out.startsWith("scan-3-"))
    assertTrue(out.length > 12)
  }

  @Test
  fun sortProfileRoundTrip() {
    val profile = SortProfile("p1", "Large PDFs", "size", "pdf")
    val decoded = json.decodeFromString<SortProfile>(json.encodeToString(profile))
    assertEquals("size", decoded.sort)
    assertEquals("pdf", decoded.filter)
  }
}
