package foodies.domain.food

import kotlin.test.Test
import kotlin.test.assertEquals

class SearchTest {
    private val index = SearchIndex(
        listOf("Puré de plátano", "Plátano", "Piña en su jugo", "Jugo de piña", "Arroz"),
    ) { it }

    @Test
    fun `AC-15-1 finds an accented name without accents`() {
        assertEquals(listOf("Plátano", "Puré de plátano"), index.find("platano"))
        assertEquals(listOf("Plátano", "Puré de plátano"), index.find(" PLÁTANO "))
    }

    @Test
    fun `needs every word in any order`() {
        assertEquals(listOf("Jugo de piña", "Piña en su jugo"), index.find("jugo  pina"))
        assertEquals(emptyList(), index.find("jugo arroz"))
    }

    @Test
    fun `puts first the names that start with the query`() {
        assertEquals(listOf("Piña en su jugo", "Jugo de piña"), index.find("pina"))
    }

    @Test
    fun `returns everything in alphabetical order without a query`() {
        assertEquals(
            listOf("Arroz", "Jugo de piña", "Piña en su jugo", "Plátano", "Puré de plátano"),
            index.find(" "),
        )
    }
}
