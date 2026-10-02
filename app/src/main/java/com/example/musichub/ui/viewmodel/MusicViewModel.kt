package com.example.musichub.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.musichub.data.audio.AudioPlayerManager
import com.example.musichub.data.audio.RepeatMode
import com.example.musichub.data.model.EqualizerBand
import com.example.musichub.data.model.EqualizerState
import com.example.musichub.data.model.Playlist
import com.example.musichub.data.model.Song
import com.example.musichub.data.repository.EcosystemRepository
import com.example.musichub.data.repository.LicenseRepository
import com.example.musichub.data.repository.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NavigationTab {
    DISCOVER,
    LIBRARY,
    PLAYLISTS,
    EQUALIZER,
    SAAS_VAULT
}

enum class LibraryFilter {
    ALL,
    DOWNLOADED,
    FAVORITES
}

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    val repository = MusicRepository(application)
    val playerManager = AudioPlayerManager(application)
    val licenseRepository = LicenseRepository()
    val ecosystemRepository = EcosystemRepository()

    private val _showEcosystemHub = MutableStateFlow(false)
    val showEcosystemHub: StateFlow<Boolean> = _showEcosystemHub.asStateFlow()

    fun toggleEcosystemHub(show: Boolean) {
        _showEcosystemHub.value = show
    }

    private val _currentTab = MutableStateFlow(NavigationTab.DISCOVER)
    val currentTab: StateFlow<NavigationTab> = _currentTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedGenre = MutableStateFlow<String?>(null)
    val selectedGenre: StateFlow<String?> = _selectedGenre.asStateFlow()

    private val _libraryFilter = MutableStateFlow(LibraryFilter.ALL)
    val libraryFilter: StateFlow<LibraryFilter> = _libraryFilter.asStateFlow()

    private val _isPlayerSheetExpanded = MutableStateFlow(false)
    val isPlayerSheetExpanded: StateFlow<Boolean> = _isPlayerSheetExpanded.asStateFlow()

    private val _activePlaylistId = MutableStateFlow<String?>(null)
    val activePlaylistId: StateFlow<String?> = _activePlaylistId.asStateFlow()

    private val _songForPlaylistPicker = MutableStateFlow<Song?>(null)
    val songForPlaylistPicker: StateFlow<Song?> = _songForPlaylistPicker.asStateFlow()

    private val _showCreatePlaylistDialog = MutableStateFlow(false)
    val showCreatePlaylistDialog: StateFlow<Boolean> = _showCreatePlaylistDialog.asStateFlow()

    private val _showQueueSheet = MutableStateFlow(false)
    val showQueueSheet: StateFlow<Boolean> = _showQueueSheet.asStateFlow()

    private val _playbackQueue = MutableStateFlow<List<Song>>(emptyList())
    val playbackQueue: StateFlow<List<Song>> = _playbackQueue.asStateFlow()

    private val _showUrlDownloadDialog = MutableStateFlow(false)
    val showUrlDownloadDialog: StateFlow<Boolean> = _showUrlDownloadDialog.asStateFlow()

    private val _equalizerState = MutableStateFlow(EqualizerState())
    val equalizerState: StateFlow<EqualizerState> = _equalizerState.asStateFlow()

    val filteredSongs: StateFlow<List<Song>> = combine(
        repository.songs,
        _searchQuery,
        _selectedGenre,
        _libraryFilter,
        _currentTab
    ) { songs, query, genre, filter, tab ->
        var list = songs

        if (tab == NavigationTab.LIBRARY) {
            when (filter) {
                LibraryFilter.ALL -> {}
                LibraryFilter.DOWNLOADED -> list = list.filter { it.isDownloaded }
                LibraryFilter.FAVORITES -> list = list.filter { it.isFavorite }
            }
        }

        if (query.isNotBlank()) {
            list = list.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true) ||
                it.genre.contains(query, ignoreCase = true)
            }
        }

        if (genre != null) {
            list = list.filter { it.genre.equals(genre, ignoreCase = true) }
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        playerManager.onSongCompletionListener = {
            playNextSong()
        }
    }

    fun setTab(tab: NavigationTab) {
        _currentTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectGenre(genre: String?) {
        _selectedGenre.value = if (_selectedGenre.value == genre) null else genre
    }

    fun setLibraryFilter(filter: LibraryFilter) {
        _libraryFilter.value = filter
    }

    fun setPlayerSheetExpanded(expanded: Boolean) {
        _isPlayerSheetExpanded.value = expanded
    }

    fun playSong(song: Song) {
        playerManager.playSong(song)
        // If queue is empty or song is not next, prepare upcoming queue
        val currentList = filteredSongs.value.ifEmpty { repository.songs.value }
        val songIndex = currentList.indexOfFirst { it.id == song.id }
        if (songIndex != -1 && songIndex + 1 < currentList.size) {
            _playbackQueue.value = currentList.drop(songIndex + 1)
        }
    }

    fun addToQueue(song: Song) {
        _playbackQueue.value = _playbackQueue.value + song
    }

    fun removeFromQueue(index: Int) {
        if (index in _playbackQueue.value.indices) {
            val list = _playbackQueue.value.toMutableList()
            list.removeAt(index)
            _playbackQueue.value = list
        }
    }

    fun clearQueue() {
        _playbackQueue.value = emptyList()
    }

    fun toggleShowQueue(show: Boolean) {
        _showQueueSheet.value = show
    }

    fun playNextSong() {
        val queue = _playbackQueue.value
        if (queue.isNotEmpty()) {
            val nextSong = queue.first()
            _playbackQueue.value = queue.drop(1)
            playerManager.playSong(nextSong)
            return
        }

        val current = playerManager.currentSong.value ?: return
        val currentList = filteredSongs.value.ifEmpty { repository.songs.value }
        if (currentList.isEmpty()) return

        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex == -1) {
            playerManager.playSong(currentList.first())
            return
        }

        val nextIndex = if (playerManager.isShuffle.value) {
            (0 until currentList.size).random()
        } else {
            (currentIndex + 1) % currentList.size
        }
        playerManager.playSong(currentList[nextIndex])
    }

    fun playPreviousSong() {
        val current = playerManager.currentSong.value ?: return
        val currentList = filteredSongs.value.ifEmpty { repository.songs.value }
        if (currentList.isEmpty()) return

        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex == -1) {
            playerManager.playSong(currentList.first())
            return
        }

        val prevIndex = if (currentIndex - 1 < 0) currentList.size - 1 else currentIndex - 1
        playerManager.playSong(currentList[prevIndex])
    }

    fun downloadSong(song: Song) {
        viewModelScope.launch {
            repository.downloadSong(song)
        }
    }

    fun deleteDownloadedSong(songId: String) {
        repository.deleteDownloadedSong(songId)
    }

    fun toggleFavorite(songId: String) {
        repository.toggleFavorite(songId)
    }

    fun openPlaylistPicker(song: Song) {
        _songForPlaylistPicker.value = song
    }

    fun closePlaylistPicker() {
        _songForPlaylistPicker.value = null
    }

    fun showCreatePlaylist(show: Boolean) {
        _showCreatePlaylistDialog.value = show
    }

    fun createPlaylist(name: String, desc: String) {
        if (name.isNotBlank()) {
            val initialSong = _songForPlaylistPicker.value
            val initialList = if (initialSong != null) listOf(initialSong.id) else emptyList()
            repository.createPlaylist(name, desc, initialList)
            _showCreatePlaylistDialog.value = false
            _songForPlaylistPicker.value = null
        }
    }

    fun addSongToPlaylist(playlistId: String, songId: String) {
        repository.addSongToPlaylist(playlistId, songId)
        _songForPlaylistPicker.value = null
    }

    fun removeSongFromPlaylist(playlistId: String, songId: String) {
        repository.removeSongFromPlaylist(playlistId, songId)
    }

    fun deletePlaylist(playlistId: String) {
        repository.deletePlaylist(playlistId)
        if (_activePlaylistId.value == playlistId) {
            _activePlaylistId.value = null
        }
    }

    fun setActivePlaylist(playlistId: String?) {
        _activePlaylistId.value = playlistId
    }

    fun showUrlDownload(show: Boolean) {
        _showUrlDownloadDialog.value = show
    }

    fun startUrlDownload(title: String, artist: String, url: String, genre: String) {
        viewModelScope.launch {
            val newSong = repository.addCustomUrlSong(title, artist, url, genre)
            _showUrlDownloadDialog.value = false
            playSong(newSong)
        }
    }

    // Equalizer controls
    fun toggleEqualizer(enabled: Boolean) {
        _equalizerState.value = _equalizerState.value.copy(isEnabled = enabled)
    }

    fun selectEqualizerPreset(presetName: String) {
        val gains = EqualizerState.PRESETS[presetName] ?: return
        val currentBands = _equalizerState.value.bands
        val updatedBands = currentBands.mapIndexed { index, band ->
            band.copy(gainDb = gains.getOrElse(index) { 0f })
        }
        _equalizerState.value = _equalizerState.value.copy(
            selectedPreset = presetName,
            bands = updatedBands
        )
    }

    fun updateBandGain(index: Int, gainDb: Float) {
        val currentBands = _equalizerState.value.bands.toMutableList()
        if (index in currentBands.indices) {
            currentBands[index] = currentBands[index].copy(gainDb = gainDb)
            _equalizerState.value = _equalizerState.value.copy(
                selectedPreset = "Custom",
                bands = currentBands
            )
        }
    }

    fun updateBassBoost(level: Float) {
        _equalizerState.value = _equalizerState.value.copy(bassBoostLevel = level)
    }

    fun updateVirtualizer(level: Float) {
        _equalizerState.value = _equalizerState.value.copy(virtualizerLevel = level)
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
