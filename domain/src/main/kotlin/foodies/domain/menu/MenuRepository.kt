package foodies.domain.menu

import kotlinx.coroutines.flow.Flow

interface MenuRepository {
    val menus: Flow<List<Menu>>

    suspend fun saveCustom(menu: Menu)

    suspend fun deleteCustom(id: MenuId)
}
