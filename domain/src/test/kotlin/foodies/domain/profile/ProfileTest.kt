package foodies.domain.profile

import foodies.domain.exercise.ExerciseReturn
import foodies.domain.goal.sampleBody
import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileTest {
    @Test
    fun `AC-01-4 changing the mode keeps the rest`() {
        val profile = Profile(AppMode.DIET, sampleBody, ExerciseReturn.HALF, ThemeChoice.LIGHT)
        assertEquals(profile, profile.copy(mode = AppMode.MEALS).copy(mode = AppMode.DIET))
    }

    @Test
    fun `AC-48-1 starts dark and returning all the exercise`() {
        val profile = Profile(AppMode.DIET)
        assertEquals(ThemeChoice.DARK, profile.theme)
        assertEquals(ExerciseReturn.ALL, profile.exerciseReturn)
    }
}
