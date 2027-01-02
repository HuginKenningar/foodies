package foodies.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val SHEEN_ANGLE = 150.0
private const val SHEEN_END = 0.42f
private const val TINT_ANGLE = 120.0
private const val TINT_START = 0.3f
private const val SHINE_END = 0.55f

private class AngledGradient(degrees: Double, private val stops: List<Float>, private val colors: List<Color>) : ShaderBrush() {
    private val direction = Math.toRadians(degrees).let { Offset(sin(it).toFloat(), -cos(it).toFloat()) }

    override fun createShader(size: Size): Shader {
        val half = direction * ((abs(size.width * direction.x) + abs(size.height * direction.y)) / 2)
        val centre = Offset(size.width / 2, size.height / 2)
        return LinearGradientShader(centre - half, centre + half, colors, stops)
    }
}

internal fun Modifier.cardFill(palette: Palette, shape: Shape): Modifier {
    val sheen = listOf(palette.sheen, palette.sheen.copy(alpha = 0f))
    return background(palette.card, shape).background(AngledGradient(SHEEN_ANGLE, listOf(0f, SHEEN_END), sheen), shape)
}

fun Modifier.primaryFill(palette: Palette, shape: Shape): Modifier {
    val tint = AngledGradient(TINT_ANGLE, listOf(TINT_START, 1f), listOf(palette.primary, palette.secondary))
    val shine = Brush.verticalGradient(0f to palette.shine, SHINE_END to palette.shine.copy(alpha = 0f))
    return background(tint, shape).background(shine, shape)
}
