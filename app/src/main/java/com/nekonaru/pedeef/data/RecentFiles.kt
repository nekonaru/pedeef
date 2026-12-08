package com.nekonaru.pedeef.data

import java.io.File

/** The most recently modified PDFs across the public and private folders (max 5). */
object RecentFiles {
  // Cached until the file store changes, so Home does not walk the tree on every recomposition.
  private var cache: List<FileEntry>? = null

  fun invalidate() {
    cache = null
  }

  fun list(context: android.content.Context, max: Int = 5): List<FileEntry> {
    cache?.let { return it }
    val public = PublicFiles.root(context)
    val private = FilesStore.root(context)
    val seen = HashSet<String>()
    val all = ArrayList<File>()
    for (root in listOfNotNull(public, private)) {
      // Cap the walk: huge trees only need the 5 newest PDFs, not every file ever.
      root.walkTopDown().take(2_000).forEach { f ->
        if (f.isFile && f.extension.equals("pdf", ignoreCase = true)) {
          if (seen.add(f.absolutePath)) all.add(f)
        }
      }
    }
    return all
      .sortedByDescending { it.lastModified() }
      .take(max)
      .map { FileEntry(it.name, it, false, it.length(), it.lastModified()) }
      .also { cache = it }
  }
}
