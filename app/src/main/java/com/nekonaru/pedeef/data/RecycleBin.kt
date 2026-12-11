package com.nekonaru.pedeef.data

import android.content.Context
import java.io.File

/** A local recycle bin. Files are copied into app storage, then removed from their original path. */
object RecycleBin {
  fun root(context: Context): File = File(context.filesDir, "RecycleBin").apply { mkdirs() }

  private fun inside(root: File, file: File): Boolean {
    val r = root.canonicalFile.path
    val f = file.canonicalFile.path
    return f == r || f.startsWith(r + File.separator)
  }

  fun trash(context: Context, root: File, file: File): Boolean = trashTo(context, root, file) != null

  /** Moves the file into the bin and returns the bin copy, so the caller can offer an undo. */
  fun trashTo(context: Context, root: File, file: File): File? {
    if (!inside(root, file) || file == root || !file.exists()) return null
    val bin = root(context)
    val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(java.util.Date())
    val unique = java.util.UUID.randomUUID().toString().take(8)
    val target = File(bin, "${FilesStore.sanitizeName(file.name)}-$stamp-$unique")
    return runCatching {
      if (file.isDirectory) {
        target.mkdirs()
        file.walkTopDown().forEach { child ->
          if (child.isFile) {
            val destination = File(target, child.relativeTo(file).path)
            destination.parentFile?.mkdirs()
            child.copyTo(destination, overwrite = false)
          }
        }
        if (!file.deleteRecursively()) error("Could not remove the original folder.")
      } else {
        file.copyTo(target, overwrite = false)
        if (!file.delete()) error("Could not remove the original file.")
      }
      target
    }.getOrElse {
      // Keep the bin copy: a failed delete may have removed part of the original,
      // and this copy is then the only way to recover it.
      null
    }
  }

  fun list(context: Context): List<File> =
    root(context).listFiles()?.toList()?.sortedByDescending { it.lastModified() }.orEmpty()

  fun restore(context: Context, root: File, file: File): Boolean {
    if (!inside(root(context), file)) return false
    // Strips the current -stamp-uuid suffix and the older -stamp-only form.
    val name = file.name.replace(Regex("-(\\d{8}-\\d{6})(-[0-9a-f]{8})?$"), "")
    var target = File(root, name)
    var n = 2
    while (target.exists()) {
      val dot = name.lastIndexOf('.')
      val base = if (dot > 0) name.substring(0, dot) else name
      val ext = if (dot > 0) name.substring(dot) else ""
      target = File(root, "$base ($n)$ext")
      n++
    }
    return runCatching {
      if (!file.renameTo(target)) {
        if (file.isDirectory) {
          target.mkdirs()
          file.walkTopDown().forEach { child ->
            if (child.isFile) {
              val destination = File(target, child.relativeTo(file).path)
              destination.parentFile?.mkdirs()
              child.copyTo(destination, overwrite = false)
            }
          }
          file.deleteRecursively()
        } else {
          file.copyTo(target, overwrite = false)
          file.delete()
        }
      }
      true
    }.getOrDefault(false)
  }

  fun empty(context: Context) {
    root(context).listFiles()?.forEach { runCatching { it.deleteRecursively() } }
  }
}
