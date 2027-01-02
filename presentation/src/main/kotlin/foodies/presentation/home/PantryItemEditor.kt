package foodies.presentation.home

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodDraft
import foodies.domain.food.FoodField
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.Nutrition
import foodies.domain.food.StoragePlace
import foodies.domain.food.hasPlausibleEnergy
import foodies.domain.food.toDraft
import foodies.domain.food.toTexts
import foodies.domain.food.withEnergyFromMacros
import foodies.domain.food.withNutrients
import foodies.domain.pantry.NEW_ITEM_ID
import foodies.domain.pantry.PantryItem
import foodies.domain.product.Barcode
import foodies.domain.product.FoodLabel
import java.time.LocalDate

data class ProductFacts(
    val draft: FoodDraft,
    val ownId: FoodId? = null,
    val isOwnFood: Boolean = false,
    val isOpen: Boolean = false,
) {
    val name: String = draft.text(FoodField.NAME)

    val nutrition: Nutrition? = draft.copy(skipsNutrition = false).nutritionOrNull()

    val corrected: Nutrition? =
        if (nutrition == null || nutrition.hasPlausibleEnergy) null else nutrition.withEnergyFromMacros

    val showsFields: Boolean get() = isOpen || nutrition == null
}

internal fun factsOf(food: Food, label: FoodLabel?): ProductFacts? = when {
    label != null -> ProductFacts(label.toDraft(food.unit))
    food.isCustom -> ProductFacts(food.toDraft(), isOwnFood = true)
    else -> null
}

internal fun blankFacts(food: Food) = ProductFacts(FoodDraft(mapOf(FoodField.NAME to food.name), unit = food.unit))

data class PantryItemEditor(
    val food: Food,
    val id: Long = NEW_ITEM_ID,
    val amount: String = "",
    val place: StoragePlace = food.place,
    val expiresOn: LocalDate? = null,
    val barcode: Barcode? = null,
    val product: ProductFacts? = null,
) {
    val isOwnFood: Boolean = product != null && product.isOwnFood

    val name: String = if (product == null) food.name else product.name

    val storedFood: Food? =
        if (product != null && product.isOwnFood) product.draft.copy(place = place).toFood(food.id) else food

    val label: FoodLabel? =
        if (product == null || product.isOwnFood || product.nutrition == null) null else FoodLabel(name, product.nutrition)

    val nutrition: Nutrition? = when {
        product == null -> food.nutrition
        product.nutrition == null && !product.isOwnFood -> food.nutrition
        else -> product.nutrition
    }

    val total: Nutrition? get() = Amount.parse(amount)?.let { nutrition?.forAmount(it) }

    val isNew: Boolean get() = id == NEW_ITEM_ID

    fun toItem(): PantryItem? {
        val stored = storedFood ?: return null
        return Amount.parse(amount)?.let { PantryItem(id, stored, it, place, expiresOn, label) }
    }

    fun openFields() = withProduct { copy(isOpen = true) }

    fun write(field: FoodField, text: String) = withProduct { copy(draft = draft.with(field, text), isOpen = true) }

    fun chooseOrigin(origin: FoodOrigin) = withProduct { copy(draft = draft.copy(origin = origin)) }

    fun fill(nutrients: Map<FoodField, Double>) =
        withProduct { copy(draft = draft.withNutrients(nutrients), isOpen = false) }

    fun correctEnergy() = withProduct {
        if (corrected == null) this else copy(draft = draft.copy(values = draft.values + corrected.toTexts()))
    }

    fun countAs(chosen: Food): PantryItemEditor {
        val isSameUnit = chosen.unit == food.unit
        val counted = withProduct {
            val kept = if (isSameUnit) draft else draft.withNutrients(emptyMap()).copy(unit = chosen.unit)
            copy(draft = kept, isOwnFood = false)
        }
        return counted.copy(food = chosen, place = chosen.place, amount = if (isSameUnit) amount else "")
    }

    fun keepApart(): PantryItemEditor {
        val ownId = product?.ownId ?: return this
        return copy(food = product.draft.toPartialFood(ownId), product = product.copy(isOwnFood = true))
    }

    private fun withProduct(change: ProductFacts.() -> ProductFacts) =
        if (product == null) this else copy(product = product.change())
}
