package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class AppSemanticColors(
  val isDark: Boolean,
  val headerNavy: Color,
  val headerOnNavy: Color,
  val headerSubtleText: Color,
  val secondaryBlue: Color,
  val secondaryBlueContainer: Color,
  val cardBackground: Color,
  val subCardBackground: Color,
  val border: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val success: Color,
  val successContainer: Color,
  val warning: Color,
  val warningContainer: Color,
  val error: Color,
  val errorContainer: Color,
  val infoContainer: Color
)

private val LightAppSemanticColors = AppSemanticColors(
  isDark = false,
  headerNavy = NavyPrimary,
  headerOnNavy = Color.White,
  headerSubtleText = NavyHeaderSubtitle,
  secondaryBlue = SecondaryBlue,
  secondaryBlueContainer = SecondaryBlueSoft,
  cardBackground = CardSurface,
  subCardBackground = SubSurfaceLight,
  border = BorderHairline,
  textPrimary = PrimaryText,
  textSecondary = SecondaryText,
  success = SuccessGreen,
  successContainer = SuccessContainerLight,
  warning = WarningAmber,
  warningContainer = WarningContainerLight,
  error = ErrorRed,
  errorContainer = ErrorContainerLight,
  infoContainer = InfoContainerLight
)

private val DarkAppSemanticColors = AppSemanticColors(
  isDark = true,
  headerNavy = NavyDeep,
  headerOnNavy = Color.White,
  headerSubtleText = NavyHeaderSubtitle,
  secondaryBlue = Color(0xFF6B99CC),
  secondaryBlueContainer = DarkPrimaryContainer,
  cardBackground = DarkCardSurface,
  subCardBackground = DarkSubSurface,
  border = DarkBorderHairline,
  textPrimary = DarkPrimaryText,
  textSecondary = DarkSecondaryText,
  success = Color(0xFF4FB887),
  successContainer = DarkSuccessContainer,
  warning = Color(0xFFE7B256),
  warningContainer = DarkWarningContainer,
  error = Color(0xFFEA7676),
  errorContainer = DarkErrorContainer,
  infoContainer = DarkInfoContainer
)

val LocalAppColors = staticCompositionLocalOf { LightAppSemanticColors }

val MaterialTheme.appColors: AppSemanticColors
  @Composable
  @ReadOnlyComposable
  get() = LocalAppColors.current

val AppShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(16.dp),
  extraLarge = RoundedCornerShape(22.dp)
)

private val LightColorScheme = lightColorScheme(
  primary = NavyPrimary,
  onPrimary = Color.White,
  primaryContainer = SecondaryBlueSoft,
  onPrimaryContainer = NavyPrimary,
  secondary = SecondaryBlue,
  onSecondary = Color.White,
  secondaryContainer = InfoContainerLight,
  onSecondaryContainer = NavyPrimary,
  tertiary = SuccessGreen,
  onTertiary = Color.White,
  tertiaryContainer = SuccessContainerLight,
  onTertiaryContainer = Color(0xFF144831),
  error = ErrorRed,
  onError = Color.White,
  errorContainer = ErrorContainerLight,
  onErrorContainer = Color(0xFF7B2121),
  background = MainBackground,
  onBackground = PrimaryText,
  surface = CardSurface,
  onSurface = PrimaryText,
  surfaceVariant = SubSurfaceLight,
  onSurfaceVariant = SecondaryText,
  outline = BorderHairline,
  outlineVariant = BorderHairline
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkPrimaryBlue,
  onPrimary = DarkBackground,
  primaryContainer = DarkPrimaryContainer,
  onPrimaryContainer = Color(0xFFE5EFFA),
  secondary = Color(0xFF6B99CC),
  onSecondary = DarkBackground,
  secondaryContainer = DarkInfoContainer,
  onSecondaryContainer = Color(0xFFD8E6F6),
  tertiary = Color(0xFF4FB887),
  onTertiary = DarkBackground,
  tertiaryContainer = DarkSuccessContainer,
  onTertiaryContainer = Color(0xFFBEEBD4),
  error = Color(0xFFEA7676),
  onError = DarkBackground,
  errorContainer = DarkErrorContainer,
  onErrorContainer = Color(0xFFFAD8D8),
  background = DarkBackground,
  onBackground = DarkPrimaryText,
  surface = DarkCardSurface,
  onSurface = DarkPrimaryText,
  surfaceVariant = DarkSubSurface,
  onSurfaceVariant = DarkSecondaryText,
  outline = DarkBorderHairline,
  outlineVariant = DarkBorderHairline
)

@Composable
fun JMHSSTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme -> DarkColorScheme
    else -> LightColorScheme
  }

  val semanticColors = if (darkTheme) DarkAppSemanticColors else LightAppSemanticColors

  CompositionLocalProvider(LocalAppColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = AppShapes,
      content = content
    )
  }
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) = JMHSSTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
