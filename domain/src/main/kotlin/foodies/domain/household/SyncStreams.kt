package foodies.domain.household

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.time.DateTimeException

private const val MAX_TEXT = 200
private const val MAX_COUNTER = 1L shl 53

internal fun DataOutputStream.writeVersion(version: Version) {
    writeLong(version.counter)
    writeUTF(version.device.value)
}

internal fun DataInputStream.readVersion(): Version {
    val counter = readLong()
    require(counter in 1..MAX_COUNTER)
    return Version(counter, DeviceId(readText()))
}

internal fun DataOutputStream.writeKnown(known: Map<DeviceId, Long>) =
    writeAll(known.entries) { (device, counter) -> writeVersion(Version(counter, device)) }

internal fun DataInputStream.readKnown(): Map<DeviceId, Long> =
    readAll { readVersion() }.associate { it.device to it.counter }

internal fun DataOutputStream.writeContent(content: String?) {
    writeBoolean(content != null)
    if (content == null) return
    val bytes = content.encodeToByteArray()
    writeInt(bytes.size)
    write(bytes)
}

internal fun DataInputStream.readContent(): String? {
    if (!readBoolean()) return null
    val size = readInt()
    require(size in 0..available())
    return ByteArray(size).also(::readFully).decodeToString()
}

internal fun DataInputStream.readText(): String = readUTF().also { require(it.length <= MAX_TEXT) }

internal fun <T> DataOutputStream.writeAll(items: Collection<T>, write: (T) -> Unit) {
    writeInt(items.size)
    items.forEach(write)
}

internal fun <T> DataInputStream.readAll(read: () -> T): List<T> {
    val size = readInt()
    require(size in 0..available())
    return List(size) { read() }
}

internal fun encoded(write: DataOutputStream.() -> Unit): ByteArray =
    ByteArrayOutputStream().also { DataOutputStream(it).write() }.toByteArray()

internal fun <T> decoded(bytes: ByteArray, read: DataInputStream.() -> T): T? = try {
    read(DataInputStream(ByteArrayInputStream(bytes)))
} catch (_: IOException) {
    null
} catch (_: IllegalArgumentException) {
    null
} catch (_: DateTimeException) {
    null
}
