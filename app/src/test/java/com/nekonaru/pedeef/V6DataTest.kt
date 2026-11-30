package com.nekonaru.pedeef

import com.nekonaru.pedeef.data.BatchStateData
import com.nekonaru.pedeef.engine.WorkflowStep
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Test

class V6DataTest {
  private val json = Json { ignoreUnknownKeys = true }

  @Test
  fun oldWorkflowStepLoadsWithNewFields() {
    val old = """{"id":"s1","op":"compress","opts":{}}"""
    val step = json.decodeFromString<WorkflowStep>(old)
    assertEquals("always", step.condition)
    assertEquals(1, step.repeat)
  }

  @Test
  fun workflowStepRoundTripKeepsCondition() {
    val step = WorkflowStep("s2", "merge", JsonObject(emptyMap()), "if-page-count-above", 3)
    val decoded = json.decodeFromString<WorkflowStep>(json.encodeToString(step))
    assertEquals("if-page-count-above", decoded.condition)
    assertEquals(3, decoded.repeat)
  }

  @Test
  fun batchStateRoundTrip() {
    val state = BatchStateData("20261130-090000", 12)
    val decoded = json.decodeFromString<BatchStateData>(json.encodeToString(state))
    assertEquals("20261130-090000", decoded.folder)
    assertEquals(12, decoded.index)
  }
}
