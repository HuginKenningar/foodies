package foodies.app.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.app.common.priceSuffix
import foodies.app.common.symbol
import foodies.designsystem.component.FoodiesTextField
import foodies.domain.food.FieldError
import foodies.domain.food.FoodDraft
import foodies.domain.food.FoodField
import foodies.presentation.profile.FoodEditorState

@Composable
fun FoodFields(fields: List<FoodField>, state: FoodEditorState, onChange: (FoodField, String) -> Unit) {
    fields.forEach { field ->
        FoodiesTextField(
            value = state.draft.values[field].orEmpty(),
            onValueChange = { onChange(field, it) },
            label = stringResource(field.label),
            isNumeric = field != FoodField.NAME,
            suffix = suffixOf(field, state.draft),
            error = state.errors[field]?.let { stringResource(it.message) },
        )
    }
}

private val FoodField.label: Int
    get() = when (this) {
        FoodField.NAME -> R.string.field_name
        FoodField.KCAL -> R.string.field_kcal
        FoodField.PROTEIN -> R.string.protein
        FoodField.CARBS -> R.string.carbs
        FoodField.FAT -> R.string.fat
        FoodField.FIBER -> R.string.field_fiber
        FoodField.PRICE -> R.string.field_price
        FoodField.PIECE -> R.string.field_piece
    }

private val FieldError.message: Int
    get() = when (this) {
        FieldError.REQUIRED -> R.string.error_required
        FieldError.INVALID -> R.string.error_invalid
        FieldError.MACROS_OVER_100 -> R.string.error_macros
    }

@Composable
private fun suffixOf(field: FoodField, draft: FoodDraft): String? = when (field) {
    FoodField.NAME -> null
    FoodField.KCAL -> stringResource(R.string.unit_kcal)
    FoodField.PRICE -> stringResource(draft.unit.priceSuffix)
    FoodField.PIECE -> draft.unit.symbol()
    else -> stringResource(R.string.unit_gram)
}
