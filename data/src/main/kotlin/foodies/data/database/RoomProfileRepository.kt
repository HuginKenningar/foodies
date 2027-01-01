package foodies.data.database

import foodies.domain.goal.Goal
import foodies.domain.goal.GoalRepository
import foodies.domain.profile.Profile
import foodies.domain.profile.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomProfileRepository(private val dao: ProfileDao) : ProfileRepository {
    override val profile: Flow<Profile?> = dao.observeProfile().map { it?.toProfile() }

    override suspend fun save(profile: Profile) = dao.upsert(profile.toEntity())
}

class RoomGoalRepository(private val dao: ProfileDao) : GoalRepository {
    override val goals: Flow<List<Goal>> = dao.observeGoals().map { rows -> rows.map(GoalEntity::toGoal) }

    override suspend fun save(goal: Goal) = dao.upsert(goal.toEntity())
}
