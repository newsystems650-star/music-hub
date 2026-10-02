package com.example.musichub.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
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
import com.example.musichub.ui.components.MiniPlayer
import com.example.musichub.ui.components.PlayerSheet
import com.example.musichub.ui.components.QueueSheet
import com.example.musichub.ui.theme.AccentCyan
import com.example.musichub.ui.theme.AccentGreen
import com.example.musichub.ui.theme.DarkBackground
import com.example.musichub.ui.theme.DarkSurface
import com.example.musichub.ui.theme.DarkSurfaceElevated
import com.example.musichub.ui.theme.PrimaryLight
import com.example.musichub.ui.theme.PrimaryViolet
import com.example.musichub.ui.theme.TextPrimary
import com.example.musichub.ui.theme.TextSecondary
import com.example.musichub.ui.theme.TextTertiary
import com.example.musichub.ui.viewmodel.MusicViewModel
import com.example.musichub.ui.viewmodel.NavigationTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val currentSong by viewModel.playerManager.currentSong.collectAsStateWithLifecycle()
    val isPlaying by viewModel.playerManager.isPlaying.collectAsStateWithLifecycle()
    val currentPositionMs by viewModel.playerManager.currentPositionMs.collectAsStateWithLifecycle()
    val durationMs by viewModel.playerManager.durationMs.collectAsStateWithLifecycle()
    val repeatMode by viewModel.playerManager.repeatMode.collectAsStateWithLifecycle()
    val isShuffle by viewModel.playerManager.isShuffle.collectAsStateWithLifecycle()
    val playbackSpeed by viewModel.playerManager.playbackSpeed.collectAsStateWithLifecycle()
    val volume by viewModel.playerManager.volume.collectAsStateWithLifecycle()
    val visualizerAmplitudes by viewModel.playerManager.visualizerAmplitudes.collectAsStateWithLifecycle()

    val isPlayerSheetExpanded by viewModel.isPlayerSheetExpanded.collectAsStateWithLifecycle()
    val showQueueSheet by viewModel.showQueueSheet.collectAsStateWithLifecycle()
    val showEcosystemHub by viewModel.showEcosystemHub.collectAsStateWithLifecycle()
    val playbackQueue by viewModel.playbackQueue.collectAsStateWithLifecycle()
    val showCreatePlaylistDialog by viewModel.showCreatePlaylistDialog.collectAsStateWithLifecycle()
    val showUrlDownloadDialog by viewModel.showUrlDownloadDialog.collectAsStateWithLifecycle()
    val songForPlaylistPicker by viewModel.songForPlaylistPicker.collectAsStateWithLifecycle()
    val playlists by viewModel.repository.playlists.collectAsStateWithLifecycle()

    if (currentTab != NavigationTab.DISCOVER) {
        BackHandler {
            viewModel.setTab(NavigationTab.DISCOVER)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        containerColor = DarkBackground,
        topBar = {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(com.example.musichub.ui.theme.AccentGreen)
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NICCORE CLOUD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        ),
                        color = PrimaryLight
                    )
                }

                androidx.compose.material3.Surface(
                    modifier = Modifier
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                        .clickable { viewModel.toggleEcosystemHub(true) }
                        .testTag("open_ops_hub_button"),
                    color = com.example.musichub.ui.theme.DarkSurfaceElevated,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ops Center",
                            tint = com.example.musichub.ui.theme.AccentCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ops Center",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = com.example.musichub.ui.theme.AccentCyan
                            )
                        )
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Docked MiniPlayer
                if (currentSong != null) {
                    MiniPlayer(
                        song = currentSong!!,
                        isPlaying = isPlaying,
                        currentPositionMs = currentPositionMs,
                        durationMs = durationMs,
                        onTogglePlayPause = { viewModel.playerManager.togglePlayPause() },
                        onSkipNext = { viewModel.playNextSong() },
                        onExpandClick = { viewModel.setPlayerSheetExpanded(true) }
                    )
                }

                // Bottom Navigation Bar
                NavigationBar(
                    containerColor = DarkSurface,
                    contentColor = TextPrimary,
                    tonalElevation = 8.dp,
                    modifier = Modifier.testTag("main_navigation_bar")
                ) {
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.DISCOVER,
                        onClick = { viewModel.setTab(NavigationTab.DISCOVER) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Discover"
                            )
                        },
                        label = { Text("Discover") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryLight,
                            selectedTextColor = PrimaryLight,
                            indicatorColor = PrimaryViolet.copy(alpha = 0.25f),
                            unselectedIconColor = TextTertiary,
                            unselectedTextColor = TextTertiary
                        ),
                        modifier = Modifier.testTag("nav_item_discover")
                    )

                    NavigationBarItem(
                        selected = currentTab == NavigationTab.LIBRARY,
                        onClick = { viewModel.setTab(NavigationTab.LIBRARY) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.LibraryMusic,
                                contentDescription = "Library"
                            )
                        },
                        label = { Text("Library") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryLight,
                            selectedTextColor = PrimaryLight,
                            indicatorColor = PrimaryViolet.copy(alpha = 0.25f),
                            unselectedIconColor = TextTertiary,
                            unselectedTextColor = TextTertiary
                        ),
                        modifier = Modifier.testTag("nav_item_library")
                    )

                    NavigationBarItem(
                        selected = currentTab == NavigationTab.PLAYLISTS,
                        onClick = { viewModel.setTab(NavigationTab.PLAYLISTS) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.QueueMusic,
                                contentDescription = "Playlists"
                            )
                        },
                        label = { Text("Playlists") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryLight,
                            selectedTextColor = PrimaryLight,
                            indicatorColor = PrimaryViolet.copy(alpha = 0.25f),
                            unselectedIconColor = TextTertiary,
                            unselectedTextColor = TextTertiary
                        ),
                        modifier = Modifier.testTag("nav_item_playlists")
                    )

                    NavigationBarItem(
                        selected = currentTab == NavigationTab.EQUALIZER,
                        onClick = { viewModel.setTab(NavigationTab.EQUALIZER) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Equalizer,
                                contentDescription = "Equalizer"
                            )
                        },
                        label = { Text("FX") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryLight,
                            selectedTextColor = PrimaryLight,
                            indicatorColor = PrimaryViolet.copy(alpha = 0.25f),
                            unselectedIconColor = TextTertiary,
                            unselectedTextColor = TextTertiary
                        ),
                        modifier = Modifier.testTag("nav_item_equalizer")
                    )

                    NavigationBarItem(
                        selected = currentTab == NavigationTab.SAAS_VAULT,
                        onClick = { viewModel.setTab(NavigationTab.SAAS_VAULT) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "SaaS Vault"
                            )
                        },
                        label = { Text("Vault") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryLight,
                            selectedTextColor = PrimaryLight,
                            indicatorColor = PrimaryViolet.copy(alpha = 0.25f),
                            unselectedIconColor = TextTertiary,
                            unselectedTextColor = TextTertiary
                        ),
                        modifier = Modifier.testTag("nav_item_saas_vault")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                NavigationTab.DISCOVER -> DiscoverScreen(viewModel = viewModel)
                NavigationTab.LIBRARY -> LibraryScreen(viewModel = viewModel)
                NavigationTab.PLAYLISTS -> PlaylistsScreen(viewModel = viewModel)
                NavigationTab.EQUALIZER -> EqualizerScreen(viewModel = viewModel)
                NavigationTab.SAAS_VAULT -> SaaSLicenseScreen(viewModel = viewModel)
            }
        }

        // Full Screen Player Modal Sheet
        if (isPlayerSheetExpanded && currentSong != null) {
            PlayerSheet(
                song = currentSong!!,
                isPlaying = isPlaying,
                currentPositionMs = currentPositionMs,
                durationMs = durationMs,
                repeatMode = repeatMode,
                isShuffle = isShuffle,
                playbackSpeed = playbackSpeed,
                volume = volume,
                visualizerAmplitudes = visualizerAmplitudes,
                onTogglePlayPause = { viewModel.playerManager.togglePlayPause() },
                onSeekTo = { viewModel.playerManager.seekTo(it) },
                onSkipNext = { viewModel.playNextSong() },
                onSkipPrevious = { viewModel.playPreviousSong() },
                onToggleRepeat = { viewModel.playerManager.toggleRepeatMode() },
                onToggleShuffle = { viewModel.playerManager.toggleShuffle() },
                onSetSpeed = { viewModel.playerManager.setSpeed(it) },
                onSetVolume = { viewModel.playerManager.setVolume(it) },
                onToggleFavorite = { viewModel.toggleFavorite(currentSong!!.id) },
                onOpenEqualizer = {
                    viewModel.setPlayerSheetExpanded(false)
                    viewModel.setTab(NavigationTab.EQUALIZER)
                },
                onOpenQueue = {
                    viewModel.toggleShowQueue(true)
                },
                onDismiss = { viewModel.setPlayerSheetExpanded(false) }
            )
        }

        // Playback Queue Sheet
        if (showQueueSheet) {
            QueueSheet(
                currentSong = currentSong,
                isPlaying = isPlaying,
                queue = playbackQueue,
                onPlaySong = { viewModel.playSong(it) },
                onRemoveFromQueue = { viewModel.removeFromQueue(it) },
                onClearQueue = { viewModel.clearQueue() },
                onDismiss = { viewModel.toggleShowQueue(false) }
            )
        }

        // Ecosystem Ops Center Sheet
        if (showEcosystemHub) {
            androidx.compose.material3.ModalBottomSheet(
                onDismissRequest = { viewModel.toggleEcosystemHub(false) },
                containerColor = DarkBackground,
                dragHandle = null,
                modifier = Modifier.testTag("ecosystem_ops_modal")
            ) {
                EcosystemHubScreen(
                    viewModel = viewModel,
                    onDismiss = { viewModel.toggleEcosystemHub(false) }
                )
            }
        }

        // Dialogs
        if (showCreatePlaylistDialog) {
            CreatePlaylistDialog(
                onDismiss = { viewModel.showCreatePlaylist(false) },
                onConfirm = { name, desc -> viewModel.createPlaylist(name, desc) }
            )
        }

        if (showUrlDownloadDialog) {
            UrlDownloadDialog(
                onDismiss = { viewModel.showUrlDownload(false) },
                onStartDownload = { title, artist, url, genre ->
                    viewModel.startUrlDownload(title, artist, url, genre)
                }
            )
        }

        if (songForPlaylistPicker != null) {
            AddToPlaylistDialog(
                song = songForPlaylistPicker!!,
                playlists = playlists,
                onDismiss = { viewModel.closePlaylistPicker() },
                onSelectPlaylist = { plId ->
                    viewModel.addSongToPlaylist(plId, songForPlaylistPicker!!.id)
                },
                onCreateNewPlaylist = {
                    viewModel.showCreatePlaylist(true)
                }
            )
        }
    }
}
