package com.nekonaru.pedeef

import com.nekonaru.pedeef.data.IndexedDocument
import com.nekonaru.pedeef.data.ReadingItem
import com.nekonaru.pedeef.data.SavedSignature
import com.nekonaru.pedeef.data.SettingsState
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class V10DataTest {
  private val json = Json { ignoreUnknownKeys = true }

  @Test
  fun oldSettingsLoadWithNewFields() {
    val old = """{"themeMode":"dark","language":"id"}"""
    val settings = json.decodeFromString<SettingsState>(old)
    assertEquals(2, settings.gridColumns)
    assertEquals("", settings.hiddenSections)
  }

  @Test
  fun indexedDocumentRoundTrip() {
    val doc = IndexedDocument("/a/b.pdf", 100L, 200L, listOf("hello world", "second page"))
    val decoded = json.decodeFromString<IndexedDocument>(json.encodeToString(doc))
    assertEquals(2, decoded.pages.size)
    assertEquals("hello world", decoded.pages[0])
  }

  @Test
  fun readingItemRoundTrip() {
    val item = ReadingItem("/a/b.pdf", "reading", 5L)
    val decoded = json.decodeFromString<ReadingItem>(json.encodeToString(item))
    assertEquals("reading", decoded.status)
  }

  @Test
  fun savedSignatureRoundTrip() {
    val sig = SavedSignature("s1", "Main", "/files/sign-images/s1.png")
    val decoded = json.decodeFromString<SavedSignature>(json.encodeToString(sig))
    assertEquals("Main", decoded.name)
  }
}
