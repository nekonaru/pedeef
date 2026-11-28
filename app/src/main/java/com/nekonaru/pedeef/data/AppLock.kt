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
      fileOf(context).writeText("$salt\n${hash(pin, salt)}")
      true
    }.getOrDefault(false)
  }

  fun verify(context: Context, pin: String): Boolean {
    val parts = runCatching { fileOf(context).readText().trim().lines() }.getOrDefault(emptyList())
    if (parts.size != 2) return false
    return runCatching { parts[1] == hash(pin, parts[0]) }.getOrDefault(false)
  }

  fun isConfigured(context: Context): Boolean = runCatching {
    fileOf(context).readText().trim().lines().size == 2
  }.getOrDefault(false)

  fun clear(context: Context) {
    runCatching { fileOf(context).delete() }
  }
}
