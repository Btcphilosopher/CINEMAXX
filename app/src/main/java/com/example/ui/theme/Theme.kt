package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    secondary = DarkSecondary,
    tertiary = DarkTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = CinemaObsidian,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onTertiary = CinemaObsidian,
    onBackground = androidx.compose.ui.graphics.Color(0xFFF5F5F7),
    onSurface = androidx.compose.ui.graphics.Color(0xFFE4E4E7)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark theme by default for cinematic luxury feel
  dynamicColor: Boolean = false, // Disable dynamic colors to preserve luxury gold branding
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
