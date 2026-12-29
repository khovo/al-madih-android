package com.lastwave.app.almadih

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lastwave.app.BuildConfig
import com.lastwave.app.data.generate.youtubeVideoIdOrNull
import com.lastwave.app.data.playlist.LIKED_SONGS_MODE
import com.lastwave.app.data.playlist.PlaylistRepository
import com.lastwave.app.playback.MusicPlayer
import com.lastwave.app.playback.PlayableTrack
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

private const val QUEUE_LIMIT = 200
internal val APP_NAME: String get() = tr("አል-ማዲህ", "Al-Madih")

/** The user's own lists, cut down to what is on the approved list. */
data class SavedList(val id: Long, val title: String, val tracks: List<MenzumaTrack>)

data class Library(val favorites: List<MenzumaTrack> = emptyList(), val playlists: List<SavedList> = emptyList())

@HiltViewModel
class MenzumaViewModel @Inject constructor(
    private val repository: CatalogRepository,
    private val playlists: PlaylistRepository,
    private val account: AlmadihAccount,
    private val http: OkHttpClient,
    private val player: MusicPlayer,
) : ViewModel() {
    val state = repository.state
    val session = account.session

    val library = combine(repository.state, playlists.changes.onStart { emit(Unit) }) { catalogState, _ ->
        val known = catalogState.catalog.tracks.associateBy { it.videoId }
        val all = runCatching { playlists.getAll() }.getOrDefault(emptyList())
        fun approved(mode: String) = all.filter { it.mode == mode }.map { list ->
            SavedList(list.id, list.title, list.tracks.mapNotNull { known[it.youtubeVideoIdOrNull()] })
        }
        Library(approved(LIKED_SONGS_MODE).firstOrNull()?.tracks.orEmpty(), approved("custom"))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Library())

    private val _signingIn = MutableStateFlow(false)
    val signingIn = _signingIn.asStateFlow()
    private var signInJob: Job? = null

    private val _update = MutableStateFlow<String?>(null)
    /** Download page of a newer Al-Madih, when the server announces one. */
    val update = _update.asStateFlow()

    init {
        viewModelScope.launch {
            repository.refresh()
            account.syncFavorites()
            playlists.changes.collect { account.syncFavorites() }
        }
        viewModelScope.launch { _update.value = newerVersion() }
    }

    fun refresh() {
        viewModelScope.launch {
            repository.refresh()
            account.syncFavorites()
        }
    }

    /** [open] gets the Telegram link to show the user. */
    fun signIn(open: (String) -> Unit) {
        signInJob?.cancel()
        signInJob = viewModelScope.launch {
            _signingIn.value = true
            runCatching {
                val (nonce, link) = account.startSignIn()
                open(link)
                if (account.finishSignIn(nonce)) account.syncFavorites()
            }
            _signingIn.value = false
        }
    }

    fun signOut() = account.signOut()

    fun createPlaylist(name: String) {
        viewModelScope.launch { runCatching { playlists.createCustom(name) } }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch { runCatching { playlists.delete(id) } }
    }

    fun dismissUpdate() {
        _update.value = null
    }

    private suspend fun newerVersion(): String? = withContext(Dispatchers.IO) {
        runCatching {
            http.newCall(Request.Builder().url("$FUNCTIONS_URL/app-user/version").build()).execute().use {
                val latest = Json.parseToJsonElement(it.body.string()).jsonObject.getValue("latest").jsonObject
                val url = latest.getValue("url").jsonPrimitive.content
                url.takeIf { latest.getValue("code").jsonPrimitive.int > BuildConfig.VERSION_CODE && url.startsWith("https://") }
            }
        }.getOrNull()
    }

    /** Plays [tracks] from [index]; nothing outside this list is ever added to the queue. */
    fun play(tracks: List<MenzumaTrack>, index: Int) {
        val queue = tracks.drop(index).take(QUEUE_LIMIT).map { it.toPlayable() }
        if (queue.isNotEmpty()) player.playQueue(queue, 0, sourceLabel = APP_NAME, enableRadioContinuation = false)
    }
}

internal fun MenzumaTrack.toPlayable() = PlayableTrack(
    title = title,
    artist = APP_NAME,
    artworkUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
    videoId = videoId,
    durationMs = durationSeconds * 1000L,
)
