package foodies.data.database

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import foodies.domain.household.AttendanceKey
import foodies.domain.household.DeviceId
import foodies.domain.household.HomeMeal
import foodies.domain.household.MealMoment
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.household.UsualMeal
import foodies.domain.household.Version
import foodies.domain.household.Versioned
import foodies.domain.menu.Diet
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.serialization.Serializable

private const val SEPARATOR = ","

data class VersionColumns(val counter: Long, val device: String)

@Serializable
data class MomentColumns(val epochDay: Long, val meal: String)

@Entity(tableName = "member")
data class MemberEntity(
    @PrimaryKey val id: String,
    val name: String?,
    val diet: String,
    val usualMeals: String,
    @Embedded val version: VersionColumns,
)

@Entity(tableName = "attendance", primaryKeys = ["memberId", "epochDay", "meal"])
data class AttendanceEntity(
    val memberId: String,
    @Embedded val moment: MomentColumns,
    val isHome: Boolean,
    @Embedded val version: VersionColumns,
)

@Entity(tableName = "planned_meal", primaryKeys = ["epochDay", "meal"])
@Serializable
data class PlannedMealEntity(
    @Embedded val moment: MomentColumns,
    val menuId: String?,
    val guests: Int,
    val isCooked: Boolean,
    @ColumnInfo(defaultValue = "") val otherDishes: String,
    @ColumnInfo(defaultValue = "") val choices: String,
    @ColumnInfo(defaultValue = "") val sizes: String,
    @ColumnInfo(defaultValue = "") val guestSizes: String,
)

@Entity(tableName = "family_group")
data class FamilyGroupEntity(
    @PrimaryKey val id: Int,
    val device: String,
    val sealedCode: String? = null,
    val memberId: String? = null,
)

@Entity(tableName = "sync_peer")
data class SyncPeerEntity(@PrimaryKey val device: String, val memberId: String?, val lastSyncSecond: Long)

internal fun Version.toColumns() = VersionColumns(counter, device.value)

internal fun VersionColumns.toVersion() = Version(counter, DeviceId(device))

internal fun MealMoment.toColumns() = MomentColumns(date.toEpochDay(), meal.name)

internal fun MomentColumns.toMoment() = MealMoment(LocalDate.ofEpochDay(epochDay), HomeMeal.valueOf(meal))

internal fun toEntity(id: MemberId, change: Versioned<Member?>): MemberEntity {
    val member = change.value ?: Member(id, name = "", usualMeals = emptySet())
    return MemberEntity(
        id = id.value,
        name = if (change.value == null) null else member.name,
        diet = member.diet.name,
        usualMeals = member.usualMeals.joinToString(SEPARATOR) { "${it.day.value}${it.meal.name}" },
        version = change.version.toColumns(),
    )
}

internal fun MemberEntity.toMember(): Member? = name?.let {
    Member(MemberId(id), it, Diet.valueOf(diet), usualMeals.split(SEPARATOR).filter(String::isNotEmpty).map(::usualMeal).toSet())
}

private fun usualMeal(text: String) = UsualMeal(DayOfWeek.of(text.take(1).toInt()), HomeMeal.valueOf(text.drop(1)))

internal fun toEntity(key: AttendanceKey, change: Versioned<Boolean>) =
    AttendanceEntity(key.member.value, key.moment.toColumns(), change.value, change.version.toColumns())

internal fun AttendanceEntity.toKey() = AttendanceKey(MemberId(memberId), moment.toMoment())
