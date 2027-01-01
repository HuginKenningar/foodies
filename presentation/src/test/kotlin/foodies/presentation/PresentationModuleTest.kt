package foodies.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.isActive

class PresentationModuleTest {
    @Test
    fun `view models run without Android`() {
        val viewModel = object : ViewModel() {}
        assertTrue(viewModel.viewModelScope.isActive)
    }
}
