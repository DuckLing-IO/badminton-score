package com.badminton.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.badminton.data.entity.MatchWithDetails
import com.badminton.data.repository.BadmintonRepository
import com.badminton.util.TimeRangeHelper
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

class OverviewViewModel(private val repository: BadmintonRepository) : ViewModel() {

    var selectedTab by mutableIntStateOf(0) // 0=日,1=周,2=月,3=年
        private set
    var selectedPlayerId by mutableStateOf<Long?>(null) // null=全部
        private set
    var selectedMatchIds by mutableStateOf<Set<Long>>(emptySet())
        private set
    var currentMatches by mutableStateOf<List<MatchWithDetails>>(emptyList())
        private set
    var stats by mutableStateOf(MatchStats(0, 0, 0, 0f))
        private set
    var chartData by mutableStateOf<List<WinRatePoint>>(emptyList())
        private set

    val allPlayers = repository.getAllPlayers()

    init {
        viewModelScope.launch {
            snapshotFlow { selectedTab to selectedPlayerId }
                .flatMapLatest { (tab, playerId) ->
                    val (start, end) = TimeRangeHelper.getRangeByTab(tab)
                    if (playerId == null) repository.getMatchesInRange(start, end)
                    else repository.getMatchesAgainstPlayer(playerId, start, end)
                }
                .collect { matches ->
                    currentMatches = matches
                    refreshStats()
                    refreshChart()
                }
        }
    }

    fun selectTab(tab: Int) {
        selectedTab = tab
        selectedMatchIds = emptySet()
    }

    fun selectPlayer(playerId: Long?) {
        selectedPlayerId = playerId
        selectedMatchIds = emptySet()
    }

    fun toggleMatchSelection(matchId: Long) {
        selectedMatchIds = if (selectedMatchIds.contains(matchId)) {
            selectedMatchIds - matchId
        } else {
            selectedMatchIds + matchId
        }
    }

    fun clearSelection() {
        selectedMatchIds = emptySet()
    }

    fun deleteSelected() {
        viewModelScope.launch {
            val toDelete = currentMatches
                .filter { selectedMatchIds.contains(it.match.id) }
                .map { it.match }
            repository.deleteMatchesWithSets(toDelete)
            selectedMatchIds = emptySet()
        }
    }

    private suspend fun refreshStats() {
        val (start, end) = TimeRangeHelper.getRangeByTab(selectedTab)
        val total = if (selectedPlayerId == null) {
            repository.getTotalCount(start, end)
        } else {
            repository.getTotalCountAgainstPlayer(selectedPlayerId!!, start, end)
        }
        val wins = if (selectedPlayerId == null) {
            repository.getWinCount(start, end)
        } else {
            repository.getWinCountAgainstPlayer(selectedPlayerId!!, start, end)
        }
        val losses = total - wins
        val rate = if (total > 0) (wins * 100f / total) else 0f
        stats = MatchStats(total, wins, losses, rate)
    }

    private fun refreshChart() {
        chartData = calculateChartData(currentMatches, selectedTab)
    }

    private fun calculateChartData(matches: List<MatchWithDetails>, tab: Int): List<WinRatePoint> {
        if (matches.isEmpty()) return emptyList()
        val sorted = matches.sortedBy { it.match.matchDate }

        return when (tab) {
            0 -> { // 日：按比赛顺序累计
                var cumulativeWins = 0
                sorted.mapIndexed { index, match ->
                    if (match.match.isWin) cumulativeWins++
                    val rate = cumulativeWins * 100f / (index + 1)
                    val timeLabel = java.time.format.DateTimeFormatter.ofPattern("HH:mm")
                       .format(Instant.ofEpochMilli(match.match.matchDate).atZone(ZoneId.systemDefault()))
                    WinRatePoint(timeLabel, rate, 1)
                }
            }
            1 -> { // 周：按天聚合
                val dayNames = mapOf(
                    java.time.DayOfWeek.MONDAY to "周一",
                    java.time.DayOfWeek.TUESDAY to "周二",
                    java.time.DayOfWeek.WEDNESDAY to "周三",
                    java.time.DayOfWeek.THURSDAY to "周四",
                    java.time.DayOfWeek.FRIDAY to "周五",
                    java.time.DayOfWeek.SATURDAY to "周六",
                    java.time.DayOfWeek.SUNDAY to "周日"
                )
                val grouped = sorted.groupBy {
                    Instant.ofEpochMilli(it.match.matchDate).atZone(ZoneId.systemDefault()).dayOfWeek
                }
                dayNames.map { (dow, label) ->
                    val dayMatches = grouped[dow] ?: emptyList()
                    val wins = dayMatches.count { it.match.isWin }
                    val total = dayMatches.size
                    val rate = if (total > 0) (wins * 100f / total) else 0f
                    WinRatePoint(label, rate, total)
                }.filter { it.matchCount > 0 }
            }
            2 -> { // 月：按日期聚合
                val grouped = sorted.groupBy {
                    Instant.ofEpochMilli(it.match.matchDate).atZone(ZoneId.systemDefault()).dayOfMonth
                }
                (1..31).mapNotNull { day ->
                    val dayMatches = grouped[day] ?: emptyList()
                    if (dayMatches.isEmpty()) return@mapNotNull null
                    val wins = dayMatches.count { it.match.isWin }
                    val rate = wins * 100f / dayMatches.size
                    WinRatePoint("${day}日", rate, dayMatches.size)
                }
            }
            3 -> { // 年：按月聚合
                val grouped = sorted.groupBy {
                    Instant.ofEpochMilli(it.match.matchDate).atZone(ZoneId.systemDefault()).monthValue
                }
                (1..12).mapNotNull { month ->
                    val monthMatches = grouped[month] ?: emptyList()
                    if (monthMatches.isEmpty()) return@mapNotNull null
                    val wins = monthMatches.count { it.match.isWin }
                    val rate = wins * 100f / monthMatches.size
                    WinRatePoint("${month}月", rate, monthMatches.size)
                }
            }
            else -> emptyList()
        }
    }

    data class MatchStats(val total: Int, val wins: Int, val losses: Int, val rate: Float)
    data class WinRatePoint(val label: String, val winRate: Float, val matchCount: Int)

    class Factory(private val repository: BadmintonRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(OverviewViewModel::class.java)) {
                return OverviewViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
