package foodies.app.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.common.LocalShowsNutrition
import foodies.app.profile.FoodForm
import foodies.domain.food.Food
import foodies.domain.food.FoodDraft
import foodies.domain.food.FoodRepository
import foodies.presentation.home.ScanStep
import foodies.presentation.profile.FoodEditorViewModel

@Composable
internal fun ProductFoodForm(step: ScanStep.Choosing, foods: FoodRepository, onCreate: (Food) -> Unit) {
    val skipsNutrition = !LocalShowsNutrition.current
    val editor = viewModel(key = step.barcode.digits) {
        FoodEditorViewModel(foods, null, step.label?.toDraft() ?: FoodDraft(), skipsNutrition)
    }
    val state by editor.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { state.saved?.let(onCreate) }
    FoodForm(state, editor)
}
