package foodies.app.shopping

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import foodies.app.AppRobot
import foodies.app.MainActivity
import foodies.app.sampleProfile
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "es-w400dp-h2400dp-xhdpi")
class ShoppingJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)

    private fun openSupplies() {
        app.tap("Despensa")
        app.tap("Droguería y perfumería")
    }

    private fun addToList(text: String, option: String = text) {
        app.tap("Añadir a la lista")
        app.write("Buscar o escribir algo", text)
        app.tap(option)
        app.doesNotSee("Buscar o escribir algo")
    }

    @Test
    fun `FOOD-S-11 AC-56-3 AC-57-1 AC-57-4 AC-57-5 AC-57-6 buys what is missing at home`() {
        app.startWith(sampleProfile)
        app.tap("Casa")
        openSupplies()
        app.sees("Añade lo que usas en casa", substring = true)
        app.tap("Añadir producto")
        app.write("Buscar producto de casa", "champú")
        app.tap("Champú")
        app.tap("Cerrar")
        app.tap("No queda")
        app.tap("Compra")
        app.sees("Champú")
        addToList("Arroz redondo")
        app.write("Cantidad", "400")
        app.tapInSheet("Añadir a la lista")
        app.sees("Añadido a mano")
        app.tap("400 g")
        app.write("Cantidad", "500")
        app.tap("Marcar como comprado")
        app.sees("500 g")
        app.tap("Champú")
        app.doesNotSee("No queda")
        app.tap("Despensa")
        app.sees("Arroz redondo")
        app.tap("Compra")
        app.tap("Arroz redondo")
        app.sees("Añadido a mano")
        app.tap("Arroz redondo")
        app.tap("Quitar lo comprado de la lista")
        app.sees("No hace falta comprar nada", substring = true)
    }

    @Test
    fun `AC-57-2 AC-57-8 adds anything and removes it`() {
        app.startWith(sampleProfile)
        app.tap("Casa")
        app.tap("Compra")
        addToList("Flores", "Añadir «Flores»")
        app.sees("Otras cosas")
        app.tap("Quitar")
        app.doesNotSee("Flores")
        addToList("Pilas", "Añadir «Pilas»")
        app.tap("Pilas")
        app.sees("Comprado")
        addToList("lejía", "Lejía")
        app.sees("No queda")
        addToList("Leche entera")
        app.write("Cantidad", "1000")
        app.tapInSheet("Añadir a la lista")
        app.sees("Coste aproximado", substring = true)
        app.tap("1000 ml")
        app.tap("Quitar lo añadido a mano")
        app.doesNotSee("Leche entera")
    }

    @Test
    fun `AC-56-1 creates edits and deletes a product`() {
        app.startWith(sampleProfile)
        app.tap("Casa")
        openSupplies()
        app.tap("Añadir producto")
        app.tap("Crear otro producto")
        app.write("Nombre", "Cera")
        app.tap("Perfumería")
        app.tap("Guardar")
        app.tap("Cera")
        app.sees("Editar producto")
        app.write("Nombre", "Cera de muebles")
        app.tap("Guardar")
        app.tap("Cera de muebles")
        app.tap("Borrar")
        app.sees("Añade lo que usas en casa", substring = true)
    }
}
