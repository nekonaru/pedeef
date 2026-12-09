package com.nekonaru.pedeef.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class BatchStateData(val folder: String = "", val index: Int = 1)

object BatchState {
  private val json = Json { ignoreUnknownKeys = true }
  private fun fileOf(context: Context) = File(context.filesDir, "batch-state.json")

  fun load(context: Context): BatchStateData = runCatching {
    json.decodeFromString<BatchStateData>(fileOf(context).readText())
  }.getOrDefault(BatchStateData())

  fun save(context: Context, state: BatchStateData) {
    runCatching { writeAtomic(fileOf(context), json.encodeToString(state)) }
  }

  fun clear(context: Context) {
    runCatching { writeAtomic(fileOf(context), json.encodeToString(BatchStateData())) }
  }
}
