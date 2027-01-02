package foodies.domain.household

import foodies.domain.menu.Diet
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HouseholdTest {
    private val home = household("one", leo, ana)

    private fun Household.receive(other: Household) = merge(other.changes.after(known))

    @Test
    fun `AC-39-1 a member only needs a name`() {
        assertEquals(Diet.MEAT, leo.diet)
        assertEquals(14, leo.usualMeals.size)
        assertEquals(listOf(ana, leo), home.members)
    }

    @Test
    fun `AC-40-1 changes only one monday`() {
        val changed = home.setHome(ana.id, mondayLunch, isHome = false)
        assertFalse(changed.isHome(ana, mondayLunch))
        assertTrue(changed.isHome(leo, mondayLunch))
        assertTrue(changed.isHome(ana, mondayLunch.copy(date = sampleMonday.plusDays(7))))
        assertFalse(changed.isHome(ana, mondayLunch.copy(meal = HomeMeal.DINNER)))
        assertTrue(changed.setHome(ana.id, mondayLunch, isHome = true).isHome(ana, mondayLunch))
    }

    @Test
    fun `removes and renames a member`() {
        assertEquals(listOf(leo), home.remove(ana.id).members)
        assertEquals(listOf("leo", "Zoe"), home.save(ana.copy(name = "Zoe")).members.map { it.name })
    }

    @Test
    fun `AC-41-2 sends only what the other phone does not have`() {
        val other = Household(DeviceId("two")).receive(home)
        assertEquals(home.changes, other.changes)
        assertEquals(mapOf(DeviceId("one") to 2L), other.known)
        val changed = home.setHome(ana.id, mondayLunch, isHome = false)
        val pending = changed.changes.after(other.known)
        assertEquals(setOf(AttendanceKey(ana.id, mondayLunch)), pending.attendance.keys)
        assertTrue(pending.members.isEmpty())
        assertEquals(HouseholdChanges(), other.changes.after(changed.known))
    }

    @Test
    fun `AC-41-3 the latest change wins in both phones`() {
        val one = home.setHome(ana.id, mondayLunch, isHome = false)
        val two = Household(DeviceId("two")).receive(one).setHome(ana.id, mondayLunch, isHome = true)
        assertTrue(one.receive(two).isHome(ana, mondayLunch))
        assertTrue(two.receive(one).isHome(ana, mondayLunch))
    }

    @Test
    fun `AC-41-3 a tie is solved the same way in both phones`() {
        val one = home.setHome(ana.id, mondayLunch, isHome = true)
        val two = Household(DeviceId("two")).receive(home).setHome(ana.id, mondayLunch, isHome = false)
        assertFalse(one.receive(two).isHome(ana, mondayLunch))
        assertFalse(two.receive(one).isHome(ana, mondayLunch))
    }

    @Test
    fun `AC-41-4 passes on the changes of a third person`() {
        val cook = Household(DeviceId("cook")).receive(home)
        val third = Household(DeviceId("third")).receive(cook)
        assertEquals(home.changes, third.changes)
    }

    @Test
    fun `AC-41-3 any order of messages ends the same`() = repeat(50) { seed ->
        val random = Random(seed)
        val phones = MutableList(3) { household("phone-$it").receive(home) }
        repeat(30) {
            val index = random.nextInt(phones.size)
            phones[index] = when (random.nextInt(4)) {
                0 -> phones[index].setHome(listOf(ana, leo).random(random).id, mondayLunch, random.nextBoolean())
                1 -> phones[index].save(ana.copy(name = "Ana $it"))
                2 -> phones[index].remove(leo.id)
                else -> phones[index].receive(phones.random(random))
            }
        }
        val forward = phones.fold(phones[0]) { all, phone -> all.receive(phone) }.changes
        val backward = phones.reversed().fold(phones[2]) { all, phone -> all.merge(phone.changes) }.changes
        assertEquals(forward, backward)
        assertEquals(forward, forward.mergedWith(forward))
    }
}
