package foodies.app.menus

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.kcalInDiet
import foodies.app.common.personLabel
import foodies.app.navigation.MenuDestination
import foodies.app.navigation.MenuEditorDestination
import foodies.app.navigation.Navigator
import foodies.app.navigation.Tab
import foodies.app.navigation.TabTitle
import foodies.data.DataContainer
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesChip
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesTextField
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuOrigin
import foodies.presentation.menus.MenusState
import foodies.presentation.menus.MenusViewModel

@Composable
fun MenusRoute(container: DataContainer, navigator: Navigator) {
    val viewModel = viewModel {
        MenusViewModel(container.menus, container.diary, container.exercises, container.profile, container.goals)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    var isFiltering by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MenusHeader { navigator.open(MenuEditorDestination()) }
        FoodiesTextField(
            value = state.filter.query,
            onValueChange = { viewModel.change { copy(query = it) } },
            label = stringResource(R.string.search_menu),
        )
        OriginChips(state) { viewModel.change { copy(origin = it) } }
        FoodiesButton(
            text = filtersText(state.activeFilters),
            onClick = { isFiltering = true },
            modifier = Modifier.fillMaxWidth(),
            style = ButtonStyle.SECONDARY,
        )
        if (state.menus.isEmpty()) Note(stringResource(R.string.no_menus))
        LazyColumn(Modifier.weight(1f)) {
            items(state.menus, key = { it.id.value }) { menu ->
                MenuRow(menu) { navigator.open(MenuDestination(menu.id.value)) }
            }
        }
    }
    if (isFiltering) MenuFiltersSheet(state, viewModel) { isFiltering = false }
}

@Composable
private fun MenusHeader(onCreate: () -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        TabTitle(Tab.MENUS, Modifier)
        FoodiesButton(stringResource(R.string.create_menu), onCreate)
    }
}

@Composable
private fun OriginChips(state: MenusState, onChoose: (MenuOrigin) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
        MenuOrigin.entries.forEach { origin ->
            val name = stringResource(origin.personLabel)
            FoodiesChip(
                text = stringResource(R.string.name_and_count, name, state.counts[origin] ?: 0),
                selected = state.filter.origin == origin,
                onClick = { onChoose(origin) },
            )
        }
    }
}

@Composable
private fun filtersText(active: Int): String =
    if (active == 0) stringResource(R.string.filters) else stringResource(R.string.name_and_count, stringResource(R.string.filters), active)

@Composable
private fun MenuRow(menu: Menu, onClick: () -> Unit) {
    FoodiesListItem(
        title = menu.name,
        onClick = onClick,
        detail = menuDetail(menu),
        value = kcalInDiet(menu.nutrition),
    )
}
