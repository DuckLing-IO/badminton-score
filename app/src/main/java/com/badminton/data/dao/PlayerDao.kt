package com.badminton.data.dao

import androidx.room.*
import com.badminton.data.entity.Player
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Insert
    suspend fun insert(player: Player): Long

    @Update
    suspend fun update(player: Player)

    @Delete
    suspend fun delete(player: Player)

    @Query("SELECT * FROM players WHERE isMe = 1 LIMIT 1")
    suspend fun getMe(): Player?

    @Query("SELECT * FROM players WHERE isMe = 0 ORDER BY createdAt DESC")
    fun getAllPlayers(): Flow<List<Player>>

    @Query("SELECT * FROM players WHERE id = :id")
    suspend fun getById(id: Long): Player?

    @Query("SELECT COUNT(*) FROM match_records WHERE teammateId = :playerId OR opponent1Id = :playerId OR opponent2Id = :playerId")
    suspend fun getMatchCountForPlayer(playerId: Long): Int
}
