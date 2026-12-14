package com.zenith.assistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zenith.assistant.domain.model.ThemeMode

private val ZenithDarkColorScheme = darkColorScheme(
    primary = ZenithNeonCyan,
    onPrimary = Color(0xFF00222B),
    primaryContainer = Color(0xFF07384A),
    onPrimaryContainer = ZenithTextPrimary,
    secondary = ZenithHackerGreen,
    onSecondary = Color(0xFF00331A),
    secondaryContainer = Color(0xFF0B3D24),
    onSecondaryContainer = ZenithTextPrimary,
    tertiary = ZenithMagenta,
    onTertiary = Color(0xFF33002A),
    tertiaryContainer = Color(0xFF4A0B3D),
    onTertiaryContainer = ZenithTextPrimary,
    background = ZenithBackground,
    onBackground = ZenithTextPrimary,
    surface = ZenithSurface,
    onSurface = ZenithTextPrimary,
    surfaceVariant = ZenithSurfaceVariant,
    onSurfaceVariant = ZenithTextSecondary,
    outline = ZenithOutline,
    outlineVariant = Color(0xFF1B2C52),
    error = ZenithError,
    onError = Color(0xFF3B0008),
    errorContainer = Color(0xFF4A0E1E),
    onErrorContainer = Color(0xFFFFD9E0)
)

private val ZenithLightColorScheme = lightColorScheme(
    primary = Color(0xFF0077B6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F4FF),
    onPrimaryContainer = Color(0xFF00344A),
    secondary = Color(0xFF0B7A43),
    onSecondary = Color.White,
    tertiary = Color(0xFFB3128F),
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

private val ZenithShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * ZENITH is dark-first. [ThemeMode.DARK] always uses the futuristic
 * "Cyber Core" dark scheme; [ThemeMode.SYSTEM] follows the device setting.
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
        shapes = ZenithShapes,
        content = content
    )
}
