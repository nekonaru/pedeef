package com.nekonaru.pedeef.ui.theme

import android.os.Build
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

/**
 * Shared design tokens: one spacing scale, radii, and elevation rules for the whole app.
 * The scale is a 4 dp grid; the paper identity lives in the radii (soft, never pill),
 * and in the border width used by cards that sit on the same tonal surface.
 */
object Dimens {
  val Xxs = 2.dp
  val Xs = 4.dp
  val Sm = 8.dp
  val Md = 12.dp
  val Lg = 16.dp
  val Xl = 24.dp
  val Xxl = 32.dp
  val Xxxl = 48.dp
  val CardRadius = 20.dp
  val CardRadiusSm = 14.dp
  val CardRadiusLg = 26.dp
  val ControlRadius = 16.dp
  val SheetRadius = 30.dp
  val ChipHeight = 36.dp
  val IconSm = 18.dp
  val IconMd = 22.dp
  val IconLg = 28.dp
  val TouchMin = 48.dp
  val LabelTop = 24.dp // gap above each section label
  val LabelBottom = 8.dp
  val Hairline = 1.dp
  val ScreenGutter = 16.dp
  val DockHeight = 68.dp
}

/** One motion vocabulary. Durations are scaled by the system animation setting. */
object Motion {
  val Short = 140
  val Medium = 240
  val Long = 340
  val Standard = FastOutSlowInEasing
  val Decelerate = Easing { t -> 1f - (1f - t) * (1f - t) }
  val Accelerate = Easing { t -> t * t }
  val Linear = LinearEasing

  /** Paper settling: fast, no overshoot. The default for anything that moves into place. */
  fun <T> settle(): AnimationSpec<T> = spring(stiffness = 500f, dampingRatio = Spring.DampingRatioNoBouncy)

  /** A tap answered: slightly softer, with a hint of life on release. */
  fun <T> press(): AnimationSpec<T> = spring(stiffness = 900f, dampingRatio = 0.8f)

  /** Selection changes, chips and indicators: quick with a small overshoot. */
  fun <T> select(): AnimationSpec<T> = spring(stiffness = 700f, dampingRatio = 0.85f)

  const val Stagger = 22
}

/** Durations in milliseconds after applying the system animation scale. */
data class MotionSpec(val scale: Float = 1f) {
  fun time(base: Int): Int = (base * scale).toInt().coerceAtLeast(0)
  val short: Int get() = time(Motion.Short)
  val medium: Int get() = time(Motion.Medium)
  val long: Int get() = time(Motion.Long)

  /** True when the system asks for reduced motion: every spring collapses to a snap. */
  val reduced: Boolean get() = scale == 0f

  fun <T> motion(spec: AnimationSpec<T>): AnimationSpec<T> = if (reduced) snap() else spec
}

val LocalMotionSpec = staticCompositionLocalOf { MotionSpec() }

private fun typography() = Typography(
  displayLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, letterSpacing = (-0.8).sp, lineHeight = 40.sp),
  displayMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 29.sp, letterSpacing = (-0.5).sp, lineHeight = 35.sp),
  displaySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 25.sp, letterSpacing = (-0.3).sp, lineHeight = 31.sp),
  headlineLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 25.sp, letterSpacing = (-0.4).sp, lineHeight = 31.sp),
  headlineMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, letterSpacing = (-0.2).sp, lineHeight = 27.sp),
  headlineSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
  titleLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, letterSpacing = (-0.1).sp, lineHeight = 26.sp),
  titleMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
  titleSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
  bodyLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
  bodyMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
  bodySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
  labelLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
  labelMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.3.sp, lineHeight = 16.sp),
  labelSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.3.sp, lineHeight = 15.sp),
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

/** Paper-soft corners: controls are rounded, cards softer, sheets softest. Nothing is a pill by default. */
private val shapes = Shapes(
  extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
  small = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
  medium = androidx.compose.foundation.shape.RoundedCornerShape(Dimens.ControlRadius),
  large = androidx.compose.foundation.shape.RoundedCornerShape(Dimens.CardRadius),
  extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(Dimens.SheetRadius),
)

// Brand schemes: Ember (terracotta), Cherry (deep red), Arctic (cool blue).
// The paper ground stays warm in all three: it is the product's material, not a theme.

// Light roles shared by every scheme: warm paper, ink, hairline outlines.
private val paperSurface = Color(0xFFFFFCF7)
private val paperBackground = Color(0xFFFAF5EE)
private val paperVariant = Color(0xFFF1E9DF)
private val inkOutline = Color(0xFF8A7A6E)
private val inkOutlineVariant = Color(0xFFDCCFC2)

private val emberLight = lightColorScheme(
  primary = Color(0xFFB64716),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFFFDBCB),
  onPrimaryContainer = Color(0xFF3B1000),
  secondary = Color(0xFF6F5A4E),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFF6DECF),
  onSecondaryContainer = Color(0xFF2A170C),
  tertiary = Color(0xFF315F58),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFB8E6DA),
  onTertiaryContainer = Color(0xFF00201B),
  background = paperBackground,
  onBackground = Color(0xFF201A16),
  surface = paperSurface,
  onSurface = Color(0xFF201A16),
  surfaceVariant = paperVariant,
  onSurfaceVariant = Color(0xFF51443B),
  surfaceTint = Color(0xFFB64716),
  surfaceContainerLowest = Color(0xFFFFFFFF),
  surfaceContainerLow = Color(0xFFFCF7F0),
  surfaceContainer = Color(0xFFF7F0E7),
  surfaceContainerHigh = Color(0xFFF2EAE0),
  surfaceContainerHighest = Color(0xFFECE3D8),
  inverseSurface = Color(0xFF362F2A),
  inverseOnSurface = Color(0xFFF8EEE5),
  inversePrimary = Color(0xFFFFB59B),
  outline = inkOutline,
  outlineVariant = inkOutlineVariant,
)

private val emberDark = darkColorScheme(
  primary = Color(0xFFFFB59B),
  onPrimary = Color(0xFF5A1E04),
  primaryContainer = Color(0xFF7E2F0F),
  onPrimaryContainer = Color(0xFFFFDBCB),
  secondary = Color(0xFFE4C0AE),
  onSecondary = Color(0xFF422B1F),
  secondaryContainer = Color(0xFF5A4134),
  onSecondaryContainer = Color(0xFFF6DECF),
  tertiary = Color(0xFF9FCFC2),
  onTertiary = Color(0xFF003731),
  tertiaryContainer = Color(0xFF1F4A44),
  onTertiaryContainer = Color(0xFFB8E6DA),
  background = Color(0xFF141210),
  onBackground = Color(0xFFEDE2D8),
  surface = Color(0xFF1B1815),
  onSurface = Color(0xFFEDE2D8),
  surfaceVariant = Color(0xFF2A2520),
  onSurfaceVariant = Color(0xFFD3C4B8),
  surfaceTint = Color(0xFFFFB59B),
  surfaceContainerLowest = Color(0xFF0E0C0A),
  surfaceContainerLow = Color(0xFF191613),
  surfaceContainer = Color(0xFF1F1B17),
  surfaceContainerHigh = Color(0xFF292420),
  surfaceContainerHighest = Color(0xFF332D27),
  inverseSurface = Color(0xFFEDE2D8),
  inverseOnSurface = Color(0xFF362F2A),
  inversePrimary = Color(0xFFB64716),
  outline = Color(0xFFA29185),
  outlineVariant = Color(0xFF52453B),
)

private val cherryLight = emberLight.copy(
  primary = Color(0xFF93283F),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFFFD9E0),
  onPrimaryContainer = Color(0xFF3C0416),
  secondary = Color(0xFF75565D),
  secondaryContainer = Color(0xFFF7DADF),
  onSecondaryContainer = Color(0xFF2B151A),
  surfaceTint = Color(0xFF93283F),
  inversePrimary = Color(0xFFFFB1C1),
)

private val cherryDark = emberDark.copy(
  primary = Color(0xFFFFB1C1),
  onPrimary = Color(0xFF57162B),
  primaryContainer = Color(0xFF742940),
  onPrimaryContainer = Color(0xFFFFD9E0),
  secondary = Color(0xFFE3BDC5),
  secondaryContainer = Color(0xFF5B3E45),
  onSecondaryContainer = Color(0xFFF7DADF),
  surfaceTint = Color(0xFFFFB1C1),
  inversePrimary = Color(0xFF93283F),
)

private val arcticLight = emberLight.copy(
  primary = Color(0xFF1B5A80),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFCEE5FF),
  onPrimaryContainer = Color(0xFF001E31),
  secondary = Color(0xFF50606F),
  secondaryContainer = Color(0xFFD4E4F5),
  onSecondaryContainer = Color(0xFF141E29),
  surfaceTint = Color(0xFF1B5A80),
  inversePrimary = Color(0xFF9BCBFF),
)

private val arcticDark = emberDark.copy(
  primary = Color(0xFF9BCBFF),
  onPrimary = Color(0xFF00345A),
  primaryContainer = Color(0xFF004A75),
  onPrimaryContainer = Color(0xFFCEE5FF),
  secondary = Color(0xFFB8C9D9),
  secondaryContainer = Color(0xFF394857),
  onSecondaryContainer = Color(0xFFD4E4F5),
  surfaceTint = Color(0xFF9BCBFF),
  inversePrimary = Color(0xFF1B5A80),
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
    if (hex.matches(Regex("[0-9a-fA-F]{6}"))) Color(android.graphics.Color.parseColor("#$hex")) else null
  }.getOrNull()
  val colors = if (accent != null) {
    // A light accent needs dark text on it, or the contrast fails.
    val onAccent = if (accent.luminance() > 0.5f) Color(0xFF1A1A1A) else Color.White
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
    // Status and navigation bar icons must follow the app's resolved theme, not the OS one:
    // a forced dark theme on a light phone would otherwise draw dark icons on ink.
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.SideEffect {
      if (!view.isInEditMode) {
        val activity = generateSequence(view.context as android.content.Context?) { (it as? android.content.ContextWrapper)?.baseContext }
          .filterIsInstance<android.app.Activity>()
          .firstOrNull()
        if (activity != null) {
          val controller = androidx.core.view.WindowCompat.getInsetsController(activity.window, view)
          controller.isAppearanceLightStatusBars = !dark
          controller.isAppearanceLightNavigationBars = !dark
        }
      }
    }
    val fontScale = when (settings.fontScale) {
      "small" -> 0.9f
      "large" -> 1.15f
      else -> 1f
    }
    MaterialTheme(colorScheme = colors, typography = scaledTypography(fontScale), shapes = shapes, content = content)
  }
}
