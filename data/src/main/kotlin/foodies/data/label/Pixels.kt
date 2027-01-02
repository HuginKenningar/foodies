package foodies.data.label

import foodies.domain.label.Photo
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

private const val CHANNELS = 3
private const val BITS = 8
private const val HIGHEST = 255
private const val MIDDLE = 127.5f

internal class Pixels(val width: Int, val height: Int) {
    val values: FloatBuffer = ByteBuffer.allocateDirect(CHANNELS * width * height * Float.SIZE_BYTES)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()

    val shape get() = longArrayOf(1, CHANNELS.toLong(), height.toLong(), width.toLong())

    fun copyFrom(photo: Photo, x: Int, y: Int, fromX: Float, fromY: Float) {
        val left = fromX.toInt().coerceIn(0, photo.width - 1)
        val top = fromY.toInt().coerceIn(0, photo.height - 1)
        val right = (left + 1).coerceAtMost(photo.width - 1)
        val bottom = (top + 1).coerceAtMost(photo.height - 1)
        val shareX = (fromX - left).coerceIn(0f, 1f)
        val shareY = (fromY - top).coerceIn(0f, 1f)
        for (channel in 0 until CHANNELS) {
            fun at(column: Int, row: Int) = photo.pixels[row * photo.width + column] shr (BITS * channel) and HIGHEST
            val above = at(left, top) * (1 - shareX) + at(right, top) * shareX
            val below = at(left, bottom) * (1 - shareX) + at(right, bottom) * shareX
            val value = above * (1 - shareY) + below * shareY
            values.put((channel * height + y) * width + x, value / MIDDLE - 1)
        }
    }
}
