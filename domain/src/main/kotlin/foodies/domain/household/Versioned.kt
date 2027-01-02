package foodies.domain.household

@JvmInline
value class DeviceId(val value: String)

data class Version(val counter: Long, val device: DeviceId) : Comparable<Version> {
    override fun compareTo(other: Version): Int = compareValuesBy(this, other, { it.counter }, { it.device.value })
}

data class Versioned<out T>(val value: T, val version: Version)

internal fun Collection<Versioned<*>>.latest(): Map<DeviceId, Long> =
    map { it.version }.sorted().associate { it.device to it.counter }

internal fun Collection<Versioned<*>>.nextCounter(): Long = (maxOfOrNull { it.version.counter } ?: 0) + 1

internal fun <K, T> Map<K, Versioned<T>>.after(known: Map<DeviceId, Long>): Map<K, Versioned<T>> =
    filterValues { it.version.counter > (known[it.version.device] ?: 0) }

internal fun <K, T> Map<K, Versioned<T>>.mergedWith(other: Map<K, Versioned<T>>): Map<K, Versioned<T>> =
    this + other.filter { (key, change) ->
        val mine = this[key]
        mine == null || change.version > mine.version
    }
