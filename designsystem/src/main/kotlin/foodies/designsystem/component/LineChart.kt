package foodies.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import foodies.designsystem.theme.FoodiesTheme

data class ChartPoint(val x: Float, val y: Float)

enum class LineStyle { SOLID, DASHED, DOTS }

data class ChartLine(val points: List<ChartPoint>, val color: Color, val style: LineStyle = LineStyle.SOLID)

internal val ChartHeight = 160.dp
private val LineWidth = 2.dp
private val Margin = 8.dp
private val Dash = 6.dp

@Composable
fun LineChart(lines: List<ChartLine>, description: String, modifier: Modifier = Modifier) {
    val gridColor = FoodiesTheme.colors.cardBorder
    Canvas(modifier.fillMaxWidth().height(ChartHeight).semantics { contentDescription = description }) {
        val scale = ChartScale(lines.flatMap { it.points }, size, Margin.toPx())
        listOf(0f, 0.5f, 1f).forEach { drawGridLine(gridColor, Margin.toPx() + it * (size.height - 2 * Margin.toPx())) }
        lines.forEach { drawLine(it, scale) }
    }
}

internal class ChartScale(points: List<ChartPoint>, private val size: Size, private val margin: Float) {
    private val minX = points.minOf { it.x }
    private val minY = points.minOf { it.y }
    private val spanX = (points.maxOf { it.x } - minX).coerceAtLeast(MIN_SPAN)
    private val spanY = (points.maxOf { it.y } - minY).coerceAtLeast(MIN_SPAN)

    fun place(point: ChartPoint) = Offset(
        x = margin + (point.x - minX) / spanX * (size.width - 2 * margin),
        y = size.height - margin - (point.y - minY) / spanY * (size.height - 2 * margin),
    )

    private companion object {
        const val MIN_SPAN = 0.1f
    }
}

private fun DrawScope.drawGridLine(color: Color, y: Float) =
    drawLine(color, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())

private fun DrawScope.drawLine(line: ChartLine, scale: ChartScale) {
    val offsets = line.points.map(scale::place)
    if (line.style == LineStyle.DOTS) {
        offsets.forEach { drawCircle(line.color, radius = LineWidth.toPx(), center = it) }
    } else {
        drawPath(offsets, line)
    }
}

private fun DrawScope.drawPath(offsets: List<Offset>, line: ChartLine) {
    val path = Path().apply {
        offsets.forEachIndexed { index, (x, y) -> if (index == 0) moveTo(x, y) else lineTo(x, y) }
    }
    val isDashed = line.style == LineStyle.DASHED
    val dash = if (isDashed) PathEffect.dashPathEffect(floatArrayOf(Dash.toPx(), Dash.toPx())) else null
    val stroke = Stroke(LineWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash)
    drawPath(path, line.color, style = stroke)
    drawCircle(line.color, radius = 2 * LineWidth.toPx(), center = offsets.last())
}
