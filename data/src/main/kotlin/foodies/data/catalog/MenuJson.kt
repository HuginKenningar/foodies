package foodies.data.catalog

import foodies.data.database.MenuEntity
import foodies.data.database.MenuIngredientEntity
import foodies.data.database.MenuRow
import foodies.data.database.slotsText
import foodies.data.database.stepsText
import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class MenuJson(
    val id: String,
    val name: String,
    val slots: List<String>,
    val minutes: Int,
    val ingredients: Map<String, Double>,
    val steps: List<String>,
)

internal fun parseCatalogMenus(json: String): List<MenuRow> =
    Json.decodeFromString<List<MenuJson>>(json).map(MenuJson::toRow)

private fun MenuJson.toRow() = MenuRow(
    menu = MenuEntity(
        id = id,
        name = name,
        slots = slotsText(slots.map { MealSlot.valueOf(it.uppercase()) }),
        minutes = minutes,
        steps = stepsText(steps),
        isCustom = false,
    ),
    ingredients = ingredients.entries.mapIndexed { position, (foodId, grams) ->
        MenuIngredientEntity(id, position, foodId, Amount.ofGrams(grams).milligrams)
    },
)
