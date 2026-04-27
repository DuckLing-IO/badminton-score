package com.badminton.data.dao

import androidx.room.*
import com.badminton.data.entity.SetRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface SetRecordDao {
    @Insert
    suspend fun insert(setRecord: SetRecord)

    @Insert
    suspend fun insertSets(setRecords: List<SetRecord>)

    @Query("SELECT * FROM set_records WHERE matchId = :matchId ORDER BY setNumber")
    fun getSetsForMatch(matchId: Long): Flow<List<SetRecord>>

    @Query("DELETE FROM set_records WHERE matchId = :matchId")
    suspend fun deleteSetsForMatch(matchId: Long)
}
