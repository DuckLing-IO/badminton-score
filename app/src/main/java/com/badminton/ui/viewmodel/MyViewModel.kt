package com.badminton.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.badminton.data.entity.Player
import com.badminton.data.repository.BadmintonRepository
import kotlinx.coroutines.launch

class MyViewModel(private val repository: BadmintonRepository) : ViewModel() {

    var me by mutableStateOf<Player?>(null)
        private set

    init {
        viewModelScope.launch {
            me = repository.getMe()
        }
    }

    fun updateMe(name: String, gender: Int, avatarUri: String?) {
        viewModelScope.launch {
            me?.let { current ->
                val updated = current.copy(name = name, gender = gender, avatarUri = avatarUri)
                repository.updatePlayer(updated)
                me = updated
            }
        }
    }

    class Factory(private val repository: BadmintonRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MyViewModel::class.java)) {
                return MyViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
