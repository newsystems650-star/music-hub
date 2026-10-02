package com.example.musichub.data.repository

import android.content.Context
import com.example.musichub.data.audio.AudioSynthesizer
import com.example.musichub.data.model.DownloadProgress
import com.example.musichub.data.model.DownloadStatus
import com.example.musichub.data.model.Playlist
import com.example.musichub.data.model.Song
import com.example.musichub.data.model.SynthStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class MusicRepository(private val context: Context) {

    private val musicDir = File(context.filesDir, "music").apply { mkdirs() }

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _downloadProgresses = MutableStateFlow<Map<String, DownloadProgress>>(emptyMap())
    val downloadProgresses: StateFlow<Map<String, DownloadProgress>> = _downloadProgresses.asStateFlow()

    init {
        initDefaultCatalog()
        initDefaultPlaylists()
    }

    private fun initDefaultCatalog() {
        val initialSongs = listOf(
            Song(
                id = "song_synthwave_01",
                title = "Neon Skyline",
                artist = "RetroWave Pulse",
                album = "Cyber Horizon",
                durationSeconds = 214,
                audioUrl = "https://actions.google.com/sounds/v1/science_fiction/force_field_hum.ogg",
                genre = "Synthwave",
                bitrateKbps = 320,
                fileSizeBytes = 8_500_000L,
                coverArtUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=500&q=80",
                bpm = 124,
                synthPreset = SynthStyle.SYNTHWAVE,
                isFavorite = true
            ),
            Song(
                id = "song_lofi_02",
                title = "Midnight Coffee",
                artist = "ChillHop Collective",
                album = "Rainy Day Tape Vol. 1",
                durationSeconds = 176,
                audioUrl = "https://actions.google.com/sounds/v1/weather/light_rain.ogg",
                genre = "Lofi Chill",
                bitrateKbps = 256,
                fileSizeBytes = 5_800_000L,
                coverArtUrl = "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?w=500&q=80",
                bpm = 82,
                synthPreset = SynthStyle.LOFI_CHILL,
                isFavorite = true
            ),
            Song(
                id = "song_cyber_03",
                title = "Neural Overdrive",
                artist = "Kavinsky Matrix",
                album = "Sector 7",
                durationSeconds = 245,
                audioUrl = "https://actions.google.com/sounds/v1/science_fiction/teleport_arrival.ogg",
                genre = "Cyberpunk",
                bitrateKbps = 320,
                fileSizeBytes = 9_800_000L,
                coverArtUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&q=80",
                bpm = 140,
                synthPreset = SynthStyle.CYBERPUNK
            ),
            Song(
                id = "song_acoustic_04",
                title = "Golden Hour Whispers",
                artist = "Echo Valley",
                album = "Woodland Melodies",
                durationSeconds = 198,
                audioUrl = "https://actions.google.com/sounds/v1/ambiences/forest_day.ogg",
                genre = "Acoustic",
                bitrateKbps = 320,
                fileSizeBytes = 7_900_000L,
                coverArtUrl = "https://images.unsplash.com/photo-1465847899084-d164df4dedc6?w=500&q=80",
                bpm = 95,
                synthPreset = SynthStyle.ACOUSTIC
            ),
            Song(
                id = "song_piano_05",
                title = "Solitude in Major",
                artist = "Clara Valenti",
                album = "Nocturnes",
                durationSeconds = 230,
                audioUrl = "https://actions.google.com/sounds/v1/water/ocean_waves.ogg",
                genre = "Ambient Piano",
                bitrateKbps = 320,
                fileSizeBytes = 8_900_000L,
                coverArtUrl = "https://images.unsplash.com/photo-1520523839898-507127040439?w=500&q=80",
                bpm = 70,
                synthPreset = SynthStyle.PIANO_AMBIENT
            ),
            Song(
                id = "song_edm_06",
                title = "Starlight Velocity",
                artist = "Bassline Syndicate",
                album = "Electric Dreams",
                durationSeconds = 188,
                audioUrl = "https://actions.google.com/sounds/v1/science_fiction/alien_spaceship_engine.ogg",
                genre = "Electronic",
                bitrateKbps = 320,
                fileSizeBytes = 7_400_000L,
                coverArtUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=500&q=80",
                bpm = 128,
                synthPreset = SynthStyle.ELECTRONIC_DANCE
            ),
            Song(
                id = "song_synthwave_07",
                title = "Outrun Sunset",
                artist = "Laser Grid",
                album = "Highway 84",
                durationSeconds = 205,
                audioUrl = "https://actions.google.com/sounds/v1/science_fiction/warp_speed.ogg",
                genre = "Synthwave",
                bitrateKbps = 320,
                fileSizeBytes = 8_200_000L,
                coverArtUrl = "https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?w=500&q=80",
                bpm = 118,
                synthPreset = SynthStyle.SYNTHWAVE
            ),
            Song(
                id = "song_lofi_08",
                title = "Sunday Study Session",
                artist = "Sleepy Beats",
                album = "Coffee & Books",
                durationSeconds = 162,
                audioUrl = "https://actions.google.com/sounds/v1/weather/thunderstorm.ogg",
                genre = "Lofi Chill",
                bitrateKbps = 256,
                fileSizeBytes = 5_200_000L,
                coverArtUrl = "https://images.unsplash.com/photo-1483412033650-1015ddeb83d1?w=500&q=80",
                bpm = 76,
                synthPreset = SynthStyle.LOFI_CHILL
            )
        )

        // Check if any song is already downloaded in local files
        val updated = initialSongs.map { song ->
            val targetFile = File(musicDir, "${song.id}.wav")
            if (targetFile.exists() && targetFile.length() > 44) {
                song.copy(isDownloaded = true, localFilePath = targetFile.absolutePath)
            } else {
                song
            }
        }

        _songs.value = updated
    }

    private fun initDefaultPlaylists() {
        _playlists.value = listOf(
            Playlist(
                id = "pl_synth",
                title = "Cyber Synth & Bass",
                description = "High energy retro synths and driving cyberpunk beats for night cruising",
                songIds = listOf("song_synthwave_01", "song_cyber_03", "song_synthwave_07"),
                accentColorHex = 0xFF8B5CF6
            ),
            Playlist(
                id = "pl_focus",
                title = "Focus & Deep Work",
                description = "Gentle lofi rhythms and ambient piano chords for intense concentration",
                songIds = listOf("song_lofi_02", "song_piano_05", "song_lofi_08"),
                accentColorHex = 0xFF06B6D4
            ),
            Playlist(
                id = "pl_acoustic",
                title = "Morning Coffee Acoustic",
                description = "Organic fingerpicked guitars and relaxing morning harmonies",
                songIds = listOf("song_acoustic_04", "song_lofi_02"),
                accentColorHex = 0xFFEC4899
            )
        )
    }

    suspend fun downloadSong(song: Song) = withContext(Dispatchers.IO) {
        val targetFile = File(musicDir, "${song.id}.wav")

        _downloadProgresses.value = _downloadProgresses.value + (song.id to DownloadProgress(
            songId = song.id,
            progress = 0.05f,
            downloadedBytes = 100_000L,
            totalBytes = song.fileSizeBytes,
            speedKbps = 1420,
            status = DownloadStatus.DOWNLOADING
        ))

        try {
            // Check if audioUrl is a real downloadable web link
            val isWebHttp = song.audioUrl.startsWith("http://") || song.audioUrl.startsWith("https://")

            if (isWebHttp && !song.audioUrl.contains("actions.google.com")) {
                downloadFromHttp(song.audioUrl, targetFile) { p ->
                    _downloadProgresses.value = _downloadProgresses.value + (song.id to DownloadProgress(
                        songId = song.id,
                        progress = p,
                        downloadedBytes = (song.fileSizeBytes * p).toLong(),
                        totalBytes = song.fileSizeBytes,
                        speedKbps = 2100,
                        status = DownloadStatus.DOWNLOADING
                    ))
                }
            } else {
                // Synthesize authentic 16-bit PCM WAV audio file with progress callbacks
                AudioSynthesizer.generateSongWavFile(
                    targetFile,
                    song.synthPreset,
                    song.durationSeconds.coerceAtMost(45)
                ) { p ->
                    _downloadProgresses.value = _downloadProgresses.value + (song.id to DownloadProgress(
                        songId = song.id,
                        progress = p,
                        downloadedBytes = (song.fileSizeBytes * p).toLong(),
                        totalBytes = song.fileSizeBytes,
                        speedKbps = 3200,
                        status = DownloadStatus.DOWNLOADING
                    ))
                }
            }

            _downloadProgresses.value = _downloadProgresses.value + (song.id to DownloadProgress(
                songId = song.id,
                progress = 1.0f,
                downloadedBytes = song.fileSizeBytes,
                totalBytes = song.fileSizeBytes,
                speedKbps = 0,
                status = DownloadStatus.COMPLETED
            ))

            // Update song in list
            _songs.value = _songs.value.map {
                if (it.id == song.id) {
                    it.copy(isDownloaded = true, localFilePath = targetFile.absolutePath)
                } else it
            }

        } catch (e: Exception) {
            _downloadProgresses.value = _downloadProgresses.value + (song.id to DownloadProgress(
                songId = song.id,
                progress = 0f,
                status = DownloadStatus.FAILED
            ))
        }
    }

    private fun downloadFromHttp(urlStr: String, destFile: File, onProgress: (Float) -> Unit) {
        val url = URL(urlStr)
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 15000
        conn.connect()

        val totalLength = conn.contentLength.let { if (it > 0) it else 5_000_000 }
        conn.inputStream.use { input ->
            FileOutputStream(destFile).use { output ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                var totalBytesRead = 0L

                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    totalBytesRead += bytesRead
                    onProgress((totalBytesRead.toFloat() / totalLength.toFloat()).coerceIn(0f, 1f))
                }
            }
        }
    }

    fun deleteDownloadedSong(songId: String) {
        val targetFile = File(musicDir, "$songId.wav")
        if (targetFile.exists()) {
            targetFile.delete()
        }
        _songs.value = _songs.value.map {
            if (it.id == songId) {
                it.copy(isDownloaded = false, localFilePath = null)
            } else it
        }
        _downloadProgresses.value = _downloadProgresses.value - songId
    }

    fun toggleFavorite(songId: String) {
        _songs.value = _songs.value.map {
            if (it.id == songId) {
                it.copy(isFavorite = !it.isFavorite)
            } else it
        }
    }

    fun createPlaylist(title: String, description: String, initialSongIds: List<String> = emptyList()) {
        val newPl = Playlist(
            id = "pl_${UUID.randomUUID().toString().take(8)}",
            title = title,
            description = description,
            songIds = initialSongIds,
            accentColorHex = 0xFF8B5CF6
        )
        _playlists.value = _playlists.value + newPl
    }

    fun deletePlaylist(playlistId: String) {
        _playlists.value = _playlists.value.filter { it.id != playlistId }
    }

    fun addSongToPlaylist(playlistId: String, songId: String) {
        _playlists.value = _playlists.value.map {
            if (it.id == playlistId && !it.songIds.contains(songId)) {
                it.copy(songIds = it.songIds + songId)
            } else it
        }
    }

    fun removeSongFromPlaylist(playlistId: String, songId: String) {
        _playlists.value = _playlists.value.map {
            if (it.id == playlistId) {
                it.copy(songIds = it.songIds.filter { id -> id != songId })
            } else it
        }
    }

    suspend fun addCustomUrlSong(title: String, artist: String, url: String, genre: String): Song {
        val newId = "custom_${UUID.randomUUID().toString().take(8)}"
        val newSong = Song(
            id = newId,
            title = title.ifBlank { "Custom Audio Stream" },
            artist = artist.ifBlank { "Direct Source" },
            album = "Web Downloads",
            durationSeconds = 180,
            audioUrl = url,
            genre = genre.ifBlank { "Web Audio" },
            bitrateKbps = 320,
            fileSizeBytes = 7_200_000L,
            coverArtUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&q=80",
            bpm = 120,
            synthPreset = SynthStyle.ELECTRONIC_DANCE
        )
        _songs.value = listOf(newSong) + _songs.value
        downloadSong(newSong)
        return newSong
    }
}
