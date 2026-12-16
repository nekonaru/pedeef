package com.nekonaru.pedeef.ui.viewer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** One open document in the viewer. Bytes stay in memory, so tabs live for the session only. */
data class ViewerTab(
  val id: String,
  val name: String,
  val bytes: ByteArray,
  val persisted: Boolean,
  val lastPage: Int = 1,
)

/**
 * Open document tabs, capped by count and by total bytes so several large PDFs cannot
 * exhaust memory. The active tab is tracked by id, not by name.
 */
object DocumentTabs {
  const val MAX = 4
  /** Byte budget, set from the device heap at startup. */
  var maxTotalBytes: Long = 256L * 1024 * 1024
  val tabs = mutableStateListOf<ViewerTab>()
  var activeId by mutableStateOf("")

  /** Adds the document if it is not open yet and makes it active. Returns its index. */
  fun open(name: String, bytes: ByteArray, persisted: Boolean): Int {
    // Content identity, not just the display name: two files can share a name and size.
    val existing = tabs.indexOfFirst {
      it.name == name && it.bytes.size == bytes.size && it.bytes.contentHashCode() == bytes.contentHashCode()
    }
    if (existing >= 0) {
      // Refresh the stored bytes, they may be a newer copy of the same document.
      tabs[existing] = tabs[existing].copy(bytes = bytes, persisted = persisted)
      activeId = tabs[existing].id
      return existing
    }
    // Evict the oldest tabs until both the count and the byte budget allow the new one.
    while (tabs.isNotEmpty() && (tabs.size >= MAX || tabs.sumOf { it.bytes.size.toLong() } + bytes.size > maxTotalBytes)) {
      tabs.removeAt(0)
    }
    val tab = ViewerTab("tab-${System.nanoTime()}", name, bytes, persisted)
    tabs.add(tab)
    activeId = tab.id
    return tabs.lastIndex
  }

  fun close(index: Int): Boolean {
    if (index !in tabs.indices) return false
    val wasActive = tabs[index].id == activeId
    tabs.removeAt(index)
    if (wasActive) activeId = tabs.lastOrNull()?.id.orEmpty()
    return tabs.isNotEmpty()
  }

  fun markPersisted(id: String) {
    val index = tabs.indexOfFirst { it.id == id }
    if (index >= 0) tabs[index] = tabs[index].copy(persisted = true)
  }

  /** Replaces a tab's bytes after an in-viewer edit, which also makes it unsaved. */
  fun updateBytes(id: String, bytes: ByteArray) {
    val index = tabs.indexOfFirst { it.id == id }
    if (index < 0) return
    tabs[index] = tabs[index].copy(bytes = bytes, persisted = false)
  }

  fun setPage(id: String, page: Int) {
    val index = tabs.indexOfFirst { it.id == id }
    if (index < 0) return
    tabs[index] = tabs[index].copy(lastPage = page)
  }

  /** Drops every tab, for example when the viewer stack empties or the app locks. */
  fun clear() {
    tabs.clear()
    activeId = ""
  }
}
