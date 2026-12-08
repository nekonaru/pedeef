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

  private val writeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private fun fileOf(appContext: android.content.Context) = File(appContext.filesDir, "pinned-tools.txt")

  private fun persist(appContext: android.content.Context, ids: List<String>) {
    // The in-memory list updates immediately; the tiny file write stays off the main thread.
    writeScope.launch { runCatching { fileOf(appContext).writeText(ids.joinToString("\n")) } }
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
