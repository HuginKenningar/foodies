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
import foodies.app.R
import foodies.app.navigation.Navigator
import foodies.app.navigation.Tab
import foodies.app.navigation.TabTitle
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesChip

private enum class HomeSection(val label: Int, val content: @Composable (DataContainer, Navigator) -> Unit) {
    WEEK(R.string.section_week, { container, _ -> WeekRoute(container) }),
    PANTRY(R.string.section_pantry, { container, _ -> PantryRoute(container) }),
    COOK(R.string.section_cook, { container, navigator -> CookableRoute(container, navigator) }),
    FAMILY(R.string.section_family, { container, _ -> FamilyRoute(container) }),
}

@Composable
fun HomeRoute(container: DataContainer, navigator: Navigator) {
    var section by rememberSaveable { mutableStateOf(HomeSection.WEEK) }
    Column(Modifier.fillMaxSize()) {
        TabTitle(Tab.HOME)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HomeSection.entries.forEach { option ->
                FoodiesChip(stringResource(option.label), option == section, { section = option })
            }
        }
        section.content(container, navigator)
    }
}
