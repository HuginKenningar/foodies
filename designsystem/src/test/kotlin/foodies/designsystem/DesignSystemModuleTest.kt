package foodies.designsystem

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DesignSystemModuleTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `compose renders on the development machine`() {
        compose.setContent { BasicText("sample") }
        compose.onNodeWithText("sample").assertIsDisplayed()
    }
}
