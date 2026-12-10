package com.nekonaru.pedeef.data

import java.io.File

/** One entry in the app's file tree. [count] is the number of files inside a folder. */
class FileEntry(val name: String, val file: File, val isDir: Boolean, val size: Long, val modified: Long, val count: Int = 0)

/**
 * The app's own file tree: filesDir/Pedeef, one level of user folders. Safe by construction: every path is
 * resolved and checked to stay inside the root before anything touches the disk.
 */
object FilesStore {
  /** Bumped on every write through this store so Home and Files can refresh without polling. */
  private val versionState = androidx.compose.runtime.mutableIntStateOf(0)
  private val versionLock = Any()
  val version: Int get() = versionState.intValue

  fun notifyChanged() {
    // Writes arrive from IO threads; the lock keeps concurrent bumps from being lost.
    synchronized(versionLock) {
      versionState.intValue = versionState.intValue + 1
      RecentFiles.invalidate()
    }
  }

  fun root(appContext: android.content.Context): File =
    File(appContext.filesDir, "Pedeef").apply { mkdirs() }

  private fun insideRoot(root: File, f: File): Boolean {
    val r = root.canonicalFile.path
    val t = f.canonicalFile.path
    val sep = File.separator
    return t == r || t.startsWith(r + sep)
  }

  fun list(dir: File): List<FileEntry> {
    val children = dir.listFiles()?.toList().orEmpty()
    return children
      .filter { !it.name.startsWith(".") }
      .map { entry ->
        if (entry.isDirectory) {
          val (bytes, files) = dirStats(entry)
          FileEntry(entry.name, entry, true, bytes, entry.lastModified(), files)
        } else {
          FileEntry(entry.name, entry, false, entry.length(), entry.lastModified())
        }
      }
      .sortedWith(compareByDescending<FileEntry> { it.isDir }.thenBy { it.name.lowercase() })
  }

  /** Total bytes and file count in one walk. Capped, so huge folders stay fast. */
  private fun dirStats(dir: File): Pair<Long, Int> {
    var total = 0L
    var n = 0
    for (f in dir.walkTopDown()) {
      if (!f.isFile) continue
      total += f.length()
      if (++n > 10_000) break
    }
    return total to n
  }

  fun countIn(dir: File): Int {
    var n = 0
    for (f in dir.walkTopDown()) {
      if (f.isFile) { n++; if (n > 10_000) return n }
    }
    return n
  }

  /** Capped walk: at most 10k entries, so empty states and huge folders stay fast on the main thread. */
  fun totalSize(root: File): Long = root.walkTopDown().filter { it.isFile }.take(10_000).sumOf { it.length() }

  fun search(root: File, query: String): List<FileEntry> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    return root.walkTopDown()
      .filter { it.isFile || it.isDirectory }
      .filter { it != root && it.name.lowercase().contains(q) }
      .map { entry ->
        if (entry.isDirectory) {
          val (bytes, files) = dirStats(entry)
          FileEntry(entry.name, entry, true, bytes, entry.lastModified(), files)
        } else {
          FileEntry(entry.name, entry, false, entry.length(), entry.lastModified())
        }
      }
      .sortedByDescending { it.modified }
      .take(120)
      .toList()
  }

  fun createFolder(root: File, parent: File, name: String): File {
    val clean = sanitizeName(name)
    require(clean.isNotEmpty()) { "Name the folder." }
    val target = File(parent, clean)
    check(insideRoot(root, target))
    target.mkdirs()
    notifyChanged()
    return target
  }

  fun rename(root: File, entry: FileEntry, newName: String): File {
    val clean = sanitizeName(newName)
    require(clean.isNotEmpty()) { "Name the file." }
    val target = File(entry.file.parentFile!!, clean)
    check(insideRoot(root, target))
    require(!target.exists()) { "A file with that name already exists." }
    require(entry.file.renameTo(target)) { "Could not rename." }
    notifyChanged()
    return target
  }

  fun moveTo(root: File, entry: FileEntry, targetDir: File): File {
    check(insideRoot(root, targetDir))
    val target = File(targetDir, entry.file.name)
    require(!target.exists()) { "A file with that name already exists there." }
    check(entry.file.renameTo(target)) { "Could not move." }
    notifyChanged()
    return target
  }

  fun delete(root: File, file: File) {
    check(insideRoot(root, file) && file != root) { "Refusing to delete outside the app files." }
    file.deleteRecursively()
    notifyChanged()
  }

  private val saveLock = Any()

  /** Writes bytes without ever overwriting: "name (2).pdf". */
  fun saveBytes(root: File, dir: File?, baseName: String, ext: String, bytes: ByteArray): File = synchronized(saveLock) {
    val targetDir = dir ?: root
    check(insideRoot(root, targetDir))
    targetDir.mkdirs()
    val base = sanitizeName(baseName).ifEmpty { "output" }
    var target = File(targetDir, "$base.$ext")
    check(insideRoot(root, target)) { "Target would escape the app files." }
    var n = 2
    while (target.exists()) {
      target = File(targetDir, "$base ($n).$ext")
      n++
    }
    // Write to a temp file and rename: a kill or full disk never leaves a truncated PDF
    // under a normal name, and the lock keeps two saves from picking the same name.
    val tmp = File.createTempFile("save-", ".tmp", targetDir)
    try {
      tmp.writeBytes(bytes)
      if (!tmp.renameTo(target)) {
        target.writeBytes(bytes)
        tmp.delete()
      }
    } catch (t: Throwable) {
      tmp.delete()
      throw t
    }
    notifyChanged()
    target
  }

  /** File names must not escape the directory. */
  fun sanitizeName(name: String): String =
    name.trim().replace(Regex("[\\\\/:*?\"<>|\u0000-\u001F]"), "_").take(120).trim().trimEnd('.')

  fun mimeOf(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
    "pdf" -> "application/pdf"
    "zip" -> "application/zip"
    "txt" -> "text/plain"
    "jpg", "jpeg" -> "image/jpeg"
    "png" -> "image/png"
    else -> "application/octet-stream"
  }
}
