package foodies.domain.label

import foodies.domain.food.FoodField
import foodies.domain.food.normalizeForSearch
import kotlin.math.abs

private const val KILOJOULES_PER_KCAL = 4.184
private const val MAX_KCAL = 900.0
private const val MAX_GRAMS = 100.0
private const val MIN_FIELDS = 3
private const val ROW_SHARE = 0.7f
private val kilojouleRatio = 3.9..4.5

private val header = Regex("\\b100 ?[gq9m]")
private val rowNames = mapOf(
    FoodField.FAT to Regex("\\b(grasas?|lipidos?)\\b(?! saturad)"),
    FoodField.CARBS to Regex("\\b(hidratos?|carbohidratos?|glucidos?)\\b"),
    FoodField.PROTEIN to Regex("\\bproteinas?\\b"),
    FoodField.FIBER to Regex("\\bfibra\\b"),
)
private val grams = Regex("(?<![\\d,.])(\\d{1,3}(?:[.,]\\d{1,2})?) ?(g|%|mg|kj|kcal)?(?![\\d,.])")
private val kcal = Regex("(?<![\\d,.])(\\d{1,4}(?:[.,]\\d)?) ?kcal")
private val kilojoules = Regex("(?<![\\d,.])(\\d{1,4}(?:[.,]\\d)?) ?kj")
private val energyPair = Regex("(?<![\\d,.])(\\d{2,4}) ?(?:kj)? ?/ ?(\\d{1,4})(?![\\d,.])")

fun readNutritionTable(lines: List<TextLine>): Map<FoodField, Double>? {
    val rows = lines.map { it.copy(text = normalizeForSearch(it.text)) }
    val names = rowNames.mapNotNull { (field, name) -> rows.firstMatch(name)?.let { field to it } }.toMap()
    val top = names.values.minOfOrNull { it.middle } ?: return null
    val column = rows.flatMap { it.matches(header) }.minByOrNull { abs(it.middle - top) }
    val macros = names.mapNotNull { (field, name) -> gramsOf(name, rows, column)?.let { field to it } }.toMap()
    val energy = energyOf(rows, column)
    return (if (energy == null) macros else macros + (FoodField.KCAL to energy)).takeIf { it.size >= MIN_FIELDS }
}

private class Found(val match: MatchResult, val start: Float, val end: Float, val middle: Float, val height: Float) {
    val centre = (start + end) / 2
    val number: Double get() = numberAt(1)

    fun sharesColumnWith(other: Found) = start < other.end && other.start < end

    fun numberAt(group: Int) = match.groupValues[group].replace(',', '.').toDouble()
}

private fun List<TextLine>.firstMatch(name: Regex): Found? = flatMap { it.matches(name) }.minByOrNull { it.middle }

private fun TextLine.matches(regex: Regex): List<Found> {
    val letter = (right - left) / text.length
    return regex.findAll(text)
        .map { Found(it, left + letter * it.range.first, left + letter * (it.range.last + 1), middle, height) }
        .toList()
}

private fun List<Found>.inColumn(column: Found?): Found? =
    if (column == null) minByOrNull { it.start } else minByOrNull { abs(it.centre - column.centre) }

private fun gramsOf(name: Found, rows: List<TextLine>, column: Found?): Double? {
    val near = rows.filter { abs(it.middle - name.middle) < ROW_SHARE * maxOf(it.height, name.height) }
        .flatMap { it.matches(grams) }
        .filter { it.start >= name.end && it.match.groupValues[2] in setOf("", "g") }
        .sortedBy { abs(it.middle - name.middle) }
    val inRow = near.filterIndexed { index, found -> near.take(index).none(found::sharesColumnWith) }
    val found = inRow.inColumn(column) ?: return null
    return gramsIn(found).takeIf { it <= MAX_GRAMS }
}

private fun gramsIn(found: Found): Double {
    val digits = found.match.groupValues[1]
    val isUnitReadAsNine = found.match.groupValues[2].isEmpty() && digits.endsWith("9") &&
        (found.number > MAX_GRAMS || digits.substringAfter(',', "").length == 2)
    return if (isUnitReadAsNine) digits.dropLast(1).replace(',', '.').toDouble() else found.number
}

private fun energyOf(rows: List<TextLine>, column: Found?): Double? {
    val inKcal = rows.flatMap { it.matches(kcal) }.filter { it.number <= MAX_KCAL }.inColumn(column)
    if (inKcal != null) return inKcal.number
    val inPair = rows.flatMap { it.matches(energyPair) }
        .filter { it.number / it.numberAt(2) in kilojouleRatio }
        .inColumn(column)
    if (inPair != null) return inPair.numberAt(2)
    val inJoules = rows.flatMap { it.matches(kilojoules) }.inColumn(column)
    return if (inJoules == null) null else (inJoules.number / KILOJOULES_PER_KCAL).takeIf { it <= MAX_KCAL }
}
