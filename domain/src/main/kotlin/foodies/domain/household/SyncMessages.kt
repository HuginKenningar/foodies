package foodies.domain.household

import foodies.domain.menu.Diet
import java.io.DataInputStream
import java.io.DataOutputStream
import java.time.LocalDate

private val orderedMeals = everyMeal.toList()

internal data class SyncGreeting(val device: DeviceId, val member: MemberId?, val known: FamilyKnowledge)

internal fun SyncGreeting.encode(): ByteArray = encoded {
    writeUTF(device.value)
    writeUTF(member?.value.orEmpty())
    writeKnown(known.home)
    known.shared?.let { writeKnown(it) }
}

internal fun decodeGreeting(bytes: ByteArray): SyncGreeting? = decoded(bytes) {
    SyncGreeting(
        device = DeviceId(readText()),
        member = readText().takeIf(String::isNotEmpty)?.let(::MemberId),
        known = FamilyKnowledge(home = readKnown(), shared = if (available() > 0) readKnown() else null),
    )
}

internal fun FamilyChanges.encode(): ByteArray = encoded {
    writeHome(home)
    if (shared.isNotEmpty()) writeAll(shared.entries) { (key, change) ->
        writeUTF(key.kind)
        writeUTF(key.id)
        writeVersion(change.version)
        writeContent(change.value)
    }
}

internal fun decodeChanges(bytes: ByteArray): FamilyChanges? = decoded(bytes) {
    FamilyChanges(
        home = readHome(),
        shared = if (available() > 0) readShared() else emptyMap(),
    )
}

private fun DataInputStream.readShared(): SharedChanges = readAll {
    val key = SharedKey(readText(), readText())
    val version = readVersion()
    key to Versioned(readContent(), version)
}.toMap()

private fun DataOutputStream.writeHome(home: HouseholdChanges) {
    writeAll(home.members.entries) { (id, change) ->
        writeUTF(id.value)
        writeVersion(change.version)
        writeMember(change.value)
    }
    writeAll(home.attendance.entries) { (key, change) ->
        writeUTF(key.member.value)
        writeLong(key.moment.date.toEpochDay())
        writeUTF(key.moment.meal.name)
        writeBoolean(change.value)
        writeVersion(change.version)
    }
}

private fun DataInputStream.readHome() = HouseholdChanges(
    members = readAll {
        val id = MemberId(readText())
        val version = readVersion()
        id to Versioned(readMember(id), version)
    }.toMap(),
    attendance = readAll {
        val member = MemberId(readText())
        val moment = MealMoment(LocalDate.ofEpochDay(readLong()), HomeMeal.valueOf(readText()))
        val isHome = readBoolean()
        AttendanceKey(member, moment) to Versioned(isHome, readVersion())
    }.toMap(),
)

private fun DataOutputStream.writeMember(member: Member?) {
    writeBoolean(member != null)
    if (member == null) return
    writeUTF(member.name)
    writeUTF(member.diet.name)
    orderedMeals.forEach { writeBoolean(it in member.usualMeals) }
}

private fun DataInputStream.readMember(id: MemberId): Member? {
    if (!readBoolean()) return null
    return Member(id, readText(), Diet.valueOf(readText()), orderedMeals.filter { readBoolean() }.toSet())
}
