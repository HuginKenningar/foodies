package foodies.app.profile

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.core.net.toUri
import foodies.app.AppRobot
import foodies.app.MainActivity
import foodies.app.sampleProfile
import foodies.app.sampleWeight
import java.io.File
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "es-w400dp-h2400dp-xhdpi")
class BackupJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app = AppRobot(compose)
    private val file = File.createTempFile("copy", ".db")

    private fun pick(uri: Uri?) {
        compose.waitForIdle()
        val request = shadowOf(compose.activity).nextStartedActivityForResult
        compose.runOnUiThread {
            val result = if (uri == null) Activity.RESULT_CANCELED else Activity.RESULT_OK
            compose.activity.activityResultRegistry.dispatchResult(request.requestCode, result, Intent().setData(uri))
        }
    }

    private fun save(uri: Uri?) {
        app.tap("Guardar una copia")
        app.sees("El archivo contiene datos de salud", substring = true)
        app.tap("Elegir dónde guardarla")
        pick(uri)
    }

    private fun restore(uri: Uri?) {
        app.tap("Restaurar una copia")
        app.sees("sustituyen a todos", substring = true)
        app.tap("Elegir archivo")
        pick(uri)
    }

    @Test
    fun `FOOD-S-10 AC-44-1 AC-44-2 AC-44-4 AC-44-5 AC-45-1 saves deletes and restores`() {
        app.startWith(sampleProfile, sampleWeight)
        app.tap("Perfil")
        app.sees("No hay ninguna copia", substring = true)
        save(null)
        save("content://missing/file".toUri())
        app.sees("No he podido guardar la copia", substring = true)
        save(file.toUri())
        app.sees("Copia guardada.")
        app.sees("Última copia:", substring = true)
        restore(File.createTempFile("other", ".txt").toUri())
        app.sees("Tus datos no han cambiado", substring = true)
        app.tap("Borrar todos mis datos")
        app.tapInSheet("Borrar")
        app.sees("¿Para qué quieres", substring = true)
        app.tap("Restaurar una copia")
        pick(null)
        app.tap("Restaurar una copia")
        pick(file.toUri())
        app.tap("Perfil")
        app.sees("Peso actual: 70 kg")
    }
}
