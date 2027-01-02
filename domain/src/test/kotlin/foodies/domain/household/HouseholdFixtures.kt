package foodies.domain.household

import java.time.DayOfWeek
import java.time.LocalDate

val sampleMonday: LocalDate = LocalDate.of(2026, 3, 2)
val mondayLunch = MealMoment(sampleMonday, HomeMeal.LUNCH)
val ana = Member(MemberId("ana"), "Ana", usualMeals = setOf(UsualMeal(DayOfWeek.MONDAY, HomeMeal.LUNCH)))
val leo = Member(MemberId("leo"), "leo")

fun household(device: String = "one", vararg members: Member) =
    members.fold(Household(DeviceId(device))) { household, member -> household.save(member) }

val rice = SharedKey("pantry", "1")
val soap = SharedKey("supply", "2")

fun familyOf(home: Household, vararg contents: Pair<SharedKey, String>) =
    FamilyData(home, SharedRecords(home.device).updatedTo(contents.toMap()))
