package foodies.domain.weight

import foodies.domain.food.decimalText
import foodies.domain.food.parseThousandths
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private const val GRAMS_PER_KILO = 1000
private const val GRAMS_PER_TENTH = 100
private val validGrams = 20_000L..400_000L

@JvmInline
value class Weight(val grams: Int) : Comparable<Weight> {
    val kilos: Double get() = grams.toDouble() / GRAMS_PER_KILO

    fun toText(): String = decimalText(grams.toLong(), decimals = 3)

    override fun compareTo(other: Weight): Int = grams.compareTo(other.grams)

    companion object {
        fun ofKilos(kilos: Double) = Weight((kilos * GRAMS_PER_KILO / GRAMS_PER_TENTH).roundToInt() * GRAMS_PER_TENTH)

        fun ofKilosTowards(limit: Weight, kilos: Double): Weight {
            val tenths = kilos * GRAMS_PER_KILO / GRAMS_PER_TENTH
            val rounded = if (kilos < limit.kilos) ceil(tenths) else floor(tenths)
            return Weight(rounded.toInt() * GRAMS_PER_TENTH)
        }

        fun parse(text: String): Weight? = parseThousandths(text, validGrams)?.let { ofKilos(it.toDouble() / GRAMS_PER_KILO) }
    }
}
