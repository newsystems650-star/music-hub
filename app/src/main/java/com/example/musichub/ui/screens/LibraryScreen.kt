package com.example.musichub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musichub.data.model.Song
import com.example.musichub.ui.components.SongItem
import com.example.musichub.ui.theme.AccentCyan
import com.example.musichub.ui.theme.AccentGreen
import com.example.musichub.ui.theme.AccentPink
import com.example.musichub.ui.theme.DarkSurfaceElevated
import com.example.musichub.ui.theme.DarkSurfaceVariant
import com.example.musichub.ui.theme.PrimaryViolet
import com.example.musichub.ui.theme.TextPrimary
import com.example.musichub.ui.theme.TextSecondary
import com.example.musichub.ui.theme.TextTertiary
import com.example.musichub.ui.viewmodel.LibraryFilter
import com.example.musichub.ui.viewmodel.MusicViewModel

@Composable
fun LibraryScreen(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier
) {
    val songs by viewModel.filteredSongs.collectAsStateWithLifecycle()
    val allSongs by viewModel.repository.songs.collectAsStateWithLifecycle()
    val currentSong by viewModel.playerManager.currentSong.collectAsStateWithLifecycle()
    val isPlaying by viewModel.playerManager.isPlaying.collectAsStateWithLifecycle()
    val downloadProgresses by viewModel.repository.downloadProgresses.collectAsStateWithLifecycle()
    val currentFilter by viewModel.libraryFilter.collectAsStateWithLifecycle()

    val downloadedSongs = allSongs.filter { it.isDownloaded }
    val totalDownloadedBytes = downloadedSongs.sumOf { it.fileSizeBytes }
    val totalDownloadedMb = totalDownloadedBytes / (1024.0 * 1024.0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("library_screen_list"),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Top Filter Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LibraryFilter.values().forEach { filter ->
                    val isSelected = currentFilter == filter
                    val label = when (filter) {
                        LibraryFilter.ALL -> "All (${allSongs.size})"
                        LibraryFilter.DOWNLOADED -> "Offline (${downloadedSongs.size})"
                        LibraryFilter.FAVORITES -> "Favorites (${allSongs.count { it.isFavorite }})"
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.setLibraryFilter(filter) }
                            .testTag("library_filter_${filter.name}"),
                        color = if (isSelected) PrimaryViolet else DarkSurfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Storage & Playback Summary Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("storage_summary_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AccentGreen.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storage,
                                    contentDescription = null,
                                    tint = AccentGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Offline Storage",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "%.1f MB across %d downloaded tracks".format(totalDownloadedMb, downloadedSongs.size),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        if (songs.isNotEmpty()) {
                            Button(
                                onClick = { viewModel.playSong(songs.first()) },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("library_play_all_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play All", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Empty state if needed
        if (songs.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp, start = 24.dp, end = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = when (currentFilter) {
                            LibraryFilter.DOWNLOADED -> Icons.Default.CloudDownload
                            LibraryFilter.FAVORITES -> Icons.Default.MusicNote
                            else -> Icons.Default.Folder
                        },
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = when (currentFilter) {
                            LibraryFilter.DOWNLOADED -> "No downloaded songs yet"
                            LibraryFilter.FAVORITES -> "No favorite songs yet"
                            else -> "No songs found"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when (currentFilter) {
                            LibraryFilter.DOWNLOADED -> "Download songs from the Discover tab to listen offline without internet."
                            LibraryFilter.FAVORITES -> "Tap the heart icon on any track to add it to your favorites."
                            else -> "Discover new tracks from the music catalog."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(songs, key = { it.id }) { song ->
                val isCurrent = currentSong?.id == song.id
                val progress = downloadProgresses[song.id]

                SongItem(
                    song = song,
                    isPlaying = isPlaying && isCurrent,
                    isCurrentSong = isCurrent,
                    downloadProgress = progress,
                    onSongClick = { viewModel.playSong(song) },
                    onDownloadClick = {
                        if (song.isDownloaded) {
                            viewModel.deleteDownloadedSong(song.id)
                        } else {
                            viewModel.downloadSong(song)
                        }
                    },
                    onFavoriteClick = { viewModel.toggleFavorite(song.id) },
                    onAddToPlaylistClick = { viewModel.openPlaylistPicker(song) },
                    onDeleteDownloadClick = { viewModel.deleteDownloadedSong(song.id) },
                    onAddToQueueClick = { viewModel.addToQueue(song) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}
