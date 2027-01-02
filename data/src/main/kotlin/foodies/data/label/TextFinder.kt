package foodies.data.label

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val MIN_SCORE = 0.3f
private const val MIN_AVERAGE = 0.5f
private const val MIN_PIXELS = 12
private const val GROWTH = 0.8f
private const val LONG_SHAPE = 4

internal class ScoreMap(val width: Int, val height: Int, val scores: FloatArray)

internal class Tilt(angle: Float) {
    private val cosine = cos(angle)
    private val sine = sin(angle)

    fun along(x: Float, y: Float) = x * cosine + y * sine

    fun across(x: Float, y: Float) = y * cosine - x * sine

    fun x(along: Float, across: Float) = along * cosine - across * sine

    fun y(along: Float, across: Float) = along * sine + across * cosine
}

internal data class TextBox(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top

    fun grown(): TextBox {
        val margin = GROWTH * width * height / (width + height)
        return TextBox(left - margin, top - margin, right + margin, bottom + margin)
    }
}

internal class FoundText(val tilt: Tilt, val boxes: List<TextBox>)

internal fun findText(map: ScoreMap): FoundText {
    val shapes = shapesOf(map).filter { it.size >= MIN_PIXELS && it.averageOf(map) >= MIN_AVERAGE }
    val tilt = tiltOf(shapes, map.width)
    return FoundText(tilt, shapes.map { boxOf(it, map.width, tilt).grown() })
}

private fun List<Int>.averageOf(map: ScoreMap) = sumOf { map.scores[it].toDouble() } / size

private fun shapesOf(map: ScoreMap): List<List<Int>> {
    val pending = BooleanArray(map.scores.size) { map.scores[it] > MIN_SCORE }
    return pending.indices.mapNotNull { start -> if (pending[start]) shapeFrom(start, pending, map.width) else null }
}

private fun shapeFrom(start: Int, pending: BooleanArray, width: Int): List<Int> {
    val shape = mutableListOf(start)
    pending[start] = false
    var next = 0
    while (next < shape.size) {
        val point = shape[next++]
        val column = point % width
        val neighbours = listOf(point - 1 to (column > 0), point + 1 to (column < width - 1), point - width to true, point + width to true)
        for ((neighbour, isNear) in neighbours) {
            if (isNear && neighbour in pending.indices && pending[neighbour]) {
                pending[neighbour] = false
                shape += neighbour
            }
        }
    }
    return shape
}

private class Spread(val x: Double, val y: Double, val shared: Double)

private fun spreadOf(shape: List<Int>, width: Int): Spread {
    val middleX = shape.sumOf { it % width }.toDouble() / shape.size
    val middleY = shape.sumOf { it / width }.toDouble() / shape.size
    return Spread(
        x = shape.sumOf { (it % width - middleX) * (it % width - middleX) },
        y = shape.sumOf { (it / width - middleY) * (it / width - middleY) },
        shared = shape.sumOf { (it % width - middleX) * (it / width - middleY) },
    )
}

private fun tiltOf(shapes: List<List<Int>>, width: Int): Tilt {
    val long = shapes.map { spreadOf(it, width) }.filter { it.x > LONG_SHAPE * it.y }
    return Tilt((atan2(2 * long.sumOf { it.shared }, long.sumOf { it.x - it.y }) / 2).toFloat())
}

private fun boxOf(shape: List<Int>, width: Int, tilt: Tilt): TextBox {
    val along = shape.map { tilt.along((it % width).toFloat(), (it / width).toFloat()) }
    val across = shape.map { tilt.across((it % width).toFloat(), (it / width).toFloat()) }
    return TextBox(along.min(), across.min(), along.max() + 1, across.max() + 1)
}
