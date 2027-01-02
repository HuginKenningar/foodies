package foodies.app.menus

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.DeleteButton
import foodies.app.common.Note
import foodies.app.common.ScreenColumn
import foodies.app.diary.AddFoodSheet
import foodies.app.navigation.FoodEditorDestination
import foodies.app.navigation.MenuDestination
import foodies.app.navigation.MenuEditorDestination
import foodies.app.navigation.Navigator
import foodies.data.DataContainer
import foodies.designsystem.component.ButtonStyle
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.ScreenHeader
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuTag
import foodies.presentation.diary.AddFoodViewModel
import foodies.presentation.menus.MenuDetailState
import foodies.presentation.menus.MenuDetailViewModel
import java.time.LocalDate

@Composable
fun MenuDetailRoute(destination: MenuDestination, container: DataContainer, navigator: Navigator) {
    val viewModel = viewModel { MenuDetailViewModel(container.menus, container.profile, MenuId(destination.id)) }
    val addFood = viewModel { AddFoodViewModel(container.foods, container.menus, container.diary) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val addState by addFood.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isDeleted) { if (state.isDeleted) navigator.back() }
    ScreenColumn {
        ScreenHeader(state.menu?.name.orEmpty(), stringResource(R.string.back), navigator::back)
        MenuDetail(state, viewModel) { menu -> addFood.openWith(menu, LocalDate.now()) }
        state.menu?.let { MenuActions(it, viewModel::delete, navigator::open) }
    }
    if (addState.isOpen) {
        AddFoodSheet(addState, addFood) { name -> navigator.open(FoodEditorDestination(name = name)) }
    }
}

@Composable
private fun MenuDetail(state: MenuDetailState, viewModel: MenuDetailViewModel, onRecord: (Menu) -> Unit) {
    val menu = state.menu ?: return
    val prepared = state.prepared ?: return
    Note(menuDetail(menu))
    PortionCard(menu)
    if (state.canRecord) {
        FoodiesButton(stringResource(R.string.add_to_diary), { onRecord(menu) }, Modifier.fillMaxWidth())
    }
    IngredientsCard(prepared, state.servings, viewModel::changeServings)
    if (menu.steps.isNotEmpty()) StepsCard(menu.steps)
    Note(stringResource(R.string.allergy_notice))
    if (MenuTag.LOW_FODMAP in menu.tags) Note(stringResource(R.string.fodmap_notice))
}

@Composable
private fun MenuActions(menu: Menu, onDelete: () -> Unit, onOpen: (MenuEditorDestination) -> Unit) {
    val id = menu.id.value
    if (menu.isCustom) {
        SecondaryButton(R.string.edit_menu) { onOpen(MenuEditorDestination(id)) }
        SecondaryButton(R.string.duplicate_menu) { onOpen(MenuEditorDestination(id, isCopy = true)) }
        DeleteButton(
            label = stringResource(R.string.delete_menu),
            name = menu.name,
            consequence = stringResource(R.string.delete_food_consequence),
            onDelete = onDelete,
        )
    } else {
        SecondaryButton(R.string.customize_menu) { onOpen(MenuEditorDestination(id, isCopy = true)) }
    }
}

@Composable
private fun SecondaryButton(label: Int, onClick: () -> Unit) =
    FoodiesButton(stringResource(label), onClick, Modifier.fillMaxWidth(), ButtonStyle.SECONDARY)
