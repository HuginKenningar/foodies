package foodies.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foodies.domain.household.HouseholdRepository
import foodies.domain.household.Member
import foodies.domain.household.MemberId
import foodies.domain.household.UsualMeal
import foodies.presentation.common.toState
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MemberEditor(val member: Member, val isNew: Boolean) {
    val canSave: Boolean get() = member.name.isNotBlank()

    fun toggled(meal: UsualMeal): MemberEditor {
        val meals = member.usualMeals
        return copy(member = member.copy(usualMeals = if (meal in meals) meals - meal else meals + meal))
    }
}

data class FamilyState(val members: List<Member> = emptyList(), val editor: MemberEditor? = null)

class FamilyViewModel(
    private val household: HouseholdRepository,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {
    private val editor = MutableStateFlow<MemberEditor?>(null)

    val state: StateFlow<FamilyState> = combine(household.household, editor) { household, editor ->
        FamilyState(household.members, editor)
    }.toState(viewModelScope, FamilyState())

    fun add() {
        editor.value = MemberEditor(Member(MemberId(newId()), name = ""), isNew = true)
    }

    fun edit(member: Member) {
        editor.value = MemberEditor(member, isNew = false)
    }

    fun change(change: Member.() -> Member) = editor.update { it?.copy(member = it.member.change()) }

    fun toggle(meal: UsualMeal) = editor.update { it?.toggled(meal) }

    fun close() {
        editor.value = null
    }

    fun save() {
        val current = editor.value ?: return
        if (!current.canSave) return
        val member = current.member.copy(name = current.member.name.trim())
        viewModelScope.launch { household.change { it.save(member) } }
        close()
    }

    fun delete() {
        val id = (editor.value ?: return).member.id
        viewModelScope.launch { household.change { it.remove(id) } }
        close()
    }
}
