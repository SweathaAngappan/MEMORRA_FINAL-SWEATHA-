package com.memorra.ui.screens.detail

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.data.local.entity.Memory
import com.memorra.data.repository.MemoryRepository
import com.memorra.util.AudioPlayerHelper
import com.memorra.util.ImageStorageHelper
import com.memorra.util.PinHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: MemoryRepository,
    private val pinHelper: PinHelper,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val memoryId: Long = checkNotNull(savedStateHandle["memoryId"])
    private val player = AudioPlayerHelper(context)
    private val imageStorage = ImageStorageHelper(context)

    private val _memory = MutableStateFlow<Memory?>(null)
    val memory: StateFlow<Memory?> = _memory

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    val isPlaying: StateFlow<Boolean> = player.isPlaying

    init {
        viewModelScope.launch {
            _memory.value = repo.getMemoryById(memoryId)
        }
    }

    fun verifyPin(pin: String): Boolean {
        val isValid = pinHelper.verifyPin(pin)
        if (isValid) {
            _isAuthenticated.value = true
        }
        return isValid
    }

    fun playAudio() {
        _memory.value?.audioPath?.let { player.play(it) }
    }

    fun pauseAudio() = player.pause()

    fun deleteMemory(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _memory.value?.let {
                // Clean up associated photos
                if (it.photoPaths.isNotBlank()) {
                    imageStorage.deletePhotos(it.photoPaths)
                }
                repo.deleteMemory(it)
                onDeleted()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}
