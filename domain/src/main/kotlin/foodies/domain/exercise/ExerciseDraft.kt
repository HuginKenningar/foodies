package foodies.domain.exercise

data class ExerciseDraft(val name: String = "", val met: String = "") {
    val hasValidName: Boolean get() = name.isNotBlank()

    val hasValidMet: Boolean get() = parseMet(met) != null

    val intensity: Intensity? get() = Intensity.entries.find { it.met == parseMet(met) }

    fun toExercise(id: ExerciseId): Exercise? {
        val value = parseMet(met) ?: return null
        return if (hasValidName) Exercise(id, name.trim(), value) else null
    }
}

fun Exercise.toDraft() = ExerciseDraft(name, metText(met))

fun metText(met: Double): String = met.toString().removeSuffix(".0").replace('.', ',')
