package foodies.domain.profile

import java.time.LocalDate

val heightRangeCm = 100..230
private const val MAX_AGE = 120L

data class BodyDraft(
    val sex: Sex? = null,
    val birthDate: LocalDate? = null,
    val height: String = "",
    val activity: Activity? = null,
    val isPregnantOrNursing: Boolean = false,
) {
    val hasValidHeight: Boolean get() = heightCm != null

    private val heightCm: Int? get() = height.trim().toIntOrNull()?.takeIf { it in heightRangeCm }

    fun hasValidBirthDate(today: LocalDate): Boolean = validBirthDate(today) != null

    private fun validBirthDate(today: LocalDate): LocalDate? =
        birthDate?.takeIf { it < today && it >= today.minusYears(MAX_AGE) }

    fun toBody(today: LocalDate): Body? {
        return Body(
            sex = sex ?: return null,
            birthDate = validBirthDate(today) ?: return null,
            heightCm = heightCm ?: return null,
            activity = activity ?: return null,
            isPregnantOrNursing = isPregnantOrNursing && sex == Sex.FEMALE,
        )
    }
}

fun Body.toDraft() = BodyDraft(sex, birthDate, heightCm.toString(), activity, isPregnantOrNursing)
