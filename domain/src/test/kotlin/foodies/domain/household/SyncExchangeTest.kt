package foodies.domain.household

import java.util.concurrent.CompletableFuture
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SyncExchangeTest {
    private val code = FamilyCode.random()
    private val cook = familyOf(household("cook", leo), soap to "secret-soap")
    private val anaPhone = familyOf(household("ana", ana).setHome(ana.id, mondayLunch, isHome = false), rice to "500")
    private val frames = mutableListOf<ByteArray>()

    private val FamilyData.all get() = FamilyChanges(home.changes, shared.changes)

    private class QueueWire(
        private val outgoing: LinkedBlockingQueue<ByteArray>,
        private val incoming: LinkedBlockingQueue<ByteArray>,
        private val change: (ByteArray) -> ByteArray,
    ) : Wire {
        override fun send(frame: ByteArray) {
            outgoing.add(change(frame))
        }

        override fun receive(): ByteArray = incoming.poll(200, TimeUnit.MILLISECONDS) ?: ByteArray(0)
    }

    private fun exchange(
        caller: SyncExchange,
        answerer: SyncExchange,
        change: (ByteArray) -> ByteArray = { it },
    ): Pair<SyncResult?, SyncResult?> {
        val first = LinkedBlockingQueue<ByteArray>()
        val second = LinkedBlockingQueue<ByteArray>()
        val answer = CompletableFuture.supplyAsync { answerer.answer(QueueWire(second, first) { it.also(frames::add) }) }
        val call = caller.call(QueueWire(first, second, change))
        return call to answer.get()
    }

    private fun damaging(position: Int): (ByteArray) -> ByteArray {
        var count = 0
        return { frame -> if (count++ == position) frame.copyOf().also { it[0] = (it[0] + 1).toByte() } else frame }
    }

    private class Replay(private val recorded: List<ByteArray>) : Wire {
        private var next = 0
        val sent = mutableListOf<ByteArray>()

        override fun send(frame: ByteArray) {
            sent += frame
        }

        override fun receive() = recorded[next++]
    }

    @Test
    fun `AC-41-1 AC-60-1 both phones end with the same family`() {
        val (received, sent) = exchange(SyncExchange(code, ana.id, anaPhone), SyncExchange(code, null, cook))
        assertEquals(SyncResult(cook.home.device, null, cook.all), received)
        assertEquals(SyncResult(anaPhone.home.device, ana.id, anaPhone.all), sent)
        val both = cook.merge(anaPhone.all)
        assertEquals(both.all, anaPhone.merge(cook.all).all)
        assertFalse(both.home.isHome(ana, mondayLunch))
        val (nothing) = exchange(SyncExchange(code, null, both), SyncExchange(code, null, anaPhone.merge(cook.all)))
        assertEquals(FamilyChanges(), nothing?.changes)
    }

    @Test
    fun `AC-52-2 AC-52-4 shares nothing with another code`() {
        val stranger = SyncExchange(FamilyCode.random(), ana.id, anaPhone)
        assertEquals(null to null, exchange(stranger, SyncExchange(code, null, cook)))
        assertEquals(1, frames.size)
        assertEquals(null to null, exchange(SyncExchange(code, null, cook), stranger))
    }

    @Test
    fun `AC-52-3 never sends names in the clear`() {
        exchange(SyncExchange(code, null, anaPhone), SyncExchange(code, leo.id, cook))
        assertEquals(3, frames.size)
        assertTrue(frames.none { frame -> listOf("leo", "cook", "secret").any { it in frame.decodeToString() } })
        assertNotEquals(frames[1].toList(), frames[2].toList())
    }

    @Test
    fun `AC-52-5 discards an altered exchange`() {
        val caller = SyncExchange(code, null, anaPhone)
        val answerer = SyncExchange(code, null, cook)
        assertEquals(null to null, exchange(caller, answerer, damaging(1)))
        assertNull(exchange(caller, answerer, damaging(2)).second)
        assertEquals(null to null, exchange(caller, answerer, damaging(0)))
        assertEquals(null to null, exchange(caller, answerer) { it.copyOf(it.size - 1) })
    }

    @Test
    fun `AC-52-2 rejects a repeated exchange and its own echo`() {
        val recorded = mutableListOf<ByteArray>()
        exchange(SyncExchange(code, null, anaPhone), SyncExchange(code, null, cook)) { it.also(recorded::add) }
        val replay = Replay(recorded)
        assertNull(SyncExchange(code, null, cook).answer(replay))
        assertEquals(1, replay.sent.size)
        val echo = object : Wire {
            private val frames = LinkedBlockingQueue<ByteArray>()

            override fun send(frame: ByteArray) {
                frames.add(frame)
            }

            override fun receive(): ByteArray = frames.remove()
        }
        assertNull(SyncExchange(code, null, cook).call(echo))
    }

    @Test
    fun `AC-52-5 discards an authentic but meaningless message`() {
        val ownId = ByteArray(SESSION_ID_BYTES) { 7 }
        lateinit var cipher: SyncCipher
        val frames = ArrayDeque<ByteArray>()
        val wire = object : Wire {
            override fun send(frame: ByteArray) {
                if (frames.isNotEmpty()) return
                cipher = SyncCipher(code, ownId, frame)
                frames += ownId
                frames += cipher.seal(SyncGreeting(DeviceId("odd"), null, FamilyKnowledge(emptyMap())).encode())
                frames += cipher.seal(byteArrayOf(1))
            }

            override fun receive() = frames.removeFirst()
        }
        assertNull(SyncExchange(code, null, cook).call(wire))
    }

    @Test
    fun `numbers every message of a session`() {
        val (one, two) = ByteArray(16) { 1 } to ByteArray(16) { 2 }
        val sender = SyncCipher(code, one, two)
        val receiver = SyncCipher(code, two, one)
        val messages = List(2) { sender.seal("same".encodeToByteArray()) }
        assertNotEquals(messages[0].toList(), messages[1].toList())
        assertEquals("same", receiver.open(messages[0])?.decodeToString())
        assertNull(receiver.open(messages[0]))
        assertNull(SyncCipher(code, one, two).open(messages[0]))
    }
}
