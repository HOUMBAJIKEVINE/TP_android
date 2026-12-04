package com.example.labible.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WarmWhite,

    secondary = SoftGold,
    onSecondary = DeepGreen,

    tertiary = DeepGreen,
    onTertiary = WarmWhite,

    background = Ivory,
    onBackground = PrimaryText,

    surface = WarmWhite,
    onSurface = PrimaryText,

    surfaceVariant = PaleGold,
    onSurfaceVariant = SecondaryText,

    outline = DividerColor
)

@Composable
fun LaBibleTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
