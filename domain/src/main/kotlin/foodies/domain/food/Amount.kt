package foodies.domain.food

private val amountRange = 1L..100_000_000L
private val portionsRange = 1L..1_000_000L

@JvmInline
value class Amount(val milligrams: Long) {
    val grams: Double get() = milligrams.toDouble() / THOUSAND

    fun inPieces(pieceWeight: Amount) = Portions(divideRounded(milligrams * THOUSAND, pieceWeight.milligrams))

    operator fun plus(other: Amount) = Amount(milligrams + other.milligrams)

    fun times(portions: Portions) = Amount(divideRounded(milligrams * portions.thousandths, THOUSAND))

    companion object {
        fun ofGrams(grams: Double) = Amount(grams.toThousandths())

        fun ofPieces(pieces: Portions, pieceWeight: Amount) = pieceWeight.times(pieces)

        fun parse(text: String): Amount? = parseThousandths(text, amountRange)?.let(::Amount)
    }
}

@JvmInline
value class Portions(val thousandths: Long) {
    val value: Double get() = thousandths.toDouble() / THOUSAND

    companion object {
        val ONE = Portions(THOUSAND)

        fun of(value: Double) = Portions(value.toThousandths())

        fun parse(text: String): Portions? = parseThousandths(text, portionsRange)?.let(::Portions)
    }
}
