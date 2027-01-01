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
import foodies.app.common.personLabel
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.MacroBar
import foodies.designsystem.component.ProgressRing
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.diary.DaySummary
import foodies.domain.diary.MacroProgress
import kotlin.math.abs

private val RingSize = 216.dp

@Composable
fun SummaryCard(summary: DaySummary, onCreateGoal: () -> Unit) {
    FoodiesCard {
        CaloriesRing(summary, Modifier.align(Alignment.CenterHorizontally).width(RingSize))
        summary.goal?.let { TargetLine(summary.consumed.wholeKcal, it.kcal, summary.returnedKcal) }
        MacroRow(summary.macros)
        if (summary.goal == null) {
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
private fun MacroRow(macros: List<MacroProgress>) {
    val colors = with(FoodiesTheme.colors) { listOf(primary, accent, warning) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        macros.zip(colors).forEach { (item, color) ->
            MacroBar(
                label = stringResource(item.macro.personLabel),
                value = macroValue(item),
                progress = item.progress,
                color = color,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun macroValue(item: MacroProgress): String {
    val consumed = gramsText(item.consumed)
    return item.targetGrams?.let { stringResource(R.string.macro_of_target, consumed, groupThousands(it)) } ?: consumed
}
