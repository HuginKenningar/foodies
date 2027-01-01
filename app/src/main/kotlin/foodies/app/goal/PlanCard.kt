package foodies.app.goal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.ErrorNote
import foodies.app.common.Note
import foodies.app.common.kcalText
import foodies.app.common.personLabel
import foodies.app.common.shortDateText
import foodies.app.common.signed
import foodies.app.common.signedKilos
import foodies.app.common.weightText
import foodies.designsystem.component.ChartLine
import foodies.designsystem.component.ChartPoint
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.LineChart
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.Plan
import foodies.domain.goal.PlanResult
import foodies.domain.goal.Rejection
import foodies.domain.weight.Weight
import java.time.LocalDate

@Composable
fun PlanCard(plan: Plan, today: LocalDate) {
    FoodiesCard {
        Text(
            text = stringResource(R.string.kcal_per_day, kcalText(plan.kcal)),
            style = MaterialTheme.typography.headlineMedium,
        )
        Note(stringResource(R.string.plan_difference, signed(plan.difference), kcalText(plan.dailyKcal)))
        if (plan.difference != 0) Note(stringResource(R.string.plan_rate, signedKilos(plan.kilosPerWeek)))
        PlanCurve(plan, today)
        Note(stringResource(R.string.estimate_note))
    }
}

@Composable
private fun PlanCurve(plan: Plan, today: LocalDate) {
    val start = weightText(Weight.ofKilos(plan.curve.first()))
    val end = weightText(Weight.ofKilos(plan.curve.last()))
    val endDate = shortDateText(today.plusDays(plan.curve.size - 1L))
    LineChart(
        lines = listOf(
            ChartLine(
                points = plan.curve.mapIndexed { day, kilos -> ChartPoint(day.toFloat(), kilos.toFloat()) },
                color = FoodiesTheme.colors.primary,
            ),
        ),
        description = stringResource(R.string.curve_description, start, end, endDate),
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Note(stringResource(R.string.curve_label, stringResource(R.string.today), start))
        Note(stringResource(R.string.curve_label, endDate, end))
    }
}

@Composable
fun RejectionNote(reason: Rejection) = ErrorNote(stringResource(reason.personLabel))

@Composable
fun UnsafeCard(result: PlanResult.Unsafe, onChoose: (GoalChoice) -> Unit) {
    FoodiesCard {
        Text(stringResource(R.string.unsafe_plan), style = MaterialTheme.typography.titleMedium)
        result.broken.forEach { ErrorNote(stringResource(it.personLabel)) }
        if (result.alternatives.isEmpty()) {
            Note(stringResource(R.string.no_safe_alternative))
        } else {
            Note(stringResource(R.string.safe_alternatives))
        }
        result.alternatives.forEach { plan ->
            FoodiesListItem(
                title = alternativeText(plan),
                onClick = { onChoose(plan.choice) },
                value = kcalText(plan.kcal),
            )
        }
    }
}

@Composable
private fun alternativeText(plan: Plan): String {
    val choice = plan.choice
    return if (choice is GoalChoice.TargetWeight) {
        stringResource(R.string.alternative_date, weightText(choice.weight), shortDateText(choice.date))
    } else {
        stringResource(R.string.alternative_difference, signed(plan.difference))
    }
}
