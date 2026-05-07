package com.memorra.ui.screens.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.data.local.entity.Memory
import com.memorra.data.repository.MemoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val repo: MemoryRepository
) : ViewModel() {

    val memories: StateFlow<List<Memory>> = repo.getGeotaggedMemories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _blindSpots = MutableStateFlow<List<Pair<Double, Double>>>(emptyList())
    val blindSpots: StateFlow<List<Pair<Double, Double>>> = _blindSpots

    init {
        viewModelScope.launch {
            _blindSpots.value = repo.getBlindSpots()
        }
    }
}
