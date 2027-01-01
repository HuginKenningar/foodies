package foodies.domain.product

private const val SHORTEST_COMMON_LENGTH = 13
private const val CHECK_BASE = 10
private const val ODD_WEIGHT = 3
private val barcodeFormat = Regex("\\d{8}|\\d{12,14}")
private val spaces = Regex("\\s+")

@JvmInline
value class Barcode private constructor(val digits: String) {
    companion object {
        fun parse(text: String): Barcode? {
            val digits = text.replace(spaces, "")
            if (!barcodeFormat.matches(digits) || !hasValidCheck(digits)) return null
            return Barcode(if (digits.length == 12) digits.padStart(SHORTEST_COMMON_LENGTH, '0') else digits)
        }

        private fun hasValidCheck(digits: String): Boolean {
            val weighted = digits.reversed().mapIndexed { index, digit ->
                digit.digitToInt() * (if (index % 2 == 0) 1 else ODD_WEIGHT)
            }
            return weighted.sum() % CHECK_BASE == 0
        }
    }
}
