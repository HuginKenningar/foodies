package foodies.app.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.ErrorNote
import foodies.app.common.Note
import foodies.app.scan.CameraAccess
import foodies.app.scan.CameraTexts
import foodies.designsystem.component.FoodiesSheet
import foodies.domain.label.Photo
import foodies.presentation.home.TableStep
import foodies.presentation.home.TableViewModel

@Composable
internal fun TableSheet(
    step: TableStep,
    viewModel: TableViewModel,
    camera: @Composable (String, (Photo?) -> Unit) -> Unit,
) {
    FoodiesSheet(stringResource(R.string.read_table), stringResource(R.string.close), viewModel::close, scrolls = true) {
        if (step is TableStep.Aiming) {
            if (step.hasFailed) ErrorNote(stringResource(R.string.table_not_found))
            Note(stringResource(R.string.table_hint))
            CameraAccess(CameraTexts(stringResource(R.string.use_camera), stringResource(R.string.camera_denied_table))) {
                camera(stringResource(R.string.take_table_photo), viewModel::read)
            }
            Note(stringResource(R.string.table_privacy))
        } else {
            Note(stringResource(R.string.reading_table))
        }
    }
}
