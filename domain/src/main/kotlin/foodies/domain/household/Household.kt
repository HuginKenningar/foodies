package foodies.domain.household

data class AttendanceKey(val member: MemberId, val moment: MealMoment)

data class HouseholdChanges(
    val members: Map<MemberId, Versioned<Member?>> = emptyMap(),
    val attendance: Map<AttendanceKey, Versioned<Boolean>> = emptyMap(),
) {
    internal val all: List<Versioned<*>> get() = members.values + attendance.values

    fun mergedWith(other: HouseholdChanges) =
        HouseholdChanges(members.mergedWith(other.members), attendance.mergedWith(other.attendance))

    fun after(known: Map<DeviceId, Long>) = HouseholdChanges(members.after(known), attendance.after(known))
}

data class Household(val device: DeviceId, val changes: HouseholdChanges = HouseholdChanges()) {
    val members: List<Member> = changes.members.values.mapNotNull { it.value }.sortedBy { it.name.lowercase() }

    val known: Map<DeviceId, Long> get() = changes.all.latest()

    fun isHome(member: Member, moment: MealMoment): Boolean {
        val change = changes.attendance[AttendanceKey(member.id, moment)]
        return if (change == null) moment.usual in member.usualMeals else change.value
    }

    fun save(member: Member) = changeMember(member.id, member)

    fun remove(id: MemberId) = changeMember(id, null)

    fun setHome(id: MemberId, moment: MealMoment, isHome: Boolean) =
        merge(HouseholdChanges(attendance = mapOf(AttendanceKey(id, moment) to next(isHome))))

    fun merge(other: HouseholdChanges) = copy(changes = changes.mergedWith(other))

    private fun changeMember(id: MemberId, member: Member?) =
        merge(HouseholdChanges(members = mapOf(id to next(member))))

    private fun <T> next(value: T) = Versioned(value, Version(changes.all.nextCounter(), device))
}
