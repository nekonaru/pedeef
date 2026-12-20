package com.nekonaru.pedeef.ui.theme

import android.os.Build
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.R
import com.nekonaru.pedeef.data.SettingsState

val Poppins = FontFamily(
  Font(R.font.poppins_regular, FontWeight.Normal),
  Font(R.font.poppins_medium, FontWeight.Medium),
  Font(R.font.poppins_semibold, FontWeight.SemiBold),
)
val Caveat = FontFamily(Font(R.font.caveat, FontWeight.Medium))

/** Handwritten wordmark style. Used only for the app name, never for body text. */
val CaveatBrand = TextStyle(fontFamily = Caveat, fontWeight = FontWeight.Medium, fontSize = 30.sp)

/** Shared design tokens: one spacing scale, radii, and elevation rules for the whole app. */
object Dimens {
  val Xxs = 2.dp
  val Xs = 4.dp
  val Sm = 8.dp
  val Md = 12.dp
  val Lg = 16.dp
  val Xl = 24.dp
  val Xxl = 32.dp
  val Xxxl = 48.dp
  val CardRadius = 18.dp
  val CardRadiusSm = 12.dp
  val CardRadiusLg = 24.dp
  val ControlRadius = 14.dp
  val SheetRadius = 28.dp
  val ChipHeight = 32.dp
  val IconSm = 18.dp
  val IconMd = 22.dp
  val IconLg = 28.dp
  val TouchMin = 48.dp
  val LabelTop = 22.dp // gap above each section label
  val LabelBottom = 8.dp
}

/** One motion vocabulary. Durations are scaled by the system animation setting. */
object Motion {
  val Short = 120
  val Medium = 220
  val Long = 320
  val Standard = FastOutSlowInEasing
  val Decelerate = Easing { t -> 1f - (1f - t) * (1f - t) }
  val Accelerate = Easing { t -> t * t }
  val Linear = LinearEasing
}

/** Durations in milliseconds after applying the system animation scale. */
data class MotionSpec(val scale: Float = 1f) {
  fun time(base: Int): Int = (base * scale).toInt().coerceAtLeast(0)
  val short: Int get() = time(Motion.Short)
  val medium: Int get() = time(Motion.Medium)
  val long: Int get() = time(Motion.Long)
}

val LocalMotionSpec = staticCompositionLocalOf { MotionSpec() }

private fun typography() = Typography(
  displayLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, letterSpacing = (-0.5).sp),
  displayMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, letterSpacing = (-0.3).sp),
  displaySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 24.sp),
  headlineLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, letterSpacing = (-0.3).sp),
  headlineMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
  headlineSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
  titleLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
  titleMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 16.sp),
  titleSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 14.sp),
  bodyLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 16.sp),
  bodyMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 14.sp),
  bodySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 12.sp),
  labelLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 14.sp),
  labelMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.4.sp),
  labelSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.4.sp),
)

/** Scales every type style by the user's text size choice. */
private fun scaledTypography(scale: Float): Typography {
  val t = typography()
  fun TextStyle.scaled() = copy(fontSize = fontSize * scale)
  return Typography(
    displayLarge = t.displayLarge.scaled(), displayMedium = t.displayMedium.scaled(), displaySmall = t.displaySmall.scaled(),
    headlineLarge = t.headlineLarge.scaled(), headlineMedium = t.headlineMedium.scaled(), headlineSmall = t.headlineSmall.scaled(),
    titleLarge = t.titleLarge.scaled(), titleMedium = t.titleMedium.scaled(), titleSmall = t.titleSmall.scaled(),
    bodyLarge = t.bodyLarge.scaled(), bodyMedium = t.bodyMedium.scaled(), bodySmall = t.bodySmall.scaled(),
    labelLarge = t.labelLarge.scaled(), labelMedium = t.labelMedium.scaled(), labelSmall = t.labelSmall.scaled(),
  )
}

// Brand schemes: Ember (warm orange), Cherry (deep red), Arctic (cool blue).

private val emberLight = lightColorScheme(
  primary = androidx.compose.ui.graphics.Color(0xFFB8471F),
  onPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
  primaryContainer = androidx.compose.ui.graphics.Color(0xFFFFE0D1),
  onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF5A1E04),
  secondary = androidx.compose.ui.graphics.Color(0xFF75584A),
  onSecondary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
  secondaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDBC9),
  onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF2E1508),
  tertiary = androidx.compose.ui.graphics.Color(0xFF5C5E2A),
  onTertiary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
  tertiaryContainer = androidx.compose.ui.graphics.Color(0xFFE4E6AA),
  onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFF1D1E00),
  background = androidx.compose.ui.graphics.Color(0xFFFAF6F3),
  surface = androidx.compose.ui.graphics.Color(0xFFFFFBF8),
  surfaceVariant = androidx.compose.ui.graphics.Color(0xFFF2ECE8),
  outline = androidx.compose.ui.graphics.Color(0xFF82736C),
)

private val emberDark = darkColorScheme(
  primary = androidx.compose.ui.graphics.Color(0xFFFFB59D),
  onPrimary = androidx.compose.ui.graphics.Color(0xFF5A1E04),
  primaryContainer = androidx.compose.ui.graphics.Color(0xFF7B3212),
  onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDBC9),
  secondary = androidx.compose.ui.graphics.Color(0xFFE2BFAD),
  onSecondary = androidx.compose.ui.graphics.Color(0xFF43291D),
  secondaryContainer = androidx.compose.ui.graphics.Color(0xFF5B3F33),
  onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDBC9),
  tertiary = androidx.compose.ui.graphics.Color(0xFFC8CA8F),
  onTertiary = androidx.compose.ui.graphics.Color(0xFF33350A),
  tertiaryContainer = androidx.compose.ui.graphics.Color(0xFF474916),
  onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFFE4E6AA),
  background = androidx.compose.ui.graphics.Color(0xFF14100D),
  surface = androidx.compose.ui.graphics.Color(0xFF1D1815),
  surfaceVariant = androidx.compose.ui.graphics.Color(0xFF2B2522),
  outline = androidx.compose.ui.graphics.Color(0xFFA1938B),
)

private val cherryLight = lightColorScheme(
  primary = androidx.compose.ui.graphics.Color(0xFF8E2A3E),
  onPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
  primaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDDE3),
  onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF3D061A),
  secondary = androidx.compose.ui.graphics.Color(0xFF735A5F),
  onSecondary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
  secondaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDCE3),
  onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF2C151B),
  tertiary = androidx.compose.ui.graphics.Color(0xFF5C5833),
  onTertiary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
  tertiaryContainer = androidx.compose.ui.graphics.Color(0xFFF1EDB0),
  onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFF1F1C01),
  background = androidx.compose.ui.graphics.Color(0xFFFBF5F6),
  surface = androidx.compose.ui.graphics.Color(0xFFFFFAFA),
  surfaceVariant = androidx.compose.ui.graphics.Color(0xFFF1E9EA),
  outline = androidx.compose.ui.graphics.Color(0xFF837477),
)

private val cherryDark = darkColorScheme(
  primary = androidx.compose.ui.graphics.Color(0xFFFFB3C1),
  onPrimary = androidx.compose.ui.graphics.Color(0xFF55192E),
  primaryContainer = androidx.compose.ui.graphics.Color(0xFF6F2B3F),
  onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDDE3),
  secondary = androidx.compose.ui.graphics.Color(0xFFE2BFC7),
  onSecondary = androidx.compose.ui.graphics.Color(0xFF432A31),
  secondaryContainer = androidx.compose.ui.graphics.Color(0xFF5A3F46),
  onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDCE3),
  tertiary = androidx.compose.ui.graphics.Color(0xFFC5C17F),
  onTertiary = androidx.compose.ui.graphics.Color(0xFF30300F),
  tertiaryContainer = androidx.compose.ui.graphics.Color(0xFF454520),
  onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFFF1EDB0),
  background = androidx.compose.ui.graphics.Color(0xFF120D0F),
  surface = androidx.compose.ui.graphics.Color(0xFF1B1518),
  surfaceVariant = androidx.compose.ui.graphics.Color(0xFF2A2226),
  outline = androidx.compose.ui.graphics.Color(0xFFA49194),
)

private val arcticLight = lightColorScheme(
  primary = androidx.compose.ui.graphics.Color(0xFF17567E),
  onPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
  primaryContainer = androidx.compose.ui.graphics.Color(0xFFCEE5FF),
  onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF001E31),
  secondary = androidx.compose.ui.graphics.Color(0xFF51606F),
  onSecondary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
  secondaryContainer = androidx.compose.ui.graphics.Color(0xFFD4E4F5),
  onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF141E29),
  tertiary = androidx.compose.ui.graphics.Color(0xFF2F5548),
  onTertiary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
  tertiaryContainer = androidx.compose.ui.graphics.Color(0xFFB5EFDB),
  onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFF002019),
  background = androidx.compose.ui.graphics.Color(0xFFF6F9FB),
  surface = androidx.compose.ui.graphics.Color(0xFFFCFDFF),
  surfaceVariant = androidx.compose.ui.graphics.Color(0xFFE9EEF3),
  outline = androidx.compose.ui.graphics.Color(0xFF717D87),
)

private val arcticDark = darkColorScheme(
  primary = androidx.compose.ui.graphics.Color(0xFF8FCDF9),
  onPrimary = androidx.compose.ui.graphics.Color(0xFF00344C),
  primaryContainer = androidx.compose.ui.graphics.Color(0xFF004A69),
  onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFCEE5FF),
  secondary = androidx.compose.ui.graphics.Color(0xFFB8C9D9),
  onSecondary = androidx.compose.ui.graphics.Color(0xFF23303F),
  secondaryContainer = androidx.compose.ui.graphics.Color(0xFF394857),
  onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFD4E4F5),
  tertiary = androidx.compose.ui.graphics.Color(0xFF99D4BE),
  onTertiary = androidx.compose.ui.graphics.Color(0xFF00382C),
  tertiaryContainer = androidx.compose.ui.graphics.Color(0xFF135143),
  onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFFB5EFDB),
  background = androidx.compose.ui.graphics.Color(0xFF0F1418),
  surface = androidx.compose.ui.graphics.Color(0xFF171C21),
  surfaceVariant = androidx.compose.ui.graphics.Color(0xFF232A30),
  outline = androidx.compose.ui.graphics.Color(0xFF8C98A1),
)

private fun schemeFor(name: String, dark: Boolean) = when (name) {
  "cherry" -> if (dark) cherryDark else cherryLight
  "arctic" -> if (dark) arcticDark else arcticLight
  else -> if (dark) emberDark else emberLight
}

@Composable
fun PedeefTheme(settings: SettingsState, content: @Composable () -> Unit) {
  val context = LocalContext.current
  val dark = when (settings.themeMode) {
    "dark" -> true
    "light" -> false
    else -> isSystemInDarkTheme()
  }
  val dynamic = settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
  val baseColors = when {
    dynamic -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    else -> schemeFor(settings.scheme, dark)
  }
  val hex = settings.customAccent.trim().removePrefix("#")
  val accent = runCatching {
    if (hex.matches(Regex("[0-9a-fA-F]{6}"))) androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor("#$hex")) else null
  }.getOrNull()
  val colors = if (accent != null) {
    // A light accent needs dark text on it, or the contrast fails.
    val onAccent = if (accent.luminance() > 0.5f) {
      androidx.compose.ui.graphics.Color(0xFF1A1A1A)
    } else {
      androidx.compose.ui.graphics.Color.White
    }
    baseColors.copy(
      primary = accent,
      onPrimary = onAccent,
      primaryContainer = accent.copy(alpha = 0.15f),
      onPrimaryContainer = accent,
    )
  } else baseColors
  val animationScale = runCatching {
    android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
  }.getOrDefault(1f)
  val effectiveScale = when (settings.motion) {
    "reduced" -> 0f
    "full" -> 1f
    else -> animationScale
  }
  CompositionLocalProvider(LocalMotionSpec provides MotionSpec(effectiveScale.coerceIn(0f, 2f))) {
    val fontScale = when (settings.fontScale) {
      "small" -> 0.9f
      "large" -> 1.15f
      else -> 1f
    }
    MaterialTheme(colorScheme = colors, typography = scaledTypography(fontScale), content = content)
  }
}
