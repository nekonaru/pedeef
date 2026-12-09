package com.nekonaru.pedeef.data

import java.io.File

/**
 * Writes text through a temp file and a rename, so a kill mid-write keeps the previous
 * contents instead of leaving truncated JSON that loaders would silently replace with defaults.
 */
internal fun writeAtomic(file: File, text: String) {
  val tmp = File(file.parentFile, file.name + ".tmp")
  tmp.writeText(text)
  if (!tmp.renameTo(file)) {
    file.delete()
    check(tmp.renameTo(file)) { "Could not write ${file.name}" }
  }
}
