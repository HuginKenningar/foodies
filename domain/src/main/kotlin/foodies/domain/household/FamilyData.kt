package foodies.domain.household

data class FamilyKnowledge(val home: Map<DeviceId, Long>, val shared: Map<DeviceId, Long>? = null)

data class FamilyChanges(val home: HouseholdChanges = HouseholdChanges(), val shared: SharedChanges = emptyMap())

data class FamilyData(val home: Household, val shared: SharedRecords) {
    val known: FamilyKnowledge get() = FamilyKnowledge(home.known, shared.known)

    fun changesAfter(other: FamilyKnowledge) = FamilyChanges(
        home = home.changes.after(other.home),
        shared = if (other.shared == null) emptyMap() else shared.changes.after(other.shared),
    )

    fun merge(changes: FamilyChanges) = FamilyData(home.merge(changes.home), shared.merge(changes.shared))
}
