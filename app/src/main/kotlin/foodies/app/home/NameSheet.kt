package foodies.app.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.Note
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.presentation.home.SharingState
import foodies.presentation.home.SharingViewModel

@Composable
internal fun NameSheet(state: SharingState, viewModel: SharingViewModel) {
    if (!state.asksName) return
    FoodiesSheet(stringResource(R.string.who_are_you), stringResource(R.string.close), viewModel::postponeName, scrolls = true) {
        Note(stringResource(R.string.who_are_you_detail))
        state.members.forEach { member -> FoodiesListItem(member.name, { viewModel.identify(member) }) }
        if (state.peers.isEmpty()) Note(stringResource(R.string.waiting_names))
        FoodiesTextField(state.name, viewModel::changeName, stringResource(R.string.your_name))
        FoodiesButton(
            text = stringResource(R.string.save_name),
            onClick = viewModel::saveName,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.name.isNotBlank(),
        )
    }
}
