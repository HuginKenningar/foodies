package foodies.presentation

import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseEntry
import foodies.domain.exercise.ExerciseId
import foodies.domain.exercise.ExerciseRepository
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalRepository
import foodies.domain.profile.Activity
import foodies.domain.profile.AppMode
import foodies.domain.profile.Body
import foodies.domain.profile.Profile
import foodies.domain.profile.ProfileRepository
import foodies.domain.profile.Sex
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import foodies.domain.weight.WeightHistory
import foodies.domain.weight.WeightRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

val sampleToday: LocalDate = LocalDate.of(2026, 3, 2)
val sampleBody = Body(Sex.FEMALE, sampleToday.minusYears(40), heightCm = 165, Activity.LIGHT)
val sampleProfile = Profile(AppMode.DIET, sampleBody)
val sampleWeight = WeightEntry(sampleToday, Weight(70_000))

class FakeProfileRepository(initial: Profile? = sampleProfile) : ProfileRepository {
    override val profile = MutableStateFlow(initial)

    override suspend fun save(profile: Profile) {
        this.profile.value = profile
    }
}

class FakeGoalRepository(vararg initial: Goal) : GoalRepository {
    override val goals = MutableStateFlow(initial.toList())

    override suspend fun save(goal: Goal) =
        goals.update { all -> all.filter { it.validFrom != goal.validFrom } + goal }
}

class FakeWeightRepository(vararg initial: WeightEntry = arrayOf(sampleWeight)) : WeightRepository {
    override val history = MutableStateFlow(WeightHistory(initial.toList()))

    override suspend fun save(entry: WeightEntry) {
        delete(entry.date)
        history.update { WeightHistory(it.entries + entry) }
    }

    override suspend fun delete(date: LocalDate) =
        history.update { current -> WeightHistory(current.entries.filter { it.date != date }) }
}

class FakeExerciseRepository(vararg initial: Exercise) : ExerciseRepository {
    override val exercises = MutableStateFlow(initial.toList())
    val entries = MutableStateFlow(emptyList<ExerciseEntry>())

    override fun entriesOn(date: LocalDate) = entries.map { all -> all.filter { it.date == date } }

    override fun entriesBetween(days: ClosedRange<LocalDate>) =
        entries.map { all -> all.filter { it.date in days } }

    override suspend fun saveCustom(exercise: Exercise) =
        exercises.update { all -> all.filter { it.id != exercise.id } + exercise }

    override suspend fun deleteCustom(id: ExerciseId) = exercises.update { all -> all.filter { it.id != id } }

    override suspend fun saveEntry(entry: ExerciseEntry) = entries.update { all ->
        val saved = if (entry.id == 0L) entry.copy(id = all.size + 1L) else entry
        all.filter { it.id != saved.id } + saved
    }

    override suspend fun deleteEntry(id: Long) = entries.update { all -> all.filter { it.id != id } }
}
