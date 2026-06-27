package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = SkyBluePrimary,
    onPrimary = DeepDarkBlueBg,
    secondary = SkyBlueSecondary,
    onSecondary = DeepDarkBlueBg,
    tertiary = SkyBlueTertiary,
    onTertiary = DeepDarkBlueBg,
    background = DeepDarkBlueBg,
    surface = DarkSlateSurface,
    onBackground = OffWhiteText,
    onSurface = OffWhiteText
  )

private val LightColorScheme =
  lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    secondary = GreenSecondary,
    onSecondary = Color.White,
    tertiary = GreenTertiary,
    onTertiary = DarkGreenText,
    background = GreenBg,
    surface = GreenSurface,
    onBackground = DarkGreenText,
    onSurface = DarkGreenText
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
