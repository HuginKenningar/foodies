package foodies.data.database

import foodies.domain.supply.Supply
import foodies.domain.supply.SupplyRepository
import foodies.domain.supply.SupplySuggestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class RoomSupplyRepository(
    private val dao: SupplyDao,
    private val readSuggestions: () -> List<SupplySuggestion>,
) : SupplyRepository {
    override val supplies: Flow<List<Supply>> = dao.observeAll().map { rows -> rows.map(SupplyEntity::toSupply) }

    override val suggestions: Flow<List<SupplySuggestion>> = flow { emit(readSuggestions()) }.flowOn(Dispatchers.IO)

    override suspend fun save(supply: Supply) =
        dao.replace(supply.id, supply.toEntity().copy(id = supplyIdOf(supply.name)))

    override suspend fun delete(id: Long) = dao.delete(id)
}
