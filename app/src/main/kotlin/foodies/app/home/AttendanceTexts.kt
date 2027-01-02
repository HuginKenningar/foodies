package foodies.app.home

import foodies.app.R
import foodies.domain.diary.MealSlot

internal class AttendanceTexts(val own: Int, val nobody: Int, val people: Int, val here: Int, val away: Int, val choose: Int)

private val lunchTexts = AttendanceTexts(
    own = R.string.own_attendance,
    nobody = R.string.nobody_home,
    people = R.string.eaters,
    here = R.string.eats_here,
    away = R.string.eats_away,
    choose = R.string.choose_eaters,
)
private val dinnerTexts = AttendanceTexts(
    own = R.string.own_dinner,
    nobody = R.string.nobody_dines,
    people = R.string.diners,
    here = R.string.dines_here,
    away = R.string.dines_away,
    choose = R.string.choose_diners,
)

internal val MealSlot.attendance: AttendanceTexts get() = if (this == MealSlot.DINNER) dinnerTexts else lunchTexts
