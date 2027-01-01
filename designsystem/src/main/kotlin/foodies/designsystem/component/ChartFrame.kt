package foodies.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import foodies.designsystem.theme.FoodiesTheme

data class ChartAxes(val top: String, val bottom: String, val start: String, val end: String)

data class LegendItem(val label: String, val color: Color)

@Composable
fun ChartFrame(lines: List<ChartLine>, description: String, axes: ChartAxes, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LineChart(lines, description, Modifier.weight(1f))
            Column(Modifier.height(ChartHeight), verticalArrangement = Arrangement.SpaceBetween) {
                AxisText(axes.top)
                AxisText(axes.bottom)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AxisText(axes.start)
            AxisText(axes.end)
        }
    }
}

@Composable
fun ChartLegend(items: List<LegendItem>, modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items.forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.size(8.dp).background(item.color, CircleShape))
                AxisText(item.label)
            }
        }
    }
}

@Composable
private fun AxisText(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = FoodiesTheme.colors.textSecondary)
}
