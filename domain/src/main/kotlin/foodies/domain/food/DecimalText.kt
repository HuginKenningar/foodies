package foodies.domain.food

import java.math.BigDecimal

private const val THOUSANDTHS_PER_CENT = 10L
private const val THOUSANDTHS_DECIMALS = 3
private const val CENT_DECIMALS = 2
private val priceRange = 1L..10_000_000L

fun Amount.toText(): String = decimalText(milligrams, THOUSANDTHS_DECIMALS)

fun Portions.toText(): String = decimalText(thousandths, THOUSANDTHS_DECIMALS)

fun Mass.toText(): String = decimalText(milligrams, THOUSANDTHS_DECIMALS)

fun Price.toText(): String = decimalText(centsPerKilo.toLong(), CENT_DECIMALS)

fun parsePrice(text: String): Price? = parseThousandths(text, priceRange)
    ?.let { divideRounded(it, THOUSANDTHS_PER_CENT).toInt() }
    ?.takeIf { it > 0 }
    ?.let(::Price)

internal fun decimalText(value: Long, decimals: Int): String {
    val decimal = BigDecimal.valueOf(value, decimals).stripTrailingZeros()
    return decimal.toPlainString().replace('.', ',')
}
