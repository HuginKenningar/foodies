package foodies.domain.household

import foodies.domain.menu.Diet
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.time.DateTimeException
import java.time.LocalDate

private const val MAX_TEXT = 200
private const val MAX_COUNTER = 1L shl 53
private val orderedMeals = everyMeal.toList()

internal data class SyncGreeting(val device: DeviceId, val member: MemberId?, val known: Map<DeviceId, Long>)

internal fun SyncGreeting.encode(): ByteArray = encoded {
    writeUTF(device.value)
    writeUTF(member?.value.orEmpty())
    writeAll(known.entries) { (device, counter) -> writeVersion(Version(counter, device)) }
}

internal fun decodeGreeting(bytes: ByteArray): SyncGreeting? = decoded(bytes) {
    SyncGreeting(
        device = DeviceId(readText()),
        member = readText().takeIf(String::isNotEmpty)?.let(::MemberId),
        known = readAll { readVersion() }.associate { it.device to it.counter },
    )
}

internal fun HouseholdChanges.encode(): ByteArray = encoded {
    writeAll(members.entries) { (id, change) ->
        writeUTF(id.value)
        writeVersion(change.version)
        writeMember(change.value)
    }
    writeAll(attendance.entries) { (key, change) ->
        writeUTF(key.member.value)
        writeLong(key.moment.date.toEpochDay())
        writeUTF(key.moment.meal.name)
        writeBoolean(change.value)
        writeVersion(change.version)
    }
}

internal fun decodeChanges(bytes: ByteArray): HouseholdChanges? = decoded(bytes) {
    HouseholdChanges(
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
}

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

private fun DataOutputStream.writeVersion(version: Version) {
    writeLong(version.counter)
    writeUTF(version.device.value)
}

private fun DataInputStream.readVersion(): Version {
    val counter = readLong()
    require(counter in 1..MAX_COUNTER)
    return Version(counter, DeviceId(readText()))
}

private fun DataInputStream.readText(): String = readUTF().also { require(it.length <= MAX_TEXT) }

private fun <T> DataOutputStream.writeAll(items: Collection<T>, write: (T) -> Unit) {
    writeInt(items.size)
    items.forEach(write)
}

private fun <T> DataInputStream.readAll(read: () -> T): List<T> {
    val size = readInt()
    require(size in 0..available())
    return List(size) { read() }
}

private fun encoded(write: DataOutputStream.() -> Unit): ByteArray =
    ByteArrayOutputStream().also { DataOutputStream(it).write() }.toByteArray()

private fun <T> decoded(bytes: ByteArray, read: DataInputStream.() -> T): T? = try {
    read(DataInputStream(ByteArrayInputStream(bytes)))
} catch (_: IOException) {
    null
} catch (_: IllegalArgumentException) {
    null
} catch (_: DateTimeException) {
    null
}
