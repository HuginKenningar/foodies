package foodies.domain.backup

import kotlin.test.Test
import kotlin.test.assertEquals

class RestoreResultTest {
    @Test
    fun `AC-44-3 only one result changes the data`() {
        assertEquals(listOf(RestoreResult.DONE), RestoreResult.entries - RestoreResult.DAMAGED - RestoreResult.NEWER)
    }
}
