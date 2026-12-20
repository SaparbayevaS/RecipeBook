package com.example.recipebook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = MatchaGreen,
    onPrimary = White,

    secondary = SakuraPink,
    onSecondary = DarkText,

    tertiary = SushiRed,
    onTertiary = White,

    background = SoftWhite,
    onBackground = DarkText,

    surface = White,
    onSurface = DarkText,

    surfaceVariant = LightGreen,
    onSurfaceVariant = MutedText,

    outline = BorderColor,
    error = ErrorRed,
    onError = White
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkRed,
    onPrimary = White,

    secondary = DarkPink,
    onSecondary = LightText,

    tertiary = DarkRed,
    onTertiary = DarkBackground,

    background = DarkBackground,
    onBackground = LightText,

    surface = DarkSurface,
    onSurface = LightText,

    surfaceVariant = DarkPink,
    onSurfaceVariant = Cream,

    outline = MutedText,
    error = ErrorRed,
    onError = White
)

@Composable
fun RecipeBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}