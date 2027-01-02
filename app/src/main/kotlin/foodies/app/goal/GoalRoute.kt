package foodies.app.goal

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.ScreenColumn
import foodies.app.navigation.BodyDestination
import foodies.app.navigation.Navigator
import foodies.app.navigation.Tab
import foodies.data.DataContainer
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.ScreenHeader
import foodies.domain.goal.PlanResult
import foodies.presentation.goal.GoalState
import foodies.presentation.goal.GoalStep
import foodies.presentation.goal.GoalViewModel

@Composable
fun GoalRoute(container: DataContainer, navigator: Navigator) {
    val viewModel = viewModel { GoalViewModel(container.profile, container.weights, container.goals) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.reloadIfMissing() }
    LaunchedEffect(state.step) { if (state.step == GoalStep.DONE) navigator.select(Tab.TODAY) }
    ScreenColumn {
        ScreenHeader(stringResource(R.string.goal), stringResource(R.string.back), navigator::back)
        when (state.step) {
            GoalStep.NEEDS_BODY -> Missing(R.string.goal_needs_body, R.string.body_data) {
                navigator.open(BodyDestination)
            }
            GoalStep.NEEDS_WEIGHT -> Missing(R.string.goal_needs_weight, R.string.tab_today) {
                navigator.select(Tab.TODAY)
            }
            GoalStep.NOT_ALLOWED -> Note(stringResource(R.string.rejection_not_allowed))
            GoalStep.EDITING -> GoalForm(state, viewModel)
            else -> Unit
        }
    }
    if (state.asksNotice) NoticeSheet(viewModel)
}

@Composable
private fun Missing(message: Int, action: Int, onClick: () -> Unit) {
    Note(stringResource(message))
    FoodiesButton(stringResource(action), onClick, Modifier.fillMaxWidth())
}

@Composable
private fun GoalForm(state: GoalState, viewModel: GoalViewModel) {
    GoalInputs(state, viewModel)
    val result = state.result
    if (result is PlanResult.Rejected) RejectionNote(result.reason)
    if (result is PlanResult.Unsafe) UnsafeCard(result, viewModel::choose)
    state.plan?.let { plan ->
        PlanCard(plan, state.today)
        MacrosCard(state, viewModel)
        FoodiesButton(
            text = stringResource(R.string.save_goal),
            onClick = viewModel::save,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.goal != null,
        )
    }
}

@Composable
private fun NoticeSheet(viewModel: GoalViewModel) {
    FoodiesSheet(stringResource(R.string.notice), stringResource(R.string.close), viewModel::dismissNotice) {
        Note(stringResource(R.string.notice_detail))
        FoodiesButton(stringResource(R.string.accept_and_save), viewModel::acceptNotice, Modifier.fillMaxWidth())
        FoodiesButton(
            text = stringResource(R.string.cancel),
            onClick = viewModel::dismissNotice,
            modifier = Modifier.fillMaxWidth(),
            style = ButtonStyle.SECONDARY,
        )
    }
}
