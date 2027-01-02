package foodies.domain.household

import kotlinx.coroutines.flow.Flow

data class SharedKey(val kind: String, val id: String)

typealias SharedChanges = Map<SharedKey, Versioned<String?>>

data class SharedRecords(val device: DeviceId, val changes: SharedChanges = emptyMap()) {
    val contents: Map<SharedKey, String> = changes.mapNotNull { (key, change) -> change.value?.let { key to it } }.toMap()

    val known: Map<DeviceId, Long> get() = changes.values.latest()

    fun updatedTo(current: Map<SharedKey, String>): SharedRecords {
        val version = Version(changes.values.nextCounter(), device)
        val saved = current.filter { (key, content) -> contents[key] != content }
        val removed = contents.keys - current.keys
        return merge(saved.mapValues { Versioned(it.value, version) } + removed.associateWith { Versioned(null, version) })
    }

    fun merge(other: SharedChanges) = copy(changes = changes.mergedWith(other))
}

interface SharedRepository {
    val records: Flow<SharedRecords>

    fun readable(changes: SharedChanges): SharedChanges

    suspend fun merge(changes: SharedChanges)
}
