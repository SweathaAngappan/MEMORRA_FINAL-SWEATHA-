package com.memorra.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.data.local.entity.Capsule
import com.memorra.data.local.entity.Memory
import com.memorra.data.repository.MemoryRepository
import com.memorra.util.PinHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo: MemoryRepository,
    private val pinHelper: PinHelper
) : ViewModel() {

    val recentMemories: StateFlow<List<Memory>> = repo.getRecentMemories(10)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val capsules: StateFlow<List<Capsule>> = repo.getAllCapsules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<Memory>> = repo.getAllMemories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isAppLockEnabled = MutableStateFlow(pinHelper.isAppLockEnabled())
    val isAppLockEnabled = _isAppLockEnabled.asStateFlow()

    fun setAppLockEnabled(enabled: Boolean) {
        pinHelper.setAppLockEnabled(enabled)
        _isAppLockEnabled.value = pinHelper.isAppLockEnabled()
    }

    fun hasPin(): Boolean = pinHelper.hasPin()

    fun setPin(pin: String) {
        pinHelper.setPin(pin)
        setAppLockEnabled(true)
    }
}
