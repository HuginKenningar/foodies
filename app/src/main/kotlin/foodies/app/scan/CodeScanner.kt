package foodies.app.scan

import android.util.Size
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

private const val ZOOM = 2f
private val refocusEvery = 2.seconds
private val centre = FocusMeteringAction.Builder(SurfaceOrientedMeteringPointFactory(1f, 1f).createPoint(0.5f, 0.5f)).build()
private val sharpFrames = ResolutionSelector.Builder()
    .setResolutionStrategy(
        ResolutionStrategy(Size(1920, 1080), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER),
    )
    .build()

@Composable
fun CodeScanner(formats: List<BarcodeFormat>, onCode: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val controller = remember { LifecycleCameraController(context) }
    LaunchedEffect(controller) {
        while (true) {
            delay(refocusEvery)
            controller.cameraControl?.startFocusAndMetering(centre)
        }
    }
    DisposableEffect(controller) {
        val executor = Executors.newSingleThreadExecutor()
        val analyzer = CodeAnalyzer(formats) { code -> ContextCompat.getMainExecutor(context).execute { onCode(code) } }
        controller.imageAnalysisResolutionSelector = sharpFrames
        controller.setZoomRatio(ZOOM)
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
