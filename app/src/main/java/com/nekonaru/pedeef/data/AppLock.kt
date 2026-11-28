package com.nekonaru.pedeef.data

import android.content.Context
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom

/** Local PIN lock. No account, no network, no new permission. */
object AppLock {
  private fun fileOf(context: Context) = File(context.filesDir, "app-lock.json")

  private fun hash(pin: String, salt: String): String {
    val bytes = (salt + pin).toByteArray(Charsets.UTF_8)
    return MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
  }

  fun configure(context: Context, pin: String): Boolean {
    if (pin.length !in 4..8 || !pin.all { it.isDigit() }) return false
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
    runCatching { fileOf(context).writeText("$salt\n${hash(pin, salt)}") }
    return true
  }

  fun verify(context: Context, pin: String): Boolean {
    val parts = runCatching { fileOf(context).readText().trim().lines() }.getOrDefault(emptyList())
    if (parts.size != 2) return false
    return parts[1] == hash(pin, parts[0])
  }

  fun isConfigured(context: Context): Boolean = runCatching {
    fileOf(context).readText().trim().lines().size == 2
  }.getOrDefault(false)

  fun clear(context: Context) {
    runCatching { fileOf(context).delete() }
  }
}
