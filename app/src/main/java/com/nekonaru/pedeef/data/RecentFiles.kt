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
    // Remember which store version this walk started from, so a change during the walk is not cached over.
    val startedAt = FilesStore.version
    val public = PublicFiles.root(context)
    val private = FilesStore.root(context)
    val seen = HashSet<String>()
    val all = ArrayList<File>()
    for (root in listOfNotNull(public, private)) {
      // Cap the walk: huge trees only need the newest PDFs, not every file ever.
      root.walkTopDown().take(2_000).forEach { f ->
        if (f.isFile && f.extension.equals("pdf", ignoreCase = true)) {
          if (seen.add(f.absolutePath)) all.add(f)
        }
      }
    }
    val result = all
      .sortedByDescending { it.lastModified() }
      .map { FileEntry(it.name, it, false, it.length(), it.lastModified()) }
    synchronized(lock) { if (FilesStore.version == startedAt) cache = result }
    return result.take(max)
  }
}
