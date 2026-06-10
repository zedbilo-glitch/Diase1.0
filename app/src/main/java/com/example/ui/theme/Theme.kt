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

private val DarkColorScheme = darkColorScheme(
    primary = DiaseBlueLight,
    secondary = DiaseAccent,
    background = DiaseTextDark,
    surface = DiaseTextDark,
    onPrimary = DiaseWhite,
    onBackground = DiaseWhite,
    onSurface = DiaseWhite
)

private val LightColorScheme = lightColorScheme(
    primary = DiaseBlueDark,
    secondary = DiaseBlueLight,
    tertiary = DiaseAccent,
    background = DiaseGreyBg,
    surface = DiaseWhite,
    onPrimary = DiaseWhite,
    onSecondary = DiaseWhite,
    onTertiary = DiaseTextDark,
    onBackground = DiaseTextDark,
    onSurface = DiaseTextDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to force our DIASE Blue and White branding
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
