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
                val radius = size.maxDimension * HALO_RADIUS
                val top = halo(colors.halo, Offset(size.width, 0f), radius)
                val bottom = halo(colors.accentHalo, Offset(0f, size.height), radius)
                onDrawBehind {
                    drawRect(top)
                    drawRect(bottom)
                }
            },
        content = content,
    )
}

private const val HALO_RADIUS = 0.6f

private fun halo(color: Color, center: Offset, radius: Float) =
    Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, radius)
