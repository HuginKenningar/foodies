package foodies.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object FoodsDestination : NavKey

@Serializable
data class FoodEditorDestination(val foodId: String? = null, val name: String = "") : NavKey
