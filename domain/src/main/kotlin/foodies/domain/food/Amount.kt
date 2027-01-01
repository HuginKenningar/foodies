package foodies.domain.food

private const val MAX_AMOUNT = 100_000_000L
private const val MAX_PORTIONS = 1_000_000L

@JvmInline
value class Amount(val milligrams: Long) {
    val grams: Double get() = milligrams.toDouble() / THOUSAND

    operator fun plus(other: Amount) = Amount(milligrams + other.milligrams)

    fun times(portions: Portions) = Amount(divideRounded(milligrams * portions.thousandths, THOUSAND))

    companion object {
        fun ofGrams(grams: Double) = Amount(grams.toThousandths())

        fun ofPieces(pieces: Portions, pieceWeight: Amount) = pieceWeight.times(pieces)

        fun parse(text: String): Amount? = parseThousandths(text, MAX_AMOUNT)?.let(::Amount)
    }
}

@JvmInline
value class Portions(val thousandths: Long) {
    val value: Double get() = thousandths.toDouble() / THOUSAND

    companion object {
        fun of(value: Double) = Portions(value.toThousandths())

        fun parse(text: String): Portions? = parseThousandths(text, MAX_PORTIONS)?.let(::Portions)
    }
}
