package foodies.presentation.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.diary.DiaryRepository
import foodies.domain.exercise.ExerciseRepository
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalRepository
import foodies.domain.goal.on
import foodies.domain.profile.Body
import foodies.domain.profile.ProfileRepository
import foodies.domain.progress.Adjustment
import foodies.domain.progress.Average
import foodies.domain.progress.DayRecord
import foodies.domain.progress.Evidence
import foodies.domain.progress.adjustmentOf
import foodies.domain.progress.averageOf
import foodies.domain.progress.dayRecords
import foodies.domain.progress.forecastOf
import foodies.domain.weight.WeightHistory
import foodies.domain.weight.WeightRepository
import foodies.presentation.common.toState
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

const val SHORT_AVERAGE_DAYS = 7
const val LONG_AVERAGE_DAYS = 30

data class ProgressState(
    val period: Period = Period.MONTH,
    val chart: WeightChart = WeightChart(),
    val shortAverage: Average? = null,
    val longAverage: Average? = null,
    val completeDays: Int = 0,
    val weightCount: Int = 0,
    val hasGoal: Boolean = false,
    val adjustment: Adjustment? = null,
)

class ProgressViewModel(
    diary: DiaryRepository,
    exercises: ExerciseRepository,
    weights: WeightRepository,
    profiles: ProfileRepository,
    private val goals: GoalRepository,
    private val today: LocalDate = LocalDate.now(),
) : ViewModel() {
    private val period = MutableStateFlow(Period.MONTH)
    private val window = today.minusDays(LONG_AVERAGE_DAYS - 1L)..today
    private val records = combine(
        diary.entriesBetween(window),
        exercises.entriesBetween(window),
        diary.completeDays,
        ::dayRecords,
    )
    private val plan = combine(profiles.profile, goals.goals) { profile, goals ->
        val body = profile?.body
        val goal = goals.on(today)
        if (body == null || goal == null || !body.canHaveGoal(today)) null else ActivePlan(goal, body)
    }

    val state: StateFlow<ProgressState> =
        combine(period, records, weights.history, plan, ::stateOf).toState(viewModelScope, ProgressState())

    private class ActivePlan(val goal: Goal, val body: Body)

    fun choosePeriod(period: Period) {
        this.period.value = period
    }

    fun acceptAdjustment() {
        val proposal = state.value.adjustment?.proposal ?: return
        viewModelScope.launch { goals.save(proposal) }
    }

    private fun stateOf(
        period: Period,
        records: List<DayRecord>,
        history: WeightHistory,
        plan: ActivePlan?,
    ): ProgressState {
        val evidence = Evidence(records, history, today)
        val forecast = if (plan == null) emptyList() else forecastOf(plan.goal, plan.body, history)
        return ProgressState(
            period = period,
            chart = weightChart(history, forecast, period, today),
            shortAverage = averageOf(records, today, SHORT_AVERAGE_DAYS),
            longAverage = averageOf(records, today, LONG_AVERAGE_DAYS),
            completeDays = evidence.completeDays,
            weightCount = evidence.weightCount,
            hasGoal = plan != null,
            adjustment = if (plan == null) null else adjustmentOf(plan.goal, plan.body, evidence, history, today),
        )
    }
}
