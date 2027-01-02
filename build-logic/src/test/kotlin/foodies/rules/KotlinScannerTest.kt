package foodies.rules

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinScannerTest {
    @Test
    fun `finds line and block comments with their lines`() {
        val source = "val a = 1 // one\n/* two\n */ val b = 2\n"
        assertEquals(listOf(1, 2), scanKotlin(source).commentLines)
    }

    @Test
    fun `ignores slashes inside strings and characters`() {
        val source = """val a = "https://x" + '"' + "\"//" """
        assertEquals(emptyList(), scanKotlin(source).commentLines)
    }

    @Test
    fun `ignores slashes inside raw strings`() {
        val quotes = "\"\"\""
        assertEquals(emptyList(), scanKotlin("val a = ${quotes}a \" // b$quotes").commentLines)
    }

    @Test
    fun `finds a comment after a raw string that ends with a quote`() {
        val quotes = "\"\"\""
        assertEquals(listOf(1), scanKotlin("val a = ${quotes}b\"$quotes // c").commentLines)
    }

    @Test
    fun `returns the literals with their line`() {
        val source = "val a = \"one\"\nval b = \"two\""
        assertEquals(listOf(Literal(1, "one"), Literal(2, "two")), scanKotlin(source).literals)
    }

    @Test
    fun `finds comments after a template with nested quotes`() {
        val source = "val a = \"x \${f(\"y\")} z\" // c"
        assertEquals(listOf(1), scanKotlin(source).commentLines)
    }
}
