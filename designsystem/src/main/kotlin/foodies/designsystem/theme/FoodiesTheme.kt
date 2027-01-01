package foodies.designsystem.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalPalette = staticCompositionLocalOf { DarkPalette }

object FoodiesTheme {
    val colors: Palette
        @Composable @ReadOnlyComposable
        get() = LocalPalette.current
}

@Composable
fun FoodiesTheme(isDark: Boolean = true, content: @Composable () -> Unit) {
    val palette = if (isDark) DarkPalette else LightPalette
    MaterialTheme(
        colorScheme = palette.toColorScheme(),
        typography = foodiesTypography,
        shapes = foodiesShapes,
    ) {
        CompositionLocalProvider(
            LocalPalette provides palette,
            LocalContentColor provides palette.text,
            content = content,
        )
    }
}

private fun Palette.toColorScheme() = (if (isDark) darkColorScheme() else lightColorScheme()).copy(
    primary = primary,
    onPrimary = onPrimary,
    secondary = secondary,
    onSecondary = onPrimary,
    tertiary = accent,
    background = background,
    onBackground = text,
    surface = sheet,
    onSurface = text,
    onSurfaceVariant = textSecondary,
    surfaceContainerLow = sheet,
    surfaceContainer = sheet,
    surfaceContainerHigh = sheet,
    surfaceContainerHighest = sheet,
    outline = textSecondary,
    outlineVariant = cardBorder,
    error = error,
    onError = onPrimary,
)
