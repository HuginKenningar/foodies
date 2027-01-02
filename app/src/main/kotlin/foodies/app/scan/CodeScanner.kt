package foodies.app.scan

import android.util.Size
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat

private const val ZOOM = 2f

internal fun resolutionNear(size: Size): ResolutionSelector = ResolutionSelector.Builder()
    .setResolutionStrategy(ResolutionStrategy(size, ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
    .build()

@Composable
fun CodeScanner(formats: List<BarcodeFormat>, onCode: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val camera = rememberCamera {
        val analyzer = CodeAnalyzer(formats) { code -> ContextCompat.getMainExecutor(context).execute { onCode(code) } }
        controller.imageAnalysisResolutionSelector = resolutionNear(Size(1920, 1080))
        controller.setZoomRatio(ZOOM)
        controller.setImageAnalysisAnalyzer(executor, analyzer)
    }
    CameraPreview(camera, modifier)
}
