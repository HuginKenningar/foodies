package foodies.app

import android.app.Application
import foodies.data.DataContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FoodiesApplication : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val container: DataContainer by lazy { DataContainer(this) }

    override fun onCreate() {
        super.onCreate()
        val ready = container
        scope.launch { ready.loadCatalog() }
    }
}
