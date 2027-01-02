package foodies.app.home

import android.Manifest
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import foodies.app.AppRobot
import foodies.app.FoodiesApplication
import foodies.app.common.LocalShowsNutrition
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.food.Amount
import foodies.domain.food.FoodField
import foodies.domain.label.LabelReader
import foodies.domain.label.Photo
import foodies.domain.label.TextLine
import foodies.domain.product.Barcode
import foodies.domain.product.ProductCatalog
import foodies.domain.product.ProductLabel
import foodies.domain.product.ProductLookup
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private val table = listOf("100 g 80 g", "352 kcal 284 kcal", "Grasas 31 g 25 g", "Hidratos 0,9 g 0,7 g", "Proteínas 18 g 14 g")

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "es-w400dp-h2400dp-xhdpi")
class ProductCardTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app = AppRobot(compose)
    private val application = ApplicationProvider.getApplicationContext<FoodiesApplication>()
    private var showsNutrition = true
    private var photo: Photo? = Photo(1, 1, IntArray(1))
    private val lines = CompletableDeferred<List<TextLine>>()
    private val reader = object : LabelReader {
        override suspend fun read(photo: Photo) = lines.await()
    }

    @Before
    fun loadCatalog() = runBlocking { application.container.loadCatalog() }

    private fun scan(name: String, kcal: Double? = 120.0, grams: Double? = 250.0) {
        val macros = mapOf(FoodField.PROTEIN to 5.0, FoodField.CARBS to 20.0, FoodField.FAT to 2.0)
        val nutrients = if (kcal == null) emptyMap() else macros + (FoodField.KCAL to kcal)
        val label = ProductLabel(name, pack = grams?.let(Amount::ofGrams), nutrients = nutrients)
        val catalog = object : ProductCatalog {
            override suspend fun find(barcode: Barcode) = ProductLookup.Found(label)
        }
        compose.setContent {
            FoodiesTheme {
                CompositionLocalProvider(LocalShowsNutrition provides showsNutrition) {
                    PantryRoute(application.container, catalog, reader) { button, onPhoto ->
                        FoodiesButton(button, { onPhoto(photo) })
                    }
                }
            }
        }
        scanAgain()
    }

    private fun scanAgain() {
        app.tap("Escanear un producto")
        app.write("Número del código de barras", "96385074")
        app.tap("Buscar producto")
    }

    @Test
    fun `AC-53-1 AC-53-4 opens the card of the product and saves it as a food`() {
        scan("Zumbalina")
        app.sees("Por 100 g: 120 kcal", substring = true)
        app.sees("Datos de la etiqueta de «Zumbalina».")
        app.sees("cuenta como un alimento propio", substring = true)
        app.tap("Carne")
        app.tap("Guardar")
        app.doesNotSee("Guardar")
        app.tap("Zumbalina")
        app.sees("Datos de «Zumbalina», de tus alimentos.")
    }

    @Test
    fun `AC-53-12 asks in the card for what is missing`() {
        scan("Zumbalina", kcal = null, grams = null)
        app.sees("Faltan datos de la etiqueta", substring = true)
        app.sees("No sé cuánto trae el envase", substring = true)
        listOf("Calorías", "Proteínas", "Hidratos", "Grasas").forEach { app.write(it, "0") }
        app.doesNotSee("Faltan datos de la etiqueta", substring = true)
        app.write("Cantidad", "50")
        app.tap("Guardar")
        app.sees("50 g")
    }

    @Test
    fun `AC-53-12 does not ask for the nutrition when only meals are used`() {
        showsNutrition = false
        scan("Zumbalina", kcal = null)
        app.doesNotSee("Faltan datos de la etiqueta", substring = true)
        app.tap("Guardar")
        app.sees("250 g")
    }

    @Test
    fun `AC-53-14 AC-53-15 corrects the calories and remembers them`() {
        scan("Zumbalina", kcal = 40.0)
        app.sees("suman unas 118 kcal", substring = true)
        app.tap("Usar 118 kcal")
        app.doesNotSee("Usar 118 kcal")
        app.tap("Corregir los datos")
        app.write("Calorías", "119")
        app.tap("Guardar")
        app.doesNotSee("Guardar")
        scanAgain()
        app.sees("Por 100 g: 119 kcal", substring = true)
    }

    @Test
    fun `AC-53-13 keeps the product apart from the food`() {
        scan("Arroz redondo Sample", kcal = null)
        app.sees("cuenta como «Arroz redondo»", substring = true)
        app.tap("Guardarlo como alimento propio")
        app.sees("cuenta como un alimento propio", substring = true)
    }

    @Test
    fun `AC-62-1 AC-62-2 AC-62-3 fills the card with a photo`() {
        shadowOf(application).grantPermissions(Manifest.permission.CAMERA)
        scan("Zumbalina", kcal = null)
        app.tap("Leer la tabla del envase")
        app.sees("La foto se lee en tu móvil. No se envía ni se guarda.")
        app.tap("Hacer la foto")
        app.sees("Leyendo la tabla…")
        lines.complete(table.mapIndexed { row, text -> TextLine(text, 0f, 10f * text.length, row * 30f, 20f) })
        app.sees("Por 100 g: 352 kcal · 18 g prot. · 0,9 g hidr. · 31 g grasa")
    }

    @Test
    fun `AC-62-4 AC-62-5 explains what to do without a table or a camera`() {
        photo = null
        scan("Zumbalina")
        app.tap("Leer la tabla del envase")
        app.tap("Usar la cámara")
        compose.runOnUiThread {
            val request = shadowOf(compose.activity).lastRequestedPermission
            compose.activity.activityResultRegistry.dispatchResult(request.requestCode, Activity.RESULT_CANCELED, null)
        }
        app.sees("Puedes escribir los datos en la ficha", substring = true)
        app.tap("Cerrar")
        shadowOf(application).grantPermissions(Manifest.permission.CAMERA)
        app.tap("Leer la tabla del envase")
        app.tap("Hacer la foto")
        app.sees("No he encontrado la tabla", substring = true)
        app.tap("Cerrar")
        app.sees("Por 100 g: 120 kcal", substring = true)
    }
}
