package foodies.domain.food

import kotlin.math.roundToLong

internal const val THOUSAND = 1000L

private val decimalNumber = Regex("\\d{1,9}([.,]\\d{1,9})?")

internal fun parseThousandths(text: String, range: LongRange): Long? {
    val trimmed = text.trim()
    if (!decimalNumber.matches(trimmed)) return null
    val value = trimmed.replace(',', '.').toDouble().toThousandths()
    return value.takeIf { it in range }
}

internal fun Double.toThousandths(): Long = (this * THOUSAND).roundToLong()

internal fun Long.toWhole(): Int = divideRounded(this, THOUSAND).toInt()

internal fun divideRounded(dividend: Long, divisor: Long): Long = Math.floorDiv(2 * dividend + divisor, 2 * divisor)
