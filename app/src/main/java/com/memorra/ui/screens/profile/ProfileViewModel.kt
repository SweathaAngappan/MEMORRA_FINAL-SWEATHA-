package com.memorra.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.data.local.entity.User
import com.memorra.data.repository.MemoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repo: MemoryRepository
) : ViewModel() {

    val user: StateFlow<User?> = repo.getUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val totalMemoriesCount: StateFlow<Int> = repo.getAllMemories()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun saveProfile(name: String, bio: String) {
        viewModelScope.launch {
            val currentUser = user.value ?: User()
            repo.saveUser(currentUser.copy(name = name, bio = bio))
        }
    }
}
