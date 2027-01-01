package foodies.data

import androidx.test.core.app.ApplicationProvider
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DataContainerTest {
    @Test
    fun `offers the catalog and an empty diary after loading`() = runTest {
        val container = DataContainer(ApplicationProvider.getApplicationContext())
        container.loadCatalog()
        assertTrue(container.foods.foods.first().size > 300)
        assertTrue(container.menus.menus.first().size > 200)
        assertTrue(container.diary.recentFoods(limit = 20).first().isEmpty())
    }
}
