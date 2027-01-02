package foodies.data.database

import androidx.room3.Embedded
import foodies.domain.product.FoodLabel
import kotlinx.serialization.Serializable

@Serializable
data class LabelColumns(
    val labelName: String,
    @Embedded(prefix = "label_") val nutrition: NutritionColumns,
)

internal fun FoodLabel.toColumns() = LabelColumns(name, nutrition.toColumns())

internal fun LabelColumns.toLabel() = FoodLabel(labelName, nutrition.toNutrition())
