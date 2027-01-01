package foodies.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppModuleTest {
    @Test
    fun `resources are available to unit tests`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Foodies", context.getString(R.string.app_name))
    }
}
