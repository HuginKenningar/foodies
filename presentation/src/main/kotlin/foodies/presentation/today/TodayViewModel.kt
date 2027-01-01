package foodies.presentation.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.diary.DaySummary
import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.DiaryRepository
import foodies.domain.diary.Meal
import foodies.domain.diary.canRecordOn
import foodies.domain.diary.summaryOn
import foodies.domain.diary.toMeals
import foodies.domain.exercise.ExerciseEntry
import foodies.domain.exercise.ExerciseRepository
import foodies.domain.food.Nutrition
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalRepository
import foodies.domain.profile.Profile
import foodies.domain.profile.ProfileRepository
import foodies.domain.weight.WeightEntry
import foodies.domain.weight.WeightHistory
import foodies.domain.weight.WeightRepository
import foodies.presentation.common.toState
import foodies.presentation.diary.AmountEditor
import foodies.presentation.diary.toEditor
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TodayState(
    val date: LocalDate,
    val today: LocalDate,
    val summary: DaySummary = DaySummary(Nutrition.ZERO),
    val meals: List<Meal> = emptyList<DiaryEntry>().toMeals(),
    val exercises: List<ExerciseEntry> = emptyList(),
    val weight: WeightEntry? = null,
    val isComplete: Boolean = false,
    val deleted: DiaryEntry? = null,
    val editing: EditingEntry? = null,
    val copying: Meal? = null,
) {
    data class EditingEntry(val entry: DiaryEntry, val editor: AmountEditor)

    val canGoForward: Boolean get() = canRecordOn(date.plusDays(1), today)
}

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val diary: DiaryRepository,
    private val exercises: ExerciseRepository,
    weights: WeightRepository,
    profiles: ProfileRepository,
    goals: GoalRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    private val view = MutableStateFlow(TodayState(date = today(), today = today()))
    private val day = view.map { it.date }.distinctUntilChanged().flatMapLatest(::recordsOn)
    private val person = combine(profiles.profile, goals.goals, weights.history, ::Person)

    val state: StateFlow<TodayState> = combine(view, day, person, ::stateOf).toState(viewModelScope, view.value)

    private class Day(
        val entries: List<DiaryEntry>,
        val exercises: List<ExerciseEntry>,
        val isComplete: Boolean,
    )

    private class Person(val profile: Profile?, val goals: List<Goal>, val weights: WeightHistory)

    private fun recordsOn(date: LocalDate) =
        combine(diary.entriesOn(date), exercises.entriesOn(date), diary.completeDays) { entries, exercises, complete ->
            Day(entries, exercises, date in complete)
        }

    private fun stateOf(view: TodayState, day: Day, person: Person) = view.copy(
        summary = summaryOn(view.date, day.entries, day.exercises, person.profile, person.goals),
        meals = day.entries.toMeals(),
        exercises = day.exercises,
        isComplete = day.isComplete,
        weight = person.weights.latestUntil(view.date),
    )

    fun refreshToday() = view.update { current ->
        val now = today()
        current.copy(today = now, date = if (current.date == current.today) now else current.date)
    }

    fun previousDay() = view.update { it.copy(date = it.date.minusDays(1)) }

    fun nextDay() = view.update { if (it.canGoForward) it.copy(date = it.date.plusDays(1)) else it }

    fun goTo(date: LocalDate) = view.update { if (canRecordOn(date, it.today)) it.copy(date = date) else it }

    fun markComplete(isComplete: Boolean) {
        viewModelScope.launch { diary.markComplete(view.value.date, isComplete) }
    }

    fun edit(entry: DiaryEntry) =
        view.update { it.copy(editing = TodayState.EditingEntry(entry, entry.toEditor())) }

    fun changeAmount(text: String) = view.update { current ->
        current.copy(editing = current.editing?.let { it.copy(editor = it.editor.copy(text = text)) })
    }

    fun closeEditor() = view.update { it.copy(editing = null) }

    fun saveEdited() {
        val (entry, editor) = view.value.editing ?: return
        val amount = editor.amount ?: return
        viewModelScope.launch { diary.save(entry.copy(amount = amount)) }
        closeEditor()
    }

    fun deleteEdited() {
        val (entry) = view.value.editing ?: return
        viewModelScope.launch { diary.delete(entry.id) }
        view.update { it.copy(editing = null, deleted = entry) }
    }

    fun undoDelete() {
        val entry = view.value.deleted ?: return
        viewModelScope.launch { diary.save(entry) }
        forgetDeleted()
    }

    fun forgetDeleted() = view.update { it.copy(deleted = null) }

    fun startCopying(meal: Meal) = view.update { it.copy(copying = meal) }

    fun stopCopying() = view.update { it.copy(copying = null) }

    fun copyTo(date: LocalDate) {
        val meal = view.value.copying ?: return
        if (!canRecordOn(date, today())) return
        viewModelScope.launch { diary.saveAll(meal.entries.map { it.copiedTo(date) }) }
        stopCopying()
    }
}
