package foodies.data.shared

import foodies.domain.household.SharedKey
import java.time.DateTimeException
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

private val json = Json { encodeDefaults = true }

internal class SharedTable<T : Any>(
    val kind: String,
    private val serializer: KSerializer<T>,
    private val idOf: (T) -> String,
    private val check: (T) -> Unit,
    private val storage: Storage<T>,
) {
    class Storage<T>(
        val read: suspend () -> List<T>,
        val save: suspend (T) -> Unit,
        val delete: (suspend (String) -> Unit)? = null,
    )

    val keepsDeleted: Boolean get() = storage.delete == null

    suspend fun contents(): Map<SharedKey, String> =
        storage.read().associate { SharedKey(kind, idOf(it)) to json.encodeToString(serializer, it) }

    fun canRead(id: String, content: String?): Boolean =
        if (content == null) !keepsDeleted else decode(id, content) != null

    suspend fun apply(id: String, content: String?) {
        if (content == null) storage.delete?.invoke(id) else decode(id, content)?.let { storage.save(it) }
    }

    private fun decode(id: String, content: String): T? = try {
        json.decodeFromString(serializer, content)
            .takeIf { idOf(it) == id && json.encodeToString(serializer, it) == content }
            ?.also(check)
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: DateTimeException) {
        null
    }
}
