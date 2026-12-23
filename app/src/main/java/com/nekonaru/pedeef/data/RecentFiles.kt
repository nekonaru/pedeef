package com.nekonaru.pedeef.data

import java.io.File

/** The most recently modified PDFs across the public and private folders. */
object RecentFiles {
  // Full sorted list, cached until the file store changes. Callers slice it by their own max,
  // so the launcher (4 shortcuts) and Home (5 cards) never fight over one cached size.
  private val lock = Any()
  private var cache: List<FileEntry>? = null

  fun invalidate() {
    synchronized(lock) { cache = null }
  }

  fun list(context: android.content.Context, max: Int = 5): List<FileEntry> {
    synchronized(lock) { cache }?.let { return it.take(max) }
    val startedAt = FilesStore.version
    val public = PublicFiles.root(context)
    val private = FilesStore.root(context)
    val seen = HashSet<String>()
    // Keep the newest entries while walking: taking the first 2000 and sorting afterwards
    // could miss a brand new file in a big tree.
    val keep = maxOf(max, 50)
    val newest = java.util.PriorityQueue<File>(compareBy { it.lastModified() })
    for (root in listOfNotNull(public, private)) {
      root.walkTopDown().take(2_000).forEach { f ->
        if (!f.isFile || !f.extension.equals("pdf", ignoreCase = true)) return@forEach
        if (!seen.add(f.absolutePath)) return@forEach
        if (newest.size < keep) newest.add(f)
        else if (f.lastModified() > newest.peek().lastModified()) {
          newest.poll()
          newest.add(f)
        }
      }
    }
    val result = newest.sortedByDescending { it.lastModified() }
      .map { FileEntry(it.name, it, false, it.length(), it.lastModified()) }
    synchronized(lock) { if (FilesStore.version == startedAt) cache = result }
    return result.take(max)
  }
}
