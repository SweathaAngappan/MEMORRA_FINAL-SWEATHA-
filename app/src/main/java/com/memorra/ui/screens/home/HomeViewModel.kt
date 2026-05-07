package com.memorra.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.data.local.entity.Capsule
import com.memorra.data.local.entity.Memory
import com.memorra.data.repository.MemoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo: MemoryRepository
) : ViewModel() {

    val recentMemories: StateFlow<List<Memory>> = repo.getRecentMemories(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val capsules: StateFlow<List<Capsule>> = repo.getAllCapsules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
