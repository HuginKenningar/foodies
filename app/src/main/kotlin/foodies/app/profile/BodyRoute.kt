package foodies.app.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.ScreenColumn
import foodies.app.common.kcalText
import foodies.data.DataContainer
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.ScreenHeader
import foodies.domain.goal.Goal
import foodies.presentation.profile.BodyViewModel

@Composable
fun BodyRoute(container: DataContainer, onBack: () -> Unit, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = viewModel { BodyViewModel(container.profile, container.weights, container.goals) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isDone) { if (state.isDone) onDone() }
    ScreenColumn(modifier) {
        ScreenHeader(stringResource(R.string.body_data), stringResource(R.string.back), onBack)
        if (!state.isLoading) {
            BodyForm(state, viewModel)
            FoodiesButton(stringResource(R.string.save), viewModel::save, Modifier.fillMaxWidth())
        }
    }
    state.proposal?.let { ProposalSheet(it, viewModel) }
}

@Composable
private fun ProposalSheet(proposal: Goal, viewModel: BodyViewModel) {
    FoodiesSheet(stringResource(R.string.new_goal), stringResource(R.string.close), viewModel::finish) {
        Note(stringResource(R.string.new_goal_detail, kcalText(proposal.kcal)))
        FoodiesButton(stringResource(R.string.use_new_goal), viewModel::acceptProposal, Modifier.fillMaxWidth())
        FoodiesButton(
            text = stringResource(R.string.keep_goal),
            onClick = viewModel::finish,
            modifier = Modifier.fillMaxWidth(),
            style = ButtonStyle.SECONDARY,
        )
    }
}
