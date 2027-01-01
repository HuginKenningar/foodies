package foodies.domain.pantry

import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import kotlinx.coroutines.flow.Flow

interface PantryRepository {
    val items: Flow<List<PantryItem>>

    suspend fun save(item: PantryItem)

    suspend fun delete(id: Long)

    suspend fun cook(meal: MealAtHome)

    suspend fun undoCooking(moment: MealMoment)
}
