package com.zenith.assistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.zenith.assistant.domain.model.ThemeMode

private val ZenithDarkColorScheme = darkColorScheme(
    primary = ZenithNeonCyan,
    onPrimary = Color(0xFF00222B),
    primaryContainer = Color(0xFF07384A),
    onPrimaryContainer = ZenithTextPrimary,
    secondary = ZenithElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF12315F),
    onSecondaryContainer = ZenithTextPrimary,
    tertiary = ZenithPurple,
    onTertiary = Color(0xFF2A1454),
    background = ZenithBackground,
    onBackground = ZenithTextPrimary,
    surface = ZenithSurface,
    onSurface = ZenithTextPrimary,
    surfaceVariant = ZenithSurfaceVariant,
    onSurfaceVariant = ZenithTextSecondary,
    outline = Color(0xFF34436E),
    error = ZenithError,
    onError = Color(0xFF3B0008)
)

private val ZenithLightColorScheme = lightColorScheme(
    primary = Color(0xFF0077B6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F4FF),
    onPrimaryContainer = Color(0xFF00344A),
    secondary = ZenithElectricBlue,
    onSecondary = Color.White,
    tertiary = Color(0xFF6A3DF0),
    onTertiary = Color.White,
    background = Color(0xFFF4F8FF),
    onBackground = Color(0xFF0B1226),
    surface = Color.White,
    onSurface = Color(0xFF0B1226),
    surfaceVariant = Color(0xFFE1EAFB),
    onSurfaceVariant = Color(0xFF3D4A6B),
    outline = Color(0xFF8FA3C8),
    error = Color(0xFFB3261E),
    onError = Color.White
)

/**
 * ZENITH is dark-first. [ThemeMode.DARK] always uses the futuristic dark
 * scheme; [ThemeMode.SYSTEM] follows the device setting.
 */
@Composable
fun ZenithTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (useDarkTheme) ZenithDarkColorScheme else ZenithLightColorScheme,
        typography = ZenithTypography,
        content = content
    )
}
