package foodies.app.today

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import foodies.app.AppRobot
import foodies.app.MainActivity
import foodies.app.sampleProfile
import foodies.app.sampleWeight
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.Macros
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2000dp-xhdpi")
class RecordsJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)

    @Test
    fun `AC-47-2 AC-21-1 records the weight in three taps`() {
        app.startWith(sampleProfile)
        val taps = app.countTaps {
            app.tap("Apuntar peso")
            app.write("Peso", "70")
            app.tap("Guardar")
        }
        assertTrue(taps <= 3)
        app.sees("70 kg · Hoy")
        app.tap("Apuntar peso")
        app.write("Peso", "5")
        app.sees("Escribe un peso entre 20 y 400 kg.")
        app.write("Peso", "69,5")
        app.tap("Guardar")
        app.sees("69,5 kg · Hoy")
        app.tap("Apuntar peso")
        app.tap("Borrar")
        app.doesNotSee("69,5 kg · Hoy")
    }

    @Test
    fun `AC-21-3 confirms a big change`() {
        app.startWith(sampleProfile, sampleWeight.copy(date = sampleWeight.date.minusDays(1)))
        app.sees("70 kg · Ayer")
        app.tap("Apuntar peso")
        app.write("Peso", "60")
        app.tap("Guardar")
        app.sees("¿Seguro que es correcto?", substring = true)
        app.tap("Guardar igualmente")
        app.sees("60 kg · Hoy")
    }

    @Test
    fun `FOOD-S-02 AC-12-1 AC-24-1 a day with food and exercise`() {
        val goal = Goal(sampleWeight.date, GoalChoice.Maintenance, 1_800, Macros(100, 200, 50))
        app.startWith(sampleProfile, sampleWeight, goal)
        app.addFood("Arroz redondo", "100")
        app.tap("Añadir ejercicio")
        app.write("Buscar ejercicio", "baloncesto")
        app.tap("Baloncesto")
        app.write("Minutos", "0")
        app.sees("Escribe entre 1 y 1440 minutos.")
        app.write("Minutos", "30")
        app.tap("Guardar")
        app.sees("Te devuelve 245 kcal")
        app.sees("1.687")
        app.tap("Baloncesto")
        app.write("Calorías estimadas", "x")
        app.sees("Escribe un número válido.")
        app.write("Calorías estimadas", "200")
        app.tap("Guardar")
        app.sees("Te devuelve 200 kcal")
        app.tap("Baloncesto")
        app.tap("Borrar")
        app.doesNotSee("Baloncesto")
    }

    @Test
    fun `AC-24-3 AC-25-2 asks for the weight and creates an exercise`() {
        app.startWith(sampleProfile)
        app.tap("Añadir ejercicio")
        app.sees("hace falta saber tu peso", substring = true)
        app.tapInSheet("Apuntar peso")
        app.write("Peso", "70")
        app.tapInSheet("Guardar")
        app.write("Buscar ejercicio", "Remo en casa")
        app.tap("Crear «Remo en casa»")
        app.tap("Moderada")
        app.tap("Guardar")
        app.tap("Volver")
        app.tapInSheet("Remo en casa")
        app.tap("Guardar")
        app.sees("30 min")
    }

    @Test
    fun `AC-25-1 edits and deletes an own exercise`() {
        app.startWith(sampleProfile)
        app.tap("Perfil")
        app.tap("Ejercicios")
        app.tap("Crear ejercicio")
        app.tapInSheet("Guardar")
        app.sees("Falta este dato.")
        app.sees("Escribe un valor entre 1,1 y 20.")
        app.write("Nombre", "Aquarunning")
        app.write("Valor MET", "9,8")
        app.tap("Guardar")
        app.sees("Propio · 9,8 MET")
        app.tap("Aeróbic")
        app.tap("Aquarunning")
        app.sees("Editar ejercicio")
        app.tap("Borrar")
        app.doesNotSee("Aquarunning")
    }
}
