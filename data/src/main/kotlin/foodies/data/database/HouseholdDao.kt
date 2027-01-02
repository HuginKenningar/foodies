package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import foodies.domain.household.DeviceId
import foodies.domain.household.Household
import foodies.domain.household.HouseholdChanges
import foodies.domain.household.MealMoment
import foodies.domain.household.MemberId
import foodies.domain.household.PlannedMeal
import foodies.domain.household.Versioned
import kotlinx.coroutines.flow.Flow

@Dao
interface HouseholdDao {
    @Query("SELECT * FROM family_group")
    fun observeGroup(): Flow<FamilyGroupEntity?>

    @Query("SELECT * FROM member")
    fun observeMembers(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM attendance")
    fun observeAttendance(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM planned_meal")
    fun observePlans(): Flow<List<PlannedMealEntity>>

    @Query("SELECT * FROM family_group")
    suspend fun group(): FamilyGroupEntity

    @Query("SELECT * FROM member")
    suspend fun members(): List<MemberEntity>

    @Query("SELECT * FROM attendance")
    suspend fun attendance(): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun createGroup(group: FamilyGroupEntity)

    @Upsert
    suspend fun saveMembers(members: List<MemberEntity>)

    @Upsert
    suspend fun saveAttendance(attendance: List<AttendanceEntity>)

    @Query("SELECT * FROM planned_meal WHERE epochDay = :epochDay AND meal = :meal")
    suspend fun plan(epochDay: Long, meal: String): PlannedMealEntity?

    @Upsert
    suspend fun savePlan(plan: PlannedMealEntity)

    @Transaction
    suspend fun changePlan(moment: MealMoment, transform: (PlannedMeal) -> PlannedMeal) {
        val saved = plan(moment.date.toEpochDay(), moment.meal.name)
        savePlan(transform(saved?.toPlan() ?: PlannedMeal(moment)).toEntity())
    }

    @Transaction
    suspend fun change(transform: (Household) -> Household) {
        val current = householdOf(group(), members(), attendance())
        val changed = transform(current).changes
        saveMembers((changed.members.entries - current.changes.members.entries).map { toEntity(it.key, it.value) })
        saveAttendance((changed.attendance.entries - current.changes.attendance.entries).map { toEntity(it.key, it.value) })
    }
}

internal fun householdOf(
    group: FamilyGroupEntity,
    members: List<MemberEntity>,
    attendance: List<AttendanceEntity>,
): Household {
    val memberChanges = members.associate { MemberId(it.id) to Versioned(it.toMember(), it.version.toVersion()) }
    val attendanceChanges = attendance.associate { it.toKey() to Versioned(it.isHome, it.version.toVersion()) }
    return Household(DeviceId(group.device), HouseholdChanges(memberChanges, attendanceChanges))
}
