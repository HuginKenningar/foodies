package foodies.rules

import kotlin.test.Test
import kotlin.test.assertEquals

class CriteriaTest {
    private val spec = "**R-01.** x\n- **AC-01.1** CUANDO\n- **AC-01.2** SI, como AC-01.1\n"

    @Test
    fun `finds the criterion without a test`() {
        val report = compareCriteria(spec, listOf("fun `AC-01-1 asks for the data`() {"))
        assertEquals(CriteriaReport(missing = listOf("AC-01.2"), unknown = emptyList()), report)
    }

    @Test
    fun `finds the test with an unknown criterion`() {
        val report = compareCriteria(spec, listOf("fun `AC-01-1 AC-01-2 works`()", "fun `AC-99-1 works`()"))
        assertEquals(CriteriaReport(missing = emptyList(), unknown = listOf("AC-99.1")), report)
    }

    @Test
    fun `accepts criteria of the manual test`() {
        val report = compareCriteria(spec, emptyList(), "| `AC-01.2` | AC-01.1 |")
        assertEquals(listOf("AC-01.1"), report.missing)
    }

    @Test
    fun `ignores criteria outside test names`() {
        val report = compareCriteria("- **AC-01.1** x", listOf("val a = \"AC-01-1\""))
        assertEquals(listOf("AC-01.1"), report.missing)
    }
}
