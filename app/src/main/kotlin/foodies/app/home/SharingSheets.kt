package foodies.app.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.google.zxing.BarcodeFormat
import foodies.app.R
import foodies.app.common.ConfirmSheet
import foodies.app.common.Note
import foodies.app.scan.CameraReader
import foodies.app.scan.CameraTexts
import foodies.app.scan.QrImage
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.presentation.home.JoinForm
import foodies.presentation.home.SharingViewModel

@Composable
internal fun SharingSheet(step: SharingStep, code: String, viewModel: SharingViewModel, onClose: () -> Unit) {
    if (step == SharingStep.SHOW_CODE) CodeSheet(code, onClose)
    if (step == SharingStep.CHANGE_CODE) {
        ConfirmSheet(
            title = stringResource(R.string.change_family_code),
            consequence = stringResource(R.string.change_family_code_detail),
            action = stringResource(R.string.confirm),
            onDismiss = onClose,
            onConfirm = viewModel::create,
        )
    }
    if (step == SharingStep.LEAVE) {
        ConfirmSheet(
            title = stringResource(R.string.leave_family),
            consequence = stringResource(R.string.leave_family_detail),
            action = stringResource(R.string.confirm),
            onDismiss = onClose,
            onConfirm = viewModel::leave,
        )
    }
}

@Composable
private fun CodeSheet(code: String, onClose: () -> Unit) {
    FoodiesSheet(stringResource(R.string.family_code), stringResource(R.string.close), onClose, scrolls = true) {
        QrImage(code, stringResource(R.string.qr_description))
        SelectionContainer { Text(code, style = MaterialTheme.typography.titleMedium) }
        Note(stringResource(R.string.family_code_detail))
    }
}

@Composable
internal fun JoinSheet(form: JoinForm, viewModel: SharingViewModel) {
    FoodiesSheet(
        title = stringResource(R.string.join_family),
        closeLabel = stringResource(R.string.close),
        onDismiss = viewModel::stopJoining,
        scrolls = true,
    ) {
        CameraReader(
            formats = listOf(BarcodeFormat.QR_CODE),
            texts = CameraTexts(stringResource(R.string.read_qr), stringResource(R.string.camera_denied)),
            onCode = viewModel::changeCode,
        )
        FoodiesTextField(
            value = form.text,
            onValueChange = viewModel::changeCode,
            label = stringResource(R.string.family_code),
            error = if (form.isWrong) stringResource(R.string.wrong_code) else null,
        )
        FoodiesButton(stringResource(R.string.join), viewModel::join, Modifier.fillMaxWidth())
    }
}
