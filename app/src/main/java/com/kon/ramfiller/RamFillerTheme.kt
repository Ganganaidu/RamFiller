package com.kon.ramfiller

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import android.app.Activity
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// --- Theme & Colors ---
val DarkBackground = Color(0xFF1A1A1A)
val NeonBlue = Color(0xFF2196F3)
val DarkBlue = Color(0xFF0D47A1)
val TextWhite = Color(0xFFEEEEEE)
val TextBlue = Color(0xFF64B5F6)

@Composable
fun RamFillerTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = NeonBlue,
        background = DarkBackground,
        surface = DarkBackground,
        onPrimary = Color.Black,
        onBackground = TextWhite,
        onSurface = TextWhite
    )
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = NeonBlue.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}