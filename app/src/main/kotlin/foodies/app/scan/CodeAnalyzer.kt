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

    override fun analyze(image: ImageProxy) = image.use { read(it.toLuminance())?.let(onCode) ?: Unit }

    private fun read(source: LuminanceSource): String? = try {
        reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
    } catch (_: ReaderException) {
        null
    }
}

private fun ImageProxy.toLuminance(): LuminanceSource {
    val plane = planes.first()
    val bytes = ByteArray(plane.buffer.remaining()).also(plane.buffer::get)
    return PlanarYUVLuminanceSource(bytes, plane.rowStride, height, 0, 0, width, height, false)
}
