package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode

private val DayBellLightColorScheme = lightColorScheme(
    primary = SoftPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = SoftPurpleContainer,
    onPrimaryContainer = OnSoftPurpleContainer,
    secondary = LilacSecondary,
    onSecondary = Color.White,
    secondaryContainer = LilacContainer,
    onSecondaryContainer = OnLilacContainer,
    tertiary = WarmRoseTertiary,
    onTertiary = Color.White,
    tertiaryContainer = WarmRoseContainer,
    onTertiaryContainer = OnWarmRoseContainer,
    background = DayBellBackground,
    onBackground = InkCharcoal,
    surface = DayBellSurface,
    onSurface = InkCharcoal,
    surfaceVariant = DayBellSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = DayBellSurfaceBorder,
    outlineVariant = Color(0xFFEFEAF9),
    error = AlarmDismissRed,
    onError = Color.White
)

private val DayBellDarkColorScheme = darkColorScheme(
    primary = DarkPurplePrimary,
    onPrimary = DarkOnPurplePrimary,
    primaryContainer = DarkPurpleContainer,
    onPrimaryContainer = DarkOnPurpleContainer,
    secondary = DarkLilacSecondary,
    onSecondary = Color(0xFF201540),
    secondaryContainer = DarkLilacContainer,
    onSecondaryContainer = DarkOnLilacContainer,
    tertiary = DarkRoseTertiary,
    onTertiary = Color(0xFF430A22),
    tertiaryContainer = DarkRoseContainer,
    onTertiaryContainer = DarkOnRoseContainer,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkSurfaceBorder,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF3E0505)
)

val DayBellShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun resolveIsDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun DayBellTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DayBellDarkColorScheme else DayBellLightColorScheme
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DayBellTypography,
            shapes = DayBellShapes,
            content = content
        )
    }
}
