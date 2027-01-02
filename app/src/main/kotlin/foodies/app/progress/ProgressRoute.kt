package foodies.app.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.common.ScreenColumn
import foodies.app.navigation.Tab
import foodies.app.navigation.TabTitle
import foodies.data.DataContainer
import foodies.presentation.progress.ProgressViewModel

@Composable
fun ProgressRoute(container: DataContainer) {
    val viewModel = viewModel {
        ProgressViewModel(container.diary, container.exercises, container.weights, container.profile, container.goals)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    ScreenColumn {
        TabTitle(Tab.PROGRESS, Modifier)
        WeightChartCard(state, viewModel::choosePeriod)
        AveragesCard(state)
        if (state.hasGoal) AdjustmentCard(state, viewModel::acceptAdjustment)
    }
}
