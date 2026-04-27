package com.badminton.data.dao

import androidx.room.*
import com.badminton.data.entity.MatchRecord
import com.badminton.data.entity.MatchWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchRecordDao {
    @Insert
    suspend fun insert(match: MatchRecord): Long

    @Delete
    suspend fun delete(match: MatchRecord)

    @Delete
    suspend fun deleteMatches(matches: List<MatchRecord>)

    @Query("SELECT * FROM match_records WHERE id = :id")
    suspend fun getById(id: Long): MatchRecord?

    @Transaction
    @Query("SELECT * FROM match_records WHERE id = :id")
    suspend fun getMatchWithDetailsById(id: Long): MatchWithDetails?

    @Transaction
    @Query("SELECT * FROM match_records WHERE matchDate BETWEEN :start AND :end ORDER BY matchDate DESC")
    fun getMatchesWithDetailsInRange(start: Long, end: Long): Flow<List<MatchWithDetails>>

    @Transaction
    @Query("SELECT * FROM match_records WHERE (opponent1Id = :playerId OR opponent2Id = :playerId) AND matchDate BETWEEN :start AND :end ORDER BY matchDate DESC")
    fun getMatchesAgainstPlayerInRange(playerId: Long, start: Long, end: Long): Flow<List<MatchWithDetails>>

    @Query("SELECT COUNT(*) FROM match_records WHERE matchDate BETWEEN :start AND :end")
    suspend fun getTotalCountInRange(start: Long, end: Long): Int

    @Query("SELECT COUNT(*) FROM match_records WHERE isWin = 1 AND matchDate BETWEEN :start AND :end")
    suspend fun getWinCountInRange(start: Long, end: Long): Int

    @Query("SELECT COUNT(*) FROM match_records WHERE isWin = 0 AND matchDate BETWEEN :start AND :end")
    suspend fun getLossCountInRange(start: Long, end: Long): Int

    @Query("SELECT COUNT(*) FROM match_records WHERE (opponent1Id = :playerId OR opponent2Id = :playerId) AND matchDate BETWEEN :start AND :end")
    suspend fun getTotalCountAgainstPlayerInRange(playerId: Long, start: Long, end: Long): Int

    @Query("SELECT COUNT(*) FROM match_records WHERE isWin = 1 AND (opponent1Id = :playerId OR opponent2Id = :playerId) AND matchDate BETWEEN :start AND :end")
    suspend fun getWinCountAgainstPlayerInRange(playerId: Long, start: Long, end: Long): Int
}
