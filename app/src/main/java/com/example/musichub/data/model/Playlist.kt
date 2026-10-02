package com.example.musichub.data.model

data class Playlist(
    val id: String,
    val title: String,
    val description: String,
    val songIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val accentColorHex: Long = 0xFF8B5CF6
)

enum class DownloadStatus {
    IDLE,
    QUEUED,
    DOWNLOADING,
    COMPLETED,
    FAILED
}

data class DownloadProgress(
    val songId: String,
    val progress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val speedKbps: Int = 0,
    val status: DownloadStatus = DownloadStatus.IDLE
)
