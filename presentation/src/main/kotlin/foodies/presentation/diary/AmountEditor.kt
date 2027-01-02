package foodies.presentation.diary

import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.FoodMatch
import foodies.domain.food.Amount
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Piece
import foodies.domain.food.Portions
import foodies.domain.food.toText
import foodies.domain.menu.isMenu

private val defaultAmount = Amount.ofGrams(100.0)
private const val ONE_PIECE = "1"

data class AmountEditor(
    val name: String,
    val unit: MeasureUnit,
    val nutritionPer100: Nutrition,
    val text: String,
    val piece: Piece? = null,
    val inPieces: Boolean = false,
    val isMenu: Boolean = false,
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
    val piece = food.piece
    val last = lastAmount
    val isMenu = food.id.isMenu
    val inPieces = piece != null && (isMenu || last == null)
    return AmountEditor(
        name = food.name,
        unit = food.unit,
        nutritionPer100 = food.nutrition,
        text = when {
            last == null -> if (inPieces) ONE_PIECE else defaultAmount.toText()
            inPieces -> last.inPieces(piece.weight).toText()
            else -> last.toText()
        },
        piece = piece,
        inPieces = inPieces,
        isMenu = isMenu,
    )
}

internal fun DiaryEntry.toEditor() = AmountEditor(name, unit, nutritionPer100, amount.toText())
