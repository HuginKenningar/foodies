package foodies.domain.household

import foodies.domain.diary.MealSlot
import foodies.domain.menu.Diet
import java.time.DayOfWeek
import java.time.LocalDate

@JvmInline
value class MemberId(val value: String)

enum class HomeMeal(val slot: MealSlot) { LUNCH(MealSlot.LUNCH), DINNER(MealSlot.DINNER) }

data class UsualMeal(val day: DayOfWeek, val meal: HomeMeal)

val everyMeal: Set<UsualMeal> = DayOfWeek.entries.flatMap { day -> HomeMeal.entries.map { UsualMeal(day, it) } }.toSet()

data class MealMoment(val date: LocalDate, val meal: HomeMeal) {
    val usual: UsualMeal get() = UsualMeal(date.dayOfWeek, meal)
}

data class Member(
    val id: MemberId,
    val name: String,
    val diet: Diet = Diet.MEAT,
    val usualMeals: Set<UsualMeal> = everyMeal,
) {
    fun canEat(menuDiet: Diet) = menuDiet >= diet
}
