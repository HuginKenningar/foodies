package foodies.domain.menu

import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.toText

enum class MenuProblem { NAME, MINUTES, INGREDIENTS, AMOUNTS }

private val minutesRange = 1..600

data class IngredientDraft(val food: Food, val amount: String) {
    val parsedAmount: Amount? get() = Amount.parse(amount)
}

data class MenuDraft(
    val name: String = "",
    val slots: Set<MealSlot> = emptySet(),
    val minutes: String = "",
    val ingredients: List<IngredientDraft> = emptyList(),
    val steps: String = "",
) {
    private val parsedMinutes: Int? get() = minutes.trim().toIntOrNull()?.takeIf { it in minutesRange }

    private val parsedIngredients: List<MenuIngredient>
        get() = ingredients.mapNotNull { draft -> draft.parsedAmount?.let { MenuIngredient(draft.food, it) } }

    val problems: Set<MenuProblem>
        get() = buildSet {
            if (name.isBlank()) add(MenuProblem.NAME)
            if (minutes.isNotBlank() && parsedMinutes == null) add(MenuProblem.MINUTES)
            if (ingredients.isEmpty()) add(MenuProblem.INGREDIENTS)
            if (parsedIngredients.size < ingredients.size) add(MenuProblem.AMOUNTS)
        }

    fun toMenu(id: MenuId): Menu? {
        if (problems.isNotEmpty()) return null
        return Menu(
            id = id,
            name = name.trim(),
            slots = slots,
            minutes = parsedMinutes ?: 0,
            ingredients = parsedIngredients,
            steps = steps.lines().map(String::trim).filter(String::isNotEmpty),
            isCustom = true,
        )
    }
}

fun Menu.toDraft() = MenuDraft(
    name = name,
    slots = slots,
    minutes = if (minutes == 0) "" else minutes.toString(),
    ingredients = ingredients.toDrafts(),
    steps = steps.joinToString("\n"),
)

fun List<MenuIngredient>.toDrafts() = map { IngredientDraft(it.food, it.amount.toText()) }
