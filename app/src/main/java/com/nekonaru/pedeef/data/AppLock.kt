package com.nekonaru.pedeef.data

import android.content.Context
import android.os.Build
import android.os.SystemClock
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Local PIN lock with PBKDF2 and a random salt. No account, no network, no new permission. */
object AppLock {
  private const val ITERATIONS = 120_000
  private fun fileOf(context: Context) = File(context.filesDir, "app-lock.json")

  /**
   * PBKDF2-HMAC-SHA256 is only in the platform from Android 8 (API 26); the app supports
   * Android 7, where the SHA1 variant is the strongest available.
   */
  private val algorithm: String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"

  private fun hash(pin: String, salt: String, algo: String = algorithm): String? = runCatching {
    val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(Charsets.UTF_8), ITERATIONS, 256)
    SecretKeyFactory.getInstance(algo).generateSecret(spec).encoded.joinToString("") { "%02x".format(it) }
  }.getOrNull()

  /** Constant-time comparison, so a wrong PIN cannot be narrowed down by timing. */
  private fun same(a: String, b: String): Boolean =
    MessageDigest.isEqual(a.toByteArray(Charsets.UTF_8), b.toByteArray(Charsets.UTF_8))

  fun configure(context: Context, pin: String): Boolean {
    if (pin.length !in 4..8 || !pin.all { it.isDigit() }) return false
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
    val digest = hash(pin, salt) ?: return false
    return runCatching {
      writeAtomic(fileOf(context), "$salt\n$digest")
      true
    }.getOrDefault(false)
  }

  private fun attemptsFile(context: Context) = File(context.filesDir, "app-lock-attempts.txt")

  /** Escalating delay after repeated failures, capped at 15 minutes. */
  private fun delayFor(failed: Int): Long {
    if (failed < 5) return 0L
    val steps = (failed - 5).coerceAtMost(5)
    return minOf(30_000L shl steps, 15 * 60_000L)
  }

  /** Returns false during a temporary lockout after repeated failures. */
  fun verify(context: Context, pin: String): Boolean {
    // count:wallClockDeadline:elapsedRealtimeDeadline. Both clocks are checked, so moving
    // the system clock does not skip the wait, and a reboot (elapsed resets) does not
    // extend it forever.
    val state = runCatching { attemptsFile(context).readText().trim().split(':') }.getOrDefault(listOf("0", "0", "0"))
    val wallUntil = state.getOrNull(1)?.toLongOrNull() ?: 0L
    val elapsedUntil = state.getOrNull(2)?.toLongOrNull() ?: 0L
    val nowWall = System.currentTimeMillis()
    val nowElapsed = SystemClock.elapsedRealtime()
    // Ignore a deadline further away than the maximum delay: that means the clock moved
    // backwards or the device rebooted since it was written.
    val maxDelay = 15 * 60_000L
    val wallBlocked = wallUntil - nowWall in 1..maxDelay
    val elapsedBlocked = elapsedUntil - nowElapsed in 1..maxDelay
    if (wallBlocked || elapsedBlocked) return false

    val parts = runCatching { fileOf(context).readText().trim().lines() }.getOrDefault(emptyList())
    if (parts.size != 2) return false
    val expected = parts[1]
    // Try both algorithms: a file made on Android 8+ still opens on an older build.
    val ok = listOf("PBKDF2WithHmacSHA256", "PBKDF2WithHmacSHA1").any { algo ->
      hash(pin, parts[0], algo)?.let { same(it, expected) } == true
    }
    if (ok) {
      runCatching { attemptsFile(context).writeText("0:0:0") }
    } else {
      val failed = (state.getOrNull(0)?.toIntOrNull() ?: 0) + 1
      val delay = delayFor(failed)
      runCatching { attemptsFile(context).writeText("$failed:${nowWall + delay}:${nowElapsed + delay}") }
    }
    return ok
  }

  /** True while the failed-attempt lockout is active, so the UI can say so. */
  fun lockedOut(context: Context): Boolean {
    val state = runCatching { attemptsFile(context).readText().trim().split(':') }.getOrDefault(listOf("0", "0", "0"))
    val maxDelay = 15 * 60_000L
    val wall = (state.getOrNull(1)?.toLongOrNull() ?: 0L) - System.currentTimeMillis()
    val elapsed = (state.getOrNull(2)?.toLongOrNull() ?: 0L) - SystemClock.elapsedRealtime()
    return wall in 1..maxDelay || elapsed in 1..maxDelay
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
