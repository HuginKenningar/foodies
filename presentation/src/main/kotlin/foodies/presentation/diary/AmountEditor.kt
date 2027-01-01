package foodies.presentation.diary

import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.FoodMatch
import foodies.domain.food.Amount
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Piece
import foodies.domain.food.Portions
import foodies.domain.food.toText

private val defaultAmount = Amount.ofGrams(100.0)
private const val ONE_PIECE = "1"

data class AmountEditor(
    val name: String,
    val unit: MeasureUnit,
    val nutritionPer100: Nutrition,
    val text: String,
    val piece: Piece? = null,
    val inPieces: Boolean = false,
) {
    val amount: Amount?
        get() = if (piece != null && inPieces) {
            Portions.parse(text)?.let { Amount.ofPieces(it, piece.weight) }
        } else {
            Amount.parse(text)
        }

    val nutrition: Nutrition? get() = amount?.let { nutritionPer100.forAmount(it) }

    fun measuredInPieces(inPieces: Boolean) =
        copy(inPieces = inPieces, text = if (inPieces) ONE_PIECE else (amount ?: defaultAmount).toText())
}

internal fun FoodMatch.toEditor(): AmountEditor {
    val inPieces = lastAmount == null && food.piece != null
    return AmountEditor(
        name = food.name,
        unit = food.unit,
        nutritionPer100 = food.nutrition,
        text = if (inPieces) ONE_PIECE else (lastAmount ?: defaultAmount).toText(),
        piece = food.piece,
        inPieces = inPieces,
    )
}

internal fun DiaryEntry.toEditor() = AmountEditor(name, unit, nutritionPer100, amount.toText())
