package foodies.data.database

import foodies.domain.food.Amount
import foodies.domain.food.FoodRepository
import foodies.domain.product.Barcode
import foodies.domain.product.KnownProduct
import foodies.domain.product.ProductRepository
import kotlinx.coroutines.flow.first

class RoomProductRepository(private val dao: ProductDao, private val foods: FoodRepository) : ProductRepository {
    override suspend fun find(barcode: Barcode): KnownProduct? {
        val saved = dao.find(barcode.digits) ?: return null
        val food = foods.foods.first().find { it.id.value == saved.foodId }
        return food?.let { KnownProduct(it, Amount(saved.packMg), saved.label?.toLabel()) }
    }

    override suspend fun remember(barcode: Barcode, product: KnownProduct) =
        dao.save(
            ScannedProductEntity(
                barcode = barcode.digits,
                foodId = product.food.id.value,
                packMg = product.pack.milligrams,
                label = product.label?.toColumns(),
            ),
        )
}
