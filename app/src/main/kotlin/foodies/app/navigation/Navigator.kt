package foodies.app.navigation

import androidx.navigation3.runtime.NavKey

class Navigator(private val backStack: MutableList<NavKey>, private val start: Tab = Tab.TODAY) {
    init {
        if (backStack.first() != start) backStack[0] = start
    }

    val currentTab: Tab get() = backStack.filterIsInstance<Tab>().last()

    fun select(tab: Tab) {
        backStack.subList(1, backStack.size).clear()
        if (tab != start) backStack += tab
    }

    fun open(key: NavKey) {
        backStack += key
    }

    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}
