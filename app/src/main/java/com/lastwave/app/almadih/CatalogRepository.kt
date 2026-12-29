package com.lastwave.app.almadih

import android.content.Context
import com.lastwave.app.playback.PlayableTrack
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

internal const val FUNCTIONS_URL = "https://plvwekqijxvosxrkypiw.supabase.co/functions/v1"

data class CatalogState(
    val catalog: MenzumaCatalog = MenzumaCatalog.EMPTY,
    val loading: Boolean = true,
    val failed: Boolean = false,
)

/** The approved list: the saved copy at once, then the server's. */
@Singleton
class CatalogRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val http: OkHttpClient,
) {
    private val _state = MutableStateFlow(CatalogState())
    val state = _state.asStateFlow()
    private val mutex = Mutex()

    fun mixAfter(track: PlayableTrack): List<PlayableTrack> =
        _state.value.catalog.tracks.filter { it.videoId != track.videoId }.shuffled().take(100).map { it.toPlayable() }

    suspend fun refresh() = mutex.withLock {
        _state.update { it.copy(loading = true, failed = false) }
        val cache = File(context.filesDir, "menzuma-catalog.json")
        if (_state.value.catalog.tracks.isEmpty()) {
            withContext(Dispatchers.IO) { runCatching { MenzumaCatalog.parse(cache.readText()) }.getOrNull() }
                ?.let { saved -> _state.update { it.copy(catalog = saved) } }
        }
        val fresh = withContext(Dispatchers.IO) {
            runCatching {
                http.newCall(Request.Builder().url("$FUNCTIONS_URL/catalog").build()).execute().use { response ->
                    check(response.isSuccessful) { "HTTP ${response.code}" }
                    val text = response.body.string()
                    MenzumaCatalog.parse(text).also { cache.writeText(text) }
                }
            }.getOrNull()
        }
        _state.update { it.copy(catalog = fresh ?: it.catalog, loading = false, failed = fresh == null) }
    }
}
