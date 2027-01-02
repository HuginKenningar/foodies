package foodies.app.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.navigation.Navigator
import foodies.app.navigation.Tab
import foodies.app.navigation.TabTitle
import foodies.app.shopping.ShoppingRoute
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesChip
import foodies.presentation.home.SharingViewModel

private enum class HomeSection(val label: Int, val content: @Composable (DataContainer, Navigator) -> Unit) {
    WEEK(R.string.section_week, { container, _ -> WeekRoute(container) }),
    SHOPPING(R.string.section_shopping, { container, _ -> ShoppingRoute(container) }),
    PANTRY(R.string.section_pantry, { container, _ -> PantrySection(container) }),
    COOK(R.string.section_cook, { container, navigator -> CookableRoute(container, navigator) }),
    FAMILY(R.string.section_family, { container, _ -> FamilyRoute(container) }),
}

@Composable
fun HomeRoute(container: DataContainer, navigator: Navigator) {
    val sharing = sharingViewModel(container)
    val sharingState by sharing.state.collectAsStateWithLifecycle()
    var section by rememberSaveable { mutableStateOf(HomeSection.WEEK) }
    Column(Modifier.fillMaxSize()) {
        TabTitle(Tab.HOME)
        SectionChips(HomeSection.entries, section, HomeSection::label) { section = it }
        section.content(container, navigator)
    }
    NameSheet(sharingState, sharing)
}

@Composable
internal fun sharingViewModel(container: DataContainer): SharingViewModel =
    viewModel { SharingViewModel(container.family, container.household, container.sync) }

@Composable
internal fun <T> SectionChips(options: List<T>, selected: T, labelOf: (T) -> Int, onSelect: (T) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option -> FoodiesChip(stringResource(labelOf(option)), option == selected, { onSelect(option) }) }
    }
}
