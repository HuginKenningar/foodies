package foodies.domain.label

import kotlin.test.Test
import kotlin.test.assertEquals

class PhotoTest {
    @Test
    fun `AC-62-1 keeps the size and the pixels`() {
        val photo = Photo(2, 1, intArrayOf(7, 8))
        assertEquals(listOf(2, 1, 7, 8), listOf(photo.width, photo.height) + photo.pixels.toList())
    }
}
