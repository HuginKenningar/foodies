package foodies.presentation.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.diary.canRecordOn
import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseEntry
import foodies.domain.exercise.ExerciseRepository
import foodies.domain.exercise.toEntry
import foodies.domain.food.SearchIndex
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightHistory
import foodies.domain.weight.WeightRepository
import foodies.presentation.common.toState
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddExerciseState(
    val date: LocalDate? = null,
    val weight: Weight? = null,
    val query: String = "",
    val matches: List<Exercise> = emptyList(),
    val editor: ExerciseEditor? = null,
) {
    val isOpen: Boolean get() = date != null
    val needsWeight: Boolean get() = weight == null && editor == null
    val canCreateExercise: Boolean get() = query.isNotBlank() && matches.isEmpty()
}

class AddExerciseViewModel(
    private val exercises: ExerciseRepository,
    weights: WeightRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    private val input = MutableStateFlow(AddExerciseState())
    private val index = exercises.exercises.map { all -> SearchIndex(all) { it.name } }

    val state: StateFlow<AddExerciseState> =
        combine(input, index, weights.history, ::stateOf).toState(viewModelScope, AddExerciseState())

    private fun stateOf(input: AddExerciseState, index: SearchIndex<Exercise>, history: WeightHistory) = input.copy(
        matches = index.find(input.query),
        weight = input.date?.let { history.latestUntil(it) ?: history.latest }?.weight,
    )

    fun open(date: LocalDate) {
        input.value = AddExerciseState(date)
    }

    fun edit(entry: ExerciseEntry) {
        input.value = AddExerciseState(entry.date, editor = entry.toEditor())
    }

    fun close() {
        input.value = AddExerciseState()
    }

    fun search(query: String) = input.update { it.copy(query = query) }

    fun select(exercise: Exercise) {
        val (date, weight) = state.value
        if (date == null || weight == null) return
        input.update { it.copy(editor = exercise.toEntry(date, weight, DEFAULT_MINUTES).toEditor()) }
    }

    fun changeMinutes(text: String) = updateEditor { it.copy(minutes = text, kcal = null) }

    fun changeKcal(text: String) = updateEditor { it.copy(kcal = text) }

    fun save() {
        val entry = input.value.editor?.toEntry() ?: return
        if (canRecordOn(entry.date, today())) finishAfter { exercises.saveEntry(entry) }
    }

    fun delete() {
        val editor = input.value.editor ?: return
        finishAfter { exercises.deleteEntry(editor.entry.id) }
    }

    private fun updateEditor(change: (ExerciseEditor) -> ExerciseEditor) =
        input.update { it.copy(editor = it.editor?.let(change)) }

    private fun finishAfter(action: suspend () -> Unit) {
        viewModelScope.launch { action() }
        close()
    }

    private companion object {
        const val DEFAULT_MINUTES = 30
    }
}
