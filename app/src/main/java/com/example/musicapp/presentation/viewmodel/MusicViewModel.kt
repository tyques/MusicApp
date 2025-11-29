package com.example.musicapp.presentation.viewmodel

import android.content.ComponentName
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.musicapp.data.model.Track
import com.example.musicapp.data.repository.MusicRepository
import com.example.musicapp.service.MusicService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MusicViewModel @Inject constructor(
    private val repository: MusicRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _apiTracks = MutableStateFlow<List<Track>>(emptyList())
    val apiTracks = _apiTracks.asStateFlow()

    private val _localTracks = MutableStateFlow<List<Track>>(emptyList())
    val localTracks = _localTracks.asStateFlow()

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _progress = MutableStateFlow(0L)
    val progress = _progress.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration = _duration.asStateFlow()

    private var mediaControllerFuture: ListenableFuture<MediaController>? = null
    private var player: Player? = null

    init {
        initializeController()
        loadChart()
    }

    private fun initializeController() {
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        mediaControllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        mediaControllerFuture?.addListener({
            player = mediaControllerFuture?.get()
            setupPlayerListener()
        }, MoreExecutors.directExecutor())
    }

    private fun setupPlayerListener() {
        player?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            }

            override fun onEvents(player: Player, events: Player.Events) {
                _duration.value = player.duration.coerceAtLeast(0)
                _progress.value = player.currentPosition
            }
        })
    }

    fun loadChart() {
        viewModelScope.launch {
            try {
                _apiTracks.value = repository.getChartTracks()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun searchApi(query: String) {
        viewModelScope.launch {
            if (query.isNotEmpty()) _apiTracks.value = repository.searchApiTracks(query)
        }
    }

    fun loadLocalTracks(query: String? = null) {
        viewModelScope.launch {
            _localTracks.value = repository.getLocalTracks(query)
        }
    }

    fun playTrack(track: Track, playlist: List<Track>) {
        val index = playlist.indexOf(track)
        _currentTrack.value = track

        val mediaItems = playlist.map { t ->
            MediaItem.Builder()
                .setMediaId(t.id.toString())
                .setUri(t.previewUrl)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(t.title)
                        .setArtist(t.artistName)
                        .setArtworkUri(android.net.Uri.parse(t.coverUrl))
                        .build()
                )
                .build()
        }

        player?.setMediaItems(mediaItems, index, 0)
        player?.prepare()
        player?.play()
    }

    fun togglePlayPause() {
        if (player?.isPlaying == true) player?.pause() else player?.play()
    }

    fun next() = player?.seekToNext()
    fun prev() = player?.seekToPrevious()
    fun seekTo(pos: Long) = player?.seekTo(pos)

    fun updateProgress() {
        player?.let {
            _progress.value = it.currentPosition
            _duration.value = it.duration
        }
    }

    override fun onCleared() {
        super.onCleared()
        mediaControllerFuture?.let { MediaController.releaseFuture(it) }
    }
}