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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val CENTS = 100
private val spanish = Locale.forLanguageTag("es-ES")

fun groupThousands(value: Int): String = value.toString().reversed().chunked(3).joinToString(".").reversed()

@Composable
private fun longDateText(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern(stringResource(R.string.long_date_pattern), spanish))
        .replaceFirstChar { it.uppercase(spanish) }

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

private fun Price.toMoney() = "%d,%02d".format(spanish, centsPerKilo / CENTS, centsPerKilo % CENTS)

@Composable
fun dayName(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.today)
    today.minusDays(1) -> stringResource(R.string.yesterday)
    else -> longDateText(date)
}
