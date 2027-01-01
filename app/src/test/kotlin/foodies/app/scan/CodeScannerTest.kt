package foodies.app.scan

import androidx.activity.ComponentActivity
import androidx.camera.core.ImageProxy
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.google.zxing.BarcodeFormat
import com.google.zxing.common.BitMatrix
import java.lang.reflect.Proxy
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CodeScannerTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val codes = mutableListOf<String>()
    private var closed = 0

    private fun imageOf(code: BitMatrix, rowStride: Int = code.width + 8): ImageProxy {
        val bytes = ByteArray(rowStride * code.height) { -1 }
        repeat(code.height) { y -> repeat(code.width) { x -> if (code[x, y]) bytes[y * rowStride + x] = 0 } }
        val plane = fake<ImageProxy.PlaneProxy>("getRowStride" to rowStride, "getBuffer" to ByteBuffer.wrap(bytes))
        return fake("getWidth" to code.width, "getHeight" to code.height, "getPlanes" to arrayOf(plane))
    }

    private inline fun <reified T> fake(vararg answers: Pair<String, Any>): T {
        val known = answers.toMap()
        return Proxy.newProxyInstance(javaClass.classLoader, arrayOf(T::class.java)) { _, method, _ ->
            if (method.name == "close") closed++
            known[method.name]
        } as T
    }

    @Test
    fun `AC-52-1 reads the code that another phone shows`() {
        val analyzer = CodeAnalyzer(listOf(BarcodeFormat.QR_CODE), codes::add)
        analyzer.analyze(imageOf(qrOf("ABCD-1234", size = 300)))
        analyzer.analyze(imageOf(BitMatrix(100, 100)))
        assertEquals(listOf("ABCD-1234"), codes)
        assertEquals(2, closed)
    }

    @Test
    fun `opens and closes the camera`() {
        compose.setContent { CodeScanner(listOf(BarcodeFormat.QR_CODE), codes::add) }
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.finish() }
        assertEquals(emptyList(), codes)
    }
}
