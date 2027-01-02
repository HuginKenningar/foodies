package foodies.domain.label

import foodies.domain.food.FoodField
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private const val LETTER = 10f
private const val ROW = 30f

class NutritionTableTest {
    private val columns = listOf(0f, 300f, 450f, 600f)

    private fun lines(vararg rows: List<String>, shift: Float = 0f) = rows.flatMapIndexed { row, cells ->
        cells.mapIndexed { column, text ->
            TextLine(text, columns[column], columns[column] + LETTER * text.length, row * ROW + column * shift, height = 20f)
        }
    }

    private fun line(text: String, left: Float, middle: Float) =
        TextLine(text, left, left + LETTER * text.length, middle, height = 20f)

    private fun macros(fat: Double, carbs: Double, protein: Double) =
        mapOf(FoodField.FAT to fat, FoodField.CARBS to carbs, FoodField.PROTEIN to protein)

    private fun facts(kcal: Double, fat: Double, carbs: Double, protein: Double) =
        macros(fat, carbs, protein) + (FoodField.KCAL to kcal)

    @Test
    fun `AC-62-2 takes the column of a hundred grams`() {
        val rows = arrayOf(
            listOf("", "60 g escurrido", "100 g neto", "80 g"),
            listOf("Energético", "153 kcal", "352 kcal", "284 kcal"),
            listOf("Grasas", "11 g", "31 g", "25 g"),
            listOf("- Saturadas", "1,7 g", "4,6 g", "3,7 g"),
            listOf("Hidratos de Carbono", "<0,5 g", "0,9 g", "0,7 g"),
            listOf("Proteínas", "13 g", "18 g", "14 g"),
            listOf("Sal", "0,72 g", "0,90 g", "0,72 g"),
        )
        assertEquals(facts(352.0, 31.0, 0.9, 18.0), readNutritionTable(lines(*rows)))
        assertEquals(facts(352.0, 31.0, 0.9, 18.0), readNutritionTable(lines(*rows, shift = 5f)))
    }

    @Test
    fun `AC-62-2 takes the first column without a heading`() {
        val table = lines(
            listOf("Energía", "1459 kJ/352 kcal", "", "8400 kJ/2000 kcal"),
            listOf("Grasas saturadas", "4 g"),
            listOf("Lípidos", "31 g", "44 %"),
            listOf("Glúcidos", "3", "1 %"),
            listOf("Fibra alimentaria", "2,5 g"),
            listOf("Proteína", "18,5 g", "36 %"),
        )
        assertEquals(facts(352.0, 31.0, 3.0, 18.5) + (FoodField.FIBER to 2.5), readNutritionTable(table))
    }

    @Test
    fun `AC-62-1 understands the energy in kilojoules`() {
        val others = arrayOf(listOf("Grasas", "1 g"), listOf("Hidratos", "2 g"))
        fun energyOf(text: String) =
            readNutritionTable(lines(listOf("Valor energético", text), *others))?.get(FoodField.KCAL)
        assertEquals(100.0, energyOf("418,4 kJ") ?: 0.0, absoluteTolerance = 0.001)
        assertEquals(352.0, energyOf("1459/352"))
        assertEquals(352.0, energyOf("1459 kJ / 352"))
        assertNull(energyOf("1459/900"))
        assertNull(energyOf("1459/100"))
        assertNull(energyOf("8400 kJ"))
        assertEquals(900.0, energyOf("900 kcal"))
    }

    @Test
    fun `AC-62-1 corrects a unit read as a nine`() {
        fun fatOf(text: String) =
            readNutritionTable(lines(listOf("Energía", "99 kcal"), listOf("Grasas", text), listOf("Hidratos", "1 g")))
                ?.get(FoodField.FAT)
        assertEquals(25.0, fatOf("259"))
        assertEquals(3.7, fatOf("3,79"))
        assertNull(fatOf("259 g"))
        assertNull(fatOf("251"))
        assertEquals(19.0, fatOf("19"))
    }

    @Test
    fun `AC-62-1 reads a table written in one line`() {
        val text = "Por 100 g: 352 kcal. Grasas 31 g, hidratos de carbono 0,9 g, proteínas 18 g, sal 1 g"
        val line = TextLine(text, 0f, LETTER * text.length, 0f, 20f)
        assertEquals(352.0, readNutritionTable(listOf(line))?.get(FoodField.KCAL))
    }

    @Test
    fun `AC-62-2 takes the value nearest to its row`() {
        val table = listOf(
            line("100 g", 300f, 0f), line("80 g", 500f, 0f), line("Energía 352 kcal", 0f, 30f),
            line("Hidratos", 0f, 60f), line("2 g", 500f, 61f), line("3 g", 310f, 62f), line("8 g", 300f, 73f), line("9 g", 490f, 47f),
            line("Proteínas", 0f, 90f), line("4 g", 300f, 90f), line("5 g", 300f, 104f),
        )
        assertEquals(mapOf(FoodField.CARBS to 3.0, FoodField.PROTEIN to 4.0, FoodField.KCAL to 352.0), readNutritionTable(table))
    }

    @Test
    fun `AC-62-4 needs three values`() {
        assertNull(readNutritionTable(emptyList()))
        assertNull(readNutritionTable(lines(listOf("Ingredientes: atún", "352 kcal"))))
        assertNull(readNutritionTable(lines(listOf("Energía", "352 kcal"), listOf("Grasas", "31 g"))))
        assertNull(readNutritionTable(lines(listOf("Energía", "9 kcal"), listOf("Grasas", "1 g"), listOf("Hidratos"))))
        val three = lines(listOf("Grasas", "1 g"), listOf("Hidratos", "2 g"), listOf("Proteínas", "3 g"))
        assertEquals(macros(1.0, 2.0, 3.0), readNutritionTable(three))
    }
}
