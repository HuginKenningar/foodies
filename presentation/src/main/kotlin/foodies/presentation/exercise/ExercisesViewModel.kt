package foodies.presentation.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseDraft
import foodies.domain.exercise.ExerciseId
import foodies.domain.exercise.ExerciseRepository
import foodies.domain.exercise.Intensity
import foodies.domain.exercise.metText
import foodies.domain.exercise.toDraft
import foodies.domain.food.normalizeForSearch
import foodies.presentation.common.toState
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExercisesState(val exercises: List<Exercise> = emptyList(), val editing: EditingExercise? = null)

data class EditingExercise(val id: ExerciseId?, val draft: ExerciseDraft, val showsErrors: Boolean = false) {
    val hasWrongName: Boolean get() = showsErrors && !draft.hasValidName
    val hasWrongMet: Boolean get() = showsErrors && !draft.hasValidMet
}

class ExercisesViewModel(
    private val repository: ExerciseRepository,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {
    private val editing = MutableStateFlow<EditingExercise?>(null)

    val state: StateFlow<ExercisesState> = combine(repository.exercises, editing) { exercises, editing ->
        ExercisesState(exercises.sortedWith(compareBy({ !it.isCustom }, { normalizeForSearch(it.name) })), editing)
    }.toState(viewModelScope, ExercisesState())

    fun create(name: String = "") {
        editing.value = EditingExercise(id = null, ExerciseDraft(name))
    }

    fun edit(exercise: Exercise) {
        editing.value = EditingExercise(exercise.id, exercise.toDraft())
    }

    fun close() {
        editing.value = null
    }

    fun changeName(text: String) = updateDraft { it.copy(name = text) }

    fun changeMet(text: String) = updateDraft { it.copy(met = text) }

    fun chooseIntensity(intensity: Intensity) = updateDraft { it.copy(met = metText(intensity.met)) }

    fun save() {
        val current = editing.value ?: return
        val exercise = current.draft.toExercise(current.id ?: ExerciseId(newId()))
        if (exercise == null) {
            editing.value = current.copy(showsErrors = true)
            return
        }
        viewModelScope.launch { repository.saveCustom(exercise) }
        close()
    }

    fun delete() {
        val (id) = editing.value ?: return
        if (id != null) viewModelScope.launch { repository.deleteCustom(id) }
        close()
    }

    private fun updateDraft(change: (ExerciseDraft) -> ExerciseDraft) =
        editing.update { it?.copy(draft = change(it.draft)) }
}
