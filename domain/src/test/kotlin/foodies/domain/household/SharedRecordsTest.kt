package foodies.domain.household

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedRecordsTest {
    private val one = DeviceId("one")
    private val two = DeviceId("two")
    private val mine = SharedRecords(one).updatedTo(mapOf(rice to "500"))

    private fun SharedRecords.receive(other: SharedRecords) = merge(other.changes.after(known))

    @Test
    fun `AC-60-1 numbers only what changed`() {
        assertEquals(mapOf(rice to Versioned("500", Version(1, one))), mine.changes)
        assertEquals(mine, mine.updatedTo(mapOf(rice to "500")))
        val more = mine.updatedTo(mapOf(rice to "500", soap to "LOW"))
        assertEquals(setOf(soap), (more.changes.after(mine.known)).keys)
        val less = more.updatedTo(mapOf(soap to "LOW"))
        assertEquals(mapOf(rice to Versioned(null, Version(3, one))), less.changes.after(more.known))
        assertEquals(less, less.updatedTo(mapOf(soap to "LOW")))
        assertEquals(mapOf(soap to "LOW"), less.contents)
    }

    @Test
    fun `AC-60-2 joining keeps what both phones had`() {
        val other = SharedRecords(two).updatedTo(mapOf(soap to "OUT"))
        val both = mapOf(rice to "500", soap to "OUT")
        assertEquals(both, mine.receive(other).contents)
        assertEquals(both, other.receive(mine).contents)
    }

    @Test
    fun `AC-60-5 the latest change wins in both phones`() {
        val other = SharedRecords(two).receive(mine).updatedTo(mapOf(rice to "200"))
        assertEquals(mapOf(rice to "200"), mine.receive(other).contents)
        val removed = mine.receive(other).updatedTo(emptyMap())
        assertTrue(other.receive(removed).contents.isEmpty())
        val tied = mine.updatedTo(mapOf(rice to "100"))
        assertEquals(tied.receive(other).changes, other.receive(tied).changes)
    }

    @Test
    fun `AC-60-7 a phone that does not share the rest gets nothing of it`() {
        val family = familyOf(household("one", ana), rice to "500")
        assertEquals(FamilyChanges(family.home.changes), family.changesAfter(FamilyKnowledge(emptyMap())))
        val all = family.changesAfter(FamilyKnowledge(emptyMap(), emptyMap()))
        assertEquals(FamilyChanges(family.home.changes, family.shared.changes), all)
        val other = familyOf(Household(two)).merge(all)
        assertEquals(family.known, other.known)
        assertEquals(FamilyChanges(), family.changesAfter(other.known))
    }
}
