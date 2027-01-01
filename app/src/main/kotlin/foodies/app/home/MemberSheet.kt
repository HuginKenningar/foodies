package foodies.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.common.ChipGroup
import foodies.app.common.DeleteButton
import foodies.app.common.label
import foodies.app.common.weekdayName
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesChip
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.domain.household.HomeMeal
import foodies.domain.household.UsualMeal
import foodies.domain.menu.Diet
import foodies.presentation.home.FamilyViewModel
import foodies.presentation.home.MemberEditor
import java.time.DayOfWeek

@Composable
fun MemberSheet(editor: MemberEditor, viewModel: FamilyViewModel) {
    val member = editor.member
    val title = stringResource(if (editor.isNew) R.string.add_member else R.string.edit_member)
    FoodiesSheet(title, stringResource(R.string.close), viewModel::close, scrolls = true) {
        FoodiesTextField(
            value = member.name,
            onValueChange = { viewModel.change { copy(name = it) } },
            label = stringResource(R.string.member_name),
        )
        ChipGroup(
            options = Diet.entries,
            selected = member.diet,
            labelOf = memberDietLabels::getValue,
            onSelect = { viewModel.change { copy(diet = it) } },
            title = stringResource(R.string.filter_diet),
        )
        Text(stringResource(R.string.usual_meals), style = MaterialTheme.typography.titleMedium)
        DayOfWeek.entries.forEach { UsualMealsRow(it, member.usualMeals, viewModel::toggle) }
        FoodiesButton(
            text = stringResource(R.string.save),
            onClick = viewModel::save,
            modifier = Modifier.fillMaxWidth(),
            enabled = editor.canSave,
        )
        if (!editor.isNew) {
            DeleteButton(
                label = stringResource(R.string.delete_member),
                name = member.name,
                consequence = stringResource(R.string.delete_member_consequence),
                onDelete = viewModel::delete,
            )
        }
    }
}

@Composable
private fun UsualMealsRow(day: DayOfWeek, usualMeals: Set<UsualMeal>, onToggle: (UsualMeal) -> Unit) {
    val dayName = weekdayName(day)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(dayName, Modifier.weight(1f))
        HomeMeal.entries.forEach { meal ->
            val usual = UsualMeal(day, meal)
            val name = stringResource(meal.slot.label)
            val description = stringResource(R.string.day_and_meal, dayName, name.lowercase())
            FoodiesChip(
                text = name,
                selected = usual in usualMeals,
                onClick = { onToggle(usual) },
                modifier = Modifier.semantics { contentDescription = description },
            )
        }
    }
}
