package foodies.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import foodies.designsystem.theme.FoodiesTheme

private val RingWidth = 14.dp
private const val FULL_CIRCLE = 360f
private const val TOP = -90f

@Composable
fun ProgressRing(
    progress: Float,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    isExceeded: Boolean = false,
) {
    val colors = FoodiesTheme.colors
    val arc = if (isExceeded) colors.error else colors.primary
    Box(
        modifier = modifier
            .widthIn(min = 176.dp)
            .aspectRatio(1f, matchHeightConstraintsFirst = true)
            .drawBehind {
                drawRing(colors.cardBorder, 1f)
                drawRing(arc, progress.coerceIn(0f, 1f))
            }
            .padding(RingWidth * 2)
            .semantics(mergeDescendants = true) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(value, style = MaterialTheme.typography.displaySmall)
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun DrawScope.drawRing(color: Color, fraction: Float) {
    val width = RingWidth.toPx()
    drawArc(
        color = color,
        startAngle = TOP,
        sweepAngle = FULL_CIRCLE * fraction,
        useCenter = false,
        topLeft = Offset(width / 2, width / 2),
        size = Size(size.width - width, size.height - width),
        style = Stroke(width, cap = StrokeCap.Round),
    )
}
