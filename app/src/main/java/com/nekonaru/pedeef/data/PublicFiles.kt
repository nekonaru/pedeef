package com.nekonaru.pedeef.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/**
 * Where user files live: `Download/Pedeef` on the phone. On Android 10 and below the legacy storage permission
 * model covers this; from Android 11 it needs "All files access" (MANAGE_EXTERNAL_STORAGE), the standard route
 * for file managers and PDF tools. Without it, Pedeef falls back to its private app storage.
 */
object PublicFiles {
  private val migrationMutex = kotlinx.coroutines.sync.Mutex()

  /** Serializes the one-time migration when several screens request it on resume. */
  suspend fun migrateOnceSuspended(context: Context) = migrationMutex.withLock { migrateOnce(context) }
  /** The public folder, or null when it cannot be used (permission missing or card unmounted). */
  fun root(context: Context): File? {
    if (!hasAccess(context)) return null
    return runCatching {
      File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Pedeef").apply { mkdirs() }
    }.getOrNull()
  }

  fun hasAccess(context: Context): Boolean = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> Environment.isExternalStorageManager()
    // Legacy storage is only honored below Android 10; on 10 the modern targetSdk enforces
    // scoped storage, so the WRITE permission alone would not grant direct access.
    Build.VERSION.SDK_INT <= Build.VERSION_CODES.P ->
      ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED
    else -> false
  }

  /** Opens the system screen where the user grants "All files access" (Android 11+). */
  fun requestManageAllFilesAccess(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return // nothing to request on older versions
    val appIntent = Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
      data = Uri.parse("package:${context.packageName}")
    }
    // Some devices have no per-app screen: fall back to the global list, and never crash.
    val opened = runCatching { context.startActivity(appIntent); true }.getOrDefault(false)
    if (!opened) {
      runCatching {
        context.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
      }
    }
  }

  /** Opens this app's system settings page, the way out when a permission was denied for good. */
  fun openAppSettings(context: Context) {
    runCatching {
      context.startActivity(
        Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
          data = Uri.parse("package:${context.packageName}")
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        },
      )
    }
  }

  /**
   * One-time migration of files written before public storage was introduced.
   * Every source file is copied to a temp name, verified by size, renamed into place, and only then deleted.
   * The .migrated marker is written only when every file succeeded; partial runs retry on next launch.
   */
  fun migrateOnce(context: Context) {
    val public = root(context) ?: return
    val marker = File(public, ".migrated")
    if (marker.exists()) return
    // A previous crashed attempt may have left .part temp files anywhere in the tree; remove them.
    public.walkTopDown().forEach { if (it.isFile && it.name.endsWith(".part")) it.delete() }
    val private = FilesStore.root(context)
    if (private == public) {
      runCatching { marker.writeText("1") }
      return
    }
    var ok = true
    private.listFiles()?.forEach { src ->
      if (src.name.startsWith(".")) return@forEach
      val dest = File(public, src.name)
      try {
        if (src.isDirectory) {
          ok = ok && copyDirVerified(src, dest)
        } else {
          ok = ok && copyFileVerified(src, dest)
        }
      } catch (_: Exception) {
        ok = false
      }
    }
    // Only mark migrated when everything made it, so a crash mid-copy retries instead of losing files.
    if (ok) runCatching { marker.writeText("1") }
  }

  private fun copyDirVerified(src: File, dest: File): Boolean {
    var ok = true
    dest.mkdirs()
    src.listFiles()?.forEach { child ->
      val target = File(dest, child.name)
      ok = ok && if (child.isDirectory) copyDirVerified(child, target) else copyFileVerified(child, target)
    }
    if (ok && dest.isDirectory && src.listFiles().orEmpty().all { File(dest, it.name).exists() }) {
      src.deleteRecursively()
    }
    return ok
  }

  private fun copyFileVerified(src: File, dest: File): Boolean {
    val name = dest.name
    val parent = dest.parentFile
    // Never clobber a file the user already has in the public folder; pick a free name instead.
    var target = dest
    var n = 2
    while (target.exists()) {
      target = File(parent, FilesStore.sanitizeName(name.substringBeforeLast('.')) + " ($n)" + (if ('.' in name) ".${name.substringAfterLast('.')}" else ""))
      n++
    }
    val tmp = File(parent, target.name + ".part")
    src.inputStream().use { input -> tmp.outputStream().use { output -> input.copyTo(output) } }
    if (tmp.length() != src.length()) {
      tmp.delete()
      return false
    }
    if (!tmp.renameTo(target)) {
      tmp.delete()
      return false
    }
    src.delete()
    return true
  }
}
