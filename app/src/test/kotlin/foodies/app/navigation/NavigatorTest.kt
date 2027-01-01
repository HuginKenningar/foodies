package foodies.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigatorTest {
    private object Detail : NavKey

    private val stack = mutableListOf<NavKey>(Tab.TODAY)
    private val navigator = Navigator(stack)

    @Test
    fun `back from a tab returns to today and stays there`() {
        navigator.select(Tab.MENUS)
        navigator.select(Tab.HOME)
        navigator.back()
        navigator.back()
        assertEquals(listOf<NavKey>(Tab.TODAY), stack)
    }

    @Test
    fun `a detail keeps its tab selected`() {
        navigator.select(Tab.MENUS)
        navigator.open(Detail)
        assertEquals(Tab.MENUS, navigator.currentTab)
        navigator.back()
        assertEquals(listOf<NavKey>(Tab.TODAY, Tab.MENUS), stack)
    }

    @Test
    fun `selecting today closes everything else`() {
        navigator.select(Tab.PROFILE)
        navigator.open(Detail)
        navigator.select(Tab.TODAY)
        assertEquals(listOf<NavKey>(Tab.TODAY), stack)
    }
}
