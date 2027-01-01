package foodies.data.database

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import foodies.domain.exercise.ExerciseReturn
import foodies.domain.profile.Activity
import foodies.domain.profile.AppMode
import foodies.domain.profile.Body
import foodies.domain.profile.Profile
import foodies.domain.profile.Sex
import foodies.domain.profile.ThemeChoice
import java.time.LocalDate

internal const val ONLY_PROFILE = 0

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int,
    val mode: String,
    val exerciseReturn: String,
    val theme: String,
    @Embedded val body: BodyColumns?,
)

data class BodyColumns(
    val sex: String,
    val birthEpochDay: Long,
    val heightCm: Int,
    val activity: String,
    val isPregnantOrNursing: Boolean,
)

internal fun Profile.toEntity() = ProfileEntity(
    id = ONLY_PROFILE,
    mode = mode.name,
    exerciseReturn = exerciseReturn.name,
    theme = theme.name,
    body = body?.run { BodyColumns(sex.name, birthDate.toEpochDay(), heightCm, activity.name, isPregnantOrNursing) },
)

internal fun ProfileEntity.toProfile() = Profile(
    mode = AppMode.valueOf(mode),
    body = body?.toBody(),
    exerciseReturn = ExerciseReturn.valueOf(exerciseReturn),
    theme = ThemeChoice.valueOf(theme),
)

private fun BodyColumns.toBody() = Body(
    sex = Sex.valueOf(sex),
    birthDate = LocalDate.ofEpochDay(birthEpochDay),
    heightCm = heightCm,
    activity = Activity.valueOf(activity),
    isPregnantOrNursing = isPregnantOrNursing,
)
