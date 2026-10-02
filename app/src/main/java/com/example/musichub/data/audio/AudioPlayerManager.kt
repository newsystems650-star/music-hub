package com.example.musichub.data.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.util.Log
import com.example.musichub.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

class AudioPlayerManager(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var progressJob: Job? = null

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0)
    val currentPositionMs: StateFlow<Int> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0)
    val durationMs: StateFlow<Int> = _durationMs.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.ALL)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _volume = MutableStateFlow(1.0f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    // 16 bars of visualizer heights
    private val _visualizerAmplitudes = MutableStateFlow(List(16) { 0.2f })
    val visualizerAmplitudes: StateFlow<List<Float>> = _visualizerAmplitudes.asStateFlow()

    var onSongCompletionListener: (() -> Unit)? = null

    fun playSong(song: Song) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null

            _currentSong.value = song
            _currentPositionMs.value = 0

            val player = MediaPlayer()
            mediaPlayer = player

            val localPath = song.localFilePath
            val targetFile = if (localPath != null) File(localPath) else null

            if (targetFile != null && targetFile.exists()) {
                player.setDataSource(targetFile.absolutePath)
            } else {
                // Ensure there's a cached generated audio file for this song
                val musicDir = File(context.filesDir, "music")
                val fallbackFile = File(musicDir, "${song.id}.wav")
                if (!fallbackFile.exists()) {
                    AudioSynthesizer.generateSongWavFile(fallbackFile, song.synthPreset, song.durationSeconds.coerceAtMost(45))
                }
                player.setDataSource(fallbackFile.absolutePath)
            }

            player.prepare()
            applySpeed(player, _playbackSpeed.value)
            player.setVolume(_volume.value, _volume.value)
            player.start()

            _durationMs.value = player.duration
            _isPlaying.value = true

            player.setOnCompletionListener {
                if (_repeatMode.value == RepeatMode.ONE) {
                    player.seekTo(0)
                    player.start()
                    _isPlaying.value = true
                } else {
                    _isPlaying.value = false
                    onSongCompletionListener?.invoke()
                }
            }

            startProgressTracker()

        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Error playing song: ${song.title}", e)
            _isPlaying.value = false
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: run {
            _currentSong.value?.let { playSong(it) }
            return
        }

        if (player.isPlaying) {
            player.pause()
            _isPlaying.value = false
        } else {
            player.start()
            _isPlaying.value = true
            startProgressTracker()
        }
    }

    fun seekTo(positionMs: Int) {
        mediaPlayer?.seekTo(positionMs)
        _currentPositionMs.value = positionMs
    }

    fun setRepeatMode(mode: RepeatMode) {
        _repeatMode.value = mode
    }

    fun toggleRepeatMode() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
    }

    fun toggleShuffle() {
        _isShuffle.value = !_isShuffle.value
    }

    fun setSpeed(speed: Float) {
        _playbackSpeed.value = speed
        mediaPlayer?.let { applySpeed(it, speed) }
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _volume.value = clamped
        mediaPlayer?.setVolume(clamped, clamped)
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val params = player.playbackParams ?: PlaybackParams()
                params.speed = speed
                player.playbackParams = params
            }
        } catch (e: Exception) {
            Log.w("AudioPlayerManager", "Cannot set playback speed", e)
        }
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && player.isPlaying) {
                    _currentPositionMs.value = player.currentPosition
                    _durationMs.value = player.duration

                    // Generate animated visualizer waves
                    val bpm = _currentSong.value?.bpm ?: 120
                    val beatPulse = ((System.currentTimeMillis() % (60000 / bpm)).toFloat() / (60000f / bpm))
                    val energy = (1f - beatPulse) * 0.4f

                    _visualizerAmplitudes.value = List(16) { index ->
                        val base = 0.25f + 0.35f * kotlin.math.sin((index + System.currentTimeMillis() / 150.0)).toFloat()
                        (base + energy + Random.nextFloat() * 0.2f).coerceIn(0.1f, 1.0f)
                    }
                } else if (player != null && !player.isPlaying) {
                    _visualizerAmplitudes.value = List(16) { 0.15f }
                }
                delay(100)
            }
        }
    }

    fun release() {
        progressJob?.cancel()
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
