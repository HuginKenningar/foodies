package foodies.data.database

import foodies.domain.exercise.ExerciseReturn
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalType
import foodies.domain.goal.Macros
import foodies.domain.goal.on
import foodies.domain.profile.Activity
import foodies.domain.profile.AppMode
import foodies.domain.profile.Body
import foodies.domain.profile.Profile
import foodies.domain.profile.Sex
import foodies.domain.profile.ThemeChoice
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProfileStorageTest {
    @get:Rule
    val storage = TestDatabase()

    private val monday = LocalDate.of(2026, 3, 2)
    private val profiles by lazy { RoomProfileRepository(storage.database.profileDao()) }
    private val goals by lazy { RoomGoalRepository(storage.database.profileDao()) }
    private val weights by lazy { RoomWeightRepository(storage.database.weightDao()) }

    @Test
    fun `AC-01-4 keeps the profile when the mode changes`() = databaseTest {
        assertNull(profiles.profile.first())
        val body = Body(Sex.FEMALE, LocalDate.of(1986, 1, 1), 165, Activity.LIGHT, isPregnantOrNursing = true)
        val profile = Profile(AppMode.DIET, body, ExerciseReturn.HALF, ThemeChoice.LIGHT)
        profiles.save(profile)
        assertEquals(profile, profiles.profile.first())
        profiles.save(profile.copy(mode = AppMode.MEALS))
        assertEquals(profile.copy(mode = AppMode.MEALS), profiles.profile.first())
        profiles.save(Profile(AppMode.MEALS))
        assertNull(profiles.profile.first()?.body)
    }

    @Test
    fun `AC-13-1 a past day keeps its own goal`() = databaseTest {
        val macros = Macros(100, 200, 50)
        val first = Goal(monday, GoalChoice.Maintenance, 2_000, macros)
        val percentage = Goal(monday.plusDays(5), GoalChoice.Percentage(GoalType.SURPLUS, 10), 2_200, macros, adjustmentKcal = 90)
        val target = GoalChoice.TargetWeight(GoalType.DEFICIT, Weight(64_000), monday.plusDays(90))
        val last = Goal(monday.plusDays(10), target, 1_700, macros)
        listOf(last, first, percentage).forEach { goals.save(it) }
        assertEquals(listOf(first, percentage, last), goals.goals.first())
        assertEquals(first, goals.goals.first().on(monday.plusDays(4)))
        goals.save(last.copy(kcal = 1_750))
        assertEquals(1_750, goals.goals.first().last().kcal)
    }

    @Test
    fun `AC-21-1 AC-03-2 replaces and deletes the weight of a day`() = databaseTest {
        weights.save(WeightEntry(monday, Weight(70_400)))
        weights.save(WeightEntry(monday.plusDays(2), Weight(71_000)))
        weights.save(WeightEntry(monday.plusDays(2), Weight(70_000)))
        assertEquals(Weight(70_000), weights.history.first().latest?.weight)
        assertEquals(2, weights.history.first().entries.size)
        weights.delete(monday.plusDays(2))
        assertEquals(Weight(70_400), weights.history.first().latest?.weight)
    }
}
