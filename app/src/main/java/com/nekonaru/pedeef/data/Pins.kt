package com.nekonaru.pedeef.data

import com.nekonaru.pedeef.tools.toolById
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

/** The ids of the tools pinned to the top of Home. */
object Pins {
  private val mutable = MutableStateFlow<List<String>>(emptyList())
  val ids: StateFlow<List<String>> = mutable

  // One worker: writes run in the order they were requested, so the newest list wins.
  private val writeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
  private fun fileOf(appContext: android.content.Context) = File(appContext.filesDir, "pinned-tools.txt")

  private fun persist(appContext: android.content.Context, ids: List<String>) {
    // The in-memory list updates immediately; the tiny file write stays off the main thread.
    writeScope.launch {
      runCatching {
        val file = fileOf(appContext)
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(ids.joinToString("\n"))
        if (!tmp.renameTo(file)) {
          // Keep the old file: losing the new order is better than losing all pins.
          tmp.delete()
        }
      }
    }
  }

  fun load(appContext: android.content.Context) {
    mutable.value = runCatching { fileOf(appContext).readLines().filter { toolById(it) != null } }.getOrDefault(emptyList())
  }

  fun toggle(appContext: android.content.Context, id: String) {
    val next = if (id in mutable.value) mutable.value - id else mutable.value + id
    mutable.value = next
    persist(appContext, next)
  }

  /** Moves one pinned tool up or down in the list. */
  fun move(appContext: android.content.Context, id: String, delta: Int) {
    val current = mutable.value
    val from = current.indexOf(id)
    if (from < 0) return
    val to = (from + delta).coerceIn(0, current.lastIndex)
    if (to == from) return
    val next = current.toMutableList().apply { add(to, removeAt(from)) }
    mutable.value = next
    persist(appContext, next)
  }
}
