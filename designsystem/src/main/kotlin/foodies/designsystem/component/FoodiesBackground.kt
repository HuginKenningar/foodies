package foodies.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import foodies.designsystem.theme.FoodiesTheme

@Composable
fun FoodiesBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val colors = FoodiesTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .drawWithCache {
                val halos = listOf(
                    halo(colors.halo, Offset(size.width * 0.88f, 0f), size.maxDimension * 0.5f),
                    halo(colors.secondaryHalo, Offset(0f, size.height * 0.04f), size.maxDimension * 0.45f),
                    halo(colors.accentHalo, Offset(size.width / 2, size.height), size.maxDimension * 0.4f),
                )
                onDrawBehind { halos.forEach { drawRect(it) } }
            },
        content = content,
    )
}

private fun halo(color: Color, center: Offset, radius: Float) =
    Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, radius)
