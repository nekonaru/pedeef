package com.nekonaru.pedeef.data

import android.content.Context
import java.io.File
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Local PIN lock with PBKDF2 and a random salt. No account, no network, no new permission. */
object AppLock {
  private const val ITERATIONS = 120_000
  private fun fileOf(context: Context) = File(context.filesDir, "app-lock.json")

  private fun hash(pin: String, salt: String): String {
    val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(Charsets.UTF_8), ITERATIONS, 256)
    return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
      .joinToString("") { "%02x".format(it) }
  }

  fun configure(context: Context, pin: String): Boolean {
    if (pin.length !in 4..8 || !pin.all { it.isDigit() }) return false
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
    return runCatching {
      writeAtomic(fileOf(context), "$salt\n${hash(pin, salt)}")
      true
    }.getOrDefault(false)
  }

  private fun attemptsFile(context: Context) = File(context.filesDir, "app-lock-attempts.txt")

  /** Returns false during a temporary lockout after repeated failures. */
  fun verify(context: Context, pin: String): Boolean {
    val state = runCatching { attemptsFile(context).readText().trim().split(':') }.getOrDefault(listOf("0", "0"))
    val until = state.getOrNull(1)?.toLongOrNull() ?: 0L
    if (System.currentTimeMillis() < until) return false
    val parts = runCatching { fileOf(context).readText().trim().lines() }.getOrDefault(emptyList())
    if (parts.size != 2) return false
    val ok = runCatching { parts[1] == hash(pin, parts[0]) }.getOrDefault(false)
    if (ok) {
      runCatching { attemptsFile(context).writeText("0:0") }
    } else {
      val failed = (state.getOrNull(0)?.toIntOrNull() ?: 0) + 1
      val delay = if (failed >= 5) 30_000L else 0L
      runCatching { attemptsFile(context).writeText("$failed:${System.currentTimeMillis() + delay}") }
    }
    return ok
  }

  fun isConfigured(context: Context): Boolean = runCatching {
    val parts = fileOf(context).readText().trim().lines()
    // A malformed file must count as not configured, or the app could lock forever.
    parts.size == 2 &&
      parts[0].matches(Regex("[0-9a-f]{32}")) &&
      parts[1].matches(Regex("[0-9a-f]{64}"))
  }.getOrDefault(false)

  fun clear(context: Context) {
    runCatching { fileOf(context).delete() }
    // The failed-attempt lockout must not survive a PIN reset.
    runCatching { attemptsFile(context).delete() }
  }
}
