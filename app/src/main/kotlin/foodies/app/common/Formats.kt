package foodies.app.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import foodies.app.R
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.Mass
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Price
import foodies.domain.food.toText
import foodies.domain.menu.MenuCost
import foodies.domain.weight.Weight
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

private const val CENTS = 100
private val spanish = Locale.forLanguageTag("es-ES")

fun groupThousands(value: Int): String {
    val digits = abs(value).toString().reversed().chunked(3).joinToString(".").reversed()
    return if (value < 0) "−$digits" else digits
}

@Composable
fun longDateText(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern(stringResource(R.string.long_date_pattern), spanish))
        .replaceFirstChar { it.uppercase(spanish) }

@Composable
fun weightText(weight: Weight): String = stringResource(R.string.kilos, weight.toText())

@Composable
fun shortDateText(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern(stringResource(R.string.short_date_pattern), spanish))

@Composable
fun dayMonthText(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern(stringResource(R.string.day_month_pattern), spanish))

fun weekdayName(day: DayOfWeek): String =
    day.getDisplayName(TextStyle.FULL, spanish).replaceFirstChar { it.uppercase(spanish) }

@Composable
fun kilosText(kilos: Double): String = stringResource(R.string.kilos, "%.1f".format(spanish, kilos))

@Composable
fun momentText(moment: Instant): String =
    moment.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern(stringResource(R.string.date_time_pattern), spanish))

fun signedKilos(kilos: Double): String = "%+.2f".format(spanish, kilos).replace('-', '−')

fun signed(value: Int): String = if (value > 0) "+${groupThousands(value)}" else groupThousands(value)

@Composable
fun kcalText(kcal: Int): String = stringResource(R.string.kcal, groupThousands(kcal))

@Composable
fun gramsText(mass: Mass): String = stringResource(R.string.grams, groupThousands(mass.wholeGrams))

@Composable
fun MeasureUnit.symbol(): String =
    stringResource(if (this == MeasureUnit.GRAM) R.string.unit_gram else R.string.unit_milliliter)

@Composable
fun amountText(amount: Amount, unit: MeasureUnit): String =
    stringResource(R.string.amount_with_unit, amount.toText(), unit.symbol())

@Composable
fun macrosText(nutrition: Nutrition): String = stringResource(
    R.string.macros_summary,
    nutrition.protein.wholeGrams,
    nutrition.carbs.wholeGrams,
    nutrition.fat.wholeGrams,
)

@Composable
fun priceText(food: Food): String = food.price?.let { price ->
    stringResource(R.string.price_with_unit, price.toMoney(), stringResource(food.unit.priceSuffix))
} ?: stringResource(R.string.price_missing)

private fun Price.toMoney() = money(centsPerKilo)

private fun money(cents: Int) = "%d,%02d".format(spanish, cents / CENTS, cents % CENTS)

@Composable
fun costText(cost: MenuCost): String =
    stringResource(if (cost.isComplete) R.string.cost else R.string.incomplete_cost, money(cost.cents))

@Composable
fun dayName(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.today)
    today.minusDays(1) -> stringResource(R.string.yesterday)
    else -> longDateText(date)
}
