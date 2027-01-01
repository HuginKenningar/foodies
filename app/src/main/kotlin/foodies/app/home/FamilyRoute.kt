package foodies.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.Note
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem
import foodies.domain.menu.Diet
import foodies.presentation.home.FamilyViewModel
import foodies.presentation.home.SharingViewModel

internal val memberDietLabels = mapOf(
    Diet.MEAT to R.string.eats_everything,
    Diet.FISH to R.string.eats_fish,
    Diet.VEGETARIAN to R.string.diet_vegetarian,
    Diet.VEGAN to R.string.diet_vegan,
)

@Composable
fun FamilyRoute(container: DataContainer) {
    val viewModel = viewModel { FamilyViewModel(container.household) }
    val sharing = viewModel { SharingViewModel(container.family, container.household, container.sync) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sharingState by sharing.state.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = SectionPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "add") {
            FoodiesButton(stringResource(R.string.add_member), viewModel::add, Modifier.fillMaxWidth())
        }
        if (state.members.isEmpty()) item(key = "empty") { Note(stringResource(R.string.empty_family)) }
        items(state.members, key = { it.id.value }) { member ->
            FoodiesCard {
                FoodiesListItem(
                    title = member.name,
                    onClick = { viewModel.edit(member) },
                    detail = stringResource(R.string.usual_meals_count, member.usualMeals.size),
                    value = stringResource(memberDietLabels.getValue(member.diet)),
                )
            }
        }
        item(key = "sharing") { SharingCard(sharingState, sharing) }
    }
    state.editor?.let { MemberSheet(it, viewModel) }
}
