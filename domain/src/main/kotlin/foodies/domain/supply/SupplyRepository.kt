package foodies.domain.supply

import kotlinx.coroutines.flow.Flow

interface SupplyRepository {
    val supplies: Flow<List<Supply>>

    val suggestions: Flow<List<SupplySuggestion>>

    suspend fun save(supply: Supply)

    suspend fun delete(id: Long)
}
