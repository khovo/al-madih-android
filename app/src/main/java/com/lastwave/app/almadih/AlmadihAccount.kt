package com.lastwave.app.almadih

import android.content.Context
import com.lastwave.app.data.generate.GeneratedTrack
import com.lastwave.app.data.generate.youtubeVideoIdOrNull
import com.lastwave.app.data.playlist.LikedSongsManager
import com.lastwave.app.data.playlist.PlaylistRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.add
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

private const val AUTH_URL = "$FUNCTIONS_URL/app-api/api/webapp/auth"

data class Session(val token: String, val name: String)

/** "Login with Telegram", and keeping the favorites the same on the server. */
@Singleton
class AlmadihAccount @Inject constructor(
    @ApplicationContext context: Context,
    private val http: OkHttpClient,
    private val likedSongs: LikedSongsManager,
    private val playlists: PlaylistRepository,
    private val catalog: CatalogRepository,
) {
    // Outside the backup folders, so the sign-in does not leave the phone.
    private val sessionFile = File(context.noBackupFilesDir, "almadih-session.json")
    private val baseFile = File(context.noBackupFilesDir, "almadih-favorites-synced.txt")
    private val _session = MutableStateFlow(read())
    val session = _session.asStateFlow()
    private val syncMutex = Mutex()

    private fun read(): Session? = runCatching {
        val o = Json.parseToJsonElement(sessionFile.readText()).jsonObject
        Session(o.text("token")!!, o.text("name").orEmpty())
    }.getOrNull()

    private fun JsonObject.text(key: String) = get(key)?.jsonPrimitive?.contentOrNull

    private suspend fun call(url: String, token: String? = null, body: (JsonObjectBuilder.() -> Unit)? = null): Pair<Int, JsonObject> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder().url(url)
            if (token != null) request.header("Authorization", "Bearer $token")
            if (body != null) request.post(buildJsonObject(body).toString().toRequestBody("application/json".toMediaType()))
            http.newCall(request.build()).execute().use {
                it.code to Json.parseToJsonElement(it.body.string()).jsonObject
            }
        }

    /** Returns the one-time code and the Telegram link the user has to open. */
    suspend fun startSignIn(): Pair<String, String> {
        val (_, reply) = call(AUTH_URL) { put("action", "start") }
        return reply.text("nonce")!! to reply.text("deep_link")!!
    }

    /** Waits for the bot to confirm [nonce]; false when it was not confirmed in time. */
    suspend fun finishSignIn(nonce: String): Boolean {
        repeat(100) {
            delay(3_000)
            val reply = runCatching { call(AUTH_URL) { put("action", "poll"); put("nonce", nonce) } }.getOrNull()
                ?: return@repeat
            val (code, data) = reply
            if (code == 404 || code == 410) return false
            if (data.text("status") == "linked") {
                val name = data["user"]?.jsonObject?.text("first_name").orEmpty()
                val session = Session(data.text("token")!!, name)
                baseFile.delete()
                sessionFile.writeText(buildJsonObject { put("token", session.token); put("name", name) }.toString())
                _session.value = session
                return true
            }
        }
        return false
    }

    fun signOut() {
        sessionFile.delete()
        baseFile.delete()
        _session.value = null
    }

    /** Best effort: anything that fails is tried again at the next change or start. */
    suspend fun syncFavorites() = syncMutex.withLock {
        val token = _session.value?.token ?: return@withLock
        runCatching {
            val base = runCatching { baseFile.readLines().filter { it.isNotBlank() }.toSet() }.getOrDefault(emptySet())
            val saved = playlists.getLikedSongs()
            // No readable list is not the same as an empty one: never remove on the server then.
            val local = saved?.tracks?.mapNotNull { it.youtubeVideoIdOrNull() }?.toSet() ?: base
            val upload = uploadOf(local, base)
            val (code, reply) = call("$FUNCTIONS_URL/app-user/favorites", token) {
                putJsonArray("add") { upload.add.forEach { add(it) } }
                putJsonArray("remove") { upload.remove.forEach { add(it) } }
            }
            if (code == 401) return@runCatching signOut()
            check(reply["ok"]?.jsonPrimitive?.booleanOrNull == true) { "HTTP $code" }
            val server = reply.getValue("video_ids").jsonArray.map { it.jsonPrimitive.content }.toSet()
            val download = downloadOf(local, base, server)
            val known = catalog.state.value.catalog.tracks.associateBy { it.videoId }
            download.add.mapNotNull(known::get).asReversed().forEach { likedSongs.setLiked(it.toGenerated(), true) }
            download.remove.forEach { id ->
                saved?.tracks?.firstOrNull { it.youtubeVideoIdOrNull() == id }?.let { likedSongs.setLiked(it, false) }
            }
            // Only what this phone now holds counts as agreed.
            baseFile.writeText(server.filter { it in local || it in known }.joinToString("\n"))
        }
        Unit
    }
}

internal fun MenzumaTrack.toGenerated() = GeneratedTrack(
    name = title,
    artist = APP_NAME,
    artworkUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
    url = "https://www.youtube.com/watch?v=$videoId",
    durationMs = durationSeconds * 1000L,
)
