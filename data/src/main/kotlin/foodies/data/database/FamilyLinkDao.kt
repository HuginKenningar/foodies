package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyLinkDao {
    @Query("SELECT * FROM family_group")
    fun observeGroup(): Flow<FamilyGroupEntity?>

    @Query("SELECT * FROM sync_peer ORDER BY lastSyncSecond DESC")
    fun observePeers(): Flow<List<SyncPeerEntity>>

    @Query("UPDATE family_group SET sealedCode = :sealedCode")
    suspend fun saveCode(sealedCode: String?)

    @Query("UPDATE family_group SET memberId = :memberId")
    suspend fun saveMember(memberId: String?)

    @Upsert
    suspend fun savePeer(peer: SyncPeerEntity)

    @Query("DELETE FROM sync_peer")
    suspend fun deletePeers()

    @Transaction
    suspend fun changeCode(sealedCode: String) {
        saveCode(sealedCode)
        deletePeers()
    }

    @Transaction
    suspend fun leave() {
        saveCode(null)
        saveMember(null)
        deletePeers()
    }
}
