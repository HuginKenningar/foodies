package foodies.app.goal

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import foodies.app.AppRobot
import foodies.app.MainActivity
import foodies.app.sampleProfile
import foodies.app.sampleWeight
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalType
import foodies.domain.goal.Macros
import foodies.domain.weight.Weight
import java.time.LocalDate
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2000dp-xhdpi")
class GoalJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)
    private val today = LocalDate.now()

    private fun goal(choice: GoalChoice) = Goal(today.minusDays(1), choice, 1_987, Macros(100, 200, 50))

    @Test
    fun `FOOD-S-01 AC-01-1 AC-02-3 starts a diet from scratch`() {
        app.tap("Dieta y comidas")
        app.sees("El ejercicio no se incluye aquí", substring = true)
        app.tap("Guardar")
        app.sees("Elige una opción.")
        app.sees("Escribe una altura entre 100 y 230 cm.")
        app.sees("Escribe un peso entre 20 y 400 kg.")
        app.tap("Volver")
        app.tap("Dieta y comidas")
        app.tap("Mujer")
        app.tap("Embarazo o lactancia")
        app.tap("Embarazo o lactancia")
        app.tap("Fecha de nacimiento")
        app.tap("Cancelar")
        app.tap("Fecha de nacimiento")
        app.tap("Elegir")
        app.write("Altura", "165")
        app.write("Peso", "70")
        app.tap("Ligera")
        app.tap("Guardar")
        app.tap("Crear objetivo")
        app.tap("Mantenerme")
        app.sees("kcal al día", substring = true)
        app.tap("Guardar objetivo")
        app.sees("kcal te quedan", substring = true)
    }

    @Test
    fun `AC-01-2 uses only the meals without body data`() {
        app.tap("Solo comidas")
        app.sees("Menús")
        app.doesNotSee("Hoy")
    }

    @Test
    fun `FOOD-S-04 AC-07-2 AC-09-1 takes a safe alternative`() {
        app.startWith(sampleProfile, sampleWeight, goal(GoalChoice.Maintenance))
        app.tap("Perfil")
        app.tap("Cambiar objetivo")
        app.tap("Perder peso")
        app.tap("Fecha")
        app.tap("Elegir")
        app.write("Peso deseado", "60")
        app.sees("Este plan no es seguro")
        app.sees("Comerías más de un 25 % por debajo de tu gasto.")
        app.tap("60 kg el", substring = true)
        app.sees("kg por semana", substring = true)
        app.tap("Guardar objetivo")
        app.sees("Antes de empezar")
        app.tapInSheet("Cancelar")
        app.tap("Guardar objetivo")
        app.tap("Lo entiendo, guardar")
        app.sees("kcal te quedan", substring = true)
    }

    @Test
    fun `AC-05-2 AC-07-3 AC-10-3 explains what is wrong`() {
        app.startWith(sampleProfile, sampleWeight, goal(GoalChoice.Percentage(GoalType.DEFICIT, 10)))
        app.tap("Perfil")
        app.tap("Cambiar objetivo")
        app.write("Diferencia con tu gasto diario", "30")
        app.tap("kcal al día", substring = true)
        app.write("Diferencia con tu gasto diario", "10")
        app.write("Hidratos", "900")
        app.sees("más que tu objetivo", substring = true)
        app.write("Proteínas", "1")
        app.write("Grasas", "x")
        app.sees("Escribe los gramos de cada macro.")
        app.tap("Peso y fecha")
        app.tap("Fecha")
        app.tap("Elegir")
        app.write("Peso deseado", "45")
        app.sees("por debajo de lo saludable", substring = true)
        app.tap("Volver")
        app.sees("Cambiar objetivo")
    }

    @Test
    fun `says when there is no safe alternative`() {
        val body = sampleProfile.body?.copy(birthDate = today.minusYears(80), heightCm = 145)
        app.startWith(sampleProfile.copy(body = body), sampleWeight.copy(weight = Weight(45_000)))
        app.tap("Crear objetivo")
        app.tap("Porcentaje")
        app.write("Diferencia con tu gasto diario", "10")
        app.sees("No hay una alternativa segura de este tipo.")
    }

    @Test
    fun `AC-08-1 a minor only records`() {
        val body = sampleProfile.body?.copy(birthDate = today.minusYears(16))
        app.startWith(sampleProfile.copy(body = body), sampleWeight)
        app.tap("Crear objetivo")
        app.sees("sin objetivo de calorías", substring = true)
    }

    @Test
    fun `AC-02-2 proposes a new goal when the data changes`() {
        app.startWith(sampleProfile, sampleWeight, goal(GoalChoice.Maintenance))
        app.tap("Perfil")
        listOf("Mantener el actual", "Usar el nuevo objetivo").forEach { answer ->
            app.tap("Tus datos")
            app.tap(if (answer.startsWith("Usar")) "Activa" else "Muy activa")
            app.tap("Guardar")
            app.sees("Con tus datos nuevos", substring = true)
            app.tap(answer)
            app.sees("Cambiar objetivo")
        }
        app.sees("2.192 kcal")
    }

    @Test
    fun `asks for the missing body data`() {
        app.startWith(sampleProfile.copy(body = null))
        app.tap("Crear objetivo")
        app.tap("Tus datos")
        app.sees("Fecha de nacimiento")
    }

    @Test
    fun `AC-07-1 goes back to today to record the missing weight`() {
        app.startWith(sampleProfile)
        app.tap("Crear objetivo")
        app.sees("Para calcular tu objetivo, apunta antes tu peso en «Hoy».")
        app.tap("Hoy")
        app.tap("Apuntar peso")
    }
}
