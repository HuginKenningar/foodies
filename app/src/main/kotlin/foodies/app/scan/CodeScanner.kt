package foodies.app.scan

import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import foodies.designsystem.theme.CardShape
import java.util.concurrent.Executors

@Composable
fun CodeScanner(formats: List<BarcodeFormat>, onCode: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val controller = remember { LifecycleCameraController(context) }
    DisposableEffect(controller) {
        val executor = Executors.newSingleThreadExecutor()
        val analyzer = CodeAnalyzer(formats) { code -> ContextCompat.getMainExecutor(context).execute { onCode(code) } }
        controller.setImageAnalysisAnalyzer(executor, analyzer)
        controller.bindToLifecycle(owner)
        onDispose {
            controller.unbind()
            executor.shutdown()
        }
    }
    AndroidView(
        factory = { PreviewView(it).apply { this.controller = controller } },
        modifier = modifier.fillMaxWidth().height(320.dp).clip(CardShape),
    )
}
