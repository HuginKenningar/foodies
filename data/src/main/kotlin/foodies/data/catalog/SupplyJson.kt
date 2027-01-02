package foodies.data.catalog

import foodies.domain.supply.SupplySection
import foodies.domain.supply.SupplySuggestion
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class SupplyJson(val name: String, val section: String)

internal fun parseSupplySuggestions(json: String): List<SupplySuggestion> =
    Json.decodeFromString<List<SupplyJson>>(json).map {
        SupplySuggestion(it.name, SupplySection.valueOf(it.section.uppercase()))
    }
