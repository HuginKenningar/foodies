package foodies.data.database

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation
import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuIngredient
import kotlinx.serialization.Serializable

private const val SLOT_SEPARATOR = ","
private const val STEP_SEPARATOR = "\n"

@Entity(tableName = "menu")
@Serializable
data class MenuEntity(
    @PrimaryKey val id: String,
    val name: String,
    val slots: String,
    val minutes: Int,
    val steps: String,
    val isCustom: Boolean,
)

@Entity(
    tableName = "menu_ingredient",
    primaryKeys = ["menuId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = MenuEntity::class,
            parentColumns = ["id"],
            childColumns = ["menuId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("foodId")],
)
@Serializable
data class MenuIngredientEntity(val menuId: String, val position: Int, val foodId: String, val amountMg: Long)

@Serializable
data class MenuRow(
    @Embedded val menu: MenuEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["menuId"]) val ingredients: List<MenuIngredientEntity>,
)

internal fun slotsText(slots: Collection<MealSlot>) = slots.joinToString(SLOT_SEPARATOR) { it.name }

internal fun stepsText(steps: List<String>) = steps.joinToString(STEP_SEPARATOR)

internal fun Menu.toRow() = MenuRow(
    menu = MenuEntity(id.value, name, slotsText(slots), minutes, stepsText(steps), isCustom = true),
    ingredients = ingredients.mapIndexed { position, (food, amount) ->
        MenuIngredientEntity(id.value, position, food.id.value, amount.milligrams)
    },
)

internal fun MenuRow.toMenu(foods: Map<String, Food>) = Menu(
    id = MenuId(menu.id),
    name = menu.name,
    slots = menu.slots.parts(SLOT_SEPARATOR).map(MealSlot::valueOf).toSet(),
    minutes = menu.minutes,
    ingredients = ingredients.sortedBy { it.position }.map {
        MenuIngredient(foods.getValue(it.foodId), Amount(it.amountMg))
    },
    steps = menu.steps.parts(STEP_SEPARATOR),
    isCustom = menu.isCustom,
)

private fun String.parts(separator: String) = split(separator).filter(String::isNotEmpty)
