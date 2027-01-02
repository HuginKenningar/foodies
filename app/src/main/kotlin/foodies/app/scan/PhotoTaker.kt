package foodies.app.scan

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Size
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import foodies.designsystem.component.FoodiesButton
import foodies.domain.label.Photo

@Composable
fun PhotoTaker(button: String, onPhoto: (Photo?) -> Unit) {
    val camera = rememberCamera {
        controller.setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        controller.imageCaptureResolutionSelector = resolutionNear(Size(2560, 1920))
    }
    CameraPreview(camera)
    FoodiesButton(
        text = button,
        onClick = { camera.controller.cameraInfo?.let { camera.controller.takePicture(camera.executor, PhotoCallback(onPhoto)) } },
        modifier = Modifier.fillMaxWidth(),
    )
}

internal class PhotoCallback(private val onPhoto: (Photo?) -> Unit) : ImageCapture.OnImageCapturedCallback() {
    override fun onCaptureSuccess(image: ImageProxy) =
        onPhoto(image.use { photoOf(it.toBitmap(), it.imageInfo.rotationDegrees) })

    override fun onError(exception: ImageCaptureException) = onPhoto(null)
}

internal fun photoOf(taken: Bitmap, rotationDegrees: Int): Photo {
    val turn = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
    val upright = Bitmap.createBitmap(taken, 0, 0, taken.width, taken.height, turn, true)
    val pixels = IntArray(upright.width * upright.height)
    upright.getPixels(pixels, 0, upright.width, 0, 0, upright.width, upright.height)
    return Photo(upright.width, upright.height, pixels)
}
