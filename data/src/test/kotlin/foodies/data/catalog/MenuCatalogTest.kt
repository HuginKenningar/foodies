package foodies.data.catalog

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import foodies.data.database.toMenu
import foodies.domain.menu.CATALOG_MENUS
import foodies.domain.menu.menuCatalogProblems
import foodies.domain.menu.minimumMenusBySlot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MenuCatalogTest {
    private val assets = ApplicationProvider.getApplicationContext<Context>().assets
    private val foods = assets.readCatalogFoods().map { it.food }.associateBy { it.id.value }
    private val menus = assets.readCatalogMenus().map { it.toMenu(foods) }

    @Test
    fun `AC-30-1 has every menu and enough for each moment`() {
        assertEquals(CATALOG_MENUS, menus.size)
        minimumMenusBySlot.forEach { (slot, minimum) -> assertTrue(menus.count { slot in it.slots } >= minimum) }
    }

    @Test
    fun `AC-30-2 every menu has complete amounts and steps`() {
        assertEquals(emptyList(), menuCatalogProblems(menus))
    }
}
