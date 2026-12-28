package com.g5j.yourstatusdiscord.design

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

@Composable
fun YourStatusTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val mode = when (themeMode) {
        "light" -> ColorSchemeMode.Light
        "dark" -> ColorSchemeMode.Dark
        "dynamic" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ColorSchemeMode.MonetSystem
        } else {
            ColorSchemeMode.System
        }
        else -> ColorSchemeMode.System
    }

    val controller = remember(mode) { ThemeController(mode) }
    val context = LocalContext.current
    val view = LocalView.current
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    MiuixTheme(controller = controller) {
        val background = if (isDark) Color(0xFF000000) else MiuixTheme.colorScheme.background
        SideEffect {
            val window = (context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = background.toArgb()
                window.navigationBarColor = background.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
        content()
    }
}
