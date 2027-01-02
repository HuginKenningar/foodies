package foodies.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.Note
import foodies.app.common.ServingsStepper
import foodies.app.common.amountText
import foodies.app.menus.menuDetail
import foodies.app.navigation.MenuDestination
import foodies.app.navigation.Navigator
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesListItem
import foodies.domain.menu.MenuIngredient
import foodies.domain.pantry.CookableMenu
import foodies.presentation.home.CookableViewModel

@Composable
fun CookableRoute(container: DataContainer, navigator: Navigator) {
    val viewModel = viewModel { CookableViewModel(container.pantry, container.menus, container.household) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = SectionPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "servings") { ServingsStepper(state.servings, viewModel::changeServings) }
        item(key = "ready") { SectionTitle(R.string.ready_to_cook) }
        if (state.ready.isEmpty()) item(key = "none") { Note(stringResource(R.string.nothing_ready)) }
        menus(state.ready, navigator)
        if (state.almost.isNotEmpty()) item(key = "almost") { SectionTitle(R.string.almost_ready) }
        menus(state.almost, navigator)
    }
}

@Composable
private fun SectionTitle(title: Int) = Text(stringResource(title), style = MaterialTheme.typography.titleMedium)

private fun LazyListScope.menus(menus: List<CookableMenu>, navigator: Navigator) =
    items(menus, key = { it.menu.id.value }) { cookable ->
        FoodiesListItem(
            title = cookable.menu.name,
            onClick = { navigator.open(MenuDestination(cookable.menu.id.value)) },
            detail = if (cookable.isReady) menuDetail(cookable.menu) else missingText(cookable.missing),
        )
    }

@Composable
private fun missingText(missing: List<MenuIngredient>): String {
    val names = missing.map { "${it.food.name} (${amountText(it.amount, it.food.unit)})" }
    return stringResource(R.string.missing_ingredients, names.joinToString())
}
