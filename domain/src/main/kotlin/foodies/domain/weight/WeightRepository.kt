package foodies.domain.weight

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface WeightRepository {
    val history: Flow<WeightHistory>

    suspend fun save(entry: WeightEntry)

    suspend fun delete(date: LocalDate)
}
