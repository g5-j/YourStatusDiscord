package com.g5j.yourstatusdiscord.design

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Color(0xFF5865F2),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EAFE),
    onPrimaryContainer = Color(0xFF18206A),
    secondary = Color(0xFF5865F2),
    secondaryContainer = Color(0xFFE9EAFE),
    background = Color(0xFFF7F8FC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEDEFF5),
    onSurface = Color(0xFF171923),
    onSurfaceVariant = Color(0xFF606575),
    outline = Color(0xFFD9DCE6)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9BA4FF),
    onPrimary = Color(0xFF10154D),
    primaryContainer = Color(0xFF303A91),
    onPrimaryContainer = Color(0xFFE5E7FF),
    secondary = Color(0xFFB7BEFF),
    secondaryContainer = Color(0xFF30365F),
    background = Color(0xFF0D0F16),
    surface = Color(0xFF151823),
    surfaceVariant = Color(0xFF222635),
    onSurface = Color(0xFFF0F1F7),
    onSurfaceVariant = Color(0xFFB4B9C8),
    outline = Color(0xFF3B4051)
)

@Composable
fun YourStatusTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> systemDark
    }

    val colorScheme = when {
        themeMode == "dynamic" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    SideEffect {
        val window = (context as? Activity)?.window
        if (window != null) {
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(colorScheme = colorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colorScheme.background,
            content = content
        )
    }
}
