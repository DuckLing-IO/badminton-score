package com.badminton.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.badminton.data.entity.Player
import com.badminton.data.repository.BadmintonRepository
import kotlinx.coroutines.launch

class PlayerManageViewModel(private val repository: BadmintonRepository) : ViewModel() {

    val players = repository.getAllPlayers()

    fun addPlayer(name: String, gender: Int, avatarUri: String?) {
        viewModelScope.launch {
            repository.insertPlayer(
                Player(name = name, gender = gender, avatarUri = avatarUri)
            )
        }
    }

    fun updatePlayer(player: Player) {
        viewModelScope.launch {
            repository.updatePlayer(player)
        }
    }

    fun deletePlayer(player: Player, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deletePlayer(player)
                onSuccess()
            } catch (e: Exception) {
                onError("该球友存在历史比赛记录，无法删除")
            }
        }
    }

    class Factory(private val repository: BadmintonRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PlayerManageViewModel::class.java)) {
                return PlayerManageViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
