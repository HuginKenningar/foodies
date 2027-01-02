package foodies.app.diary

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import foodies.app.AppRobot
import foodies.app.MainActivity
import foodies.app.sampleProfile
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp-xhdpi")
class DiaryJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)

    @BeforeTest
    fun start() = app.startWith(sampleProfile)

    @Test
    fun `AC-14-1 AC-12-3 adds edits and deletes a food`() {
        app.addFood("Arroz redondo", "150")
        app.sees("150 g")
        app.sees("kcal consumidas")
        app.tap("Arroz redondo")
        app.write("Cantidad", "0")
        app.sees("Escribe una cantidad mayor que cero.")
        app.write("Cantidad", "200")
        app.tap("Guardar")
        app.sees("200 g")
        app.tap("Arroz redondo")
        app.tap("Borrar")
        app.doesNotSee("200 g")
    }

    @Test
    fun `AC-20-1 undoes a deletion`() {
        app.addFood("Arroz redondo", "150")
        app.tap("Arroz redondo")
        app.tap("Borrar")
        app.sees("Arroz redondo borrado")
        app.tap("Deshacer")
        app.sees("150 g")
    }

    @Test
    fun `AC-47-1 AC-15-2 repeats a recent food in four taps`() {
        app.addFood("Arroz redondo", "150")
        val taps = app.countTaps {
            app.tap("Añadir")
            app.sees("Recientes")
            app.tap("Última vez: 150 g")
            app.tap("Guardar")
        }
        app.doesNotSee("Añadir alimento")
        assertTrue(taps <= 4)
    }

    @Test
    fun `AC-14-3 adds a food by pieces`() {
        app.tap("Añadir a Cena")
        app.write("Buscar alimento", "huevo")
        app.tap("Huevo")
        app.tap("g")
        app.tap("piezas")
        app.write("Cantidad", "2")
        app.tap("Otro alimento")
        app.tap("Huevo")
        app.tap("Guardar")
        app.doesNotSee("Añadir alimento")
        app.sees("Huevo")
    }

    @Test
    fun `AC-17-1 copies yesterday to today in three taps`() {
        app.tap("Día anterior")
        app.sees("Ayer")
        app.tap("Día anterior")
        app.sees(" de ", substring = true)
        app.tap("Día siguiente")
        app.addFood("Arroz redondo", "150")
        app.sees("150 g")
        app.tap("Día siguiente")
        app.doesNotSee("150 g")
        val taps = app.countTaps {
            app.tap("Día anterior")
            app.tap("Copiar Comida")
            app.tapInSheet("Hoy")
        }
        app.tap("Día siguiente")
        app.sees("150 g")
        assertTrue(taps <= 3)
    }

    @Test
    fun `AC-13-2 chooses a past day in the calendar`() {
        app.tap("Hoy")
        app.tap("Cancelar")
        app.tap("Hoy")
        app.tap("Elegir")
        app.doesNotSee("Elegir")
        app.addFood("Arroz redondo", "150")
        app.tap("Copiar Comida")
        app.tap("Otro día")
        app.tap("Cancelar")
        app.tap("Otro día")
        app.tap("Copiar")
        app.doesNotSee("Otro día")
        app.sees("Arroz redondo")
    }

    @Test
    fun `AC-12-4 invites to create a goal`() {
        app.sees("Crea un objetivo", substring = true)
        app.tap("Crear objetivo")
        app.sees("Para calcular tu objetivo, apunta antes tu peso en «Hoy».")
    }
}
