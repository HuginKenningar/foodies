package foodies.rules

import kotlin.test.Test
import kotlin.test.assertEquals

class PackageRulesTest {
    @Test
    fun `reports permissions that were not planned`() {
        val manifest = """
            <uses-permission android:name="android.permission.INTERNET" />
            <uses-permission android:name="foodies.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" />
            <uses-permission
                android:name="com.google.android.gms.permission.AD_ID" />
        """
        assertEquals(listOf("com.google.android.gms.permission.AD_ID"), unexpectedPermissions(manifest))
    }

    @Test
    fun `reports libraries that were not planned`() {
        val names = listOf("androidx.core:core:1", "project :data", "com.google.firebase:firebase-analytics:1")
        assertEquals(listOf("com.google.firebase:firebase-analytics:1"), unexpectedLibraries(names))
    }
}
