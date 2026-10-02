package com.example.musichub.data.model

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val audioUrl: String,
    val localFilePath: String? = null,
    val genre: String,
    val bitrateKbps: Int = 320,
    val fileSizeBytes: Long = 6_500_000L,
    val coverArtUrl: String = "",
    val isDownloaded: Boolean = false,
    val isFavorite: Boolean = false,
    val bpm: Int = 120,
    val synthPreset: SynthStyle = SynthStyle.SYNTHWAVE
) {
    val durationFormatted: String
        get() {
            val minutes = durationSeconds / 60
            val seconds = durationSeconds % 60
            return "%d:%02d".format(minutes, seconds)
        }

    val fileSizeFormatted: String
        get() {
            val mb = fileSizeBytes / (1024.0 * 1024.0)
            return "%.1f MB".format(mb)
        }
}

enum class SynthStyle {
    SYNTHWAVE,
    LOFI_CHILL,
    CYBERPUNK,
    ACOUSTIC,
    PIANO_AMBIENT,
    ELECTRONIC_DANCE
}
