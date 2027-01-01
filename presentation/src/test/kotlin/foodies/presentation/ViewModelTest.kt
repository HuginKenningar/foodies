package foodies.presentation

import kotlin.test.AfterTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
abstract class ViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    init {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    protected fun observing(state: StateFlow<*>, block: suspend TestScope.() -> Unit) = runTest(dispatcher) {
        backgroundScope.launch { state.collect {} }
        block()
    }
}
