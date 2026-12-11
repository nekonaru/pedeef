package com.nekonaru.pedeef.ui.viewer

import androidx.compose.runtime.mutableStateListOf

/** One open document in the viewer. Bytes stay in memory, so tabs live for the session only. */
data class ViewerTab(
  val id: String,
  val name: String,
  val bytes: ByteArray,
  val persisted: Boolean,
  val lastPage: Int = 1,
)

/** Open document tabs, capped so several large PDFs cannot exhaust memory. */
object DocumentTabs {
  const val MAX = 4
  val tabs = mutableStateListOf<ViewerTab>()

  /** Adds the document if it is not open yet and makes it active. Returns its index. */
  fun open(name: String, bytes: ByteArray, persisted: Boolean): Int {
    val existing = tabs.indexOfFirst { it.name == name && it.bytes.size == bytes.size }
    if (existing >= 0) return existing
    if (tabs.size >= MAX) tabs.removeAt(0)
    tabs.add(ViewerTab("tab-${System.nanoTime()}", name, bytes, persisted))
    return tabs.lastIndex
  }

  fun close(index: Int): Boolean {
    if (index !in tabs.indices) return false
    tabs.removeAt(index)
    return tabs.isNotEmpty()
  }

  fun setPage(index: Int, page: Int) {
    val tab = tabs.getOrNull(index) ?: return
    tabs[index] = tab.copy(lastPage = page)
  }

  fun clear() {
    tabs.clear()
  }
}
