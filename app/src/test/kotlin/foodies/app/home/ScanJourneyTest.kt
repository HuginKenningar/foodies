package foodies.app.home

import android.Manifest
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import foodies.app.AppRobot
import foodies.app.FoodiesApplication
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.food.Amount
import foodies.domain.food.FoodField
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

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "es-w400dp-h2400dp-xhdpi")
class ScanJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app = AppRobot(compose)
    private val application = ApplicationProvider.getApplicationContext<FoodiesApplication>()
    private var answer: ProductLookup = ProductLookup.Missing
    private val gate = CompletableDeferred<Unit>()
    private val catalog = object : ProductCatalog {
        override suspend fun find(barcode: Barcode): ProductLookup {
            gate.await()
            return answer
        }
    }

    @Before
    fun loadCatalog() = runBlocking { application.container.loadCatalog() }

    private fun found(name: String, grams: Double, nutrients: Map<FoodField, Double> = emptyMap()) {
        answer = ProductLookup.Found(ProductLabel(name, pack = Amount.ofGrams(grams), nutrients = nutrients))
    }

    private fun openPantry() {
        gate.complete(Unit)
        showPantry()
    }

    private fun showPantry() =
        compose.setContent { FoodiesTheme { PantryRoute(application.container, catalog) } }

    private fun denyCamera() = compose.runOnUiThread {
        val request = shadowOf(compose.activity).lastRequestedPermission
        compose.activity.activityResultRegistry.dispatchResult(request.requestCode, Activity.RESULT_CANCELED, null)
    }

    private fun scan(code: String) {
        app.tap("Escanear un producto")
        app.write("Número del código de barras", code)
        app.tap("Buscar producto")
    }

    @Test
    fun `AC-53-1 AC-53-2 AC-53-6 AC-53-8 adds a product and recognises it later`() {
        found("Arroz redondo Sample", grams = 1000.0)
        openPantry()
        app.tap("Escanear un producto")
        app.sees("se envía solo ese número", substring = true)
        app.tap("Usar la cámara")
        denyCamera()
        app.sees("Sin permiso de cámara", substring = true)
        app.tap("Cerrar")
        scan("3017620422004")
        app.sees("Ese número no es un código válido", substring = true)
        app.write("Número del código de barras", "3017620422003")
        app.tap("Buscar producto")
        app.sees("He leído «Arroz redondo Sample»", substring = true)
        app.sees("Datos de Open Food Facts", substring = true)
        app.tap("Arroz redondo")
        app.tap("Guardar")
        app.sees("1000", substring = true)
        answer = ProductLookup.Unavailable
        scan("3017620422003")
        app.sees("1000")
        app.tap("No es este alimento")
        app.sees("No he podido consultar Open Food Facts", substring = true)
    }

    @Test
    fun `AC-53-3 chooses by hand a product that is missing`() {
        openPantry()
        scan("96385074")
        app.sees("Este producto no aparece", substring = true)
        app.write("Buscar alimento", "arroz redondo")
        app.tap("Arroz redondo")
        app.write("Cantidad", "500")
        app.tap("Guardar")
        app.sees("500", substring = true)
    }

    @Test
    fun `AC-53-1 tells that it is searching`() {
        showPantry()
        scan("96385074")
        app.sees("Buscando el producto…")
        gate.complete(Unit)
        app.sees("Este producto no aparece", substring = true)
    }

    @Test
    fun `AC-53-4 creates the food of the label`() {
        val nutrients = mapOf(
            FoodField.KCAL to 120.0, FoodField.PROTEIN to 5.0, FoodField.CARBS to 20.0, FoodField.FAT to 2.0,
        )
        found("Zumbalina", grams = 250.0, nutrients = nutrients)
        openPantry()
        scan("96385074")
        app.tap("No está: crear alimento")
        app.tap("Guardar")
        app.write("Cantidad", "200")
        app.tap("Guardar")
        app.sees("Zumbalina")
    }

    @Test
    fun `AC-53-1 opens the camera to read the code`() {
        shadowOf(application).grantPermissions(Manifest.permission.CAMERA)
        openPantry()
        app.tap("Escanear un producto")
        app.sees("Número del código de barras")
        app.doesNotSee("Usar la cámara")
    }

    @Test
    fun `AC-35-2 AC-53-9 shows the calories of the label in the pantry`() {
        val nutrients = mapOf(
            FoodField.KCAL to 345.0, FoodField.PROTEIN to 6.5, FoodField.CARBS to 77.0, FoodField.FAT to 0.8,
        )
        found("Arroz redondo Sample", grams = 1000.0, nutrients = nutrients)
        openPantry()
        scan("3017620422003")
        app.tap("Arroz", substring = true)
        app.sees("Por 100 g: 345 kcal · 6,5 g prot. · 77 g hidr. · 0,8 g grasa")
        app.sees("En total: 3.450 kcal", substring = true)
        app.sees("Datos de la etiqueta de «Arroz redondo Sample».")
    }

    @Test
    fun `AC-53-10 explains how to focus and keeps focusing`() {
        shadowOf(application).grantPermissions(Manifest.permission.CAMERA)
        openPantry()
        app.tap("Escanear un producto")
        app.sees("aleja el móvil", substring = true)
        compose.mainClock.advanceTimeBy(5_000)
        app.sees("Número del código de barras")
    }
}
