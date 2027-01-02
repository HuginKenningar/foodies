package foodies.domain.household

import foodies.domain.menu.Diet
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SyncMessagesTest {
    private val home = household("one", ana.copy(diet = Diet.VEGAN), leo)
        .setHome(ana.id, mondayLunch, isHome = false)
        .setHome(leo.id, mondayLunch.copy(meal = HomeMeal.DINNER), isHome = true)
        .remove(leo.id)
    private val shared = SharedRecords(home.device).updatedTo(mapOf(rice to "500", soap to "OUT")).updatedTo(mapOf(soap to "ñ".repeat(70_000)))
    private val changes = FamilyChanges(home.changes, shared.changes)

    private fun bytes(write: DataOutputStream.() -> Unit) =
        ByteArrayOutputStream().also { DataOutputStream(it).write() }.toByteArray()

    private fun greeting(counter: Long, device: String = "two", size: Int = 1) = bytes {
        writeUTF("one")
        writeUTF("")
        writeInt(size)
        writeLong(counter)
        writeUTF(device)
    }

    @Test
    fun `AC-41-5 AC-60-7 carries the family and what it shares`() {
        listOf(changes, FamilyChanges(), FamilyChanges(home.changes)).forEach {
            assertEquals(it, decodeChanges(it.encode()))
        }
        listOf(null, ana.id).forEach { member ->
            listOf(null, emptyMap(), shared.known).forEach { known ->
                val greeting = SyncGreeting(home.device, member, FamilyKnowledge(home.known, known))
                assertEquals(greeting, decodeGreeting(greeting.encode()))
            }
        }
    }

    @Test
    fun `AC-52-5 discards damaged messages`() {
        val message = FamilyChanges(home.changes, shared.updatedTo(mapOf(soap to "LOW")).changes).encode()
        val endOfHome = FamilyChanges(home.changes).encode().size
        (message.indices - endOfHome).forEach { assertNull(decodeChanges(message.copyOf(it))) }
        repeat(500) { seed ->
            val random = Random(seed)
            val damaged = message.copyOf()
            repeat(4) { damaged[random.nextInt(damaged.size)] = random.nextInt().toByte() }
            decodeChanges(damaged)
        }
    }

    @Test
    fun `AC-52-5 discards values out of range`() {
        assertEquals(mapOf(DeviceId("two") to 1L), decodeGreeting(greeting(counter = 1))?.known?.home)
        assertEquals(1L shl 53, decodeGreeting(greeting(counter = 1L shl 53))?.known?.home?.values?.single())
        assertNull(decodeGreeting(greeting(counter = 0)))
        assertNull(decodeGreeting(greeting(counter = (1L shl 53) + 1)))
        assertNull(decodeGreeting(greeting(counter = 1, size = -1)))
        assertNull(decodeGreeting(greeting(counter = 1, size = Int.MAX_VALUE)))
        assertEquals(200, decodeGreeting(greeting(1, "x".repeat(200)))?.known?.home?.keys?.single()?.value?.length)
        assertNull(decodeGreeting(greeting(1, "x".repeat(201))))
    }

    @Test
    fun `AC-52-5 discards an impossible date`() {
        val message = bytes {
            writeInt(0)
            writeInt(1)
            writeUTF("ana")
            writeLong(Long.MAX_VALUE)
            writeUTF("LUNCH")
            writeBoolean(true)
            writeLong(1)
            writeUTF("one")
        }
        assertNull(decodeChanges(message))
    }

    @Test
    fun `AC-52-5 discards a content with an impossible size`() {
        listOf(-1, 5).forEach { size ->
            val message = bytes {
                repeat(2) { writeInt(0) }
                writeInt(1)
                writeUTF("supply")
                writeUTF("1")
                writeLong(1)
                writeUTF("one")
                writeBoolean(true)
                writeInt(size)
                write(ByteArray(4))
            }
            assertNull(decodeChanges(message))
        }
    }
}
