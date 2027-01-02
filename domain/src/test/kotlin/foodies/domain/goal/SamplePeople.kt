package foodies.domain.goal

import foodies.domain.profile.Activity
import foodies.domain.profile.Body
import foodies.domain.profile.Sex
import foodies.domain.weight.Weight
import java.time.LocalDate

val sampleToday: LocalDate = LocalDate.of(2026, 3, 2)
val sampleWeight = Weight(70_000)
val sampleBody = Body(Sex.FEMALE, sampleToday.minusYears(40), heightCm = 165, Activity.LIGHT)
