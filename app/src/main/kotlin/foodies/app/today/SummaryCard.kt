package foodies.app.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.gramsText
import foodies.app.common.groupThousands
import foodies.app.common.kcalText
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.MacroBar
import foodies.designsystem.component.ProgressRing
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.diary.DaySummary
import foodies.domain.food.Nutrition
import kotlin.math.abs

private val RingSize = 216.dp

@Composable
fun SummaryCard(summary: DaySummary, onCreateGoal: () -> Unit) {
    FoodiesCard {
        CaloriesRing(summary, Modifier.align(Alignment.CenterHorizontally).width(RingSize))
        summary.targetKcal?.let { TargetLine(summary.consumed.wholeKcal, it, summary.returnedKcal) }
        MacroRow(summary.consumed)
        if (summary.targetKcal == null) {
            Text(
                text = stringResource(R.string.goal_invitation),
                style = MaterialTheme.typography.bodyMedium,
                color = FoodiesTheme.colors.textSecondary,
            )
            FoodiesButton(
                text = stringResource(R.string.create_goal),
                onClick = onCreateGoal,
                modifier = Modifier.fillMaxWidth(),
                style = ButtonStyle.SECONDARY,
            )
        }
    }
}

@Composable
private fun CaloriesRing(summary: DaySummary, modifier: Modifier) {
    val remaining = summary.remainingKcal
    val label = when {
        remaining == null -> R.string.kcal_consumed
        remaining < 0 -> R.string.kcal_exceeded
        else -> R.string.kcal_remaining
    }
    ProgressRing(
        progress = summary.progress,
        value = groupThousands(abs(remaining ?: summary.consumed.wholeKcal)),
        label = stringResource(label),
        modifier = modifier,
        isExceeded = remaining != null && remaining < 0,
    )
}

@Composable
private fun TargetLine(consumedKcal: Int, targetKcal: Int, returnedKcal: Int) {
    Text(
        text = stringResource(
            R.string.target_summary,
            kcalText(consumedKcal),
            kcalText(targetKcal),
            kcalText(returnedKcal),
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = FoodiesTheme.colors.textSecondary,
    )
}

@Composable
private fun MacroRow(consumed: Nutrition) {
    val colors = FoodiesTheme.colors
    val macros = listOf(
        Triple(R.string.protein, consumed.protein, colors.primary),
        Triple(R.string.carbs, consumed.carbs, colors.accent),
        Triple(R.string.fat, consumed.fat, colors.warning),
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        macros.forEach { (name, mass, color) ->
            MacroBar(stringResource(name), gramsText(mass), progress = 0f, color, Modifier.weight(1f))
        }
    }
}
