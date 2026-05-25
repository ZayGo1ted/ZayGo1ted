package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme =
  lightColorScheme(
    primary = PrimaryAccentDark,
    onPrimary = White,
    primaryContainer = PrimaryAccentLight,
    onPrimaryContainer = TextDark,
    secondary = PrimaryAccentDark,
    background = BgColor,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark,
    surfaceVariant = InputBg,
    onSurfaceVariant = TextMuted,
    outline = CardBorder
  )

@Composable
fun MyApplicationTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
      colorScheme = LightColorScheme,
      typography = Typography,
      content = content
  )
}
