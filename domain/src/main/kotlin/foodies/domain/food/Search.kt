package foodies.domain.food

import java.text.Normalizer

private val diacritics = Regex("\\p{Mn}+")
private val spaces = Regex("\\s+")

fun normalizeForSearch(text: String): String =
    Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(diacritics, "").trim()

class SearchIndex<T>(items: List<T>, nameOf: (T) -> String) {
    private val entries = items.map { Entry(it, normalizeForSearch(nameOf(it))) }.sortedBy { it.name }

    fun find(query: String): List<T> {
        val words = normalizeForSearch(query).split(spaces).filter(String::isNotEmpty)
        return entries.filter { entry -> words.all(entry.name::contains) }
            .sortedByDescending { entry -> words.isNotEmpty() && entry.name.startsWith(words.first()) }
            .map { it.item }
    }

    private class Entry<T>(val item: T, val name: String)
}
