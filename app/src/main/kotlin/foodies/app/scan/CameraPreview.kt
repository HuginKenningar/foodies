package foodies.app.scan

import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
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
import androidx.lifecycle.compose.LocalLifecycleOwner
import foodies.designsystem.theme.CardShape
import java.util.concurrent.Executors
import java.util.concurrent.ExecutorService
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

private val refocusEvery = 2.seconds
private val centre = FocusMeteringAction.Builder(SurfaceOrientedMeteringPointFactory(1f, 1f).createPoint(0.5f, 0.5f)).build()

class Camera(val controller: LifecycleCameraController, val executor: ExecutorService)

@Composable
fun rememberCamera(setUp: Camera.() -> Unit): Camera {
    val context = LocalContext.current
    return remember { Camera(LifecycleCameraController(context), Executors.newSingleThreadExecutor()).apply(setUp) }
}

@Composable
fun CameraPreview(camera: Camera, modifier: Modifier = Modifier) {
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(camera) {
        while (true) {
            delay(refocusEvery)
            camera.controller.cameraControl?.startFocusAndMetering(centre)
        }
    }
    DisposableEffect(camera) {
        camera.controller.bindToLifecycle(owner)
        onDispose {
            camera.controller.unbind()
            camera.executor.shutdown()
        }
    }
    AndroidView(
        factory = { PreviewView(it).apply { controller = camera.controller } },
        modifier = modifier.fillMaxWidth().height(320.dp).clip(CardShape),
    )
}
