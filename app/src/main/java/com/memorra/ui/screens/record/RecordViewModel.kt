package com.memorra.ui.screens.record

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.data.local.entity.Memory
import com.memorra.data.repository.MemoryRepository
import com.memorra.util.AudioRecorderHelper
import com.memorra.util.ImageStorageHelper
import com.memorra.util.LocationHelper
import com.memorra.util.PinHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: MemoryRepository,
    private val locationHelper: LocationHelper,
    private val pinHelper: PinHelper
) : ViewModel() {

    private val recorder = AudioRecorderHelper(context)
    private val imageStorage = ImageStorageHelper(context)

    val isRecording: StateFlow<Boolean> = recorder.isRecording
    val recordingDuration: StateFlow<Long> = recorder.duration

    private val _location = MutableStateFlow<Pair<Double, Double>?>(null)
    val location: StateFlow<Pair<Double, Double>?> = _location

    private val _selectedPhotoPaths = MutableStateFlow<List<String>>(emptyList())
    val selectedPhotoPaths: StateFlow<List<String>> = _selectedPhotoPaths

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved

    fun startRecording() {
        recorder.start()
        fetchLocation()
    }

    fun stopRecording() {
        recorder.stop()
    }

    private fun fetchLocation() {
        viewModelScope.launch {
            _location.value = locationHelper.getLastLocation()
        }
    }

    fun addPhoto(filePath: String) {
        val current = _selectedPhotoPaths.value.toMutableList()
        if (current.size < 5 && !current.contains(filePath)) {
            current.add(filePath)
            _selectedPhotoPaths.value = current
        }
    }

    fun removePhoto(filePath: String) {
        val current = _selectedPhotoPaths.value.toMutableList()
        current.remove(filePath)
        imageStorage.deletePhoto(filePath)
        _selectedPhotoPaths.value = current
    }

    fun setPin(pin: String) {
        pinHelper.setPin(pin)
    }

    fun clearPin() {
        pinHelper.clearPin()
    }

    fun saveMemory(title: String, notes: String, isProtected: Boolean) {
        val path = recorder.outputPath ?: return
        viewModelScope.launch {
            val photoPathsString = imageStorage.toPhotoPathString(_selectedPhotoPaths.value)
            repo.insertMemory(
                Memory(
                    title = title.ifBlank { "Memory ${System.currentTimeMillis()}" },
                    notes = notes,
                    audioPath = path,
                    latitude = _location.value?.first,
                    longitude = _location.value?.second,
                    duration = recordingDuration.value,
                    isProtected = isProtected,
                    photoPaths = photoPathsString
                )
            )
            _saved.value = true
        }
    }

    override fun onCleared() {
        super.onCleared()
        recorder.release()
    }
}
