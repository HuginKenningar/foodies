package foodies.app.scan

import android.graphics.Bitmap
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageInfo
import androidx.camera.core.ImageProxy
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import foodies.domain.label.Photo
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PhotoTakerTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val photos = mutableListOf<Photo?>()

    private inline fun <reified T> fake(vararg answers: Pair<String, Any>): T {
        val known = answers.toMap()
        return Proxy.newProxyInstance(javaClass.classLoader, arrayOf(T::class.java)) { _, method, _ -> known[method.name] } as T
    }

    @Test
    fun `AC-62-1 turns the photo upright`() {
        val bitmap = Bitmap.createBitmap(3, 2, Bitmap.Config.ARGB_8888).apply { setPixel(0, 0, Color.RED) }
        val info = fake<ImageInfo>("getRotationDegrees" to 90)
        PhotoCallback(photos::add).onCaptureSuccess(fake<ImageProxy>("toBitmap" to bitmap, "getImageInfo" to info))
        val photo = assertNotNull(photos.single())
        assertEquals(listOf(2, 3), listOf(photo.width, photo.height))
        assertEquals(1, photo.pixels.indexOf(Color.RED))
    }

    @Test
    fun `AC-62-4 tells that the photo failed`() {
        PhotoCallback(photos::add).onError(ImageCaptureException(ImageCapture.ERROR_CAMERA_CLOSED, "closed", null))
        assertEquals(listOf<Photo?>(null), photos)
    }

    @Test
    fun `waits for the camera`() {
        compose.setContent { PhotoTaker("Foto", photos::add) }
        compose.onNodeWithText("Foto").performClick()
        compose.runOnUiThread { compose.activity.finish() }
        assertEquals(emptyList(), photos)
    }
}
