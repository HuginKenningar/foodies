package foodies.presentation.session

import foodies.domain.profile.AppMode
import foodies.domain.profile.Profile
import foodies.presentation.FakeProfileRepository
import foodies.presentation.ViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SessionViewModelTest : ViewModelTest() {
    private val profiles = FakeProfileRepository(initial = null)
    private val viewModel = SessionViewModel(profiles)

    @Test
    fun `AC-01-2 only meals does not ask for body data`() {
        assertTrue(viewModel.state.value.isLoading)
        observing(viewModel.state) {
            assertEquals(Session(isLoading = false, profile = null), viewModel.state.value)
            viewModel.useOnlyForMeals()
            assertEquals(Profile(AppMode.MEALS, body = null), viewModel.state.value.profile)
        }
    }
}
