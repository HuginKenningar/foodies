package foodies.app.profile

import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.ConfirmSheet
import foodies.app.common.DeleteButton
import foodies.app.common.Note
import foodies.app.common.longDateText
import foodies.data.DataContainer
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.presentation.profile.BackupMessage
import foodies.presentation.profile.BackupState
import foodies.presentation.profile.BackupViewModel
import java.io.FileNotFoundException

private const val FILE_TYPE = "application/octet-stream"

private enum class BackupStep { NONE, SAVE, RESTORE }

private val messages = mapOf(
    BackupMessage.SAVED to R.string.backup_saved,
    BackupMessage.NOT_SAVED to R.string.backup_not_saved,
    BackupMessage.RESTORED to R.string.backup_restored,
    BackupMessage.DAMAGED to R.string.backup_damaged,
    BackupMessage.NEWER to R.string.backup_newer,
)

@Composable
fun BackupCard(container: DataContainer) {
    val viewModel = viewModel { BackupViewModel(container.backup) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    var step by rememberSaveable { mutableStateOf(BackupStep.NONE) }
    FoodiesCard {
        Text(stringResource(R.string.backup), style = MaterialTheme.typography.titleMedium)
        Note(state.lastBackup?.let { stringResource(R.string.last_backup, longDateText(it)) } ?: stringResource(R.string.no_backup))
        FoodiesButton(stringResource(R.string.save_backup), { step = BackupStep.SAVE }, Modifier.fillMaxWidth())
        FoodiesButton(
            text = stringResource(R.string.restore_backup),
            onClick = { step = BackupStep.RESTORE },
            modifier = Modifier.fillMaxWidth(),
            style = ButtonStyle.SECONDARY,
        )
        BackupResult(state)
        DeleteButton(
            label = stringResource(R.string.delete_all),
            name = stringResource(R.string.all_your_data),
            consequence = stringResource(R.string.delete_all_detail),
            onDelete = viewModel::deleteAll,
        )
    }
    BackupSteps(step, viewModel) { step = BackupStep.NONE }
}

@Composable
private fun BackupSteps(step: BackupStep, viewModel: BackupViewModel, onClose: () -> Unit) {
    val files = LocalContext.current.contentResolver
    val save = rememberLauncherForActivityResult(CreateDocument(FILE_TYPE)) { uri ->
        if (uri != null) viewModel.export { files.openForWriting(uri) }
    }
    val restore = rememberRestoreLauncher(viewModel)
    if (step == BackupStep.SAVE) {
        ConfirmSheet(
            title = stringResource(R.string.save_backup),
            consequence = stringResource(R.string.save_backup_detail),
            onDismiss = onClose,
            onConfirm = { save.launch(viewModel.fileName) },
            action = stringResource(R.string.choose_place),
        )
    }
    if (step == BackupStep.RESTORE) {
        ConfirmSheet(
            title = stringResource(R.string.restore_backup),
            consequence = stringResource(R.string.restore_backup_detail),
            onDismiss = onClose,
            onConfirm = { restore.launch(arrayOf("*/*")) },
            action = stringResource(R.string.choose_file),
        )
    }
}

@Composable
fun rememberRestoreLauncher(viewModel: BackupViewModel): ManagedActivityResultLauncher<Array<String>, Uri?> {
    val files = LocalContext.current.contentResolver
    return rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) viewModel.restore { files.openInputStream(uri) ?: throw FileNotFoundException() }
    }
}

@Composable
fun BackupResult(state: BackupState) {
    if (state.isWorking) Note(stringResource(R.string.backup_working))
    state.message?.let { Note(stringResource(messages.getValue(it))) }
}

private fun ContentResolver.openForWriting(uri: Uri) = openOutputStream(uri, "wt") ?: throw FileNotFoundException()
