package foodies.app

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PrivacyTest {
    @Test
    fun `AC-43-2 asks only for the planned permissions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val system = info.requestedPermissions.orEmpty().filter { it.startsWith("android.") }
        assertEquals(setOf("INTERNET", "ACCESS_LOCAL_NETWORK", "CAMERA"), system.map { it.substringAfterLast('.') }.toSet())
    }
}
