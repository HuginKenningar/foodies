package foodies.domain.label

class Photo(val width: Int, val height: Int, val pixels: IntArray)

data class TextLine(val text: String, val left: Float, val right: Float, val middle: Float, val height: Float)

interface LabelReader {
    suspend fun read(photo: Photo): List<TextLine>
}
