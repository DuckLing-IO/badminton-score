package com.badminton.data.repository

import androidx.room.Transaction
import com.badminton.data.dao.MatchRecordDao
import com.badminton.data.dao.PlayerDao
import com.badminton.data.dao.SetRecordDao
import com.badminton.data.entity.MatchRecord
import com.badminton.data.entity.Player
import com.badminton.data.entity.SetRecord

class BadmintonRepository(
    private val playerDao: PlayerDao,
    private val matchDao: MatchRecordDao,
    private val setDao: SetRecordDao
) {
    // Player
    suspend fun insertPlayer(player: Player) = playerDao.insert(player)
    suspend fun updatePlayer(player: Player) = playerDao.update(player)
    suspend fun deletePlayer(player: Player) = playerDao.delete(player)
    suspend fun getMe() = playerDao.getMe()
    fun getAllPlayers() = playerDao.getAllPlayers()
    suspend fun getPlayerById(id: Long) = playerDao.getById(id)
    suspend fun getMatchCountForPlayer(playerId: Long) = playerDao.getMatchCountForPlayer(playerId)

    // Match
    fun getMatchesInRange(start: Long, end: Long) = matchDao.getMatchesWithDetailsInRange(start, end)
    fun getMatchesAgainstPlayer(playerId: Long, start: Long, end: Long) = matchDao.getMatchesAgainstPlayerInRange(playerId, start, end)
    suspend fun getMatchById(id: Long) = matchDao.getById(id)
    suspend fun getMatchWithDetailsById(id: Long) = matchDao.getMatchWithDetailsById(id)
    suspend fun getTotalCount(start: Long, end: Long) = matchDao.getTotalCountInRange(start, end)
    suspend fun getWinCount(start: Long, end: Long) = matchDao.getWinCountInRange(start, end)
    suspend fun getLossCount(start: Long, end: Long) = matchDao.getLossCountInRange(start, end)
    suspend fun getTotalCountAgainstPlayer(pid: Long, s: Long, e: Long) = matchDao.getTotalCountAgainstPlayerInRange(pid, s, e)
    suspend fun getWinCountAgainstPlayer(pid: Long, s: Long, e: Long) = matchDao.getWinCountAgainstPlayerInRange(pid, s, e)

    // Set
    fun getSetsForMatch(matchId: Long) = setDao.getSetsForMatch(matchId)

    // 事务：保存比赛+小局
    @Transaction
    suspend fun saveMatchWithSets(match: MatchRecord, sets: List<SetRecord>) {
        val matchId = matchDao.insert(match)
        val setsWithId = sets.map { it.copy(matchId = matchId) }
        setDao.insertSets(setsWithId)
    }

    // 事务：删除比赛+小局
    @Transaction
    suspend fun deleteMatchWithSets(match: MatchRecord) {
        setDao.deleteSetsForMatch(match.id)
        matchDao.delete(match)
    }

    // 事务：批量删除
    @Transaction
    suspend fun deleteMatchesWithSets(matches: List<MatchRecord>) {
        matches.forEach { match ->
            setDao.deleteSetsForMatch(match.id)
            matchDao.delete(match)
        }
    }
}
