package foodies.data.label

internal class Letters(characters: String) {
    private val known = characters.split('\n')

    fun decode(steps: List<FloatArray>): String {
        val best = steps.map { scores -> scores.indices.maxBy(scores::get) }
        val space = steps.first().lastIndex
        return best.filterIndexed { index, option -> option > 0 && option != best.getOrNull(index - 1) }
            .joinToString("") { option -> if (option == space) " " else known.getOrElse(option - 1) { "" } }
            .trim()
    }
}
