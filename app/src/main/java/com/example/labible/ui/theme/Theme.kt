package com.example.labible.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WarmWhite,
    secondary = SoftGold,
    onSecondary = DeepGreen,
    tertiary = DeepGreen,
    onTertiary = WarmWhite,
    secondaryContainer = PaleGold,
    onSecondaryContainer = DeepGreen,
    background = Ivory,
    onBackground = PrimaryText,
    surface = WarmWhite,
    onSurface = PrimaryText,
    surfaceVariant = PaleGold,
    onSurfaceVariant = SecondaryText,
    outline = DividerColor
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftGold,
    onPrimary = DeepGreen,
    secondary = GoldDark,
    onSecondary = WarmWhite,
    tertiary = WarmWhite,
    onTertiary = DeepGreen,
    secondaryContainer = ForestGreen,
    onSecondaryContainer = WarmWhite,
    background = DeepGreen,
    onBackground = Ivory,
    surface = ForestGreen,
    onSurface = Ivory,
    surfaceVariant = ColorDarkSurfaceVariant,
    onSurfaceVariant = PaleGold,
    outline = ColorDarkOutline
)

@Composable
fun LaBibleTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
