package com.lastwave.app.almadih

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lastwave.app.playback.MusicPlayer
import com.lastwave.app.playback.PlayableTrack
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject

private const val CATALOG_URL = "https://plvwekqijxvosxrkypiw.supabase.co/functions/v1/catalog"
private const val QUEUE_LIMIT = 200

data class MenzumaUiState(
    val catalog: MenzumaCatalog = MenzumaCatalog.EMPTY,
    val loading: Boolean = true,
    val failed: Boolean = false,
)

@HiltViewModel
class MenzumaViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val http: OkHttpClient,
    private val player: MusicPlayer,
) : ViewModel() {
    private val _state = MutableStateFlow(MenzumaUiState())
    val state = _state.asStateFlow()

    init {
        refresh()
    }

    /** Shows the saved list at once, then the server's. */
    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, failed = false) }
            val cache = File(context.filesDir, "menzuma-catalog.json")
            if (_state.value.catalog.tracks.isEmpty()) {
                withContext(Dispatchers.IO) { runCatching { MenzumaCatalog.parse(cache.readText()) }.getOrNull() }
                    ?.let { saved -> _state.update { it.copy(catalog = saved) } }
            }
            val fresh = withContext(Dispatchers.IO) {
                runCatching {
                    http.newCall(Request.Builder().url(CATALOG_URL).build()).execute().use { response ->
                        check(response.isSuccessful) { "HTTP ${response.code}" }
                        val text = response.body.string()
                        MenzumaCatalog.parse(text).also { cache.writeText(text) }
                    }
                }.getOrNull()
            }
            _state.update { it.copy(catalog = fresh ?: it.catalog, loading = false, failed = fresh == null) }
        }
    }

    /** Plays [tracks] from [index]; nothing outside this list is ever added to the queue. */
    fun play(tracks: List<MenzumaTrack>, index: Int, label: String) {
        val catalog = _state.value.catalog
        val queue = tracks.drop(index).take(QUEUE_LIMIT).map {
            PlayableTrack(
                title = it.title,
                artist = catalog.artistOf(it),
                artworkUrl = "https://i.ytimg.com/vi/${it.videoId}/hqdefault.jpg",
                videoId = it.videoId,
                durationMs = it.durationSeconds * 1000L,
            )
        }
        if (queue.isNotEmpty()) player.playQueue(queue, 0, sourceLabel = label, enableRadioContinuation = false)
    }
}
