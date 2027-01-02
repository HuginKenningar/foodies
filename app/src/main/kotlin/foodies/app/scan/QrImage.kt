package foodies.app.scan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.google.zxing.BarcodeFormat
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter

internal fun qrOf(text: String, size: Int = 0): BitMatrix =
    QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)

@Composable
fun QrImage(text: String, description: String, modifier: Modifier = Modifier) {
    val code = remember(text) { qrOf(text) }
    Canvas(modifier.fillMaxWidth().aspectRatio(1f).semantics { contentDescription = description }) {
        val cell = size.width / code.width
        drawRect(Color.White)
        repeat(code.height) { y ->
            repeat(code.width) { x ->
                if (code[x, y]) drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell + 1, cell + 1))
            }
        }
    }
}
