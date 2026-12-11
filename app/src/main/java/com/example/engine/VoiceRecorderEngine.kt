package com.example.engine

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

class VoiceRecorderEngine(private val context: Context) {

    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _liveLevels = MutableStateFlow<List<Float>>(emptyList())
    val liveLevels: StateFlow<List<Float>> = _liveLevels.asStateFlow()

    @SuppressLint("MissingPermission")
    fun startRecording(
        scope: CoroutineScope,
        onCompleted: (filePath: String, waveform: List<Float>) -> Unit,
        onError: (String) -> Unit
    ) {
        if (_isRecording.value) return
        val sampleRate = 16000
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf
            )
        } catch (t: Throwable) {
            onError("Microphone unavailable: ${t.message}")
            return
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            onError("Could not initialize audio recorder.")
            return
        }

        audioRecord = recorder
        _isRecording.value = true
        _liveLevels.value = emptyList()

        recordingJob = scope.launch(Dispatchers.IO) {
            val pcmOut = ByteArrayOutputStream()
            val samples = mutableListOf<Float>()
            val buffer = ShortArray(minBuf / 2)
            try {
                recorder.startRecording()
                while (isActive && _isRecording.value) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var peak = 0
                        val bb = ByteBuffer.allocate(read * 2).order(ByteOrder.LITTLE_ENDIAN)
                        for (i in 0 until read) {
                            val s = buffer[i]
                            bb.putShort(s)
                            val a = abs(s.toInt())
                            if (a > peak) peak = a
                        }
                        pcmOut.write(bb.array())
                        val norm = (peak / 32767f).coerceIn(0.05f, 1f)
                        samples.add(norm)
                        _liveLevels.value = samples.takeLast(28)
                    }
                }
                val dir = File(context.filesDir, "recordings").apply { mkdirs() }
                val outFile = File(dir, "vo_${System.currentTimeMillis()}.wav")
                writeWavFile(outFile, pcmOut.toByteArray(), sampleRate)
                val finalWave = if (samples.isEmpty()) listOf(0.2f, 0.5f, 0.3f) else downsample(samples, 24)
                launch(Dispatchers.Main) {
                    onCompleted(outFile.absolutePath, finalWave)
                }
            } catch (t: Throwable) {
                launch(Dispatchers.Main) {
                    onError("Recording failed: ${t.message}")
                }
            } finally {
                runCatching { recorder.stop() }
                runCatching { recorder.release() }
                audioRecord = null
                _isRecording.value = false
            }
        }
    }

    fun stopRecording() {
        _isRecording.value = false
    }

    fun playAudioPreview(pathOrUri: String, volume: Float = 0.9f, onError: (String) -> Unit) {
        stopAudioPreview()
        try {
            val mp = MediaPlayer()
            if (pathOrUri.startsWith("content://")) {
                mp.setDataSource(context, Uri.parse(pathOrUri))
            } else {
                mp.setDataSource(pathOrUri)
            }
            mp.setVolume(volume.coerceIn(0f, 1f), volume.coerceIn(0f, 1f))
            mp.setOnCompletionListener {
                it.release()
                if (mediaPlayer === it) mediaPlayer = null
            }
            mp.prepare()
            mp.start()
            mediaPlayer = mp
        } catch (t: Throwable) {
            onError("Audio preview failed: ${t.message}")
        }
    }

    fun stopAudioPreview() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    private fun downsample(input: List<Float>, targetCount: Int): List<Float> {
        if (input.size <= targetCount) return input
        val step = input.size.toFloat() / targetCount
        return (0 until targetCount).map { idx ->
            val start = (idx * step).toInt().coerceIn(0, input.lastIndex)
            val end = ((idx + 1) * step).toInt().coerceIn(start + 1, input.size)
            input.subList(start, end).maxOrNull() ?: 0.2f
        }
    }

    private fun writeWavFile(file: File, pcmData: ByteArray, sampleRate: Int) {
        FileOutputStream(file).use { fos ->
            val totalDataLen = pcmData.size + 36
            val byteRate = sampleRate * 2
            val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("RIFF".toByteArray())
                putInt(totalDataLen)
                put("WAVE".toByteArray())
                put("fmt ".toByteArray())
                putInt(16) // PCM chunk size
                putShort(1.toShort()) // AudioFormat PCM
                putShort(1.toShort()) // Mono
                putInt(sampleRate)
                putInt(byteRate)
                putShort(2.toShort()) // Block align
                putShort(16.toShort()) // Bits per sample
                put("data".toByteArray())
                putInt(pcmData.size)
            }.array()
            fos.write(header)
            fos.write(pcmData)
        }
    }
}
