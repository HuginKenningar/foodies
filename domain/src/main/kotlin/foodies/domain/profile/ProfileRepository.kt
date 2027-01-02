package foodies.domain.profile

import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    val profile: Flow<Profile?>

    suspend fun save(profile: Profile)
}
