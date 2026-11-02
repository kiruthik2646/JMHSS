package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
  primary = SchoolMaroonPrimary,
  onPrimary = Color.White,
  primaryContainer = SchoolMaroonContainer,
  onPrimaryContainer = SchoolOnMaroonContainer,
  secondary = GoldAccent,
  onSecondary = Color.White,
  secondaryContainer = GoldContainer,
  onSecondaryContainer = OnGoldContainer,
  tertiary = AcademicTeal,
  onTertiary = Color.White,
  tertiaryContainer = AcademicTealContainer,
  background = BackgroundIvory,
  onBackground = TextPrimaryDark,
  surface = SurfaceWhite,
  onSurface = TextPrimaryDark,
  surfaceVariant = SurfaceVariantLight,
  onSurfaceVariant = TextSecondaryMuted,
  outline = OutlineVariantLight
)

private val DarkColorScheme = darkColorScheme(
  primary = Color(0xFFFFB1C1),
  onPrimary = SchoolMaroonDark,
  primaryContainer = SchoolMaroonLight,
  onPrimaryContainer = SchoolMaroonContainer,
  secondary = GoldAccentLight,
  onSecondary = Color(0xFF451A03),
  secondaryContainer = Color(0xFF78350F),
  onSecondaryContainer = GoldContainer,
  tertiary = Color(0xFF5EEAD4),
  onTertiary = Color(0xFF042F2E),
  background = Color(0xFF0F172A),
  onBackground = Color(0xFFF8FAFC),
  surface = Color(0xFF1E293B),
  onSurface = Color(0xFFF8FAFC),
  surfaceVariant = Color(0xFF334155),
  onSurfaceVariant = Color(0xFF94A3B8),
  outline = Color(0xFF475569)
)

@Composable
fun JMHSSTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Keep branded school colors consistent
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

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

// Backward compatibility alias
@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) = JMHSSTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
