package foodies.domain.household

import java.security.SecureRandom

interface Wire {
    fun send(frame: ByteArray)

    fun receive(): ByteArray
}

data class SyncResult(val device: DeviceId, val member: MemberId?, val changes: HouseholdChanges)

class SyncExchange(
    private val code: FamilyCode,
    private val member: MemberId?,
    private val household: Household,
    private val random: SecureRandom = SecureRandom(),
) {
    fun call(wire: Wire): SyncResult? {
        val cipher = openSession(wire) ?: return null
        wire.send(cipher.seal(greeting().encode()))
        val other = receiveGreeting(wire, cipher) ?: return null
        wire.send(cipher.seal(changesFor(other)))
        return receiveChanges(wire, cipher, other)
    }

    fun answer(wire: Wire): SyncResult? {
        val cipher = openSession(wire) ?: return null
        val other = receiveGreeting(wire, cipher) ?: return null
        wire.send(cipher.seal(greeting().encode()))
        val result = receiveChanges(wire, cipher, other) ?: return null
        wire.send(cipher.seal(changesFor(other)))
        return result
    }

    private fun openSession(wire: Wire): SyncCipher? {
        val ownId = ByteArray(SESSION_ID_BYTES).also(random::nextBytes)
        wire.send(ownId)
        val otherId = wire.receive()
        val isValid = otherId.size == SESSION_ID_BYTES && !otherId.contentEquals(ownId)
        return if (isValid) SyncCipher(code, ownId, otherId) else null
    }

    private fun greeting() = SyncGreeting(household.device, member, household.known)

    private fun changesFor(other: SyncGreeting) = household.changes.after(other.known).encode()

    private fun receiveGreeting(wire: Wire, cipher: SyncCipher): SyncGreeting? =
        cipher.open(wire.receive())?.let(::decodeGreeting)

    private fun receiveChanges(wire: Wire, cipher: SyncCipher, other: SyncGreeting): SyncResult? {
        val changes = cipher.open(wire.receive())?.let(::decodeChanges) ?: return null
        return SyncResult(other.device, other.member, changes)
    }
}
