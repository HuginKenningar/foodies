package foodies.data.label

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.res.AssetManager
import foodies.domain.label.LabelReader
import foodies.domain.label.Photo
import foodies.domain.label.TextLine
import java.nio.FloatBuffer
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val LONGEST_SIDE = 1920
private const val SIDE_STEP = 32
private const val TEXT_HEIGHT = 48
private const val SHORTEST_TEXT = 320
private const val LONGEST_TEXT = 1920

class OnDeviceLabelReader(private val assets: AssetManager) : LabelReader {
    override suspend fun read(photo: Photo): List<TextLine> = withContext(Dispatchers.Default) {
        val found = open("label/find-text.onnx").use { find(photo, it) }
        open("label/read-text.onnx").use { session ->
            val letters = Letters(session.metadata.customMetadata.getValue("character"))
            found.boxes.map { box -> box.toLine(letters.decode(textIn(photo, found.tilt, box, session))) }
        }.filter { it.text.isNotBlank() }
    }

    private fun open(name: String): OrtSession =
        OrtEnvironment.getEnvironment().createSession(assets.open(name).use { it.readBytes() })
}

private fun find(photo: Photo, session: OrtSession): FoundText {
    val scale = minOf(1f, LONGEST_SIDE.toFloat() / maxOf(photo.width, photo.height))
    val pixels = Pixels(sideOf(photo.width * scale), sideOf(photo.height * scale))
    val stepX = photo.width.toFloat() / pixels.width
    val stepY = photo.height.toFloat() / pixels.height
    for (y in 0 until pixels.height) {
        for (x in 0 until pixels.width) pixels.copyFrom(photo, x, y, x * stepX, y * stepY)
    }
    val small = session.ask(pixels) { scores, _ -> findText(ScoreMap(pixels.width, pixels.height, scores)) }
    return FoundText(small.tilt, small.boxes.map { it.scaled(stepX, stepY) })
}

private fun sideOf(length: Float) = maxOf(SIDE_STEP, (length / SIDE_STEP).roundToInt() * SIDE_STEP)

private fun TextBox.scaled(x: Float, y: Float) = TextBox(left * x, top * y, right * x, bottom * y)

private fun textIn(photo: Photo, tilt: Tilt, box: TextBox, session: OrtSession): List<FloatArray> {
    val step = box.height / TEXT_HEIGHT
    val width = ceil(box.width / step).toInt().coerceAtMost(LONGEST_TEXT)
    val pixels = Pixels(maxOf(width, SHORTEST_TEXT), TEXT_HEIGHT)
    for (y in 0 until TEXT_HEIGHT) {
        for (x in 0 until width) {
            val along = box.left + x * step
            val across = box.top + y * step
            pixels.copyFrom(photo, x, y, tilt.x(along, across), tilt.y(along, across))
        }
    }
    return session.ask(pixels) { scores, shape ->
        val options = shape.last().toInt()
        List(shape[1].toInt()) { scores.copyOfRange(it * options, (it + 1) * options) }
    }
}

private fun TextBox.toLine(text: String) = TextLine(text, left, right, (top + bottom) / 2, height)

private fun <T> OrtSession.ask(pixels: Pixels, answer: (FloatArray, LongArray) -> T): T =
    OnnxTensor.createTensor(OrtEnvironment.getEnvironment(), pixels.values, pixels.shape).use { input ->
        run(mapOf(inputNames.first() to input)).use { result ->
            val output = result.first().value as OnnxTensor
            answer(output.floatBuffer.toArray(), output.info.shape)
        }
    }

private fun FloatBuffer.toArray() = FloatArray(remaining()).also(::get)
