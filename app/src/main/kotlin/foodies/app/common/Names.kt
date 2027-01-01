package foodies.app.common

import androidx.annotation.StringRes
import foodies.app.R
import foodies.domain.diary.MealSlot
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodOrigin
import foodies.domain.food.MeasureUnit
import foodies.domain.food.StoragePlace

@get:StringRes
val MealSlot.label: Int
    get() = when (this) {
        MealSlot.BREAKFAST -> R.string.slot_breakfast
        MealSlot.LUNCH -> R.string.slot_lunch
        MealSlot.SNACK -> R.string.slot_snack
        MealSlot.DINNER -> R.string.slot_dinner
        MealSlot.OTHER -> R.string.slot_other
    }

@get:StringRes
val MeasureUnit.label: Int
    get() = when (this) {
        MeasureUnit.GRAM -> R.string.per_100_grams
        MeasureUnit.MILLILITER -> R.string.per_100_milliliters
    }

@get:StringRes
val StoragePlace.label: Int
    get() = when (this) {
        StoragePlace.FRIDGE -> R.string.place_fridge
        StoragePlace.FREEZER -> R.string.place_freezer
        StoragePlace.PANTRY -> R.string.place_pantry
    }

@get:StringRes
val FoodOrigin.label: Int
    get() = when (this) {
        FoodOrigin.MEAT -> R.string.origin_meat
        FoodOrigin.FISH -> R.string.origin_fish
        FoodOrigin.ANIMAL -> R.string.origin_animal
        FoodOrigin.PLANT -> R.string.origin_plant
    }

@get:StringRes
val MeasureUnit.priceSuffix: Int
    get() = when (this) {
        MeasureUnit.GRAM -> R.string.euros_per_kilo
        MeasureUnit.MILLILITER -> R.string.euros_per_liter
    }

private val categoryLabels = mapOf(
    FoodCategory.MEAT to R.string.category_meat,
    FoodCategory.FISH to R.string.category_fish,
    FoodCategory.EGG_DAIRY to R.string.category_egg_dairy,
    FoodCategory.VEGETABLE to R.string.category_vegetable,
    FoodCategory.FRUIT to R.string.category_fruit,
    FoodCategory.LEGUME to R.string.category_legume,
    FoodCategory.GRAIN to R.string.category_grain,
    FoodCategory.BREAD to R.string.category_bread,
    FoodCategory.NUT to R.string.category_nut,
    FoodCategory.FAT to R.string.category_fat,
    FoodCategory.SAUCE to R.string.category_sauce,
    FoodCategory.DRINK to R.string.category_drink,
    FoodCategory.SWEET to R.string.category_sweet,
    FoodCategory.SPICE to R.string.category_spice,
    FoodCategory.PREPARED to R.string.category_prepared,
)

@get:StringRes
val FoodCategory.label: Int get() = categoryLabels.getValue(this)
