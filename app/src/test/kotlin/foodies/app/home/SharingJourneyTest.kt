package foodies.app.home

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import foodies.app.AppRobot
import foodies.app.FoodiesApplication
import foodies.app.MainActivity
import foodies.app.sampleProfile
import foodies.data.sync.FakeKeystore
import foodies.domain.household.DeviceId
import foodies.domain.household.FamilyCode
import foodies.domain.household.SyncPeer
import java.time.Instant
import kotlin.test.Test
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "es-w400dp-h2400dp-xhdpi")
class SharingJourneyTest {
    @get:Rule(order = 0)
    val keystore = FakeKeystore()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)
    private val application = ApplicationProvider.getApplicationContext<FoodiesApplication>()

    private fun openFamily() {
        app.startWith(sampleProfile)
        app.tap("Casa")
        app.tap("Familia")
    }

    private fun addAna() {
        app.tap("Añadir persona")
        app.write("Nombre", "Ana")
        app.tap("Guardar")
    }

    @Test
    fun `AC-41-6 AC-52-1 AC-52-4 creates a family and changes its code`() {
        openFamily()
        app.tap("Crear familia")
        app.sees("¿Cómo te llamas?")
        app.sees("Buscando los nombres de tu familia", substring = true)
        app.tap("Cerrar")
        app.doesNotSee("¿Cómo te llamas?")
        addAna()
        app.doesNotSee("Nombre")
        app.tap("Poner mi nombre")
        app.tapInSheet("Ana")
        app.sees("Este móvil es de Ana")
        runBlocking { application.container.family.record(SyncPeer(DeviceId("leo"), null, Instant.now())) }
        app.sees("Un móvil sin nombre:", substring = true)
        app.tap("Unir otro móvil")
        app.sees("Código de la familia")
        app.tap("Cerrar")
        app.tap("Cambiar el código")
        app.tap("Confirmar")
        app.sees("Este móvil es de Ana")
        app.tap("Dejar de compartir")
        app.tap("Confirmar")
        app.sees("Crear familia")
    }

    @Test
    fun `AC-52-7 AC-52-9 a linked phone asks the name and marks who eats at home`() {
        app.startWith(sampleProfile)
        runBlocking { application.container.family.useCode(FamilyCode.random()) }
        app.tap("Casa")
        app.write("Tu nombre", "Eva")
        app.tap("Guardar mi nombre")
        app.doesNotSee("¿Cómo te llamas?")
        app.tapBelow("Hoy", "Yo como en casa")
        app.sees("Nadie", substring = true)
        app.tapBelow("Hoy", "Yo como en casa")
        app.doesNotSee("Nadie", substring = true)
        app.tapBelow("Hoy", "Yo ceno en casa")
        app.sees("Nadie cena en casa")
    }

    @Test
    fun `AC-41-7 AC-52-6 joins by writing the code without the camera`() {
        openFamily()
        app.tap("Unirme a una familia")
        app.tap("Leer el código QR")
        app.sees("Sin permiso de cámara", substring = true)
        app.tap("Unirme")
        app.sees("Ese código no es correcto", substring = true)
        app.write("Código de la familia", FamilyCode.random().text)
        app.tap("Unirme")
        app.sees("¿Cómo te llamas?")
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.BAKLAVA])
    fun `AC-41-6 older phones share without asking for the network`() {
        openFamily()
        app.tap("Crear familia")
        app.sees("Buscando otros móviles", substring = true)
        app.doesNotSee("Falta el permiso", substring = true)
        app.doesNotSee("Dar permiso")
    }

    @Test
    fun `AC-52-1 joins with the camera`() {
        shadowOf(application).grantPermissions(Manifest.permission.CAMERA)
        openFamily()
        app.tap("Unirme a una familia")
        app.sees("Código de la familia")
        app.doesNotSee("Leer el código QR")
        app.tap("Cerrar")
        app.sees("Crear familia")
    }
}
