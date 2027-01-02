package foodies.app.scan

import android.Manifest
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.google.zxing.BarcodeFormat
import foodies.app.common.Note
import foodies.app.common.rememberPermission
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton

data class CameraTexts(val ask: String, val denied: String)

@Composable
fun CameraReader(formats: List<BarcodeFormat>, texts: CameraTexts, onCode: (String) -> Unit) =
    CameraAccess(texts) { CodeScanner(formats, onCode) }

@Composable
fun CameraAccess(texts: CameraTexts, content: @Composable () -> Unit) {
    val camera = rememberPermission(Manifest.permission.CAMERA)
    if (camera.isGranted) {
        content()
    } else {
        FoodiesButton(texts.ask, camera.request, Modifier.fillMaxWidth(), ButtonStyle.SECONDARY)
    }
    if (camera.isDenied) Note(texts.denied)
}
