package foodies.app.scan

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer

class CodeAnalyzer(formats: List<BarcodeFormat>, private val onCode: (String) -> Unit) : ImageAnalysis.Analyzer {
    private val reader = MultiFormatReader().apply {
        setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to formats, DecodeHintType.TRY_HARDER to true))
    }

    override fun analyze(image: ImageProxy) = image.use {
        val frame = Frame(it)
        val code = read(frame.toLuminance()) ?: read(frame.turned().toLuminance())
        if (code != null) onCode(code)
    }

    private fun read(source: LuminanceSource): String? = try {
        reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
    } catch (_: ReaderException) {
        null
    }
}

private class Frame(private val bytes: ByteArray, private val stride: Int, private val width: Int, private val height: Int) {
    constructor(image: ImageProxy) : this(image.planes.first().toBytes(), image.planes.first().rowStride, image.width, image.height)

    fun turned(): Frame {
        val turned = ByteArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) turned[x * height + height - 1 - y] = bytes[y * stride + x]
        }
        return Frame(turned, stride = height, width = height, height = width)
    }

    fun toLuminance(): LuminanceSource = PlanarYUVLuminanceSource(bytes, stride, height, 0, 0, width, height, false)
}

private fun ImageProxy.PlaneProxy.toBytes() = ByteArray(buffer.remaining()).also(buffer::get)
