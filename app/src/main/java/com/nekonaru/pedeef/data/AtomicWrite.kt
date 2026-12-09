package com.nekonaru.pedeef.data

import java.io.File

private val writeLock = Any()

/**
 * Writes text through a unique temp file and a rename, so a kill mid-write keeps the previous
 * contents instead of leaving truncated JSON that loaders would silently replace with defaults.
 * Overlapping writes to one store are serialized, and a failed rename never destroys the old file.
 */
internal fun writeAtomic(file: File, text: String) {
  synchronized(writeLock) {
    val tmp = File.createTempFile(file.name + "-", ".tmp", file.parentFile)
    try {
      tmp.writeText(text)
      // On Android (POSIX) rename replaces the target atomically. If it fails, keep the old
      // file intact and drop the temp copy: losing the new value is better than losing the store.
      if (!tmp.renameTo(file)) tmp.delete()
    } catch (t: Throwable) {
      tmp.delete()
      throw t
    }
  }
}
