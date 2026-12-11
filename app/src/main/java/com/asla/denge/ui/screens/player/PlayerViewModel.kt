package com.asla.denge.ui.screens.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asla.denge.data.remote.lyrics.LyricsClient
import com.asla.denge.domain.model.LyricsUiState
import com.asla.denge.domain.model.Playlist
import com.asla.denge.domain.model.Track
import com.asla.denge.domain.repository.MusicRepository
import com.asla.denge.domain.repository.SettingsRepository
import com.asla.denge.player.PlayerManager
import com.asla.denge.player.PlayerState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModel(
    private val playerManager: PlayerManager,
    private val musicRepository: MusicRepository,
    private val lyricsClient: LyricsClient,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val playerState: StateFlow<PlayerState> = playerManager.playerState
    val currentPositionMs: StateFlow<Long> = playerManager.currentPositionMs

    private val _isCurrentTrackLiked = MutableStateFlow(false)
    val isCurrentTrackLiked: StateFlow<Boolean> = _isCurrentTrackLiked.asStateFlow()

    private val _lyricsState = MutableStateFlow<LyricsUiState>(LyricsUiState.Idle)
    val lyricsState: StateFlow<LyricsUiState> = _lyricsState.asStateFlow()

    val showRomanization: StateFlow<Boolean> = settingsRepository.getAutoShowRomanization()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = settingsRepository.getAutoShowRomanizationSync(),
        )

    val autoSyncLyrics: StateFlow<Boolean> = settingsRepository.getAutoSyncLyrics()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = settingsRepository.getAutoSyncLyricsSync(),
        )

    val hasSeenLyricsHint: StateFlow<Boolean> = settingsRepository.getHasSeenLyricsHint()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = settingsRepository.getHasSeenLyricsHintSync(),
        )

    private var lastLoadedLyricsVideoId: String? = null
    private var lyricsFetchJob: Job? = null

    init {
        viewModelScope.launch {
            playerState.collect { state ->
                val videoId = state.currentTrack?.videoId
                if (videoId != null) {
                    _isCurrentTrackLiked.value = musicRepository.isTrackLikedSync(videoId)
                } else {
                    _isCurrentTrackLiked.value = false
                }
                if (videoId != lastLoadedLyricsVideoId) {
                    lyricsFetchJob?.cancel()
                    lastLoadedLyricsVideoId = null
                    _lyricsState.value = LyricsUiState.Idle
                }
            }
        }
    }

    fun loadLyricsForCurrentTrack() {
        val track = playerState.value.currentTrack ?: return
        if (lastLoadedLyricsVideoId == track.videoId &&
            (_lyricsState.value is LyricsUiState.Loaded || _lyricsState.value is LyricsUiState.NotFound)
        ) {
            return
        }

        lyricsFetchJob?.cancel()
        lastLoadedLyricsVideoId = track.videoId
        _lyricsState.value = LyricsUiState.Loading

        lyricsFetchJob = viewModelScope.launch {
            val result = lyricsClient.getLyrics(
                videoId = track.videoId,
                title = track.title,
                artist = track.artistName,
                durationMs = track.durationMs,
            )
            if (playerState.value.currentTrack?.videoId == track.videoId) {
                _lyricsState.value = if (result != null) {
                    LyricsUiState.Loaded(result)
                } else {
                    LyricsUiState.NotFound
                }
            }
        }
    }

    fun toggleRomanization() {
        viewModelScope.launch {
            settingsRepository.setAutoShowRomanization(!showRomanization.value)
        }
    }

    fun toggleAutoSyncLyrics() {
        viewModelScope.launch {
            settingsRepository.setAutoSyncLyrics(!autoSyncLyrics.value)
        }
    }

    fun markLyricsHintSeen() {
        if (!hasSeenLyricsHint.value) {
            settingsRepository.setLyricsHintSeen(true)
        }
    }

    val userPlaylists: Flow<List<Playlist>> = musicRepository.getPlaylists()

    fun togglePlayPause() {
        playerManager.togglePlayPause()
    }

    fun seekTo(positionMs: Long) {
        playerManager.seekTo(positionMs)
    }

    fun playNext() {
        playerManager.playNext()
    }

    fun playPrevious() {
        playerManager.playPrevious()
    }

    fun toggleShuffle() {
        playerManager.toggleShuffle()
    }

    fun toggleRepeat() {
        playerManager.toggleRepeatMode()
    }

    fun playTrack(track: Track, queue: List<Track> = listOf(track)) {
        playerManager.playTrack(track, queue)
    }

    fun playTrackAt(index: Int) {
        playerManager.playTrackAt(index)
    }

    fun playNextInQueue(track: Track) {
        playerManager.playNextInQueue(track)
    }

    fun addToQueue(track: Track) {
        playerManager.addToQueue(track)
    }

    fun removeFromQueue(index: Int) {
        playerManager.removeFromQueue(index)
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        playerManager.moveQueueItem(fromIndex, toIndex)
    }

    fun closePlayback() {
        playerManager.closePlayback()
    }

    fun fetchRadioTracks() {
        playerManager.fetchRelatedTracks(force = true)
    }

    fun toggleLikeCurrentTrack() {
        val current = playerState.value.currentTrack ?: return
        val currentLiked = _isCurrentTrackLiked.value
        // Instant visual feedback
        _isCurrentTrackLiked.value = !currentLiked
        viewModelScope.launch {
            try {
                val actualState = musicRepository.toggleLike(current)
                _isCurrentTrackLiked.value = actualState
            } catch (_: Exception) {
                _isCurrentTrackLiked.value = currentLiked // Rollback on error
            }
        }
    }

    fun addCurrentTrackToPlaylist(playlistId: String) {
        val current = playerState.value.currentTrack ?: return
        viewModelScope.launch {
            musicRepository.addTrackToPlaylist(playlistId, current)
        }
    }

    fun removeCurrentTrackFromPlaylist(playlistId: String) {
        val current = playerState.value.currentTrack ?: return
        viewModelScope.launch {
            musicRepository.removeTrackFromPlaylist(playlistId, current.videoId)
        }
    }

    fun isCurrentTrackInPlaylist(playlistId: String): Flow<Boolean> {
        val videoId = playerState.value.currentTrack?.videoId ?: return kotlinx.coroutines.flow.flowOf(false)
        return musicRepository.isTrackInPlaylist(playlistId, videoId)
    }

    fun createPlaylistAndAddCurrent(title: String) {
        val current = playerState.value.currentTrack ?: return
        viewModelScope.launch {
            val plId = musicRepository.createPlaylist(title)
            musicRepository.addTrackToPlaylist(plId, current)
        }
    }

    val sleepTimerRemainingSeconds: StateFlow<Long?> = playerManager.sleepTimerRemainingSeconds
    val activeSleepTimerOption: StateFlow<Int?> = playerManager.activeSleepTimerOption

    fun setSleepTimer(minutes: Int) {
        playerManager.setSleepTimer(minutes)
    }

    fun cancelSleepTimer() {
        playerManager.cancelSleepTimer()
    }
}
