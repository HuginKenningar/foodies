package foodies.app.menus

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.LocalShowsNutrition
import foodies.app.common.MultiChipGroup
import foodies.app.common.Note
import foodies.app.common.kcalText
import foodies.app.common.label
import foodies.app.common.personLabel
import foodies.app.common.tagsInDiet
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesChip
import foodies.designsystem.component.FoodiesSheet
import foodies.domain.diary.MealSlot
import foodies.domain.menu.DietChoice
import foodies.domain.menu.MenuTag
import foodies.presentation.menus.MenusState
import foodies.presentation.menus.MenusViewModel

private val minuteLabels = mapOf(10 to R.string.minutes_10, 20 to R.string.minutes_20, 40 to R.string.minutes_40)
private val kcalLabels = mapOf(300 to R.string.kcal_300, 450 to R.string.kcal_450, 600 to R.string.kcal_600)

@Composable
fun MenuFiltersSheet(state: MenusState, viewModel: MenusViewModel, onClose: () -> Unit) {
    val filter = state.filter
    FoodiesSheet(stringResource(R.string.filters), stringResource(R.string.close), onClose, scrolls = true) {
        FilterGroup(MealSlot.entries - MealSlot.OTHER, filter.slot, MealSlot::label, R.string.filter_slot) {
            viewModel.change { copy(slot = it) }
        }
        FilterGroup(DietChoice.entries, filter.diet, DietChoice::personLabel, R.string.filter_diet) {
            viewModel.change { copy(diet = it) }
        }
        MultiChipGroup(
            options = tagsInDiet(MenuTag.entries.toSet()).toList(),
            selected = filter.tags,
            labelOf = MenuTag::personLabel,
            onSelect = viewModel::toggle,
            title = stringResource(R.string.filter_tags),
        )
        FilterGroup(minuteLabels.keys.toList(), filter.maxMinutes, minuteLabels::getValue, R.string.filter_minutes) {
            viewModel.change { copy(maxMinutes = it) }
        }
        if (LocalShowsNutrition.current) KcalFilters(state, viewModel)
        Note(stringResource(R.string.allergy_notice))
        Note(stringResource(R.string.fodmap_notice))
        FoodiesButton(stringResource(R.string.show_menus, state.menus.size), onClose, Modifier.fillMaxWidth())
        FoodiesButton(
            text = stringResource(R.string.clear_filters),
            onClick = viewModel::clearFilters,
            modifier = Modifier.fillMaxWidth(),
            style = ButtonStyle.SECONDARY,
            enabled = state.activeFilters > 0,
        )
    }
}

@Composable
private fun KcalFilters(state: MenusState, viewModel: MenusViewModel) {
    FilterGroup(kcalLabels.keys.toList(), state.filter.maxKcal, kcalLabels::getValue, R.string.filter_kcal) {
        viewModel.change { copy(maxKcal = it) }
    }
    state.remainingKcal?.let { remaining ->
        FoodiesChip(
            text = stringResource(R.string.fits_today, kcalText(remaining.coerceAtLeast(0))),
            selected = state.onlyFitting,
            onClick = { viewModel.showOnlyFitting(!state.onlyFitting) },
        )
    }
}

@Composable
private fun <T> FilterGroup(options: List<T>, selected: T?, labelOf: (T) -> Int, title: Int, onChange: (T?) -> Unit) {
    ChipGroup(
        options = options,
        selected = selected,
        labelOf = labelOf,
        onSelect = { onChange(if (it == selected) null else it) },
        title = stringResource(title),
    )
}
