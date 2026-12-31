package com.nekonaru.pedeef.ui.theme

import android.os.Build
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
/**
 * Wordmark style: tight geometric Poppins, set where the app name stands alone
 * (masthead, lock screen, storage gate). Never used for body text.
 */
val BrandStyle = TextStyle(
  fontFamily = Poppins,
  fontWeight = FontWeight.SemiBold,
  fontSize = 30.sp,
  letterSpacing = (-1).sp,
  lineHeight = 36.sp,
)

/**
 * Shared design tokens: one spacing scale, radii, and elevation rules for the whole app.
 * The scale is a 4 dp grid. Signal Studio expression lives in the radii: generous
 * squircle cards, fully round controls, and one asymmetric hero shape on Home.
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
  val CardRadius = 28.dp
  val CardRadiusSm = 18.dp
  val CardRadiusLg = 32.dp
  val ControlRadius = 20.dp
  val SheetRadius = 36.dp
  val ChipHeight = 36.dp
  val IconSm = 18.dp
  val IconMd = 22.dp
  val IconLg = 28.dp
  val TouchMin = 48.dp
  val LabelTop = 24.dp // gap above each section label
  val LabelBottom = 8.dp
  val Hairline = 1.dp
  val ScreenGutter = 20.dp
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

  /** Studio settling: fast with a barely-there overshoot, so things land alive, not limp. */
  fun <T> settle(): AnimationSpec<T> = spring(stiffness = 500f, dampingRatio = 0.9f)

  /** A tap answered: a clear squash on press and a spring back on release. */
  fun <T> press(): AnimationSpec<T> = spring(stiffness = 800f, dampingRatio = 0.7f)

  /** Selection changes, chips and indicators: quick with a visible overshoot. */
  fun <T> select(): AnimationSpec<T> = spring(stiffness = 600f, dampingRatio = 0.75f)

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
  displayLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 38.sp, letterSpacing = (-1.2).sp, lineHeight = 44.sp),
  displayMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 31.sp, letterSpacing = (-0.8).sp, lineHeight = 37.sp),
  displaySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, letterSpacing = (-0.5).sp, lineHeight = 32.sp),
  headlineLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 25.sp, letterSpacing = (-0.6).sp, lineHeight = 31.sp),
  headlineMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, letterSpacing = (-0.3).sp, lineHeight = 27.sp),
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

/** Expressive corners: squircle cards, round controls, generous sheets. Pills are for actions and chips only. */
private val shapes = Shapes(
  extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
  small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
  medium = androidx.compose.foundation.shape.RoundedCornerShape(Dimens.ControlRadius),
  large = androidx.compose.foundation.shape.RoundedCornerShape(Dimens.CardRadius),
  extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(Dimens.SheetRadius),
)

// Brand schemes: Signal (indigo), Berry (deep pink), Lagoon (sky blue).
// Storage keys stay ember/cherry/arctic so saved settings keep working; only the
// display names in Strings changed. The cool studio ground is shared by all three.

// Light roles shared by every scheme: porcelain ground, ink text, hairline outlines.
private val studioSurface = Color(0xFFFFFFFF)
private val studioBackground = Color(0xFFEEF0F6)
private val studioVariant = Color(0xFFE6E9F2)
private val inkOutline = Color(0xFF7C8698)
private val inkOutlineVariant = Color(0xFFBCC4D8)

private val emberLight = lightColorScheme(
  primary = Color(0xFF4338CA),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFE0E7FF),
  onPrimaryContainer = Color(0xFF1E1B4B),
  secondary = Color(0xFF475569),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFE2E8F0),
  onSecondaryContainer = Color(0xFF0F172A),
  tertiary = Color(0xFF92400E),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFFEF3C7),
  onTertiaryContainer = Color(0xFF451A03),
  background = studioBackground,
  onBackground = Color(0xFF141826),
  surface = studioSurface,
  onSurface = Color(0xFF141826),
  surfaceVariant = studioVariant,
  onSurfaceVariant = Color(0xFF4A5468),
  surfaceTint = Color(0xFF4338CA),
  surfaceContainerLowest = Color(0xFFFFFFFF),
  surfaceContainerLow = Color(0xFFF7F8FC),
  surfaceContainer = Color(0xFFEFF1F7),
  surfaceContainerHigh = Color(0xFFE7EAF3),
  surfaceContainerHighest = Color(0xFFDDE2EE),
  inverseSurface = Color(0xFF141826),
  inverseOnSurface = Color(0xFFEEF0F6),
  inversePrimary = Color(0xFFA5B4FC),
  outline = inkOutline,
  outlineVariant = inkOutlineVariant,
)

private val emberDark = darkColorScheme(
  primary = Color(0xFFA5B4FC),
  onPrimary = Color(0xFF1E1B4B),
  primaryContainer = Color(0xFF3730A3),
  onPrimaryContainer = Color(0xFFE0E7FF),
  secondary = Color(0xFFCBD5E1),
  onSecondary = Color(0xFF1E293B),
  secondaryContainer = Color(0xFF334155),
  onSecondaryContainer = Color(0xFFE2E8F0),
  tertiary = Color(0xFFFCD34D),
  onTertiary = Color(0xFF451A03),
  tertiaryContainer = Color(0xFF92400E),
  onTertiaryContainer = Color(0xFFFEF3C7),
  background = Color(0xFF0D1017),
  onBackground = Color(0xFFE8EAF2),
  surface = Color(0xFF141926),
  onSurface = Color(0xFFE8EAF2),
  surfaceVariant = Color(0xFF1F2433),
  onSurfaceVariant = Color(0xFFB9C0D4),
  surfaceTint = Color(0xFFA5B4FC),
  surfaceContainerLowest = Color(0xFF090B10),
  surfaceContainerLow = Color(0xFF12151F),
  surfaceContainer = Color(0xFF171B28),
  surfaceContainerHigh = Color(0xFF1E2333),
  surfaceContainerHighest = Color(0xFF272E42),
  inverseSurface = Color(0xFFE8EAF2),
  inverseOnSurface = Color(0xFF141926),
  inversePrimary = Color(0xFF4338CA),
  outline = Color(0xFF8B94A9),
  outlineVariant = Color(0xFF39415A),
)

private val cherryLight = emberLight.copy(
  primary = Color(0xFF9D174D),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFFCE7F3),
  onPrimaryContainer = Color(0xFF500724),
  secondary = Color(0xFF6B5560),
  secondaryContainer = Color(0xFFF3E2E9),
  onSecondaryContainer = Color(0xFF2B151C),
  surfaceTint = Color(0xFF9D174D),
  inversePrimary = Color(0xFFF9A8D4),
)

private val cherryDark = emberDark.copy(
  primary = Color(0xFFF9A8D4),
  onPrimary = Color(0xFF500724),
  primaryContainer = Color(0xFF831843),
  onPrimaryContainer = Color(0xFFFCE7F3),
  secondary = Color(0xFFE9CBD8),
  secondaryContainer = Color(0xFF4A3040),
  onSecondaryContainer = Color(0xFFF3E2E9),
  surfaceTint = Color(0xFFF9A8D4),
  inversePrimary = Color(0xFF9D174D),
)

private val arcticLight = emberLight.copy(
  primary = Color(0xFF0369A1),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFE0F2FE),
  onPrimaryContainer = Color(0xFF082F49),
  secondary = Color(0xFF3F5A6E),
  secondaryContainer = Color(0xFFD8E8F5),
  onSecondaryContainer = Color(0xFF10202E),
  surfaceTint = Color(0xFF0369A1),
  inversePrimary = Color(0xFF7DD3FC),
)

private val arcticDark = emberDark.copy(
  primary = Color(0xFF7DD3FC),
  onPrimary = Color(0xFF082F49),
  primaryContainer = Color(0xFF075985),
  onPrimaryContainer = Color(0xFFE0F2FE),
  secondary = Color(0xFFB9D2E4),
  secondaryContainer = Color(0xFF2C4256),
  onSecondaryContainer = Color(0xFFD8E8F5),
  surfaceTint = Color(0xFF7DD3FC),
  inversePrimary = Color(0xFF0369A1),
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
