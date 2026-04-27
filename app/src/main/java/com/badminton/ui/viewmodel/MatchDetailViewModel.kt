package com.badminton.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.badminton.data.entity.MatchWithSets
import com.badminton.data.repository.BadmintonRepository
import kotlinx.coroutines.launch

class MatchDetailViewModel(
    private val repository: BadmintonRepository,
    private val matchId: Long
) : ViewModel() {

    var matchWithSets by mutableStateOf<MatchWithSets?>(null)
        private set

    init {
        viewModelScope.launch {
            val match = repository.getMatchWithDetailsById(matchId)?.match ?: return@launch
            repository.getSetsForMatch(matchId).collect { sets ->
                matchWithSets = MatchWithSets(match, sets.sortedBy { it.setNumber })
            }
        }
    }

    class Factory(
        private val repository: BadmintonRepository,
        private val matchId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MatchDetailViewModel::class.java)) {
                return MatchDetailViewModel(repository, matchId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
