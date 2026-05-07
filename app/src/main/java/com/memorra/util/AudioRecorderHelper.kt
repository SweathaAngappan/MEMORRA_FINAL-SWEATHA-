package com.memorra.util

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

class AudioRecorderHelper(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var startTime = 0L
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var durationJob: Job? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration

    var outputPath: String? = null
        private set

    fun start() {
        val file = File(context.filesDir, "rec_${System.currentTimeMillis()}.m4a")
        outputPath = file.absolutePath
        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        startTime = System.currentTimeMillis()
        _isRecording.value = true
        _duration.value = 0L
        durationJob = scope.launch {
            while (_isRecording.value) {
                delay(100)
                _duration.value = System.currentTimeMillis() - startTime
            }
        }
    }

    fun stop() {
        try {
            recorder?.stop()
            recorder?.release()
        } catch (e: Exception) {
            // ignore
        }
        recorder = null
        _isRecording.value = false
        durationJob?.cancel()
    }

    fun release() {
        stop()
        scope.cancel()
    }
}
