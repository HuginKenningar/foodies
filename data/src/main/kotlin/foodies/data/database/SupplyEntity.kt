package foodies.data.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplySection
import kotlinx.serialization.Serializable

@Entity(tableName = "supply")
@Serializable
data class SupplyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    val section: String,
    val stock: String,
)

internal fun Supply.toEntity() = SupplyEntity(id, name, section.name, stock.name)

internal fun SupplyEntity.toSupply() = Supply(id, name, SupplySection.valueOf(section), Stock.valueOf(stock))
